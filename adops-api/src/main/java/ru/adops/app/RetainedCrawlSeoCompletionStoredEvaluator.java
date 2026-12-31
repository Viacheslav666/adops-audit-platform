package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.*;
import static ru.adops.app.StoredImportRepository.*;

/** Historical CrawlSEO completion metadata only. SQL independently proves the entire
 * immutable V011 original, including its scope, lifecycle graph and canonical digest. */
final class RetainedCrawlSeoCompletionStoredEvaluator {
    static final String RULE="S-17",SOURCE="CRAWLSEO",KIND="CRAWLSEO_COMPLETION";
    static final String ABSENT="OWNER_SELECTED_CRAWLSEO_IMPORT_REQUIRED",STALE="S17_FRESH_CRAWLSEO_REQUIRED",POSITIVE="RETAINED_CRAWLSEO_COMPLETION";
    private static final List<String> MISSING=List.of("ALERT_CONFIGURATION_VERIFICATION","ALERT_DELIVERY_TEST",
        "ALERT_DEDUPLICATION_VERIFICATION","ALERT_SIGNATURE_OR_SMTP_TEST","CRAWL_SCHEDULE_RECONCILIATION","LIST_CRAWLS_VERIFICATION");
    private static final DateTimeFormatter UTC=new DateTimeFormatterBuilder().appendInstant(6).toFormatter(Locale.ROOT);
    private static final Set<String> SEVERITIES=Set.of("CRITICAL","WARNING","INFO");
    private static final Set<String> TYPES=Set.of("BROKEN_LINK","REDIRECT","MISSING_TITLE","MISSING_DESCRIPTION","DUPLICATE_TITLE","DUPLICATE_DESCRIPTION","MISSING_H1","MULTIPLE_H1","MISSING_ALT","MISSING_CANONICAL","MISSING_ROBOTS","MISSING_SITEMAP","MISSING_SCHEMA","SLOW_PAGE","MIXED_CONTENT","LARGE_PAGE","LLMS_TXT_INVALID","LLMS_TXT_INCOMPLETE","LLMS_FULL_DUPLICATE");
    record CrawlSeoCompletion(String crawlStartedAt,String crawlFinishedAt,String durationSeconds,int pagesFound){}
    private RetainedCrawlSeoCompletionStoredEvaluator(){}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid retained CrawlSEO completion");}
    static boolean validRef(EvidenceRef ref){return ref!=null&&SOURCE.equals(ref.source())&&KIND.equals(ref.kind())&&ref.importId()!=null&&ref.ordinal()==null;}
    private static SourceSnapshot selected(Plan p){return p.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null);}
    private static List<String> missing(String reason){
        var m=new TreeSet<>(MISSING);
        if(ABSENT.equals(reason))m.add("OWNER_SELECTED_CRAWLSEO_IMPORT");
        else if(STALE.equals(reason))m.add("FRESH_CRAWLSEO_COMPLETION");
        else if(!POSITIVE.equals(reason))throw invalid();
        return List.copyOf(m);
    }
    private static Outcome expected(SourceSnapshot s,String reason){
        var refs=POSITIVE.equals(reason)?List.of(new EvidenceRef(SOURCE,s.importId(),KIND,null)):List.<EvidenceRef>of();
        return new Outcome(RULE,"COMPLETED",refs.isEmpty()?"NO_DATA":"PARTIAL",false,List.of(reason),missing(reason),refs,refs.size(),0);
    }
    static Outcome outcome(Plan plan,SourceData data){
        var payload=derive(plan,data);var s=selected(plan);
        return expected(s,s==null?ABSENT:payload==null?STALE:POSITIVE);
    }
    static void validateResult(Plan plan,Outcome o,SourceSnapshot s){
        String reason=s==null?ABSENT:"FRESH".equals(s.freshness())?POSITIVE:STALE;
        if(!StoredImportEvaluator.REVISION_V36.equals(plan.evaluatorRevision())||!plan.ruleIds().contains(RULE)||
            !Objects.equals(s,selected(plan))||!o.equals(expected(s,reason)))throw invalid();
    }
    static CrawlSeoCompletion derive(Plan plan,SourceData data){
        if(!StoredImportEvaluator.REVISION_V36.equals(plan.evaluatorRevision())||
            !StoredImportEvaluator.crawlSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var s=selected(plan);
        if(s==null){if(data!=null)throw invalid();return null;}
        if(data==null||!s.equals(data.source()))throw invalid();
        return verify(plan.projectId(),plan.configVersionId(),plan.createdAt(),plan.maxAgeDays(),data);
    }
    /** Also used at the strict plan-source boundary before the frozen plan is assembled. */
    static CrawlSeoCompletion verify(UUID project,UUID config,Instant planAt,int maxAge,SourceData d){
        try{
            var s=d.source();var r=d.receipt();
            if(!SOURCE.equals(s.source())||d.workspaceId()==null||project==null||!Objects.equals(config,s.configVersionId())||
                !hex(s.normalizedSha256())||!hex(s.bindingRevision())||!"v0.4.0".equals(s.sourceVersion())||!"crawlseo-issues-v1".equals(s.normalizerRevision())||
                !"CRAWL_FINISHED".equals(s.ageBasis())||s.importId()==null||s.importedAt()==null||s.observationAt()==null&&s.crawlSeoWire()==null||
                maxAge<1||maxAge>90||planAt==null||s.importedAt().isAfter(planAt))throw invalid();
            if(d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||
                d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||
                d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.elmoAuditManifest()!=null||d.canonryAgentJourney()!=null||d.serpCorpus()!=null)throw invalid();
            JsonNode wire=s.crawlSeoWire();
            if(wire!=null){
                exact(wire,"source","importId","configVersionId","sourceVersion","normalizerRevision","bindingRevision","normalizedSha256","importedAt","observationAt","ageBasis","freshness");
                if(!SOURCE.equals(string(wire,"source"))||!s.importId().equals(uuid(wire,"importId"))||!s.configVersionId().equals(uuid(wire,"configVersionId"))||
                    !s.sourceVersion().equals(string(wire,"sourceVersion"))||!s.normalizerRevision().equals(string(wire,"normalizerRevision"))||
                    !s.bindingRevision().equals(string(wire,"bindingRevision"))||!s.normalizedSha256().equals(string(wire,"normalizedSha256"))||
                    !UTC.format(s.importedAt()).equals(string(wire,"importedAt"))||!s.ageBasis().equals(string(wire,"ageBasis"))||!s.freshness().equals(string(wire,"freshness")))throw invalid();
            }
            exact(r,"workspaceId","projectId","importId","intentId","attempt","connectorId","bindingSha256","siteId","crawlId","sourceVersion","normalizerRevision",
                "fetchedEpoch","crawlStartedEpoch","crawlFinishedEpoch","pagesFound","providerIssuesFound","healthScore","visibleTotal","bySeverity",
                "noindexPages","noindexWarning","requestedLimit","coverage","issues","rawResponseSha256","rawResponseBytes","authorizesMetricPass");
            if(!d.workspaceId().equals(uuid(r,"workspaceId"))||!project.equals(uuid(r,"projectId"))||!s.importId().equals(uuid(r,"importId"))||
                uuid(r,"intentId")==null||uuid(r,"connectorId")==null||integer(r,"attempt")!=1||integer(r,"requestedLimit")!=500||
                !s.bindingRevision().equals(string(r,"bindingSha256"))||!s.sourceVersion().equals(string(r,"sourceVersion"))||
                !s.normalizerRevision().equals(string(r,"normalizerRevision"))||!string(r,"siteId").matches("[A-Za-z0-9_-]{1,128}")||
                !string(r,"crawlId").matches("[A-Za-z0-9_-]{1,128}")||"latest".equalsIgnoreCase(string(r,"crawlId"))||
                !hex(string(r,"rawResponseSha256"))||integer(r,"rawResponseBytes")<1||integer(r,"rawResponseBytes")>1048576||
                !r.get("authorizesMetricPass").isBoolean()||r.get("authorizesMetricPass").booleanValue())throw invalid();
            var start=epoch(r,"crawlStartedEpoch");var finish=epoch(r,"crawlFinishedEpoch");var fetch=epoch(r,"fetchedEpoch");
            Instant st=instant(start),en=instant(finish),ft=instant(fetch);
            if(start.compareTo(finish)>0||finish.compareTo(fetch)>0||ft.isAfter(s.importedAt())||en.isAfter(planAt)||s.importedAt().getNano()%1000!=0)throw invalid();
            // The old PG snapshot uses YYYY (year-of-era) even for an ancient BC finish.
            // Match that representation for stale data, but use the actual retained epoch for freshness.
            if(wire!=null){
                var old=en.atOffset(ZoneOffset.UTC);
                String label=String.format(Locale.ROOT,"%04d-%02d-%02dT%02d:%02d:%02d.%06dZ",old.getYear()<=0?1-old.getYear():old.getYear(),
                    old.getMonthValue(),old.getDayOfMonth(),old.getHour(),old.getMinute(),old.getSecond(),old.getNano()/1000);
                if(!label.equals(string(wire,"observationAt")))throw invalid();
            }else{
                Instant displayed=en;
                if(en.atOffset(ZoneOffset.UTC).getYear()<=0){
                    var old=en.atOffset(ZoneOffset.UTC);
                    displayed=old.withYear(1-old.getYear()).toInstant();
                }
                if(!s.observationAt().equals(displayed))throw invalid();
            }
            boolean fresh=!en.isBefore(planAt.minusSeconds(maxAge*86400L));
            if(!s.freshness().equals(fresh?"FRESH":"STALE"))throw invalid();
            int pages=integer(r,"pagesFound");integer(r,"providerIssuesFound");
            int visible=integer(r,"visibleTotal"),noindex=integer(r,"noindexPages");
            if(!r.get("healthScore").isNull()&&integer(r,"healthScore")>100)throw invalid();
            var by=r.get("bySeverity");exact(by,"CRITICAL","WARNING","INFO");
            long sum=0;var listed=new HashMap<String,Integer>();for(var sev:SEVERITIES){sum+=integer(by,sev);listed.put(sev,0);}
            var issues=r.get("issues");if(sum!=visible||!issues.isArray()||issues.size()>Math.min(500,visible))throw invalid();
            for(var issue:issues){exact(issue,"severity","type","urlSha256","sameDomain");
                String sev=string(issue,"severity");
                if(!SEVERITIES.contains(sev)||!TYPES.contains(string(issue,"type"))||!hex(string(issue,"urlSha256"))||!issue.get("sameDomain").isBoolean())throw invalid();
                listed.merge(sev,1,Integer::sum);
            }
            var warning=r.get("noindexWarning");if(!warning.isNull()){
                exact(warning,"noindexPages","fetchedPages");long n=integer(warning,"noindexPages"),f=integer(warning,"fetchedPages");
                if(f<1||n>f||n>noindex||n*5<f*4)throw invalid();
            }
            boolean inconsistent=issues.size()!=Math.min(500,visible)||SEVERITIES.stream().anyMatch(k->listed.get(k)>integer(by,k));
            String coverage=inconsistent?"PARTIAL_INCONSISTENT_COUNTS":visible>issues.size()?"PARTIAL_LIMIT":"COMPLETE_VISIBLE_ISSUE_LIST";
            if(!coverage.equals(string(r,"coverage")))throw invalid();
            if(!fresh)return null;
            if(!en.equals(s.observationAt()))throw invalid();
            var result=new CrawlSeoCompletion(UTC.format(st),UTC.format(en),finish.subtract(start).setScale(6,RoundingMode.UNNECESSARY).toPlainString(),pages);
            validateRow(result);return result;
        }catch(RuntimeException ex){throw invalid();}
    }
    static void validateRow(CrawlSeoCompletion row){
        try{
            if(row==null||row.pagesFound()<0||row.durationSeconds()==null||!row.durationSeconds().matches("(0|[1-9][0-9]*)\\.[0-9]{6}"))throw invalid();
            var start=Instant.parse(row.crawlStartedAt());var finish=Instant.parse(row.crawlFinishedAt());
            if(!UTC.format(start).equals(row.crawlStartedAt())||!UTC.format(finish).equals(row.crawlFinishedAt())||
                finish.isBefore(start)||!seconds(finish).subtract(seconds(start)).setScale(6,RoundingMode.UNNECESSARY).toPlainString().equals(row.durationSeconds()))throw invalid();
        }catch(RuntimeException ex){throw invalid();}
    }
    private static BigDecimal seconds(Instant x){return BigDecimal.valueOf(x.getEpochSecond()).add(BigDecimal.valueOf(x.getNano(),9));}
    private static Instant instant(BigDecimal x){
        var floor=x.setScale(0,RoundingMode.FLOOR);
        return Instant.ofEpochSecond(floor.longValueExact(),x.subtract(floor).movePointRight(9).longValueExact());
    }
    private static BigDecimal epoch(JsonNode r,String k){var n=r.get(k);if(n==null||!n.isNumber())throw invalid();return n.decimalValue().setScale(6,RoundingMode.UNNECESSARY);}
    private static int integer(JsonNode r,String k){var n=r.get(k);if(n==null||!n.isIntegralNumber()||!n.canConvertToInt()||n.intValue()<0)throw invalid();return n.intValue();}
    private static UUID uuid(JsonNode r,String k){String s=string(r,k);var id=UUID.fromString(s);if(!id.toString().equals(s))throw invalid();return id;}
    private static boolean hex(String s){return s!=null&&s.matches("[0-9a-f]{64}");}
    private static String string(JsonNode r,String k){var n=r.get(k);if(n==null||!n.isTextual())throw invalid();return n.textValue();}
    private static void exact(JsonNode r,String... keys){if(r==null||!r.isObject()||r.size()!=keys.length)throw invalid();for(String k:keys)if(!r.has(k))throw invalid();}
}
