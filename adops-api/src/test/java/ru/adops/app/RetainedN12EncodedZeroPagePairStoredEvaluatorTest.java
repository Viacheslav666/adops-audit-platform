package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.gsc.GscPageCsvParser;
import ru.adops.app.connector.openseo.OpenSeoConnector;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportRepository.*;
import static ru.adops.app.StoredImportEvaluator.*;
import static ru.adops.app.connector.gsc.GscPageCsvParser.*;
import static ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType;
import static ru.adops.app.connector.gsc.SearchConsoleConnector.Scope;
import static ru.adops.app.RetainedN12EncodedZeroPagePairStoredEvaluator.*;

/** Independent mathematical vectors; native guarded source/SQL proof is tested separately in PG and workflow tests. */
class RetainedN12EncodedZeroPagePairStoredEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),PROJECT=UUID.randomUUID(),CONFIG=UUID.randomUUID(),CONNECTOR=UUID.randomUUID();
    private static final Instant NOW=Instant.parse("2026-12-30T12:00:00Z");
    private static final ZoneId PT=ZoneId.of("America/Los_Angeles");
    private static final LocalDate TODAY=NOW.atZone(PT).toLocalDate();
    private static final String HASH="a".repeat(64),HEAD="URL,Clicks,Impressions,CTR,Position\n";
    private static final ObjectMapper J=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private static SourceData page(String raw,SearchType type,Scope scope,boolean done,LocalDate end,Instant planAt,int maxAge){
        return page(raw,type,scope,done,end,planAt,maxAge,90,null,null,null);
    }
    private static SourceData page(String raw,SearchType type,Scope scope,boolean done,LocalDate end,Instant planAt,int maxAge,int days,String country,ru.adops.app.connector.gsc.SearchConsoleConnector.Device device,String pageEquals){
        var m=new GscPageCsvParser.Metadata("sc-domain:example.com",end.minusDays(days-1),end,type,scope,done,country,device,pageEquals,true,
            CsvLocale.EN,Delimiter.COMMA,Decimal.DOT,CtrFormat.PERCENT_SUFFIX,new Mapping(0,1,2,3,scope==Scope.GENERATIVE_AI?null:4));
        var receipt=new GscPageCsvParser(new GscPageCsvParser.Binding(WS,PROJECT,CONFIG,"example.com"),Clock.fixed(planAt.minusSeconds(120),ZoneOffset.UTC)).parse(UUID.randomUUID(),m,raw.getBytes(StandardCharsets.UTF_8));
        var d=receipt.declared();Instant imported=planAt.minusSeconds(60),obs=d.endDate().plusDays(1).atStartOfDay(PT).toInstant();boolean unknown=obs.isAfter(imported);
        var snap=new SourceSnapshot(PAGE_SOURCE,UUID.randomUUID(),CONFIG,"owner-upload-v1",receipt.revision(),HASH,receipt.normalizedSha256(),imported,unknown?null:obs,
            unknown?"UNKNOWN":"OWNER_DECLARED_REPORT_END",unknown?"UNKNOWN":obs.isBefore(planAt.minusSeconds(maxAge*86400L))?"STALE":"FRESH",receipt.sourceTrust().name(),
            d.sitePropertySha256(),"example.com",d.searchType().name(),d.scope().name(),d.startDate(),d.endDate(),d.ownerDeclaredFinal());
        return new SourceData(snap,J.valueToTree(receipt),WS);
    }
    private static SourceData page(String raw){return page(raw,SearchType.WEB,Scope.OVERALL,true,TODAY.minusDays(2),NOW,30);}
    private static String hash(String value){return FixtureRegistry.sha(value.getBytes(StandardCharsets.UTF_8));}
    private static String url(int i){return "https://example.com/n12-pure-"+i;}
    private static OpenSeoConnector.Page row(String id,String url,boolean same,Integer status,OpenSeoConnector.FetchClass fetch,boolean indexable){
        return new OpenSeoConnector.Page(hash(id),hash(url),same,status,fetch,indexable,1,true,100,1,1,0,1,2,false,true,true);
    }
    private static OpenSeoConnector.Page ok(int i){return row("row"+i,url(i),true,200,OpenSeoConnector.FetchClass.OK,true);}
    private static SourceData open(List<OpenSeoConnector.Page> rows,Instant observed,Instant planAt,int maxAge,boolean partial){
        UUID id=UUID.randomUUID();var meta=new OpenSeoConnector.Metadata("audit1",hash("https://example.com/"),OpenSeoConnector.AuditStatus.COMPLETED,"manual",null,observed.minusSeconds(600),observed,rows.size(),rows.size(),false,false);
        int batches=Math.max(1,(rows.size()+99)/100);long total=partial?rows.size()+1:rows.size();
        var sources=new ArrayList<OpenSeoConnector.SourceEvidence>();
        for(int i=1;i<=batches+3;i++){
            var phase=i==1?OpenSeoConnector.Phase.LIST:i<=batches+1?OpenSeoConnector.Phase.PAGES:i==batches+2?OpenSeoConnector.Phase.ISSUES:OpenSeoConnector.Phase.RECHECK;
            var tool=switch(phase){case LIST,RECHECK->OpenSeoConnector.Tool.LIST_SITE_AUDITS;case PAGES->OpenSeoConnector.Tool.GET_AUDIT_PAGES;case ISSUES->OpenSeoConnector.Tool.GET_AUDIT_ISSUES;};
            Integer p=null;if(phase==OpenSeoConnector.Phase.PAGES)p=i-1;else if(phase==OpenSeoConnector.Phase.ISSUES)p=1;
            byte[] wire=OpenSeoConnector.canonicalRequest(tool,"project1",p==null?null:"audit1",i,p,p==null?null:100);
            sources.add(new OpenSeoConnector.SourceEvidence(phase,tool,i,FixtureRegistry.sha(wire),hash("fixture-response-"+i),100,planAt.minusSeconds(100-i)));
        }
        var receipt=new OpenSeoConnector.Receipt(WS,PROJECT,CONNECTOR,id,OpenSeoConnector.VERSION,OpenSeoConnector.REVISION,"project1","audit1",meta,
            OpenSeoConnector.AuditCoverage.COMPLETED_SITE_COVERAGE_UNKNOWN,Set.of(),
            new OpenSeoConnector.ListCoverage(partial?OpenSeoConnector.CoverageState.PARTIAL_LIMIT:OpenSeoConnector.CoverageState.COMPLETE_RETAINED,total,rows.size()),rows,
            new OpenSeoConnector.ListCoverage(OpenSeoConnector.CoverageState.COMPLETE_RETAINED,0L,0),List.of(),List.of(),sources);
        var snap=new SourceSnapshot(OPEN_SOURCE,id,CONFIG,OpenSeoConnector.VERSION,OpenSeoConnector.REVISION,HASH,hash("normalized-fixture"),planAt.minusSeconds(60),observed,
            "AUDIT_COMPLETED",observed.isBefore(planAt.minusSeconds(maxAge*86400L))?"STALE":"FRESH");
        return new SourceData(snap,J.valueToTree(receipt),WS);
    }
    private static SourceData open(List<OpenSeoConnector.Page> rows){return open(rows,NOW.minusSeconds(3600),NOW,30,false);}
    private static Plan plan(List<SourceData> data,Instant at,int age){
        var sources=new ArrayList<>(data.stream().map(SourceData::source).toList());
        // Absence only in a lawful mixed plan. Other legacy source is not passed to N12 derive().
        if(sources.isEmpty())sources.add(new SourceSnapshot("CRAWLSEO",UUID.randomUUID(),CONFIG,"v0.4.0","crawlseo-issues-v1",HASH,HASH,NOW.minusSeconds(60),NOW.minusSeconds(3600),"CRAWL_FINISHED","FRESH"));
        var rules=data.size()==2?List.of(RULE):List.of("A-16",RULE);
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,"2026-12-23-v1",HASH,at,at.plusSeconds(900),rules,sources,age,List.of(),rules,List.of(),REVISION_V40);
    }
    private static Outcome eval(SourceData page,SourceData open,Instant at,int age){
        var data=new ArrayList<SourceData>();if(page!=null)data.add(page);if(open!=null)data.add(open);
        return outcome(plan(data,at,age),page,open);
    }
    private static Outcome eval(SourceData page,SourceData open){return eval(page,open,NOW,30);}
    private static void noData(Outcome result,String reason){
        assertEquals("NO_DATA",result.verdict());assertEquals("COMPLETED",result.status());assertFalse(result.complete());assertEquals(List.of(reason),result.reasonCodes());
        assertTrue(result.evidence().isEmpty());assertEquals(0,result.matchedEvidenceCount());assertEquals(0,result.omittedEvidenceCount());
    }
    @Test void exactPhysicalCapAndReverseOriginalOrdinalsWithRetainedPartialList(){
        for(int matches:List.of(0,1,49,50,51,500)){
            var csv=new StringBuilder(HEAD);var rows=new ArrayList<OpenSeoConnector.Page>();
            for(int i=1;i<=Math.max(1,matches);i++)csv.append(url(i)).append(",0,1,0%,").append(i%2==0?4:20).append('\n');
            for(int i=matches;i>=1;i--)rows.add(ok(i));
            var p=page(csv.toString());var o=open(rows,NOW.minusSeconds(3600),NOW,30,matches==500);
            var result=eval(p,o);
            if(matches==0){noData(result,EMPTY);continue;}
            assertEquals("PARTIAL",result.verdict());assertFalse(result.complete());assertEquals(List.of(POSITIVE),result.reasonCodes());
            assertEquals(2*matches,result.matchedEvidenceCount());assertEquals(2*Math.max(0,matches-50),result.omittedEvidenceCount());
            assertEquals(2*Math.min(matches,50),result.evidence().size());
            for(int i=0;i<Math.min(matches,50);i++){
                var g=result.evidence().get(i*2);var a=result.evidence().get(i*2+1);
                assertEquals(GSC_KIND,g.kind());assertEquals(OPEN_KIND,a.kind());assertEquals(i+1,g.ordinal());assertEquals(matches-i,a.ordinal());
                assertEquals(p.source().importId(),g.importId());assertEquals(o.source().importId(),a.importId());
            }
        }
    }
    @Test void duplicateBeforeEligibilityAndExactMarkerMembership(){
        var csv=HEAD+url(1)+",0,1,0%,4\n"+url(2)+",0,1,0%,4\n"+url(3)+",~,0,~,~\n"+url(4)+",0,0,0%,0\n"
            +url(5)+",0,~,~,21\n"+url(6)+",1,1,100%,4\n"+url(7)+",-,1,-,4\n"
            +url(8)+",0,1,0%,4\n"+url(9)+",0,1,0%,4\n"+url(10)+",0,1,0%,4\n"+url(11)+",0,1,0%,4\n";
        var rows=new ArrayList<OpenSeoConnector.Page>();for(int i=1;i<=7;i++)rows.add(ok(i));
        rows.add(row("other-id",url(2),true,404,OpenSeoConnector.FetchClass.ERROR,true));
        rows.add(row("row8",url(8),false,200,OpenSeoConnector.FetchClass.OK,true));
        rows.add(row("row9",url(9),true,200,OpenSeoConnector.FetchClass.BLOCKED,true));
        rows.add(row("row10",url(10),true,200,OpenSeoConnector.FetchClass.OK,false));
        rows.add(row("row11",url(11)+"/",true,200,OpenSeoConnector.FetchClass.OK,true));
        var p=page(csv);var o=open(rows);var result=eval(p,o);
        assertEquals(6,result.matchedEvidenceCount());assertEquals(List.of(1,1,4,4,5,5),result.evidence().stream().map(EvidenceRef::ordinal).toList());
        var pairs=derive(plan(List.of(p,o),NOW,30),p,o).rows();
        assertEquals(3,pairs.size());
        for(var pair:pairs){assertNull(pair.gscN12PageRow().clicks());assertTrue(pair.gscN12PageRow().clicksZeroEncoded());assertTrue(pair.gscN12PageRow().ownerDeclaredFilterFree());}
        assertEquals(1L,pairs.get(0).gscN12PageRow().impressions());assertFalse(pairs.get(0).gscN12PageRow().impressionsZeroEncoded());
        assertNull(pairs.get(1).gscN12PageRow().impressions());assertTrue(pairs.get(1).gscN12PageRow().impressionsZeroEncoded());
        assertNull(pairs.get(2).gscN12PageRow().impressions());assertFalse(pairs.get(2).gscN12PageRow().impressionsZeroEncoded());
        var corrupted=(ObjectNode)o.receipt().deepCopy();((ObjectNode)corrupted.path("pages").get(1)).set("idSha256",corrupted.path("pages").get(0).path("idSha256"));
        assertThrows(IllegalArgumentException.class,()->eval(p,new SourceData(o.source(),corrupted,WS)));
    }
    @Test void missingScopeFinalityAndIndependentExactFreshness(){
        var p=page(HEAD+url(1)+",0,1,0%,4\n");var o=open(List.of(ok(1)));
        noData(eval(null,o),ABSENT);noData(eval(p,null),ABSENT);noData(eval(null,null),ABSENT);
        var ai=page("URL,Clicks,Impressions,CTR\n"+url(1)+",0,1,0%\n",SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),NOW,30);
        noData(eval(ai,o),INCOMPATIBLE);
        var unfinished=page(HEAD+url(1)+",0,1,0%,4\n",SearchType.WEB,Scope.OVERALL,false,TODAY.minusDays(2),NOW,30);
        noData(eval(unfinished,o),INCOMPLETE);
        var current=page(HEAD+url(1)+",0,1,0%,4\n",SearchType.WEB,Scope.OVERALL,true,TODAY,NOW,30);
        noData(eval(current,o),INCOMPLETE);
        var staleOpen=open(List.of(ok(1)),NOW.minusSeconds(30*86400L+1),NOW,30,false);noData(eval(p,staleOpen),STALE);
        var atCutoff=open(List.of(ok(1)),NOW.minusSeconds(30*86400L),NOW,30,false);
        assertEquals(2,eval(p,atCutoff).matchedEvidenceCount());
        var invalid=new SourceData(o.source(),o.receipt(),UUID.randomUUID());
        assertThrows(IllegalArgumentException.class,()->eval(p,invalid));
    }
    @Test void pureAndMixedRetainFirstSelectorsWithPriorV39(){
        var p=new SourceSelection(PAGE_SOURCE,new UUID(0,1));var o=new SourceSelection(OPEN_SOURCE,new UUID(0,2));var q=new SourceSelection("GSC_QUERY_CSV",new UUID(0,3));
        var h=new SourceSelection("HAR_HTTP_COMPARISON_OWNER",new UUID(0,4));var j=new SourceSelection("GSC_QUERY_PAGE_DAY_CSV",new UUID(0,5));var s=new SourceSelection("SERP_ADVANCED_OWNER",new UUID(0,6));
        assertTrue(n12SelectionsAllowed(List.of(RULE),List.of(p,o)));
        for(var bad:List.of(List.of(p),List.of(o),List.of(p,o,q),List.of(p,new SourceSelection(OPEN_SOURCE,p.importId())),List.of(p,p,o)))assertFalse(n12SelectionsAllowed(List.of(RULE),bad));
        assertTrue(n12SelectionsAllowed(List.of(RULE,"N-01"),List.of(p,o,q)));
        assertEquals(List.of(q),n12ResidualSelections(List.of(RULE,"N-01"),List.of(p,o,q)));
        assertEquals(List.of(p,o),n12ResidualSelections(List.of("F-09",RULE),List.of(p,o)));
        assertEquals(List.of(h),n12ResidualSelections(List.of("M-24",RULE),List.of(p,h,o)));
        assertEquals(List.of(j,s,h),n12ResidualSelections(List.of("M-24","N-09",RULE),List.of(o,j,p,s,h)));
        assertFalse(StoredImportRepository.SUPPORTED_V39.contains(RULE));assertTrue(StoredImportRepository.SUPPORTED_V40.contains(RULE));
        var oldPage=page(HEAD+url(1)+",0,1,0%,4\n");var oldOpen=open(List.of(ok(1)));
        var historical=new Plan(UUID.randomUUID(),PROJECT,CONFIG,"2026-12-23-v1",HASH,NOW,NOW.plusSeconds(900),List.of(RULE),List.of(oldPage.source(),oldOpen.source()),30,List.of(),List.of(),List.of(RULE),REVISION_V39);
        assertFalse(historical.supportedRuleIds().contains(RULE));
    }
    private static void token(java.security.MessageDigest digest,JsonNode node){
        if(node==null||node.isNull()){digest.update(java.nio.ByteBuffer.allocate(4).putInt(-1).array());return;}
        byte[] raw=(node.isFloatingPointNumber()?node.decimalValue().toPlainString():node.asText()).getBytes(StandardCharsets.UTF_8);
        digest.update(java.nio.ByteBuffer.allocate(4).putInt(raw.length).array());digest.update(raw);
    }
    private static String independentlyNormalized(JsonNode q){
        try{
            var d=java.security.MessageDigest.getInstance("SHA-256");var m=q.path("declared");var map=m.path("mapping");
            for(String key:List.of("revision","sourceTrust","workspaceId","projectId","configVersionId"))token(d,q.path(key));
            token(d,J.getNodeFactory().textNode("example.com"));token(d,q.path("rawFileSha256"));
            for(String key:List.of("propertyKind","sitePropertySha256","startDate","endDate","timezone","searchType","scope","ownerDeclaredFinal","countryEquals","deviceEquals","pageEqualsSha256","confirmOnlyDeclaredFilters","locale","delimiter","decimal","ctrFormat"))token(d,m.path(key));
            for(String key:List.of("page","clicks","impressions","ctr","position"))token(d,map.path(key));
            token(d,q.path("returnedRows"));
            for(var row:q.path("rows")){for(String key:List.of("ordinal","urlSha256","clicks","impressions","ctr","position"))token(d,row.path(key));token(d,J.getNodeFactory().numberNode(row.path("zeroEncoded").size()));for(var marker:row.path("zeroEncoded"))token(d,marker);}
            return java.util.HexFormat.of().formatHex(d.digest());
        }catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    @Test void originalMarkerOrderDigestBoundNotCanonicalAdmission(){
        var p=page(HEAD+url(1)+",000,0,0%,0\n");var o=open(List.of(ok(1)));var r=(ObjectNode)p.receipt().deepCopy();
        assertEquals(r.path("normalizedSha256").asText(),independentlyNormalized(r));
        ((ObjectNode)r.path("rows").get(0)).putArray("zeroEncoded").add("POSITION").add("CTR").add("IMPRESSIONS").add("CLICKS");
        assertThrows(IllegalArgumentException.class,()->eval(new SourceData(p.source(),r,WS),o));
        String digest=independentlyNormalized(r);r.put("normalizedSha256",digest);var s=p.source();
        var changed=new SourceSnapshot(s.source(),s.importId(),s.configVersionId(),s.sourceVersion(),s.normalizerRevision(),s.bindingRevision(),digest,s.importedAt(),s.observationAt(),s.ageBasis(),s.freshness(),s.sourceTrust(),s.propertySha256(),s.expectedDomain(),s.searchType(),s.scope(),s.startDate(),s.endDate(),s.ownerDeclaredFinal());
        var valid=new SourceData(changed,r,WS);assertEquals(2,eval(valid,o).matchedEvidenceCount());
        var pair=derive(plan(List.of(valid,o),NOW,30),valid,o).rows().getFirst();assertTrue(pair.gscN12PageRow().clicksZeroEncoded());assertTrue(pair.gscN12PageRow().impressionsZeroEncoded());assertNull(pair.gscN12PageRow().impressions());
    }
    @Test void exactly90DaysAndIndependentOwnerDeclaredFiltersWithPacificDstBoundaries(){
        String raw=HEAD+url(1)+",0,1,0%,4\n";var o=open(List.of(ok(1)));
        for(int days:List.of(1,89))noData(eval(page(raw,SearchType.WEB,Scope.OVERALL,true,TODAY.minusDays(2),NOW,30,days,null,null,null),o),INCOMPLETE);
        for(int i=0;i<3;i++)noData(eval(page(raw,SearchType.WEB,Scope.OVERALL,true,TODAY.minusDays(2),NOW,30,90,i==0?"USA":null,i==1?ru.adops.app.connector.gsc.SearchConsoleConnector.Device.DESKTOP:null,i==2?url(1):null),o),FILTERS);
        for(var example:List.of(List.of("2026-03-08","2026-03-09T07:00:00Z"),List.of("2026-11-01","2026-11-02T08:00:00Z"))){
            var end=LocalDate.parse(example.get(0));var cutoff=Instant.parse(example.get(1));var at=cutoff.plusSeconds(86400);
            var p=page(raw,SearchType.WEB,Scope.OVERALL,true,end,at,1);var same=open(List.of(ok(1)),at.minusSeconds(3600),at,1,false);
            var view=derive(plan(List.of(p,same),at,1),p,same).rows().getFirst();assertEquals(cutoff,view.gscN12PageRow().reportEndAt());
            var later=at.plusNanos(1000);var stale=page(raw,SearchType.WEB,Scope.OVERALL,true,end,later,1);var oLater=open(List.of(ok(1)),later.minusSeconds(3600),later,1,false);
            noData(eval(stale,oLater,later,1),STALE);
        }
    }
}
