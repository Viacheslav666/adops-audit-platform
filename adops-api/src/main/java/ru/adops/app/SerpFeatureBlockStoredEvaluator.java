package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.*;
import static ru.adops.app.StoredImportRepository.*;

/** V33 positive retained top-level SERP feature observation, not an intent/page/coverage assessment. */
final class SerpFeatureBlockStoredEvaluator {
    static final String RULE="N-04",SOURCE=SerpAdvancedStoredEvaluator.SOURCE,KIND="SERP_FEATURE_BLOCK";
    static final String ABSENT="OWNER_SELECTED_SERP_REPORT_REQUIRED",STALE="FRESH_COMPATIBLE_SERP_REPORT_REQUIRED",
        CORRECTED="SERP_QUERY_CORRECTION_REPORTED",EMPTY="NO_RETAINED_SERP_FEATURE_BLOCK",POSITIVE="RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS";
    private static final Set<String> TYPES=Set.of("FEATURED_SNIPPET","PEOPLE_ALSO_ASK");
    private static final List<String> MISSING=List.of("APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","CONTENT_TYPE_CLASSIFICATION",
        "INDEPENDENT_NATIVE_SERP_VERIFICATION","LOCAL_PACK_OBSERVATIONS","MANUAL_AMBIGUOUS_INTENT_REVIEW",
        "REPRESENTATIVE_SERP_COVERAGE","TARGET_PAGE_CONTENT_EVIDENCE","VERIFIED_QUERY_INTENT_MATCH");
    private SerpFeatureBlockStoredEvaluator(){}
    record FeatureBlock(int itemOrdinal,String blockType,String observedAt){
        FeatureBlock{if(itemOrdinal<1||itemOrdinal>500||blockType==null||!TYPES.contains(blockType))throw invalid();seconds(observedAt);}
    }
    private static Instant seconds(String text){
        try{Instant at=Instant.parse(text);if(at.getNano()!=0||at.isBefore(Instant.EPOCH)||at.isAfter(Instant.parse("9999-12-31T23:59:59Z"))||!at.toString().equals(text))throw invalid();return at;}
        catch(RuntimeException e){throw invalid();}
    }
    static FeatureBlock parseBlock(JsonNode raw){
        if(raw==null||!raw.isObject()||raw.size()!=3||!raw.path("itemOrdinal").isIntegralNumber()||!raw.path("itemOrdinal").canConvertToInt()||
            !raw.path("blockType").isTextual()||!raw.path("observedAt").isTextual())throw invalid();
        return new FeatureBlock(raw.path("itemOrdinal").intValue(),raw.path("blockType").textValue(),raw.path("observedAt").textValue());
    }
    static List<FeatureBlock> derive(SerpAdvancedStoredEvaluator.Verified source){
        if(source==null)throw invalid();
        var r=source.receipt();var at=seconds(r.observedAt());var context=source.context();
        if(at.isAfter(context.planAt())||!(at.isBefore(context.threshold())?"STALE":"FRESH").equals(source.snapshot().freshness()))throw invalid();
        if(!"FRESH".equals(source.snapshot().freshness())||"CORRECTION_REPORTED".equals(r.spellState()))return List.of();
        if(!"NONE_REPORTED".equals(r.spellState()))throw invalid();
        int last=0,featured=0,paa=0;var out=new ArrayList<FeatureBlock>();
        for(var item:r.items()){
            if(item.itemOrdinal()<=last||item.itemOrdinal()>r.nativeItemsCount()||item.itemOrdinal()>500)throw invalid();
            last=item.itemOrdinal();
            if("FEATURED_SNIPPET".equals(item.type()))featured++;
            else if("PEOPLE_ALSO_ASK".equals(item.type()))paa++;
            else continue;
            out.add(new FeatureBlock(last,item.type(),r.observedAt()));
        }
        if(out.size()>100||featured!=r.counts().featuredSnippetItems()||paa!=r.counts().paaItems())throw invalid();
        return List.copyOf(out);
    }
    static FeatureBlock evidence(SerpAdvancedStoredEvaluator.Verified source,int originalOrdinal){
        return derive(source).stream().filter(x->x.itemOrdinal()==originalOrdinal).findFirst().orElseThrow(SerpFeatureBlockStoredEvaluator::invalid);
    }
    private static SerpAdvancedStoredEvaluator.Snapshot snapshot(Plan plan,SourceSnapshot ss){
        if(ss==null||!SOURCE.equals(ss.source())||!plan.configVersionId().equals(ss.configVersionId())||ss.serpAdvanced()==null)throw invalid();
        var s=ss.serpAdvanced();
        if(!serpAdvancedSnapshot(s).equals(ss)||
            !plan.projectId().toString().equals(s.receipt().path("projectId").textValue())||!plan.catalogVersionId().equals(s.receipt().path("catalogVersionId").textValue())||
            ss.importedAt().isAfter(plan.createdAt())||ss.observationAt().isAfter(plan.createdAt())||plan.maxAgeDays()<1||plan.maxAgeDays()>90||
            !(ss.observationAt().isBefore(plan.createdAt().minusSeconds(Math.min(30,plan.maxAgeDays())*86400L))?"STALE":"FRESH").equals(ss.freshness()))throw invalid();
        return s;
    }
    static Outcome outcome(Plan plan,SourceData data){
        if(!StoredImportEvaluator.featureRule(plan.evaluatorRevision(),RULE)||!plan.ruleIds().contains(RULE)||
            !StoredImportEvaluator.featureSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var ss=plan.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null);
        if(ss==null){if(data!=null)throw invalid();return result(ABSENT,List.of());}
        if(data==null||!ss.equals(data.source())||data.serpAdvanced()==null)throw invalid();
        var v=data.serpAdvanced();var c=v.context();
        if(!snapshot(plan,ss).equals(v.snapshot())||!Objects.equals(data.workspaceId(),c.workspaceId())||!plan.projectId().equals(c.projectId())||
            !plan.configVersionId().equals(c.configVersionId())||!plan.catalogVersionId().equals(c.catalogVersionId())||
            !ss.importId().equals(c.importId())||!plan.createdAt().equals(c.planAt())||plan.maxAgeDays()!=c.maxAgeDays())throw invalid();
        var blocks=derive(v);
        var refs=blocks.stream().map(b->new EvidenceRef(SOURCE,ss.importId(),KIND,b.itemOrdinal())).toList();
        return result(reason(ss,refs.size()),refs);
    }
    private static String reason(SourceSnapshot ss,int count){
        if(ss==null)return ABSENT;
        if("STALE".equals(ss.freshness()))return STALE;
        if(!"FRESH".equals(ss.freshness()))throw invalid();
        String spell=ss.serpAdvanced().receipt().path("spellState").textValue();
        if("CORRECTION_REPORTED".equals(spell))return CORRECTED;
        if(!"NONE_REPORTED".equals(spell))throw invalid();
        return count==0?EMPTY:POSITIVE;
    }
    private static Outcome result(String reason,List<EvidenceRef> refs){
        var missing=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->missing.add("OWNER_SELECTED_SERP_REPORT");
            case STALE->missing.add("FRESH_COMPATIBLE_SERP_REPORT");
            case CORRECTED->missing.add("UNCORRECTED_REPORTED_QUERY_CONTEXT");
            case EMPTY->missing.add("RETAINED_SERP_FEATURE_BLOCKS");
            case POSITIVE->{}
            default->throw invalid();
        }
        return new Outcome(RULE,"COMPLETED",POSITIVE.equals(reason)?"PARTIAL":"NO_DATA",false,List.of(reason),List.copyOf(missing),refs,refs.size(),0);
    }
    /** Structural check only; actual independent full source derivation is compared at launch/read. */
    static void validateResult(Plan plan,Outcome o,SourceSnapshot ss){
        if(!StoredImportEvaluator.featureRule(plan.evaluatorRevision(),RULE)||!plan.ruleIds().contains(RULE)||
            !StoredImportEvaluator.featureSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(x->new SourceSelection(x.source(),x.importId())).toList())||
            !Objects.equals(ss,plan.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null)))throw invalid();
        int f=0,maxOrdinal=0;
        if(ss!=null){
            var s=snapshot(plan,ss);var r=s.receipt();maxOrdinal=r.path("nativeItemsCount").intValue();
            if("FRESH".equals(ss.freshness())&&"NONE_REPORTED".equals(r.path("spellState").textValue())){
                var c=r.path("counts");f=c.path("featuredSnippetItems").intValue()+c.path("paaItems").intValue();
            }
        }
        if(f<0||f>100||o.evidence().size()!=f)throw invalid();
        int last=0;for(var ref:o.evidence()){
            if(ss==null||!SOURCE.equals(ref.source())||!ss.importId().equals(ref.importId())||!KIND.equals(ref.kind())||
                ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>maxOrdinal||ref.ordinal()>500)throw invalid();
            last=ref.ordinal();
        }
        if(!result(reason(ss,f),o.evidence()).equals(o))throw invalid();
    }
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid retained SERP feature blocks");}
}
