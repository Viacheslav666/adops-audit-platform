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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import ru.adops.app.connector.serp.SerpAdvancedReportParser;
import ru.adops.app.connector.serp.SerpAdvancedReportParser.*;
import ru.adops.app.connector.serp.SerpCorpusReceipt;
import ru.adops.app.connector.serp.SerpCorpusReceipt.Selection;
import static ru.adops.app.SerpCorpusProblem.Code.*;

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

/** Actual restricted PostgreSQL and HTTP via pinned native synthetic production; no site/provider acquisition. */
class SerpCorpusPostgresTest {
    private static final String PW="serp-corpus-fixture-only",CATALOG="2026-12-23-v1",ORIGIN="https://example.com";
    private static final String OWNER="oidc:"+"b".repeat(64),VIEWER="oidc:"+"c".repeat(64),OTHER="oidc:"+"d".repeat(64);
    private final UUID ws=UUID.randomUUID(),ws2=UUID.randomUUID(),p=UUID.randomUUID(),cfg=UUID.randomUUID();
    private final ObjectMapper json=new ObjectMapper().registerModule(new JavaTimeModule()).setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private PostgreSQLContainer<?> pg;private PGSimpleDataSource migrator;private JdbcTemplate db;private TransactionTemplate tx;private DataSourceTransactionManager tm;
    private SerpAdvancedImportRepository originalRepo;private SerpCorpusRepository repo;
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
        originalRepo=new SerpAdvancedImportRepository(db,json,tm);repo=new SerpCorpusRepository(db,json,tm);
    }


    @AfterEach void stop(){if(pg!=null)pg.stop();}



    @TestConfiguration @EnableWebMvc @EnableWebSecurity
    static class WebFixture {
        @Bean SerpAdvancedImportController originalController(SerpAdvancedImportService service){return new SerpAdvancedImportController(service);}
        @Bean SerpAdvancedImportAdvice originalAdvice(){return new SerpAdvancedImportAdvice();}
        @Bean SerpCorpusController corpusController(SerpCorpusService service){return new SerpCorpusController(service);}
        @Bean SerpCorpusAdvice corpusAdvice(){return new SerpCorpusAdvice();}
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
    private Selection original(MockMvc mvc,UUID project,UUID config,String variant,String query,int density)throws Exception{
        byte[] raw=SerpCorpusNativeFixture.make(variant,query,density);
        assertTrue(raw.length<=524288);
        try{
            var pr=mvc.perform(post(path(project,"serp-advanced-import-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(upload(raw,config)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            JsonNode preview=json.readTree(pr);
            assertFalse(pr.contains("synthetic-corpus-query"));assertFalse(pr.contains("example.com/fixture"));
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
    @Test void actualHttpCorpusLifecycleAndScopedProof()throws Exception{
        try(var c=context()){
            MockMvc mvc=mvc(c);
            var a=original(mvc,p,cfg,"regular","alpha",0);
            var b=original(mvc,p,cfg,"missing","beta",0);
            var dupe=original(mvc,p,cfg,"duplicate-query","different-file",0);
            var differentDay=original(mvc,p,cfg,"adjacent","delta",0);
            var context=original(mvc,p,cfg,"context","epsilon",0);
            var late=original(mvc,p,cfg,"late","gamma",0);
            String previewPath=path(p,"serp-corpus-previews"),historyPath=path(p,"serp-corpora");
            String body=selection(cfg,List.of(b,a));
            mvc.perform(post(previewPath).with(user(OWNER).roles("OWNER")).header("X-Workspace-Id",ws.toString())
                .contentType("application/json").content(body)).andExpect(status().isForbidden());
            mvc.perform(post(previewPath).with(user(VIEWER).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws.toString())
                .contentType("application/json").content(body)).andExpect(status().isForbidden()).andExpect(content().string(""));
            for(var failure:Map.of(dupe,"SERP_CORPUS_DUPLICATE_QUERY",differentDay,"SERP_CORPUS_CONTEXT_MISMATCH",context,"SERP_CORPUS_CONTEXT_MISMATCH",
                new Selection(UUID.randomUUID(),"a".repeat(64)),"SERP_CORPUS_SOURCE_UNAVAILABLE").entrySet()){
                mvc.perform(post(previewPath).with(user(OWNER).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws.toString())
                    .contentType("application/json").content(selection(cfg,List.of(a,failure.getKey()))))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value(failure.getValue()));
            }
            mvc.perform(post(previewPath).with(user(OWNER).roles("OWNER")).with(csrf().asHeader()).header("X-Workspace-Id",ws.toString())
                .contentType("application/json").content(selection(cfg,List.of(b,new Selection(a.importId(),"f".repeat(64))))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("SERP_CORPUS_SOURCE_DIGEST_MISMATCH"));
            JsonNode pr=preview(mvc,p,cfg,List.of(b,a));assertEquals(8,pr.size());
            var receipt=pr.path("receipt");assertEquals(28,receipt.size());
            assertEquals(2,receipt.path("coreCount").asInt());assertEquals(1,receipt.path("eligibleDepth10Count").asInt());
            assertFalse(receipt.path("authorizesMetricPass").asBoolean());assertFalse(receipt.path("populationCoverageKnown").asBoolean());
            assertFalse(pr.toString().contains("synthetic-corpus-query"));assertFalse(pr.toString().contains("example.com/fixture"));assertFalse(pr.toString().contains(OWNER));
            assertEquals(pr,read(mvc,previewPath+"/"+pr.path("previewId").asText(),OWNER));
            mvc.perform(get(previewPath+"/"+pr.path("previewId").asText()).with(user(VIEWER).roles("OWNER")).header("X-Workspace-Id",ws.toString()))
                .andExpect(status().isForbidden());
            mvc.perform(get(previewPath+"/"+pr.path("previewId").asText()).with(user(OTHER).roles("OWNER")).header("X-Workspace-Id",ws.toString()))
                .andExpect(status().isNotFound());
            String idem=key();JsonNode committed=commit(mvc,p,pr,idem);
            assertEquals(9,committed.size());assertEquals(receipt,committed.path("receipt"));assertEquals("COMMITTED",committed.path("status").asText());
            assertEquals(committed,commit(mvc,p,pr,idem));assertEquals(committed,read(mvc,historyPath+"/"+committed.path("corpusId").asText(),VIEWER));
            assertCode(SERP_CORPUS_PREVIEW_USED,()->repo.confirm(ws,p,OWNER,UUID.fromString(pr.path("previewId").asText()),pr.path("previewHash").asText(),key()));
            assertCode(IDEMPOTENCY_CONFLICT,()->repo.confirm(ws,p,OWNER,UUID.fromString(pr.path("previewId").asText()),"f".repeat(64),idem));
            var dup=preview(mvc,p,cfg,List.of(a,b));
            assertEquals(receipt.path("sourceSetSha256"),dup.path("receipt").path("sourceSetSha256"));
            assertCode(SERP_CORPUS_DUPLICATE_SET,()->repo.confirm(ws,p,OWNER,UUID.fromString(dup.path("previewId").asText()),dup.path("previewHash").asText(),key()));
            JsonNode overlap=preview(mvc,p,cfg,List.of(a,late));String concurrentKey=key();
            UUID overlapId=UUID.fromString(overlap.path("previewId").asText());String overlapHash=overlap.path("previewHash").asText();
            SerpCorpusRepository.Corpus winner=null;
            try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
                var first=pool.submit(()->repo.confirm(ws,p,OWNER,overlapId,overlapHash,concurrentKey));
                var secondRequest=pool.submit(()->repo.confirm(ws,p,OWNER,overlapId,overlapHash,concurrentKey));
                for(var future:List.of(first,secondRequest)){
                    try{var value=future.get(20,TimeUnit.SECONDS);if(winner==null)winner=value;else assertEquals(winner,value);}
                    catch(ExecutionException e){assertInstanceOf(SerpCorpusProblem.class,e.getCause());assertEquals(SERVICE_UNAVAILABLE,((SerpCorpusProblem)e.getCause()).code());}
                }
            }
            assertNotNull(winner);
            JsonNode second=commit(mvc,p,overlap,concurrentKey);assertEquals(json.valueToTree(winner),second);
            var page=read(mvc,historyPath,VIEWER);assertEquals(1,page.path("items").size());assertEquals(second,page.path("items").get(0));
            String cursor=page.path("nextCursor").asText();assertEquals(second.path("corpusId").asText(),cursor);
            var older=read(mvc,historyPath+"?cursor="+cursor,VIEWER);assertEquals(committed,older.path("items").get(0));assertTrue(older.path("nextCursor").isNull());
            assertEquals(6,count(ws,"s3o_serp_advanced_import"));assertEquals(6,count(ws,"s3o_serp_advanced_preview"));
            assertEquals(2,count(ws,"s3x_serp_corpus_import"));
            var unused=preview(mvc,p,cfg,List.of(b,late));
            rotate(p);
            assertEquals(committed,commit(mvc,p,pr,idem));assertEquals(pr,read(mvc,previewPath+"/"+pr.path("previewId").asText(),OWNER));
            assertCode(SERP_CORPUS_CONFIG_STALE,()->repo.confirm(ws,p,OWNER,UUID.fromString(unused.path("previewId").asText()),unused.path("previewHash").asText(),key()));
            assertCode(SERP_CORPUS_NOT_FOUND,()->repo.getCorpus(ws2,p,OWNER,UUID.fromString(committed.path("corpusId").asText())));
            assertCode(SERP_CORPUS_NOT_FOUND,()->repo.history(ws,p,VIEWER,UUID.randomUUID()));
            // The original actor remains referenced but can be demoted; a noncreator viewer may be revoked.
            changeDisposableMembership(OWNER,false);
            assertEquals(committed,read(mvc,historyPath+"/"+committed.path("corpusId").asText(),OWNER));
            assertCode(WORKSPACE_ACCESS_DENIED,()->repo.confirm(ws,p,OWNER,UUID.fromString(pr.path("previewId").asText()),pr.path("previewHash").asText(),idem));
            assertCode(WORKSPACE_ACCESS_DENIED,()->repo.getPreview(ws,p,OWNER,UUID.fromString(pr.path("previewId").asText())));
            changeDisposableMembership(VIEWER,true);
            mvc.perform(get(historyPath).with(user(VIEWER).roles("VIEWER")).header("X-Workspace-Id",ws.toString()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PROJECT_NOT_FOUND"));
        }
    }

    @Test void actualDenseMaximumAndOverCapPreflightThroughHttp()throws Exception{
        assertEquals("3s",db.queryForObject("SHOW lock_timeout",String.class));
        assertEquals("15s",db.queryForObject("SHOW idle_in_transaction_session_timeout",String.class));
        assertEquals("0",db.queryForObject("SHOW statement_timeout",String.class));
        try(var c=context()){
            MockMvc mvc=mvc(c);
            List<Selection> dense=new ArrayList<>();
            for(int i=0;i<10;i++)dense.add(original(mvc,p,cfg,"regular","dense-"+i,i<8?8:9));
            long bytes=sourceBytes(p);
            assertTrue(bytes>=SerpCorpusReceipt.MAX_SOURCE_BYTES*95L/100&&bytes<=SerpCorpusReceipt.MAX_SOURCE_BYTES,
                "Actual selected dense original JSONB bytes must be within 95-100% of cap: "+bytes);
            long start=System.nanoTime();JsonNode pr=preview(mvc,p,cfg,dense);long previewMs=elapsed(start);
            start=System.nanoTime();JsonNode committed=commit(mvc,p,pr,key());long confirmMs=elapsed(start);
            String history=path(p,"serp-corpora");
            start=System.nanoTime();JsonNode detail=read(mvc,history+"/"+committed.path("corpusId").asText(),VIEWER);long detailMs=elapsed(start);
            start=System.nanoTime();JsonNode list=read(mvc,history,VIEWER);long listMs=elapsed(start);
            assertEquals(committed,detail);assertEquals(committed,list.path("items").get(0));
            assertEquals(10,pr.path("receipt").path("coreCount").asInt());assertEquals(10,pr.path("receipt").path("eligibleDepth10Count").asInt());
            System.out.printf(Locale.ROOT,"SERP corpus dense native fixture selected=10 actualJsonbBytes=%d previewMs=%d confirmMs=%d detailMs=%d listMs=%d%n",
                bytes,previewMs,confirmMs,detailMs,listMs);
            assertTrue(Math.max(Math.max(previewMs,confirmMs),Math.max(detailMs,listMs))<=15000,"Actual dense corpus operation exceeded existing 15s budget");
            UUID overP=UUID.randomUUID(),overCfg=UUID.randomUUID();createProject(overP,overCfg);
            List<Selection> over=new ArrayList<>();
            for(int i=0;i<5;i++)over.add(original(mvc,overP,overCfg,"regular","over-"+i,20));
            long overBytes=sourceBytes(overP);assertTrue(overBytes>SerpCorpusReceipt.MAX_SOURCE_BYTES);
            mvc.perform(post(path(overP,"serp-corpus-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(selection(overCfg,over)))
                .andExpect(status().isPayloadTooLarge()).andExpect(jsonPath("$.code").value("SERP_CORPUS_SOURCE_LIMIT"));
            // Disposable controlled corruption: leave exact aggregate size unchanged and prove both
            // preflights reject over-cap BEFORE decoding/proving a known corrupt original.
            Selection corrupt=over.getFirst();
            String originalJson=scoped(ws,()->db.queryForObject("SELECT pr.receipt::text FROM s3o_serp_advanced_import i JOIN s3o_serp_advanced_preview pr ON (i.workspace_id,i.project_id,i.preview_id)=(pr.workspace_id,pr.project_id,pr.id) WHERE i.workspace_id=? AND i.project_id=? AND i.id=?",String.class,ws,overP,corrupt.importId()));
            ObjectNode altered=(ObjectNode)json.readTree(originalJson);altered.put("querySha256","0".repeat(64));
            replaceDisposableOriginal(overP,corrupt.importId(),altered.toString());
            try{
                assertEquals(overBytes,sourceBytes(overP));
                mvc.perform(post(path(overP,"serp-corpus-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                    .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(selection(overCfg,over)))
                    .andExpect(status().isPayloadTooLarge()).andExpect(jsonPath("$.code").value("SERP_CORPUS_SOURCE_LIMIT"));
                mvc.perform(post(path(overP,"serp-corpus-previews")).with(user(OWNER).roles("OWNER")).with(csrf().asHeader())
                    .header("X-Workspace-Id",ws.toString()).contentType("application/json").content(selection(overCfg,over.subList(0,2))))
                    .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value("INVALID_STORED_SERP_CORPUS"));
                String selectedJson=json.writeValueAsString(over);
                var sqlError=assertThrows(DataAccessException.class,()->scoped(ws,()->db.queryForObject(
                    "SELECT s3x_serp_corpus_derive(?,?,?,?,?,?::jsonb,clock_timestamp())::text",String.class,
                    ws,overP,overCfg,CATALOG,UUID.randomUUID(),selectedJson)));
                assertEquals("P71AF",((SQLException)sqlError.getMostSpecificCause()).getSQLState());
            }finally{replaceDisposableOriginal(overP,corrupt.importId(),originalJson);}
            assertEquals(corrupt.normalizedSha256(),originalRepo.getImport(ws,overP,OWNER,corrupt.importId()).receipt().normalizedSha256());
            System.out.printf(Locale.ROOT,"SERP corpus over-cap native fixture selected=5 actualJsonbBytes=%d rejected=413 before corrupt original proof%n",overBytes);
            assertEquals(1,count(ws,"s3x_serp_corpus_preview"));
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
    private static void assertCode(SerpCorpusProblem.Code code,Runnable run){var e=assertThrows(SerpCorpusProblem.class,run::run);assertEquals(code,e.code());}
    private static String key(){return UUID.randomUUID().toString();}
    private <T>T scoped(UUID w,Supplier<T> action){return tx.execute(t->{db.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,w.toString());return action.get();});}
    private int count(UUID w,String table){return scoped(w,()->db.queryForObject("SELECT count(*)::int FROM "+table,Integer.class));}
    private void provision(UUID workspace,String actor,String role)throws Exception{var pre=read("preprovision.sql").replace(" :'workspace_id'"," '"+workspace+"'").replace(" :'principal'"," '"+actor+"'").replace(" :'role'"," '"+role+"'").replace(" :'workspace_name'"," 'SERP fixture'").replace("\\gset",";");execute(migrator,pre);}
    private static String read(String name)throws Exception{return Files.readString(Path.of("..","infra","staging",name)).replaceAll("(?m)^\\\\set[^\n]*\n","");}
    private static PGSimpleDataSource source(String url,String u,String pw){var ds=new PGSimpleDataSource();ds.setURL(url);ds.setUser(u);ds.setPassword(pw);return ds;}
    private static void execute(DataSource ds,String sql)throws SQLException{try(Connection c=ds.getConnection();Statement s=c.createStatement()){s.execute(sql);}}
}
