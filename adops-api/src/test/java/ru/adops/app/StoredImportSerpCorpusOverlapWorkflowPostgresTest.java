package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.*;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;


import ru.adops.app.connector.serp.SerpCorpusReceipt;
import ru.adops.app.connector.serp.SerpCorpusReceipt.Selection;


import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Actual V072 restricted PostgreSQL and secured MockMvc; pinned native synthetic V045/V071 sources only. */
class StoredImportSerpCorpusOverlapWorkflowPostgresTest {
    private static final String PW="serp-overlap-fixture-only",CATALOG="2026-12-23-v1",ORIGIN="https://example.com";
    private static final String OWNER="oidc:"+"b".repeat(64),VIEWER="oidc:"+"c".repeat(64),OTHER="oidc:"+"d".repeat(64);
    private final UUID ws=UUID.randomUUID(),ws2=UUID.randomUUID(),p=UUID.randomUUID(),cfg=UUID.randomUUID();
    private final ObjectMapper json=new ObjectMapper().registerModule(new JavaTimeModule()).setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private PostgreSQLContainer<?> pg;private PGSimpleDataSource migrator;private JdbcTemplate db;private TransactionTemplate tx;private DataSourceTransactionManager tm;
    private SerpAdvancedImportRepository originalRepo;private SerpCorpusRepository repo;
    private StoredImportRepository storedRepo;
    @BeforeEach void setup()throws Exception{
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(),"Docker unavailable");
        pg=new PostgreSQLContainer<>("postgres:17.7-alpine").withDatabaseName("postgres");pg.start();
        var cluster=source(pg.getJdbcUrl(),pg.getUsername(),pg.getPassword());var admin=new JdbcTemplate(cluster);
        execute(cluster,read("bootstrap-roles.sql"));admin.execute("CREATE DATABASE adops_staging OWNER adops_owner");
        String stage=pg.getJdbcUrl().replaceFirst("/postgres(?:\\?.*)?$","/adops_staging");execute(source(stage,pg.getUsername(),pg.getPassword()),read("bootstrap-schema.sql"));
        admin.execute("ALTER ROLE adops_migrator PASSWORD '"+PW+"'");admin.execute("ALTER ROLE adops_runtime PASSWORD '"+PW+"'");
        StagingMigration.migrate(stage,PW,Path.of("..","catalog","rules.json").toAbsolutePath().normalize().toString());
        migrator=source(stage,"adops_migrator",PW);execute(migrator,read("grants.sql"));
        provision(ws,OWNER,"OWNER");provision(ws,VIEWER,"VIEWER");provision(ws,OTHER,"OWNER");provision(ws2,OWNER,"OWNER");
        var runtime=source(stage,"adops_runtime",PW);db=new JdbcTemplate(runtime);tm=new DataSourceTransactionManager(runtime);tx=new TransactionTemplate(tm);
        new StagingDatabaseRoleGuard(db).verify();
        for(UUID tenant:List.of(ws,ws2))scoped(tenant,()->{db.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,'SERP fixture')",tenant,p);db.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",tenant,p,cfg);db.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",cfg,tenant,p);return true;});
        originalRepo=new SerpAdvancedImportRepository(db,json,tm);repo=new SerpCorpusRepository(db,json,tm);storedRepo=new StoredImportRepository(db,json,tm);
    }


    @AfterEach void stop(){if(pg!=null)pg.stop();}



    @TestConfiguration @EnableWebMvc @EnableWebSecurity
    static class WebFixture implements WebMvcConfigurer {
        @Override public void extendMessageConverters(List<HttpMessageConverter<?>> converters){
            // @EnableWebMvc here has no Boot Jackson auto-configuration; preserve the
            // converter/modules and mirror Boot's production ISO date-time setting.
            for(var converter:converters)if(converter instanceof MappingJackson2HttpMessageConverter jackson)
                jackson.getObjectMapper().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        }
        @Bean SerpAdvancedImportController originalController(SerpAdvancedImportService service){return new SerpAdvancedImportController(service);}
        @Bean SerpAdvancedImportAdvice originalAdvice(){return new SerpAdvancedImportAdvice();}
        @Bean SerpCorpusController corpusController(SerpCorpusService service){return new SerpCorpusController(service);}
        @Bean SerpCorpusAdvice corpusAdvice(){return new SerpCorpusAdvice();}
        @Bean StoredImportController storedController(StoredImportService service){return new StoredImportController(service);}
        @Bean StoredImportAdvice storedAdvice(){return new StoredImportAdvice();}
        @Bean GscPageImportController gscPageController(GscPageImportService service){return new GscPageImportController(service);}
        @Bean GscPageImportAdvice gscPageAdvice(){return new GscPageImportAdvice();}
        @Bean GscQueryImportController gscController(GscQueryImportService service){return new GscQueryImportController(service);}
        @Bean GscQueryImportAdvice gscAdvice(){return new GscQueryImportAdvice();}
        @Bean GscJointImportController jointController(GscJointImportService service){return new GscJointImportController(service);}
        @Bean GscJointImportAdvice jointAdvice(){return new GscJointImportAdvice();}
        @Bean HarHttpComparisonImportController harHttpComparisonController(HarHttpComparisonImportService service){return new HarHttpComparisonImportController(service);}
        @Bean HarHttpComparisonImportAdvice harHttpComparisonAdvice(){return new HarHttpComparisonImportAdvice();}
    }
    private AnnotationConfigWebApplicationContext context(){
        var c=new AnnotationConfigWebApplicationContext();
        c.setServletContext(new MockServletContext());c.getEnvironment().setActiveProfiles("test");
        c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("synthetic-test",
            Map.<String,Object>of("ADOPS_DEV_USERNAME","synthetic-owner","ADOPS_DEV_PASSWORD","synthetic-password-for-local-test")));
        c.register(WebFixture.class,SecurityConfig.class);
        c.addBeanFactoryPostProcessor(f->{
            f.registerSingleton("originalService",new SerpAdvancedImportService(originalRepo));
            f.registerSingleton("corpusService",new SerpCorpusService(repo));
            f.registerSingleton("storedService",new StoredImportService(storedRepo));
            f.registerSingleton("gscPageService",new GscPageImportService(new OwnershipAccess(db),new GscPageImportRepository(db,json,tm),db,tm));
            f.registerSingleton("gscQueryService",new GscQueryImportService(new OwnershipAccess(db),new GscQueryImportRepository(db,json,tm),db,tm));
            f.registerSingleton("gscJointService",new GscJointImportService(new OwnershipAccess(db),new GscJointImportRepository(db,json,tm),db,tm));
            f.registerSingleton("harHttpComparisonService",new HarHttpComparisonImportService(new HarHttpComparisonImportRepository(db,json,tm)));
        });c.refresh();return c;
    }
    private MockMvc mvc(AnnotationConfigWebApplicationContext c){
        return MockMvcBuilders.webAppContextSetup(c).addFilters(new SerpAdvancedUploadFilter(),new SerpCorpusRequestFilter(),new GscJointUploadFilter(),new HarHttpComparisonUploadFilter()).apply(springSecurity()).build();
    }
    private String path(UUID project,String endpoint){return "/api/v1/projects/"+project+"/"+endpoint;}
    private String upload(byte[] raw,UUID config)throws Exception{
        var o=json.createObjectNode().put("configVersionId",config.toString()).put("catalogVersionId",CATALOG)
            .put("fileBase64",Base64.getEncoder().encodeToString(raw));
        for(String flag:List.of("alreadyHeldNativeReport","authorizedProjectScope","noPersonalSecretsOrRestrictedData","acknowledgeUnverifiedAndNoCoverage"))o.put(flag,true);
        return json.writeValueAsString(o);
    }
    private Selection original(MockMvc mvc,UUID project,UUID config,String variant,String query,int density,Instant observation)throws Exception{
        byte[] raw=SerpCorpusOverlapNativeFixture.make(variant,query,density,observation);
        assertTrue(raw.length<=524288);
        try{
            var pr=mvc.perform(post(path(project,"serp-advanced-import-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(upload(raw,config)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            JsonNode preview=json.readTree(pr);
            assertFalse(pr.contains("synthetic-v072-query"));assertFalse(pr.contains("example.com/fixture"));
            String confirm=json.createObjectNode().put("previewId",preview.path("previewId").asText()).put("previewHash",preview.path("previewHash").asText()).put("confirmImport",true).toString();
            var committed=mvc.perform(post(path(project,"serp-advanced-imports")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).header("Idempotency-Key",key()).contentType("application/json").content(confirm))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            var doc=json.readTree(committed);
            return new Selection(UUID.fromString(doc.path("importId").asText()),doc.path("receipt").path("normalizedSha256").asText());
        }finally{Arrays.fill(raw,(byte)0);}
    }
    private Selection hostOriginal(MockMvc mvc,UUID project,UUID config,String variant,String query,int density,Instant observation)throws Exception{
        byte[] raw=SerpCorpusHostNativeFixture.make(variant,query,density,observation);
        assertTrue(raw.length<=524288);
        try{
            var pr=mvc.perform(post(path(project,"serp-advanced-import-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(upload(raw,config)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            JsonNode preview=json.readTree(pr);
            assertFalse(pr.contains("synthetic-v073-query"));assertFalse(pr.contains("example.com/fixture"));
            String confirm=json.createObjectNode().put("previewId",preview.path("previewId").asText()).put("previewHash",preview.path("previewHash").asText()).put("confirmImport",true).toString();
            var committed=mvc.perform(post(path(project,"serp-advanced-imports")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).header("Idempotency-Key",key()).contentType("application/json").content(confirm))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            var doc=json.readTree(committed);
            return new Selection(UUID.fromString(doc.path("importId").asText()),doc.path("receipt").path("normalizedSha256").asText());
        }finally{Arrays.fill(raw,(byte)0);}
    }
    private String selection(UUID config,List<Selection> selected)throws Exception{
        var o=json.createObjectNode().put("configVersionId",config.toString()).put("catalogVersionId",CATALOG)
            .put("confirmAuthorizedAggregation",true).put("confirmDeclaredSelectedCore",true).put("acknowledgeUnverifiedAndNoCoverage",true);
        o.set("members",json.valueToTree(selected));return o.toString();
    }
    private String confirm(JsonNode preview){
        return json.createObjectNode().put("previewId",preview.path("previewId").asText())
            .put("previewHash",preview.path("previewHash").asText()).put("confirmCorpus",true).toString();
    }
    private JsonNode preview(MockMvc mvc,UUID p,UUID cfg,List<Selection> s)throws Exception{
        return json.readTree(mvc.perform(post(path(p,"serp-corpus-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
            .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(selection(cfg,s)))
            .andExpect(status().isCreated()).andExpect(header().string("Cache-Control","no-store")).andReturn().getResponse().getContentAsString());
    }
    private JsonNode commit(MockMvc mvc,UUID p,JsonNode pr,String key)throws Exception{
        return json.readTree(mvc.perform(post(path(p,"serp-corpora")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
            .header("X-Workspace-Id",ws.toString()).header("Idempotency-Key",key).contentType("application/json").content(confirm(pr)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }
    private JsonNode read(MockMvc mvc,String url,String actor)throws Exception{
        return json.readTree(mvc.perform(get(url).with(user(actor).roles(actor.equals(VIEWER)?"VIEWER":"OWNER"))
            .header("X-Workspace-Id",ws.toString())).andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
            .andReturn().getResponse().getContentAsString());
    }
    private static final String SOURCE="SERP_ADVANCED_CORPUS_OWNER",KIND="SERP_CORPUS_PAIR",REV="stored-import-evaluator-v30";
    private static final String POS="RETAINED_SERP_CORPUS_PAIR_THREE_COMMON_URLS",BELOW="NO_RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS",
        SHORT="FRESH_ELIGIBLE_SERP_CORPUS_PAIR_REQUIRED",ABSENT="OWNER_SELECTED_SERP_CORPUS_REQUIRED";
    private static final List<String> MISSING=List.of("APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION","APPROVED_QUERY_INVENTORY",
        "INDEPENDENT_NATIVE_REPORT_VERIFICATION","MANUAL_INCOMPLETE_DEPTH_REVIEW","MANUAL_MIXED_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE",
        "SIGNIFICANT_URL_PARAMETER_REVIEW");
    private record Choice(String source,UUID id){}
    private Choice choice(JsonNode corpus){return new Choice(SOURCE,uuid(corpus,"corpusId"));}
    private UUID uuid(JsonNode node,String k){return UUID.fromString(node.path(k).asText());}
    private Instant databaseObservation(){return db.queryForObject("SELECT clock_timestamp()",java.time.OffsetDateTime.class).toInstant().minusSeconds(3600).truncatedTo(ChronoUnit.SECONDS);}
    private ObjectNode request(UUID config,List<String> rules,Choice... choices){
        var n=json.createObjectNode().put("configVersionId",config.toString()).put("catalogVersionId",CATALOG).put("maxAgeDays",30);
        var ids=n.putArray("ruleIds");rules.forEach(ids::add);n.putArray("importantUrlSha256");var sources=n.putArray("sourceImports");
        for(var ch:choices)sources.addObject().put("source",ch.source()).put("importId",ch.id().toString());
        return n;
    }
    private ObjectNode launch(JsonNode plan){return json.createObjectNode().put("planId",plan.path("planId").asText()).put("planHash",plan.path("planHash").asText());}
    private MockHttpServletRequestBuilder identity(MockHttpServletRequestBuilder b,UUID workspace,String actor){
        return b.with(user(actor).roles(actor.equals(VIEWER)?"VIEWER":"OWNER")).header("X-Workspace-Id",workspace.toString());
    }
    private MvcResult writeStored(MockMvc mvc,String url,UUID workspace,String actor,JsonNode input,String idem,boolean withCsrf)throws Exception{
        var b=identity(post(url),workspace,actor).contentType("application/json").content(input.toString());
        if(withCsrf)b.with(csrf().asHeader());if(idem!=null)b.header("Idempotency-Key",idem);
        return mvc.perform(b).andReturn();
    }
    private MvcResult getStored(MockMvc mvc,String url,UUID workspace,String actor)throws Exception{
        return mvc.perform(identity(get(url),workspace,actor)).andReturn();
    }
    private JsonNode success(MvcResult result,int code)throws Exception{
        // Never dump a source receipt or idempotency key on a failing test.
        int actual=result.getResponse().getStatus();
        if(actual!=code){
            var error=json.readTree(result.getResponse().getContentAsString());
            String problem=error==null?"UNKNOWN":error.path("code").asText("UNKNOWN");
            assertEquals(code,actual,"Expected status; problem="+problem);
        }
        String cc=result.getResponse().getHeader("Cache-Control");
        assertNotNull(cc);assertTrue(cc.contains("no-store"));
        return json.readTree(result.getResponse().getContentAsString());
    }
    private void error(MvcResult r,int http,String code)throws Exception{
        assertEquals(http,r.getResponse().getStatus(),"Unexpected fixed local error status");
        if(code!=null)assertEquals(code,json.readTree(r.getResponse().getContentAsString()).path("code").asText());
        String body=r.getResponse().getContentAsString();
        assertFalse(body.contains("synthetic-v072-query-"));assertFalse(body.contains("example.com/fixture"));
        assertFalse(body.contains("SQLSTATE"));
    }
    private JsonNode plan(MockMvc mvc,UUID project,JsonNode body)throws Exception{
        return success(writeStored(mvc,path(project,"stored-import-plans"),ws,OWNER,body,null,true),201);
    }
    private JsonNode run(MockMvc mvc,UUID project,JsonNode plan,String key)throws Exception{
        return success(writeStored(mvc,path(project,"stored-import-runs"),ws,OWNER,launch(plan),key,true),201);
    }
    private JsonNode storedRead(MockMvc mvc,String endpoint)throws Exception{
        return success(getStored(mvc,endpoint,ws,VIEWER),200);
    }
    private String planPath(UUID project,JsonNode plan){return path(project,"stored-import-plans")+"/"+plan.path("planId").asText();}
    private String runPath(UUID project,JsonNode run){return path(project,"stored-import-runs")+"/"+run.path("runId").asText();}
    private JsonNode corpus(MockMvc mvc,UUID project,UUID config,List<Selection> chosen)throws Exception{
        return commit(mvc,project,preview(mvc,project,config,chosen),key());
    }
    private static List<String> strings(JsonNode list){
        assertTrue(list.isArray());var result=new ArrayList<String>();list.forEach(v->{assertTrue(v.isTextual());result.add(v.asText());});return result;
    }
    private static void fields(JsonNode node,String... names){
        assertTrue(node.isObject());var actual=new HashSet<String>();node.fieldNames().forEachRemaining(actual::add);
        assertEquals(Set.of(names),actual);
    }
    private static JsonNode oneSource(JsonNode plan,String kind){
        var selected=new ArrayList<JsonNode>();plan.path("sources").forEach(s->{if(kind.equals(s.path("source").asText()))selected.add(s);});
        assertEquals(1,selected.size());return selected.getFirst();
    }
    private static JsonNode rule(JsonNode response,String rule){
        var found=new ArrayList<JsonNode>();response.path("items").forEach(r->{if(rule.equals(r.path("ruleId").asText()))found.add(r);});
        assertEquals(1,found.size());return found.getFirst();
    }
    private static int choose(int n){return n*(n-1)/2;}
    private static int pairOrdinal(int n,int i,int j){return ((i-1)*(2*n-i))/2+j-i;}
    private JsonNode assertSnapshot(JsonNode plan,JsonNode corpus,int n,int e,int f){
        assertCorpusSnapshot(plan,corpus,n,e,f,REV,"N-03");return oneSource(plan,SOURCE);
    }
    private JsonNode assertCorpusSnapshot(JsonNode plan,JsonNode corpus,int n,int e,int f,String expectedRevision,String ruleId){
        assertEquals(expectedRevision,plan.path("evaluatorRevision").asText());assertTrue(strings(plan.path("supportedRuleIds")).contains(ruleId));
        JsonNode source=oneSource(plan,SOURCE),receipt=corpus.path("receipt"),summary=source.path("receiptSummary");
        fields(source,"source","importId","configVersionId","sourceVersion","normalizerRevision","bindingRevision","normalizedSha256","importedAt","observationAt","ageBasis","freshness","sourceTrust","populationCoverageKnown","authorizesMetricPass","receiptSummary");
        assertEquals(corpus.path("corpusId"),source.path("importId"));assertEquals(corpus.path("configVersionId"),source.path("configVersionId"));
        for(String k:List.of("sourceVersion","normalizerRevision","bindingRevision","normalizedSha256"))assertEquals(receipt.path(k),source.path(k));
        assertEquals("OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION",source.path("ageBasis").asText());
        assertEquals("OWNER_UPLOADED_UNVERIFIED",source.path("sourceTrust").asText());
        assertFalse(source.path("populationCoverageKnown").asBoolean());assertFalse(source.path("authorizesMetricPass").asBoolean());
        assertEquals(Instant.parse(corpus.path("createdAt").asText()),Instant.parse(source.path("importedAt").asText()));
        assertEquals(Instant.parse(receipt.path("observedAtMin").asText()),Instant.parse(source.path("observationAt").asText()));
        assertTrue(source.path("observationAt").asText().matches(".*\\.\\d{6}Z"));assertTrue(source.path("importedAt").asText().matches(".*\\.\\d{6}Z"));
        fields(summary,"expectedOriginSha256","nativeApiVersion","searchDomainSha256","locationCode","languageCode","device","os","declaredUtcDay","observedAtMin","observedAtMax","coreSha256","sourceSetSha256","coreCount","eligibleDepth10Count","freshEligibleCount","selectedPairCount","eligiblePairCount","freshComparablePairCount","memberStatuses");
        for(String k:List.of("expectedOriginSha256","nativeApiVersion","searchDomainSha256","locationCode","languageCode","device","os","declaredUtcDay","observedAtMin","observedAtMax","coreSha256","sourceSetSha256","coreCount","eligibleDepth10Count"))assertEquals(receipt.path(k),summary.path(k));
        assertEquals(n,summary.path("coreCount").asInt());assertEquals(e,summary.path("eligibleDepth10Count").asInt());
        assertEquals(f,summary.path("freshEligibleCount").asInt());assertEquals(choose(n),summary.path("selectedPairCount").asInt());
        assertEquals(choose(e),summary.path("eligiblePairCount").asInt());assertEquals(choose(f),summary.path("freshComparablePairCount").asInt());
        var statuses=summary.path("memberStatuses");assertEquals(n,statuses.size());
        var cutoff=Instant.parse(plan.path("createdAt").asText()).minusSeconds(Math.min(30,plan.path("maxAgeDays").asInt())*86400L);
        int actualE=0,actualF=0,freshMembers=0;
        for(int i=0;i<n;i++){
            var st=statuses.get(i);var original=receipt.path("members").get(i);
            fields(st,"ordinal","observedAt","eligibleDepth10","freshAtPlan");
            assertEquals(i+1,st.path("ordinal").asInt());assertEquals(original.path("observedAt"),st.path("observedAt"));
            assertEquals(original.path("eligibleDepth10"),st.path("eligibleDepth10"));
            boolean fresh=!Instant.parse(original.path("observedAt").asText()).isBefore(cutoff),eligible=original.path("eligibleDepth10").asBoolean();
            assertEquals(fresh,st.path("freshAtPlan").asBoolean());if(fresh)freshMembers++;if(eligible)actualE++;if(fresh&&eligible)actualF++;
            assertFalse(source.toString().contains(original.path("querySha256").asText()));
            assertFalse(source.toString().contains(original.path("importId").asText()));
        }
        assertEquals(e,actualE);assertEquals(f,actualF);
        assertEquals(freshMembers==n?"FRESH":"STALE",source.path("freshness").asText());
        return source;
    }
    private JsonNode assertRule(JsonNode ruleList,String reason,int count){
        var r=rule(ruleList,"N-03");assertEquals("COMPLETED",r.path("status").asText());assertEquals(count>0?"PARTIAL":"NO_DATA",r.path("verdict").asText());
        assertTrue(r.path("complete").isBoolean());assertFalse(r.path("complete").asBoolean());
        assertTrue(r.path("authorizesMetricPass").isBoolean());assertFalse(r.path("authorizesMetricPass").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));
        var missing=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->missing.add("OWNER_SELECTED_SERP_CORPUS");
            case SHORT->missing.add("FRESH_ELIGIBLE_SERP_CORPUS_PAIR");
            case BELOW->missing.add("RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS");
            case POS->{}
            default->fail("Unexpected N-03 reason");
        }
        assertEquals(new ArrayList<>(missing),strings(r.path("missingSources")));
        assertEquals(count,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());
        assertEquals(count,r.path("evidenceIds").size());assertEquals(count,new HashSet<>(strings(r.path("evidenceIds"))).size());
        for(String group:List.of("witnessGroups","jointWitnessGroups","browserWitnessGroups","canonryIssueWitnessGroups","serpWitnessGroups"))assertFalse(r.has(group));
        return r;
    }
    private static Map<String,List<Integer>> ordinalGroups(JsonNode member){
        var groups=new LinkedHashMap<String,List<Integer>>();
        for(var row:member.path("rows")){
            assertEquals("USABLE",row.path("url").path("state").asText());
            groups.computeIfAbsent(row.path("url").path("urlSha256").asText(),k->new ArrayList<>()).add(row.path("itemOrdinal").asInt());
        }
        return groups;
    }
    private void assertPairs(JsonNode evidence,JsonNode rule,JsonNode source,JsonNode corpus){assertPairs(evidence,rule,source,corpus,false);}
    private void assertPairs(JsonNode evidence,JsonNode rule,JsonNode source,JsonNode corpus,boolean sharedHost){
        var expected=new ArrayList<Integer>();var expectedPayloads=new ArrayList<JsonNode>();var summary=source.path("receiptSummary");var statuses=summary.path("memberStatuses");
        var members=corpus.path("receipt").path("members");int n=members.size();
        for(int i=1;i<=n;i++)for(int j=i+1;j<=n;j++){
            if(!statuses.get(i-1).path("eligibleDepth10").asBoolean()||!statuses.get(i-1).path("freshAtPlan").asBoolean()||
                    !statuses.get(j-1).path("eligibleDepth10").asBoolean()||!statuses.get(j-1).path("freshAtPlan").asBoolean())continue;
            var left=ordinalGroups(members.get(i-1));var right=ordinalGroups(members.get(j-1));
            var common=left.keySet().stream().filter(right::containsKey).sorted(Comparator.comparingInt(k->left.get(k).getFirst())).toList();
            if(common.size()<3)continue;
            int k=pairOrdinal(n,i,j);expected.add(k);
            var pair=json.createObjectNode().put("pairOrdinal",k).put("leftMemberOrdinal",i).put("rightMemberOrdinal",j)
                .put("leftObservedAt",statuses.get(i-1).path("observedAt").asText()).put("rightObservedAt",statuses.get(j-1).path("observedAt").asText())
                .put("commonDistinctUrlCount",common.size());
            var groups=pair.putArray("commonUrlGroups");for(String hash:common){var g=groups.addObject();
                g.set("leftItemOrdinals",json.valueToTree(left.get(hash)));g.set("rightItemOrdinals",json.valueToTree(right.get(hash)));}
            expectedPayloads.add(pair);
        }
        var actual=new ArrayList<JsonNode>();evidence.path("items").forEach(r->{if(SOURCE.equals(r.path("source").asText())&&(!sharedHost||KIND.equals(r.path("kind").asText())))actual.add(r);});
        assertEquals(expected.size(),actual.size());assertEquals(expected.size(),rule.path("matchedEvidenceCount").asInt());
        assertEquals(expected,actual.stream().map(r->r.path("ordinal").asInt()).toList());
        assertEquals(strings(rule.path("evidenceIds")),actual.stream().map(r->r.path("evidenceId").asText()).toList());
        for(int i=0;i<actual.size();i++){
            var witness=actual.get(i);
            fields(witness,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","serpCorpusPair");
            assertEquals(KIND,witness.path("kind").asText());assertEquals(source.path("importId"),witness.path("importId"));
            assertEquals(source.path("normalizedSha256"),witness.path("normalizedSha256"));assertEquals("OWNER_UPLOADED_UNVERIFIED",witness.path("sourceTrust").asText());
            assertEquals(expectedPayloads.get(i),witness.path("serpCorpusPair"));
            // The public pair only returns ordinal groups, not underlying URL hashes.
            for(var member:members)for(var original:member.path("rows"))if(original.path("url").path("urlSha256").isTextual())
                assertFalse(witness.path("serpCorpusPair").toString().contains(original.path("url").path("urlSha256").asText()));
        }
    }
    private JsonNode gscImport(MockMvc mvc,UUID project,UUID config)throws Exception{
        LocalDate end=databaseObservation().atZone(ZoneId.of("America/Los_Angeles")).toLocalDate().minusDays(2);
        byte[] raw="Query,Clicks,Impressions,CTR,Position\nsynthetic-v072-gsc-query,1,20,5%,40\n".getBytes(StandardCharsets.US_ASCII);
        var body=json.createObjectNode().put("configVersionId",config.toString()).put("property","https://example.com/").put("searchType","WEB").put("scope","OVERALL")
            .put("startDate",end.minusDays(89).toString()).put("endDate",end.toString()).putNull("country").putNull("device")
            .put("ownerDeclaredFinal",true).put("confirmOnlyDeclaredFilters",true).put("locale","EN").put("delimiter","COMMA").put("decimalSeparator","DOT").put("ctrFormat","PERCENT_SUFFIX")
            .put("fileBase64",Base64.getEncoder().encodeToString(raw));
        body.putObject("columnMap").put("query",0).put("clicks",1).put("impressions",2).put("ctr",3).put("position",4);
        var pr=success(writeStored(mvc,path(project,"gsc-query-import-previews"),ws,OWNER,body,null,true),201);
        var confirm=json.createObjectNode().put("previewId",pr.path("previewId").asText()).put("previewHash",pr.path("previewHash").asText()).put("confirmOwnerUpload",true);
        return success(writeStored(mvc,path(project,"gsc-query-imports"),ws,OWNER,confirm,key(),true),201);
    }
    private void assertPhysical(UUID project,JsonNode run,JsonNode rule,int expected){assertPhysicalKind(project,run,rule,expected,KIND,"N-03");}
    private void assertPhysicalKind(UUID project,JsonNode run,JsonNode rule,int expected,String kind,String ruleId){
        UUID runId=uuid(run,"runId");
        assertEquals(expected,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND source=? AND kind=?",Integer.class,ws,project,runId,SOURCE,kind)).intValue());
        var rows=scoped(ws,()->db.queryForList("SELECT id::text FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND source=? AND kind=? ORDER BY ordinal",String.class,ws,project,runId,SOURCE,kind));
        assertEquals(strings(rule.path("evidenceIds")),rows);
        assertEquals(1,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE workspace_id=? AND project_id=? AND run_id=? AND rule_id=? AND witness_groups IS NULL AND joint_witness_groups IS NULL AND browser_witness_groups IS NULL AND canonry_issue_witness_groups IS NULL AND serp_witness_groups IS NULL",Integer.class,ws,project,runId,ruleId)).intValue());
    }

    @Test void denseTenDistinctNativeMembersFortyFivePairsAndSixSecuredHttpOperationsUnderBudget()throws Exception{
        assertEquals("adops_runtime",db.queryForObject("SELECT current_user::text",String.class));
        assertEquals("3s",db.queryForObject("SHOW lock_timeout",String.class));
        assertEquals("15s",db.queryForObject("SHOW idle_in_transaction_session_timeout",String.class));
        assertEquals("0",db.queryForObject("SHOW statement_timeout",String.class));
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> dense=new ArrayList<>();
            for(int i=0;i<10;i++)dense.add(original(mvc,p,cfg,"overlap10","dense-"+i,i<8?8:9,obs));
            long bytes=sourceBytes(p);
            assertTrue(bytes>=SerpCorpusReceipt.MAX_SOURCE_BYTES*95L/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES,
                "Actual selected dense original JSONB bytes must be within 95-100% of cap: "+bytes);
            JsonNode saved=corpus(mvc,p,cfg,dense);
            assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            long start=System.nanoTime();JsonNode plan=plan(mvc,p,request(cfg,List.of("N-03"),choice(saved)));long createMs=elapsed(start);
            start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(p,plan));long getPlanMs=elapsed(start);
            start=System.nanoTime();JsonNode run=run(mvc,p,plan,key());long launchMs=elapsed(start);
            // No surrounding transaction: the MVC launch call has returned its serialized response after real COMMIT.
            String detail=runPath(p,run);
            start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
            start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
            start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
            assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(REV,run.path("evaluatorRevision").asText());
            assertEquals(1,run.path("verdictCounts").path("PARTIAL").asInt());assertEquals(0,run.path("verdictCounts").path("PASS").asInt());
            assertTrue(run.path("quality").isNull());assertEquals(1,rules.path("total").asInt());assertEquals(45,evidence.path("total").asInt());
            JsonNode src=assertSnapshot(plan,saved,10,10,10);JsonNode result=assertRule(rules,POS,45);
            assertPairs(evidence,result,src,saved);
            assertEquals(java.util.stream.IntStream.rangeClosed(1,45).boxed().toList(),evidence.path("items").findValues("ordinal").stream().map(JsonNode::asInt).toList());
            for(var item:evidence.path("items"))assertEquals(10,item.path("serpCorpusPair").path("commonDistinctUrlCount").asInt());
            assertPhysical(p,run,result,45);
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));
            System.out.printf(Locale.ROOT,"SERP corpus overlap dense native fixture selected=10 actualJsonbBytes=%d positivePairs=45 createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
                bytes,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
            assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
                "Every actual dense overlap operation including deferred commit must pass existing 15s budget");
        }
    }

    @Test void realThresholdsMixedAdmissionFrozenReplayScopesAndCorruptNoDataProof()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();
            var full=original(mvc,p,cfg,"overlap10","full",0,obs);
            var three=original(mvc,p,cfg,"overlap3","three",0,obs);
            var two=original(mvc,p,cfg,"overlap2","two",0,obs);
            var ineligible=original(mvc,p,cfg,"missing","missing",0,obs);
            var oldA=original(mvc,p,cfg,"overlap10","old-a",0,obs.minus(Duration.ofDays(31)));
            var oldB=original(mvc,p,cfg,"overlap10","old-b",0,obs.minus(Duration.ofDays(31)));
            var positive=corpus(mvc,p,cfg,List.of(full,three,ineligible));
            var below=corpus(mvc,p,cfg,List.of(full,two));
            var shortDepth=corpus(mvc,p,cfg,List.of(full,ineligible));
            var old=corpus(mvc,p,cfg,List.of(oldA,oldB));
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            var goodReq=request(cfg,List.of("N-03"),choice(positive));
            error(writeStored(mvc,plans,ws,OWNER,goodReq,null,false),403,null);
            error(writeStored(mvc,plans,ws,VIEWER,goodReq,null,true),403,"WORKSPACE_ACCESS_DENIED");
            error(writeStored(mvc,plans,ws2,OWNER,goodReq,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03"),new Choice(SOURCE,UUID.randomUUID())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03")),null,true),400,null);
            UUID p2=UUID.randomUUID(),cfg2=UUID.randomUUID();createProject(p2,cfg2);
            error(writeStored(mvc,path(p2,"stored-import-plans"),ws,OWNER,request(cfg2,List.of("N-03"),choice(positive)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            var pl=plan(mvc,p,goodReq);String idem=key();var rr=run(mvc,p,pl,idem);
            JsonNode src=assertSnapshot(pl,positive,3,2,2);
            String detail=runPath(p,rr);var r=assertRule(storedRead(mvc,detail+"/rules"),POS,1);
            var ev=storedRead(mvc,detail+"/evidence");assertPairs(ev,r,src,positive);assertPhysical(p,rr,r,1);
            assertEquals(3,ev.path("items").get(0).path("serpCorpusPair").path("commonDistinctUrlCount").asInt());
            var groups=ev.path("items").get(0).path("serpCorpusPair").path("commonUrlGroups");
            assertTrue(java.util.stream.StreamSupport.stream(groups.spliterator(),false).anyMatch(g->g.path("leftItemOrdinals").size()>1||g.path("rightItemOrdinals").size()>1));
            assertEquals(rr,run(mvc,p,pl,idem));
            error(getStored(mvc,planPath(p,pl),ws2,OWNER),404,"STORED_PLAN_NOT_FOUND");
            error(getStored(mvc,detail,ws2,OWNER),404,"STORED_RUN_NOT_FOUND");
            error(writeStored(mvc,runs,ws,VIEWER,launch(pl),idem,true),403,"WORKSPACE_ACCESS_DENIED");
            var cases=List.of(below,shortDepth,old);var reason=List.of(BELOW,SHORT,SHORT);int[] eligible={2,1,2},fresh={2,1,0};
            JsonNode badPlan=null,badRun=null;String badKey=null;
            for(int i=0;i<cases.size();i++){
                var test=cases.get(i);var plan=plan(mvc,p,request(cfg,List.of("N-03"),choice(test)));
                String k=key();var run=run(mvc,p,plan,k);String url=runPath(p,run);
                var snapshot=assertSnapshot(plan,test,2,eligible[i],fresh[i]);
                var rule=assertRule(storedRead(mvc,url+"/rules"),reason.get(i),0);var rows=storedRead(mvc,url+"/evidence");
                assertEquals(0,rows.path("total").asInt());assertPairs(rows,rule,snapshot,test);assertPhysical(p,run,rule,0);
                if(i==0){badPlan=plan;badRun=run;badKey=k;}
            }
            // V29 N01-only source is still mandatory as the residual of N03+N01.
            JsonNode gsc=gscImport(mvc,p,cfg);Choice g=new Choice("GSC_QUERY_CSV",uuid(gsc,"importId"));
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-01"),choice(positive)),null,true),400,"INVALID_REQUEST");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03","N-01"),choice(positive)),null,true),400,"INVALID_STORED_PLAN");
            var prior=plan(mvc,p,request(cfg,List.of("N-01"),g));assertEquals("stored-import-evaluator-v29",prior.path("evaluatorRevision").asText());
            var priorRun=run(mvc,p,prior,key());var priorRule=rule(storedRead(mvc,runPath(p,priorRun)+"/rules"),"N-01");
            var priorEvidence=storedRead(mvc,runPath(p,priorRun)+"/evidence");
            assertEquals("PARTIAL",priorRule.path("verdict").asText());assertEquals(1,priorRule.path("matchedEvidenceCount").asInt());
            var mixed=plan(mvc,p,request(cfg,List.of("N-03","N-01"),choice(positive),g));
            var mixedSrc=assertSnapshot(mixed,positive,3,2,2);var mixedRun=run(mvc,p,mixed,key());
            var mixedRules=storedRead(mvc,runPath(p,mixedRun)+"/rules");var mixedEv=storedRead(mvc,runPath(p,mixedRun)+"/evidence");
            var mixedRule=assertRule(mixedRules,POS,1);assertPairs(mixedEv,mixedRule,mixedSrc,positive);
            var n01=rule(mixedRules,"N-01");
            for(String name:List.of("status","verdict","complete","reasonCodes","missingSources","matchedEvidenceCount","omittedEvidenceCount","authorizesMetricPass"))
                assertEquals(priorRule.path(name),n01.path(name));
            assertEquals(2,mixedEv.path("total").asInt());
            var queryRow=java.util.stream.StreamSupport.stream(mixedEv.path("items").spliterator(),false).filter(x->"GSC_QUERY_CSV".equals(x.path("source").asText())).findFirst().orElseThrow();
            var queryBase=(ObjectNode)priorEvidence.path("items").get(0).deepCopy();var queryMixed=(ObjectNode)queryRow.deepCopy();
            queryBase.remove("evidenceId");queryMixed.remove("evidenceId");assertEquals(queryBase,queryMixed);
            assertEquals(List.of(queryRow.path("evidenceId").asText()),strings(n01.path("evidenceIds")));assertFalse(queryRow.has("serpCorpusPair"));
            var absent=plan(mvc,p,request(cfg,List.of("N-03","N-01"),g));assertEquals(REV,absent.path("evaluatorRevision").asText());
            assertEquals(1,absent.path("sources").size());var absentRun=run(mvc,p,absent,key());
            assertRule(storedRead(mvc,runPath(p,absentRun)+"/rules"),ABSENT,0);
            assertEquals(1,storedRead(mvc,runPath(p,absentRun)+"/evidence").path("total").asInt());
            // Same physical original may be selected under distinct old single-report source and new corpus source; old rule cannot see pair rows.
            var oldSerp=plan(mvc,p,request(cfg,List.of("N-03","N-44"),choice(positive),new Choice("SERP_ADVANCED_OWNER",full.importId())));
            var oldSerpRun=run(mvc,p,oldSerp,key());var oldSerpRules=storedRead(mvc,runPath(p,oldSerpRun)+"/rules");
            var oldSerpEvidence=storedRead(mvc,runPath(p,oldSerpRun)+"/evidence");
            var oldSerpN03=assertRule(oldSerpRules,POS,1);
            assertPairs(oldSerpEvidence,oldSerpN03,oneSource(oldSerp,SOURCE),positive);
            assertTrue(Collections.disjoint(strings(oldSerpN03.path("evidenceIds")),strings(rule(oldSerpRules,"N-44").path("evidenceIds"))));
            // No-data source must retain full integrity proofs on all evidence-bearing operations, not only positive runs.
            var pendingBad=plan(mvc,p,request(cfg,List.of("N-03"),choice(below)));
            String originalJson=scoped(ws,()->db.queryForObject("SELECT pr.receipt::text FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.workspace_id=? AND i.project_id=? AND i.id=?",String.class,ws,p,two.importId()));
            ObjectNode altered=(ObjectNode)json.readTree(originalJson);altered.put("querySha256","0".repeat(64));
            int runCount=count(ws,"s6_stored_run");
            replaceDisposableOriginal(p,two.importId(),altered.toString());
            try{
                for(String path:List.of(planPath(p,badPlan),runPath(p,badRun),runPath(p,badRun)+"/rules",runPath(p,badRun)+"/evidence"))
                    error(getStored(mvc,path,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(badPlan),badKey,true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pendingBad),key(),true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03"),choice(below)),null,true),500,"INVALID_STORED_SOURCE");
                assertEquals(runCount,count(ws,"s6_stored_run"));
            }finally{replaceDisposableOriginal(p,two.importId(),originalJson);}
            assertEquals(two.normalizedSha256(),originalRepo.getImport(ws,p,OWNER,two.importId()).receipt().normalizedSha256());
            assertEquals(badRun,run(mvc,p,badPlan,badKey));assertRule(storedRead(mvc,runPath(p,badRun)+"/rules"),BELOW,0);
            // Concurrent retry uses the exact same immutable plan and key; no new run is accepted.
            var concurrentPlan=plan(mvc,p,goodReq);String concurrentKey=key();
            int before=count(ws,"s6_stored_run");JsonNode winner=null;
            try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
                var one=pool.submit(()->writeStored(mvc,runs,ws,OWNER,launch(concurrentPlan),concurrentKey,true));
                var another=pool.submit(()->writeStored(mvc,runs,ws,OWNER,launch(concurrentPlan),concurrentKey,true));
                for(var future:List.of(one,another)){
                    var response=future.get(30,TimeUnit.SECONDS);
                    if(response.getResponse().getStatus()==201){JsonNode accepted=success(response,201);if(winner==null)winner=accepted;else assertEquals(winner,accepted);}
                    else error(response,503,"STORED_IMPORT_SERVICE_UNAVAILABLE");
                }
            }
            assertNotNull(winner);assertEquals(winner,run(mvc,p,concurrentPlan,concurrentKey));assertEquals(before+1,count(ws,"s6_stored_run"));
            var pending=plan(mvc,p,goodReq);rotate(p);
            assertEquals(rr,run(mvc,p,pl,idem));
            error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"STORED_PLAN_STALE");
            assertEquals(pl,storedRead(mvc,planPath(p,pl)));assertEquals(ev,storedRead(mvc,detail+"/evidence"));
            assertEquals(mixedRules,storedRead(mvc,runPath(p,mixedRun)+"/rules"));assertEquals(mixedEv,storedRead(mvc,runPath(p,mixedRun)+"/evidence"));
            changeDisposableMembership(OWNER,false);
            assertEquals(rr,success(getStored(mvc,detail,ws,OWNER),200));
            error(writeStored(mvc,runs,ws,OWNER,launch(pl),idem,true),403,"WORKSPACE_ACCESS_DENIED");
            changeDisposableMembership(VIEWER,true);
            error(getStored(mvc,detail,ws,VIEWER),403,"WORKSPACE_ACCESS_DENIED");
        }
    }

    private static final String HOST_KIND="SERP_CORPUS_HOST",HOST_REV="stored-import-evaluator-v31",
        HOST_POS="RETAINED_SERP_CORPUS_HOST_QUERY_INVENTORY",HOST_SHORT="FRESH_ELIGIBLE_SERP_CORPUS_MEMBER_REQUIRED";
    private static final List<String> HOST_MISSING=List.of("APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION",
        "APPROVED_QUERY_INVENTORY","COMPETITORS_DOMAIN_LABS_OBSERVATIONS","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
        "MANUAL_GEOGRAPHY_OFFER_AUDIENCE_REVIEW","MANUAL_INCOMPLETE_DEPTH_REVIEW","MANUAL_RELEVANT_COMPETITOR_SELECTION",
        "REPRESENTATIVE_SERP_COVERAGE","VERIFIED_QUERY_CLUSTER_MEMBERSHIP");

    private JsonNode assertHostRule(JsonNode ruleList,String reason,int count){
        var r=rule(ruleList,"N-14");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(count>0?"PARTIAL":"NO_DATA",r.path("verdict").asText());
        assertTrue(r.path("complete").isBoolean());assertFalse(r.path("complete").asBoolean());
        assertTrue(r.path("authorizesMetricPass").isBoolean());assertFalse(r.path("authorizesMetricPass").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));
        var missing=new TreeSet<>(HOST_MISSING);
        switch(reason){
            case ABSENT->missing.add("OWNER_SELECTED_SERP_CORPUS");
            case HOST_SHORT->missing.add("FRESH_ELIGIBLE_SERP_CORPUS_MEMBER");
            case HOST_POS->{}
            default->fail("Unexpected N-14 reason");
        }
        assertEquals(new ArrayList<>(missing),strings(r.path("missingSources")));
        assertEquals(count,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());
        assertEquals(count,r.path("evidenceIds").size());assertEquals(count,new HashSet<>(strings(r.path("evidenceIds"))).size());
        for(String group:List.of("witnessGroups","jointWitnessGroups","browserWitnessGroups","canonryIssueWitnessGroups","serpWitnessGroups"))assertFalse(r.has(group));
        return r;
    }
    private void assertHosts(JsonNode evidence,JsonNode rule,JsonNode source,JsonNode corpus){
        var roster=new TreeMap<String,TreeMap<Integer,List<Integer>>>();
        var statuses=source.path("receiptSummary").path("memberStatuses");var members=corpus.path("receipt").path("members");
        for(int i=0;i<members.size();i++){
            int member=i+1;var status=statuses.get(i);if(!status.path("eligibleDepth10").asBoolean())continue;
            var rows=members.get(i).path("rows");assertEquals(10,rows.size());
            for(var row:rows){
                assertEquals("USABLE",row.path("url").path("state").asText());
                String host=row.path("url").path("hostSha256").asText();assertTrue(host.matches("[a-f0-9]{64}"));
                // Full eligible roster, including stale-only hosts, establishes ordinal before freshness filtering.
                roster.computeIfAbsent(host,k->new TreeMap<>());
                if(status.path("freshAtPlan").asBoolean())roster.get(host).computeIfAbsent(member,k->new ArrayList<>()).add(row.path("itemOrdinal").asInt());
            }
        }
        var expected=new ArrayList<JsonNode>();int ord=0;
        for(var group:roster.values()){
            ord++;if(group.isEmpty())continue;
            var e=json.createObjectNode().put("hostOrdinal",ord).put("matchedQueryCount",group.size());
            var matches=e.putArray("memberMatches");
            for(var match:group.entrySet()){
                var m=matches.addObject().put("memberOrdinal",match.getKey()).put("observedAt",statuses.get(match.getKey()-1).path("observedAt").asText());
                m.set("itemOrdinals",json.valueToTree(match.getValue()));
            }
            expected.add(e);
        }
        var actual=new ArrayList<JsonNode>();evidence.path("items").forEach(r->{if(HOST_KIND.equals(r.path("kind").asText()))actual.add(r);});
        assertEquals(expected.size(),actual.size());assertEquals(expected.size(),rule.path("matchedEvidenceCount").asInt());
        assertEquals(strings(rule.path("evidenceIds")),actual.stream().map(r->r.path("evidenceId").asText()).toList());
        var partition=new TreeMap<Integer,Set<Integer>>();
        for(int i=0;i<actual.size();i++){
            var row=actual.get(i);fields(row,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","serpCorpusHost");
            assertEquals(SOURCE,row.path("source").asText());assertEquals(source.path("importId"),row.path("importId"));
            assertEquals(source.path("normalizedSha256"),row.path("normalizedSha256"));assertEquals("OWNER_UPLOADED_UNVERIFIED",row.path("sourceTrust").asText());
            assertEquals(expected.get(i).path("hostOrdinal"),row.path("ordinal"));assertEquals(expected.get(i),row.path("serpCorpusHost"));
            for(var m:row.path("serpCorpusHost").path("memberMatches"))for(var item:m.path("itemOrdinals"))
                assertTrue(partition.computeIfAbsent(m.path("memberOrdinal").asInt(),k->new TreeSet<>()).add(item.asInt()),"One original item must belong to exactly one positive host");
            for(String host:roster.keySet())assertFalse(row.path("serpCorpusHost").toString().contains(host));
        }
        for(int i=0;i<members.size();i++){
            var st=statuses.get(i);
            if(st.path("eligibleDepth10").asBoolean()&&st.path("freshAtPlan").asBoolean()){
                var expectedItems=new TreeSet<Integer>();members.get(i).path("rows").forEach(x->expectedItems.add(x.path("itemOrdinal").asInt()));
                assertEquals(10,expectedItems.size());assertEquals(expectedItems,partition.get(i+1));
            }else assertFalse(partition.containsKey(i+1));
        }
    }

    private void denseHostScenario(boolean joint)throws Exception{
        assertEquals("adops_runtime",db.queryForObject("SELECT current_user::text",String.class));
        assertEquals("3s",db.queryForObject("SHOW lock_timeout",String.class));
        assertEquals("15s",db.queryForObject("SHOW idle_in_transaction_session_timeout",String.class));
        assertEquals("0",db.queryForObject("SHOW statement_timeout",String.class));
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> dense=new ArrayList<>();
            for(int i=0;i<10;i++)dense.add(hostOriginal(mvc,p,cfg,joint?"joint":"standalone","dense-"+i,i<8?8:9,obs));
            long bytes=sourceBytes(p);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES,
                "Actual selected dense original JSONB bytes must be within 95-100% of cap: "+bytes);
            JsonNode saved=corpus(mvc,p,cfg,dense);
            assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            long start=System.nanoTime();JsonNode plan=plan(mvc,p,request(cfg,joint?List.of("N-03","N-14"):List.of("N-14"),choice(saved)));long createMs=elapsed(start);
            start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(p,plan));long getPlanMs=elapsed(start);
            start=System.nanoTime();JsonNode run=run(mvc,p,plan,key());long launchMs=elapsed(start);
            // No enclosing transaction: actual secured controller response serialized after production transaction COMMIT.
            String detail=runPath(p,run);
            start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
            start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
            start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
            int hosts=joint?71:100,pairs=joint?45:0;
            assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(HOST_REV,run.path("evaluatorRevision").asText());
            assertEquals(joint?2:1,run.path("verdictCounts").path("PARTIAL").asInt());
            assertEquals(0,run.path("verdictCounts").path("PASS").asInt());assertTrue(run.path("quality").isNull());
            assertEquals(joint?2:1,rules.path("total").asInt());assertEquals(hosts+pairs,evidence.path("total").asInt());
            assertEquals(1,plan.path("sources").size());
            JsonNode src=assertCorpusSnapshot(plan,saved,10,10,10,HOST_REV,"N-14"),hostRule=assertHostRule(rules,HOST_POS,hosts);
            assertHosts(evidence,hostRule,src,saved);assertPhysicalKind(p,run,hostRule,hosts,HOST_KIND,"N-14");
            assertEquals(java.util.stream.IntStream.rangeClosed(1,hosts).boxed().toList(),
                java.util.stream.StreamSupport.stream(evidence.path("items").spliterator(),false).filter(r->HOST_KIND.equals(r.path("kind").asText())).map(r->r.path("ordinal").asInt()).toList());
            int commonHosts=0,singletons=0;
            for(var item:evidence.path("items")){
                if(HOST_KIND.equals(item.path("kind").asText())){
                    var h=item.path("serpCorpusHost");int m=h.path("matchedQueryCount").asInt();
                    if(m==1){singletons++;assertEquals(1,h.path("memberMatches").get(0).path("itemOrdinals").size());}
                    else {commonHosts++;assertTrue(joint);assertEquals(10,m);for(var witness:h.path("memberMatches"))assertEquals(3,witness.path("itemOrdinals").size());}
                }else{assertTrue(joint);assertEquals(KIND,item.path("kind").asText());assertEquals(3,item.path("serpCorpusPair").path("commonDistinctUrlCount").asInt());}
            }
            assertEquals(joint?1:0,commonHosts);assertEquals(joint?70:100,singletons);
            if(joint){
                JsonNode pairRule=assertRule(rules,POS,45);assertPairs(evidence,pairRule,src,saved,true);assertPhysical(p,run,pairRule,45);
                assertTrue(Collections.disjoint(strings(pairRule.path("evidenceIds")),strings(hostRule.path("evidenceIds"))));
            }else assertEquals(0,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE run_id=? AND kind='SERP_CORPUS_PAIR'",Integer.class,uuid(run,"runId"))));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));
            System.out.printf(Locale.ROOT,"SERP corpus host dense native fixture scenario=%s selected=10 actualJsonbBytes=%d positiveHosts=%d positivePairs=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
                joint?"joint":"standalone",bytes,hosts,pairs,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
            assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
                "Every actual dense host operation including deferred commit must pass existing 15s budget");
        }
    }

    @Test void denseHostOneHundredAndSixActualSecuredOperationsUnderBudget()throws Exception{denseHostScenario(false);}
    @Test void denseJointSeventyOneHostsFortyFivePairsAndSixActualSecuredOperationsUnderBudget()throws Exception{denseHostScenario(true);}

    @Test void hostExplicitSharedSelectionIndependentOutcomesAndNoDataProof()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();
            var a=hostOriginal(mvc,p,cfg,"repeat","repeat",0,obs);
            var b=hostOriginal(mvc,p,cfg,"standalone","singleton",0,obs);
            var missing=hostOriginal(mvc,p,cfg,"missing","missing",0,obs);
            var oldA=hostOriginal(mvc,p,cfg,"joint","stale-a",0,obs.minus(Duration.ofDays(31)));
            var oldB=hostOriginal(mvc,p,cfg,"joint","stale-b",0,obs.minus(Duration.ofDays(31)));
            var both=corpus(mvc,p,cfg,List.of(a,b));
            var one=corpus(mvc,p,cfg,List.of(a,missing));
            var stale=corpus(mvc,p,cfg,List.of(oldA,oldB));
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            var goodReq=request(cfg,List.of("N-03","N-14"),choice(both));
            error(writeStored(mvc,plans,ws,OWNER,goodReq,null,false),403,null);
            error(writeStored(mvc,plans,ws,VIEWER,goodReq,null,true),403,"WORKSPACE_ACCESS_DENIED");
            error(writeStored(mvc,plans,ws2,OWNER,goodReq,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-14"),new Choice(SOURCE,UUID.randomUUID())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-14")),null,true),400,null);
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03","N-14")),null,true),400,null);
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-14"),choice(both),choice(both)),null,true),400,null);
            var plan=plan(mvc,p,goodReq);String replayKey=key();var run=run(mvc,p,plan,replayKey);String detail=runPath(p,run);
            var source=assertCorpusSnapshot(plan,both,2,2,2,HOST_REV,"N-14");var rules=storedRead(mvc,detail+"/rules");var ev=storedRead(mvc,detail+"/evidence");
            var hr=assertHostRule(rules,HOST_POS,18);var pr=assertRule(rules,BELOW,0);
            assertHosts(ev,hr,source,both);assertPairs(ev,pr,source,both,true);
            assertEquals(18,ev.path("total").asInt());assertTrue(java.util.stream.StreamSupport.stream(ev.path("items").spliterator(),false)
                .anyMatch(x->x.path("serpCorpusHost").path("memberMatches").get(0).path("itemOrdinals").size()==3));
            assertEquals(run,run(mvc,p,plan,replayKey));
            var onePlan=plan(mvc,p,request(cfg,List.of("N-03","N-14"),choice(one)));var oneRun=run(mvc,p,onePlan,key());
            var oneSource=assertCorpusSnapshot(onePlan,one,2,1,1,HOST_REV,"N-14");var oneRules=storedRead(mvc,runPath(p,oneRun)+"/rules");var oneEv=storedRead(mvc,runPath(p,oneRun)+"/evidence");
            assertHosts(oneEv,assertHostRule(oneRules,HOST_POS,8),oneSource,one);assertPairs(oneEv,assertRule(oneRules,SHORT,0),oneSource,one,true);
            var oldPlan=plan(mvc,p,request(cfg,List.of("N-03","N-14"),choice(stale)));String oldKey=key();var oldRun=run(mvc,p,oldPlan,oldKey);
            var oldSource=assertCorpusSnapshot(oldPlan,stale,2,2,0,HOST_REV,"N-14");var oldRules=storedRead(mvc,runPath(p,oldRun)+"/rules");var oldEv=storedRead(mvc,runPath(p,oldRun)+"/evidence");
            assertHosts(oldEv,assertHostRule(oldRules,HOST_SHORT,0),oldSource,stale);assertPairs(oldEv,assertRule(oldRules,SHORT,0),oldSource,stale,true);
            assertEquals(0,oldEv.path("total").asInt());
            JsonNode gsc=gscImport(mvc,p,cfg);Choice g=new Choice("GSC_QUERY_CSV",uuid(gsc,"importId"));
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-14","N-01"),choice(both)),null,true),400,"INVALID_STORED_PLAN");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03","N-14","N-01"),choice(both)),null,true),400,"INVALID_STORED_PLAN");
            var absentPlan=plan(mvc,p,request(cfg,List.of("N-03","N-14","N-01"),g));var absentRun=run(mvc,p,absentPlan,key());
            var absentRules=storedRead(mvc,runPath(p,absentRun)+"/rules");
            assertHostRule(absentRules,ABSENT,0);assertRule(absentRules,ABSENT,0);assertEquals(1,storedRead(mvc,runPath(p,absentRun)+"/evidence").path("total").asInt());
            var mixedPlan=plan(mvc,p,request(cfg,List.of("N-03","N-14","N-01"),g,choice(both)));var mixedRun=run(mvc,p,mixedPlan,key());
            var mixedSource=assertCorpusSnapshot(mixedPlan,both,2,2,2,HOST_REV,"N-14");var mixedRules=storedRead(mvc,runPath(p,mixedRun)+"/rules");
            var mixedEv=storedRead(mvc,runPath(p,mixedRun)+"/evidence");assertHosts(mixedEv,assertHostRule(mixedRules,HOST_POS,18),mixedSource,both);
            assertPairs(mixedEv,assertRule(mixedRules,BELOW,0),mixedSource,both,true);assertEquals(19,mixedEv.path("total").asInt());
            assertTrue(Collections.disjoint(strings(rule(mixedRules,"N-01").path("evidenceIds")),strings(rule(mixedRules,"N-14").path("evidenceIds"))));
            // Even a frozen no-data plan/run requires independent original V045 proof, including stale rows.
            var pending=plan(mvc,p,request(cfg,List.of("N-14"),choice(stale)));
            String originalJson=scoped(ws,()->db.queryForObject("SELECT pr.receipt::text FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.workspace_id=? AND i.project_id=? AND i.id=?",String.class,ws,p,oldA.importId()));
            ObjectNode altered=(ObjectNode)json.readTree(originalJson);altered.put("querySha256","0".repeat(64));
            int runCount=count(ws,"s6_stored_run");
            replaceDisposableOriginal(p,oldA.importId(),altered.toString());
            try{
                for(String path:List.of(planPath(p,oldPlan),runPath(p,oldRun),runPath(p,oldRun)+"/rules",runPath(p,oldRun)+"/evidence"))
                    error(getStored(mvc,path,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(oldPlan),oldKey,true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-14"),choice(stale)),null,true),500,"INVALID_STORED_SOURCE");
                assertEquals(runCount,count(ws,"s6_stored_run"));
            }finally{replaceDisposableOriginal(p,oldA.importId(),originalJson);}
            assertEquals(oldRun,run(mvc,p,oldPlan,oldKey));
            assertEquals(run,run(mvc,p,plan,replayKey));rotate(p);
            assertEquals(run,run(mvc,p,plan,replayKey));assertEquals(ev,storedRead(mvc,detail+"/evidence"));
            error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"STORED_PLAN_STALE");
            changeDisposableMembership(OWNER,false);
            assertEquals(run,success(getStored(mvc,detail,ws,OWNER),200));
            error(writeStored(mvc,runs,ws,OWNER,launch(plan),replayKey,true),403,"WORKSPACE_ACCESS_DENIED");
        }
    }


    private static final String RANK_KIND="SERP_CORPUS_MEMBER_RANKS",RANK_REV="stored-import-evaluator-v32",RANK_POS="RETAINED_SERP_CORPUS_MEMBER_HOST_BEST_RANKS";
    private static final List<String> RANK_MISSING=List.of("APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION",
        "APPROVED_QUERY_INVENTORY","APPROVED_RELEVANT_COMPETITOR_SET","GEO_AI_OVERVIEW_CITATION_OBSERVATIONS","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
        "MANUAL_INCOMPLETE_DEPTH_REVIEW","OPENSEO_SAVED_KEYWORDS_SNAPSHOT","VERIFIED_COMPARABLE_QUERY_PERIODS","VERIFIED_VISIBILITY_DENOMINATORS");
    private JsonNode assertRankRule(JsonNode ruleList,String reason,int count){
        var r=rule(ruleList,"N-15");assertEquals("COMPLETED",r.path("status").asText());assertEquals(count>0?"PARTIAL":"NO_DATA",r.path("verdict").asText());
        assertTrue(r.path("complete").isBoolean());assertFalse(r.path("complete").asBoolean());
        assertTrue(r.path("authorizesMetricPass").isBoolean());assertFalse(r.path("authorizesMetricPass").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));var missing=new TreeSet<>(RANK_MISSING);
        switch(reason){case ABSENT->missing.add("OWNER_SELECTED_SERP_CORPUS");case HOST_SHORT->missing.add("FRESH_ELIGIBLE_SERP_CORPUS_MEMBER");
            case RANK_POS->{} default->fail("Unexpected N-15 reason");}
        assertEquals(new ArrayList<>(missing),strings(r.path("missingSources")));
        assertEquals(count,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());
        assertEquals(count,r.path("evidenceIds").size());assertEquals(count,new HashSet<>(strings(r.path("evidenceIds"))).size());
        for(String group:List.of("witnessGroups","jointWitnessGroups","browserWitnessGroups","canonryIssueWitnessGroups","serpWitnessGroups"))assertFalse(r.has(group));
        return r;
    }
    private void assertMemberRanks(JsonNode evidence,JsonNode rule,JsonNode source,JsonNode corpus){
        var statuses=source.path("receiptSummary").path("memberStatuses");var members=corpus.path("receipt").path("members");
        var roster=new TreeSet<String>();
        for(int i=0;i<members.size();i++)if(statuses.get(i).path("eligibleDepth10").asBoolean()){
            assertEquals(10,members.get(i).path("rows").size());
            for(var row:members.get(i).path("rows")){assertEquals("USABLE",row.path("url").path("state").asText());String hash=row.path("url").path("hostSha256").asText();assertTrue(hash.matches("[a-f0-9]{64}"));roster.add(hash);}
        }
        var hostIds=new HashMap<String,Integer>();int ord=0;for(String hash:roster)hostIds.put(hash,++ord);
        var expected=new ArrayList<JsonNode>();var memberItems=new TreeMap<Integer,Map<Integer,List<Integer>>>();
        for(int i=0;i<members.size();i++){
            int member=i+1;var status=statuses.get(i);if(!status.path("eligibleDepth10").asBoolean()||!status.path("freshAtPlan").asBoolean())continue;
            var e=json.createObjectNode().put("memberOrdinal",member).put("observedAt",status.path("observedAt").asText());
            var byHost=new TreeMap<Integer,List<JsonNode>>();var groups=e.putArray("hostMatches");var rankOrder=new ArrayList<Integer>();var itemOrder=new ArrayList<Integer>();
            for(var row:members.get(i).path("rows")){
                int rank=row.path("rankGroup").asInt(),item=row.path("itemOrdinal").asInt();rankOrder.add(rank);itemOrder.add(item);
                int host=hostIds.get(row.path("url").path("hostSha256").asText());byHost.computeIfAbsent(host,k->new ArrayList<>()).add(json.createObjectNode().put("rankGroup",rank).put("itemOrdinal",item));
                memberItems.computeIfAbsent(host,k->new TreeMap<>()).computeIfAbsent(member,k->new ArrayList<>()).add(item);
            }
            assertEquals(java.util.stream.IntStream.rangeClosed(1,10).boxed().toList(),rankOrder);
            assertEquals(10,new HashSet<>(itemOrder).size());assertEquals(itemOrder.stream().sorted().toList(),itemOrder);
            for(var group:byHost.entrySet()){
                var first=group.getValue().getFirst();var h=groups.addObject().put("hostOrdinal",group.getKey()).put("minRankGroup",first.path("rankGroup").asInt()).put("bestItemOrdinal",first.path("itemOrdinal").asInt());
                h.set("rows",json.valueToTree(group.getValue()));
            }
            expected.add(e);
        }
        var actual=new ArrayList<JsonNode>();evidence.path("items").forEach(r->{if(RANK_KIND.equals(r.path("kind").asText()))actual.add(r);});
        assertEquals(source.path("receiptSummary").path("freshEligibleCount").asInt(),expected.size());assertEquals(expected.size(),actual.size());
        assertEquals(expected.size(),rule.path("matchedEvidenceCount").asInt());assertEquals(strings(rule.path("evidenceIds")),actual.stream().map(r->r.path("evidenceId").asText()).toList());
        for(int i=0;i<actual.size();i++){
            var row=actual.get(i);fields(row,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","serpCorpusMemberRanks");
            assertEquals(SOURCE,row.path("source").asText());assertEquals(source.path("importId"),row.path("importId"));assertEquals(source.path("normalizedSha256"),row.path("normalizedSha256"));
            assertEquals("OWNER_UPLOADED_UNVERIFIED",row.path("sourceTrust").asText());assertEquals(expected.get(i).path("memberOrdinal"),row.path("ordinal"));
            assertEquals(expected.get(i),row.path("serpCorpusMemberRanks"));
            for(String host:roster)assertFalse(row.path("serpCorpusMemberRanks").toString().contains(host));
            for(var m:members)for(var original:m.path("rows"))if(original.path("url").path("urlSha256").isTextual())assertFalse(row.path("serpCorpusMemberRanks").toString().contains(original.path("url").path("urlSha256").asText()));
        }
        var positiveHosts=new TreeMap<Integer,Map<Integer,List<Integer>>>();
        for(var item:evidence.path("items"))if(HOST_KIND.equals(item.path("kind").asText())){
            var host=item.path("serpCorpusHost");var matches=new TreeMap<Integer,List<Integer>>();
            for(var m:host.path("memberMatches")){var rows=new ArrayList<Integer>();m.path("itemOrdinals").forEach(x->rows.add(x.asInt()));matches.put(m.path("memberOrdinal").asInt(),rows);}
            positiveHosts.put(host.path("hostOrdinal").asInt(),matches);
        }
        if(!positiveHosts.isEmpty())assertEquals(memberItems,positiveHosts,"N14 and N15 must retain precisely the same original host-member-item partition");
    }
    private void denseMemberRanksScenario(boolean joint)throws Exception{
        assertEquals("adops_runtime",db.queryForObject("SELECT current_user::text",String.class));
        assertEquals("3s",db.queryForObject("SHOW lock_timeout",String.class));
        assertEquals("15s",db.queryForObject("SHOW idle_in_transaction_session_timeout",String.class));
        assertEquals("0",db.queryForObject("SHOW statement_timeout",String.class));
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> dense=new ArrayList<>();
            for(int i=0;i<10;i++)dense.add(hostOriginal(mvc,p,cfg,joint?"joint":"standalone","dense-"+i,i<8?8:9,obs));
            long bytes=sourceBytes(p);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES,
                "Actual selected dense original JSONB bytes must be within 95-100% of cap: "+bytes);
            JsonNode saved=corpus(mvc,p,cfg,dense);
            assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            long start=System.nanoTime();JsonNode plan=plan(mvc,p,request(cfg,joint?List.of("N-03","N-14","N-15"):List.of("N-14","N-15"),choice(saved)));long createMs=elapsed(start);
            start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(p,plan));long getPlanMs=elapsed(start);
            start=System.nanoTime();JsonNode run=run(mvc,p,plan,key());long launchMs=elapsed(start);
            // No enclosing transaction: actual secured controller response serialized after production transaction COMMIT.
            String detail=runPath(p,run);
            start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
            start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
            start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
            int hosts=joint?71:100,pairs=joint?45:0,ranks=10;
            assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(RANK_REV,run.path("evaluatorRevision").asText());
            assertEquals(joint?3:2,run.path("verdictCounts").path("PARTIAL").asInt());
            assertEquals(0,run.path("verdictCounts").path("PASS").asInt());assertTrue(run.path("quality").isNull());
            assertEquals(joint?3:2,rules.path("total").asInt());assertEquals(hosts+pairs+ranks,evidence.path("total").asInt());
            assertEquals(1,plan.path("sources").size());
            JsonNode src=assertCorpusSnapshot(plan,saved,10,10,10,RANK_REV,"N-14"),hostRule=assertHostRule(rules,HOST_POS,hosts);
            assertHosts(evidence,hostRule,src,saved); JsonNode rankRule=assertRankRule(rules,RANK_POS,ranks); assertMemberRanks(evidence,rankRule,src,saved); assertPhysicalKind(p,run,rankRule,ranks,RANK_KIND,"N-15"); assertTrue(Collections.disjoint(strings(rankRule.path("evidenceIds")),strings(hostRule.path("evidenceIds"))));assertPhysicalKind(p,run,hostRule,hosts,HOST_KIND,"N-14");
            assertEquals(java.util.stream.IntStream.rangeClosed(1,hosts).boxed().toList(),
                java.util.stream.StreamSupport.stream(evidence.path("items").spliterator(),false).filter(r->HOST_KIND.equals(r.path("kind").asText())).map(r->r.path("ordinal").asInt()).toList());
            int commonHosts=0,singletons=0;
            for(var item:evidence.path("items")){
                if(HOST_KIND.equals(item.path("kind").asText())){
                    var h=item.path("serpCorpusHost");int m=h.path("matchedQueryCount").asInt();
                    if(m==1){singletons++;assertEquals(1,h.path("memberMatches").get(0).path("itemOrdinals").size());}
                    else {commonHosts++;assertTrue(joint);assertEquals(10,m);for(var witness:h.path("memberMatches"))assertEquals(3,witness.path("itemOrdinals").size());}
                }else if(RANK_KIND.equals(item.path("kind").asText())){var matches=item.path("serpCorpusMemberRanks").path("hostMatches");assertEquals(joint?8:10,matches.size());if(joint)assertEquals(1,java.util.stream.StreamSupport.stream(matches.spliterator(),false).filter(m->m.path("rows").size()==3&&m.path("minRankGroup").asInt()==1).count());}else{assertTrue(joint);assertEquals(KIND,item.path("kind").asText());assertEquals(3,item.path("serpCorpusPair").path("commonDistinctUrlCount").asInt());}
            }
            assertEquals(joint?1:0,commonHosts);assertEquals(joint?70:100,singletons);
            if(joint){
                JsonNode pairRule=assertRule(rules,POS,45);assertPairs(evidence,pairRule,src,saved,true);assertPhysical(p,run,pairRule,45);
                assertTrue(Collections.disjoint(strings(pairRule.path("evidenceIds")),strings(hostRule.path("evidenceIds"))));assertTrue(Collections.disjoint(strings(pairRule.path("evidenceIds")),strings(rankRule.path("evidenceIds"))));
            }else assertEquals(0,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE run_id=? AND kind='SERP_CORPUS_PAIR'",Integer.class,uuid(run,"runId"))));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));
            System.out.printf(Locale.ROOT,"SERP corpus member ranks dense native fixture scenario=%s selected=10 actualJsonbBytes=%d positiveHosts=%d positivePairs=%d positiveMembers=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
                joint?"joint":"standalone",bytes,hosts,pairs,ranks,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
            assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
                "Every actual dense member ranks operation including deferred commit must pass existing 15s budget");
        }
    }


    @Test void denseRanksWithOneHundredHostsAndSixActualSecuredOperationsUnderBudget()throws Exception{denseMemberRanksScenario(false);}
    @Test void denseRanksJointSeventyOneHostsFortyFivePairsAndSixActualSecuredOperationsUnderBudget()throws Exception{denseMemberRanksScenario(true);}

    @Test void rankOnlyMixedSharedAdmissionFrozenReplayAndNoDataProof()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();
            var a=hostOriginal(mvc,p,cfg,"repeat","rank-repeat",0,obs);
            var b=hostOriginal(mvc,p,cfg,"standalone","rank-singleton",0,obs);
            var missing=hostOriginal(mvc,p,cfg,"missing","rank-missing",0,obs);
            var oldA=hostOriginal(mvc,p,cfg,"joint","rank-stale-a",0,obs.minus(Duration.ofDays(31)));
            var oldB=hostOriginal(mvc,p,cfg,"joint","rank-stale-b",0,obs.minus(Duration.ofDays(31)));
            var both=corpus(mvc,p,cfg,List.of(a,b));var one=corpus(mvc,p,cfg,List.of(a,missing));var stale=corpus(mvc,p,cfg,List.of(oldA,oldB));
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");var req=request(cfg,List.of("N-15"),choice(both));
            error(writeStored(mvc,plans,ws,OWNER,req,null,false),403,null);
            error(writeStored(mvc,plans,ws,VIEWER,req,null,true),403,"WORKSPACE_ACCESS_DENIED");
            error(writeStored(mvc,plans,ws2,OWNER,req,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-15"),new Choice(SOURCE,UUID.randomUUID())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-15")),null,true),400,null);
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03","N-14","N-15")),null,true),400,null);
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-15"),choice(both),choice(both)),null,true),400,null);
            var rankPlan=plan(mvc,p,req);String replayKey=key();var rankRun=run(mvc,p,rankPlan,replayKey);String detail=runPath(p,rankRun);
            var src=assertCorpusSnapshot(rankPlan,both,2,2,2,RANK_REV,"N-15");var rankRules=storedRead(mvc,detail+"/rules");var rankEv=storedRead(mvc,detail+"/evidence");
            var rr=assertRankRule(rankRules,RANK_POS,2);assertMemberRanks(rankEv,rr,src,both);assertPhysicalKind(p,rankRun,rr,2,RANK_KIND,"N-15");
            assertEquals(2,rankEv.path("total").asInt());assertEquals(rankRun,run(mvc,p,rankPlan,replayKey));
            var joint=plan(mvc,p,request(cfg,List.of("N-03","N-14","N-15"),choice(one)));var jr=run(mvc,p,joint,key());var js=assertCorpusSnapshot(joint,one,2,1,1,RANK_REV,"N-15");
            var jrules=storedRead(mvc,runPath(p,jr)+"/rules");var je=storedRead(mvc,runPath(p,jr)+"/evidence");
            assertMemberRanks(je,assertRankRule(jrules,RANK_POS,1),js,one);assertHosts(je,assertHostRule(jrules,HOST_POS,8),js,one);assertPairs(je,assertRule(jrules,SHORT,0),js,one,true);assertEquals(9,je.path("total").asInt());
            var oldPlan=plan(mvc,p,request(cfg,List.of("N-15"),choice(stale)));String oldKey=key();var oldRun=run(mvc,p,oldPlan,oldKey);
            var oldSource=assertCorpusSnapshot(oldPlan,stale,2,2,0,RANK_REV,"N-15");var oldRules=storedRead(mvc,runPath(p,oldRun)+"/rules");var oldEv=storedRead(mvc,runPath(p,oldRun)+"/evidence");
            assertMemberRanks(oldEv,assertRankRule(oldRules,HOST_SHORT,0),oldSource,stale);assertEquals(0,oldEv.path("total").asInt());
            var gsc=gscImport(mvc,p,cfg);Choice g=new Choice("GSC_QUERY_CSV",uuid(gsc,"importId"));
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-15","N-01"),choice(both)),null,true),400,"INVALID_STORED_PLAN");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-03","N-14","N-15","N-01"),choice(both)),null,true),400,"INVALID_STORED_PLAN");
            var absentPlan=plan(mvc,p,request(cfg,List.of("N-03","N-14","N-15","N-01"),g));var absentRun=run(mvc,p,absentPlan,key());var ar=storedRead(mvc,runPath(p,absentRun)+"/rules");
            assertRankRule(ar,ABSENT,0);assertHostRule(ar,ABSENT,0);assertRule(ar,ABSENT,0);assertEquals(1,storedRead(mvc,runPath(p,absentRun)+"/evidence").path("total").asInt());
            var mixedPlan=plan(mvc,p,request(cfg,List.of("N-03","N-14","N-15","N-01"),g,choice(both)));var mixedRun=run(mvc,p,mixedPlan,key());
            var mixedSource=assertCorpusSnapshot(mixedPlan,both,2,2,2,RANK_REV,"N-15");var mixedRules=storedRead(mvc,runPath(p,mixedRun)+"/rules");var mixedEv=storedRead(mvc,runPath(p,mixedRun)+"/evidence");
            assertMemberRanks(mixedEv,assertRankRule(mixedRules,RANK_POS,2),mixedSource,both);assertHosts(mixedEv,assertHostRule(mixedRules,HOST_POS,18),mixedSource,both);assertPairs(mixedEv,assertRule(mixedRules,BELOW,0),mixedSource,both,true);
            assertEquals(21,mixedEv.path("total").asInt());assertTrue(Collections.disjoint(strings(rule(mixedRules,"N-01").path("evidenceIds")),strings(rule(mixedRules,"N-15").path("evidenceIds"))));
            var pending=plan(mvc,p,request(cfg,List.of("N-15"),choice(stale)));
            String originalJson=scoped(ws,()->db.queryForObject("SELECT pr.receipt::text FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.workspace_id=? AND i.project_id=? AND i.id=?",String.class,ws,p,oldA.importId()));
            ObjectNode altered=(ObjectNode)json.readTree(originalJson);altered.put("querySha256","0".repeat(64));int runCount=count(ws,"s6_stored_run");
            replaceDisposableOriginal(p,oldA.importId(),altered.toString());
            try{
                for(String path:List.of(planPath(p,oldPlan),runPath(p,oldRun),runPath(p,oldRun)+"/rules",runPath(p,oldRun)+"/evidence"))error(getStored(mvc,path,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(oldPlan),oldKey,true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-15"),choice(stale)),null,true),500,"INVALID_STORED_SOURCE");assertEquals(runCount,count(ws,"s6_stored_run"));
            }finally{replaceDisposableOriginal(p,oldA.importId(),originalJson);}
            assertEquals(oldRun,run(mvc,p,oldPlan,oldKey));assertEquals(rankRun,run(mvc,p,rankPlan,replayKey));rotate(p);
            assertEquals(rankRun,run(mvc,p,rankPlan,replayKey));assertEquals(rankEv,storedRead(mvc,detail+"/evidence"));
            error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"STORED_PLAN_STALE");
            changeDisposableMembership(OWNER,false);assertEquals(rankRun,success(getStored(mvc,detail,ws,OWNER),200));
            error(writeStored(mvc,runs,ws,OWNER,launch(rankPlan),replayKey,true),403,"WORKSPACE_ACCESS_DENIED");
        }
    }

    // Only the disposable PostgreSQL container; originals restored in finally and trigger always re-enabled before commit.
    private void replaceDisposableOriginal(UUID p,UUID id,String replacement)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);
            try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");
                try(PreparedStatement scope=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){
                    scope.setString(1,ws.toString());scope.execute();
                }
                st.execute("ALTER TABLE s3o_serp_advanced_preview DISABLE TRIGGER s3o_serp_advanced_preview_immutable");
                try(PreparedStatement change=conn.prepareStatement(
                    "UPDATE s3o_serp_advanced_preview pr SET receipt=?::jsonb FROM s3o_serp_advanced_import i WHERE (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) AND i.workspace_id=? AND i.project_id=? AND i.id=?")){
                    change.setString(1,replacement);change.setObject(2,ws);change.setObject(3,p);change.setObject(4,id);
                    assertEquals(1,change.executeUpdate());
                }
                st.execute("ALTER TABLE s3o_serp_advanced_preview ENABLE TRIGGER s3o_serp_advanced_preview_immutable");
                conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }
    private void changeDisposableMembership(String actor,boolean delete)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);
            try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");
                try(PreparedStatement scope=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){
                    scope.setString(1,ws.toString());scope.execute();
                }
                try(PreparedStatement change=conn.prepareStatement(delete?"DELETE FROM s1_member WHERE workspace_id=? AND principal=?":
                    "UPDATE s1_member SET role='VIEWER' WHERE workspace_id=? AND principal=?")){
                    change.setObject(1,ws);change.setString(2,actor);assertEquals(1,change.executeUpdate());
                }
                conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }

    private static final String FEATURE_SOURCE="SERP_ADVANCED_OWNER",FEATURE_KIND="SERP_FEATURE_BLOCK",FEATURE_REV="stored-import-evaluator-v33";
    private static final String FEATURE_POS="RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS",FEATURE_ABSENT="OWNER_SELECTED_SERP_REPORT_REQUIRED",
        FEATURE_STALE="FRESH_COMPATIBLE_SERP_REPORT_REQUIRED",FEATURE_CORRECTION="SERP_QUERY_CORRECTION_REPORTED",FEATURE_EMPTY="NO_RETAINED_SERP_FEATURE_BLOCK";
    private static final List<String> FEATURE_MISSING=List.of("APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","CONTENT_TYPE_CLASSIFICATION",
        "INDEPENDENT_NATIVE_SERP_VERIFICATION","LOCAL_PACK_OBSERVATIONS","MANUAL_AMBIGUOUS_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE",
        "TARGET_PAGE_CONTENT_EVIDENCE","VERIFIED_QUERY_INTENT_MATCH");
    private record FeatureOriginal(Selection selection,JsonNode raw,JsonNode receipt){}
    private FeatureOriginal featureOriginal(MockMvc mvc,UUID project,UUID config,String variant,String query,Instant observation)throws Exception{
        byte[] raw=SerpFeatureBlockNativeFixture.make(variant,query,observation);
        assertTrue(raw.length<=524288);
        try{
            var input=json.readTree(raw);
            var preview=success(mvc.perform(post(path(project,"serp-advanced-import-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(upload(raw,config))).andReturn(),201);
            String confirmed=json.createObjectNode().put("previewId",preview.path("previewId").asText()).put("previewHash",preview.path("previewHash").asText()).put("confirmImport",true).toString();
            var committed=success(mvc.perform(post(path(project,"serp-advanced-imports")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).header("Idempotency-Key",key()).contentType("application/json").content(confirmed)).andReturn(),201);
            Selection selected=new Selection(uuid(committed,"importId"),committed.path("receipt").path("normalizedSha256").asText());
            // Independently retain the exact offline mask input, not a reconstruction from summary counts.
            return new FeatureOriginal(selected,input,committed.path("receipt"));
        }finally{Arrays.fill(raw,(byte)0);}
    }
    private Choice featureChoice(FeatureOriginal feature){return new Choice(FEATURE_SOURCE,feature.selection().importId());}
    private JsonNode assertFeatureRule(JsonNode ruleList,String reason,int count){
        var r=rule(ruleList,"N-04");fields(r,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount","authorizesMetricPass");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(count>0?"PARTIAL":"NO_DATA",r.path("verdict").asText());
        assertTrue(r.path("complete").isBoolean());assertFalse(r.path("complete").asBoolean());
        assertTrue(r.path("authorizesMetricPass").isBoolean());assertFalse(r.path("authorizesMetricPass").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));
        var missing=new TreeSet<>(FEATURE_MISSING);
        switch(reason){
            case FEATURE_POS->{}
            case FEATURE_ABSENT->missing.add("OWNER_SELECTED_SERP_REPORT");
            case FEATURE_STALE->missing.add("FRESH_COMPATIBLE_SERP_REPORT");
            case FEATURE_CORRECTION->missing.add("UNCORRECTED_REPORTED_QUERY_CONTEXT");
            case FEATURE_EMPTY->missing.add("RETAINED_SERP_FEATURE_BLOCKS");
            default->fail("Unexpected N-04 reason");
        }
        assertEquals(List.copyOf(missing),strings(r.path("missingSources")));
        assertEquals(count,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());
        assertEquals(count,r.path("evidenceIds").size());assertEquals(count,new HashSet<>(strings(r.path("evidenceIds"))).size());return r;
    }
    private void assertFeatureEvidence(UUID project,JsonNode run,JsonNode evidence,JsonNode r,JsonNode source,FeatureOriginal original,int f,int snippets,int paa){
        var actual=new ArrayList<JsonNode>();evidence.path("items").forEach(x->{if(FEATURE_KIND.equals(x.path("kind").asText()))actual.add(x);});
        assertEquals(f,actual.size());assertEquals(strings(r.path("evidenceIds")),actual.stream().map(x->x.path("evidenceId").asText()).toList());
        if(f>0){
            assertNotNull(original);assertEquals("FRESH",source.path("freshness").asText());
            assertEquals("NONE_REPORTED",source.path("receipt").path("spellState").asText());
            assertEquals(original.selection().importId().toString(),source.path("importId").asText());assertEquals(original.selection().normalizedSha256(),source.path("normalizedSha256").asText());
            assertEquals(snippets,source.path("receipt").path("counts").path("featuredSnippetItems").asInt());assertEquals(paa,source.path("receipt").path("counts").path("paaItems").asInt());
            var expected=new ArrayList<JsonNode>();for(var item:original.raw().path("items"))if(Set.of("FEATURED_SNIPPET","PEOPLE_ALSO_ASK").contains(item.path("type").asText()))
                expected.add(json.createObjectNode().put("itemOrdinal",item.path("itemOrdinal").asInt()).put("blockType",item.path("type").asText()).put("observedAt",original.raw().path("observedAt").asText()));
            assertEquals(f,expected.size());assertEquals(expected,actual.stream().map(x->x.path("serpFeatureBlock")).toList());
            assertEquals(snippets,actual.stream().filter(x->"FEATURED_SNIPPET".equals(x.path("serpFeatureBlock").path("blockType").asText())).count());
            assertEquals(paa,actual.stream().filter(x->"PEOPLE_ALSO_ASK".equals(x.path("serpFeatureBlock").path("blockType").asText())).count());
            for(var item:actual){
                fields(item,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","serpFeatureBlock");
                fields(item.path("serpFeatureBlock"),"itemOrdinal","blockType","observedAt");
                assertEquals(source.path("importId"),item.path("importId"));assertEquals(source.path("normalizedSha256"),item.path("normalizedSha256"));
                assertEquals("OWNER_UPLOADED_UNVERIFIED",item.path("sourceTrust").asText());assertEquals(FEATURE_SOURCE,item.path("source").asText());
                assertEquals(item.path("ordinal"),item.path("serpFeatureBlock").path("itemOrdinal"));
                assertEquals(Instant.parse(source.path("observationAt").asText()),Instant.parse(item.path("serpFeatureBlock").path("observedAt").asText()));
            }
        }
        UUID id=uuid(run,"runId");
        assertEquals(f,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND source=? AND kind=?",Integer.class,ws,project,id,FEATURE_SOURCE,FEATURE_KIND)).intValue());
        assertEquals(strings(r.path("evidenceIds")),scoped(ws,()->db.queryForList("SELECT id::text FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND source=? AND kind=? ORDER BY ordinal",String.class,ws,project,id,FEATURE_SOURCE,FEATURE_KIND)));
        assertEquals(1,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE workspace_id=? AND project_id=? AND run_id=? AND rule_id='N-04' AND witness_groups IS NULL AND joint_witness_groups IS NULL AND browser_witness_groups IS NULL AND canonry_issue_witness_groups IS NULL AND serp_witness_groups IS NULL",Integer.class,ws,project,id)).intValue());
    }
    private record MeasuredFeatureRun(JsonNode plan,JsonNode run,JsonNode rules,JsonNode evidence, long createMs,long getPlanMs,long launchMs,long getRunMs,long rulesMs,long evidenceMs){}
    private MeasuredFeatureRun measuredFeature(MockMvc mvc,UUID project,JsonNode request)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,project,request);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(project,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,project,plan,key());long launchMs=elapsed(start);
        // No surrounding transaction: the secured HTTP response returns after the production commit.
        String detail=runPath(project,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(FEATURE_REV,run.path("evaluatorRevision").asText());
        assertTrue(run.path("quality").isNull());assertEquals(0,run.path("verdictCounts").path("PASS").asInt());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V075 measured operation including secured launch commit must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private void featureTiming(String name,int selected,long selectedBytes,FeatureOriginal feature,int hosts,int pairs,int members,int blocks,MeasuredFeatureRun timed){
        System.out.printf(Locale.ROOT,"SERP feature blocks native fixture scenario=%s selected=%d actualJsonbBytes=%d featureNativeItems=%d featureRetainedItems=%d featureSnippets=%d featurePaa=%d positiveHosts=%d positivePairs=%d positiveMembers=%d positiveBlocks=%d physicalRefs=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
            name,selected,selectedBytes,feature.raw().path("nativeItemsCount").asInt(),feature.raw().path("items").size(),
            feature.receipt().path("counts").path("featuredSnippetItems").asInt(),feature.receipt().path("counts").path("paaItems").asInt(),hosts,pairs,members,blocks,timed.evidence().path("total").asInt(),
            timed.createMs(),timed.getPlanMs(),timed.launchMs(),timed.getRunMs(),timed.rulesMs(),timed.evidenceMs());
    }
    private long selectedFeatureBytes(UUID project,UUID config,List<Selection> selected){
        var ids=json.valueToTree(selected.stream().map(Selection::importId).map(UUID::toString).toList());
        return scoped(ws,()->{
            var results=db.queryForMap("""
                SELECT count(*)::int AS selected,count(DISTINCT i.id)::int AS distinct_selected,
                COALESCE(sum(octet_length(pr.receipt::text)),0)::bigint AS actual_bytes,
                COALESCE(max(octet_length(pr.receipt::text)),0)::int AS max_receipt
                FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON
                (i.workspace_id,i.project_id,i.preview_id,i.config_version_id,i.catalog_version,i.file_sha256,i.native_file_sha256,i.binding_sha256,i.declaration_sha256,i.preview_hash,i.created_by)
                =(pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)
                WHERE i.workspace_id=? AND i.project_id=? AND i.config_version_id=? AND i.catalog_version=? AND i.status='COMMITTED' AND i.confirm_import
                AND i.id IN(SELECT value::uuid FROM jsonb_array_elements_text(?::jsonb) value)
                """,ws,project,config,CATALOG,ids.toString());
            assertEquals(selected.size(),results.get("selected"));assertEquals(selected.size(),results.get("distinct_selected"));
            assertTrue(((Number)results.get("max_receipt")).intValue()<=1048576);
            return ((Number)results.get("actual_bytes")).longValue();
        });
    }
    private void assertFeatureRollingQuota(MockMvc mvc,Instant observation)throws Exception{
        assertEquals(10,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s3o_serp_advanced_preview WHERE project_id=? AND created_at>clock_timestamp()-interval '1 hour'",Integer.class,p)).intValue());
        assertEquals(10,count(ws,"s3o_serp_advanced_preview"));assertEquals(10,count(ws,"s3o_serp_advanced_import"));
        var raw=SerpFeatureBlockNativeFixture.make("standalone","eleventh-valid-v075",observation);
        // Prove the eleventh request really parses as a valid native mask rather than malformed input.
        var binding=new ru.adops.app.connector.serp.SerpAdvancedReportParser.Binding(ws,p,cfg,CATALOG,ORIGIN);
        var parsed=ru.adops.app.connector.serp.SerpAdvancedReportParser.parse(binding,UUID.randomUUID(),observation.plusSeconds(3600),raw);
        assertEquals(100,parsed.items().size());
        var rejected=mvc.perform(post(path(p,"serp-advanced-import-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
            .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(upload(raw,cfg))).andReturn();
        error(rejected,429,"SERP_PREVIEW_RATE_LIMIT");
        assertEquals(10,count(ws,"s3o_serp_advanced_preview"));assertEquals(10,count(ws,"s3o_serp_advanced_import"));
        assertEquals(10,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s3o_serp_advanced_preview WHERE project_id=? AND created_at>clock_timestamp()-interval '1 hour'",Integer.class,p)).intValue());
        Arrays.fill(raw,(byte)0);
    }
    private void denseFeatureScenario(boolean sharedOriginal)throws Exception{
        assertEquals("adops_runtime",db.queryForObject("SELECT current_user::text",String.class));
        assertEquals("3s",db.queryForObject("SHOW lock_timeout",String.class));assertEquals("15s",db.queryForObject("SHOW idle_in_transaction_session_timeout",String.class));
        assertEquals("0",db.queryForObject("SHOW statement_timeout",String.class));
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> selected=new ArrayList<>();
            FeatureOriginal feature=null;
            if(sharedOriginal){feature=featureOriginal(mvc,p,cfg,"joint","v075-eligible-block",obs);selected.add(feature.selection());}
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v075-dense-"+i,9,obs));
            if(!sharedOriginal)feature=featureOriginal(mvc,p,cfg,"standalone","v075-independent-block",obs);
            int members=sharedOriginal?10:9,hosts=sharedOriginal?71:64,pairs=sharedOriginal?45:36,blocks=sharedOriginal?90:100;
            assertEquals(sharedOriginal,selected.contains(feature.selection()));assertEquals(members,selected.size());
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES,
                "Actual selected V075 dense original JSONB bytes must be within 95-100% of cap: "+bytes);
            JsonNode saved=corpus(mvc,p,cfg,selected);
            assertEquals(members,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var timed=measuredFeature(mvc,p,request(cfg,List.of("N-03","N-04","N-14","N-15"),choice(saved),featureChoice(feature)));
            assertEquals(2,timed.plan().path("sources").size());assertEquals(4,timed.run().path("verdictCounts").path("PARTIAL").asInt());
            assertEquals(hosts+pairs+members+blocks,timed.evidence().path("total").asInt());
            var source=assertCorpusSnapshot(timed.plan(),saved,members,members,members,FEATURE_REV,"N-14");
            var hostRule=assertHostRule(timed.rules(),HOST_POS,hosts);var pairRule=assertRule(timed.rules(),POS,pairs);var memberRule=assertRankRule(timed.rules(),RANK_POS,members);
            assertHosts(timed.evidence(),hostRule,source,saved);assertPairs(timed.evidence(),pairRule,source,saved,true);assertMemberRanks(timed.evidence(),memberRule,source,saved);
            assertPhysicalKind(p,timed.run(),hostRule,hosts,HOST_KIND,"N-14");assertPhysical(p,timed.run(),pairRule,pairs);assertPhysicalKind(p,timed.run(),memberRule,members,RANK_KIND,"N-15");
            var featureRule=assertFeatureRule(timed.rules(),FEATURE_POS,blocks);
            assertFeatureEvidence(p,timed.run(),timed.evidence(),featureRule,oneSource(timed.plan(),FEATURE_SOURCE),feature,blocks,blocks/2,blocks/2);
            var union=new HashSet<String>();for(var r:List.of(hostRule,pairRule,memberRule,featureRule))for(String id:strings(r.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(hosts+pairs+members+blocks,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(timed.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));
            featureTiming(sharedOriginal?"shared-member":"independent-original",members,bytes,feature,hosts,pairs,members,blocks,timed);
            assertFeatureRollingQuota(mvc,obs);
        }
    }
    @Test void denseFeature90WithTenCorpusMembers216RefsSixActualSecuredOperationsUnderBudget()throws Exception{denseFeatureScenario(true);}
    @Test void denseFeature100WithNineCorpusMembers209RefsSixActualSecuredOperationsUnderBudget()throws Exception{denseFeatureScenario(false);}
    @Test void denseStandalone100FeatureBlocksEvenNoUsableLegacyWitnessAndActualSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);var feature=featureOriginal(mvc,p,cfg,"standalone","dense-standalone-v075",databaseObservation());
            long bytes=selectedFeatureBytes(p,cfg,List.of(feature.selection()));
            var timed=measuredFeature(mvc,p,request(cfg,List.of("N-04","N-44","N-45"),featureChoice(feature)));
            var r=assertFeatureRule(timed.rules(),FEATURE_POS,100);
            assertEquals(100,timed.evidence().path("total").asInt());
            assertFeatureEvidence(p,timed.run(),timed.evidence(),r,oneSource(timed.plan(),FEATURE_SOURCE),feature,100,50,50);
            for(String legacy:List.of("N-44","N-45")){var row=rule(timed.rules(),legacy);assertEquals("NO_DATA",row.path("verdict").asText());assertEquals(0,row.path("evidenceIds").size());}
            assertEquals(1,count(ws,"s3o_serp_advanced_import"));assertTrue(feature.raw().path("nativeItemsCount").asInt()>100);
            featureTiming("standalone",1,bytes,feature,0,0,0,100,timed);
        }
    }
    @Test void featureAndLegacySeparatePhysicalKindsCorrectedStaleEmptyAndExplicitMixedAdmission()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();
            List<String> all=List.of("N-04","N-44","N-45","N-46","S-12");
            var feature=featureOriginal(mvc,p,cfg,"mixed","small-mixed-v075",obs);
            var timed=measuredFeature(mvc,p,request(cfg,all,featureChoice(feature)));
            var r=assertFeatureRule(timed.rules(),FEATURE_POS,4);assertFeatureEvidence(p,timed.run(),timed.evidence(),r,oneSource(timed.plan(),FEATURE_SOURCE),feature,4,2,2);
            for(String legacy:List.of("N-44","N-45","N-46","S-12")){
                var row=rule(timed.rules(),legacy);assertEquals("PARTIAL",row.path("verdict").asText());
                var ids=strings(row.path("evidenceIds"));assertFalse(ids.isEmpty());assertTrue(Collections.disjoint(ids,strings(r.path("evidenceIds"))));
                for(String id:ids)assertTrue(java.util.stream.StreamSupport.stream(timed.evidence().path("items").spliterator(),false).anyMatch(x->id.equals(x.path("evidenceId").asText())&&"SERP_ROW".equals(x.path("kind").asText())));
            }
            var blockOrdinals=new HashSet<Integer>();var legacyOrdinals=new HashSet<Integer>();
            for(var item:timed.evidence().path("items")){
                if(FEATURE_KIND.equals(item.path("kind").asText()))blockOrdinals.add(item.path("ordinal").asInt());
                else if("SERP_ROW".equals(item.path("kind").asText()))legacyOrdinals.add(item.path("ordinal").asInt());
            }
            assertEquals(Set.of(2,4,5,7),blockOrdinals);assertFalse(Collections.disjoint(blockOrdinals,legacyOrdinals));
            featureTiming("legacy-mixed",1,selectedFeatureBytes(p,cfg,List.of(feature.selection())),feature,0,0,0,4,timed);
            for(String scenario:List.of("corrected","stale","stale-corrected","empty")){
                boolean stale=scenario.startsWith("stale"),corrected=scenario.contains("corrected");
                var f=featureOriginal(mvc,p,cfg,corrected?"corrected":stale?"mixed":"empty",scenario+"-v075",stale?obs.minusSeconds(31*86400L):obs);
                var pl=plan(mvc,p,request(cfg,all,featureChoice(f)));var rn=run(mvc,p,pl,key());var detail=runPath(p,rn);
                var rules=storedRead(mvc,detail+"/rules");var evidence=storedRead(mvc,detail+"/evidence");
                var no=assertFeatureRule(rules,stale?FEATURE_STALE:corrected?FEATURE_CORRECTION:FEATURE_EMPTY,0);
                assertFeatureEvidence(p,rn,evidence,no,oneSource(pl,FEATURE_SOURCE),f,0,0,0);
                if(corrected&&!stale){assertEquals("PARTIAL",rule(rules,"N-44").path("verdict").asText());assertEquals("PARTIAL",rule(rules,"N-45").path("verdict").asText());assertEquals("NO_DATA",rule(rules,"S-12").path("verdict").asText());}
                if(scenario.equals("stale-corrected")){
                    String before=featureReceiptText(p,f.selection().importId());var forged=(ObjectNode)json.readTree(before);forged.put("querySha256","0".repeat(64));
                    replaceDisposableOriginal(p,f.selection().importId(),forged.toString());
                    try{
                        for(String url:List.of(planPath(p,pl),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                        error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,request(cfg,all,featureChoice(f)),null,true),500,"INVALID_STORED_SOURCE");
                    }finally{replaceDisposableOriginal(p,f.selection().importId(),before);}
                    assertEquals(evidence,storedRead(mvc,detail+"/evidence"));
                }
            }
            var members=List.of(hostOriginal(mvc,p,cfg,"joint","small-joint-a",0,obs),hostOriginal(mvc,p,cfg,"joint","small-joint-b",0,obs));
            var corpus=corpus(mvc,p,cfg,members);
            var absentPlan=plan(mvc,p,request(cfg,List.of("N-04","N-03","N-14","N-15"),choice(corpus)));var absentRun=run(mvc,p,absentPlan,key());
            var absentDetail=runPath(p,absentRun);var absentRules=storedRead(mvc,absentDetail+"/rules");var absentEvidence=storedRead(mvc,absentDetail+"/evidence");
            assertFeatureEvidence(p,absentRun,absentEvidence,assertFeatureRule(absentRules,FEATURE_ABSENT,0),null,null,0,0,0);
            var allowedPlan=plan(mvc,p,request(cfg,List.of("N-04","N-44","N-01","N-15"),featureChoice(feature)));var allowedRun=run(mvc,p,allowedPlan,key());
            var allowedDetail=runPath(p,allowedRun);var allowedRules=storedRead(mvc,allowedDetail+"/rules");
            assertFeatureRule(allowedRules,FEATURE_POS,4);assertEquals("NO_DATA",rule(allowedRules,"N-01").path("verdict").asText());assertEquals("NO_DATA",rule(allowedRules,"N-15").path("verdict").asText());
            for(var invalid:List.of(request(cfg,List.of("N-04"),choice(corpus)),request(cfg,List.of("N-04","N-15"),featureChoice(feature)),
                    request(cfg,List.of("N-04","N-01"),featureChoice(feature)),request(cfg,List.of("N-04","N-44","N-15"),choice(corpus)))){
                var rejected=writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,invalid,null,true);
                assertTrue(Set.of(400,409,422).contains(rejected.getResponse().getStatus()),"Prior incompatible residual must be rejected");
            }

            var gs=gscImport(mvc,p,cfg);Choice g=new Choice("GSC_QUERY_CSV",uuid(gs,"importId"));
            var gscPlan=plan(mvc,p,request(cfg,List.of("N-04","N-01"),g));var gscRun=run(mvc,p,gscPlan,key());var gscDetail=runPath(p,gscRun);
            assertFeatureRule(storedRead(mvc,gscDetail+"/rules"),FEATURE_ABSENT,0);
            var replayPlan=plan(mvc,p,request(cfg,List.of("N-04"),featureChoice(feature)));String replayKey=key();
            var replayRun=run(mvc,p,replayPlan,replayKey);String replayUrl=runPath(p,replayRun);var replayEvidence=storedRead(mvc,replayUrl+"/evidence");
            var pending=plan(mvc,p,request(cfg,List.of("N-04"),featureChoice(feature)));
            String before=featureReceiptText(p,feature.selection().importId());var forged=(ObjectNode)json.readTree(before);forged.put("querySha256","0".repeat(64));
            int runsBefore=count(ws,"s6_stored_run");
            replaceDisposableOriginal(p,feature.selection().importId(),forged.toString());
            try{
                for(String url:List.of(planPath(p,replayPlan),replayUrl,replayUrl+"/rules",replayUrl+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,path(p,"stored-import-runs"),ws,OWNER,launch(replayPlan),replayKey,true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,path(p,"stored-import-runs"),ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                assertEquals(runsBefore,count(ws,"s6_stored_run"));
            }finally{replaceDisposableOriginal(p,feature.selection().importId(),before);}
            assertEquals(replayRun,run(mvc,p,replayPlan,replayKey));
            assertEquals(7,count(ws,"s3o_serp_advanced_import"));
            rotate(p);
            assertEquals(replayRun,run(mvc,p,replayPlan,replayKey));assertEquals(replayEvidence,storedRead(mvc,replayUrl+"/evidence"));
            error(writeStored(mvc,path(p,"stored-import-runs"),ws,OWNER,launch(pending),key(),true),409,"STORED_PLAN_STALE");
        }
    }

    private static final String AI_SOURCE="GSC_PAGE_CSV", AI_KIND="GSC_AI_PAGE_ROW", AI_REV="stored-import-evaluator-v34";
    private static final String AI_POS="RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS";
    private static final List<String> AI_MISSING=List.of("DAILY_AI_TOTALS","DROPPED_OUT_PAGE_EVIDENCE","INDEX_STATUS_OBSERVATIONS","INDEPENDENT_GSC_VERIFICATION","SCHEDULED_INDEX_MONITORING");
    private record AiPageOriginal(JsonNode receipt,UUID id,int rawBytes,long receiptBytes){}
    private ObjectNode aiPageBody(UUID config,byte[] raw,String scope,String type,boolean declaredFinal,LocalDate end){
        var body=json.createObjectNode().put("configVersionId",config.toString()).put("property","https://example.com/").put("searchType",type).put("scope",scope)
            .put("startDate",end.minusDays(2).toString()).put("endDate",end.toString()).putNull("country").putNull("device").putNull("pageEquals")
            .put("ownerDeclaredFinal",declaredFinal).put("confirmOnlyDeclaredFilters",true).put("locale","EN").put("delimiter","COMMA").put("decimalSeparator","DOT").put("ctrFormat","PERCENT_SUFFIX")
            .put("fileBase64",Base64.getEncoder().encodeToString(raw));
        var columns=body.putObject("columnMap").put("page",0).put("clicks",1).put("impressions",2).put("ctr",3);
        if("GENERATIVE_AI".equals(scope))columns.putNull("position");else columns.put("position",4);
        return body;
    }
    private AiPageOriginal aiPageImport(MockMvc mvc,UUID project,UUID config,String rawCsv,String scope,String type,boolean declaredFinal,LocalDate end)throws Exception{
        byte[] raw=rawCsv.getBytes(StandardCharsets.UTF_8);var body=aiPageBody(config,raw,scope,type,declaredFinal,end);
        var preview=success(writeStored(mvc,path(project,"gsc-page-import-previews"),ws,OWNER,body,null,true),201);
        var confirm=json.createObjectNode().put("previewId",preview.path("previewId").asText()).put("previewHash",preview.path("previewHash").asText()).put("confirmOwnerUpload",true);
        var imported=success(writeStored(mvc,path(project,"gsc-page-imports"),ws,OWNER,confirm,key(),true),201);
        var view=imported.path("result");assertEquals(preview.path("result"),view);assertEquals(raw.length,view.path("rawFileBytes").asInt());
        assertEquals(FixtureRegistry.sha(raw),view.path("rawFileSha256").asText());assertFalse(view.toString().contains("https://example.com/"));
        assertEquals(preview.path("previewId"),imported.path("previewId"));assertNotEquals(imported.path("previewId"),imported.path("importId"));
        UUID id=uuid(imported,"importId");
        var persisted=scoped(ws,()->db.queryForMap("""
            SELECT pr.receipt::text AS receipt,octet_length(pr.receipt::text)::bigint AS bytes FROM s3_gsc_page_import i JOIN s3_gsc_page_preview pr ON
            (i.workspace_id,i.project_id,i.preview_id,i.preview_hash,i.created_by)=(pr.workspace_id,pr.project_id,pr.id,pr.preview_hash,pr.created_by)
            WHERE i.workspace_id=? AND i.project_id=? AND i.id=? AND pr.config_version_id=? AND i.status='COMPLETED'
            """,ws,project,id,config));
        var receipt=json.readTree((String)persisted.get("receipt"));
        assertEquals(preview.path("previewId"),receipt.path("importId"));assertEquals(view.path("rows"),receipt.path("rows"));
        assertEquals(view.path("rowCount"),receipt.path("returnedRows"));assertTrue(receipt.path("normalizedSha256").asText().matches("[0-9a-f]{64}"));
        Arrays.fill(raw,(byte)0);return new AiPageOriginal(receipt,id,view.path("rawFileBytes").asInt(),((Number)persisted.get("bytes")).longValue());
    }
    private static String denseAiPageCsv(){
        var csv=new StringBuilder("URL,Clicks,Impressions,CTR\n");
        for(int i=1;i<=1000;i++)csv.append("https://example.com/synthetic-ai-page-").append(i)
            .append(i%3==0?",0,1,0%\n":i%3==1?",~,2,~\n":",1,2,50%\n");
        return csv.toString();
    }
    private Choice aiChoice(AiPageOriginal x){return new Choice(AI_SOURCE,x.id());}
    private JsonNode queryDense(MockMvc mvc,UUID project,UUID config)throws Exception{
        LocalDate end=LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(2);
        var csv=new StringBuilder("Query,Clicks,Impressions,CTR,Position\n");
        for(int i=1;i<=100;i++)csv.append("synthetic-v076-query-").append(i).append(",1,20,5%,40\n");
        var raw=csv.toString().getBytes(StandardCharsets.US_ASCII);
        var body=json.createObjectNode().put("configVersionId",config.toString()).put("property","https://example.com/").put("searchType","WEB").put("scope","OVERALL")
            .put("startDate",end.minusDays(89).toString()).put("endDate",end.toString()).putNull("country").putNull("device")
            .put("ownerDeclaredFinal",true).put("confirmOnlyDeclaredFilters",true).put("locale","EN").put("delimiter","COMMA").put("decimalSeparator","DOT").put("ctrFormat","PERCENT_SUFFIX")
            .put("fileBase64",Base64.getEncoder().encodeToString(raw));
        body.putObject("columnMap").put("query",0).put("clicks",1).put("impressions",2).put("ctr",3).put("position",4);
        var pr=success(writeStored(mvc,path(project,"gsc-query-import-previews"),ws,OWNER,body,null,true),201);
        var confirm=json.createObjectNode().put("previewId",pr.path("previewId").asText()).put("previewHash",pr.path("previewHash").asText()).put("confirmOwnerUpload",true);
        var imported=success(writeStored(mvc,path(project,"gsc-query-imports"),ws,OWNER,confirm,key(),true),201);
        assertEquals(100,imported.path("result").path("rowCount").asInt());Arrays.fill(raw,(byte)0);return imported;
    }
    private MeasuredFeatureRun measuredAi(MockMvc mvc,UUID project,JsonNode request)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,project,request);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(project,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,project,plan,key());long launchMs=elapsed(start);
        String detail=runPath(project,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(AI_REV,run.path("evaluatorRevision").asText());
        assertTrue(run.path("quality").isNull());assertEquals(0,run.path("verdictCounts").path("PASS").asInt());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V076 measured operation including secured launch commit must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertAiRule(JsonNode ruleList,String reason,int count){
        var r=rule(ruleList,"S-06");assertEquals("COMPLETED",r.path("status").asText());
        assertEquals(count>0?"PARTIAL":"NO_DATA",r.path("verdict").asText());assertFalse(r.path("complete").asBoolean());
        assertFalse(r.path("authorizesMetricPass").asBoolean());assertEquals(List.of(reason),strings(r.path("reasonCodes")));
        var missing=new TreeSet<>(AI_MISSING);
        switch(reason){
            case AI_POS->{}
            case "OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED"->missing.add("OWNER_SELECTED_GSC_PAGE_REPORT");
            case "GSC_AI_PAGE_SCOPE_INCOMPATIBLE"->missing.add("GSC_AI_WEB_PAGE_SCOPE");
            case "GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE"->missing.add("COMPLETE_OWNER_DECLARED_GSC_PERIOD");
            case "FRESH_GSC_AI_PAGE_REPORT_REQUIRED"->missing.add("FRESH_GSC_AI_PAGE_REPORT");
            case "NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS"->missing.add("RETAINED_POSITIVE_GSC_AI_PAGE_ROWS");
            default->fail("Unexpected S-06 reason");
        }
        assertEquals(List.copyOf(missing),strings(r.path("missingSources")));
        assertEquals(count,r.path("matchedEvidenceCount").asInt());assertEquals(Math.max(0,count-100),r.path("omittedEvidenceCount").asInt());
        assertEquals(Math.min(100,count),r.path("evidenceIds").size());assertEquals(r.path("evidenceIds").size(),new HashSet<>(strings(r.path("evidenceIds"))).size());return r;
    }
    private void assertAiEvidence(UUID project,MeasuredFeatureRun timed,AiPageOriginal original,int matched,String reason){
        var r=assertAiRule(timed.rules(),reason,matched);var actual=new ArrayList<JsonNode>();
        timed.evidence().path("items").forEach(x->{if(AI_KIND.equals(x.path("kind").asText()))actual.add(x);});
        assertEquals(Math.min(matched,100),actual.size());assertEquals(strings(r.path("evidenceIds")),actual.stream().map(x->x.path("evidenceId").asText()).toList());
        if(matched>0){
            var src=oneSource(timed.plan(),AI_SOURCE);assertEquals("FRESH",src.path("freshness").asText());
            assertEquals(original.id().toString(),src.path("importId").asText());assertEquals(original.receipt().path("normalizedSha256"),src.path("normalizedSha256"));
            var declared=original.receipt().path("declared");var expected=new ArrayList<JsonNode>();
            Instant end=LocalDate.parse(declared.path("endDate").asText()).plusDays(1).atStartOfDay(ZoneId.of("America/Los_Angeles")).toInstant();
            int positive=0;
            for(var row:original.receipt().path("rows")){
                if(row.path("clicks").isNull()&&row.path("impressions").isNull())continue;
                positive++;if(expected.size()==100)continue;
                var e=json.createObjectNode().put("pageOrdinal",row.path("ordinal").asInt());
                e.set("clicks",row.path("clicks"));e.set("impressions",row.path("impressions"));
                var marks=e.putArray("zeroEncoded");for(var mark:row.path("zeroEncoded"))if(Set.of("CLICKS","IMPRESSIONS").contains(mark.asText()))marks.add(mark.asText());
                e.put("startDate",declared.path("startDate").asText()).put("endDate",declared.path("endDate").asText()).put("reportEndAt",end.toString());expected.add(e);
            }
            assertEquals(matched,positive);assertEquals(expected,actual.stream().map(x->x.path("gscAiPageRow")).toList());
            for(var e:actual){
                fields(e,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","gscAiPageRow");
                fields(e.path("gscAiPageRow"),"pageOrdinal","clicks","impressions","zeroEncoded","startDate","endDate","reportEndAt");
                assertEquals(src.path("importId"),e.path("importId"));assertEquals(src.path("normalizedSha256"),e.path("normalizedSha256"));
                assertEquals("OWNER_UPLOADED_UNVERIFIED",e.path("sourceTrust").asText());assertEquals(AI_SOURCE,e.path("source").asText());
                assertEquals(e.path("ordinal"),e.path("gscAiPageRow").path("pageOrdinal"));assertEquals(end,Instant.parse(src.path("observationAt").asText()));
            }
        }
        UUID id=uuid(timed.run(),"runId");
        assertEquals(Math.min(matched,100),scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND source=? AND kind=?",Integer.class,ws,project,id,AI_SOURCE,AI_KIND)).intValue());
        assertEquals(strings(r.path("evidenceIds")),scoped(ws,()->db.queryForList("SELECT id::text FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND source=? AND kind=? ORDER BY ordinal",String.class,ws,project,id,AI_SOURCE,AI_KIND)));
        assertEquals(1,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE workspace_id=? AND project_id=? AND run_id=? AND rule_id='S-06' AND witness_groups IS NULL AND joint_witness_groups IS NULL AND browser_witness_groups IS NULL AND canonry_issue_witness_groups IS NULL AND serp_witness_groups IS NULL",Integer.class,ws,project,id)).intValue());
    }
    private void aiTiming(String name,AiPageOriginal page,int corpusSources,long corpusBytes,int refs,MeasuredFeatureRun t){
        assertEquals(refs,t.evidence().path("total").asInt());
        System.out.printf(Locale.ROOT,"GSC AI PAGE native fixture scenario=%s pageRows=%d rawCsvBytes=%d pageReceiptJsonbBytes=%d corpusSelected=%d corpusJsonbBytes=%d physicalRefs=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
            name,page.receipt().path("returnedRows").asInt(),page.rawBytes(),page.receiptBytes(),corpusSources,corpusBytes,refs,t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
    }
    @Test void denseAiPageStandalone100AndIndependentQuery200SixSecuredOperationsEach()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);LocalDate end=LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(2);
            var page=aiPageImport(mvc,p,cfg,denseAiPageCsv(),"GENERATIVE_AI","WEB",true,end);
            assertEquals(1000,page.receipt().path("returnedRows").asInt());
            var only=measuredAi(mvc,p,request(cfg,List.of("S-06"),aiChoice(page)));
            assertAiEvidence(p,only,page,1000,AI_POS);aiTiming("standalone",page,0,0,100,only);
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var both=measuredAi(mvc,p,request(cfg,List.of("S-06","N-01"),aiChoice(page),q));
            assertEquals(2,both.plan().path("sources").size());assertAiEvidence(p,both,page,1000,AI_POS);
            var n=rule(both.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());
            assertEquals(100,n.path("evidenceIds").size());assertEquals(100,java.util.stream.StreamSupport.stream(both.evidence().path("items").spliterator(),false)
                .filter(x->"QUERY".equals(x.path("kind").asText())&&q.id().toString().equals(x.path("importId").asText())).count());
            aiTiming("independent-query",page,0,0,200,both);
        }
    }
    @Test void denseAiPageAndV075SharedMember316RefsSixSecuredOperationsUnderBudget()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> selected=new ArrayList<>();
            var feature=featureOriginal(mvc,p,cfg,"joint","v076-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v076-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=aiPageImport(mvc,p,cfg,denseAiPageCsv(),"GENERATIVE_AI","WEB",true,LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(2));
            assertEquals(1000,page.receipt().path("returnedRows").asInt());
            var t=measuredAi(mvc,p,request(cfg,List.of("S-06","N-03","N-04","N-14","N-15"),aiChoice(page),choice(saved),featureChoice(feature)));
            assertEquals(3,t.plan().path("sources").size());assertEquals(5,t.run().path("verdictCounts").path("PARTIAL").asInt());
            assertAiEvidence(p,t,page,1000,AI_POS);
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,AI_REV,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var union=new HashSet<String>();for(var r:List.of(h,pair,ranks,f,rule(t.rules(),"S-06")))for(String id:strings(r.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(316,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));
            aiTiming("shared-v075",page,10,bytes,316,t);assertFeatureRollingQuota(mvc,obs);
        }
    }
    @Test void aiPageSparseLegacyRetainFirstAndNoDataBranches()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);var end=LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(2);
            String raw="URL,Clicks,Impressions,CTR\nhttps://example.com/one,0,0,0%\nhttps://example.com/two,0,2,0%\nhttps://example.com/three,~,~,50%\nhttps://example.com/four,1,~,~\n";
            var page=aiPageImport(mvc,p,cfg,raw,"GENERATIVE_AI","WEB",true,end);
            var t=measuredAi(mvc,p,request(cfg,List.of("A-16","M-X7","M-06","S-06"),aiChoice(page)));
            assertAiEvidence(p,t,page,2,AI_POS);assertEquals("PARTIAL",rule(t.rules(),"A-16").path("verdict").asText());
            assertEquals("NO_DATA",rule(t.rules(),"M-X7").path("verdict").asText());assertEquals("NO_DATA",rule(t.rules(),"M-06").path("verdict").asText());
            assertEquals(3,t.evidence().path("total").asInt());assertTrue(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).anyMatch(e->"SUMMARY".equals(e.path("kind").asText())));
            var legacy=measuredAi(mvc,p,request(cfg,List.of("S-06","A-16"),aiChoice(aiPageImport(mvc,p,cfg,
                "URL,Clicks,Impressions,CTR,Position\nhttps://example.com/overall,1,2,50%,1\n","OVERALL","WEB",true,end))));
            assertAiRule(legacy.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);assertEquals("PARTIAL",rule(legacy.rules(),"A-16").path("verdict").asText());
            for(String scenario:List.of("not-final","stale","empty","web-multimodal","discover","current-day")){
                boolean stale=scenario.equals("stale"),current=scenario.equals("current-day");String type=scenario.equals("discover")?"DISCOVER":scenario.equals("web-multimodal")?"WEB_MULTIMODAL":"WEB";
                var x=aiPageImport(mvc,p,cfg,scenario.equals("empty")?"URL,Clicks,Impressions,CTR\nhttps://example.com/zero,0,0,0%\n":raw,
                    "GENERATIVE_AI",type,!scenario.equals("not-final"),stale?end.minusDays(31):current?LocalDate.now(ZoneId.of("America/Los_Angeles")):end);
                var no=measuredAi(mvc,p,request(cfg,List.of("S-06"),aiChoice(x)));
                String reason=switch(scenario){case "not-final","current-day"->"GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE";case "stale"->"FRESH_GSC_AI_PAGE_REPORT_REQUIRED";case "empty"->"NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS";default->"GSC_AI_PAGE_SCOPE_INCOMPATIBLE";};
                assertAiRule(no.rules(),reason,0);assertEquals(0,no.evidence().path("total").asInt());
            }
            // Exercise the existing project cap through the real native PAGE route.
            assertEquals(8,count(ws,"s3_gsc_page_preview"));assertEquals(8,count(ws,"s3_gsc_page_import"));
            for(int i=1;i<=2;i++)aiPageImport(mvc,p,cfg,"URL,Clicks,Impressions,CTR\nhttps://example.com/quota-"+i+",1,2,50%\n","GENERATIVE_AI","WEB",true,end);
            assertEquals(10,count(ws,"s3_gsc_page_preview"));assertEquals(10,count(ws,"s3_gsc_page_import"));
            byte[] eleventh="URL,Clicks,Impressions,CTR\nhttps://example.com/eleventh,1,2,50%\n".getBytes(StandardCharsets.UTF_8);
            var validMetadata=new ru.adops.app.connector.gsc.GscPageCsvParser.Metadata("https://example.com/",end.minusDays(2),end,
                ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType.WEB,ru.adops.app.connector.gsc.SearchConsoleConnector.Scope.GENERATIVE_AI,true,null,null,null,true,
                ru.adops.app.connector.gsc.GscPageCsvParser.CsvLocale.EN,ru.adops.app.connector.gsc.GscPageCsvParser.Delimiter.COMMA,
                ru.adops.app.connector.gsc.GscPageCsvParser.Decimal.DOT,ru.adops.app.connector.gsc.GscPageCsvParser.CtrFormat.PERCENT_SUFFIX,new ru.adops.app.connector.gsc.GscPageCsvParser.Mapping(0,1,2,3,null));
            assertEquals(1,new ru.adops.app.connector.gsc.GscPageCsvParser(new ru.adops.app.connector.gsc.GscPageCsvParser.Binding(ws,p,cfg,"example.com"),Clock.systemUTC()).parse(UUID.randomUUID(),validMetadata,eleventh).returnedRows());
            error(writeStored(mvc,path(p,"gsc-page-import-previews"),ws,OWNER,aiPageBody(cfg,eleventh,"GENERATIVE_AI","WEB",true,end),null,true),429,"GSC_PREVIEW_RATE_LIMIT");
            assertEquals(10,count(ws,"s3_gsc_page_preview"));assertEquals(10,count(ws,"s3_gsc_page_import"));Arrays.fill(eleventh,(byte)0);
            var feature=featureOriginal(mvc,p,cfg,"mixed","ai-page-small-v076",databaseObservation());
            var absent=measuredAi(mvc,p,request(cfg,List.of("S-06","N-04"),featureChoice(feature)));
            assertAiRule(absent.rules(),"OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED",0);assertFeatureRule(absent.rules(),FEATURE_POS,4);
            var mixed=measuredAi(mvc,p,request(cfg,List.of("S-06","N-04"),featureChoice(feature),aiChoice(page)));
            assertAiEvidence(p,mixed,page,2,AI_POS);assertFeatureRule(mixed.rules(),FEATURE_POS,4);
            assertEquals(6,mixed.evidence().path("total").asInt());
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            for(var bad:List.of(request(cfg,List.of("S-06","N-04"),aiChoice(page)),
                    request(cfg,List.of("S-06"),new Choice(AI_SOURCE,page.id()),new Choice(AI_SOURCE,page.id())))){
                var rejected=writeStored(mvc,plans,ws,OWNER,bad,null,true);
                assertTrue(Set.of(400,409,422).contains(rejected.getResponse().getStatus()));
            }
            // Exact compatible residual N04+V045, with explicit PAGE projected away
            // from the old view: nevertheless its own unavailable source must be 409.
            var badProjected=request(cfg,List.of("S-06","N-04"),featureChoice(feature),new Choice(AI_SOURCE,UUID.randomUUID()));
            var projectedSelections=List.of(new StoredImportRepository.SourceSelection(FEATURE_SOURCE,feature.selection().importId()),
                new StoredImportRepository.SourceSelection(AI_SOURCE,UUID.fromString(badProjected.path("sourceImports").get(1).path("importId").asText())));
            assertTrue(StoredImportEvaluator.aiPageSelectionsAllowed(List.of("N-04","S-06"),projectedSelections));
            assertEquals(List.of(projectedSelections.getFirst()),StoredImportEvaluator.aiPageResidualSelections(List.of("N-04","S-06"),projectedSelections));
            int planCount=count(ws,"s6_stored_plan"),runCount=count(ws,"s6_stored_run");
            error(writeStored(mvc,plans,ws,OWNER,badProjected,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("S-06"),new Choice(AI_SOURCE,feature.selection().importId())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws2,OWNER,request(cfg,List.of("S-06"),aiChoice(page)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            UUID otherProject=UUID.randomUUID(),otherConfig=UUID.randomUUID();createProject(otherProject,otherConfig);
            error(writeStored(mvc,path(otherProject,"stored-import-plans"),ws,OWNER,request(otherConfig,List.of("S-06"),aiChoice(page)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(planCount,count(ws,"s6_stored_plan"));assertEquals(runCount,count(ws,"s6_stored_run"));
            // The actually admitted PAGE terminal has a corrupted original. This must
            // be a redacted 500, not the ordinary 409 nor a fallback to N04-only.
            var full=request(cfg,List.of("S-06","N-04"),featureChoice(feature),aiChoice(page));
            var pending=plan(mvc,p,full);
            String detail=runPath(p,mixed.run());
            String original=page.receipt().toString();
            var malformed=(ObjectNode)page.receipt().deepCopy();((ObjectNode)malformed.path("rows").get(1)).put("impressions",3);
            int beforeCorruptPlans=count(ws,"s6_stored_plan");
            replaceDisposableAiPage(p,page.id(),malformed.toString());
            try{
                var invalid=writeStored(mvc,plans,ws,OWNER,full,null,true);
                error(invalid,500,"INVALID_STORED_SOURCE");assertFalse(invalid.getResponse().getContentAsString().contains(page.id().toString()));
                for(String url:List.of(planPath(p,mixed.plan()),detail,detail+"/rules",detail+"/evidence"))
                    error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                assertEquals(beforeCorruptPlans,count(ws,"s6_stored_plan"));assertEquals(runCount,count(ws,"s6_stored_run"));
            }finally{replaceDisposableAiPage(p,page.id(),original);}
            assertEquals(mixed.run(),success(getStored(mvc,detail,ws,VIEWER),200));
            assertEquals(mixed.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            rotate(p);
            UUID current=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,plans,ws,OWNER,request(current,List.of("S-06"),aiChoice(page)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            // Ordinary historical read remains valid after project configuration rotation.
            assertEquals(mixed.run(),success(getStored(mvc,detail,ws,VIEWER),200));
            assertEquals(mixed.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));

        }
    }

    private static final String F09_REV="stored-import-evaluator-v35",F09="F-09",F09_PAGE="GSC_F09_PAGE_ROW",F09_OPEN="OPENSEO_F09_PAGE_ROW",
        F09_POS="RETAINED_F09_PAGE_PAIRS";
    private static final List<String> F09_MISSING=List.of("CONTENT_GAP_INSPECTION","CONTROLLED_PERIOD_COMPARISON",
        "GA4_ORGANIC_LANDING_KEY_EVENTS","INDEPENDENT_GSC_VERIFICATION","INTENT_ALIGNMENT_EVIDENCE","LIVE_INTEGRATION_VERIFICATION","URL_VARIANT_REVIEW");
    @org.junit.jupiter.api.io.TempDir Path f09Tls;
    private F09NativeFixture.Original f09Open(UUID project,UUID config,boolean dense,boolean tls,Instant completed)throws Exception{
        return F09NativeFixture.importOpen(db,json,tm,ws,project,config,OWNER,dense,tls?f09Tls:null,completed);
    }
    private Choice openChoice(F09NativeFixture.Original o){return new Choice("OPENSEO",o.id());}
    private AiPageOriginal f09Page(MockMvc mvc,UUID project,UUID config,String raw)throws Exception{
        return aiPageImport(mvc,project,config,raw,"OVERALL","WEB",true,LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(2));
    }
    private MeasuredFeatureRun measuredF09(MockMvc mvc,UUID project,JsonNode request)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,project,request);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(project,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,project,plan,key());long launchMs=elapsed(start);
        String detail=runPath(project,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(F09_REV,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V077 measured operation including secured launch commit must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertF09Rule(JsonNode ruleList,String reason,int pairs,String...extra){
        var r=rule(ruleList,F09);assertEquals("COMPLETED",r.path("status").asText());
        assertEquals(pairs>0?"PARTIAL":"NO_DATA",r.path("verdict").asText());assertFalse(r.path("complete").asBoolean());
        assertFalse(r.has("authorizesMetricPass"));assertEquals(9,r.size());assertEquals(List.of(reason),strings(r.path("reasonCodes")));
        var missing=new TreeSet<>(F09_MISSING);Collections.addAll(missing,extra);
        assertEquals(List.copyOf(missing),strings(r.path("missingSources")));
        assertEquals(pairs*2,r.path("matchedEvidenceCount").asInt());assertEquals(Math.max(0,2*(pairs-50)),r.path("omittedEvidenceCount").asInt());
        assertEquals(2*Math.min(50,pairs),r.path("evidenceIds").size());assertEquals(r.path("evidenceIds").size(),new HashSet<>(strings(r.path("evidenceIds"))).size());
        return r;
    }
    private List<JsonNode> f09Evidence(MeasuredFeatureRun t,JsonNode rule){
        var byId=new HashMap<String,JsonNode>();for(var e:t.evidence().path("items"))assertNull(byId.put(e.path("evidenceId").asText(),e));
        return strings(rule.path("evidenceIds")).stream().map(id->Objects.requireNonNull(byId.get(id))).toList();
    }
    private void assertF09Evidence(UUID project,MeasuredFeatureRun timed,AiPageOriginal page,F09NativeFixture.Original open,int matched){
        var r=assertF09Rule(timed.rules(),F09_POS,matched);var actual=f09Evidence(timed,r);var gsrc=oneSource(timed.plan(),AI_SOURCE);var osrc=oneSource(timed.plan(),"OPENSEO");
        assertEquals(page.id().toString(),gsrc.path("importId").asText());assertEquals(open.id().toString(),osrc.path("importId").asText());
        assertEquals(page.receipt().path("normalizedSha256"),gsrc.path("normalizedSha256"));assertEquals(open.digest(),osrc.path("normalizedSha256").asText());
        assertEquals("FRESH",gsrc.path("freshness").asText());assertEquals("FRESH",osrc.path("freshness").asText());
        var declared=page.receipt().path("declared");Instant reportEnd=LocalDate.parse(declared.path("endDate").asText()).plusDays(1).atStartOfDay(ZoneId.of("America/Los_Angeles")).toInstant();
        Instant completed=Instant.parse(open.receipt().path("metadata").path("completedAt").asText());
        assertEquals(reportEnd,Instant.parse(gsrc.path("observationAt").asText()));assertEquals(completed,Instant.parse(osrc.path("observationAt").asText()));
        // Independent brute-force original-pair oracle, not the evaluator's projection.
        var prefix=new ArrayList<List<Integer>>();int pairs=0;var pRows=page.receipt().path("rows");var oRows=open.receipt().path("pages");
        for(var g:pRows){
            if(!g.path("impressions").isIntegralNumber()||g.path("impressions").asLong()<=0||!g.path("position").isNumber()
                ||g.path("position").decimalValue().compareTo(java.math.BigDecimal.valueOf(4))<0||g.path("position").decimalValue().compareTo(java.math.BigDecimal.valueOf(20))>0)continue;
            int n=0,ord=0;JsonNode match=null;
            for(int i=0;i<oRows.size();i++)if(g.path("urlSha256").equals(oRows.get(i).path("urlSha256"))){n++;ord=i+1;match=oRows.get(i);}
            if(n!=1||!match.path("sameDomain").asBoolean()||!match.path("fetchClass").asText().equals("OK")||match.path("statusCode").asInt()!=200||!match.path("indexable").asBoolean())continue;
            pairs++;if(prefix.size()<50)prefix.add(List.of(g.path("ordinal").asInt(),ord));
        }
        assertEquals(matched,pairs);assertEquals(prefix.size()*2,actual.size());
        for(int i=0;i<prefix.size();i++){
            int gi=prefix.get(i).get(0),oi=prefix.get(i).get(1);var g=actual.get(i*2);var o=actual.get(i*2+1);var row=pRows.get(gi-1);
            fields(g,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","gscF09PageRow");
            fields(o,"evidenceId","source","importId","normalizedSha256","kind","ordinal","openSeoF09PageRow");
            assertEquals(F09_PAGE,g.path("kind").asText());assertEquals(F09_OPEN,o.path("kind").asText());
            assertEquals(AI_SOURCE,g.path("source").asText());assertEquals("OPENSEO",o.path("source").asText());
            assertEquals("OWNER_UPLOADED_UNVERIFIED",g.path("sourceTrust").asText());assertEquals(gsrc.path("importId"),g.path("importId"));assertEquals(osrc.path("importId"),o.path("importId"));
            assertEquals(gsrc.path("normalizedSha256"),g.path("normalizedSha256"));assertEquals(osrc.path("normalizedSha256"),o.path("normalizedSha256"));
            assertEquals(gi,g.path("ordinal").asInt());assertEquals(oi,o.path("ordinal").asInt());
            var gt=g.path("gscF09PageRow");var ot=o.path("openSeoF09PageRow");
            fields(gt,"pageOrdinal","openSeoPageOrdinal","impressions","clicks","clicksZeroEncoded","position","startDate","endDate","reportEndAt");
            fields(ot,"pageOrdinal","gscPageOrdinal","statusCode","fetchClass","sameDomain","providerReportedIndexable","auditCompletedAt");
            assertEquals(gi,gt.path("pageOrdinal").asInt());assertEquals(oi,gt.path("openSeoPageOrdinal").asInt());
            assertEquals(oi,ot.path("pageOrdinal").asInt());assertEquals(gi,ot.path("gscPageOrdinal").asInt());
            assertEquals(row.path("impressions").asLong(),gt.path("impressions").asLong());assertEquals(row.path("clicks"),gt.path("clicks"));
            assertEquals(strings(row.path("zeroEncoded")).contains("CLICKS"),gt.path("clicksZeroEncoded").asBoolean());
            assertEquals(0,row.path("position").decimalValue().compareTo(gt.path("position").decimalValue()));
            assertEquals(declared.path("startDate"),gt.path("startDate"));assertEquals(declared.path("endDate"),gt.path("endDate"));
            assertEquals(reportEnd,Instant.parse(gt.path("reportEndAt").asText()));assertEquals(completed,Instant.parse(ot.path("auditCompletedAt").asText()));
            assertEquals(200,ot.path("statusCode").asInt());assertEquals("OK",ot.path("fetchClass").asText());assertTrue(ot.path("sameDomain").asBoolean());assertTrue(ot.path("providerReportedIndexable").asBoolean());
            assertFalse(gt.toString().contains(row.path("urlSha256").asText()));assertFalse(ot.toString().contains(oRows.get(oi-1).path("urlSha256").asText()));
            assertFalse(ot.toString().contains(oRows.get(oi-1).path("idSha256").asText()));assertFalse(gt.toString().contains("https://"));
        }
        UUID id=uuid(timed.run(),"runId");
        assertEquals(2*Math.min(matched,50),scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND kind IN (?,?)",Integer.class,ws,project,id,F09_PAGE,F09_OPEN)).intValue());
        assertEquals(1,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_rule_result WHERE workspace_id=? AND project_id=? AND run_id=? AND rule_id='F-09' AND witness_groups IS NULL AND joint_witness_groups IS NULL AND browser_witness_groups IS NULL AND canonry_issue_witness_groups IS NULL AND serp_witness_groups IS NULL",Integer.class,ws,project,id)).intValue());
    }
    private void f09Timing(String name,AiPageOriginal page,F09NativeFixture.Original open,int corpusSelected,long corpusBytes,int refs,MeasuredFeatureRun t){
        assertEquals(refs,t.evidence().path("total").asInt());
        System.out.printf(Locale.ROOT,"F09 native fixture scenario=%s pageRows=%d rawCsvBytes=%d pageReceiptJsonbBytes=%d openRows=%d openCalls=%d openRawBytes=%d openReceiptJsonbBytes=%d pairs=%d corpusSelected=%d corpusJsonbBytes=%d physicalRefs=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
            name,page.receipt().path("returnedRows").asInt(),page.rawBytes(),page.receiptBytes(),open.receipt().path("pages").size(),open.calls(),open.rawBytes(),open.receiptBytes(),rule(t.rules(),F09).path("matchedEvidenceCount").asInt()/2,
            corpusSelected,corpusBytes,refs,t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
    }
    @Test void denseF09Standalone100ReversePairsActualTwelveWireCallsAndSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(false));
            var open=f09Open(p,cfg,true,true,databaseObservation());var t=measuredF09(mvc,p,request(cfg,List.of(F09),aiChoice(page),openChoice(open)));
            assertEquals(1000,page.receipt().path("rows").size());assertEquals(500,open.receipt().path("pages").size());assertEquals(12,open.calls());
            assertF09Evidence(p,t,page,open,500);var ordered=f09Evidence(t,rule(t.rules(),F09));
            for(int i=0;i<50;i++){assertEquals(i+1,ordered.get(i*2).path("ordinal").asInt());assertEquals(500-i,ordered.get(i*2+1).path("ordinal").asInt());}
            f09Timing("standalone",page,open,0,0,100,t);
            // Eligible 51st original pair is omitted, not a lawful compact leaf or persisted evidence.
            var gsrc=oneSource(t.plan(),AI_SOURCE);var osrc=oneSource(t.plan(),"OPENSEO");
            for(var leaf:List.of(Map.entry(F09_PAGE,51),Map.entry(F09_OPEN,450))){
                var empty=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6al_pair_rows(?::jsonb,?::jsonb,?::timestamptz,?::timestamptz,?::timestamptz,30,?::text,?::int)::text",String.class,
                    page.receipt().toString(),open.receipt().toString(),gsrc.path("importedAt").asText(),osrc.path("importedAt").asText(),t.plan().path("createdAt").asText(),leaf.getKey(),leaf.getValue())));
                assertEquals(0,empty.path("matched").asInt());assertEquals(0,empty.path("rows").size());
            }
            var pending=plan(mvc,p,request(cfg,List.of(F09),aiChoice(page),openChoice(open)));UUID raw=UUID.randomUUID();
            var denied=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                db.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",
                    ws,p,raw,uuid(pending,"planId"),OWNER,pending.path("planHash").asText(),key(),"0".repeat(64));
                db.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,?,?,?,?,?)",
                    ws,p,raw,UUID.randomUUID(),AI_SOURCE,page.id(),page.receipt().path("normalizedSha256").asText(),F09_PAGE,51);return true;
            }));
            assertEquals("P0001",assertInstanceOf(SQLException.class,denied.getMostSpecificCause()).getSQLState());
            assertEquals(0,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE project_id=? AND id=?",Integer.class,p,raw)));

        }
    }
    @Test void denseF09WithLegacy164PhysicalRefsAndSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(true));var open=f09Open(p,cfg,true,true,databaseObservation());
            var t=measuredF09(mvc,p,request(cfg,List.of(F09,"M-X7","A-16","M-33"),aiChoice(page),openChoice(open)));
            assertF09Evidence(p,t,page,open,500);
            var m=rule(t.rules(),"M-X7");assertEquals("PARTIAL",m.path("verdict").asText());assertEquals(60,m.path("matchedEvidenceCount").asInt());
            var h=rule(t.rules(),"M-33");assertEquals("FAIL",h.path("verdict").asText());assertEquals(2,h.path("matchedEvidenceCount").asInt());
            var a=rule(t.rules(),"A-16");assertEquals("PARTIAL",a.path("verdict").asText());assertEquals(2,a.path("evidenceIds").size());
            assertEquals(Set.of("PAGE","ISSUE"),new HashSet<>(f09Evidence(t,h).stream().map(e->e.path("kind").asText()).toList()));
            assertEquals(Set.of("SUMMARY","CRAWL"),new HashSet<>(f09Evidence(t,a).stream().map(e->e.path("kind").asText()).toList()));
            assertTrue(f09Evidence(t,m).stream().allMatch(e->"PAGE".equals(e.path("kind").asText())&&AI_SOURCE.equals(e.path("source").asText())));
            assertTrue(f09Evidence(t,h).stream().anyMatch(e->"PAGE".equals(e.path("kind").asText())&&e.path("ordinal").asInt()==500));
            var union=new HashSet<String>();for(var row:List.of(m,h,a,rule(t.rules(),F09)))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(164,union.size());f09Timing("legacy",page,open,0,0,164,t);
        }
    }
    @Test void denseF09V034ProjectionWithV075SharedMember416PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> selected=new ArrayList<>();
            var feature=featureOriginal(mvc,p,cfg,"joint","v077-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v077-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,obs);
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var t=measuredF09(mvc,p,request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15"),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature)));
            assertEquals(5,t.plan().path("sources").size());assertEquals(6,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,F09_REV,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09)))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(416,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            f09Timing("shared-v075-query",page,open,10,bytes,416,t);assertFeatureRollingQuota(mvc,obs);
        }
    }
    @Test void f09SparseActualDuplicateNoDataProjectionAndRedactedCorruptOriginal()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);var end=LocalDate.now(ZoneId.of("America/Los_Angeles")).minusDays(2);
            var page=f09Page(mvc,p,cfg,F09NativeFixture.SMALL);var open=f09Open(p,cfg,false,true,databaseObservation());
            var t=measuredF09(mvc,p,request(cfg,List.of(F09),aiChoice(page),openChoice(open)));
            assertF09Evidence(p,t,page,open,2);
            assertEquals(List.of(1,2,4,1),f09Evidence(t,rule(t.rules(),F09)).stream().map(x->x.path("ordinal").asInt()).toList());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            for(var choices:List.of(List.of(q),List.of(q,aiChoice(page)),List.of(q,openChoice(open)))){
                var absent=measuredF09(mvc,p,request(cfg,List.of(F09,"N-01"),choices.toArray(Choice[]::new)));
                var missing=new ArrayList<String>();if(!choices.contains(aiChoice(page)))missing.add("OWNER_SELECTED_GSC_PAGE_REPORT");if(!choices.contains(openChoice(open)))missing.add("OWNER_SELECTED_OPENSEO_AUDIT");
                assertF09Rule(absent.rules(),"OWNER_SELECTED_F09_SOURCES_REQUIRED",0,missing.toArray(String[]::new));assertEquals(100,absent.evidence().path("total").asInt());
            }
            for(String scenario:List.of("scope","not-final","current","stale","no-pair")){
                boolean scope=scenario.equals("scope"),current=scenario.equals("current"),stale=scenario.equals("stale");
                String raw=scope?"URL,Clicks,Impressions,CTR\nhttps://example.com/f09/one,0,1,0%\n"
                    :scenario.equals("no-pair")?F09NativeFixture.HEAD+"https://example.com/f09/unmatched,1,1,100%,4\n":F09NativeFixture.SMALL;
                var source=aiPageImport(mvc,p,cfg,raw,scope?"GENERATIVE_AI":"OVERALL","WEB",!scenario.equals("not-final"),current?LocalDate.now(ZoneId.of("America/Los_Angeles")):stale?end.minusDays(31):end);
                var no=measuredF09(mvc,p,request(cfg,List.of(F09),aiChoice(source),openChoice(open)));
                String reason=switch(scenario){case "scope"->"F09_GSC_SCOPE_INCOMPATIBLE";case "not-final","current"->"F09_GSC_PERIOD_NOT_DECLARED_COMPLETE";case "stale"->"F09_FRESH_SOURCES_REQUIRED";default->"NO_RETAINED_F09_PAGE_PAIR";};
                String missing=switch(scenario){case "scope"->"GSC_WEB_OVERALL_PAGE_SCOPE";case "not-final","current"->"COMPLETE_OWNER_DECLARED_GSC_PERIOD";case "stale"->"FRESH_GSC_PAGE_REPORT";default->"RETAINED_F09_PAGE_PAIRS";};
                assertF09Rule(no.rules(),reason,0,missing);assertEquals(0,no.evidence().path("total").asInt());
            }
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            for(var bad:List.of(request(cfg,List.of(F09),aiChoice(page)),request(cfg,List.of(F09),openChoice(open)),request(cfg,List.of(F09),aiChoice(page),openChoice(open),q),request(cfg,List.of(F09),aiChoice(page),new Choice("OPENSEO",page.id()))))
                error(writeStored(mvc,plans,ws,OWNER,bad,null,true),400,null);
            error(writeStored(mvc,plans,ws,VIEWER,request(cfg,List.of(F09),aiChoice(page),openChoice(open)),null,true),403,null);
            int planCount=count(ws,"s6_stored_plan"),runCount=count(ws,"s6_stored_run"),evidenceCount=count(ws,"s6_stored_evidence");
            var full=request(cfg,List.of(F09,"N-01"),q,aiChoice(page),openChoice(open));
            for(var missing:List.of(request(cfg,List.of(F09,"N-01"),q,aiChoice(page),new Choice("OPENSEO",UUID.randomUUID())),
                    request(cfg,List.of(F09,"N-01"),q,new Choice(AI_SOURCE,UUID.randomUUID()),openChoice(open))))
                error(writeStored(mvc,plans,ws,OWNER,missing,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws2,OWNER,request(cfg,List.of(F09),aiChoice(page),openChoice(open)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(planCount,count(ws,"s6_stored_plan"));assertEquals(runCount,count(ws,"s6_stored_run"));assertEquals(evidenceCount,count(ws,"s6_stored_evidence"));
            var mixed=measuredF09(mvc,p,full);var pending=plan(mvc,p,full);String detail=runPath(p,mixed.run());
            // Reseal the normalized digest of a claimed native result while corrupting the exact original response evidence.
            var changed=(ObjectNode)open.receipt().deepCopy();((ObjectNode)changed.path("sources").get(0)).put("rawResponseSha256","0".repeat(64));
            int before=count(ws,"s6_stored_plan"),beforeRuns=count(ws,"s6_stored_run"),beforeEvidence=count(ws,"s6_stored_evidence");
            replaceDisposableF09Open(p,open.id(),changed.toString(),null);
            try{
                error(writeStored(mvc,plans,ws,OWNER,full,null,true),500,"INVALID_STORED_SOURCE");
                for(String url:List.of(planPath(p,mixed.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                assertEquals(before,count(ws,"s6_stored_plan"));assertEquals(beforeRuns,count(ws,"s6_stored_run"));assertEquals(beforeEvidence,count(ws,"s6_stored_evidence"));
            }finally{replaceDisposableF09Open(p,open.id(),open.receipt().toString(),open.digest());}
            assertEquals(mixed.run(),success(getStored(mvc,detail,ws,VIEWER),200));assertEquals(mixed.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            // PAGE is explicit but projected away from old N01 and F09 has no OPENSEO counterpart.
            var absentBody=request(cfg,List.of(F09,"N-01"),q,aiChoice(page));
            var absent=measuredF09(mvc,p,absentBody);assertF09Rule(absent.rules(),"OWNER_SELECTED_F09_SOURCES_REQUIRED",0,"OWNER_SELECTED_OPENSEO_AUDIT");
            var changedPage=(ObjectNode)page.receipt().deepCopy();((ObjectNode)changedPage.path("rows").get(0)).put("impressions",2);
            replaceDisposableAiPage(p,page.id(),changedPage.toString());
            try{
                error(writeStored(mvc,plans,ws,OWNER,absentBody,null,true),500,"INVALID_STORED_SOURCE");
                error(getStored(mvc,runPath(p,absent.run()),ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(getStored(mvc,detail+"/evidence",ws,VIEWER),500,"INVALID_STORED_SOURCE");
            }finally{replaceDisposableAiPage(p,page.id(),page.receipt().toString());}
            assertEquals(absent.evidence(),success(getStored(mvc,runPath(p,absent.run())+"/evidence",ws,VIEWER),200));
            rotate(p);UUID current=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,plans,ws,OWNER,request(current,List.of(F09),aiChoice(page),openChoice(open)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(mixed.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
        }
    }
    private void replaceDisposableF09Open(UUID project,UUID id,String replacement,String digest)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);
            try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");
                try(PreparedStatement scope=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){scope.setString(1,ws.toString());scope.execute();}
                st.execute("ALTER TABLE s3_openseo_result DISABLE TRIGGER USER");
                try(PreparedStatement change=conn.prepareStatement("""
                    UPDATE s3_openseo_result SET receipt=?::jsonb,normalized_sha256=coalesce(?,encode(sha256(convert_to(jsonb_build_object('bindingSha256',binding_sha256,'receipt',?::jsonb,'authorizesMetricPass',false)::text,'UTF8')),'hex'))
                    WHERE workspace_id=? AND project_id=? AND import_id=?
                    """)){
                    change.setString(1,replacement);change.setString(2,digest);change.setString(3,replacement);change.setObject(4,ws);change.setObject(5,project);change.setObject(6,id);assertEquals(1,change.executeUpdate());
                }
                st.execute("ALTER TABLE s3_openseo_result ENABLE TRIGGER USER");conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }

    // Disposable native PAGE original only. Restore in finally; trigger enabled before commit.
    private void replaceDisposableAiPage(UUID p,UUID id,String replacement)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);
            try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");
                try(PreparedStatement scope=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){
                    scope.setString(1,ws.toString());scope.execute();
                }
                st.execute("ALTER TABLE s3_gsc_page_preview DISABLE TRIGGER USER");
                try(PreparedStatement change=conn.prepareStatement(
                    "UPDATE s3_gsc_page_preview pr SET receipt=?::jsonb FROM s3_gsc_page_import i WHERE (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) AND i.workspace_id=? AND i.project_id=? AND i.id=?")){
                    change.setString(1,replacement);change.setObject(2,ws);change.setObject(3,p);change.setObject(4,id);
                    assertEquals(1,change.executeUpdate());
                }
                st.execute("ALTER TABLE s3_gsc_page_preview ENABLE TRIGGER USER");
                conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }
    private String featureReceiptText(UUID p,UUID id){
        return scoped(ws,()->db.queryForObject("SELECT pr.receipt::text FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.workspace_id=? AND i.project_id=? AND i.id=?",String.class,ws,p,id));
    }
    private long sourceBytes(UUID p){return scoped(ws,()->db.queryForObject(
        "SELECT COALESCE(sum(octet_length(pr.receipt::text)),0)::bigint FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.workspace_id=? AND i.project_id=?",Long.class,ws,p));}
    private static long elapsed(long start){return TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);}
    private void createProject(UUID project,UUID config){scoped(ws,()->{
        db.update("INSERT INTO s1_project(workspace_id,id,name) VALUES(?,?,'SERP corpus synthetic')",ws,project);
        db.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,1,'{\"siteUrl\":\"https://example.com/\"}')",ws,project,config);
        db.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",config,ws,project);return true;
    });}
    private void rotate(UUID p){scoped(ws,()->{
        UUID next=UUID.randomUUID();
        db.update("INSERT INTO s1_config(workspace_id,project_id,id,version,payload) VALUES(?,?,?,2,'{\"siteUrl\":\"https://example.org/\"}')",ws,p,next);
        db.update("UPDATE s1_project SET current_config_id=? WHERE workspace_id=? AND id=?",next,ws,p);return true;
    });}
    private static String key(){return UUID.randomUUID().toString();}
    private <T>T scoped(UUID w,Supplier<T> action){return tx.execute(t->{db.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,w.toString());return action.get();});}
    private int count(UUID w,String table){return scoped(w,()->db.queryForObject("SELECT count(*)::int FROM "+table,Integer.class));}
    private void provision(UUID workspace,String actor,String role)throws Exception{var pre=read("preprovision.sql").replace(" :'workspace_id'"," '"+workspace+"'").replace(" :'principal'"," '"+actor+"'").replace(" :'role'"," '"+role+"'").replace(" :'workspace_name'"," 'SERP fixture'").replace("\\gset",";");execute(migrator,pre);}
    private static String read(String name)throws Exception{return Files.readString(Path.of("..","infra","staging",name)).replaceAll("(?m)^\\\\set[^\n]*\n","");}
    private static PGSimpleDataSource source(String url,String u,String pw){var ds=new PGSimpleDataSource();ds.setURL(url);ds.setUser(u);ds.setPassword(pw);return ds;}
    private static void execute(DataSource ds,String sql)throws SQLException{try(Connection c=ds.getConnection();Statement s=c.createStatement()){s.execute(sql);}}
    private MeasuredFeatureRun measuredS17(MockMvc mvc,UUID project,JsonNode request)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,project,request);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(project,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,project,plan,key());long launchMs=elapsed(start);
        String detail=runPath(project,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(CrawlSeoCompletionNativeFixture.REVISION,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V078 measured operation including secured launch commit must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertS17Rule(MeasuredFeatureRun t,String reason,CrawlSeoCompletionNativeFixture.Original original,String... extra){
        var r=rule(t.rules(),"S-17");boolean positive=reason.equals("RETAINED_CRAWLSEO_COMPLETION");
        fields(r,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(positive?"PARTIAL":"NO_DATA",r.path("verdict").asText());assertFalse(r.path("complete").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));var missing=new TreeSet<>(CrawlSeoCompletionNativeFixture.MISSING);Collections.addAll(missing,extra);
        assertEquals(List.copyOf(missing),strings(r.path("missingSources")));assertEquals(positive?1:0,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());
        assertEquals(positive?1:0,r.path("evidenceIds").size());if(!positive)return r;
        var ev=f09Evidence(t,r).getFirst();fields(ev,"evidenceId","source","importId","normalizedSha256","kind","ordinal","crawlSeoCompletion");
        assertEquals("CRAWLSEO_COMPLETION",ev.path("kind").asText());assertEquals("CRAWLSEO",ev.path("source").asText());assertTrue(ev.path("ordinal").isNull());
        assertEquals(original.id().toString(),ev.path("importId").asText());assertEquals(original.digest(),ev.path("normalizedSha256").asText());
        var typed=ev.path("crawlSeoCompletion");fields(typed,"crawlStartedAt","crawlFinishedAt","durationSeconds","pagesFound");
        var formatter=new java.time.format.DateTimeFormatterBuilder().appendInstant(6).toFormatter();
        assertEquals(formatter.format(original.result().crawlStartedAt()),typed.path("crawlStartedAt").asText());assertEquals(formatter.format(original.result().crawlFinishedAt()),typed.path("crawlFinishedAt").asText());
        var duration=Duration.between(original.result().crawlStartedAt(),original.result().crawlFinishedAt());
        var seconds=java.math.BigDecimal.valueOf(duration.getSeconds()).add(java.math.BigDecimal.valueOf(duration.getNano(),9)).setScale(6,java.math.RoundingMode.UNNECESSARY);
        assertEquals(seconds.toPlainString(),typed.path("durationSeconds").asText());assertTrue(typed.path("pagesFound").isIntegralNumber());assertEquals(original.result().pagesFound(),typed.path("pagesFound").asLong());
        var source=oneSource(t.plan(),"CRAWLSEO");assertEquals("FRESH",source.path("freshness").asText());assertEquals("CRAWL_FINISHED",source.path("ageBasis").asText());
        assertEquals(original.result().crawlFinishedAt(),Instant.parse(source.path("observationAt").asText()));assertEquals(original.digest(),source.path("normalizedSha256").asText());
        assertFalse(typed.toString().contains("crawl1"));assertFalse(typed.toString().contains("site1"));assertFalse(typed.toString().contains(original.digest()));assertFalse(typed.toString().contains("http"));
        assertEquals(1,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND run_id=? AND source='CRAWLSEO' AND kind='CRAWLSEO_COMPLETION' AND ordinal IS NULL",Integer.class,ws,uuid(t.run(),"runId"))));
        return r;
    }
    @Test void s17ActualTlsHistoryWithExactMicrosZeroCoverageAndReleasedLegacyRetained()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant finish=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var complete=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,finish,finish,0,0,0);
            var historical=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,Instant.parse("1969-12-31T23:59:59.999999Z"),finish,Integer.MAX_VALUE,3,7);
            var staleFinish=finish.minus(31,ChronoUnit.DAYS);var stale=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,staleFinish.minusSeconds(17),staleFinish,2,2,2);
            var leap=Instant.parse("0000-02-29T00:00:00.123456Z");var ancient=CrawlSeoCompletionNativeFixture.createAncient(db,tm,json,ws,p,cfg,OWNER,leap.minusSeconds(1),leap);
            var apparentFuture=Instant.parse("-3000-01-01T00:00:00.123456Z");var bc=CrawlSeoCompletionNativeFixture.createAncient(db,tm,json,ws,p,cfg,OWNER,apparentFuture.minusSeconds(1),apparentFuture);
            for(var item:List.of(ancient,bc)){
                var t=measuredS17(mvc,p,request(cfg,List.of("S-17","A-16"),new Choice("CRAWLSEO",item)));
                assertS17Rule(t,"S17_FRESH_CRAWLSEO_REQUIRED",null,"FRESH_CRAWLSEO_COMPLETION");
                var snap=oneSource(t.plan(),"CRAWLSEO");assertEquals("STALE",snap.path("freshness").asText());
                assertEquals(item.equals(ancient)?"0001-02-29T00:00:00.123456Z":"3001-01-01T00:00:00.123456Z",snap.path("observationAt").asText());
                assertTrue(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).noneMatch(e->e.path("kind").asText().equals("CRAWLSEO_COMPLETION")));
            }
            assertEquals("COMPLETE_VISIBLE_ISSUE_LIST",complete.result().coverage().name());assertEquals("PARTIAL_INCONSISTENT_COUNTS",historical.result().coverage().name());
            for(var original:List.of(complete,historical)){
                var t=measuredS17(mvc,p,request(cfg,List.of("S-17"),new Choice("CRAWLSEO",original.id())));assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",original);assertEquals(1,t.evidence().path("total").asInt());
            }
            var mixed=measuredS17(mvc,p,request(cfg,List.of("S-17","A-16","M-77"),new Choice("CRAWLSEO",complete.id())));assertS17Rule(mixed,"RETAINED_CRAWLSEO_COMPLETION",complete);
            assertEquals("PARTIAL",rule(mixed.rules(),"A-16").path("verdict").asText());assertEquals("NO_DATA",rule(mixed.rules(),"M-77").path("verdict").asText());
            assertEquals(Set.of("CRAWL","CRAWLSEO_COMPLETION"),new HashSet<>(java.util.stream.StreamSupport.stream(mixed.evidence().path("items").spliterator(),false).map(e->e.path("kind").asText()).toList()));
            var no=measuredS17(mvc,p,request(cfg,List.of("S-17"),new Choice("CRAWLSEO",stale.id())));assertS17Rule(no,"S17_FRESH_CRAWLSEO_REQUIRED",null,"FRESH_CRAWLSEO_COMPLETION");assertEquals(0,no.evidence().path("total").asInt());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var absent=measuredS17(mvc,p,request(cfg,List.of("N-01","S-17"),q));assertS17Rule(absent,"OWNER_SELECTED_CRAWLSEO_IMPORT_REQUIRED",null,"OWNER_SELECTED_CRAWLSEO_IMPORT");assertEquals(100,absent.evidence().path("total").asInt());
            var projected=measuredS17(mvc,p,request(cfg,List.of("N-01","S-17"),q,new Choice("CRAWLSEO",complete.id())));assertS17Rule(projected,"RETAINED_CRAWLSEO_COMPLETION",complete);assertEquals(101,projected.evidence().path("total").asInt());
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("S-17"),q),null,true),400,null);
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("S-17"),q,new Choice("CRAWLSEO",complete.id())),null,true),400,null);
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-01","S-17"),q,new Choice("CRAWLSEO",UUID.randomUUID())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws2,OWNER,request(cfg,List.of("S-17"),new Choice("CRAWLSEO",complete.id())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,VIEWER,request(cfg,List.of("S-17"),new Choice("CRAWLSEO",complete.id())),null,true),403,null);
            // Corrupt the explicitly selected but projected-away original intent, not the typed scalar or common receipt digest.
            var body=request(cfg,List.of("N-01","S-17"),q,new Choice("CRAWLSEO",complete.id()));var pending=plan(mvc,p,body);
            int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");String detail=runPath(p,projected.run());
            String originalPath="/api/v1/sites/site1/crawls/crawl1/issues?limit=500";replaceDisposableCrawlIntent(complete.id(),originalPath.replace("crawl1","other"));
            try{
                error(writeStored(mvc,plans,ws,OWNER,body,null,true),500,"INVALID_STORED_SOURCE");
                for(String u:List.of(planPath(p,projected.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,u,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
            }finally{replaceDisposableCrawlIntent(complete.id(),originalPath);}
            assertEquals(projected.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            rotate(p);UUID current=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,plans,ws,OWNER,request(current,List.of("S-17"),new Choice("CRAWLSEO",complete.id())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(projected.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            assertEquals(5,count(ws,"s3_crawlseo_import"));assertEquals(5,count(ws,"s3_crawlseo_intent"));assertEquals(20,count(ws,"s3_crawlseo_event"));
        }
    }
    private void replaceDisposableCrawlIntent(UUID id,String endpoint)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");try(PreparedStatement p=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){p.setString(1,ws.toString());p.execute();}
                st.execute("ALTER TABLE s3_crawlseo_intent DISABLE TRIGGER USER");
                try(PreparedStatement q=conn.prepareStatement("UPDATE s3_crawlseo_intent SET endpoint_path=? WHERE workspace_id=? AND project_id=? AND import_id=?")){q.setString(1,endpoint);q.setObject(2,ws);q.setObject(3,p);q.setObject(4,id);assertEquals(1,q.executeUpdate());}
                st.execute("ALTER TABLE s3_crawlseo_intent ENABLE TRIGGER USER");conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }
    @Test void denseS17WithExactV077SharedCorpus417PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> selected=new ArrayList<>();
            var feature=featureOriginal(mvc,p,cfg,"joint","v078-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v078-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,obs);
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var completed=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var crawl=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed.minusSeconds(120).minusNanos(7_000),completed,777,500,500);
            var t=measuredS17(mvc,p,request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15","S-17"),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature),new Choice("CRAWLSEO",crawl.id())));
            assertEquals(6,t.plan().path("sources").size());assertEquals(7,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,CrawlSeoCompletionNativeFixture.REVISION,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var s17=assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",crawl);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09),s17))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(417,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            assertEquals(500,crawl.result().issues().size());assertEquals(1,crawl.dials());
            assertEquals(1,count(ws,"s3_crawlseo_import"));
            var projected=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6am_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(5,projected.size());assertFalse(projected.toString().contains(crawl.id().toString()));
            f09Timing("s17-shared-v077-query",page,open,10,bytes,417,t);
            System.out.printf(Locale.ROOT,"S17 native fixture physicalRefs=417 crawlRows=%d crawlRawBytes=%d crawlDials=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",crawl.result().issues().size(),crawl.rawBytes(),crawl.dials(),t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            assertFeatureRollingQuota(mvc,obs);
        }
    }
    private MeasuredFeatureRun measuredS07(MockMvc mvc,UUID project,JsonNode request)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,project,request);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(project,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,project,plan,key());long launchMs=elapsed(start);
        String detail=runPath(project,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(LighthouseReportInventoryNativeFixture.REVISION,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V079 measured operation including secured launch commit must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertS07Rule(MeasuredFeatureRun t,String reason,LighthouseReportInventoryNativeFixture.Saved original,String... extra){
        var r=rule(t.rules(),"S-07");boolean positive=reason.equals(LighthouseReportInventoryNativeFixture.POS);
        fields(r,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(positive?"PARTIAL":"NO_DATA",r.path("verdict").asText());assertFalse(r.path("complete").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));var missing=new TreeSet<>(LighthouseReportInventoryNativeFixture.MISSING);Collections.addAll(missing,extra);
        assertEquals(List.copyOf(missing),strings(r.path("missingSources")));assertEquals(positive?1:0,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());
        assertEquals(positive?1:0,r.path("evidenceIds").size());if(!positive)return r;
        String id=r.path("evidenceIds").get(0).asText();var ev=java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).filter(x->x.path("evidenceId").asText().equals(id)).findFirst().orElseThrow();
        fields(ev,"evidenceId","source","kind","importId","normalizedSha256","ordinal","sourceTrust","lighthouseReportMeta");
        assertEquals("LIGHTHOUSE_REPORT_META",ev.path("kind").asText());assertEquals("LIGHTHOUSE_REPORT",ev.path("source").asText());assertTrue(ev.path("ordinal").isNull());assertEquals("OWNER_UPLOADED_UNVERIFIED",ev.path("sourceTrust").asText());
        var receipt=original.receipt();assertEquals(original.id().toString(),ev.path("importId").asText());assertEquals(receipt.normalizedSha256(),ev.path("normalizedSha256").asText());
        var typed=ev.path("lighthouseReportMeta");fields(typed,"declaredOrigin","lighthouseVersion","observedAt","formFactor","configuredViewport","auditStates");
        assertEquals(receipt.declaredOrigin().name(),typed.path("declaredOrigin").asText());assertEquals("12.8.2",typed.path("lighthouseVersion").asText());assertEquals(new java.time.format.DateTimeFormatterBuilder().appendInstant(6).toFormatter().format(receipt.observedAt()),typed.path("observedAt").asText());assertEquals(receipt.formFactor(),typed.path("formFactor").asText());assertEquals(json.valueToTree(receipt.configuredViewport()),typed.path("configuredViewport"));assertEquals(3,typed.path("auditStates").size());
        for(int i=0;i<3;i++){var audit=typed.path("auditStates").get(i);fields(audit,"auditKind","state");assertEquals(receipt.audits().get(i).auditKind().name(),audit.path("auditKind").asText());assertEquals(receipt.audits().get(i).state().name(),audit.path("state").asText());}
        assertFalse(typed.toString().contains(receipt.normalizedSha256()));assertFalse(typed.toString().contains(receipt.rawFileSha256()));assertFalse(typed.toString().contains(receipt.pageUrlSha256()));assertFalse(typed.toString().contains("http"));
        var source=oneSource(t.plan(),"LIGHTHOUSE_REPORT");assertEquals("FRESH",source.path("freshness").asText());assertEquals(receipt.normalizedSha256(),source.path("normalizedSha256").asText());assertEquals(receipt.rawFileSha256(),source.path("rawFileSha256").asText());assertEquals(receipt.pageUrlSha256(),source.path("pageUrlSha256").asText());
        assertEquals(1,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND run_id=? AND source='LIGHTHOUSE_REPORT' AND kind='LIGHTHOUSE_REPORT_META' AND ordinal IS NULL",Integer.class,ws,uuid(t.run(),"runId"))));
        return r;
    }
    @Test void denseS07WithExactV078SharedCorpus418PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation();List<Selection> selected=new ArrayList<>();
            var feature=featureOriginal(mvc,p,cfg,"joint","v079-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v079-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,obs);
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var completed=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var crawl=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed.minusSeconds(120).minusNanos(7_000),completed,777,500,500);
            var lh=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredAll(),500);
            var t=measuredS07(mvc,p,request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15","S-17","S-07"),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature),new Choice("CRAWLSEO",crawl.id()),new Choice("LIGHTHOUSE_REPORT",lh.id())));
            assertEquals(7,t.plan().path("sources").size());assertEquals(8,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,LighthouseReportInventoryNativeFixture.REVISION,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var s17=assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",crawl);
            var s07=assertS07Rule(t,LighthouseReportInventoryNativeFixture.POS,lh);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09),s17,s07))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(418,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            assertEquals(500,crawl.result().issues().size());assertEquals(1,crawl.dials());
            assertEquals(1,count(ws,"s3_crawlseo_import"));
            var projected=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(6,projected.size());assertTrue(projected.toString().contains(crawl.id().toString()));assertFalse(projected.toString().contains(lh.id().toString()));
            var inner=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6am_residual_sources('stored-import-evaluator-v36',s6an_residual_rules(evaluator_revision,rule_ids),s6an_residual_sources(evaluator_revision,rule_ids,sources))::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));assertEquals(5,inner.size());assertFalse(inner.toString().contains(crawl.id().toString()));
            f09Timing("s07-shared-v078-query",page,open,10,bytes,418,t);
            assertEquals(1,count(ws,"s3_lighthouse_report_import"));
            assertEquals(300,lh.receipt().audits().stream().mapToInt(x->x.retainedItemCount()).sum());
            long lhReceiptBytes=scoped(ws,()->db.queryForObject("SELECT pg_column_size(receipt)::bigint FROM s3_lighthouse_report_preview WHERE id=?",Long.class,lh.previewId()));
            System.out.printf(Locale.ROOT,"S07 native fixture physicalRefs=418 lighthouseReported=1500 lighthouseRetained=300 lighthouseRawBytes=%d lighthouseReceiptBytes=%d crawlRows=%d crawlRawBytes=%d crawlDials=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",lh.rawBytes(),lhReceiptBytes,crawl.result().issues().size(),crawl.rawBytes(),crawl.dials(),t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            assertFeatureRollingQuota(mvc,obs);
        }
    }
    @Test void s07ActualOwnerNativeReportInventoryOldLighthouseAndProjectedIntegrity()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var psi=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,obs,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredOne(),0);
            var open=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,obs,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.OPENSEO_NATIVE_EXPORT,LighthouseReportInventoryNativeFixture.measuredAll(),500);
            var nativeLocal=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,obs,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.NATIVE_LOCAL,LighthouseReportInventoryNativeFixture.measuredAll(),0);
            var unavailable=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,obs,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,new ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.State[]{ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.State.MISSING,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.State.UNAVAILABLE,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.State.MISSING},0);
            var stale=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,obs.minus(31,ChronoUnit.DAYS),ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.NATIVE_LOCAL,LighthouseReportInventoryNativeFixture.measuredAll(),0);
            var first=measuredS07(mvc,p,request(cfg,List.of("S-07","S-04"),new Choice("LIGHTHOUSE_REPORT",psi.id())));
            assertS07Rule(first,LighthouseReportInventoryNativeFixture.POS,psi);assertEquals("NO_DATA",rule(first.rules(),"S-04").path("verdict").asText());assertEquals(1,first.evidence().path("total").asInt());
            var mixed=measuredS07(mvc,p,request(cfg,List.of("S-07","S-04","M-13","M-14","M-17"),new Choice("LIGHTHOUSE_REPORT",open.id())));
            var meta=assertS07Rule(mixed,LighthouseReportInventoryNativeFixture.POS,open);assertEquals(304,mixed.evidence().path("total").asInt());
            var union=new HashSet<String>();for(var r:List.of("S-04","M-13","M-14","M-17")){var row=rule(mixed.rules(),r);assertEquals("PARTIAL",row.path("verdict").asText());assertEquals(r.equals("S-04")?3:100,row.path("matchedEvidenceCount").asInt());assertFalse(row.path("complete").asBoolean());for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));}assertTrue(union.add(strings(meta.path("evidenceIds")).getFirst()));assertEquals(304,union.size());
            var local=measuredS07(mvc,p,request(cfg,List.of("S-07","S-04"),new Choice("LIGHTHOUSE_REPORT",nativeLocal.id())));assertS07Rule(local,"S07_OWNER_DECLARED_PROVIDER_ORIGIN_REQUIRED",null,"OWNER_DECLARED_OPENSEO_OR_PSI_LIGHTHOUSE_REPORT");assertEquals("PARTIAL",rule(local.rules(),"S-04").path("verdict").asText());assertEquals(3,local.evidence().path("total").asInt());
            var none=measuredS07(mvc,p,request(cfg,List.of("S-07"),new Choice("LIGHTHOUSE_REPORT",unavailable.id())));assertS07Rule(none,"S07_MEASURED_DIAGNOSTIC_REQUIRED",null,"MEASURED_LIGHTHOUSE_DIAGNOSTIC");assertEquals(0,none.evidence().path("total").asInt());
            var old=measuredS07(mvc,p,request(cfg,List.of("S-07"),new Choice("LIGHTHOUSE_REPORT",stale.id())));assertS07Rule(old,"S07_FRESH_LIGHTHOUSE_REPORT_REQUIRED",null,"FRESH_LIGHTHOUSE_REPORT");assertEquals(0,old.evidence().path("total").asInt());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var absent=measuredS07(mvc,p,request(cfg,List.of("N-01","S-07"),q));assertS07Rule(absent,"OWNER_SELECTED_S07_LIGHTHOUSE_REPORT_REQUIRED",null,"OWNER_SELECTED_LIGHTHOUSE_REPORT");assertEquals(100,absent.evidence().path("total").asInt());
            var projected=measuredS07(mvc,p,request(cfg,List.of("N-01","S-07"),q,new Choice("LIGHTHOUSE_REPORT",psi.id())));assertS07Rule(projected,LighthouseReportInventoryNativeFixture.POS,psi);assertEquals(101,projected.evidence().path("total").asInt());
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-01","S-07"),q,new Choice("LIGHTHOUSE_REPORT",UUID.randomUUID())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("S-07"),new Choice("LIGHTHOUSE_REPORT",psi.previewId())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            var pending=plan(mvc,p,request(cfg,List.of("N-01","S-07"),q,new Choice("LIGHTHOUSE_REPORT",psi.id())));String detail=runPath(p,projected.run());
            String originalHash=scoped(ws,()->db.queryForObject("SELECT request_sha256 FROM s3_lighthouse_report_import WHERE id=?",String.class,psi.id()));
            int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");
            replaceDisposableLighthouseRequest(psi.id(),"a".repeat(64));
            try{
                error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("N-01","S-07"),q,new Choice("LIGHTHOUSE_REPORT",psi.id())),null,true),500,"INVALID_STORED_SOURCE");
                for(String path:List.of(planPath(p,projected.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,path,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
            }finally{replaceDisposableLighthouseRequest(psi.id(),originalHash);}
            assertEquals(projected.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            rotate(p);UUID next=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,plans,ws,OWNER,request(next,List.of("S-07"),new Choice("LIGHTHOUSE_REPORT",psi.id())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(projected.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));assertEquals(5,count(ws,"s3_lighthouse_report_import"));assertEquals(5,count(ws,"s3_lighthouse_report_preview"));
        }
    }
    private void replaceDisposableLighthouseRequest(UUID id,String requestHash)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");try(PreparedStatement p=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){p.setString(1,ws.toString());p.execute();}
                st.execute("ALTER TABLE s3_lighthouse_report_import DISABLE TRIGGER USER");
                try(PreparedStatement p=conn.prepareStatement("UPDATE s3_lighthouse_report_import SET request_sha256=? WHERE id=?")){p.setString(1,requestHash);p.setObject(2,id);assertEquals(1,p.executeUpdate());}
                st.execute("ALTER TABLE s3_lighthouse_report_import ENABLE TRIGGER USER");conn.commit();
            }catch(Throwable failure){conn.rollback();throw failure;}
        }
    }

    private static final String N09="N-09", N09_REV="stored-import-evaluator-v38", JOINT_SRC="GSC_QUERY_PAGE_DAY_CSV";
    private static final String SEED_KIND="N09_GSC_SEED", QUERY_KIND="N09_GSC_QUERY", QUESTION_KIND="N09_SERP_Q";
    private static final String N09_POS="RETAINED_N09_LITERAL_PAA_GSC_QUERY_PAIRS";
    private static final List<String> N09_MISSING=List.of("BUDGETED_PAA_EXPANSION_SELECTION","EDITORIAL_ANSWER_ACCURACY_REVIEW",
        "INDEPENDENT_GSC_SOURCE_VERIFICATION","INDEPENDENT_SERP_SOURCE_VERIFICATION","PAGE_ANSWER_CONTENT_INSPECTION",
        "REPRESENTATIVE_TOPIC_QUESTION_INVENTORY","SEMANTIC_QUESTION_DEDUPLICATION","VERIFIED_QUERY_MARKET_LANGUAGE_CONTEXT");
    private record JointOriginal(UUID id,UUID previewId,JsonNode receipt,int csvBytes,long receiptBytes){}
    private record N09Pair(int gscOrdinal,int flatOrdinal,int itemOrdinal,int questionOrdinal,long impressions){}
    private Instant previousPacificNoon(){return db.queryForObject("SELECT (((clock_timestamp() AT TIME ZONE 'America/Los_Angeles')::date-1)+time '12:00') AT TIME ZONE 'America/Los_Angeles'",java.time.OffsetDateTime.class).toInstant();}
    private static LocalDate pacific(Instant t){return t.atZone(ZoneId.of("America/Los_Angeles")).toLocalDate();}
    private static String textSha(String s){try{return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    private static String jointCsv(LocalDate day,List<String> queries){
        var b=new StringBuilder("date,query,page,country,device,clicks,impressions,ctr,position\n");
        for(int i=0;i<queries.size();i++)b.append(day).append(',').append(queries.get(i)).append(",https://example.com/fixture-n09,USA,DESKTOP,0,").append(7+i).append(",0,2\n");
        return b.toString();
    }
    private static List<String> denseQueries(String id){
        var q=new ArrayList<String>();q.add("synthetic-v075-query-"+id);
        for(int i=1;i<=50;i++)q.add("synthetic-v080-question-"+i);
        for(int i=0;i<949;i++)q.add("synthetic-v080-filler-"+i);
        assertEquals(1000,q.size());return List.copyOf(q);
    }
    private JointOriginal jointOriginal(MockMvc mvc,LocalDate end,String csv)throws Exception{return jointOriginal(mvc,ws,end,csv);}
    private JointOriginal jointOriginal(MockMvc mvc,UUID workspace,LocalDate end,String csv)throws Exception{
        byte[] raw=csv.getBytes(StandardCharsets.UTF_8);assertTrue(raw.length<=1048576);
        var body=json.createObjectNode().put("configVersionId",cfg.toString()).put("propertyType","DOMAIN").put("siteProperty","sc-domain:example.com")
            .put("expectedDomain","example.com").put("dateStart",end.minusDays(55).toString()).put("dateEnd",end.toString())
            .put("searchType","WEB").put("scope","OVERALL").put("dataStateDeclared","FINAL").put("country","USA").put("device","DESKTOP")
            .put("sourceTimeZone","America/Los_Angeles").put("grain","QUERY_PAGE_DAY_COUNTRY_DEVICE").put("confirmOnlyDeclaredFilters",true)
            .put("fileBase64",Base64.getEncoder().encodeToString(raw));
        var pr=success(writeStored(mvc,path(p,"gsc-query-page-day-import-previews"),workspace,OWNER,body,null,true),201);
        var confirm=json.createObjectNode().put("previewId",pr.path("previewId").asText()).put("previewHash",pr.path("previewHash").asText()).put("confirmOwnerUpload",true);
        var im=success(writeStored(mvc,path(p,"gsc-query-page-day-imports"),workspace,OWNER,confirm,key(),true),201);
        assertEquals(pr.path("receipt"),im.path("receipt"));assertEquals("COMMITTED",im.path("status").asText());
        assertEquals(textSha(csv),im.path("receipt").path("rawFileSha256").asText());
        long bytes=scoped(workspace,()->db.queryForObject("SELECT octet_length(receipt::text)::bigint FROM s3_gsc_joint_preview WHERE id=?",Long.class,uuid(pr,"previewId")));
        return new JointOriginal(uuid(im,"importId"),uuid(pr,"previewId"),im.path("receipt"),raw.length,bytes);
    }
    private Choice jointChoice(JointOriginal j){return new Choice(JOINT_SRC,j.id());}
    private FeatureOriginal n09Original(MockMvc mvc,String variant,String id,Instant observation)throws Exception{return n09Original(mvc,ws,variant,id,observation);}
    private FeatureOriginal n09Original(MockMvc mvc,UUID workspace,String variant,String id,Instant observation)throws Exception{
        var script=Path.of("..","scripts","synthetic_paa_gsc_question_pairs_fixture.py").toAbsolutePath().normalize();
        var process=new ProcessBuilder("python3","-B",script.toString(),"--variant",variant,"--query-id",id,"--observed-at",observation.toString())
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        byte[] data;
        try{data=process.getInputStream().readNBytes(524289);assertTrue(process.waitFor(20,TimeUnit.SECONDS));assertEquals(0,process.exitValue());assertTrue(data.length>0&&data.length<=524288);}finally{if(process.isAlive())process.destroyForcibly();}
        var raw=json.readTree(data);assertEquals(observation.toString(),raw.path("observedAt").asText());
        assertEquals(textSha("synthetic-v075-query-"+id),raw.path("querySha256").asText());
        try{
            var pr=success(mvc.perform(post(path(p,"serp-advanced-import-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",workspace.toString()).contentType("application/json").content(upload(data,cfg))).andReturn(),201);
            var confirm=json.createObjectNode().put("previewId",pr.path("previewId").asText()).put("previewHash",pr.path("previewHash").asText()).put("confirmImport",true);
            var im=success(writeStored(mvc,path(p,"serp-advanced-imports"),workspace,OWNER,confirm,key(),true),201);
            assertEquals(raw.path("nativeFileSha256"),im.path("receipt").path("nativeFileSha256"));assertEquals(raw.path("nativeFileBytes"),im.path("receipt").path("nativeFileBytes"));
            return new FeatureOriginal(new Selection(uuid(im,"importId"),im.path("receipt").path("normalizedSha256").asText()),raw,im.path("receipt"));
        }finally{Arrays.fill(data,(byte)0);}
    }
    private ObjectNode n09Policy(int seed){return json.createObjectNode().put("seedRowOrdinal",seed).put("country","USA").put("locationCode",2840).put("device","DESKTOP").put("ownerDeclaredMarketPair",true);}
    private ObjectNode n09Request(JointOriginal joint,FeatureOriginal feature){return request(cfg,List.of(N09),jointChoice(joint),featureChoice(feature)).set("n09Policy",n09Policy(1));}
    private MeasuredFeatureRun measuredN09(MockMvc mvc,UUID project,JsonNode request)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,project,request);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(project,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,project,plan,key());long launchMs=elapsed(start);
        String detail=runPath(project,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(N09_REV,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V080 secured operation including launch COMMIT must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    // Independent literal hash pair oracle using decoded original J receipt and unchanged offline S native mask, not the new evaluator.
    private List<N09Pair> expectedPairs(JointOriginal j,FeatureOriginal s,int seedOrdinal){
        var seed=j.receipt().path("rows").get(seedOrdinal-1);var eligible=new HashMap<String,JsonNode>();
        assertEquals(seed.path("querySha256"),s.raw().path("querySha256"));
        for(var row:j.receipt().path("rows"))if(row.path("date").equals(seed.path("date"))&&row.path("urlSha256").equals(seed.path("urlSha256"))&&row.path("impressions").isIntegralNumber()&&row.path("impressions").asLong()>0)
            assertNull(eligible.put(row.path("querySha256").asText(),row));
        var pairs=new ArrayList<N09Pair>();var seen=new HashSet<String>();int flat=0;
        for(var block:s.raw().path("items")){
            flat++;
            if("PEOPLE_ALSO_ASK".equals(block.path("type").asText())){
                for(var question:block.path("details").path("questions")){
                    flat++;String hash=question.path("questionSha256").asText();var row=eligible.get(hash);
                    if(row!=null&&seen.add(hash))pairs.add(new N09Pair(row.path("ordinal").asInt(),flat,block.path("itemOrdinal").asInt(),question.path("questionOrdinal").asInt(),row.path("impressions").asLong()));
                }
            }else if("AI_OVERVIEW".equals(block.path("type").asText())){
                flat+=block.path("details").path("references").size();for(var element:block.path("details").path("elements"))flat+=element.path("references").size();
            }
        }
        return List.copyOf(pairs);
    }
    private JsonNode assertN09Rule(MeasuredFeatureRun t,String reason,int matches,String... extra){
        var r=rule(t.rules(),N09);fields(r,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(matches==0?"NO_DATA":"PARTIAL",r.path("verdict").asText());assertFalse(r.path("complete").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));var missing=new TreeSet<>(N09_MISSING);Collections.addAll(missing,extra);
        assertEquals(List.copyOf(missing),strings(r.path("missingSources")));int retained=Math.min(matches,49);
        assertEquals(matches==0?0:1+2*matches,r.path("matchedEvidenceCount").asInt());assertEquals(2*(matches-retained),r.path("omittedEvidenceCount").asInt());assertEquals(matches==0?0:1+2*retained,r.path("evidenceIds").size());assertEquals(r.path("evidenceIds").size(),new HashSet<>(strings(r.path("evidenceIds"))).size());
        UUID id=uuid(t.run(),"runId");assertEquals(r.path("evidenceIds").size(),scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND run_id=? AND kind IN ('N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q')",Integer.class,ws,id)));
        return r;
    }
    private void n09Identity(JsonNode e,JsonNode source,String kind,int ordinal,String nested){
        fields(e,"evidenceId","source","kind","importId","normalizedSha256","ordinal","sourceTrust",nested);
        assertEquals(source.path("source"),e.path("source"));assertEquals(source.path("importId"),e.path("importId"));assertEquals(source.path("normalizedSha256"),e.path("normalizedSha256"));assertEquals("OWNER_UPLOADED_UNVERIFIED",e.path("sourceTrust").asText());assertEquals(kind,e.path("kind").asText());assertTrue(e.path("ordinal").isIntegralNumber());assertEquals(ordinal,e.path("ordinal").asInt());
        assertFalse(e.path(nested).toString().contains("Sha256"));assertFalse(e.path(nested).toString().contains("synthetic-"));assertFalse(e.path(nested).toString().contains("http"));
    }
    private ObjectNode jsonCount(ObjectNode o,String key,long value){return value<=Integer.MAX_VALUE?o.put(key,(int)value):o.put(key,value);}
    private JsonNode assertN09Evidence(MeasuredFeatureRun t,JointOriginal j,FeatureOriginal s,int matches,int seedOrdinal){
        var expected=expectedPairs(j,s,seedOrdinal);assertEquals(matches,expected.size());var row=assertN09Rule(t,N09_POS,matches);
        assertEquals(n09Policy(seedOrdinal),t.plan().path("n09Policy"));
        var byId=new HashMap<String,JsonNode>();t.evidence().path("items").forEach(e->assertNull(byId.put(e.path("evidenceId").asText(),e)));
        var ids=strings(row.path("evidenceIds"));var first=byId.get(ids.getFirst());var js=oneSource(t.plan(),JOINT_SRC);var ss=oneSource(t.plan(),FEATURE_SOURCE);
        n09Identity(first,js,SEED_KIND,seedOrdinal,"n09GscSeed");var seed=j.receipt().path("rows").get(seedOrdinal-1);String day=seed.path("date").asText(),at=s.raw().path("observedAt").asText();
        assertEquals(jsonCount(json.createObjectNode().put("seedRowOrdinal",seedOrdinal).put("reportDate",day).put("country","USA").put("device","DESKTOP").put("locationCode",2840).put("serpObservedAt",at),"impressions",seed.path("impressions").asLong()),first.path("n09GscSeed"));
        for(int i=0;i<Math.min(matches,49);i++){
            var q=expected.get(i);var evj=byId.get(ids.get(1+i*2));var evs=byId.get(ids.get(2+i*2));
            n09Identity(evj,js,QUERY_KIND,q.gscOrdinal(),"n09GscQuery");n09Identity(evs,ss,QUESTION_KIND,q.flatOrdinal(),"n09SerpQuestion");
            var common=json.createObjectNode().put("seedRowOrdinal",seedOrdinal).put("gscRowOrdinal",q.gscOrdinal()).put("serpFlatOrdinal",q.flatOrdinal()).put("itemOrdinal",q.itemOrdinal()).put("questionOrdinal",q.questionOrdinal()).put("reportDate",day).put("device","DESKTOP");
            assertEquals(jsonCount(common.deepCopy().put("country","USA"),"impressions",q.impressions()),evj.path("n09GscQuery"));assertEquals(common.deepCopy().put("locationCode",2840).put("observedAt",at),evs.path("n09SerpQuestion"));
        }
        assertTrue(scoped(ws,()->db.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,uuid(t.run(),"runId"))));return row;
    }
    private void n09Timing(String scenario,JointOriginal j,FeatureOriginal s,MeasuredFeatureRun t,int matches,int refs,long corpusBytes){
        assertEquals(refs,t.evidence().path("total").asInt());System.out.printf(Locale.ROOT,"N09 native fixture scenario=%s jointRows=%d csvBytes=%d jointReceiptBytes=%d nativeSerpBytes=%d maskedSerpBytes=%d nativeItems=%d retainedItems=%d paaQuestions=%d eligiblePairs=%d physicalRefs=%d corpusBytes=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",scenario,j.receipt().path("rows").size(),j.csvBytes(),j.receiptBytes(),s.raw().path("nativeFileBytes").asInt(),s.receipt().path("fileBytes").asInt(),s.raw().path("nativeItemsCount").asInt(),s.raw().path("items").size(),s.receipt().path("counts").path("paaQuestions").asInt(),matches,refs,corpusBytes,t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
    }
    @Test void denseN09Standalone99ExactNativePairsAndSixSecuredOperations()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=previousPacificNoon();var s=n09Original(mvc,"dense","v080-pure",obs);var queries=denseQueries("v080-pure");var j=jointOriginal(mvc,pacific(obs),jointCsv(pacific(obs),queries));
            assertEquals(1000,j.receipt().path("rows").size());for(int i=0;i<1000;i++)assertEquals(textSha(queries.get(i)),j.receipt().path("rows").get(i).path("querySha256").asText());
            assertEquals(50,s.receipt().path("counts").path("paaQuestions").asInt());var t=measuredN09(mvc,p,n09Request(j,s));
            assertN09Evidence(t,j,s,50,1);n09Timing("pure",j,s,t,50,99,0);
            // Valid 50th pair is omitted; both underlying refs must be refused as direct runtime writes.
            var omitted=expectedPairs(j,s,1).get(49);
            for(var leaf:List.of(Map.entry(QUERY_KIND,omitted.gscOrdinal()),Map.entry(QUESTION_KIND,omitted.flatOrdinal()))){
                var pending=plan(mvc,p,n09Request(j,s));UUID id=UUID.randomUUID();var denied=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                    rawN09Run(pending,id);rawN09Leaf(id,leaf.getKey().equals(QUERY_KIND)?JOINT_SRC:FEATURE_SOURCE,leaf.getKey().equals(QUERY_KIND)?j.id():s.selection().importId(),leaf.getKey().equals(QUERY_KIND)?j.receipt().path("normalizedSha256").asText():s.selection().normalizedSha256(),leaf.getKey(),leaf.getValue());return true;
                }));assertEquals("P0001",assertInstanceOf(SQLException.class,denied.getMostSpecificCause()).getSQLState());assertN09Rollback(id);
            }
        }
    }
    private void rawN09Run(JsonNode pending,UUID id){db.update("INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,finished_at) VALUES(?,?,?,?,?,?,?,?,clock_timestamp())",ws,p,id,uuid(pending,"planId"),OWNER,pending.path("planHash").asText(),key(),"0".repeat(64));}
    private UUID rawN09Leaf(UUID run,String source,UUID imported,String hash,String kind,int ordinal){UUID id=UUID.randomUUID();assertEquals(1,db.update("INSERT INTO s6_stored_evidence(workspace_id,project_id,run_id,id,source,import_id,normalized_sha256,kind,ordinal) VALUES(?,?,?,?,?,?,?,?,?)",ws,p,run,id,source,imported,hash,kind,ordinal));return id;}
    private void assertN09Rollback(UUID id){for(String table:List.of("s6_stored_run","s6_stored_evidence","s6_stored_rule_result"))assertEquals(0,scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM "+table+" WHERE workspace_id=? AND project_id=? AND "+(table.equals("s6_stored_run")?"id":"run_id")+"=?",Integer.class,ws,p,id)));}

    @Test void denseN09WithExactV079SharedCorpus517PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=previousPacificNoon();List<Selection> selected=new ArrayList<>();
            var feature=n09Original(mvc,"dense","v080-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v080-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,databaseObservation());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var completed=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var crawl=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed.minusSeconds(120).minusNanos(7_000),completed,777,500,500);
            var lh=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredAll(),500);
            var queries=denseQueries("v080-shared-feature");var j=jointOriginal(mvc,pacific(obs),jointCsv(pacific(obs),queries));
            assertEquals(1000,j.receipt().path("rows").size());for(int i=0;i<1000;i++)assertEquals(textSha(queries.get(i)),j.receipt().path("rows").get(i).path("querySha256").asText());
            assertEquals(50,feature.receipt().path("counts").path("paaQuestions").asInt());assertEquals(100,feature.raw().path("items").size());
            var body=request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15","S-17","S-07",N09),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature),new Choice("CRAWLSEO",crawl.id()),new Choice("LIGHTHOUSE_REPORT",lh.id()),jointChoice(j));body.set("n09Policy",n09Policy(1));
            var t=measuredN09(mvc,p,body);
            assertEquals(8,t.plan().path("sources").size());assertEquals(9,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,N09_REV,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var s17=assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",crawl);
            var s07=assertS07Rule(t,LighthouseReportInventoryNativeFixture.POS,lh);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09),s17,s07))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(418,union.size());var n09=assertN09Evidence(t,j,feature,50,1);for(String id:strings(n09.path("evidenceIds")))assertTrue(union.add(id));assertEquals(517,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            assertEquals(500,crawl.result().issues().size());assertEquals(1,crawl.dials());
            assertEquals(1,count(ws,"s3_crawlseo_import"));
            var prior=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ao_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(7,prior.size());assertFalse(prior.toString().contains(j.id().toString()));assertTrue(prior.toString().contains(feature.selection().importId().toString()));
            assertEquals("stored-import-evaluator-v37",scoped(ws,()->db.queryForObject("SELECT s6ao_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            var projected=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_sources('stored-import-evaluator-v37',s6ao_residual_rules(evaluator_revision,rule_ids),s6ao_residual_sources(evaluator_revision,rule_ids,sources))::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(6,projected.size());assertTrue(projected.toString().contains(crawl.id().toString()));assertFalse(projected.toString().contains(lh.id().toString()));
            var inner=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6am_residual_sources('stored-import-evaluator-v36',s6an_residual_rules('stored-import-evaluator-v37',s6ao_residual_rules(evaluator_revision,rule_ids)),s6an_residual_sources('stored-import-evaluator-v37',s6ao_residual_rules(evaluator_revision,rule_ids),s6ao_residual_sources(evaluator_revision,rule_ids,sources)))::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));assertEquals(5,inner.size());assertFalse(inner.toString().contains(crawl.id().toString()));
            f09Timing("n09-shared-v079-query",page,open,10,bytes,517,t);n09Timing("mixed",j,feature,t,50,517,bytes);assertEquals(1,count(ws,"s3_gsc_joint_import"));
            assertEquals(1,count(ws,"s3_lighthouse_report_import"));
            assertEquals(300,lh.receipt().audits().stream().mapToInt(x->x.retainedItemCount()).sum());
            long lhReceiptBytes=scoped(ws,()->db.queryForObject("SELECT pg_column_size(receipt)::bigint FROM s3_lighthouse_report_preview WHERE id=?",Long.class,lh.previewId()));
            System.out.printf(Locale.ROOT,"N09 mixed S07 native fixture physicalRefs=517 lighthouseReported=1500 lighthouseRetained=300 lighthouseRawBytes=%d lighthouseReceiptBytes=%d crawlRows=%d crawlRawBytes=%d crawlDials=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",lh.rawBytes(),lhReceiptBytes,crawl.result().issues().size(),crawl.rawBytes(),crawl.dials(),t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            assertFeatureRollingQuota(mvc,obs);
        }
    }
    @Test void denseV082WithExactV080SharedCorpus567PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=previousPacificNoon();List<Selection> selected=new ArrayList<>();
            var feature=n09Original(mvc,"dense","v080-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v080-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);assertEquals(2039951,bytes);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=f09Page(mvc,p,cfg,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,databaseObservation());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var completed=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var crawl=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed.minusSeconds(120).minusNanos(7_000),completed,777,500,500);
            var lh=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredAll(),500);
            var queries=denseQueries("v080-shared-feature");var j=jointOriginal(mvc,pacific(obs),jointCsv(pacific(obs),queries));
            assertEquals(1000,j.receipt().path("rows").size());for(int i=0;i<1000;i++)assertEquals(textSha(queries.get(i)),j.receipt().path("rows").get(i).path("querySha256").asText());
            assertEquals(50,feature.receipt().path("counts").path("paaQuestions").asInt());assertEquals(100,feature.raw().path("items").size());assertEquals(90920,j.csvBytes());assertEquals(342019,j.receiptBytes());
            var har=hOriginal(mvc,cfg,"dense",databaseObservation(),"all");
            assertEquals(101,har.mask().file().path("nativeEntriesCount").asInt());assertEquals(210756,har.mask().file().path("nativeFileBytes").asInt());assertEquals(4020,har.mask().file().path("manifestFileBytes").asInt());assertEquals(46408,har.mask().bytes().length);assertEquals(50,har.mask().count("retainedPairCount"));
            var body=request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15","S-17","S-07",N09,"M-24","M-X3"),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature),new Choice("CRAWLSEO",crawl.id()),new Choice("LIGHTHOUSE_REPORT",lh.id()),jointChoice(j),har.choice());body.set("n09Policy",n09Policy(1));
            var t=measuredH(mvc,body);
            assertEquals(9,t.plan().path("sources").size());assertEquals(11,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,HarHttpComparisonFreshNativeFixture.REV,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var s17=assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",crawl);
            var s07=assertS07Rule(t,LighthouseReportInventoryNativeFixture.POS,lh);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09),s17,s07))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(418,union.size());var n09=assertN09Evidence(t,j,feature,50,1);for(String id:strings(n09.path("evidenceIds")))assertTrue(union.add(id));assertEquals(517,union.size());
            assertHSnapshot(t,har,"FRESH");for(String name:List.of("M-24","M-X3"))for(String id:strings(assertHRule(t,name,har,"FRESH").path("evidenceIds")))assertTrue(union.add(id));assertEquals(567,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            assertEquals(500,crawl.result().issues().size());assertEquals(1,crawl.dials());assertEquals(68982,crawl.rawBytes());assertEquals(152229,lh.rawBytes());
            assertEquals(1,count(ws,"s3_crawlseo_import"));
            var outer=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6aq_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(8,outer.size());assertFalse(outer.toString().contains(har.id().toString()));assertTrue(outer.toString().contains(j.id().toString()));assertTrue(outer.toString().contains(feature.selection().importId().toString()));
            assertEquals("stored-import-evaluator-v38",scoped(ws,()->db.queryForObject("SELECT s6aq_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            var prior=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ao_residual_sources('stored-import-evaluator-v38',s6aq_residual_rules(evaluator_revision,rule_ids),s6aq_residual_sources(evaluator_revision,rule_ids,sources))::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(7,prior.size());assertFalse(prior.toString().contains(j.id().toString()));assertTrue(prior.toString().contains(feature.selection().importId().toString()));
            assertEquals("stored-import-evaluator-v37",scoped(ws,()->db.queryForObject("SELECT s6ao_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            var projected=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_sources('stored-import-evaluator-v37',s6ao_residual_rules('stored-import-evaluator-v38',s6aq_residual_rules(evaluator_revision,rule_ids)),s6ao_residual_sources('stored-import-evaluator-v38',s6aq_residual_rules(evaluator_revision,rule_ids),s6aq_residual_sources(evaluator_revision,rule_ids,sources)))::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            assertEquals(6,projected.size());assertTrue(projected.toString().contains(crawl.id().toString()));assertFalse(projected.toString().contains(lh.id().toString()));
            var inner=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6am_residual_sources('stored-import-evaluator-v36',s6an_residual_rules('stored-import-evaluator-v37',s6ao_residual_rules('stored-import-evaluator-v38',s6aq_residual_rules(evaluator_revision,rule_ids))),s6an_residual_sources('stored-import-evaluator-v37',s6ao_residual_rules('stored-import-evaluator-v38',s6aq_residual_rules(evaluator_revision,rule_ids)),s6ao_residual_sources('stored-import-evaluator-v38',s6aq_residual_rules(evaluator_revision,rule_ids),s6aq_residual_sources(evaluator_revision,rule_ids,sources))))::text FROM s6_stored_plan WHERE id=?",String.class,uuid(t.plan(),"planId"))));assertEquals(5,inner.size());assertFalse(inner.toString().contains(crawl.id().toString()));
            f09Timing("h-shared-v080",page,open,10,bytes,567,t);n09Timing("h-mixed",j,feature,t,50,567,bytes);assertEquals(1,count(ws,"s3_gsc_joint_import"));
            assertEquals(1,count(ws,"s3_lighthouse_report_import"));
            assertEquals(300,lh.receipt().audits().stream().mapToInt(x->x.retainedItemCount()).sum());
            long lhReceiptBytes=scoped(ws,()->db.queryForObject("SELECT pg_column_size(receipt)::bigint FROM s3_lighthouse_report_preview WHERE id=?",Long.class,lh.previewId()));
            System.out.printf(Locale.ROOT,"V082 mixed S07 native fixture physicalRefs=567 lighthouseReported=1500 lighthouseRetained=300 lighthouseRawBytes=%d lighthouseReceiptBytes=%d crawlRows=%d crawlRawBytes=%d crawlDials=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",lh.rawBytes(),lhReceiptBytes,crawl.result().issues().size(),crawl.rawBytes(),crawl.dials(),t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            hTiming(har,t,567,"C567");
            assertEquals(t.plan().path("planHash").asText(),independentN09Digest(uuid(t.plan(),"planId"),n09Policy(1),false,true));
            assertFeatureRollingQuota(mvc,obs);
        }
    }
    // V082 synthetic source proof through the actual existing V081 owner preview + confirmation endpoints.
    private record HOriginal(UUID id,UUID preview,JsonNode committed,HarHttpComparisonFreshNativeFixture.Mask mask){
        Choice choice(){return new Choice(HarHttpComparisonFreshNativeFixture.H,id);}
    }
    private HOriginal hOriginal(MockMvc mvc,UUID config,String name,Instant anchor,String subset)throws Exception{
        var mask=HarHttpComparisonFreshNativeFixture.make(name,anchor,subset);
        String route=path(p,"har-http-comparison-import-previews");
        var preview=success(mvc.perform(post(route).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
            .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(upload(mask.bytes(),config))).andReturn(),201);
        var committed=success(writeStored(mvc,path(p,"har-http-comparison-imports"),ws,OWNER,
            json.createObjectNode().put("previewId",preview.path("previewId").asText()).put("previewHash",preview.path("previewHash").asText()).put("confirmImport",true),key(),true),201);
        assertEquals("COMMITTED",committed.path("status").asText());
        var receipt=committed.path("receipt");assertEquals(mask.file().path("counts"),receipt.path("counts"));assertEquals(mask.file().path("pairs"),receipt.path("pairs"));
        assertEquals(HarHttpComparisonFixture.sha(mask.bytes()),receipt.path("fileSha256").asText());assertEquals(mask.bytes().length,receipt.path("fileBytes").asInt());
        assertTrue(scoped(ws,()->db.queryForObject("SELECT s6ap_har_http_comparison_import_proof(pr,i) FROM s3_har_http_comparison_import i JOIN s3_har_http_comparison_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.id=?",Boolean.class,uuid(committed,"importId"))));
        return new HOriginal(uuid(committed,"importId"),uuid(preview,"previewId"),committed,mask);
    }
    private MeasuredFeatureRun measuredH(MockMvc mvc,JsonNode body)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,p,body);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(p,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,p,plan,key());long launchMs=elapsed(start);
        String detail=runPath(p,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(HarHttpComparisonFreshNativeFixture.REV,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V082 secured operation including launch COMMIT must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertHSnapshot(MeasuredFeatureRun t,HOriginal h,String fresh){
        var s=oneSource(t.plan(),HarHttpComparisonFreshNativeFixture.H);var receipt=h.committed().path("receipt");
        fields(s,"source","importId","configVersionId","sourceVersion","normalizerRevision","bindingRevision","normalizedSha256","importedAt","observationAt","ageBasis","freshness","sourceTrust","populationCoverageKnown","authorizesMetricPass","receiptSummary");
        for(String k:List.of("source","configVersionId","sourceVersion","normalizerRevision","bindingRevision","normalizedSha256","sourceTrust","populationCoverageKnown","authorizesMetricPass"))assertEquals(receipt.path(k),s.path(k));
        assertEquals(h.id().toString(),s.path("importId").asText());assertEquals("OWNER_UPLOADED_UNVERIFIED",s.path("sourceTrust").asText());assertFalse(s.path("populationCoverageKnown").asBoolean());assertFalse(s.path("authorizesMetricPass").asBoolean());
        assertEquals(h.committed().path("createdAt"),s.path("importedAt"));assertEquals(fresh,s.path("freshness").asText());
        if(h.mask().anchor()==null){assertTrue(s.path("observationAt").isNull());assertEquals("UNKNOWN",s.path("ageBasis").asText());}
        else {assertEquals(h.mask().anchor(),Instant.parse(s.path("observationAt").asText()));assertTrue(s.path("observationAt").asText().matches(".*\\.\\d{3}000Z"));assertEquals("OWNER_DECLARED_HAR_PAIR_START",s.path("ageBasis").asText());}
        var summary=((ObjectNode)receipt.deepCopy());summary.remove("pairs");assertEquals(28,summary.size());assertEquals(summary,s.path("receiptSummary"));assertFalse(s.path("receiptSummary").has("pairs"));
        var actual=hProjection(uuid(t.plan(),"configVersionId"),h.id(),Instant.parse(t.plan().path("createdAt").asText()),t.plan().path("maxAgeDays").asInt(),false);
        fields(actual,"source","receipt","proof");fields(actual.path("proof"),"previewId","previewCreatedAt","previewExpiresAt","previewHash","importCreatedAt","requestSha256");
        assertEquals(s,actual.path("source"));assertEquals(receipt,actual.path("receipt"));
        return s;
    }
    private JsonNode assertHRule(MeasuredFeatureRun t,String rule,HOriginal h,String fresh){
        var r=rule(t.rules(),rule);var positions=h==null?List.<Integer>of():HarHttpComparisonFreshNativeFixture.positions(h.mask().file(),rule);
        boolean has=h!=null&&!positions.isEmpty(),positive=has&&fresh.equals("FRESH");
        String reason=positive?HarHttpComparisonFreshNativeFixture.positive(rule):
            h==null||has?HarHttpComparisonFreshNativeFixture.FRESH_REQUIRED:"NO_"+HarHttpComparisonFreshNativeFixture.noFamily(rule);
        String extra=positive?null:h==null||has?"FRESH_COMPATIBLE_IMPORT":HarHttpComparisonFreshNativeFixture.noFamily(rule);
        fields(r,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount","authorizesMetricPass");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(positive?"PARTIAL":"NO_DATA",r.path("verdict").asText());assertEquals(false,r.path("complete").booleanValue());assertTrue(r.path("authorizesMetricPass").isBoolean());assertFalse(r.path("authorizesMetricPass").booleanValue());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));assertEquals(HarHttpComparisonFreshNativeFixture.missing(rule,extra),strings(r.path("missingSources")));
        assertEquals(positive?positions.size():0,r.path("matchedEvidenceCount").asInt());assertEquals(0,r.path("omittedEvidenceCount").asInt());assertEquals(positive?positions.size():0,r.path("evidenceIds").size());
        var byId=new HashMap<String,JsonNode>();t.evidence().path("items").forEach(e->assertNull(byId.put(e.path("evidenceId").asText(),e)));
        var actual=strings(r.path("evidenceIds"));assertEquals(actual.size(),new HashSet<>(actual).size());
        if(positive)for(int i=0;i<positions.size();i++){
            int ordinal=positions.get(i);var ev=byId.get(actual.get(i));
            fields(ev,"evidenceId","source","kind","importId","normalizedSha256","ordinal","sourceTrust","harHttpComparisonPair");
            assertEquals(HarHttpComparisonFreshNativeFixture.H,ev.path("source").asText());assertEquals(HarHttpComparisonFreshNativeFixture.KIND,ev.path("kind").asText());assertEquals(h.id().toString(),ev.path("importId").asText());
            assertEquals(h.committed().path("receipt").path("normalizedSha256"),ev.path("normalizedSha256"));assertEquals("OWNER_UPLOADED_UNVERIFIED",ev.path("sourceTrust").asText());assertEquals(ordinal,ev.path("ordinal").asInt());
            var typed=ev.path("harHttpComparisonPair");assertEquals(HarHttpComparisonFreshNativeFixture.typed(h.mask().file(),ordinal),typed);
            assertFalse(typed.toString().contains("Sha256"));assertFalse(typed.toString().contains("https://"));assertFalse(typed.toString().contains("example.com"));
        }
        // Verify the exact physical ordinal partition from persisted rows, not just endpoint payload.
        var physical=scoped(ws,()->db.queryForList("""
            SELECT e.ordinal FROM s6_stored_evidence e JOIN s6_stored_rule_result r
            ON (e.workspace_id,e.project_id,e.run_id)=(r.workspace_id,r.project_id,r.run_id)
            WHERE e.run_id=? AND r.rule_id=? AND jsonb_exists(r.evidence_ids,e.id::text) AND e.source='HAR_HTTP_COMPARISON_OWNER'
            AND e.kind='HAR_HTTP_COMPARISON_PAIR' ORDER BY e.ordinal
            """,Integer.class,uuid(t.run(),"runId"),rule));
        assertEquals(positive?positions:List.of(),physical);
        return r;
    }
    private void hTiming(HOriginal h,MeasuredFeatureRun t,int expected,String scenario){
        assertEquals(expected,t.evidence().path("total").asInt());assertTrue(scoped(ws,()->db.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,uuid(t.run(),"runId"))));
        System.out.printf(Locale.ROOT,"HAR HTTP comparison native fixture scenario=%s nativeEntries=%d rawBytes=%d manifestBytes=%d maskBytes=%d retained=%d conditional=%d lower=%d physicalRefs=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",
            scenario,h.mask().file().path("nativeEntriesCount").asInt(),h.mask().file().path("nativeFileBytes").asInt(),h.mask().file().path("manifestFileBytes").asInt(),h.mask().bytes().length,h.mask().count("retainedPairCount"),h.mask().count("conditionalPairCount"),h.mask().count("lowercasePairCount"),expected,t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
    }
    @Test void v082NativeFreshStaleAndUnavailablePairsNoCoverageOrCrossFamilyInflation()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=databaseObservation();var both=List.of("M-24","M-X3");
            var primary=hOriginal(mvc,cfg,"primary",obs,"all");var one=measuredH(mvc,request(cfg,both,primary.choice()));
            assertHSnapshot(one,primary,"FRESH");assertHRule(one,"M-24",primary,"FRESH");assertHRule(one,"M-X3",primary,"FRESH");hTiming(primary,one,2,"primary");
            assertEquals(one.plan().path("planHash").asText(),independentN09Digest(uuid(one.plan(),"planId"),null,false,false));
            assertNotEquals(one.plan().path("planHash").asText(),independentN09Digest(uuid(one.plan(),"planId"),null,false,true));
            var ext=hOriginal(mvc,cfg,"extended",obs.plusSeconds(2),"all");var fresh=measuredH(mvc,request(cfg,both,ext.choice()));
            assertHSnapshot(fresh,ext,"FRESH");assertHRule(fresh,"M-24",ext,"FRESH");assertHRule(fresh,"M-X3",ext,"FRESH");
            assertEquals(List.of(1,3),HarHttpComparisonFreshNativeFixture.positions(ext.mask().file(),"M-24"));assertEquals(List.of(2,4),HarHttpComparisonFreshNativeFixture.positions(ext.mask().file(),"M-X3"));assertEquals(6,ext.mask().count("unavailablePairCount"));hTiming(ext,fresh,4,"extended");
            var unavailable=hOriginal(mvc,cfg,"extended",obs.plusSeconds(3),"unavailable");var empty=measuredH(mvc,request(cfg,both,unavailable.choice()));
            assertHSnapshot(empty,unavailable,"UNKNOWN");assertHRule(empty,"M-24",unavailable,"UNKNOWN");assertHRule(empty,"M-X3",unavailable,"UNKNOWN");hTiming(unavailable,empty,0,"all-unavailable");
            var stale=hOriginal(mvc,cfg,"primary",obs.minus(31,ChronoUnit.DAYS),"all");var old=measuredH(mvc,request(cfg,both,stale.choice()));
            assertHSnapshot(old,stale,"STALE");assertHRule(old,"M-24",stale,"STALE");assertHRule(old,"M-X3",stale,"STALE");hTiming(stale,old,0,"stale");
            var conditional=hOriginal(mvc,cfg,"primary",obs.minus(31,ChronoUnit.DAYS).plusSeconds(5),"conditional");var opposite=measuredH(mvc,request(cfg,List.of("M-X3"),conditional.choice()));
            assertHSnapshot(opposite,conditional,"STALE");assertHRule(opposite,"M-X3",conditional,"STALE");assertEquals(0,opposite.evidence().path("total").asInt());
            var dense=hOriginal(mvc,cfg,"dense",obs.plusSeconds(5),"all");var d=measuredH(mvc,request(cfg,both,dense.choice()));
            assertHSnapshot(d,dense,"FRESH");assertHRule(d,"M-24",dense,"FRESH");assertHRule(d,"M-X3",dense,"FRESH");hTiming(dense,d,50,"h50");
            var single=measuredH(mvc,request(cfg,List.of("M-24"),dense.choice()));assertHRule(single,"M-24",dense,"FRESH");hTiming(dense,single,25,"h25");
            // Opposite family never counted in omissions, and exact old cutoff is elapsed seconds (not local dates).
            var cut=dense.mask().anchor().plusSeconds(30*86400L);
            assertEquals("FRESH",hProjection(cfg,dense.id(),cut,90,true).path("source").path("freshness").asText());
            assertEquals("STALE",hProjection(cfg,dense.id(),cut.plusNanos(1000),90,true).path("source").path("freshness").asText());
            var lowerCut=dense.mask().anchor().plusSeconds(86400);
            assertEquals("FRESH",hProjection(cfg,dense.id(),lowerCut,1,true).path("source").path("freshness").asText());
            assertEquals("STALE",hProjection(cfg,dense.id(),lowerCut.plusNanos(1000),1,true).path("source").path("freshness").asText());
            assertTrue(dense.mask().file().path("pairs").get(1).path("observation").path("firstStartedAt").asText().compareTo(dense.mask().file().path("pairs").get(0).path("observation").path("firstStartedAt").asText())>0);
            assertEquals("STALE",hProjection(cfg,dense.id(),lowerCut.plusNanos(1000),1,true).path("source").path("freshness").asText(),"Opposite-family earliest anchor governs the full selected source");
        }
    }
    private JsonNode hProjection(UUID config,UUID imported,Instant at,int age,boolean strict){
        String raw=scoped(ws,()->db.queryForObject("SELECT s6aq_source_data(?,?,?,?,?,?::timestamptz,?,?)::text",String.class,ws,p,config,CATALOG,imported,at.toString(),age,strict));
        try{return json.readTree(raw);}catch(com.fasterxml.jackson.core.JsonProcessingException e){throw new AssertionError(e);}
    }
    @Test void v082ExactPriorSourcePolicyAndHistoricScopeReplay()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=databaseObservation();var h=hOriginal(mvc,cfg,"extended",obs,"all");var both=List.of("M-24","M-X3");
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var old=measuredH(mvc,request(cfg,List.of("M-24","N-01"),q));
            assertHRule(old,"M-24",null,"UNKNOWN");assertEquals("PARTIAL",rule(old.rules(),"N-01").path("verdict").asText());assertEquals(100,old.evidence().path("total").asInt());
            var mixed=measuredH(mvc,request(cfg,List.of("M-24","N-01"),q,h.choice()));assertHRule(mixed,"M-24",h,"FRESH");assertEquals(102,mixed.evidence().path("total").asInt());
            for(String field:List.of("verdict","complete","reasonCodes","missingSources","matchedEvidenceCount","omittedEvidenceCount"))
                assertEquals(rule(old.rules(),"N-01").path(field),rule(mixed.rules(),"N-01").path(field));
            for(var bad:List.of(request(cfg,both),request(cfg,both,h.choice(),q),request(cfg,List.of("N-01"),h.choice()),
                request(cfg,List.of("M-24","N-01"),h.choice()),request(cfg,List.of("M-24","N-01"),q,new Choice(HarHttpComparisonFreshNativeFixture.H,uuid(query,"importId"))),
                request(cfg,both,h.choice(),h.choice()),request(cfg,both,h.choice()).putNull("n09Policy")))
                error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,bad,null,true),400,null);
            var extra=request(cfg,both,h.choice());((ObjectNode)extra.path("sourceImports").get(0)).put("extra",true);
            error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,extra,null,true),400,"INVALID_REQUEST");
            error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,request(cfg,both,new Choice(HarHttpComparisonFreshNativeFixture.H,UUID.randomUUID())),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            var pending=plan(mvc,p,request(cfg,both,h.choice()));String idem=key();var saved=run(mvc,p,pending,idem);
            var priorRules=storedRead(mvc,runPath(p,saved)+"/rules");var priorEvidence=storedRead(mvc,runPath(p,saved)+"/evidence");
            error(getStored(mvc,runPath(p,saved),ws2,OWNER),404,"STORED_RUN_NOT_FOUND");
            // Source-only V081 preview remains owner-scoped; the frozen run is readable by workspace viewer.
            assertEquals(saved,storedRead(mvc,runPath(p,saved)));
            rotate(p);UUID next=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,request(next,both,h.choice()),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(saved,run(mvc,p,pending,idem));assertEquals(priorRules,storedRead(mvc,runPath(p,saved)+"/rules"));assertEquals(priorEvidence,storedRead(mvc,runPath(p,saved)+"/evidence"));
            assertEquals(0,scoped(ws2,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_run WHERE id=?",Integer.class,uuid(saved,"runId"))));
            for(boolean strict:List.of(true,false)){
                var e=assertThrows(org.springframework.dao.DataAccessException.class,()->hProjection(next,h.id(),Instant.now(),90,strict));
                assertEquals(strict?"P0002":"XX000",sqlState(e));
                var absent=assertThrows(org.springframework.dao.DataAccessException.class,()->hProjection(next,UUID.randomUUID(),Instant.now(),90,strict));assertEquals(strict?"P0002":"XX000",sqlState(absent));
            }
        }
    }

    @Test void v082RawWriterCannotForgeHPhysicalPartitionAndOriginalProofBoundaries()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=databaseObservation();var h=hOriginal(mvc,cfg,"extended",obs,"all");
            var valid=measuredH(mvc,request(cfg,List.of("M-24"),h.choice()));var good=assertHRule(valid,"M-24",h,"FRESH");
            String digest=h.committed().path("receipt").path("normalizedSha256").asText();
            for(String attack:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_HASH","ZERO_ORDINAL","FIFTY_ONE","WRONG_KIND","OTHER_FAMILY","UNAVAILABLE","DUPLICATE","REVERSED","DROP","PASS","BAD_REASON","BAD_MISSING","BAD_COUNT","FOREIGN_REF","ORPHAN")){
                var pending=plan(mvc,p,request(cfg,List.of("M-24"),h.choice()));UUID id=UUID.randomUUID();
                var failure=assertThrows(RuntimeException.class,()->scoped(ws,()->{
                    rawN09Run(pending,id);
                    UUID a=rawN09Leaf(id,attack.equals("WRONG_SOURCE")?"GSC_QUERY_CSV":HarHttpComparisonFreshNativeFixture.H,
                        attack.equals("WRONG_IMPORT")?UUID.randomUUID():h.id(),attack.equals("WRONG_HASH")?"a".repeat(64):digest,
                        attack.equals("WRONG_KIND")?"SUMMARY":HarHttpComparisonFreshNativeFixture.KIND,
                        switch(attack){case "ZERO_ORDINAL"->0;case "FIFTY_ONE"->51;case "OTHER_FAMILY"->2;case "UNAVAILABLE"->5;default->1;});
                    UUID b=rawN09Leaf(id,HarHttpComparisonFreshNativeFixture.H,h.id(),digest,HarHttpComparisonFreshNativeFixture.KIND,3);
                    if(attack.equals("DUPLICATE"))rawN09Leaf(id,HarHttpComparisonFreshNativeFixture.H,h.id(),digest,HarHttpComparisonFreshNativeFixture.KIND,1);
                    if(attack.equals("ORPHAN"))return true; // deferred COMMIT must independently reject incomplete graph
                    List<UUID> refs=switch(attack){case "REVERSED"->List.of(b,a);case "DROP"->List.of(a);
                        case "FOREIGN_REF"->strings(good.path("evidenceIds")).stream().map(UUID::fromString).toList();default->List.of(a,b);};
                    db.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,'M-24','2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,0)
                        """,ws,p,id,attack.equals("PASS")?"PASS":"PARTIAL",attack.equals("BAD_REASON")?"[\"RULE_UNSUPPORTED\"]":good.path("reasonCodes").toString(),
                        attack.equals("BAD_MISSING")?"[]":good.path("missingSources").toString(),json.valueToTree(refs).toString(),attack.equals("BAD_COUNT")?3:2);
                    return true;
                }),attack);
                if(attack.equals("ORPHAN"))assertEquals("XX000",sqlState(failure),attack);
                else if(attack.equals("DUPLICATE"))assertTrue(Set.of("P0001","23505").contains(sqlState(failure)),attack);
                else if(Set.of("WRONG_SOURCE","WRONG_KIND","ZERO_ORDINAL","FIFTY_ONE").contains(attack))assertTrue(Set.of("P0001","23514").contains(sqlState(failure)),attack);
                else assertEquals("P0001",sqlState(failure),attack);
                assertN09Rollback(id);
            }
            var stale=hOriginal(mvc,cfg,"primary",obs.minus(31,ChronoUnit.DAYS),"all");var stalePlan=plan(mvc,p,request(cfg,List.of("M-24"),stale.choice()));UUID staleId=UUID.randomUUID();
            assertEquals("P0001",sqlState(assertThrows(RuntimeException.class,()->scoped(ws,()->{
                rawN09Run(stalePlan,staleId);rawN09Leaf(staleId,HarHttpComparisonFreshNativeFixture.H,stale.id(),stale.committed().path("receipt").path("normalizedSha256").asText(),HarHttpComparisonFreshNativeFixture.KIND,1);return true;}))));
            assertN09Rollback(staleId);
            var priorQuery=queryDense(mvc,p,cfg);var priorPlan=plan(mvc,p,request(cfg,List.of("N-01"),new Choice("GSC_QUERY_CSV",uuid(priorQuery,"importId"))));UUID legacy=UUID.randomUUID();
            assertEquals("P0001",sqlState(assertThrows(RuntimeException.class,()->scoped(ws,()->{
                rawN09Run(priorPlan,legacy);rawN09Leaf(legacy,HarHttpComparisonFreshNativeFixture.H,h.id(),digest,HarHttpComparisonFreshNativeFixture.KIND,1);return true;}))));
            assertN09Rollback(legacy);
            Instant at=Instant.parse(valid.plan().path("createdAt").asText());
            for(String relation:List.of("s3_har_http_comparison_import","s3_har_http_comparison_preview")){
                try(Connection holding=migrator.getConnection()){
                    holding.setAutoCommit(false);try(Statement st=holding.createStatement()){
                        st.execute("SET LOCAL ROLE adops_owner");st.execute("LOCK TABLE "+relation+" IN ACCESS EXCLUSIVE MODE");
                        try{
                            for(String timeout:List.of("lock_timeout","statement_timeout")){
                                var blocked=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                                    db.queryForObject("SELECT set_config(?, '50ms', true)",String.class,timeout);
                                    return hProjection(cfg,h.id(),at,30,false);
                                }));
                                assertEquals(timeout.equals("lock_timeout")?"55P03":"57014",sqlState(blocked));
                                var pg=assertInstanceOf(org.postgresql.util.PSQLException.class,blocked.getMostSpecificCause());
                                assertNotNull(pg.getServerErrorMessage());assertNotNull(pg.getServerErrorMessage().getWhere());
                                assertTrue(pg.getServerErrorMessage().getWhere().contains("s6aq_source_data"),"Lock/cancel must originate in actual source loader");
                            }
                        }finally{holding.rollback();}
                    }
                }
            }
            // A selected source with zero retained observations is still fully re-proved, not silently NO_DATA.
            var unavailable=hOriginal(mvc,cfg,"extended",obs.plusSeconds(7),"unavailable");
            var noEvidence=measuredH(mvc,request(cfg,List.of("M-24","M-X3"),unavailable.choice()));
            assertHSnapshot(noEvidence,unavailable,"UNKNOWN");assertHRule(noEvidence,"M-24",unavailable,"UNKNOWN");assertHRule(noEvidence,"M-X3",unavailable,"UNKNOWN");
            assertEquals(0,noEvidence.evidence().path("total").asInt());
            String zeroReplay=scoped(ws,()->db.queryForObject("SELECT idem_key FROM s6_stored_run WHERE id=?",String.class,uuid(noEvidence.run(),"runId")));
            String zeroOriginal=scoped(ws,()->db.queryForObject("SELECT request_sha256 FROM s3_har_http_comparison_import WHERE id=?",String.class,unavailable.id()));
            String zeroDetail=runPath(p,noEvidence.run());
            replaceDisposableHRequest(unavailable.id(),(zeroOriginal.startsWith("0")?"1":"0")+zeroOriginal.substring(1));
            try{
                int nr=count(ws,"s6_stored_run"),np=count(ws,"s6_stored_plan"),ne=count(ws,"s6_stored_evidence");
                for(String url:List.of(planPath(p,noEvidence.plan()),zeroDetail,zeroDetail+"/rules",zeroDetail+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,path(p,"stored-import-runs"),ws,OWNER,launch(noEvidence.plan()),zeroReplay,true),500,"INVALID_STORED_SOURCE");
                assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(ne,count(ws,"s6_stored_evidence"));
            }finally{replaceDisposableHRequest(unavailable.id(),zeroOriginal);}
            assertEquals(noEvidence.plan(),storedRead(mvc,planPath(p,noEvidence.plan())));assertEquals(noEvidence.rules(),storedRead(mvc,zeroDetail+"/rules"));
            assertEquals(noEvidence.evidence(),storedRead(mvc,zeroDetail+"/evidence"));assertEquals(noEvidence.run(),run(mvc,p,noEvidence.plan(),zeroReplay));
            // Corrupt either selected positive family, including the opposite family, and fail closed.
            var pending=plan(mvc,p,request(cfg,List.of("M-X3"),h.choice()));
            String replay=scoped(ws,()->db.queryForObject("SELECT idem_key FROM s6_stored_run WHERE id=?",String.class,uuid(valid.run(),"runId")));
            String orig=scoped(ws,()->db.queryForObject("SELECT request_sha256 FROM s3_har_http_comparison_import WHERE id=?",String.class,h.id()));
            String table="s3_har_http_comparison_import",plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs"),detail=runPath(p,valid.run());
            // Disposable privileged corruption is restored byte-exact in finally; runtime must fail closed, no semantic NO_DATA.
            replaceDisposableHRequest(h.id(),(orig.startsWith("0")?"1":"0")+orig.substring(1));
            try{
                for(boolean strict:List.of(true,false)){
                    var corrupt=assertThrows(org.springframework.dao.DataAccessException.class,()->hProjection(cfg,h.id(),at,30,strict));
                    assertEquals("XX000",sqlState(corrupt));
                }
                int nr=count(ws,"s6_stored_run"),np=count(ws,"s6_stored_plan"),ne=count(ws,"s6_stored_evidence");
                error(writeStored(mvc,plans,ws,OWNER,request(cfg,List.of("M-X3"),h.choice()),null,true),500,"INVALID_STORED_SOURCE");
                for(String url:List.of(planPath(p,valid.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(valid.plan()),replay,true),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(ne,count(ws,"s6_stored_evidence"));
                rotate(p);UUID next=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
                // Proof of an actually admitted row precedes legitimate old-config absence classification.
                var corruptOld=assertThrows(org.springframework.dao.DataAccessException.class,()->hProjection(next,h.id(),Instant.now(),90,true));
                assertEquals("XX000",sqlState(corruptOld));
                error(writeStored(mvc,plans,ws,OWNER,request(next,List.of("M-X3"),h.choice()),null,true),500,"INVALID_STORED_SOURCE");
            }finally{replaceDisposableHRequest(h.id(),orig);}
            assertEquals(valid.evidence(),storedRead(mvc,detail+"/evidence"));assertEquals(valid.run(),run(mvc,p,valid.plan(),replay));
        }
    }

    /** Seed a separate historical graph exactly once: do not age/rewrite any committed row or
     * replace a production function. All table/RLS/child/deferred commit proofs stay active.
     * Only the four insert-time clock guards are suspended during the initial synthetic archive seed. */
    @Test void v082ExpiredSameKeyReplayPreservesExactFrozenNoEvidenceGraph()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant previewAt=databaseObservation().minusSeconds(3600);
            var stamp=java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSS'Z'",Locale.ROOT).withZone(ZoneOffset.UTC);
            String parsed=stamp.format(previewAt.minusSeconds(1)),created=stamp.format(previewAt),previewExpiry=stamp.format(previewAt.plusSeconds(900));
            String imported=stamp.format(previewAt.plusSeconds(1)),planAt=stamp.format(previewAt.plusSeconds(2)),planExpiry=stamp.format(previewAt.plusSeconds(902)),runAt=stamp.format(previewAt.plusSeconds(3));
            UUID preview=UUID.randomUUID(),source=UUID.randomUUID(),planId=UUID.randomUUID(),runId=UUID.randomUUID();String importKey=key(),idem=key();
            var mask=HarHttpComparisonFreshNativeFixture.make("extended",previewAt.minusSeconds(3600),"unavailable");
            var receipt=HarHttpComparisonFixture.receipt((ObjectNode)mask.file(),ws,p,cfg,preview,parsed);
            receipt.put("fileSha256",HarHttpComparisonFixture.sha(mask.bytes())).put("fileBytes",mask.bytes().length);HarHttpComparisonFixture.rehash(receipt,false,false);
            String previewHash=HarHttpComparisonFixture.previewHash(receipt,OWNER,created,previewExpiry),sourceHash=HarHttpComparisonFixture.requestHash(ws,p,OWNER,importKey,preview,previewHash);
            Map<String,String> clocks=new LinkedHashMap<>();clocks.put("s3_har_http_comparison_preview","s6ap_har_http_comparison_preview_insert");clocks.put("s3_har_http_comparison_import","s6ap_har_http_comparison_import_insert");clocks.put("s6_stored_plan","s6_plan_insert");clocks.put("s6_stored_run","s6_run_insert");
            try(Connection conn=migrator.getConnection()){
                conn.setAutoCommit(false);var ownerDb=new JdbcTemplate(new org.springframework.jdbc.datasource.SingleConnectionDataSource(conn,true));
                try{
                    ownerDb.execute("SET LOCAL ROLE adops_owner");ownerDb.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());
                    for(var e:clocks.entrySet())ownerDb.execute("ALTER TABLE "+e.getKey()+" DISABLE TRIGGER "+e.getValue());
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s3_har_http_comparison_preview(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,created_by,receipt,created_at,expires_at,preview_hash,already_held_native_report,authorized_project_scope,no_personal_secrets_or_restricted_data,acknowledge_unverified_and_no_coverage)
                        VALUES(?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?::jsonb,?::timestamptz,?::timestamptz,?,true,true,true,true)
                        """,ws,p,preview,cfg,receipt.path("fileSha256").asText(),receipt.path("nativeFileSha256").asText(),receipt.path("bindingSha256").asText(),receipt.path("declarationSha256").asText(),OWNER,receipt.toString(),created,previewExpiry,previewHash));
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s3_har_http_comparison_import(workspace_id,project_id,id,preview_id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by,created_at,confirm_import,idem_key,request_sha256)
                        VALUES(?,?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?,?::timestamptz,true,?,?)
                        """,ws,p,source,preview,cfg,receipt.path("fileSha256").asText(),receipt.path("nativeFileSha256").asText(),receipt.path("bindingSha256").asText(),receipt.path("declarationSha256").asText(),previewHash,OWNER,imported,importKey,sourceHash));
                    assertTrue(ownerDb.queryForObject("SELECT s6ap_har_http_comparison_import_proof(pr,i) FROM s3_har_http_comparison_import i JOIN s3_har_http_comparison_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.id=?",Boolean.class,source));
                    String sources=ownerDb.queryForObject("SELECT jsonb_build_array(s6aq_source_data(?,?,?,?,?,?::timestamptz,30,false)->'source')::text",String.class,ws,p,cfg,CATALOG,source,planAt);
                    // Independently encode the pure V39 plan digest, with no projected n09Policy key.
                    String hash=ownerDb.queryForObject("""
                        SELECT encode(sha256(convert_to(jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision','stored-import-evaluator-v39',
                          'workspaceId',?::uuid,'projectId',?::uuid,'planId',?::uuid,'createdBy',?::text,'configVersionId',?::uuid,'catalogVersionId','2026-12-23-v1',
                          'createdEpoch',extract(epoch FROM ?::timestamptz),'expiresEpoch',extract(epoch FROM ?::timestamptz),'ruleIds','["M-24","M-X3"]'::jsonb,
                          'sources',?::jsonb,'maxAgeDays',30,'importantUrlSha256','[]'::jsonb)::text,'UTF8')),'hex')
                        """,String.class,ws,p,planId,OWNER,cfg,planAt,planExpiry,sources);
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,evaluator_revision,rule_ids,sources,max_age_days,important_url_sha256,created_at,expires_at,plan_hash,graph_policies,joint_policies,elmo_leader_policy,n09_policy)
                        VALUES(?,?,?,?,'2026-12-23-v1',?,'stored-import-evaluator-v39','["M-24","M-X3"]',?::jsonb,30,'[]',?::timestamptz,?::timestamptz,?,'[]',NULL,NULL,NULL)
                        """,ws,p,planId,cfg,OWNER,sources,planAt,planExpiry,hash));
                    assertTrue(ownerDb.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,planId));
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,created_at,finished_at)
                        VALUES(?,?,?,?,?,?,?,encode(sha256(convert_to(jsonb_build_object('planId',?::uuid,'planHash',?::text)::text,'UTF8')),'hex'),?::timestamptz,?::timestamptz)
                        """,ws,p,runId,planId,OWNER,hash,idem,planId,hash,runAt,runAt));
                    for(String rule:List.of("M-24","M-X3"))assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,?,'2026-12-23-v1','COMPLETED','NO_DATA',false,?::jsonb,?::jsonb,'[]',0,0)
                        """,ws,p,runId,rule,json.valueToTree(List.of("NO_"+HarHttpComparisonFreshNativeFixture.noFamily(rule))).toString(),json.valueToTree(HarHttpComparisonFreshNativeFixture.missing(rule,HarHttpComparisonFreshNativeFixture.noFamily(rule))).toString()));
                    // PostgreSQL forbids ALTER TABLE while deferred trigger events are pending (55006).
                    // Flush the actual untouched atomic constraint against the complete graph, then restore
                    // all four clock guards and the default deferral before committing the seed.
                    ownerDb.execute("SET CONSTRAINTS s6_run_atomic IMMEDIATE");
                    for(var e:clocks.entrySet())ownerDb.execute("ALTER TABLE "+e.getKey()+" ENABLE TRIGGER "+e.getValue());
                    ownerDb.execute("SET CONSTRAINTS s6_run_atomic DEFERRED");
                    assertTrue(ownerDb.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,runId));
                    conn.commit();
                }catch(Throwable failure){conn.rollback();throw failure;}
            }
            assertTrue(scoped(ws,()->db.queryForObject("SELECT clock_timestamp()>expires_at FROM s6_stored_plan WHERE id=?",Boolean.class,planId)));
            var before=scoped(ws,()->db.queryForList("SELECT to_jsonb(p)::text FROM s6_stored_plan p WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_rule_result r WHERE run_id=? ORDER BY 1",String.class,planId,runId,runId));
            var plan=storedRead(mvc,path(p,"stored-import-plans")+"/"+planId);assertEquals(HarHttpComparisonFreshNativeFixture.REV,plan.path("evaluatorRevision").asText());assertEquals(plan.path("planHash").asText(),independentN09Digest(planId,null,false,false));
            String detail=path(p,"stored-import-runs")+"/"+runId;var saved=storedRead(mvc,detail);var rules=storedRead(mvc,detail+"/rules");var evidence=storedRead(mvc,detail+"/evidence");
            for(String rule:List.of("M-24","M-X3")){var row=rule(rules,rule);assertEquals("NO_DATA",row.path("verdict").asText());assertEquals(List.of("NO_"+HarHttpComparisonFreshNativeFixture.noFamily(rule)),strings(row.path("reasonCodes")));assertTrue(row.path("evidenceIds").isEmpty());}
            assertEquals(0,evidence.path("total").asInt());assertEquals(saved,run(mvc,p,plan,idem));
            error(writeStored(mvc,path(p,"stored-import-runs"),ws,OWNER,launch(plan),key(),true),409,"STORED_PLAN_STALE");
            assertEquals(plan,storedRead(mvc,planPath(p,plan)));assertEquals(rules,storedRead(mvc,detail+"/rules"));assertEquals(evidence,storedRead(mvc,detail+"/evidence"));
            assertEquals(before,scoped(ws,()->db.queryForList("SELECT to_jsonb(p)::text FROM s6_stored_plan p WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_rule_result r WHERE run_id=? ORDER BY 1",String.class,planId,runId,runId)));
        }
    }

    private String independentN09Digest(UUID id,JsonNode policy,boolean includeJoint,boolean includeN09){
        return scoped(ws,()->db.queryForObject("""
            SELECT encode(sha256(convert_to((jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',evaluator_revision,
                'workspaceId',workspace_id,'projectId',project_id,'planId',id,'createdBy',created_by,'configVersionId',config_version_id,
                'catalogVersionId',catalog_version,'createdEpoch',extract(epoch FROM created_at),'expiresEpoch',extract(epoch FROM expires_at),
                'ruleIds',rule_ids,'sources',sources,'maxAgeDays',max_age_days,'importantUrlSha256',important_url_sha256)
                || CASE WHEN ? THEN jsonb_build_object('jointPolicies',joint_policies) ELSE '{}'::jsonb END
                || CASE WHEN ? THEN jsonb_build_object('n09Policy',?::jsonb) ELSE '{}'::jsonb END)::text,'UTF8')),'hex')
            FROM s6_stored_plan WHERE workspace_id=? AND project_id=? AND id=?
            """,String.class,includeJoint,includeN09,policy==null?null:policy.toString(),ws,p,id));
    }
    private void assertN09Digest(JsonNode plan,boolean includeJoint,JsonNode policy,JsonNode changed){
        UUID id=uuid(plan,"planId");String expected=independentN09Digest(id,policy,includeJoint,true);
        assertEquals(plan.path("planHash").asText(),expected);assertNotEquals(expected,independentN09Digest(id,policy,includeJoint,false));
        String mutated=independentN09Digest(id,changed,includeJoint,true);assertNotEquals(expected,mutated);
        // Same immutable composite, only policy value altered in a pure digest experiment (no table write).
        assertEquals(mutated,scoped(ws,()->db.queryForObject("SELECT s6m_plan_digest(jsonb_populate_record(p,jsonb_build_object('n09_policy',?::jsonb))) FROM s6_stored_plan p WHERE p.id=?",String.class,changed==null?null:changed.toString(),id)));
    }
    private static String jointRow(LocalDate day,String query,String page,String impressions){return day+","+query+","+page+",USA,DESKTOP,0,"+impressions+",0,2\n";}
    private static final String J_HEADER="date,query,page,country,device,clicks,impressions,ctr,position\n";
    @Test void n09NativeSeedEchoReasonsPolicyLegacyAndIntegrity()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=previousPacificNoon();LocalDate day=pacific(obs);String id="v080-echo",seed="synthetic-v075-query-"+id,q1="synthetic-v080-question-"+id+"-01",q2="synthetic-v080-question-"+id+"-02",page="https://example.com/fixture-n09";
            var s=n09Original(mvc,"unicode",id,obs);
            // Same literal seed can be a question pair; duplicate native title only retains its first occurrence.
            String base=J_HEADER+jointRow(day,seed,page,"9007199254740991")+jointRow(day,q1,page,"8")+jointRow(day,q2,page,"0")+jointRow(day,q2.toUpperCase(Locale.ROOT),page,"12")+jointRow(day,q2+" ",page,"13")+jointRow(day,"synthetic-v080-e\u0301-question",page,"14")+jointRow(day,q2,"https://example.com/other", "15")+jointRow(day.minusDays(1),q2,page,"16")+jointRow(day,"nonmatching",page,"")+jointRow(day,seed,"https://example.com/other","21");
            var j=jointOriginal(mvc,day,base);var t=measuredN09(mvc,p,n09Request(j,s));var positive=assertN09Evidence(t,j,s,2,1);var actual=expectedPairs(j,s,1);assertEquals(1,actual.getFirst().gscOrdinal());assertEquals(2,actual.get(1).gscOrdinal());assertEquals(5,positive.path("evidenceIds").size());
            var jNfc=jointOriginal(mvc,day,base+jointRow(day,"synthetic-v080-é-question",page,"17"));assertN09Evidence(measuredN09(mvc,p,n09Request(jNfc,s)),jNfc,s,3,1);
            var missing=n09Request(j,s);missing.remove("n09Policy");var absentPolicy=measuredN09(mvc,p,missing);assertFalse(absentPolicy.plan().has("n09Policy"));assertN09Rule(absentPolicy,"N09_OWNER_MARKET_SEED_POLICY_REQUIRED",0,"OWNER_DECLARED_N09_MARKET_SEED_POLICY");
            assertTrue(scoped(ws,()->db.queryForObject("SELECT n09_policy IS NULL FROM s6_stored_plan WHERE id=?",Boolean.class,uuid(absentPolicy.plan(),"planId"))));
            assertN09Digest(t.plan(),false,n09Policy(1),n09Policy(2));assertN09Digest(absentPolicy.plan(),false,null,n09Policy(1));
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs");
            var invalids=new ArrayList<JsonNode>();invalids.add(json.getNodeFactory().nullNode());invalids.add(json.createArrayNode());invalids.add(json.createObjectNode());invalids.add(n09Policy(0));invalids.add(n09Policy(1001));invalids.add(n09Policy(1).put("seedRowOrdinal",1.5));invalids.add(n09Policy(1).put("seedRowOrdinal","1"));invalids.add(n09Policy(1).put("country","ZZZ"));invalids.add(n09Policy(1).put("country","usa"));invalids.add(n09Policy(1).put("country","DEU"));invalids.add(n09Policy(1).put("locationCode",0));invalids.add(n09Policy(1).put("locationCode",2841));invalids.add(n09Policy(1).put("device","TABLET"));invalids.add(n09Policy(1).put("device","MOBILE"));invalids.add(n09Policy(1).put("ownerDeclaredMarketPair",false));invalids.add(n09Policy(1).put("extra",true));
            var removed=n09Policy(1);removed.remove("country");invalids.add(removed);
            for(var bad:invalids){var input=n09Request(j,s);input.set("n09Policy",bad);error(writeStored(mvc,plans,ws,OWNER,input,null,true),400,"INVALID_N09_POLICY");}
            var unused=request(cfg,List.of("N-04"),featureChoice(s));unused.set("n09Policy",n09Policy(1));error(writeStored(mvc,plans,ws,OWNER,unused,null,true),400,"INVALID_N09_POLICY");
            var lateSeed=n09Request(j,s);lateSeed.set("n09Policy",n09Policy(1000));assertN09Rule(measuredN09(mvc,p,lateSeed),"N09_RETAINED_POSITIVE_SEED_ROW_REQUIRED",0,"RETAINED_POSITIVE_GSC_SEED_ROW");
            for(int ordinal:List.of(3,9)){var nonpositive=n09Request(j,s);nonpositive.set("n09Policy",n09Policy(ordinal));assertN09Rule(measuredN09(mvc,p,nonpositive),"N09_RETAINED_POSITIVE_SEED_ROW_REQUIRED",0,"RETAINED_POSITIVE_GSC_SEED_ROW");}
            var different=n09Request(j,s);different.set("n09Policy",n09Policy(2));assertN09Rule(measuredN09(mvc,p,different),"N09_SEED_QUERY_MISMATCH",0,"EXACT_SEED_SERP_QUERY_IDENTITY");
            var jDay=jointOriginal(mvc,day,J_HEADER+jointRow(day.minusDays(1),seed,page,"7"));assertN09Rule(measuredN09(mvc,p,n09Request(jDay,s)),"N09_SEED_PT_DAY_MISMATCH",0,"SAME_REPORTED_PT_DAY");
            var corrected=n09Original(mvc,"corrected",id,obs);assertN09Rule(measuredN09(mvc,p,n09Request(j,corrected)),"N09_SERP_CORRECTION_REPORTED",0,"SERP_WITHOUT_REPORTED_CORRECTION");
            var unavailable=n09Original(mvc,"unavailable",id,obs);assertN09Rule(measuredN09(mvc,p,n09Request(j,unavailable)),"N09_SERP_RETAINED_ITEMS_REQUIRED",0,"RETAINED_NATIVE_SERP_ITEMS");
            var empty=n09Original(mvc,"empty",id,obs);assertN09Rule(measuredN09(mvc,p,n09Request(j,empty)),"NO_RETAINED_N09_QUESTION_PAIR",0,"RETAINED_N09_LITERAL_QUESTION_PAIRS");
            var stale=n09Original(mvc,"corrected",id,obs.minus(31,ChronoUnit.DAYS));assertN09Rule(measuredN09(mvc,p,n09Request(j,stale)),"N09_FRESH_SOURCES_REQUIRED",0,"FRESH_STANDALONE_SERP_REPORT");
            var stalenop=n09Request(j,stale);stalenop.remove("n09Policy");assertN09Rule(measuredN09(mvc,p,stalenop),"N09_OWNER_MARKET_SEED_POLICY_REQUIRED",0,"OWNER_DECLARED_N09_MARKET_SEED_POLICY");
            var staleMismatch=n09Request(j,stale);staleMismatch.set("n09Policy",n09Policy(1).put("locationCode",2841));error(writeStored(mvc,plans,ws,OWNER,staleMismatch,null,true),400,"INVALID_N09_POLICY");
            var jStale=jointOriginal(mvc,pacific(obs.minus(31,ChronoUnit.DAYS)),J_HEADER+jointRow(pacific(obs.minus(31,ChronoUnit.DAYS)),seed,page,"7"));assertN09Rule(measuredN09(mvc,p,n09Request(jStale,stale)),"N09_FRESH_SOURCES_REQUIRED",0,"FRESH_GSC_JOINT_REPORT","FRESH_STANDALONE_SERP_REPORT");
            var absentJ=request(cfg,List.of(N09,"N-04"),featureChoice(s));assertN09Rule(measuredN09(mvc,p,absentJ),"OWNER_SELECTED_N09_SOURCES_REQUIRED",0,"OWNER_SELECTED_GSC_JOINT_REPORT");
            var absentBoth=request(cfg,List.of(N09,"N-01"),new Choice("GSC_QUERY_CSV",uuid(queryDense(mvc,p,cfg),"importId")));assertN09Rule(measuredN09(mvc,p,absentBoth),"OWNER_SELECTED_N09_SOURCES_REQUIRED",0,"OWNER_SELECTED_GSC_JOINT_REPORT","OWNER_SELECTED_STANDALONE_SERP_REPORT");
            var mixed=request(cfg,List.of(N09,"N-04","N-45"),jointChoice(j),featureChoice(s));mixed.set("n09Policy",n09Policy(1));var retained=measuredN09(mvc,p,mixed);var n09=assertN09Evidence(retained,j,s,2,1);
            for(String oldRule:List.of("N-04","N-45")){var other=rule(retained.rules(),oldRule);assertEquals("PARTIAL",other.path("verdict").asText());assertTrue(Collections.disjoint(strings(n09.path("evidenceIds")),strings(other.path("evidenceIds"))));}
            // New policy controls only N09. The old joint witness policy remains independent with the very same J.
            var jointMixed=request(cfg,List.of(N09,"N-05"),jointChoice(j),featureChoice(s));jointMixed.set("n09Policy",n09Policy(1));
            jointMixed.putArray("jointPolicies").addObject().put("ruleId","N-05").putArray("mappings").addObject().put("querySha256",textSha(seed)).put("country","USA").put("device","DESKTOP").put("expectedUrlSha256",textSha(page)).putArray("allowedAlternativeUrlSha256");
            var oldJoint=measuredN09(mvc,p,jointMixed);assertN09Evidence(oldJoint,j,s,2,1);assertEquals(jointMixed.path("jointPolicies"),oldJoint.plan().path("jointPolicies"));assertEquals("PARTIAL",rule(oldJoint.rules(),"N-05").path("verdict").asText());assertN09Digest(oldJoint.plan(),true,n09Policy(1),n09Policy(2));
            // Missing explicit original imports are unavailable, not no-data, regardless of optional policy.
            for(var ch:List.of(new Choice(JOINT_SRC,UUID.randomUUID()),new Choice(JOINT_SRC,j.previewId()),new Choice(FEATURE_SOURCE,UUID.randomUUID()))){var input=request(cfg,List.of(N09),ch,ch.source().equals(JOINT_SRC)?featureChoice(s):jointChoice(j));error(writeStored(mvc,plans,ws,OWNER,input,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");}
            var foreignJ=jointOriginal(mvc,ws2,day,jointCsv(day,List.of(seed)));var foreignS=n09Original(mvc,ws2,"seed","v080-foreign",obs);
            for(var foreign:List.of(request(cfg,List.of(N09),jointChoice(foreignJ),featureChoice(s)),request(cfg,List.of(N09),jointChoice(j),featureChoice(foreignS))))error(writeStored(mvc,plans,ws,OWNER,foreign,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            var pending=plan(mvc,p,mixed);String detail=runPath(p,retained.run());int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");
            // Actual scoped source becomes absent after a valid frozen plan: first launch is unavailable,
            // whereas immutable already-committed history and same-key replay must fail redacted integrity.
            String replayKey=scoped(ws,()->db.queryForObject("SELECT idem_key FROM s6_stored_run WHERE id=?",String.class,uuid(retained.run(),"runId")));
            for(var pair:List.of(Map.entry("s3_gsc_joint_import",j.id()),Map.entry("s3o_serp_advanced_import",s.selection().importId()))){
                String saved=scoped(ws,()->db.queryForObject("SELECT to_jsonb(r)::text FROM "+pair.getKey()+" r WHERE id=?",String.class,pair.getValue()));
                replaceDisposableN09Import(pair.getKey(),pair.getValue(),null);
                try{
                    error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"SOURCE_IMPORT_UNAVAILABLE");
                    for(String where:List.of(planPath(p,retained.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,where,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                    error(writeStored(mvc,runs,ws,OWNER,launch(retained.plan()),replayKey,true),500,"INVALID_STORED_SOURCE");
                    assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
                }finally{replaceDisposableN09Import(pair.getKey(),pair.getValue(),saved);}
                assertEquals(saved,scoped(ws,()->db.queryForObject("SELECT to_jsonb(r)::text FROM "+pair.getKey()+" r WHERE id=?",String.class,pair.getValue())));
                assertEquals(retained.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            }
            for(var pair:List.of(Map.entry("s3_gsc_joint_import",j.id()),Map.entry("s3o_serp_advanced_import",s.selection().importId()))){
                String orig=scoped(ws,()->db.queryForObject("SELECT request_sha256 FROM "+pair.getKey()+" WHERE id=?",String.class,pair.getValue()));
                replaceDisposableN09Request(pair.getKey(),pair.getValue(),"a".repeat(64));
                try{
                    error(writeStored(mvc,plans,ws,OWNER,missing,null,true),500,"INVALID_STORED_SOURCE");
                    for(String where:List.of(planPath(p,retained.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,where,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                    error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                    assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
                }finally{replaceDisposableN09Request(pair.getKey(),pair.getValue(),orig);}
                assertEquals(retained.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
            }
            // Runtime cannot rewrite frozen policy or source; independent read retains old pinned plan after rotation.
            assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->db.update("UPDATE s6_stored_plan SET n09_policy=NULL WHERE id=?",uuid(t.plan(),"planId"))));
            rotate(p);UUID next=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,plans,ws,OWNER,request(next,List.of(N09),jointChoice(j),featureChoice(s)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(retained.evidence(),success(getStored(mvc,detail+"/evidence",ws,VIEWER),200));
        }
    }
    private void replaceDisposableN09Import(String table,UUID id,String saved)throws SQLException{
        assertTrue(Set.of("s3_gsc_joint_import","s3o_serp_advanced_import").contains(table));
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");try(PreparedStatement p=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){p.setString(1,ws.toString());p.execute();}
                st.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");
                String statement=saved==null?"DELETE FROM "+table+" WHERE id=?":"INSERT INTO "+table+" SELECT (jsonb_populate_record(NULL::"+table+",?::jsonb)).*";
                try(PreparedStatement p=conn.prepareStatement(statement)){p.setObject(1,saved==null?id:saved);assertEquals(1,p.executeUpdate());}
                st.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");conn.commit();
            }catch(Throwable failure){conn.rollback();throw failure;}
        }
    }
    private void replaceDisposableHRequest(UUID id,String hash)throws SQLException{
        String table="s3_har_http_comparison_import";
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");try(PreparedStatement p=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){p.setString(1,ws.toString());p.execute();}
                st.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");
                try(PreparedStatement p=conn.prepareStatement("UPDATE "+table+" SET request_sha256=? WHERE id=?")){p.setString(1,hash);p.setObject(2,id);assertEquals(1,p.executeUpdate());}
                st.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");conn.commit();
            }catch(Throwable failure){conn.rollback();throw failure;}
        }
    }

    private void replaceDisposableN09Request(String table,UUID id,String hash)throws SQLException{
        assertTrue(Set.of("s3_gsc_joint_import","s3o_serp_advanced_import").contains(table));
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");try(PreparedStatement p=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){p.setString(1,ws.toString());p.execute();}
                st.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");
                try(PreparedStatement p=conn.prepareStatement("UPDATE "+table+" SET request_sha256=? WHERE id=?")){p.setString(1,hash);p.setObject(2,id);assertEquals(1,p.executeUpdate());}
                st.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");conn.commit();
            }catch(Throwable failure){conn.rollback();throw failure;}
        }
    }

    private static String sqlState(Throwable failure){while(failure.getCause()!=null&&failure.getCause()!=failure)failure=failure.getCause();return assertInstanceOf(SQLException.class,failure).getSQLState();}
    private String n09Projection(String source,UUID imported,Instant at,int maxAge,boolean strict){
        if(JOINT_SRC.equals(source))return scoped(ws,()->db.queryForObject("SELECT s6ao_joint_source_data(?,?,?,?,?::timestamptz,?,?)::text",String.class,ws,p,cfg,imported,at.toString(),maxAge,strict));
        return scoped(ws,()->db.queryForObject("SELECT s6ao_serp_source_data(?,?,?,?,?,?::timestamptz,?,?)::text",String.class,ws,p,cfg,CATALOG,imported,at.toString(),maxAge,strict));
    }
    @Test void n09RawWriterCannotForgeEvidenceOrCommitAndOriginalProofBoundaries()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=previousPacificNoon();var s=n09Original(mvc,"seed","v080-raw",obs);var j=jointOriginal(mvc,pacific(obs),jointCsv(pacific(obs),List.of("synthetic-v075-query-v080-raw")));var t=measuredN09(mvc,p,n09Request(j,s));
            var r=assertN09Evidence(t,j,s,1,1);var actual=expectedPairs(j,s,1).getFirst();String jhash=j.receipt().path("normalizedSha256").asText(),shash=s.selection().normalizedSha256();
            for(String attack:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_HASH","WRONG_ORDINAL","OLD_KIND","DUPLICATE","PASS","BAD_REASON","BAD_MISSING","BAD_COUNT","FOREIGN_REF","REVERSED","DROP_PAIR","ORPHAN")){
                var pending=plan(mvc,p,n09Request(j,s));UUID id=UUID.randomUUID();var failure=assertThrows(RuntimeException.class,()->scoped(ws,()->{
                    UUID seed=rawN09StartWithSeed(pending,id,j,s,attack);
                    UUID jq=rawN09Leaf(id,JOINT_SRC,j.id(),jhash,QUERY_KIND,actual.gscOrdinal());
                    UUID sq=rawN09Leaf(id,FEATURE_SOURCE,s.selection().importId(),shash,QUESTION_KIND,actual.flatOrdinal());
                    if(attack.equals("DUPLICATE"))rawN09Leaf(id,JOINT_SRC,j.id(),jhash,QUERY_KIND,actual.gscOrdinal());
                    if(attack.equals("ORPHAN"))return true;
                    var refs=attack.equals("REVERSED")?List.of(seed,sq,jq):attack.equals("DROP_PAIR")?List.of(seed):attack.equals("FOREIGN_REF")?strings(r.path("evidenceIds")).stream().map(UUID::fromString).toList():List.of(seed,jq,sq);
                    db.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,'N-09','2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,0)
                        """,ws,p,id,attack.equals("PASS")?"PASS":"PARTIAL",attack.equals("BAD_REASON")?"[\"RULE_UNSUPPORTED\"]":r.path("reasonCodes").toString(),attack.equals("BAD_MISSING")?"[]":r.path("missingSources").toString(),json.valueToTree(refs).toString(),attack.equals("BAD_COUNT")?5:3);
                    return true;
                }),attack);
                if(attack.equals("DUPLICATE"))assertTrue(Set.of("P0001","23505").contains(sqlState(failure)),attack);
                else if(attack.equals("ORPHAN"))assertEquals("XX000",sqlState(failure));
                else if(attack.equals("WRONG_SOURCE"))assertTrue(Set.of("P0001","23514").contains(sqlState(failure)),attack);
                else assertEquals("P0001",sqlState(failure),attack);assertN09Rollback(id);
            }
            var legacy=plan(mvc,p,request(cfg,List.of("N-04"),featureChoice(s)));UUID legacyRun=UUID.randomUUID();var failure=assertThrows(RuntimeException.class,()->scoped(ws,()->{rawN09Run(legacy,legacyRun);rawN09Leaf(legacyRun,FEATURE_SOURCE,s.selection().importId(),shash,QUESTION_KIND,actual.flatOrdinal());return true;}));assertEquals("P0001",sqlState(failure));assertN09Rollback(legacyRun);
            // Old proof dates use actual report end next PT midnight on J and native whole-second S, elapsed inclusive.
            Instant jat=pacific(obs).plusDays(1).atStartOfDay(ZoneId.of("America/Los_Angeles")).toInstant().plus(90,ChronoUnit.DAYS),sat=obs.plus(30,ChronoUnit.DAYS);
            for(var k:List.of(Map.entry(JOINT_SRC,jat),Map.entry(FEATURE_SOURCE,sat))){UUID imported=k.getKey().equals(JOINT_SRC)?j.id():s.selection().importId();
                assertEquals("FRESH",json.readTree(n09Projection(k.getKey(),imported,k.getValue(),90,false)).path("source").path("freshness").asText());assertEquals("STALE",json.readTree(n09Projection(k.getKey(),imported,k.getValue().plusNanos(1000),90,false)).path("source").path("freshness").asText());
                for(boolean strict:List.of(true,false)){var e=assertThrows(org.springframework.dao.DataAccessException.class,()->n09Projection(k.getKey(),UUID.randomUUID(),k.getValue(),90,strict));assertEquals(strict?"P0002":"XX000",sqlState(e));assertTrue(e.getMostSpecificCause().getMessage().contains(strict?"SOURCE_IMPORT_UNAVAILABLE":"INVALID_STORED_SOURCE"));}
            }
            // Actual lock/cancellation from reading a held original source relation, not a fabricated SQL exception.
            for(var k:List.of(Map.entry(JOINT_SRC,"s3_gsc_joint_import"),Map.entry(FEATURE_SOURCE,"s3o_serp_advanced_import"))){
                UUID imported=k.getKey().equals(JOINT_SRC)?j.id():s.selection().importId();Instant at=Instant.parse(t.plan().path("createdAt").asText());
                try(Connection holding=migrator.getConnection()){
                    holding.setAutoCommit(false);try(Statement st=holding.createStatement()){
                        st.execute("SET LOCAL ROLE adops_owner");st.execute("LOCK TABLE "+k.getValue()+" IN ACCESS EXCLUSIVE MODE");
                        try{
                            for(String timeout:List.of("lock_timeout","statement_timeout")){
                                var blocked=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                                    db.queryForObject("SELECT set_config(?, '50ms', true)",String.class,timeout);
                                    return n09Projection(k.getKey(),imported,at,30,false);
                                }));assertEquals(timeout.equals("lock_timeout")?"55P03":"57014",sqlState(blocked));
                                var pg=assertInstanceOf(org.postgresql.util.PSQLException.class,blocked.getMostSpecificCause());
                                String proof=k.getKey().equals(JOINT_SRC)?"s6ao_joint_source_data":"s6ao_serp_source_data";
                                // A fresh JDBC session can block while the proof compiles its declared
                                // original table rowtype, before the SQL SELECT names that relation.
                                assertNotNull(pg.getServerErrorMessage());assertNotNull(pg.getServerErrorMessage().getWhere());
                                assertTrue(pg.getServerErrorMessage().getWhere().contains(proof),"Cancellation must come from the blocked original-source proof");
                            }
                        }finally{holding.rollback();}
                    }
                }
            }
            assertTrue(scoped(ws,()->db.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,uuid(t.run(),"runId"))));
        }
    }
    private UUID rawN09StartWithSeed(JsonNode pending,UUID id,JointOriginal j,FeatureOriginal s,String attack){
        rawN09Run(pending,id);return rawN09Leaf(id,attack.equals("WRONG_SOURCE")?FEATURE_SOURCE:JOINT_SRC,attack.equals("WRONG_IMPORT")?UUID.randomUUID():j.id(),attack.equals("WRONG_HASH")?"a".repeat(64):j.receipt().path("normalizedSha256").asText(),attack.equals("OLD_KIND")?"QUERY_PAGE_DAY":SEED_KIND,attack.equals("WRONG_ORDINAL")?2:1);
    }

    // V083 native import differs only in the independently declared PAGE time window. Old aiPageImport/f09Page callers are unchanged.
    private AiPageOriginal n12Page(MockMvc mvc,String rawCsv,String scope,String type,boolean declaredFinal,LocalDate end,int days,String country,String device,String pageEquals)throws Exception{
        byte[] raw=rawCsv.getBytes(StandardCharsets.UTF_8);var body=aiPageBody(cfg,raw,scope,type,declaredFinal,end);
        body.put("startDate",end.minusDays(days-1L).toString());if(country!=null)body.put("country",country);if(device!=null)body.put("device",device);if(pageEquals!=null)body.put("pageEquals",pageEquals);
        var preview=success(writeStored(mvc,path(p,"gsc-page-import-previews"),ws,OWNER,body,null,true),201);
        var confirm=json.createObjectNode().put("previewId",preview.path("previewId").asText()).put("previewHash",preview.path("previewHash").asText()).put("confirmOwnerUpload",true);
        var imported=success(writeStored(mvc,path(p,"gsc-page-imports"),ws,OWNER,confirm,key(),true),201);
        var view=imported.path("result");assertEquals(preview.path("result"),view);assertEquals(raw.length,view.path("rawFileBytes").asInt());
        assertEquals(FixtureRegistry.sha(raw),view.path("rawFileSha256").asText());assertFalse(view.toString().contains("https://example.com/"));
        assertEquals(preview.path("previewId"),imported.path("previewId"));assertNotEquals(imported.path("previewId"),imported.path("importId"));
        UUID id=uuid(imported,"importId");
        var persisted=scoped(ws,()->db.queryForMap("""
            SELECT pr.receipt::text AS receipt,octet_length(pr.receipt::text)::bigint AS bytes FROM s3_gsc_page_import i JOIN s3_gsc_page_preview pr ON
            (i.workspace_id,i.project_id,i.preview_id,i.preview_hash,i.created_by)=(pr.workspace_id,pr.project_id,pr.id,pr.preview_hash,pr.created_by)
            WHERE i.workspace_id=? AND i.project_id=? AND i.id=? AND pr.config_version_id=? AND i.status='COMPLETED'
            """,ws,p,id,cfg));
        var receipt=json.readTree((String)persisted.get("receipt"));
        assertEquals(preview.path("previewId"),receipt.path("importId"));assertEquals(view.path("rows"),receipt.path("rows"));
        assertEquals(view.path("rowCount"),receipt.path("returnedRows"));assertTrue(receipt.path("normalizedSha256").asText().matches("[0-9a-f]{64}"));
        assertEquals(days-1,java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(receipt.path("declared").path("startDate").asText()),LocalDate.parse(receipt.path("declared").path("endDate").asText())));
        Arrays.fill(raw,(byte)0);return new AiPageOriginal(receipt,id,view.path("rawFileBytes").asInt(),((Number)persisted.get("bytes")).longValue());
    }
    private LocalDate n12Today(){return db.queryForObject("SELECT (clock_timestamp() AT TIME ZONE 'America/Los_Angeles')::date",LocalDate.class);}
    private AiPageOriginal n12Page(MockMvc mvc,String raw)throws Exception{return n12Page(mvc,raw,"OVERALL","WEB",true,n12Today().minusDays(2),90,null,null,null);}
    private MeasuredFeatureRun measuredN12(MockMvc mvc,JsonNode body)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,p,body);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(p,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,p,plan,key());long launchMs=elapsed(start);
        String detail=runPath(p,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(N12NativeFixture.REV,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V083 secured operation including launch COMMIT must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertN12Rule(MeasuredFeatureRun t,String reason,int matches,String...extra){
        var r=rule(t.rules(),N12NativeFixture.RULE);fields(r,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount");
        assertEquals("COMPLETED",r.path("status").asText());assertEquals(matches==0?"NO_DATA":"PARTIAL",r.path("verdict").asText());assertFalse(r.path("complete").asBoolean());
        assertEquals(List.of(reason),strings(r.path("reasonCodes")));assertEquals(N12NativeFixture.missing(extra),strings(r.path("missingSources")));
        assertEquals(matches*2,r.path("matchedEvidenceCount").asInt());assertEquals(Math.max(0,2*(matches-50)),r.path("omittedEvidenceCount").asInt());
        assertEquals(2*Math.min(matches,50),r.path("evidenceIds").size());assertEquals(r.path("evidenceIds").size(),new HashSet<>(strings(r.path("evidenceIds"))).size());
        assertEquals(2*Math.min(matches,50),scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND kind IN (?,?)",Integer.class,ws,p,uuid(t.run(),"runId"),N12NativeFixture.PK,N12NativeFixture.OK)));
        return r;
    }
    private JsonNode assertN12Evidence(MeasuredFeatureRun t,AiPageOriginal page,F09NativeFixture.Original open,int matches){
        var expected=N12NativeFixture.pairs(page.receipt(),open.receipt());assertEquals(matches,expected.size());
        var r=assertN12Rule(t,N12NativeFixture.POS,matches);var actual=f09Evidence(t,r);var gsrc=oneSource(t.plan(),AI_SOURCE);var osrc=oneSource(t.plan(),"OPENSEO");
        var declared=page.receipt().path("declared");Instant reportEnd=LocalDate.parse(declared.path("endDate").asText()).plusDays(1).atStartOfDay(ZoneId.of("America/Los_Angeles")).toInstant();
        Instant completed=Instant.parse(open.receipt().path("metadata").path("completedAt").asText());
        assertEquals(page.id().toString(),gsrc.path("importId").asText());assertEquals(open.id().toString(),osrc.path("importId").asText());
        assertEquals("FRESH",gsrc.path("freshness").asText());assertEquals("FRESH",osrc.path("freshness").asText());
        assertEquals(reportEnd,Instant.parse(gsrc.path("observationAt").asText()));assertEquals(completed,Instant.parse(osrc.path("observationAt").asText()));
        for(int i=0;i<Math.min(50,matches);i++){
            int gi=expected.get(i).get(0),oi=expected.get(i).get(1);var g=actual.get(i*2);var o=actual.get(i*2+1);var row=page.receipt().path("rows").get(gi-1);var originalOpen=open.receipt().path("pages").get(oi-1);
            fields(g,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","gscN12PageRow");
            fields(o,"evidenceId","source","importId","normalizedSha256","kind","ordinal","openSeoN12PageRow");
            assertEquals(N12NativeFixture.PK,g.path("kind").asText());assertEquals(N12NativeFixture.OK,o.path("kind").asText());
            assertEquals(AI_SOURCE,g.path("source").asText());assertEquals("OPENSEO",o.path("source").asText());
            assertEquals("OWNER_UPLOADED_UNVERIFIED",g.path("sourceTrust").asText());assertEquals(gsrc.path("importId"),g.path("importId"));assertEquals(osrc.path("importId"),o.path("importId"));
            assertEquals(gsrc.path("normalizedSha256"),g.path("normalizedSha256"));assertEquals(osrc.path("normalizedSha256"),o.path("normalizedSha256"));
            assertEquals(gi,g.path("ordinal").asInt());assertEquals(oi,o.path("ordinal").asInt());
            var gt=g.path("gscN12PageRow");var ot=o.path("openSeoN12PageRow");
            fields(gt,"pageOrdinal","openSeoPageOrdinal","clicks","clicksZeroEncoded","impressions","impressionsZeroEncoded","startDate","endDate","reportEndAt","ownerDeclaredFilterFree");
            fields(ot,"pageOrdinal","gscPageOrdinal","statusCode","fetchClass","sameDomain","providerReportedIndexable","auditCompletedAt");
            assertEquals(gi,gt.path("pageOrdinal").asInt());assertEquals(oi,gt.path("openSeoPageOrdinal").asInt());assertEquals(oi,ot.path("pageOrdinal").asInt());assertEquals(gi,ot.path("gscPageOrdinal").asInt());
            assertTrue(row.path("clicks").isNull());assertTrue(gt.path("clicks").isNull());assertTrue(gt.path("clicksZeroEncoded").booleanValue());assertTrue(strings(row.path("zeroEncoded")).contains("CLICKS"));
            assertEquals(row.path("impressions"),gt.path("impressions"));assertEquals(strings(row.path("zeroEncoded")).contains("IMPRESSIONS"),gt.path("impressionsZeroEncoded").booleanValue());
            assertEquals(declared.path("startDate"),gt.path("startDate"));assertEquals(declared.path("endDate"),gt.path("endDate"));
            assertEquals(reportEnd,Instant.parse(gt.path("reportEndAt").asText()));assertTrue(gt.path("ownerDeclaredFilterFree").booleanValue());assertEquals(completed,Instant.parse(ot.path("auditCompletedAt").asText()));
            assertEquals(200,ot.path("statusCode").asInt());assertEquals("OK",ot.path("fetchClass").asText());assertTrue(ot.path("sameDomain").booleanValue());assertTrue(ot.path("providerReportedIndexable").booleanValue());
            assertFalse(gt.toString().contains(row.path("urlSha256").asText()));assertFalse(ot.toString().contains(originalOpen.path("urlSha256").asText()));assertFalse(ot.toString().contains(originalOpen.path("idSha256").asText()));assertFalse(gt.toString().contains("https://"));
        }
        assertTrue(scoped(ws,()->db.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,uuid(t.run(),"runId"))));return r;
    }
    @Test void v083SparseNativeEncodedZeroDistinctKindsAndExactPriorSelection()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);var page=n12Page(mvc,N12NativeFixture.SMALL);var open=N12NativeFixture.importOpen(db,json,tm,ws,p,cfg,OWNER,f09Tls,databaseObservation());
            assertEquals(11,page.receipt().path("rows").size());assertEquals(11,open.receipt().path("pages").size());assertEquals(4,open.calls());
            assertEquals(List.of(List.of(1,4),List.of(4,1),List.of(5,9)),N12NativeFixture.pairs(page.receipt(),open.receipt()));
            var pure=measuredN12(mvc,request(cfg,List.of(N12NativeFixture.RULE),aiChoice(page),openChoice(open)));assertN12Evidence(pure,page,open,3);
            var prior=measuredF09(mvc,p,request(cfg,List.of(F09),aiChoice(page),openChoice(open)));
            assertF09Evidence(p,prior,page,open,4); // 1,2,7,11, including unavailable clicks
            var mixed=measuredN12(mvc,request(cfg,List.of(F09,N12NativeFixture.RULE),aiChoice(page),openChoice(open)));
            assertF09Evidence(p,mixed,page,open,4);assertN12Evidence(mixed,page,open,3);
            assertEquals(14,mixed.evidence().path("total").asInt());
            var a=f09Evidence(prior,rule(prior.rules(),F09)).stream().map(x->{var n=(ObjectNode)x.deepCopy();n.remove("evidenceId");return n;}).toList();
            var b=f09Evidence(mixed,rule(mixed.rules(),F09)).stream().map(x->{var n=(ObjectNode)x.deepCopy();n.remove("evidenceId");return n;}).toList();assertEquals(a,b);
            var q=new Choice("GSC_QUERY_CSV",uuid(queryDense(mvc,p,cfg),"importId"));
            for(var choices:List.of(List.of(q),List.of(q,aiChoice(page)),List.of(q,openChoice(open)))){
                var no=measuredN12(mvc,request(cfg,List.of(N12NativeFixture.RULE,"N-01"),choices.toArray(Choice[]::new)));
                var missing=new ArrayList<String>();if(!choices.contains(aiChoice(page)))missing.add("OWNER_SELECTED_GSC_PAGE_REPORT");if(!choices.contains(openChoice(open)))missing.add("OWNER_SELECTED_OPENSEO_AUDIT");
                assertN12Rule(no,"OWNER_SELECTED_N12_SOURCES_REQUIRED",0,missing.toArray(String[]::new));assertEquals(100,no.evidence().path("total").asInt());
            }
            var h=hOriginal(mvc,cfg,"extended",databaseObservation(),"all");
            var historicalPrior=measuredH(mvc,request(cfg,List.of("M-24"),h.choice()));
            var hMix=measuredN12(mvc,request(cfg,List.of(N12NativeFixture.RULE,"M-24"),aiChoice(page),h.choice(),openChoice(open)));
            assertHRule(hMix,"M-24",h,"FRESH");assertN12Evidence(hMix,page,open,3);
            assertEquals(historicalPrior.evidence().path("total").asInt()+6,hMix.evidence().path("total").asInt());
            assertEquals("stored-import-evaluator-v39",scoped(ws,()->db.queryForObject("SELECT s6ar_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,uuid(hMix.plan(),"planId"))));
            for(var bad:List.of(request(cfg,List.of(N12NativeFixture.RULE),aiChoice(page)),request(cfg,List.of(N12NativeFixture.RULE),openChoice(open)),request(cfg,List.of(N12NativeFixture.RULE),aiChoice(page),openChoice(open),q),request(cfg,List.of(N12NativeFixture.RULE),aiChoice(page),new Choice("OPENSEO",page.id()))))
                error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,bad,null,true),400,null);
        }
    }
    @Test void denseV083WithExactV082SharedCorpus667PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=previousPacificNoon();List<Selection> selected=new ArrayList<>();
            var feature=n09Original(mvc,"dense","v080-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v080-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);assertEquals(2039951,bytes);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=n12Page(mvc,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,databaseObservation());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var completed=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var crawl=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed.minusSeconds(120).minusNanos(7_000),completed,777,500,500);
            var lh=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredAll(),500);
            var queries=denseQueries("v080-shared-feature");var j=jointOriginal(mvc,pacific(obs),jointCsv(pacific(obs),queries));
            assertEquals(1000,j.receipt().path("rows").size());for(int i=0;i<1000;i++)assertEquals(textSha(queries.get(i)),j.receipt().path("rows").get(i).path("querySha256").asText());
            assertEquals(50,feature.receipt().path("counts").path("paaQuestions").asInt());assertEquals(100,feature.raw().path("items").size());assertEquals(90920,j.csvBytes());assertEquals(342019,j.receiptBytes());
            var har=hOriginal(mvc,cfg,"dense",databaseObservation(),"all");
            assertEquals(101,har.mask().file().path("nativeEntriesCount").asInt());assertEquals(210756,har.mask().file().path("nativeFileBytes").asInt());assertEquals(4020,har.mask().file().path("manifestFileBytes").asInt());assertEquals(46408,har.mask().bytes().length);assertEquals(50,har.mask().count("retainedPairCount"));
            var body=request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15","S-17","S-07",N09,"M-24","M-X3",N12NativeFixture.RULE),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature),new Choice("CRAWLSEO",crawl.id()),new Choice("LIGHTHOUSE_REPORT",lh.id()),jointChoice(j),har.choice());body.set("n09Policy",n09Policy(1));
            var t=measuredN12(mvc,body);
            assertEquals(9,t.plan().path("sources").size());assertEquals(12,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,N12NativeFixture.REV,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var s17=assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",crawl);
            var s07=assertS07Rule(t,LighthouseReportInventoryNativeFixture.POS,lh);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09),s17,s07))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(418,union.size());var n09=assertN09Evidence(t,j,feature,50,1);for(String id:strings(n09.path("evidenceIds")))assertTrue(union.add(id));assertEquals(517,union.size());
            assertHSnapshot(t,har,"FRESH");for(String name:List.of("M-24","M-X3"))for(String id:strings(assertHRule(t,name,har,"FRESH").path("evidenceIds")))assertTrue(union.add(id));assertEquals(567,union.size());for(String id:strings(assertN12Evidence(t,page,open,166).path("evidenceIds")))assertTrue(union.add(id));assertEquals(667,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            assertEquals(500,crawl.result().issues().size());assertEquals(1,crawl.dials());assertEquals(68982,crawl.rawBytes());assertEquals(152229,lh.rawBytes());
            assertEquals(1,count(ws,"s3_crawlseo_import"));
            UUID pid=uuid(t.plan(),"planId");
            var v40=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ar_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,pid)));
            assertEquals(json.readTree(scoped(ws,()->db.queryForObject("SELECT sources::text FROM s6_stored_plan WHERE id=?",String.class,pid))),v40);assertEquals(9,v40.size());
            assertEquals("stored-import-evaluator-v39",scoped(ws,()->db.queryForObject("SELECT s6ar_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,pid)));
            var priorRules=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ar_residual_rules(evaluator_revision,rule_ids)::text FROM s6_stored_plan WHERE id=?",String.class,pid)));
            var outer=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6aq_residual_sources('stored-import-evaluator-v39',?::jsonb,?::jsonb)::text",String.class,priorRules.toString(),v40.toString())));
            assertEquals(8,outer.size());assertFalse(outer.toString().contains(har.id().toString()));assertTrue(outer.toString().contains(j.id().toString()));assertTrue(outer.toString().contains(feature.selection().importId().toString()));
            var rules38=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6aq_residual_rules('stored-import-evaluator-v39',?::jsonb)::text",String.class,priorRules.toString())));
            var prior=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ao_residual_sources('stored-import-evaluator-v38',?::jsonb,?::jsonb)::text",String.class,rules38.toString(),outer.toString())));
            assertEquals(7,prior.size());assertFalse(prior.toString().contains(j.id().toString()));assertTrue(prior.toString().contains(feature.selection().importId().toString()));
            var rules37=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ao_residual_rules('stored-import-evaluator-v38',?::jsonb)::text",String.class,rules38.toString())));
            var projected=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_sources('stored-import-evaluator-v37',?::jsonb,?::jsonb)::text",String.class,rules37.toString(),prior.toString())));
            assertEquals(6,projected.size());assertTrue(projected.toString().contains(crawl.id().toString()));assertFalse(projected.toString().contains(lh.id().toString()));
            var rules36=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_rules('stored-import-evaluator-v37',?::jsonb)::text",String.class,rules37.toString())));
            var inner=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6am_residual_sources('stored-import-evaluator-v36',?::jsonb,?::jsonb)::text",String.class,rules36.toString(),projected.toString())));
            assertEquals(5,inner.size());assertFalse(inner.toString().contains(crawl.id().toString()));
            f09Timing("n12-shared-v082",page,open,10,bytes,667,t);n09Timing("n12-mixed",j,feature,t,50,667,bytes);assertEquals(1,count(ws,"s3_gsc_joint_import"));
            assertEquals(1,count(ws,"s3_lighthouse_report_import"));
            assertEquals(300,lh.receipt().audits().stream().mapToInt(x->x.retainedItemCount()).sum());
            long lhReceiptBytes=scoped(ws,()->db.queryForObject("SELECT pg_column_size(receipt)::bigint FROM s3_lighthouse_report_preview WHERE id=?",Long.class,lh.previewId()));
            System.out.printf(Locale.ROOT,"V083 mixed S07 native fixture physicalRefs=667 lighthouseReported=1500 lighthouseRetained=300 lighthouseRawBytes=%d lighthouseReceiptBytes=%d crawlRows=%d crawlRawBytes=%d crawlDials=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",lh.rawBytes(),lhReceiptBytes,crawl.result().issues().size(),crawl.rawBytes(),crawl.dials(),t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            hTiming(har,t,667,"C667");
            System.out.printf(Locale.ROOT,"N12 native fixture scenario=C667 pairs=166 matched=332 omitted=232 retained=100 physicalRefs=667 createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            assertEquals(t.plan().path("planHash").asText(),independentN09Digest(uuid(t.plan(),"planId"),n09Policy(1),false,true));
            assertFeatureRollingQuota(mvc,obs);
        }
    }
    @Test void v083AllFiniteReasonsFreshnessAndExactOriginalScope()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);LocalDate today=n12Today(),end=today.minusDays(2);
            var open=N12NativeFixture.importOpen(db,json,tm,ws,p,cfg,OWNER,f09Tls,databaseObservation());
            String one=N12NativeFixture.HEAD+"https://example.com/n12/one,0,1,0%,4\n";
            var normal=n12Page(mvc,one,"OVERALL","WEB",true,today.minusDays(1),90,null,null,null);assertN12Evidence(measuredN12(mvc,request(cfg,List.of(N12NativeFixture.RULE),aiChoice(normal),openChoice(open))),normal,open,1);
            // 9 additional legitimate imports; total ten per scope, no quota changes.
            for(String scenario:List.of("scope","short","not-final","current","stale","country","device","page","empty")){
                boolean scope=scenario.equals("scope");String raw=scope?"URL,Clicks,Impressions,CTR\nhttps://example.com/n12/one,0,1,0%\n":scenario.equals("empty")?N12NativeFixture.HEAD:one;
                var source=n12Page(mvc,raw,scope?"GENERATIVE_AI":"OVERALL","WEB",!scenario.equals("not-final"),scenario.equals("current")?today:scenario.equals("stale")?end.minusDays(31):end,scenario.equals("short")?89:90,scenario.equals("country")?"USA":null,scenario.equals("device")?"DESKTOP":null,scenario.equals("page")?"https://example.com/n12/one":null);
                var no=measuredN12(mvc,request(cfg,List.of(N12NativeFixture.RULE),aiChoice(source),openChoice(open)));
                String reason=switch(scenario){case "scope"->"N12_GSC_SCOPE_INCOMPATIBLE";case "short","not-final","current"->"N12_GSC_PERIOD_NOT_DECLARED_COMPLETE";case "stale"->"N12_FRESH_SOURCES_REQUIRED";case "country","device","page"->"N12_GSC_DECLARED_FILTERS_PRESENT";default->"NO_RETAINED_N12_ENCODED_ZERO_PAGE_PAIR";};
                String missing=switch(scenario){case "scope"->"GSC_WEB_OVERALL_PAGE_SCOPE";case "short","not-final","current"->"COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD";case "stale"->"FRESH_GSC_PAGE_REPORT";case "country","device","page"->"GSC_FILTER_FREE_OWNER_DECLARATION";default->"RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS";};
                assertN12Rule(no,reason,0,missing);assertEquals(0,no.evidence().path("total").asInt());
            }
            // Original report end is a Pacific midnight; exact elapsed-second freshness with microsecond cutoff.
            Instant anchor=LocalDate.parse(normal.receipt().path("declared").path("endDate").asText()).plusDays(1).atStartOfDay(ZoneId.of("America/Los_Angeles")).toInstant();
            Instant oAnchor=Instant.parse(open.receipt().path("metadata").path("completedAt").asText());
            for(int age:List.of(1,30,90)){
                for(boolean late:List.of(false,true)){
                    var pageProjection=json.readTree(n12Projection(AI_SOURCE,normal.id(),anchor.plusSeconds(age*86400L).plusNanos(late?1000:0),age,false));
                    var openProjection=json.readTree(n12Projection("OPENSEO",open.id(),oAnchor.plusSeconds(age*86400L).plusNanos(late?1000:0),age,false));
                    assertEquals(late?"STALE":"FRESH",pageProjection.path("source").path("freshness").asText());
                    assertEquals(late?"STALE":"FRESH",openProjection.path("source").path("freshness").asText());
                }
            }
        }
    }
    private String n12Projection(String source,UUID imported,Instant at,int maxAge,boolean strict){
        assertTrue(Set.of(AI_SOURCE,"OPENSEO").contains(source));
        String fn=source.equals(AI_SOURCE)?"s6ak_gsc_ai_source_data":"s6al_openseo_source_data";
        return scoped(ws,()->db.queryForObject("SELECT "+fn+"(?,?,?,?,?::timestamptz,?,?)::text",String.class,ws,p,cfg,imported,at.toString(),maxAge,strict));
    }
    @Test void v083StrictOriginalProofProjectedAwayCorruptionAndHistoricalReplay()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);var page=n12Page(mvc,N12NativeFixture.SMALL);var open=N12NativeFixture.importOpen(db,json,tm,ws,p,cfg,OWNER,f09Tls,databaseObservation());
            var q=new Choice("GSC_QUERY_CSV",uuid(queryDense(mvc,p,cfg),"importId"));
            var full=request(cfg,List.of("N-01",N12NativeFixture.RULE),q,aiChoice(page),openChoice(open));
            var mixed=measuredN12(mvc,full);assertN12Evidence(mixed,page,open,3);
            var pending=plan(mvc,p,full);
            String replay=scoped(ws,()->db.queryForObject("SELECT idem_key FROM s6_stored_run WHERE id=?",String.class,uuid(mixed.run(),"runId")));
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs"),detail=runPath(p,mixed.run());
            error(writeStored(mvc,plans,ws,VIEWER,full,null,true),403,null);
            error(getStored(mvc,detail,ws2,OWNER),404,"STORED_RUN_NOT_FOUND");
            for(var bad:List.of(request(cfg,List.of("N-01",N12NativeFixture.RULE),q,new Choice(AI_SOURCE,UUID.randomUUID()),openChoice(open)),request(cfg,List.of("N-01",N12NativeFixture.RULE),q,aiChoice(page),new Choice("OPENSEO",UUID.randomUUID()))))
                error(writeStored(mvc,plans,ws,OWNER,bad,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            for(String source:List.of(AI_SOURCE,"OPENSEO")){
                boolean isPage=AI_SOURCE.equals(source);var one=request(cfg,List.of("N-01",N12NativeFixture.RULE),q,isPage?aiChoice(page):openChoice(open));var absent=measuredN12(mvc,one);
                assertN12Rule(absent,"OWNER_SELECTED_N12_SOURCES_REQUIRED",0,isPage?"OWNER_SELECTED_OPENSEO_AUDIT":"OWNER_SELECTED_GSC_PAGE_REPORT");
                var corrupt=(ObjectNode)(isPage?page.receipt():open.receipt()).deepCopy();
                if(isPage){((ObjectNode)corrupt.path("rows").get(0)).putArray("zeroEncoded").add("CTR").add("CLICKS");replaceDisposableAiPage(p,page.id(),corrupt.toString());}
                else {((ObjectNode)corrupt.path("sources").get(0)).put("rawResponseSha256","0".repeat(64));replaceDisposableF09Open(p,open.id(),corrupt.toString(),null);}
                try{
                    int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");
                    for(var body:List.of(one,full))error(writeStored(mvc,plans,ws,OWNER,body,null,true),500,"INVALID_STORED_SOURCE");
                    for(String url:List.of(planPath(p,mixed.plan()),detail,detail+"/rules",detail+"/evidence",planPath(p,absent.plan()),runPath(p,absent.run())))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                    error(writeStored(mvc,runs,ws,OWNER,launch(mixed.plan()),replay,true),500,"INVALID_STORED_SOURCE");
                    error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                    assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
                }finally{if(isPage)replaceDisposableAiPage(p,page.id(),page.receipt().toString());else replaceDisposableF09Open(p,open.id(),open.receipt().toString(),open.digest());}
                assertEquals(absent.evidence(),storedRead(mvc,runPath(p,absent.run())+"/evidence"));assertEquals(mixed.evidence(),storedRead(mvc,detail+"/evidence"));assertEquals(mixed.run(),run(mvc,p,mixed.plan(),replay));
            }
            // Physically absent selected PAGE import is legitimate current unavailability but historical integrity loss.
            String absentPage=removeDisposableN12Row("s3_gsc_page_import",page.id());
            try{
                error(writeStored(mvc,plans,ws,OWNER,full,null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
                error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"SOURCE_IMPORT_UNAVAILABLE");
                for(String url:List.of(planPath(p,mixed.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                error(writeStored(mvc,runs,ws,OWNER,launch(mixed.plan()),replay,true),500,"INVALID_STORED_SOURCE");
            }finally{restoreDisposableN12Row("s3_gsc_page_import",absentPage);}
            // Claimed completed OpenSEO original with missing result/event/response is admitted-but-corrupt, not 409.
            for(String table:List.of("s3_openseo_result","s3_openseo_event","s3_openseo_response")){
                String original=removeDisposableN12Row(table,open.id());
                try{
                    int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");
                    error(writeStored(mvc,plans,ws,OWNER,full,null,true),500,"INVALID_STORED_SOURCE");
                    error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE");
                    for(String url:List.of(planPath(p,mixed.plan()),detail,detail+"/rules",detail+"/evidence"))error(getStored(mvc,url,ws,VIEWER),500,"INVALID_STORED_SOURCE");
                    error(writeStored(mvc,runs,ws,OWNER,launch(mixed.plan()),replay,true),500,"INVALID_STORED_SOURCE");
                    assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
                }finally{restoreDisposableN12Row(table,original);}
                assertEquals(mixed.evidence(),storedRead(mvc,detail+"/evidence"));
            }
            Instant at=Instant.parse(mixed.plan().path("createdAt").asText());
            for(String relation:List.of("s3_gsc_page_preview","s3_openseo_result")){
                try(Connection holding=migrator.getConnection()){
                    holding.setAutoCommit(false);try(Statement st=holding.createStatement()){
                        st.execute("SET LOCAL ROLE adops_owner");st.execute("LOCK TABLE "+relation+" IN ACCESS EXCLUSIVE MODE");
                        try{
                            for(String timeout:List.of("lock_timeout","statement_timeout"))for(boolean strict:List.of(false,true)){
                                var blocked=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                                    db.queryForObject("SELECT set_config(?, '50ms', true)",String.class,timeout);
                                    return n12Projection(relation.startsWith("s3_gsc")?AI_SOURCE:"OPENSEO",relation.startsWith("s3_gsc")?page.id():open.id(),at,30,strict);
                                }));
                                assertEquals(timeout.equals("lock_timeout")?"55P03":"57014",sqlState(blocked));
                                UUID blockedRun=UUID.randomUUID();
                                var entireBoundary=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                                    db.queryForObject("SELECT set_config(?, '50ms', true)",String.class,timeout);
                                    if(strict){rawN09Run(pending,blockedRun);return true;}
                                    return db.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,uuid(mixed.plan(),"planId"));
                                }));
                                assertEquals(timeout.equals("lock_timeout")?"55P03":"57014",sqlState(entireBoundary));
                            }
                        }finally{holding.rollback();}
                    }
                }
            }
            rotate(p);UUID next=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            error(writeStored(mvc,plans,ws,OWNER,request(next,List.of(N12NativeFixture.RULE),aiChoice(page),openChoice(open)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE");
            assertEquals(mixed.run(),run(mvc,p,mixed.plan(),replay));assertEquals(mixed.evidence(),storedRead(mvc,detail+"/evidence"));
        }
    }

    // Disposable committed original rows only; no FK or RLS disabled. Exact original row restored before subsequent tests.
    private String removeDisposableN12Row(String table,UUID id)throws SQLException{
        String selector=switch(table){case "s3_gsc_page_import"->"id=?";case "s3_openseo_result"->"import_id=?";
            case "s3_openseo_event"->"import_id=? AND event='COMPLETED'";
            case "s3_openseo_response"->"import_id=? AND intent_id=(SELECT id FROM s3_openseo_intent i WHERE i.workspace_id=t.workspace_id AND i.project_id=t.project_id AND i.import_id=t.import_id AND i.sequence=1)";
            default->throw new AssertionError("Unexpected disposable source table");};
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);var ownerDb=new JdbcTemplate(new org.springframework.jdbc.datasource.SingleConnectionDataSource(conn,true));
            try{ownerDb.execute("SET LOCAL ROLE adops_owner");ownerDb.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());
                ownerDb.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");
                String original=ownerDb.queryForObject("DELETE FROM "+table+" t WHERE workspace_id=? AND project_id=? AND "+selector+" RETURNING to_jsonb(t)::text",String.class,ws,p,id);
                ownerDb.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");conn.commit();return original;
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }
    private void restoreDisposableN12Row(String table,String original)throws SQLException{
        assertTrue(Set.of("s3_gsc_page_import","s3_openseo_result","s3_openseo_event","s3_openseo_response").contains(table));
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);var ownerDb=new JdbcTemplate(new org.springframework.jdbc.datasource.SingleConnectionDataSource(conn,true));
            try{ownerDb.execute("SET LOCAL ROLE adops_owner");ownerDb.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());
                ownerDb.execute("ALTER TABLE "+table+" DISABLE TRIGGER USER");
                assertEquals(1,ownerDb.update("INSERT INTO "+table+" SELECT (jsonb_populate_record(NULL::"+table+",?::jsonb)).*",original));
                ownerDb.execute("ALTER TABLE "+table+" ENABLE TRIGGER USER");conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }
    @Test void v083RawWriterCannotForgePairedOrdinalPartitionAndAtomicCommit()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);var page=n12Page(mvc,N12NativeFixture.SMALL);var open=N12NativeFixture.importOpen(db,json,tm,ws,p,cfg,OWNER,f09Tls,databaseObservation());
            var body=request(cfg,List.of(N12NativeFixture.RULE),aiChoice(page),openChoice(open));var valid=measuredN12(mvc,body);var good=assertN12Evidence(valid,page,open,3);
            String ph=page.receipt().path("normalizedSha256").asText(),oh=open.digest();
            for(String attack:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_HASH","WRONG_KIND","ZERO","TOO_LARGE","AMBIGUOUS","UNAVAILABLE","DUPLICATE","REVERSED","DROP","PASS","BAD_REASON","BAD_MISSING","BAD_COUNT","FOREIGN_REF","ORPHAN")){
                var pending=plan(mvc,p,body);UUID id=UUID.randomUUID();
                var failure=assertThrows(RuntimeException.class,()->scoped(ws,()->{
                    rawN09Run(pending,id);
                    UUID a=rawN09Leaf(id,attack.equals("WRONG_SOURCE")?"OPENSEO":AI_SOURCE,attack.equals("WRONG_IMPORT")?UUID.randomUUID():page.id(),attack.equals("WRONG_HASH")?"0".repeat(64):ph,
                        attack.equals("WRONG_KIND")?F09_PAGE:N12NativeFixture.PK,switch(attack){case "ZERO"->0;case "TOO_LARGE"->1001;case "AMBIGUOUS"->6;case "UNAVAILABLE"->2;default->1;});
                    UUID b=rawN09Leaf(id,"OPENSEO",open.id(),oh,N12NativeFixture.OK,4);
                    UUID c1=rawN09Leaf(id,AI_SOURCE,page.id(),ph,N12NativeFixture.PK,4),d=rawN09Leaf(id,"OPENSEO",open.id(),oh,N12NativeFixture.OK,1);
                    UUID e=rawN09Leaf(id,AI_SOURCE,page.id(),ph,N12NativeFixture.PK,5),f=rawN09Leaf(id,"OPENSEO",open.id(),oh,N12NativeFixture.OK,9);
                    if(attack.equals("DUPLICATE"))rawN09Leaf(id,AI_SOURCE,page.id(),ph,N12NativeFixture.PK,1);
                    if(attack.equals("ORPHAN"))return true;
                    List<UUID> refs=switch(attack){case "REVERSED"->List.of(b,a,c1,d,e,f);case "DROP"->List.of(a,b,c1,d,e);
                        case "FOREIGN_REF"->strings(good.path("evidenceIds")).stream().map(UUID::fromString).toList();default->List.of(a,b,c1,d,e,f);};
                    db.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,'N-12','2026-12-23-v1','COMPLETED',?,false,?::jsonb,?::jsonb,?::jsonb,?,0)
                        """,ws,p,id,attack.equals("PASS")?"PASS":"PARTIAL",attack.equals("BAD_REASON")?"[\"RULE_UNSUPPORTED\"]":good.path("reasonCodes").toString(),
                        attack.equals("BAD_MISSING")?"[]":good.path("missingSources").toString(),json.valueToTree(refs).toString(),attack.equals("BAD_COUNT")?7:6);return true;
                }),attack);
                if(attack.equals("ORPHAN"))assertEquals("XX000",sqlState(failure),attack);
                else if(attack.equals("DUPLICATE"))assertTrue(Set.of("P0001","23505").contains(sqlState(failure)),attack);
                else if(Set.of("WRONG_SOURCE","WRONG_KIND","ZERO","TOO_LARGE").contains(attack))assertTrue(Set.of("P0001","23514").contains(sqlState(failure)),attack);
                else assertEquals("P0001",sqlState(failure),attack);assertN09Rollback(id);
            }
            var legacy=plan(mvc,p,request(cfg,List.of(F09),aiChoice(page),openChoice(open)));UUID id=UUID.randomUUID();
            assertEquals("P0001",sqlState(assertThrows(RuntimeException.class,()->scoped(ws,()->{rawN09Run(legacy,id);rawN09Leaf(id,AI_SOURCE,page.id(),ph,N12NativeFixture.PK,1);return true;}))));assertN09Rollback(id);
            // The 51st qualifying pair is valid in the source yet outside the exact persisted prefix.
            var dense=n12Page(mvc,F09NativeFixture.denseCsv(false));
            var denseOpen=F09NativeFixture.importOpen(db,json,tm,ws,p,cfg,OWNER,true,Files.createDirectory(f09Tls.resolve("n12-dense-rejection")),databaseObservation());
            var pairs=N12NativeFixture.pairs(dense.receipt(),denseOpen.receipt());assertEquals(166,pairs.size());assertEquals(List.of(153,348),pairs.get(50));
            var crowded=plan(mvc,p,request(cfg,List.of(N12NativeFixture.RULE),aiChoice(dense),openChoice(denseOpen)));
            for(boolean gsc:List.of(true,false)){
                UUID late=UUID.randomUUID();
                var err=assertThrows(RuntimeException.class,()->scoped(ws,()->{
                    rawN09Run(crowded,late);
                    rawN09Leaf(late,gsc?AI_SOURCE:"OPENSEO",gsc?dense.id():denseOpen.id(),gsc?dense.receipt().path("normalizedSha256").asText():denseOpen.digest(),gsc?N12NativeFixture.PK:N12NativeFixture.OK,gsc?153:348);
                    return true;
                }));assertEquals("P0001",sqlState(err));assertN09Rollback(late);
            }
        }
    }
    /** Seed a separate historical graph exactly once: do not age/rewrite any committed row or
     * replace a production function. All table/RLS/child/deferred commit proofs stay active.
     * Only the four insert-time clock guards are suspended during the initial synthetic archive seed. */
    @Test void v083ExpiredSameKeyReplayPreservesExactFrozenNoEvidenceGraph()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant previewAt=databaseObservation().minusSeconds(3600);
            var stamp=java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSS'Z'",Locale.ROOT).withZone(ZoneOffset.UTC);
            String parsed=stamp.format(previewAt.minusSeconds(1)),created=stamp.format(previewAt),previewExpiry=stamp.format(previewAt.plusSeconds(900));
            String imported=stamp.format(previewAt.plusSeconds(1)),planAt=stamp.format(previewAt.plusSeconds(2)),planExpiry=stamp.format(previewAt.plusSeconds(902)),runAt=stamp.format(previewAt.plusSeconds(3));
            UUID preview=UUID.randomUUID(),source=UUID.randomUUID(),planId=UUID.randomUUID(),runId=UUID.randomUUID();String importKey=key(),idem=key();
            var mask=HarHttpComparisonFreshNativeFixture.make("extended",previewAt.minusSeconds(3600),"unavailable");
            var receipt=HarHttpComparisonFixture.receipt((ObjectNode)mask.file(),ws,p,cfg,preview,parsed);
            receipt.put("fileSha256",HarHttpComparisonFixture.sha(mask.bytes())).put("fileBytes",mask.bytes().length);HarHttpComparisonFixture.rehash(receipt,false,false);
            String previewHash=HarHttpComparisonFixture.previewHash(receipt,OWNER,created,previewExpiry),sourceHash=HarHttpComparisonFixture.requestHash(ws,p,OWNER,importKey,preview,previewHash);
            Map<String,String> clocks=new LinkedHashMap<>();clocks.put("s3_har_http_comparison_preview","s6ap_har_http_comparison_preview_insert");clocks.put("s3_har_http_comparison_import","s6ap_har_http_comparison_import_insert");clocks.put("s6_stored_plan","s6_plan_insert");clocks.put("s6_stored_run","s6_run_insert");
            try(Connection conn=migrator.getConnection()){
                conn.setAutoCommit(false);var ownerDb=new JdbcTemplate(new org.springframework.jdbc.datasource.SingleConnectionDataSource(conn,true));
                try{
                    ownerDb.execute("SET LOCAL ROLE adops_owner");ownerDb.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());
                    for(var e:clocks.entrySet())ownerDb.execute("ALTER TABLE "+e.getKey()+" DISABLE TRIGGER "+e.getValue());
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s3_har_http_comparison_preview(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,created_by,receipt,created_at,expires_at,preview_hash,already_held_native_report,authorized_project_scope,no_personal_secrets_or_restricted_data,acknowledge_unverified_and_no_coverage)
                        VALUES(?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?::jsonb,?::timestamptz,?::timestamptz,?,true,true,true,true)
                        """,ws,p,preview,cfg,receipt.path("fileSha256").asText(),receipt.path("nativeFileSha256").asText(),receipt.path("bindingSha256").asText(),receipt.path("declarationSha256").asText(),OWNER,receipt.toString(),created,previewExpiry,previewHash));
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s3_har_http_comparison_import(workspace_id,project_id,id,preview_id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by,created_at,confirm_import,idem_key,request_sha256)
                        VALUES(?,?,?,?,?,'2026-12-23-v1',?,?,?,?,?,?,?::timestamptz,true,?,?)
                        """,ws,p,source,preview,cfg,receipt.path("fileSha256").asText(),receipt.path("nativeFileSha256").asText(),receipt.path("bindingSha256").asText(),receipt.path("declarationSha256").asText(),previewHash,OWNER,imported,importKey,sourceHash));
                    assertTrue(ownerDb.queryForObject("SELECT s6ap_har_http_comparison_import_proof(pr,i) FROM s3_har_http_comparison_import i JOIN s3_har_http_comparison_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.id=?",Boolean.class,source));
                    String sources=ownerDb.queryForObject("SELECT jsonb_build_array(s6aq_source_data(?,?,?,?,?,?::timestamptz,30,false)->'source')::text",String.class,ws,p,cfg,CATALOG,source,planAt);
                    // Independently encode the mixed V40 plan digest with lawful absent N12 sources, with no projected n09Policy key.
                    String hash=ownerDb.queryForObject("""
                        SELECT encode(sha256(convert_to(jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision','stored-import-evaluator-v40',
                          'workspaceId',?::uuid,'projectId',?::uuid,'planId',?::uuid,'createdBy',?::text,'configVersionId',?::uuid,'catalogVersionId','2026-12-23-v1',
                          'createdEpoch',extract(epoch FROM ?::timestamptz),'expiresEpoch',extract(epoch FROM ?::timestamptz),'ruleIds','["M-24","M-X3","N-12"]'::jsonb,
                          'sources',?::jsonb,'maxAgeDays',30,'importantUrlSha256','[]'::jsonb)::text,'UTF8')),'hex')
                        """,String.class,ws,p,planId,OWNER,cfg,planAt,planExpiry,sources);
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_plan(workspace_id,project_id,id,config_version_id,catalog_version,created_by,evaluator_revision,rule_ids,sources,max_age_days,important_url_sha256,created_at,expires_at,plan_hash,graph_policies,joint_policies,elmo_leader_policy,n09_policy)
                        VALUES(?,?,?,?,'2026-12-23-v1',?,'stored-import-evaluator-v40','["M-24","M-X3","N-12"]',?::jsonb,30,'[]',?::timestamptz,?::timestamptz,?,'[]',NULL,NULL,NULL)
                        """,ws,p,planId,cfg,OWNER,sources,planAt,planExpiry,hash));
                    assertTrue(ownerDb.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,planId));
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_run(workspace_id,project_id,id,plan_id,created_by,plan_hash,idem_key,request_sha256,created_at,finished_at)
                        VALUES(?,?,?,?,?,?,?,encode(sha256(convert_to(jsonb_build_object('planId',?::uuid,'planHash',?::text)::text,'UTF8')),'hex'),?::timestamptz,?::timestamptz)
                        """,ws,p,runId,planId,OWNER,hash,idem,planId,hash,runAt,runAt));
                    for(String rule:List.of("M-24","M-X3"))assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,?,'2026-12-23-v1','COMPLETED','NO_DATA',false,?::jsonb,?::jsonb,'[]',0,0)
                        """,ws,p,runId,rule,json.valueToTree(List.of("NO_"+HarHttpComparisonFreshNativeFixture.noFamily(rule))).toString(),json.valueToTree(HarHttpComparisonFreshNativeFixture.missing(rule,HarHttpComparisonFreshNativeFixture.noFamily(rule))).toString()));
                    assertEquals(1,ownerDb.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,'N-12','2026-12-23-v1','COMPLETED','NO_DATA',false,'["OWNER_SELECTED_N12_SOURCES_REQUIRED"]',?::jsonb,'[]',0,0)
                        """,ws,p,runId,json.valueToTree(N12NativeFixture.missing("OWNER_SELECTED_GSC_PAGE_REPORT","OWNER_SELECTED_OPENSEO_AUDIT")).toString()));
                    // PostgreSQL forbids ALTER TABLE while deferred trigger events are pending (55006).
                    // Flush the actual untouched atomic constraint against the complete graph, then restore
                    // all four clock guards and the default deferral before committing the seed.
                    ownerDb.execute("SET CONSTRAINTS s6_run_atomic IMMEDIATE");
                    for(var e:clocks.entrySet())ownerDb.execute("ALTER TABLE "+e.getKey()+" ENABLE TRIGGER "+e.getValue());
                    ownerDb.execute("SET CONSTRAINTS s6_run_atomic DEFERRED");
                    assertTrue(ownerDb.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,runId));
                    conn.commit();
                }catch(Throwable failure){conn.rollback();throw failure;}
            }
            assertTrue(scoped(ws,()->db.queryForObject("SELECT clock_timestamp()>expires_at FROM s6_stored_plan WHERE id=?",Boolean.class,planId)));
            var before=scoped(ws,()->db.queryForList("SELECT to_jsonb(p)::text FROM s6_stored_plan p WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_rule_result r WHERE run_id=? ORDER BY 1",String.class,planId,runId,runId));
            var plan=storedRead(mvc,path(p,"stored-import-plans")+"/"+planId);assertEquals(N12NativeFixture.REV,plan.path("evaluatorRevision").asText());assertEquals(plan.path("planHash").asText(),independentN09Digest(planId,null,false,false));
            String detail=path(p,"stored-import-runs")+"/"+runId;var saved=storedRead(mvc,detail);var rules=storedRead(mvc,detail+"/rules");var evidence=storedRead(mvc,detail+"/evidence");
            for(String rule:List.of("M-24","M-X3")){var row=rule(rules,rule);assertEquals("NO_DATA",row.path("verdict").asText());assertEquals(List.of("NO_"+HarHttpComparisonFreshNativeFixture.noFamily(rule)),strings(row.path("reasonCodes")));assertTrue(row.path("evidenceIds").isEmpty());}
            var n12=rule(rules,N12NativeFixture.RULE);assertEquals("NO_DATA",n12.path("verdict").asText());assertEquals(List.of("OWNER_SELECTED_N12_SOURCES_REQUIRED"),strings(n12.path("reasonCodes")));assertEquals(N12NativeFixture.missing("OWNER_SELECTED_GSC_PAGE_REPORT","OWNER_SELECTED_OPENSEO_AUDIT"),strings(n12.path("missingSources")));assertTrue(n12.path("evidenceIds").isEmpty());
            assertEquals(0,evidence.path("total").asInt());assertEquals(saved,run(mvc,p,plan,idem));
            error(writeStored(mvc,path(p,"stored-import-runs"),ws,OWNER,launch(plan),key(),true),409,"STORED_PLAN_STALE");
            assertEquals(plan,storedRead(mvc,planPath(p,plan)));assertEquals(rules,storedRead(mvc,detail+"/rules"));assertEquals(evidence,storedRead(mvc,detail+"/evidence"));
            assertEquals(before,scoped(ws,()->db.queryForList("SELECT to_jsonb(p)::text FROM s6_stored_plan p WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_run r WHERE id=? UNION ALL SELECT to_jsonb(r)::text FROM s6_stored_rule_result r WHERE run_id=? ORDER BY 1",String.class,planId,runId,runId)));
        }
    }

    private FeatureOriginal n08Original(MockMvc mvc,UUID workspace,String variant,String id,Instant observation)throws Exception{
        byte[] raw=N08NativeFixture.nativeMask(variant,id,observation);
        try{
            var mask=json.readTree(raw);assertEquals(observation.toString(),mask.path("observedAt").asText());assertEquals(textSha("synthetic-v075-query-"+id),mask.path("querySha256").asText());
            var pr=success(writeStored(mvc,path(p,"serp-advanced-import-previews"),workspace,OWNER,json.readTree(upload(raw,cfg)),null,true),201);
            var confirm=json.createObjectNode().put("previewId",pr.path("previewId").asText()).put("previewHash",pr.path("previewHash").asText()).put("confirmImport",true);
            var im=success(writeStored(mvc,path(p,"serp-advanced-imports"),workspace,OWNER,confirm,key(),true),201);
            assertEquals(pr.path("receipt"),im.path("receipt"));assertEquals(mask.path("nativeFileSha256"),im.path("receipt").path("nativeFileSha256"));
            assertEquals(mask.path("nativeFileBytes"),im.path("receipt").path("nativeFileBytes"));assertEquals(mask.path("items"),im.path("receipt").path("items"));
            return new FeatureOriginal(new Selection(uuid(im,"importId"),im.path("receipt").path("normalizedSha256").asText()),mask,im.path("receipt"));
        }finally{Arrays.fill(raw,(byte)0);}
    }
    private FeatureOriginal n08Original(MockMvc mvc,String variant,String id,Instant observation)throws Exception{return n08Original(mvc,ws,variant,id,observation);}
    private ObjectNode n08Request(UUID config,List<String> rules,List<String> important,Choice... choices){
        var body=request(config,rules,choices);body.putArray("importantUrlSha256").addAll((com.fasterxml.jackson.databind.node.ArrayNode)json.valueToTree(important));return body;
    }
    private MeasuredFeatureRun measuredN08(MockMvc mvc,JsonNode body)throws Exception{
        long start=System.nanoTime();JsonNode plan=plan(mvc,p,body);long createMs=elapsed(start);
        start=System.nanoTime();JsonNode planRead=storedRead(mvc,planPath(p,plan));long getPlanMs=elapsed(start);
        start=System.nanoTime();JsonNode run=run(mvc,p,plan,key());long launchMs=elapsed(start);
        String detail=runPath(p,run);
        start=System.nanoTime();JsonNode runRead=storedRead(mvc,detail);long getRunMs=elapsed(start);
        start=System.nanoTime();JsonNode rules=storedRead(mvc,detail+"/rules");long rulesMs=elapsed(start);
        start=System.nanoTime();JsonNode evidence=storedRead(mvc,detail+"/evidence");long evidenceMs=elapsed(start);
        assertEquals(plan,planRead);assertEquals(run,runRead);assertEquals(N08NativeFixture.REV,run.path("evaluatorRevision").asText());
        assertTrue(java.util.stream.LongStream.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs).max().orElseThrow()<=15000,
            "Every actual V084 secured operation including launch COMMIT must pass existing 15s budget: "+List.of(createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs));
        return new MeasuredFeatureRun(plan,run,rules,evidence,createMs,getPlanMs,launchMs,getRunMs,rulesMs,evidenceMs);
    }
    private JsonNode assertN08Evidence(MeasuredFeatureRun t,FeatureOriginal source,N08NativeFixture.Oracle expected)throws Exception{
        var rule=rule(t.rules(),N08NativeFixture.RULE);
        fields(rule,"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount");
        boolean positive=expected.matched()>0;
        assertEquals("COMPLETED",rule.path("status").asText());assertEquals(positive?"PARTIAL":"NO_DATA",rule.path("verdict").asText());assertFalse(rule.path("complete").asBoolean());
        assertEquals(List.of(expected.reason()),strings(rule.path("reasonCodes")));assertEquals(N08NativeFixture.missing(expected.reason()),strings(rule.path("missingSources")));
        assertEquals(expected.matched(),rule.path("matchedEvidenceCount").asInt());assertEquals(expected.matched()-expected.ordinals().size(),rule.path("omittedEvidenceCount").asInt());
        assertEquals(expected.ordinals().size(),rule.path("evidenceIds").size());assertEquals(rule.path("evidenceIds").size(),new HashSet<>(strings(rule.path("evidenceIds"))).size());
        var actual=f09Evidence(t,rule);
        assertEquals(expected.ordinals(),actual.stream().map(x->x.path("ordinal").asInt()).toList());
        if(source!=null){
            var ss=oneSource(t.plan(),FEATURE_SOURCE);var at=Instant.parse(t.plan().path("createdAt").asText());
            boolean stale=Instant.parse(source.receipt().path("observedAt").asText()).isBefore(at.minusSeconds(Math.min(30,t.plan().path("maxAgeDays").asInt())*86400L));
            assertEquals(expected,N08NativeFixture.oracle(source.receipt(),strings(t.plan().path("importantUrlSha256")),stale));
            assertEquals(source.selection().importId().toString(),ss.path("importId").asText());assertEquals(source.selection().normalizedSha256(),ss.path("normalizedSha256").asText());
            assertEquals(stale?"STALE":"FRESH",ss.path("freshness").asText());
            var bound=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6as_bound_serp(p)::text FROM s6_stored_plan p WHERE id=?",String.class,uuid(t.plan(),"planId"))));
            fields(bound,"source","receipt","proof");assertEquals(source.receipt(),bound.path("receipt"));
            assertEquals(source.selection().importId().toString(),bound.path("source").path("importId").asText());
            for(int i=0;i<actual.size();i++){
                var ev=actual.get(i);fields(ev,"evidenceId","source","importId","normalizedSha256","kind","ordinal","sourceTrust","serpN08OrganicRow");
                assertEquals(N08NativeFixture.KIND,ev.path("kind").asText());assertEquals(FEATURE_SOURCE,ev.path("source").asText());
                assertEquals("OWNER_UPLOADED_UNVERIFIED",ev.path("sourceTrust").asText());assertEquals(ss.path("importId"),ev.path("importId"));assertEquals(ss.path("normalizedSha256"),ev.path("normalizedSha256"));
                int ordinal=expected.ordinals().get(i);var typed=ev.path("serpN08OrganicRow");
                fields(typed,"itemOrdinal","role","rankGroup","rankAbsolute","page","position","observedAt","locationCode","languageCode","device","os");
                assertEquals(i==0?N08NativeFixture.OWN_ROLE:N08NativeFixture.PEER_ROLE,typed.path("role").asText());
                var orig=java.util.stream.StreamSupport.stream(source.receipt().path("items").spliterator(),false).filter(x->x.path("itemOrdinal").asInt()==ordinal).findFirst().orElseThrow();
                for(String k:List.of("itemOrdinal","rankGroup","rankAbsolute","page","position"))assertEquals(orig.path(k),typed.path(k));
                for(String k:List.of("observedAt","locationCode","languageCode","device","os"))assertEquals(source.receipt().path(k),typed.path(k));
                assertFalse(typed.toString().contains(orig.path("url").path("urlSha256").asText()));assertFalse(typed.toString().contains(orig.path("url").path("hostSha256").asText()));assertFalse(typed.toString().contains("https://"));
            }
        }else assertEquals(N08NativeFixture.ABSENT,expected.reason());
        assertEquals(expected.ordinals().size(),scoped(ws,()->db.queryForObject("SELECT count(*)::int FROM s6_stored_evidence WHERE workspace_id=? AND project_id=? AND run_id=? AND kind=?",Integer.class,ws,p,uuid(t.run(),"runId"),N08NativeFixture.KIND)));
        assertTrue(scoped(ws,()->db.queryForObject("SELECT s6m_run_proof(?,?,?)",Boolean.class,ws,p,uuid(t.run(),"runId"))));return rule;
    }
    private N08NativeFixture.Oracle n08No(String reason){return new N08NativeFixture.Oracle(reason,0,List.of());}
    private JsonNode withoutEvidenceId(JsonNode ev){var n=(ObjectNode)ev.deepCopy();n.remove("evidenceId");return n;}
    @Test void v084NativeSparseDedupFiniteReasonsAndPriorExactSelection()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=previousPacificNoon();var own=textSha(N08NativeFixture.OWN);var target=List.of(own);
            var sparse=n08Original(mvc,"sparse","v084-sparse",obs);var expected=new N08NativeFixture.Oracle(N08NativeFixture.POS,8,List.of(4,8,6,9,10,11));
            var body=n08Request(cfg,List.of(N08NativeFixture.RULE),target,featureChoice(sparse));
            var t=measuredN08(mvc,body);assertN08Evidence(t,sparse,expected);assertEquals(6,t.evidence().path("total").asInt());assertEquals(target,strings(t.plan().path("importantUrlSha256")));
            assertEquals(t.plan().path("planHash").asText(),independentN09Digest(uuid(t.plan(),"planId"),null,false,false));
            var prior=measuredFeature(mvc,p,request(cfg,List.of("N-04"),featureChoice(sparse)));
            var both=measuredN08(mvc,n08Request(cfg,List.of("N-04",N08NativeFixture.RULE),target,featureChoice(sparse)));
            assertN08Evidence(both,sparse,expected);
            var oldResult=rule(prior.rules(),"N-04");var newResult=rule(both.rules(),"N-04");
            assertEquals(f09Evidence(prior,oldResult).stream().map(this::withoutEvidenceId).toList(),f09Evidence(both,newResult).stream().map(this::withoutEvidenceId).toList());
            var a=(ObjectNode)oldResult.deepCopy();var b=(ObjectNode)newResult.deepCopy();a.remove("evidenceIds");b.remove("evidenceIds");assertEquals(a,b);
            var q=new Choice("GSC_QUERY_CSV",uuid(queryDense(mvc,p,cfg),"importId"));
            var absent=measuredN08(mvc,n08Request(cfg,List.of("N-01",N08NativeFixture.RULE),target,q));assertN08Evidence(absent,null,n08No(N08NativeFixture.ABSENT));assertEquals(100,absent.evidence().path("total").asInt());
            var projected=measuredN08(mvc,n08Request(cfg,List.of("N-01",N08NativeFixture.RULE),target,q,featureChoice(sparse)));assertN08Evidence(projected,sparse,expected);assertEquals(106,projected.evidence().path("total").asInt());
            var before=rule(absent.rules(),"N-01");var after=rule(projected.rules(),"N-01");
            assertEquals(f09Evidence(absent,before).stream().map(this::withoutEvidenceId).toList(),f09Evidence(projected,after).stream().map(this::withoutEvidenceId).toList());
            assertEquals(List.of("GSC_QUERY_CSV"),json.readTree(scoped(ws,()->db.queryForObject("SELECT s6as_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,uuid(projected.plan(),"planId")))).findValuesAsText("source"));
            var twoTargets=List.of(own,textSha(N08NativeFixture.OTHER));var wrongTarget=List.of(textSha("https://peer-b.example.com/fixture-item"));
            for(var item:List.of(Map.entry(List.<String>of(),N08NativeFixture.UNDECLARED),Map.entry(twoTargets,N08NativeFixture.MULTIPLE),Map.entry(wrongTarget,N08NativeFixture.NO_OWN))){
                var no=measuredN08(mvc,n08Request(cfg,List.of(N08NativeFixture.RULE),item.getKey(),featureChoice(sparse)));assertN08Evidence(no,sparse,n08No(item.getValue()));assertEquals(0,no.evidence().path("total").asInt());
            }
            for(String variant:List.of("three","four","two","noeligible","corrected","conflicting","stale")){
                var f=n08Original(mvc,variant.equals("stale")?"sparse":variant,"v084-"+variant,variant.equals("stale")?obs.minusSeconds(31*86400L):obs);
                var outcome=switch(variant){
                    case "three"->new N08NativeFixture.Oracle(N08NativeFixture.POS,4,List.of(4,8,6,9));
                    case "four"->new N08NativeFixture.Oracle(N08NativeFixture.POS,5,List.of(4,8,6,9,10));
                    case "two"->n08No(N08NativeFixture.INSUFFICIENT);
                    case "noeligible"->n08No(N08NativeFixture.EMPTY);
                    case "corrected"->n08No(N08NativeFixture.CORRECTED);
                    case "stale"->n08No(N08NativeFixture.STALE);
                    default->n08No(N08NativeFixture.AMBIGUOUS);
                };
                var result=measuredN08(mvc,n08Request(cfg,List.of(N08NativeFixture.RULE),variant.equals("corrected")||variant.equals("conflicting")?List.of():target,featureChoice(f)));
                assertN08Evidence(result,f,outcome);assertEquals(outcome.ordinals().size(),result.evidence().path("total").asInt());
            }
            for(var bad:List.of(n08Request(cfg,List.of(N08NativeFixture.RULE),target,q),n08Request(cfg,List.of(N08NativeFixture.RULE),target,q,featureChoice(sparse)),n08Request(cfg,List.of(N08NativeFixture.RULE,"N-12"),target,featureChoice(sparse)))){
                error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,bad,null,true),400,null);
            }
            for(String policy:List.of("graphPolicies","jointPolicies","elmoLeaderPolicy","n09Policy")){
                var bad=body.deepCopy();bad.putNull(policy);error(writeStored(mvc,path(p,"stored-import-plans"),ws,OWNER,bad,null,true),400,null);
            }

            // Preserve the actual old important-URL consumers with a second hash that
            // identifies a retained OpenSEO 404, but does not match an own SERP row.
            var open=f09Open(p,cfg,false,false,databaseObservation());
            var commitments=java.util.stream.Stream.of(own,textSha("https://example.com/f09/three")).sorted().toList();
            var oldNames=List.of("M-06","M-X2");
            var oldPlan=plan(mvc,p,n08Request(cfg,oldNames,commitments,openChoice(open)));
            var oldRun=run(mvc,p,oldPlan,key());String oldDetail=runPath(p,oldRun);
            var oldTimed=new MeasuredFeatureRun(oldPlan,oldRun,storedRead(mvc,oldDetail+"/rules"),storedRead(mvc,oldDetail+"/evidence"),0,0,0,0,0,0);
            var mixed=measuredN08(mvc,n08Request(cfg,List.of("M-06","M-X2",N08NativeFixture.RULE),commitments,openChoice(open),featureChoice(sparse)));
            assertN08Evidence(mixed,sparse,expected);assertEquals(commitments,strings(mixed.plan().path("importantUrlSha256")));assertEquals(oldPlan.path("importantUrlSha256"),mixed.plan().path("importantUrlSha256"));
            assertEquals("FAIL",rule(oldTimed.rules(),"M-06").path("verdict").asText());
            assertTrue(strings(rule(oldTimed.rules(),"M-06").path("reasonCodes")).contains("IMPORTANT_URL_HTTP_ERROR"));
            for(String name:oldNames){
                var oldRule=rule(oldTimed.rules(),name);var newRule=rule(mixed.rules(),name);
                assertEquals(f09Evidence(oldTimed,oldRule).stream().map(this::withoutEvidenceId).toList(),f09Evidence(mixed,newRule).stream().map(this::withoutEvidenceId).toList());
                var oldCopy=(ObjectNode)oldRule.deepCopy();var newCopy=(ObjectNode)newRule.deepCopy();oldCopy.remove("evidenceIds");newCopy.remove("evidenceIds");assertEquals(oldCopy,newCopy);
            }
            assertEquals(8,count(ws,"s3o_serp_advanced_import"));
        }
    }
    @Test void denseV084WithExactV083SharedCorpus673PhysicalRefsSixSecuredOperations()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);Instant obs=previousPacificNoon();List<Selection> selected=new ArrayList<>();
            var feature=n09Original(mvc,"dense","v080-shared-feature",obs);selected.add(feature.selection());
            for(int i=0;i<9;i++)selected.add(hostOriginal(mvc,p,cfg,"joint","v080-dense-"+i,9,obs));
            long bytes=selectedFeatureBytes(p,cfg,selected);
            assertTrue(bytes>=(SerpCorpusReceipt.MAX_SOURCE_BYTES*95L+99)/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES);assertEquals(2039951,bytes);
            var saved=corpus(mvc,p,cfg,selected);assertEquals(10,saved.path("receipt").path("eligibleDepth10Count").asInt());
            var page=n12Page(mvc,F09NativeFixture.denseCsv(false));var open=f09Open(p,cfg,true,true,databaseObservation());
            var query=queryDense(mvc,p,cfg);Choice q=new Choice("GSC_QUERY_CSV",uuid(query,"importId"));
            var completed=databaseObservation().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
            var crawl=CrawlSeoCompletionNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed.minusSeconds(120).minusNanos(7_000),completed,777,500,500);
            var lh=LighthouseReportInventoryNativeFixture.create(db,tm,json,ws,p,cfg,OWNER,completed,ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredAll(),500);
            var queries=denseQueries("v080-shared-feature");var j=jointOriginal(mvc,pacific(obs),jointCsv(pacific(obs),queries));
            assertEquals(1000,j.receipt().path("rows").size());for(int i=0;i<1000;i++)assertEquals(textSha(queries.get(i)),j.receipt().path("rows").get(i).path("querySha256").asText());
            assertEquals(50,feature.receipt().path("counts").path("paaQuestions").asInt());assertEquals(100,feature.raw().path("items").size());assertEquals(90920,j.csvBytes());assertEquals(342019,j.receiptBytes());
            var har=hOriginal(mvc,cfg,"dense",databaseObservation(),"all");
            assertEquals(101,har.mask().file().path("nativeEntriesCount").asInt());assertEquals(210756,har.mask().file().path("nativeFileBytes").asInt());assertEquals(4020,har.mask().file().path("manifestFileBytes").asInt());assertEquals(46408,har.mask().bytes().length);assertEquals(50,har.mask().count("retainedPairCount"));
            var body=n08Request(cfg,List.of(F09,"S-06","N-01","N-03","N-04","N-14","N-15","S-17","S-07",N09,"M-24","M-X3",N12NativeFixture.RULE,N08NativeFixture.RULE),List.of(textSha("https://example.com/fixture-shared-1")),aiChoice(page),openChoice(open),q,choice(saved),featureChoice(feature),new Choice("CRAWLSEO",crawl.id()),new Choice("LIGHTHOUSE_REPORT",lh.id()),jointChoice(j),har.choice());body.set("n09Policy",n09Policy(1));
            var t=measuredN08(mvc,body);
            assertEquals(9,t.plan().path("sources").size());assertEquals(13,t.run().path("verdictCounts").path("PARTIAL").asInt());assertEquals(1,t.run().path("verdictCounts").path("NO_DATA").asInt());
            assertF09Evidence(p,t,page,open,500);assertAiRule(t.rules(),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE",0);
            var n=rule(t.rules(),"N-01");assertEquals("PARTIAL",n.path("verdict").asText());assertEquals(100,n.path("matchedEvidenceCount").asInt());assertEquals(100,n.path("evidenceIds").size());
            var source=assertCorpusSnapshot(t.plan(),saved,10,10,10,N08NativeFixture.REV,"N-14");
            var h=assertHostRule(t.rules(),HOST_POS,71);var pair=assertRule(t.rules(),POS,45);var ranks=assertRankRule(t.rules(),RANK_POS,10);
            assertHosts(t.evidence(),h,source,saved);assertPairs(t.evidence(),pair,source,saved,true);assertMemberRanks(t.evidence(),ranks,source,saved);
            assertPhysicalKind(p,t.run(),h,71,HOST_KIND,"N-14");assertPhysical(p,t.run(),pair,45);assertPhysicalKind(p,t.run(),ranks,10,RANK_KIND,"N-15");
            var f=assertFeatureRule(t.rules(),FEATURE_POS,90);assertFeatureEvidence(p,t.run(),t.evidence(),f,oneSource(t.plan(),FEATURE_SOURCE),feature,90,45,45);
            var s17=assertS17Rule(t,"RETAINED_CRAWLSEO_COMPLETION",crawl);
            var s07=assertS07Rule(t,LighthouseReportInventoryNativeFixture.POS,lh);
            var union=new HashSet<String>();for(var row:List.of(h,pair,ranks,f,n,rule(t.rules(),F09),s17,s07))for(String id:strings(row.path("evidenceIds")))assertTrue(union.add(id));
            assertEquals(418,union.size());var n09=assertN09Evidence(t,j,feature,50,1);for(String id:strings(n09.path("evidenceIds")))assertTrue(union.add(id));assertEquals(517,union.size());
            assertHSnapshot(t,har,"FRESH");for(String name:List.of("M-24","M-X3"))for(String id:strings(assertHRule(t,name,har,"FRESH").path("evidenceIds")))assertTrue(union.add(id));assertEquals(567,union.size());for(String id:strings(assertN12Evidence(t,page,open,166).path("evidenceIds")))assertTrue(union.add(id));assertEquals(667,union.size());
            var added=assertN08Evidence(t,feature,new N08NativeFixture.Oracle(N08NativeFixture.POS,8,List.of(1,4,5,6,7,8)));for(String id:strings(added.path("evidenceIds")))assertTrue(union.add(id));assertEquals(673,union.size());assertEquals(union,new HashSet<>(java.util.stream.StreamSupport.stream(t.evidence().path("items").spliterator(),false).map(x->x.path("evidenceId").asText()).toList()));
            assertEquals(10,count(ws,"s3o_serp_advanced_import"));assertEquals(1,count(ws,"s3x_serp_corpus_import"));assertEquals(1,count(ws,"s3_gsc_page_import"));assertEquals(1,count(ws,"s3_openseo_import"));
            assertEquals(500,crawl.result().issues().size());assertEquals(1,crawl.dials());assertEquals(68982,crawl.rawBytes());assertEquals(152229,lh.rawBytes());
            assertEquals(1,count(ws,"s3_crawlseo_import"));
            UUID pid=uuid(t.plan(),"planId");
            var oldView=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6as_residual_sources(evaluator_revision,rule_ids,sources)::text FROM s6_stored_plan WHERE id=?",String.class,pid)));
            var oldRules=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6as_residual_rules(evaluator_revision,rule_ids)::text FROM s6_stored_plan WHERE id=?",String.class,pid)));
            assertEquals(13,oldRules.size());assertFalse(oldRules.toString().contains("N-08"));assertEquals(9,oldView.size());
            assertEquals(json.readTree(scoped(ws,()->db.queryForObject("SELECT sources::text FROM s6_stored_plan WHERE id=?",String.class,pid))),oldView);
            assertEquals("stored-import-evaluator-v40",scoped(ws,()->db.queryForObject("SELECT s6as_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,pid)));
            var v40=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ar_residual_sources('stored-import-evaluator-v40',?::jsonb,?::jsonb)::text",String.class,oldRules.toString(),oldView.toString())));
            assertEquals(oldView,v40);
            assertEquals(json.readTree(scoped(ws,()->db.queryForObject("SELECT sources::text FROM s6_stored_plan WHERE id=?",String.class,pid))),v40);assertEquals(9,v40.size());
            assertEquals("stored-import-evaluator-v39",scoped(ws,()->db.queryForObject("SELECT s6ar_prior_revision(p) FROM s6_stored_plan p WHERE id=?",String.class,pid)));
            var priorRules=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ar_residual_rules('stored-import-evaluator-v40',?::jsonb)::text",String.class,oldRules.toString())));
            var outer=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6aq_residual_sources('stored-import-evaluator-v39',?::jsonb,?::jsonb)::text",String.class,priorRules.toString(),v40.toString())));
            assertEquals(8,outer.size());assertFalse(outer.toString().contains(har.id().toString()));assertTrue(outer.toString().contains(j.id().toString()));assertTrue(outer.toString().contains(feature.selection().importId().toString()));
            var rules38=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6aq_residual_rules('stored-import-evaluator-v39',?::jsonb)::text",String.class,priorRules.toString())));
            var prior=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ao_residual_sources('stored-import-evaluator-v38',?::jsonb,?::jsonb)::text",String.class,rules38.toString(),outer.toString())));
            assertEquals(7,prior.size());assertFalse(prior.toString().contains(j.id().toString()));assertTrue(prior.toString().contains(feature.selection().importId().toString()));
            var rules37=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6ao_residual_rules('stored-import-evaluator-v38',?::jsonb)::text",String.class,rules38.toString())));
            var projected=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_sources('stored-import-evaluator-v37',?::jsonb,?::jsonb)::text",String.class,rules37.toString(),prior.toString())));
            assertEquals(6,projected.size());assertTrue(projected.toString().contains(crawl.id().toString()));assertFalse(projected.toString().contains(lh.id().toString()));
            var rules36=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6an_residual_rules('stored-import-evaluator-v37',?::jsonb)::text",String.class,rules37.toString())));
            var inner=json.readTree(scoped(ws,()->db.queryForObject("SELECT s6am_residual_sources('stored-import-evaluator-v36',?::jsonb,?::jsonb)::text",String.class,rules36.toString(),projected.toString())));
            assertEquals(5,inner.size());assertFalse(inner.toString().contains(crawl.id().toString()));
            f09Timing("n08-shared-v083",page,open,10,bytes,673,t);n09Timing("n08-mixed",j,feature,t,50,673,bytes);assertEquals(1,count(ws,"s3_gsc_joint_import"));
            assertEquals(1,count(ws,"s3_lighthouse_report_import"));
            assertEquals(300,lh.receipt().audits().stream().mapToInt(x->x.retainedItemCount()).sum());
            long lhReceiptBytes=scoped(ws,()->db.queryForObject("SELECT pg_column_size(receipt)::bigint FROM s3_lighthouse_report_preview WHERE id=?",Long.class,lh.previewId()));
            System.out.printf(Locale.ROOT,"V084 mixed S07 native fixture physicalRefs=673 lighthouseReported=1500 lighthouseRetained=300 lighthouseRawBytes=%d lighthouseReceiptBytes=%d crawlRows=%d crawlRawBytes=%d crawlDials=%d createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",lh.rawBytes(),lhReceiptBytes,crawl.result().issues().size(),crawl.rawBytes(),crawl.dials(),t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            hTiming(har,t,673,"C673");
            System.out.printf(Locale.ROOT,"N08 native fixture scenario=C673 candidates=8 matched=8 omitted=2 retained=6 physicalRefs=673 createPlanMs=%d getPlanMs=%d launchCommitMs=%d getRunMs=%d rulesMs=%d evidenceMs=%d%n",t.createMs(),t.getPlanMs(),t.launchMs(),t.getRunMs(),t.rulesMs(),t.evidenceMs());
            assertEquals(t.plan().path("planHash").asText(),independentN09Digest(uuid(t.plan(),"planId"),n09Policy(1),false,true));
            assertFeatureRollingQuota(mvc,obs);
        }
    }

    @Test void v084StrictExplicitOriginalEvenProjectedAwayAndHistoricalFailures()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);Instant obs=databaseObservation();var target=List.of(textSha(N08NativeFixture.OWN));
            var feature=n08Original(mvc,"sparse","v084-strict",obs);
            var q=new Choice("GSC_QUERY_CSV",uuid(queryDense(mvc,p,cfg),"importId"));
            var body=n08Request(cfg,List.of("N-01",N08NativeFixture.RULE),target,q,featureChoice(feature));
            var run=measuredN08(mvc,body);assertN08Evidence(run,feature,new N08NativeFixture.Oracle(N08NativeFixture.POS,8,List.of(4,8,6,9,10,11)));
            var priorAbsent=measuredN08(mvc,n08Request(cfg,List.of("N-01",N08NativeFixture.RULE),target,q));assertN08Evidence(priorAbsent,null,n08No(N08NativeFixture.ABSENT));
            var pending=plan(mvc,p,body);
            String plans=path(p,"stored-import-plans"),runs=path(p,"stored-import-runs"),detail=runPath(p,run.run());
            String replay=scoped(ws,()->db.queryForObject("SELECT idem_key FROM s6_stored_run WHERE id=?",String.class,uuid(run.run(),"runId")));
            error(writeStored(mvc,plans,ws,VIEWER,body,null,true),403,null);
            error(writeStored(mvc,plans,ws,OWNER,body,null,false),403,null);
            error(getStored(mvc,detail,ws2,OWNER),404,"STORED_RUN_NOT_FOUND");
            var foreign=n08Original(mvc,ws2,"three","v084-foreign",obs);
            for(var bad:List.of(new Choice(FEATURE_SOURCE,UUID.randomUUID()),featureChoice(foreign)))
                n08Error(writeStored(mvc,plans,ws,OWNER,n08Request(cfg,List.of("N-01",N08NativeFixture.RULE),List.of(),q,bad),null,true),409,"SOURCE_IMPORT_UNAVAILABLE",feature);
            UUID id=feature.selection().importId();String table="s3o_serp_advanced_import";
            String original=scoped(ws,()->db.queryForObject("SELECT to_jsonb(i)::text FROM s3o_serp_advanced_import i WHERE id=?",String.class,id));
            replaceDisposableN09Import(table,id,null);
            try{
                n08Error(writeStored(mvc,plans,ws,OWNER,body,null,true),409,"SOURCE_IMPORT_UNAVAILABLE",feature);
                n08Error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"SOURCE_IMPORT_UNAVAILABLE",feature);
                for(String path:List.of(planPath(p,run.plan()),detail,detail+"/rules",detail+"/evidence"))n08Error(getStored(mvc,path,ws,VIEWER),500,"INVALID_STORED_SOURCE",feature);
                n08Error(writeStored(mvc,runs,ws,OWNER,launch(run.plan()),replay,true),500,"INVALID_STORED_SOURCE",feature);
            }finally{replaceDisposableN09Import(table,id,original);}
            assertEquals(original,scoped(ws,()->db.queryForObject("SELECT to_jsonb(i)::text FROM s3o_serp_advanced_import i WHERE id=?",String.class,id)));
            assertEquals(run.evidence(),storedRead(mvc,detail+"/evidence"));
            for(String mutation:List.of("host","rank","normalized","previewTime","request")){
                String originalRequest=scoped(ws,()->db.queryForObject("SELECT request_sha256 FROM s3o_serp_advanced_import WHERE id=?",String.class,id));
                String originalReceipt=scoped(ws,()->db.queryForObject("SELECT pr.receipt::text FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.id=?",String.class,id));
                Instant originalPreviewAt=scoped(ws,()->db.queryForObject("SELECT pr.created_at FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.id=?",java.time.OffsetDateTime.class,id).toInstant());
                if(mutation.equals("request"))replaceDisposableN09Request(table,id,HASH_FOR_N08_TEST);
                else if(mutation.equals("previewTime"))replaceDisposableN08PreviewAt(id,originalPreviewAt.plusSeconds(1));
                else{
                    var changed=(ObjectNode)json.readTree(originalReceipt);
                    var row=(ObjectNode)changed.path("items").get(0);
                    if(mutation.equals("host"))((ObjectNode)row.path("url")).put("hostSha256",HASH_FOR_N08_TEST);
                    else if(mutation.equals("rank"))row.put("rankGroup",11);
                    else changed.put("normalizedSha256",HASH_FOR_N08_TEST);
                    replaceDisposableOriginal(p,id,changed.toString());
                }
                try{
                    int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");
                    var absentCommitment=n08Request(cfg,List.of("N-01",N08NativeFixture.RULE),List.of(),q,featureChoice(feature));
                    for(var req:List.of(body,absentCommitment))n08Error(writeStored(mvc,plans,ws,OWNER,req,null,true),500,"INVALID_STORED_SOURCE",feature);
                    n08Error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),500,"INVALID_STORED_SOURCE",feature);
                    for(String path:List.of(planPath(p,run.plan()),detail,detail+"/rules",detail+"/evidence"))n08Error(getStored(mvc,path,ws,VIEWER),500,"INVALID_STORED_SOURCE",feature);
                    n08Error(writeStored(mvc,runs,ws,OWNER,launch(run.plan()),replay,true),500,"INVALID_STORED_SOURCE",feature);
                    assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
                    assertEquals(priorAbsent.evidence(),storedRead(mvc,runPath(p,priorAbsent.run())+"/evidence"));
                }finally{
                    if(mutation.equals("request"))replaceDisposableN09Request(table,id,originalRequest);
                    else if(mutation.equals("previewTime"))replaceDisposableN08PreviewAt(id,originalPreviewAt);
                    else replaceDisposableOriginal(p,id,originalReceipt);
                }
                assertEquals(run.evidence(),storedRead(mvc,detail+"/evidence"));assertEquals(run.run(),run(mvc,p,run.plan(),replay));
            }
            // Direct source projection measures the exact inclusive 30-day and configured cutoff;
            // both strict and historical paths preserve true database lock/cancel SQLSTATE.
            for(int age:List.of(1,30,90)){
                Instant at=obs.plusSeconds(Math.min(30,age)*86400L);
                assertEquals("FRESH",json.readTree(n09Projection(FEATURE_SOURCE,id,at,age,true)).path("source").path("freshness").asText());
                assertEquals("STALE",json.readTree(n09Projection(FEATURE_SOURCE,id,at.plusNanos(1000),age,false)).path("source").path("freshness").asText());
            }
            Instant at=Instant.parse(run.plan().path("createdAt").asText());
            try(Connection holding=migrator.getConnection()){
                holding.setAutoCommit(false);try(Statement st=holding.createStatement()){
                    st.execute("SET LOCAL ROLE adops_owner");st.execute("LOCK TABLE s3o_serp_advanced_preview IN ACCESS EXCLUSIVE MODE");
                    try{
                        for(String timeout:List.of("lock_timeout","statement_timeout"))for(boolean strict:List.of(false,true)){
                            var blocked=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                                db.queryForObject("SELECT set_config(?, '50ms', true)",String.class,timeout);
                                return n09Projection(FEATURE_SOURCE,id,at,30,strict);
                            }));
                            assertEquals(timeout.equals("lock_timeout")?"55P03":"57014",sqlState(blocked));
                            UUID blockedRun=UUID.randomUUID();
                            var boundary=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->{
                                db.queryForObject("SELECT set_config(?, '50ms', true)",String.class,timeout);
                                if(strict){rawN09Run(pending,blockedRun);return true;}
                                return db.queryForObject("SELECT s6m_plan_proof(p) FROM s6_stored_plan p WHERE id=?",Boolean.class,uuid(run.plan(),"planId"));
                            }));
                            assertEquals(timeout.equals("lock_timeout")?"55P03":"57014",sqlState(boundary));
                        }
                    }finally{holding.rollback();}
                }
            }
            rotate(p);UUID next=scoped(ws,()->db.queryForObject("SELECT current_config_id FROM s1_project WHERE workspace_id=? AND id=?",UUID.class,ws,p));
            n08Error(writeStored(mvc,plans,ws,OWNER,n08Request(next,List.of(N08NativeFixture.RULE),target,featureChoice(feature)),null,true),409,"SOURCE_IMPORT_UNAVAILABLE",feature);
            int np=count(ws,"s6_stored_plan"),nr=count(ws,"s6_stored_run"),ne=count(ws,"s6_stored_evidence");
            n08Error(writeStored(mvc,runs,ws,OWNER,launch(pending),key(),true),409,"STORED_PLAN_STALE",feature);
            for(boolean strict:List.of(true,false)){
                var mismatch=assertThrows(org.springframework.dao.DataAccessException.class,()->scoped(ws,()->db.queryForObject(
                    "SELECT s6ao_serp_source_data(?,?,?,?,?,?::timestamptz,?,?)::text",String.class,ws,p,next,CATALOG,id,at.toString(),30,strict)));
                assertEquals(strict?"P0002":"XX000",sqlState(mismatch));
            }
            assertEquals(np,count(ws,"s6_stored_plan"));assertEquals(nr,count(ws,"s6_stored_run"));assertEquals(ne,count(ws,"s6_stored_evidence"));
            assertEquals(run.run(),run(mvc,p,run.plan(),replay));assertEquals(run.evidence(),storedRead(mvc,detail+"/evidence"));
        }
    }
    private void n08Error(MvcResult r,int status,String code,FeatureOriginal original)throws Exception{
        error(r,status,code);
        String body=r.getResponse().getContentAsString();
        for(String forbidden:List.of(original.selection().normalizedSha256(),original.selection().importId().toString(),
            original.receipt().path("querySha256").asText(),textSha(N08NativeFixture.OWN),N08NativeFixture.OWN,
            "synthetic-v075-query-","peer-a.example.com","SQLSTATE","s6as_","s3o_serp_advanced_"))
            assertFalse(body.contains(forbidden),"N08 error must not expose source commitments, raw data or SQL internals");
    }
    private static final String HASH_FOR_N08_TEST="0".repeat(64);
    private void replaceDisposableN08PreviewAt(UUID id,Instant at)throws SQLException{
        try(Connection conn=migrator.getConnection()){
            conn.setAutoCommit(false);try(Statement st=conn.createStatement()){
                st.execute("SET LOCAL ROLE adops_owner");try(PreparedStatement p=conn.prepareStatement("SELECT set_config('adops.workspace_id',?,true)")){p.setString(1,ws.toString());p.execute();}
                st.execute("ALTER TABLE s3o_serp_advanced_preview DISABLE TRIGGER s3o_serp_advanced_preview_immutable");
                try(PreparedStatement change=conn.prepareStatement("UPDATE s3o_serp_advanced_preview pr SET created_at=?::timestamptz,expires_at=?::timestamptz+interval '15 minutes' FROM s3o_serp_advanced_import i WHERE (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) AND i.workspace_id=? AND i.project_id=? AND i.id=?")){
                    change.setString(1,at.toString());change.setString(2,at.toString());change.setObject(3,ws);change.setObject(4,p);change.setObject(5,id);assertEquals(1,change.executeUpdate());
                }
                st.execute("ALTER TABLE s3o_serp_advanced_preview ENABLE TRIGGER s3o_serp_advanced_preview_immutable");conn.commit();
            }catch(RuntimeException|SQLException|Error e){conn.rollback();throw e;}
        }
    }
    @Test void v084RawWriterCannotForgeOriginalOrdinalsAndPartitionIncludingCommit()throws Exception{
        try(var c=context()){
            var mvc=mvc(c);var feature=n08Original(mvc,"sparse","v084-raw",previousPacificNoon());
            var target=List.of(textSha(N08NativeFixture.OWN));var body=n08Request(cfg,List.of(N08NativeFixture.RULE),target,featureChoice(feature));
            var good=assertN08Evidence(measuredN08(mvc,body),feature,new N08NativeFixture.Oracle(N08NativeFixture.POS,8,List.of(4,8,6,9,10,11)));
            UUID imported=feature.selection().importId();String digest=feature.selection().normalizedSha256();
            for(String attack:List.of("WRONG_SOURCE","WRONG_IMPORT","WRONG_HASH","WRONG_KIND","ZERO","TOO_LARGE","LATE_PREFIX","SAME_HOST_OTHER","DUPLICATE","REVERSED","DROP","PASS","FAIL","COMPLETE","BAD_REASON","BAD_MISSING","BAD_COUNT","BAD_OMITTED","FOREIGN_REF","ORPHAN")){
                var pending=plan(mvc,p,body);UUID id=UUID.randomUUID();var failure=assertThrows(RuntimeException.class,()->scoped(ws,()->{
                    rawN09Run(pending,id);
                    UUID own=rawN09Leaf(id,attack.equals("WRONG_SOURCE")?"OPENSEO":FEATURE_SOURCE,attack.equals("WRONG_IMPORT")?UUID.randomUUID():imported,
                        attack.equals("WRONG_HASH")?HASH_FOR_N08_TEST:digest,attack.equals("WRONG_KIND")?"SERP_ROW":N08NativeFixture.KIND,
                        switch(attack){case "ZERO"->0;case "TOO_LARGE"->501;case "SAME_HOST_OTHER"->14;default->4;});
                    var refs=new ArrayList<>(List.of(own));for(int ordinal:List.of(8,6,9,10,attack.equals("LATE_PREFIX")?12:11))
                        refs.add(rawN09Leaf(id,FEATURE_SOURCE,imported,digest,N08NativeFixture.KIND,ordinal));
                    if(attack.equals("DUPLICATE"))rawN09Leaf(id,FEATURE_SOURCE,imported,digest,N08NativeFixture.KIND,4);
                    if(attack.equals("ORPHAN"))return true;
                    if(attack.equals("REVERSED"))Collections.swap(refs,0,1);
                    if(attack.equals("DROP"))refs.removeLast();
                    if(attack.equals("FOREIGN_REF")){refs.clear();refs.addAll(strings(good.path("evidenceIds")).stream().map(UUID::fromString).toList());}
                    db.update("""
                        INSERT INTO s6_stored_rule_result(workspace_id,project_id,run_id,rule_id,catalog_version,status,verdict,complete,reason_codes,missing_sources,evidence_ids,matched_evidence_count,omitted_evidence_count)
                        VALUES(?,?,?,'N-08','2026-12-23-v1','COMPLETED',?,?,?::jsonb,?::jsonb,?::jsonb,?,?)
                        """,ws,p,id,switch(attack){case "PASS"->"PASS";case "FAIL"->"FAIL";default->"PARTIAL";},attack.equals("COMPLETE"),
                        attack.equals("BAD_REASON")?"[\"RULE_UNSUPPORTED\"]":good.path("reasonCodes").toString(),attack.equals("BAD_MISSING")?"[]":good.path("missingSources").toString(),json.valueToTree(refs).toString(),attack.equals("BAD_COUNT")?7:8,attack.equals("BAD_OMITTED")?1:2);
                    return true;
                }),attack);
                if(attack.equals("ORPHAN"))assertEquals("XX000",sqlState(failure),attack);
                else if(attack.equals("DUPLICATE"))assertTrue(Set.of("P0001","23505").contains(sqlState(failure)),attack);
                else if(Set.of("WRONG_SOURCE","WRONG_KIND","ZERO","TOO_LARGE","COMPLETE","PASS","FAIL").contains(attack))assertTrue(Set.of("P0001","23514").contains(sqlState(failure)),attack);
                else assertEquals("P0001",sqlState(failure),attack);assertN09Rollback(id);
            }
            var legacy=plan(mvc,p,request(cfg,List.of("N-04"),featureChoice(feature)));UUID old=UUID.randomUUID();
            assertEquals("P0001",sqlState(assertThrows(RuntimeException.class,()->scoped(ws,()->{rawN09Run(legacy,old);rawN09Leaf(old,FEATURE_SOURCE,imported,digest,N08NativeFixture.KIND,4);return true;}))));assertN09Rollback(old);
        }
    }

}
