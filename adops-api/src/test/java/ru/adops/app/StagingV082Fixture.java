package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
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

/** V082 restricted stage, exact pre-V082 V38 archive, and independent prior-Q oracle. */
final class StagingV082Fixture {
    private static final UUID archiveProject=UUID.randomUUID(),archiveConfig=UUID.randomUUID(),archivePlan=UUID.randomUUID(),archiveRun=UUID.randomUUID();
    private static final String archiveKey=UUID.randomUUID().toString(),NEW=HarHttpComparisonFreshNativeFixture.REV,OLD="stored-import-evaluator-v38";
    private static final String H=HarHttpComparisonFreshNativeFixture.H,J="GSC_QUERY_PAGE_DAY_CSV",S="SERP_ADVANCED_OWNER";
    private static String archiveHash;private static List<String> archiveRows;
    private static final String POLICY="{\"seedRowOrdinal\":1,\"country\":\"USA\",\"locationCode\":2840,\"device\":\"DESKTOP\",\"ownerDeclaredMarketPair\":true}";
    private static List<String> raw(org.springframework.jdbc.core.JdbcTemplate db){return List.of(
        db.queryForObject("SELECT to_jsonb(p)::text FROM s6_stored_plan p WHERE id=?",String.class,archivePlan),
        db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,archiveRun),
        db.queryForObject("SELECT coalesce(jsonb_agg(to_jsonb(e) ORDER BY id),'[]')::text FROM s6_stored_evidence e WHERE run_id=?",String.class,archiveRun),
        db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,archiveRun));}
    static void seed(DataSource ds)throws Exception{
        var tm=new DataSourceTransactionManager(ds);var tx=new TransactionTemplate(tm);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V082 V38 synthetic");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);});
        Instant obs=Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        var source=create(owner,tm,V071_JSON,oldWs,archiveProject,archiveConfig,oldActor,obs,DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,measuredAll(),1);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected=V071_JSON.valueToTree(List.of(new StoredImportRepository.SourceSelection(SOURCE,source.id()))).toString();
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"M-24\",\"M-X3\",\"N-09\",\"S-04\",\"S-07\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
            assertEquals(OLD,owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivePlan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",oldWs,archiveProject,archiveRun,archivePlan,oldActor,archiveHash,archiveKey,HASH);
            UUID ref=UUID.randomUUID();
            owner.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,'LIGHTHOUSE_REPORT',?,?,'LIGHTHOUSE_REPORT_META',NULL)",oldWs,archiveProject,archiveRun,ref,source.id(),source.receipt().normalizedSha256());
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-07','2026-12-23-v1','COMPLETED','PARTIAL',false,?::jsonb,?::jsonb,?::jsonb,1,0)
                """,oldWs,archiveProject,archiveRun,V071_JSON.valueToTree(List.of(POS)).toString(),V071_JSON.valueToTree(MISSING).toString(),V071_JSON.valueToTree(List.of(ref)).toString());
            var audits=new ArrayList<UUID>();for(int i=1;i<=3;i++){
                UUID aid=UUID.randomUUID();audits.add(aid);owner.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,'LIGHTHOUSE_REPORT',?,?,'LIGHTHOUSE_AUDIT',?)",oldWs,archiveProject,archiveRun,aid,source.id(),source.receipt().normalizedSha256(),i);
            }
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'S-04','2026-12-23-v1','COMPLETED','PARTIAL',false,'["RETAINED_LIGHTHOUSE_DIAGNOSTIC_AVAILABILITY"]','["EXPECTED_TEMPLATE_DEVICE_INVENTORY","INDEPENDENT_TRANSFER_VALIDATION","UNCOVERED_TEMPLATE_DEVICE_MEASUREMENTS"]',?::jsonb,3,0)
                """,oldWs,archiveProject,archiveRun,V071_JSON.valueToTree(audits).toString());
            var oldN09=new TreeSet<>(List.of("BUDGETED_PAA_EXPANSION_SELECTION","EDITORIAL_ANSWER_ACCURACY_REVIEW","INDEPENDENT_GSC_SOURCE_VERIFICATION",
                "INDEPENDENT_SERP_SOURCE_VERIFICATION","PAGE_ANSWER_CONTENT_INSPECTION","REPRESENTATIVE_TOPIC_QUESTION_INVENTORY","SEMANTIC_QUESTION_DEDUPLICATION",
                "VERIFIED_QUERY_MARKET_LANGUAGE_CONTEXT","OWNER_SELECTED_GSC_JOINT_REPORT","OWNER_SELECTED_STANDALONE_SERP_REPORT"));
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'N-09','2026-12-23-v1','COMPLETED','NO_DATA',false,'["OWNER_SELECTED_N09_SOURCES_REQUIRED"]',?::jsonb,'[]',0,0)
                """,oldWs,archiveProject,archiveRun,V071_JSON.valueToTree(List.copyOf(oldN09)).toString());
            for(String b:List.of("M-24","M-X3"))owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,?,'2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun,b);
            archiveRows=raw(owner);
        });
    }
    static void archive(){
        var r=new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
        var p=r.getPlan(oldWs,archiveProject,oldActor,archivePlan);assertEquals(OLD,p.evaluatorRevision());assertEquals(List.of("M-24","M-X3"),p.unsupportedRuleIds());assertEquals(List.of("N-09","S-04","S-07"),p.supportedRuleIds());assertEquals(archiveHash,p.planHash());assertFalse(V071_JSON.valueToTree(p).has("n09Policy"));
        var run=r.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=r.rules(oldWs,archiveProject,oldActor,archiveRun);
        for(String b:List.of("M-24","M-X3")){
            var skipped=rows.stream().filter(x->x.ruleId().equals(b)).findFirst().orElseThrow();
            assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());assertTrue(skipped.evidenceIds().isEmpty());assertFalse(V071_JSON.valueToTree(skipped).has("authorizesMetricPass"));
        }
        assertEquals(4,r.evidence(oldWs,archiveProject,oldActor,archiveRun).size());assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,r.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V38 cannot upgrade");}));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
        for(boolean includeN09:List.of(false,true)){
            String hash=in(oldWs,()->runtime.queryForObject("""
                SELECT encode(sha256(convert_to((jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',evaluator_revision,
                  'workspaceId',workspace_id,'projectId',project_id,'planId',id,'createdBy',created_by,'configVersionId',config_version_id,
                  'catalogVersionId',catalog_version,'createdEpoch',extract(epoch FROM created_at),'expiresEpoch',extract(epoch FROM expires_at),
                  'ruleIds',rule_ids,'sources',sources,'maxAgeDays',max_age_days,'importantUrlSha256',important_url_sha256)
                  || CASE WHEN ? THEN jsonb_build_object('n09Policy',n09_policy) ELSE '{}'::jsonb END)::text,'UTF8')),'hex') FROM s6_stored_plan WHERE id=?
                """,String.class,includeN09,archivePlan));
            if(includeN09)assertEquals(archiveHash,hash);else assertNotEquals(archiveHash,hash);
        }
    }
    private static void ddl(String revision,String rules,String policy,String rejected){
        var manager=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));Runnable probe=()->manager.executeWithoutResult(status->{
            owner.execute("CREATE TEMP TABLE v082_policy_probe(evaluator_revision text NOT NULL,rule_ids jsonb NOT NULL,n09_policy jsonb,graph_policies jsonb NOT NULL DEFAULT '[]'::jsonb) ON COMMIT DROP");
            for(var name:List.of("s6_stored_plan_evaluator_revision_check","s6ao_v38_required_rule","s6aq_v39_required_rule","s6ao_n09_policy_revision","s6ao_n09_policy_shape")){
                String def=owner.queryForObject("SELECT pg_get_constraintdef(oid) FROM pg_constraint WHERE conrelid='public.s6_stored_plan'::regclass AND conname=?",String.class,name);
                owner.execute("ALTER TABLE v082_policy_probe ADD CONSTRAINT "+name+" "+def);
            }
            owner.update("INSERT INTO v082_policy_probe(evaluator_revision,rule_ids,n09_policy) VALUES(?,?::jsonb,?::jsonb)",revision,rules,policy);
        });if(rejected==null)probe.run();else{var e=assertThrows(DataAccessException.class,probe::run);assertEquals("23514",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains(rejected));}
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals("pg_catalog, public",runtime.queryForObject("SELECT current_setting('search_path')",String.class));
        assertFalse(runtime.queryForObject("SELECT has_database_privilege('adops_runtime',current_database(),'TEMP')",Boolean.class));
        assertEquals(0,runtime.queryForObject("SELECT count(*)::int FROM pg_namespace WHERE has_schema_privilege('adops_runtime',oid,'CREATE')",Integer.class));
        var expected=Set.of("residual_rules(text,jsonb)","prior_selections_allowed(jsonb,jsonb)","residual_sources(text,jsonb,jsonb)","prior_revision(s6_stored_plan)","source_data(uuid,uuid,uuid,text,uuid,timestamptz,integer,boolean)","bound_source(s6_stored_plan,uuid)","expected(s6_stored_plan,text)","rule_proof(s6_stored_plan,s6_stored_rule_result)");
        assertEquals(8,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6aq_%'",Integer.class));
        for(String sig:expected)assertTrue(runtime.queryForObject("""
            SELECT r.rolname='adops_owner' AND NOT p.prosecdef AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            FROM pg_proc p JOIN pg_roles r ON r.oid=p.proowner WHERE p.oid=to_regprocedure(?)
            """,Boolean.class,"s6aq_"+sig),sig);
        assertEquals(83,runtime.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        assertEquals(771,runtime.queryForObject("SELECT count(DISTINCT p.proname)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(772,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(135,runtime.queryForObject("SELECT count(*)::int FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE n.nspname='public' AND c.relkind='r'",Integer.class));
        String fn="s6aq_source_data(uuid,uuid,uuid,text,uuid,timestamptz,integer,boolean)";
        for(var change:List.of(List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION "+fn+" FROM adops_runtime"),List.of("REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_runtime","GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime"),List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){owner.execute(change.getFirst());try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}finally{owner.execute(change.getLast());}}
        owner.execute("CREATE FUNCTION s6aq_expected(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}finally{owner.execute("DROP FUNCTION s6aq_expected(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='082'");try{assertThrows(IllegalStateException.class,guard::verify);}finally{owner.update("UPDATE flyway_schema_history SET version='082' WHERE version='999'");}guard.verify();
        ddl(NEW,"[\"M-24\"]",null,null);ddl(NEW,"[\"M-X3\"]",null,null);ddl(NEW,"[\"M-24\",\"N-09\"]",POLICY,null);ddl(NEW,"[\"M-24\",\"N-09\"]",null,null);
        ddl(NEW,"[\"N-09\"]",null,"s6aq_v39_required_rule");ddl(NEW,"[\"M-24\"]",POLICY,"s6ao_n09_policy_revision");ddl(NEW,"[\"M-24\",\"N-09\"]","null","s6ao_n09_policy_shape");
        ddl(OLD,"[\"M-24\",\"M-X3\",\"N-09\"]",null,null);ddl("stored-import-evaluator-v42","[\"M-24\"]",null,"s6_stored_plan_evaluator_revision_check");
    }
    private static boolean priorAllowed(List<String> r,List<StoredImportRepository.SourceSelection> selected){
        if(r.isEmpty()||selected.isEmpty())return false;
        String rules=V071_JSON.valueToTree(r).toString(),sources=V071_JSON.valueToTree(selected).toString();
        if(r.contains("N-09"))try{runtime.queryForObject("SELECT s6ao_residual_sources('stored-import-evaluator-v38',?::jsonb,?::jsonb)::text",String.class,rules,sources);return true;}
        catch(DataAccessException e){assertEquals("P0001",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains("S6ao pure N09 requires joint GSC and standalone SERP")||e.getMostSpecificCause().getMessage().contains("S6ao invalid retained prior selection"));return false;}
        return runtime.queryForObject("SELECT s6ao_prior_selections_allowed(?::jsonb,?::jsonb)",Boolean.class,rules,sources);
    }
    private static JsonNode tree(String text){try{return V071_JSON.readTree(text);}catch(Exception e){throw new AssertionError(e);}}
    static void dispatch(){
        var kinds=List.of(H,J,S,"LIGHTHOUSE_REPORT","CRAWLSEO","OPENSEO","GSC_PAGE_CSV","GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER","CANONRY_GRAPH","BROWSER_COMPARISON_REPORT","ELMO","ELMO_AUDIT_MANIFEST_OWNER");
        var ids=new HashMap<String,UUID>();for(String k:kinds)ids.put(k,UUID.randomUUID());
        var ruleSets=List.of(List.<String>of(),List.of("N-01"),List.of("S-07"),List.of("S-17"),List.of("N-09"),List.of("N-09","N-04"),List.of("N-09","N-05","F-08"),List.of("N-09","S-07","S-17","F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("N-07"),List.of("M-X7"),List.of("N-11"),List.of("M-08"),List.of("N-49"));
        var baseShapes=List.of(List.<String>of(),List.of(J),List.of(S),List.of(J,S),List.of("LIGHTHOUSE_REPORT"),List.of("CRAWLSEO"),List.of("GSC_QUERY_CSV"),List.of("GSC_PAGE_CSV","OPENSEO"),List.of("SERP_ADVANCED_CORPUS_OWNER"),List.of("GSC_PAGE_CSV","OPENSEO","GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER",S,"CRAWLSEO","LIGHTHOUSE_REPORT",J),List.of("CANONRY_GRAPH"));
        int tested=0;
        for(var old:ruleSets)for(var base:baseShapes)for(var newRules:List.of(List.of("M-24"),List.of("M-X3"),List.of("M-24","M-X3")))for(boolean addH:List.of(false,true)){
            if(base.isEmpty()&&!addH)continue;
            var rr=new ArrayList<>(old);rr.addAll(newRules);var names=new ArrayList<>(base);if(addH)names.add(H);
            var prior=base.stream().map(k->new StoredImportRepository.SourceSelection(k,ids.get(k))).toList();
            boolean legal=old.isEmpty()?base.isEmpty()&&addH:priorAllowed(old,prior);
            for(boolean reverse:List.of(false,true)){
                var order=new ArrayList<>(names);if(reverse)Collections.reverse(order);
                var src=order.stream().map(k->new StoredImportRepository.SourceSelection(k,ids.get(k))).toList();
                var projected=src.stream().filter(s->!s.source().equals(H)).toList();
                assertEquals(legal,StoredImportEvaluator.httpComparisonSelectionsAllowed(rr,src),rr+" / "+order);
                String rules=V071_JSON.valueToTree(rr).toString(),sources=V071_JSON.valueToTree(src).toString();
                if(legal){
                    assertEquals(V071_JSON.valueToTree(projected),tree(runtime.queryForObject("SELECT s6aq_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,rules,sources)),rr+" / "+order);
                }else assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6aq_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,rules,sources),rr+" / "+order);
                tested++;
            }
        }
        assertTrue(tested>1000);
        // Old released Q still rejects H as unknown; closed wrapper also detects duplicate UUID aliases and unknown extra fields.
        var rules="[\"M-24\",\"N-01\"]";
        var q=new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",ids.get("GSC_QUERY_CSV"));
        var h=new StoredImportRepository.SourceSelection(H,ids.get(H));
        for(String bad:List.of(V071_JSON.valueToTree(List.of(q,q,h)).toString(),
            V071_JSON.valueToTree(List.of(q,new StoredImportRepository.SourceSelection(H,q.importId()))).toString(),
            V071_JSON.valueToTree(List.of(q,h)).toString().replace(h.importId().toString(),q.importId().toString().toUpperCase(Locale.ROOT)))){
            assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6aq_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,rules,bad));
        }
        // The helper deliberately accepts full proven snapshot objects; only closed raw Q and the actual
        // raw request guard reject extra keys. Do not invent a stricter helper input contract.
        var extra=V071_JSON.createArrayNode().addObject().put("source","GSC_QUERY_CSV").put("importId",q.importId().toString()).put("extra",true);
        assertFalse(runtime.queryForObject("SELECT s6aq_prior_selections_allowed(?::jsonb,?::jsonb)",Boolean.class,"[\"N-01\"]","["+extra+"]"));
    }
}
