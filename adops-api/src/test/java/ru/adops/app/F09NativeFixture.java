package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.adops.app.connector.openseo.OpenSeoConnector;
import ru.adops.app.connector.openseo.OpenSeoWorkflowFixture;
import ru.adops.domain.http.transport.OpenSeoWorkflowTlsLab;
import ru.adops.domain.http.transport.PublicAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.connector.openseo.OpenSeoConnector.*;

/** Deterministic raw V015 wire fixture. Always uses the actual worker and guarded persistence; dense uses actual loopback pinned TLS. */
final class F09NativeFixture {
    private F09NativeFixture(){}
    static final String HEAD="URL,Clicks,Impressions,CTR,Position\n";
    static final String SMALL=HEAD+"https://example.com/f09/one,0,1,0%,4\nhttps://example.com/f09/missing,1,1,100%,4\nhttps://example.com/f09/two,1,1,100%,20\nhttps://example.com/f09/four,~,2,~,19.99999999\nhttps://example.com/f09/three,1,1,100%,4\n";
    static String denseUrl(int i){return "https://example.com/f09/page-"+String.format(Locale.ROOT,"%04d",i);}
    static String denseCsv(boolean high){
        var b=new StringBuilder(HEAD);
        for(int ordinal=1;ordinal<=1000;ordinal++){
            int i=ordinal<=500?501-ordinal:ordinal;
            long impressions=high&&ordinal<=60?100:1;
            String pos=switch(ordinal%4){case 0->"4";case 1->"20";case 2->"4.00000001";default->"19.99999999";};
            String metrics=switch(ordinal%3){case 0->"0,"+impressions+",0%";case 1->"~,"+impressions+",~";default->"1,"+impressions+","+(impressions==100?"1%":"100%");};
            b.append(denseUrl(i)).append(',').append(metrics).append(',').append(pos).append('\n');
        }
        return b.toString();
    }
    record Original(UUID id,JsonNode receipt,String digest,long receiptBytes,long rawBytes,int calls){}
    static Original importOpen(JdbcTemplate db,ObjectMapper json,PlatformTransactionManager manager,UUID ws,UUID p,UUID cfg,String actor,
                               boolean dense,Path tlsTemp,Instant completedAt)throws Exception{
        var binding=new Binding(ws,p,UUID.randomUUID(),URI.create("https://openseo.internal:8443"),URI.create("https://dashboard.internal:9443"),
            "fixtureRef",VERSION,"project1","example.com");
        String hash=OpenSeoGate.digest(binding,"8.8.8.8");
        var ready=new OpenSeoGate.Ready(binding,hash,new PublicAddress(new byte[]{8,8,8,8}),(w,pr,c,ref,budget)->"oseo_fixture-key123".toCharArray());
        var repo=new OpenSeoImportRepository(db,json,manager);
        var queued=repo.create(binding,hash,actor,"audit1",UUID.randomUUID().toString(),cfg,"project1","example.com",hash);
        assertEquals("QUEUED",queued.status());var claim=repo.claim(binding,hash).orElseThrow();
        var wires=new ArrayList<String>();var bodies=new ArrayList<String>();int total=dense?500:5, issueTotal=dense?500:1,batches=dense?5:1;
        var meta=json.createObjectNode();meta.putArray("audits").addObject().put("id","audit1").put("trigger","manual").putNull("scheduledFor")
            .put("startUrl","https://example.com/").put("status","completed").put("pagesCrawled",total).put("pagesTotal",total)
            .put("ranLighthouse",false).put("renderedJavaScript",false).put("startedAt",completedAt.minusSeconds(600).toString()).put("completedAt",completedAt.toString());
        add(json,wires,bodies,Tool.LIST_SITE_AUDITS,null,meta.deepCopy());
        for(int batch=1;batch<=batches;batch++){
            var payload=json.createObjectNode().put("total",total).put("page",batch);
            var rows=payload.putArray("pages");
            for(int i=(batch-1)*100+1;i<=Math.min(batch*100,total);i++){
                String url=dense?denseUrl(i):"https://example.com/f09/"+List.of("four","one","three","two","two").get(i-1);
                boolean failed=!dense&&(i==3||i==5);
                rows.addObject().put("id","fixture-page-"+i).put("url",url).put("statusCode",failed?404:200)
                    .put("title","fixture page").put("metaDescription","fixture description").put("h1Count",dense&&i==500?0:1)
                    .put("wordCount",100).put("imagesTotal",1).put("imagesMissingAlt",0).put("fetchClass",failed?"error":"ok")
                    .put("responseTimeMs",5).put("isIndexable",true).put("crawlDepth",1).put("inSitemap",true).put("internalLinkCount",2).put("missingTitle",false);
            }
            add(json,wires,bodies,Tool.GET_AUDIT_PAGES,batch,payload);
        }
        for(int batch=1;batch<=batches;batch++){
            var payload=json.createObjectNode().put("total",issueTotal).put("page",batch);
            var summary=payload.putArray("summary");
            if(dense){
                summary.addObject().put("issueType","missing-h1").put("severity","warning").put("count",1);
                summary.addObject().put("issueType","missing-meta-description").put("severity","warning").put("count",499);
            }else summary.addObject().put("issueType","missing-meta-description").put("severity","warning").put("count",1);
            var rows=payload.putArray("issues");
            for(int i=(batch-1)*100+1;i<=Math.min(batch*100,issueTotal);i++)
                rows.addObject().put("issueType",dense&&i==500?"missing-h1":"missing-meta-description").put("severity","warning")
                    .put("url",dense?denseUrl(i):"https://example.com/f09/one");
            add(json,wires,bodies,Tool.GET_AUDIT_ISSUES,batch,payload);
        }
        add(json,wires,bodies,Tool.LIST_SITE_AUDITS,null,meta.deepCopy());
        assertEquals(dense?12:4,wires.size());long raw=0;
        for(var body:bodies){
            int bytes=body.getBytes(StandardCharsets.UTF_8).length;
            assertTrue(bytes>0&&bytes<=MAX_BYTES);assertTrue(raw+Math.min(MAX_BYTES,MAX_TOTAL_BYTES-raw)<=MAX_TOTAL_BYTES);raw+=bytes;
        }
        assertTrue(raw<=MAX_TOTAL_BYTES);
        // Same disabled-gate local-lab seam used by OpenSeoWorkflowPostgresTest; no provider dispatch.
        var worker=new OpenSeoWorker(new OpenSeoGate(new MockEnvironment()),repo);
        if(tlsTemp!=null){
            try(var lab=new OpenSeoWorkflowTlsLab(tlsTemp,wires,bodies)){
                worker.execute(claim,ready,OpenSeoWorkflowFixture.transport(binding,claim.providerAuditId(),lab));
                assertEquals(wires.size(),lab.dials());assertEquals(wires,lab.requests());
            }
        }else{
            var seen=new ArrayList<String>();
            worker.execute(claim,ready,call->{
                String wire=new String(call.requestBytes(),StandardCharsets.UTF_8);int n=seen.size();
                assertEquals(wires.get(n),wire);seen.add(wire);
                return new Reply(200,"application/json",null,bodies.get(n).getBytes(StandardCharsets.UTF_8),Instant.now());
            });
            assertEquals(wires,seen);
        }
        var snap=repo.get(ws,p,queued.id(),actor).orElseThrow();
        assertEquals("COMPLETED",snap.run().status());assertNotNull(snap.result());
        var saved=snap.result().receipt();
        assertEquals(total,saved.pages().size());assertEquals(issueTotal,saved.issues().size());assertEquals(wires.size(),saved.sources().size());
        assertEquals(CoverageState.COMPLETE_RETAINED,saved.pagesCoverage().state());assertEquals(CoverageState.COMPLETE_RETAINED,saved.issuesCoverage().state());
        assertEquals(AuditCoverage.COMPLETED_SITE_COVERAGE_UNKNOWN,saved.auditCoverage());assertFalse(saved.authorizesMetricPass());
        assertEquals(completedAt,saved.metadata().completedAt());
        assertEquals(raw,saved.sources().stream().mapToLong(SourceEvidence::rawResponseBytes).sum());
        for(int i=0;i<wires.size();i++){
            assertEquals(i+1,saved.sources().get(i).ordinal());
            assertEquals(FixtureRegistry.sha(wires.get(i).getBytes(StandardCharsets.UTF_8)),saved.sources().get(i).requestSha256());
            assertEquals(FixtureRegistry.sha(bodies.get(i).getBytes(StandardCharsets.UTF_8)),saved.sources().get(i).rawResponseSha256());
        }
        var tx=new TransactionTemplate(manager);var persisted=tx.execute(t->{
            db.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,ws.toString());
            assertEquals(wires.size(),db.queryForObject("SELECT count(*)::int FROM s3_openseo_intent WHERE workspace_id=? AND project_id=? AND import_id=?",Integer.class,ws,p,queued.id()));
            assertEquals(wires.size(),db.queryForObject("SELECT count(*)::int FROM s3_openseo_response WHERE workspace_id=? AND project_id=? AND import_id=? AND outcome='COMPLETE'",Integer.class,ws,p,queued.id()));
            assertEquals(4,db.queryForObject("SELECT count(*)::int FROM s3_openseo_event WHERE workspace_id=? AND project_id=? AND import_id=?",Integer.class,ws,p,queued.id()));
            return db.queryForMap("SELECT receipt::text AS receipt,normalized_sha256,octet_length(receipt::text)::bigint AS bytes FROM s3_openseo_result WHERE workspace_id=? AND project_id=? AND import_id=?",ws,p,queued.id());
        });
        String digest=(String)persisted.get("normalized_sha256");long bytes=((Number)persisted.get("bytes")).longValue();
        assertTrue(bytes>0&&bytes<=MAX_BYTES);assertEquals(snap.result().normalizedSha256(),digest);
        return new Original(queued.id(),json.readTree((String)persisted.get("receipt")),digest,bytes,raw,wires.size());
    }
    private static void add(ObjectMapper json,List<String> wires,List<String> bodies,Tool tool,Integer page,ObjectNode payload){
        int seq=wires.size()+1;String audit=page==null?null:"audit1";
        wires.add(new String(canonicalRequest(tool,"project1",audit,seq,page,page==null?null:LIMIT),StandardCharsets.UTF_8));
        payload.putObject("meta").put("projectId","project1").put("url","https://dashboard.internal:9443/p/project1/audit"+(page==null?"":"?auditId=audit1"));
        var obj=json.createObjectNode().put("jsonrpc","2.0").put("id",seq);obj.putObject("result").set("structuredContent",payload);
        bodies.add(obj.toString());
    }
}
