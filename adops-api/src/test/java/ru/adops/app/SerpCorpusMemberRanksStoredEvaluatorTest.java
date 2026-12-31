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
class SerpCorpusMemberRanksStoredEvaluatorTest {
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
        var supported=REVISION_V32.equals(revision)?rankPlanSupported(rules,sources):REVISION_V31.equals(revision)?hostPlanSupported(rules,sources):REVISION_V30.equals(revision)?overlapPlanSupported(rules,sources):SUPPORTED_V29;
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,CAT,hash(20),planAt,planAt.plusSeconds(900),rules,sources,age,List.of(),
            rules.stream().filter(supported::contains).toList(),rules.stream().filter(x->!supported.contains(x)).toList(),revision);
    }

    private static final String N15="N-15",H="N-14";
    private static Outcome evaluate(SourceData data,Instant planAt,int age){
        return new StoredImportEvaluator().evaluate(plan(List.of(N15),List.of(data),planAt,age,REVISION_V32),List.of(data)).getFirst();
    }
    private static int[] filled(int n){var result=new int[10];Arrays.fill(result,n);return result;}
    private static int[] range(int start){return java.util.stream.IntStream.range(start,start+10).toArray();}
    @Test void exactFullEligibleHostRosterOriginalRankAndItemPartitionAtMicroCutoff(){
        var c=corpus(List.of("2026-11-29T12:00:00Z","2026-11-29T12:00:01Z","2026-11-29T12:00:02Z","2026-11-29T12:00:03Z"),
            List.of(true,true,false,true),Collections.nCopies(4,ten()),
            List.of(filled(1),new int[]{2,3,3,2,3,3,3,3,3,3},filled(9),new int[]{4,2,4,4,4,4,2,4,4,4}));
        var d=data(c,AT,90);assertEquals("STALE",d.source().freshness());var summary=d.serpCorpus().snapshot().receiptSummary();
        assertEquals(2,summary.freshEligibleCount());assertEquals(3,summary.eligibleDepth10Count());
        var rows=d.serpCorpus().memberRanks();assertEquals(List.of(2,4),rows.stream().map(SerpCorpusMemberRanksStoredEvaluator.MemberRanks::memberOrdinal).toList());
        var first=rows.getFirst();var last=rows.getLast();
        assertEquals(new SerpCorpusMemberRanksStoredEvaluator.HostMatch(2,1,2,List.of(new SerpCorpusMemberRanksStoredEvaluator.RankRow(1,2),new SerpCorpusMemberRanksStoredEvaluator.RankRow(4,8))),first.hostMatches().getFirst());
        assertEquals(new SerpCorpusMemberRanksStoredEvaluator.HostMatch(2,2,4,List.of(new SerpCorpusMemberRanksStoredEvaluator.RankRow(2,4),new SerpCorpusMemberRanksStoredEvaluator.RankRow(7,14))),last.hostMatches().getFirst());
        assertEquals("2026-11-29T12:00:01Z",first.observedAt());assertEquals("2026-11-29T12:00:03Z",last.observedAt());
        SerpCorpusMemberRanksStoredEvaluator.validateMemberRanks(first);SerpCorpusMemberRanksStoredEvaluator.validateMembers(rows,summary);
        SerpCorpusMemberRanksStoredEvaluator.validateHostPartition(rows,d.serpCorpus().hosts());
        var o=evaluate(d,AT,90);assertEquals("PARTIAL",o.verdict());assertEquals(List.of(SerpCorpusMemberRanksStoredEvaluator.POSITIVE),o.reasonCodes());
        assertEquals(2,o.matchedEvidenceCount());assertEquals(0,o.omittedEvidenceCount());assertFalse(o.complete());
        assertEquals(List.of(2,4),o.evidence().stream().map(EvidenceRef::ordinal).toList());assertTrue(o.evidence().stream().allMatch(r->r.kind().equals(SerpCorpusMemberRanksStoredEvaluator.KIND)));
        var exact=AT.minusNanos(1000);var all=data(c,exact,30);
        assertEquals("FRESH",all.source().freshness());assertEquals(List.of(1,2,4),all.serpCorpus().memberRanks().stream().map(SerpCorpusMemberRanksStoredEvaluator.MemberRanks::memberOrdinal).toList());
        assertEquals(first,all.serpCorpus().memberRanks(2));assertEquals(last,all.serpCorpus().memberRanks(4)); // stale-only H1 reappears; H2 stable
        var stale=data(c,AT,29);assertTrue(stale.serpCorpus().memberRanks().isEmpty());var staleOutcome=evaluate(stale,AT,29);
        assertEquals("NO_DATA",staleOutcome.verdict());assertEquals(List.of(SerpCorpusMemberRanksStoredEvaluator.INSUFFICIENT),staleOutcome.reasonCodes());assertEquals(0,staleOutcome.matchedEvidenceCount());assertTrue(staleOutcome.evidence().isEmpty());
        assertThrows(IllegalArgumentException.class,()->SerpCorpusMemberRanksStoredEvaluator.validateMembers(List.of(first),summary));
        assertThrows(IllegalArgumentException.class,()->SerpCorpusMemberRanksStoredEvaluator.validateMembers(List.of(first,first),summary));
        var wrongObserved=new SerpCorpusMemberRanksStoredEvaluator.MemberRanks(2,"2026-11-29T12:00:02Z",first.hostMatches());
        assertThrows(IllegalArgumentException.class,()->SerpCorpusMemberRanksStoredEvaluator.validateMembers(List.of(wrongObserved,last),summary));
        var wrongMin=new SerpCorpusMemberRanksStoredEvaluator.HostMatch(2,4,8,first.hostMatches().getFirst().rows());
        var wrongBest=new SerpCorpusMemberRanksStoredEvaluator.HostMatch(2,1,8,first.hostMatches().getFirst().rows());
        for(var bad:List.of(wrongMin,wrongBest,new SerpCorpusMemberRanksStoredEvaluator.HostMatch(2,1,2,List.of(new SerpCorpusMemberRanksStoredEvaluator.RankRow(1,2),new SerpCorpusMemberRanksStoredEvaluator.RankRow(1,8))))){
            assertThrows(IllegalArgumentException.class,()->SerpCorpusMemberRanksStoredEvaluator.validateMemberRanks(new SerpCorpusMemberRanksStoredEvaluator.MemberRanks(2,first.observedAt(),List.of(bad,first.hostMatches().getLast()))));
        }
        var wrongPartition=new ArrayList<>(d.serpCorpus().hosts());wrongPartition.removeLast();assertThrows(IllegalArgumentException.class,()->SerpCorpusMemberRanksStoredEvaluator.validateHostPartition(rows,wrongPartition));
    }
    @Test void completeMemberWitnessesIncludeSingletonAndRepeatRowsAndAllThreeKinds(){
        String t="2026-12-29T10:00:00Z";
        var unique=java.util.stream.IntStream.range(0,10).mapToObj(i->range(10*i+1)).toList();
        var d=data(corpus(Collections.nCopies(10,t),Collections.nCopies(10,true),Collections.nCopies(10,ten()),unique),AT,30);
        var ranks=d.serpCorpus().memberRanks();assertEquals(10,ranks.size());assertEquals(100,d.serpCorpus().hosts().size());
        var result=evaluate(d,AT,30);assertEquals(10,result.matchedEvidenceCount());assertEquals(java.util.stream.IntStream.rangeClosed(1,10).boxed().toList(),result.evidence().stream().map(EvidenceRef::ordinal).toList());
        for(var m:ranks){assertEquals(10,m.hostMatches().size());for(var h:m.hostMatches()){assertEquals(1,h.rows().size());assertEquals(h.rows().getFirst().rankGroup(),h.minRankGroup());assertEquals(h.rows().getFirst().itemOrdinal(),h.bestItemOrdinal());}}
        var repeat=data(corpus(List.of(t,t),List.of(true,false),List.of(new int[]{1,1,1,2,2,2,3,4,5,6},ten()),
            List.of(new int[]{1,1,1,1,1,1,2,2,3,4},filled(99))),AT,30);
        assertEquals(1,evaluate(repeat,AT,30).matchedEvidenceCount());
        assertEquals(List.of(1,2,3,4,5,6),repeat.serpCorpus().memberRanks().getFirst().hostMatches().getFirst().rows().stream().map(SerpCorpusMemberRanksStoredEvaluator.RankRow::rankGroup).toList());
        var joint=new StoredImportEvaluator().evaluate(plan(List.of("N-03","N-14","N-15"),List.of(repeat),AT,30,REVISION_V32),List.of(repeat));
        assertEquals("NO_DATA",joint.stream().filter(x->x.ruleId().equals("N-03")).findFirst().orElseThrow().verdict());
        for(String rule:List.of("N-14","N-15"))assertEquals("PARTIAL",joint.stream().filter(x->x.ruleId().equals(rule)).findFirst().orElseThrow().verdict());
        var none=data(corpus(List.of(t,t),List.of(false,false),List.of(ten(),ten()),List.of(filled(1),filled(2))),AT,30);
        assertEquals(0,none.serpCorpus().snapshot().receiptSummary().eligibleDepth10Count());assertTrue(none.serpCorpus().memberRanks().isEmpty());assertEquals(List.of(SerpCorpusMemberRanksStoredEvaluator.INSUFFICIENT),evaluate(none,AT,30).reasonCodes());
    }
    @Test void exactV32ImmediateResidualPreservesSharedCorpusAndOldFamilies(){
        var c=new SourceSelection(SOURCE,ID);var q=new SourceSelection(COLLECTION_SOURCE,UUID.randomUUID());var serp=new SourceSelection(SerpAdvancedStoredEvaluator.SOURCE,UUID.randomUUID());var manifest=new SourceSelection(ElmoAuditManifestStoredEvaluator.SOURCE,UUID.randomUUID());
        for(var rules:List.of(List.of(N15),List.of(N15,H),List.of(N15,RULE),List.of(N15,H,RULE))){
            assertTrue(rankSelectionsAllowed(rules,List.of(c)));assertFalse(rankSelectionsAllowed(rules,List.of()));assertFalse(rankSelectionsAllowed(rules,List.of(q)));assertFalse(rankSelectionsAllowed(rules,List.of(c,q)));assertFalse(rankSelectionsAllowed(rules,List.of(c,c)));
            var mixed=new ArrayList<>(rules);mixed.add(COLLECTION_RULE);assertTrue(rankSelectionsAllowed(mixed,List.of(q,c)));assertTrue(rankSelectionsAllowed(mixed,List.of(q)));assertFalse(rankSelectionsAllowed(mixed,List.of(c)));assertFalse(rankSelectionsAllowed(mixed,List.of(c,new SourceSelection(COLLECTION_SOURCE,ID))));assertFalse(rankSelectionsAllowed(mixed,List.of(q,c,c)));
        }
        assertTrue(rankSelectionsAllowed(List.of(N15,"N-44"),List.of(c,serp)));assertTrue(rankSelectionsAllowed(List.of(N15,H,RULE,"N-44"),List.of(c,serp)));assertFalse(rankSelectionsAllowed(List.of(N15,"N-44"),List.of(c)));
        assertTrue(rankSelectionsAllowed(List.of(N15,H,RULE,"N-26"),List.of(c,manifest)));assertFalse(rankSelectionsAllowed(List.of(N15,H,RULE,"N-26"),List.of(c)));
        assertFalse(rankSelectionsAllowed(List.of(H,RULE,COLLECTION_RULE),List.of(c,q)));assertFalse(SUPPORTED_V31.contains(N15));assertTrue(SUPPORTED_V32.contains(N15));
        assertFalse(rankRule(REVISION_V31,N15));assertTrue(rankRule(REVISION_V32,N15));assertTrue(rankRule(REVISION_V33,N15));assertTrue(rankRule(REVISION_V34,N15));assertTrue(hostRule(REVISION_V33,H));assertTrue(overlapRule(REVISION_V33,RULE));assertTrue(rankRule("stored-import-evaluator-v35",N15));assertFalse(rankRule("stored-import-evaluator-v38",N15));assertTrue(hostRule(REVISION_V32,H));assertTrue(overlapRule(REVISION_V32,RULE));
    }
}
