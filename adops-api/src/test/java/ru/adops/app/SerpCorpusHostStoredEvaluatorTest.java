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
class SerpCorpusHostStoredEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),PROJECT=UUID.randomUUID(),CONFIG=UUID.randomUUID(),ID=UUID.randomUUID(),PREVIEW=UUID.randomUUID();
    private static final String CAT=SerpCorpusReceipt.CATALOG;
    private static final Instant AT=Instant.parse("2026-12-29T12:00:00.000001Z");
    private static String hash(int n){return String.format(Locale.ROOT,"%064x",n);}
    private static int[] ten(){return new int[]{1,2,3,4,5,6,7,8,9,10};}
    private static SerpCorpusRepository.Corpus corpus(List<String> observed,List<Boolean> eligible,List<int[]> urls,List<int[]> hosts){
        String imported=SerpCorpusReceipt.time(AT.minusSeconds(60));
        var members=new ArrayList<SerpCorpusReceipt.Member>();
        for(int i=0;i<observed.size();i++){
            var rows=new ArrayList<SerpCorpusReceipt.Row>();
            int[] values=urls.get(i);int size=eligible.get(i)?values.length:Math.min(9,values.length);
            for(int j=0;j<size;j++)rows.add(new SerpCorpusReceipt.Row((j+1)*2,j+1,j+1,1,"LEFT",
                new SerpAdvancedReportParser.Url("USABLE",hash(1000+values[j]),hash(hosts.get(i)[j]))));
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
        var supported=REVISION_V31.equals(revision)?hostPlanSupported(rules,sources):REVISION_V30.equals(revision)?overlapPlanSupported(rules,sources):SUPPORTED_V29;
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,CAT,hash(20),planAt,planAt.plusSeconds(900),rules,sources,age,List.of(),
            rules.stream().filter(supported::contains).toList(),rules.stream().filter(x->!supported.contains(x)).toList(),revision);
    }
    private static Outcome evaluate(SourceData data,Instant planAt,int age){
        return new StoredImportEvaluator().evaluate(plan(List.of(SerpCorpusHostStoredEvaluator.RULE),List.of(data),planAt,age,REVISION_V31),List.of(data)).getFirst();
    }

    private static final String HOST_RULE="N-14";
    private static int[] filled(int n){var result=new int[10];Arrays.fill(result,n);return result;}
    private static int[] range(int start){return java.util.stream.IntStream.range(start,start+10).toArray();}
    @Test void fullEligibleRosterBeforeFreshnessFilteringAndExactMicroCutoff(){
        var c=corpus(List.of("2026-11-29T12:00:00Z","2026-11-29T12:00:01Z","2026-11-29T12:00:02Z","2026-11-29T12:00:03Z"),
            List.of(true,true,false,true),Collections.nCopies(4,ten()),
            List.of(filled(1),new int[]{2,3,2,3,3,3,3,3,3,3},filled(9),new int[]{4,2,4,2,4,4,4,4,4,4}));
        var d=data(c,AT,90);assertEquals("STALE",d.source().freshness());
        var summary=d.serpCorpus().snapshot().receiptSummary();
        assertEquals(2,summary.freshEligibleCount());assertEquals(3,summary.eligibleDepth10Count());
        var hosts=d.serpCorpus().hosts();assertEquals(List.of(2,3,4),hosts.stream().map(SerpCorpusHostStoredEvaluator.Host::hostOrdinal).toList());
        var first=hosts.getFirst();assertEquals(2,first.matchedQueryCount());
        assertEquals(List.of(
            new SerpCorpusHostStoredEvaluator.HostMember(2,"2026-11-29T12:00:01Z",List.of(2,6)),
            new SerpCorpusHostStoredEvaluator.HostMember(4,"2026-11-29T12:00:03Z",List.of(4,8))),first.memberMatches());
        SerpCorpusHostStoredEvaluator.validateHost(first);SerpCorpusHostStoredEvaluator.validateHosts(hosts,summary);
        var o=evaluate(d,AT,90);assertEquals("PARTIAL",o.verdict());assertEquals(List.of(SerpCorpusHostStoredEvaluator.POSITIVE),o.reasonCodes());
        assertEquals(3,o.matchedEvidenceCount());assertEquals(0,o.omittedEvidenceCount());assertFalse(o.complete());
        assertEquals(List.of(2,3,4),o.evidence().stream().map(EvidenceRef::ordinal).toList());
        assertTrue(o.evidence().stream().allMatch(r->r.kind().equals(SerpCorpusHostStoredEvaluator.KIND)));
        var exact=AT.minusNanos(1000);var all=data(c,exact,30);
        assertEquals("FRESH",all.source().freshness());assertEquals(List.of(1,2,3,4),all.serpCorpus().hosts().stream().map(SerpCorpusHostStoredEvaluator.Host::hostOrdinal).toList());
        assertEquals(first,all.serpCorpus().host(2)); // stale-only ordinal1 reappears; ordinal2 stable.
        var stale=data(c,AT,29);assertTrue(stale.serpCorpus().hosts().isEmpty());
        assertEquals(List.of(SerpCorpusHostStoredEvaluator.INSUFFICIENT),evaluate(stale,AT,29).reasonCodes());
        var staleOutcome=evaluate(stale,AT,29);assertEquals("NO_DATA",staleOutcome.verdict());assertEquals(0,staleOutcome.matchedEvidenceCount());
        assertTrue(staleOutcome.evidence().isEmpty());
        // Every fresh eligible member's rows are a partition, never repeated across hosts.
        var incomplete=new ArrayList<>(hosts);incomplete.removeLast();
        assertThrows(IllegalArgumentException.class,()->SerpCorpusHostStoredEvaluator.validateHosts(incomplete,summary));
        var duplicate=new ArrayList<>(hosts);duplicate.set(1,new SerpCorpusHostStoredEvaluator.Host(3,2,first.memberMatches()));
        assertThrows(IllegalArgumentException.class,()->SerpCorpusHostStoredEvaluator.validateHosts(duplicate,summary));
        var wrongObs=new SerpCorpusHostStoredEvaluator.Host(2,2,List.of(new SerpCorpusHostStoredEvaluator.HostMember(2,"2026-11-29T12:00:02Z",List.of(2,6)),first.memberMatches().getLast()));
        duplicate.set(0,wrongObs);
        assertThrows(IllegalArgumentException.class,()->SerpCorpusHostStoredEvaluator.validateHosts(duplicate,summary));
    }

    @Test void exactHostQueryInventoryIncludesSingletonAndDistinctSubdomainHashesNoThreshold(){
        String t="2026-12-29T10:00:00Z";
        var unique=java.util.stream.IntStream.range(0,10).mapToObj(i->range(10*i+1)).toList();
        var d=data(corpus(Collections.nCopies(10,t),Collections.nCopies(10,true),Collections.nCopies(10,ten()),unique),AT,30);
        var hosts=d.serpCorpus().hosts();assertEquals(100,hosts.size());
        var o=evaluate(d,AT,30);assertEquals(100,o.matchedEvidenceCount());
        assertEquals(java.util.stream.IntStream.rangeClosed(1,100).boxed().toList(),o.evidence().stream().map(EvidenceRef::ordinal).toList());
        for(var h:hosts){assertEquals(1,h.matchedQueryCount());assertEquals(1,h.memberMatches().getFirst().itemOrdinals().size());}
        // Same URLs but different host hash is distinct in this pure projection fixture; actual native proof binds both hashes separately.
        var repeat=data(corpus(List.of(t,t),List.of(true,false),List.of(new int[]{1,1,1,2,2,2,3,4,5,6},ten()),
            List.of(new int[]{1,1,1,1,1,1,2,2,3,4},filled(99))),AT,30);
        var result=evaluate(repeat,AT,30);assertEquals(4,result.matchedEvidenceCount());
        assertEquals(1,repeat.serpCorpus().host(1).matchedQueryCount());
        assertEquals(List.of(2,4,6,8,10,12),repeat.serpCorpus().host(1).memberMatches().getFirst().itemOrdinals());
        assertEquals(1,repeat.serpCorpus().snapshot().receiptSummary().freshEligibleCount());
        var joint= new StoredImportEvaluator().evaluate(plan(List.of("N-03","N-14"),List.of(repeat),AT,30,REVISION_V31),List.of(repeat));
        assertEquals("NO_DATA",joint.stream().filter(x->x.ruleId().equals("N-03")).findFirst().orElseThrow().verdict());
        assertEquals("PARTIAL",joint.stream().filter(x->x.ruleId().equals("N-14")).findFirst().orElseThrow().verdict());
        var none=data(corpus(List.of(t,t),List.of(false,false),List.of(ten(),ten()),List.of(filled(1),filled(2))),AT,30);
        assertEquals(0,none.serpCorpus().snapshot().receiptSummary().eligibleDepth10Count());assertTrue(none.serpCorpus().hosts().isEmpty());
        assertEquals(List.of(SerpCorpusHostStoredEvaluator.INSUFFICIENT),evaluate(none,AT,30).reasonCodes());
    }
    @Test void hostAdmissionIsExactImmediateResidualIncludingSharedCorpusAndOldFamilies(){
        var c=new SourceSelection(SOURCE,ID);var q=new SourceSelection(COLLECTION_SOURCE,UUID.randomUUID());
        var serp=new SourceSelection(SerpAdvancedStoredEvaluator.SOURCE,UUID.randomUUID());
        var manifest=new SourceSelection(ElmoAuditManifestStoredEvaluator.SOURCE,UUID.randomUUID());
        assertTrue(hostSelectionsAllowed(List.of(HOST_RULE),List.of(c)));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE),List.of(q)));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE),List.of(c,q)));
        assertTrue(hostSelectionsAllowed(List.of(HOST_RULE,RULE),List.of(c)));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE,RULE),List.of()));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE,RULE),List.of(q)));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE,RULE),List.of(c,q)));
        for(var ids:List.of(List.of(HOST_RULE,COLLECTION_RULE),List.of(HOST_RULE,RULE,COLLECTION_RULE))){
            assertTrue(hostSelectionsAllowed(ids,List.of(c,q)));
            assertTrue(hostSelectionsAllowed(ids,List.of(q)));
            assertFalse(hostSelectionsAllowed(ids,List.of(c)));
            assertFalse(hostSelectionsAllowed(ids,List.of(c,new SourceSelection(COLLECTION_SOURCE,ID))));
            assertFalse(hostSelectionsAllowed(ids,List.of(c,c,q)));
        }
        assertTrue(hostSelectionsAllowed(List.of(HOST_RULE,"N-44"),List.of(c,serp)));
        assertTrue(hostSelectionsAllowed(List.of(HOST_RULE,RULE,"N-44"),List.of(c,serp)));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE,"N-44"),List.of(c)));
        assertTrue(hostSelectionsAllowed(List.of(HOST_RULE,RULE,"N-26"),List.of(c,manifest)));
        assertFalse(hostSelectionsAllowed(List.of(HOST_RULE,RULE,"N-26"),List.of(c)));
        assertFalse(hostSelectionsAllowed(List.of(RULE,COLLECTION_RULE),List.of(c,q)));
        assertFalse(SUPPORTED_V30.contains(HOST_RULE));assertTrue(SUPPORTED_V31.contains(HOST_RULE));
        assertFalse(hostRule(REVISION_V30,HOST_RULE));assertTrue(hostRule(REVISION_V31,HOST_RULE));
        assertTrue(overlapRule(REVISION_V31,RULE));assertTrue(hostRule(REVISION_V32,HOST_RULE));assertTrue(hostRule(REVISION_V33,HOST_RULE));assertTrue(hostRule(REVISION_V34,HOST_RULE));assertTrue(hostRule("stored-import-evaluator-v35",HOST_RULE));assertFalse(hostRule("stored-import-evaluator-v38",HOST_RULE));
    }
}
