package ru.adops.app.connector.serp;

import org.junit.jupiter.api.Test;
import ru.adops.app.SerpCorpusNativeFixture;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.connector.serp.SerpCorpusReceipt.*;

class SerpCorpusReceiptTest {
    private static final UUID W=UUID.fromString("00000000-0000-0000-0000-000000000001"),
        P=UUID.fromString("00000000-0000-0000-0000-000000000002"),
        C=UUID.fromString("00000000-0000-0000-0000-000000000003"),
        R=UUID.fromString("00000000-0000-0000-0000-000000000004"),
        A=UUID.fromString("7fffffff-0000-0000-0000-000000000001"),
        B=UUID.fromString("80000000-0000-0000-0000-000000000001");
    private static final Instant PARSED=Instant.parse("2026-01-02T00:00:00Z"),
        ASOF=Instant.parse("2026-01-02T00:01:00Z");
    private static final String ORIGIN="https://example.com", HASH=SerpAdvancedReportParser.shaUtf8(ORIGIN);
    private Original nativeSource(UUID id,String variant,String query)throws Exception{
        var original=SerpAdvancedReportParser.parse(new SerpAdvancedReportParser.Binding(W,P,C,CATALOG,ORIGIN),
            UUID.randomUUID(),PARSED,SerpCorpusNativeFixture.make(variant,query,0));
        return new Original(id,PARSED.plusNanos(123456000),original);
    }
    private Selection selected(Original i){return new Selection(i.importId(),i.receipt().normalizedSha256());}
    private SerpCorpusReceipt corpus(Original a,Original b){
        return derive(W,P,C,CATALOG,HASH,R,List.of(selected(b),selected(a)),List.of(a,b),ASOF);
    }
    private Member member(SerpCorpusReceipt r,UUID id){return r.members().stream().filter(m->m.importId().equals(id)).findFirst().orElseThrow();}

