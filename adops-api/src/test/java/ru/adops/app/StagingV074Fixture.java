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

/** Additional V074 role probes, invoked by the original staging test lifecycle so
 * both the actual pre-V074 seed and all existing historical migration tests share
 * the same real disposable PostgreSQL cluster. No replacement test database. */
final class StagingV074Fixture {
    private StagingV074Fixture(){}
    private static final UUID archivedV31Project=UUID.randomUUID(),archivedV31Config=UUID.randomUUID(),archivedV31Plan=UUID.randomUUID(),archivedV31Run=UUID.randomUUID();
    private static final String archivedV31Key=UUID.randomUUID().toString();
    private static String archivedV31Hash;
    static void seed(DataSource ownerSource)throws Exception{
        var manager=new DataSourceTransactionManager(ownerSource);
        var t=new TransactionTemplate(manager);var mapper=new ObjectMapper().findAndRegisterModules();
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            owner.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,?)",oldWs,archivedV31Project,"Pre-V074 retained synthetic corpus");
            owner.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",oldWs,archivedV31Project,archivedV31Config);
            owner.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",archivedV31Config,oldWs,archivedV31Project);
        });
        // Actual native V045 preview/import and V071 aggregate before V074, not a forged normalized plan.
        var original=new SerpAdvancedImportRepository(owner,mapper,manager);
        var aggregate=new SerpCorpusRepository(owner,mapper,manager);
        var observation=owner.queryForObject("SELECT date_trunc('second',clock_timestamp()-interval '1 hour')",java.time.OffsetDateTime.class).toInstant();
        List<ru.adops.app.connector.serp.SerpCorpusReceipt.Selection> picked=new ArrayList<>();
        for(int i=1;i<=2;i++){
            var scope=original.currentForPreview(oldWs,archivedV31Project,oldActor);assertEquals(archivedV31Config,scope.id());
            var binding=new ru.adops.app.connector.serp.SerpAdvancedReportParser.Binding(oldWs,archivedV31Project,archivedV31Config,"2026-12-23-v1",scope.origin());
            var parsed=ru.adops.app.connector.serp.SerpAdvancedReportParser.parse(binding,UUID.randomUUID(),scope.parsedAt(),
                SerpCorpusOverlapNativeFixture.make("overlap10","archived-v31-"+i,0,observation));
            var pr=original.preview(oldWs,archivedV31Project,oldActor,archivedV31Config,scope.origin(),parsed);
            var im=original.confirm(oldWs,archivedV31Project,oldActor,pr.previewId(),pr.previewHash(),UUID.randomUUID().toString());
            assertEquals(parsed,im.receipt());picked.add(new ru.adops.app.connector.serp.SerpCorpusReceipt.Selection(im.importId(),im.receipt().normalizedSha256()));
        }
        var preview=aggregate.preview(oldWs,archivedV31Project,oldActor,archivedV31Config,picked);
        var corpus=aggregate.confirm(oldWs,archivedV31Project,oldActor,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());
        assertEquals(2,corpus.receipt().eligibleDepth10Count());
        var imports=new GscQueryImportRepository(owner,mapper,manager);
        var end=owner.queryForObject("SELECT (clock_timestamp() AT TIME ZONE 'America/Los_Angeles')::date-7",java.time.LocalDate.class);
        UUID imported=v070Import(imports,oldWs,archivedV31Project,archivedV31Config,oldActor,end,90,
            ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType.WEB,true,V070_SMALL_QUERY);
        t.executeWithoutResult(x->{
            owner.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,oldWs.toString());
            String selected="[{\"source\":\"GSC_QUERY_CSV\",\"importId\":\""+imported+"\"},{\"source\":\"SERP_ADVANCED_CORPUS_OWNER\",\"importId\":\""+corpus.corpusId()+"\"}]";
            archivedV31Hash=owner.queryForObject("INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,rule_ids,sources,max_age_days,important_url_sha256,expires_at,plan_hash) VALUES(?,?,?,?,'2026-12-23-v1',?,'[\"N-01\",\"N-03\",\"N-14\",\"N-15\"]',?::jsonb,30,'[]',clock_timestamp(),?) RETURNING plan_hash",String.class,oldWs,archivedV31Project,archivedV31Plan,archivedV31Config,oldActor,selected,HASH);
            assertEquals("stored-import-evaluator-v31",owner.queryForObject("SELECT evaluator_revision FROM s6_stored_plan WHERE id=?",String.class,archivedV31Plan));
            owner.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",
                oldWs,archivedV31Project,archivedV31Run,archivedV31Plan,oldActor,archivedV31Hash,archivedV31Key,HASH);
            for(String fn:List.of("s6af_expected","s6ag_expected","s6ah_expected")){
                owner.update("""
                    INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal)
                    SELECT ?,?,?,gen_random_uuid(),j->>'source',(j->>'importId')::uuid,(SELECT src->>'normalizedSha256' FROM jsonb_array_elements(p.sources) src WHERE src->>'source'=j->>'source'),j->>'kind',(j->>'ordinal')::int
                    FROM s6_stored_plan p CROSS JOIN LATERAL jsonb_array_elements(%s(p)->'refs') j WHERE p.id=?
                    """.formatted(fn),oldWs,archivedV31Project,archivedV31Run,archivedV31Plan);
                String rule=fn.equals("s6af_expected")?"N-01":fn.equals("s6ag_expected")?"N-03":"N-14";
                owner.update("""
                    INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                    SELECT ?,?,?,?,'2026-12-23-v1','COMPLETED',q->>'verdict',false,q->'reasonCodes',q->'missingSources',
                    (SELECT jsonb_agg(e.id ORDER BY ids.ord) FROM jsonb_array_elements(q->'refs') WITH ORDINALITY ids(j,ord) JOIN s6_stored_evidence e ON e.run_id=? AND e.kind=ids.j->>'kind' AND e.source=ids.j->>'source' AND e.ordinal=(ids.j->>'ordinal')::int),
                    (q->>'matched')::int,(q->>'omitted')::int FROM s6_stored_plan p CROSS JOIN LATERAL (SELECT %s(p) AS q) x WHERE p.id=?
                    """.formatted(fn),oldWs,archivedV31Project,archivedV31Run,rule,archivedV31Run,archivedV31Plan);
            }
            owner.update("""
                INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                VALUES(?,?,?,'N-15','2026-12-23-v1','SKIPPED','NO_DATA',false,'["RULE_UNSUPPORTED"]','[]','[]',0,0)
                """,oldWs,archivedV31Project,archivedV31Run);
        });
    }

    static void archive(){
        var mapper=new ObjectMapper().findAndRegisterModules();var repo=new StoredImportRepository(runtime,mapper,new DataSourceTransactionManager(runtimeSource));
        var plan=repo.getPlan(oldWs,archivedV31Project,oldActor,archivedV31Plan);
        assertEquals("stored-import-evaluator-v31",plan.evaluatorRevision());assertEquals(archivedV31Hash,plan.planHash());
        assertEquals(List.of("N-15"),plan.unsupportedRuleIds());assertEquals(List.of("N-01","N-03","N-14"),plan.supportedRuleIds());
        var run=repo.getRun(oldWs,archivedV31Project,oldActor,archivedV31Run);
        var rows=repo.rules(oldWs,archivedV31Project,oldActor,archivedV31Run);
        var row=rows.stream().filter(x->x.ruleId().equals("N-15")).findFirst().orElseThrow();
        com.fasterxml.jackson.databind.JsonNode encoded=mapper.valueToTree(row);assertEquals(9,encoded.size());
        assertFalse(encoded.has("serpWitnessGroups"));assertFalse(encoded.has("authorizesMetricPass"));
        assertEquals("SKIPPED",row.status());assertEquals("NO_DATA",row.verdict());assertEquals(List.of("RULE_UNSUPPORTED"),row.reasonCodes());
        assertEquals(0,row.matchedEvidenceCount());assertEquals(0,row.omittedEvidenceCount());assertTrue(row.evidenceIds().isEmpty());assertTrue(row.missingSources().isEmpty());
        assertEquals("PARTIAL",rows.stream().filter(x->x.ruleId().equals("N-01")).findFirst().orElseThrow().verdict());
        var n03=rows.stream().filter(x->x.ruleId().equals("N-03")).findFirst().orElseThrow();
        assertEquals("PARTIAL",n03.verdict());assertEquals(1,n03.matchedEvidenceCount());
        var evidence=repo.evidence(oldWs,archivedV31Project,oldActor,archivedV31Run);
        assertEquals(1,evidence.stream().filter(x->"SERP_CORPUS_PAIR".equals(x.kind())).count());
        assertTrue(evidence.stream().anyMatch(x->"SERP_CORPUS_HOST".equals(x.kind())));assertFalse(evidence.stream().anyMatch(x->"SERP_CORPUS_MEMBER_RANKS".equals(x.kind())));
        var pair=evidence.stream().filter(x->"SERP_CORPUS_PAIR".equals(x.kind())).findFirst().orElseThrow();
        assertEquals(10,pair.serpCorpusPair().commonDistinctUrlCount());assertNull(pair.serpCorpusHost());assertNull(pair.serpCorpusMemberRanks());
        assertEquals(n03.evidenceIds(),List.of(pair.evidenceId()));var n14=rows.stream().filter(x->x.ruleId().equals("N-14")).findFirst().orElseThrow();assertEquals("PARTIAL",n14.verdict());assertEquals(n14.evidenceIds(),evidence.stream().filter(x->V073_KIND.equals(x.kind())).map(StoredImportRepository.Evidence::evidenceId).toList());assertTrue(evidence.stream().filter(x->V073_KIND.equals(x.kind())).allMatch(x->x.serpCorpusHost()!=null&&x.serpCorpusMemberRanks()==null));
        assertTrue(in(oldWs,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,oldWs,archivedV31Project,archivedV31Run)));
        assertEquals(run,repo.launch(oldWs,archivedV31Project,oldActor,archivedV31Plan,archivedV31Hash,archivedV31Key,(a,b)->{throw new AssertionError("archived V31 replay must not upgrade to V32");}));
        assertEquals(evidence,repo.evidence(oldWs,archivedV31Project,oldActor,archivedV31Run));
    }

    static void acl()throws Exception{
        var guard=new StagingDatabaseRoleGuard(runtime);guard.verify();
        assertEquals(6,runtime.queryForObject("SELECT count(*)::int FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname LIKE 's6ai_%'",Integer.class));
        var probes=List.of(
            List.of("GRANT EXECUTE ON FUNCTION s6ai_member_ranks(jsonb,timestamptz,int,int) TO adops_gsc_fixture_worker","REVOKE EXECUTE ON FUNCTION s6ai_member_ranks(jsonb,timestamptz,int,int) FROM adops_gsc_fixture_worker"),
            List.of("GRANT EXECUTE ON FUNCTION s6ai_member_ranks(jsonb,timestamptz,int,int) TO PUBLIC","REVOKE EXECUTE ON FUNCTION s6ai_member_ranks(jsonb,timestamptz,int,int) FROM PUBLIC"),
            List.of("GRANT EXECUTE ON FUNCTION s6ai_expected(s6_stored_plan) TO adops_runtime WITH GRANT OPTION","REVOKE GRANT OPTION FOR EXECUTE ON FUNCTION s6ai_expected(s6_stored_plan) FROM adops_runtime"),
            List.of("REVOKE EXECUTE ON FUNCTION s6ai_expected(s6_stored_plan) FROM adops_runtime","GRANT EXECUTE ON FUNCTION s6ai_expected(s6_stored_plan) TO adops_runtime"),
            List.of("ALTER FUNCTION s6ai_member_ranks(jsonb,timestamptz,int,int) SECURITY DEFINER","ALTER FUNCTION s6ai_member_ranks(jsonb,timestamptz,int,int) SECURITY INVOKER"));
        for(var probe:probes){owner.execute(probe.get(0));try{
            assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());
        }finally{owner.execute(probe.get(1));}}
        guard.verify();
        owner.execute("CREATE FUNCTION s6ai_member_ranks(text) RETURNS text LANGUAGE sql IMMUTABLE AS 'SELECT $1'");
        try{
            assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());
            assertThrows(SQLException.class,()->execute(migratorSource,read("grants.sql")));
        }finally{owner.execute("DROP FUNCTION s6ai_member_ranks(text)");}
        owner.update("UPDATE flyway_schema_history SET version='999' WHERE version='074'");
        try{assertEquals("Unsafe staging database role/schema",assertThrows(IllegalStateException.class,guard::verify).getMessage());}
        finally{owner.update("UPDATE flyway_schema_history SET version='074' WHERE version='999'");}
        guard.verify();
    }



    private static final String KIND="SERP_CORPUS_MEMBER_RANKS",REASON="RETAINED_SERP_CORPUS_MEMBER_HOST_BEST_RANKS";
    private static final List<String> MISSING=List.of("APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION","APPROVED_QUERY_INVENTORY","APPROVED_RELEVANT_COMPETITOR_SET",
        "GEO_AI_OVERVIEW_CITATION_OBSERVATIONS","INDEPENDENT_NATIVE_REPORT_VERIFICATION","MANUAL_INCOMPLETE_DEPTH_REVIEW","OPENSEO_SAVED_KEYWORDS_SNAPSHOT","VERIFIED_COMPARABLE_QUERY_PERIODS","VERIFIED_VISIBILITY_DENOMINATORS");
    private static StoredImportRepository.Plan plan(StoredImportRepository repo,V072Fixture f,List<String> rules,List<StoredImportRepository.SourceSelection> selected){
        var p=repo.createPlan(ws1,f.project(),principal,f.config(),"2026-12-23-v1",rules,selected,30,List.of());
        assertEquals("stored-import-evaluator-v32",p.evaluatorRevision());assertTrue(p.supportedRuleIds().contains("N-15"));return p;
    }
    static void raw()throws Exception{
        var manager=new DataSourceTransactionManager(runtimeSource);var repo=new StoredImportRepository(runtime,V071_JSON,manager);
        var f=v072Fixture("host:joint");var positive=plan(repo,f,List.of("N-15"),v072Selection(f));
        var genuine=repo.launch(ws1,f.project(),principal,positive.planId(),positive.planHash(),UUID.randomUUID().toString(),new StoredImportEvaluator()::evaluate);
        var result=repo.rules(ws1,f.project(),principal,genuine.runId()).getFirst();assertEquals("PARTIAL",result.verdict());assertEquals(3,result.matchedEvidenceCount());assertEquals(0,result.omittedEvidenceCount());
        assertEquals(MISSING,result.missingSources());assertEquals(List.of(REASON),result.reasonCodes());
        var ordinals=List.of(1,2,3);var evidence=repo.evidence(ws1,f.project(),principal,genuine.runId());
        assertEquals(ordinals,evidence.stream().map(StoredImportRepository.Evidence::ordinal).toList());
        assertTrue(evidence.stream().allMatch(x->KIND.equals(x.kind())&&x.serpCorpusMemberRanks()!=null&&x.serpCorpusHost()==null&&x.serpCorpusPair()==null));
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws1,f.project(),genuine.runId())));
        var ids=result.evidenceIds();Set<UUID> unique=new HashSet<>();unique.add(positive.planId());
        for(String forged:List.of("PAIR_WITHOUT_N03","HOST_WITHOUT_N14","WRONG_SOURCE","WRONG_IMPORT","WRONG_SHA","ZERO_ORDINAL","CAP_PLUS_ONE","OUTSIDE_ROSTER",
            "ORDER","COUNT","DUPLICATE","MISSING_REF","WRONG_REASON","WRONG_MISSING","PASS","FAIL","FOREIGN_RUN")){
            var p=plan(repo,f,List.of("N-15"),v072Selection(f));assertTrue(unique.add(p.planId()),forged);UUID rawRun=UUID.randomUUID();
            var failure=assertThrows(DataAccessException.class,()->in(ws1,()->{
                v070RawStart(p,f.project(),rawRun);
                List<Integer> selected=switch(forged){case "ZERO_ORDINAL"->List.of(0);case "CAP_PLUS_ONE"->List.of(11);case "OUTSIDE_ROSTER"->List.of(4);case "PAIR_WITHOUT_N03","HOST_WITHOUT_N14"->List.of(1);default->ordinals;};
                v072RawEvidence(p,f,rawRun,forged.equals("WRONG_SOURCE")?"SERP_ADVANCED_OWNER":V072_SOURCE,
                    forged.equals("WRONG_IMPORT")?UUID.randomUUID():f.corpus(),forged.equals("PAIR_WITHOUT_N03")?V072_KIND:forged.equals("HOST_WITHOUT_N14")?V073_KIND:KIND,
                    forged.equals("WRONG_SHA")?HASH:null,selected);
                var refs=new ArrayList<>(forged.equals("FOREIGN_RUN")?ids:v070RawIds(rawRun));
                if(forged.equals("ORDER"))Collections.reverse(refs);if(forged.equals("DUPLICATE"))refs.set(1,refs.getFirst());if(forged.equals("MISSING_REF"))refs.removeLast();
                v072RawResult(f,rawRun,"N-15",forged.equals("PASS")?"PASS":forged.equals("FAIL")?"FAIL":"PARTIAL",
                    forged.equals("WRONG_REASON")?List.of("RULE_UNSUPPORTED"):List.of(REASON),
                    forged.equals("WRONG_MISSING")?List.of():MISSING,refs,forged.equals("COUNT")?4:forged.equals("MISSING_REF")?2:3,forged.equals("COUNT")?1:0);
                return true;
            }),forged);
            assertEquals("P0001",state(failure),forged+": "+failure.getMostSpecificCause().getMessage());
            var diagnostic=failure.getMostSpecificCause().getMessage();
            switch(forged){
                case "WRONG_SOURCE","WRONG_IMPORT","WRONG_SHA"->assertTrue(diagnostic.contains("S6 unbound evidence"),diagnostic);
                case "PAIR_WITHOUT_N03"->assertTrue(diagnostic.contains("S6ag invalid corpus evidence"),diagnostic);
                case "HOST_WITHOUT_N14"->assertTrue(diagnostic.contains("S6ah invalid corpus host evidence"),diagnostic);
                case "ZERO_ORDINAL","CAP_PLUS_ONE"->assertTrue(diagnostic.contains("S6ai invalid corpus member rank evidence"),diagnostic);
                case "OUTSIDE_ROSTER"->assertTrue(diagnostic.contains("S6ai invalid corpus member rank ordinal or eligibility"),diagnostic);
                case "DUPLICATE"->assertTrue(diagnostic.contains("S6 invalid result shape")||diagnostic.contains("S6ai result evidence shape"),diagnostic);
                default->assertTrue(diagnostic.contains("S6ai exact retained SERP member ranks"),diagnostic);
            }
            v072AssertRollback(f,rawRun);
        }
        var dup=plan(repo,f,List.of("N-15"),v072Selection(f));UUID duplicate=UUID.randomUUID();
        var dupFailure=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(dup,f.project(),duplicate);v072RawEvidence(dup,f,duplicate,V072_SOURCE,f.corpus(),KIND,null,List.of(1,1));return true;}));
        assertEquals("23505",state(dupFailure));v072AssertRollback(f,duplicate);
        var deferred=plan(repo,f,List.of("N-15"),v072Selection(f));UUID incomplete=UUID.randomUUID();
        var failed=assertThrows(RuntimeException.class,()->in(ws1,()->{v070RawStart(deferred,f.project(),incomplete);v072RawEvidence(deferred,f,incomplete,V072_SOURCE,f.corpus(),KIND,null,ordinals);return true;}));
        Throwable cause=failed;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
        var sql=assertInstanceOf(SQLException.class,cause);assertEquals("XX000",sql.getSQLState());assertTrue(sql.getMessage().contains("INVALID_STORED_RESULT"));v072AssertRollback(f,incomplete);
        record Case(String target,String kind,String reason,List<String> missing,String diagnostic){}
        for(var test:List.of(
            new Case("N-03",KIND,V072_REASON,V072_MISSING,"S6ag exact retained SERP overlap"),
            new Case("N-14",KIND,V073_REASON,V073_MISSING,"S6ah exact retained SERP host inventory"),
            new Case("N-15",V073_KIND,REASON,MISSING,"S6ai exact retained SERP member ranks"),
            new Case("N-15",V072_KIND,REASON,MISSING,"S6ai exact retained SERP member ranks"))){
            var joint=plan(repo,f,List.of("N-03","N-14","N-15"),v072Selection(f));UUID raw=UUID.randomUUID();
            var bad=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(joint,f.project(),raw);v072RawEvidence(joint,f,raw,V072_SOURCE,f.corpus(),test.kind(),null,ordinals);
                v072RawResult(f,raw,test.target(),"PARTIAL",List.of(test.reason()),test.missing(),v070RawIds(raw),3,0);return true;}));
            v070Reject(test.toString(),bad,test.diagnostic());v072AssertRollback(f,raw);
        }
        var imports=new GscQueryImportRepository(runtime,V071_JSON,manager);
        var end=in(ws1,()->runtime.queryForObject("SELECT (clock_timestamp() AT TIME ZONE 'America/Los_Angeles')::date-7",java.time.LocalDate.class));
        UUID query=v070Import(imports,ws1,f.project(),f.config(),principal,end,90,ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType.WEB,true,V070_SMALL_QUERY);
        var selections=new ArrayList<>(v072Selection(f));selections.add(new StoredImportRepository.SourceSelection("GSC_QUERY_CSV",query));
        var mixed=plan(repo,f,List.of("N-01","N-15"),selections);UUID wrongRule=UUID.randomUUID();
        var cross=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(mixed,f.project(),wrongRule);v072RawEvidence(mixed,f,wrongRule,V072_SOURCE,f.corpus(),KIND,null,List.of(1));v072RawResult(f,wrongRule,"N-01","PARTIAL",List.of(V070_QUERY_REASON),V070_BASE_MISSING,List.of(v070RawIds(wrongRule).getFirst()),1,0);return true;}));
        v070Reject("old rule consumes member",cross,"S6ai corpus evidence only for selected N-03/N-14/N-15");v072AssertRollback(f,wrongRule);
    }
    static void revisions()throws Exception{
        assertEquals("stored-import-evaluator-v31",runtime.queryForObject("SELECT s6ai_prior_outer_revision(?,?::jsonb)",String.class,"stored-import-evaluator-v32","[\"N-15\"]"));
        assertEquals("stored-import-evaluator-v37",runtime.queryForObject("SELECT s6ai_prior_outer_revision(?,?::jsonb)",String.class,"stored-import-evaluator-v37","[\"N-15\"]"));
        var ownerTx=new TransactionTemplate(new DataSourceTransactionManager(Objects.requireNonNull(owner.getDataSource())));
        record Check(String revision,String rules,String failure){}
        for(var test:List.of(new Check("stored-import-evaluator-v32","[\"N-15\"]",null),
            new Check("stored-import-evaluator-v32","[\"N-01\"]","s6ai_v32_required_rule"),
            new Check("stored-import-evaluator-v31","[\"N-14\",\"N-15\"]",null),
            new Check("stored-import-evaluator-v41","[\"N-15\"]","s6_stored_plan_evaluator_revision_check"))){
            Runnable probe=()->ownerTx.executeWithoutResult(status->{
                owner.execute("CREATE TEMP TABLE v074_plan_check_probe(evaluator_revision text NOT NULL,rule_ids jsonb NOT NULL,graph_policies jsonb NOT NULL,joint_policies jsonb,elmo_leader_policy jsonb) ON COMMIT DROP");
                var definitions=owner.queryForList("""
                    SELECT conname,pg_get_constraintdef(oid) AS definition FROM pg_constraint WHERE conrelid='public.s6_stored_plan'::regclass
                    AND conname IN ('s6_stored_plan_graph_policies_check','s6_stored_plan_evaluator_revision_check','s6_stored_plan_joint_revision_check','s6l_elmo_policy_revision','s6ag_v30_required_rule','s6ah_v31_required_rule','s6ai_v32_required_rule')
                    """);
                assertEquals(7,definitions.size());for(var d:definitions)owner.execute("ALTER TABLE v074_plan_check_probe ADD CONSTRAINT "+d.get("conname")+" "+d.get("definition"));
                owner.update("INSERT INTO v074_plan_check_probe VALUES(?,?::jsonb,'[]',NULL,NULL)",test.revision(),test.rules());
            });
            if(test.failure()==null)probe.run();else{var error=assertThrows(DataAccessException.class,probe::run,test.toString());assertEquals("23514",state(error));assertTrue(error.getMostSpecificCause().getMessage().contains(test.failure()));}
        }
        var repo=new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));var f=v072Fixture("host:joint");var p=plan(repo,f,List.of("N-15"),v072Selection(f));
        for(String patch:List.of("{\"evaluator_revision\":\"stored-import-evaluator-v38\"}","{\"rule_ids\":[\"N-01\"]}","{\"evaluator_revision\":\"stored-import-evaluator-v31\"}")){
            var wrong=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("""
                SELECT s6m_plan_proof(jsonb_populate_record(p,?::jsonb)) FROM s6_stored_plan p WHERE p.id=?
                """,Boolean.class,patch,p.planId())));
            assertEquals("XX000",state(wrong));assertTrue(wrong.getMostSpecificCause().getMessage().contains("INVALID_STORED_RESULT"));
        }
        var raw=in(ws1,()->runtime.queryForMap("SELECT sources::text AS sources,plan_hash FROM s6_stored_plan WHERE id=?",p.planId()));
        String frozen=(String)raw.get("sources"),hash=(String)raw.get("plan_hash");
        var sources=(com.fasterxml.jackson.databind.node.ArrayNode)V071_JSON.readTree(frozen);
        ((com.fasterxml.jackson.databind.node.ObjectNode)sources.get(0).path("receiptSummary")).put("freshEligibleCount",2);
        owner.execute("ALTER TABLE s6_stored_plan DISABLE TRIGGER USER");
        try{assertEquals(1,v071Owner(()->owner.update("UPDATE s6_stored_plan p SET sources=?::jsonb,plan_hash=s6m_plan_digest(jsonb_populate_record(p,jsonb_build_object('sources',?::jsonb))) WHERE id=?",sources.toString(),sources.toString(),p.planId())));}
        finally{owner.execute("ALTER TABLE s6_stored_plan ENABLE TRIGGER USER");}
        try{
            var invalid=assertThrows(DataAccessException.class,()->in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,p.planId())));
            assertEquals("XX000",state(invalid));assertTrue(invalid.getMostSpecificCause().getMessage().contains("INVALID_STORED_SOURCE"));
        }finally{
            owner.execute("ALTER TABLE s6_stored_plan DISABLE TRIGGER USER");
            try{assertEquals(1,v071Owner(()->owner.update("UPDATE s6_stored_plan SET sources=?::jsonb,plan_hash=? WHERE id=?",frozen,hash,p.planId())));}
            finally{owner.execute("ALTER TABLE s6_stored_plan ENABLE TRIGGER USER");}
        }
        assertEquals(p,repo.getPlan(ws1,f.project(),principal,p.planId()));
        owner.execute("ALTER TABLE s6_stored_plan DISABLE TRIGGER USER");
        try{var noN15=assertThrows(DataAccessException.class,()->v071Owner(()->owner.update("UPDATE s6_stored_plan SET rule_ids='[\"N-01\"]' WHERE id=?",p.planId())));assertEquals("23514",state(noN15));assertTrue(noN15.getMostSpecificCause().getMessage().contains("s6ai_v32_required_rule"));}
        finally{owner.execute("ALTER TABLE s6_stored_plan ENABLE TRIGGER USER");}
        assertTrue(in(ws1,()->runtime.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,p.planId())));
        String selected=V071_JSON.createArrayNode().add(V071_JSON.createObjectNode().put("source",V072_SOURCE).put("importId",f.corpus().toString())).toString();
        for(var ids:List.of(List.of("N-15","N-01"),List.of("N-15","N-03","N-14","N-01"))){
            var wrong=assertThrows(DataAccessException.class,()->in(ws1,()->{v072RawPlan(f,ids,selected);return true;}));assertEquals("P0001",state(wrong));
        }
    }
    static void compact()throws Exception{
        var f=v072Fixture("host:joint");var receipt=f.receipt().deepCopy();var members=receipt.path("members");
        // Pure projection only; edited observation times are not accepted as authoritative source proof.
        for(int i=0;i<3;i++)((com.fasterxml.jackson.databind.node.ObjectNode)members.get(i)).put("observedAt","2026-11-29T12:00:0"+i+"Z");
        String q="SELECT s6ai_member_ranks(?::jsonb,?::timestamptz,30,?::int)::text";
        var exact=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,receipt.toString(),"2026-12-29T12:00:00.000000Z",null)));
        var sparse=V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,receipt.toString(),"2026-12-29T12:00:00.000001Z",null)));
        assertEquals(3,exact.size());assertEquals(2,sparse.size());assertEquals(exact.get(1),sparse.get(0));assertEquals(exact.get(2),sparse.get(1));
        assertEquals("[]",in(ws1,()->runtime.queryForObject(q,String.class,receipt.toString(),"2026-12-29T12:00:00.000001Z",1)));
        assertEquals(exact.get(1),V071_JSON.readTree(in(ws1,()->runtime.queryForObject(q,String.class,receipt.toString(),"2026-12-29T12:00:00.000001Z",2))).get(0));
        var hosts=V071_JSON.readTree(in(ws1,()->runtime.queryForObject("SELECT s6ah_hosts(?::jsonb,?::timestamptz,30,NULL)::text",String.class,receipt.toString(),"2026-12-29T12:00:00.000001Z")));
        var byHost=new TreeMap<Integer,Map<Integer,List<Integer>>>();for(var h:hosts){var map=new TreeMap<Integer,List<Integer>>();for(var m:h.path("memberMatches")){var rows=new ArrayList<Integer>();m.path("itemOrdinals").forEach(x->rows.add(x.asInt()));map.put(m.path("memberOrdinal").asInt(),rows);}byHost.put(h.path("hostOrdinal").asInt(),map);}
        var projected=new TreeMap<Integer,Map<Integer,List<Integer>>>();for(var m:sparse){var ranks=new TreeSet<Integer>();var items=new TreeSet<Integer>();int ordinal=m.path("memberOrdinal").asInt();
            for(var h:m.path("hostMatches")){var rowList=new ArrayList<Integer>();assertEquals(h.path("rows").get(0).path("rankGroup"),h.path("minRankGroup"));assertEquals(h.path("rows").get(0).path("itemOrdinal"),h.path("bestItemOrdinal"));
                for(var row:h.path("rows")){assertTrue(ranks.add(row.path("rankGroup").asInt()));assertTrue(items.add(row.path("itemOrdinal").asInt()));rowList.add(row.path("itemOrdinal").asInt());}
                projected.computeIfAbsent(h.path("hostOrdinal").asInt(),k->new TreeMap<>()).put(ordinal,rowList);
            }assertEquals(java.util.stream.IntStream.rangeClosed(1,10).boxed().toList(),List.copyOf(ranks));assertEquals(10,items.size());}
        assertEquals(byHost,projected);
        var repo=new StoredImportRepository(runtime,V071_JSON,new DataSourceTransactionManager(runtimeSource));var old=v072Fixture("host:joint",true);var plan=plan(repo,old,List.of("N-15"),v072Selection(old));UUID raw=UUID.randomUUID();
        var forbidden=assertThrows(DataAccessException.class,()->in(ws1,()->{v070RawStart(plan,old.project(),raw);v072RawEvidence(plan,old,raw,V072_SOURCE,old.corpus(),KIND,null,List.of(1));return true;}));
        v070Reject("stale-only member cannot be positive",forbidden,"S6ai invalid corpus member rank ordinal or eligibility");v072AssertRollback(old,raw);
    }
}
