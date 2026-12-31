package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.har.HarHttpComparisonReportParser;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.HarHttpComparisonFixture.*;

class HarHttpComparisonReportParserTest {
    private static final String PARSED="2026-01-03T00:00:00.000000Z";
    private static final HarHttpComparisonReportParser.Binding SCOPE=new HarHttpComparisonReportParser.Binding(FIX_WS,FIX_PROJECT,FIX_CONFIG,CATALOG,ORIGIN);
    private static HarHttpComparisonReportParser.Receipt parse(byte[] value){
        return HarHttpComparisonReportParser.parse(SCOPE,FIX_RECEIPT,Instant.parse(PARSED),value);
    }
    private static ObjectNode file(byte[] raw){return HarHttpComparisonFixture.parse(raw);}
    private static ObjectNode fixed(ObjectNode f){return receipt(f,FIX_WS,FIX_PROJECT,FIX_CONFIG,FIX_RECEIPT,PARSED);}
    private static ObjectNode row(ObjectNode f,int i){return (ObjectNode)f.path("pairs").get(i);}
    private static ObjectNode obs(ObjectNode f,int i){return (ObjectNode)row(f,i).path("observation");}
    private static void reject(FileMutation m,ObjectNode raw){
        ObjectNode f=raw.deepCopy();m.apply(f);
        // Recompute the manifest/file and full token digests independently, so semantic defenses are exercised.
        ObjectNode r=fixed(f);
        assertThrows(HarHttpComparisonReportParser.Problem.class,()->parse(bytes(projectFile(r))));
        assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.decodeReceipt(r));
    }
    @FunctionalInterface interface FileMutation {void apply(ObjectNode f);}
    @Test void sealedActualNativeAndManifestReceiptsMatchIndependentDigestVector()throws Exception{
        for(boolean extended:List.of(false,true)){
            byte[] raw=masked(extended), nativeBytes=nativeHar(extended), manifestBytes=manifest(extended);
            var f=file(raw);assertArrayEquals(raw,bytes(f));assertArrayEquals(manifestBytes,bytes(manifestProjection(f.path("pairs"))));
            assertEquals(extended?4779:2403,raw.length);assertEquals(extended?32182:7925,nativeBytes.length);assertEquals(extended?835:206,manifestBytes.length);
            assertEquals(extended?"891185f96bddbd98ba9d4cdc8ee27ad852314b21555bd8678fa84ce36487d745":"f80f3205a205687c17cda97dbb35beecc7b30880a425ed8e6cb2f9a3399c7151",sha(raw));
            assertEquals(extended?"50ee00aaadfeefdbe29cdc64062292ec8af649ba151487bfd6cc6acb39639a93":"383eca8a2ac689a047f7fd7b948e35f9f2b2a839e48cc0905ae81f59385d6ceb",sha(nativeBytes));
            assertEquals(extended?"97d6880329bc1f24971d41dc0416d77e51710e0d6b610b062b1be0b9d2b5c992":"383652b3b01eab256130407a0ff769bff2d2b3ed13fa8fbffd37269c1c8f996c",sha(manifestBytes));
            assertEquals(sha(nativeBytes),f.path("nativeFileSha256").asText());assertEquals(nativeBytes.length,f.path("nativeFileBytes").asInt());
            assertEquals(sha(manifestBytes),f.path("manifestFileSha256").asText());assertEquals(manifestBytes.length,f.path("manifestFileBytes").asInt());
            var r=parse(raw);ObjectNode actual=JSON.valueToTree(r);var independent=fixed(f);
            assertEquals(independent,actual);assertEquals(29,actual.size());assertEquals(r,HarHttpComparisonReportParser.decodeReceipt(actual));
            assertEquals(extended?21:5,r.nativeEntriesCount());assertEquals(extended?10:2,r.pairs().size());
            assertEquals(extended?4:2,r.counts().retainedPairCount());assertEquals(extended?6:0,r.counts().unavailablePairCount());
            var outcomes=r.pairs().stream().map(HarHttpComparisonReportParser.Pair::outcome).map(Object::toString).toList();
            assertEquals(extended?List.of(C304,L301,C200,L200,"UNAVAILABLE_VALIDATORS","UNAVAILABLE_HEADERS","UNAVAILABLE_VALIDATORS","UNAVAILABLE_REDIRECT","UNAVAILABLE_REDIRECT","UNAVAILABLE_ENTRY"):List.of(C304,L301),outcomes);
            assertEquals(false,r.authorizesMetricPass());assertEquals(false,r.populationCoverageKnown());
            HarHttpComparisonReportParser.verifyOrigin(r,ORIGIN);assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.verifyOrigin(r,"https://example.org"));
            var summary=HarHttpComparisonReportParser.summary(r);assertEquals(28,summary.size());assertFalse(summary.has("pairs"));assertEquals(actual.path("counts"),summary.path("counts"));
            assertFalse(actual.toString().contains("https://"));assertFalse(actual.toString().contains("WebInspector"));assertFalse(actual.toString().contains("If-None-Match"));
            assertArrayEquals(raw,HarHttpComparisonReportParser.decodeFile(Base64.getEncoder().encodeToString(raw)));
            if(extended){
                assertEquals("852751b7ac5d15094758297e7d66a600437349a30cef5add96d198e8fcc5d810",r.bindingSha256());
                assertEquals("bedecffe43e1f2d8606535c10aa8936c5e15bd98aa694f87e27b484c8eb829a8",r.declarationSha256());
                assertEquals("73b565f547b66230a44d7c318d8f57de32bcc59bfb998a19c3405fc725961ba2",r.normalizedSha256());
                String previewHash=HarHttpComparisonReportParser.previewHash(r,"owner-é",Instant.parse(PREVIEW_TIME),Instant.parse(EXPIRES_TIME));
                assertEquals("6c8d96fffc6beb52d84ce88685d20ef71f9fb8a09924670778ac02bd3c7ada22",previewHash);assertEquals(previewHash,previewHash(independent,"owner-é",PREVIEW_TIME,EXPIRES_TIME));
                assertEquals("a95b8bb326960f0e3ba9b0426563e9ef6fce45bd116e4604689f9664910d59ac",HarHttpComparisonReportParser.confirmHash(FIX_WS,FIX_PROJECT,"owner-é","fixture-key-12345678",FIX_RECEIPT,previewHash));
            }
        }
    }
    @Test void rawAndLexicallyNoncanonicalMaskedInputsNeverAccepted()throws Exception{
        var raw=masked(false);String s=new String(raw,StandardCharsets.US_ASCII);
        for(String bad:List.of(s+"\n"," "+s,"\ufeff"+s,s.replace("\"nativeEntriesCount\":5","\"nativeEntriesCount\":5.0"),
            s.replace("\"nativeEntriesCount\":5","\"nativeEntriesCount\":5e0"),s.replace("\"nativeEntriesCount\":5","\"nativeEntriesCount\":05"),
            s.replace("\"schema\":","\"extra\":1,\"schema\":"),s.replace("\"schema\":","\"schema\":\"duplicate\",\"schema\":"),
            s.replace("\"creatorProduct\":"," \"creatorProduct\":"),s.replace("WEBINSPECTOR","WEB\\u0049NSPECTOR"))){
            assertNotEquals(s,bad);assertThrows(HarHttpComparisonReportParser.Problem.class,()->parse(bad.getBytes(StandardCharsets.UTF_8)),bad.substring(0,Math.min(15,bad.length())));
        }
        for(byte[] b:List.of(nativeHar(false),manifest(false),new byte[65537],new byte[]{(byte)0xc0,(byte)0xaf}))assertThrows(HarHttpComparisonReportParser.Problem.class,()->parse(b));
        for(String bad:List.of("AB==","A===","A A=","AA","","A".repeat(87388)))assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.decodeFile(bad));
    }
    @Test void semanticAndOrdinalDefensesSurviveIndependentRehash()throws Exception{
        var f=file(masked(true));
        for(FileMutation bad:List.<FileMutation>of(
            x->x.put("nativeEntriesCount",2001),
            x->x.put("nativeEntriesCount",20),
            x->x.put("nativeFileBytes",8388609),
            x->x.put("nativeFileSha256",sha("")),
            x->((ObjectNode)x.path("counts")).put("declaredPairCount",11),
            x->row(x,0).put("firstNativeOrdinal",0),
            x->row(x,0).put("secondNativeOrdinal",2),
            x->row(x,2).put("firstNativeOrdinal",3),
            x->row(x,0).put("family","UNKNOWN"),
            x->row(x,0).put("outcome",C200),
            x->row(x,0).putNull("observation"),
            x->row(x,4).set("observation",obs(x,0).deepCopy()),
            x->row(x,4).put("outcome","UNAVAILABLE_UNKNOWN"),
            x->row(x,7).put("outcome","UNAVAILABLE_BODY"),
            x->obs(x,0).put("secondUrlSha256",sha("different")),
            x->obs(x,0).put("firstStatus",201),
            x->obs(x,0).put("secondStatus",302),
            x->obs(x,0).put("baselineEtag","ABSENT"),
            x->obs(x,0).put("baselineLastModified","SINGLE_LITERAL_MATCH"),
            x->obs(x,0).put("repeatIfNoneMatch","ABSENT"),
            x->obs(x,0).put("repeatIfModifiedSince","ABSENT"),
            x->obs(x,0).put("repeatBodySize","WRITER_REPORTED_POSITIVE_200"),
            x->obs(x,2).put("repeatEtag","ABSENT"),
            x->obs(x,2).put("repeatLastModified","ABSENT"),
            x->obs(x,1).put("lowerDerivedUrlSha256",sha("different")),
            x->obs(x,1).put("firstResolvedLocationSha256",sha("different")),
            x->obs(x,1).putNull("firstResolvedLocationSha256"),
            x->obs(x,1).put("firstLocationState","ABSENT"),
            x->obs(x,3).put("firstResolvedLocationSha256",sha("unexpected")),
            x->obs(x,0).put("accept","UNKNOWN"),
            x->obs(x,0).putArray("varyNames").add("accept"),
            x->{var o=obs(x,0);o.put("accept","SINGLE_LITERAL_MATCH");o.putArray("varyNames").add("accept").add("accept");},
            x->{var o=obs(x,0);o.put("accept","SINGLE_LITERAL_MATCH");o.put("acceptCharset","SINGLE_LITERAL_MATCH");o.putArray("varyNames").add("accept-charset").add("accept");},
            x->obs(x,0).put("firstStartedAt","2026-02-30T00:00:00.001000Z"),
            x->obs(x,0).put("firstStartedAt","2026-01-01T00:00:00.010001Z"),
            x->obs(x,0).put("secondStartedAt",obs(x,0).path("firstStartedAt").asText()),
            x->obs(x,0).put("secondStartedAt","2026-01-01T00:11:00.000000Z")
        ))reject(bad,f);
        ObjectNode invalidShared=shared(false);assertThrows(HarHttpComparisonReportParser.Problem.class,()->parse(bytes(invalidShared)));
        assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.decodeReceipt(fixed(invalidShared)));
        for(FileMutation bad:List.<FileMutation>of(
            x->obs(x,0).put("firstUrlSha256",sha("wrong")).put("secondUrlSha256",sha("wrong")),
            x->obs(x,0).put("firstStartedAt","2026-01-01T00:00:00.001000Z"),
            x->obs(x,0).put("accept","SINGLE_LITERAL_MATCH"),
            x->{obs(x,1).put("accept","SINGLE_LITERAL_MATCH");obs(x,0).put("accept","SINGLE_LITERAL_MATCH").putArray("varyNames").add("accept");}
        ))reject(bad,shared(true));
        var forged=fixed(f);forged.put("manifestFileSha256",sha("wrong manifest"));
        rehash(forged,true,false);assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.decodeReceipt(forged));
        var wrongFile=fixed(f);wrongFile.put("fileBytes",wrongFile.path("fileBytes").asInt()+1);rehash(wrongFile,false,false);
        assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.decodeReceipt(wrongFile));
    }
    @Test void fullFiftyAllUnavailableCrossFamilyAndExactSixHundredSecondBound()throws Exception{
        for(var f:List.of(dense(),unavailable(),shared(true))){
            byte[] raw=bytes(f);assertTrue(raw.length<=65536);
            var r=parse(raw);assertEquals(f.path("pairs").size(),r.pairs().size());assertEquals(fixed(f),JSON.valueToTree(r));
            assertEquals(r,HarHttpComparisonReportParser.decodeReceipt(JSON.valueToTree(r)));
        }
        assertEquals(50,parse(bytes(dense())).counts().retainedPairCount());
        assertEquals(0,parse(bytes(unavailable())).counts().retainedPairCount());
        // The pair is retained at the exact inclusive 600s boundary, but a microsecond precision injection is not allowed.
        var f=shared(true);obs(f,0).put("secondStartedAt","2026-01-01T00:10:00.002000Z");
        assertEquals(2,parse(bytes(f)).counts().retainedPairCount());
        reject(x->obs(x,0).put("secondStartedAt","2026-01-01T00:10:00.003000Z"),f);
        var future=file(masked(false));for(int i=0;i<2;i++){var o=obs(future,i);o.put("firstStartedAt","2099-01-01T00:00:00.001000Z").put("secondStartedAt","2099-01-01T00:00:00.002000Z");}
        // Actual preview clock decides current eligibility, not arbitrary local parsedAt.
        assertEquals(2,parse(bytes(future)).counts().retainedPairCount());
        var tooMany=dense();((ArrayNode)tooMany.path("pairs")).add(conditional(101,102,sha("extra"),false,false));tooMany.put("nativeEntriesCount",102);tooMany.set("counts",counts(tooMany.path("pairs")));
        var bad=rehash(fixed(tooMany),true,true);assertThrows(HarHttpComparisonReportParser.Problem.class,()->HarHttpComparisonReportParser.decodeReceipt(bad));
        var oneFamily=dense();ArrayNode only=JSON.createArrayNode();for(int i=0;i<26;i++)only.add(conditional(i*2+1,i*2+2,sha("same-family-"+i),false,false));oneFamily=HarHttpComparisonFixture.file(only,52,"26-family");
        final byte[] invalidRaw=bytes(oneFamily);assertThrows(HarHttpComparisonReportParser.Problem.class,()->parse(invalidRaw));
    }
}
