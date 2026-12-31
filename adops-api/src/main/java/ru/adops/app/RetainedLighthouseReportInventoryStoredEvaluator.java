package ru.adops.app;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.*;
import ru.adops.app.connector.lighthouse.LighthouseNativeReportParser;
import ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.*;
import static ru.adops.app.StoredImportRepository.*;

/** One report-level measurement slot, never a provider authentication or a current coverage claim. */
final class RetainedLighthouseReportInventoryStoredEvaluator {
    static final String RULE="S-07",SOURCE="LIGHTHOUSE_REPORT",KIND="LIGHTHOUSE_REPORT_META";
    static final String ABSENT="OWNER_SELECTED_S07_LIGHTHOUSE_REPORT_REQUIRED",
        STALE="S07_FRESH_LIGHTHOUSE_REPORT_REQUIRED",ORIGIN="S07_OWNER_DECLARED_PROVIDER_ORIGIN_REQUIRED",
        UNMEASURED="S07_MEASURED_DIAGNOSTIC_REQUIRED",POSITIVE="RETAINED_LIGHTHOUSE_REPORT_PROFILE";
    private static final List<String> MISSING=List.of("CRAWLSEO_VITALS_HISTORY","CRAWLSEO_VITALS_SCHEDULE_WORKER",
        "DUPLICATE_REQUEST_COST_RECONCILIATION","EXPECTED_TEMPLATE_URL_DEVICE_INVENTORY","INDEPENDENT_PROVIDER_PROFILE_VERIFICATION",
        "MISSING_SLOT_ACQUISITION_SELECTION");
    private static final DateTimeFormatter UTC=new DateTimeFormatterBuilder().appendInstant(6).toFormatter(Locale.ROOT);
    private static final Instant EARLIEST=Instant.parse("1970-01-01T00:00:00Z"),LATEST=Instant.parse("9999-12-31T23:59:59.999999Z");
    record AuditState(AuditKind auditKind,State state){}
    record ReportMeta(DeclaredOrigin declaredOrigin,String lighthouseVersion,String observedAt,String formFactor,
                      ConfiguredViewport configuredViewport,List<AuditState> auditStates){
        ReportMeta{auditStates=List.copyOf(auditStates);}
    }
    private RetainedLighthouseReportInventoryStoredEvaluator(){}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid retained Lighthouse report profile");}
    static boolean validRef(EvidenceRef ref){return ref!=null&&SOURCE.equals(ref.source())&&KIND.equals(ref.kind())&&ref.importId()!=null&&ref.ordinal()==null;}
    private static SourceSnapshot selected(Plan p){return p.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null);}
    private static boolean eligibleOrigin(DeclaredOrigin x){return x==DeclaredOrigin.OPENSEO_NATIVE_EXPORT||x==DeclaredOrigin.PSI_NATIVE_LHR_EXPORT;}
    private static String reason(SourceSnapshot s){
        if(s==null)return ABSENT;
        var lh=s.lighthouse();LighthouseStoredEvaluator.validateSnapshot(lh);
        if(!StoredImportRepository.lighthouseSnapshot(lh).equals(s))throw invalid();
        if("STALE".equals(lh.freshness()))return STALE;
        if(!eligibleOrigin(lh.declaredOrigin()))return ORIGIN;
        return lh.lighthouseAudits().stream().anyMatch(a->a.state()==State.MEASURED)?POSITIVE:UNMEASURED;
    }
    private static List<String> missing(String reason){
        var m=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT -> m.add("OWNER_SELECTED_LIGHTHOUSE_REPORT");
            case STALE -> m.add("FRESH_LIGHTHOUSE_REPORT");
            case ORIGIN -> m.add("OWNER_DECLARED_OPENSEO_OR_PSI_LIGHTHOUSE_REPORT");
            case UNMEASURED -> m.add("MEASURED_LIGHTHOUSE_DIAGNOSTIC");
            case POSITIVE -> {}
            default -> throw invalid();
        }
        return List.copyOf(m);
    }
    private static Outcome expected(SourceSnapshot s,String reason){
        var refs=POSITIVE.equals(reason)?List.of(new EvidenceRef(SOURCE,s.importId(),KIND,null)):List.<EvidenceRef>of();
        return new Outcome(RULE,"COMPLETED",refs.isEmpty()?"NO_DATA":"PARTIAL",false,List.of(reason),missing(reason),refs,refs.size(),0);
    }
    static Outcome outcome(Plan plan,SourceData data){
        var payload=derive(plan,data);var s=selected(plan);String r=reason(s);
        if((payload!=null)!=POSITIVE.equals(r))throw invalid();
        return expected(s,r);
    }
    static void validateResult(Plan plan,Outcome o,SourceSnapshot s){
        if(!StoredImportEvaluator.REVISION_V37.equals(plan.evaluatorRevision())||!plan.ruleIds().contains(RULE)||
            !Objects.equals(s,selected(plan))||!o.equals(expected(s,reason(s))))throw invalid();
    }
    static ReportMeta derive(Plan plan,SourceData data){
        if(!StoredImportEvaluator.REVISION_V37.equals(plan.evaluatorRevision())||
            !StoredImportEvaluator.lighthouseReportSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var s=selected(plan);
        if(s==null){if(data!=null)throw invalid();return null;}
        if(data==null||!s.equals(data.source()))throw invalid();
        return verify(plan.projectId(),plan.configVersionId(),plan.createdAt(),plan.maxAgeDays(),data);
    }
    /** The Verified type is constructed only by the released full receipt+confirmation verifier.
     * Rebind it to this exact selected scope/instant and independently recheck the two digests. */
    static ReportMeta verify(UUID project,UUID config,Instant planAt,int maxAge,SourceData d){
        try{
            var s=d.source();var v=d.lighthouse();
            if(v==null||d.workspaceId()==null||!SOURCE.equals(s.source())||d.receipt()!=null||
                d.joint()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||
                d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||
                d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.elmoAuditManifest()!=null||
                d.canonryAgentJourney()!=null||d.serpCorpus()!=null)throw invalid();
            var ctx=v.context();var r=v.receipt();var snap=v.snapshot();
            if(!d.workspaceId().equals(ctx.workspaceId())||!Objects.equals(project,ctx.projectId())||!Objects.equals(config,ctx.configVersionId())||
                !Objects.equals(planAt,ctx.plannedAt())||maxAge!=ctx.maxAgeDays()||!s.importId().equals(ctx.selectedImportId())||
                !StoredImportRepository.lighthouseSnapshot(snap).equals(s)||!LighthouseNativeReportParser.normalizedSha(r).equals(s.normalizedSha256())||
                !LighthouseStoredEvaluator.declarationSha(r).equals(s.bindingRevision()))throw invalid();
            if(!POSITIVE.equals(reason(s)))return null;
            var result=new ReportMeta(r.declaredOrigin(),r.sourceVersion(),UTC.format(r.observedAt()),r.formFactor(),r.configuredViewport(),
                r.audits().stream().map(a->new AuditState(a.auditKind(),a.state())).toList());
            validateRow(result);return result;
        }catch(RuntimeException ex){throw invalid();}
    }
    static void validateRow(ReportMeta row){
        try{
            if(row==null||!eligibleOrigin(row.declaredOrigin())||!"12.8.2".equals(row.lighthouseVersion())||
                !Set.of("mobile","desktop").contains(row.formFactor())||row.configuredViewport()==null||
                !in(row.configuredViewport().width())||!in(row.configuredViewport().height())||!in(row.configuredViewport().dprMilli())||
                row.auditStates().size()!=AuditKind.values().length)throw invalid();
            var observed=Instant.parse(row.observedAt());
            if(observed.isBefore(EARLIEST)||observed.isAfter(LATEST)||!UTC.format(observed).equals(row.observedAt()))throw invalid();
            boolean measured=false;
            for(int i=0;i<AuditKind.values().length;i++){
                var a=row.auditStates().get(i);if(a==null||a.auditKind()!=AuditKind.values()[i]||a.state()==null)throw invalid();
                measured|=a.state()==State.MEASURED;
            }
            if(!measured)throw invalid();
        }catch(RuntimeException ex){throw invalid();}
    }
    private static boolean in(int x){return x>=1&&x<=10000;}
}
