package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.*;
import ru.adops.app.connector.har.HarHttpComparisonReportParser;
import static ru.adops.app.StoredImportRepository.*;

/** Retained descriptive pairs only: no independent validator, redirect or body verification. */
final class RetainedHarHttpComparisonStoredEvaluator {
    static final String RULE_CONDITIONAL="M-24", RULE_LOWERCASE="M-X3", SOURCE="HAR_HTTP_COMPARISON_OWNER", KIND="HAR_HTTP_COMPARISON_PAIR";
    static final Set<String> RULES=Set.of(RULE_CONDITIONAL,RULE_LOWERCASE);
    static final String ABSENT="FRESH_COMPATIBLE_HAR_HTTP_COMPARISON_REQUIRED";
    static final String AGE="OWNER_DECLARED_HAR_PAIR_START";
    private static final String TRUST="OWNER_UPLOADED_UNVERIFIED";
    private static final ObjectMapper JSON=new ObjectMapper().setSerializationInclusion(JsonInclude.Include.ALWAYS);
    private static final List<String> CONDITIONAL_MISSING=List.of("INDEPENDENT_IF_MODIFIED_SINCE_BEHAVIOR","INDEPENDENT_NATIVE_REPORT_VERIFICATION","REPRESENTATIVE_RESOURCE_COVERAGE","VERIFIED_CACHEABILITY","VERIFIED_SERVER_CONDITIONAL_BEHAVIOR","VERIFIED_UNCHANGED_REPRESENTATION","VERIFIED_WIRE_HTTP_BODY");
    private static final List<String> LOWER_MISSING=List.of("INDEPENDENT_NATIVE_REPORT_VERIFICATION","REPRESENTATIVE_CASE_PATH_COVERAGE","VERIFIED_CANONICAL_LINK","VERIFIED_CASE_INSENSITIVE_ROUTE","VERIFIED_CONTENT_EQUIVALENCE","VERIFIED_REDIRECT_CHAIN_OR_CAUSALITY","VERIFIED_WIRE_HTTP");
    @JsonInclude(JsonInclude.Include.ALWAYS)
    record Snapshot(String source,UUID importId,UUID configVersionId,String sourceVersion,String normalizerRevision,String bindingRevision,String normalizedSha256,String importedAt,String observationAt,String ageBasis,String freshness,String sourceTrust,boolean populationCoverageKnown,boolean authorizesMetricPass,JsonNode receiptSummary) {
        Snapshot {receiptSummary=receiptSummary.deepCopy();}
        @Override public JsonNode receiptSummary(){return receiptSummary.deepCopy();}
        @Override public String toString(){return "HttpComparisonSnapshot[redacted]";}
    }
    record Context(UUID workspaceId,UUID projectId,UUID configVersionId,String catalogVersionId,UUID importId,Instant planAt,int maxAgeDays,String expectedOrigin){}
    record Proof(UUID previewId,String previewCreatedAt,String previewExpiresAt,String previewHash,String importCreatedAt,String requestSha256){}
    record Verified(Context context,Snapshot snapshot,HarHttpComparisonReportParser.Receipt receipt,Proof proof){
        @Override public String toString(){return "VerifiedHttpComparison[redacted]";}
    }
    sealed interface Observation permits Conditional,Lowercase {}
    record Conditional(String firstStartedAt,String secondStartedAt,int firstStatus,int secondStatus,String accept,String acceptLanguage,String acceptEncoding,String acceptCharset,List<String> varyNames,String baselineEtag,String baselineLastModified,String repeatIfNoneMatch,String repeatIfModifiedSince,String repeatEtag,String repeatLastModified,String repeatBodySize) implements Observation {Conditional{varyNames=List.copyOf(varyNames);}}
    record Lowercase(String firstStartedAt,String secondStartedAt,int firstStatus,int secondStatus,String accept,String acceptLanguage,String acceptEncoding,String acceptCharset,List<String> varyNames,String firstLocationState) implements Observation {Lowercase{varyNames=List.copyOf(varyNames);}}
    record Pair(int pairOrdinal,String family,int firstNativeOrdinal,int secondNativeOrdinal,String outcome,Observation observation){}
    private RetainedHarHttpComparisonStoredEvaluator(){}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid retained HTTP comparison proof");}
    private static void shape(JsonNode n,String...k){if(n==null||!n.isObject()||n.size()!=k.length||Arrays.stream(k).anyMatch(x->!n.has(x)))throw invalid();}
    private static String text(JsonNode n,String k){var v=n.get(k);if(v==null||!v.isTextual())throw invalid();return v.textValue();}
    private static String sha(JsonNode n,String k){var v=text(n,k);if(!v.matches("[a-f0-9]{64}"))throw invalid();return v;}
    private static UUID uuid(JsonNode n,String k){var s=text(n,k);var v=UUID.fromString(s);if(!v.toString().equals(s))throw invalid();return v;}
    private static Instant micro(String s){var v=Instant.parse(s);if(!HarHttpComparisonReportParser.timestamp(v).equals(s))throw invalid();return v;}
    private static String time(JsonNode n,String k){var s=text(n,k);micro(s);return s;}
    private static boolean flag(JsonNode n,String k){var v=n.get(k);if(v==null||!v.isBoolean()||v.booleanValue())throw invalid();return false;}
    private static int bounded(JsonNode n,String k,int min,int max){var v=n.get(k);if(v==null||!v.isIntegralNumber()||!v.canConvertToInt()||v.intValue()<min||v.intValue()>max)throw invalid();return v.intValue();}
    private static String nonemptySha(JsonNode n,String k){var v=sha(n,k);if(HarHttpComparisonReportParser.EMPTY_SHA.equals(v))throw invalid();return v;}
    private static int validateSummary(JsonNode n){
        shape(n,"receiptId","workspaceId","projectId","configVersionId","catalogVersionId","expectedOriginSha256","source","sourceVersion","normalizerRevision","bindingRevision","sourceTrust","authorizesMetricPass","populationCoverageKnown","parsedAt","fileSha256","fileBytes","bindingSha256","declarationSha256","normalizedSha256","nativeHarVersion","nativeFileSha256","nativeFileBytes","adapterRevision","creatorProduct","manifestFileSha256","manifestFileBytes","nativeEntriesCount","counts");
        for(String k:List.of("receiptId","workspaceId","projectId","configVersionId"))uuid(n,k);
        for(String k:List.of("expectedOriginSha256","fileSha256","nativeFileSha256","manifestFileSha256"))nonemptySha(n,k);
        for(String k:List.of("bindingSha256","declarationSha256","normalizedSha256"))sha(n,k);
        time(n,"parsedAt");flag(n,"authorizesMetricPass");flag(n,"populationCoverageKnown");
        if(!HarHttpComparisonReportParser.CATALOG.equals(text(n,"catalogVersionId"))||!SOURCE.equals(text(n,"source"))||!TRUST.equals(text(n,"sourceTrust"))||!HarHttpComparisonReportParser.SOURCE_VERSION.equals(text(n,"sourceVersion"))||!HarHttpComparisonReportParser.NORMALIZER_REVISION.equals(text(n,"normalizerRevision"))||!HarHttpComparisonReportParser.BINDING_REVISION.equals(text(n,"bindingRevision"))||
            !HarHttpComparisonReportParser.ADAPTER_REVISION.equals(text(n,"adapterRevision"))||!"1.2".equals(text(n,"nativeHarVersion"))||!"WEBINSPECTOR_WEBKIT_537_36".equals(text(n,"creatorProduct")))throw invalid();
        bounded(n,"fileBytes",HarHttpComparisonReportParser.MIN_FILE_BYTES,HarHttpComparisonReportParser.MAX_FILE_BYTES);bounded(n,"nativeFileBytes",1,HarHttpComparisonReportParser.MAX_NATIVE_BYTES);bounded(n,"manifestFileBytes",1,8192);
        int entries=bounded(n,"nativeEntriesCount",2,2000);var c=n.get("counts");
        shape(c,"declaredPairCount","conditionalPairCount","lowercasePairCount","retainedPairCount","unavailablePairCount","conditional304Count","conditional200Count","lowercase301Count","lowercaseBoth200Count");
        int declared=bounded(c,"declaredPairCount",1,50),conditional=bounded(c,"conditionalPairCount",0,25),lower=bounded(c,"lowercasePairCount",0,25),retained=bounded(c,"retainedPairCount",0,50),unavailable=bounded(c,"unavailablePairCount",0,50),c304=bounded(c,"conditional304Count",0,25),c200=bounded(c,"conditional200Count",0,25),l301=bounded(c,"lowercase301Count",0,25),l200=bounded(c,"lowercaseBoth200Count",0,25);
        if(declared!=conditional+lower||declared!=retained+unavailable||retained!=c304+c200+l301+l200||c304+c200>conditional||l301+l200>lower||2*conditional>entries||2*lower>entries)throw invalid();
        return retained;
    }
    static Snapshot snapshot(JsonNode n){
        shape(n,"source","importId","configVersionId","sourceVersion","normalizerRevision","bindingRevision","normalizedSha256","importedAt","observationAt","ageBasis","freshness","sourceTrust","populationCoverageKnown","authorizesMetricPass","receiptSummary");
        var observed=n.get("observationAt").isNull()?null:time(n,"observationAt");
        var summary=n.get("receiptSummary");
        int retained=validateSummary(summary);
        if((retained==0)!=(observed==null)||observed!=null&&!observed.endsWith("000Z"))throw invalid();
        var result=new Snapshot(text(n,"source"),uuid(n,"importId"),uuid(n,"configVersionId"),text(n,"sourceVersion"),text(n,"normalizerRevision"),text(n,"bindingRevision"),sha(n,"normalizedSha256"),time(n,"importedAt"),observed,text(n,"ageBasis"),text(n,"freshness"),text(n,"sourceTrust"),flag(n,"populationCoverageKnown"),flag(n,"authorizesMetricPass"),summary);
        if(!SOURCE.equals(result.source())||!TRUST.equals(result.sourceTrust())||!"owner-upload-v1".equals(result.sourceVersion())||!"devtools-har-1.2-http-comparison-v1".equals(result.normalizerRevision())||!"har-http-comparison-binding-v1".equals(result.bindingRevision())||
            !result.configVersionId().equals(uuid(summary,"configVersionId"))||result.importId().equals(uuid(summary,"receiptId"))||!result.normalizedSha256().equals(sha(summary,"normalizedSha256"))||
            micro(text(summary,"parsedAt")).isAfter(micro(result.importedAt()))||observed==null&&(!"UNKNOWN".equals(result.ageBasis())||!"UNKNOWN".equals(result.freshness()))||observed!=null&&(!AGE.equals(result.ageBasis())||!Set.of("FRESH","STALE").contains(result.freshness())||micro(observed).isAfter(micro(result.importedAt()))))throw invalid();
        return result;
    }
    static Verified decode(Context c,JsonNode n){
        shape(n,"source","receipt","proof");
        var s=snapshot(n.get("source"));
        var r=HarHttpComparisonReportParser.decodeReceipt(n.get("receipt"));
        JsonNode p=n.get("proof");
        shape(p,"previewId","previewCreatedAt","previewExpiresAt","previewHash","importCreatedAt","requestSha256");
        var proof=new Proof(uuid(p,"previewId"),time(p,"previewCreatedAt"),time(p,"previewExpiresAt"),sha(p,"previewHash"),time(p,"importCreatedAt"),sha(p,"requestSha256"));
        validate(c,s,r,proof);
        return new Verified(c,s,r,proof);
    }
    static void validate(Context c,Snapshot s,HarHttpComparisonReportParser.Receipt r,Proof proof){
        if(c==null||s==null||r==null||proof==null||c.workspaceId()==null||c.projectId()==null||c.configVersionId()==null||c.importId()==null||c.planAt()==null||c.maxAgeDays()<1||c.maxAgeDays()>90||!c.workspaceId().equals(r.workspaceId())||!c.projectId().equals(r.projectId())||!c.configVersionId().equals(r.configVersionId())||!c.catalogVersionId().equals(r.catalogVersionId())||!c.configVersionId().equals(s.configVersionId())||!c.importId().equals(s.importId())||!r.receiptId().equals(proof.previewId())||c.importId().equals(r.receiptId())||!proof.importCreatedAt().equals(s.importedAt())||!r.normalizedSha256().equals(s.normalizedSha256())||!HarHttpComparisonReportParser.summary(r).equals(s.receiptSummary()))throw invalid();
        try{
            if(!Objects.equals(r,HarHttpComparisonReportParser.decodeReceipt(JSON.valueToTree(r))))throw invalid();
            HarHttpComparisonReportParser.verifyOrigin(r,c.expectedOrigin());
        }catch(RuntimeException malformed){throw invalid();}
        if(proof.previewHash()==null||!proof.previewHash().matches("[a-f0-9]{64}")||proof.requestSha256()==null||!proof.requestSha256().matches("[a-f0-9]{64}"))throw invalid();
        var preview=micro(proof.previewCreatedAt());var expiry=micro(proof.previewExpiresAt());var imported=micro(proof.importCreatedAt());
        if(!expiry.equals(preview.plusSeconds(900))||imported.isBefore(preview)||!imported.isBefore(expiry)||imported.isAfter(c.planAt())||micro(r.parsedAt()).isAfter(preview))throw invalid();
        Instant oldest=null;for(var pair:r.pairs())if(pair.observation()!=null){var first=micro(pair.observation().firstStartedAt());var second=micro(pair.observation().secondStartedAt());if(second.isAfter(preview))throw invalid();if(oldest==null||first.isBefore(oldest))oldest=first;}
        var anchor=oldest==null?null:HarHttpComparisonReportParser.timestamp(oldest);
        var freshness=oldest==null?"UNKNOWN":oldest.isBefore(c.planAt().minusSeconds(Math.min(30,c.maxAgeDays())*86400L))?"STALE":"FRESH";
        if(!Objects.equals(anchor,s.observationAt())||!freshness.equals(s.freshness())||!(oldest==null?"UNKNOWN":AGE).equals(s.ageBasis()))throw invalid();
        // Full original parser has independently checked file/manifest/binding/declaration/normalized digests.
        // V081 SQL re-proves actor/key derived preview and request hashes, not available in this projection.
    }
    static boolean validRef(EvidenceRef r){return r!=null&&SOURCE.equals(r.source())&&KIND.equals(r.kind())&&r.importId()!=null&&r.ordinal()!=null&&r.ordinal()>=1&&r.ordinal()<=50;}
    static Pair pair(Verified v,int ordinal){
        if(v==null||ordinal<1||ordinal>v.receipt().pairs().size()||!"FRESH".equals(v.snapshot().freshness()))throw invalid();
        var p=v.receipt().pairs().get(ordinal-1);var o=p.observation();Observation projected;
        if(o instanceof HarHttpComparisonReportParser.ConditionalObservation x)projected=new Conditional(x.firstStartedAt(),x.secondStartedAt(),x.firstStatus(),x.secondStatus(),x.accept(),x.acceptLanguage(),x.acceptEncoding(),x.acceptCharset(),x.varyNames(),x.baselineEtag(),x.baselineLastModified(),x.repeatIfNoneMatch(),x.repeatIfModifiedSince(),x.repeatEtag(),x.repeatLastModified(),x.repeatBodySize());
        else if(o instanceof HarHttpComparisonReportParser.LowercaseObservation x)projected=new Lowercase(x.firstStartedAt(),x.secondStartedAt(),x.firstStatus(),x.secondStatus(),x.accept(),x.acceptLanguage(),x.acceptEncoding(),x.acceptCharset(),x.varyNames(),x.firstLocationState());
        else throw invalid();
        return new Pair(ordinal,p.family(),p.firstNativeOrdinal(),p.secondNativeOrdinal(),p.outcome(),projected);
    }
    static String family(String rule){if(RULE_CONDITIONAL.equals(rule))return "CONDITIONAL_GET";if(RULE_LOWERCASE.equals(rule))return "LOWERCASE_REDIRECT";throw invalid();}
    static Outcome outcome(Plan plan,String rule,SourceData data){
        if(!StoredImportEvaluator.REVISION_V39.equals(plan.evaluatorRevision())||!plan.ruleIds().contains(rule)||!RULES.contains(rule))throw invalid();
        var selected=plan.sources().stream().filter(x->SOURCE.equals(x.source())).findFirst().orElse(null);
        if(!Objects.equals(selected,data==null?null:data.source()))throw invalid();
        boolean conditional=RULE_CONDITIONAL.equals(rule);var missing=new TreeSet<>(conditional?CONDITIONAL_MISSING:LOWER_MISSING);
        var refs=new ArrayList<EvidenceRef>();String reason;
        if(data==null){reason=ABSENT;missing.add("FRESH_COMPATIBLE_IMPORT");}
        else {
            var v=data.httpComparison();if(v==null||v.context()==null||v.snapshot()==null||v.receipt()==null||v.proof()==null||!httpComparisonData(v).equals(data)||!Objects.equals(v.snapshot(),selected.httpComparison())||!Objects.equals(data.workspaceId(),v.context().workspaceId())||!plan.projectId().equals(v.context().projectId())||!plan.configVersionId().equals(v.context().configVersionId())||!plan.catalogVersionId().equals(v.context().catalogVersionId())||!plan.createdAt().equals(v.context().planAt())||plan.maxAgeDays()!=v.context().maxAgeDays())throw invalid();
            validate(v.context(),v.snapshot(),v.receipt(),v.proof());
            for(int i=0;i<v.receipt().pairs().size();i++){var p=v.receipt().pairs().get(i);if(family(rule).equals(p.family())&&p.observation()!=null)refs.add(new EvidenceRef(SOURCE,selected.importId(),KIND,i+1));}
            if(refs.isEmpty()){reason=conditional?"NO_RETAINED_CONDITIONAL_HTTP_PAIR":"NO_RETAINED_LOWERCASE_HTTP_PAIR";missing.add(conditional?"RETAINED_CONDITIONAL_HTTP_PAIR":"RETAINED_LOWERCASE_HTTP_PAIR");}
            else if(!"FRESH".equals(v.snapshot().freshness())){reason=ABSENT;missing.add("FRESH_COMPATIBLE_IMPORT");refs.clear();}
            else reason=conditional?"RETAINED_CONDITIONAL_HTTP_PAIRS":"RETAINED_LOWERCASE_HTTP_PAIRS";
        }
        if(refs.size()>25)throw invalid();
        return new Outcome(rule,"COMPLETED",refs.isEmpty()?"NO_DATA":"PARTIAL",false,List.of(reason),List.copyOf(missing),List.copyOf(refs),refs.size(),0);
    }
}
