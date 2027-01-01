package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.*;
import java.util.*;
import static ru.adops.app.StoredImportRepository.*;

/** N12 retained encoded-zero observation pairs, not measured traffic, inventory or index status.
 * The original source proofs are authoritative SQL checks; the Java computation independently
 * verifies the typed original receipts and reconstructs the exact literal-hash pair prefix. */
final class RetainedN12EncodedZeroPagePairStoredEvaluator {
    static final String RULE="N-12",PAGE_SOURCE="GSC_PAGE_CSV",OPEN_SOURCE="OPENSEO";
    static final String GSC_KIND="GSC_N12_PAGE_ROW",OPEN_KIND="OPENSEO_N12_PAGE_ROW";
    static final String ABSENT="OWNER_SELECTED_N12_SOURCES_REQUIRED",INCOMPATIBLE="N12_GSC_SCOPE_INCOMPATIBLE",INCOMPLETE="N12_GSC_PERIOD_NOT_DECLARED_COMPLETE",FILTERS="N12_GSC_DECLARED_FILTERS_PRESENT",STALE="N12_FRESH_SOURCES_REQUIRED",EMPTY="NO_RETAINED_N12_ENCODED_ZERO_PAGE_PAIR",POSITIVE="RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS";
    static final int CAP=50;
    private static final long SAFE=9007199254740991L;
    private static final ZoneId PACIFIC=ZoneId.of("America/Los_Angeles");
    private static final List<String> MISSING=List.of("CANONICAL_NOINDEX_VERIFICATION","COMPLETE_SITE_URL_INVENTORY","CURRENT_SITE_AVAILABILITY_VERIFICATION","GA4_ORGANIC_LANDING_SESSIONS","GSC_DAILY_COVERAGE_VERIFICATION","INDEPENDENT_GSC_VERIFICATION","PRIOR_PERIOD_COMPARISON","PUBLICATION_SEASONALITY_CONTEXT","URL_GA4_SCOPE_RECONCILIATION");
    record GscN12PageRow(int pageOrdinal,int openSeoPageOrdinal,@JsonInclude(JsonInclude.Include.ALWAYS) Long clicks,boolean clicksZeroEncoded,@JsonInclude(JsonInclude.Include.ALWAYS) Long impressions,boolean impressionsZeroEncoded,@JsonFormat(shape=JsonFormat.Shape.STRING) LocalDate startDate,@JsonFormat(shape=JsonFormat.Shape.STRING) LocalDate endDate,@JsonFormat(shape=JsonFormat.Shape.STRING) Instant reportEndAt,boolean ownerDeclaredFilterFree){}
    record OpenSeoN12PageRow(int pageOrdinal,int gscPageOrdinal,int statusCode,String fetchClass,boolean sameDomain,boolean providerReportedIndexable,@JsonFormat(shape=JsonFormat.Shape.STRING) Instant auditCompletedAt){}
    record Pair(GscN12PageRow gscN12PageRow,OpenSeoN12PageRow openSeoN12PageRow){}
    record Projection(int matched,List<Pair> rows){Projection{rows=List.copyOf(rows);}}
    private RetainedN12EncodedZeroPagePairStoredEvaluator(){}
    static boolean isKind(String k){return GSC_KIND.equals(k)||OPEN_KIND.equals(k);}
    static boolean isSource(String s){return PAGE_SOURCE.equals(s)||OPEN_SOURCE.equals(s);}
    static boolean validRef(EvidenceRef r){return r!=null&&r.ordinal()!=null&&r.ordinal()>0&&(GSC_KIND.equals(r.kind())&&PAGE_SOURCE.equals(r.source())&&r.ordinal()<=1000||OPEN_KIND.equals(r.kind())&&OPEN_SOURCE.equals(r.source())&&r.ordinal()<=500);}
    private static void requirePlan(Plan p){
        if(p==null||p.createdAt()==null||p.configVersionId()==null||p.projectId()==null||p.maxAgeDays()<1||p.maxAgeDays()>90||!StoredImportEvaluator.REVISION_V40.equals(p.evaluatorRevision())||!p.ruleIds().contains(RULE)||
            !StoredImportEvaluator.n12SelectionsAllowed(p.ruleIds(),p.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
    }
    private static SourceSnapshot selected(Plan p,String source){return p.sources().stream().filter(x->source.equals(x.source())).findFirst().orElse(null);}
    private static Instant end(LocalDate d){return d.plusDays(1).atStartOfDay(PACIFIC).toInstant();}
    private static boolean declaredFilterFree(JsonNode receipt){
        var m=receipt.get("declared");
        return m.get("countryEquals").isNull()&&m.get("deviceEquals").isNull()&&m.get("pageEqualsSha256").isNull();
    }
    /** Snapshot-only reason precedes filters and freshness. Actual receipt proof is always first. */
    private static String periodReason(Plan p,SourceSnapshot page,SourceSnapshot open){
        if(page==null||open==null)return ABSENT;
        if(!"WEB".equals(page.searchType())||!"OVERALL".equals(page.scope()))return INCOMPATIBLE;
        if(!Boolean.TRUE.equals(page.ownerDeclaredFinal())||!page.startDate().plusDays(89).equals(page.endDate())||
            !page.endDate().isBefore(p.createdAt().atZone(PACIFIC).toLocalDate())||end(page.endDate()).isAfter(page.importedAt())||
            end(page.endDate()).isAfter(p.createdAt())||page.observationAt()==null)return INCOMPLETE;
        return null;
    }
    private static String reason(Plan p,SourceData page,SourceData open){
        var ps=selected(p,PAGE_SOURCE);var os=selected(p,OPEN_SOURCE);
        String r=periodReason(p,ps,os);
        if(r!=null)return r;
        if(!declaredFilterFree(page.receipt()))return FILTERS;
        if(!"FRESH".equals(ps.freshness())||!"FRESH".equals(os.freshness()))return STALE;
        return null;
    }
    private static List<String> missing(String reason,SourceSnapshot page,SourceSnapshot open){
        var m=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->{if(page==null)m.add("OWNER_SELECTED_GSC_PAGE_REPORT");if(open==null)m.add("OWNER_SELECTED_OPENSEO_AUDIT");}
            case INCOMPATIBLE->m.add("GSC_WEB_OVERALL_PAGE_SCOPE");
            case INCOMPLETE->m.add("COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD");
            case FILTERS->m.add("GSC_FILTER_FREE_OWNER_DECLARATION");
            case STALE->{if(!"FRESH".equals(page.freshness()))m.add("FRESH_GSC_PAGE_REPORT");if(!"FRESH".equals(open.freshness()))m.add("FRESH_OPENSEO_AUDIT");}
            case EMPTY->m.add("RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS");
            case POSITIVE->{}
            default->throw invalid();
        }
        return List.copyOf(m);
    }
    static Outcome outcome(Plan plan,SourceData page,SourceData open){
        var projection=derive(plan,page,open);
        var ps=selected(plan,PAGE_SOURCE);var os=selected(plan,OPEN_SOURCE);
        String r=reason(plan,page,open);
        if(r==null)r=projection.matched()==0?EMPTY:POSITIVE;
        var refs=new ArrayList<EvidenceRef>();
        for(var pair:projection.rows()){
            refs.add(new EvidenceRef(PAGE_SOURCE,ps.importId(),GSC_KIND,pair.gscN12PageRow().pageOrdinal()));
            refs.add(new EvidenceRef(OPEN_SOURCE,os.importId(),OPEN_KIND,pair.openSeoN12PageRow().pageOrdinal()));
        }
        return new Outcome(RULE,"COMPLETED",POSITIVE.equals(r)?"PARTIAL":"NO_DATA",false,List.of(r),missing(r,ps,os),List.copyOf(refs),2*projection.matched(),2*projection.matched()-refs.size());
    }
    static Projection derive(Plan plan,SourceData page,SourceData open){
        try{
            requirePlan(plan);var ps=selected(plan,PAGE_SOURCE);var os=selected(plan,OPEN_SOURCE);
            if(!Objects.equals(ps,page==null?null:page.source())||!Objects.equals(os,open==null?null:open.source())||
               page!=null&&open!=null&&!Objects.equals(page.workspaceId(),open.workspaceId()))throw invalid();
            if(page!=null){if(page.httpComparison()!=null||page.source().httpComparison()!=null)throw invalid();GscAiPageStoredEvaluator.verifyOriginal(plan,page);}
            if(open!=null&&(open.httpComparison()!=null||open.source().httpComparison()!=null))throw invalid();
            Map<String,List<RetainedF09PagePairStoredEvaluator.OpenRow>> byHash=open==null?Map.of():RetainedF09PagePairStoredEvaluator.verifyOpen(plan,open);
            if(reason(plan,page,open)!=null)return new Projection(0,List.of());
            int matched=0;var rows=new ArrayList<Pair>();
            for(var row:page.receipt().get("rows")){
                boolean clicksZero=marker(row,"CLICKS");if(!clicksZero||!row.get("clicks").isNull())continue;
                var candidates=byHash.get(row.get("urlSha256").textValue());
                if(candidates==null||candidates.size()!=1||!candidates.getFirst().eligible())continue;
                matched++;
                if(rows.size()>=CAP)continue;
                int gsc=row.get("ordinal").intValue(),op=candidates.getFirst().ordinal();
                var impression=row.get("impressions");Long impressions=impression.isNull()?null:impression.longValue();
                var g=new GscN12PageRow(gsc,op,null,true,impressions,marker(row,"IMPRESSIONS"),ps.startDate(),ps.endDate(),end(ps.endDate()),true);
                var o=new OpenSeoN12PageRow(op,gsc,200,"OK",true,true,os.observationAt());
                validateGscRow(g);validateOpenRow(o);rows.add(new Pair(g,o));
            }
            return new Projection(matched,rows);
        }catch(RuntimeException malformed){throw invalid();}
    }
    private static boolean marker(JsonNode row,String name){
        for(var item:row.get("zeroEncoded"))if(name.equals(item.textValue()))return true;
        return false;
    }
    static void validateResult(Plan p,Outcome c,SourceSnapshot page,SourceSnapshot open){
        requirePlan(p);
        if(!Objects.equals(page,selected(p,PAGE_SOURCE))||!Objects.equals(open,selected(p,OPEN_SOURCE))||
            !RULE.equals(c.ruleId())||!"COMPLETED".equals(c.status())||c.complete()||c.reasonCodes().size()!=1||
            c.witnessGroups()!=null||c.jointWitnessGroups()!=null||c.browserOutcome()!=null||c.canonryOutcome()!=null||c.serpOutcome()!=null||
            c.deliveryOutcome()!=null||c.harOutcome()!=null||c.trafficOutcome()!=null||c.readinessOutcome()!=null||c.passagesOutcome()!=null||
            c.videoOutcome()!=null||c.manifestOutcome()!=null||c.canonryAgentJourneyOutcome()!=null)throw invalid();
        String r=periodReason(p,page,open);
        // Original filters are not in the snapshot; compare complete actual outcome independently in evaluate/launch/read.
        if(r==null)r=FILTERS.equals(c.reasonCodes().getFirst())?FILTERS:!"FRESH".equals(page.freshness())||!"FRESH".equals(open.freshness())?STALE:c.matchedEvidenceCount()==0?EMPTY:POSITIVE;
        if(!List.of(r).equals(c.reasonCodes())||!missing(r,page,open).equals(c.missingSources()))throw invalid();
        if(!POSITIVE.equals(r)){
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
    static void validateGscRow(GscN12PageRow r){
        if(r==null||r.pageOrdinal()<1||r.pageOrdinal()>1000||r.openSeoPageOrdinal()<1||r.openSeoPageOrdinal()>500||
            r.clicks()!=null||!r.clicksZeroEncoded()||r.impressions()!=null&&(r.impressions()<1||r.impressions()>SAFE||r.impressionsZeroEncoded())||
            !r.ownerDeclaredFilterFree()||r.startDate()==null||r.endDate()==null||!r.startDate().plusDays(89).equals(r.endDate())||
            !end(r.endDate()).equals(r.reportEndAt()))throw invalid();
    }
    static void validateOpenRow(OpenSeoN12PageRow r){
        if(r==null||r.pageOrdinal()<1||r.pageOrdinal()>500||r.gscPageOrdinal()<1||r.gscPageOrdinal()>1000||r.statusCode()!=200||
            !"OK".equals(r.fetchClass())||!r.sameDomain()||!r.providerReportedIndexable()||
            r.auditCompletedAt()==null||r.auditCompletedAt().getNano()%1000!=0)throw invalid();
    }
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid stored N12 evidence source");}
}