    @Test void nativeProjectionPreservesRepeatedUrlsAndOriginalOrderAndUtcDay()throws Exception{
        var a=nativeSource(A,"late","alpha");var b=nativeSource(B,"missing","beta");
        var c=corpus(a,b);assertEquals(2,c.coreCount());assertEquals(1,c.eligibleDepth10Count());
        assertEquals("2026-01-01",c.declaredUtcDay());assertEquals("2026-01-01T00:00:00Z",c.observedAtMin());
        assertEquals("2026-01-01T23:59:59Z",c.observedAtMax());
        Member eligible=member(c,A);assertTrue(eligible.eligibleDepth10());assertNull(eligible.eligibilityReason());
        assertEquals(List.of(1,2,3,5,6,7,8,9,10,11),eligible.rows().stream().map(Row::itemOrdinal).toList());
        assertEquals(10,eligible.rows().size());assertEquals(1,eligible.rows().stream().map(r->r.url().urlSha256()).distinct().count());
        assertEquals(20,eligible.rows().getLast().rankAbsolute());assertEquals(10,eligible.rows().getLast().rankGroup());
        assertEquals("MISSING_RANK_GROUP",member(c,B).eligibilityReason());assertEquals(9,member(c,B).rows().size());
        var reverse=derive(W,P,C,CATALOG,HASH,R,List.of(selected(a),selected(b)),List.of(b,a),ASOF);
        assertEquals(c,reverse);
        var otherPreview=derive(W,P,C,CATALOG,HASH,UUID.randomUUID(),List.of(selected(a),selected(b)),List.of(a,b),ASOF);
        assertEquals(c.coreSha256(),otherPreview.coreSha256());assertEquals(c.sourceSetSha256(),otherPreview.sourceSetSha256());
        assertNotEquals(c.normalizedSha256(),otherPreview.normalizedSha256());
        assertFalse(c.authorizesMetricPass());assertFalse(c.populationCoverageKnown());
    }
    @Test void eligibilityReasonPrecedenceAndAllIneligible()throws Exception{
        var a=nativeSource(A,"missing","alpha");
        for(var expected:Map.of("duplicate-rank","DUPLICATE_RANK_GROUP","nonusable","NON_USABLE_URL",
            "unsafe","NON_USABLE_URL","backward-group","RANK_ORDER_INCONSISTENT","backward-absolute","RANK_ORDER_INCONSISTENT",
            "not-retained","NATIVE_ITEMS_NOT_RETAINED","correction","QUERY_CORRECTION_REPORTED").entrySet()){
            var b=nativeSource(B,expected.getKey(),"beta");
            var c=corpus(a,b);assertEquals(2,c.coreCount());assertEquals(0,c.eligibleDepth10Count());
            assertEquals(expected.getValue(),member(c,B).eligibilityReason());
            if(List.of("nonusable","unsafe").contains(expected.getKey())){
                assertTrue(member(c,B).rows().stream().anyMatch(x->x.url().urlSha256()==null&&x.url().hostSha256()==null));
            }
        }
        var rows=List.of(new Row(9,1,1,1,"LEFT",new SerpAdvancedReportParser.Url("UNAVAILABLE",null,null)),
            new Row(10,1,2,1,"LEFT",new SerpAdvancedReportParser.Url("UNAVAILABLE",null,null)));
        assertEquals("DUPLICATE_RANK_GROUP",reason("ARRAY_RETAINED","NONE_REPORTED",rows));
        assertEquals("QUERY_CORRECTION_REPORTED",reason("ARRAY_RETAINED","CORRECTION_REPORTED",rows));
        assertEquals("NATIVE_ITEMS_NOT_RETAINED",reason("NOT_AVAILABLE","CORRECTION_REPORTED",rows));
    }
    @Test void independentContextAndExpectedOriginalDigest()throws Exception{
        var a=nativeSource(A,"regular","alpha");
        assertEquals(Rejection.DUPLICATE_QUERY,assertThrows(Problem.class,
            ()->corpus(a,nativeSource(B,"duplicate-query","beta"))).reason());
        for(String variant:List.of("adjacent","context"))
            assertEquals(Rejection.CONTEXT_MISMATCH,assertThrows(Problem.class,()->corpus(a,nativeSource(B,variant,"beta"))).reason());
        var b=nativeSource(B,"regular","beta");
        assertEquals(Rejection.SOURCE_DIGEST_MISMATCH,assertThrows(Problem.class,()->derive(W,P,C,CATALOG,HASH,R,
            List.of(new Selection(A,"1".repeat(64)),selected(b)),List.of(a,b),ASOF)).reason());
        assertEquals(Rejection.INTEGRITY,assertThrows(Problem.class,()->derive(W,P,C,CATALOG,HASH,R,
            List.of(selected(a),selected(b)),List.of(a,b),PARSED)).reason());
    }
    @Test void sealedIndependentUtf8TokenGoldenAndUnsignedLexicalUuid(){
        String core="39bf1c6b586da943a88e017030d5a9d5d62b2d4630fea1086b0381d6d71bc842",
            set="33160582b220c0f79290bd9751f18556e5ac60eda2815905855e4d5d739ec2ae",
            normalized="08bb410d44785a2be164783eb18bd1b600ade6e25128bdca1f10740ac89c64ab";
        var first=new Member(A,"b".repeat(64),"a".repeat(64),"2026-01-01T00:00:00Z","2026-01-02T00:00:00.123456Z",
            "NONE_REPORTED","NOT_AVAILABLE",false,"NATIVE_ITEMS_NOT_RETAINED",List.of());
        var second=new Member(B,"c".repeat(64),"f".repeat(64),"2026-01-01T23:59:59Z","2026-01-02T00:00:00.654321Z",
            "CORRECTION_REPORTED","ARRAY_RETAINED",false,"QUERY_CORRECTION_REPORTED",
            List.of(new Row(9,3,7,1,"LEFT",new SerpAdvancedReportParser.Url("UNAVAILABLE",null,null))));
        var receipt=new SerpCorpusReceipt(R,W,P,C,CATALOG,"d".repeat(64),SOURCE,VERSION,NORMALIZER,BINDING,TRUST,false,false,
            "0.1.1","e".repeat(64),1,"en","DESKTOP","WINDOWS","2026-01-01","2026-01-01T00:00:00Z",
            "2026-01-01T23:59:59Z",2,0,core,set,List.of(first,second),normalized);
        assertEquals(normalized,receipt.normalizedDigest());
        assertEquals(List.of(A,B),canonicalSelection(List.of(new Selection(B,"c".repeat(64)),new Selection(A,"b".repeat(64))))
            .stream().map(Selection::importId).toList());
        Instant created=Instant.parse("2026-01-02T00:00:01.123456Z");
        String hash=receipt.previewHash("тестовый actor",created,created.plus(Duration.ofMinutes(15)));
        assertEquals("573aaf8f8f212b16a98606f59f9159309cd11a220ca82d5e4f7ef0feaac05b43",hash);
        assertEquals("aaed5965b25bf477a6fc1da8370395e83e551d3744f460ef2737cd28ee0b1438",
            requestHash(W,P,"тестовый actor","synthetic-key-0123456",R,hash));
        assertThrows(Problem.class,()->time(Instant.parse("1969-12-31T23:59:59Z")));
        assertThrows(Problem.class,()->time(Instant.parse("2026-01-01T00:00:00.123456789Z")));
    }
}
