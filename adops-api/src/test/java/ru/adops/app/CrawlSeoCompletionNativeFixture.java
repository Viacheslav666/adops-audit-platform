package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.PlatformTransactionManager;
import ru.adops.app.connector.crawlseo.CrawlSeoConnector;
import ru.adops.domain.http.transport.CrawlSeoWorkerTlsLab;
import java.net.URI;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Synthetic native V011 response; exact retained source is written only through the normal guarded worker. */
final class CrawlSeoCompletionNativeFixture {
    private CrawlSeoCompletionNativeFixture(){}
    static final String KIND="CRAWLSEO_COMPLETION",SOURCE="CRAWLSEO",RULE="S-17",REVISION="stored-import-evaluator-v36";
    static final List<String> MISSING=List.of("ALERT_CONFIGURATION_VERIFICATION","ALERT_DEDUPLICATION_VERIFICATION","ALERT_DELIVERY_TEST",
        "ALERT_SIGNATURE_OR_SMTP_TEST","CRAWL_SCHEDULE_RECONCILIATION","LIST_CRAWLS_VERIFICATION");
    record Original(CrawlSeoImportRepository.ImportRun run,CrawlSeoImportRepository.Result result,int dials,int rawBytes) {
        UUID id(){return run.id();} String digest(){return result.normalizedSha256();}
    }
    static String response(ObjectMapper json,Instant start,Instant finish,int pages,int rows,int visible){
        var root=json.createObjectNode();root.putObject("site").put("id","site1").put("domain","example.com").putNull("gscProperty");
        root.putObject("crawl").put("id","crawl1").put("status","COMPLETED").put("startedAt",start.toString()).put("finishedAt",finish.toString())
            .put("pagesFound",pages).put("issuesFound",visible+7L).putNull("healthScore").putNull("error");
        root.put("total",visible).put("noindexPages",0).putNull("noindexWarning");root.putObject("bySeverity").put("CRITICAL",0).put("WARNING",visible).put("INFO",0);
        var issues=root.putArray("issues");for(int i=0;i<rows;i++)issues.addObject().put("type","MISSING_TITLE").put("severity","WARNING")
            .put("url","https://example.com/crawlseo-fixture/"+(i%13)).put("message","PRIVATE_SYNTHETIC_ISSUE_MESSAGE");
        return root.toString();
    }
    private record Imported(CrawlSeoImportRepository repo,CrawlSeoImportRepository.ImportRun run,int dials,int size,String raw){}
    private static Imported ingest(JdbcTemplate db,PlatformTransactionManager tm,ObjectMapper json,UUID ws,UUID p,UUID cfg,String actor,
                           Instant start,Instant finish,int pages,int rows,int visible)throws Exception{
        var binding=new CrawlSeoConnector.Binding(ws,p,UUID.randomUUID(),URI.create("https://crawlseo.internal:8443"),"fixture-only-credential-ref",
            CrawlSeoConnector.VERSION,"site1","example.com");String hash=CrawlSeoGate.digest(binding,"10.1.2.3");
        var repo=new CrawlSeoImportRepository(db,json,tm);String key=UUID.randomUUID().toString();
        var queued=repo.create(binding,hash,actor,"crawl1",key,cfg,binding.siteId(),binding.expectedDomain(),hash);assertEquals("QUEUED",queued.status());
        String raw=response(json,start,finish,pages,rows,visible);int size=raw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        int dials;Path dir=Files.createTempDirectory("crawlseo-v078-fixture-");
        try(var lab=new CrawlSeoWorkerTlsLab(dir,raw)){
            var connector=new CrawlSeoConnector(binding,lab.transport(),Clock.systemUTC());var gate=new CrawlSeoGate(new MockEnvironment());
            var ready=new CrawlSeoGate.Ready(binding,hash,connector);var worker=new CrawlSeoWorker(gate,repo);worker.execute(ready);worker.execute(ready);
            dials=lab.dials();assertEquals(1,dials);assertTrue(lab.request().startsWith("GET /api/v1/sites/site1/crawls/crawl1/issues?limit=500 HTTP/1.1\r\n"));
        }finally{try(var files=Files.list(dir)){for(Path f:files.toList())Files.deleteIfExists(f);}Files.deleteIfExists(dir);}
        var completed=repo.replay(ws,p,actor,binding.connectorId(),"crawl1",key,cfg,binding.siteId(),binding.expectedDomain(),hash).orElseThrow();
        assertEquals(queued.id(),completed.id());assertEquals("COMPLETED",completed.status());return new Imported(repo,completed,dials,size,raw);
    }
    static Original create(JdbcTemplate db,PlatformTransactionManager tm,ObjectMapper json,UUID ws,UUID p,UUID cfg,String actor,
                           Instant start,Instant finish,int pages,int rows,int visible)throws Exception{
        var actual=ingest(db,tm,json,ws,p,cfg,actor,start,finish,pages,rows,visible);
        var snap=actual.repo().get(ws,p,actual.run().id(),actor).orElseThrow();assertEquals("COMPLETED",snap.run().status());assertNotNull(snap.result());
        var result=snap.result();assertEquals(rows,result.issues().size());assertEquals(pages,result.pagesFound());assertEquals(start,result.crawlStartedAt());assertEquals(finish,result.crawlFinishedAt());
        assertEquals(visible,result.visibleTotal());assertEquals(actual.size(),result.rawResponseBytes());assertEquals(FixtureRegistry.sha(actual.raw().getBytes(java.nio.charset.StandardCharsets.UTF_8)),result.rawResponseSha256());
        assertEquals("v0.4.0",result.sourceVersion());assertEquals("crawlseo-issues-v1",result.normalizerRevision());assertFalse(result.authorizesMetricPass());
        return new Original(snap.run(),result,actual.dials(),actual.size());
    }
    /** The old V011 JDBC getOffsetDateTime path cannot decode a BC leap day before year-of-era conversion.
     * Prove actual normal guarded worker commit without altering the old acquisition DTO: inspect its canonical
     * persisted PG epoch values, then the actual V36 API must retain the exact legacy label and stale verdict. */
    static UUID createAncient(JdbcTemplate db,PlatformTransactionManager tm,ObjectMapper json,UUID ws,UUID p,UUID cfg,String actor,Instant start,Instant finish)throws Exception{
        var actual=ingest(db,tm,json,ws,p,cfg,actor,start,finish,1,1,1);var tx=new org.springframework.transaction.support.TransactionTemplate(tm);
        if(finish.atOffset(ZoneOffset.UTC).getYear()==0&&finish.atOffset(ZoneOffset.UTC).getMonthValue()==2&&finish.atOffset(ZoneOffset.UTC).getDayOfMonth()==29){
            var driver=assertThrows(DateTimeException.class,()->actual.repo().get(ws,p,actual.run().id(),actor));assertTrue(driver.getMessage().contains("February 29"));
        }else{var old=actual.repo().get(ws,p,actual.run().id(),actor).orElseThrow();assertEquals("COMPLETED",old.run().status());assertEquals(finish,old.result().crawlFinishedAt());}
        var stored=tx.execute(t->{db.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());
            assertEquals(List.of("QUEUED:0","CLAIMED:1","READ_RESERVED:1","COMPLETED:1"),db.queryForList("SELECT event||':'||attempt FROM s3_crawlseo_event WHERE workspace_id=? AND project_id=? AND import_id=? ORDER BY created_at,CASE event WHEN 'QUEUED' THEN 0 WHEN 'CLAIMED' THEN 1 WHEN 'READ_RESERVED' THEN 2 ELSE 3 END",String.class,ws,p,actual.run().id()));
            assertTrue(db.queryForObject("SELECT normalized_sha256=encode(sha256(convert_to(s3_crawlseo_normalized(r)::text,'UTF8')),'hex') FROM s3_crawlseo_result r WHERE workspace_id=? AND project_id=? AND import_id=?",Boolean.class,ws,p,actual.run().id()));
            return db.queryForObject("SELECT s3_crawlseo_normalized(r)::text FROM s3_crawlseo_result r WHERE workspace_id=? AND project_id=? AND import_id=?",String.class,ws,p,actual.run().id());});
        var result=json.copy().enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).readTree(stored);assertEquals(actual.run().id().toString(),result.path("importId").asText());assertEquals(1,result.path("issues").size());assertEquals(1,result.path("pagesFound").asInt());
        assertEquals(0,epoch(start).compareTo(result.path("crawlStartedEpoch").decimalValue()));assertEquals(0,epoch(finish).compareTo(result.path("crawlFinishedEpoch").decimalValue()));
        assertEquals(actual.size(),result.path("rawResponseBytes").asInt());assertEquals(FixtureRegistry.sha(actual.raw().getBytes(java.nio.charset.StandardCharsets.UTF_8)),result.path("rawResponseSha256").asText());return actual.run().id();
    }
    private static java.math.BigDecimal epoch(Instant value){return java.math.BigDecimal.valueOf(value.getEpochSecond()).add(java.math.BigDecimal.valueOf(value.getNano(),9));}
}
