package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
import static ru.adops.app.StoredImportRepository.*;

/** S6ak: positive observations in one explicitly selected, owner-declared saved PAGE export.
 * Neither a provider measurement nor an index/traffic/coverage assertion. Actual original preview
 * and confirmation linkage is independently proved by SQL at every acceptance/read boundary. */
final class GscAiPageStoredEvaluator {
    static final String SOURCE="GSC_PAGE_CSV",RULE="S-06",KIND="GSC_AI_PAGE_ROW";
    private static final String TRUST="OWNER_UPLOADED_UNVERIFIED";
    private static final long SAFE=9007199254740991L;
    private static final ZoneId PACIFIC=ZoneId.of("America/Los_Angeles");
    private static final LocalDate AI_START=LocalDate.of(2026,5,18);
    private static final List<String> MISSING=List.of("DAILY_AI_TOTALS","DROPPED_OUT_PAGE_EVIDENCE","INDEPENDENT_GSC_VERIFICATION","INDEX_STATUS_OBSERVATIONS","SCHEDULED_INDEX_MONITORING");
    static final String ABSENT="OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED",INCOMPATIBLE="GSC_AI_PAGE_SCOPE_INCOMPATIBLE",INCOMPLETE="GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE",STALE="FRESH_GSC_AI_PAGE_REPORT_REQUIRED",EMPTY="NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS",POSITIVE="RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS";
    record GscAiPageRow(int pageOrdinal,@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS) Long clicks,@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS) Long impressions,List<String> zeroEncoded,@com.fasterxml.jackson.annotation.JsonFormat(shape=com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING) LocalDate startDate,@com.fasterxml.jackson.annotation.JsonFormat(shape=com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING) LocalDate endDate,@com.fasterxml.jackson.annotation.JsonFormat(shape=com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING) Instant reportEndAt){
        GscAiPageRow{zeroEncoded=List.copyOf(zeroEncoded);}
    }
    private record Projection(int matched,List<GscAiPageRow> rows){}
    private GscAiPageStoredEvaluator(){}

    static Outcome outcome(Plan plan,SourceData data){
        requirePlan(plan);
        if(data==null){if(plan.sources().stream().anyMatch(x->SOURCE.equals(x.source())))throw invalid();return result(ABSENT,null,new Projection(0,List.of()));}
        var projection=project(plan,data);
        var reason=metadataReason(plan,data.source());
        if(reason==null)reason=projection.matched()==0?EMPTY:POSITIVE;
        return result(reason,data.source(),projection);
    }
    /** V35 reuses full original receipt/digest validation without requiring an S06 rule or deriving its verdict. */
    static void verifyOriginal(Plan plan,SourceData data){project(plan,data);}
    static List<GscAiPageRow> derive(Plan plan,SourceData data){requirePlan(plan);return project(plan,data).rows();}
    private static void requirePlan(Plan plan){
        if(!StoredImportEvaluator.aiPageRule(plan.evaluatorRevision(),RULE)||!StoredImportEvaluator.aiPageSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
    }
    static void validateResult(Plan plan,Outcome candidate,SourceSnapshot source){
        requirePlan(plan);
        if(!Objects.equals(source,plan.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null)))throw invalid();
        if(!RULE.equals(candidate.ruleId())||!"COMPLETED".equals(candidate.status())||candidate.complete()||
            candidate.reasonCodes().size()!=1||candidate.witnessGroups()!=null||candidate.jointWitnessGroups()!=null||
            candidate.browserOutcome()!=null||candidate.canonryOutcome()!=null||candidate.serpOutcome()!=null||
            candidate.deliveryOutcome()!=null||candidate.harOutcome()!=null||candidate.trafficOutcome()!=null||
            candidate.readinessOutcome()!=null||candidate.passagesOutcome()!=null||candidate.videoOutcome()!=null||
            candidate.manifestOutcome()!=null||candidate.canonryAgentJourneyOutcome()!=null)throw invalid();
        String reason=metadataReason(plan,source);
        if(reason==null)reason=candidate.matchedEvidenceCount()==0?EMPTY:POSITIVE;
        if(!List.of(reason).equals(candidate.reasonCodes())||!missing(reason).equals(candidate.missingSources()))throw invalid();
        if(!POSITIVE.equals(reason)){
            if(!"NO_DATA".equals(candidate.verdict())||!candidate.evidence().isEmpty()||candidate.matchedEvidenceCount()!=0||candidate.omittedEvidenceCount()!=0)throw invalid();
            return;
        }
        int count=candidate.matchedEvidenceCount();
        if(!"PARTIAL".equals(candidate.verdict())||count<1||count>1000||candidate.evidence().size()!=Math.min(count,100)||candidate.omittedEvidenceCount()!=count-candidate.evidence().size())throw invalid();
        int last=0;
        for(var ref:candidate.evidence()){
            if(!SOURCE.equals(ref.source())||!source.importId().equals(ref.importId())||!KIND.equals(ref.kind())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>1000)throw invalid();
            last=ref.ordinal();
        }
    }
    private static Outcome result(String reason,SourceSnapshot source,Projection projection){
        boolean positive=POSITIVE.equals(reason);
        var refs=positive?projection.rows().stream().map(r->new EvidenceRef(SOURCE,source.importId(),KIND,r.pageOrdinal())).toList():List.<EvidenceRef>of();
        int count=positive?projection.matched():0;
        return new Outcome(RULE,"COMPLETED",positive?"PARTIAL":"NO_DATA",false,List.of(reason),missing(reason),refs,count,count-refs.size());
    }
    private static List<String> missing(String reason){
        var out=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->out.add("OWNER_SELECTED_GSC_PAGE_REPORT");
            case INCOMPATIBLE->out.add("GSC_AI_WEB_PAGE_SCOPE");
            case INCOMPLETE->out.add("COMPLETE_OWNER_DECLARED_GSC_PERIOD");
            case STALE->out.add("FRESH_GSC_AI_PAGE_REPORT");
            case EMPTY->out.add("RETAINED_POSITIVE_GSC_AI_PAGE_ROWS");
            case POSITIVE->{}
            default->throw invalid();
        }
        return List.copyOf(out);
    }
    private static Instant end(LocalDate date){return date.plusDays(1).atStartOfDay(PACIFIC).toInstant();}
    private static String metadataReason(Plan plan,SourceSnapshot s){
        if(s==null)return ABSENT;
        if(!SOURCE.equals(s.source())||s.importId()==null||!plan.configVersionId().equals(s.configVersionId())||
            !"owner-upload-v1".equals(s.sourceVersion())||!"gsc-page-csv-v1".equals(s.normalizerRevision())||!TRUST.equals(s.sourceTrust())||
            s.startDate()==null||s.endDate()==null||s.startDate().isAfter(s.endDate())||s.endDate().isAfter(s.startDate().plusDays(89))||
            s.ownerDeclaredFinal()==null||s.importedAt()==null||s.importedAt().isAfter(plan.createdAt())||plan.maxAgeDays()<1||plan.maxAgeDays()>90||
            !Set.of("OVERALL","GENERATIVE_AI").contains(s.scope())||!Set.of("WEB","IMAGE","VIDEO","NEWS","DISCOVER","GOOGLE_NEWS","WEB_MULTIMODAL").contains(s.searchType())||
            "GENERATIVE_AI".equals(s.scope())&&(!Set.of("WEB","WEB_MULTIMODAL","DISCOVER").contains(s.searchType())||s.startDate().isBefore(AI_START)))throw invalid();
        var reportEnd=end(s.endDate());
        Instant observed=reportEnd.isAfter(s.importedAt())?null:reportEnd;
        String basis=observed==null?"UNKNOWN":"OWNER_DECLARED_REPORT_END";
        String freshness=observed==null?"UNKNOWN":observed.isBefore(plan.createdAt().minusSeconds(plan.maxAgeDays()*86400L))?"STALE":"FRESH";
        if(!Objects.equals(observed,s.observationAt())||!basis.equals(s.ageBasis())||!freshness.equals(s.freshness()))throw invalid();
        if(!"GENERATIVE_AI".equals(s.scope())||!"WEB".equals(s.searchType()))return INCOMPATIBLE;
        if(!s.ownerDeclaredFinal()||!s.endDate().isBefore(plan.createdAt().atZone(PACIFIC).toLocalDate())||reportEnd.isAfter(s.importedAt())||reportEnd.isAfter(plan.createdAt()))return INCOMPLETE;
        return "FRESH".equals(freshness)?null:STALE;
    }
    private static Projection project(Plan plan,SourceData data){
        try{return projectVerified(plan,data);}catch(RuntimeException malformed){throw invalid();}
    }
    private static Projection projectVerified(Plan plan,SourceData data){
        if(data==null||data.workspaceId()==null||data.receipt()==null||!plan.sources().contains(data.source())||
            data.joint()!=null||data.lighthouse()!=null||data.ga4AiReferral()!=null||data.browserComparison()!=null||data.canonryPageFinding()!=null||
            data.serpAdvanced()!=null||data.lighthouseDelivery()!=null||data.harImageResponse()!=null||data.canonryTrafficEvents()!=null||
            data.elmoAgentReadiness()!=null||data.elmoArticlePassages()!=null||data.harVideoResponse()!=null||data.elmoAuditManifest()!=null||
            data.canonryAgentJourney()!=null||data.serpCorpus()!=null)throw invalid();
        var s=data.source();var q=data.receipt();
        String reason=metadataReason(plan,s);
        exact(q,"workspaceId","projectId","configVersionId","importId","revision","sourceTrust","declared","rawFileSha256","rawFileBytes","normalizedSha256","parsedAt","coverage","returnedRows","rows","populationCoverageKnown","authorizesMetricPass");
        if(!data.workspaceId().toString().equals(str(q,"workspaceId"))||!plan.projectId().toString().equals(str(q,"projectId"))||!plan.configVersionId().toString().equals(str(q,"configVersionId"))||
            !UUID.fromString(str(q,"importId")).toString().equals(str(q,"importId"))||!s.normalizerRevision().equals(str(q,"revision"))||
            !TRUST.equals(str(q,"sourceTrust"))||!"OWNER_EXPORTED_TOP_ROWS_UNKNOWN".equals(str(q,"coverage"))||!isFalse(q,"populationCoverageKnown")||!isFalse(q,"authorizesMetricPass")||
            !sha(q,"normalizedSha256").equals(s.normalizedSha256())||s.bindingRevision()==null||!s.bindingRevision().matches("[0-9a-f]{64}")||s.expectedDomain()==null||s.expectedDomain().isEmpty())throw invalid();
        sha(q,"rawFileSha256");integer(q,"rawFileBytes",1,1048576);
        int returned=integer(q,"returnedRows",0,1000);
        String stamp=str(q,"parsedAt");
        if(!stamp.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(\\.[0-9]{1,9})?Z"))throw invalid();
        var parsed=Instant.parse(stamp);
        // Preview time and actual guard instant are internal to the full SQL source proof.
        // Do not guess a post-validation 2-minute cutoff or import expiry bound here.
        if(parsed.isAfter(s.importedAt()))throw invalid();
        LocalDate parsedDay=parsed.atZone(PACIFIC).toLocalDate();
        LocalDate earliest=parsedDay.isAfter(s.endDate())?parsedDay:s.endDate();
        // The authoritative preview-day upper bound is checked by SQL; terminal import is
        // only a necessary upper bound here because the public snapshot omits preview time.
        if(earliest.isAfter(s.importedAt().atZone(PACIFIC).toLocalDate())||s.startDate().isBefore(earliest.minusMonths(16)))throw invalid();
        var m=q.get("declared");
        exact(m,"propertyKind","sitePropertySha256","startDate","endDate","timezone","searchType","scope","ownerDeclaredFinal","countryEquals","deviceEquals","pageEqualsSha256","confirmOnlyDeclaredFilters","locale","delimiter","decimal","ctrFormat","mapping");
        if(!Set.of("DOMAIN","URL_PREFIX").contains(str(m,"propertyKind"))||!sha(m,"sitePropertySha256").equals(s.propertySha256())||
            !s.startDate().equals(date(m,"startDate"))||!s.endDate().equals(date(m,"endDate"))||!"America/Los_Angeles".equals(str(m,"timezone"))||
            !s.searchType().equals(str(m,"searchType"))||!s.scope().equals(str(m,"scope"))||!m.get("ownerDeclaredFinal").isBoolean()||s.ownerDeclaredFinal()!=m.get("ownerDeclaredFinal").booleanValue()||
            !m.get("confirmOnlyDeclaredFilters").isBoolean()||!m.get("confirmOnlyDeclaredFilters").booleanValue()||
            !Set.of("EN","RU","OTHER").contains(str(m,"locale"))||!Set.of("COMMA","SEMICOLON").contains(str(m,"delimiter"))||!Set.of("DOT","COMMA").contains(str(m,"decimal"))||
            !Set.of("PERCENT_SUFFIX","FRACTION").contains(str(m,"ctrFormat")))throw invalid();
        if(!m.get("countryEquals").isNull()&&!str(m,"countryEquals").matches("[A-Z]{3}")||
            !m.get("deviceEquals").isNull()&&!Set.of("DESKTOP","MOBILE","TABLET").contains(str(m,"deviceEquals")))throw invalid();
        String pageFilter=m.get("pageEqualsSha256").isNull()?null:sha(m,"pageEqualsSha256");
        if("DOMAIN".equals(str(m,"propertyKind"))&&!digestBytes(("sc-domain:"+s.expectedDomain()).getBytes(StandardCharsets.UTF_8)).equals(s.propertySha256()))throw invalid();
        int columns="GENERATIVE_AI".equals(s.scope())||Set.of("DISCOVER","GOOGLE_NEWS").contains(s.searchType())?4:5;
        var mapping=m.get("mapping");exact(mapping,"page","clicks","impressions","ctr","position");
        var indices=new HashSet<Integer>();
        for(String k:List.of("page","clicks","impressions","ctr","position")){
            if(columns==4&&"position".equals(k)){if(!mapping.get(k).isNull())throw invalid();}
            else if(!indices.add(integer(mapping,k,0,columns-1)))throw invalid();
        }
        if(!q.get("rows").isArray()||q.get("rows").size()!=returned)throw invalid();
        var hashBytes=new ByteArrayOutputStream();
        try(var digest=new DataOutputStream(hashBytes)){
            for(String k:List.of("revision","sourceTrust","workspaceId","projectId","configVersionId"))write(digest,txt(q,k));
            write(digest,s.expectedDomain());write(digest,txt(q,"rawFileSha256"));
            for(String k:List.of("propertyKind","sitePropertySha256","startDate","endDate","timezone","searchType","scope","ownerDeclaredFinal","countryEquals","deviceEquals","pageEqualsSha256","confirmOnlyDeclaredFilters","locale","delimiter","decimal","ctrFormat"))write(digest,txt(m,k));
            for(String k:List.of("page","clicks","impressions","ctr","position"))write(digest,txt(mapping,k));
            write(digest,Integer.toString(returned));
            var rows=new ArrayList<GscAiPageRow>();var urls=new HashSet<String>();int ordinal=0,matched=0;
            for(var row:q.get("rows")){
                exact(row,"ordinal","urlSha256","clicks","impressions","ctr","position","zeroEncoded");
                if(integer(row,"ordinal",1,1000)!=++ordinal)throw invalid();
                String url=sha(row,"urlSha256");if(!urls.add(url)||pageFilter!=null&&!pageFilter.equals(url))throw invalid();
                Long clicks=positive(row,"clicks"),impressions=positive(row,"impressions");
                BigDecimal ctr=metric(row,"ctr",BigDecimal.ZERO,BigDecimal.ONE,10,false);
                BigDecimal position=metric(row,"position",BigDecimal.ONE,BigDecimal.valueOf(1000000),8,true);
                var markers=row.get("zeroEncoded");if(!markers.isArray()||markers.size()>4)throw invalid();
                var zero=new HashSet<String>();var ordered=new ArrayList<String>();
                for(var mark:markers){
                    if(!mark.isTextual()||!Set.of("CLICKS","IMPRESSIONS","CTR","POSITION").contains(mark.textValue())||!zero.add(mark.textValue())||
                        !row.get(mark.textValue().toLowerCase(Locale.ROOT)).isNull())throw invalid();
                    ordered.add(mark.textValue());
                }
                if(columns==4&&(position!=null||zero.contains("POSITION"))||clicks!=null&&impressions!=null&&clicks>impressions||
                    clicks!=null&&zero.contains("IMPRESSIONS")||ctr!=null&&(zero.contains("CLICKS")||zero.contains("IMPRESSIONS")))throw invalid();
                write(digest,Integer.toString(ordinal));write(digest,url);write(digest,txt(row,"clicks"));write(digest,txt(row,"impressions"));
                write(digest,ctr==null?null:ctr.stripTrailingZeros().toPlainString());write(digest,position==null?null:position.stripTrailingZeros().toPlainString());
                write(digest,Integer.toString(ordered.size()));for(var z:ordered)write(digest,z);
                if(reason==null&&(clicks!=null||impressions!=null)){
                    matched++;
                    if(rows.size()<100)rows.add(new GscAiPageRow(ordinal,clicks,impressions,List.of("CLICKS","IMPRESSIONS").stream().filter(zero::contains).toList(),s.startDate(),s.endDate(),end(s.endDate())));
                }
            }
            if(!digestBytes(hashBytes.toByteArray()).equals(s.normalizedSha256()))throw invalid();
            return new Projection(matched,List.copyOf(rows));
        }catch(IOException e){throw invalid();}
    }

    static GscAiPageRow parseRow(JsonNode row){try{return parseWireRow(row);}catch(RuntimeException malformed){throw invalid();}}
    private static GscAiPageRow parseWireRow(JsonNode row){
        exact(row,"pageOrdinal","clicks","impressions","zeroEncoded","startDate","endDate","reportEndAt");
        int ordinal=integer(row,"pageOrdinal",1,1000);Long clicks=positive(row,"clicks"),impressions=positive(row,"impressions");
        var markers=row.get("zeroEncoded");if(!markers.isArray()||markers.size()>2)throw invalid();
        var zero=new ArrayList<String>();for(var marker:markers){if(!marker.isTextual())throw invalid();zero.add(marker.textValue());}
        LocalDate start=date(row,"startDate"),finish=date(row,"endDate");String stamp=str(row,"reportEndAt");
        Instant instant=Instant.parse(stamp);if(!instant.toString().equals(stamp))throw invalid();
        var typed=new GscAiPageRow(ordinal,clicks,impressions,zero,start,finish,instant);validateRow(typed);return typed;
    }
    static void validateRow(GscAiPageRow row){
        if(row==null||row.pageOrdinal()<1||row.pageOrdinal()>1000||
            row.clicks()==null&&row.impressions()==null||row.clicks()!=null&&(row.clicks()<1||row.clicks()>SAFE)||row.impressions()!=null&&(row.impressions()<1||row.impressions()>SAFE)||
            row.clicks()!=null&&row.impressions()!=null&&row.clicks()>row.impressions()||
            row.zeroEncoded()==null||!Set.of(List.of(),List.of("CLICKS"),List.of("IMPRESSIONS"),List.of("CLICKS","IMPRESSIONS")).contains(row.zeroEncoded())||
            row.clicks()!=null&&(row.zeroEncoded().contains("CLICKS")||row.zeroEncoded().contains("IMPRESSIONS"))||
            row.impressions()!=null&&row.zeroEncoded().contains("IMPRESSIONS")||
            row.startDate()==null||row.endDate()==null||row.startDate().isBefore(AI_START)||row.startDate().isAfter(row.endDate())||row.endDate().isAfter(row.startDate().plusDays(89))||
            !end(row.endDate()).equals(row.reportEndAt()))throw invalid();
    }
    private static void exact(JsonNode n,String...keys){if(n==null||!n.isObject()||n.size()!=keys.length)throw invalid();for(var k:keys)if(!n.has(k))throw invalid();}
    private static String str(JsonNode n,String k){var v=n.get(k);if(v==null||!v.isTextual())throw invalid();return v.textValue();}
    private static String txt(JsonNode n,String k){var v=n.get(k);if(v==null)throw invalid();return v.isNull()?null:v.asText();}
    private static String sha(JsonNode n,String k){var s=str(n,k);if(!s.matches("[0-9a-f]{64}"))throw invalid();return s;}
    private static boolean isFalse(JsonNode n,String k){return n.get(k).isBoolean()&&!n.get(k).booleanValue();}
    private static LocalDate date(JsonNode n,String k){var s=str(n,k);if(!s.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))throw invalid();var d=LocalDate.parse(s);if(!d.toString().equals(s))throw invalid();return d;}
    private static int integer(JsonNode n,String k,int min,int max){var x=n.get(k);if(x==null||!x.isIntegralNumber()||!x.canConvertToInt()||x.intValue()<min||x.intValue()>max)throw invalid();return x.intValue();}
    private static Long positive(JsonNode n,String k){var x=n.get(k);if(x==null)throw invalid();if(x.isNull())return null;if(!x.isIntegralNumber()||!x.canConvertToLong()||x.longValue()<1||x.longValue()>SAFE)throw invalid();return x.longValue();}
    private static BigDecimal metric(JsonNode n,String k,BigDecimal min,BigDecimal max,int scale,boolean inclusive){var x=n.get(k);if(x.isNull())return null;if(!x.isNumber())throw invalid();var a=x.decimalValue();if(a.compareTo(min)<(inclusive?0:1)||a.compareTo(max)>0||a.scale()>scale)throw invalid();return a;}
    private static void write(DataOutputStream out,String value)throws IOException{if(value==null){out.writeInt(-1);return;}var b=value.getBytes(StandardCharsets.UTF_8);out.writeInt(b.length);out.write(b);}
    private static String digestBytes(byte[] bytes){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid stored GSC AI PAGE source");}
}
