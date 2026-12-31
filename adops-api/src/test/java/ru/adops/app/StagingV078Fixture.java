package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;
import static ru.adops.app.CrawlSeoCompletionNativeFixture.*;

/** Retained historical V011 lifecycle, V35 archive and V36 fail-closed restricted proof probes. */
final class StagingV078Fixture {
    private StagingV078Fixture(){}
    private static final UUID archiveProject=UUID.randomUUID(),archiveConfig=UUID.randomUUID(),archivePlan=UUID.randomUUID(),archiveRun=UUID.randomUUID();
    private static final String archiveKey=UUID.randomUUID().toString();
    private static String archiveHash;private static List<String> archiveRows;
    private static List<String> raw(org.springframework.jdbc.core.JdbcTemplate db){return List.of(
        db.queryForObject("SELECT (to_jsonb(p)-'n09_policy')::text FROM s6_stored_plan p WHERE id=?",String.class,archivePlan),
        db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,archiveRun),
        db.queryForObject("SELECT coalesce(jsonb_agg(to_jsonb(e) ORDER BY id),'[]')::text FROM s6_stored_evidence e WHERE run_id=?",String.class,archiveRun),
        db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,archiveRun));}
    static void seed(DataSource ds)throws Exception{
        var tm=new DataSourceTransactionManager(ds);var tx=new TransactionTemplate(tm);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V078 V35 synthetic");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);});
        Instant end=Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        var source=create(owner,tm,V071_JSON,oldWs,archiveProject,archiveConfig,oldActor,end.minusSeconds(1),end,1,1,1);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected=V071_JSON.valueToTree(List.of(new StoredImportRepository.SourceSelection(SOURCE,source.id()))).toString();
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"F-09\",\"S-17\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
            assertEquals("stored-import-evaluator-v35",owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivePlan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",oldWs,archiveProject,archiveRun,archivePlan,oldActor,archiveHash,archiveKey,HASH);
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                SELECT ?,?,?,'F-09','2026-12-23-v1','COMPLETED',q->>'verdict',false,q->'reasonCodes',q->'missingSources','[]',(q->>'matched')::int,(q->>'omitted')::int
                FROM s6_stored_plan p CROSS JOIN LATERAL (SELECT s6al_expected(p) AS q) x WHERE p.id=?
                """,oldWs,archiveProject,archiveRun,archivePlan);
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-17','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun);archiveRows=raw(owner);
        });
    }
    private static StoredImportRepository repo(){return new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));}
    static void archive(){
        var r=repo();assertEquals(archiveRows,in(oldWs,()->raw(runtime)));var p=r.getPlan(oldWs,archiveProject,oldActor,archivePlan);
        assertEquals("stored-import-evaluator-v35",p.evaluatorRevision());assertEquals(List.of(RULE),p.unsupportedRuleIds());assertEquals(List.of("F-09"),p.supportedRuleIds());assertEquals(archiveHash,p.planHash());
        var run=r.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=r.rules(oldWs,archiveProject,oldActor,archiveRun);var skipped=rows.stream().filter(x->x.ruleId().equals(RULE)).findFirst().orElseThrow();
        assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());assertTrue(skipped.evidenceIds().isEmpty());assertTrue(r.evidence(oldWs,archiveProject,oldActor,archiveRun).isEmpty());
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,r.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V35 cannot upgrade");}));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();assertEquals(8,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6am_%'",Integer.class));
        assertEquals(8,runtime.queryForObject("""
            SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace JOIN pg_roles r ON r.oid=p.proowner
            WHERE n.nspname='public' AND p.proname LIKE 's6am_%' AND r.rolname='adops_owner' AND NOT p.prosecdef
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            """,Integer.class));
        String fn="s6am_crawlseo_source_data(uuid,uuid,uuid,uuid,timestamptz,int,boolean)";
        for(var change:List.of(List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),
            List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION "+fn+" FROM adops_runtime"),
            List.of("REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_runtime","GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime"),
            List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){
            owner.execute(change.getFirst());try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}finally{owner.execute(change.getLast());}
        }
        owner.execute("CREATE FUNCTION s6am_expected(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}finally{owner.execute("DROP FUNCTION s6am_expected(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='078'");try{assertThrows(IllegalStateException.class,guard::verify);}finally{owner.update("UPDATE flyway_schema_history SET version='078' WHERE version='999'");}guard.verify();
    }
    private record Fixture(UUID p,UUID cfg,Original source){}
    private static Fixture fixture()throws Exception{
        UUID project=UUID.randomUUID(),cfg=UUID.randomUUID();in(ws1,()->{runtime.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,'V078 synthetic')",ws1,project);
            runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",ws1,project,cfg);runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",cfg,ws1,project);return true;});
        Instant end=Instant.now().minusSeconds(8).truncatedTo(ChronoUnit.MICROS);return new Fixture(project,cfg,create(runtime,new DataSourceTransactionManager(runtimeSource),V071_JSON,ws1,project,cfg,principal,end.minusNanos(7_000),end,19,3,3));
    }
    private static StoredImportRepository.Plan plan(Fixture f,List<String> rules){return repo().createPlan(ws1,f.p,principal,f.cfg,"2026-12-23-v1",rules,List.of(new StoredImportRepository.SourceSelection(SOURCE,f.source.id())),30,List.of());}
    private static StoredImportRepository.Run run(Fixture f,StoredImportRepository.Plan p){return repo().launch(ws1,f.p,principal,p.planId(),p.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);}
    private static UUID leaf(Fixture f,UUID run,String source,UUID imported,String kind,String sha,Integer ordinal){
        UUID id=UUID.randomUUID();assertEquals(1,runtime.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,?,?,?,?,?)",ws1,f.p,run,id,source,imported,sha,kind,ordinal));return id;
    }
    private static void rollback(Fixture f,UUID id){for(String table:List.of("s6_stored_run","s6_stored_evidence","s6_stored_rule_result"))assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM "+table+" WHERE project_id=? AND "+(table.equals("s6_stored_run")?"id":"run_id")+"=?",Integer.class,f.p,id)));}
    static void raw()throws Exception{
        var f=fixture();var r=repo();var p=plan(f,List.of(RULE));var genuine=run(f,p);var rule=r.rules(ws1,f.p,principal,genuine.runId()).getFirst();assertEquals("PARTIAL",rule.verdict());assertEquals(List.of("RETAINED_CRAWLSEO_COMPLETION"),rule.reasonCodes());assertEquals(MISSING,rule.missingSources());
        var actual=r.evidence(ws1,f.p,principal,genuine.runId()).getFirst();assertEquals(KIND,actual.kind());assertNull(actual.ordinal());assertEquals(f.source.digest(),actual.normalizedSha256());assertEquals("0.000007",actual.crawlSeoCompletion().durationSeconds());
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.p,genuine.runId())));
        for(String forged:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_HASH","ORDINAL","OLD_KIND","DUPLICATE","PASS","FAIL","WRONG_REASON","MISSING","COUNT","FOREIGN_REF","ORPHAN")){
            var pending=plan(f,List.of(RULE));UUID id=UUID.randomUUID();var failure=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(pending,f.p,id);
                UUID ref=leaf(f,id,forged.equals("WRONG_SOURCE")?"CANONRY":SOURCE,forged.equals("WRONG_IMPORT")?UUID.randomUUID():f.source.id(),forged.equals("OLD_KIND")?"CRAWL":KIND,forged.equals("WRONG_HASH")?HASH:f.source.digest(),forged.equals("ORDINAL")?1:null);
                if(forged.equals("DUPLICATE"))leaf(f,id,SOURCE,f.source.id(),KIND,f.source.digest(),null);
                runtime.update("""
                    INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                    VALUES(?,?,?,'S-17','2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,0)
                    """,ws1,f.p,id,forged.equals("PASS")?"PASS":forged.equals("FAIL")?"FAIL":"PARTIAL",
                    forged.equals("WRONG_REASON")?"[\"RULE_UNSUPPORTED\"]":"[\"RETAINED_CRAWLSEO_COMPLETION\"]",forged.equals("MISSING")?"[]":V071_JSON.valueToTree(MISSING).toString(),
                    V071_JSON.valueToTree(forged.equals("ORPHAN")?List.of():forged.equals("FOREIGN_REF")?rule.evidenceIds():List.of(ref)).toString(),forged.equals("COUNT")?2:1);return true;
            }),forged);if(forged.equals("DUPLICATE"))assertTrue(Set.of("P0001","23505").contains(state(failure)),forged);else assertEquals("P0001",state(failure),forged);rollback(f,id);
        }
        var old=plan(f,List.of("A-16"));assertNotEquals(REVISION,old.evaluatorRevision());UUID id=UUID.randomUUID();var denial=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(old,f.p,id);leaf(f,id,SOURCE,f.source.id(),KIND,f.source.digest(),null);return true;}));assertEquals("P0001",state(denial));rollback(f,id);
        var pending=plan(f,List.of(RULE));UUID deferred=UUID.randomUUID();var fail=assertThrows(RuntimeException.class,()->in(ws1,()->{v070RawStart(pending,f.p,deferred);leaf(f,deferred,SOURCE,f.source.id(),KIND,f.source.digest(),null);return true;}));
        Throwable cause=fail;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();assertEquals("XX000",assertInstanceOf(SQLException.class,cause).getSQLState());assertTrue(cause.getMessage().contains("INVALID_STORED_RESULT"));rollback(f,deferred);
        for(String table:List.of("s3_crawlseo_result","s3_crawlseo_event","s3_crawlseo_intent"))assertThrows(DataAccessException.class,()->in(ws1,()->{runtime.execute("DELETE FROM "+table+" WHERE import_id='"+f.source.id()+"'");return true;}));
        assertThrows(DataAccessException.class,()->in(ws1,()->runtime.update("UPDATE s3_crawlseo_import SET status='FAILED',reason='INTERNAL_ERROR' WHERE id=?",f.source.id())));
    }
    private static String proof(Fixture f,UUID id,Instant at,boolean strict){return in(ws1,()->runtime.queryForObject("SELECT s6am_crawlseo_source_data(?,?,?,?,?::timestamptz,30,?)::text",String.class,ws1,f.p,f.cfg,id,at.toString(),strict));}
    private static void mutate(Fixture f,String table,String assignment,boolean reseal){
        var tx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());
            owner.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");assertEquals(1,owner.update("UPDATE "+table+" SET "+assignment+" WHERE workspace_id=? AND project_id=? AND "+(table.equals("s3_crawlseo_import")?"id":"import_id")+"=?"+(table.equals("s3_crawlseo_event")?" AND event='READ_RESERVED'":""),ws1,f.p,f.source.id()));
            if(reseal)owner.update("UPDATE s3_crawlseo_result r SET normalized_sha256=encode(sha256(convert_to(s3_crawlseo_normalized(r)::text,'UTF8')),'hex') WHERE workspace_id=? AND import_id=?",ws1,f.source.id());
            owner.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");});
    }
    private static String originalRow(Fixture f,String table){return in(ws1,()->runtime.queryForObject("SELECT to_jsonb(x)::text FROM "+table+" x WHERE workspace_id=? AND project_id=? AND import_id=?"+(table.equals("s3_crawlseo_event")?" AND event='READ_RESERVED'":""),String.class,ws1,f.p,f.source.id()));}
    private static void removeOrRestore(Fixture f,String table,String row,boolean remove){
        var tx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());
            owner.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");
            if(remove)assertEquals(1,owner.update("DELETE FROM "+table+" WHERE workspace_id=? AND project_id=? AND import_id=?"+(table.equals("s3_crawlseo_event")?" AND event='READ_RESERVED'":""),ws1,f.p,f.source.id()));
            else assertEquals(1,owner.update("INSERT INTO "+table+" SELECT * FROM jsonb_populate_record(NULL::"+table+",?::jsonb)",row));
            owner.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");});
    }
    static void proof()throws Exception{
        var f=fixture();var p=plan(f,List.of(RULE));var committed=run(f,p);var repo=repo();var expected=proof(f,f.source.id(),p.createdAt(),false);
        assertTrue(V071_JSON.readTree(expected).path("receipt").has("crawlFinishedEpoch"));
        assertEquals("P0002",state(assertThrows(DataAccessException.class,()->proof(f,UUID.randomUUID(),p.createdAt(),true))));
        assertEquals("XX000",state(assertThrows(DataAccessException.class,()->proof(f,UUID.randomUUID(),p.createdAt(),false))));
        // Frozen exact inclusive cutoff and one microsecond stale, independent of recent import time.
        Instant cutoff=f.source.result().crawlFinishedAt().plusSeconds(30*86400L);
        assertEquals("FRESH",V071_JSON.readTree(proof(f,f.source.id(),cutoff,false)).path("source").path("freshness").asText());
        assertEquals("STALE",V071_JSON.readTree(proof(f,f.source.id(),cutoff.plusNanos(1000),false)).path("source").path("freshness").asText());
        String severity=V071_JSON.valueToTree(f.source.result().bySeverity()).toString().replace("'","''");
        String issues=V071_JSON.valueToTree(f.source.result().issues()).toString().replace("'","''");
        record Corrupt(String table,String set,String restore,boolean reseal){}
        for(var test:List.of(
            new Corrupt("s3_crawlseo_import","request_sha256='"+HASH+"'","request_sha256='"+f.source.run().requestSha256()+"'",false),
            new Corrupt("s3_crawlseo_import","status='FAILED',reason='INTERNAL_ERROR'","status='COMPLETED',reason=NULL",false),
            new Corrupt("s3_crawlseo_intent","endpoint_path='/api/v1/sites/site1/crawls/other/issues?limit=500'","endpoint_path='/api/v1/sites/site1/crawls/crawl1/issues?limit=500'",false),
            new Corrupt("s3_crawlseo_intent","request_sha256='"+HASH+"'","request_sha256='"+f.source.run().requestSha256()+"'",false),
            new Corrupt("s3_crawlseo_event","attempt=0","attempt=1",false),
            new Corrupt("s3_crawlseo_result","normalized_sha256='"+HASH+"'","normalized_sha256='"+f.source.digest()+"'",false),
            new Corrupt("s3_crawlseo_result","by_severity=jsonb_set(by_severity,'{WARNING}','\"3\"')","by_severity='"+severity+"'::jsonb",true),
            new Corrupt("s3_crawlseo_result","issues=jsonb_set(issues,'{0,sameDomain}','\"true\"')","issues='"+issues+"'::jsonb",true),
            new Corrupt("s3_crawlseo_result","issues=jsonb_set(issues,'{0,type}','\"UNRELEASED_TYPE\"')","issues='"+issues+"'::jsonb",true),
            new Corrupt("s3_crawlseo_result","coverage='PARTIAL_LIMIT'","coverage='COMPLETE_VISIBLE_ISSUE_LIST'",true),
            new Corrupt("s3_crawlseo_result","noindex_warning='{\"noindexPages\":0,\"fetchedPages\":1}'::jsonb","noindex_warning=NULL",true),
            new Corrupt("s3_crawlseo_result","recorded_at='infinity'::timestamptz","recorded_at='"+f.source.result().recordedAt()+"'::timestamptz",false))){
            mutate(f,test.table(),test.set(),test.reseal());try{
                for(boolean strict:List.of(true,false)){var e=assertThrows(DataAccessException.class,()->proof(f,f.source.id(),p.createdAt(),strict),test.set());assertEquals("XX000",state(e),test.set());assertTrue(e.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));}
                assertThrows(RuntimeException.class,()->repo.getRun(ws1,f.p,principal,committed.runId()),test.set());
            }finally{mutate(f,test.table(),test.restore(),test.reseal());}
            assertEquals(expected,proof(f,f.source.id(),p.createdAt(),false),test.set());
        }
        for(String table:List.of("s3_crawlseo_event","s3_crawlseo_result")){
            String original=originalRow(f,table);removeOrRestore(f,table,original,true);
            try{for(boolean strict:List.of(true,false)){var e=assertThrows(DataAccessException.class,()->proof(f,f.source.id(),p.createdAt(),strict));assertEquals("XX000",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));}}
            finally{removeOrRestore(f,table,original,false);}
            assertEquals(original,originalRow(f,table));assertEquals(expected,proof(f,f.source.id(),p.createdAt(),false));
        }
        assertEquals(committed,repo.getRun(ws1,f.p,principal,committed.runId()));
    }
    static void dispatch()throws Exception{
        var names=List.of("CRAWLSEO","GSC_PAGE_CSV","OPENSEO","GSC_QUERY_CSV","SERP_ADVANCED_OWNER","SERP_ADVANCED_CORPUS_OWNER","CANONRY_GRAPH","GSC_QUERY_PAGE_DAY_CSV","BROWSER_COMPARISON_REPORT","ELMO_AUDIT_MANIFEST_OWNER","ELMO");
        var cfg=UUID.randomUUID();var snapshots=new HashMap<String,StoredImportRepository.SourceSnapshot>();
        for(String n:names)snapshots.put(n,new StoredImportRepository.SourceSnapshot(n,UUID.randomUUID(),cfg,"fixture","fixture",HASH,HASH,Instant.EPOCH,Instant.EPOCH,"FIXTURE","STALE"));
        for(var old:List.of(List.<String>of(),List.of("A-16"),List.of("M-77"),List.of("N-01"),List.of("F-09"),List.of("S-06"),List.of("N-04"),List.of("N-03","N-14","N-15"),List.of("F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("N-36"),List.of("N-07"),List.of("M-46"),List.of("N-26"),List.of("S-16"),List.of("F-17"),List.of("F-17","N-26"),List.of("F-17","N-03","N-14","N-15"))){
            var rules=new ArrayList<>(old);rules.add(RULE);
            for(var selection:List.of(List.of("CRAWLSEO"),List.of("GSC_PAGE_CSV"),List.of("CRAWLSEO","GSC_PAGE_CSV"),List.of("CRAWLSEO","GSC_QUERY_CSV"),List.of("GSC_PAGE_CSV","OPENSEO"),List.of("CRAWLSEO","OPENSEO","GSC_PAGE_CSV"),List.of("CRAWLSEO","GSC_PAGE_CSV","OPENSEO","GSC_QUERY_CSV","SERP_ADVANCED_OWNER","SERP_ADVANCED_CORPUS_OWNER"),List.of("CRAWLSEO","SERP_ADVANCED_OWNER"),List.of("CRAWLSEO","SERP_ADVANCED_CORPUS_OWNER"),List.of("CRAWLSEO","CANONRY_GRAPH"),List.of("CRAWLSEO","GSC_QUERY_PAGE_DAY_CSV"),List.of("CRAWLSEO","BROWSER_COMPARISON_REPORT"),List.of("CRAWLSEO","ELMO_AUDIT_MANIFEST_OWNER"),List.of("ELMO","CRAWLSEO"),List.of("CRAWLSEO","ELMO","ELMO_AUDIT_MANIFEST_OWNER"),List.of("ELMO","SERP_ADVANCED_CORPUS_OWNER","CRAWLSEO"))){
                var ss=selection.stream().map(snapshots::get).toList();var selections=ss.stream().map(x->new StoredImportRepository.SourceSelection(x.source(),x.importId())).toList();var expected=StoredImportEvaluator.crawlResidualSelections(rules,selections);
                var j=V071_JSON.createObjectNode().put("evaluator_revision",REVISION);j.set("rule_ids",V071_JSON.valueToTree(rules));j.set("sources",V071_JSON.valueToTree(selections));
                String rq=j.path("rule_ids").toString(),sq=j.path("sources").toString();
                if(expected==null){assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6am_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,?::jsonb))",String.class,j.toString()),rules+" / "+selection);continue;}
                var actual=V071_JSON.readTree(runtime.queryForObject("SELECT s6am_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,REVISION,rq,sq));assertEquals(V071_JSON.valueToTree(expected),actual,rules+" / "+selection);
                assertEquals(StoredImportEvaluator.crawlPriorRevision(rules,ss),runtime.queryForObject("SELECT s6am_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,?::jsonb))",String.class,j.toString()),rules+" / "+selection);
            }
        }
        for(String literal:List.of("stored-import-evaluator-v1","stored-import-evaluator-v35","not-a-revision"))assertEquals(literal,runtime.queryForObject("SELECT s6am_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,jsonb_build_object('evaluator_revision',?::text)))",String.class,literal));
        assertNull(runtime.queryForObject("SELECT s6am_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,'{}'::jsonb))",String.class));
        for(String bad:List.of("{}","{\"rule_ids\":null,\"sources\":[]}","{\"rule_ids\":[\"S-17\"],\"sources\":null}","{\"rule_ids\":[\"S-17\"],\"sources\":{}}","{\"rule_ids\":[\"S-17\",\"S-17\"],\"sources\":[]}")){
            var j=(com.fasterxml.jackson.databind.node.ObjectNode)V071_JSON.readTree(bad);j.put("evaluator_revision",REVISION);assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6am_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,?::jsonb))",String.class,j.toString()));
        }
    }
    static void chronology()throws Exception{
        var f=fixture();var binding=new ru.adops.app.connector.crawlseo.CrawlSeoConnector.Binding(ws1,f.p,UUID.randomUUID(),java.net.URI.create("https://crawlseo.internal:8443"),"fixture-only-ref","v0.4.0","site1","example.com");
        String hash=CrawlSeoGate.digest(binding,"10.1.2.3");var nativeRepo=new CrawlSeoImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));
        var queued=nativeRepo.create(binding,hash,principal,"chronology-fixture",UUID.randomUUID().toString(),f.cfg,binding.siteId(),binding.expectedDomain(),hash);
        var claim=nativeRepo.claim(binding,hash).orElseThrow();var reservation=nativeRepo.reserveRead(claim,binding,hash);assertTrue(reservation.allowed());assertTrue(reservation.newlyIssued());
        // Persisted original contract permits fetchedAt equal to issue, even before READ_RESERVED event timestamp.
        // No assertion that final persisted finish must be within the original lease after validation.
        var sql="""
            INSERT INTO s3_crawlseo_result(workspace_id,project_id,import_id,intent_id,attempt,connector_id,binding_sha256,site_id,crawl_id,source_version,normalizer_revision,
                fetched_at,crawl_started_at,crawl_finished_at,pages_found,provider_issues_found,health_score,visible_total,by_severity,noindex_pages,noindex_warning,
                requested_limit,coverage,issues,raw_response_sha256,raw_response_bytes,normalized_sha256)
            SELECT a.workspace_id,a.project_id,a.id,i.id,1,a.connector_id,a.binding_sha256,a.site_id,a.crawl_id,a.source_version,'crawlseo-issues-v1',
                i.issued_at,i.issued_at-interval '7 microseconds',i.issued_at,0,?,NULL,?,jsonb_build_object('CRITICAL',0,'WARNING',?,'INFO',0),0,NULL,500,
                'COMPLETE_VISIBLE_ISSUE_LIST',?::jsonb,?,100,? FROM s3_crawlseo_import a JOIN s3_crawlseo_intent i ON i.workspace_id=a.workspace_id AND i.project_id=a.project_id AND i.import_id=a.id WHERE a.id=?
            """;
        var rows=V071_JSON.createArrayNode();for(int n=0;n<501;n++)rows.addObject().put("severity","WARNING").put("type","MISSING_TITLE").put("urlSha256",HASH).put("sameDomain",true);
        assertThrows(DataAccessException.class,()->in(ws1,()->{runtime.queryForObject("SELECT set_config('adops.crawlseo_enabled','on',true)",String.class);runtime.queryForObject("SELECT set_config('adops.crawlseo_binding_sha256',?,true)",String.class,hash);
            runtime.update(sql,501,501,501,rows.toString(),HASH,HASH,queued.id());return true;}));
        assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM s3_crawlseo_result WHERE import_id=?",Integer.class,queued.id())));
        in(ws1,()->{runtime.queryForObject("SELECT set_config('adops.crawlseo_enabled','on',true)",String.class);runtime.queryForObject("SELECT set_config('adops.crawlseo_binding_sha256',?,true)",String.class,hash);
            assertEquals(1,runtime.update(sql,0,0,0,"[]",HASH,HASH,queued.id()));assertEquals(1,runtime.update("UPDATE s3_crawlseo_import SET status='COMPLETED' WHERE id=?",queued.id()));return true;});
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT r.fetched_at=i.issued_at AND r.fetched_at<=e.created_at AND r.crawl_finished_at>=a.started_at FROM s3_crawlseo_result r JOIN s3_crawlseo_intent i ON i.id=r.intent_id JOIN s3_crawlseo_event e ON e.workspace_id=r.workspace_id AND e.import_id=r.import_id AND e.event='READ_RESERVED' JOIN s3_crawlseo_import a ON a.id=r.import_id AND a.workspace_id=r.workspace_id WHERE r.import_id=?",Boolean.class,queued.id())));
        var p=repo().createPlan(ws1,f.p,principal,f.cfg,"2026-12-23-v1",List.of(RULE),List.of(new StoredImportRepository.SourceSelection(SOURCE,queued.id())),30,List.of());
        var run=repo().launch(ws1,f.p,principal,p.planId(),p.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);var ev=repo().evidence(ws1,f.p,principal,run.runId()).getFirst();
        assertEquals("0.000007",ev.crawlSeoCompletion().durationSeconds());assertEquals(0,ev.crawlSeoCompletion().pagesFound());
    }
}
