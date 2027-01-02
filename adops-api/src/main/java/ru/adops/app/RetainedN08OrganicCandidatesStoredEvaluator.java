package ru.adops.app;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import ru.adops.app.connector.serp.SerpAdvancedReportParser.Item;
import static ru.adops.app.StoredImportRepository.*;

/** Retained organic comparison candidates only, not verified content, origins or rankings. */
final class RetainedN08OrganicCandidatesStoredEvaluator {
    static final String RULE="N-08",SOURCE=SerpAdvancedStoredEvaluator.SOURCE,KIND="SERP_N08_ORGANIC_ROW";
    static final String ABSENT="OWNER_SELECTED_N08_SERP_REPORT_REQUIRED",STALE="N08_FRESH_SERP_REPORT_REQUIRED",
        CORRECTED="N08_SERP_QUERY_CORRECTION_REPORTED",EMPTY="N08_NO_RETAINED_TOP10_ORGANIC_ROWS",
        AMBIGUOUS="N08_AMBIGUOUS_URL_HOST_DECLARATION",TARGET_REQUIRED="N08_OWNER_TARGET_COMMITMENT_REQUIRED",
        NO_OWN="N08_NO_RETAINED_DECLARED_OWN_TARGET",MULTIPLE_OWN="N08_MULTIPLE_RETAINED_DECLARED_OWN_TARGETS",
        INSUFFICIENT="N08_INSUFFICIENT_EXTERNAL_HOST_CANDIDATES",POSITIVE="RETAINED_N08_TOP10_ORGANIC_CANDIDATES";
    private static final String OWN="OWN_DECLARED_TARGET",EXTERNAL="NONMATCHING_EXACT_HOST_CANDIDATE";
    private static final List<String> MISSING=List.of("AI_OVERVIEW_REFERENCE_SCOPE_REVIEW","APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","COMPARABLE_PAGE_SELECTION_REVIEW","CONTENT_BLOCK_COMPARISON","INDEPENDENT_NATIVE_SERP_VERIFICATION","OWN_PAGE_CONTENT_EVIDENCE","PEER_PAGE_CONTENT_EVIDENCE","REPRESENTATIVE_SERP_COVERAGE","ROBOTS_AND_ACCESS_VERIFICATION","VERIFIED_QUERY_INTENT_MATCH","VERIFIED_URL_ORIGIN_AND_OWNERSHIP");
    private static final Map<String,String> EXTRA=Map.of(ABSENT,"OWNER_SELECTED_SERP_REPORT",STALE,"FRESH_COMPATIBLE_SERP_REPORT",CORRECTED,"UNCORRECTED_REPORTED_QUERY_CONTEXT",EMPTY,"RETAINED_TOP10_USABLE_ORGANIC_ROWS",AMBIGUOUS,"CONSISTENT_RETAINED_URL_HOST_DECLARATIONS",TARGET_REQUIRED,"OWNER_DECLARED_TARGET_URL_COMMITMENT",NO_OWN,"RETAINED_DECLARED_OWN_TARGET",MULTIPLE_OWN,"UNAMBIGUOUS_RETAINED_OWN_TARGET",INSUFFICIENT,"THREE_TO_FIVE_RETAINED_EXTERNAL_HOST_CANDIDATES");
    private static final Comparator<Item> ORDER=Comparator.comparingInt(Item::rankGroup).thenComparingInt(Item::rankAbsolute).thenComparingInt(Item::itemOrdinal);
    record SerpN08OrganicRow(int itemOrdinal,String role,int rankGroup,int rankAbsolute,int page,String position,String observedAt,int locationCode,String languageCode,String device,String os){}
    record Projection(String reason,int matched,List<SerpN08OrganicRow> rows){Projection{rows=List.copyOf(rows);}}
    private RetainedN08OrganicCandidatesStoredEvaluator(){}
    static boolean isKind(String k){return KIND.equals(k);}
    static boolean validRef(EvidenceRef r){return r!=null&&SOURCE.equals(r.source())&&KIND.equals(r.kind())&&r.importId()!=null&&r.ordinal()!=null&&r.ordinal()>=1&&r.ordinal()<=500;}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid stored N08 evidence source");}
    private static void requirePlan(Plan p){
        if(p==null||p.projectId()==null||p.configVersionId()==null||p.createdAt()==null||p.maxAgeDays()<1||p.maxAgeDays()>90||!StoredImportEvaluator.REVISION_V41.equals(p.evaluatorRevision())||!p.ruleIds().contains(RULE)||
            !StoredImportEvaluator.n08SelectionsAllowed(p.ruleIds(),p.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList())||
            p.importantUrlSha256()==null||p.importantUrlSha256().size()>100||p.importantUrlSha256().stream().anyMatch(x->x==null||!x.matches("[0-9a-f]{64}"))||new HashSet<>(p.importantUrlSha256()).size()!=p.importantUrlSha256().size())throw invalid();
    }
    private static SourceSnapshot selected(Plan p){return p.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null);}
    private static Projection absent(String reason){return new Projection(reason,0,List.of());}
    static Projection derive(Plan p,SourceData data){
        try{
            requirePlan(p);
            var src=selected(p);
            if(!Objects.equals(src,data==null?null:data.source()))throw invalid();
            if(src==null)return absent(ABSENT);
            var v=data.serpAdvanced();
            if(v==null||data.workspaceId()==null||!data.workspaceId().equals(v.context().workspaceId())||
                !p.projectId().equals(v.context().projectId())||!p.configVersionId().equals(v.context().configVersionId())||
                !Objects.equals(p.catalogVersionId(),v.context().catalogVersionId())||!src.importId().equals(v.context().importId())||
                !p.createdAt().equals(v.context().planAt())||p.maxAgeDays()!=v.context().maxAgeDays()||
                !src.equals(serpAdvancedSnapshot(v.snapshot())))throw invalid();
            if(!"FRESH".equals(src.freshness()))return absent(STALE);
            var receipt=v.receipt();
            if(!"NONE_REPORTED".equals(receipt.spellState()))return absent(CORRECTED);
            var eligible=receipt.items().stream().filter(i->"ORGANIC".equals(i.type())&&i.rankGroup()<=10&&i.url()!=null&&"USABLE".equals(i.url().state())).sorted(ORDER).toList();
            if(eligible.isEmpty())return absent(EMPTY);
            var byUrl=new LinkedHashMap<String,Item>();
            for(var i:eligible){var before=byUrl.putIfAbsent(i.url().urlSha256(),i);if(before!=null&&!before.url().hostSha256().equals(i.url().hostSha256()))return absent(AMBIGUOUS);}
            if(p.importantUrlSha256().isEmpty())return absent(TARGET_REQUIRED);
            String host=v.context().declaredProjectHostSha256();
            var own=byUrl.values().stream().filter(i->host.equals(i.url().hostSha256())&&p.importantUrlSha256().contains(i.url().urlSha256())).toList();
            if(own.isEmpty())return absent(NO_OWN);
            if(own.size()>1)return absent(MULTIPLE_OWN);
            var external=new LinkedHashMap<String,Item>();
            for(var i:byUrl.values())if(!host.equals(i.url().hostSha256()))external.putIfAbsent(i.url().hostSha256(),i);
            if(external.size()<3)return absent(INSUFFICIENT);
            var rows=new ArrayList<SerpN08OrganicRow>();
            for(var i:own)rows.add(row(i,OWN,receipt.observedAt(),receipt.locationCode(),receipt.languageCode(),receipt.device(),receipt.os()));
            for(var i:external.values().stream().limit(5).toList())rows.add(row(i,EXTERNAL,receipt.observedAt(),receipt.locationCode(),receipt.languageCode(),receipt.device(),receipt.os()));
            return new Projection(POSITIVE,1+external.size(),rows);
        }catch(RuntimeException malformed){throw invalid();}
    }
    private static SerpN08OrganicRow row(Item i,String role,String observed,int location,String language,String device,String os){
        var r=new SerpN08OrganicRow(i.itemOrdinal(),role,i.rankGroup(),i.rankAbsolute(),i.page(),i.position(),observed,location,language,device,os);
        validateRow(r);return r;
    }
    static void validateRow(SerpN08OrganicRow r){
        if(r==null||r.itemOrdinal()<1||r.itemOrdinal()>500||!Set.of(OWN,EXTERNAL).contains(r.role())||r.rankGroup()<1||r.rankGroup()>10||r.rankAbsolute()<1||r.rankAbsolute()>1000||r.page()<1||r.page()>100||!Set.of("LEFT","RIGHT").contains(r.position())||
            r.locationCode()<1||r.languageCode()==null||r.languageCode().length()>22||!r.languageCode().matches("[a-z]{2,3}(-[a-z0-9]{2,8}){0,2}")||
            !("DESKTOP".equals(r.device())&&Set.of("WINDOWS","MACOS").contains(r.os())||"MOBILE".equals(r.device())&&Set.of("ANDROID","IOS").contains(r.os()))||
            r.observedAt()==null||!r.observedAt().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z"))throw invalid();
        try{var t=Instant.parse(r.observedAt());if(!t.toString().equals(r.observedAt())||t.atOffset(ZoneOffset.UTC).getYear()<1970)throw invalid();}catch(RuntimeException ex){throw invalid();}
    }
    private static List<String> missing(String reason){
        var missing=new TreeSet<>(MISSING);if(!POSITIVE.equals(reason)){String x=EXTRA.get(reason);if(x==null)throw invalid();missing.add(x);}return List.copyOf(missing);
    }
    static Outcome outcome(Plan p,SourceData d){
        var projection=derive(p,d);
        var refs=projection.rows().stream().map(r->new EvidenceRef(SOURCE,d.source().importId(),KIND,r.itemOrdinal())).toList();
        return new Outcome(RULE,"COMPLETED",POSITIVE.equals(projection.reason())?"PARTIAL":"NO_DATA",false,List.of(projection.reason()),missing(projection.reason()),refs,projection.matched(),projection.matched()-refs.size());
    }
    static void validateResult(Plan p,Outcome c,SourceSnapshot src){
        requirePlan(p);
        if(!Objects.equals(src,selected(p))||!RULE.equals(c.ruleId())||!"COMPLETED".equals(c.status())||c.complete()||c.reasonCodes().size()!=1||
            c.witnessGroups()!=null||c.jointWitnessGroups()!=null||c.browserOutcome()!=null||c.canonryOutcome()!=null||c.serpOutcome()!=null||c.deliveryOutcome()!=null||c.harOutcome()!=null||c.trafficOutcome()!=null||c.readinessOutcome()!=null||c.passagesOutcome()!=null||c.videoOutcome()!=null||c.manifestOutcome()!=null||c.canonryAgentJourneyOutcome()!=null)throw invalid();
        String reason=c.reasonCodes().getFirst();
        if(src==null&&!ABSENT.equals(reason)||src!=null&&ABSENT.equals(reason)||src!=null&&"STALE".equals(src.freshness())!=STALE.equals(reason)||!missing(reason).equals(c.missingSources()))throw invalid();
        if(!POSITIVE.equals(reason)){
            if(!"NO_DATA".equals(c.verdict())||!c.evidence().isEmpty()||c.matchedEvidenceCount()!=0||c.omittedEvidenceCount()!=0)throw invalid();return;
        }
        int count=c.matchedEvidenceCount();
        if(!"PARTIAL".equals(c.verdict())||count<4||count>100||c.evidence().size()!=Math.min(count,6)||c.omittedEvidenceCount()!=count-c.evidence().size()||new HashSet<>(c.evidence()).size()!=c.evidence().size()||
            c.evidence().stream().anyMatch(r->!validRef(r)||!src.importId().equals(r.importId())))throw invalid();
    }
}
