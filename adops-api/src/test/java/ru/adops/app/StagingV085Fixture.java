package ru.adops.app;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.serp.SerpAdvancedReportParser;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.*;
import javax.sql.DataSource;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;

/** Performance-only upgrade: actually commit a V41 mixed native run at Flyway V084,
 * then prove the same frozen archive, replay and function metadata on V085. */
final class StagingV085Fixture {
    private static final UUID project=UUID.randomUUID(),config=UUID.randomUUID();
    private static final String key=UUID.randomUUID().toString();
    private static StoredImportRepository.Plan plan;
    private static StoredImportRepository.Run run;
    private static List<StoredImportRepository.RuleView> rules;
    private static List<StoredImportRepository.Evidence> evidence;
    private static List<String> rows;
    private static String functions;

    private static String functionContract(){
        // OID, owner, ACL, language, signature, argument/return types, volatility,
        // security, strictness, cost, parallel and configuration stay exact.
        // Only implementation text/body is allowed to change in V085.
        return owner.queryForObject("""
            SELECT coalesce(jsonb_agg(to_jsonb(p)-'prosrc'-'prosqlbody'-'probin' ORDER BY p.oid),'[]'::jsonb)::text
            FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public'
            """,String.class);
    }
    private static List<String> raw(JdbcTemplate db){
        return List.of(
            db.queryForObject("SELECT to_jsonb(p)::text FROM s6_stored_plan p WHERE id=?",String.class,plan.planId()),
            db.queryForObject("SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=?",String.class,run.runId()),
            db.queryForObject("SELECT coalesce(jsonb_agg(to_jsonb(e) ORDER BY id),'[]')::text FROM s6_stored_evidence e WHERE run_id=?",String.class,run.runId()),
            db.queryForObject("SELECT jsonb_agg(to_jsonb(r) ORDER BY rule_id)::text FROM s6_stored_rule_result r WHERE run_id=?",String.class,run.runId()));
    }
    static void seed(DataSource ds)throws Exception{
        assertEquals(83,owner.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        assertEquals(84,owner.queryForObject("SELECT max(CAST(version AS int)) FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        var manager=new DataSourceTransactionManager(ds);var tx=new TransactionTemplate(manager);
        tx.executeWithoutResult(t->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,project,"Pre-V085 native V41 synthetic");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,project,config);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",config,oldWs,project);
        });
        // Real historical V045 synthetic owner import, not a forged normalized result.
        var original=new SerpAdvancedImportRepository(owner,V071_JSON,manager);
        var scope=original.currentForPreview(oldWs,project,oldActor);assertEquals(config,scope.id());
        var binding=new SerpAdvancedReportParser.Binding(oldWs,project,config,N08NativeFixture.CATALOG,scope.origin());
        var observed=owner.queryForObject("SELECT date_trunc('second',clock_timestamp()-interval '1 hour')",OffsetDateTime.class).toInstant();
        var parsed=SerpAdvancedReportParser.parse(binding,UUID.randomUUID(),scope.parsedAt(),N08NativeFixture.nativeMask("sparse","pre-v085-archive",observed));
        var preview=original.preview(oldWs,project,oldActor,config,scope.origin(),parsed);
        var imported=original.confirm(oldWs,project,oldActor,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());
        assertEquals(parsed,imported.receipt());

        var stored=new StoredImportRepository(owner,V071_JSON,manager);
        plan=stored.createPlan(oldWs,project,oldActor,config,N08NativeFixture.CATALOG,List.of("N-04",N08NativeFixture.RULE),
            List.of(new StoredImportRepository.SourceSelection(N08NativeFixture.SOURCE,imported.importId())),30,List.of(N08NativeFixture.sha(N08NativeFixture.OWN)));
        assertEquals(N08NativeFixture.REV,plan.evaluatorRevision());
        assertEquals(List.of("N-04",N08NativeFixture.RULE),plan.supportedRuleIds());assertTrue(plan.unsupportedRuleIds().isEmpty());
        run=stored.launch(oldWs,project,oldActor,plan.planId(),plan.planHash(),key,new StoredImportEvaluator()::evaluate);
        assertEquals(N08NativeFixture.REV,run.evaluatorRevision());
        rules=stored.rules(oldWs,project,oldActor,run.runId());
        evidence=stored.evidence(oldWs,project,oldActor,run.runId());
        var n08=rules.stream().filter(r->r.ruleId().equals(N08NativeFixture.RULE)).findFirst().orElseThrow();
        assertEquals("COMPLETED",n08.status());assertEquals("PARTIAL",n08.verdict());assertFalse(n08.complete());
        assertEquals(List.of(N08NativeFixture.POS),n08.reasonCodes());
        assertEquals(8,n08.matchedEvidenceCount());assertEquals(2,n08.omittedEvidenceCount());
        var ordered=n08.evidenceIds().stream().map(id->evidence.stream().filter(e->e.evidenceId().equals(id)).findFirst().orElseThrow()).toList();
        assertEquals(List.of(4,8,6,9,10,11),ordered.stream().map(StoredImportRepository.Evidence::ordinal).toList());
        assertTrue(ordered.stream().allMatch(e->N08NativeFixture.KIND.equals(e.kind())&&imported.importId().equals(e.importId())&&e.serpN08OrganicRow()!=null));
        assertEquals(N08NativeFixture.OWN_ROLE,ordered.getFirst().serpN08OrganicRow().role());
        assertTrue(ordered.subList(1,ordered.size()).stream().allMatch(e->N08NativeFixture.PEER_ROLE.equals(e.serpN08OrganicRow().role())));
        var prior=rules.stream().filter(r->r.ruleId().equals("N-04")).findFirst().orElseThrow();
        assertEquals("COMPLETED",prior.status());assertFalse(prior.evidenceIds().isEmpty());

        rows=tx.execute(t->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            assertTrue(owner.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,project,run.runId()));
            return raw(owner);
        });
        functions=functionContract();
    }
    static void assertUnchangedFunctionContract(){
        assertEquals(84,owner.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        assertEquals(functions,functionContract());
    }
    static void verify()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals(84,runtime.queryForObject("SELECT count(*)::int FROM flyway_schema_history WHERE success AND version IS NOT NULL",Integer.class));
        // Explicit missing/extra revision and failed-history probes; never collide with
        // a real next migration number. Each mutation is restored even on test failure.
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='085'");
        try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}
        finally{owner.update("UPDATE flyway_schema_history SET version='085' WHERE version='999'");}
        guard.verify();
        owner.update("UPDATE flyway_schema_history SET success=false WHERE version='085'");
        try{assertThrows(IllegalStateException.class,guard::verify);assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));}
        finally{owner.update("UPDATE flyway_schema_history SET success=true WHERE version='085'");}
        guard.verify();

        var stored=new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));
        assertEquals(rows,in(oldWs,()->raw(runtime)));
        assertEquals(plan,stored.getPlan(oldWs,project,oldActor,plan.planId()));
        assertEquals(run,stored.getRun(oldWs,project,oldActor,run.runId()));
        assertEquals(rules,stored.rules(oldWs,project,oldActor,run.runId()));
        assertEquals(evidence,stored.evidence(oldWs,project,oldActor,run.runId()));
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,project,run.runId())));
        assertEquals(run,stored.launch(oldWs,project,oldActor,plan.planId(),plan.planHash(),key,(p,d)->{throw new AssertionError("archived V41 cannot reevaluate");}));
        assertEquals(rows,in(oldWs,()->raw(runtime)));
    }
}
