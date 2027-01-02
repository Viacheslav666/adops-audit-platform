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

/** V084 restricted stage, actual pre-V084 V40 archive and independent source-only oracle. */
final class StagingV084Fixture {
    private static final UUID archiveProject=UUID.randomUUID(),archiveConfig=UUID.randomUUID(),archivePlan=UUID.randomUUID(),archiveRun=UUID.randomUUID();
    private static final String archiveKey=UUID.randomUUID().toString(),NEW=N08NativeFixture.REV,OLD=N12NativeFixture.REV;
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
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archiveProject,"Pre-V084 V40 synthetic");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archiveProject,archiveConfig);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archiveConfig,oldWs,archiveProject);});
        Instant obs=Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        var source=create(owner,tm,V071_JSON,oldWs,archiveProject,archiveConfig,oldActor,obs,DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,measuredAll(),1);
        tx.executeWithoutResult(t->{owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected=V071_JSON.valueToTree(List.of(new StoredImportRepository.SourceSelection(SOURCE,source.id()))).toString();
            archiveHash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"N-08\",\"N-12\",\"S-04\",\"S-07\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archiveProject,archivePlan,archiveConfig,oldActor,selected,HASH);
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
                VALUES(?,?,?,'N-12','2026-12-23-v1','COMPLETED','NO_DATA',false,?::jsonb,?::jsonb,'[]',0,0)
                """,oldWs,archiveProject,archiveRun,V071_JSON.valueToTree(List.of("OWNER_SELECTED_N12_SOURCES_REQUIRED")).toString(),V071_JSON.valueToTree(N12NativeFixture.missing("OWNER_SELECTED_GSC_PAGE_REPORT","OWNER_SELECTED_OPENSEO_AUDIT")).toString());
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'N-08','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archiveProject,archiveRun);
            archiveRows=raw(owner);
        });
    }
    static void archive(){
        var r=new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
        var p=r.getPlan(oldWs,archiveProject,oldActor,archivePlan);assertEquals(OLD,p.evaluatorRevision());assertEquals(List.of("N-08"),p.unsupportedRuleIds());assertEquals(List.of("N-12","S-04","S-07"),p.supportedRuleIds());assertEquals(archiveHash,p.planHash());assertFalse(V071_JSON.valueToTree(p).has("n09Policy"));
        var run=r.getRun(oldWs,archiveProject,oldActor,archiveRun);var rows=r.rules(oldWs,archiveProject,oldActor,archiveRun);
        var skipped=rows.stream().filter(x->x.ruleId().equals("N-08")).findFirst().orElseThrow();
        assertEquals("SKIPPED",skipped.status());assertEquals("NO_DATA",skipped.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),skipped.reasonCodes());assertTrue(skipped.evidenceIds().isEmpty());assertFalse(V071_JSON.valueToTree(skipped).has("authorizesMetricPass"));
        var h=rows.stream().filter(x->x.ruleId().equals("N-12")).findFirst().orElseThrow();assertEquals("COMPLETED",h.status());assertEquals("NO_DATA",h.verdict());assertEquals(List.of("OWNER_SELECTED_N12_SOURCES_REQUIRED"),h.reasonCodes());
        assertEquals(4,r.evidence(oldWs,archiveProject,oldActor,archiveRun).size());assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archiveProject,archiveRun)));
        assertEquals(run,r.launch(oldWs,archiveProject,oldActor,archivePlan,archiveHash,archiveKey,(a,b)->{throw new AssertionError("archived V40 cannot upgrade");}));assertEquals(archiveRows,in(oldWs,()->raw(runtime)));
    }
    private static void ddl(String revision,String rules,String policy,String rejected){
        var manager=new TransactionTemplate(new DataSourceTransactionManager(owner.getDataSource()));Runnable probe=()->manager.executeWithoutResult(status->{
            owner.execute("CREATE TEMP TABLE v084_policy_probe(evaluator_revision text NOT NULL,rule_ids jsonb NOT NULL,n09_policy jsonb,graph_policies jsonb NOT NULL DEFAULT '[]'::jsonb) ON COMMIT DROP");
            for(var name:List.of("s6_stored_plan_evaluator_revision_check","s6ao_v38_required_rule","s6aq_v39_required_rule","s6ar_v40_required_rule","s6as_v41_required_rule","s6ao_n09_policy_revision","s6ao_n09_policy_shape")){
                String def=owner.queryForObject("SELECT pg_get_constraintdef(oid) FROM pg_constraint WHERE conrelid='public.s6_stored_plan'::regclass AND conname=?",String.class,name);
                owner.execute("ALTER TABLE v084_policy_probe ADD CONSTRAINT "+name+" "+def);
            }
            owner.update("INSERT INTO v084_policy_probe(evaluator_revision,rule_ids,n09_policy) VALUES(?,?::jsonb,?::jsonb)",revision,rules,policy);
        });if(rejected==null)probe.run();else{var e=assertThrows(DataAccessException.class,probe::run);assertEquals("23514",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains(rejected));}
    }
    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals("pg_catalog, public",runtime.queryForObject("SELECT current_setting('search_path')",String.class));
        assertFalse(runtime.queryForObject("SELECT has_database_privilege('adops_runtime',current_database(),'TEMP')",Boolean.class));
        assertEquals(0,runtime.queryForObject("SELECT count(*)::int FROM pg_namespace WHERE has_schema_privilege('adops_runtime',oid,'CREATE')",Integer.class));
        var expected=Map.of("residual_rules(text,jsonb)","i","prior_selections_allowed(jsonb,jsonb)","i","residual_sources(text,jsonb,jsonb)","i","prior_revision(s6_stored_plan)","i",
            "bound_serp(s6_stored_plan)","s","candidate_rows(jsonb,text,jsonb)","i","expected(s6_stored_plan)","s","rule_proof(s6_stored_plan,s6_stored_rule_result)","s");
        assertEquals(8,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6as_%'",Integer.class));
        for(var e:expected.entrySet())assertTrue(runtime.queryForObject("""
            SELECT r.rolname='adops_owner' AND NOT p.prosecdef AND NOT p.proleakproof AND p.prokind='f' AND p.provolatile::text=?
            AND p.proisstrict=(p.provolatile='i') AND p.procost=100 AND p.proparallel='u' AND p.proconfig IS NULL
            AND p.prorettype=CASE WHEN p.proname IN ('s6as_prior_selections_allowed','s6as_rule_proof') THEN 'boolean'::regtype
                WHEN p.proname='s6as_prior_revision' THEN 'text'::regtype ELSE 'jsonb'::regtype END
            AND has_function_privilege('adops_runtime',p.oid,'EXECUTE')
            AND NOT has_function_privilege('adops_gsc_fixture_worker',p.oid,'EXECUTE')
            AND NOT EXISTS(SELECT 1 FROM aclexplode(coalesce(p.proacl,acldefault('f',p.proowner))) a WHERE a.grantee=0 OR a.is_grantable AND a.grantee=(SELECT oid FROM pg_roles WHERE rolname='adops_runtime'))
            FROM pg_proc p JOIN pg_roles r ON r.oid=p.proowner WHERE p.oid=to_regprocedure(?)
            """,Boolean.class,e.getValue(),"s6as_"+e.getKey()),e.getKey());
        assertEquals(84,runtime.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        assertEquals(771,runtime.queryForObject("SELECT count(DISTINCT p.proname)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(772,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname<>'s5_staging_workspace_lock_only'",Integer.class));
        assertEquals(135,runtime.queryForObject("SELECT count(*)::int FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace WHERE n.nspname='public' AND c.relkind='r'",Integer.class));
        String fn="s6as_expected(s6_stored_plan)";
        for(var change:List.of(List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO PUBLIC","REVOKE EXECUTE ON FUNCTION "+fn+" FROM PUBLIC"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_gsc_fixture_worker"),List.of("GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION "+fn+" FROM adops_runtime"),List.of("REVOKE EXECUTE ON FUNCTION "+fn+" FROM adops_runtime","GRANT EXECUTE ON FUNCTION "+fn+" TO adops_runtime"),List.of("ALTER FUNCTION "+fn+" SECURITY DEFINER","ALTER FUNCTION "+fn+" SECURITY INVOKER"))){owner.execute(change.getFirst());try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}finally{owner.execute(change.getLast());}}
        owner.execute("CREATE FUNCTION s6as_expected(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}finally{owner.execute("DROP FUNCTION s6as_expected(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='084'");try{assertThrows(IllegalStateException.class,guard::verify);}finally{owner.update("UPDATE flyway_schema_history SET version='084' WHERE version='999'");}guard.verify();
        ddl(NEW,"[\"N-08\"]",null,null);ddl(NEW,"[\"N-08\",\"N-12\",\"M-24\",\"N-09\"]",POLICY,null);ddl(NEW,"[\"N-08\",\"N-09\"]",null,null);
        ddl(NEW,"[\"N-12\"]",null,"s6as_v41_required_rule");ddl(NEW,"[\"N-08\"]",POLICY,"s6ao_n09_policy_revision");ddl(NEW,"[\"N-08\",\"N-09\"]","null","s6ao_n09_policy_shape");
        ddl(OLD,"[\"N-12\",\"N-08\"]",null,null);ddl(OLD,"[\"N-08\"]",null,"s6ar_v40_required_rule");
        ddl("stored-import-evaluator-v42","[\"N-08\"]",null,"s6_stored_plan_evaluator_revision_check");
    }
    private static boolean priorAllowed(List<String> r,List<StoredImportRepository.SourceSelection> selected){
        if(r.isEmpty()||selected.isEmpty())return false;
        String rules=V071_JSON.valueToTree(r).toString(),sources=V071_JSON.valueToTree(selected).toString();
        if(r.contains("N-12"))try{runtime.queryForObject("SELECT s6ar_residual_sources('stored-import-evaluator-v40',?::jsonb,?::jsonb)::text",String.class,rules,sources);return true;}
        catch(DataAccessException e){assertEquals("P0001",state(e));assertTrue(e.getMostSpecificCause().getMessage().contains("S6ar pure rule requires PAGE and OpenSEO")||e.getMostSpecificCause().getMessage().contains("S6ar invalid retained prior selection"));return false;}
        return runtime.queryForObject("SELECT s6ar_prior_selections_allowed(?::jsonb,?::jsonb)",Boolean.class,rules,sources);
    }
    private static JsonNode tree(String text){try{return V071_JSON.readTree(text);}catch(Exception e){throw new AssertionError(e);}}
    static void dispatch(){
        final String P="GSC_PAGE_CSV",O="OPENSEO";
        var kinds=List.of(H,J,S,"LIGHTHOUSE_REPORT","CRAWLSEO",O,P,"GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER","CANONRY_GRAPH","BROWSER_COMPARISON_REPORT","ELMO","ELMO_AUDIT_MANIFEST_OWNER");
        var ids=new HashMap<String,UUID>();for(String k:kinds)ids.put(k,UUID.randomUUID());
        var ruleSets=List.of(List.<String>of(),List.of("N-01"),List.of("N-04"),List.of("S-07"),List.of("S-17"),List.of("N-09"),List.of("N-09","N-04"),
            List.of("N-09","N-05","F-08"),List.of("M-24"),List.of("M-X3","N-09"),List.of("N-12"),List.of("N-12","M-24"),List.of("N-12","N-01"),
            List.of("N-12","M-24","N-09","S-07","S-17","F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("F-09"),List.of("S-06"),List.of("N-07"),List.of("N-11"),List.of("A-16"),List.of("M-08"),List.of("N-49"));
        var baseShapes=List.of(List.<String>of(),List.of(J),List.of("LIGHTHOUSE_REPORT"),List.of("CRAWLSEO"),List.of("GSC_QUERY_CSV"),List.of(H),List.of(H,J),
            List.of(P),List.of(O),List.of(P,O),List.of(P,O,H),List.of(P,O,"GSC_QUERY_CSV"),List.of("SERP_ADVANCED_CORPUS_OWNER"),
            List.of(P,O,"GSC_QUERY_CSV","SERP_ADVANCED_CORPUS_OWNER","CRAWLSEO","LIGHTHOUSE_REPORT",J,H),List.of("CANONRY_GRAPH"));
        int tested=0;
        for(var old:ruleSets)for(var base:baseShapes)for(boolean withF:List.of(false,true))for(boolean reverse:List.of(false,true)){
            var order=new ArrayList<>(base);if(withF)order.add(S);if(order.isEmpty())continue;if(reverse)Collections.reverse(order);
            var src=order.stream().map(k->new StoredImportRepository.SourceSelection(k,ids.get(k))).toList();var rules=new ArrayList<>(old);rules.add("N-08");if(reverse)Collections.reverse(rules);
            List<StoredImportRepository.SourceSelection> chosen=null;
            if(old.isEmpty()){if(order.equals(List.of(S)))chosen=List.of();}
            else if(priorAllowed(old,src))chosen=src;
            else if(withF){
                var dropped=src.stream().filter(x->!S.equals(x.source())).toList();if(priorAllowed(old,dropped))chosen=dropped;
            }
            boolean legal=chosen!=null;
            assertEquals(legal,StoredImportEvaluator.n08SelectionsAllowed(rules,src),rules+" / "+order);
            String r=V071_JSON.valueToTree(rules).toString(),s=V071_JSON.valueToTree(src).toString();
            if(legal){
                assertEquals(chosen,StoredImportEvaluator.n08ResidualSelections(rules,src));
                assertEquals(V071_JSON.valueToTree(chosen),tree(runtime.queryForObject("SELECT s6as_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,r,s)),rules+" / "+order);
                var priorProbeRules=new ArrayList<>(old);if(!old.contains("N-12"))priorProbeRules.add("N-12");
                // The released selection-only V40 helper requires actual N12 marker for its lower fallback. No persisted proof is invoked here.
                var oldRules=V071_JSON.valueToTree(priorProbeRules).toString();var oldSources=V071_JSON.valueToTree(chosen).toString();
                String expectedRevision=old.isEmpty()?"stored-import-evaluator-v1":old.contains("N-12")?OLD:
                    runtime.queryForObject("SELECT s6ar_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,jsonb_build_object('evaluator_revision','stored-import-evaluator-v40','rule_ids',?::jsonb,'sources',?::jsonb)))",String.class,oldRules,oldSources);
                String actualRevision=runtime.queryForObject("SELECT s6as_prior_revision(jsonb_populate_record(NULL::s6_stored_plan,jsonb_build_object('evaluator_revision',?::text,'rule_ids',?::jsonb,'sources',?::jsonb)))",String.class,NEW,r,s);
                assertEquals(expectedRevision,actualRevision,rules+" / "+order);
                var snapshots=src.stream().map(x->new StoredImportRepository.SourceSnapshot(x.source(),x.importId(),UUID.randomUUID(),"synthetic","synthetic",HASH,HASH,Instant.EPOCH,Instant.EPOCH,"UNKNOWN","UNKNOWN")).toList();
                assertEquals(expectedRevision,StoredImportEvaluator.n08PriorRevision(rules,snapshots),rules+" / "+order);
            }else assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6as_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,r,s));
            tested++;
        }
        assertTrue(tested>1000);
        String rules="[\"N-08\",\"N-01\"]";var q=new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",ids.get("GSC_QUERY_CSV"));
        var f=new StoredImportRepository.SourceSelection(S,ids.get(S));
        for(String bad:List.of(V071_JSON.valueToTree(List.of(q,q,f)).toString(),V071_JSON.valueToTree(List.of(q,new StoredImportRepository.SourceSelection(S,q.importId()))).toString(),V071_JSON.valueToTree(List.of(q,f)).toString().replace(f.importId().toString(),q.importId().toString().toUpperCase(Locale.ROOT)))){
            assertThrows(DataAccessException.class,()->runtime.queryForObject("SELECT s6as_residual_sources(?,?::jsonb,?::jsonb)::text",String.class,NEW,rules,bad));
        }
    }
    static void candidateOracle()throws Exception{
        var gen=new Random(84085);
        for(int i=0;i<160;i++){
            var rows=N08NativeFixture.randomRows(gen,gen.nextInt(90));
            var raw=N08NativeFixture.normalized(rows,false);
            var important=switch(i%4){case 0->List.<String>of();case 1->List.of(N08NativeFixture.sha(N08NativeFixture.OWN));case 2->List.of(N08NativeFixture.sha(N08NativeFixture.OWN),N08NativeFixture.sha(N08NativeFixture.OTHER));default->List.of(N08NativeFixture.sha(N08NativeFixture.OTHER));};
            var expected=N08NativeFixture.oracle(raw,important,false);
            var data=N08NativeFixture.data(raw,N08NativeFixture.NOW,30);
            var projection=RetainedN08OrganicCandidatesStoredEvaluator.derive(N08NativeFixture.plan(data,N08NativeFixture.NOW,30,important),data);
            var actual=tree(runtime.queryForObject("SELECT s6as_candidate_rows(?::jsonb,?,?::jsonb)::text",String.class,
                V071_JSON.valueToTree(data.serpAdvanced().receipt()).toString(),N08NativeFixture.HOST_HASH,V071_JSON.valueToTree(important).toString()));
            assertEquals(expected.reason(),actual.path("reason").asText());assertEquals(expected.matched(),actual.path("matched").asInt());
            var ordinals=java.util.stream.StreamSupport.stream(actual.path("rows").spliterator(),false).map(x->x.path("itemOrdinal").asInt()).toList();
            assertEquals(expected.ordinals(),ordinals);assertEquals(V071_JSON.valueToTree(projection.rows()),actual.path("rows"));
        }
    }
}
