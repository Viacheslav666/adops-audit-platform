package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.gsc.GscQueryCsvParser;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportRepository.*;
import static ru.adops.app.StoredImportEvaluator.*;
import static ru.adops.app.connector.gsc.GscQueryCsvParser.*;
import static ru.adops.app.connector.gsc.SearchConsoleConnector.SearchType;
import static ru.adops.app.connector.gsc.SearchConsoleConnector.Scope;

/** Synthetic owner-uploaded CSV derivatives through the real parser; no Google acquisition. */
class StoredImportQueryCollectionEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),PROJECT=UUID.randomUUID(),CONFIG=UUID.randomUUID();
    private static final String HASH="a".repeat(64),HEAD="Queries,Clicks,Impressions,CTR,Position\n";
    private static final Instant NOW=Instant.parse("2026-12-28T19:00:00Z");
    private static final ZoneId PACIFIC=ZoneId.of("America/Los_Angeles");
    private static final LocalDate TODAY=NOW.atZone(PACIFIC).toLocalDate();
    private static final ObjectMapper J=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private static Metadata meta(SearchType type,Boolean ownerFinal,LocalDate end,int days,Scope scope,boolean filters){
        return new Metadata("https://example.com/",end.minusDays(days-1),end,type,scope,ownerFinal,null,null,filters,
            CsvLocale.EN,Delimiter.COMMA,Decimal.DOT,CtrFormat.PERCENT_SUFFIX,new Mapping(0,1,2,3,4));
    }
    private static GscQueryCsvParser.Receipt parse(Metadata m,String csv,Instant parsed){
        return new GscQueryCsvParser(new Binding(WS,PROJECT,CONFIG,"example.com"),Clock.fixed(parsed,ZoneOffset.UTC)).parse(UUID.randomUUID(),m,csv.getBytes(StandardCharsets.UTF_8));
    }
    private static SourceData source(GscQueryCsvParser.Receipt receipt,Instant imported,Instant planAt,int maxAge){
        var m=receipt.declared();var observed=m.endDate().plusDays(1).atStartOfDay(PACIFIC).toInstant();boolean unknown=observed.isAfter(imported);
        var snapshot=new SourceSnapshot(COLLECTION_SOURCE,UUID.randomUUID(),CONFIG,"owner-upload-v1",receipt.revision(),HASH,receipt.normalizedSha256(),imported,unknown?null:observed,
            unknown?"UNKNOWN":"OWNER_DECLARED_REPORT_END",unknown?"UNKNOWN":observed.isBefore(planAt.minusSeconds(maxAge*86400L))?"STALE":"FRESH",receipt.sourceTrust().name(),
            m.sitePropertySha256(),"example.com",m.searchType().name(),m.scope().name(),m.startDate(),m.endDate(),m.ownerDeclaredFinal(),m.propertyKind().name(),null,null,
            "PROPERTY_LEVEL_ONLY",null,null,null,null,null,null,null,null,null,null);
        return new SourceData(snapshot,J.valueToTree(receipt),WS);
    }
    private static SourceData query(SearchType type,Boolean ownerFinal,LocalDate end,int days,String csv){
        return source(parse(meta(type,ownerFinal,end,days,Scope.OVERALL,true),csv,NOW.minusSeconds(120)),NOW.minusSeconds(60),NOW,14);
    }
    private static Plan plan(List<String> rules,SourceData data,Instant at,int age,String revision){
        var sources=List.of(data.source());var supported=REVISION_V30.equals(revision)?overlapPlanSupported(rules,sources):REVISION_V29.equals(revision)?collectionPlanSupported(rules,sources):SUPPORTED_V3;
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,"2026-12-23-v1",HASH,at,at.plusSeconds(900),rules,sources,age,List.of(),
            rules.stream().filter(supported::contains).toList(),rules.stream().filter(x->!supported.contains(x)).toList(),revision);
    }
    private static Map<String,Outcome> evaluate(List<String> rules,SourceData q){
        var out=new StoredImportEvaluator().evaluate(plan(rules,q,NOW,14,REVISION_V29),List.of(q));var byRule=new HashMap<String,Outcome>();
        out.forEach(o->{assertFalse(o.complete());assertNotEquals("PASS",o.verdict());assertEquals(o.matchedEvidenceCount(),o.evidence().size()+o.omittedEvidenceCount());byRule.put(o.ruleId(),o);});
        return byRule;
    }
    @Test void actual90DayParserInventoryPositiveRegardlessOfPositionAndFirst100OriginalOrdinals(){
        var csv=new StringBuilder(HEAD);var expected=new ArrayList<Integer>();
        for(int i=1;i<=180;i++){
            boolean pos=i%3!=0;
            csv.append("synthetic-query-").append(i).append(pos?",0,2,0%,25\n":",0,0,0%,0\n");
            if(pos)expected.add(i);
        }
        var q=query(SearchType.WEB,true,TODAY.minusDays(2),90,csv.toString());
        var out=evaluate(List.of("A-16","N-01","N-07"),q);var n=out.get(COLLECTION_RULE);
        assertEquals("PARTIAL",n.verdict());assertEquals(List.of("RETAINED_OWNER_DECLARED_GSC_QUERY_ROWS_90D"),n.reasonCodes());
        assertEquals(120,n.matchedEvidenceCount());assertEquals(20,n.omittedEvidenceCount());assertEquals(expected.subList(0,100),n.evidence().stream().map(EvidenceRef::ordinal).toList());
        assertTrue(n.evidence().stream().allMatch(r->r.source().equals(COLLECTION_SOURCE)&&r.kind().equals("QUERY")&&r.importId().equals(q.source().importId())));
        assertEquals(List.of("APPROVED_BUSINESS_SCOPE","APPROVED_KEYWORD_INVENTORY","COMPETITOR_KEYWORD_OBSERVATIONS","INDEPENDENT_GSC_VERIFICATION","MARKET_LANGUAGE_AND_QUERY_TEXT","QUERY_PAGE_POSITION_CONCORDANCE","SEMANTIC_COVERAGE_VERIFICATION"),n.missingSources());
        assertEquals("NO_DATA",out.get("N-07").verdict());assertTrue(out.get("N-07").evidence().isEmpty());
        assertEquals("SUMMARY",out.get("A-16").evidence().getFirst().kind());assertFalse(n.evidence().contains(out.get("A-16").evidence().getFirst()));
        assertEquals(101,out.values().stream().flatMap(o->o.evidence().stream()).distinct().count());
        assertFalse(q.receipt().toString().contains("synthetic-query-"));assertFalse(q.receipt().path("authorizesMetricPass").asBoolean());
    }
    @Test void validShortNonWebFalseStaleAndUnknownCannotProduceWitness(){
        String csv=HEAD+"synthetic-opportunity,1,100,1%,5\n";
        for(var q:List.of(query(SearchType.WEB,false,TODAY.minusDays(2),90,csv),
             query(SearchType.IMAGE,true,TODAY.minusDays(2),90,csv),query(SearchType.VIDEO,true,TODAY.minusDays(2),90,csv),
             query(SearchType.NEWS,true,TODAY.minusDays(2),90,csv),query(SearchType.WEB,true,TODAY.minusDays(2),89,csv),
             query(SearchType.WEB,true,TODAY.minusDays(20),90,csv),query(SearchType.WEB,true,TODAY,90,csv))){
            var n=evaluate(List.of(COLLECTION_RULE),q).get(COLLECTION_RULE);
            assertEquals("NO_DATA",n.verdict());assertEquals(List.of("FRESH_COMPATIBLE_OWNER_DECLARED_QUERY_90D_REQUIRED"),n.reasonCodes());
            assertTrue(n.missingSources().contains("FRESH_COMPATIBLE_IMPORT"));assertTrue(n.evidence().isEmpty());
        }
        var q=query(SearchType.WEB,true,TODAY.minusDays(2),28,csv);var both=evaluate(List.of("N-01","N-07"),q);
        assertEquals("NO_DATA",both.get("N-01").verdict());assertEquals("PARTIAL",both.get("N-07").verdict());
        var old=new StoredImportEvaluator().evaluate(plan(List.of("N-01","N-07"),q,NOW,14,REVISION_V3),List.of(q));
        assertEquals("SKIPPED",old.getFirst().status());assertEquals(List.of("RULE_UNSUPPORTED"),old.getFirst().reasonCodes());
        assertEquals(both.get("N-07"),old.getLast());
    }
    @Test void completePacificCutoffIsFrozenAtActualImportNotPreviewDay(){
        var cutoff=TODAY.plusDays(1).atStartOfDay(PACIFIC).toInstant();var parsed=cutoff.minusSeconds(60);
        var receipt=parse(meta(SearchType.WEB,true,TODAY,90,Scope.OVERALL,true),HEAD+"synthetic-cutoff,0,1,0%,0\n",parsed);
        var planAt=cutoff.plusSeconds(300);
        var before=source(receipt,cutoff.minusSeconds(30),planAt,14);
        var after=source(receipt,cutoff.plusSeconds(30),planAt,14);
        var evaluator=new StoredImportEvaluator();
        assertEquals("UNKNOWN",before.source().freshness());assertEquals("FRESH",after.source().freshness());
        assertEquals("NO_DATA",evaluator.evaluate(plan(List.of(COLLECTION_RULE),before,planAt,14,REVISION_V29),List.of(before)).getFirst().verdict());
        assertEquals("PARTIAL",evaluator.evaluate(plan(List.of(COLLECTION_RULE),after,planAt,14,REVISION_V29),List.of(after)).getFirst().verdict());
    }
    @Test void emptyZeroRowsAndMalformedSourceAreSeparate(){
        for(String csv:List.of(HEAD,HEAD+"synthetic-zero,0,0,0%,0\n")){
            var q=query(SearchType.WEB,true,TODAY.minusDays(2),90,csv);var r=evaluate(List.of(COLLECTION_RULE),q).get(COLLECTION_RULE);
            assertEquals("NO_DATA",r.verdict());assertEquals(List.of("NO_RETAINED_POSITIVE_GSC_QUERY_ROWS"),r.reasonCodes());assertTrue(r.missingSources().contains("RETAINED_POSITIVE_GSC_QUERY_ROWS"));assertTrue(r.evidence().isEmpty());
        }
        var q=query(SearchType.WEB,true,TODAY.minusDays(2),90,HEAD+"synthetic-one,0,1,0%,21\nsynthetic-two,0,2,0%,2\n");
        var p=plan(List.of(COLLECTION_RULE),q,NOW,14,REVISION_V29);var evaluator=new StoredImportEvaluator();
        for(String mutation:List.of("ordinal","duplicate","hash","digest","impressions","filter","workspace")){
            ObjectNode altered=(ObjectNode)q.receipt().deepCopy();var first=(ObjectNode)altered.path("rows").get(0);var second=(ObjectNode)altered.path("rows").get(1);
            switch(mutation){
                case "ordinal"->second.put("ordinal",3);
                case "duplicate"->second.put("querySha256",first.path("querySha256").asText());
                case "hash"->first.put("querySha256","bad");
                case "digest"->altered.put("normalizedSha256","b".repeat(64));
                case "impressions"->first.put("impressions",0);
                case "filter"->((ObjectNode)altered.path("declared")).put("confirmOnlyDeclaredFilters",false);
                case "workspace"->altered.put("workspaceId",UUID.randomUUID().toString());
                default->throw new AssertionError(mutation);
            }
            assertThrows(IllegalArgumentException.class,()->evaluator.evaluate(p,List.of(new SourceData(q.source(),altered,WS))),mutation);
        }
        for(var metadata:List.of(meta(SearchType.WEB,true,TODAY.minusDays(1),91,Scope.OVERALL,true),meta(SearchType.WEB,true,TODAY.plusDays(1),90,Scope.OVERALL,true),
            meta(SearchType.DISCOVER,true,TODAY.minusDays(1),90,Scope.OVERALL,true),meta(SearchType.WEB,true,TODAY.minusDays(1),90,Scope.GENERATIVE_AI,true),
            meta(SearchType.WEB,true,TODAY.minusDays(1),90,Scope.OVERALL,false)))assertThrows(GscQueryCsvParser.Failure.class,()->parse(metadata,HEAD,NOW));
        var nullable=parse(meta(SearchType.WEB,null,TODAY.minusDays(1),90,Scope.OVERALL,true),HEAD,NOW);
        assertNull(nullable.declared().ownerDeclaredFinal()); // pure parser permits; persisted owner preview does not.
        var invalid=source(nullable,NOW,NOW,14);assertThrows(IllegalArgumentException.class,()->evaluate(List.of(COLLECTION_RULE),invalid));
    }
    @Test void selectionKeepsExactPriorSourceSetAndArchiveNotCurrentCapability(){
        var q=new SourceSelection(COLLECTION_SOURCE,UUID.randomUUID());var manifest=new SourceSelection(ElmoAuditManifestStoredEvaluator.SOURCE,UUID.randomUUID());
        assertTrue(collectionSelectionsAllowed(List.of(COLLECTION_RULE),List.of(q)));assertFalse(collectionSelectionsAllowed(List.of(COLLECTION_RULE),List.of(manifest)));
        assertFalse(collectionSelectionsAllowed(List.of(COLLECTION_RULE),List.of(q,manifest)));
        assertFalse(collectionSelectionsAllowed(List.of(COLLECTION_RULE,"N-26"),List.of(q,manifest)));
        assertTrue(collectionSelectionsAllowed(List.of(COLLECTION_RULE,"N-26"),List.of(manifest)));
        assertTrue(collectionSelectionsAllowed(List.of(COLLECTION_RULE,"N-26","A-16"),List.of(q,manifest)));
        assertFalse(collectionSelectionsAllowed(List.of(COLLECTION_RULE,"A-16"),List.of(q,new SourceSelection("CRAWLSEO",q.importId()))));
        assertFalse(SUPPORTED_V28.contains(COLLECTION_RULE));assertTrue(SUPPORTED_V29.contains(COLLECTION_RULE));
        assertFalse(collectionRule(REVISION_V28,COLLECTION_RULE));assertTrue(collectionRule(REVISION_V29,COLLECTION_RULE));
    }
    @Test void overlapWithAbsentCorpusKeepsActualV29QueryWitnessAndArchivedN03(){
        var q=query(SearchType.WEB,true,TODAY.minusDays(2),90,HEAD+"synthetic-one,0,1,0%,21\n");
        var rules=List.of("N-03",COLLECTION_RULE);var evaluator=new StoredImportEvaluator();
        var historical=evaluator.evaluate(plan(rules,q,NOW,14,REVISION_V29),List.of(q));
        var mixed=evaluator.evaluate(plan(rules,q,NOW,14,REVISION_V30),List.of(q));
        assertEquals("SKIPPED",historical.getFirst().status());
        assertEquals(List.of("RULE_UNSUPPORTED"),historical.getFirst().reasonCodes());
        assertEquals("COMPLETED",mixed.getFirst().status());assertEquals("NO_DATA",mixed.getFirst().verdict());
        assertEquals(List.of(SerpCorpusOverlapStoredEvaluator.ABSENT),mixed.getFirst().reasonCodes());
        assertTrue(mixed.getFirst().evidence().isEmpty());assertEquals(0,mixed.getFirst().omittedEvidenceCount());
        assertEquals(historical.getLast(),mixed.getLast());assertEquals("PARTIAL",mixed.getLast().verdict());
    }
}
