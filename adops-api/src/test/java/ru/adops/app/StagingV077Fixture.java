package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.gsc.GscPageCsvParser;
import ru.adops.app.connector.gsc.SearchConsoleConnector.Scope;
import ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;

/** V077 native original proofs, real restricted role/commit, and pre-V077 archive. */
final class StagingV077Fixture {
    private StagingV077Fixture(){}
    private static final String RULE="F-09",REV="stored-import-evaluator-v35",PAGE="GSC_PAGE_CSV",OPEN="OPENSEO",
        G="GSC_F09_PAGE_ROW",O="OPENSEO_F09_PAGE_ROW",POS="RETAINED_F09_PAGE_PAIRS";
    private static final List<String> MISSING=List.of("CONTENT_GAP_INSPECTION","CONTROLLED_PERIOD_COMPARISON",
        "GA4_ORGANIC_LANDING_KEY_EVENTS","INDEPENDENT_GSC_VERIFICATION","INTENT_ALIGNMENT_EVIDENCE","LIVE_INTEGRATION_VERIFICATION","URL_VARIANT_REVIEW");
    private static final ZoneId PT=ZoneId.of("America/Los_Angeles");
    private static final UUID archiveProject=UUID.randomUUID(),archiveConfig=UUID.randomUUID(),archivePlan=UUID.randomUUID(),archiveRun=UUID.randomUUID();
    private static final String archiveKey=UUID.randomUUID().toString();
    private static String archiveHash;private static List<String> rawArchive;
    private static GscPageImportRepository.Import upload(org.springframework.jdbc.core.JdbcTemplate db,DataSource ds,UUID ws,UUID p,UUID cfg,String actor,boolean ai,String csv,int age){
        var end=LocalDate.now(PT).minusDays(age);
        var meta=new GscPageCsvParser.Metadata("sc-domain:example.com",end.minusDays(2),end,SearchType.WEB,ai?Scope.GENERATIVE_AI:Scope.OVERALL,true,null,null,null,true,
            GscPageCsvParser.CsvLocale.EN,GscPageCsvParser.Delimiter.COMMA,GscPageCsvParser.Decimal.DOT,GscPageCsvParser.CtrFormat.PERCENT_SUFFIX,new GscPageCsvParser.Mapping(0,1,2,3,ai?null:4));
        var parsed=new GscPageCsvParser(new GscPageCsvParser.Binding(ws,p,cfg,"example.com"),Clock.systemUTC()).parse(UUID.randomUUID(),meta,csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var imports=new GscPageImportRepository(db,V071_JSON,new DataSourceTransactionManager(ds));
        var preview=imports.preview(ws,p,actor,cfg,"example.com",parsed);
        var result=imports.confirm(ws,p,actor,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());
        assertEquals(parsed.normalizedSha256(),result.result().normalizedSha256());return result;
    }
    private static List<String> archivedRaw(org.springframework.jdbc.core.JdbcTemplate db){
        return List.of(
            db.queryForObject("SELECT (to_jsonb(p)-'n09_policy')::text FROM s6_stored_plan p WHERE id=?",String.class,archivePlan),
            db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,archiveRun),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(e) ORDER BY id)::text FROM s6_stored_evidence e WHERE run_id=?",String.class,archiveRun),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,archiveRun));
    }
    static void seed(DataSource ds)throws Exception{
        var t=new TransactionTemplate(new DataSourceTransactionManager(ds));
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V077 synthetic V34");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);
        });
        var imported=upload(owner,ds,oldWs,archiveProject,archiveConfig,oldActor,true,"URL,Clicks,Impressions,CTR\nhttps://example.com/f09/archive,0,1,0%\n",7);
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected="[{\"source\":\"GSC_PAGE_CSV\",\"importId\":\""+imported.importId()+"\"}]";
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"F-09\",\"S-06\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
            assertEquals("stored-import-evaluator-v34",owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivePlan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",
                oldWs,archiveProject,archiveRun,archivePlan,oldActor,archiveHash,archiveKey,HASH);
            assertEquals(1,owner.update("""
                INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
                SELECT ?,?,?,gen_random_uuid(),j->>'source',(j->>'importId')::uuid,(SELECT src->>'normalizedSha256' FROM jsonb_array_elements(p.sources) src WHERE src->>'source'=j->>'source'),j->>'kind',(j->>'ordinal')::int
                FROM s6_stored_plan p CROSS JOIN LATERAL jsonb_array_elements(s6ak_expected(p)->'refs') j WHERE p.id=?
                """,oldWs,archiveProject,archiveRun,archivePlan));
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                SELECT ?,?,?,'S-06','2026-12-23-v1','COMPLETED',q->>'verdict',false,q->'reasonCodes',q->'missingSources',
                (SELECT jsonb_agg(e.id ORDER BY ids.ord) FROM jsonb_array_elements(q->'refs') WITH ORDINALITY ids(j,ord) JOIN s6_stored_evidence e ON e.run_id=? AND e.kind=ids.j->>'kind' AND e.source=ids.j->>'source' AND e.ordinal=(ids.j->>'ordinal')::int),
                (q->>'matched')::int,(q->>'omitted')::int FROM s6_stored_plan p CROSS JOIN LATERAL (SELECT s6ak_expected(p) AS q) x WHERE p.id=?
                """,oldWs,archiveProject,archiveRun,archiveRun,archivePlan);
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'F-09','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun);
            rawArchive=archivedRaw(owner);
        });
    }
    static void archive(){
        var repo=repo();assertEquals(rawArchive,in(oldWs,()->archivedRaw(runtime)));
        var p=repo.getPlan(oldWs,archiveProject,oldActor,archivePlan);
        assertEquals("stored-import-evaluator-v34",p.evaluatorRevision());assertEquals(archiveHash,p.planHash());
        assertEquals(List.of(RULE),p.unsupportedRuleIds());assertEquals(List.of("S-06"),p.supportedRuleIds());
        var run=repo.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=repo.rules(oldWs,archiveProject,oldActor,archiveRun);
        var old=rows.stream().filter(x->"S-06".equals(x.ruleId())).findFirst().orElseThrow();assertEquals("PARTIAL",old.verdict());assertEquals(1,old.matchedEvidenceCount());
        var skipped=rows.stream().filter(x->RULE.equals(x.ruleId())).findFirst().orElseThrow();assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());
        assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());assertTrue(skipped.evidenceIds().isEmpty());assertTrue(skipped.missingSources().isEmpty());assertEquals(0,skipped.matchedEvidenceCount());
        var ev=repo.evidence(oldWs,archiveProject,oldActor,archiveRun);assertEquals(1,ev.size());assertEquals("GSC_AI_PAGE_ROW",ev.getFirst().kind());assertNull(ev.getFirst().gscF09PageRow());assertNull(ev.getFirst().openSeoF09PageRow());
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,repo.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V34 replay cannot upgrade");}));
        assertEquals(rawArchive,in(oldWs,()->archivedRaw(runtime)));
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals(9,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6al_%'",Integer.class));
        assertEquals(9,runtime.queryForObject("""
            SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace JOIN pg_roles r ON r.oid=p.proowner
            WHERE n.nspname='public' AND p.proname LIKE 's6al_%' AND r.rolname='adops_owner' AND NOT p.prosecdef
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            """,Integer.class));
        String fn="s6al_pair_rows(jsonb,jsonb,timestamptz,timestamptz,timestamptz,int,text,int)";
        for(var probe:List.of(
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),
            List.of("GRANT EXECUTE ON FUNCTION s6al_expected(s6_stored_plan) TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION s6al_expected(s6_stored_plan) FROM adops_runtime"),
            List.of("REVOKE EXECUTE ON FUNCTION s6al_expected(s6_stored_plan) FROM adops_runtime","GRANT EXECUTE ON FUNCTION s6al_expected(s6_stored_plan) TO adops_runtime"),
            List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){
            owner.execute(probe.get(0));try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}
            finally{owner.execute(probe.get(1));}
        }
        guard.verify();
        owner.execute("CREATE FUNCTION s6al_pair_rows(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");
        try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}
        finally{owner.execute("DROP FUNCTION s6al_pair_rows(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='077'");
        try{assertThrows(IllegalStateException.class,guard::verify);}
        finally{owner.update("UPDATE flyway_schema_history SET version='077' WHERE version='999'");}
        guard.verify();
    }
    private record Fixture(UUID p,UUID cfg,GscPageImportRepository.Import page,String pageReceipt,F09NativeFixture.Original open){}
    private static Fixture fixture()throws Exception{
        UUID p=UUID.randomUUID(),cfg=UUID.randomUUID();
        in(ws1,()->{
            runtime.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",ws1,p,"Synthetic V077 role proof");
            runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",ws1,p,cfg);
            runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",cfg,ws1,p);return true;
        });
        var page=upload(runtime,runtimeSource,ws1,p,cfg,principal,false,F09NativeFixture.SMALL,7);
        var r=in(ws1,()->runtime.queryForObject("SELECT receipt::text FROM s3_gsc_page_preview WHERE id=?",String.class,page.previewId()));
        var open=F09NativeFixture.importOpen(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource),ws1,p,cfg,principal,false,null,Instant.now().minusSeconds(3600).truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        return new Fixture(p,cfg,page,r,open);
    }
    private static StoredImportRepository repo(){return new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));}
    private static List<StoredImportRepository.SourceSelection> selected(Fixture f){return List.of(new StoredImportRepository.SourceSelection(PAGE,f.page().importId()),new StoredImportRepository.SourceSelection(OPEN,f.open().id()));}
    private static StoredImportRepository.Plan plan(StoredImportRepository repo,Fixture f,List<String> rules,List<StoredImportRepository.SourceSelection> sels){
        var p=repo.createPlan(ws1,f.p(),principal,f.cfg(),"2026-12-23-v1",rules,sels,30,List.of());
        assertEquals(REV,p.evaluatorRevision());assertTrue(p.supportedRuleIds().contains(RULE));return p;
    }
    private static StoredImportRepository.Run run(StoredImportRepository repo,Fixture f,StoredImportRepository.Plan p){
        return repo.launch(ws1,f.p(),principal,p.planId(),p.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);
    }
    private static UUID evidence(Fixture f,UUID run,String source,UUID imported,String kind,String sha,int ord){
        var id=UUID.randomUUID();assertEquals(1,runtime.update("""
            INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
            VALUES(?,?,?,?,?,?,?,?,?)
            """,ws1,f.p(),run,id,source,imported,sha,kind,ord));return id;
    }
    private static List<UUID> rawPairs(Fixture f,UUID run){
        return List.of(evidence(f,run,PAGE,f.page().importId(),G,f.page().result().normalizedSha256(),1),
            evidence(f,run,OPEN,f.open().id(),O,f.open().digest(),2),
            evidence(f,run,PAGE,f.page().importId(),G,f.page().result().normalizedSha256(),4),
            evidence(f,run,OPEN,f.open().id(),O,f.open().digest(),1));
    }
    private static void result(Fixture f,UUID run,String verdict,List<String> reasons,List<UUID> ids,int matched,int omitted){
        assertEquals(1,runtime.update("""
            INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
            VALUES(?,?,?,'F-09','2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,?)
            """,ws1,f.p(),run,verdict,V071_JSON.valueToTree(reasons).toString(),V071_JSON.valueToTree(MISSING).toString(),V071_JSON.valueToTree(ids).toString(),matched,omitted));
    }
    private static void rollback(Fixture f,UUID run){
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE project_id=? AND id=?",Integer.class,f.p(),run)));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE project_id=? AND run_id=?",Integer.class,f.p(),run)));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE project_id=? AND run_id=?",Integer.class,f.p(),run)));
    }
    static void raw()throws Exception{
        var f=fixture();var repo=repo();var positive=plan(repo,f,List.of(RULE),selected(f));var genuine=run(repo,f,positive);
        var row=repo.rules(ws1,f.p(),principal,genuine.runId()).getFirst();assertEquals("PARTIAL",row.verdict());assertEquals(4,row.matchedEvidenceCount());assertEquals(MISSING,row.missingSources());assertEquals(List.of(POS),row.reasonCodes());
        var byId=new HashMap<UUID,StoredImportRepository.Evidence>();for(var e:repo.evidence(ws1,f.p(),principal,genuine.runId()))assertNull(byId.put(e.evidenceId(),e));
        var ordered=row.evidenceIds().stream().map(byId::get).toList();assertEquals(List.of(1,2,4,1),ordered.stream().map(StoredImportRepository.Evidence::ordinal).toList());assertEquals(List.of(G,O,G,O),ordered.stream().map(StoredImportRepository.Evidence::kind).toList());
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.p(),genuine.runId())));
        for(String forged:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_SHA","ZERO","OVER","GAP","AMBIGUOUS_OPEN","OLD_KIND","ORDER","ODD","COUNT","DUPLICATE","ORPHAN","WRONG_REASON","PASS","FAIL","FOREIGN_RUN")){
            var p=plan(repo,f,List.of(RULE),selected(f));UUID raw=UUID.randomUUID();
            var fail=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(p,f.p(),raw);
                if(Set.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_SHA","ZERO","OVER","GAP","OLD_KIND","AMBIGUOUS_OPEN").contains(forged)){
                    boolean open=forged.equals("AMBIGUOUS_OPEN");
                    evidence(f,raw,open||forged.equals("WRONG_SOURCE")?OPEN:PAGE,open?f.open().id():forged.equals("WRONG_IMPORT")?UUID.randomUUID():f.page().importId(),
                        open?O:forged.equals("OLD_KIND")?"PAGE":G,open?f.open().digest():forged.equals("WRONG_SHA")?HASH:f.page().result().normalizedSha256(),
                        open?4:forged.equals("ZERO")?0:forged.equals("OVER")?1001:forged.equals("GAP")?2:1);return true;
                }
                var ids=new ArrayList<>(rawPairs(f,raw));
                if(forged.equals("ORDER"))Collections.swap(ids,1,3);
                if(forged.equals("DUPLICATE"))ids.set(1,ids.getFirst());
                if(forged.equals("ORPHAN")||forged.equals("ODD"))ids.removeLast();
                if(forged.equals("FOREIGN_RUN"))ids=new ArrayList<>(row.evidenceIds());
                result(f,raw,forged.equals("PASS")?"PASS":forged.equals("FAIL")?"FAIL":"PARTIAL",forged.equals("WRONG_REASON")?List.of("RULE_UNSUPPORTED"):List.of(POS),ids,
                    forged.equals("COUNT")?6:forged.equals("ODD")?3:4,forged.equals("COUNT")?2:forged.equals("ORPHAN")?1:0);
                return true;
            }),forged);
            assertEquals("P0001",state(fail),forged);rollback(f,raw);
        }
        // New pair kinds remain forbidden on an actual V34 plan even if the same PAGE is selected.
        var old=repo.createPlan(ws1,f.p(),principal,f.cfg(),"2026-12-23-v1",List.of("S-06"),List.of(selected(f).getFirst()),30,List.of());
        assertEquals("stored-import-evaluator-v34",old.evaluatorRevision());UUID oldRun=UUID.randomUUID();
        var oldDenied=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(old,f.p(),oldRun);evidence(f,oldRun,PAGE,f.page().importId(),G,f.page().result().normalizedSha256(),1);return true;
        }));assertEquals("P0001",state(oldDenied));rollback(f,oldRun);
        var deferred=plan(repo,f,List.of(RULE),selected(f));UUID raw=UUID.randomUUID();
        var failed=assertThrows(RuntimeException.class,()->in(ws1,()->{v070RawStart(deferred,f.p(),raw);rawPairs(f,raw);return true;}));
        Throwable cause=failed;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
        assertEquals("XX000",assertInstanceOf(SQLException.class,cause).getSQLState());assertTrue(cause.getMessage().contains("INVALID_STORED_RESULT"));rollback(f,raw);
    }
    private static String pairRows(Fixture f,StoredImportRepository.Plan p,Instant at,String kind,Integer ordinal){
        return pairRows(p,at,kind,ordinal,f.pageReceipt(),f.open().receipt().toString());
    }
    private static String pairRows(StoredImportRepository.Plan p,Instant at,String kind,Integer ordinal,String pageReceipt,String openReceipt){
        var page=p.sources().stream().filter(x->PAGE.equals(x.source())).findFirst().orElseThrow();
        var open=p.sources().stream().filter(x->OPEN.equals(x.source())).findFirst().orElseThrow();
        return in(ws1,()->runtime.queryForObject("SELECT s6al_pair_rows(?::jsonb,?::jsonb,?::timestamptz,?::timestamptz,?::timestamptz,30,?::text,?::int)::text",String.class,
            pageReceipt,openReceipt,page.importedAt().toString(),open.importedAt().toString(),at.toString(),kind,ordinal));
    }
    static void compact()throws Exception{
        var f=fixture();var repo=repo();var plan=plan(repo,f,List.of(RULE),selected(f));
        var full=V071_JSON.readTree(pairRows(f,plan,plan.createdAt(),null,null));assertEquals(4,full.path("matched").asInt());assertEquals(2,full.path("rows").size());
        for(var row:full.path("rows")){
            for(var key:List.of(List.of(G,"gscF09PageRow"),List.of(O,"openSeoF09PageRow"))){
                var leaf=V071_JSON.readTree(pairRows(f,plan,plan.createdAt(),key.getFirst(),row.path(key.get(1)).path("pageOrdinal").asInt()));
                assertEquals(2,leaf.path("matched").asInt());assertEquals(row,leaf.path("rows").get(0));
            }
        }
        var missing=V071_JSON.readTree(pairRows(f,plan,plan.createdAt(),G,2));assertEquals(0,missing.path("matched").asInt());assertEquals(0,missing.path("rows").size());
        for(var k:List.of(G,O))for(int ord:List.of(0,k.equals(G)?1001:501)){
            var e=assertThrows(DataAccessException.class,()->pairRows(f,plan,plan.createdAt(),k,ord));assertEquals("XX000",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
        }
        var invalid=assertThrows(DataAccessException.class,()->pairRows(f,plan,plan.createdAt(),"PAGE",1));assertEquals("XX000",state(invalid));
        // Direct helper shape corruption is not an ordinary ineligible pair. Probe full and each matching compact leaf.
        // Copies of real originals only: no mutation of the committed source is required for this mathematical shape test.
        record Leaf(String kind,Integer ordinal){}
        for(String corruption:List.of("METRIC_STRING","OPEN_BOOL_STRING","DISCOVER_POSITION","GOOGLE_NEWS_POSITION")){
            var page=(ObjectNode)V071_JSON.readTree(f.pageReceipt());var open=(ObjectNode)f.open().receipt().deepCopy();
            switch(corruption){
                case "METRIC_STRING"->((ObjectNode)page.path("rows").get(0)).put("impressions","1");
                case "OPEN_BOOL_STRING"->((ObjectNode)open.path("pages").get(1)).put("indexable","true");
                case "DISCOVER_POSITION"->((ObjectNode)page.path("declared")).put("searchType","DISCOVER");
                case "GOOGLE_NEWS_POSITION"->((ObjectNode)page.path("declared")).put("searchType","GOOGLE_NEWS");
                default->throw new AssertionError(corruption);
            }
            for(var leaf:List.of(new Leaf(null,null),new Leaf(G,1),new Leaf(O,2))){
                var malformed=assertThrows(DataAccessException.class,()->pairRows(plan,plan.createdAt(),leaf.kind(),leaf.ordinal(),page.toString(),open.toString()),corruption+" "+leaf);
                assertEquals("XX000",state(malformed),corruption+" "+leaf);
                assertTrue(malformed.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
            }
        }
        // Earliest actual source is report end; inclusive age equality retains both, one microsecond later cannot.
        var end=plan.sources().stream().filter(x->PAGE.equals(x.source())).findFirst().orElseThrow().observationAt();
        assertEquals(4,V071_JSON.readTree(pairRows(f,plan,end.plusSeconds(30*86400L),null,null)).path("matched").asInt());
        assertEquals(0,V071_JSON.readTree(pairRows(f,plan,end.plusSeconds(30*86400L).plusNanos(1000),null,null)).path("matched").asInt());
    }
    private static void sourceFailure(Fixture f,UUID cfg,UUID id,Instant planAt,boolean strict,String sqlState,String message){
        var error=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject(
            "SELECT s6al_openseo_source_data(?,?,?,?,?::timestamptz,30,?)::text",String.class,ws1,f.p(),cfg,id,planAt.toString(),strict)));
        assertEquals(sqlState,state(error));assertTrue(error.getMostSpecificCause().getMessage().contains(message));
    }
    private static void replaceOpen(Fixture f,String receipt,String digest){
        owner.execute("ALTER TABLE s3_openseo_result DISABLE TRIGGER USER");
        try{assertEquals(1,v071Owner(()->owner.update("""
            UPDATE s3_openseo_result SET receipt=?::jsonb,normalized_sha256=coalesce(?,encode(sha256(convert_to(jsonb_build_object('bindingSha256',binding_sha256,'receipt',?::jsonb,'authorizesMetricPass',false)::text,'UTF8')),'hex'))
            WHERE workspace_id=? AND project_id=? AND import_id=?
            """,receipt,digest,receipt,ws1,f.p(),f.open().id())));}
        finally{owner.execute("ALTER TABLE s3_openseo_result ENABLE TRIGGER USER");}
    }
    static void proof()throws Exception{
        var f=fixture();var repo=repo();var p=plan(repo,f,List.of(RULE),selected(f));var r=run(repo,f,p);
        sourceFailure(f,f.cfg(),UUID.randomUUID(),p.createdAt(),true,"P0002","SOURCE_IMPORT_UNAVAILABLE");
        sourceFailure(f,f.cfg(),UUID.randomUUID(),p.createdAt(),false,"XX000","INVALID_STORED_SOURCE");
        sourceFailure(f,UUID.randomUUID(),f.open().id(),p.createdAt(),true,"P0002","SOURCE_IMPORT_UNAVAILABLE");
        for(String corrupt:List.of("BAD_DIGEST","RUN_ID","DUPLICATE_ID","SOURCE_HASH","SOURCE_ORDER","COVERAGE","STOP_SET","COMPLETED_AFTER_START")){
            var changed=(ObjectNode)f.open().receipt().deepCopy();
            switch(corrupt){
                case "BAD_DIGEST"->{}
                case "RUN_ID"->changed.put("runId",UUID.randomUUID().toString());
                case "DUPLICATE_ID"->((ObjectNode)changed.path("pages").get(1)).set("idSha256",changed.path("pages").get(0).path("idSha256"));
                case "SOURCE_HASH"->((ObjectNode)changed.path("sources").get(0)).put("rawResponseSha256","0".repeat(64));
                case "SOURCE_ORDER"->((ObjectNode)changed.path("sources").get(0)).put("ordinal",2);
                case "COVERAGE"->((ObjectNode)changed.path("pagesCoverage")).put("returned",4);
                case "STOP_SET"->changed.withArray("crawlStopTypes").add("crawl-page-limit");
                case "COMPLETED_AFTER_START"->((ObjectNode)changed.path("metadata")).put("completedAt",p.createdAt().toString());
                default->throw new AssertionError(corrupt);
            }
            replaceOpen(f,changed.toString(),corrupt.equals("BAD_DIGEST")?"0".repeat(64):null);
            try{
                for(boolean strict:List.of(true,false))sourceFailure(f,f.cfg(),f.open().id(),p.createdAt(),strict,"XX000","INVALID_STORED_SOURCE");
                var check=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.p(),r.runId())));
                assertEquals("XX000",state(check));assertTrue(check.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
            }finally{replaceOpen(f,f.open().receipt().toString(),f.open().digest());}
        }
        // Independently mutate actual retained event, intent and response rows. The normalized receipt
        // and its digest remain unchanged, so a receipt-only verifier cannot detect these cases.
        record Mutation(String table,String alter,String restore,Object[] alterArgs,Object[] restoreArgs){}
        var intent=v071Owner(()->owner.queryForMap("SELECT id,request_sha256 FROM s3_openseo_intent WHERE import_id=? AND sequence=1",f.open().id()));
        UUID intentId=(UUID)intent.get("id");var response=v071Owner(()->owner.queryForMap("SELECT raw_response_sha256,observed_at FROM s3_openseo_response WHERE import_id=? AND intent_id=?",f.open().id(),intentId));
        Object issued=v071Owner(()->owner.queryForObject("SELECT observed_at FROM s3_openseo_response WHERE import_id=? AND intent_id=?",java.time.OffsetDateTime.class,f.open().id(),intentId));
        var eventTime=v071Owner(()->owner.queryForObject("SELECT created_at FROM s3_openseo_event WHERE import_id=? AND event='READ_RESERVED'",java.time.OffsetDateTime.class,f.open().id()));
        for(var mutation:List.of(
            new Mutation("s3_openseo_event","DELETE FROM s3_openseo_event WHERE import_id=? AND event='READ_RESERVED'",
                "INSERT INTO s3_openseo_event(workspace_id,project_id,import_id,event,attempt,created_at) VALUES(?,?,?,'READ_RESERVED',1,?)",
                new Object[]{f.open().id()},new Object[]{ws1,f.p(),f.open().id(),eventTime}),
            new Mutation("s3_openseo_event","UPDATE s3_openseo_event SET attempt=0 WHERE import_id=? AND event='COMPLETED'",
                "UPDATE s3_openseo_event SET attempt=1 WHERE import_id=? AND event='COMPLETED'",new Object[]{f.open().id()},new Object[]{f.open().id()}),
            new Mutation("s3_openseo_intent","UPDATE s3_openseo_intent SET request_sha256=? WHERE id=?",
                "UPDATE s3_openseo_intent SET request_sha256=? WHERE id=?",new Object[]{"0".repeat(64),intentId},new Object[]{intent.get("request_sha256"),intentId}),
            new Mutation("s3_openseo_response","UPDATE s3_openseo_response SET raw_response_sha256=? WHERE intent_id=?",
                "UPDATE s3_openseo_response SET raw_response_sha256=? WHERE intent_id=?",new Object[]{"0".repeat(64),intentId},new Object[]{response.get("raw_response_sha256"),intentId}),
            new Mutation("s3_openseo_response","UPDATE s3_openseo_response SET observed_at=observed_at+interval '1 second' WHERE intent_id=?",
                "UPDATE s3_openseo_response SET observed_at=? WHERE intent_id=?",new Object[]{intentId},new Object[]{issued,intentId}))){
            owner.execute("ALTER TABLE "+mutation.table()+" DISABLE TRIGGER USER");
            try{assertEquals(1,v071Owner(()->owner.update(mutation.alter(),mutation.alterArgs())));}
            finally{owner.execute("ALTER TABLE "+mutation.table()+" ENABLE TRIGGER USER");}
            try{for(boolean strict:List.of(true,false))sourceFailure(f,f.cfg(),f.open().id(),p.createdAt(),strict,"XX000","INVALID_STORED_SOURCE");}
            finally{
                owner.execute("ALTER TABLE "+mutation.table()+" DISABLE TRIGGER USER");
                try{assertEquals(1,v071Owner(()->owner.update(mutation.restore(),mutation.restoreArgs())));}
                finally{owner.execute("ALTER TABLE "+mutation.table()+" ENABLE TRIGGER USER");}
            }
        }
        assertEquals(r,repo.getRun(ws1,f.p(),principal,r.runId()));assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.p(),r.runId())));
        // Compare source-only SQL predicate and projections with independent Java predecessor candidates, never a source lookup.
        List<String> universe=List.of("A-16","M-X7","M-33","N-01","S-06","N-04","N-14","N-44");
        List<String> kinds=List.of(PAGE,OPEN,"GSC_QUERY_CSV","SERP_ADVANCED_OWNER","SERP_ADVANCED_CORPUS_OWNER");
        var vectors=V071_JSON.createArrayNode();var oracle=new ArrayList<Boolean>();var projections=V071_JSON.createArrayNode();var projected=new ArrayList<JsonNode>();
        for(int rm=1;rm<(1<<universe.size());rm++)for(int sm=1;sm<(1<<kinds.size());sm++){
            var rules=new ArrayList<String>();var sels=new ArrayList<StoredImportRepository.SourceSelection>();
            for(int i=0;i<universe.size();i++)if((rm&(1<<i))!=0)rules.add(universe.get(i));Collections.sort(rules);
            for(int i=0;i<kinds.size();i++)if((sm&(1<<i))!=0)sels.add(new StoredImportRepository.SourceSelection(kinds.get(i),new UUID(0,i+1)));
            boolean prior=rules.contains("S-06")?StoredImportEvaluator.aiPageSelectionsAllowed(rules,sels):StoredImportEvaluator.aiPagePriorSelectionsAllowed(rules,sels);
            assertEquals(prior,StoredImportEvaluator.f09PriorSelectionsAllowed(rules,sels));
            var v=vectors.addObject();v.set("rules",V071_JSON.valueToTree(rules));v.set("sources",V071_JSON.valueToTree(sels));oracle.add(prior);
            var active=new ArrayList<>(rules);active.add(RULE);Collections.sort(active);
            List<StoredImportRepository.SourceSelection> expected=null;
            for(var candidate:List.of(sels,sels.stream().filter(x->!OPEN.equals(x.source())).toList(),sels.stream().filter(x->!PAGE.equals(x.source())).toList(),sels.stream().filter(x->!Set.of(PAGE,OPEN).contains(x.source())).toList())){
                boolean yes=rules.contains("S-06")?StoredImportEvaluator.aiPageSelectionsAllowed(rules,candidate):StoredImportEvaluator.aiPagePriorSelectionsAllowed(rules,candidate);
                if(yes){expected=candidate;break;}
            }
            assertEquals(expected!=null,StoredImportEvaluator.f09SelectionsAllowed(active,sels));
            if(expected!=null){assertEquals(expected,StoredImportEvaluator.f09ResidualSelections(active,sels));var pv=projections.addObject();pv.set("rules",V071_JSON.valueToTree(active));pv.set("sources",V071_JSON.valueToTree(sels));projected.add(V071_JSON.valueToTree(expected));}
        }
        assertEquals(oracle,runtime.queryForList("""
            SELECT s6al_prior_selections_allowed(j->'rules',j->'sources') FROM jsonb_array_elements(?::jsonb) WITH ORDINALITY t(j,n) ORDER BY n
            """,Boolean.class,vectors.toString()));
        var actual=runtime.queryForList("SELECT s6al_residual_sources('stored-import-evaluator-v35',j->'rules',j->'sources')::text FROM jsonb_array_elements(?::jsonb) WITH ORDINALITY t(j,n) ORDER BY n",String.class,projections.toString());
        assertEquals(projected.size(),actual.size());for(int i=0;i<actual.size();i++)assertEquals(projected.get(i),V071_JSON.readTree(actual.get(i)));
        explicitPriorFamilies();
    }
    private static void explicitPriorFamilies()throws Exception{
        record Vector(String name,List<String> oldRules,List<String> sources,List<String> retained,boolean fullPrior){}
        // Concrete released predecessor shapes, including all-retained, both-pruned, and V34 internally pruning PAGE.
        for(var v:List.of(
            new Vector("graph",List.of("N-17"),List.of("CANONRY_GRAPH",PAGE,OPEN),List.of("CANONRY_GRAPH",PAGE,OPEN),true),
            new Vector("joint",List.of("N-05"),List.of("GSC_QUERY_PAGE_DAY_CSV",PAGE,OPEN),List.of("GSC_QUERY_PAGE_DAY_CSV",PAGE,OPEN),true),
            new Vector("browser",List.of("M-18"),List.of("BROWSER_COMPARISON_REPORT",PAGE,OPEN),List.of("BROWSER_COMPARISON_REPORT",PAGE,OPEN),true),
            new Vector("manifest-both-pruned",List.of("S-01"),List.of("ELMO_AUDIT_MANIFEST_OWNER",PAGE,OPEN),List.of("ELMO_AUDIT_MANIFEST_OWNER"),false),
            new Vector("manifest-V34-retain-page-first",List.of("S-01","S-06"),List.of("ELMO_AUDIT_MANIFEST_OWNER",PAGE,OPEN),List.of("ELMO_AUDIT_MANIFEST_OWNER",PAGE),false),
            new Vector("manifest-absent-rejected",List.of("S-01"),List.of(PAGE,OPEN),null,false))){
            var selected=new ArrayList<StoredImportRepository.SourceSelection>();
            for(int i=0;i<v.sources().size();i++)selected.add(new StoredImportRepository.SourceSelection(v.sources().get(i),new UUID(0,i+1)));
            var prior=v.oldRules().contains("S-06")?StoredImportEvaluator.aiPageSelectionsAllowed(v.oldRules(),selected):StoredImportEvaluator.aiPagePriorSelectionsAllowed(v.oldRules(),selected);
            assertEquals(v.fullPrior(),prior,v.name());assertEquals(prior,StoredImportEvaluator.f09PriorSelectionsAllowed(v.oldRules(),selected),v.name());
            String old=V071_JSON.valueToTree(v.oldRules()).toString(),sources=V071_JSON.valueToTree(selected).toString();
            assertEquals(prior,runtime.queryForObject("SELECT s6al_prior_selections_allowed(?::jsonb,?::jsonb)",Boolean.class,old,sources),v.name());
            var active=new ArrayList<>(v.oldRules());active.add(RULE);Collections.sort(active);
            assertEquals(v.retained()!=null,StoredImportEvaluator.f09SelectionsAllowed(active,selected),v.name());
            String rules=V071_JSON.valueToTree(active).toString();
            if(v.retained()==null){
                var absent=assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6al_residual_sources('stored-import-evaluator-v35',?::jsonb,?::jsonb)::text",String.class,rules,sources),v.name());
                assertEquals("P0001",state(absent));continue;
            }
            var expected=selected.stream().filter(x->v.retained().contains(x.source())).toList();
            assertEquals(v.retained(),expected.stream().map(StoredImportRepository.SourceSelection::source).toList(),v.name());
            assertEquals(expected,StoredImportEvaluator.f09ResidualSelections(active,selected),v.name());
            assertEquals(V071_JSON.valueToTree(expected),V071_JSON.readTree(runtime.queryForObject("SELECT s6al_residual_sources('stored-import-evaluator-v35',?::jsonb,?::jsonb)::text",String.class,rules,sources)),v.name());
        }
    }
}
