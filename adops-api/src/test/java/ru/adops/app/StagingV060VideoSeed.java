package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import javax.sql.DataSource;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StagingDatabaseRolesPostgresTest.*;

/** Verbatim extraction of the V060 native test seed to keep the staging role
 * fixture below the Git blob transport limit; invoked by the original lifecycle. */
final class StagingV060VideoSeed {
    private StagingV060VideoSeed(){}
    static UUID seedV060Video(DataSource source,UUID workspace,UUID project,UUID config,String actor,String variant)throws Exception{
        if(!Set.of("sealed","fresh","ordinary","dense","near","page_before").contains(variant))throw new IllegalArgumentException("V060 synthetic video variant");
        var db=new JdbcTemplate(source);var tx0=new TransactionTemplate(new DataSourceTransactionManager(source));var mapper=new ObjectMapper().findAndRegisterModules();
        var parsed=db.queryForObject("SELECT clock_timestamp()-interval '7200 seconds'",java.time.OffsetDateTime.class).toInstant();
        String stem="/har/devtools-ea72e560/synthetic-video-"+(variant.equals("ordinary")?"ordinary-":"")+"writer-output";
        byte[] raw;try(var stream=StagingDatabaseRolesPostgresTest.class.getResourceAsStream(stem+".masked.json")){assertNotNull(stream);raw=stream.readAllBytes();}
        if(!variant.equals("sealed")){
            byte[] nativeFixture;try(var stream=StagingDatabaseRolesPostgresTest.class.getResourceAsStream(stem+".har.json")){assertNotNull(stream);nativeFixture=stream.readAllBytes();}
            byte[] manifest;try(var stream=StagingDatabaseRolesPostgresTest.class.getResourceAsStream("/har/devtools-ea72e560/synthetic-video-targets.json")){assertNotNull(stream);manifest=stream.readAllBytes();}
            var f=(com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(raw);
            assertEquals(f.path("nativeFileSha256").asText(),FixtureRegistry.sha(nativeFixture));assertEquals(f.path("nativeFileBytes").asInt(),nativeFixture.length);
            assertEquals(f.path("approvedInventoryFileSha256").asText(),FixtureRegistry.sha(manifest));assertEquals(f.path("approvedInventoryFileBytes").asInt(),manifest.length);
            var anchor=parsed.plusSeconds(3600).minusSeconds(variant.equals("near")?30*86400L:0).truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
            var millis=java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(java.time.ZoneOffset.UTC);
            var fixed6=java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'000Z'").withZone(java.time.ZoneOffset.UTC);
            var oldAnchor=java.time.Instant.parse(f.path("documentStartedAt").asText());long delta=java.time.Duration.between(oldAnchor,anchor).toMillis();
            // Derive test-only native bytes by exact lexical replacement of every supported absolute
            // page/entry start field, preserve all other native values and original relative differences.
            String nativeText=new String(nativeFixture,java.nio.charset.StandardCharsets.UTF_8);
            var pattern=java.util.regex.Pattern.compile("(\"startedDateTime\"\\s*:\\s*\")([^\"]+)(\")");
            var matcher=pattern.matcher(nativeText);var shiftedText=new StringBuffer();int changes=0;
            while(matcher.find()){
                String old=matcher.group(2);var instant=java.time.Instant.parse(old);assertEquals(millis.format(instant),old);
                matcher.appendReplacement(shiftedText,java.util.regex.Matcher.quoteReplacement(matcher.group(1)+millis.format(instant.plusMillis(delta))+matcher.group(3)));changes++;
            }
            matcher.appendTail(shiftedText);byte[] shifted=shiftedText.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            assertEquals(nativeFixture.length,shifted.length);
            var original=mapper.readTree(nativeFixture);var changed=mapper.readTree(shifted);
            assertEquals(original.path("log").path("pages").size()+original.path("log").path("entries").size(),changes);
            var reversed=changed.deepCopy();
            for(String section:List.of("pages","entries")){
                var before=original.path("log").path(section);var after=changed.path("log").path(section);var restore=reversed.path("log").path(section);
                assertEquals(before.size(),after.size());
                for(int pos=0;pos<before.size();pos++){
                    String old=before.get(pos).path("startedDateTime").asText();String now=after.get(pos).path("startedDateTime").asText();
                    assertEquals(millis.format(java.time.Instant.parse(old).plusMillis(delta)),now);
                    ((com.fasterxml.jackson.databind.node.ObjectNode)restore.get(pos)).put("startedDateTime",old);
                }
            }
            assertEquals(original,reversed);
            // The browser fixture independently reruns the actual offline adapter. This isolated
            // DB test independently projects only the proven same native timestamps from the sealed mask.
            f.put("nativeFileSha256",FixtureRegistry.sha(shifted)).put("nativeFileBytes",shifted.length);
            f.put("documentStartedAt",fixed6.format(anchor)).put("pageStartedAt",fixed6.format(java.time.Instant.parse(f.path("pageStartedAt").asText()).plusMillis(delta)));
            assertEquals(java.time.Instant.parse(changed.path("log").path("pages").get(0).path("startedDateTime").asText()),java.time.Instant.parse(f.path("pageStartedAt").asText()));
            assertEquals(java.time.Instant.parse(changed.path("log").path("entries").get(f.path("documentOrdinal").asInt()-1).path("startedDateTime").asText()),anchor);
            for(var row:f.path("rows")){
                var obj=(com.fasterxml.jackson.databind.node.ObjectNode)row;var at=java.time.Instant.parse(obj.path("startedAt").asText()).plusMillis(delta);
                obj.put("startedAt",fixed6.format(at));
                assertEquals(java.time.Instant.parse(changed.path("log").path("entries").get(obj.path("ordinal").asInt()-1).path("startedDateTime").asText()),at);
            }
            if(variant.equals("dense")){
                // Explicit additional synthetic masked-only cap fixture, not a native capture/preimage.
                f.put("nativeFileSha256",runtimeHash(db,"V060 synthetic masked-only dense "+UUID.randomUUID())).put("documentOrdinal",2);
                var approved=f.at("/approvedMedia/0");String hash=approved.path("resourceUrlSha256").asText(),mime=approved.path("declaredExpectedMime").asText();
                f.putObject("counts").put("nativeEntriesCount",2000).put("approvedMediaCount",f.path("approvedMedia").size()).put("retainedCount",100).put("omittedUnknownCount",1899).put("omittedUnsupportedCount",0).put("omittedUnselectedCount",0).put("omittedNoneligibleCount",0).put("omittedLimitCount",0);
                var rows=f.putArray("rows");for(int oi=1;oi<=100;oi++)rows.addObject().put("ordinal",oi<100?oi+2:2000).put("resourceUrlSha256",hash).put("startedAt",fixed6.format(anchor)).put("reportedStatus",oi%2==0?404:410).put("declaredExpectedMime",mime).put("reportedMime","UNRETAINED").put("candidateKind","REPORTED_HTTP_NOT_FOUND");
            }else if(variant.equals("page_before")){
                // Explicit synthetic masked-only alternate page chronology; no matching native preimage.
                f.put("nativeFileSha256",runtimeHash(db,"V060 synthetic masked-only page before document "+UUID.randomUUID())).put("pageStartedAt",fixed6.format(anchor.minusMillis(1)));
            }
            raw=mapper.writeValueAsBytes(f);
        }
        var receipt=ru.adops.app.connector.har.HarVideoResponseReportParser.parse(new ru.adops.app.connector.har.HarVideoResponseReportParser.Binding(workspace,project,config,"2026-12-23-v1","https://example.com"),UUID.randomUUID(),parsed,raw);
        String j=mapper.writeValueAsString(receipt);UUID imported=UUID.randomUUID();
        tx0.executeWithoutResult(x->{
            db.queryForObject("SELECT set_config('adops.workspace_id',?,true)",String.class,workspace.toString());
            String previewHash=db.queryForObject(VIDEO_PREVIEW_SQL,String.class,workspace,project,receipt.receiptId(),config,receipt.fileSha256(),receipt.nativeFileSha256(),receipt.bindingSha256(),receipt.declarationSha256(),actor,j,HASH);
            db.queryForObject(VIDEO_CONFIRM_SQL,String.class,workspace,project,imported,receipt.receiptId(),config,receipt.fileSha256(),receipt.nativeFileSha256(),receipt.bindingSha256(),receipt.declarationSha256(),previewHash,actor,UUID.randomUUID().toString(),HASH);
        });
        return imported;
    }
}
