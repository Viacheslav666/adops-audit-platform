package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.N08NativeFixture.*;
import static ru.adops.app.StoredImportRepository.*;

/** Mathematical N08 vectors independent of database proof and native workflow coverage. */
class RetainedN08OrganicCandidatesStoredEvaluatorTest {
    private static List<String> target(){return List.of(sha(OWN));}
    private static List<ObjectNode> rows(int external){
        var rows=new ArrayList<ObjectNode>();rows.add(own(1,10,100));
        for(int i=1;i<=external;i++)rows.add(peer(i+1,1+i%10,1000-i,i,1));
        return rows;
    }
    private static void evaluate(ObjectNode raw,Instant at,int age,List<String> important,Oracle expected)throws Exception{
        var d=raw==null?null:data(raw,at,age);var p=plan(d,at,age,important);
        var actual=RetainedN08OrganicCandidatesStoredEvaluator.derive(p,d);
        assertEquals(expected.reason(),actual.reason());assertEquals(expected.matched(),actual.matched());
        var projected=J.valueToTree(actual.rows());
        assertEquals(expected.ordinals(),java.util.stream.StreamSupport.stream(projected.spliterator(),false).map(x->x.path("itemOrdinal").asInt()).toList());
        var result=RetainedN08OrganicCandidatesStoredEvaluator.outcome(p,d);
        assertEquals("COMPLETED",result.status());assertFalse(result.complete());assertEquals(List.of(expected.reason()),result.reasonCodes());
        assertEquals(missing(expected.reason()),result.missingSources());
        assertEquals(expected.matched()>0?"PARTIAL":"NO_DATA",result.verdict());assertEquals(expected.matched(),result.matchedEvidenceCount());
        assertEquals(expected.matched()-expected.ordinals().size(),result.omittedEvidenceCount());
        assertEquals(expected.ordinals(),result.evidence().stream().map(EvidenceRef::ordinal).toList());
        assertTrue(result.evidence().stream().allMatch(x->SOURCE.equals(x.source())&&KIND.equals(x.kind())&&IMPORT.equals(x.importId())));
        var names=Set.of("itemOrdinal","role","rankGroup","rankAbsolute","page","position","observedAt","locationCode","languageCode","device","os");
        int i=0;
        for(var row:projected){
            var original=raw.path("items").findValues("itemOrdinal");
            int ordinal=row.path("itemOrdinal").asInt();assertTrue(original.stream().anyMatch(x->x.asInt()==ordinal));
            var source=java.util.stream.StreamSupport.stream(raw.path("items").spliterator(),false).filter(x->x.path("itemOrdinal").asInt()==ordinal).findFirst().orElseThrow();
            var fields=new HashSet<String>();row.fieldNames().forEachRemaining(fields::add);assertEquals(names,fields);
            assertEquals(i++==0?OWN_ROLE:PEER_ROLE,row.path("role").asText());
            for(String key:List.of("itemOrdinal","rankGroup","rankAbsolute","page","position"))assertEquals(source.path(key),row.path(key));
            for(String key:List.of("observedAt","locationCode","languageCode","device","os"))assertEquals(raw.path(key),row.path(key));
            assertFalse(row.toString().contains(source.path("url").path("urlSha256").asText()));assertFalse(row.toString().contains(source.path("url").path("hostSha256").asText()));
        }
    }
    @Test void exactLogicalCapsAndBoundOriginalOrder()throws Exception{
        for(int external:List.of(0,2,3,4,5,7,99)){
            var raw=normalized(rows(external),false);var expected=oracle(raw,target(),false);
            if(external<3)assertEquals(INSUFFICIENT,expected.reason());else{assertEquals(1+external,expected.matched());assertEquals(1+Math.min(5,external),expected.ordinals().size());}
            evaluate(raw,NOW,30,target(),expected);
        }
    }
    @Test void tenFiniteReasonsInPrecedenceAndExactFreshness()throws Exception{
        var valid=normalized(rows(5),false);var empty=normalized(List.of(),false);var corrected=normalized(rows(5),true);
        evaluate(null,NOW,30,List.of(),new Oracle(ABSENT,0,List.of()));
        evaluate(corrected,OBS.plusSeconds(30*86400L).plusNanos(1000),90,List.of(),new Oracle(STALE,0,List.of()));
        evaluate(corrected,NOW,30,List.of(),new Oracle(CORRECTED,0,List.of()));
        evaluate(empty,NOW,30,List.of(),new Oracle(EMPTY,0,List.of()));
        var conflict=valid.deepCopy();((ObjectNode)conflict.path("items").get(2).path("url")).set("urlSha256",conflict.path("items").get(1).path("url").path("urlSha256"));
        evaluate(conflict,NOW,30,List.of(),new Oracle(AMBIGUOUS,0,List.of()));
        evaluate(valid,NOW,30,List.of(),new Oracle(UNDECLARED,0,List.of()));
        evaluate(valid,NOW,30,List.of(sha("different-owner-target")),new Oracle(NO_OWN,0,List.of()));
        var twoOwners=rows(3);twoOwners.add(row(15,1,1,OTHER,"example.com"));
        evaluate(normalized(twoOwners,false),NOW,30,List.of(sha(OWN),sha(OTHER)),new Oracle(MULTIPLE,0,List.of()));
        evaluate(normalized(rows(2),false),NOW,30,target(),new Oracle(INSUFFICIENT,0,List.of()));
        evaluate(valid,OBS.plusSeconds(30*86400L),90,target(),oracle(valid,target(),false));
        evaluate(valid,OBS.plusSeconds(86400L),1,target(),oracle(valid,target(),false));
        evaluate(valid,OBS.plusSeconds(86400L).plusNanos(1000),1,target(),new Oracle(STALE,0,List.of()));
        for(String correction:List.of("DID_YOU_MEAN","SHOWING_RESULTS_FOR","NO_RESULTS_FOUND_FOR","INCLUDING_RESULTS_FOR")){
            var copy=corrected.deepCopy();copy.put("correctionType",correction);
            evaluate(copy,NOW,30,target(),new Oracle(CORRECTED,0,List.of()));
        }
    }
    @Test void tieBreakHostAndLiteralDedupNeverUseRankAbsoluteLimitOrOwnHostAlone()throws Exception{
        var a=normalized(List.of(own(1,10,100),peer(3,3,50,1,1),own(4,3,30),peer(6,2,12,2,1),peer(7,2,11,1,1),
            peer(8,1,9,1,2),peer(9,2,12,3,1),peer(10,10,10,4,1),peer(11,10,10,5,1),peer(12,10,11,6,1),
            row(14,1,1,OTHER,"example.com"),peer(15,11,1,7,1),row(16,1,1,null,null)),false);
        var expected=new Oracle(POS,7,List.of(4,8,6,9,10,11));
        assertEquals(expected,oracle(a,target(),false));evaluate(a,NOW,30,target(),expected);
        String wrongHost=a.path("items").get(1).path("url").path("urlSha256").asText();
        evaluate(a,NOW,30,List.of(wrongHost),new Oracle(NO_OWN,0,List.of()));
        evaluate(a,NOW,30,List.of(wrongHost,sha(OWN)),expected);
    }
    @Test void randomBoundedOwnerMaskVectorsAndMaskedProjection()throws Exception{
        Random gen=new Random(840123);
        for(int n=0;n<200;n++){
            var rows=randomRows(gen,gen.nextInt(90));var raw=normalized(rows,n%11==0);
            List<String> commitments=switch(n%4){case 0->List.of();case 1->List.of(sha(OWN));case 2->List.of(sha(OWN),sha(OTHER));default->List.of(sha(OTHER));};
            evaluate(raw,NOW,30,commitments,oracle(raw,commitments,false));
        }
    }
    @Test void malformedOriginalMaskAndWrongScopedDataNeverBecomeInsufficiency()throws Exception{
        var raw=normalized(rows(4),false);
        for(int mode=0;mode<5;mode++){
            var bad=raw.deepCopy();var r=(ObjectNode)bad.path("items").get(0);
            switch(mode){case 0->r.put("itemOrdinal",0);case 1->r.put("rankGroup",0);case 2->r.put("extra",1);case 3->bad.put("os","ANDROID");default->((ObjectNode)r.path("url")).put("urlSha256","invalid");}
            assertThrows(IllegalArgumentException.class,()->data(bad,NOW,30));
        }
        var original=data(raw,NOW,30);var p=plan(original,NOW,30,target());
        var foreign=new SourceData(original.source(),null,UUID.randomUUID(),null,null,null,null,null,original.serpAdvanced());
        assertThrows(IllegalArgumentException.class,()->RetainedN08OrganicCandidatesStoredEvaluator.derive(p,foreign));
        var projection=RetainedN08OrganicCandidatesStoredEvaluator.derive(p,original);
        var good=projection.rows().getFirst();RetainedN08OrganicCandidatesStoredEvaluator.validateRow(good);
        var valid=RetainedN08OrganicCandidatesStoredEvaluator.outcome(p,original);RetainedN08OrganicCandidatesStoredEvaluator.validateResult(p,valid,original.source());
        for(var bad:List.of(
            new RetainedN08OrganicCandidatesStoredEvaluator.SerpN08OrganicRow(0,good.role(),good.rankGroup(),good.rankAbsolute(),good.page(),good.position(),good.observedAt(),good.locationCode(),good.languageCode(),good.device(),good.os()),
            new RetainedN08OrganicCandidatesStoredEvaluator.SerpN08OrganicRow(good.itemOrdinal(),"COMPETITOR",good.rankGroup(),good.rankAbsolute(),good.page(),good.position(),good.observedAt(),good.locationCode(),good.languageCode(),good.device(),good.os()),
            new RetainedN08OrganicCandidatesStoredEvaluator.SerpN08OrganicRow(good.itemOrdinal(),good.role(),11,good.rankAbsolute(),good.page(),good.position(),good.observedAt(),good.locationCode(),good.languageCode(),good.device(),good.os()),
            new RetainedN08OrganicCandidatesStoredEvaluator.SerpN08OrganicRow(good.itemOrdinal(),good.role(),good.rankGroup(),good.rankAbsolute(),good.page(),good.position(),"2026-02-31T00:00:00Z",good.locationCode(),good.languageCode(),good.device(),good.os()),
            new RetainedN08OrganicCandidatesStoredEvaluator.SerpN08OrganicRow(good.itemOrdinal(),good.role(),good.rankGroup(),good.rankAbsolute(),good.page(),good.position(),good.observedAt(),good.locationCode(),good.languageCode(),"DESKTOP","ANDROID")))
            assertThrows(IllegalArgumentException.class,()->RetainedN08OrganicCandidatesStoredEvaluator.validateRow(bad));
        assertThrows(IllegalArgumentException.class,()->RetainedN08OrganicCandidatesStoredEvaluator.validateResult(p,
            new Outcome(RULE,"COMPLETED","PARTIAL",false,valid.reasonCodes(),valid.missingSources(),valid.evidence(),valid.matchedEvidenceCount()+1,valid.omittedEvidenceCount()),original.source()));

    }
    @Test void pureV41AndRetainedPriorSourceOnlyViews(){
        var f=new SourceSelection(SOURCE,new UUID(0,1));var p=new SourceSelection("GSC_PAGE_CSV",new UUID(0,2));
        var o=new SourceSelection("OPENSEO",new UUID(0,3));var q=new SourceSelection("GSC_QUERY_CSV",new UUID(0,4));
        var j=new SourceSelection("GSC_QUERY_PAGE_DAY_CSV",new UUID(0,5));var h=new SourceSelection("HAR_HTTP_COMPARISON_OWNER",new UUID(0,6));
        assertTrue(StoredImportEvaluator.n08SelectionsAllowed(List.of(RULE),List.of(f)));
        for(var bad:List.of(List.<SourceSelection>of(),List.of(p),List.of(f,q),List.of(f,f),List.of(f,new SourceSelection("GSC_PAGE_CSV",f.importId()))))
            assertFalse(StoredImportEvaluator.n08SelectionsAllowed(List.of(RULE),bad));
        assertEquals(List.of(p,o),StoredImportEvaluator.n08ResidualSelections(List.of(RULE,"N-12"),List.of(p,f,o)));
        assertEquals(List.of(h),StoredImportEvaluator.n08ResidualSelections(List.of(RULE,"M-24"),List.of(f,h)));
        assertEquals(List.of(j,f),StoredImportEvaluator.n08ResidualSelections(List.of(RULE,"N-09"),List.of(j,f)));
        assertEquals(List.of(f),StoredImportEvaluator.n08ResidualSelections(List.of(RULE,"N-04"),List.of(f)));
        assertEquals(List.of(q),StoredImportEvaluator.n08ResidualSelections(List.of(RULE,"N-01"),List.of(f,q)));
        assertFalse(StoredImportRepository.SUPPORTED_V40.contains(RULE));assertTrue(StoredImportRepository.SUPPORTED_V41.contains(RULE));
    }
}
