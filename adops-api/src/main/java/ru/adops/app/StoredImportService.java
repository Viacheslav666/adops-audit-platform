package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import static ru.adops.app.StoredImportRepository.*;

/** No provider dependencies: plan and launch use the same local transaction and server-owned evaluator. */
@Service
final class StoredImportService {
    static final String MODE="STORED_IMPORT_ONLY";
    private final StoredImportRepository repo;
    private final StoredImportEvaluator evaluator=new StoredImportEvaluator();
    StoredImportService(StoredImportRepository repo){this.repo=repo;}
    record PlanView(UUID planId,String planHash,UUID projectId,UUID configVersionId,String catalogVersionId,
        Instant createdAt,Instant expiresAt,String mode,List<String> ruleIds,List<SourceView> sources,
        int maxAgeDays,List<String> importantUrlSha256,List<String> supportedRuleIds,List<String> unsupportedRuleIds,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision){}
    record SourceView(String source,UUID importId,UUID configVersionId,String sourceVersion,String normalizerRevision,String bindingRevision,String normalizedSha256,Instant importedAt,Instant observationAt,String ageBasis,String freshness,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) String propertySha256,@JsonInclude(JsonInclude.Include.NON_NULL) String expectedDomain,
      @JsonInclude(JsonInclude.Include.NON_NULL) String searchType,@JsonInclude(JsonInclude.Include.NON_NULL) String scope,@JsonInclude(JsonInclude.Include.NON_NULL) LocalDate startDate,
      @JsonInclude(JsonInclude.Include.NON_NULL) LocalDate endDate,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean ownerDeclaredFinal,
      @JsonInclude(JsonInclude.Include.NON_NULL) String propertyKind,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode country,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode device,
      @JsonInclude(JsonInclude.Include.NON_NULL) String attribution,@JsonInclude(JsonInclude.Include.NON_NULL) String propertyIdSha256,@JsonInclude(JsonInclude.Include.NON_NULL) String originSha256,
      @JsonInclude(JsonInclude.Include.NON_NULL) String expectedOrigin,@JsonInclude(JsonInclude.Include.NON_NULL) String propertyTimezone,@JsonInclude(JsonInclude.Include.NON_NULL) String sessionSource,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sessionMedium,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean confirmSingleWebHostname,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean confirmOnlyDeclaredFilters,
      @JsonInclude(JsonInclude.Include.NON_NULL) String thresholding,@JsonInclude(JsonInclude.Include.NON_NULL) String sampling){}
    record EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,@JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode analyticsRow){}
    record Coverage(int numerator,int denominator,double value){}
    record RunView(UUID runId,UUID projectId,UUID planId,String mode,String status,UUID configVersionId,String catalogVersionId,
        Instant createdAt,Instant finishedAt,int selected,Map<String,Integer> executionCounts,Map<String,Integer> verdictCounts,
        Coverage coverage,int informative,Double quality,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision){}
    PlanView create(UUID ws,UUID project,String actor,JsonNode raw){
        exact(raw,"configVersionId","catalogVersionId","ruleIds","sourceImports","maxAgeDays","importantUrlSha256");
        UUID config=uuid(raw,"configVersionId");String catalog=str(raw,"catalogVersionId",128);
        List<String> rules=PlanOnlyValidation.ids(strings(raw,"ruleIds",184,64));
        var input=array(raw,"sourceImports",8);if(input.isEmpty())throw bad();
        List<SourceSelection> sources=new ArrayList<>();Set<String> seen=new HashSet<>();Set<UUID> ga4Ids=new HashSet<>();
        for(var s:input){exact(s,"source","importId");String source=str(s,"source",32);
            if(!Set.of("CRAWLSEO","OPENSEO","CANONRY","ELMO","GSC_PAGE_CSV","GSC_QUERY_CSV","GA4_LANDING_CURRENT_CSV","GA4_LANDING_BASELINE_CSV").contains(source)||!seen.add(source))throw bad();
            UUID id=uuid(s,"importId");if(source.startsWith("GA4_")&&!ga4Ids.add(id))throw bad();sources.add(new SourceSelection(source,id));}
        var age=raw.get("maxAgeDays");if(!age.isIntegralNumber()||!age.canConvertToInt()||age.intValue()<1||age.intValue()>90)throw bad();
        List<String> hashes=strings(raw,"importantUrlSha256",100,64);
        if(hashes.stream().anyMatch(x->!x.matches("[a-f0-9]{64}"))||new HashSet<>(hashes).size()!=hashes.size())throw bad();
        return plan(repo.createPlan(ws,project,actor,config,catalog,rules,sources.stream().sorted(Comparator.comparing(SourceSelection::source)).toList(),
            age.intValue(),hashes.stream().sorted().toList()));
    }
    PlanView getPlan(UUID ws,UUID project,String actor,UUID id){
        return plan(repo.getPlan(ws,project,actor,id));
    }
    RunView launch(UUID ws,UUID project,String actor,String key,JsonNode raw){
        exact(raw,"planId","planHash");
        String hash=str(raw,"planHash",64);if(!hash.matches("[a-f0-9]{64}"))throw bad();
        if(key==null||!key.matches("[A-Za-z0-9._:-]{16,128}"))throw PlanOnlyProblem.bad("INVALID_IDEMPOTENCY_KEY","Idempotency-Key must be 16–128 ASCII characters");
        return run(repo.launch(ws,project,actor,uuid(raw,"planId"),hash,key,evaluator::evaluate));
    }
    ScopeModels.Items<RunView> history(UUID ws,UUID project,String actor){
        var history=repo.listRuns(ws,project,actor);
        return new ScopeModels.Items<>(history.items().stream().map(StoredImportService::run).toList(),history.total());
    }
    RunView get(UUID ws,UUID project,String actor,UUID runId){return run(repo.getRun(ws,project,actor,runId));}
    ScopeModels.Items<RuleView> rules(UUID ws,UUID project,String actor,UUID runId){var list=repo.rules(ws,project,actor,runId);return new ScopeModels.Items<>(list,list.size());}
    ScopeModels.Items<EvidenceView> evidence(UUID ws,UUID project,String actor,UUID runId){var list=repo.evidence(ws,project,actor,runId);return new ScopeModels.Items<>(list.stream().map(x->new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),manual(x.source())?"OWNER_UPLOADED_UNVERIFIED":null,x.analyticsRow())).toList(),list.size());}
    private static PlanView plan(Plan p){return new PlanView(p.planId(),p.planHash(),p.projectId(),p.configVersionId(),p.catalogVersionId(),p.createdAt(),p.expiresAt(),MODE,
        p.ruleIds(),p.sources().stream().map(StoredImportService::source).toList(),p.maxAgeDays(),p.importantUrlSha256(),p.supportedRuleIds(),p.unsupportedRuleIds(),revision(p.evaluatorRevision()));}
    private static RunView run(Run r){
        return new RunView(r.runId(),r.projectId(),r.planId(),MODE,r.status(),r.configVersionId(),r.catalogVersionId(),r.createdAt(),r.finishedAt(),
            r.selected(),r.executionCounts(),r.verdictCounts(),new Coverage(0,r.selected(),0),0,null,revision(r.evaluatorRevision()));
    }
    private static String revision(String r){return StoredImportEvaluator.REVISION_V2.equals(r)||StoredImportEvaluator.REVISION_V3.equals(r)||StoredImportEvaluator.REVISION_V4.equals(r)?r:null;}
    private static SourceView source(SourceSnapshot s){return new SourceView(s.source(),s.importId(),s.configVersionId(),s.sourceVersion(),s.normalizerRevision(),s.bindingRevision(),s.normalizedSha256(),s.importedAt(),s.observationAt(),s.ageBasis(),s.freshness(),s.sourceTrust(),s.propertySha256(),s.expectedDomain(),s.searchType(),s.scope(),s.startDate(),s.endDate(),s.ownerDeclaredFinal(),s.propertyKind(),queryField(s,s.country()),queryField(s,s.device()),s.attribution(),s.propertyIdSha256(),s.originSha256(),s.expectedOrigin(),s.propertyTimezone(),s.sessionSource(),s.sessionMedium(),s.confirmSingleWebHostname(),s.confirmOnlyDeclaredFilters(),s.thresholding(),s.sampling());}
    private static boolean manual(String s){return s.equals("GSC_PAGE_CSV")||s.equals("GSC_QUERY_CSV")||s.equals("GA4_LANDING_CURRENT_CSV")||s.equals("GA4_LANDING_BASELINE_CSV");}
    private static JsonNode queryField(SourceSnapshot s,String value){return !s.source().equals("GSC_QUERY_CSV")?null:value==null?com.fasterxml.jackson.databind.node.NullNode.getInstance():com.fasterxml.jackson.databind.node.TextNode.valueOf(value);}
    private static PlanOnlyProblem bad(){return PlanOnlyProblem.bad("INVALID_REQUEST","Select exact stored completed import identifiers, config/catalog, and bounded rule inputs");}
    private static void exact(JsonNode n,String... fields){if(n==null||!n.isObject()||n.size()!=fields.length||!Arrays.stream(fields).allMatch(n::hasNonNull))throw bad();}
    private static JsonNode array(JsonNode n,String key,int max){var a=n.get(key);if(a==null||!a.isArray()||a.size()>max)throw bad();return a;}
    private static String str(JsonNode n,String key,int max){var s=n.get(key);if(s==null||!s.isTextual()||s.textValue().isBlank()||s.textValue().length()>max)throw bad();return s.textValue();}
    private static UUID uuid(JsonNode n,String key){
        String s=str(n,key,36);try{UUID u=UUID.fromString(s);if(!u.toString().equalsIgnoreCase(s))throw new IllegalArgumentException();return u;}
        catch(IllegalArgumentException ex){throw bad();}
    }
    private static List<String> strings(JsonNode n,String key,int max,int maxLen){
        List<String> result=new ArrayList<>();for(var s:array(n,key,max)){if(!s.isTextual()||s.textValue().isBlank()||s.textValue().length()>maxLen)throw bad();result.add(s.textValue());}
        return List.copyOf(result);
    }
}
