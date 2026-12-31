package ru.adops.app;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin;
import java.sql.SQLException;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.sql.DataSource;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;
import static ru.adops.app.LighthouseReportInventoryNativeFixture.*;

/** Restricted V079 proof and archived V036 invariants. All source fixtures use native parsers. */
final class StagingV079Fixture {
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
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V079 V36 synthetic");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);});
        Instant end=Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        var source=CrawlSeoCompletionNativeFixture.create(owner,tm,V071_JSON,oldWs,archiveProject,archiveConfig,oldActor,end.minusSeconds(1),end,1,1,1);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected=V071_JSON.valueToTree(List.of(new StoredImportRepository.SourceSelection("CRAWLSEO",source.id()))).toString();
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"A-16\",\"S-07\",\"S-17\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
            assertEquals("stored-import-evaluator-v36",owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivePlan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",oldWs,archiveProject,archiveRun,archivePlan,oldActor,archiveHash,archiveKey,HASH);
            UUID generic=UUID.randomUUID(),completion=UUID.randomUUID();
            owner.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,'CRAWLSEO',?,?,'CRAWL',NULL)",oldWs,archiveProject,archiveRun,generic,source.id(),source.digest());
            owner.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,'CRAWLSEO',?,?,'CRAWLSEO_COMPLETION',NULL)",oldWs,archiveProject,archiveRun,completion,source.id(),source.digest());
            // A16 and S17 exact released result shapes, from old original immutable proof; no current evaluator used.
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-17','2026-12-23-v1','COMPLETED','PARTIAL',false,?::jsonb,?::jsonb,?::jsonb,1,0)
                """,oldWs,archiveProject,archiveRun,V071_JSON.valueToTree(List.of("RETAINED_CRAWLSEO_COMPLETION")).toString(),V071_JSON.valueToTree(CrawlSeoCompletionNativeFixture.MISSING).toString(),V071_JSON.valueToTree(List.of(completion)).toString());
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'A-16','2026-12-23-v1','COMPLETED','PARTIAL',false,'["SOURCE_COMPLETENESS_UNPROVEN"]','["GSC","GA4","BASELINE"]',?::jsonb,1,0)
                """,oldWs,archiveProject,archiveRun,V071_JSON.valueToTree(List.of(generic)).toString());
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-07','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun);
            archiveRows=raw(owner);
        });
    }
    private static StoredImportRepository repo(){return new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));}
    static void archive(){
        var r=repo();assertEquals(archiveRows,in(oldWs,()->raw(runtime)));var p=r.getPlan(oldWs,archiveProject,oldActor,archivePlan);
        assertEquals("stored-import-evaluator-v36",p.evaluatorRevision());assertEquals(List.of(RULE),p.unsupportedRuleIds());assertEquals(List.of("A-16","S-17"),p.supportedRuleIds());assertEquals(archiveHash,p.planHash());
        var run=r.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=r.rules(oldWs,archiveProject,oldActor,archiveRun);var skipped=rows.stream().filter(x->x.ruleId().equals(RULE)).findFirst().orElseThrow();
        assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());assertTrue(skipped.evidenceIds().isEmpty());assertEquals(2,r.evidence(oldWs,archiveProject,oldActor,archiveRun).size());
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,r.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V36 cannot upgrade");}));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals(79,runtime.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        assertEquals(728,runtime.queryForObject("SELECT count(DISTINCT p.proname)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(729,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(1,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname='s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(8,runtime.queryForObject("""
            SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace JOIN pg_roles r ON r.oid=p.proowner
            WHERE n.nspname='public' AND p.proname LIKE 's6an_%' AND r.rolname='adops_owner' AND NOT p.prosecdef
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            """,Integer.class));
        String fn="s6an_lighthouse_source_data(uuid,uuid,uuid,uuid,timestamptz,int,boolean)";
        for(var change:List.of(List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION "+fn+" FROM adops_runtime"),List.of("REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_runtime","GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime"),List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){
            owner.execute(change.getFirst());try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}finally{owner.execute(change.getLast());}
        }
        owner.execute("CREATE FUNCTION s6an_expected(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}finally{owner.execute("DROP FUNCTION s6an_expected(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='079'");try{assertThrows(IllegalStateException.class,guard::verify);}finally{owner.update("UPDATE flyway_schema_history SET version='079' WHERE version='999'");}guard.verify();
    }
    private record Fixture(UUID p,UUID cfg,Saved source){}
    private static Fixture fixture(){
        UUID project=UUID.randomUUID(),cfg=UUID.randomUUID();in(ws1,()->{runtime.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,'V079 synthetic')",ws1,project);runtime.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",ws1,project,cfg);runtime.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",cfg,ws1,project);return true;});
        Instant obs=Instant.now().minusSeconds(8).truncatedTo(ChronoUnit.MICROS);
        return new Fixture(project,cfg,create(runtime,new DataSourceTransactionManager(runtimeSource),V071_JSON,ws1,project,cfg,principal,obs,DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,measuredAll(),500));
    }
    private static StoredImportRepository.Plan plan(Fixture f,List<String> rules){return repo().createPlan(ws1,f.p,principal,f.cfg,"2026-12-23-v1",rules,List.of(new StoredImportRepository.SourceSelection(SOURCE,f.source.id())),30,List.of());}
    private static StoredImportRepository.Run run(Fixture f,StoredImportRepository.Plan p){return repo().launch(ws1,f.p,principal,p.planId(),p.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);}
    private static UUID leaf(Fixture f,UUID run,String source,UUID imported,String kind,String sha,Integer ordinal){
        UUID id=UUID.randomUUID();assertEquals(1,runtime.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,?,?,?,?,?)",ws1,f.p,run,id,source,imported,sha,kind,ordinal));return id;
    }
    private static void rollback(Fixture f,UUID id){for(String table:List.of("s6_stored_run","s6_stored_evidence","s6_stored_rule_result"))assertEquals(0,in(ws1,()->runtime.queryForObject("SELECT count(*)::int FROM "+table+" WHERE project_id=? AND "+(table.equals("s6_stored_run")?"id":"run_id")+"=?",Integer.class,f.p,id)));}
    static void raw()throws Exception{
        var f=fixture();var r=repo();var p=plan(f,List.of(RULE));var genuine=run(f,p);var rule=r.rules(ws1,f.p,principal,genuine.runId()).getFirst();assertEquals("PARTIAL",rule.verdict());assertEquals(List.of(POS),rule.reasonCodes());assertEquals(MISSING,rule.missingSources());
        var actual=r.evidence(ws1,f.p,principal,genuine.runId()).getFirst();assertEquals(KIND,actual.kind());assertNull(actual.ordinal());assertEquals(f.source.receipt().normalizedSha256(),actual.normalizedSha256());assertEquals("12.8.2",actual.lighthouseReportMeta().lighthouseVersion());
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.p,genuine.runId())));
        for(String forged:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_HASH","ORDINAL","OLD_KIND","DUPLICATE","PASS","FAIL","WRONG_REASON","MISSING","COUNT","FOREIGN_REF","ORPHAN")){
            var pending=plan(f,List.of(RULE));UUID id=UUID.randomUUID();var failure=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(pending,f.p,id);UUID ref=leaf(f,id,forged.equals("WRONG_SOURCE")?"CANONRY":SOURCE,forged.equals("WRONG_IMPORT")?UUID.randomUUID():f.source.id(),forged.equals("OLD_KIND")?"LIGHTHOUSE_AUDIT":KIND,forged.equals("WRONG_HASH")?HASH:f.source.receipt().normalizedSha256(),forged.equals("ORDINAL")?1:null);
                if(forged.equals("DUPLICATE"))leaf(f,id,SOURCE,f.source.id(),KIND,f.source.receipt().normalizedSha256(),null);
                runtime.update("""
                    INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                    VALUES(?,?,?,'S-07','2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,0)
                    """,ws1,f.p,id,forged.equals("PASS")?"PASS":forged.equals("FAIL")?"FAIL":"PARTIAL",forged.equals("WRONG_REASON")?"[\"RULE_UNSUPPORTED\"]":V071_JSON.valueToTree(List.of(POS)).toString(),forged.equals("MISSING")?"[]":V071_JSON.valueToTree(MISSING).toString(),V071_JSON.valueToTree(forged.equals("ORPHAN")?List.of():forged.equals("FOREIGN_REF")?rule.evidenceIds():List.of(ref)).toString(),forged.equals("COUNT")?2:1);return true;
            }),forged);if(forged.equals("DUPLICATE"))assertTrue(Set.of("P0001","23505").contains(state(failure)),forged);else assertEquals("P0001",state(failure),forged);rollback(f,id);
        }
        var old=plan(f,List.of("S-04"));assertEquals("stored-import-evaluator-v8",old.evaluatorRevision());UUID legacyRun=UUID.randomUUID();
        var legacyDenial=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(old,f.p,legacyRun);leaf(f,legacyRun,SOURCE,f.source.id(),KIND,f.source.receipt().normalizedSha256(),null);return true;}));assertEquals("P0001",state(legacyDenial));rollback(f,legacyRun);
        var mix=plan(f,List.of(RULE,"S-04"));UUID assigned=UUID.randomUUID();var cross=assertThrows(DataAccessException.class,()->in(ws1,()->{
            v070RawStart(mix,f.p,assigned);UUID ref=leaf(f,assigned,SOURCE,f.source.id(),KIND,f.source.receipt().normalizedSha256(),null);
            runtime.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-04','2026-12-23-v1','COMPLETED','PARTIAL',false,'["RETAINED_LIGHTHOUSE_DIAGNOSTIC_AVAILABILITY"]','["EXPECTED_TEMPLATE_DEVICE_INVENTORY","INDEPENDENT_TRANSFER_VALIDATION","UNCOVERED_TEMPLATE_DEVICE_MEASUREMENTS"]',?::jsonb,1,0)
                """,ws1,f.p,assigned,V071_JSON.valueToTree(List.of(ref)).toString());return true;
        }));assertEquals("P0001",state(cross));rollback(f,assigned);
        var pending=plan(f,List.of(RULE));UUID deferred=UUID.randomUUID();var denied=assertThrows(RuntimeException.class,()->in(ws1,()->{v070RawStart(pending,f.p,deferred);leaf(f,deferred,SOURCE,f.source.id(),KIND,f.source.receipt().normalizedSha256(),null);return true;}));
        Throwable cause=denied;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();assertEquals("XX000",assertInstanceOf(SQLException.class,cause).getSQLState());assertTrue(cause.getMessage().contains("INVALID_STORED_RESULT"));rollback(f,deferred);
        for(String table:List.of("s3_lighthouse_report_import","s3_lighthouse_report_preview"))assertThrows(DataAccessException.class,()->in(ws1,()->runtime.update("DELETE FROM "+table+" WHERE project_id=?",f.p)));
    }
    private static String proof(Fixture f,UUID id,Instant at,boolean strict){return in(ws1,()->runtime.queryForObject("SELECT s6an_lighthouse_source_data(?,?,?,?,?::timestamptz,30,?)::text",String.class,ws1,f.p,f.cfg,id,at.toString(),strict));}
    private static void mutate(Fixture f,String table,String assignment){
        var tx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());
            owner.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");assertEquals(1,owner.update("UPDATE "+table+" SET "+assignment+" WHERE workspace_id=? AND project_id=? AND id=?",ws1,f.p,table.endsWith("preview")?f.source.previewId():f.source.id()));
            owner.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");});
    }
    static void proof()throws Exception{
        var f=fixture();var r=repo();var p=plan(f,List.of(RULE));var committed=run(f,p);String original=proof(f,f.source.id(),p.createdAt(),false);
        Instant cutoff=f.source.receipt().observedAt().plusSeconds(30*86400L);
        assertEquals("FRESH",V071_JSON.readTree(proof(f,f.source.id(),cutoff,false)).path("source").path("freshness").asText());assertEquals("STALE",V071_JSON.readTree(proof(f,f.source.id(),cutoff.plusNanos(1000),false)).path("source").path("freshness").asText());
        for(boolean strict:List.of(true,false)){var e=assertThrows(DataAccessException.class,()->proof(f,UUID.randomUUID(),p.createdAt(),strict));assertEquals(strict?"P0002":"XX000",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains(strict?"SOURCE_IMPORT_UNAVAILABLE":"INVALID_STORED_SOURCE"));}
        String hash=in(ws1,()->runtime.queryForObject("SELECT request_sha256 FROM s3_lighthouse_report_import WHERE id=?",String.class,f.source.id()));
        String receipt=in(ws1,()->runtime.queryForObject("SELECT receipt::text FROM s3_lighthouse_report_preview WHERE id=?",String.class,f.source.previewId()));
        record Corrupt(String table,String set,String restore){}
        for(var bad:List.of(new Corrupt("s3_lighthouse_report_import","request_sha256='"+HASH+"'","request_sha256='"+hash+"'"),
            new Corrupt("s3_lighthouse_report_preview","receipt=jsonb_set(receipt,'{audits,0,retainedItemCount}','99')","receipt='"+receipt.replace("'","''")+"'::jsonb"),
            new Corrupt("s3_lighthouse_report_preview","receipt=jsonb_set(receipt,'{configuredViewport,width}','10001')","receipt='"+receipt.replace("'","''")+"'::jsonb"),
            new Corrupt("s3_lighthouse_report_preview","receipt=jsonb_set(receipt,'{observedAt}','\"2026-02-31T00:00:00.000000Z\"')","receipt='"+receipt.replace("'","''")+"'::jsonb"))){
            mutate(f,bad.table(),bad.set());try{
                for(boolean strict:List.of(true,false)){var e=assertThrows(DataAccessException.class,()->proof(f,f.source.id(),p.createdAt(),strict));assertEquals("XX000",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));}
                assertThrows(RuntimeException.class,()->r.getRun(ws1,f.p,principal,committed.runId()));
            }finally{mutate(f,bad.table(),bad.restore());}
            assertEquals(original,proof(f,f.source.id(),p.createdAt(),false));
        }
        assertEquals(committed,r.getRun(ws1,f.p,principal,committed.runId()));
        // Historical proof uses the immutable original actor, not their current OWNER role.
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));
        java.util.function.Consumer<String> role=next->ownerTx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws1.toString());assertEquals(1,owner.update("UPDATE s1_member SET role=? WHERE workspace_id=? AND principal=?",next,ws1,principal));});
        role.accept("VIEWER");try{assertEquals(committed,r.getRun(ws1,f.p,principal,committed.runId()));assertEquals(original,proof(f,f.source.id(),p.createdAt(),false));}
        finally{role.accept("OWNER");}
    }
    static void dispatch()throws Exception{
        var cfg=UUID.randomUUID();var names=List.of(SOURCE,"CRAWLSEO","OPENSEO","GSC_PAGE_CSV","GSC_QUERY_CSV","SERP_ADVANCED_OWNER","SERP_ADVANCED_CORPUS_OWNER","CANONRY_GRAPH","GSC_QUERY_PAGE_DAY_CSV","BROWSER_COMPARISON_REPORT","ELMO","ELMO_AUDIT_MANIFEST_OWNER");var snapshots=new HashMap<String,StoredImportRepository.SourceSnapshot>();
        for(String n:names)snapshots.put(n,new StoredImportRepository.SourceSnapshot(n,UUID.randomUUID(),cfg,"fixture","fixture",HASH,HASH,Instant.EPOCH,Instant.EPOCH,"FIXTURE","STALE"));
        for(var old:List.of(List.<String>of(),List.of("S-17"),List.of("S-17","A-16"),List.of("S-04"),List.of("N-01"),List.of("F-09"),List.of("S-06"),List.of("N-04"),List.of("N-03","N-14","N-15"),List.of("S-17","F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("N-07"),List.of("M-46"),List.of("N-26"),List.of("F-17","N-03","N-14","N-15"))){
            var rules=new ArrayList<>(old);rules.add(RULE);
            for(var selection:List.of(List.of(SOURCE),List.of("CRAWLSEO"),List.of(SOURCE,"CRAWLSEO"),List.of("CRAWLSEO",SOURCE),List.of(SOURCE,"GSC_QUERY_CSV"),List.of("GSC_PAGE_CSV","OPENSEO",SOURCE),List.of("CRAWLSEO","GSC_PAGE_CSV","OPENSEO","GSC_QUERY_CSV","SERP_ADVANCED_OWNER","SERP_ADVANCED_CORPUS_OWNER",SOURCE),List.of(SOURCE,"SERP_ADVANCED_OWNER"),List.of(SOURCE,"SERP_ADVANCED_CORPUS_OWNER"),List.of(SOURCE,"CANONRY_GRAPH"),List.of(SOURCE,"GSC_QUERY_PAGE_DAY_CSV"),List.of(SOURCE,"BROWSER_COMPARISON_REPORT"),List.of(SOURCE,"ELMO_AUDIT_MANIFEST_OWNER"),List.of("ELMO",SOURCE),List.of(SOURCE,"ELMO","ELMO_AUDIT_MANIFEST_OWNER"))){
                var ss=selection.stream().map(snapshots::get).toList();var picks=ss.stream().map(x->new StoredImportRepository.SourceSelection(x.source(),x.importId())).toList();var expected=StoredImportEvaluator.lighthouseReportResidualSelections(rules,picks);
                var j=V071_JSON.createObjectNode().put("evaluator_revision",REVISION);j.set("rule_ids",V071_JSON.valueToTree(rules));j.set("sources",V071_JSON.valueToTree(picks));
                if(expected==null){assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6an_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,?::jsonb))",String.class,j.toString()),rules+" / "+selection);continue;}
                assertEquals(V071_JSON.valueToTree(expected),V071_JSON.readTree(runtime.queryForObject("SELECT s6an_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,REVISION,j.path("rule_ids").toString(),j.path("sources").toString())),rules+" / "+selection);
                assertEquals(StoredImportEvaluator.lighthouseReportPriorRevision(rules,ss),runtime.queryForObject("SELECT s6an_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,?::jsonb))",String.class,j.toString()));
            }
        }
    }
}
