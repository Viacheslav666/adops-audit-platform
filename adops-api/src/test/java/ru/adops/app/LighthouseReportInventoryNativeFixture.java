package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import ru.adops.app.connector.lighthouse.LighthouseNativeReportParser;
import ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Synthetic native LHR inputs consumed by the original V036 parser and guarded preview/confirmation. */
final class LighthouseReportInventoryNativeFixture {
    static final String RULE="S-07",SOURCE="LIGHTHOUSE_REPORT",KIND="LIGHTHOUSE_REPORT_META",REVISION="stored-import-evaluator-v37";
    static final String POS="RETAINED_LIGHTHOUSE_REPORT_PROFILE";
    static final List<String> MISSING=List.of("CRAWLSEO_VITALS_HISTORY","CRAWLSEO_VITALS_SCHEDULE_WORKER","DUPLICATE_REQUEST_COST_RECONCILIATION","EXPECTED_TEMPLATE_URL_DEVICE_INVENTORY","INDEPENDENT_PROVIDER_PROFILE_VERIFICATION","MISSING_SLOT_ACQUISITION_SELECTION");
    private static final String[] KEYS={"unused-javascript","unused-css-rules","uses-responsive-images"};
    record Saved(UUID id,UUID previewId,Receipt receipt,int rawBytes){}
    static byte[] raw(ObjectMapper json,Instant observed,State[] states,int reported,String suffix){
        String page="https://example.com/synthetic-lighthouse-page-"+suffix;
        var file=json.createObjectNode().put("lighthouseVersion","12.8.2").put("gatherMode","navigation")
            .put("requestedUrl",page).put("mainDocumentUrl",page).put("finalDisplayedUrl",page)
            .put("fetchTime",observed.toString()).put("privateNativeField","synthetic-unretained-report");
        file.putArray("runWarnings");file.putNull("runtimeError");
        file.putObject("configSettings").put("formFactor","mobile").putObject("screenEmulation")
            .put("disabled",false).put("mobile",true).put("width",412).put("height",823).put("deviceScaleFactor",1.75);
        var audits=file.putObject("audits");
        for(int i=0;i<3;i++){
            if(states[i]==State.MISSING)continue;
            var audit=audits.putObject(KEYS[i]).put("id",KEYS[i]);
            if(states[i]==State.UNAVAILABLE){audit.put("scoreDisplayMode","notApplicable").putNull("score");continue;}
            var rows=audit.put("scoreDisplayMode","metricSavings").put("score",0.5).putObject("details").put("type","opportunity").putArray("items");
            for(int j=0;j<reported;j++)rows.addObject().put("url","https://cdn.example.net/synthetic-resource-"+i+"-"+j+".asset").put("totalBytes",2000+j).put("wastedBytes",100);
        }
        return file.toString().getBytes(StandardCharsets.UTF_8);
    }
    static Receipt parse(ObjectMapper json,UUID ws,UUID p,UUID cfg,Instant at,Instant observed,DeclaredOrigin origin,State[] states,int reported,String suffix){
        byte[] bytes=raw(json,observed,states,reported,suffix);
        var receipt=new LighthouseNativeReportParser(new Binding(ws,p,cfg,"2026-12-23-v1","example.com"),Clock.fixed(at,ZoneOffset.UTC)).parse(new Metadata(origin,true),bytes);
        assertEquals(bytes.length,receipt.rawFileBytes());
        assertEquals(origin,receipt.declaredOrigin());assertEquals(observed,receipt.observedAt());
        assertEquals(412,receipt.configuredViewport().width());assertEquals(823,receipt.configuredViewport().height());assertEquals(1750,receipt.configuredViewport().dprMilli());
        for(int i=0;i<3;i++){
            var a=receipt.audits().get(i);assertEquals(states[i],a.state());
            if(states[i]==State.MEASURED){
                assertEquals(reported,a.reportedItemCount());assertEquals(Math.min(100,reported),a.retainedItemCount());assertEquals(Math.max(0,reported-100),a.omittedLimitCount());assertEquals(0,a.omittedZeroCount());assertEquals(0,a.omittedUnsupportedCount());
            }else{assertNull(a.reportedItemCount());assertTrue(a.items().isEmpty());}
        }
        return receipt;
    }
    static Saved create(JdbcTemplate db,PlatformTransactionManager tm,ObjectMapper json,UUID ws,UUID p,UUID cfg,String owner,Instant observed,DeclaredOrigin origin,State[] states,int reported){
        var receipt=parse(json,ws,p,cfg,Instant.now(),observed,origin,states,reported,UUID.randomUUID().toString());
        var repo=new LighthouseReportImportRepository(db,json,tm);
        var preview=repo.preview(ws,p,owner,cfg,"example.com",receipt);
        var confirmed=repo.confirm(ws,p,owner,preview.previewId(),preview.previewHash(),UUID.randomUUID().toString());
        assertEquals(receipt.normalizedSha256(),preview.previewHash());
        return new Saved(confirmed.importId(),preview.previewId(),receipt,receipt.rawFileBytes());
    }
    static State[] measuredAll(){return new State[]{State.MEASURED,State.MEASURED,State.MEASURED};}
    static State[] measuredOne(){return new State[]{State.MEASURED,State.MISSING,State.UNAVAILABLE};}
}
