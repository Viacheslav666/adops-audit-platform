package ru.adops.app;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportRepository.*;
import static ru.adops.app.StoredImportEvaluator.*;
import static ru.adops.app.RetainedLighthouseReportInventoryStoredEvaluator.*;
import static ru.adops.app.LighthouseReportInventoryNativeFixture.MISSING;

/** Independent native parser/verified receipt fixtures and exact source-only residual oracle. */
class RetainedLighthouseReportInventoryStoredEvaluatorTest {
    private static final UUID WS=UUID.randomUUID(),P=UUID.randomUUID(),CFG=UUID.randomUUID(),IMP=UUID.randomUUID();
    private static final Instant AT=Instant.parse("2026-12-31T12:00:00.123456Z"),PREVIEW=AT.minusSeconds(2),IMPORT=AT.minusSeconds(1);
    private static final String HASH="a".repeat(64),REV="stored-import-evaluator-v37";
    private static final ObjectMapper J=new ObjectMapper();
    private static SourceData data(Instant observed,DeclaredOrigin origin,State[] states,int rows){
        var receipt=LighthouseReportInventoryNativeFixture.parse(J,WS,P,CFG,PREVIEW,observed,origin,states,rows,"pure");
        var snap=new LighthouseStoredEvaluator.Snapshot(SOURCE,IMP,CFG,receipt.sourceVersion(),receipt.normalizerRevision(),LighthouseStoredEvaluator.declarationSha(receipt),receipt.normalizedSha256(),IMPORT,observed,LighthouseStoredEvaluator.AGE_BASIS,observed.isBefore(AT.minusSeconds(30*86400L))?"STALE":"FRESH",receipt.sourceTrust(),receipt.expectedDomain(),receipt.declaredOrigin(),receipt.pageUrlSha256(),receipt.rawFileSha256(),receipt.rawFileBytes(),receipt.formFactor(),receipt.configuredViewport(),LighthouseStoredEvaluator.summaries(receipt),false,false);
        var verified=LighthouseStoredEvaluator.verify(new LighthouseStoredEvaluator.Context(WS,P,CFG,"2026-12-23-v1","example.com",AT,30,IMP),snap,new LighthouseStoredEvaluator.Confirmed(IMP,receipt.normalizedSha256(),true,true,PREVIEW,PREVIEW.plusSeconds(900),IMPORT,receipt));
        return new SourceData(lighthouseSnapshot(snap),null,WS,null,verified);
    }
    private static Plan plan(SourceData d){
        var sources=d==null?List.of(new SourceSnapshot("ELMO",UUID.randomUUID(),CFG,"v1","fixture",HASH,HASH,IMPORT,IMPORT,"REPORT_END","FRESH")):List.of(d.source());
        var rules=d==null?List.of("A-16",RULE):List.of(RULE);
        return new Plan(UUID.randomUUID(),P,CFG,"2026-12-23-v1",HASH,AT,AT.plusSeconds(900),rules,sources,30,List.of(),rules,List.of(),REV);
    }
    private static void noData(SourceData d,String reason,String extra){
        var o=outcome(plan(d),d);assertEquals("COMPLETED",o.status());assertEquals("NO_DATA",o.verdict());assertFalse(o.complete());assertEquals(List.of(reason),o.reasonCodes());assertTrue(o.evidence().isEmpty());assertEquals(0,o.matchedEvidenceCount());assertEquals(0,o.omittedEvidenceCount());
        var m=new TreeSet<>(MISSING);m.add(extra);assertEquals(List.copyOf(m),o.missingSources());assertNull(derive(plan(d),d));
    }
    @Test void exactReasonsPrecedenceAndMeasuredEmptyDistinctFromOldS04(){
        Instant cutoff=AT.minusSeconds(30*86400L);
        for(var origin:List.of(DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,DeclaredOrigin.OPENSEO_NATIVE_EXPORT)){
            for(var states:List.of(new State[]{State.MEASURED,State.MISSING,State.UNAVAILABLE},new State[]{State.UNAVAILABLE,State.MEASURED,State.MEASURED},LighthouseReportInventoryNativeFixture.measuredAll())){
                var d=data(cutoff,origin,states,0);var p=plan(d);var o=outcome(p,d);assertEquals("PARTIAL",o.verdict());assertFalse(o.complete());assertEquals("COMPLETED",o.status());assertEquals(List.of("RETAINED_LIGHTHOUSE_REPORT_PROFILE"),o.reasonCodes());assertEquals(MISSING,o.missingSources());assertEquals(List.of(new EvidenceRef(SOURCE,IMP,KIND,null)),o.evidence());assertEquals(1,o.matchedEvidenceCount());assertEquals(0,o.omittedEvidenceCount());
                var row=derive(p,d);assertEquals(origin,row.declaredOrigin());assertEquals("12.8.2",row.lighthouseVersion());assertEquals(cutoff.toString(),row.observedAt());assertEquals("mobile",row.formFactor());assertEquals(new ConfiguredViewport(412,823,1750),row.configuredViewport());assertEquals(List.of(states),row.auditStates().stream().map(AuditState::state).toList());
                validateRow(row);assertEquals(Arrays.stream(states).allMatch(x->x==State.MEASURED)?"PARTIAL":"NO_DATA",LighthouseStoredEvaluator.evaluate("S-04",d.lighthouse()).verdict());
            }
        }
        var local=data(cutoff,DeclaredOrigin.NATIVE_LOCAL,LighthouseReportInventoryNativeFixture.measuredAll(),0);
        noData(local,"S07_OWNER_DECLARED_PROVIDER_ORIGIN_REQUIRED","OWNER_DECLARED_OPENSEO_OR_PSI_LIGHTHOUSE_REPORT");assertEquals("PARTIAL",LighthouseStoredEvaluator.evaluate("S-04",local.lighthouse()).verdict());
        var unmeasured=data(cutoff,DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,new State[]{State.MISSING,State.UNAVAILABLE,State.MISSING},0);
        noData(unmeasured,"S07_MEASURED_DIAGNOSTIC_REQUIRED","MEASURED_LIGHTHOUSE_DIAGNOSTIC");
        noData(data(cutoff.minusNanos(1000),DeclaredOrigin.NATIVE_LOCAL,new State[]{State.MISSING,State.MISSING,State.MISSING},0),"S07_FRESH_LIGHTHOUSE_REPORT_REQUIRED","FRESH_LIGHTHOUSE_REPORT");
        noData(null,"OWNER_SELECTED_S07_LIGHTHOUSE_REPORT_REQUIRED","OWNER_SELECTED_LIGHTHOUSE_REPORT");
    }
    @Test void typedProfileRejectsWrongOriginVersionTimeAndAuditOrder(){
        var d=data(AT.minusSeconds(3),DeclaredOrigin.PSI_NATIVE_LHR_EXPORT,LighthouseReportInventoryNativeFixture.measuredOne(),0);var a=derive(plan(d),d);assertEquals(3,a.auditStates().size());
        for(String bad:List.of("2026-02-31T00:00:00.000000Z","1969-12-31T23:59:59.999999Z","2026-12-31T12:00:00Z","2026-12-31T12:00:00.123456+00:00","2026-12-31T12:00:00.1234567Z"))assertThrows(IllegalArgumentException.class,()->validateRow(new ReportMeta(a.declaredOrigin(),a.lighthouseVersion(),bad,a.formFactor(),a.configuredViewport(),a.auditStates())));
        assertThrows(IllegalArgumentException.class,()->validateRow(new ReportMeta(DeclaredOrigin.NATIVE_LOCAL,a.lighthouseVersion(),a.observedAt(),a.formFactor(),a.configuredViewport(),a.auditStates())));
        assertThrows(IllegalArgumentException.class,()->validateRow(new ReportMeta(a.declaredOrigin(),"12.8.3",a.observedAt(),a.formFactor(),a.configuredViewport(),a.auditStates())));
        assertThrows(IllegalArgumentException.class,()->validateRow(new ReportMeta(a.declaredOrigin(),a.lighthouseVersion(),a.observedAt(),"tablet",a.configuredViewport(),a.auditStates())));
        assertThrows(IllegalArgumentException.class,()->validateRow(new ReportMeta(a.declaredOrigin(),a.lighthouseVersion(),a.observedAt(),a.formFactor(),a.configuredViewport(),a.auditStates().reversed())));
        assertThrows(IllegalArgumentException.class,()->validateRow(new ReportMeta(a.declaredOrigin(),a.lighthouseVersion(),a.observedAt(),a.formFactor(),a.configuredViewport(),a.auditStates().stream().map(x->new AuditState(x.auditKind(),State.MISSING)).toList())));
        var p=plan(d);var actual=outcome(p,d);validateResult(p,actual,d.source());assertTrue(validRef(actual.evidence().getFirst()));
        for(var bad:List.of(new EvidenceRef(SOURCE,IMP,KIND,1),new EvidenceRef("CRAWLSEO",IMP,KIND,null),new EvidenceRef(SOURCE,IMP,"LIGHTHOUSE_AUDIT",null)))assertFalse(validRef(bad));
        for(var bad:List.of(
            new Outcome(RULE,"COMPLETED","PASS",false,actual.reasonCodes(),actual.missingSources(),actual.evidence(),1,0),
            new Outcome(RULE,"COMPLETED","PARTIAL",true,actual.reasonCodes(),actual.missingSources(),actual.evidence(),1,0),
            new Outcome(RULE,"COMPLETED","PARTIAL",false,actual.reasonCodes(),List.of(),actual.evidence(),1,0),
            new Outcome(RULE,"COMPLETED","PARTIAL",false,List.of("RULE_UNSUPPORTED"),actual.missingSources(),actual.evidence(),1,0),
            new Outcome(RULE,"COMPLETED","PARTIAL",false,actual.reasonCodes(),actual.missingSources(),List.of(new EvidenceRef(SOURCE,UUID.randomUUID(),KIND,null)),1,0),
            new Outcome(RULE,"COMPLETED","PARTIAL",false,actual.reasonCodes(),actual.missingSources(),actual.evidence(),2,0)))assertThrows(IllegalArgumentException.class,()->validateResult(p,bad,d.source()));
        assertThrows(IllegalArgumentException.class,()->outcome(plan(d),new SourceData(d.source(),null,WS)));assertThrows(IllegalArgumentException.class,()->outcome(plan(d),new SourceData(d.source(),null,UUID.randomUUID(),null,d.lighthouse())));
    }
    private static boolean prior(List<String> r,List<SourceSelection> s){return r.contains("S-17")?crawlSelectionsAllowed(r,s):currentF09Family(r)?f09SelectionsAllowed(r,s):f09PriorSelectionsAllowed(r,s);}
    @Test void pureResidualSelectionExactReleasedV36AndLowerAcrossFamilies(){
        var kinds=List.of(SOURCE,"CRAWLSEO","OPENSEO","GSC_PAGE_CSV","GSC_QUERY_CSV","SERP_ADVANCED_OWNER","SERP_ADVANCED_CORPUS_OWNER","CANONRY_GRAPH","GSC_QUERY_PAGE_DAY_CSV","BROWSER_COMPARISON_REPORT","ELMO","ELMO_AUDIT_MANIFEST_OWNER");var ss=kinds.stream().map(k->new SourceSelection(k,UUID.randomUUID())).toList();var lh=ss.getFirst();
        assertEquals(List.of(),lighthouseReportResidualSelections(List.of(RULE),List.of(lh)));assertFalse(lighthouseReportSelectionsAllowed(List.of(RULE),List.of(ss.get(1))));assertFalse(lighthouseReportSelectionsAllowed(List.of(RULE),List.of(lh,ss.get(1))));
        for(var old:List.of(List.of("S-17"),List.of("S-17","A-16"),List.of("S-17","F-09","S-06","N-01","N-03","N-04","N-14","N-15"),List.of("S-04"),List.of("M-13","S-04"),List.of("N-01"),List.of("N-07"),List.of("M-X7"),List.of("M-46"),List.of("N-26"),List.of("F-17","N-26"),List.of("F-17","N-03","N-14","N-15"),List.of("F-09"),List.of("S-06"),List.of("N-04"))){
            var r=new ArrayList<>(old);r.add(RULE);
            for(int mask=0;mask<64;mask++){
                var chosen=new ArrayList<SourceSelection>();for(int i=0;i<6;i++)if((mask&(1<<i))!=0)chosen.add(ss.get(i));
                for(var s:List.<List<SourceSelection>>of(chosen,chosen.reversed())){
                    if(s.isEmpty()){assertFalse(lighthouseReportSelectionsAllowed(r,s));continue;}
                    var reduced=s.stream().filter(x->x!=lh).toList();
                    var expected=prior(old,s)?s:s.contains(lh)&&prior(old,reduced)?reduced:null;
                    assertEquals(expected,lighthouseReportResidualSelections(r,s),r+" "+s);assertEquals(expected!=null,lighthouseReportSelectionsAllowed(r,s));
                }
            }
        }
        assertFalse(lighthouseReportSelectionsAllowed(List.of(RULE,"A-16"),List.of(lh,new SourceSelection("CRAWLSEO",lh.importId()))));
        assertFalse(lighthouseReportSelectionsAllowed(List.of(RULE,RULE),List.of(lh)));
        assertFalse(SUPPORTED_V36.contains(RULE));assertTrue(SUPPORTED_V37.contains(RULE));
    }
}
