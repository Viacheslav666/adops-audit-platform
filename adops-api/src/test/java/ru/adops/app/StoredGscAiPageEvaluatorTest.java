package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.gsc.GscPageCsvParser;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportRepository.*;
import static ru.adops.app.StoredImportEvaluator.*;
import static ru.adops.app.connector.gsc.GscPageCsvParser.*;
import static ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType;
import static ru.adops.app.connector.gsc.SearchConsoleConnector.Scope;

/** Actual owner-uploaded synthetic derivatives through the original parser, no provider acquisition. */
class StoredGscAiPageEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),PROJECT=UUID.randomUUID(),CONFIG=UUID.randomUUID();
    private static final ZoneId PACIFIC=ZoneId.of("America/Los_Angeles");
    private static final Instant NOW=Instant.parse("2026-12-28T19:00:00Z");
    private static final LocalDate TODAY=NOW.atZone(PACIFIC).toLocalDate();
    private static final String HASH="a".repeat(64),HEAD="Page,Clicks,Impressions,CTR\n",OVERALL="Page,Clicks,Impressions,CTR,Position\n";
    private static final String RULE=GscAiPageStoredEvaluator.RULE,SOURCE=GscAiPageStoredEvaluator.SOURCE,KIND=GscAiPageStoredEvaluator.KIND;
    private static final ObjectMapper J=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private static Metadata meta(SearchType type,Scope scope,Boolean done,LocalDate start,LocalDate end){
        return new Metadata("https://example.com/",start,end,type,scope,done,null,null,null,true,CsvLocale.EN,Delimiter.COMMA,Decimal.DOT,CtrFormat.PERCENT_SUFFIX,new Mapping(0,1,2,3,scope==Scope.GENERATIVE_AI?null:4));
    }
    private static GscPageCsvParser.Receipt parse(Metadata m,String csv,Instant parsed){
        return new GscPageCsvParser(new Binding(WS,PROJECT,CONFIG,"example.com"),Clock.fixed(parsed,ZoneOffset.UTC)).parse(UUID.randomUUID(),m,csv.getBytes(StandardCharsets.UTF_8));
    }
    private static SourceData source(GscPageCsvParser.Receipt receipt,Instant imported,Instant at,int age){
        var m=receipt.declared();var obs=m.endDate().plusDays(1).atStartOfDay(PACIFIC).toInstant();boolean unknown=obs.isAfter(imported);
        var snap=new SourceSnapshot(SOURCE,UUID.randomUUID(),CONFIG,"owner-upload-v1",receipt.revision(),HASH,receipt.normalizedSha256(),imported,unknown?null:obs,
            unknown?"UNKNOWN":"OWNER_DECLARED_REPORT_END",unknown?"UNKNOWN":obs.isBefore(at.minusSeconds(age*86400L))?"STALE":"FRESH",receipt.sourceTrust().name(),
            m.sitePropertySha256(),"example.com",m.searchType().name(),m.scope().name(),m.startDate(),m.endDate(),m.ownerDeclaredFinal());
        return new SourceData(snap,J.valueToTree(receipt),WS);
    }
    private static SourceData page(SearchType type,Scope scope,boolean done,LocalDate end,String csv){
        return source(parse(meta(type,scope,done,end.minusDays(2),end),csv,NOW.minusSeconds(120)),NOW.minusSeconds(60),NOW,30);
    }
    private static Plan plan(List<String> rules,List<SourceData> data,Instant at,int age,String revision){
        var sources=data.stream().map(SourceData::source).toList();var supported=revision.equals(REVISION_V34)?aiPagePlanSupported(rules,sources):SUPPORTED_V2;
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,"2026-12-23-v1",HASH,at,at.plusSeconds(900),rules,sources,age,List.of(),
            rules.stream().filter(supported::contains).toList(),rules.stream().filter(x->!supported.contains(x)).toList(),revision);
    }
    private static Outcome evaluate(SourceData data,Instant at,int age){
        return new StoredImportEvaluator().evaluate(plan(List.of(RULE),List.of(data),at,age,REVISION_V34),List.of(data)).getFirst();
    }
    private static Outcome evaluate(SourceData data){return evaluate(data,NOW,30);}
    private static void noData(SourceData data,String reason){
        var o=evaluate(data);assertEquals("COMPLETED",o.status());assertEquals("NO_DATA",o.verdict());assertEquals(List.of(reason),o.reasonCodes());
        assertFalse(o.complete());assertTrue(o.evidence().isEmpty());assertEquals(0,o.matchedEvidenceCount());assertEquals(0,o.omittedEvidenceCount());
    }
    @Test void exactOriginalPrefixSparseRowCapsAndPositiveKnownValues(){
        for(int matched:List.of(0,1,99,100,101,1000)){
            var csv=new StringBuilder(HEAD);List<Integer> ords=new ArrayList<>();
            for(int i=1;i<=1000;i++){
                boolean positive=matched==1000||i>1000-matched;
                csv.append("https://example.com/synthetic-page-").append(i).append(positive?(i%3==0?",0,2,0%\n":i%3==1?",~,2,~\n":",1,~,~\n"):",0,0,0%\n");
                if(positive)ords.add(i);
            }
            var p=page(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),csv.toString());var o=evaluate(p);
            assertEquals(matched>0?"PARTIAL":"NO_DATA",o.verdict());assertFalse(o.complete());
            assertEquals(List.of(matched>0?"RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS":"NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS"),o.reasonCodes());
            assertEquals(matched,o.matchedEvidenceCount());assertEquals(Math.max(0,matched-100),o.omittedEvidenceCount());
            assertEquals(ords.subList(0,Math.min(100,matched)),o.evidence().stream().map(EvidenceRef::ordinal).toList());
            assertTrue(o.evidence().stream().allMatch(e->SOURCE.equals(e.source())&&KIND.equals(e.kind())&&p.source().importId().equals(e.importId())));
        }
        var sparse=page(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),HEAD+
            "https://example.com/both-null,~,~,50%\nhttps://example.com/encoded,0,5,0%\nhttps://example.com/max,9007199254740991,9007199254740991,100%\nhttps://example.com/unavailable,1,~,~\n");
        var p=plan(List.of(RULE),List.of(sparse),NOW,30,REVISION_V34);
        var rows=GscAiPageStoredEvaluator.derive(p,sparse);
        assertEquals(List.of(2,3,4),rows.stream().map(GscAiPageStoredEvaluator.GscAiPageRow::pageOrdinal).toList());
        assertNull(rows.get(0).clicks());assertEquals(List.of("CLICKS"),rows.get(0).zeroEncoded());assertEquals(5L,rows.get(0).impressions());
        assertEquals(9007199254740991L,rows.get(1).clicks());assertNull(rows.get(2).impressions());
        var encoded=J.valueToTree(rows.getFirst());assertEquals(Set.of("pageOrdinal","clicks","impressions","zeroEncoded","startDate","endDate","reportEndAt"),fieldSet(encoded));
        assertEquals(rows.getFirst(),GscAiPageStoredEvaluator.parseRow(encoded));
    }
    private static Set<String> fieldSet(JsonNode n){var keys=new TreeSet<String>();n.fieldNames().forEachRemaining(keys::add);return keys;}
    @Test void exactScopeCompletenessFreshnessAndRetainLegacyAvailability(){
        String raw=HEAD+"https://example.com/a,0,2,0%\n";
        for(var type:List.of(SearchType.WEB_MULTIMODAL,SearchType.DISCOVER))
            noData(page(type,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),raw),"GSC_AI_PAGE_SCOPE_INCOMPATIBLE");
        var overall=page(SearchType.WEB,Scope.OVERALL,true,TODAY.minusDays(2),OVERALL+"https://example.com/a,1,2,50%,1\n");
        noData(overall,"GSC_AI_PAGE_SCOPE_INCOMPATIBLE");
        noData(page(SearchType.WEB,Scope.GENERATIVE_AI,false,TODAY.minusDays(2),raw),"GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE");
        noData(page(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY,raw),"GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE");
        var stale=page(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(40),raw);
        noData(stale,"FRESH_GSC_AI_PAGE_REPORT_REQUIRED");
        for(var d:List.of(overall,stale,page(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),raw))){
            var rules=List.of("A-16","M-06","M-X7","S-06");var evaluator=new StoredImportEvaluator();
            var active=evaluator.evaluate(plan(rules,List.of(d),NOW,30,REVISION_V34),List.of(d));
            var historical=evaluator.evaluate(plan(rules,List.of(d),NOW,30,REVISION_V2),List.of(d));
            assertEquals(historical.subList(0,3),active.subList(0,3));assertEquals("PARTIAL",active.getFirst().verdict());
            assertEquals("SUMMARY",active.getFirst().evidence().getFirst().kind());assertEquals("SKIPPED",historical.getLast().status());assertEquals(List.of("RULE_UNSUPPORTED"),historical.getLast().reasonCodes());
        }
    }
    @Test void exactPacificDstAndInclusiveMicrosecondCutoffUnknownNeverRevives(){
        LocalDate end=LocalDate.of(2026,10,31);Instant cutoff=end.plusDays(1).atStartOfDay(PACIFIC).toInstant();
        assertEquals(Instant.parse("2026-11-01T07:00:00Z"),cutoff);
        var receipt=parse(meta(SearchType.WEB,Scope.GENERATIVE_AI,true,end,end),HEAD+"https://example.com/a,1,2,50%\n",cutoff.minusSeconds(30));
        Instant planAt=cutoff.plusSeconds(30*86400L);
        var before=source(receipt,cutoff.minusSeconds(1),planAt,30);
        assertEquals("UNKNOWN",before.source().freshness());assertEquals("NO_DATA",evaluate(before,planAt,30).verdict());
        var exact=source(receipt,cutoff.plusSeconds(1),planAt,30);
        assertEquals("PARTIAL",evaluate(exact,planAt,30).verdict());
        var late=source(receipt,cutoff.plusSeconds(1),planAt.plusNanos(1000),30);
        assertEquals("NO_DATA",evaluate(late,planAt.plusNanos(1000),30).verdict());
        var rows=GscAiPageStoredEvaluator.derive(plan(List.of(RULE),List.of(exact),planAt,30,REVISION_V34),exact);
        assertEquals(cutoff,rows.getFirst().reportEndAt());
    }
    @Test void actualParserRejectsImpossibleDatesCountsDuplicatesAndBoundaries(){
        var valid=meta(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),TODAY.minusDays(1));
        for(String invalid:List.of("https://example.com/a,-1,2,~\n","https://example.com/a,1,0,~\n","https://example.com/a,9007199254740992,9007199254740992,~\n","https://example.com/a,1,2,50%\nhttps://example.com/a,1,2,50%\n","https://example.invalid/a,1,2,50%\n"))
            assertThrows(GscPageCsvParser.Failure.class,()->parse(valid,HEAD+invalid,NOW));
        for(var m:List.of(meta(SearchType.WEB,Scope.GENERATIVE_AI,true,LocalDate.of(2026,5,17),LocalDate.of(2026,5,18)),
            meta(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(90),TODAY),meta(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY,TODAY.plusDays(1))))
            assertThrows(GscPageCsvParser.Failure.class,()->parse(m,HEAD,NOW));
        assertEquals(1,parse(meta(SearchType.WEB,Scope.GENERATIVE_AI,true,LocalDate.of(2026,5,18),LocalDate.of(2026,5,18)),HEAD+"https://example.com/a,1,2,50%\n",NOW).returnedRows());
        var d=page(SearchType.WEB,Scope.GENERATIVE_AI,true,TODAY.minusDays(2),HEAD+"https://example.com/a,1,2,50%\n");
        var plan=plan(List.of(RULE),List.of(d),NOW,30,REVISION_V34);
        for(String mutation:List.of("ordinal","hash","digest","counts","source","rawBytes")){
            var q=(ObjectNode)d.receipt().deepCopy();var r=(ObjectNode)q.path("rows").get(0);
            switch(mutation){case "ordinal"->r.put("ordinal",2);case "hash"->r.put("urlSha256","invalid");case "digest"->q.put("normalizedSha256","b".repeat(64));case "counts"->r.put("clicks",3);case "source"->q.put("workspaceId",UUID.randomUUID().toString());case "rawBytes"->q.put("rawFileBytes",-1);}
            assertThrows(IllegalArgumentException.class,()->new StoredImportEvaluator().evaluate(plan,List.of(new SourceData(d.source(),q,WS))),mutation);
        }
        var row=GscAiPageStoredEvaluator.derive(plan,d).getFirst();
        for(String mutation:List.of("float","zero","unknown-marker","extra","missing","bad-date","bad-time","unsafe")){
            var q=(ObjectNode)J.valueToTree(row);
            switch(mutation){case "float"->q.put("clicks",1.5);case "zero"->q.put("clicks",0);case "unknown-marker"->q.putArray("zeroEncoded").add("CTR");case "extra"->q.put("ctr",0.5);case "missing"->q.remove("clicks");case "bad-date"->q.put("startDate","2026-02-31");case "bad-time"->q.put("reportEndAt","2026-12-28T08:00:00.001Z");case "unsafe"->q.put("clicks",9007199254740992L);}
            assertThrows(IllegalArgumentException.class,()->GscAiPageStoredEvaluator.parseRow(q),mutation);
        }
    }
    @Test void selectionRetainFirstProjectionExactHistoricalRulesAndUnknownVersion(){
        var page=new SourceSelection(SOURCE,UUID.randomUUID());var query=new SourceSelection("GSC_QUERY_CSV",UUID.randomUUID());
        var feature=new SourceSelection("SERP_ADVANCED_OWNER",UUID.randomUUID());var corpus=new SourceSelection("SERP_ADVANCED_CORPUS_OWNER",UUID.randomUUID());
        assertTrue(aiPageSelectionsAllowed(List.of(RULE),List.of(page)));assertFalse(aiPageSelectionsAllowed(List.of(RULE),List.of(query)));
        assertFalse(aiPageSelectionsAllowed(List.of(RULE),List.of(query,page)));assertTrue(aiPageSelectionsAllowed(List.of("A-16",RULE),List.of(page)));
        assertTrue(aiPageSelectionsAllowed(List.of("N-01",RULE),List.of(query,page)));assertTrue(aiPageSelectionsAllowed(List.of("N-01",RULE),List.of(query)));
        assertFalse(aiPageSelectionsAllowed(List.of("N-01",RULE),List.of(page)));assertTrue(aiPageSelectionsAllowed(List.of("N-04",RULE),List.of(feature,page)));
        assertFalse(aiPageSelectionsAllowed(List.of("N-04",RULE),List.of(corpus,page)));assertTrue(aiPageSelectionsAllowed(List.of("N-04","N-15",RULE),List.of(corpus,feature,page)));
        assertTrue(aiPageSelectionsAllowed(List.of("N-15",RULE),List.of(corpus,page)));assertFalse(aiPageSelectionsAllowed(List.of("N-15",RULE),List.of(page)));
        assertFalse(aiPageSelectionsAllowed(List.of("N-15",RULE),List.of(page,new SourceSelection("SERP_ADVANCED_CORPUS_OWNER",page.importId()))));
        for(int rev=1;rev<=33;rev++)assertFalse(aiPageRule("stored-import-evaluator-v"+rev,RULE));assertTrue(aiPageRule(REVISION_V34,RULE));assertTrue(aiPageRule("stored-import-evaluator-v35",RULE));assertFalse(aiPageRule("stored-import-evaluator-v38",RULE));
        assertFalse(SUPPORTED_V33.contains(RULE));assertTrue(SUPPORTED_V34.contains(RULE));
    }
}
