package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import ru.adops.app.connector.gsc.GscQueryPageDayCsvParser;
import static ru.adops.app.StoredImportRepository.*;

/** Exact literal retained question correspondence; neither a content nor a market verification. */
final class RetainedPaaGscQuestionPairsStoredEvaluator {
    static final String RULE="N-09", JOINT_SOURCE="GSC_QUERY_PAGE_DAY_CSV", SERP_SOURCE="SERP_ADVANCED_OWNER",
        SEED_KIND="N09_GSC_SEED", QUERY_KIND="N09_GSC_QUERY", SERP_KIND="N09_SERP_Q";
    static final String ABSENT="OWNER_SELECTED_N09_SOURCES_REQUIRED", POLICY="N09_OWNER_MARKET_SEED_POLICY_REQUIRED",
        STALE="N09_FRESH_SOURCES_REQUIRED", CORRECTION="N09_SERP_CORRECTION_REPORTED", ITEMS="N09_SERP_RETAINED_ITEMS_REQUIRED",
        SEED="N09_RETAINED_POSITIVE_SEED_ROW_REQUIRED", QUERY="N09_SEED_QUERY_MISMATCH", DAY="N09_SEED_PT_DAY_MISMATCH",
        NO_PAIR="NO_RETAINED_N09_QUESTION_PAIR", POSITIVE="RETAINED_N09_LITERAL_PAA_GSC_QUERY_PAIRS";
    static final int CAP=49;
    static final Set<String> ISO3=Arrays.stream(Locale.getISOCountries()).map(c->new Locale.Builder().setRegion(c).build().getISO3Country()).collect(Collectors.toUnmodifiableSet());
    private static final Set<String> DEVICES=Set.of("DESKTOP","MOBILE");
    private static final List<String> MISSING=List.of("BUDGETED_PAA_EXPANSION_SELECTION","EDITORIAL_ANSWER_ACCURACY_REVIEW","INDEPENDENT_GSC_SOURCE_VERIFICATION","INDEPENDENT_SERP_SOURCE_VERIFICATION","PAGE_ANSWER_CONTENT_INSPECTION","REPRESENTATIVE_TOPIC_QUESTION_INVENTORY","SEMANTIC_QUESTION_DEDUPLICATION","VERIFIED_QUERY_MARKET_LANGUAGE_CONTEXT");
    record Policy(int seedRowOrdinal,String country,int locationCode,String device,boolean ownerDeclaredMarketPair){
        Policy {if(seedRowOrdinal<1||seedRowOrdinal>1000||country==null||!ISO3.contains(country)||locationCode<1||device==null||!DEVICES.contains(device)||!ownerDeclaredMarketPair)throw invalid();}
    }
    record N09GscSeed(int seedRowOrdinal,String reportDate,long impressions,String country,String device,int locationCode,String serpObservedAt){}
    record N09GscQuery(int seedRowOrdinal,int gscRowOrdinal,int serpFlatOrdinal,int itemOrdinal,int questionOrdinal,String reportDate,long impressions,String country,String device){}
    record N09SerpQuestion(int seedRowOrdinal,int gscRowOrdinal,int serpFlatOrdinal,int itemOrdinal,int questionOrdinal,String reportDate,int locationCode,String device,String observedAt){}
    record Pair(N09GscQuery n09GscQuery,N09SerpQuestion n09SerpQuestion){}
    record Derivation(Outcome outcome,N09GscSeed seed,List<Pair> pairs){Derivation{pairs=List.copyOf(pairs);}}
    private RetainedPaaGscQuestionPairsStoredEvaluator(){}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid N09 retained proof");}
    static boolean isKind(String k){return SEED_KIND.equals(k)||QUERY_KIND.equals(k)||SERP_KIND.equals(k);}
    static boolean validRef(EvidenceRef r){return r!=null&&r.importId()!=null&&r.ordinal()!=null&&r.ordinal()>0&&
        ((SEED_KIND.equals(r.kind())||QUERY_KIND.equals(r.kind()))&&JOINT_SOURCE.equals(r.source())&&r.ordinal()<=1000||
        SERP_KIND.equals(r.kind())&&SERP_SOURCE.equals(r.source())&&r.ordinal()<=50000);}
    static Policy policy(JsonNode n){
        if(n==null||!n.isObject()||n.size()!=5)throw invalid();
        var o=n.get("seedRowOrdinal");var c=n.get("country");var l=n.get("locationCode");var d=n.get("device");var a=n.get("ownerDeclaredMarketPair");
        if(o==null||!o.isIntegralNumber()||!o.canConvertToInt()||c==null||!c.isTextual()||l==null||!l.isIntegralNumber()||!l.canConvertToInt()||d==null||!d.isTextual()||a==null||!a.isBoolean())throw invalid();
        return new Policy(o.intValue(),c.textValue(),l.intValue(),d.textValue(),a.booleanValue());
    }
    static void validatePolicy(Policy p,SourceData j,SourceData s){
        if(p==null)return;
        if(j!=null&&(!p.country().equals(j.joint().receipt().country())||!p.device().equals(j.joint().receipt().device().name()))||
            s!=null&&(p.locationCode()!=s.serpAdvanced().receipt().locationCode()||!p.device().equals(s.serpAdvanced().receipt().device())))throw invalid();
    }
    private static SourceSnapshot selected(Plan p,String source){return p.sources().stream().filter(x->source.equals(x.source())).findFirst().orElse(null);}
    private static boolean positive(GscQueryPageDayCsvParser.Row row){return row!=null&&row.impressions()!=null&&row.impressions()>0;}
    private static List<String> missing(String... extra){var x=new TreeSet<>(MISSING);x.addAll(List.of(extra));return List.copyOf(x);}
    private static Derivation noData(String reason,String... extra){return new Derivation(new Outcome(RULE,"COMPLETED","NO_DATA",false,List.of(reason),missing(extra),List.of(),0,0),null,List.of());}
    static void validateResultShape(Plan p,Outcome o){
        if(!RULE.equals(o.ruleId())||!"COMPLETED".equals(o.status())||o.complete()||o.reasonCodes().size()!=1||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.manifestOutcome()!=null||o.canonryAgentJourneyOutcome()!=null)throw invalid();
        var refs=o.evidence();if("NO_DATA".equals(o.verdict())){if(!refs.isEmpty()||o.matchedEvidenceCount()!=0||o.omittedEvidenceCount()!=0||POSITIVE.equals(o.reasonCodes().getFirst()))throw invalid();return;}
        if(!"PARTIAL".equals(o.verdict())||!o.reasonCodes().equals(List.of(POSITIVE))||!o.missingSources().equals(MISSING)||p.n09Policy()==null||refs.size()<3||refs.size()>99||refs.size()%2!=1||
            o.matchedEvidenceCount()<refs.size()||o.matchedEvidenceCount()>2001||o.matchedEvidenceCount()%2!=1||o.omittedEvidenceCount()!=o.matchedEvidenceCount()-refs.size()||o.omittedEvidenceCount()%2!=0||refs.size()!=Math.min(o.matchedEvidenceCount(),99)||new HashSet<>(refs).size()!=refs.size())throw invalid();
        for(int i=0;i<refs.size();i++){var r=refs.get(i);if(!validRef(r)||!r.kind().equals(i==0?SEED_KIND:i%2==1?QUERY_KIND:SERP_KIND)||!p.sources().stream().anyMatch(x->x.source().equals(r.source())&&x.importId().equals(r.importId()))||i==0&&r.ordinal()!=p.n09Policy().seedRowOrdinal())throw invalid();}
    }
    private static boolean extraData(SourceData d){return d.receipt()!=null||d.workspaceId()==null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.elmoAuditManifest()!=null||d.canonryAgentJourney()!=null||d.serpCorpus()!=null;}
    static Derivation derive(Plan plan,SourceData j,SourceData s){
        if(!StoredImportEvaluator.REVISION_V38.equals(plan.evaluatorRevision())||!StoredImportEvaluator.n09SelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var js=selected(plan,JOINT_SOURCE);var ss=selected(plan,SERP_SOURCE);
        if(!Objects.equals(js,j==null?null:j.source())||!Objects.equals(ss,s==null?null:s.source()))throw invalid();
        if(j!=null){var v=j.joint();if(v==null||j.serpAdvanced()!=null||extraData(j)||!jointSnapshot(v.snapshot()).equals(js)||!v.context().projectId().equals(plan.projectId())||!v.context().configVersionId().equals(plan.configVersionId())||!v.context().catalogVersionId().equals(plan.catalogVersionId())||!v.context().selectedImportId().equals(js.importId())||!v.context().plannedAt().equals(plan.createdAt())||v.context().maxAgeDays()!=plan.maxAgeDays()||!Objects.equals(j.workspaceId(),v.context().workspaceId())||!GscQueryPageDayCsvParser.normalizedSha(v.receipt()).equals(js.normalizedSha256())||!GscJointStoredEvaluator.declarationSha(v.receipt()).equals(js.bindingRevision()))throw invalid();}
        if(s!=null){var v=s.serpAdvanced();if(v==null||s.joint()!=null||extraData(s)||!serpAdvancedSnapshot(v.snapshot()).equals(ss)||!v.context().projectId().equals(plan.projectId())||!v.context().configVersionId().equals(plan.configVersionId())||!v.context().catalogVersionId().equals(plan.catalogVersionId())||!v.context().importId().equals(ss.importId())||!v.context().planAt().equals(plan.createdAt())||v.context().maxAgeDays()!=plan.maxAgeDays()||!Objects.equals(s.workspaceId(),v.context().workspaceId())||j!=null&&!Objects.equals(j.workspaceId(),s.workspaceId()))throw invalid();SerpAdvancedStoredReceiptDecoder.validate(v.context(),v.snapshot(),v.receipt(),v.proof());}
        var p=plan.n09Policy();validatePolicy(p,j,s);
        if(j==null||s==null)return noData(ABSENT,j==null&&s==null?new String[]{"OWNER_SELECTED_GSC_JOINT_REPORT","OWNER_SELECTED_STANDALONE_SERP_REPORT"}:new String[]{j==null?"OWNER_SELECTED_GSC_JOINT_REPORT":"OWNER_SELECTED_STANDALONE_SERP_REPORT"});
        if(p==null)return noData(POLICY,"OWNER_DECLARED_N09_MARKET_SEED_POLICY");
        boolean staleJ="STALE".equals(js.freshness()),staleS="STALE".equals(ss.freshness());
        if(staleJ||staleS)return noData(STALE,staleJ&&staleS?new String[]{"FRESH_GSC_JOINT_REPORT","FRESH_STANDALONE_SERP_REPORT"}:new String[]{staleJ?"FRESH_GSC_JOINT_REPORT":"FRESH_STANDALONE_SERP_REPORT"});
        var jr=j.joint().receipt();var sr=s.serpAdvanced().receipt();
        if("CORRECTION_REPORTED".equals(sr.spellState()))return noData(CORRECTION,"SERP_WITHOUT_REPORTED_CORRECTION");
        if(!"ARRAY_RETAINED".equals(sr.nativeItemsState()))return noData(ITEMS,"RETAINED_NATIVE_SERP_ITEMS");
        var seed=jr.rows().stream().filter(x->x.ordinal()==p.seedRowOrdinal()).findFirst().orElse(null);
        if(!positive(seed))return noData(SEED,"RETAINED_POSITIVE_GSC_SEED_ROW");
        if(!seed.querySha256().equals(sr.querySha256()))return noData(QUERY,"EXACT_SEED_SERP_QUERY_IDENTITY");
        var pt=Instant.parse(sr.observedAt()).atZone(ZoneId.of("America/Los_Angeles")).toLocalDate();
        if(!seed.date().equals(pt)||pt.isBefore(jr.dateStart())||pt.isAfter(jr.dateEnd()))return noData(DAY,"SAME_REPORTED_PT_DAY");
        var byHash=new HashMap<String,GscQueryPageDayCsvParser.Row>();
        for(var row:jr.rows())if(positive(row)&&row.date().equals(seed.date())&&row.urlSha256().equals(seed.urlSha256())&&byHash.put(row.querySha256(),row)!=null)throw invalid();
        var seen=new HashSet<String>();var pairs=new ArrayList<Pair>();int eligible=0;
        for(var row:s.serpAdvanced().rows())if(row instanceof SerpAdvancedStoredEvaluator.QuestionRow q&&seen.add(q.question().questionSha256())){
            var r=byHash.get(q.question().questionSha256());if(r==null)continue;eligible++;
            if(pairs.size()<CAP){pairs.add(new Pair(new N09GscQuery(seed.ordinal(),r.ordinal(),q.flatOrdinal(),q.itemOrdinal(),q.question().questionOrdinal(),pt.toString(),r.impressions(),p.country(),p.device()),new N09SerpQuestion(seed.ordinal(),r.ordinal(),q.flatOrdinal(),q.itemOrdinal(),q.question().questionOrdinal(),pt.toString(),p.locationCode(),p.device(),sr.observedAt())));}
        }
        if(eligible==0)return noData(NO_PAIR,"RETAINED_N09_LITERAL_QUESTION_PAIRS");
        var refs=new ArrayList<EvidenceRef>();refs.add(new EvidenceRef(JOINT_SOURCE,js.importId(),SEED_KIND,seed.ordinal()));
        for(var pair:pairs){refs.add(new EvidenceRef(JOINT_SOURCE,js.importId(),QUERY_KIND,pair.n09GscQuery().gscRowOrdinal()));refs.add(new EvidenceRef(SERP_SOURCE,ss.importId(),SERP_KIND,pair.n09SerpQuestion().serpFlatOrdinal()));}
        return new Derivation(new Outcome(RULE,"COMPLETED","PARTIAL",false,List.of(POSITIVE),MISSING,List.copyOf(refs),1+2*eligible,2*(eligible-pairs.size())),new N09GscSeed(seed.ordinal(),pt.toString(),seed.impressions(),p.country(),p.device(),p.locationCode(),sr.observedAt()),pairs);
    }
}
