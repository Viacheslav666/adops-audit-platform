package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import java.math.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportEvaluator.*;
import static ru.adops.app.StoredImportRepository.*;
import static ru.adops.app.RetainedCrawlSeoCompletionStoredEvaluator.*;

/** Independent pure source/selection and exact persisted-microsecond geometry; real V011 proof tested separately. */
class RetainedCrawlSeoCompletionStoredEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),P=UUID.randomUUID(),CFG=UUID.randomUUID(),IMP=UUID.randomUUID();
    private static final String HASH="a".repeat(64),REV="stored-import-evaluator-v36";
    private static final Instant AT=Instant.parse("2026-12-31T12:00:00.123456Z"),IMPORTED=AT.minusSeconds(1);
    private static final ObjectMapper J=new ObjectMapper();
    private static BigDecimal epoch(Instant i){return BigDecimal.valueOf(i.getEpochSecond()).add(BigDecimal.valueOf(i.getNano(),9)).setScale(6,RoundingMode.UNNECESSARY);}
    private static SourceData data(Instant start,Instant finish,int pages,int rows,int visible,Instant planAt){
        var snap=new SourceSnapshot(SOURCE,IMP,CFG,"v0.4.0","crawlseo-issues-v1",HASH,HASH,IMPORTED,finish,"CRAWL_FINISHED",finish.isBefore(planAt.minusSeconds(30*86400L))?"STALE":"FRESH");
        var o=J.createObjectNode().put("workspaceId",WS.toString()).put("projectId",P.toString()).put("importId",IMP.toString()).put("intentId",UUID.randomUUID().toString()).put("attempt",1)
            .put("connectorId",UUID.randomUUID().toString()).put("bindingSha256",HASH).put("siteId","site1").put("crawlId","crawl1").put("sourceVersion","v0.4.0").put("normalizerRevision","crawlseo-issues-v1")
            .put("fetchedEpoch",epoch(IMPORTED.minusNanos(1000))).put("crawlStartedEpoch",epoch(start)).put("crawlFinishedEpoch",epoch(finish)).put("pagesFound",pages).put("providerIssuesFound",visible+3).putNull("healthScore")
            .put("visibleTotal",visible).put("noindexPages",0).putNull("noindexWarning").put("requestedLimit",500).put("coverage",rows==Math.min(500,visible)?(rows<visible?"PARTIAL_LIMIT":"COMPLETE_VISIBLE_ISSUE_LIST"):"PARTIAL_INCONSISTENT_COUNTS")
            .put("rawResponseSha256",HASH).put("rawResponseBytes",100).put("authorizesMetricPass",false);
        o.putObject("bySeverity").put("CRITICAL",0).put("WARNING",visible).put("INFO",0);var a=o.putArray("issues");for(int i=0;i<rows;i++)a.addObject().put("severity","WARNING").put("type","MISSING_TITLE").put("urlSha256",HASH).put("sameDomain",true);
        return new SourceData(snap,o,WS);
    }
    private static Plan plan(SourceData d,Instant at){
        var sources=d==null?List.of(new SourceSnapshot("ELMO",UUID.randomUUID(),CFG,"v1","fixture",HASH,HASH,IMPORTED,IMPORTED,"REPORT_END","FRESH")):List.of(d.source());
        var rules=d==null?List.of("A-16",RULE):List.of(RULE);
        return new Plan(UUID.randomUUID(),P,CFG,"2026-12-23-v1",HASH,at,at.plusSeconds(900),rules,sources,30,List.of(),rules,List.of(),REV);
    }
    private static void noData(Outcome result,String reason,String extra){
        assertEquals("COMPLETED",result.status());assertEquals("NO_DATA",result.verdict());assertFalse(result.complete());assertEquals(List.of(reason),result.reasonCodes());assertEquals(0,result.matchedEvidenceCount());assertEquals(0,result.omittedEvidenceCount());assertTrue(result.evidence().isEmpty());
        var expected=new TreeSet<>(CrawlSeoCompletionNativeFixture.MISSING);expected.add(extra);assertEquals(List.copyOf(expected),result.missingSources());
    }
    @Test void exactBoundaryZeroAndOldRetainedEpochsIncludingBceAndNegativeFloor(){
        Instant boundary=AT.minusSeconds(30*86400L);
        for(var start:List.of(boundary,Instant.parse("1969-12-31T23:59:59.999999Z"),Instant.parse("0000-02-29T00:00:00.000001Z"),Instant.parse("-0001-01-01T00:00:00.000001Z"))){
            var d=data(start,boundary,Integer.MAX_VALUE,3,7,AT);var p=plan(d,AT);var result=outcome(p,d);
            assertEquals("PARTIAL",result.verdict());assertEquals("COMPLETED",result.status());assertFalse(result.complete());assertEquals(List.of("RETAINED_CRAWLSEO_COMPLETION"),result.reasonCodes());assertEquals(CrawlSeoCompletionNativeFixture.MISSING,result.missingSources());
            assertEquals(1,result.matchedEvidenceCount());assertEquals(0,result.omittedEvidenceCount());assertEquals(List.of(new EvidenceRef(SOURCE,IMP,KIND,null)),result.evidence());
            var typed=derive(p,d);var fmt=new java.time.format.DateTimeFormatterBuilder().appendInstant(6).toFormatter();assertEquals(fmt.format(start),typed.crawlStartedAt());assertEquals(fmt.format(boundary),typed.crawlFinishedAt());assertEquals(epoch(boundary).subtract(epoch(start)).toPlainString(),typed.durationSeconds());assertEquals(Integer.MAX_VALUE,typed.pagesFound());
        }
        var zero=data(boundary,boundary,0,0,0,AT);var row=derive(plan(zero,AT),zero);assertEquals("0.000000",row.durationSeconds());assertEquals(0,row.pagesFound());
        validateRow(row);for(var bad:List.of(new CrawlSeoCompletion(row.crawlStartedAt(),row.crawlFinishedAt(),"00.000000",0),new CrawlSeoCompletion(row.crawlStartedAt(),row.crawlFinishedAt(),"0.000001",0),
            new CrawlSeoCompletion(row.crawlStartedAt(),row.crawlFinishedAt(),"0.000000",-1),new CrawlSeoCompletion("2026-02-31T00:00:00.000000Z",row.crawlFinishedAt(),"0.000000",0),
            new CrawlSeoCompletion(row.crawlStartedAt().replace("Z","+00:00"),row.crawlFinishedAt(),"0.000000",0),new CrawlSeoCompletion("2026-01-01T00:00:00Z",row.crawlFinishedAt(),"0.000000",0)))assertThrows(IllegalArgumentException.class,()->validateRow(bad));
        var stale=data(boundary.minusNanos(1000),boundary.minusNanos(1000),0,0,0,AT);noData(outcome(plan(stale,AT),stale),"S17_FRESH_CRAWLSEO_REQUIRED","FRESH_CRAWLSEO_COMPLETION");assertNull(derive(plan(stale,AT),stale));
        noData(outcome(plan(null,AT),null),"OWNER_SELECTED_CRAWLSEO_IMPORT_REQUIRED","OWNER_SELECTED_CRAWLSEO_IMPORT");
    }
    @Test void staleBceLegacyEraLabelMayBeInvalidAdDateOrAppearFuture(){
        for(var test:List.of(Map.entry(Instant.parse("0000-02-29T00:00:00.123456Z"),"0001-02-29T00:00:00.123456Z"),Map.entry(Instant.parse("-3000-01-01T00:00:00.123456Z"),"3001-01-01T00:00:00.123456Z"))){
            Instant end=test.getKey();var d=data(end.minusSeconds(1),end,1,1,1,AT);
            var wire=J.createObjectNode().put("source",SOURCE).put("importId",IMP.toString()).put("configVersionId",CFG.toString()).put("sourceVersion","v0.4.0").put("normalizerRevision","crawlseo-issues-v1").put("bindingRevision",HASH).put("normalizedSha256",HASH)
                .put("importedAt",IMPORTED.toString()).put("observationAt",test.getValue()).put("ageBasis","CRAWL_FINISHED").put("freshness","STALE");
            var snapshot=new SourceSnapshot(SOURCE,IMP,CFG,"v0.4.0","crawlseo-issues-v1",HASH,HASH,IMPORTED,null,"CRAWL_FINISHED","STALE",wire);
            var actual=new SourceData(snapshot,d.receipt(),WS);noData(outcome(plan(actual,AT),actual),"S17_FRESH_CRAWLSEO_REQUIRED","FRESH_CRAWLSEO_COMPLETION");assertNull(derive(plan(actual,AT),actual));
        }
    }
    @Test void fullOriginalTypedSourceValidationCannotBeReplacedByThreeScalars(){
        Instant finish=AT.minusSeconds(2);var good=data(finish.minusNanos(7000),finish,1,1,1,AT);var p=plan(good,AT);
        for(String mutation:List.of("wrong-ws","extra","numeric-string","negative","reversed","precision","counter","issue-enum","issue-type","coverage","version","identity","authority")){
            var q=(ObjectNode)good.receipt().deepCopy();switch(mutation){
                case "wrong-ws"->q.put("workspaceId",UUID.randomUUID().toString());case "extra"->q.put("unexpected",true);case "numeric-string"->q.put("pagesFound","1");case "negative"->q.put("pagesFound",-1);case "reversed"->q.put("crawlStartedEpoch",epoch(finish.plusNanos(1000)));case "precision"->q.put("crawlStartedEpoch",epoch(finish).subtract(new BigDecimal("0.0000001")));case "counter"->((ObjectNode)q.path("bySeverity")).put("WARNING",2);case "issue-enum"->((ObjectNode)q.path("issues").get(0)).put("type","UNKNOWN");case "issue-type"->((ObjectNode)q.path("issues").get(0)).put("sameDomain","true");case "coverage"->q.put("coverage","PARTIAL_LIMIT");case "version"->q.put("sourceVersion","v99");case "identity"->q.put("importId",UUID.randomUUID().toString());case "authority"->q.put("authorizesMetricPass",true);
            }assertThrows(IllegalArgumentException.class,()->outcome(p,new SourceData(good.source(),q,WS)),mutation);
        }
        assertThrows(IllegalArgumentException.class,()->outcome(p,new SourceData(good.source(),good.receipt(),UUID.randomUUID())));
    }
    private static boolean prior(List<String> r,List<SourceSelection> s){return currentF09Family(r)?f09SelectionsAllowed(r,s):f09PriorSelectionsAllowed(r,s);}
    @Test void outerSelectionDifferentialExactRetainFirstAcrossReleasedFamilies(){
        var c=new SourceSelection(SOURCE,UUID.randomUUID());var pg=new SourceSelection("GSC_PAGE_CSV",UUID.randomUUID());var open=new SourceSelection("OPENSEO",UUID.randomUUID());var q=new SourceSelection("GSC_QUERY_CSV",UUID.randomUUID());var feature=new SourceSelection("SERP_ADVANCED_OWNER",UUID.randomUUID());var corpus=new SourceSelection("SERP_ADVANCED_CORPUS_OWNER",UUID.randomUUID());var graph=new SourceSelection("CANONRY_GRAPH",UUID.randomUUID());var joint=new SourceSelection("GSC_QUERY_PAGE_DAY_CSV",UUID.randomUUID());var browser=new SourceSelection("BROWSER_COMPARISON_REPORT",UUID.randomUUID());var elmo=new SourceSelection("ELMO_AUDIT_MANIFEST_OWNER",UUID.randomUUID());
        var leader=new SourceSelection("ELMO",UUID.randomUUID());
        for(var old:List.of(List.of("F-17"),List.of("F-17","N-26"),List.of("F-17","N-03","N-14","N-15"))){
            var with=new ArrayList<>(old);with.add(RULE);
            for(var selection:List.of(List.of(leader,c),List.of(c,leader,elmo),List.of(leader,corpus,c))){
                var reduced=selection.stream().filter(x->x!=c).toList();var expected=prior(old,selection)?selection:prior(old,reduced)?reduced:null;
                assertEquals(expected,crawlResidualSelections(with,selection));
                if(expected!=null){var snapshots=selection.stream().map(x->new SourceSnapshot(x.source(),x.importId(),CFG,"fixture","fixture",HASH,HASH,IMPORTED,IMPORTED,"FIXTURE","STALE")).toList();
                    assertTrue(elmoLeaderRevision(REV,with,snapshots));assertTrue(crawlPlanSupported(with,snapshots).contains(RULE));}
            }
        }
        assertEquals(List.of(),crawlResidualSelections(List.of(RULE),List.of(c)));assertFalse(crawlSelectionsAllowed(List.of(RULE),List.of(pg)));assertFalse(crawlSelectionsAllowed(List.of(RULE),List.of(c,pg)));
        for(var rules:List.of(List.of("A-16"),List.of("M-77"),List.of("N-01"),List.of("F-09"),List.of("S-06"),List.of("N-04"),List.of("N-03","N-14","N-15"),List.of("F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("N-36"),List.of("N-07"),List.of("M-46"),List.of("N-26"),List.of("S-16"))){
            var next=new ArrayList<>(rules);next.add(RULE);
            for(var sources:List.of(List.of(c),List.of(pg),List.of(c,pg),List.of(c,q),List.of(pg,open),List.of(c,pg,open),List.of(c,pg,open,q,feature,corpus),List.of(c,feature),List.of(c,corpus),List.of(c,graph),List.of(c,joint),List.of(c,browser),List.of(c,elmo),List.of(c,open,pg,q,feature,corpus))){
                var reduced=sources.stream().filter(x->x!=c).toList();List<SourceSelection> expect=prior(rules,sources)?sources:sources.contains(c)&&prior(rules,reduced)?reduced:null;
                assertEquals(expect,crawlResidualSelections(next,sources),next+" "+sources);assertEquals(expect!=null,crawlSelectionsAllowed(next,sources));
            }
        }
        assertFalse(crawlSelectionsAllowed(List.of(RULE,"A-16"),List.of(c,new SourceSelection("OPENSEO",c.importId()))));assertFalse(crawlSelectionsAllowed(List.of(RULE,"A-16"),List.of(c,c)));assertFalse(crawlSelectionsAllowed(List.of(RULE,RULE),List.of(c)));assertFalse(crawlSelectionsAllowed(List.of(RULE,"A-16"),List.of()));
        assertFalse(SUPPORTED_V35.contains(RULE));assertTrue(SUPPORTED_V36.contains(RULE));
    }
}
