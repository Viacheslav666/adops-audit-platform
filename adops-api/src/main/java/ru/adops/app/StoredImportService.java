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
        Instant createdAt,Instant expiresAt,String mode,List<String> ruleIds,List<? extends SourceProjection> sources,
        int maxAgeDays,List<String> importantUrlSha256,List<String> supportedRuleIds,List<String> unsupportedRuleIds,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> graphPolicies,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> jointPolicies,@JsonInclude(JsonInclude.Include.NON_NULL) ElmoLeaderStoredEvaluator.Policy elmoLeaderPolicy,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.Policy n09Policy){
        PlanView(UUID planId,String planHash,UUID projectId,UUID configVersionId,String catalogVersionId,
        Instant createdAt,Instant expiresAt,String mode,List<String> ruleIds,List<? extends SourceProjection> sources,
        int maxAgeDays,List<String> importantUrlSha256,List<String> supportedRuleIds,List<String> unsupportedRuleIds,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> graphPolicies,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> jointPolicies,@JsonInclude(JsonInclude.Include.NON_NULL) ElmoLeaderStoredEvaluator.Policy elmoLeaderPolicy){this(planId,planHash,projectId,configVersionId,catalogVersionId,createdAt,expiresAt,mode,ruleIds,sources,maxAgeDays,importantUrlSha256,supportedRuleIds,unsupportedRuleIds,evaluatorRevision,graphPolicies,jointPolicies,elmoLeaderPolicy,null);}
        PlanView(UUID planId,String planHash,UUID projectId,UUID configVersionId,String catalogVersionId,
        Instant createdAt,Instant expiresAt,String mode,List<String> ruleIds,List<? extends SourceProjection> sources,
        int maxAgeDays,List<String> importantUrlSha256,List<String> supportedRuleIds,List<String> unsupportedRuleIds,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> graphPolicies,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> jointPolicies){this(planId,planHash,projectId,configVersionId,catalogVersionId,createdAt,expiresAt,mode,ruleIds,sources,maxAgeDays,importantUrlSha256,supportedRuleIds,unsupportedRuleIds,evaluatorRevision,graphPolicies,jointPolicies,null);}
        PlanView(UUID planId,String planHash,UUID projectId,UUID configVersionId,String catalogVersionId,
        Instant createdAt,Instant expiresAt,String mode,List<String> ruleIds,List<? extends SourceProjection> sources,
        int maxAgeDays,List<String> importantUrlSha256,List<String> supportedRuleIds,List<String> unsupportedRuleIds,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision,@JsonInclude(JsonInclude.Include.NON_NULL) List<Map<String,Object>> graphPolicies){this(planId,planHash,projectId,configVersionId,catalogVersionId,createdAt,expiresAt,mode,ruleIds,sources,maxAgeDays,importantUrlSha256,supportedRuleIds,unsupportedRuleIds,evaluatorRevision,graphPolicies,null);}
    }
    sealed interface SourceProjection permits SourceView,LighthouseSourceView,Ga4AiReferralSourceView,BrowserComparisonSourceView,SerpAdvancedSourceView,LighthouseDeliverySourceView,HarImageResponseSourceView,CanonryTrafficEventsSourceView,ElmoAgentReadinessSourceView,ElmoArticlePassagesSourceView,HarVideoResponseSourceView,ElmoAuditManifestSourceView,CanonryAgentJourneySourceView,SerpCorpusSourceView,CrawlSeoSourceView,HttpComparisonSourceView{}
    record HttpComparisonSourceView(RetainedHarHttpComparisonStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public RetainedHarHttpComparisonStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record CrawlSeoSourceView(JsonNode snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public JsonNode wire(){return snapshot.deepCopy();}
    }
    record SerpCorpusSourceView(SerpCorpusOverlapStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public SerpCorpusOverlapStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record CanonryAgentJourneySourceView(CanonryAgentJourneyStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public CanonryAgentJourneyStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record ElmoAuditManifestSourceView(ElmoAuditManifestStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public ElmoAuditManifestStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record HarVideoResponseSourceView(HarVideoResponseStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public HarVideoResponseStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record ElmoArticlePassagesSourceView(ElmoArticlePassagesStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public ElmoArticlePassagesStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record ElmoAgentReadinessSourceView(ElmoAgentReadinessStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public ElmoAgentReadinessStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record CanonryTrafficEventsSourceView(CanonryTrafficEventsStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public CanonryTrafficEventsStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record HarImageResponseSourceView(HarImageResponseStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public HarImageResponseStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record LighthouseDeliverySourceView(LighthouseDeliveryStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public LighthouseDeliveryStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record SerpAdvancedSourceView(SerpAdvancedStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public SerpAdvancedStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record BrowserComparisonSourceView(BrowserComparisonStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public BrowserComparisonStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    /** New-only projection; no wide legacy nulls or provider fields on Lighthouse. */
    record LighthouseSourceView(LighthouseStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public LighthouseStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    /** V9 only: exact 39-field source version; no raw origin or legacy provider fields. */
    record Ga4AiReferralSourceView(Ga4AiReferralStoredEvaluator.Snapshot snapshot) implements SourceProjection{
        @com.fasterxml.jackson.annotation.JsonValue public Ga4AiReferralStoredEvaluator.Snapshot wire(){return snapshot;}
    }
    record SourceView(String source,UUID importId,UUID configVersionId,String sourceVersion,String normalizerRevision,String bindingRevision,String normalizedSha256,Instant importedAt,Instant observationAt,String ageBasis,String freshness,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) String propertySha256,@JsonInclude(JsonInclude.Include.NON_NULL) String expectedDomain,
      @JsonInclude(JsonInclude.Include.NON_NULL) String searchType,@JsonInclude(JsonInclude.Include.NON_NULL) String scope,@JsonInclude(JsonInclude.Include.NON_NULL) LocalDate startDate,
      @JsonInclude(JsonInclude.Include.NON_NULL) LocalDate endDate,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean ownerDeclaredFinal,
      @JsonInclude(JsonInclude.Include.NON_NULL) String propertyKind,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode country,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode device,
      @JsonInclude(JsonInclude.Include.NON_NULL) String attribution,@JsonInclude(JsonInclude.Include.NON_NULL) String propertyIdSha256,@JsonInclude(JsonInclude.Include.NON_NULL) String originSha256,
      @JsonInclude(JsonInclude.Include.NON_NULL) String expectedOrigin,@JsonInclude(JsonInclude.Include.NON_NULL) String propertyTimezone,@JsonInclude(JsonInclude.Include.NON_NULL) String sessionSource,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sessionMedium,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean confirmSingleWebHostname,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean confirmOnlyDeclaredFilters,
      @JsonInclude(JsonInclude.Include.NON_NULL) String thresholding,@JsonInclude(JsonInclude.Include.NON_NULL) String sampling,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sourceTimeZone,@JsonInclude(JsonInclude.Include.NON_NULL) String grain,@JsonInclude(JsonInclude.Include.NON_NULL) String dataStateDeclared,
      @JsonInclude(JsonInclude.Include.NON_NULL) String csvFormatRevision,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean reportedCtrConsistencyVerified,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean populationCoverageKnown,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean authorizesMetricPass) implements SourceProjection{
        SourceView(String source,UUID importId,UUID configVersionId,String sourceVersion,String normalizerRevision,String bindingRevision,String normalizedSha256,Instant importedAt,Instant observationAt,String ageBasis,String freshness,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) String propertySha256,@JsonInclude(JsonInclude.Include.NON_NULL) String expectedDomain,
      @JsonInclude(JsonInclude.Include.NON_NULL) String searchType,@JsonInclude(JsonInclude.Include.NON_NULL) String scope,@JsonInclude(JsonInclude.Include.NON_NULL) LocalDate startDate,
      @JsonInclude(JsonInclude.Include.NON_NULL) LocalDate endDate,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean ownerDeclaredFinal,
      @JsonInclude(JsonInclude.Include.NON_NULL) String propertyKind,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode country,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode device,
      @JsonInclude(JsonInclude.Include.NON_NULL) String attribution,@JsonInclude(JsonInclude.Include.NON_NULL) String propertyIdSha256,@JsonInclude(JsonInclude.Include.NON_NULL) String originSha256,
      @JsonInclude(JsonInclude.Include.NON_NULL) String expectedOrigin,@JsonInclude(JsonInclude.Include.NON_NULL) String propertyTimezone,@JsonInclude(JsonInclude.Include.NON_NULL) String sessionSource,
      @JsonInclude(JsonInclude.Include.NON_NULL) String sessionMedium,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean confirmSingleWebHostname,@JsonInclude(JsonInclude.Include.NON_NULL) Boolean confirmOnlyDeclaredFilters,
      @JsonInclude(JsonInclude.Include.NON_NULL) String thresholding,@JsonInclude(JsonInclude.Include.NON_NULL) String sampling){this(source,importId,configVersionId,sourceVersion,normalizerRevision,bindingRevision,normalizedSha256,importedAt,observationAt,ageBasis,freshness,sourceTrust,propertySha256,expectedDomain,searchType,scope,startDate,endDate,ownerDeclaredFinal,propertyKind,country,device,attribution,propertyIdSha256,originSha256,expectedOrigin,propertyTimezone,sessionSource,sessionMedium,confirmSingleWebHostname,confirmOnlyDeclaredFilters,thresholding,sampling,null,null,null,null,null,null,null);}
    }
    record EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,@JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode analyticsRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode graphRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode jointRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.Resource lighthouseResource,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.AuditMeta lighthouseAudit,@JsonInclude(JsonInclude.Include.NON_NULL) Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,@JsonInclude(JsonInclude.Include.NON_NULL) BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,@JsonInclude(JsonInclude.Include.NON_NULL) SerpAdvancedStoredEvaluator.SerpRow serpRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusHostStoredEvaluator.Host serpCorpusHost,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,@JsonInclude(JsonInclude.Include.NON_NULL) SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,@JsonInclude(JsonInclude.Include.NON_NULL) GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedLighthouseReportInventoryStoredEvaluator.ReportMeta lighthouseReportMeta,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09GscSeed n09GscSeed,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09GscQuery n09GscQuery,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09SerpQuestion n09SerpQuestion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedHarHttpComparisonStoredEvaluator.Pair harHttpComparisonPair,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedN12EncodedZeroPagePairStoredEvaluator.GscN12PageRow gscN12PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedN12EncodedZeroPagePairStoredEvaluator.OpenSeoN12PageRow openSeoN12PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedN08OrganicCandidatesStoredEvaluator.SerpN08OrganicRow serpN08OrganicRow){
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,@JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode analyticsRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode graphRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode jointRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.Resource lighthouseResource,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.AuditMeta lighthouseAudit,@JsonInclude(JsonInclude.Include.NON_NULL) Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,@JsonInclude(JsonInclude.Include.NON_NULL) BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,@JsonInclude(JsonInclude.Include.NON_NULL) SerpAdvancedStoredEvaluator.SerpRow serpRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusHostStoredEvaluator.Host serpCorpusHost,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,@JsonInclude(JsonInclude.Include.NON_NULL) SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,@JsonInclude(JsonInclude.Include.NON_NULL) GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedLighthouseReportInventoryStoredEvaluator.ReportMeta lighthouseReportMeta,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09GscSeed n09GscSeed,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09GscQuery n09GscQuery,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09SerpQuestion n09SerpQuestion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedHarHttpComparisonStoredEvaluator.Pair harHttpComparisonPair,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedN12EncodedZeroPagePairStoredEvaluator.GscN12PageRow gscN12PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedN12EncodedZeroPagePairStoredEvaluator.OpenSeoN12PageRow openSeoN12PageRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,gscF09PageRow,openSeoF09PageRow,crawlSeoCompletion,lighthouseReportMeta,n09GscSeed,n09GscQuery,n09SerpQuestion,harHttpComparisonPair,gscN12PageRow,openSeoN12PageRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,@JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode analyticsRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode graphRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode jointRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.Resource lighthouseResource,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.AuditMeta lighthouseAudit,@JsonInclude(JsonInclude.Include.NON_NULL) Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,@JsonInclude(JsonInclude.Include.NON_NULL) BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,@JsonInclude(JsonInclude.Include.NON_NULL) SerpAdvancedStoredEvaluator.SerpRow serpRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusHostStoredEvaluator.Host serpCorpusHost,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,@JsonInclude(JsonInclude.Include.NON_NULL) SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,@JsonInclude(JsonInclude.Include.NON_NULL) GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedLighthouseReportInventoryStoredEvaluator.ReportMeta lighthouseReportMeta,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09GscSeed n09GscSeed,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09GscQuery n09GscQuery,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedPaaGscQuestionPairsStoredEvaluator.N09SerpQuestion n09SerpQuestion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedHarHttpComparisonStoredEvaluator.Pair harHttpComparisonPair){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,gscF09PageRow,openSeoF09PageRow,crawlSeoCompletion,lighthouseReportMeta,n09GscSeed,n09GscQuery,n09SerpQuestion,harHttpComparisonPair,null,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost,SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow,RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion,RetainedLighthouseReportInventoryStoredEvaluator.ReportMeta lighthouseReportMeta,RetainedPaaGscQuestionPairsStoredEvaluator.N09GscSeed n09GscSeed,RetainedPaaGscQuestionPairsStoredEvaluator.N09GscQuery n09GscQuery,RetainedPaaGscQuestionPairsStoredEvaluator.N09SerpQuestion n09SerpQuestion){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,gscF09PageRow,openSeoF09PageRow,crawlSeoCompletion,lighthouseReportMeta,n09GscSeed,n09GscQuery,n09SerpQuestion,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,@JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode analyticsRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode graphRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode jointRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.Resource lighthouseResource,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseStoredEvaluator.AuditMeta lighthouseAudit,@JsonInclude(JsonInclude.Include.NON_NULL) Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,@JsonInclude(JsonInclude.Include.NON_NULL) BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,@JsonInclude(JsonInclude.Include.NON_NULL) SerpAdvancedStoredEvaluator.SerpRow serpRow,@JsonInclude(JsonInclude.Include.NON_NULL) LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,@JsonInclude(JsonInclude.Include.NON_NULL) ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusHostStoredEvaluator.Host serpCorpusHost,@JsonInclude(JsonInclude.Include.NON_NULL) SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,@JsonInclude(JsonInclude.Include.NON_NULL) SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,@JsonInclude(JsonInclude.Include.NON_NULL) GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion,@JsonInclude(JsonInclude.Include.NON_NULL) RetainedLighthouseReportInventoryStoredEvaluator.ReportMeta lighthouseReportMeta){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,gscF09PageRow,openSeoF09PageRow,crawlSeoCompletion,lighthouseReportMeta,null,null,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost,SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow,RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,gscF09PageRow,openSeoF09PageRow,crawlSeoCompletion,null);}
        static EvidenceView lighthouseReport(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,RetainedLighthouseReportInventoryStoredEvaluator.ReportMeta meta){return new EvidenceView(evidenceId,source,importId,normalizedSha256,kind,ordinal,"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,meta);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,RetainedCrawlSeoCompletionStoredEvaluator.CrawlSeoCompletion crawlSeoCompletion){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,crawlSeoCompletion);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost,SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow,RetainedF09PagePairStoredEvaluator.GscF09PageRow gscF09PageRow,RetainedF09PagePairStoredEvaluator.OpenSeoF09PageRow openSeoF09PageRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,gscF09PageRow,openSeoF09PageRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost,SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock,GscAiPageStoredEvaluator.GscAiPageRow gscAiPageRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,gscAiPageRow,null,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost,SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks,SerpFeatureBlockStoredEvaluator.FeatureBlock serpFeatureBlock){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,serpFeatureBlock,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost,SerpCorpusMemberRanksStoredEvaluator.MemberRanks serpCorpusMemberRanks){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,serpCorpusMemberRanks,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair,SerpCorpusHostStoredEvaluator.Host serpCorpusHost){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,serpCorpusHost,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow,SerpCorpusOverlapStoredEvaluator.Pair serpCorpusPair){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,serpCorpusPair,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow,ru.adops.app.connector.canonry.CanonryAgentJourneyReportParser.Row canonryAgentJourneyRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,canonryAgentJourneyRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow,ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check elmoAuditManifestRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,elmoAuditManifestRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow,ru.adops.app.connector.har.HarVideoResponseReportParser.Row harVideoResponseRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,harVideoResponseRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow,ru.adops.app.connector.elmo.ElmoArticlePassagesReportParser.Row elmoArticlePassageRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,elmoArticlePassageRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow,ru.adops.app.connector.elmo.ElmoAgentReadinessReportParser.Row elmoAgentReadinessRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,elmoAgentReadinessRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow,ru.adops.app.connector.canonry.CanonryTrafficEventsReportParser.Row canonryTrafficRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,canonryTrafficRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow,ru.adops.app.connector.har.HarImageResponseReportParser.Row harImageResponseRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,harImageResponseRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow,LighthouseDeliveryStoredEvaluator.DeliveryRow lighthouseDeliveryRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,lighthouseDeliveryRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile,SerpAdvancedStoredEvaluator.SerpRow serpRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,serpRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow,BrowserComparisonStoredEvaluator.BrowserProfile browserProfile){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,browserProfile,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit,Ga4AiReferralStoredEvaluator.EvidenceRow ga4AiReferralRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,ga4AiReferralRow,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow,LighthouseStoredEvaluator.Resource lighthouseResource,LighthouseStoredEvaluator.AuditMeta lighthouseAudit){
            this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,lighthouseResource,lighthouseAudit,null);
        }
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,String sourceTrust,JsonNode analyticsRow,JsonNode graphRow,JsonNode jointRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,jointRow,null,null);}
        EvidenceView(UUID evidenceId,String source,UUID importId,String normalizedSha256,String kind,Integer ordinal,@JsonInclude(JsonInclude.Include.NON_NULL) String sourceTrust,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode analyticsRow,@JsonInclude(JsonInclude.Include.NON_NULL) JsonNode graphRow){this(evidenceId,source,importId,normalizedSha256,kind,ordinal,sourceTrust,analyticsRow,graphRow,null);}
    }
    record Coverage(int numerator,int denominator,double value){}
    record RunView(UUID runId,UUID projectId,UUID planId,String mode,String status,UUID configVersionId,String catalogVersionId,
        Instant createdAt,Instant finishedAt,int selected,Map<String,Integer> executionCounts,Map<String,Integer> verdictCounts,
        Coverage coverage,int informative,Double quality,@JsonInclude(JsonInclude.Include.NON_NULL) String evaluatorRevision){}
    PlanView create(UUID ws,UUID project,String actor,JsonNode raw){
        boolean hasGraphPolicies=raw!=null&&raw.has("graphPolicies"),hasJointPolicies=raw!=null&&raw.has("jointPolicies"),hasLeader=raw!=null&&raw.has("elmoLeaderPolicy");
        boolean hasN09=raw!=null&&raw.has("n09Policy");
        var fields=new ArrayList<>(List.of("configVersionId","catalogVersionId","ruleIds","sourceImports","maxAgeDays","importantUrlSha256"));
        if(hasN09)fields.add("n09Policy");if(hasGraphPolicies)fields.add("graphPolicies");if(hasJointPolicies)fields.add("jointPolicies");if(hasLeader)fields.add("elmoLeaderPolicy");
        if(hasN09){
            if(!raw.isObject()||raw.size()!=fields.size()||fields.stream().filter(x->!"n09Policy".equals(x)).anyMatch(x->!raw.hasNonNull(x)))throw bad();
        }else exact(raw,fields.toArray(String[]::new));
        UUID config=uuid(raw,"configVersionId");String catalog=str(raw,"catalogVersionId",128);
        List<String> fullRules=PlanOnlyValidation.ids(strings(raw,"ruleIds",184,64));
        boolean v41=StoredImportEvaluator.currentN08Family(fullRules);
        List<SourceSelection> fullOriginal=new ArrayList<>();
        if(v41||StoredImportEvaluator.currentN12Family(fullRules)){
            for(var item:array(raw,"sourceImports",24)){exact(item,"source","importId");fullOriginal.add(new SourceSelection(str(item,"source",32),uuid(item,"importId")));}
        }
        List<String> outer41=v41?StoredImportEvaluator.n08LegacyRules(fullRules):fullRules;
        List<SourceSelection> chosen41=v41?StoredImportEvaluator.n08ResidualSelections(fullRules,fullOriginal):fullOriginal;
        if(v41&&chosen41==null)throw bad();
        boolean v40=StoredImportEvaluator.currentN12Family(outer41);
        if(v40&&!StoredImportEvaluator.n12SelectionsAllowed(outer41,chosen41))throw bad();
        List<String> outer40=v40?StoredImportEvaluator.n12LegacyRules(outer41):outer41;
        boolean v39=StoredImportEvaluator.currentHttpComparisonFamily(outer40);
        List<String> rules=v39?StoredImportEvaluator.httpComparisonLegacyRules(outer40):outer40;
        if((v41||v40||v39)&&rules.isEmpty()&&(hasGraphPolicies||hasJointPolicies||hasLeader))throw bad();
        List<SourceSelection> original=new ArrayList<>();
        if(v40)original.addAll(StoredImportEvaluator.n12ResidualSelections(outer41,chosen41));
        else if(v41)original.addAll(chosen41);
        else if(v39){
            for(var item:array(raw,"sourceImports",24)){exact(item,"source","importId");original.add(new SourceSelection(str(item,"source",32),uuid(item,"importId")));}
            if(!StoredImportEvaluator.httpComparisonSelectionsAllowed(fullRules,original))throw bad();
        }
        boolean v38=StoredImportEvaluator.currentN09Family(rules);
        RetainedPaaGscQuestionPairsStoredEvaluator.Policy n09=null;
        if(hasN09)try{if(!v38)throw new IllegalArgumentException();n09=RetainedPaaGscQuestionPairsStoredEvaluator.policy(raw.get("n09Policy"));}catch(IllegalArgumentException ex){throw new Problem(400,"INVALID_N09_POLICY");}
        boolean v37=StoredImportEvaluator.currentLighthouseReportFamily(rules);
        boolean v36=StoredImportEvaluator.currentCrawlFamily(rules);
        boolean v35=StoredImportEvaluator.currentF09Family(rules),v34=StoredImportEvaluator.currentAiPageFamily(rules),v33=StoredImportEvaluator.currentFeatureFamily(rules),v32=StoredImportEvaluator.currentRanksFamily(rules),v31=StoredImportEvaluator.currentHostFamily(rules),v30=v35||v34||v33||v32||v31||StoredImportEvaluator.currentOverlapFamily(rules);
        String currentBrowserRevision=StoredImportEvaluator.currentBrowserRevision(rules);
        String currentSerpRevision=StoredImportEvaluator.currentSerpRevision(rules);
        boolean v11=currentBrowserRevision!=null,v13=StoredImportEvaluator.currentCanonryFamily(rules),v14=currentSerpRevision!=null,v16=StoredImportEvaluator.currentDeliveryFamily(rules),v17=StoredImportEvaluator.currentHarFamily(rules),v18=StoredImportEvaluator.currentTrafficFamily(rules),v19=StoredImportEvaluator.currentReadinessFamily(rules),v20=StoredImportEvaluator.currentPassagesFamily(rules),v21=StoredImportEvaluator.currentVideoFamily(rules),v22=StoredImportEvaluator.currentManifestFamily(rules),v23=StoredImportEvaluator.currentJourneyFamily(rules),v24=StoredImportEvaluator.currentLastmodFamily(rules),v25=StoredImportEvaluator.currentFreshnessFamily(rules),v26=StoredImportEvaluator.currentSameasFamily(rules),v27=StoredImportEvaluator.currentReachabilityFamily(rules),v28=StoredImportEvaluator.currentPricingFamily(rules),v29=StoredImportEvaluator.currentCollectionFamily(rules);
        boolean v10=rules.contains(ElmoLeaderStoredEvaluator.RULE);
        if(v10!=hasLeader)throw bad();
        ElmoLeaderStoredEvaluator.Policy leader=null;
        if(v10)try{leader=ElmoLeaderStoredEvaluator.policy(raw.get("elmoLeaderPolicy"),false);}catch(IllegalArgumentException ex){throw bad();}
        boolean v9=rules.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE);
        boolean v8=rules.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains);
        boolean v7=rules.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains);
        if(!v7&&hasJointPolicies)throw invalidJoint();
        var input=array(raw,"sourceImports",v41||v40||v39?24:v38||v37||v36?(v31||v32||StoredImportEvaluator.currentOverlapFamily(rules)?23:22):v30?23:v29||v28||v27||v26||v25||v24||v23?22:v22?21:v21?20:v20?19:v19?18:v18?17:v17?16:v16?15:v14?14:v13||v11?13:v9?12:v8?11:v7?10:9);if(input.isEmpty())throw bad();
        if(v41||v40){var projected=com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.arrayNode();for(var item:input)if(original.contains(new SourceSelection(str(item,"source",32),uuid(item,"importId"))))projected.add(item);input=projected;}
        List<SourceSelection> sources=new ArrayList<>();Set<String> seen=new HashSet<>();Set<UUID> ga4Ids=new HashSet<>();
        for(var s:input){exact(s,"source","importId");String source=str(s,"source",32);if(v39&&RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(source))continue;
            if(!v23&&CanonryAgentJourneyStoredEvaluator.SOURCE.equals(source))throw new Problem(400,"INVALID_STORED_PLAN");
            if(!(v38||v37||v36||v30?SOURCES_V30:SOURCES).contains(source)||!seen.add(source)||!v28&&!v27&&!v26&&!v25&&!v24&&!v22&&ElmoAuditManifestStoredEvaluator.SOURCE.equals(source)||!v21&&HarVideoResponseStoredEvaluator.SOURCE.equals(source)||!v20&&ElmoArticlePassagesStoredEvaluator.SOURCE.equals(source)||!v19&&ElmoAgentReadinessStoredEvaluator.SOURCE.equals(source)||!v18&&CanonryTrafficEventsStoredEvaluator.SOURCE.equals(source)||!v17&&HarImageResponseStoredEvaluator.SOURCE.equals(source)||!v16&&LighthouseDeliveryStoredEvaluator.SOURCE.equals(source)||!v38&&!v33&&!v14&&SerpAdvancedStoredEvaluator.SOURCE.equals(source)||!v11&&BrowserComparisonStoredEvaluator.SOURCE.equals(source)||!v37&&!v8&&LighthouseStoredEvaluator.SOURCE.equals(source)||!v9&&Ga4AiReferralStoredEvaluator.SOURCE.equals(source))throw bad();if(!v38&&!v7&&GscJointStoredEvaluator.SOURCE.equals(source))throw invalidJoint();
            UUID id=uuid(s,"importId");if(source.startsWith("GA4_")&&!ga4Ids.add(id))throw bad();sources.add(new SourceSelection(source,id));}
        if(v38&&!StoredImportEvaluator.n09SelectionsAllowed(rules,sources))throw bad();
        if(!v38&&v37&&!StoredImportEvaluator.lighthouseReportSelectionsAllowed(rules,sources))throw new Problem(400,"INVALID_STORED_PLAN");
        if(!v38&&!v37&&v36&&!StoredImportEvaluator.crawlSelectionsAllowed(rules,sources))throw new Problem(400,"INVALID_STORED_PLAN");
        if(!v38&&!v37&&!v36&&v30&&!(v35?StoredImportEvaluator.f09SelectionsAllowed(rules,sources):v34?StoredImportEvaluator.aiPageSelectionsAllowed(rules,sources):v33?StoredImportEvaluator.featureSelectionsAllowed(rules,sources):v32?StoredImportEvaluator.rankSelectionsAllowed(rules,sources):v31?StoredImportEvaluator.hostSelectionsAllowed(rules,sources):StoredImportEvaluator.overlapSelectionsAllowed(rules,sources)))throw new Problem(400,"INVALID_STORED_PLAN");
        if(!v38&&!v37&&!v36&&!v30&&(v29&&!StoredImportEvaluator.collectionSelectionsAllowed(rules,sources)||!v29&&(v28&&!StoredImportEvaluator.pricingSelectionsAllowed(rules,sources)||!v28&&(v27&&!StoredImportEvaluator.reachabilitySelectionsAllowed(rules,sources)||!v27&&(v26&&!StoredImportEvaluator.sameasSelectionsAllowed(rules,sources)||!v26&&(v25&&!StoredImportEvaluator.freshnessSelectionsAllowed(rules,sources)||!v25&&(v24&&!StoredImportEvaluator.lastmodSelectionsAllowed(rules,sources)||!v24&&(v23&&!StoredImportEvaluator.journeySelectionsAllowed(rules,sources)||!v23&&(v22&&!StoredImportEvaluator.manifestSelectionsAllowed(rules,sources)||!v22&&(v21&&!StoredImportEvaluator.videoSelectionsAllowed(rules,sources)||!v21&&(v20&&!StoredImportEvaluator.passagesSelectionsAllowed(rules,sources)||!v20&&(v19&&!StoredImportEvaluator.readinessSelectionsAllowed(rules,sources)||!v19&&(v18&&!StoredImportEvaluator.trafficSelectionsAllowed(rules,sources)||!v18&&(v17&&!StoredImportEvaluator.harSelectionsAllowed(rules,sources)||!v17&&(v16&&!StoredImportEvaluator.deliverySelectionsAllowed(rules,sources)||!v16&&(v14&&!StoredImportEvaluator.serpSelectionsAllowed(currentSerpRevision,rules,sources)||!v14&&(v13&&!StoredImportEvaluator.canonrySelectionsAllowed(rules,sources)||!v13&&v11&&!StoredImportEvaluator.browserSelectionsAllowed(currentBrowserRevision,rules,sources)))))))))))) ))))) )throw new Problem(400,"INVALID_STORED_PLAN");
        if(!v38&&!v37&&!v36&&!v30&&!v29&&!v28&&!v27&&!v26&&!v25&&!v24&&!v23&&!v20&&!v19&&!v18&&!v16&&!v14&&!v13&&!v11&&(v10&&!StoredImportEvaluator.v10SelectionsAllowed(rules,sources)||v9&&!StoredImportEvaluator.v9SelectionsAllowed(rules,sources)))throw bad();
        boolean v6=rules.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains);
        boolean v5=seen.contains("CANONRY_GRAPH")||rules.stream().anyMatch(CanonryGraphEvaluator.SUPPORTED::contains);
        var n09Selections=v38?StoredImportEvaluator.n09ResidualSelections(rules,sources):sources;
        var n09Rules=v38?StoredImportEvaluator.n09LegacyRules(rules):rules;
        var reportSelections=v37?StoredImportEvaluator.lighthouseReportResidualSelections(n09Rules,n09Selections):n09Selections;
        var reportRules=v37?StoredImportEvaluator.lighthouseReportLegacyRules(n09Rules):n09Rules;
        var outerSelections=v36?StoredImportEvaluator.crawlResidualSelections(reportRules,reportSelections):reportSelections;
        var outerRules=v36?StoredImportEvaluator.crawlLegacyRules(reportRules):reportRules;
        var policySelections=v35?StoredImportEvaluator.f09ResidualSelections(outerRules,outerSelections):v34?StoredImportEvaluator.aiPageResidualSelections(outerRules,outerSelections):outerSelections;
        if(v35&&v34&&!StoredImportEvaluator.f09LegacyRules(outerRules).isEmpty())policySelections=StoredImportEvaluator.aiPageResidualSelections(StoredImportEvaluator.f09LegacyRules(outerRules),policySelections);
        if(!v5&&!v6&&(hasGraphPolicies||policySelections.stream().filter(x->!GscJointStoredEvaluator.SOURCE.equals(x.source())&&!LighthouseStoredEvaluator.SOURCE.equals(x.source())&&!Ga4AiReferralStoredEvaluator.SOURCE.equals(x.source())&&!BrowserComparisonStoredEvaluator.SOURCE.equals(x.source())&&!SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())&&!LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source())&&!HarImageResponseStoredEvaluator.SOURCE.equals(x.source())&&!CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())&&!ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())&&!ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())&&!HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())&&!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())&&!CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())&&!SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())).count()>8))throw bad();
        GraphPolicies parsed=v6&&hasGraphPolicies?graphPoliciesV6(raw,rules):new GraphPolicies(hasGraphPolicies?graphPolicies(raw,rules):List.of(),List.of());
        List<CanonryGraphEvaluator.Policy> graphPolicies=parsed.previous();
        var age=raw.get("maxAgeDays");if(!age.isIntegralNumber()||!age.canConvertToInt()||age.intValue()<1||age.intValue()>90)throw bad();
        List<String> hashes=strings(raw,"importantUrlSha256",100,64);
        if(hashes.stream().anyMatch(x->!x.matches("[a-f0-9]{64}"))||new HashSet<>(hashes).size()!=hashes.size())throw bad();
        var orderedSources=(v41||v40?fullOriginal:v39?original:sources).stream().sorted(Comparator.comparing(SourceSelection::source)).toList();
        var orderedHashes=hashes.stream().sorted().toList();
        if(v41||v40||v39||v38)return plan(repo.createPlan(ws,project,actor,config,catalog,fullRules,orderedSources,age.intValue(),orderedHashes,graphPolicies,parsed.added(),v7?(hasJointPolicies?parseJointPoliciesArray(raw.get("jointPolicies"),rules):List.of()):null,leader,n09));
        if(v37||v36||v30||v29||v28||v27||v26||v25||v24||v23||v18||v16||v14||v13||v11||v10)return plan(repo.createPlan(ws,project,actor,config,catalog,rules,orderedSources,age.intValue(),orderedHashes,graphPolicies,parsed.added(),v7?(hasJointPolicies?parseJointPoliciesArray(raw.get("jointPolicies"),rules):List.of()):null,leader));
        if(v7)return plan(repo.createPlan(ws,project,actor,config,catalog,rules,orderedSources,age.intValue(),orderedHashes,graphPolicies,parsed.added(),hasJointPolicies?parseJointPoliciesArray(raw.get("jointPolicies"),rules):List.of()));
        return plan(v6?repo.createPlan(ws,project,actor,config,catalog,rules,orderedSources,age.intValue(),orderedHashes,graphPolicies,parsed.added()):v5?repo.createPlan(ws,project,actor,config,catalog,rules,orderedSources,age.intValue(),orderedHashes,graphPolicies):
            repo.createPlan(ws,project,actor,config,catalog,rules,orderedSources,age.intValue(),orderedHashes));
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
    ScopeModels.Items<EvidenceView> evidence(UUID ws,UUID project,String actor,UUID runId){var list=repo.evidence(ws,project,actor,runId);return new ScopeModels.Items<>(list.stream().map(StoredImportService::evidenceView).toList(),list.size());}

    private static EvidenceView evidenceView(Evidence x){
        if(RetainedN08OrganicCandidatesStoredEvaluator.isKind(x.kind())||x.serpN08OrganicRow()!=null){
            var row=x.serpN08OrganicRow();
            if(!RetainedN08OrganicCandidatesStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||x.evidenceId()==null||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}")||row==null||row.itemOrdinal()!=x.ordinal()||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null||x.crawlSeoCompletion()!=null||x.lighthouseReportMeta()!=null||x.n09GscSeed()!=null||x.n09GscQuery()!=null||x.n09SerpQuestion()!=null||x.harHttpComparisonPair()!=null||x.gscN12PageRow()!=null||x.openSeoN12PageRow()!=null)throw new Problem(500,"INVALID_STORED_RESULT");
            try{RetainedN08OrganicCandidatesStoredEvaluator.validateRow(row);}catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_RESULT");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(RetainedN12EncodedZeroPagePairStoredEvaluator.isKind(x.kind())||x.gscN12PageRow()!=null||x.openSeoN12PageRow()!=null){
            boolean gsc=RetainedN12EncodedZeroPagePairStoredEvaluator.GSC_KIND.equals(x.kind());
            var g=x.gscN12PageRow();var o=x.openSeoN12PageRow();
            if(!RetainedN12EncodedZeroPagePairStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||
                x.evidenceId()==null||x.importId()==null||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}")||
                (gsc?(g==null||o!=null||g.pageOrdinal()!=x.ordinal()):(o==null||g!=null||o.pageOrdinal()!=x.ordinal()))||
                x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null||x.crawlSeoCompletion()!=null||x.lighthouseReportMeta()!=null||x.n09GscSeed()!=null||x.n09GscQuery()!=null||x.n09SerpQuestion()!=null||x.harHttpComparisonPair()!=null)throw new Problem(500,"INVALID_STORED_RESULT");
            try{if(gsc)RetainedN12EncodedZeroPagePairStoredEvaluator.validateGscRow(g);else RetainedN12EncodedZeroPagePairStoredEvaluator.validateOpenRow(o);}
            catch(IllegalArgumentException invalid){throw new Problem(500,"INVALID_STORED_RESULT");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),gsc?"OWNER_UPLOADED_UNVERIFIED":null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,g,o);
        }
        if(RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source())||RetainedHarHttpComparisonStoredEvaluator.KIND.equals(x.kind())||x.harHttpComparisonPair()!=null){
            if(!RetainedHarHttpComparisonStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||x.harHttpComparisonPair()==null||x.harHttpComparisonPair().pairOrdinal()!=x.ordinal()||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null||x.crawlSeoCompletion()!=null||x.lighthouseReportMeta()!=null||x.n09GscSeed()!=null||x.n09GscQuery()!=null||x.n09SerpQuestion()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,x.harHttpComparisonPair());
        }
        if(RetainedPaaGscQuestionPairsStoredEvaluator.isKind(x.kind())||x.n09GscSeed()!=null||x.n09GscQuery()!=null||x.n09SerpQuestion()!=null){
            if(!RetainedPaaGscQuestionPairsStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||x.evidenceId()==null||x.normalizedSha256()==null||!x.normalizedSha256().matches("[0-9a-f]{64}")||
                RetainedPaaGscQuestionPairsStoredEvaluator.SEED_KIND.equals(x.kind())!=(x.n09GscSeed()!=null)||
                RetainedPaaGscQuestionPairsStoredEvaluator.QUERY_KIND.equals(x.kind())!=(x.n09GscQuery()!=null)||
                RetainedPaaGscQuestionPairsStoredEvaluator.SERP_KIND.equals(x.kind())!=(x.n09SerpQuestion()!=null)||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null||x.crawlSeoCompletion()!=null||x.lighthouseReportMeta()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,x.n09GscSeed(),x.n09GscQuery(),x.n09SerpQuestion());
        }
        if(RetainedLighthouseReportInventoryStoredEvaluator.KIND.equals(x.kind())||x.lighthouseReportMeta()!=null){
            if(!RetainedLighthouseReportInventoryStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||
                x.evidenceId()==null||x.normalizedSha256()==null||!x.normalizedSha256().matches("[0-9a-f]{64}")||x.lighthouseReportMeta()==null||
                x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||
                x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||
                x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||
                x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||
                x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null||x.crawlSeoCompletion()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            try{RetainedLighthouseReportInventoryStoredEvaluator.validateRow(x.lighthouseReportMeta());}
            catch(IllegalArgumentException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return EvidenceView.lighthouseReport(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),x.lighthouseReportMeta());
        }

        if(RetainedCrawlSeoCompletionStoredEvaluator.KIND.equals(x.kind())||x.crawlSeoCompletion()!=null){
            if(!RetainedCrawlSeoCompletionStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||
                x.evidenceId()==null||x.normalizedSha256()==null||!x.normalizedSha256().matches("[0-9a-f]{64}")||x.crawlSeoCompletion()==null||
                x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||
                x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||
                x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||
                x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||
                x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            try{RetainedCrawlSeoCompletionStoredEvaluator.validateRow(x.crawlSeoCompletion());}
            catch(IllegalArgumentException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),x.crawlSeoCompletion());
        }

        if(RetainedF09PagePairStoredEvaluator.isKind(x.kind())||x.gscF09PageRow()!=null||x.openSeoF09PageRow()!=null){
            boolean gsc=RetainedF09PagePairStoredEvaluator.GSC_KIND.equals(x.kind());
            var g=x.gscF09PageRow();var o=x.openSeoF09PageRow();
            if(!RetainedF09PagePairStoredEvaluator.validRef(new EvidenceRef(x.source(),x.importId(),x.kind(),x.ordinal()))||
                x.evidenceId()==null||x.importId()==null||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}")||
                (gsc?(g==null||o!=null||g.pageOrdinal()!=x.ordinal()):(o==null||g!=null||o.pageOrdinal()!=x.ordinal()))||
                x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||
                x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||
                x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||
                x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||x.serpFeatureBlock()!=null||x.gscAiPageRow()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(gsc)RetainedF09PagePairStoredEvaluator.validateGscRow(g);else RetainedF09PagePairStoredEvaluator.validateOpenRow(o);}
            catch(IllegalArgumentException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),gsc?"OWNER_UPLOADED_UNVERIFIED":null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,g,o);
        }
        if(GscAiPageStoredEvaluator.KIND.equals(x.kind())||x.gscAiPageRow()!=null){
            var row=x.gscAiPageRow();
            if(!GscAiPageStoredEvaluator.KIND.equals(x.kind())||!GscAiPageStoredEvaluator.SOURCE.equals(x.source())||x.evidenceId()==null||x.importId()==null||x.ordinal()==null||row==null||row.pageOrdinal()!=x.ordinal()||
                x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}")||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||
                x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||
                x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||
                x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||x.serpFeatureBlock()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            try{GscAiPageStoredEvaluator.validateRow(row);}catch(IllegalArgumentException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(SerpFeatureBlockStoredEvaluator.KIND.equals(x.kind())||x.serpFeatureBlock()!=null){
            var block=x.serpFeatureBlock();
            if(!SerpFeatureBlockStoredEvaluator.KIND.equals(x.kind())||!SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())||
                x.evidenceId()==null||x.importId()==null||x.ordinal()==null||block==null||block.itemOrdinal()!=x.ordinal()||
                x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}")||
                x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||
                x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||
                x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||
                x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null)throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!block.equals(SerpFeatureBlockStoredEvaluator.parseBlock(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(block))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,block);
        }
        if(SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())){
            var pair=x.serpCorpusPair();var host=x.serpCorpusHost();var memberRanks=x.serpCorpusMemberRanks();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||x.canonryAgentJourneyRow()!=null||
                x.ordinal()==null||
                !ru.adops.app.connector.serp.SerpCorpusReceipt.validSha(x.normalizedSha256()))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{
                if(SerpCorpusMemberRanksStoredEvaluator.KIND.equals(x.kind())&&memberRanks!=null&&host==null&&pair==null&&memberRanks.memberOrdinal()==x.ordinal())SerpCorpusMemberRanksStoredEvaluator.validateMemberRanks(memberRanks);
                else if(SerpCorpusHostStoredEvaluator.KIND.equals(x.kind())&&host!=null&&pair==null&&memberRanks==null&&host.hostOrdinal()==x.ordinal())SerpCorpusHostStoredEvaluator.validateHost(host);
                else if(SerpCorpusOverlapStoredEvaluator.KIND.equals(x.kind())&&pair!=null&&host==null&&memberRanks==null&&pair.pairOrdinal()==x.ordinal())SerpCorpusOverlapStoredEvaluator.validatePair(pair);
                else throw new IllegalArgumentException();
            }catch(IllegalArgumentException ex){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,pair,host,memberRanks);
        }
        if(x.serpCorpusPair()!=null||x.serpCorpusHost()!=null||x.serpCorpusMemberRanks()!=null||SerpCorpusOverlapStoredEvaluator.KIND.equals(x.kind())||SerpCorpusHostStoredEvaluator.KIND.equals(x.kind())||SerpCorpusMemberRanksStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.canonryAgentJourneyRow();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||x.elmoAuditManifestRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>100||row.ordinal()!=x.ordinal()||
                !CanonryAgentJourneyStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!row.equals(CanonryAgentJourneyStoredEvaluator.parseRow(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(row))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(x.canonryAgentJourneyRow()!=null||CanonryAgentJourneyStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.elmoAuditManifestRow();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||x.harVideoResponseRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>39||row.ordinal()!=x.ordinal()||
                !ElmoAuditManifestStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!row.equals(ElmoAuditManifestStoredEvaluator.parseRow(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(row))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(x.elmoAuditManifestRow()!=null||ElmoAuditManifestStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.harVideoResponseRow();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||x.elmoArticlePassageRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>2000||row.ordinal()!=x.ordinal()||
                !HarVideoResponseStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!row.equals(HarVideoResponseStoredEvaluator.parseRow(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(row))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(x.harVideoResponseRow()!=null||HarVideoResponseStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.elmoArticlePassageRow();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||x.elmoAgentReadinessRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>100||row.ordinal()!=x.ordinal()||
                !ElmoArticlePassagesStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!row.equals(ElmoArticlePassagesStoredEvaluator.parseRow(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(row))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(x.elmoArticlePassageRow()!=null||ElmoArticlePassagesStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.elmoAgentReadinessRow();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||x.canonryTrafficRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>100||row.ordinal()!=x.ordinal()||
                !ElmoAgentReadinessStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!row.equals(ElmoAgentReadinessStoredEvaluator.parseRow(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(row))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,null,row);
        }
        if(x.elmoAgentReadinessRow()!=null||ElmoAgentReadinessStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.canonryTrafficRow();
            if(x.evidenceId()==null||x.importId()==null||x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||x.harImageResponseRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>2000||row.ordinal()!=x.ordinal()||
                !CanonryTrafficEventsStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            try{if(!row.equals(CanonryTrafficEventsStoredEvaluator.parseRow(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(row))))throw new IllegalArgumentException();}
            catch(RuntimeException invalid){throw new Problem(500,"INVALID_STORED_SOURCE");}
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,null,row);
        }
        if(x.canonryTrafficRow()!=null||CanonryTrafficEventsStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(HarImageResponseStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.harImageResponseRow();
            if(x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||x.lighthouseDeliveryRow()!=null||
                row==null||x.ordinal()==null||row.ordinal()<1||row.ordinal()>2000||row.ordinal()!=x.ordinal()||row.reportedStatus()!=404&&row.reportedStatus()!=410||
                row.resourceUrlSha256()==null||!row.resourceUrlSha256().matches("[a-f0-9]{64}")||row.startedAt()==null||!row.startedAt().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\\.[0-9]{3}000Z")||
                !HarImageResponseStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,null,row);
        }
        if(x.harImageResponseRow()!=null||HarImageResponseStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.lighthouseDeliveryRow();
            if(x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||x.serpRow()!=null||
                row==null||x.ordinal()==null||!Set.of("TEXT_COMPRESSION","CACHE_TTL").contains(row.auditKind())||row.ordinal()<1||row.ordinal()>500||
                x.ordinal()!=row.ordinal()+("CACHE_TTL".equals(row.auditKind())?500:0)||!LighthouseDeliveryStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,null,row);
        }
        if(x.lighthouseDeliveryRow()!=null||LighthouseDeliveryStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.serpRow();
            if(x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||x.browserProfile()!=null||
                row==null||x.ordinal()==null||row.flatOrdinal()!=x.ordinal()||!SerpAdvancedStoredEvaluator.KIND.equals(x.kind())||x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",null,null,null,null,null,null,null,row);
        }
        if(x.serpRow()!=null||SerpAdvancedStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(BrowserComparisonStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.browserProfile();
            if(x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||x.ga4AiReferralRow()!=null||
                row==null||x.ordinal()==null||x.ordinal()!=(row.groupOrdinal()-1)*4+row.profile().profileOrdinal()||!BrowserComparisonStoredEvaluator.KIND.equals(x.kind())||
                x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",
                null,null,null,null,null,null,row);
        }
        if(x.browserProfile()!=null||BrowserComparisonStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(Ga4AiReferralStoredEvaluator.SOURCE.equals(x.source())){
            var row=x.ga4AiReferralRow();
            if(x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.lighthouseResource()!=null||x.lighthouseAudit()!=null||
                row==null||x.ordinal()==null||row.ordinal()!=x.ordinal()||!Ga4AiReferralStoredEvaluator.KIND.equals(x.kind())||
                x.normalizedSha256()==null||!x.normalizedSha256().matches("[a-f0-9]{64}"))throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",
                null,null,null,null,null,row);
        }
        if(x.ga4AiReferralRow()!=null||Ga4AiReferralStoredEvaluator.KIND.equals(x.kind()))throw new Problem(500,"INVALID_STORED_SOURCE");
        if(LighthouseStoredEvaluator.SOURCE.equals(x.source())){
            var resource=x.lighthouseResource();var audit=x.lighthouseAudit();
            if(x.analyticsRow()!=null||x.graphRow()!=null||x.jointRow()!=null||x.ordinal()==null||x.normalizedSha256()==null||
                !x.normalizedSha256().matches("[a-f0-9]{64}")||
                (resource==null)==(audit==null))throw new Problem(500,"INVALID_STORED_SOURCE");
            if(resource!=null&&(!LighthouseStoredEvaluator.RESOURCE_KIND.equals(x.kind())||
                x.ordinal()!=LighthouseStoredEvaluator.slot(resource.auditKind(),resource.ordinal()))||
                audit!=null&&(!LighthouseStoredEvaluator.AUDIT_KIND.equals(x.kind())||x.ordinal()!=audit.auditKind().ordinal()+1||
                audit.state()!=ru.adops.app.connector.lighthouse.LighthouseNativeReportParser.State.MEASURED))throw new Problem(500,"INVALID_STORED_SOURCE");
            return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),"OWNER_UPLOADED_UNVERIFIED",
                null,null,null,resource,audit);
        }
        if(x.lighthouseResource()!=null||x.lighthouseAudit()!=null||LighthouseStoredEvaluator.RESOURCE_KIND.equals(x.kind())||LighthouseStoredEvaluator.AUDIT_KIND.equals(x.kind()))
            throw new Problem(500,"INVALID_STORED_SOURCE");
        return new EvidenceView(x.evidenceId(),x.source(),x.importId(),x.normalizedSha256(),x.kind(),x.ordinal(),manual(x.source())?"OWNER_UPLOADED_UNVERIFIED":null,x.analyticsRow(),x.graphRow(),x.jointRow());
    }
    private static PlanView plan(Plan p){
        boolean v7=StoredImportEvaluator.jointRevision(p.evaluatorRevision(),p.ruleIds(),p.sources());
        String graphRevision=StoredImportEvaluator.graphRevision(p.evaluatorRevision(),p.ruleIds(),p.sources());
        return new PlanView(p.planId(),p.planHash(),p.projectId(),p.configVersionId(),p.catalogVersionId(),p.createdAt(),p.expiresAt(),MODE,
            p.ruleIds(),p.sources().stream().map(StoredImportService::source).toList(),p.maxAgeDays(),p.importantUrlSha256(),p.supportedRuleIds(),p.unsupportedRuleIds(),revision(p.evaluatorRevision()),
            StoredImportEvaluator.REVISION_V6.equals(graphRevision)?graphPolicyViewsV6(p):StoredImportEvaluator.REVISION_V5.equals(graphRevision)?p.graphPolicies().stream().map(StoredImportService::graphPolicyView).toList():null,
            v7?jointPolicyRows(p.jointPolicies()):null,p.elmoLeaderPolicy(),p.n09Policy());
    }
    private static RunView run(Run r){
        return new RunView(r.runId(),r.projectId(),r.planId(),MODE,r.status(),r.configVersionId(),r.catalogVersionId(),r.createdAt(),r.finishedAt(),
            r.selected(),r.executionCounts(),r.verdictCounts(),new Coverage(0,r.selected(),0),0,null,revision(r.evaluatorRevision()));
    }
    static List<GscJointStoredEvaluator.Policy> parseJointPoliciesArray(JsonNode rows,List<String> rules){
        try{
            if(rows==null||!rows.isArray()||rows.size()>2)throw invalidJoint();
            var policies=new ArrayList<GscJointStoredEvaluator.Policy>();
            for(JsonNode p:rows){
                String rule=str(p,"ruleId",64);
                if("N-05".equals(rule)){
                    exact(p,"ruleId","mappings");var mappings=new ArrayList<GscJointStoredEvaluator.Mapping>();
                    for(JsonNode m:array(p,"mappings",20)){
                        exact(m,"querySha256","country","device","expectedUrlSha256","allowedAlternativeUrlSha256");
                        mappings.add(new GscJointStoredEvaluator.Mapping(str(m,"querySha256",64),str(m,"country",3),jointDevice(m),
                            str(m,"expectedUrlSha256",64),strings(m,"allowedAlternativeUrlSha256",4,64)));
                    }
                    policies.add(new GscJointStoredEvaluator.Policy(rule,mappings,null));
                }else if("F-08".equals(rule)){
                    exact(p,"ruleId","pairs");var pairs=new ArrayList<GscJointStoredEvaluator.Pair>();
                    for(JsonNode m:array(p,"pairs",10)){
                        exact(m,"querySha256","country","device","urlASha256","urlBSha256");
                        pairs.add(new GscJointStoredEvaluator.Pair(str(m,"querySha256",64),str(m,"country",3),jointDevice(m),str(m,"urlASha256",64),str(m,"urlBSha256",64)));
                    }
                    policies.add(new GscJointStoredEvaluator.Policy(rule,null,pairs));
                }else throw invalidJoint();
            }
            return GscJointStoredEvaluator.canonicalPolicies(rules,policies,null);
        }catch(RuntimeException e){throw invalidJoint();}
    }
    private static ru.adops.app.connector.gsc.GscQueryPageDayCsvParser.Device jointDevice(JsonNode n){
        return ru.adops.app.connector.gsc.GscQueryPageDayCsvParser.Device.valueOf(str(n,"device",16));
    }
    private static PlanOnlyProblem invalidJoint(){return PlanOnlyProblem.bad("INVALID_JOINT_POLICY","Select bounded joint policies for the selected rules and declared market");}
    private record GraphPolicies(List<CanonryGraphEvaluator.Policy> previous,List<CanonryWitnessEvaluator.Policy> added){}
    private static GraphPolicies graphPoliciesV6(JsonNode raw,List<String> rules){
        var prior=com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.objectNode();
        var legacy=prior.putArray("graphPolicies");var added=new TreeMap<String,CanonryWitnessEvaluator.Policy>();var seen=new HashSet<String>();
        for(JsonNode p:array(raw,"graphPolicies",5)){
            String rule=str(p,"ruleId",64);
            if(!rules.contains(rule)||!seen.add(rule))throw bad();
            if(CanonryGraphEvaluator.SUPPORTED.contains(rule)){legacy.add(p);continue;}
            if(!CanonryWitnessEvaluator.SUPPORTED.contains(rule))throw bad();
            try{
                CanonryWitnessEvaluator.Policy policy=switch(rule){
                    case "N-17"->{exact(p,"ruleId","ownTargetUrlSha256");yield new CanonryWitnessEvaluator.Policy(rule,strings(p,"ownTargetUrlSha256",5,64),null);}
                    case "F-07"->{exact(p,"ruleId","pairs");var pairs=new ArrayList<CanonryWitnessEvaluator.ReciprocalPair>();
                        for(var pair:array(p,"pairs",20)){exact(pair,"hubUrlSha256","childUrlSha256");pairs.add(new CanonryWitnessEvaluator.ReciprocalPair(str(pair,"hubUrlSha256",64),str(pair,"childUrlSha256",64)));}
                        yield new CanonryWitnessEvaluator.Policy(rule,null,pairs);}
                    default->throw bad();
                };added.put(rule,policy);
            }catch(IllegalArgumentException ex){throw bad();}
        }
        return new GraphPolicies(graphPolicies(prior,rules),List.copyOf(added.values()));
    }
    private static List<Map<String,Object>> graphPolicyViewsV6(Plan p){
        var rows=new ArrayList<Map<String,Object>>();p.graphPolicies().forEach(x->rows.add(graphPolicyView(x)));
        for(var x:p.witnessPolicies())rows.add(switch(x.ruleId()){
            case "N-17"->Map.of("ruleId",x.ruleId(),"ownTargetUrlSha256",x.ownTargetUrlSha256());
            case "F-07"->Map.of("ruleId",x.ruleId(),"pairs",x.pairs());
            default->throw new IllegalStateException("Unknown stored witness policy");
        });
        return rows.stream().sorted(Comparator.comparing(x->(String)x.get("ruleId"))).toList();
    }
    private static List<CanonryGraphEvaluator.Policy> graphPolicies(JsonNode raw,List<String> rules){
        var result=new TreeMap<String,CanonryGraphEvaluator.Policy>();
        for(var p:array(raw,"graphPolicies",3)){
            String rule=str(p,"ruleId",64);
            if(!rules.contains(rule)||!CanonryGraphEvaluator.SUPPORTED.contains(rule)||result.containsKey(rule))throw bad();
            try{
                CanonryGraphEvaluator.Policy parsed=switch(rule){
                    case "M-31"->{
                        exact(p,"ruleId","targets");var targets=new ArrayList<CanonryGraphEvaluator.HierarchyTarget>();
                        for(var t:array(p,"targets",20)){exact(t,"urlSha256","expectedParentPathSha256");targets.add(new CanonryGraphEvaluator.HierarchyTarget(str(t,"urlSha256",64),str(t,"expectedParentPathSha256",64)));}
                        yield new CanonryGraphEvaluator.Policy(rule,targets,null,null);
                    }
                    case "M-38"->{
                        exact(p,"ruleId","importantTargetUrlSha256");yield new CanonryGraphEvaluator.Policy(rule,null,strings(p,"importantTargetUrlSha256",5,64),null);
                    }
                    case "M-46"->{
                        exact(p,"ruleId","pairs");var pairs=new ArrayList<CanonryGraphEvaluator.PaginationPair>();
                        for(var t:array(p,"pairs",20)){exact(t,"fromUrlSha256","toUrlSha256");pairs.add(new CanonryGraphEvaluator.PaginationPair(str(t,"fromUrlSha256",64),str(t,"toUrlSha256",64)));}
                        yield new CanonryGraphEvaluator.Policy(rule,null,null,pairs);
                    }
                    default->throw bad();
                };
                result.put(rule,parsed);
            }catch(IllegalArgumentException ex){throw bad();}
        }
        return List.copyOf(result.values());
    }
    private static Map<String,Object> graphPolicyView(CanonryGraphEvaluator.Policy p){
        return switch(p.ruleId()){
            case "M-31"->Map.of("ruleId",p.ruleId(),"targets",p.targets());
            case "M-38"->Map.of("ruleId",p.ruleId(),"importantTargetUrlSha256",p.importantTargetUrlSha256());
            case "M-46"->Map.of("ruleId",p.ruleId(),"pairs",p.pairs());
            default->throw new IllegalStateException("Unknown stored graph policy");
        };
    }
    private static String revision(String r){return StoredImportEvaluator.REVISION_V2.equals(r)||StoredImportEvaluator.REVISION_V3.equals(r)||StoredImportEvaluator.REVISION_V4.equals(r)||StoredImportEvaluator.REVISION_V5.equals(r)||StoredImportEvaluator.REVISION_V6.equals(r)||StoredImportEvaluator.REVISION_V7.equals(r)||StoredImportEvaluator.REVISION_V8.equals(r)||StoredImportEvaluator.REVISION_V9.equals(r)||StoredImportEvaluator.REVISION_V10.equals(r)||StoredImportEvaluator.extendedRevision(r)?r:null;}
    private static SourceProjection source(SourceSnapshot s){
        if(s.crawlSeoWire()!=null)return new CrawlSeoSourceView(s.crawlSeoWire());
        Object projection=snapshotProjection(s);
        if(projection instanceof RetainedHarHttpComparisonStoredEvaluator.Snapshot http)return new HttpComparisonSourceView(http);
        if(projection instanceof SerpCorpusOverlapStoredEvaluator.Snapshot corpus)return new SerpCorpusSourceView(corpus);
        if(projection instanceof CanonryAgentJourneyStoredEvaluator.Snapshot journey)return new CanonryAgentJourneySourceView(journey);
        if(projection instanceof ElmoAuditManifestStoredEvaluator.Snapshot manifest)return new ElmoAuditManifestSourceView(manifest);
        if(projection instanceof HarVideoResponseStoredEvaluator.Snapshot video)return new HarVideoResponseSourceView(video);
        if(projection instanceof ElmoArticlePassagesStoredEvaluator.Snapshot passages)return new ElmoArticlePassagesSourceView(passages);
        if(projection instanceof ElmoAgentReadinessStoredEvaluator.Snapshot readiness)return new ElmoAgentReadinessSourceView(readiness);
        if(projection instanceof CanonryTrafficEventsStoredEvaluator.Snapshot traffic)return new CanonryTrafficEventsSourceView(traffic);
        if(projection instanceof HarImageResponseStoredEvaluator.Snapshot har)return new HarImageResponseSourceView(har);
        if(projection instanceof LighthouseDeliveryStoredEvaluator.Snapshot delivery)return new LighthouseDeliverySourceView(delivery);
        if(projection instanceof SerpAdvancedStoredEvaluator.Snapshot serp)return new SerpAdvancedSourceView(serp);
        if(projection instanceof BrowserComparisonStoredEvaluator.Snapshot browser)return new BrowserComparisonSourceView(browser);
        if(projection instanceof LighthouseStoredEvaluator.Snapshot lighthouse)return new LighthouseSourceView(lighthouse);
        if(projection instanceof Ga4AiReferralStoredEvaluator.Snapshot ga4)return new Ga4AiReferralSourceView(ga4);
        return new SourceView(s.source(),s.importId(),s.configVersionId(),s.sourceVersion(),s.normalizerRevision(),s.bindingRevision(),s.normalizedSha256(),s.importedAt(),s.observationAt(),s.ageBasis(),s.freshness(),s.sourceTrust(),s.propertySha256(),s.expectedDomain(),s.searchType(),s.scope(),s.startDate(),s.endDate(),s.ownerDeclaredFinal(),s.propertyKind(),queryField(s,s.country()),queryField(s,s.device()),s.attribution(),s.propertyIdSha256(),s.originSha256(),s.expectedOrigin(),s.propertyTimezone(),s.sessionSource(),s.sessionMedium(),s.confirmSingleWebHostname(),s.confirmOnlyDeclaredFilters(),s.thresholding(),s.sampling(),s.sourceTimeZone(),s.grain(),s.dataStateDeclared(),s.csvFormatRevision(),s.reportedCtrConsistencyVerified(),s.populationCoverageKnown(),s.authorizesMetricPass());}
    private static boolean manual(String s){return s.equals("GSC_PAGE_CSV")||s.equals("GSC_QUERY_CSV")||s.equals("GA4_LANDING_CURRENT_CSV")||s.equals("GA4_LANDING_BASELINE_CSV")||s.equals(GscJointStoredEvaluator.SOURCE)||s.equals(LighthouseStoredEvaluator.SOURCE)||s.equals(Ga4AiReferralStoredEvaluator.SOURCE);}
    private static JsonNode queryField(SourceSnapshot s,String value){return !s.source().equals("GSC_QUERY_CSV")&&!GscJointStoredEvaluator.SOURCE.equals(s.source())?null:value==null?com.fasterxml.jackson.databind.node.NullNode.getInstance():com.fasterxml.jackson.databind.node.TextNode.valueOf(value);}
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
