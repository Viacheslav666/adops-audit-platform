package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static ru.adops.app.StoredImportRepository.*;

/** F09: only paired, literal-hash retained observations. SQL independently proves originals
 * (including V015's actual request/event/response graph and native JSONB digest). */
final class RetainedF09PagePairStoredEvaluator {
    static final String RULE="F-09",PAGE_SOURCE="GSC_PAGE_CSV",OPEN_SOURCE="OPENSEO";
    static final String GSC_KIND="GSC_F09_PAGE_ROW",OPEN_KIND="OPENSEO_F09_PAGE_ROW";
    static final String ABSENT="OWNER_SELECTED_F09_SOURCES_REQUIRED",INCOMPATIBLE="F09_GSC_SCOPE_INCOMPATIBLE",INCOMPLETE="F09_GSC_PERIOD_NOT_DECLARED_COMPLETE",STALE="F09_FRESH_SOURCES_REQUIRED",EMPTY="NO_RETAINED_F09_PAGE_PAIR",POSITIVE="RETAINED_F09_PAGE_PAIRS";
    static final int CAP=50;
    private static final long SAFE=9007199254740991L;
    private static final ZoneId PACIFIC=ZoneId.of("America/Los_Angeles");
    private static final List<String> MISSING=List.of("CONTENT_GAP_INSPECTION","CONTROLLED_PERIOD_COMPARISON","GA4_ORGANIC_LANDING_KEY_EVENTS","INDEPENDENT_GSC_VERIFICATION","INTENT_ALIGNMENT_EVIDENCE","LIVE_INTEGRATION_VERIFICATION","URL_VARIANT_REVIEW");
    record GscF09PageRow(int pageOrdinal,int openSeoPageOrdinal,long impressions,@JsonInclude(JsonInclude.Include.ALWAYS) Long clicks,boolean clicksZeroEncoded,BigDecimal position,@JsonFormat(shape=JsonFormat.Shape.STRING) LocalDate startDate,@JsonFormat(shape=JsonFormat.Shape.STRING) LocalDate endDate,@JsonFormat(shape=JsonFormat.Shape.STRING) Instant reportEndAt){}
    record OpenSeoF09PageRow(int pageOrdinal,int gscPageOrdinal,int statusCode,String fetchClass,boolean sameDomain,boolean providerReportedIndexable,@JsonFormat(shape=JsonFormat.Shape.STRING) Instant auditCompletedAt){}
    record Pair(GscF09PageRow gscF09PageRow,OpenSeoF09PageRow openSeoF09PageRow){}
    record Projection(int matched,List<Pair> rows){Projection{rows=List.copyOf(rows);}}
    private record OpenRow(int ordinal,boolean eligible){}
    private RetainedF09PagePairStoredEvaluator(){}
    static boolean isKind(String k){return GSC_KIND.equals(k)||OPEN_KIND.equals(k);}
    static boolean validRef(EvidenceRef r){return r.ordinal()!=null&&r.ordinal()>0&&(GSC_KIND.equals(r.kind())&&PAGE_SOURCE.equals(r.source())&&r.ordinal()<=1000||OPEN_KIND.equals(r.kind())&&OPEN_SOURCE.equals(r.source())&&r.ordinal()<=500);}
    private static void requirePlan(Plan p){
        if(!StoredImportEvaluator.f09Rule(p.evaluatorRevision(),RULE)||!p.ruleIds().contains(RULE)||
            !StoredImportEvaluator.f09SelectionsAllowed(p.ruleIds(),p.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
    }
    private static SourceSnapshot selected(Plan p,String source){return p.sources().stream().filter(x->source.equals(x.source())).findFirst().orElse(null);}
    private static Instant end(LocalDate d){return d.plusDays(1).atStartOfDay(PACIFIC).toInstant();}
    private static String metadataReason(Plan p,SourceSnapshot page,SourceSnapshot open){
        if(page==null||open==null)return ABSENT;
        if(!"WEB".equals(page.searchType())||!"OVERALL".equals(page.scope()))return INCOMPATIBLE;
        if(!Boolean.TRUE.equals(page.ownerDeclaredFinal())||!page.endDate().isBefore(p.createdAt().atZone(PACIFIC).toLocalDate())||
            end(page.endDate()).isAfter(page.importedAt())||end(page.endDate()).isAfter(p.createdAt()))return INCOMPLETE;
        if(!"FRESH".equals(page.freshness())||!"FRESH".equals(open.freshness()))return STALE;
        return null;
    }
    private static List<String> missing(String reason,SourceSnapshot page,SourceSnapshot open){
        var m=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->{if(page==null)m.add("OWNER_SELECTED_GSC_PAGE_REPORT");if(open==null)m.add("OWNER_SELECTED_OPENSEO_AUDIT");}
            case INCOMPATIBLE->m.add("GSC_WEB_OVERALL_PAGE_SCOPE");
            case INCOMPLETE->m.add("COMPLETE_OWNER_DECLARED_GSC_PERIOD");
            case STALE->{if(!"FRESH".equals(page.freshness()))m.add("FRESH_GSC_PAGE_REPORT");if(!"FRESH".equals(open.freshness()))m.add("FRESH_OPENSEO_AUDIT");}
            case EMPTY->m.add("RETAINED_F09_PAGE_PAIRS");
            case POSITIVE->{}
            default->throw invalid();
        }
        return List.copyOf(m);
    }
    static Outcome outcome(Plan plan,SourceData page,SourceData open){
        var projection=derive(plan,page,open);
        var ps=selected(plan,PAGE_SOURCE);var os=selected(plan,OPEN_SOURCE);
        String reason=metadataReason(plan,ps,os);
        if(reason==null)reason=projection.matched()==0?EMPTY:POSITIVE;
        var refs=new ArrayList<EvidenceRef>();
        for(var pair:projection.rows()){
            refs.add(new EvidenceRef(PAGE_SOURCE,ps.importId(),GSC_KIND,pair.gscF09PageRow().pageOrdinal()));
            refs.add(new EvidenceRef(OPEN_SOURCE,os.importId(),OPEN_KIND,pair.openSeoF09PageRow().pageOrdinal()));
        }
        return new Outcome(RULE,"COMPLETED",POSITIVE.equals(reason)?"PARTIAL":"NO_DATA",false,List.of(reason),missing(reason,ps,os),List.copyOf(refs),2*projection.matched(),2*projection.matched()-refs.size());
    }
    static Projection derive(Plan plan,SourceData page,SourceData open){
        try{
            requirePlan(plan);var ps=selected(plan,PAGE_SOURCE);var os=selected(plan,OPEN_SOURCE);
            if(!Objects.equals(ps,page==null?null:page.source())||!Objects.equals(os,open==null?null:open.source())||
               page!=null&&open!=null&&!Objects.equals(page.workspaceId(),open.workspaceId()))throw invalid();
            if(page!=null)GscAiPageStoredEvaluator.verifyOriginal(plan,page);
            Map<String,List<OpenRow>> byHash=open==null?Map.of():verifyOpen(plan,open);
            if(metadataReason(plan,ps,os)!=null)return new Projection(0,List.of());
            int matched=0;var rows=new ArrayList<Pair>();
            for(var row:page.receipt().get("rows")){
                var impression=positive(row,"impressions");var posN=row.get("position");
                if(impression==null||posN.isNull())continue;
                BigDecimal pos=posN.decimalValue();
                if(pos.compareTo(BigDecimal.valueOf(4))<0||pos.compareTo(BigDecimal.valueOf(20))>0)continue;
                var candidates=byHash.get(sha(row,"urlSha256"));
                if(candidates==null||candidates.size()!=1||!candidates.getFirst().eligible())continue;
                matched++;
                if(rows.size()>=CAP)continue;
                int gsc=count(row,"ordinal",false);int op=candidates.getFirst().ordinal();
                boolean zero=false;for(var item:row.get("zeroEncoded"))if("CLICKS".equals(item.textValue()))zero=true;
                var g=new GscF09PageRow(gsc,op,impression,positive(row,"clicks"),zero,pos,ps.startDate(),ps.endDate(),end(ps.endDate()));
                var o=new OpenSeoF09PageRow(op,gsc,200,"OK",true,true,os.observationAt());
                validateGscRow(g);validateOpenRow(o);rows.add(new Pair(g,o));
            }
            return new Projection(matched,rows);
        }catch(RuntimeException malformed){throw invalid();}
    }
    static void validateResult(Plan p,Outcome c,SourceSnapshot page,SourceSnapshot open){
        requirePlan(p);
        if(!Objects.equals(page,selected(p,PAGE_SOURCE))||!Objects.equals(open,selected(p,OPEN_SOURCE))||
            !RULE.equals(c.ruleId())||!"COMPLETED".equals(c.status())||c.complete()||c.reasonCodes().size()!=1||
            c.witnessGroups()!=null||c.jointWitnessGroups()!=null||c.browserOutcome()!=null||c.canonryOutcome()!=null||c.serpOutcome()!=null||
            c.deliveryOutcome()!=null||c.harOutcome()!=null||c.trafficOutcome()!=null||c.readinessOutcome()!=null||c.passagesOutcome()!=null||
            c.videoOutcome()!=null||c.manifestOutcome()!=null||c.canonryAgentJourneyOutcome()!=null)throw invalid();
        String reason=metadataReason(p,page,open);
        if(reason==null)reason=c.matchedEvidenceCount()==0?EMPTY:POSITIVE;
        if(!List.of(reason).equals(c.reasonCodes())||!missing(reason,page,open).equals(c.missingSources()))throw invalid();
        if(!POSITIVE.equals(reason)){
            if(!"NO_DATA".equals(c.verdict())||!c.evidence().isEmpty()||c.matchedEvidenceCount()!=0||c.omittedEvidenceCount()!=0)throw invalid();
            return;
        }
        int count=c.matchedEvidenceCount();
        if(!"PARTIAL".equals(c.verdict())||count<2||count>1000||count%2!=0||c.evidence().size()!=Math.min(count,2*CAP)||c.omittedEvidenceCount()!=count-c.evidence().size())throw invalid();
        int last=0;var seenOpen=new HashSet<Integer>();
        for(int i=0;i<c.evidence().size();i+=2){
            var g=c.evidence().get(i);var o=c.evidence().get(i+1);
            if(!validRef(g)||!validRef(o)||!GSC_KIND.equals(g.kind())||!OPEN_KIND.equals(o.kind())||
                !page.importId().equals(g.importId())||!open.importId().equals(o.importId())||g.ordinal()<=last||!seenOpen.add(o.ordinal()))throw invalid();
            last=g.ordinal();
        }
    }
    static void validateGscRow(GscF09PageRow r){
        if(r==null||r.pageOrdinal()<1||r.pageOrdinal()>1000||r.openSeoPageOrdinal()<1||r.openSeoPageOrdinal()>500||
            r.impressions()<1||r.impressions()>SAFE||r.clicks()!=null&&(r.clicks()<1||r.clicks()>r.impressions()||r.clicksZeroEncoded())||
            r.position()==null||r.position().compareTo(BigDecimal.valueOf(4))<0||r.position().compareTo(BigDecimal.valueOf(20))>0||r.position().scale()>8||
            r.startDate()==null||r.endDate()==null||r.startDate().isAfter(r.endDate())||r.endDate().isAfter(r.startDate().plusDays(89))||
            !end(r.endDate()).equals(r.reportEndAt()))throw invalid();
    }
    static void validateOpenRow(OpenSeoF09PageRow r){
        if(r==null||r.pageOrdinal()<1||r.pageOrdinal()>500||r.gscPageOrdinal()<1||r.gscPageOrdinal()>1000||
            r.statusCode()!=200||!"OK".equals(r.fetchClass())||!r.sameDomain()||!r.providerReportedIndexable()||
            r.auditCompletedAt()==null||r.auditCompletedAt().getNano()%1000!=0)throw invalid();
    }
    /** Exact typed original receipt validation. V015 digest and persisted wire/row bindings are
     * verified by the SQL source-data proof; Java never invents JSONB canonical byte encoding. */
    private static Map<String,List<OpenRow>> verifyOpen(Plan p,SourceData data){
        var s=data.source();var q=data.receipt();
        if(data.workspaceId()==null||!OPEN_SOURCE.equals(s.source())||s.importId()==null||!p.configVersionId().equals(s.configVersionId())||
            !"v0.1.37".equals(s.sourceVersion())||!"openseo-stored-audit-v1".equals(s.normalizerRevision())||
            !hash(s.bindingRevision())||!hash(s.normalizedSha256())||s.importedAt()==null||s.observationAt()==null||s.importedAt().isAfter(p.createdAt())||
            s.observationAt().isAfter(s.importedAt())||!"AUDIT_COMPLETED".equals(s.ageBasis())||s.observationAt().getNano()%1000!=0||
            !s.freshness().equals(s.observationAt().isBefore(p.createdAt().minusSeconds(p.maxAgeDays()*86400L))?"STALE":"FRESH")||
            s.sourceTrust()!=null||data.joint()!=null||data.lighthouse()!=null||data.ga4AiReferral()!=null||data.browserComparison()!=null||data.canonryPageFinding()!=null||
            data.serpAdvanced()!=null||data.lighthouseDelivery()!=null||data.harImageResponse()!=null||data.canonryTrafficEvents()!=null||data.elmoAgentReadiness()!=null||
            data.elmoArticlePassages()!=null||data.harVideoResponse()!=null||data.elmoAuditManifest()!=null||data.canonryAgentJourney()!=null||data.serpCorpus()!=null)throw invalid();
        exact(q,"workspaceId","projectId","connectorId","runId","sourceVersion","revision","providerProjectId","providerAuditId","metadata","auditCoverage","crawlStopTypes","pagesCoverage","pages","issuesCoverage","summary","issues","sources");
        if(!data.workspaceId().toString().equals(str(q,"workspaceId"))||!p.projectId().toString().equals(str(q,"projectId"))||!s.importId().toString().equals(str(q,"runId"))||
            !s.sourceVersion().equals(str(q,"sourceVersion"))||!s.normalizerRevision().equals(str(q,"revision")))throw invalid();
        uuid(q,"connectorId");token(q,"providerProjectId",128);String audit=token(q,"providerAuditId",128);
        var metadata=q.get("metadata");exact(metadata,"auditId","startUrlSha256","status","trigger","scheduledFor","startedAt","completedAt","pagesCrawled","pagesTotal","ranLighthouse","renderedJavaScript");
        if(!audit.equals(str(metadata,"auditId"))||!"COMPLETED".equals(str(metadata,"status")))throw invalid();
        sha(metadata,"startUrlSha256");token(metadata,"trigger",64);time(metadata,"scheduledFor",true);
        var started=time(metadata,"startedAt",false);var completed=time(metadata,"completedAt",false);
        // Original PG timestamp precision may round a native source up/down by <= 0.5µs.
        // SQL checks exact parsed timestamptz; this is only independent Java consistency.
        if(started.isAfter(completed.plusNanos(1000))||Duration.between(completed,s.observationAt()).abs().compareTo(Duration.ofNanos(500))>0)throw invalid();
        count(metadata,"pagesCrawled",false);count(metadata,"pagesTotal",false);bool(metadata,"ranLighthouse",false);bool(metadata,"renderedJavaScript",false);
        var sources=array(q,"sources",12);if(sources.size()<4)throw invalid();
        int pageBatches=0,issueBatches=0,seq=0;long sumBytes=0;
        for(var src:sources){
            exact(src,"phase","tool","ordinal","requestSha256","rawResponseSha256","rawResponseBytes","fetchedAt");
            if(count(src,"ordinal",false)!=++seq)throw invalid();
            var phase=str(src,"phase");var tool=str(src,"tool");
            if(seq==1||seq==sources.size()){
                if(!phase.equals(seq==1?"LIST":"RECHECK")||!"LIST_SITE_AUDITS".equals(tool))throw invalid();
            }else if("PAGES".equals(phase)&&issueBatches==0&&"GET_AUDIT_PAGES".equals(tool))pageBatches++;
            else if("ISSUES".equals(phase)&&pageBatches>0&&"GET_AUDIT_ISSUES".equals(tool))issueBatches++;
            else throw invalid();
            sha(src,"requestSha256");sha(src,"rawResponseSha256");int bytes=count(src,"rawResponseBytes",false);
            if(bytes>1048576||(sumBytes+=bytes)>4194304)throw invalid();
            time(src,"fetchedAt",false);
        }
        if(pageBatches<1||pageBatches>5||issueBatches<1||issueBatches>5)throw invalid();
        var pages=array(q,"pages",Math.min(500,pageBatches*100));var issues=array(q,"issues",Math.min(500,issueBatches*100));var summary=array(q,"summary",1000);
        coverage(q.get("pagesCoverage"),pages.size(),pageBatches);coverage(q.get("issuesCoverage"),issues.size(),issueBatches);
        var ids=new HashSet<String>();var hashes=new HashMap<String,List<OpenRow>>();int ord=0;
        for(var row:pages){
            exact(row,"idSha256","urlSha256","sameDomain","statusCode","fetchClass","indexable","crawlDepth","inSitemap","wordCount","h1Count","imagesTotal","imagesMissingAlt","internalLinks","responseTimeMs","missingTitle","hasTitle","hasMetaDescription");
            if(!ids.add(sha(row,"idSha256")))throw invalid();
            var url=sha(row,"urlSha256");boolean domain=bool(row,"sameDomain",false),index=bool(row,"indexable",false);Integer status=count(row,"statusCode",true);
            if(status!=null&&(status<100||status>599))throw invalid();
            String fetch=token(row,"fetchClass",32);if(!Set.of("OK","BLOCKED","RATE_LIMITED","ERROR").contains(fetch))throw invalid();
            count(row,"crawlDepth",true);bool(row,"inSitemap",false);count(row,"wordCount",false);count(row,"h1Count",false);
            if(count(row,"imagesMissingAlt",false)>count(row,"imagesTotal",false))throw invalid();
            count(row,"internalLinks",false);count(row,"responseTimeMs",true);bool(row,"missingTitle",false);bool(row,"hasTitle",true);bool(row,"hasMetaDescription",true);
            hashes.computeIfAbsent(url,k->new ArrayList<>()).add(new OpenRow(++ord,domain&&index&&Objects.equals(status,200)&&"OK".equals(fetch)));
        }
        var actual=new HashMap<String,Integer>();
        for(var issue:issues){
            exact(issue,"issueType","severity","urlSha256","sameDomain");String type=token(issue,"issueType",128);severity(issue);sha(issue,"urlSha256");bool(issue,"sameDomain",false);
            actual.merge(type,1,Integer::sum);
        }
        var seen=new HashSet<String>();var stops=new HashSet<String>();long total=0;
        for(var row:summary){
            exact(row,"issueType","severity","count");String type=token(row,"issueType",128);severity(row);int n=count(row,"count",false);
            if(!seen.add(type)||n==0||actual.getOrDefault(type,0)>n||"COMPLETE_RETAINED".equals(str(q.get("issuesCoverage"),"state"))&&actual.getOrDefault(type,0)!=n)throw invalid();
            total+=n;
            if(Set.of("crawl-rate-limited","crawl-time-limit","crawl-credits-exhausted","crawl-page-limit").contains(type))stops.add(type);
        }
        if(!seen.containsAll(actual.keySet())||!Objects.equals((long)count(q.get("issuesCoverage"),"total",false),total))throw invalid();
        var found=new HashSet<String>();for(var stop:array(q,"crawlStopTypes",4))if(!stop.isTextual()||!found.add(stop.textValue()))throw invalid();
        if(!found.equals(stops)||!str(q,"auditCoverage").equals(stops.isEmpty()?"COMPLETED_SITE_COVERAGE_UNKNOWN":"COMPLETED_CRAWL_STOP"))throw invalid();
        return hashes;
    }
    private static void coverage(JsonNode q,int returned,int batches){
        exact(q,"state","total","returned");String state=token(q,"state",32);Integer total=count(q,"total",true);
        if(count(q,"returned",false)!=returned||total!=null&&returned>total||
            !(state.equals("COMPLETE_RETAINED")&&Objects.equals(total,returned)&&batches==Math.max(1,(returned+99)/100)||
              state.equals("PARTIAL_LIMIT")&&batches==5&&returned==500&&total!=null&&total>500))throw invalid();
    }
    private static void exact(JsonNode v,String...keys){if(v==null||!v.isObject()||v.size()!=keys.length)throw invalid();for(var k:keys)if(!v.has(k))throw invalid();}
    private static JsonNode array(JsonNode v,String k,int cap){var a=v.get(k);if(a==null||!a.isArray()||a.size()>cap)throw invalid();return a;}
    private static String str(JsonNode n,String k){var v=n.get(k);if(v==null||!v.isTextual())throw invalid();return v.textValue();}
    private static boolean hash(String s){return s!=null&&s.matches("[0-9a-f]{64}");}
    private static String sha(JsonNode n,String k){var s=str(n,k);if(!hash(s))throw invalid();return s;}
    private static void uuid(JsonNode n,String k){var s=str(n,k);if(!UUID.fromString(s).toString().equals(s))throw invalid();}
    private static String token(JsonNode n,String k,int len){var s=str(n,k);if(s.length()>len||!s.matches("[A-Za-z0-9._:+/-]+")||s.contains("://")||s.startsWith("/"))throw invalid();return s;}
    private static Integer count(JsonNode n,String k,boolean nullable){var v=n.get(k);if(v==null)throw invalid();if(nullable&&v.isNull())return null;if(!v.isIntegralNumber()||!v.canConvertToInt()||v.intValue()<0)throw invalid();return v.intValue();}
    private static Boolean bool(JsonNode n,String k,boolean nullable){var v=n.get(k);if(v==null)throw invalid();if(nullable&&v.isNull())return null;if(!v.isBoolean())throw invalid();return v.booleanValue();}
    private static void severity(JsonNode n){if(!Set.of("CRITICAL","WARNING","INFO").contains(token(n,"severity",16)))throw invalid();}
    private static Instant time(JsonNode n,String k,boolean nullable){if(nullable&&n.get(k).isNull())return null;var s=str(n,k);if(!s.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(\\.[0-9]{1,9})?Z"))throw invalid();return Instant.parse(s);}
    private static Long positive(JsonNode n,String k){var v=n.get(k);if(v==null)throw invalid();if(v.isNull())return null;if(!v.isIntegralNumber()||!v.canConvertToLong()||v.longValue()<1||v.longValue()>SAFE)throw invalid();return v.longValue();}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid stored F09 evidence source");}
}
