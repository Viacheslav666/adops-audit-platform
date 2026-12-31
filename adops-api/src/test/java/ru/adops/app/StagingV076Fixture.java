package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.gsc.GscPageCsvParser;
import ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType;
import ru.adops.app.connector.gsc.SearchConsoleConnector.Scope;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;

/** V076 tests use the actual shared role/migration lifecycle, including the pre-V076 V33 archive. */
final class StagingV076Fixture {
    private StagingV076Fixture(){}
    private static final UUID archiveProject=UUID.randomUUID(),archiveConfig=UUID.randomUUID(),archivePlan=UUID.randomUUID(),archiveRun=UUID.randomUUID();
    private static final String archiveKey=UUID.randomUUID().toString();
    private static String archiveHash;private static List<String> rawArchive;
    private static final String SOURCE="GSC_PAGE_CSV",KIND="GSC_AI_PAGE_ROW",RULE="S-06",REASON="RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS",REV="stored-import-evaluator-v34";
    private static final List<String> MISSING=List.of("DAILY_AI_TOTALS","DROPPED_OUT_PAGE_EVIDENCE","INDEPENDENT_GSC_VERIFICATION","INDEX_STATUS_OBSERVATIONS","SCHEDULED_INDEX_MONITORING");
    private static final ZoneId PACIFIC=ZoneId.of("America/Los_Angeles");
    private static final String HEAD="URL,Clicks,Impressions,CTR\n",SMALL=HEAD+"https://example.com/zero,0,0,0%\nhttps://example.com/two,0,2,0%\nhttps://example.com/ctr,~,~,50%\nhttps://example.com/four,1,~,~\n";
    private static GscPageCsvParser.Receipt receipt(UUID ws,UUID p,UUID cfg,LocalDate end,boolean finalFlag,String csv,Instant now){
        var metadata=new GscPageCsvParser.Metadata("sc-domain:example.com",end.minusDays(2),end,SearchType.WEB,Scope.GENERATIVE_AI,finalFlag,null,null,null,true,
            GscPageCsvParser.CsvLocale.EN,GscPageCsvParser.Delimiter.COMMA,GscPageCsvParser.Decimal.DOT,GscPageCsvParser.CtrFormat.PERCENT_SUFFIX,new GscPageCsvParser.Mapping(0,1,2,3,null));
        return new GscPageCsvParser(new GscPageCsvParser.Binding(ws,p,cfg,"example.com"),Clock.fixed(now,ZoneOffset.UTC)).parse(UUID.randomUUID(),metadata,csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    private static GscPageImportRepository.Import upload(GscPageImportRepository imports,UUID ws,UUID p,UUID cfg,String actor,LocalDate end,boolean declared,String csv){
        var input=receipt(ws,p,cfg,end,declared,csv,Instant.now());var preview=imports.preview(ws,p,actor,cfg,"example.com",input);
        var imported=imports.confirm(ws,p,actor,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());assertEquals(input.normalizedSha256(),imported.result().normalizedSha256());return imported;
    }
    private static List<String> archivedRaw(org.springframework.jdbc.core.JdbcTemplate db){
        return List.of(
            db.queryForObject("SELECT (to_jsonb(p)-'n09_policy')::text FROM s6_stored_plan p WHERE id=?",String.class,archivePlan),
            db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,archiveRun),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(e) ORDER BY id)::text FROM s6_stored_evidence e WHERE run_id=?",String.class,archiveRun),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,archiveRun));
    }
    static void seed(DataSource ownerSource)throws Exception{
        var manager=new DataSourceTransactionManager(ownerSource);var t=new TransactionTemplate(manager);var mapper=new ObjectMapper().findAndRegisterModules();
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V076 synthetic V33");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);
        });
        var page=upload(new GscPageImportRepository(owner,mapper,manager),oldWs,archiveProject,archiveConfig,oldActor,LocalDate.now(PACIFIC).minusDays(7),true,SMALL);
        var serp=new SerpAdvancedImportRepository(owner,mapper,manager);var scope=serp.currentForPreview(oldWs,archiveProject,oldActor);
        var obs=scope.parsedAt().minusSeconds(3600).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        var binding=new ru.adops.app.connector.serp.SerpAdvancedReportParser.Binding(oldWs,archiveProject,archiveConfig,"2026-12-23-v1",scope.origin());
        var parsed=ru.adops.app.connector.serp.SerpAdvancedReportParser.parse(binding,UUID.randomUUID(),scope.parsedAt(),SerpFeatureBlockNativeFixture.make("mixed","archive-v33-v076",obs));
        var pr=serp.preview(oldWs,archiveProject,oldActor,archiveConfig,scope.origin(),parsed);var imported=serp.confirm(oldWs,archiveProject,oldActor,pr.previewId(),pr.previewHash(),UUID.randomUUID().toString());
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected="[{\"source\":\"GSC_PAGE_CSV\",\"importId\":\""+page.importId()+"\"},{\"source\":\"SERP_ADVANCED_OWNER\",\"importId\":\""+imported.importId()+"\"}]";
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"N-04\",\"S-06\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
            assertEquals("stored-import-evaluator-v33",owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivePlan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",
                oldWs,archiveProject,archiveRun,archivePlan,oldActor,archiveHash,archiveKey,HASH);
            assertEquals(4,owner.update("""
                INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
                SELECT ?,?,?,gen_random_uuid(),j->>'source',(j->>'importId')::uuid,(SELECT src->>'normalizedSha256' FROM jsonb_array_elements(p.sources) src WHERE src->>'source'=j->>'source'),j->>'kind',(j->>'ordinal')::int
                FROM s6_stored_plan p CROSS JOIN LATERAL jsonb_array_elements(s6aj_expected(p)->'refs') j WHERE p.id=?
                """,oldWs,archiveProject,archiveRun,archivePlan));
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                SELECT ?,?,?,'N-04','2026-12-23-v1','COMPLETED',q->>'verdict',false,q->'reasonCodes',q->'missingSources',
                (SELECT jsonb_agg(e.id ORDER BY ids.ord) FROM jsonb_array_elements(q->'refs') WITH ORDINALITY ids(j,ord) JOIN s6_stored_evidence e ON e.run_id=? AND e.kind=ids.j->>'kind' AND e.source=ids.j->>'source' AND e.ordinal=(ids.j->>'ordinal')::int),
                (q->>'matched')::int,(q->>'omitted')::int FROM s6_stored_plan p CROSS JOIN LATERAL (SELECT s6aj_expected(p) AS q) x WHERE p.id=?
                """,oldWs,archiveProject,archiveRun,archiveRun,archivePlan);
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-06','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun);
            rawArchive=archivedRaw(owner);
        });
    }
    static void archive(){
        var repo=repo();assertEquals(rawArchive,in(oldWs,()->archivedRaw(runtime)));
        var p=repo.getPlan(oldWs,archiveProject,oldActor,archivePlan);
        assertEquals("stored-import-evaluator-v33",p.evaluatorRevision());assertEquals(archiveHash,p.planHash());
        assertEquals(List.of("S-06"),p.unsupportedRuleIds());assertEquals(List.of("N-04"),p.supportedRuleIds());
        var run=repo.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=repo.rules(oldWs,archiveProject,oldActor,archiveRun);
        var skipped=rows.stream().filter(x->RULE.equals(x.ruleId())).findFirst().orElseThrow();
        assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());
        assertTrue(skipped.evidenceIds().isEmpty());assertTrue(skipped.missingSources().isEmpty());
        JsonNode skippedWire=V071_JSON.valueToTree(skipped);assertEquals(9,skippedWire.size());assertFalse(skippedWire.has("authorizesMetricPass"));
        var old=rows.stream().filter(x->"N-04".equals(x.ruleId())).findFirst().orElseThrow();assertEquals("PARTIAL",old.verdict());assertEquals(4,old.matchedEvidenceCount());
        var ev=repo.evidence(oldWs,archiveProject,oldActor,archiveRun);assertEquals(4,ev.size());assertEquals(old.evidenceIds(),ev.stream().map(StoredImportRepository.Evidence::evidenceId).toList());
        assertTrue(ev.stream().allMatch(e->"SERP_FEATURE_BLOCK".equals(e.kind())&&e.gscAiPageRow()==null));
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,repo.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V33 replay cannot upgrade");}));
        assertEquals(ev,repo.evidence(oldWs,archiveProject,oldActor,archiveRun));assertEquals(rawArchive,in(oldWs,()->archivedRaw(runtime)));
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        var original=runtime.queryForObject("SELECT pg_get_functiondef('s3f_preview_guard()'::regprocedure)",String.class);
        assertTrue(original.contains(">=100"));assertTrue(original.contains(">=10"));assertTrue(original.contains("interval '1 hour'"));
        assertEquals(9,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6ak_%'",Integer.class));
        assertEquals(9,runtime.queryForObject("""
            SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace JOIN pg_roles r ON r.oid=p.proowner
            WHERE n.nspname='public' AND p.proname LIKE 's6ak_%' AND r.rolname='adops_owner' AND NOT p.prosecdef
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            """,Integer.class));
        String fn="s6ak_ai_page_rows(jsonb,timestamptz,timestamptz,int,int)";
        for(var probe:List.of(
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),
            List.of("GRANT EXECUTE ON FUNCTION s6ak_expected(s6_stored_plan) TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION s6ak_expected(s6_stored_plan) FROM adops_runtime"),
            List.of("REVOKE EXECUTE ON FUNCTION s6ak_expected(s6_stored_plan) FROM adops_runtime","GRANT EXECUTE ON FUNCTION s6ak_expected(s6_stored_plan) TO adops_runtime"),
            List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){
            owner.execute(probe.get(0));try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}
            finally{owner.execute(probe.get(1));}
        }
        guard.verify();
        owner.execute("CREATE FUNCTION s6ak_ai_page_rows(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");
        try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}
        finally{owner.execute("DROP FUNCTION s6ak_ai_page_rows(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='076'");
        try{assertThrows(IllegalStateException.class,guard::verify);}
        finally{owner.update("UPDATE flyway_schema_history SET version='076' WHERE version='999'");}
        guard.verify();
    }
    private record Fixture(UUID project,UUID config,GscPageImportRepository.Import imported,String receipt){}
    private static Fixture fixture(String csv,boolean declared,int age)throws Exception{
        UUID project=UUID.randomUUID(),config=UUID.randomUUID();
        in(ws1,()->{
            runtime.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",ws1,project,"Synthetic V076 role proof");
            runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",ws1,project,config);
            runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",config,ws1,project);return true;
        });
        var im=upload(new GscPageImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource)),ws1,project,config,principal,LocalDate.now(PACIFIC).minusDays(age),declared,csv);
        String q=in(ws1,()->runtime.queryForObject("SELECT receipt::text FROM s3_gsc_page_preview WHERE id=?",String.class,im.previewId()));
        return new Fixture(project,config,im,q);
    }
    private static StoredImportRepository repo(){return new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));}
    private static List<StoredImportRepository.SourceSelection> selected(Fixture f){return List.of(new StoredImportRepository.SourceSelection(SOURCE,f.imported().importId()));}
    private static StoredImportRepository.Plan plan(StoredImportRepository repo,Fixture f,List<String> rules,List<StoredImportRepository.SourceSelection> sels){
        var p=repo.createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",rules,sels,30,List.of());
        assertEquals(REV,p.evaluatorRevision());assertTrue(p.supportedRuleIds().contains(RULE));return p;
    }
    private static StoredImportRepository.Run run(StoredImportRepository repo,Fixture f,StoredImportRepository.Plan p){
        return repo.launch(ws1,f.project(),principal,p.planId(),p.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);
    }
    private static void evidence(Fixture f,UUID run,String source,UUID imported,String kind,String sha,List<Integer> ords){
        for(int ordinal:ords)assertEquals(1,runtime.update("""
            INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
            VALUES(?,?,?,gen_random_uuid(),?,?,?,?,?)
            """,ws1,f.project(),run,source,imported,sha,kind,ordinal));
    }
    private static void result(Fixture f,UUID run,String rule,String verdict,List<String> reason,List<String> missing,List<UUID> evidence,int matched,int omitted,String groups){
        assertEquals(1,runtime.update("""
            INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count,serp_witness_groups)
            VALUES(?,?,?,?,'2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,?,?::jsonb)
            """,ws1,f.project(),run,rule,verdict,V071_JSON.valueToTree(reason).toString(),V071_JSON.valueToTree(missing).toString(),
                V071_JSON.valueToTree(evidence).toString(),matched,omitted,groups));
    }
    private static void rollback(Fixture f,UUID run){
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE project_id=? AND id=?",Integer.class,f.project(),run)));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE project_id=? AND run_id=?",Integer.class,f.project(),run)));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE project_id=? AND run_id=?",Integer.class,f.project(),run)));
    }
    static void raw()throws Exception{
        var f=fixture(SMALL,true,7);var repo=repo();var positive=plan(repo,f,List.of(RULE),selected(f));var genuine=run(repo,f,positive);
        var row=repo.rules(ws1,f.project(),principal,genuine.runId()).getFirst();assertEquals("PARTIAL",row.verdict());assertEquals(2,row.matchedEvidenceCount());
        assertEquals(MISSING,row.missingSources());assertEquals(List.of(REASON),row.reasonCodes());assertFalse(row.complete());
        var ords=List.of(2,4);var ev=repo.evidence(ws1,f.project(),principal,genuine.runId());assertEquals(ords,ev.stream().map(StoredImportRepository.Evidence::ordinal).toList());
        assertTrue(ev.stream().allMatch(e->KIND.equals(e.kind())&&e.gscAiPageRow()!=null));
        assertEquals(ords,ev.stream().map(e->e.gscAiPageRow().pageOrdinal()).toList());assertEquals(List.of("CLICKS"),ev.getFirst().gscAiPageRow().zeroEncoded());
        assertEquals(row.evidenceIds(),ev.stream().map(StoredImportRepository.Evidence::evidenceId).toList());
        String digest=f.imported().result().normalizedSha256();UUID imported=f.imported().importId();
        for(String forged:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_SHA","ZERO_ORDINAL","CAP_PLUS_ONE","GAP","CTR_ONLY","OLD_KIND","ORDER","COUNT","DUPLICATE","MISSING_REF","WRONG_REASON","WRONG_MISSING","PASS","FAIL","NO_DATA","WRONG_GROUP","FOREIGN_RUN")){
            var p=plan(repo,f,List.of(RULE),selected(f));UUID raw=UUID.randomUUID();
            var failed=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(p,f.project(),raw);
                List<Integer> chosen=switch(forged){case "ZERO_ORDINAL"->List.of(0);case "CAP_PLUS_ONE"->List.of(1001);case "GAP"->List.of(1);case "CTR_ONLY"->List.of(3);default->ords;};
                evidence(f,raw,forged.equals("WRONG_SOURCE")?"GSC_QUERY_CSV":SOURCE,forged.equals("WRONG_IMPORT")?UUID.randomUUID():imported,
                    forged.equals("OLD_KIND")?"PAGE":KIND,forged.equals("WRONG_SHA")?HASH:digest,chosen);
                var refs=new ArrayList<>(forged.equals("FOREIGN_RUN")?row.evidenceIds():v070RawIds(raw));
                if(forged.equals("ORDER"))Collections.reverse(refs);if(forged.equals("DUPLICATE"))refs.set(1,refs.getFirst());if(forged.equals("MISSING_REF"))refs.removeLast();
                result(f,raw,RULE,forged.equals("PASS")?"PASS":forged.equals("FAIL")?"FAIL":forged.equals("NO_DATA")?"NO_DATA":"PARTIAL",
                    forged.equals("WRONG_REASON")?List.of("RULE_UNSUPPORTED"):List.of(REASON),forged.equals("WRONG_MISSING")?List.of():MISSING,refs,
                    forged.equals("COUNT")?3:forged.equals("MISSING_REF")?1:2,forged.equals("COUNT")?1:0,forged.equals("WRONG_GROUP")?"[]":null);return true;
            }),forged);
            assertEquals("P0001",state(failed),forged);rollback(f,raw);
        }
        var denseCsv=new StringBuilder(HEAD);for(int i=1;i<=101;i++)denseCsv.append("https://example.com/positive-").append(i).append(",1,2,50%\n");
        var dense=fixture(denseCsv.toString(),true,7);var densePlan=plan(repo,dense,List.of(RULE),selected(dense));UUID outside=UUID.randomUUID();
        var out=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(densePlan,dense.project(),outside);evidence(dense,outside,SOURCE,dense.imported().importId(),KIND,dense.imported().result().normalizedSha256(),List.of(101));return true;
        }));assertEquals("P0001",state(out));rollback(dense,outside);
        // All three receipts really retain positive original ordinal 2 and its own digest.
        // An actual selected stale or incomplete original is not a qualifying S06 witness.
        record Negative(boolean declared,int age,String reason){}
        for(var negative:List.of(new Negative(true,40,"FRESH_GSC_AI_PAGE_REPORT_REQUIRED"),
            new Negative(false,7,"GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE"),new Negative(true,0,"GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE"))){
            var n=fixture(SMALL,negative.declared(),negative.age());
            assertEquals(2,V071_JSON.readTree(n.receipt()).path("rows").get(1).path("ordinal").asInt());
            assertEquals(2,V071_JSON.readTree(n.receipt()).path("rows").get(1).path("impressions").asInt());
            var legitimate=plan(repo,n,List.of(RULE),selected(n));var nr=run(repo,n,legitimate);
            var outcome=repo.rules(ws1,n.project(),principal,nr.runId()).getFirst();
            assertEquals("NO_DATA",outcome.verdict());assertEquals(List.of(negative.reason()),outcome.reasonCodes());
            assertTrue(repo.evidence(ws1,n.project(),principal,nr.runId()).isEmpty());
            var freshPlan=plan(repo,n,List.of(RULE),selected(n));assertNotEquals(legitimate.planId(),freshPlan.planId());
            UUID forgedRun=UUID.randomUUID();
            var rejection=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(freshPlan,n.project(),forgedRun);
                evidence(n,forgedRun,SOURCE,n.imported().importId(),KIND,n.imported().result().normalizedSha256(),List.of(2));return true;
            }),negative.toString());
            assertEquals("P0001",state(rejection));rollback(n,forgedRun);
        }
        var deferred=plan(repo,f,List.of(RULE),selected(f));UUID incomplete=UUID.randomUUID();
        var failed=assertThrows(RuntimeException.class,()->in(ws1,()->{v070RawStart(deferred,f.project(),incomplete);evidence(f,incomplete,SOURCE,imported,KIND,digest,ords);return true;}));
        Throwable cause=failed;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
        var sql=assertInstanceOf(SQLException.class,cause);assertEquals("XX000",sql.getSQLState());assertTrue(sql.getMessage().contains("INVALID_STORED_RESULT"));rollback(f,incomplete);
        var mixed=plan(repo,f,List.of("A-16",RULE),selected(f));var mixedRun=run(repo,f,mixed);var mixedRows=repo.rules(ws1,f.project(),principal,mixedRun.runId());
        var legacy=mixedRows.stream().filter(x->"A-16".equals(x.ruleId())).findFirst().orElseThrow();assertEquals("PARTIAL",legacy.verdict());assertEquals(1,legacy.evidenceIds().size());
        var mixedEvidence=repo.evidence(ws1,f.project(),principal,mixedRun.runId());assertEquals(3,mixedEvidence.size());assertTrue(mixedEvidence.stream().anyMatch(x->"SUMMARY".equals(x.kind())));
        UUID wrong=UUID.randomUUID();var wrongPlan=plan(repo,f,List.of("A-16",RULE),selected(f));
        var wrongKind=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(wrongPlan,f.project(),wrong);evidence(f,wrong,SOURCE,imported,KIND,digest,List.of(2));
            result(f,wrong,"A-16",legacy.verdict(),legacy.reasonCodes(),legacy.missingSources(),v070RawIds(wrong),1,0,null);return true;
        }));assertEquals("P0001",state(wrongKind));rollback(f,wrong);
        // Lawful QUERY-only absence is not authorization to insert a PAGE from this project.
        var query=v070Import(new GscQueryImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource)),ws1,f.project(),f.config(),principal,LocalDate.now(PACIFIC).minusDays(7),90,SearchType.WEB,true,V070_SMALL_QUERY);
        var selections=List.of(new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",query));
        var absent=plan(repo,f,List.of("N-01",RULE),selections);var absentRun=run(repo,f,absent);var absentRule=repo.rules(ws1,f.project(),principal,absentRun.runId()).stream().filter(x->RULE.equals(x.ruleId())).findFirst().orElseThrow();
        assertEquals("NO_DATA",absentRule.verdict());assertEquals(List.of("OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED"),absentRule.reasonCodes());
        var unboundPlan=plan(repo,f,List.of("N-01",RULE),selections);assertNotEquals(absent.planId(),unboundPlan.planId());assertEquals(absent.sources(),unboundPlan.sources());
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE project_id=? AND plan_id=?",Integer.class,f.project(),unboundPlan.planId())));
        UUID unbound=UUID.randomUUID();var denied=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(unboundPlan,f.project(),unbound);evidence(f,unbound,SOURCE,imported,KIND,digest,List.of(2));return true;}));
        assertEquals("P0001",state(denied));rollback(f,unbound);
    }
    static void proof()throws Exception{
        assertEquals("stored-import-evaluator-v33",runtime.queryForObject("SELECT s6ak_prior_outer_revision(?,?::jsonb)",String.class,REV,"[\"S-06\"]"));
        assertEquals("stored-import-evaluator-v37",runtime.queryForObject("SELECT s6ak_prior_outer_revision(?,?::jsonb)",String.class,"stored-import-evaluator-v37","[\"S-06\"]"));
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(Objects.requireNonNull(owner.getDataSource())));
        record Check(String revision,String rules,String failure){}
        for(var test:List.of(new Check(REV,"[\"S-06\"]",null),new Check(REV,"[\"N-04\"]","s6ak_v34_required_rule"),
            new Check("stored-import-evaluator-v33","[\"N-04\",\"S-06\"]",null),new Check("stored-import-evaluator-v39","[\"S-06\"]","s6_stored_plan_evaluator_revision_check"))){
            Runnable probe=()->ownerTx.executeWithoutResult(status->{
                owner.execute("CREATE TEMP TABLE v076_plan_check_probe(evaluator_revision text NOT NULL,rule_ids jsonb NOT NULL,graph_policies jsonb NOT NULL,joint_policies jsonb,elmo_leader_policy jsonb) ON COMMIT DROP");
                var definitions=owner.queryForList("""
                    SELECT conname,pg_get_constraintdef(oid) AS definition FROM pg_constraint WHERE conrelid='public.s6_stored_plan'::regclass
                    AND conname IN ('s6_stored_plan_graph_policies_check','s6_stored_plan_evaluator_revision_check','s6_stored_plan_joint_revision_check','s6l_elmo_policy_revision','s6ag_v30_required_rule','s6ah_v31_required_rule','s6ai_v32_required_rule','s6aj_v33_required_rule','s6ak_v34_required_rule')
                    """);
                assertEquals(9,definitions.size());for(var d:definitions)owner.execute("ALTER TABLE v076_plan_check_probe ADD CONSTRAINT "+d.get("conname")+" "+d.get("definition"));
                owner.update("INSERT INTO v076_plan_check_probe VALUES(?,?::jsonb,'[]',NULL,NULL)",test.revision(),test.rules());
            });
            if(test.failure()==null)probe.run();else{var error=assertThrows(DataAccessException.class,probe::run,test.toString());assertEquals("23514",state(error));assertTrue(error.getMostSpecificCause().getMessage().contains(test.failure()));}
        }
        // Actual SQL selector extraction must agree with the exact Java predecessor on a broad
        // matrix before any source lookup; V34 projection remains a pure retain-first decision.
        var ruleset=List.of("A-16","M-X7","N-01","N-04","N-14","N-44");
        var sourceSet=List.of("GSC_PAGE_CSV","GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER","SERP_ADVANCED_OWNER");
        var vectors=V071_JSON.createArrayNode();var oracle=new ArrayList<Boolean>();
        var projections=V071_JSON.createArrayNode();var projectedOracle=new ArrayList<JsonNode>();
        for(int rm=1;rm<(1<<ruleset.size());rm++)for(int sm=1;sm<(1<<sourceSet.size());sm++){
            var rules=new ArrayList<String>();var sels=new ArrayList<StoredImportRepository.SourceSelection>();
            for(int i=0;i<ruleset.size();i++)if((rm&(1<<i))!=0)rules.add(ruleset.get(i));
            for(int i=0;i<sourceSet.size();i++)if((sm&(1<<i))!=0)sels.add(new StoredImportRepository.SourceSelection(sourceSet.get(i),new UUID(0,i+1)));
            var vector=vectors.addObject();vector.set("rules",V071_JSON.valueToTree(rules));vector.set("sources",V071_JSON.valueToTree(sels));
            boolean prior=oldPriorForMatrix(rules,sels);
            assertEquals(prior,StoredImportEvaluator.aiPagePriorSelectionsAllowed(rules,sels));
            oracle.add(prior);
            var active=new ArrayList<>(rules);active.add(RULE);Collections.sort(active);
            var dropped=sels.stream().filter(x->!SOURCE.equals(x.source())).toList();
            List<StoredImportRepository.SourceSelection> expected=prior?sels:dropped.size()!=sels.size()&&oldPriorForMatrix(rules,dropped)?dropped:null;
            assertEquals(expected!=null,StoredImportEvaluator.aiPageSelectionsAllowed(active,sels));
            if(expected!=null){
                assertEquals(expected,StoredImportEvaluator.aiPageResidualSelections(active,sels));
                var pv=projections.addObject();pv.set("rules",V071_JSON.valueToTree(active));pv.set("sources",V071_JSON.valueToTree(sels));
                projectedOracle.add(V071_JSON.valueToTree(expected));
            }
        }
        assertEquals(oracle,runtime.queryForList("""
            SELECT s6ak_prior_selections_allowed(j->'rules',j->'sources') FROM jsonb_array_elements(?::jsonb) WITH ORDINALITY t(j,n) ORDER BY n
            """,Boolean.class,vectors.toString()));
        var actualProjected=runtime.queryForList("""
            SELECT s6ak_residual_sources('stored-import-evaluator-v34',j->'rules',j->'sources')::text
            FROM jsonb_array_elements(?::jsonb) WITH ORDINALITY t(j,n) ORDER BY n
            """,String.class,projections.toString());
        assertEquals(projectedOracle.size(),actualProjected.size());for(int i=0;i<actualProjected.size();i++)assertEquals(projectedOracle.get(i),V071_JSON.readTree(actualProjected.get(i)));
        assertEquals("[]",runtime.queryForObject("SELECT s6ak_residual_sources('stored-import-evaluator-v34','[\"S-06\"]'::jsonb,?::jsonb)::text",String.class,
            V071_JSON.valueToTree(List.of(new StoredImportRepository.SourceSelection(SOURCE,UUID.randomUUID()))).toString()));
        chronology();
        var f=fixture(SMALL,true,7);var repo=repo();var p=plan(repo,f,List.of("A-16",RULE),selected(f));assertEquals(REV,p.evaluatorRevision());
        var query=v070Import(new GscQueryImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource)),ws1,f.project(),f.config(),principal,LocalDate.now(PACIFIC).minusDays(7),90,SearchType.WEB,true,V070_SMALL_QUERY);
        List<StoredImportRepository.SourceSelection> both=List.of(new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",query),selected(f).getFirst());
        var projected=plan(repo,f,List.of("N-01",RULE),both);assertEquals(2,projected.sources().size());
        var valid=run(repo,f,projected);assertEquals(2,repo.rules(ws1,f.project(),principal,valid.runId()).stream().filter(x->"PARTIAL".equals(x.verdict())).count());
        for(String patch:List.of("{\"workspace_id\":\""+ws2+"\"}","{\"rule_ids\":[\"A-16\"]}","{\"sources\":[]}")){
            var wrong=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("""
                SELECT s6ak_bound_page(jsonb_populate_record(p,?::jsonb))::text FROM s6_stored_plan p WHERE p.id=?
                """,String.class,patch,p.planId())));assertEquals("XX000",state(wrong));
        }
        // Real immutable owner fixture temporarily corrupted, then restored. Full explicit PAGE proof
        // is mandatory even after its selection was projected away from the old N01 view.
        UUID preview=f.imported().previewId();
        var altered=(ObjectNode)V071_JSON.readTree(f.receipt());((ObjectNode)altered.path("rows").get(1)).put("impressions",3);
        owner.execute("ALTER TABLE s3_gsc_page_preview DISABLE TRIGGER USER");
        try{assertEquals(1,v071Owner(()->owner.update("UPDATE s3_gsc_page_preview SET receipt=?::jsonb WHERE id=?",altered.toString(),preview)));}
        finally{owner.execute("ALTER TABLE s3_gsc_page_preview ENABLE TRIGGER USER");}
        try{
            var bad=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE p.id=?",Boolean.class,projected.planId())));
            assertEquals("XX000",state(bad));assertTrue(bad.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
            assertThrows(RuntimeException.class,()->repo.getRun(ws1,f.project(),principal,valid.runId()));
            assertThrows(RuntimeException.class,()->repo.createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",List.of("N-01",RULE),both,30,List.of()));
        }finally{
            owner.execute("ALTER TABLE s3_gsc_page_preview DISABLE TRIGGER USER");
            try{assertEquals(1,v071Owner(()->owner.update("UPDATE s3_gsc_page_preview SET receipt=?::jsonb WHERE id=?",f.receipt(),preview)));}
            finally{owner.execute("ALTER TABLE s3_gsc_page_preview ENABLE TRIGGER USER");}
        }
        // The V018 normalized digest does not contain receipt.importId. Re-seal the
        // exact preview and terminal request with a different receipt preview identity,
        // so neither the normalized digest nor either link hash can reject first.
        resealedIdentityFault(f,projected,valid,both);
        var foreign=fixture(SMALL,true,7);
        Instant planAt=projected.createdAt();
        assertSourceFault(ws1,f.project(),f.config(),UUID.randomUUID(),planAt,true,"P0002");
        assertSourceFault(ws1,f.project(),f.config(),foreign.imported().importId(),planAt,true,"P0002");
        assertSourceFault(ws1,f.project(),f.config(),query,planAt,true,"P0002");
        assertSourceFault(ws1,f.project(),UUID.randomUUID(),f.imported().importId(),planAt,true,"P0002");
        assertSourceFault(ws2,f.project(),f.config(),f.imported().importId(),planAt,true,"P0002");
        assertSourceFault(ws1,f.project(),UUID.randomUUID(),f.imported().importId(),planAt,false,"XX000");
        assertSourceFault(ws1,f.project(),f.config(),UUID.randomUUID(),planAt,false,"XX000");
        // Both independently sealed linkage values and the actual terminal timestamp
        // are checked. The latter is not part of request_sha256, but frozen plan proof
        // must detect changed actual source data.
        UUID terminal=f.imported().importId();
        var originalLink=in(ws1,()->runtime.queryForMap("SELECT preview_hash,request_sha256,created_at FROM s3_gsc_page_import WHERE id=?",terminal));
        for(String patch:List.of("preview_hash='"+HASH+"'","request_sha256='"+HASH+"'","created_at=created_at+interval '1 microsecond'")){
            owner.execute("ALTER TABLE s3_gsc_page_import DISABLE TRIGGER USER");
            try{assertEquals(1,v071Owner(()->owner.update("UPDATE s3_gsc_page_import SET "+patch+" WHERE id=?",terminal)));}
            finally{owner.execute("ALTER TABLE s3_gsc_page_import ENABLE TRIGGER USER");}
            try{
                if(patch.startsWith("created_at=")){
                    var adjusted=V071_JSON.readTree(in(ws1,()->runtime.queryForObject("SELECT s6ak_gsc_ai_source_data(?,?,?,?,?::timestamptz,30,true)::text",
                        String.class,ws1,f.project(),f.config(),terminal,projected.createdAt().toString())));
                    assertEquals(f.imported().result().normalizedSha256(),adjusted.path("source").path("normalizedSha256").asText());
                    assertNotEquals(f.imported().createdAt(),Instant.parse(adjusted.path("source").path("importedAt").asText()));
                }
                var invalid=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE p.id=?",Boolean.class,projected.planId())));
                assertEquals("XX000",state(invalid));assertThrows(RuntimeException.class,()->repo.getRun(ws1,f.project(),principal,valid.runId()));
            }finally{
                owner.execute("ALTER TABLE s3_gsc_page_import DISABLE TRIGGER USER");
                try{assertEquals(1,v071Owner(()->owner.update("UPDATE s3_gsc_page_import SET preview_hash=?,request_sha256=?,created_at=? WHERE id=?",originalLink.get("preview_hash"),originalLink.get("request_sha256"),originalLink.get("created_at"),terminal)));}
                finally{owner.execute("ALTER TABLE s3_gsc_page_import ENABLE TRIGGER USER");}
            }
        }
        assertEquals(valid,repo.getRun(ws1,f.project(),principal,valid.runId()));
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.project(),valid.runId())));
        UUID replacementConfig=UUID.randomUUID();
        in(ws1,()->{
            runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,2,'{\"siteUrl\":\"https://example.org/\"}')",ws1,f.project(),replacementConfig);
            runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",replacementConfig,ws1,f.project());return true;
        });
        assertSourceFault(ws1,f.project(),f.config(),terminal,Instant.now(),true,"P0002");
        assertSourceFault(ws1,f.project(),replacementConfig,terminal,Instant.now(),true,"P0002");
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.project(),valid.runId())));
        assertEquals(valid,repo.getRun(ws1,f.project(),principal,valid.runId()));
    }
    private static void assertSourceFault(UUID w,UUID p,UUID cfg,UUID id,Instant planAt,boolean strict,String expected)throws Exception{
        var err=assertThrows(DataAccessException.class,()->in(w,()->runtime.queryForObject(
            "SELECT s6ak_gsc_ai_source_data(?,?,?,?,?::timestamptz,30,?)::text",String.class,w,p,cfg,id,planAt.toString(),strict)));
        assertEquals(expected,state(err));
        if("P0002".equals(expected))assertTrue(err.getMostSpecificCause().getMessage().contains("SOURCE_IMPORT_UNAVAILABLE"));
        if("XX000".equals(expected)){String message=err.getMostSpecificCause().getMessage();
            assertTrue(message.contains("INVALID_STORED_SOURCE"));assertFalse(message.contains("https://example.com/"));assertFalse(message.contains(id.toString()));}
    }
    private static void resealedIdentityFault(Fixture f,StoredImportRepository.Plan p,StoredImportRepository.Run run,
        List<StoredImportRepository.SourceSelection> selected)throws Exception{
        UUID preview=f.imported().previewId(),terminal=f.imported().importId();
        var original=in(ws1,()->runtime.queryForMap("SELECT preview_hash,request_sha256 FROM s3_gsc_page_import WHERE id=?",terminal));
        var forged=(ObjectNode)V071_JSON.readTree(f.receipt());forged.put("importId",terminal.toString());
        assertNotEquals(preview,terminal);
        assertEquals(f.imported().result().normalizedSha256(),in(ws1,()->runtime.queryForObject(
            "SELECT s3f_normalized_digest(?::jsonb,'example.com')",String.class,forged.toString())));
        owner.execute("ALTER TABLE s3_gsc_page_preview DISABLE TRIGGER USER");
        owner.execute("ALTER TABLE s3_gsc_page_import DISABLE TRIGGER USER");
        try{
            v071Owner(()->{
                assertEquals(1,owner.update("UPDATE s3_gsc_page_preview SET receipt=?::jsonb WHERE id=?",forged.toString(),preview));
                String hash=owner.queryForObject("""
                    SELECT encode(sha256(convert_to(jsonb_build_object('workspaceId',workspace_id,'projectId',project_id,'previewId',id,'createdBy',created_by,
                    'configVersionId',config_version_id,'expectedDomain',expected_domain,'createdEpoch',extract(epoch FROM created_at),
                    'expiresEpoch',extract(epoch FROM expires_at),'receipt',receipt)::text,'UTF8')),'hex') FROM s3_gsc_page_preview WHERE id=?
                    """,String.class,preview);
                assertNotEquals(original.get("preview_hash"),hash);
                assertEquals(1,owner.update("UPDATE s3_gsc_page_preview SET preview_hash=? WHERE id=?",hash,preview));
                assertEquals(1,owner.update("""
                    UPDATE s3_gsc_page_import SET preview_hash=?,
                    request_sha256=encode(sha256(convert_to(jsonb_build_object('previewId',preview_id,'previewHash',?::text,'confirmOwnerUpload',true)::text,'UTF8')),'hex') WHERE id=?
                    """,hash,hash,terminal));return true;
            });
            assertSourceFault(ws1,f.project(),f.config(),terminal,Instant.now(),true,"XX000");
            assertSourceFault(ws1,f.project(),f.config(),terminal,p.createdAt(),false,"XX000");
            var bad=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject(
                "SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE p.id=?",Boolean.class,p.planId())));
            assertEquals("XX000",state(bad));assertTrue(bad.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
            assertThrows(RuntimeException.class,()->repo().getRun(ws1,f.project(),principal,run.runId()));
            assertThrows(RuntimeException.class,()->repo().createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",List.of("N-01",RULE),selected,30,List.of()));
        }finally{
            try{v071Owner(()->{
                assertEquals(1,owner.update("UPDATE s3_gsc_page_import SET preview_hash=?,request_sha256=? WHERE id=?",original.get("preview_hash"),original.get("request_sha256"),terminal));
                assertEquals(1,owner.update("UPDATE s3_gsc_page_preview SET receipt=?::jsonb,preview_hash=? WHERE id=?",f.receipt(),original.get("preview_hash"),preview));return true;
            });}finally{owner.execute("ALTER TABLE s3_gsc_page_import ENABLE TRIGGER USER");owner.execute("ALTER TABLE s3_gsc_page_preview ENABLE TRIGGER USER");}
        }
        assertEquals(run,repo().getRun(ws1,f.project(),principal,run.runId()));
    }

    private static boolean oldPriorForMatrix(List<String> r,List<StoredImportRepository.SourceSelection> s){
        // Matrix universe deliberately limited to exact generic PAGE/QUERY and two
        // old SERP families; old service source exclusions and old evaluator family
        // methods supply independent predecessor semantics, not the new V34 helper.
        boolean corpus=r.contains("N-14"),feature=r.contains("N-04"),legacy=r.contains("N-44");
        if(!corpus&&s.stream().anyMatch(x->"SERP_ADVANCED_CORPUS_OWNER".equals(x.source())))return false;
        if(!feature&&!legacy&&s.stream().anyMatch(x->"SERP_ADVANCED_OWNER".equals(x.source())))return false;
        if(feature)return StoredImportEvaluator.featureSelectionsAllowed(r,s);
        if(corpus)return StoredImportEvaluator.hostSelectionsAllowed(r,s);
        if(r.contains("N-01"))return StoredImportEvaluator.collectionSelectionsAllowed(r,s);
        if(legacy)return StoredImportEvaluator.serpSelectionsAllowed(StoredImportEvaluator.REVISION_V14,r,s);
        return !s.isEmpty()&&s.stream().allMatch(x->Set.of("GSC_PAGE_CSV","GSC_QUERY_CSV").contains(x.source()));
    }
    private static void chronology()throws Exception{
        var f=fixture(SMALL,true,7);UUID preview=f.imported().previewId(),id=f.imported().importId();
        // Historical compatibility probe only, not a way to acquire an original or
        // modify a timed fixture. Start with a genuine original, reconstruct narrowly
        // feasible midnight/expiry-crossing immutable envelopes in the disposable
        // owner-controlled database, recomputing exact previous seals, then restore.
        var before=in(ws1,()->runtime.queryForMap("""
            SELECT p.created_at AS preview_created,p.expires_at,p.preview_hash,p.receipt::text AS receipt,
            i.created_at AS terminal_created,i.request_sha256
            FROM s3_gsc_page_preview p JOIN s3_gsc_page_import i ON
            (p.workspace_id,p.project_id,p.id)=(i.workspace_id,i.project_id,i.preview_id)
            WHERE p.id=? AND i.id=?
            """,preview,id));
        Instant midnight=LocalDate.now(PACIFIC).minusDays(1).atStartOfDay(PACIFIC).toInstant();
        Instant parsed=midnight.minusSeconds(1),created=midnight.plusSeconds(5),expiry=created.plusSeconds(900),terminal=expiry.plusNanos(1000);
        var q=(ObjectNode)V071_JSON.readTree(f.receipt());q.put("parsedAt",parsed.toString());
        owner.execute("ALTER TABLE s3_gsc_page_preview DISABLE TRIGGER USER");
        owner.execute("ALTER TABLE s3_gsc_page_import DISABLE TRIGGER USER");
        try{
            v071Owner(()->{
                assertEquals(1,owner.update("""
                    UPDATE s3_gsc_page_preview SET receipt=?::jsonb,created_at=?::timestamptz,expires_at=?::timestamptz WHERE id=?
                    """,q.toString(),created.toString(),expiry.toString(),preview));
                String hash=owner.queryForObject("""
                    SELECT encode(sha256(convert_to(jsonb_build_object('workspaceId',workspace_id,'projectId',project_id,'previewId',id,'createdBy',created_by,
                    'configVersionId',config_version_id,'expectedDomain',expected_domain,'createdEpoch',extract(epoch FROM created_at),
                    'expiresEpoch',extract(epoch FROM expires_at),'receipt',receipt)::text,'UTF8')),'hex') FROM s3_gsc_page_preview WHERE id=?
                    """,String.class,preview);
                assertEquals(1,owner.update("UPDATE s3_gsc_page_preview SET preview_hash=? WHERE id=?",hash,preview));
                assertEquals(1,owner.update("""
                    UPDATE s3_gsc_page_import SET preview_hash=?,created_at=?::timestamptz,
                    request_sha256=encode(sha256(convert_to(jsonb_build_object('previewId',preview_id,'previewHash',?::text,'confirmOwnerUpload',true)::text,'UTF8')),'hex') WHERE id=?
                    """,hash,terminal.toString(),hash,id));return true;
            });
            var data=V071_JSON.readTree(in(ws1,()->runtime.queryForObject("SELECT s6ak_gsc_ai_source_data(?,?,?,?,?::timestamptz,30,true)::text",
                String.class,ws1,f.project(),f.config(),id,terminal.plusSeconds(1).toString())));
            assertEquals(terminal,Instant.parse(data.path("source").path("importedAt").asText()));
            assertEquals("FRESH",data.path("source").path("freshness").asText());
            assertEquals(parsed,Instant.parse(data.path("receipt").path("parsedAt").asText()));
        }finally{
            try{v071Owner(()->{
                assertEquals(1,owner.update("UPDATE s3_gsc_page_import SET preview_hash=?,created_at=?,request_sha256=? WHERE id=?",before.get("preview_hash"),before.get("terminal_created"),before.get("request_sha256"),id));
                assertEquals(1,owner.update("UPDATE s3_gsc_page_preview SET receipt=?::jsonb,created_at=?,expires_at=?,preview_hash=? WHERE id=?",before.get("receipt"),before.get("preview_created"),before.get("expires_at"),before.get("preview_hash"),preview));return true;
            });}finally{owner.execute("ALTER TABLE s3_gsc_page_import ENABLE TRIGGER USER");owner.execute("ALTER TABLE s3_gsc_page_preview ENABLE TRIGGER USER");}
        }
        var original=repo().createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",List.of(RULE),selected(f),30,List.of());
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE p.id=?",Boolean.class,original.planId())));
    }
    static void compact()throws Exception{
        var f=fixture(SMALL,true,7);var end=f.imported().result().declared().endDate().plusDays(1).atStartOfDay(PACIFIC).toInstant();
        String q="SELECT s6ak_ai_page_rows(?::jsonb,?::timestamptz,?::timestamptz,30,?::int)::text";
        String at=end.plusSeconds(30*86400L).toString(),late=end.plusSeconds(30*86400L).plusNanos(1000).toString(),imported=f.imported().createdAt().toString();
        var all=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),imported,at,null)));
        assertEquals(2,all.path("matched").asInt());assertEquals(2,all.path("rows").size());assertEquals(2,all.path("rows").get(0).path("pageOrdinal").asInt());assertEquals(4,all.path("rows").get(1).path("pageOrdinal").asInt());
        for(var e:all.path("rows")){assertEquals(7,e.size());assertEquals(end.toString(),e.path("reportEndAt").asText());}
        assertEquals(0,V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),imported,late,null))).path("rows").size());
        for(int ordinal:List.of(1,3,5,1000))assertEquals(0,V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),imported,at,ordinal))).path("rows").size());
        for(int i=0;i<2;i++){int ordinal=all.path("rows").get(i).path("pageOrdinal").asInt();var one=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),imported,at,ordinal)));assertEquals(1,one.path("rows").size());assertEquals(all.path("rows").get(i),one.path("rows").get(0));}
        for(int ordinal:List.of(0,1001)){var error=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),imported,at,ordinal)));assertEquals("XX000",state(error));}
        var dense=new StringBuilder(HEAD);for(int i=1;i<=101;i++)dense.append("https://example.com/positive-").append(i).append(",1,2,50%\n");
        var d=fixture(dense.toString(),true,7);var current=Instant.now().plusSeconds(1).toString();
        var cap=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,d.receipt(),d.imported().createdAt().toString(),current,null)));
        assertEquals(101,cap.path("matched").asInt());assertEquals(100,cap.path("rows").size());
        assertEquals(0,V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,d.receipt(),d.imported().createdAt().toString(),current,101))).path("rows").size());
    }
}
