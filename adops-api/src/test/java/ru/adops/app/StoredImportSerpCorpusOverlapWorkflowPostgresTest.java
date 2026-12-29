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
        @Bean GscQueryImportController gscController(GscQueryImportService service){return new GscQueryImportController(service);}
        @Bean GscQueryImportAdvice gscAdvice(){return new GscQueryImportAdvice();}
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
            f.registerSingleton("gscQueryService",new GscQueryImportService(new OwnershipAccess(db),new GscQueryImportRepository(db,json,tm),db,tm));
        });c.refresh();return c;
    }
    private MockMvc mvc(AnnotationConfigWebApplicationContext c){
        return MockMvcBuilders.webAppContextSetup(c).addFilters(new SerpAdvancedUploadFilter(),new SerpCorpusRequestFilter()).apply(springSecurity()).build();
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
}
