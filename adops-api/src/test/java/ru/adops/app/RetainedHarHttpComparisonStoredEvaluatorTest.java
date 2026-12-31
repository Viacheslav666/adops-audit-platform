package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.HarHttpComparisonFixture.*;

/** Independent frozen receipt envelope and masked evidence oracle (synthetic only). */
class RetainedHarHttpComparisonStoredEvaluatorTest {
    private static final UUID IMPORT=UUID.fromString("00000000-0000-0000-0000-000000000005");
    private static final String IMPORTED="2026-01-03T00:00:00.654321Z",PARSED="2026-01-03T00:00:00.000000Z";
    private static final String PREVIEW="2026-01-03T00:00:00.123456Z",EXPIRY="2026-01-03T00:15:00.123456Z";
    private static final Instant NORMAL=Instant.parse("2026-01-03T00:01:00Z");
    private static final String REV=HarHttpComparisonFreshNativeFixture.REV;
    private static final List<String> BOTH=List.of("M-24","M-X3");
    private static RetainedHarHttpComparisonStoredEvaluator.Context ctx(Instant planAt,int age){
        return new RetainedHarHttpComparisonStoredEvaluator.Context(FIX_WS,FIX_PROJECT,FIX_CONFIG,CATALOG,IMPORT,planAt,age,ORIGIN);
    }
    private static ObjectNode envelope(ObjectNode f,Instant now,int age){
        var r=receipt(f,FIX_WS,FIX_PROJECT,FIX_CONFIG,FIX_RECEIPT,PARSED);
        var summary=r.deepCopy();summary.remove("pairs");
        Instant first=null;
        for(var pair:r.path("pairs"))if(!pair.path("observation").isNull()){
            Instant at=Instant.parse(pair.path("observation").path("firstStartedAt").asText());if(first==null||at.isBefore(first))first=at;
        }
        var s=JSON.createObjectNode().put("source",SOURCE).put("importId",IMPORT.toString()).put("configVersionId",FIX_CONFIG.toString())
            .put("sourceVersion","owner-upload-v1").put("normalizerRevision",NORMALIZER).put("bindingRevision",BINDING)
            .put("normalizedSha256",r.path("normalizedSha256").asText()).put("importedAt",IMPORTED);
        if(first==null)s.putNull("observationAt").put("ageBasis","UNKNOWN").put("freshness","UNKNOWN");
        else s.put("observationAt",new java.time.format.DateTimeFormatterBuilder().appendInstant(6).toFormatter().format(first))
            .put("ageBasis","OWNER_DECLARED_HAR_PAIR_START").put("freshness",first.isBefore(now.minusSeconds(Math.min(30,age)*86400L))?"STALE":"FRESH");
        s.put("sourceTrust","OWNER_UPLOADED_UNVERIFIED").put("populationCoverageKnown",false).put("authorizesMetricPass",false).set("receiptSummary",summary);
        var proof=JSON.createObjectNode().put("previewId",FIX_RECEIPT.toString()).put("previewCreatedAt",PREVIEW).put("previewExpiresAt",EXPIRY)
            .put("previewHash",previewHash(r,"owner-é",PREVIEW,EXPIRY))
            .put("importCreatedAt",IMPORTED).put("requestSha256","b".repeat(64));
        var n=JSON.createObjectNode();n.set("source",s);n.set("receipt",r);n.set("proof",proof);return n;
    }
    private static StoredImportRepository.Plan plan(Instant now,int age,List<String> rules,StoredImportRepository.SourceData d){
        return new StoredImportRepository.Plan(UUID.randomUUID(),FIX_PROJECT,FIX_CONFIG,CATALOG,"a".repeat(64),now,now.plusSeconds(900),rules,
            d==null?List.of():List.of(d.source()),age,List.of(),rules,List.of(),REV);
    }
    @Test void exactExtendedOriginalAndTypedEvidenceWithoutCommitments()throws Exception{
        var f=parse(masked(true));var v=RetainedHarHttpComparisonStoredEvaluator.decode(ctx(NORMAL,30),envelope(f,NORMAL,30));
        var d=StoredImportRepository.httpComparisonData(v);var p=plan(NORMAL,30,BOTH,d);
        for(String rule:BOTH){
            var outcome=RetainedHarHttpComparisonStoredEvaluator.outcome(p,rule,d);
            assertEquals("PARTIAL",outcome.verdict());assertEquals("COMPLETED",outcome.status());assertFalse(outcome.complete());
            assertEquals(2,outcome.matchedEvidenceCount());assertEquals(0,outcome.omittedEvidenceCount());
            assertEquals(List.of(HarHttpComparisonFreshNativeFixture.positive(rule)),outcome.reasonCodes());
            assertEquals(HarHttpComparisonFreshNativeFixture.missing(rule,null),outcome.missingSources());
            assertEquals(HarHttpComparisonFreshNativeFixture.positions(f,rule),outcome.evidence().stream().map(StoredImportRepository.EvidenceRef::ordinal).toList());
            for(var ref:outcome.evidence()){
                assertTrue(RetainedHarHttpComparisonStoredEvaluator.validRef(ref));assertEquals(IMPORT,ref.importId());
                assertEquals(HarHttpComparisonFreshNativeFixture.typed(f,ref.ordinal()),JSON.valueToTree(RetainedHarHttpComparisonStoredEvaluator.pair(v,ref.ordinal())));
            }
        }
        for(int ordinal:List.of(0,5,6,7,8,9,10,11,51))assertThrows(IllegalArgumentException.class,()->RetainedHarHttpComparisonStoredEvaluator.pair(v,ordinal));
    }
    @Test void globalAgeInclusiveAndAllUnavailableNoAnchors()throws Exception{
        var f=parse(masked(true));Instant anchor=Instant.parse(f.path("pairs").get(0).path("observation").path("firstStartedAt").asText());
        for(int age:List.of(30,90)){
            Instant at=anchor.plusSeconds(30*86400L);
            for(boolean stale:List.of(false,true)){
                Instant now=stale?at.plusNanos(1000):at;
                var v=RetainedHarHttpComparisonStoredEvaluator.decode(ctx(now,age),envelope(f,now,age));assertEquals(stale?"STALE":"FRESH",v.snapshot().freshness());
                var d=StoredImportRepository.httpComparisonData(v);var p=plan(now,age,List.of("M-X3"),d);
                var outcome=RetainedHarHttpComparisonStoredEvaluator.outcome(p,"M-X3",d);
                assertEquals(stale?"NO_DATA":"PARTIAL",outcome.verdict());assertEquals(stale?0:2,outcome.matchedEvidenceCount());
                assertEquals(stale?List.of("FRESH_COMPATIBLE_HAR_HTTP_COMPARISON_REQUIRED"):List.of("RETAINED_LOWERCASE_HTTP_PAIRS"),outcome.reasonCodes());
            }
        }
        // Independent unit-only finite mask (not an actual native capture). Integration exercises actual subset too.
        var absent=RetainedHarHttpComparisonStoredEvaluator.decode(ctx(NORMAL,30),envelope(unavailable(),NORMAL,30));assertNull(absent.snapshot().observationAt());assertEquals("UNKNOWN",absent.snapshot().ageBasis());assertEquals("UNKNOWN",absent.snapshot().freshness());
        var d=StoredImportRepository.httpComparisonData(absent);for(String rule:BOTH){var r=RetainedHarHttpComparisonStoredEvaluator.outcome(plan(NORMAL,30,BOTH,d),rule,d);
            assertEquals("NO_DATA",r.verdict());assertEquals(List.of("NO_"+HarHttpComparisonFreshNativeFixture.noFamily(rule)),r.reasonCodes());assertEquals(HarHttpComparisonFreshNativeFixture.missing(rule,HarHttpComparisonFreshNativeFixture.noFamily(rule)),r.missingSources());assertEquals(0,r.matchedEvidenceCount());assertTrue(r.evidence().isEmpty());assertEquals(0,r.omittedEvidenceCount());}
        var missing=RetainedHarHttpComparisonStoredEvaluator.outcome(plan(NORMAL,30,BOTH,null),"M-24",null);
        assertEquals("NO_DATA",missing.verdict());assertEquals(List.of(HarHttpComparisonFreshNativeFixture.FRESH_REQUIRED),missing.reasonCodes());
    }
    @Test void exactShapeAndIndependentOriginalPairProofRejectRehashedCorruption()throws Exception{
        var f=parse(masked(true));var original=envelope(f,NORMAL,30);var context=ctx(NORMAL,30);
        for(String variant:List.of("EXTRA_ROOT","WRONG_SOURCE","MISSING_NULL","BAD_ANCHOR","BAD_AGE","BAD_FRESH","BAD_IMPORT","BAD_PROOF","BAD_TTL","WRONG_SCOPE","SUMMARY_PAIRS","BAD_SUMMARY","BAD_RECEIPT","FUTURE","IMPOSSIBLE_SHARED")){
            ObjectNode n=original.deepCopy();var s=(ObjectNode)n.path("source");var r=(ObjectNode)n.path("receipt");var p=(ObjectNode)n.path("proof");
            switch(variant){
                case "EXTRA_ROOT"->n.put("unexpected",1);
                case "WRONG_SOURCE"->s.put("source","GSC_QUERY_CSV");
                case "MISSING_NULL"->s.remove("observationAt");
                case "BAD_ANCHOR"->s.put("observationAt","2026-01-01T00:00:00.030000Z");
                case "BAD_AGE"->s.put("ageBasis","UNKNOWN");
                case "BAD_FRESH"->s.put("freshness","STALE");
                case "BAD_IMPORT"->s.put("importedAt",PREVIEW);
                case "BAD_PROOF"->p.put("previewHash","zz");
                case "BAD_TTL"->p.put("previewExpiresAt","2026-01-03T00:15:00.123457Z");
                case "WRONG_SCOPE"->r.put("workspaceId",UUID.randomUUID().toString());
                case "SUMMARY_PAIRS"->((ObjectNode)s.path("receiptSummary")).set("pairs",r.path("pairs"));
                case "BAD_SUMMARY"->((ObjectNode)s.path("receiptSummary").path("counts")).put("conditional304Count",2);
                case "BAD_RECEIPT"->((ObjectNode)r.path("pairs").get(0).path("observation")).put("baselineEtag","WEAK");
                case "FUTURE"->{((ObjectNode)r.path("pairs").get(0).path("observation")).put("firstStartedAt","2099-01-01T00:00:00.010000Z").put("secondStartedAt","2099-01-01T00:00:00.020000Z");rehash(r,true,true);}
                case "IMPOSSIBLE_SHARED"->n=envelope(shared(false),NORMAL,30);
            }
            ObjectNode forged=n;assertThrows(IllegalArgumentException.class,()->RetainedHarHttpComparisonStoredEvaluator.decode(context,forged),variant);
        }
    }
}
