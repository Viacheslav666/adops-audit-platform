package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;

/** Additional V075 role probes, invoked by the original staging test lifecycle so
 * both the actual pre-V075 seed and all existing historical migration tests share
 * the same real disposable PostgreSQL cluster. No replacement test database. */
final class StagingV075Fixture {
    private StagingV075Fixture(){}
    private static final UUID archivedV32Project=UUID.randomUUID(),archivedV32Config=UUID.randomUUID(),archivedV32Plan=UUID.randomUUID(),archivedV32Run=UUID.randomUUID();
    private static final String archivedV32Key=UUID.randomUUID().toString();
    private static String archivedV32Hash;private static List<String> archivedV32Raw;
    private static List<String> archivedRaw(org.springframework.jdbc.core.JdbcTemplate db){
        return List.of(
            db.queryForObject("SELECT (to_jsonb(p)-'n09_policy')::text FROM s6_stored_plan p WHERE id=?",String.class,archivedV32Plan),
            db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,archivedV32Run),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(e) ORDER BY id)::text FROM s6_stored_evidence e WHERE run_id=?",String.class,archivedV32Run),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,archivedV32Run));
    }
    static void seed(DataSource ownerSource)throws Exception{
        var manager=new DataSourceTransactionManager(ownerSource);
        var t=new TransactionTemplate(manager);var mapper=new ObjectMapper().findAndRegisterModules();
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archivedV32Project,"Pre-V075 retained synthetic corpus");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archivedV32Project,archivedV32Config);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archivedV32Config,oldWs,archivedV32Project);
        });
        // Actual native V045 preview/import and V071 aggregate before V075, not a forged normalized plan.
        var original=new SerpAdvancedImportRepository(owner,mapper,manager);
        var aggregate=new SerpCorpusRepository(owner,mapper,manager);
        var observation=owner.queryForObject("SELECT date_trunc('second',clock_timestamp()-interval '1 hour')",java.time.OffsetDateTime.class).toInstant();
        List<ru.adops.app.connector.serp.SerpCorpusReceipt.Selection> picked=new ArrayList<>();
        for(int i=1;i<=2;i++){
            var scope=original.currentForPreview(oldWs,archivedV32Project,oldActor);assertEquals(archivedV32Config,scope.id());
            var binding=new ru.adops.app.connector.serp.SerpAdvancedReportParser.Binding(oldWs,archivedV32Project,archivedV32Config,"2026-12-23-v1",scope.origin());
            var parsed=ru.adops.app.connector.serp.SerpAdvancedReportParser.parse(binding,UUID.randomUUID(),scope.parsedAt(),
                SerpCorpusOverlapNativeFixture.make("overlap10","archived-v32-"+i,0,observation));
            var pr=original.preview(oldWs,archivedV32Project,oldActor,archivedV32Config,scope.origin(),parsed);
            var im=original.confirm(oldWs,archivedV32Project,oldActor,pr.previewId(),pr.previewHash(),UUID.randomUUID().toString());
            assertEquals(parsed,im.receipt());picked.add(new ru.adops.app.connector.serp.SerpCorpusReceipt.Selection(im.importId(),im.receipt().normalizedSha256()));
        }
        var preview=aggregate.preview(oldWs,archivedV32Project,oldActor,archivedV32Config,picked);
        var corpus=aggregate.confirm(oldWs,archivedV32Project,oldActor,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());
        assertEquals(2,corpus.receipt().eligibleDepth10Count());
        var imports=new GscQueryImportRepository(owner,mapper,manager);
        var end=owner.queryForObject("SELECT (clock_timestamp() AT TIME ZONE 'America/Los_Angeles')::date-7",java.time.LocalDate.class);
        UUID imported=v070Import(imports,oldWs,archivedV32Project,archivedV32Config,oldActor,end,90,
            ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType.WEB,true,V070_SMALL_QUERY);
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected="[{\"source\":\"GSC_QUERY_CSV\",\"importId\":\""+imported+"\"},{\"source\":\"SERP_ADVANCED_CORPUS_OWNER\",\"importId\":\""+corpus.corpusId()+"\"}]";
            archivedV32Hash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"N-01\",\"N-03\",\"N-04\",\"N-14\",\"N-15\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archivedV32Project,archivedV32Plan,archivedV32Config,oldActor,selected,HASH);
            assertEquals("stored-import-evaluator-v32",owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivedV32Plan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",
                oldWs,archivedV32Project,archivedV32Run,archivedV32Plan,oldActor,archivedV32Hash,archivedV32Key,HASH);
            for(String fn:List.of("s6af_expected","s6ag_expected","s6ah_expected","s6ai_expected")){
                owner.update("""
                    INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
                    SELECT ?,?,?,gen_random_uuid(),j->>'source',(j->>'importId')::uuid,(SELECT src->>'normalizedSha256' FROM jsonb_array_elements(p.sources) src WHERE src->>'source'=j->>'source'),j->>'kind',(j->>'ordinal')::int
                    FROM s6_stored_plan p CROSS JOIN LATERAL jsonb_array_elements(%s(p)->'refs') j WHERE p.id=?
                    """.formatted(fn),oldWs,archivedV32Project,archivedV32Run,archivedV32Plan);
                String rule=fn.equals("s6af_expected")?"N-01":fn.equals("s6ag_expected")?"N-03":fn.equals("s6ah_expected")?"N-14":"N-15";
                owner.update("""
                    INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                    SELECT ?,?,?,?,'2026-12-23-v1','COMPLETED',q->>'verdict',false,q->'reasonCodes',q->'missingSources',
                    (SELECT jsonb_agg(e.id ORDER BY ids.ord) FROM jsonb_array_elements(q->'refs') WITH ORDINALITY ids(j,ord) JOIN s6_stored_evidence e ON e.run_id=? AND e.kind=ids.j->>'kind' AND e.source=ids.j->>'source' AND e.ordinal=(ids.j->>'ordinal')::int),
                    (q->>'matched')::int,(q->>'omitted')::int FROM s6_stored_plan p CROSS JOIN LATERAL (SELECT %s(p) AS q) x WHERE p.id=?
                    """.formatted(fn),oldWs,archivedV32Project,archivedV32Run,rule,archivedV32Run,archivedV32Plan);
            }
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'N-04','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archivedV32Project,archivedV32Run);
            archivedV32Raw=archivedRaw(owner);
        });
    }

    static void archive(){
        var mapper=new ObjectMapper().findAndRegisterModules();var repo=new StoredImportRepository(runtime,mapper,new DataSourceTransactionManager(runtimeSource));
        assertEquals(archivedV32Raw,in(oldWs,()->archivedRaw(runtime)));
        var plan=repo.getPlan(oldWs,archivedV32Project,oldActor,archivedV32Plan);
        assertEquals("stored-import-evaluator-v32",plan.evaluatorRevision());assertEquals(archivedV32Hash,plan.planHash());
        assertEquals(List.of("N-04"),plan.unsupportedRuleIds());assertEquals(List.of("N-01","N-03","N-14","N-15"),plan.supportedRuleIds());
        var run=repo.getRun(oldWs,archivedV32Project,oldActor,archivedV32Run);
        var rows=repo.rules(oldWs,archivedV32Project,oldActor,archivedV32Run);
        var row=rows.stream().filter(x->x.ruleId().equals("N-04")).findFirst().orElseThrow();
        com.fasterxml.jackson.databind.JsonNode encoded=mapper.valueToTree(row);assertEquals(9,encoded.size());
        assertFalse(encoded.has("serpWitnessGroups"));assertFalse(encoded.has("authorizesMetricPass"));
        assertEquals("SKIPPED",row.status());assertEquals("NO_DATA",row.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),row.reasonCodes());
        assertEquals(0,row.matchedEvidenceCount());assertEquals(0,row.omittedEvidenceCount());assertTrue(row.evidenceIds().isEmpty());assertTrue(row.missingSources().isEmpty());
        assertEquals("PARTIAL",rows.stream().filter(x->x.ruleId().equals("N-01")).findFirst().orElseThrow().verdict());
        var n03=rows.stream().filter(x->x.ruleId().equals("N-03")).findFirst().orElseThrow();
        assertEquals("PARTIAL",n03.verdict());assertEquals(1,n03.matchedEvidenceCount());
        var evidence=repo.evidence(oldWs,archivedV32Project,oldActor,archivedV32Run);
        assertEquals(1,evidence.stream().filter(x->"SERP_CORPUS_PAIR".equals(x.kind())).count());
        assertTrue(evidence.stream().anyMatch(x->"SERP_CORPUS_HOST".equals(x.kind())));assertEquals(2,evidence.stream().filter(x->"SERP_CORPUS_MEMBER_RANKS".equals(x.kind())).count());assertFalse(evidence.stream().anyMatch(x->"SERP_FEATURE_BLOCK".equals(x.kind())));
        var pair=evidence.stream().filter(x->"SERP_CORPUS_PAIR".equals(x.kind())).findFirst().orElseThrow();
        assertEquals(10,pair.serpCorpusPair().commonDistinctUrlCount());assertNull(pair.serpCorpusHost());assertNull(pair.serpCorpusMemberRanks());
        assertEquals(n03.evidenceIds(),List.of(pair.evidenceId()));var n14=rows.stream().filter(x->x.ruleId().equals("N-14")).findFirst().orElseThrow();assertEquals("PARTIAL",n14.verdict());assertEquals(n14.evidenceIds(),evidence.stream().filter(x->V073_KIND.equals(x.kind())).map(StoredImportRepository.Evidence::evidenceId).toList());assertTrue(evidence.stream().filter(x->V073_KIND.equals(x.kind())).allMatch(x->x.serpCorpusHost()!=null&&x.serpCorpusMemberRanks()==null));
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archivedV32Project,archivedV32Run)));
        assertEquals(run,repo.launch(oldWs,archivedV32Project,oldActor,archivedV32Plan,archivedV32Hash,archivedV32Key,(a,b)->{throw new AssertionError("archived V32 replay must not upgrade to V33");}));
        var n15=rows.stream().filter(x->x.ruleId().equals("N-15")).findFirst().orElseThrow();
        assertEquals("PARTIAL",n15.verdict());assertEquals(2,n15.matchedEvidenceCount());
        assertEquals(n15.evidenceIds(),evidence.stream().filter(x->"SERP_CORPUS_MEMBER_RANKS".equals(x.kind())).map(StoredImportRepository.Evidence::evidenceId).toList());
        assertEquals(evidence,repo.evidence(oldWs,archivedV32Project,oldActor,archivedV32Run));
    }

    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals(7,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6aj_%'",Integer.class));
        assertEquals(7,runtime.queryForObject("""
            SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace JOIN pg_roles r ON r.oid=p.proowner
            WHERE n.nspname='public' AND p.proname LIKE 's6aj_%' AND r.rolname='adops_owner' AND NOT p.prosecdef
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            """,Integer.class));
        var probes=List.of(
            List.of("GRANT EXECUTE ON FUNCTION s6aj_feature_blocks(jsonb,timestamptz,int,int) TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION s6aj_feature_blocks(jsonb,timestamptz,int,int) FROM adops_gsc_fixture_worker"),
            List.of("GRANT EXECUTE ON FUNCTION s6aj_feature_blocks(jsonb,timestamptz,int,int) TO PUBLIC","REVOKE EXECUTE ON FUNCTION s6aj_feature_blocks(jsonb,timestamptz,int,int) FROM PUBLIC"),
            List.of("GRANT EXECUTE ON FUNCTION s6aj_expected(s6_stored_plan) TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION s6aj_expected(s6_stored_plan) FROM adops_runtime"),
            List.of("REVOKE EXECUTE ON FUNCTION s6aj_expected(s6_stored_plan) FROM adops_runtime","GRANT EXECUTE ON FUNCTION s6aj_expected(s6_stored_plan) TO adops_runtime"),
            List.of("ALTER FUNCTION s6aj_feature_blocks(jsonb,timestamptz,int,int) SECURITY DEFINER","ALTER FUNCTION s6aj_feature_blocks(jsonb,timestamptz,int,int) SECURITY INVOKER"));
        for(var probe:probes){owner.execute(probe.get(0));try{
            assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());
        }finally{owner.execute(probe.get(1));}}
        guard.verify();
        owner.execute("CREATE FUNCTION s6aj_feature_blocks(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");
        try{
            assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());
            assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));
        }finally{owner.execute("DROP FUNCTION s6aj_feature_blocks(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='075'");
        try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}
        finally{owner.update("UPDATE flyway_schema_history SET version='075' WHERE version='999'");}
        guard.verify();
    }




    private static final String SOURCE="SERP_ADVANCED_OWNER",KIND="SERP_FEATURE_BLOCK",REASON="RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS",
        REV="stored-import-evaluator-v33";
    private static final List<String> MISSING=List.of("APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","CONTENT_TYPE_CLASSIFICATION",
        "INDEPENDENT_NATIVE_SERP_VERIFICATION","LOCAL_PACK_OBSERVATIONS","MANUAL_AMBIGUOUS_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE",
        "TARGET_PAGE_CONTENT_EVIDENCE","VERIFIED_QUERY_INTENT_MATCH");
    private record Fixture(UUID project,UUID config,UUID imported,java.time.Instant observed,String receipt){}
    private static Fixture fixture(String variant,boolean stale)throws Exception{
        UUID project=UUID.randomUUID(),config=UUID.randomUUID();
        in(ws1,()->{
            runtime.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",ws1,project,"Synthetic V075 role probe");
            runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",ws1,project,config);
            runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",config,ws1,project);return true;
        });
        var original=new SerpAdvancedImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));
        var scope=original.currentForPreview(ws1,project,principal);assertEquals(config,scope.id());
        var observed=scope.parsedAt().minusSeconds(stale?31*86400L:3600).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        var binding=new ru.adops.app.connector.serp.SerpAdvancedReportParser.Binding(ws1,project,config,"2026-12-23-v1",scope.origin());
        var parsed=ru.adops.app.connector.serp.SerpAdvancedReportParser.parse(binding,UUID.randomUUID(),scope.parsedAt(),SerpFeatureBlockNativeFixture.make(variant,"roles-"+UUID.randomUUID().toString().substring(0,8),observed));
        var preview=original.preview(ws1,project,principal,config,scope.origin(),parsed);
        var imported=original.confirm(ws1,project,principal,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());
        assertEquals(parsed,imported.receipt());
        String receipt=in(ws1,()->runtime.queryForObject("SELECT receipt::text FROM s3o_serp_advanced_preview WHERE id=?",String.class,preview.previewId()));
        return new Fixture(project,config,imported.importId(),observed,receipt);
    }
    private static List<StoredImportRepository.SourceSelection> selected(Fixture f){
        return List.of(new StoredImportRepository.SourceSelection(SOURCE,f.imported()));
    }
    private static StoredImportRepository repo(){return new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));}
    private static StoredImportRepository.Plan plan(StoredImportRepository repo,Fixture f,List<String> rules,List<StoredImportRepository.SourceSelection> sources){
        var p=repo.createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",rules,sources,30,List.of());
        assertEquals(REV,p.evaluatorRevision());assertTrue(p.supportedRuleIds().contains("N-04"));return p;
    }
    private static StoredImportRepository.Run run(StoredImportRepository repo,Fixture f,StoredImportRepository.Plan p){
        return repo.launch(ws1,f.project(),principal,p.planId(),p.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);
    }
    private static void evidence(StoredImportRepository.Plan p,Fixture f,UUID run,String source,UUID imported,String kind,String sha,List<Integer> ordinals){
        var arr=V071_JSON.valueToTree(ordinals);
        assertEquals(ordinals.size(),runtime.update("""
            INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
            SELECT ?,?,?,gen_random_uuid(),?,?,coalesce(?,src->>'normalizedSha256'),?,(j#>>'{}')::int
            FROM s6_stored_plan p CROSS JOIN LATERAL jsonb_array_elements(p.sources) src CROSS JOIN LATERAL jsonb_array_elements(?::jsonb) j
            WHERE p.id=? AND src->>'source'='SERP_ADVANCED_OWNER'
            """,ws1,f.project(),run,source,imported,sha,kind,arr.toString(),p.planId()));
    }
    private static void result(Fixture f,UUID run,String rule,String verdict,List<String> reason,List<String> missing,List<UUID> evidence,int matched,int omitted,String groups){
        assertEquals(1,runtime.update("""
            INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count,serp_witness_groups)
            VALUES(?,?,?,?,'2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,?,?::jsonb)
            """,ws1,f.project(),run,rule,verdict,V071_JSON.valueToTree(reason).toString(),V071_JSON.valueToTree(missing).toString(),
                V071_JSON.valueToTree(evidence).toString(),matched,omitted,groups));
    }
    private static void rollback(Fixture f,UUID id){
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE project_id=? AND id=?",Integer.class,f.project(),id)));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE project_id=? AND run_id=?",Integer.class,f.project(),id)));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE project_id=? AND run_id=?",Integer.class,f.project(),id)));
    }
    static void raw()throws Exception{
        var repo=repo();var f=fixture("mixed",false);var positive=plan(repo,f,List.of("N-04"),selected(f));var genuine=run(repo,f,positive);
        var row=repo.rules(ws1,f.project(),principal,genuine.runId()).getFirst();assertEquals("PARTIAL",row.verdict());assertEquals(4,row.matchedEvidenceCount());assertEquals(0,row.omittedEvidenceCount());
        assertEquals(MISSING,row.missingSources());assertEquals(List.of(REASON),row.reasonCodes());assertFalse(row.complete());
        var ordinals=List.of(2,4,5,7);var evidence=repo.evidence(ws1,f.project(),principal,genuine.runId());
        assertEquals(ordinals,evidence.stream().map(StoredImportRepository.Evidence::ordinal).toList());
        assertTrue(evidence.stream().allMatch(x->KIND.equals(x.kind())&&x.serpFeatureBlock()!=null&&x.serpRow()==null));
        assertEquals(ordinals,evidence.stream().map(x->x.serpFeatureBlock().itemOrdinal()).toList());
        assertEquals(List.of("FEATURED_SNIPPET","FEATURED_SNIPPET","PEOPLE_ALSO_ASK","PEOPLE_ALSO_ASK"),evidence.stream().map(x->x.serpFeatureBlock().blockType()).toList());
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.project(),genuine.runId())));
        var ids=row.evidenceIds();
        for(String forged:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_SHA","ZERO_ORDINAL","CAP_PLUS_ONE","GAP","ORGANIC","AIO","FLAT_SUBSTITUTE","OLD_KIND",
            "ORDER","COUNT","DUPLICATE","MISSING_REF","WRONG_REASON","WRONG_MISSING","PASS","FAIL","NO_DATA","WRONG_GROUP","FOREIGN_RUN")){
            var p=plan(repo,f,List.of("N-04"),selected(f));UUID raw=UUID.randomUUID();
            var failed=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(p,f.project(),raw);
                List<Integer> chosen=switch(forged){
                    case "ZERO_ORDINAL"->List.of(0);case "CAP_PLUS_ONE"->List.of(501);case "GAP"->List.of(3);
                    case "ORGANIC"->List.of(1);case "AIO"->List.of(8);case "FLAT_SUBSTITUTE"->List.of(6);default->ordinals;
                };
                evidence(p,f,raw,forged.equals("WRONG_SOURCE")?"SERP_ADVANCED_CORPUS_OWNER":SOURCE,forged.equals("WRONG_IMPORT")?UUID.randomUUID():f.imported(),
                    forged.equals("OLD_KIND")?"SERP_ROW":KIND,forged.equals("WRONG_SHA")?HASH:null,chosen);
                var refs=new ArrayList<>(forged.equals("FOREIGN_RUN")?ids:v070RawIds(raw));
                if(forged.equals("ORDER"))Collections.reverse(refs);if(forged.equals("DUPLICATE"))refs.set(1,refs.getFirst());if(forged.equals("MISSING_REF"))refs.removeLast();
                result(f,raw,"N-04",forged.equals("PASS")?"PASS":forged.equals("FAIL")?"FAIL":forged.equals("NO_DATA")?"NO_DATA":"PARTIAL",
                    forged.equals("WRONG_REASON")?List.of("RULE_UNSUPPORTED"):List.of(REASON),forged.equals("WRONG_MISSING")?List.of():MISSING,
                    refs,forged.equals("COUNT")?5:forged.equals("MISSING_REF")?3:4,forged.equals("COUNT")?1:0,forged.equals("WRONG_GROUP")?"[]":null);return true;
            }),forged);
            assertEquals("P0001",state(failed),forged);rollback(f,raw);
        }
        var dup=plan(repo,f,List.of("N-04"),selected(f));UUID duplicate=UUID.randomUUID();
        var dupFailure=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(dup,f.project(),duplicate);evidence(dup,f,duplicate,SOURCE,f.imported(),KIND,null,List.of(2,2));return true;}));
        assertEquals("23505",state(dupFailure));rollback(f,duplicate);
        var deferred=plan(repo,f,List.of("N-04"),selected(f));UUID incomplete=UUID.randomUUID();
        var failed=assertThrows(RuntimeException.class,()->in(ws1,()->{v070RawStart(deferred,f.project(),incomplete);evidence(deferred,f,incomplete,SOURCE,f.imported(),KIND,null,ordinals);return true;}));
        Throwable cause=failed;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
        var sql=assertInstanceOf(SQLException.class,cause);assertEquals("XX000",sql.getSQLState());assertTrue(sql.getMessage().contains("INVALID_STORED_RESULT"));rollback(f,incomplete);
        var joint=plan(repo,f,List.of("N-04","N-44"),selected(f));var jointRun=run(repo,f,joint);
        var jointRows=repo.rules(ws1,f.project(),principal,jointRun.runId());var block=jointRows.stream().filter(x->"N-04".equals(x.ruleId())).findFirst().orElseThrow();
        var legacy=jointRows.stream().filter(x->"N-44".equals(x.ruleId())).findFirst().orElseThrow();
        assertEquals("PARTIAL",legacy.verdict());assertTrue(Collections.disjoint(block.evidenceIds(),legacy.evidenceIds()));
        var jointEvidence=repo.evidence(ws1,f.project(),principal,jointRun.runId());
        assertTrue(jointEvidence.stream().anyMatch(x->"SERP_ROW".equals(x.kind())&&x.ordinal()==2));
        assertTrue(jointEvidence.stream().anyMatch(x->KIND.equals(x.kind())&&x.ordinal()==2));
        var wrongKind=plan(repo,f,List.of("N-04","N-44"),selected(f));UUID wrong=UUID.randomUUID();
        var fail=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(wrongKind,f.project(),wrong);
            evidence(wrongKind,f,wrong,SOURCE,f.imported(),"SERP_ROW",null,List.of(2));
            evidence(wrongKind,f,wrong,SOURCE,f.imported(),KIND,null,List.of(4,5,7));
            result(f,wrong,"N-04","PARTIAL",List.of(REASON),MISSING,v070RawIds(wrong),4,0,null);return true;
        }));assertEquals("P0001",state(fail));rollback(f,wrong);
        // Existing N44 witness group exactly as generated by authentic legacy proof; replace only its referenced physical kind.
        var oldExpected=in(ws1,()->runtime.queryForMap("SELECT reason_codes::text AS reasons,missing_sources::text AS missing,serp_witness_groups::text AS groups FROM s6_stored_rule_result WHERE run_id=? AND rule_id='N-44'",jointRun.runId()));
        UUID cross=UUID.randomUUID();var crossPlan=plan(repo,f,List.of("N-04","N-44"),selected(f));
        var foreign=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(crossPlan,f.project(),cross);evidence(crossPlan,f,cross,SOURCE,f.imported(),KIND,null,List.of(2));
            result(f,cross,"N-44","PARTIAL",legacy.reasonCodes(),legacy.missingSources(),v070RawIds(cross),1,0,(String)oldExpected.get("groups"));return true;
        }));assertEquals("P0001",state(foreign));rollback(f,cross);

        // Lawful mixed absence is not an entitlement to insert an unselected
        // standalone import that happens to exist in exactly the same project.
        var imports=new GscQueryImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));
        var end=in(ws1,()->runtime.queryForObject("SELECT (clock_timestamp() AT TIME ZONE 'America/Los_Angeles')::date-7",java.time.LocalDate.class));
        UUID gsc=v070Import(imports,ws1,f.project(),f.config(),principal,end,90,ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType.WEB,true,V070_SMALL_QUERY);
        var absent=plan(repo,f,List.of("N-04","N-01"),List.of(new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",gsc)));
        var absentRun=run(repo,f,absent);var absentRule=repo.rules(ws1,f.project(),principal,absentRun.runId()).stream().filter(x->"N-04".equals(x.ruleId())).findFirst().orElseThrow();
        assertEquals("NO_DATA",absentRule.verdict());assertEquals(List.of("OWNER_SELECTED_SERP_REPORT_REQUIRED"),absentRule.reasonCodes());assertTrue(absentRule.evidenceIds().isEmpty());
        // A stored plan can be consumed only once; use a distinct otherwise identical lawful plan
        // so the attempted raw run reaches the evidence binding guard rather than the run uniqueness key.
        var unboundPlan=plan(repo,f,List.of("N-04","N-01"),List.of(new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",gsc)));
        assertNotEquals(absent.planId(),unboundPlan.planId());
        assertEquals(absent.sources(),unboundPlan.sources());
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE project_id=? AND plan_id=?",Integer.class,f.project(),unboundPlan.planId())));
        UUID rawAbsent=UUID.randomUUID();String actualDigest=V071_JSON.readTree(f.receipt()).path("normalizedSha256").asText();
        var unbound=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(unboundPlan,f.project(),rawAbsent);
            runtime.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,gen_random_uuid(),?,?,?,'SERP_FEATURE_BLOCK',2)",ws1,f.project(),rawAbsent,SOURCE,f.imported(),actualDigest);return true;
        }));assertEquals("P0001",state(unbound));rollback(f,rawAbsent);
        var oldOnly=repo.createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",List.of("N-44"),selected(f),30,List.of());
        UUID unselected=UUID.randomUUID();var forbidden=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(oldOnly,f.project(),unselected);evidence(oldOnly,f,unselected,SOURCE,f.imported(),KIND,null,List.of(2));return true;
        }));assertEquals("P0001",state(forbidden));rollback(f,unselected);
        for(String variant:List.of("corrected","stale","empty")){
            var other=fixture(variant.equals("stale")?"mixed":variant,variant.equals("stale"));
            var no=plan(repo,other,List.of("N-04"),selected(other));UUID invalid=UUID.randomUUID();
            var e=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(no,other.project(),invalid);evidence(no,other,invalid,SOURCE,other.imported(),KIND,null,List.of(2));return true;}));
            assertEquals("P0001",state(e),variant);rollback(other,invalid);
        }
    }
    static void revisions()throws Exception{
        assertEquals("stored-import-evaluator-v32",runtime.queryForObject("SELECT s6aj_prior_outer_revision(?,?::jsonb)",String.class,REV,"[\"N-04\"]"));
        assertEquals("stored-import-evaluator-v37",runtime.queryForObject("SELECT s6aj_prior_outer_revision(?,?::jsonb)",String.class,"stored-import-evaluator-v37","[\"N-04\"]"));
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(Objects.requireNonNull(owner.getDataSource())));
        record Check(String revision,String rules,String failure){}
        for(var test:List.of(new Check(REV,"[\"N-04\"]",null),new Check(REV,"[\"N-15\"]","s6aj_v33_required_rule"),
            new Check("stored-import-evaluator-v32","[\"N-04\",\"N-15\"]",null),
            new Check("stored-import-evaluator-v39","[\"N-04\"]","s6_stored_plan_evaluator_revision_check"))){
            Runnable probe=()->ownerTx.executeWithoutResult(status->{
                owner.execute("CREATE TEMP TABLE v075_plan_check_probe(evaluator_revision text NOT NULL,rule_ids jsonb NOT NULL,graph_policies jsonb NOT NULL,joint_policies jsonb,elmo_leader_policy jsonb) ON COMMIT DROP");
                var definitions=owner.queryForList("""
                    SELECT conname,pg_get_constraintdef(oid) AS definition FROM pg_constraint WHERE conrelid='public.s6_stored_plan'::regclass
                    AND conname IN ('s6_stored_plan_graph_policies_check','s6_stored_plan_evaluator_revision_check','s6_stored_plan_joint_revision_check','s6l_elmo_policy_revision','s6ag_v30_required_rule','s6ah_v31_required_rule','s6ai_v32_required_rule','s6aj_v33_required_rule')
                    """);
                assertEquals(8,definitions.size());for(var d:definitions)owner.execute("ALTER TABLE v075_plan_check_probe ADD CONSTRAINT "+d.get("conname")+" "+d.get("definition"));
                owner.update("INSERT INTO v075_plan_check_probe VALUES(?,?::jsonb,'[]',NULL,NULL)",test.revision(),test.rules());
            });
            if(test.failure()==null)probe.run();else{var error=assertThrows(DataAccessException.class,probe::run,test.toString());assertEquals("23514",state(error));assertTrue(error.getMostSpecificCause().getMessage().contains(test.failure()));}
        }
        var repo=repo();var f=fixture("mixed",false);var p=plan(repo,f,List.of("N-04"),selected(f));
        for(String patch:List.of("{\"evaluator_revision\":\"stored-import-evaluator-v38\"}","{\"rule_ids\":[\"N-44\"]}","{\"evaluator_revision\":\"stored-import-evaluator-v32\"}")){
            var wrong=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("""
                SELECT s6m_plan_proof(jsonb_populate_record(p,?::jsonb)) FROM s6_stored_plan p WHERE p.id=?
                """,Boolean.class,patch,p.planId())));
            assertEquals("XX000",state(wrong));assertTrue(wrong.getMostSpecificCause().getMessage().contains("INVALID_STORED_RESULT"));
        }
        for(String patch:List.of("{\"workspace_id\":\""+ws2+"\"}","{\"rule_ids\":[\"N-44\"]}","{\"sources\":[]}")){
            var wrong=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("""
                SELECT s6aj_bound_serp(jsonb_populate_record(p,?::jsonb))::text FROM s6_stored_plan p WHERE p.id=?
                """,String.class,patch,p.planId())));
            assertEquals("XX000",state(wrong));
        }
        String frozen=in(ws1,()->runtime.queryForObject("SELECT sources::text FROM s6_stored_plan WHERE id=?",String.class,p.planId()));
        owner.execute("ALTER TABLE s6_stored_plan DISABLE TRIGGER USER");
        try{var no=assertThrows(DataAccessException.class,()->v071Owner(()->owner.update("UPDATE s6_stored_plan SET rule_ids='[\"N-44\"]' WHERE id=?",p.planId())));assertEquals("23514",state(no));assertTrue(no.getMostSpecificCause().getMessage().contains("s6aj_v33_required_rule"));}
        finally{owner.execute("ALTER TABLE s6_stored_plan ENABLE TRIGGER USER");}
        assertEquals(frozen,in(ws1,()->runtime.queryForObject("SELECT sources::text FROM s6_stored_plan WHERE id=?",String.class,p.planId())));
        var sources=(com.fasterxml.jackson.databind.node.ArrayNode)V071_JSON.readTree(frozen);
        ((com.fasterxml.jackson.databind.node.ObjectNode)sources.get(0).at("/receipt/counts")).put("featuredSnippetItems",9);
        owner.execute("ALTER TABLE s6_stored_plan DISABLE TRIGGER USER");
        try{assertEquals(1,v071Owner(()->owner.update("UPDATE s6_stored_plan p SET sources=?::jsonb,plan_hash=s6m_plan_digest(jsonb_populate_record(p,jsonb_build_object('sources',?::jsonb))) WHERE id=?",sources.toString(),sources.toString(),p.planId())));}
        finally{owner.execute("ALTER TABLE s6_stored_plan ENABLE TRIGGER USER");}
        try{
            var invalid=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,p.planId())));
            assertEquals("XX000",state(invalid));assertTrue(invalid.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
        }finally{
            owner.execute("ALTER TABLE s6_stored_plan DISABLE TRIGGER USER");
            try{assertEquals(1,v071Owner(()->owner.update("UPDATE s6_stored_plan SET sources=?::jsonb,plan_hash=? WHERE id=?",frozen,p.planHash(),p.planId())));}
            finally{owner.execute("ALTER TABLE s6_stored_plan ENABLE TRIGGER USER");}
        }
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,p.planId())));
        assertEquals(p,repo.getPlan(ws1,f.project(),principal,p.planId()));
    }
    static void compact()throws Exception{
        var f=fixture("mixed",false);String q="SELECT s6aj_feature_blocks(?::jsonb,?::timestamptz,30,?::int)::text";
        String at=f.observed().plusSeconds(30*86400L).toString(),late=f.observed().plusSeconds(30*86400L).plusNanos(1000).toString();
        var all=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),at,null)));
        assertEquals(4,all.size());var ord=new ArrayList<Integer>();var types=new ArrayList<String>();
        for(var item:all){assertEquals(3,item.size());ord.add(item.path("itemOrdinal").asInt());types.add(item.path("blockType").asText());assertEquals(f.observed().toString(),item.path("observedAt").asText());}
        assertEquals(List.of(2,4,5,7),ord);assertEquals(List.of("FEATURED_SNIPPET","FEATURED_SNIPPET","PEOPLE_ALSO_ASK","PEOPLE_ALSO_ASK"),types);
        assertEquals("[]",in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),late,null)));
        for(int ordinal:List.of(1,3,6,8,500))assertEquals("[]",in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),at,ordinal)));
        for(int i=0;i<ord.size();i++){int ordinal=ord.get(i);var one=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),at,ordinal)));assertEquals(1,one.size());assertEquals(all.get(i),one.get(0));}
        for(int ordinal:List.of(0,501)){var error=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject(q,String.class,f.receipt(),at,ordinal)));assertEquals("XX000",state(error));}
        var corrected=fixture("corrected",false);assertEquals("[]",in(ws1,()->runtime.queryForObject(q,String.class,corrected.receipt(),corrected.observed().plusSeconds(1).toString(),null)));
        var empty=fixture("empty",false);assertEquals("[]",in(ws1,()->runtime.queryForObject(q,String.class,empty.receipt(),empty.observed().plusSeconds(1).toString(),null)));
        // A forged summary cannot create an actual feature item, even in pure derivation.
        var altered=(com.fasterxml.jackson.databind.node.ObjectNode)V071_JSON.readTree(f.receipt());
        ((com.fasterxml.jackson.databind.node.ObjectNode)altered.path("counts")).put("featuredSnippetItems",3);
        var wrong=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject(q,String.class,altered.toString(),at,null)));assertEquals("XX000",state(wrong));
    }
}
