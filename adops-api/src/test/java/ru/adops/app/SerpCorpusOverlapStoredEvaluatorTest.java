package ru.adops.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.serp.SerpAdvancedReportParser;
import ru.adops.app.connector.serp.SerpCorpusReceipt;

import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportRepository.*;
import static ru.adops.app.StoredImportEvaluator.*;
import static ru.adops.app.SerpCorpusOverlapStoredEvaluator.*;

/** Pure arithmetic/projection contract against synthetic receipt shapes. Real persisted native proof
 * is exercised independently through the restricted PostgreSQL/HTTP workflow. */
class SerpCorpusOverlapStoredEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),PROJECT=UUID.randomUUID(),CONFIG=UUID.randomUUID(),ID=UUID.randomUUID(),PREVIEW=UUID.randomUUID();
    private static final String CAT=SerpCorpusReceipt.CATALOG;
    private static final Instant AT=Instant.parse("2026-12-29T12:00:00.000001Z");
    private static String hash(int n){return String.format(Locale.ROOT,"%064x",n);}
    private static int[] ten(){return new int[]{1,2,3,4,5,6,7,8,9,10};}
    private static SerpCorpusRepository.Corpus corpus(List<String> observed,List<Boolean> eligible,List<int[]> urls){
        String imported=SerpCorpusReceipt.time(AT.minusSeconds(60));
        var members=new ArrayList<SerpCorpusReceipt.Member>();
        for(int i=0;i<observed.size();i++){
            var rows=new ArrayList<SerpCorpusReceipt.Row>();
            int[] values=urls.get(i);int size=eligible.get(i)?values.length:Math.min(9,values.length);
            for(int j=0;j<size;j++)rows.add(new SerpCorpusReceipt.Row((j+1)*2,j+1,j+1,1,"LEFT",
                new SerpAdvancedReportParser.Url("USABLE",hash(1000+values[j]),hash(999))));
            members.add(new SerpCorpusReceipt.Member(UUID.randomUUID(),hash(100+i),hash(200+i),observed.get(i),imported,
                "NONE_REPORTED","ARRAY_RETAINED",eligible.get(i),eligible.get(i)?null:"MISSING_RANK_GROUP",rows));
        }
        var r=new SerpCorpusReceipt(PREVIEW,WS,PROJECT,CONFIG,CAT,hash(800),SOURCE,SerpCorpusReceipt.VERSION,
            SerpCorpusReceipt.NORMALIZER,SerpCorpusReceipt.BINDING,SerpCorpusReceipt.TRUST,false,false,
            "0.1.20261101",hash(801),2840,"en","DESKTOP","WINDOWS",observed.getFirst().substring(0,10),
            Collections.min(observed),Collections.max(observed),members.size(),(int)eligible.stream().filter(Boolean::booleanValue).count(),
            hash(802),hash(803),members,hash(804));
        return new SerpCorpusRepository.Corpus(ID,PREVIEW,hash(805),PROJECT,CONFIG,CAT,imported,"COMMITTED",r);
    }
    private static SourceData data(SerpCorpusRepository.Corpus corpus,Instant planAt,int age){
        var verified=fromProven(WS,PROJECT,CONFIG,CAT,ID,planAt,age,corpus);
        return new SourceData(serpCorpusSnapshot(verified.snapshot()),null,WS,null,null,null,null,null,null,null,null,null,null,null,null,null,null,verified);
    }
    private static Plan plan(List<String> rules,List<SourceData> data,Instant planAt,int age,String revision){
        var sources=data.stream().map(SourceData::source).toList();
        var supported=REVISION_V30.equals(revision)?overlapPlanSupported(rules,sources):SUPPORTED_V29;
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,CAT,hash(20),planAt,planAt.plusSeconds(900),rules,sources,age,List.of(),
            rules.stream().filter(supported::contains).toList(),rules.stream().filter(x->!supported.contains(x)).toList(),revision);
    }
    private static Outcome evaluate(SourceData data,Instant planAt,int age){
        return new StoredImportEvaluator().evaluate(plan(List.of(RULE),List.of(data),planAt,age,REVISION_V30),List.of(data)).getFirst();
    }
    @Test void triangularOrdinalsAllFullRosterSizesAndDensePositivePairs(){
        int tested=0;
        for(int n=2;n<=10;n++){
            int next=1;for(int i=1;i<=n;i++)for(int j=i+1;j<=n;j++){assertEquals(next++,pairOrdinal(n,i,j));tested++;}
            assertEquals(choose2(n),next-1);
        }
        assertEquals(165,tested);
        var d=data(corpus(Collections.nCopies(10,"2026-12-29T10:00:00Z"),Collections.nCopies(10,true),
            Collections.nCopies(10,ten())),AT,30);
        var summary=d.serpCorpus().snapshot().receiptSummary();
        assertEquals(List.of(10,10,10,45,45,45),List.of(summary.coreCount(),summary.eligibleDepth10Count(),summary.freshEligibleCount(),
            summary.selectedPairCount(),summary.eligiblePairCount(),summary.freshComparablePairCount()));
        var o=evaluate(d,AT,30);assertEquals("PARTIAL",o.verdict());assertEquals(List.of(POSITIVE),o.reasonCodes());
        assertEquals(45,o.matchedEvidenceCount());assertEquals(0,o.omittedEvidenceCount());assertFalse(o.complete());
        for(int i=1;i<=45;i++){
            var pair=d.serpCorpus().pair(i);validatePair(pair);
            assertEquals(i,o.evidence().get(i-1).ordinal());assertEquals(KIND,o.evidence().get(i-1).kind());
            assertEquals(10,pair.commonDistinctUrlCount());
            for(int j=0;j<10;j++)assertEquals(List.of((j+1)*2),pair.commonUrlGroups().get(j).leftItemOrdinals());
        }
    }
    @Test void duplicateMultiplicityCannotMeetThresholdAndAllCommonGroupsKept(){
        String t="2026-12-29T10:00:00Z";
        int[] duplicate2={1,1,1,1,1,2,2,2,2,2};
        var d2=data(corpus(List.of(t,t),List.of(true,true),List.of(duplicate2,duplicate2)),AT,30);
        var no=evaluate(d2,AT,30);assertEquals("NO_DATA",no.verdict());assertEquals(List.of(NO_OVERLAP),no.reasonCodes());
        assertEquals(1,d2.serpCorpus().snapshot().receiptSummary().freshComparablePairCount());
        int[] l={3,1,1,2,3,1,2,2,3,1},r={1,2,3,1,3,2,1,3,2,2};
        var d3=data(corpus(List.of(t,t),List.of(true,true),List.of(l,r)),AT,30);
        var yes=evaluate(d3,AT,30);assertEquals(1,yes.matchedEvidenceCount());assertEquals(0,yes.omittedEvidenceCount());
        var pair=d3.serpCorpus().pair(1);assertEquals(3,pair.commonDistinctUrlCount());validatePair(pair);
        assertEquals(List.of(List.of(2,10,18),List.of(4,6,12,20),List.of(8,14,16)),pair.commonUrlGroups().stream().map(CommonUrlGroup::leftItemOrdinals).toList());
        assertEquals(List.of(6,10,16),pair.commonUrlGroups().getFirst().rightItemOrdinals());
    }
    @Test void globalStaleAllowsSparseFreshPairAndCutoffIsExactUtcInstant(){
        var c=corpus(List.of("2026-11-29T12:00:00Z","2026-11-29T12:00:01Z","2026-11-29T12:00:02Z"),List.of(true,true,true),Collections.nCopies(3,ten()));
        var d=data(c,AT,90);assertEquals("STALE",d.source().freshness());
        var r=evaluate(d,AT,90);assertEquals(List.of(3),r.evidence().stream().map(EvidenceRef::ordinal).toList());
        assertEquals(1,d.serpCorpus().snapshot().receiptSummary().freshComparablePairCount());
        var exact=AT.minusNanos(1000);var all=data(c,exact,30);
        assertEquals("FRESH",all.source().freshness());assertEquals(List.of(1,2,3),evaluate(all,exact,30).evidence().stream().map(EvidenceRef::ordinal).toList());
        var ineligible=data(corpus(List.of("2026-12-29T10:00:00Z","2026-12-29T10:00:00Z"),List.of(true,false),List.of(ten(),ten())),AT,30);
        assertEquals(List.of(INSUFFICIENT),evaluate(ineligible,AT,30).reasonCodes());
        assertEquals(0,ineligible.serpCorpus().snapshot().receiptSummary().freshComparablePairCount());
    }
    @Test void closedSnapshotRejectsChangedCountsCoercionAndStrayReceiptPayloads(){
        var d=data(corpus(List.of("2026-12-29T10:00:00Z","2026-12-29T10:00:00Z"),List.of(true,true),List.of(ten(),ten())),AT,30);
        var mapper=new ObjectMapper();var actual=d.serpCorpus().snapshot();ObjectNode projected=mapper.valueToTree(actual);
        assertEquals(actual,decodeSnapshot(projected));assertEquals(15,projected.size());
        assertFalse(projected.toString().contains("querySha256"));assertFalse(projected.toString().contains("members"));
        ObjectNode extra=projected.deepCopy();extra.put("querySha256",hash(333));assertThrows(IllegalArgumentException.class,()->decodeSnapshot(extra));
        ObjectNode count=projected.deepCopy();((ObjectNode)count.path("receiptSummary")).put("freshComparablePairCount",0);
        assertThrows(IllegalArgumentException.class,()->decodeSnapshot(count));
        ObjectNode coerced=projected.deepCopy();((ObjectNode)coerced.path("receiptSummary")).put("coreCount","2");
        assertThrows(IllegalArgumentException.class,()->decodeSnapshot(coerced));
        var forged=plan(List.of(RULE),List.of(d),AT.plusSeconds(1),30,REVISION_V30);
        assertThrows(IllegalArgumentException.class,()->new StoredImportEvaluator().evaluate(forged,List.of(d)));
    }
    @Test void oldSourceAdmissionAndDistinctIdsAreNotBroadened(){
        var c=new SourceSelection(SOURCE,ID);var q=new SourceSelection(COLLECTION_SOURCE,UUID.randomUUID());
        var serp=new SourceSelection(SerpAdvancedStoredEvaluator.SOURCE,UUID.randomUUID());
        var manifest=new SourceSelection(ElmoAuditManifestStoredEvaluator.SOURCE,UUID.randomUUID());
        assertTrue(overlapSelectionsAllowed(List.of(RULE),List.of(c)));
        assertFalse(overlapSelectionsAllowed(List.of(RULE),List.of(q)));
        assertFalse(overlapSelectionsAllowed(List.of(RULE),List.of(c,q)));
        assertTrue(overlapSelectionsAllowed(List.of(RULE,COLLECTION_RULE),List.of(c,q)));
        assertTrue(overlapSelectionsAllowed(List.of(RULE,COLLECTION_RULE),List.of(q)));
        assertFalse(overlapSelectionsAllowed(List.of(RULE,COLLECTION_RULE),List.of(c)));
        assertFalse(overlapSelectionsAllowed(List.of(RULE,COLLECTION_RULE),List.of(c,new SourceSelection(COLLECTION_SOURCE,ID))));
        assertFalse(collectionSelectionsAllowed(List.of(COLLECTION_RULE),List.of(q,c)));
        assertTrue(overlapSelectionsAllowed(List.of(RULE,"N-44"),List.of(c,serp)));
        assertTrue(overlapSelectionsAllowed(List.of(RULE,"N-26"),List.of(c,manifest)));
        assertFalse(overlapSelectionsAllowed(List.of(RULE,"N-26"),List.of(c)));
        assertFalse(overlapSelectionsAllowed(List.of(COLLECTION_RULE),List.of(c,q)));
        assertFalse(SUPPORTED_V29.contains(RULE));assertTrue(SUPPORTED_V30.contains(RULE));
    }
}
