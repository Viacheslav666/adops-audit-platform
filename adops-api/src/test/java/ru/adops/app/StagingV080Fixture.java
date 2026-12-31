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

/** Actual restricted V080 schema assertions, V37 archive and independent source-only Q oracle. */
final class StagingV080Fixture {
    private static final UUID archiveProject=UUID.randomUUID(),archiveConfig=UUID.randomUUID(),archivePlan=UUID.randomUUID(),archiveRun=UUID.randomUUID();
    private static final String archiveKey=UUID.randomUUID().toString(),NEW="stored-import-evaluator-v38",OLD="stored-import-evaluator-v37";
    private static final String J="GSC_QUERY_PAGE_DAY_CSV",S="SERP_ADVANCED_OWNER";
    private static String archiveHash;private static List<String> archiveRows;
    private static final String POLICY="{\"seedRowOrdinal\":1,\"country\":\"USA\",\"locationCode\":2840,\"device\":\"DESKTOP\",\"ownerDeclaredMarketPair\":true}";
    private static List<String> raw(org.springframework.jdbc.core.JdbcTemplate db){return List.of(
        db.queryForObject("SELECT (to_jsonb(p)-'n09_policy')::text FROM s6_stored_plan p WHERE id=?",String.class,archivePlan),
        db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,archiveRun),
        db.queryForObject("SELECT coalesce(jsonb_agg(to_jsonb(e) ORDER BY id),'[]')::text FROM s6_stored_evidence e WHERE run_id=?",String.class,archiveRun),
        db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,archiveRun));}
    static void seed(DataSource ds)throws Exception{
        var tm=new DataSourceTransactionManager(ds);var tx=new TransactionTemplate(tm);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V080 V37 synthetic");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);});
        Instant obs=Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        var source=create(owner,tm,V071_JSON,oldWs,archiveProject,archiveConfig,oldActor,obs,DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,measuredAll(),1);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected=V071_JSON.valueToTree(List.of(new StoredImportRepository.SourceSelection(SOURCE,source.id()))).toString();
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"N-09\",\"S-04\",\"S-07\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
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
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'N-09','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun);
            archiveRows=raw(owner);
        });
    }
    static void archive(){
        var r=new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
        assertEquals(0,in(oldWs,()->runtime.queryForObject("SELECT count(*)::int FROM s6_stored_plan WHERE n09_policy IS NOT NULL",Integer.class)));
        var p=r.getPlan(oldWs,archiveProject,oldActor,archivePlan);assertEquals(OLD,p.evaluatorRevision());assertEquals(List.of("N-09"),p.unsupportedRuleIds());assertEquals(List.of("S-04","S-07"),p.supportedRuleIds());assertEquals(archiveHash,p.planHash());assertFalse(V071_JSON.valueToTree(p).has("n09Policy"));
        var run=r.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=r.rules(oldWs,archiveProject,oldActor,archiveRun);var skipped=rows.stream().filter(x->x.ruleId().equals("N-09")).findFirst().orElseThrow();
        assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());assertTrue(skipped.evidenceIds().isEmpty());assertEquals(4,r.evidence(oldWs,archiveProject,oldActor,archiveRun).size());
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,r.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V37 cannot upgrade");}));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
        // Independent legacy digest envelope does NOT include the new null policy key.
        for(boolean includeN09:List.of(false,true)){
            String hash=in(oldWs,()->runtime.queryForObject("""
                SELECT encode(sha256(convert_to((jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',evaluator_revision,
                  'workspaceId',workspace_id,'projectId',project_id,'planId',id,'createdBy',created_by,'configVersionId',config_version_id,
                  'catalogVersionId',catalog_version,'createdEpoch',extract(epoch FROM created_at),'expiresEpoch',extract(epoch FROM expires_at),
                  'ruleIds',rule_ids,'sources',sources,'maxAgeDays',max_age_days,'importantUrlSha256',important_url_sha256)
                  || CASE WHEN ? THEN jsonb_build_object('n09Policy',n09_policy) ELSE '{}'::jsonb END)::text,'UTF8')),'hex') FROM s6_stored_plan WHERE id=?
                """,String.class,includeN09,archivePlan));
            if(includeN09)assertNotEquals(archiveHash,hash);else assertEquals(archiveHash,hash);
        }
    }
    private static void ddl(String revision,String rules,String policy,String rejected){
        var t=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));Runnable probe=()->t.executeWithoutResult(status->{
            owner.execute("CREATE TEMP TABLE v080_policy_probe(evaluator_revision text NOT NULL,rule_ids jsonb NOT NULL,n09_policy jsonb,graph_policies jsonb NOT NULL DEFAULT '[]'::jsonb) ON COMMIT DROP");
            for(var name:List.of("s6_stored_plan_evaluator_revision_check","s6an_v37_required_rule","s6ao_v38_required_rule","s6ao_n09_policy_revision","s6ao_n09_policy_shape")){
                String def=owner.queryForObject("SELECT pg_get_constraintdef(oid) FROM pg_constraint WHERE conrelid='public.s6_stored_plan'::regclass AND conname=?",String.class,name);
                owner.execute("ALTER TABLE v080_policy_probe ADD CONSTRAINT "+name+" "+def);
            }
            owner.update("INSERT INTO v080_policy_probe(evaluator_revision,rule_ids,n09_policy) VALUES(?,?::jsonb,?::jsonb)",revision,rules,policy);
        });if(rejected==null)probe.run();else{var e=assertThrows(DataAccessException.class,probe::run);assertEquals("23514",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains(rejected));}
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        var expected=Set.of("s6ao_residual_rules","s6ao_prior_selections_allowed","s6ao_residual_sources","s6ao_prior_revision","s6ao_n09_policy","s6ao_joint_source_data","s6ao_serp_source_data","s6ao_pair_rows","s6ao_bound_sources","s6ao_expected","s6ao_rule_proof");
        assertEquals(expected,new HashSet<>(runtime.queryForList("""
            SELECT p.proname FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace JOIN pg_roles r ON r.oid=p.proowner
            WHERE n.nspname='public' AND p.proname LIKE 's6ao_%' AND r.rolname='adops_owner' AND NOT p.prosecdef
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            """,String.class)));
        assertEquals(11,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6ao_%'",Integer.class));
        String fn="s6ao_joint_source_data(uuid,uuid,uuid,uuid,timestamptz,int,boolean)";
        for(var change:List.of(List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION "+fn+" FROM adops_runtime"),List.of("REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_runtime","GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime"),List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){owner.execute(change.getFirst());try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}finally{owner.execute(change.getLast());}}
        owner.execute("CREATE FUNCTION s6ao_expected(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}finally{owner.execute("DROP FUNCTION s6ao_expected(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='080'");try{assertThrows(IllegalStateException.class,guard::verify);}finally{owner.update("UPDATE flyway_schema_history SET version='080' WHERE version='999'");}guard.verify();
        ddl(NEW,"[\"N-09\"]",null,null);ddl(NEW,"[\"N-09\"]",POLICY,null);ddl(OLD,"[\"S-07\",\"N-09\"]",null,null);
        ddl(NEW,"[\"S-07\"]",null,"s6ao_v38_required_rule");ddl(OLD,"[\"N-09\"]",null,"s6an_v37_required_rule");ddl(OLD,"[\"S-07\"]",POLICY,"s6ao_n09_policy_revision");
        ddl("stored-import-evaluator-v40","[\"N-09\"]",null,"s6_stored_plan_evaluator_revision_check");
        for(String invalid:List.of("null","[]","{}",POLICY.replace("true","false"),POLICY.replace(":1,",":1001,"),POLICY.replace(":1,",":1.5,"),POLICY.replace(":1,",":\"1\","),POLICY.replace("USA","usa"),POLICY.replace("USA","ZZZ"),POLICY.replace("DESKTOP","TABLET"),POLICY.replace("2840","0"),POLICY.replace("true}","true,\"extra\":true}")))ddl(NEW,"[\"N-09\"]",invalid,"s6ao_n09_policy_shape");
    }
    private static boolean priorAllowed(List<String> r,List<StoredImportRepository.SourceSelection> selected){
        if(r.isEmpty()||selected.isEmpty())return false;
        String rules=V071_JSON.valueToTree(r).toString(),sources=V071_JSON.valueToTree(selected).toString();
        if(r.contains("S-07"))try{runtime.queryForObject("SELECT s6an_residual_sources('stored-import-evaluator-v37',?::jsonb,?::jsonb)::text",String.class,rules,sources);return true;}catch(DataAccessException e){assertEquals("P0001",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains("S6an pure S07 requires sole Lighthouse")||e.getMostSpecificCause().getMessage().contains("S6an invalid retained prior selection"));return false;}
        return runtime.queryForObject("SELECT s6an_prior_selections_allowed(?::jsonb,?::jsonb)",Boolean.class,rules,sources);
    }
    private static List<StoredImportRepository.SourceSelection> oracle(List<String> old,List<StoredImportRepository.SourceSelection> selected){
        if(old.isEmpty())return selected.size()==2&&selected.stream().map(StoredImportRepository.SourceSelection::source).collect(java.util.stream.Collectors.toSet()).equals(Set.of(J,S))?List.of():null;
        for(var drops:List.of(Set.<String>of(),Set.of(S),Set.of(J),Set.of(J,S))){var candidate=selected.stream().filter(x->!drops.contains(x.source())).toList();if(priorAllowed(old,candidate))return candidate;}
        return null;
    }
    static void dispatch(){
        var sourceIds=new HashMap<String,UUID>();for(String name:List.of(J,S,"LIGHTHOUSE_REPORT","CRAWLSEO","OPENSEO","GSC_PAGE_CSV","GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER","CANONRY_GRAPH","BROWSER_COMPARISON_REPORT","ELMO","ELMO_AUDIT_MANIFEST_OWNER"))sourceIds.put(name,UUID.randomUUID());
        var oldShapes=List.of(List.<String>of(),List.of("S-07"),List.of("S-17"),List.of("S-07","S-17"),List.of("N-01"),List.of("F-09"),List.of("S-06"),List.of("N-04"),List.of("N-45"),List.of("N-05"),List.of("F-08"),List.of("N-03","N-14","N-15"),List.of("S-07","S-17","F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("N-07"),List.of("M-X7"),List.of("N-11"));
        var baseShapes=List.of(List.<String>of(),List.of("LIGHTHOUSE_REPORT"),List.of("CRAWLSEO"),List.of("LIGHTHOUSE_REPORT","CRAWLSEO"),List.of("GSC_QUERY_CSV"),List.of("GSC_PAGE_CSV","OPENSEO"),List.of("SERP_ADVANCED_CORPUS_OWNER"),List.of("GSC_PAGE_CSV","OPENSEO","GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER","CRAWLSEO","LIGHTHOUSE_REPORT"),List.of("CANONRY_GRAPH"));
        for(var old:oldShapes)for(var base:baseShapes)for(var added:List.of(List.<String>of(J),List.of(S),List.of(J,S),List.of(S,J),List.<String>of())){
            var names=new ArrayList<>(base);names.addAll(added);if(names.isEmpty())continue;var src=names.stream().map(x->new StoredImportRepository.SourceSelection(x,sourceIds.get(x))).toList();var rules=new ArrayList<>(old);rules.add("N-09");
            var expected=oracle(old,src);assertEquals(expected,StoredImportEvaluator.n09ResidualSelections(rules,src),rules+" / "+names);String r=V071_JSON.valueToTree(rules).toString(),s=V071_JSON.valueToTree(src).toString();
            if(expected==null)assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6ao_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,r,s),rules+" / "+names);
            else assertEquals(V071_JSON.valueToTree(expected),readCanonical(runtime.queryForObject("SELECT s6ao_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,r,s)),rules+" / "+names);
        }
    }
    private static JsonNode readCanonical(String v){try{return V071_JSON.readTree(v);}catch(Exception e){throw new AssertionError(e);}}
}
