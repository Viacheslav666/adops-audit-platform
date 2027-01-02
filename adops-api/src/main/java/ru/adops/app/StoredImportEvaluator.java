package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import java.util.function.Predicate;
import static ru.adops.app.StoredImportRepository.*;

/** Versioned, local-only evaluation of explicitly bound immutable provider receipts.
 * No acquisition, no provider clients, no arbitrary request JSON. Does not authorize PASS. */
final class StoredImportEvaluator {
    static final String REVISION="stored-import-evaluator-v1",REVISION_V2="stored-import-evaluator-v2",REVISION_V3="stored-import-evaluator-v3",REVISION_V4="stored-import-evaluator-v4",REVISION_V5="stored-import-evaluator-v5",REVISION_V6="stored-import-evaluator-v6",REVISION_V7="stored-import-evaluator-v7",REVISION_V8="stored-import-evaluator-v8",REVISION_V9="stored-import-evaluator-v9",REVISION_V10="stored-import-evaluator-v10",REVISION_V11="stored-import-evaluator-v11",REVISION_V12="stored-import-evaluator-v12",REVISION_V13="stored-import-evaluator-v13",REVISION_V14="stored-import-evaluator-v14",REVISION_V15="stored-import-evaluator-v15",REVISION_V16="stored-import-evaluator-v16",REVISION_V17="stored-import-evaluator-v17",REVISION_V18="stored-import-evaluator-v18",REVISION_V19="stored-import-evaluator-v19",REVISION_V20="stored-import-evaluator-v20",REVISION_V21="stored-import-evaluator-v21",REVISION_V22="stored-import-evaluator-v22",REVISION_V23="stored-import-evaluator-v23",REVISION_V24="stored-import-evaluator-v24",REVISION_V25="stored-import-evaluator-v25",REVISION_V26="stored-import-evaluator-v26",REVISION_V27="stored-import-evaluator-v27",REVISION_V28="stored-import-evaluator-v28",REVISION_V29="stored-import-evaluator-v29",REVISION_V30="stored-import-evaluator-v30",REVISION_V31="stored-import-evaluator-v31",REVISION_V32="stored-import-evaluator-v32",REVISION_V33="stored-import-evaluator-v33",REVISION_V34="stored-import-evaluator-v34",REVISION_V35="stored-import-evaluator-v35",REVISION_V36="stored-import-evaluator-v36",REVISION_V37="stored-import-evaluator-v37",REVISION_V38="stored-import-evaluator-v38",REVISION_V39="stored-import-evaluator-v39",REVISION_V40="stored-import-evaluator-v40",REVISION_V41="stored-import-evaluator-v41";
    static final Set<String> SUPPORTED=Set.of("M-05","M-06","M-33","M-34","M-35","M-41","M-77","A-16","N-47","M-V2");
    private static final Set<Integer> REDIRECTS=Set.of(301,302,307,308);
    private static final Set<String> CRAWL=Set.of("CRAWLSEO","OPENSEO","CANONRY");
    private static final Comparator<EvidenceRef> ORDER=Comparator.comparing(EvidenceRef::source)
        .thenComparing(EvidenceRef::importId).thenComparing(EvidenceRef::kind)
        .thenComparing(EvidenceRef::ordinal,Comparator.nullsFirst(Integer::compareTo));
    private static final Map<String,List<String>> MISSING=Map.of(
        "M-05",List.of("INTERNAL_LINK_REFERRERS","REDIRECT_TARGETS"),
        "M-06",List.of("GSC","FULL_URL_INVENTORY"),
        "M-33",List.of("DOM","H1_TEXT","SEARCH_INTENT"),
        "M-34",List.of("GSC","RENDERED_TITLE","TITLE_TEXT"),
        "M-35",List.of("GSC","RENDERED_DESCRIPTION","DESCRIPTION_TEXT"),
        "M-41",List.of("IMAGE_APPLICABILITY","RENDERED_DOM"),
        "M-77",List.of("FULL_CRAWL_INVENTORY","SOURCE_COVERAGE"),
        "A-16",List.of("GSC","GA4","BASELINE"),
        "N-47",List.of("PROMPT_PLAN","REPEATED_QUERY_RUNS"),
        "M-V2",List.of("PROMPT_PLAN","REPEATED_MODEL_RUNS","RESPONSE_TEXT"));

    record Page(EvidenceRef ref,String sha,boolean sameDomain,Integer status,
                boolean loaded,boolean indexable,Long h1,Long missingAlt,Boolean missingTitle,
                Boolean hasTitle,Boolean hasDescription){}
    record Issue(EvidenceRef ref,String sha,boolean sameDomain,String type){}
    record ManualRow(EvidenceRef ref,String sha,Long clicks,Long impressions,java.math.BigDecimal position){}
    record Source(SourceSnapshot snapshot,JsonNode receipt,List<Page> pages,List<Issue> issues,List<ManualRow> manualRows){
        String name(){return snapshot.source();}
        boolean fresh(){return "FRESH".equals(snapshot.freshness());}
        EvidenceRef metadata(){return new EvidenceRef(name(),snapshot.importId(),name().equals("ELMO")?"OBSERVATION":name().equals("GSC_PAGE_CSV")?"SUMMARY":"CRAWL",null);}
    }

    List<Outcome> evaluate(Plan plan,List<SourceData> receipts){
        Objects.requireNonNull(plan);Objects.requireNonNull(receipts);
        if(REVISION_V41.equals(plan.evaluatorRevision()))return evaluateN08(plan,receipts);
        if(REVISION_V40.equals(plan.evaluatorRevision()))return evaluateN12(plan,receipts);
        if(REVISION_V39.equals(plan.evaluatorRevision()))return evaluateHttpComparison(plan,receipts);
        if(plan.sources().stream().anyMatch(x->RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source())||x.httpComparison()!=null)||
            receipts.stream().anyMatch(x->RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source().source())||x.httpComparison()!=null||x.source().httpComparison()!=null))throw invalid();
        if(REVISION_V38.equals(plan.evaluatorRevision()))return evaluateN09(plan,receipts);
        if(REVISION_V37.equals(plan.evaluatorRevision()))return evaluateLighthouseReport(plan,receipts);
        if(REVISION_V36.equals(plan.evaluatorRevision()))return evaluateCrawl(plan,receipts);
        if(REVISION_V35.equals(plan.evaluatorRevision()))return evaluateF09(plan,receipts);
        if(REVISION_V34.equals(plan.evaluatorRevision()))return evaluateAiPage(plan,receipts);
        if(REVISION_V33.equals(plan.evaluatorRevision()))return evaluateFeatureBlocks(plan,receipts);
        if(REVISION_V32.equals(plan.evaluatorRevision()))return evaluateRanks(plan,receipts);
        if(REVISION_V31.equals(plan.evaluatorRevision()))return evaluateHost(plan,receipts);
        if(REVISION_V30.equals(plan.evaluatorRevision()))return evaluateOverlap(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.serpCorpus()!=null||SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.serpCorpus()!=null||x.source().serpCorpus()!=null||SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V29.equals(plan.evaluatorRevision()))return evaluateQueryCollection(plan,receipts);
        if(REVISION_V28.equals(plan.evaluatorRevision()))return evaluatePricing(plan,receipts);
        if(REVISION_V27.equals(plan.evaluatorRevision()))return evaluateReachability(plan,receipts);
        if(REVISION_V26.equals(plan.evaluatorRevision()))return evaluateSameas(plan,receipts);
        if(REVISION_V25.equals(plan.evaluatorRevision()))return evaluateFreshness(plan,receipts);
        if(REVISION_V24.equals(plan.evaluatorRevision()))return evaluateLastmod(plan,receipts);
        if(REVISION_V23.equals(plan.evaluatorRevision()))return evaluateJourney(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.canonryAgentJourney()!=null||CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.canonryAgentJourney()!=null||x.source().canonryAgentJourney()!=null||CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V22.equals(plan.evaluatorRevision()))return evaluateManifest(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.elmoAuditManifest()!=null||ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.elmoAuditManifest()!=null||x.source().elmoAuditManifest()!=null||ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V21.equals(plan.evaluatorRevision()))return evaluateVideo(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.harVideoResponse()!=null||HarVideoResponseStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.harVideoResponse()!=null||x.source().harVideoResponse()!=null||HarVideoResponseStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V20.equals(plan.evaluatorRevision()))return evaluatePassages(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.elmoArticlePassages()!=null||ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.elmoArticlePassages()!=null||x.source().elmoArticlePassages()!=null||ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V19.equals(plan.evaluatorRevision()))return evaluateReadiness(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.elmoAgentReadiness()!=null||ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.elmoAgentReadiness()!=null||x.source().elmoAgentReadiness()!=null||ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V18.equals(plan.evaluatorRevision()))return evaluateTraffic(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.canonryTrafficEvents()!=null||CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.canonryTrafficEvents()!=null||x.source().canonryTrafficEvents()!=null||CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V17.equals(plan.evaluatorRevision()))return evaluateHar(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.harImageResponse()!=null||HarImageResponseStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.harImageResponse()!=null||x.source().harImageResponse()!=null||HarImageResponseStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V16.equals(plan.evaluatorRevision()))return evaluateDelivery(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.lighthouseDelivery()!=null||LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.lighthouseDelivery()!=null||x.source().lighthouseDelivery()!=null||LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(serpRevision(plan.evaluatorRevision()))return evaluateSerp(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.serpAdvanced()!=null||SerpAdvancedStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.serpAdvanced()!=null||x.source().serpAdvanced()!=null||SerpAdvancedStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V13.equals(plan.evaluatorRevision()))return evaluateCanonryFindings(plan,receipts);
        if(receipts.stream().anyMatch(x->x.canonryPageFinding()!=null))throw invalid();
        if(browserRevision(plan.evaluatorRevision()))return evaluateBrowser(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.browserComparison()!=null||BrowserComparisonStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.browserComparison()!=null||x.source().browserComparison()!=null||BrowserComparisonStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V10.equals(plan.evaluatorRevision()))return evaluateV10(plan,receipts);
        if(plan.elmoLeaderPolicy()!=null)throw invalid();
        if(REVISION_V9.equals(plan.evaluatorRevision()))return evaluateV9(plan,receipts);
        if(plan.sources().stream().anyMatch(x->x.ga4AiReferral()!=null||Ga4AiReferralStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.ga4AiReferral()!=null||x.source().ga4AiReferral()!=null||Ga4AiReferralStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V8.equals(plan.evaluatorRevision()))return evaluateV8(plan,receipts,false);
        if(plan.sources().stream().anyMatch(x->x.lighthouse()!=null||LighthouseStoredEvaluator.SOURCE.equals(x.source()))||
            receipts.stream().anyMatch(x->x.lighthouse()!=null||x.source().lighthouse()!=null||LighthouseStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V7.equals(plan.evaluatorRevision()))return evaluateV7(plan,receipts);
        if(plan.jointPolicies()!=null||plan.sources().stream().anyMatch(x->GscJointStoredEvaluator.SOURCE.equals(x.source()))||receipts.stream().anyMatch(x->x.joint()!=null||GscJointStoredEvaluator.SOURCE.equals(x.source().source())))throw invalid();
        if(REVISION_V6.equals(plan.evaluatorRevision()))return evaluateV6(plan,receipts);
        if(REVISION_V5.equals(plan.evaluatorRevision()))return evaluateV5(plan,receipts);
        if(REVISION_V4.equals(plan.evaluatorRevision()))return evaluateV4(plan,receipts);
        if(REVISION_V3.equals(plan.evaluatorRevision()))return evaluateV3(plan,receipts);
        boolean v2=REVISION_V2.equals(plan.evaluatorRevision());
        if(!v2&&!REVISION.equals(plan.evaluatorRevision())||plan.sources().size()!=receipts.size()||receipts.size()>(v2?5:4))throw invalid();
        Map<String,Source> sources=new TreeMap<>();
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||sources.containsKey(ss.source()))throw invalid();
            sources.put(ss.source(),parse(plan,d));
        }
        var manual=sources.get("GSC_PAGE_CSV");if(v2!=(manual!=null))throw invalid();
        List<Outcome> results=new ArrayList<>();
        for(String rule:plan.ruleIds()){var original=rule(rule,sources,new HashSet<>(plan.importantUrlSha256()));results.add(v2?augment(rule,original,sources,manual):original);}
        return List.copyOf(results);
    }
    private static final Set<String> NEW_SOURCES=Set.of("GSC_QUERY_CSV","GA4_LANDING_CURRENT_CSV","GA4_LANDING_BASELINE_CSV");
    private record QueryRow(EvidenceRef ref,String sha,Long impressions,java.math.BigDecimal position,boolean candidate){}
    private record LandingRow(EvidenceRef ref,String sha,Long sessions){}
    private record Analytics(SourceSnapshot snapshot,List<QueryRow> queries,List<LandingRow> landings){
        EvidenceRef metadata(){return new EvidenceRef(snapshot.source(),snapshot.importId(),"SUMMARY",null);}
        boolean fresh(){return "FRESH".equals(snapshot.freshness());}
    }
    private List<Outcome> evaluateV3(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||receipts.size()>8)throw invalid();
        Map<String,Source> sources=new TreeMap<>();Map<String,Analytics> analytics=new TreeMap<>();Set<String> seen=new HashSet<>();Set<UUID> ga4Ids=new HashSet<>();
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!seen.add(ss.source()))throw invalid();
            if(NEW_SOURCES.contains(ss.source())){
                if(ss.source().startsWith("GA4_")&&!ga4Ids.add(ss.importId()))throw invalid();
                analytics.put(ss.source(),parseAnalytics(plan,d));
            }else sources.put(ss.source(),parse(plan,d));
        }
        if(analytics.isEmpty())throw invalid();
        var out=new ArrayList<Outcome>();var manual=sources.get("GSC_PAGE_CSV");
        for(String id:plan.ruleIds()){
            if(id.equals("N-07")){out.add(queryOutcome(analytics.get("GSC_QUERY_CSV")));continue;}
            if(id.equals("N-11")){out.add(landingOutcome(analytics.get("GA4_LANDING_CURRENT_CSV"),analytics.get("GA4_LANDING_BASELINE_CSV")));continue;}
            if(id.equals("M-X7")&&manual==null){var missing=new ArrayList<>(manualMissing(id));missing.add("FRESH_COMPATIBLE_IMPORT");
                out.add(outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),missing,List.of(),List.of()));continue;}
            var base=rule(id,sources,new HashSet<>(plan.importantUrlSha256()));
            if(manual!=null)base=augment(id,base,sources,manual);
            if(id.equals("A-16")&&!base.verdict().equals("FAIL")){
                var refs=new ArrayList<>(base.evidence());var reasons=new LinkedHashSet<String>();
                if(!refs.isEmpty())reasons.addAll(base.reasonCodes());
                for(var a:analytics.values()){
                    refs.add(a.metadata());
                    reasons.add(a.snapshot().source().equals("GA4_LANDING_BASELINE_CSV")?"OWNER_DECLARED_BASELINE_PERIOD":
                        switch(a.snapshot().freshness()){case "FRESH"->"OWNER_DECLARED_REPORT_FRESH";case "STALE"->"OWNER_DECLARED_REPORT_STALE";default->"OWNER_DECLARED_REPORT_UNVERIFIED";});
                }
                var missing=new TreeSet<String>(List.of("GSC","GA4","BASELINE","VERIFIED_GSC","VERIFIED_GA4"));
                base=outcome(id,"COMPLETED","PARTIAL",List.copyOf(reasons),List.copyOf(missing),refs,analytics.values().stream().map(Analytics::metadata).toList());
            }
            out.add(base);
        }
        return List.copyOf(out);
    }
    private static Analytics parseAnalytics(Plan plan,SourceData d){
        var s=d.source();var r=d.receipt();var m=obj(r,"declared");boolean query=s.source().equals("GSC_QUERY_CSV");
        requireVersion(s,"owner-upload-v1",query?"gsc-query-csv-v1":"ga4-landing-csv-v1");
        if(!str(r,"projectId").equals(plan.projectId().toString())||!str(r,"configVersionId").equals(plan.configVersionId().toString())||
            !str(r,"revision").equals(s.normalizerRevision())||!"OWNER_UPLOADED_UNVERIFIED".equals(str(r,"sourceTrust"))||!"OWNER_UPLOADED_UNVERIFIED".equals(s.sourceTrust())||
            !sha(r,"normalizedSha256").equals(s.normalizedSha256())||!str(m,"startDate").equals(s.startDate().toString())||!str(m,"endDate").equals(s.endDate().toString())||
            bool(r,"populationCoverageKnown")||bool(r,"authorizesMetricPass"))throw invalid();
        List<QueryRow> queries=new ArrayList<>();List<LandingRow> landings=new ArrayList<>();Set<String> seen=new HashSet<>();
        var a=arr(r,"rows");if(a.size()>1000||count(r,"returnedRows")!=a.size())throw invalid();
        if(query){
            if(!sha(m,"sitePropertySha256").equals(s.propertySha256())||!str(m,"propertyKind").equals(s.propertyKind())||
                !str(m,"searchType").equals(s.searchType())||!str(m,"scope").equals(s.scope())||
                !Objects.equals(boolOrNull(m,"ownerDeclaredFinal"),s.ownerDeclaredFinal())||!"America/Los_Angeles".equals(str(m,"timezone"))||
                !Objects.equals(nullableText(m,"countryEquals"),s.country())||!Objects.equals(nullableText(m,"deviceEquals"),s.device()))throw invalid();
            int n=0;for(var row:a){n++;String hash=sha(row,"querySha256");if(count(row,"ordinal")!=n||!seen.add(hash))throw invalid();
                Long impressions=positiveLongOrNull(row,"impressions");var position=positiveDecimalOrNull(row,"position");boolean candidate=bool(row,"n07Candidate");
                if(candidate!=("WEB".equals(s.searchType())&&impressions!=null&&position!=null&&position.compareTo(java.math.BigDecimal.valueOf(4))>=0&&position.compareTo(java.math.BigDecimal.valueOf(20))<=0))throw invalid();
                queries.add(new QueryRow(ref(s,"QUERY",n),hash,impressions,position,candidate));}
        }else{
            if(!sha(m,"propertyIdSha256").equals(s.propertyIdSha256())||!sha(m,"originSha256").equals(s.originSha256())||
                !str(m,"propertyTimezone").equals(s.propertyTimezone())||!str(m,"sessionSource").equals(s.sessionSource())||!str(m,"sessionMedium").equals(s.sessionMedium())||
                !Objects.equals(bool(m,"confirmSingleWebHostname"),s.confirmSingleWebHostname())||!Objects.equals(bool(m,"confirmOnlyDeclaredFilters"),s.confirmOnlyDeclaredFilters())||
                !str(m,"thresholding").equals(s.thresholding())||!str(m,"sampling").equals(s.sampling()))throw invalid();
            int n=0;for(var row:a){n++;String kind=str(row,"landingKind");String hash=nullableText(row,"landingPathSha256");if(count(row,"ordinal")!=n||!Set.of("PATH","NOT_SET","OTHER").contains(kind)||("PATH".equals(kind)?hash==null||!hash.matches("[a-f0-9]{64}"):hash!=null)||!seen.add(kind+":"+hash))throw invalid();
                Long sessions=positiveLongOrNull(row,"sessions"),engaged=positiveLongOrNull(row,"engagedSessions");
                if(sessions!=null&&engaged!=null&&engaged>sessions)throw invalid();
                if("PATH".equals(kind))landings.add(new LandingRow(ref(s,"LANDING",n),hash,sessions));}
        }
        return new Analytics(s,List.copyOf(queries),List.copyOf(landings));
    }
    private static String nullableText(JsonNode o,String key){var v=field(o,key);return v.isNull()?null:str(o,key);}
    private static boolean full28(SourceSnapshot s){return s.startDate()!=null&&s.endDate()!=null&&java.time.temporal.ChronoUnit.DAYS.between(s.startDate(),s.endDate())==27;}
    private static final List<String> QUERY_MISSING=List.of("VERIFIED_GSC","QUERY_PAGE_REPORT","PEER_CTR","CURRENT_RANK","COMPARABLE_PERIODS");
    private static final List<String> LANDING_MISSING=List.of("VERIFIED_GA4","POPULATION_COVERAGE","SEO_ATTRIBUTION","GSC","EVENT_CALENDAR");
    private static Outcome analyticsNoData(String id,List<String> missing){var m=new ArrayList<>(missing);m.add("FRESH_COMPATIBLE_IMPORT");return outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),m,List.of(),List.of());}
    private static Outcome queryOutcome(Analytics a){
        if(a==null||!a.fresh()||!"WEB".equals(a.snapshot().searchType())||!"OVERALL".equals(a.snapshot().scope())||!full28(a.snapshot())||!Boolean.TRUE.equals(a.snapshot().ownerDeclaredFinal()))return analyticsNoData("N-07",QUERY_MISSING);
        var refs=a.queries().stream().filter(q->q.candidate()&&q.impressions()!=null&&q.impressions()>=100).map(QueryRow::ref).toList();
        return outcome("N-07","COMPLETED","PARTIAL",List.of(refs.isEmpty()?"OWNER_DECLARED_QUERY_SAMPLE_ONLY":"OWNER_DECLARED_QUERY_OPPORTUNITY"),QUERY_MISSING,
            refs.isEmpty()?List.of(a.metadata()):refs,List.of());
    }
    private static boolean compatibleLanding(Analytics current,Analytics baseline){
        if(current==null||baseline==null||!current.fresh()||!Set.of("FRESH","STALE").contains(baseline.snapshot().freshness()))return false;
        var a=current.snapshot();var b=baseline.snapshot();
        if(!full28(a)||!full28(b)||!b.endDate().plusDays(1).equals(a.startDate())||a.importId().equals(b.importId()))return false;
        return Objects.equals(a.configVersionId(),b.configVersionId())&&Objects.equals(a.propertyIdSha256(),b.propertyIdSha256())&&
            Objects.equals(a.originSha256(),b.originSha256())&&Objects.equals(a.expectedOrigin(),b.expectedOrigin())&&Objects.equals(a.propertyTimezone(),b.propertyTimezone())&&
            "google".equals(a.sessionSource())&&"google".equals(b.sessionSource())&&"organic".equals(a.sessionMedium())&&"organic".equals(b.sessionMedium())&&
            Boolean.TRUE.equals(a.confirmSingleWebHostname())&&Boolean.TRUE.equals(b.confirmSingleWebHostname())&&Boolean.TRUE.equals(a.confirmOnlyDeclaredFilters())&&Boolean.TRUE.equals(b.confirmOnlyDeclaredFilters())&&
            "NOT_APPLIED".equals(a.thresholding())&&"NOT_APPLIED".equals(b.thresholding())&&"NOT_APPLIED".equals(a.sampling())&&"NOT_APPLIED".equals(b.sampling());
    }
    private record LandingPair(LandingRow current,LandingRow baseline){boolean lower(){return current.sessions()<baseline.sessions();}}
    private static Outcome landingOutcome(Analytics current,Analytics baseline){
        if(!compatibleLanding(current,baseline))return analyticsNoData("N-11",LANDING_MISSING);
        var old=new HashMap<String,LandingRow>();for(var row:baseline.landings())if(row.sessions()!=null)old.put(row.sha(),row);
        var pairs=new ArrayList<LandingPair>();for(var row:current.landings())if(row.sessions()!=null&&old.containsKey(row.sha()))pairs.add(new LandingPair(row,old.get(row.sha())));
        if(pairs.isEmpty())return analyticsNoData("N-11",LANDING_MISSING);
        pairs.sort(Comparator.comparing(LandingPair::lower).reversed().thenComparing(p->p.current().sha()));
        var retained=pairs.stream().limit(50).flatMap(p->java.util.stream.Stream.of(p.current().ref(),p.baseline().ref())).sorted(ORDER).toList();
        return new Outcome("N-11","COMPLETED","PARTIAL",false,List.of(pairs.getFirst().lower()?"OWNER_DECLARED_GA4_LOWER_RETAINED_SESSIONS":"OWNER_DECLARED_GA4_COMPARABLE_RETAINED_SESSIONS"),
            LANDING_MISSING,retained,pairs.size()*2,pairs.size()*2-retained.size());
    }
    private static final Set<String> NEW_RULES=Set.of("M-12","M-16","M-X2","F-03","M-V3","M-V4","N-36","N-40","N-42","A-10","S-09");
    private static final Map<String,List<String>> PROVIDER_MISSING=Map.ofEntries(
        Map.entry("M-12",List.of("PARAMETER_POLICY","USER_CANONICAL","GOOGLE_CANONICAL","URL_INSPECTION")),
        Map.entry("M-16",List.of("CRUX_P75","DEVICE_CONTEXT","LIGHTHOUSE","VITALS_HISTORY")),
        Map.entry("M-X2",List.of("GSC_INDEX_STATUS","URL_INSPECTION","APPROVED_SITEMAP")),
        Map.entry("F-03",List.of("SCHEMA_VALIDATOR","LLMS_CONTENT","API_INVENTORY","VISIBLE_CONTENT","RELEASE_MATCH")),
        Map.entry("M-V3",List.of("CITATION_TEXT","REPEATED_RUNS","MARKET_FILTERS","CITATION_CLASSIFICATION")),
        Map.entry("M-V4",List.of("RESPONSE_TEXT","HUMAN_VERIFICATION","REPEATED_RUNS","MARKET_FILTERS")),
        Map.entry("N-36",List.of("RESPONSE_TEXT","RECOMMENDATION_REVIEW","PROMPT_CLASSIFICATION","REPEATED_RUNS")),
        Map.entry("N-40",List.of("RESPONSE_TEXT","FACT_VERIFICATION","HUMAN_VERIFICATION","REPEATED_RUNS")),
        Map.entry("N-42",List.of("RESPONSE_TEXT","PROMPT_CLASSIFICATION","BRAND_DICTIONARY","REPEATED_RUNS")),
        Map.entry("A-10",List.of("PROMPT_PLAN","EXPECTED_RUNS","LANGUAGE_CONTEXT","FAILURE_INVENTORY","REPEATED_RUNS")),
        Map.entry("S-09",List.of("CONFIGURED_MODELS","PROVIDER_AVAILABILITY","MATCHED_PROMPT","REPEATED_RUNS")));
    private List<Outcome> evaluateV4(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||receipts.size()>8||plan.ruleIds().stream().noneMatch(NEW_RULES::contains))throw invalid();
        // Preserve the established evaluator for each historical source set. Revision v4 remains the durable plan revision.
        var names=new HashSet<String>();for(var d:receipts){if(!plan.sources().contains(d.source())||!names.add(d.source().source())||!plan.configVersionId().equals(d.source().configVersionId()))throw invalid();}
        String legacy=names.stream().anyMatch(NEW_SOURCES::contains)?REVISION_V3:names.contains("GSC_PAGE_CSV")?REVISION_V2:REVISION;
        var legacyRules=plan.ruleIds().stream().filter(id->!NEW_RULES.contains(id)).toList();
        var legacyPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            legacyRules,plan.sources(),plan.maxAgeDays(),plan.importantUrlSha256(),plan.supportedRuleIds(),plan.unsupportedRuleIds(),legacy);
        var original=new HashMap<String,Outcome>();
        evaluate(legacyPlan,receipts).forEach(o->original.put(o.ruleId(),o));
        var sources=new TreeMap<String,Source>();
        for(var d:receipts)if(Set.of("CANONRY","CRAWLSEO","OPENSEO","ELMO").contains(d.source().source())){
            if(d.source().sourceTrust()!=null)throw invalid();var a=parse(plan,d);
            if(a.fresh())sources.put(a.name(),a);
        }
        var result=new ArrayList<Outcome>();
        for(String id:plan.ruleIds()){
            if(NEW_RULES.contains(id)){result.add(providerCandidate(id,sources,new HashSet<>(plan.importantUrlSha256())));continue;}
            var o=Objects.requireNonNull(original.get(id));
            // In revision four all original thirteen are supported; no source is not an unsupported rule.
            if(o.status().equals("SKIPPED")){
                if(id.equals("N-07"))o=queryOutcome(null);
                else if(id.equals("N-11"))o=landingOutcome(null,null);
                else if(id.equals("M-X7")){var missing=new ArrayList<>(manualMissing(id));missing.add("FRESH_COMPATIBLE_IMPORT");
                    o=outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),missing,List.of(),List.of());}
            }
            result.add(o);
        }
        return List.copyOf(result);
    }
    private static final String GRAPH_SOURCE="CANONRY_GRAPH";
    private static final com.fasterxml.jackson.databind.ObjectMapper GRAPH_JSON=new com.fasterxml.jackson.databind.ObjectMapper()
        .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
    /** Shared V6 per-plan legacy projection. Build capability remains the full family, never a promise for an unselected source. */
    static String effectiveLegacyRevision(List<String> selected,List<SourceSnapshot> sources){
        var old=selected.stream().filter(id->!CanonryWitnessEvaluator.SUPPORTED.contains(id)).toList();
        var names=sources.stream().map(SourceSnapshot::source).collect(java.util.stream.Collectors.toSet());
        return names.contains(GRAPH_SOURCE)||old.stream().anyMatch(CanonryGraphEvaluator.SUPPORTED::contains)?REVISION_V5:
            old.stream().anyMatch(NEW_RULES::contains)?REVISION_V4:
            names.stream().anyMatch(NEW_SOURCES::contains)?REVISION_V3:names.contains("GSC_PAGE_CSV")?REVISION_V2:REVISION;
    }
    static Set<String> legacySupported(String revision){return switch(revision){
        case REVISION_V5->StoredImportRepository.SUPPORTED_V5;
        case REVISION_V4->StoredImportRepository.SUPPORTED;
        case REVISION_V3->StoredImportRepository.SUPPORTED_V3;
        case REVISION_V2->StoredImportRepository.SUPPORTED_V2;
        case REVISION->StoredImportRepository.SUPPORTED_V1;
        default->throw invalid();};}
    static Set<String> v6PlanSupported(List<String> selected,List<SourceSnapshot> sources){
        var out=new HashSet<>(legacySupported(effectiveLegacyRevision(selected,sources)));out.addAll(CanonryWitnessEvaluator.SUPPORTED);return Set.copyOf(out);
    }
    /** V7 strips joint source/rules before the first legacy selection; V6 then derives its own residual V1–5. */
    static String v7LegacyRevision(List<String> selected,List<SourceSnapshot> sources){
        var old=selected.stream().filter(id->!GscJointStoredEvaluator.SUPPORTED.contains(id)).toList();
        var legacy=sources.stream().filter(x->!GscJointStoredEvaluator.SOURCE.equals(x.source())).toList();
        return old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains)?REVISION_V6:effectiveLegacyRevision(old,legacy);
    }
    static Set<String> v7PlanSupported(List<String> selected,List<SourceSnapshot> sources){
        var old=selected.stream().filter(id->!GscJointStoredEvaluator.SUPPORTED.contains(id)).toList();
        var legacy=sources.stream().filter(x->!GscJointStoredEvaluator.SOURCE.equals(x.source())).toList();
        String revision=v7LegacyRevision(selected,sources);
        var admitted=new HashSet<>(REVISION_V6.equals(revision)?v6PlanSupported(old,legacy):legacySupported(revision));
        admitted.addAll(GscJointStoredEvaluator.SUPPORTED);return Set.copyOf(admitted);
    }
    /** V8 strips its four rules and typed report first; then use the existing V7/V6 selector untouched. */
    static List<String> v8LegacyRules(List<String> selected){
        return selected.stream().filter(id->!LighthouseStoredEvaluator.SUPPORTED.contains(id)).toList();
    }
    static List<SourceSnapshot> v8LegacySources(List<SourceSnapshot> sources){
        return sources.stream().filter(s->!LighthouseStoredEvaluator.SOURCE.equals(s.source())).toList();
    }
    static String v8LegacyRevision(List<String> selected,List<SourceSnapshot> sources){
        var old=v8LegacyRules(selected);var legacy=v8LegacySources(sources);
        if(old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains))return REVISION_V7;
        if(legacy.stream().anyMatch(s->GscJointStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        return old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains)?REVISION_V6:effectiveLegacyRevision(old,legacy);
    }
    static Set<String> v8PlanSupported(List<String> selected,List<SourceSnapshot> sources){
        if(selected.stream().noneMatch(LighthouseStoredEvaluator.SUPPORTED::contains))throw invalid();
        var old=v8LegacyRules(selected);var legacy=v8LegacySources(sources);
        String revision=v8LegacyRevision(selected,sources);
        var admitted=new HashSet<String>();
        if(!old.isEmpty())admitted.addAll(REVISION_V7.equals(revision)?v7PlanSupported(old,legacy):REVISION_V6.equals(revision)?v6PlanSupported(old,legacy):legacySupported(revision));
        admitted.addAll(LighthouseStoredEvaluator.SUPPORTED);
        return Set.copyOf(admitted);
    }
    /** V9 removes its source and single rule before the existing nested selectors.
     * Historical V1–8 rule eligibility and revision selection remain unrelated to new build support. */
    static List<String> v9LegacyRules(List<String> selected){
        return selected.stream().filter(id->!Ga4AiReferralStoredEvaluator.SUPPORTED_RULE.equals(id)).toList();
    }
    static List<SourceSnapshot> v9LegacySources(List<SourceSnapshot> sources){
        return sources.stream().filter(s->!Ga4AiReferralStoredEvaluator.SOURCE.equals(s.source())).toList();
    }
    static String v9LegacyRevision(List<String> selected,List<SourceSnapshot> sources){
        var old=v9LegacyRules(selected);var legacy=v9LegacySources(sources);
        if(old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains))return REVISION_V8;
        if(legacy.stream().anyMatch(s->LighthouseStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        if(old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains))return REVISION_V7;
        if(legacy.stream().anyMatch(s->GscJointStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        return old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains)?REVISION_V6:effectiveLegacyRevision(old,legacy);
    }
    private static Set<String> planSupported(String revision,List<String> rules,List<SourceSnapshot> src){
        return switch(revision){
            case REVISION_V41 -> n08PlanSupported(rules,src);
            case REVISION_V40 -> n12PlanSupported(rules,src);
            case REVISION_V39 -> httpComparisonPlanSupported(rules,src);
            case REVISION_V38 -> n09PlanSupported(rules,src);
            case REVISION_V37 -> lighthouseReportPlanSupported(rules,src);
            case REVISION_V36 -> crawlPlanSupported(rules,src);
            case REVISION_V35 -> f09PlanSupported(rules,src);
            case REVISION_V34 -> aiPagePlanSupported(rules,src);
            case REVISION_V33 -> featurePlanSupported(rules,src);
            case REVISION_V32 -> rankPlanSupported(rules,src);
            case REVISION_V31 -> hostPlanSupported(rules,src);
            case REVISION_V30 -> overlapPlanSupported(rules,src);
            case REVISION_V29 -> collectionPlanSupported(rules,src);
            case REVISION_V28 -> pricingPlanSupported(rules,src);
            case REVISION_V27 -> reachabilityPlanSupported(rules,src);
            case REVISION_V26 -> sameasPlanSupported(rules,src);
            case REVISION_V25 -> freshnessPlanSupported(rules,src);
            case REVISION_V24 -> lastmodPlanSupported(rules,src);
            case REVISION_V23 -> journeyPlanSupported(rules,src);
            case REVISION_V22 -> manifestPlanSupported(rules,src);
            case REVISION_V21 -> videoPlanSupported(rules,src);
            case REVISION_V20 -> passagesPlanSupported(rules,src);
            case REVISION_V19 -> readinessPlanSupported(rules,src);
            case REVISION_V18 -> trafficPlanSupported(rules,src);
            case REVISION_V17 -> harPlanSupported(rules,src);
            case REVISION_V16 -> deliveryPlanSupported(rules,src);
            case REVISION_V15,REVISION_V14 -> serpPlanSupported(revision,rules,src);
            case REVISION_V13 -> canonryPlanSupported(rules,src);
            case REVISION_V11,REVISION_V12 -> browserPlanSupported(revision,rules,src);
            case REVISION_V10 -> v10PlanSupported(rules,src);
            case REVISION_V9 -> v9PlanSupported(rules,src);
            case REVISION_V8 -> v8PlanSupported(rules,src);
            case REVISION_V7 -> v7PlanSupported(rules,src);
            case REVISION_V6 -> v6PlanSupported(rules,src);
            default -> legacySupported(revision);
        };
    }
    static Set<String> v9PlanSupported(List<String> selected,List<SourceSnapshot> sources){
        if(!selected.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE)||!v9SelectionsAllowed(selected,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=v9LegacyRules(selected);var legacy=v9LegacySources(sources);
        String revision=v9LegacyRevision(selected,sources);
        var admitted=new HashSet<String>();
        if(!old.isEmpty())admitted.addAll(planSupported(revision,old,legacy));
        admitted.add(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE);return Set.copyOf(admitted);
    }
    /** Check only the new request family; older requests retain their original admission rules. */
    static boolean v9SelectionsAllowed(List<String> chosen,List<SourceSelection> selections){
        if(!chosen.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE)||selections.isEmpty()||selections.size()>12||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!LEGACY_SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=v9LegacyRules(chosen);var names=selections.stream().map(SourceSelection::source)
            .filter(x->!Ga4AiReferralStoredEvaluator.SOURCE.equals(x)).collect(java.util.stream.Collectors.toCollection(HashSet::new));
        boolean v8=old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains);
        if(!v8&&names.contains(LighthouseStoredEvaluator.SOURCE)||v8&&names.size()>11)return false;
        if(v8){old=v8LegacyRules(old);names.remove(LighthouseStoredEvaluator.SOURCE);}
        boolean v7=old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains);
        if(!v7&&names.contains(GscJointStoredEvaluator.SOURCE)||v7&&names.size()>10)return false;
        if(v7){old=old.stream().filter(x->!GscJointStoredEvaluator.SUPPORTED.contains(x)).toList();names.remove(GscJointStoredEvaluator.SOURCE);}
        boolean v6=old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains);
        boolean v5=names.contains(GRAPH_SOURCE)||old.stream().anyMatch(CanonryGraphEvaluator.SUPPORTED::contains);
        int cap=v6||v5?9:old.stream().anyMatch(NEW_RULES::contains)||names.stream().anyMatch(NEW_SOURCES::contains)?8:names.contains("GSC_PAGE_CSV")?5:4;
        return names.size()<=cap;
    }
    static boolean lighthouseRevision(String outer,List<String> selected,List<SourceSnapshot> sources){
        if(REVISION_V41.equals(outer))return n08LegacyRules(selected).isEmpty()?false:lighthouseRevision(n08PriorRevision(selected,sources),n08LegacyRules(selected),n08LegacySources(selected,sources));
        if(REVISION_V40.equals(outer))return n12LegacyRules(selected).isEmpty()?false:lighthouseRevision(n12PriorRevision(selected,sources),n12LegacyRules(selected),n12LegacySources(selected,sources));
        if(REVISION_V39.equals(outer))return httpComparisonLegacyRules(selected).isEmpty()?false:lighthouseRevision(httpComparisonPriorRevision(selected,sources),httpComparisonLegacyRules(selected),httpComparisonLegacySources(selected,sources));
        if(REVISION_V38.equals(outer))return n09LegacyRules(selected).isEmpty()?false:lighthouseRevision(n09PriorRevision(selected,sources),n09LegacyRules(selected),n09LegacySources(selected,sources));
        if(REVISION_V37.equals(outer))return lighthouseReportLegacyRules(selected).isEmpty()?false:lighthouseRevision(lighthouseReportPriorRevision(selected,sources),lighthouseReportLegacyRules(selected),lighthouseReportLegacySources(selected,sources));
        if(REVISION_V36.equals(outer))return crawlLegacyRules(selected).isEmpty()?false:lighthouseRevision(crawlPriorRevision(selected,sources),crawlLegacyRules(selected),crawlLegacySources(selected,sources));
        if(REVISION_V35.equals(outer))return f09LegacyRules(selected).isEmpty()?false:lighthouseRevision(f09PriorRevision(selected,sources),f09LegacyRules(selected),f09LegacySources(selected,sources));
        if(REVISION_V34.equals(outer))return aiPageLegacyRules(selected).isEmpty()?false:lighthouseRevision(aiPagePriorRevision(selected,sources),aiPageLegacyRules(selected),aiPageLegacySources(selected,sources));
        if(REVISION_V33.equals(outer))return featureLegacyRules(selected).isEmpty()?false:lighthouseRevision(featurePriorRevision(selected,sources),featureLegacyRules(selected),featureLegacySources(selected,sources));
        if(REVISION_V32.equals(outer))return rankLegacyRules(selected).isEmpty()?false:lighthouseRevision(rankPriorRevision(selected,sources),rankLegacyRules(selected),rankLegacySources(selected,sources));
        if(REVISION_V31.equals(outer))return hostLegacyRules(selected).isEmpty()?false:lighthouseRevision(hostPriorRevision(selected,sources),hostLegacyRules(selected),hostLegacySources(selected,sources));
        if(REVISION_V30.equals(outer))return lighthouseRevision(overlapPriorRevision(selected,sources),overlapLegacyRules(selected),overlapLegacySources(sources));
        if(REVISION_V29.equals(outer))return lighthouseRevision(collectionPriorRevision(selected,sources),collectionLegacyRules(selected),sources);
        if(REVISION_V28.equals(outer))return lighthouseRevision(pricingPriorRevision(selected,sources),pricingLegacyRules(selected),pricingLegacySources(selected,sources));
        if(REVISION_V27.equals(outer))return lighthouseRevision(reachabilityPriorRevision(selected,sources),reachabilityLegacyRules(selected),reachabilityLegacySources(selected,sources));
        if(REVISION_V26.equals(outer))return lighthouseRevision(sameasPriorRevision(selected,sources),sameasLegacyRules(selected),sameasLegacySources(selected,sources));
        if(REVISION_V25.equals(outer))return lighthouseRevision(freshnessPriorRevision(selected,sources),freshnessLegacyRules(selected),freshnessLegacySources(selected,sources));
        if(REVISION_V24.equals(outer))return lighthouseRevision(lastmodPriorRevision(selected,sources),lastmodLegacyRules(selected),lastmodLegacySources(selected,sources));
        if(REVISION_V23.equals(outer))return lighthouseRevision(journeyPriorRevision(selected,sources),journeyLegacyRules(selected),journeyLegacySources(sources));
        if(REVISION_V22.equals(outer))return lighthouseRevision(manifestPriorRevision(selected,sources),manifestLegacyRules(selected),manifestLegacySources(sources));
        if(REVISION_V21.equals(outer))return lighthouseRevision(videoPriorRevision(selected,sources),videoLegacyRules(selected),videoLegacySources(sources));
        if(REVISION_V20.equals(outer))return lighthouseRevision(passagesPriorRevision(selected,sources),passagesLegacyRules(selected),passagesLegacySources(sources));
        if(REVISION_V19.equals(outer))return lighthouseRevision(readinessPriorRevision(selected,sources),readinessLegacyRules(selected),readinessLegacySources(sources));
        if(REVISION_V18.equals(outer))return lighthouseRevision(trafficPriorRevision(selected,sources),trafficLegacyRules(selected),trafficLegacySources(sources));
        if(REVISION_V17.equals(outer))return lighthouseRevision(harPriorRevision(selected,sources),harLegacyRules(selected),harLegacySources(sources));
        if(REVISION_V16.equals(outer))return lighthouseRevision(deliveryPriorRevision(selected,sources),deliveryLegacyRules(selected),deliveryLegacySources(sources));
        if(serpRevision(outer))return lighthouseRevision(serpPriorRevision(outer,selected,sources),serpLegacyRules(outer,selected),serpLegacySources(sources));
        if(REVISION_V13.equals(outer))return lighthouseRevision(canonryPriorRevision(selected,sources),canonryLegacyRules(selected),sources);
        if(browserRevision(outer))return lighthouseRevision(browserLegacyRevision(outer,selected,sources),browserLegacyRules(outer,selected),v11LegacySources(sources));
        if(REVISION_V10.equals(outer))return lighthouseRevision(v10LegacyRevision(selected,sources),v10LegacyRules(selected),sources);
        return REVISION_V8.equals(outer)||REVISION_V9.equals(outer)&&REVISION_V8.equals(v9LegacyRevision(selected,sources));
    }
    static boolean jointRevision(String outer,List<String> selected,List<SourceSnapshot> sources){
        if(REVISION_V41.equals(outer))return n08LegacyRules(selected).isEmpty()?false:jointRevision(n08PriorRevision(selected,sources),n08LegacyRules(selected),n08LegacySources(selected,sources));
        if(REVISION_V40.equals(outer))return n12LegacyRules(selected).isEmpty()?false:jointRevision(n12PriorRevision(selected,sources),n12LegacyRules(selected),n12LegacySources(selected,sources));
        if(REVISION_V39.equals(outer))return httpComparisonLegacyRules(selected).isEmpty()?false:jointRevision(httpComparisonPriorRevision(selected,sources),httpComparisonLegacyRules(selected),httpComparisonLegacySources(selected,sources));
        if(REVISION_V38.equals(outer))return n09LegacyRules(selected).isEmpty()?false:jointRevision(n09PriorRevision(selected,sources),n09LegacyRules(selected),n09LegacySources(selected,sources));
        if(REVISION_V37.equals(outer))return lighthouseReportLegacyRules(selected).isEmpty()?false:jointRevision(lighthouseReportPriorRevision(selected,sources),lighthouseReportLegacyRules(selected),lighthouseReportLegacySources(selected,sources));
        if(REVISION_V36.equals(outer))return crawlLegacyRules(selected).isEmpty()?false:jointRevision(crawlPriorRevision(selected,sources),crawlLegacyRules(selected),crawlLegacySources(selected,sources));
        if(REVISION_V35.equals(outer))return f09LegacyRules(selected).isEmpty()?false:jointRevision(f09PriorRevision(selected,sources),f09LegacyRules(selected),f09LegacySources(selected,sources));
        if(REVISION_V34.equals(outer))return aiPageLegacyRules(selected).isEmpty()?false:jointRevision(aiPagePriorRevision(selected,sources),aiPageLegacyRules(selected),aiPageLegacySources(selected,sources));
        if(REVISION_V33.equals(outer))return featureLegacyRules(selected).isEmpty()?false:jointRevision(featurePriorRevision(selected,sources),featureLegacyRules(selected),featureLegacySources(selected,sources));
        if(REVISION_V32.equals(outer))return rankLegacyRules(selected).isEmpty()?false:jointRevision(rankPriorRevision(selected,sources),rankLegacyRules(selected),rankLegacySources(selected,sources));
        if(REVISION_V31.equals(outer))return hostLegacyRules(selected).isEmpty()?false:jointRevision(hostPriorRevision(selected,sources),hostLegacyRules(selected),hostLegacySources(selected,sources));
        if(REVISION_V30.equals(outer))return jointRevision(overlapPriorRevision(selected,sources),overlapLegacyRules(selected),overlapLegacySources(sources));
        if(REVISION_V29.equals(outer))return jointRevision(collectionPriorRevision(selected,sources),collectionLegacyRules(selected),sources);
        if(REVISION_V28.equals(outer))return jointRevision(pricingPriorRevision(selected,sources),pricingLegacyRules(selected),pricingLegacySources(selected,sources));
        if(REVISION_V27.equals(outer))return jointRevision(reachabilityPriorRevision(selected,sources),reachabilityLegacyRules(selected),reachabilityLegacySources(selected,sources));
        if(REVISION_V26.equals(outer))return jointRevision(sameasPriorRevision(selected,sources),sameasLegacyRules(selected),sameasLegacySources(selected,sources));
        if(REVISION_V25.equals(outer))return jointRevision(freshnessPriorRevision(selected,sources),freshnessLegacyRules(selected),freshnessLegacySources(selected,sources));
        if(REVISION_V24.equals(outer))return jointRevision(lastmodPriorRevision(selected,sources),lastmodLegacyRules(selected),lastmodLegacySources(selected,sources));
        if(REVISION_V23.equals(outer))return jointRevision(journeyPriorRevision(selected,sources),journeyLegacyRules(selected),journeyLegacySources(sources));
        if(REVISION_V22.equals(outer))return jointRevision(manifestPriorRevision(selected,sources),manifestLegacyRules(selected),manifestLegacySources(sources));
        if(REVISION_V21.equals(outer))return jointRevision(videoPriorRevision(selected,sources),videoLegacyRules(selected),videoLegacySources(sources));
        if(REVISION_V20.equals(outer))return jointRevision(passagesPriorRevision(selected,sources),passagesLegacyRules(selected),passagesLegacySources(sources));
        if(REVISION_V19.equals(outer))return jointRevision(readinessPriorRevision(selected,sources),readinessLegacyRules(selected),readinessLegacySources(sources));
        if(REVISION_V18.equals(outer))return jointRevision(trafficPriorRevision(selected,sources),trafficLegacyRules(selected),trafficLegacySources(sources));
        if(REVISION_V17.equals(outer))return jointRevision(harPriorRevision(selected,sources),harLegacyRules(selected),harLegacySources(sources));
        if(REVISION_V16.equals(outer))return jointRevision(deliveryPriorRevision(selected,sources),deliveryLegacyRules(selected),deliveryLegacySources(sources));
        if(serpRevision(outer))return jointRevision(serpPriorRevision(outer,selected,sources),serpLegacyRules(outer,selected),serpLegacySources(sources));
        if(REVISION_V13.equals(outer))return jointRevision(canonryPriorRevision(selected,sources),canonryLegacyRules(selected),sources);
        if(browserRevision(outer))return jointRevision(browserLegacyRevision(outer,selected,sources),browserLegacyRules(outer,selected),v11LegacySources(sources));
        if(REVISION_V10.equals(outer))return jointRevision(v10LegacyRevision(selected,sources),v10LegacyRules(selected),sources);
        if(REVISION_V9.equals(outer))return jointRevision(v9LegacyRevision(selected,sources),v9LegacyRules(selected),v9LegacySources(sources));
        return REVISION_V7.equals(outer)||REVISION_V8.equals(outer)&&REVISION_V7.equals(v8LegacyRevision(selected,sources));
    }
    static String graphRevision(String outer,List<String> selected,List<SourceSnapshot> sources){
        if(REVISION_V41.equals(outer))return n08LegacyRules(selected).isEmpty()?REVISION:graphRevision(n08PriorRevision(selected,sources),n08LegacyRules(selected),n08LegacySources(selected,sources));
        if(REVISION_V40.equals(outer))return n12LegacyRules(selected).isEmpty()?REVISION:graphRevision(n12PriorRevision(selected,sources),n12LegacyRules(selected),n12LegacySources(selected,sources));
        if(REVISION_V39.equals(outer))return httpComparisonLegacyRules(selected).isEmpty()?REVISION:graphRevision(httpComparisonPriorRevision(selected,sources),httpComparisonLegacyRules(selected),httpComparisonLegacySources(selected,sources));
        if(REVISION_V38.equals(outer))return n09LegacyRules(selected).isEmpty()?REVISION:graphRevision(n09PriorRevision(selected,sources),n09LegacyRules(selected),n09LegacySources(selected,sources));
        if(REVISION_V37.equals(outer))return lighthouseReportLegacyRules(selected).isEmpty()?REVISION:graphRevision(lighthouseReportPriorRevision(selected,sources),lighthouseReportLegacyRules(selected),lighthouseReportLegacySources(selected,sources));
        if(REVISION_V36.equals(outer))return crawlLegacyRules(selected).isEmpty()?REVISION:graphRevision(crawlPriorRevision(selected,sources),crawlLegacyRules(selected),crawlLegacySources(selected,sources));
        if(REVISION_V35.equals(outer))return f09LegacyRules(selected).isEmpty()?REVISION:graphRevision(f09PriorRevision(selected,sources),f09LegacyRules(selected),f09LegacySources(selected,sources));
        if(REVISION_V34.equals(outer))return aiPageLegacyRules(selected).isEmpty()?REVISION:graphRevision(aiPagePriorRevision(selected,sources),aiPageLegacyRules(selected),aiPageLegacySources(selected,sources));
        if(REVISION_V33.equals(outer))return featureLegacyRules(selected).isEmpty()?REVISION:graphRevision(featurePriorRevision(selected,sources),featureLegacyRules(selected),featureLegacySources(selected,sources));
        if(REVISION_V32.equals(outer))return rankLegacyRules(selected).isEmpty()?REVISION:graphRevision(rankPriorRevision(selected,sources),rankLegacyRules(selected),rankLegacySources(selected,sources));
        if(REVISION_V31.equals(outer))return hostLegacyRules(selected).isEmpty()?REVISION:graphRevision(hostPriorRevision(selected,sources),hostLegacyRules(selected),hostLegacySources(selected,sources));
        if(REVISION_V30.equals(outer))return graphRevision(overlapPriorRevision(selected,sources),overlapLegacyRules(selected),overlapLegacySources(sources));
        if(REVISION_V29.equals(outer))return graphRevision(collectionPriorRevision(selected,sources),collectionLegacyRules(selected),sources);
        if(REVISION_V28.equals(outer))return graphRevision(pricingPriorRevision(selected,sources),pricingLegacyRules(selected),pricingLegacySources(selected,sources));
        if(REVISION_V27.equals(outer))return graphRevision(reachabilityPriorRevision(selected,sources),reachabilityLegacyRules(selected),reachabilityLegacySources(selected,sources));
        if(REVISION_V26.equals(outer))return graphRevision(sameasPriorRevision(selected,sources),sameasLegacyRules(selected),sameasLegacySources(selected,sources));
        if(REVISION_V25.equals(outer))return graphRevision(freshnessPriorRevision(selected,sources),freshnessLegacyRules(selected),freshnessLegacySources(selected,sources));
        if(REVISION_V24.equals(outer))return graphRevision(lastmodPriorRevision(selected,sources),lastmodLegacyRules(selected),lastmodLegacySources(selected,sources));
        if(REVISION_V23.equals(outer))return graphRevision(journeyPriorRevision(selected,sources),journeyLegacyRules(selected),journeyLegacySources(sources));
        if(REVISION_V22.equals(outer))return graphRevision(manifestPriorRevision(selected,sources),manifestLegacyRules(selected),manifestLegacySources(sources));
        if(REVISION_V21.equals(outer))return graphRevision(videoPriorRevision(selected,sources),videoLegacyRules(selected),videoLegacySources(sources));
        if(REVISION_V20.equals(outer))return graphRevision(passagesPriorRevision(selected,sources),passagesLegacyRules(selected),passagesLegacySources(sources));
        if(REVISION_V19.equals(outer))return graphRevision(readinessPriorRevision(selected,sources),readinessLegacyRules(selected),readinessLegacySources(sources));
        if(REVISION_V18.equals(outer))return graphRevision(trafficPriorRevision(selected,sources),trafficLegacyRules(selected),trafficLegacySources(sources));
        if(REVISION_V17.equals(outer))return graphRevision(harPriorRevision(selected,sources),harLegacyRules(selected),harLegacySources(sources));
        if(REVISION_V16.equals(outer))return graphRevision(deliveryPriorRevision(selected,sources),deliveryLegacyRules(selected),deliveryLegacySources(sources));
        if(serpRevision(outer))return graphRevision(serpPriorRevision(outer,selected,sources),serpLegacyRules(outer,selected),serpLegacySources(sources));
        if(REVISION_V13.equals(outer))return graphRevision(canonryPriorRevision(selected,sources),canonryLegacyRules(selected),sources);
        if(browserRevision(outer))return graphRevision(browserLegacyRevision(outer,selected,sources),browserLegacyRules(outer,selected),v11LegacySources(sources));
        if(REVISION_V10.equals(outer))return graphRevision(v10LegacyRevision(selected,sources),v10LegacyRules(selected),sources);
        if(REVISION_V9.equals(outer))return graphRevision(v9LegacyRevision(selected,sources),v9LegacyRules(selected),v9LegacySources(sources));
        if(REVISION_V8.equals(outer)){
            String prior=v8LegacyRevision(selected,sources);
            return REVISION_V7.equals(prior)?v7LegacyRevision(v8LegacyRules(selected),v8LegacySources(sources)):prior;
        }
        return REVISION_V7.equals(outer)?v7LegacyRevision(selected,sources):outer;
    }

    static List<String> v10LegacyRules(List<String> selected){return selected.stream().filter(x->!ElmoLeaderStoredEvaluator.RULE.equals(x)).toList();}
    static String v10LegacyRevision(List<String> selected,List<SourceSnapshot> sources){
        var old=v10LegacyRules(selected);
        if(old.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE))return REVISION_V9;
        if(sources.stream().anyMatch(x->Ga4AiReferralStoredEvaluator.SOURCE.equals(x.source())))throw invalid();
        if(old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains))return REVISION_V8;
        if(sources.stream().anyMatch(x->LighthouseStoredEvaluator.SOURCE.equals(x.source())))throw invalid();
        if(old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains))return REVISION_V7;
        if(sources.stream().anyMatch(x->GscJointStoredEvaluator.SOURCE.equals(x.source())))throw invalid();
        return old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains)?REVISION_V6:effectiveLegacyRevision(old,sources);
    }
    static boolean v10SelectionsAllowed(List<String> chosen,List<SourceSelection> selections){
        if(!chosen.contains(ElmoLeaderStoredEvaluator.RULE)||selections.isEmpty()||selections.size()>12||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!LEGACY_SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size())return false;
        var old=v10LegacyRules(chosen);
        if(old.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE))return v9SelectionsAllowed(old,selections);
        var names=selections.stream().map(SourceSelection::source).collect(java.util.stream.Collectors.toCollection(HashSet::new));
        if(names.contains(Ga4AiReferralStoredEvaluator.SOURCE))return false;
        boolean v8=old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains);
        if(!v8&&names.contains(LighthouseStoredEvaluator.SOURCE)||v8&&names.size()>11)return false;
        if(v8){old=v8LegacyRules(old);names.remove(LighthouseStoredEvaluator.SOURCE);}
        boolean v7=old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains);
        if(!v7&&names.contains(GscJointStoredEvaluator.SOURCE)||v7&&names.size()>10)return false;
        if(v7){old=old.stream().filter(x->!GscJointStoredEvaluator.SUPPORTED.contains(x)).toList();names.remove(GscJointStoredEvaluator.SOURCE);}
        boolean v6=old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains);
        boolean v5=names.contains(GRAPH_SOURCE)||old.stream().anyMatch(CanonryGraphEvaluator.SUPPORTED::contains);
        int cap=v6||v5?9:old.stream().anyMatch(NEW_RULES::contains)||names.stream().anyMatch(NEW_SOURCES::contains)?8:names.contains("GSC_PAGE_CSV")?5:4;
        return names.size()<=cap;
    }
    static Set<String> v10PlanSupported(List<String> selected,List<SourceSnapshot> sources){
        if(!v10SelectionsAllowed(selected,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var out=new HashSet<>(planSupported(v10LegacyRevision(selected,sources),v10LegacyRules(selected),sources));out.add(ElmoLeaderStoredEvaluator.RULE);return Set.copyOf(out);
    }
    static boolean ga4Revision(String revision,List<String> rules,List<SourceSnapshot> sources){
        if(REVISION_V41.equals(revision))return n08LegacyRules(rules).isEmpty()?false:ga4Revision(n08PriorRevision(rules,sources),n08LegacyRules(rules),n08LegacySources(rules,sources));
        if(REVISION_V40.equals(revision))return n12LegacyRules(rules).isEmpty()?false:ga4Revision(n12PriorRevision(rules,sources),n12LegacyRules(rules),n12LegacySources(rules,sources));
        if(REVISION_V39.equals(revision))return httpComparisonLegacyRules(rules).isEmpty()?false:ga4Revision(httpComparisonPriorRevision(rules,sources),httpComparisonLegacyRules(rules),httpComparisonLegacySources(rules,sources));
        if(REVISION_V38.equals(revision))return n09LegacyRules(rules).isEmpty()?false:ga4Revision(n09PriorRevision(rules,sources),n09LegacyRules(rules),n09LegacySources(rules,sources));
        if(REVISION_V37.equals(revision))return lighthouseReportLegacyRules(rules).isEmpty()?false:ga4Revision(lighthouseReportPriorRevision(rules,sources),lighthouseReportLegacyRules(rules),lighthouseReportLegacySources(rules,sources));
        if(REVISION_V36.equals(revision))return crawlLegacyRules(rules).isEmpty()?false:ga4Revision(crawlPriorRevision(rules,sources),crawlLegacyRules(rules),crawlLegacySources(rules,sources));
        if(REVISION_V35.equals(revision))return f09LegacyRules(rules).isEmpty()?false:ga4Revision(f09PriorRevision(rules,sources),f09LegacyRules(rules),f09LegacySources(rules,sources));
        if(REVISION_V34.equals(revision))return aiPageLegacyRules(rules).isEmpty()?false:ga4Revision(aiPagePriorRevision(rules,sources),aiPageLegacyRules(rules),aiPageLegacySources(rules,sources));
        if(REVISION_V33.equals(revision))return featureLegacyRules(rules).isEmpty()?false:ga4Revision(featurePriorRevision(rules,sources),featureLegacyRules(rules),featureLegacySources(rules,sources));
        if(REVISION_V32.equals(revision))return rankLegacyRules(rules).isEmpty()?false:ga4Revision(rankPriorRevision(rules,sources),rankLegacyRules(rules),rankLegacySources(rules,sources));
        if(REVISION_V31.equals(revision))return hostLegacyRules(rules).isEmpty()?false:ga4Revision(hostPriorRevision(rules,sources),hostLegacyRules(rules),hostLegacySources(rules,sources));
        if(REVISION_V30.equals(revision))return ga4Revision(overlapPriorRevision(rules,sources),overlapLegacyRules(rules),overlapLegacySources(sources));
        if(REVISION_V29.equals(revision))return ga4Revision(collectionPriorRevision(rules,sources),collectionLegacyRules(rules),sources);
        if(REVISION_V28.equals(revision))return ga4Revision(pricingPriorRevision(rules,sources),pricingLegacyRules(rules),pricingLegacySources(rules,sources));
        if(REVISION_V27.equals(revision))return ga4Revision(reachabilityPriorRevision(rules,sources),reachabilityLegacyRules(rules),reachabilityLegacySources(rules,sources));
        if(REVISION_V26.equals(revision))return ga4Revision(sameasPriorRevision(rules,sources),sameasLegacyRules(rules),sameasLegacySources(rules,sources));
        if(REVISION_V25.equals(revision))return ga4Revision(freshnessPriorRevision(rules,sources),freshnessLegacyRules(rules),freshnessLegacySources(rules,sources));
        if(REVISION_V24.equals(revision))return ga4Revision(lastmodPriorRevision(rules,sources),lastmodLegacyRules(rules),lastmodLegacySources(rules,sources));
        if(REVISION_V23.equals(revision))return ga4Revision(journeyPriorRevision(rules,sources),journeyLegacyRules(rules),journeyLegacySources(sources));
        if(REVISION_V22.equals(revision))return ga4Revision(manifestPriorRevision(rules,sources),manifestLegacyRules(rules),manifestLegacySources(sources));
        if(REVISION_V21.equals(revision))return ga4Revision(videoPriorRevision(rules,sources),videoLegacyRules(rules),videoLegacySources(sources));
        if(REVISION_V20.equals(revision))return ga4Revision(passagesPriorRevision(rules,sources),passagesLegacyRules(rules),passagesLegacySources(sources));
        if(REVISION_V19.equals(revision))return ga4Revision(readinessPriorRevision(rules,sources),readinessLegacyRules(rules),readinessLegacySources(sources));
        if(REVISION_V18.equals(revision))return ga4Revision(trafficPriorRevision(rules,sources),trafficLegacyRules(rules),trafficLegacySources(sources));
        if(REVISION_V17.equals(revision))return ga4Revision(harPriorRevision(rules,sources),harLegacyRules(rules),harLegacySources(sources));
        if(REVISION_V16.equals(revision))return ga4Revision(deliveryPriorRevision(rules,sources),deliveryLegacyRules(rules),deliveryLegacySources(sources));
        if(serpRevision(revision))return ga4Revision(serpPriorRevision(revision,rules,sources),serpLegacyRules(revision,rules),serpLegacySources(sources));
        if(REVISION_V13.equals(revision))return ga4Revision(canonryPriorRevision(rules,sources),canonryLegacyRules(rules),sources);
        if(browserRevision(revision))return ga4Revision(browserLegacyRevision(revision,rules,sources),browserLegacyRules(revision,rules),v11LegacySources(sources));
        return REVISION_V9.equals(revision)||REVISION_V10.equals(revision)&&REVISION_V9.equals(v10LegacyRevision(rules,sources));
    }
    /** Browser-family eligibility is frozen by recorded revision, never inferred from historical rule IDs. */
    static boolean browserRevision(String revision){return REVISION_V11.equals(revision)||REVISION_V12.equals(revision);}
    static String currentBrowserRevision(List<String> rules){
        if(rules!=null&&rules.contains("M-23"))return REVISION_V12;
        return rules!=null&&rules.stream().anyMatch(x->x!=null&&BrowserComparisonStoredEvaluator.SUPPORTED.contains(x))?REVISION_V11:null;
    }
    static Set<String> browserFamily(String revision){
        if(REVISION_V11.equals(revision))return BrowserComparisonStoredEvaluator.SUPPORTED;
        if(REVISION_V12.equals(revision))return BrowserComparisonStoredEvaluator.SUPPORTED_V12;
        return Set.of();
    }
    static boolean browserRule(String revision,String ruleId){return browserFamily(revision).contains(ruleId);}
    private static boolean browserActivation(String revision,List<String> selected){
        return selected!=null&&(REVISION_V12.equals(revision)?selected.contains("M-23"):REVISION_V11.equals(revision)&&selected.stream().anyMatch(BrowserComparisonStoredEvaluator.SUPPORTED::contains));
    }
    static List<String> browserLegacyRules(String revision,List<String> selected){return selected.stream().filter(x->!browserRule(revision,x)).toList();}
    static List<String> v11LegacyRules(List<String> selected){return browserLegacyRules(REVISION_V11,selected);}
    static List<SourceSnapshot> v11LegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!BrowserComparisonStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String v11LegacyRevision(List<String> selected,List<SourceSnapshot> sources){return browserLegacyRevision(REVISION_V11,selected,sources);}
    static String browserLegacyRevision(String revision,List<String> selected,List<SourceSnapshot> sources){
        var old=browserLegacyRules(revision,selected);var legacy=v11LegacySources(sources);
        if(old.contains(ElmoLeaderStoredEvaluator.RULE))return REVISION_V10;
        if(old.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE))return REVISION_V9;
        if(legacy.stream().anyMatch(x->Ga4AiReferralStoredEvaluator.SOURCE.equals(x.source())))throw invalid();
        if(old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains))return REVISION_V8;
        if(legacy.stream().anyMatch(x->LighthouseStoredEvaluator.SOURCE.equals(x.source())))throw invalid();
        if(old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains))return REVISION_V7;
        if(legacy.stream().anyMatch(x->GscJointStoredEvaluator.SOURCE.equals(x.source())))throw invalid();
        return old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains)?REVISION_V6:effectiveLegacyRevision(old,legacy);
    }
    static boolean elmoLeaderRevision(String revision,List<String> rules,List<SourceSnapshot> sources){
        if(REVISION_V41.equals(revision))return n08LegacyRules(rules).isEmpty()?false:elmoLeaderRevision(n08PriorRevision(rules,sources),n08LegacyRules(rules),n08LegacySources(rules,sources));
        if(REVISION_V40.equals(revision))return n12LegacyRules(rules).isEmpty()?false:elmoLeaderRevision(n12PriorRevision(rules,sources),n12LegacyRules(rules),n12LegacySources(rules,sources));
        if(REVISION_V39.equals(revision))return httpComparisonLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(httpComparisonPriorRevision(rules,sources),httpComparisonLegacyRules(rules),httpComparisonLegacySources(rules,sources));
        if(REVISION_V38.equals(revision))return n09LegacyRules(rules).isEmpty()?false:elmoLeaderRevision(n09PriorRevision(rules,sources),n09LegacyRules(rules),n09LegacySources(rules,sources));
        if(REVISION_V37.equals(revision))return lighthouseReportLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(lighthouseReportPriorRevision(rules,sources),lighthouseReportLegacyRules(rules),lighthouseReportLegacySources(rules,sources));
        if(REVISION_V36.equals(revision))return crawlLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(crawlPriorRevision(rules,sources),crawlLegacyRules(rules),crawlLegacySources(rules,sources));
        if(REVISION_V35.equals(revision))return f09LegacyRules(rules).isEmpty()?false:elmoLeaderRevision(f09PriorRevision(rules,sources),f09LegacyRules(rules),f09LegacySources(rules,sources));
        if(REVISION_V34.equals(revision))return aiPageLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(aiPagePriorRevision(rules,sources),aiPageLegacyRules(rules),aiPageLegacySources(rules,sources));
        if(REVISION_V33.equals(revision))return featureLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(featurePriorRevision(rules,sources),featureLegacyRules(rules),featureLegacySources(rules,sources));
        if(REVISION_V32.equals(revision))return rankLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(rankPriorRevision(rules,sources),rankLegacyRules(rules),rankLegacySources(rules,sources));
        if(REVISION_V31.equals(revision))return hostLegacyRules(rules).isEmpty()?false:elmoLeaderRevision(hostPriorRevision(rules,sources),hostLegacyRules(rules),hostLegacySources(rules,sources));
        if(REVISION_V30.equals(revision))return elmoLeaderRevision(overlapPriorRevision(rules,sources),overlapLegacyRules(rules),overlapLegacySources(sources));
        if(REVISION_V29.equals(revision))return elmoLeaderRevision(collectionPriorRevision(rules,sources),collectionLegacyRules(rules),sources);
        if(REVISION_V28.equals(revision))return elmoLeaderRevision(pricingPriorRevision(rules,sources),pricingLegacyRules(rules),pricingLegacySources(rules,sources));
        if(REVISION_V27.equals(revision))return elmoLeaderRevision(reachabilityPriorRevision(rules,sources),reachabilityLegacyRules(rules),reachabilityLegacySources(rules,sources));
        if(REVISION_V26.equals(revision))return elmoLeaderRevision(sameasPriorRevision(rules,sources),sameasLegacyRules(rules),sameasLegacySources(rules,sources));
        if(REVISION_V25.equals(revision))return elmoLeaderRevision(freshnessPriorRevision(rules,sources),freshnessLegacyRules(rules),freshnessLegacySources(rules,sources));
        if(REVISION_V24.equals(revision))return elmoLeaderRevision(lastmodPriorRevision(rules,sources),lastmodLegacyRules(rules),lastmodLegacySources(rules,sources));
        if(REVISION_V23.equals(revision))return elmoLeaderRevision(journeyPriorRevision(rules,sources),journeyLegacyRules(rules),journeyLegacySources(sources));
        if(REVISION_V22.equals(revision))return elmoLeaderRevision(manifestPriorRevision(rules,sources),manifestLegacyRules(rules),manifestLegacySources(sources));
        if(REVISION_V21.equals(revision))return elmoLeaderRevision(videoPriorRevision(rules,sources),videoLegacyRules(rules),videoLegacySources(sources));
        if(REVISION_V20.equals(revision))return elmoLeaderRevision(passagesPriorRevision(rules,sources),passagesLegacyRules(rules),passagesLegacySources(sources));
        if(REVISION_V19.equals(revision))return elmoLeaderRevision(readinessPriorRevision(rules,sources),readinessLegacyRules(rules),readinessLegacySources(sources));
        if(REVISION_V18.equals(revision))return elmoLeaderRevision(trafficPriorRevision(rules,sources),trafficLegacyRules(rules),trafficLegacySources(sources));
        if(REVISION_V17.equals(revision))return elmoLeaderRevision(harPriorRevision(rules,sources),harLegacyRules(rules),harLegacySources(sources));
        if(REVISION_V16.equals(revision))return elmoLeaderRevision(deliveryPriorRevision(rules,sources),deliveryLegacyRules(rules),deliveryLegacySources(sources));
        if(serpRevision(revision))return elmoLeaderRevision(serpPriorRevision(revision,rules,sources),serpLegacyRules(revision,rules),serpLegacySources(sources));
        if(REVISION_V13.equals(revision))return elmoLeaderRevision(canonryPriorRevision(rules,sources),canonryLegacyRules(rules),sources);
        return REVISION_V10.equals(revision)||browserRevision(revision)&&REVISION_V10.equals(browserLegacyRevision(revision,rules,sources));
    }
    static boolean v11SelectionsAllowed(List<String> chosen,List<SourceSelection> selections){return browserSelectionsAllowed(REVISION_V11,chosen,selections);}
    static boolean browserSelectionsAllowed(String revision,List<String> chosen,List<SourceSelection> selections){
        if(!browserActivation(revision,chosen)||selections==null||selections.isEmpty()||selections.size()>13||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V17.contains(x.source())||HarImageResponseStoredEvaluator.SOURCE.equals(x.source())||SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())||LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=browserLegacyRules(revision,chosen);
        var legacy=selections.stream().filter(x->!BrowserComparisonStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(!old.isEmpty()&&legacy.isEmpty())return false;
        if(legacy.isEmpty())return true;
        return legacySelectionsAllowed(old,legacy);
    }
    private static boolean legacySelectionsAllowed(List<String> old,List<SourceSelection> legacy){
        if(legacy.isEmpty())return false;
        if(legacy.stream().anyMatch(x->BrowserComparisonStoredEvaluator.SOURCE.equals(x.source())||LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source())||HarImageResponseStoredEvaluator.SOURCE.equals(x.source())||CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(old.contains(ElmoLeaderStoredEvaluator.RULE))return v10SelectionsAllowed(old,legacy);
        if(old.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE))return v9SelectionsAllowed(old,legacy);
        var names=legacy.stream().map(SourceSelection::source).collect(java.util.stream.Collectors.toCollection(HashSet::new));
        if(names.contains(Ga4AiReferralStoredEvaluator.SOURCE))return false;
        boolean v8=old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains);
        if(!v8&&names.contains(LighthouseStoredEvaluator.SOURCE)||v8&&names.size()>11)return false;
        if(v8){old=v8LegacyRules(old);names.remove(LighthouseStoredEvaluator.SOURCE);}
        boolean v7=old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains);
        if(!v7&&names.contains(GscJointStoredEvaluator.SOURCE)||v7&&names.size()>10)return false;
        if(v7){old=old.stream().filter(x->!GscJointStoredEvaluator.SUPPORTED.contains(x)).toList();names.remove(GscJointStoredEvaluator.SOURCE);}
        boolean v6=old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains);
        boolean v5=names.contains(GRAPH_SOURCE)||old.stream().anyMatch(CanonryGraphEvaluator.SUPPORTED::contains);
        int cap=v6||v5?9:old.stream().anyMatch(NEW_RULES::contains)||names.stream().anyMatch(NEW_SOURCES::contains)?8:names.contains("GSC_PAGE_CSV")?5:4;
        return names.size()<=cap;
    }
    static Set<String> v11PlanSupported(List<String> selected,List<SourceSnapshot> sources){return browserPlanSupported(REVISION_V11,selected,sources);}
    static Set<String> browserPlanSupported(String revision,List<String> selected,List<SourceSnapshot> sources){
        if(!browserSelectionsAllowed(revision,selected,sources.stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var old=browserLegacyRules(revision,selected);var legacy=v11LegacySources(sources);
        var admitted=new HashSet<String>(browserFamily(revision));
        if(!old.isEmpty())admitted.addAll(planSupported(browserLegacyRevision(revision,selected,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static int v11LegacyEvidenceLimit(Plan p){return ga4Revision(p.evaluatorRevision(),p.ruleIds(),p.sources())?3600:3500;}
    static Outcome browserOutcome(String rule,BrowserComparisonStoredEvaluator.Verified source){return browserOutcome(REVISION_V11,rule,source);}
    static Outcome browserOutcome(String revision,String rule,BrowserComparisonStoredEvaluator.Verified source){
        if(!browserRule(revision,rule))throw invalid();
        var outcome=REVISION_V12.equals(revision)?BrowserComparisonStoredEvaluator.evaluateV12(rule,source):BrowserComparisonStoredEvaluator.evaluate(rule,source);
        var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){
            if(source==null)throw invalid();
            refs.add(new EvidenceRef(BrowserComparisonStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));
        }
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),
            refs,outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,outcome);
    }
    private List<Outcome> evaluateBrowser(Plan plan,List<SourceData> receipts){
        String revision=plan.evaluatorRevision();
        if(plan.sources().size()!=receipts.size()||!browserSelectionsAllowed(revision,plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var old=browserLegacyRules(revision,plan.ruleIds());var legacy=v11LegacySources(plan.sources());String effective=browserLegacyRevision(revision,plan.ruleIds(),plan.sources());
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var seen=new HashSet<String>();var legacyData=new ArrayList<SourceData>();BrowserComparisonStoredEvaluator.Verified browser=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!seen.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(BrowserComparisonStoredEvaluator.SOURCE.equals(ss.source())){
                browser=d.browserComparison();
                if(browser==null||d.receipt()!=null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.workspaceId()==null||!browserComparisonSnapshot(browser.snapshot()).equals(ss))throw invalid();
                var ctx=browser.context();
                if(REVISION_V12.equals(revision))BrowserComparisonStoredReceiptDecoder.validateSnapshotV12(browser.snapshot());
                var expected=new BrowserComparisonStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOriginSha256());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.browserComparison()!=null||ss.browserComparison()!=null)throw invalid();
                legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!old.isEmpty()||!legacyData.isEmpty()){
            var admitted=planSupported(effective,old,legacy);
            var prior=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
                effective,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
            evaluate(prior,List.copyOf(legacyData)).forEach(o->original.put(o.ruleId(),o));
        }
        var verified=browser;
        var out=plan.ruleIds().stream().map(id->browserRule(revision,id)?browserOutcome(revision,id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,out);
        return out;
    }
    static void validateV11Partition(Plan plan,List<Outcome> outcomes){
        if(REVISION_V41.equals(plan.evaluatorRevision())){validateN08Partition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedN08OrganicCandidatesStoredEvaluator.isKind(r.kind()))))throw invalid();
        if(REVISION_V40.equals(plan.evaluatorRevision())){validateN12Partition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedN12EncodedZeroPagePairStoredEvaluator.isKind(r.kind()))))throw invalid();
        if(REVISION_V39.equals(plan.evaluatorRevision())){validateHttpComparisonPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(r.source())||RetainedHarHttpComparisonStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V38.equals(plan.evaluatorRevision())){validateN09Partition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedPaaGscQuestionPairsStoredEvaluator.isKind(r.kind()))))throw invalid();
        if(REVISION_V37.equals(plan.evaluatorRevision())){validateLighthouseReportPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedLighthouseReportInventoryStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V36.equals(plan.evaluatorRevision())){validateCrawlPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedCrawlSeoCompletionStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V35.equals(plan.evaluatorRevision())){validateF09Partition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->RetainedF09PagePairStoredEvaluator.isKind(r.kind()))))throw invalid();
        if(REVISION_V34.equals(plan.evaluatorRevision())){validateAiPagePartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->GscAiPageStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V33.equals(plan.evaluatorRevision())){validateFeaturePartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->SerpFeatureBlockStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V32.equals(plan.evaluatorRevision())){validateRankPartition(plan,outcomes);return;}
        if(REVISION_V31.equals(plan.evaluatorRevision())){validateHostPartition(plan,outcomes);return;}
        if(REVISION_V30.equals(plan.evaluatorRevision())){validateOverlapPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.evidence().stream().anyMatch(r->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(r.source())||SerpCorpusOverlapStoredEvaluator.KIND.equals(r.kind())||SerpCorpusHostStoredEvaluator.KIND.equals(r.kind())||SerpCorpusMemberRanksStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V29.equals(plan.evaluatorRevision())){validateCollectionPartition(plan,outcomes);return;}
        if(REVISION_V28.equals(plan.evaluatorRevision())){validatePricingPartition(plan,outcomes);return;}
        if(REVISION_V27.equals(plan.evaluatorRevision())){validateReachabilityPartition(plan,outcomes);return;}
        if(REVISION_V26.equals(plan.evaluatorRevision())){validateSameasPartition(plan,outcomes);return;}
        if(REVISION_V25.equals(plan.evaluatorRevision())){validateFreshnessPartition(plan,outcomes);return;}
        if(REVISION_V24.equals(plan.evaluatorRevision())){validateLastmodPartition(plan,outcomes);return;}
        if(REVISION_V23.equals(plan.evaluatorRevision())){validateJourneyPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.canonryAgentJourneyOutcome()!=null||o.evidence().stream().anyMatch(r->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(r.source())||CanonryAgentJourneyStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V22.equals(plan.evaluatorRevision())){validateManifestPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V21.equals(plan.evaluatorRevision())){validateVideoPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.videoOutcome()!=null||o.evidence().stream().anyMatch(r->HarVideoResponseStoredEvaluator.SOURCE.equals(r.source())||HarVideoResponseStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V20.equals(plan.evaluatorRevision())){validatePassagesPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.passagesOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(r.source())||ElmoArticlePassagesStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V19.equals(plan.evaluatorRevision())){validateReadinessPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.readinessOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(r.source())||ElmoAgentReadinessStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V18.equals(plan.evaluatorRevision())){validateTrafficPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.trafficOutcome()!=null||o.evidence().stream().anyMatch(r->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(r.source())||CanonryTrafficEventsStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        if(REVISION_V17.equals(plan.evaluatorRevision())){validateHarPartition(plan,outcomes);return;}
        if(outcomes.stream().anyMatch(o->o.harOutcome()!=null||o.evidence().stream().anyMatch(r->HarImageResponseStoredEvaluator.SOURCE.equals(r.source())||HarImageResponseStoredEvaluator.KIND.equals(r.kind()))))throw invalid();
        var previous=new HashSet<EvidenceRef>();var browser=new HashSet<EvidenceRef>();var serp=new HashSet<EvidenceRef>();var delivery=new HashSet<EvidenceRef>();
        for(var o:outcomes){
            boolean isNew=browserRuleForPlan(plan.evaluatorRevision(),plan.ruleIds(),o.ruleId());
            boolean canonry=canonryRule(plan.evaluatorRevision(),o.ruleId());
            boolean isSerp=serpRule(plan.evaluatorRevision(),o.ruleId());
            boolean isDelivery=deliveryRule(plan.evaluatorRevision(),o.ruleId());
            if(isDelivery!=(o.deliveryOutcome()!=null)||isDelivery&&(o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                o.matchedEvidenceCount()>200||o.omittedEvidenceCount()>100||o.omittedEvidenceCount()<0||o.matchedEvidenceCount()!=o.evidence().size()+o.omittedEvidenceCount()))throw invalid();
            boolean position=serpPositionRule(plan.evaluatorRevision(),o.ruleId());
            if(position&&(o.serpOutcome()==null||!o.serpOutcome().groups().isEmpty()||o.matchedEvidenceCount()>100||o.omittedEvidenceCount()!=0))throw invalid();
            if(isSerp!=(o.serpOutcome()!=null)||isSerp&&(o.browserOutcome()!=null||o.canonryOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                o.matchedEvidenceCount()>50000||o.omittedEvidenceCount()>50000||o.omittedEvidenceCount()<0||o.matchedEvidenceCount()!=o.evidence().size()+o.omittedEvidenceCount()||o.serpOutcome().groups().size()>("N-44".equals(o.ruleId())?100:99)))throw invalid();
            if(canonry!=(o.canonryOutcome()!=null)||canonry&&o.browserOutcome()!=null)throw invalid();
            if(canonry){int maxGroups=switch(o.ruleId()){case "M-76"->9;case "F-12"->12;case "N-43"->3;default->throw invalid();};
                int maxRefs=switch(o.ruleId()){case "M-76"->12;case "F-12"->16;case "N-43"->4;default->throw invalid();};
                if(o.canonryOutcome().groups().size()>maxGroups||o.evidence().size()>maxRefs||o.matchedEvidenceCount()>maxRefs||o.omittedEvidenceCount()!=0)throw invalid();
            }
            if(isNew!=(o.browserOutcome()!=null)||o.evidence().size()>100||new HashSet<>(o.evidence()).size()!=o.evidence().size())throw invalid();
            if(isNew){boolean crossPage="M-23".equals(o.ruleId());
                if(crossPage&&(o.evidence().size()>50||o.matchedEvidenceCount()>50||o.omittedEvidenceCount()!=0||o.browserOutcome().groups().size()>49)||
                    o.browserOutcome().groups().stream().anyMatch(g->crossPage!=(g instanceof BrowserComparisonStoredEvaluator.CrossPageMainTextEqual)))throw invalid();
            }
            for(var ref:o.evidence()){
                boolean isBrowser=BrowserComparisonStoredEvaluator.SOURCE.equals(ref.source());
                boolean serpRef=SerpAdvancedStoredEvaluator.SOURCE.equals(ref.source());
                boolean deliveryRef=LighthouseDeliveryStoredEvaluator.SOURCE.equals(ref.source());
                if(deliveryRef!=isDelivery||deliveryRef!=LighthouseDeliveryStoredEvaluator.KIND.equals(ref.kind())||deliveryRef&&(ref.ordinal()==null||ref.ordinal()<1||ref.ordinal()>1000))throw invalid();
                if(serpRef!=isSerp||serpRef!=SerpAdvancedStoredEvaluator.KIND.equals(ref.kind())||serpRef&&(ref.ordinal()==null||ref.ordinal()<1||ref.ordinal()>50000))throw invalid();
                if(canonry&&(!"CANONRY".equals(ref.source())||!Set.of("ISSUE","PAGE").contains(ref.kind())||ref.ordinal()==null||ref.ordinal()<1))throw invalid();
                if(isBrowser!=isNew||isBrowser!=BrowserComparisonStoredEvaluator.KIND.equals(ref.kind()))throw invalid();
                (deliveryRef?delivery:serpRef?serp:isBrowser?browser:previous).add(ref);
            }
        }
        boolean selected=plan.sources().stream().anyMatch(s->BrowserComparisonStoredEvaluator.SOURCE.equals(s.source()));
        boolean serpent=plan.sources().stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source()));
        int serpCap=serpent?(((REVISION_V16.equals(plan.evaluatorRevision())||serpRevision(plan.evaluatorRevision()))&&currentSerpFamily(plan.ruleIds())?300:0)+((REVISION_V16.equals(plan.evaluatorRevision())||REVISION_V15.equals(plan.evaluatorRevision()))&&plan.ruleIds().contains("S-12")?100:0)):0;
        if(previous.size()>v11LegacyEvidenceLimit(plan)||browser.size()>(selected?200:0)||serp.size()>serpCap||delivery.size()>(REVISION_V16.equals(plan.evaluatorRevision())&&plan.sources().stream().anyMatch(x->LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source()))?100:0))throw invalid();
    }




    static boolean currentN08Family(List<String> r){return r!=null&&r.contains(RetainedN08OrganicCandidatesStoredEvaluator.RULE);}
    static List<String> n08LegacyRules(List<String> r){return r.stream().filter(x->!RetainedN08OrganicCandidatesStoredEvaluator.RULE.equals(x)).toList();}
    static boolean n08PriorSelectionsAllowed(List<String> r,List<SourceSelection> s){
        return !currentN08Family(r)&&n12Shape(r,s)&&(currentN12Family(r)?n12SelectionsAllowed(r,s):n12PriorSelectionsAllowed(r,s));
    }
    static List<SourceSelection> n08ResidualSelections(List<String> r,List<SourceSelection> s){
        if(!currentN08Family(r)||!n12Shape(r,s))return null;
        var old=n08LegacyRules(r);
        if(old.isEmpty())return s.size()==1&&RetainedN08OrganicCandidatesStoredEvaluator.SOURCE.equals(s.getFirst().source())?List.of():null;
        if(n08PriorSelectionsAllowed(old,s))return List.copyOf(s);
        var noF=s.stream().filter(x->!RetainedN08OrganicCandidatesStoredEvaluator.SOURCE.equals(x.source())).toList();
        return noF.size()!=s.size()&&n08PriorSelectionsAllowed(old,noF)?List.copyOf(noF):null;
    }
    static boolean n08SelectionsAllowed(List<String> r,List<SourceSelection> s){return n08ResidualSelections(r,s)!=null;}
    static List<SourceSnapshot> n08LegacySources(List<String> r,List<SourceSnapshot> s){
        var t=n08ResidualSelections(r,s.stream().map(x->new SourceSelection(x.source(),x.importId())).toList());if(t==null)throw invalid();
        return s.stream().filter(x->t.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String n08OldRevision(List<String> r,List<SourceSnapshot> s){return r.isEmpty()?REVISION:currentN12Family(r)?REVISION_V40:n12OldRevision(r,s);}
    static String n08PriorRevision(List<String> r,List<SourceSnapshot> s){return n08OldRevision(n08LegacyRules(r),n08LegacySources(r,s));}
    static Set<String> n08PlanSupported(List<String> r,List<SourceSnapshot> s){
        var old=n08LegacyRules(r);var prior=n08LegacySources(r,s);var a=new HashSet<String>(Set.of(RetainedN08OrganicCandidatesStoredEvaluator.RULE));
        if(!old.isEmpty())a.addAll(planSupported(n08OldRevision(old,prior),old,prior));return Set.copyOf(a);
    }
    static Plan n08PriorView(Plan p){
        if(!REVISION_V41.equals(p.evaluatorRevision()))return p;
        var old=n08LegacyRules(p.ruleIds());var prior=n08LegacySources(p.ruleIds(),p.sources());var revision=n08OldRevision(old,prior);
        var a=old.isEmpty()?Set.<String>of():planSupported(revision,old,prior);
        return new Plan(p.planId(),p.projectId(),p.configVersionId(),p.catalogVersionId(),p.planHash(),p.createdAt(),p.expiresAt(),old,prior,p.maxAgeDays(),p.importantUrlSha256(),old.stream().filter(a::contains).toList(),old.stream().filter(x->!a.contains(x)).toList(),revision,p.graphPolicies(),p.witnessPolicies(),p.jointPolicies(),p.elmoLeaderPolicy(),p.n09Policy());
    }
    private List<Outcome> evaluateN08(Plan p,List<SourceData> receipts){
        var prior=n08PriorView(p);if(p.sources().size()!=receipts.size()||!currentN08Family(p.ruleIds())||
            !currentN09Family(prior.ruleIds())&&p.n09Policy()!=null)throw invalid();
        if(prior.ruleIds().isEmpty()&&(!p.graphPolicies().isEmpty()||!p.witnessPolicies().isEmpty()||p.jointPolicies()!=null||p.elmoLeaderPolicy()!=null))throw invalid();
        var seen=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData serp=null;UUID ws=null;
        for(var d:receipts){var x=d.source();if(!p.sources().contains(x)||!seen.add(x.source())||!p.configVersionId().equals(x.configVersionId())||d.workspaceId()==null)throw invalid();
            if(ws==null)ws=d.workspaceId();else if(!ws.equals(d.workspaceId()))throw invalid();
            if(RetainedN08OrganicCandidatesStoredEvaluator.SOURCE.equals(x.source()))serp=d;
            if(prior.sources().contains(x))oldData.add(d);else if(!RetainedN08OrganicCandidatesStoredEvaluator.SOURCE.equals(x.source()))throw invalid();}
        var retained=RetainedN08OrganicCandidatesStoredEvaluator.outcome(p,serp);
        var original=new HashMap<String,Outcome>();if(!prior.ruleIds().isEmpty())evaluate(prior,List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var result=p.ruleIds().stream().map(id->RetainedN08OrganicCandidatesStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateN08Partition(p,result);return result;
    }
    private static void validateN08Partition(Plan p,List<Outcome> outcomes){
        if(!outcomes.stream().map(Outcome::ruleId).toList().equals(p.ruleIds()))throw invalid();
        var f=p.sources().stream().filter(x->RetainedN08OrganicCandidatesStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var prior=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes)if(RetainedN08OrganicCandidatesStoredEvaluator.RULE.equals(o.ruleId())){
            if(seen)throw invalid();RetainedN08OrganicCandidatesStoredEvaluator.validateResult(p,o,f);seen=true;
        }else{if(o.evidence().stream().anyMatch(r->RetainedN08OrganicCandidatesStoredEvaluator.isKind(r.kind())))throw invalid();prior.add(o);}
        if(!seen||outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>(prior.isEmpty()?0:5645)+(f!=null?6:0))throw invalid();
        if(!prior.isEmpty())validateV11Partition(n08PriorView(p),List.copyOf(prior));
    }
    static boolean currentN12Family(List<String> r){return r!=null&&r.contains(RetainedN12EncodedZeroPagePairStoredEvaluator.RULE);}
    static List<String> n12LegacyRules(List<String> r){return r.stream().filter(x->!RetainedN12EncodedZeroPagePairStoredEvaluator.RULE.equals(x)).toList();}
    private static boolean n12Shape(List<String> r,List<SourceSelection> s){
        if(r==null||r.isEmpty()||r.size()>184||r.stream().anyMatch(x->x==null||!x.matches("[A-Za-z0-9_-]{1,64}"))||new HashSet<>(r).size()!=r.size()||
            s==null||s.isEmpty()||s.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V39.contains(x.source()))||
            s.stream().map(SourceSelection::source).distinct().count()!=s.size()||s.stream().map(SourceSelection::importId).distinct().count()!=s.size())return false;
        boolean corpus=currentRanksFamily(r)||currentHostFamily(r)||currentOverlapFamily(r);
        boolean h=s.stream().anyMatch(x->RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source()));
        return s.size()<=(corpus?23:22)+(h?1:0)&&(!h||currentHttpComparisonFamily(r))&&(corpus||s.stream().noneMatch(x->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())));
    }
    static boolean n12PriorSelectionsAllowed(List<String> r,List<SourceSelection> s){
        if(currentN12Family(r)||!n12Shape(r,s))return false;
        if(currentHttpComparisonFamily(r))return httpComparisonSelectionsAllowed(r,s);
        return f09SelectionShape(r,s)&&(currentN09Family(r)?n09SelectionsAllowed(r,s):currentLighthouseReportFamily(r)?lighthouseReportSelectionsAllowed(r,s):lighthouseReportPriorSelectionsAllowed(r,s));
    }
    /** One deterministic source-only retain-first projection, before any metadata/policy/proof. */
    static List<SourceSelection> n12ResidualSelections(List<String> r,List<SourceSelection> s){
        if(!currentN12Family(r)||!n12Shape(r,s))return null;
        var old=n12LegacyRules(r);
        if(old.isEmpty())return s.size()==2&&s.stream().allMatch(x->RetainedN12EncodedZeroPagePairStoredEvaluator.isSource(x.source()))?List.of():null;
        var noO=s.stream().filter(x->!RetainedN12EncodedZeroPagePairStoredEvaluator.OPEN_SOURCE.equals(x.source())).toList();
        var noP=s.stream().filter(x->!RetainedN12EncodedZeroPagePairStoredEvaluator.PAGE_SOURCE.equals(x.source())).toList();
        var neither=s.stream().filter(x->!RetainedN12EncodedZeroPagePairStoredEvaluator.isSource(x.source())).toList();
        for(var t:List.of(s,noO,noP,neither).stream().distinct().toList())if(n12PriorSelectionsAllowed(old,t))return List.copyOf(t);
        return null;
    }
    static boolean n12SelectionsAllowed(List<String> r,List<SourceSelection> s){return n12ResidualSelections(r,s)!=null;}
    static List<SourceSnapshot> n12LegacySources(List<String> r,List<SourceSnapshot> s){
        var t=n12ResidualSelections(r,s.stream().map(x->new SourceSelection(x.source(),x.importId())).toList());if(t==null)throw invalid();
        return s.stream().filter(x->t.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String n12OldRevision(List<String> r,List<SourceSnapshot> s){return currentHttpComparisonFamily(r)?REVISION_V39:httpComparisonOldRevision(r,s);}
    static String n12PriorRevision(List<String> r,List<SourceSnapshot> s){return n12OldRevision(n12LegacyRules(r),n12LegacySources(r,s));}
    static Set<String> n12PlanSupported(List<String> r,List<SourceSnapshot> s){
        var old=n12LegacyRules(r);var prior=n12LegacySources(r,s);var a=new HashSet<String>(Set.of(RetainedN12EncodedZeroPagePairStoredEvaluator.RULE));
        if(!old.isEmpty())a.addAll(planSupported(n12OldRevision(old,prior),old,prior));return Set.copyOf(a);
    }
    static Plan n12PriorView(Plan p){
        if(!REVISION_V40.equals(p.evaluatorRevision()))return p;
        var old=n12LegacyRules(p.ruleIds());var prior=n12LegacySources(p.ruleIds(),p.sources());var revision=n12OldRevision(old,prior);
        var a=old.isEmpty()?Set.<String>of():planSupported(revision,old,prior);
        return new Plan(p.planId(),p.projectId(),p.configVersionId(),p.catalogVersionId(),p.planHash(),p.createdAt(),p.expiresAt(),old,prior,p.maxAgeDays(),p.importantUrlSha256(),old.stream().filter(a::contains).toList(),old.stream().filter(x->!a.contains(x)).toList(),revision,p.graphPolicies(),p.witnessPolicies(),p.jointPolicies(),p.elmoLeaderPolicy(),p.n09Policy());
    }
    private List<Outcome> evaluateN12(Plan p,List<SourceData> receipts){
        var prior=n12PriorView(p);if(p.sources().size()!=receipts.size()||!currentN12Family(p.ruleIds())||
            !currentN09Family(prior.ruleIds())&&p.n09Policy()!=null)throw invalid();
        if(prior.ruleIds().isEmpty()&&(!p.graphPolicies().isEmpty()||!p.witnessPolicies().isEmpty()||p.jointPolicies()!=null||p.elmoLeaderPolicy()!=null))throw invalid();
        var seen=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData page=null,open=null;UUID ws=null;
        for(var d:receipts){var x=d.source();if(!p.sources().contains(x)||!seen.add(x.source())||!p.configVersionId().equals(x.configVersionId())||d.workspaceId()==null)throw invalid();
            if(ws==null)ws=d.workspaceId();else if(!ws.equals(d.workspaceId()))throw invalid();
            if(RetainedN12EncodedZeroPagePairStoredEvaluator.PAGE_SOURCE.equals(x.source()))page=d;
            if(RetainedN12EncodedZeroPagePairStoredEvaluator.OPEN_SOURCE.equals(x.source()))open=d;
            if(prior.sources().contains(x))oldData.add(d);else if(!RetainedN12EncodedZeroPagePairStoredEvaluator.isSource(x.source()))throw invalid();}
        var retained=RetainedN12EncodedZeroPagePairStoredEvaluator.outcome(p,page,open);
        var original=new HashMap<String,Outcome>();if(!prior.ruleIds().isEmpty())evaluate(prior,List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var result=p.ruleIds().stream().map(id->RetainedN12EncodedZeroPagePairStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateN12Partition(p,result);return result;
    }
    private static void validateN12Partition(Plan p,List<Outcome> outcomes){
        if(!outcomes.stream().map(Outcome::ruleId).toList().equals(p.ruleIds()))throw invalid();
        var page=p.sources().stream().filter(x->RetainedN12EncodedZeroPagePairStoredEvaluator.PAGE_SOURCE.equals(x.source())).findFirst().orElse(null);
        var open=p.sources().stream().filter(x->RetainedN12EncodedZeroPagePairStoredEvaluator.OPEN_SOURCE.equals(x.source())).findFirst().orElse(null);
        var prior=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes)if(RetainedN12EncodedZeroPagePairStoredEvaluator.RULE.equals(o.ruleId())){
            if(seen)throw invalid();RetainedN12EncodedZeroPagePairStoredEvaluator.validateResult(p,o,page,open);seen=true;
        }else{if(o.evidence().stream().anyMatch(r->RetainedN12EncodedZeroPagePairStoredEvaluator.isKind(r.kind())))throw invalid();prior.add(o);}
        if(!seen||outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>5545+(page!=null&&open!=null?100:0))throw invalid();
        if(!prior.isEmpty())validateV11Partition(n12PriorView(p),List.copyOf(prior));
    }
    static boolean currentHttpComparisonFamily(List<String> r){return r!=null&&r.stream().anyMatch(x->x!=null&&RetainedHarHttpComparisonStoredEvaluator.RULES.contains(x));}
    static List<String> httpComparisonLegacyRules(List<String> r){return r.stream().filter(x->!RetainedHarHttpComparisonStoredEvaluator.RULES.contains(x)).toList();}
    static List<SourceSelection> httpComparisonResidualSelections(List<String> rules,List<SourceSelection> selected){
        if(!currentHttpComparisonFamily(rules)||rules.size()>184||rules.stream().anyMatch(x->x==null||!x.matches("[A-Za-z0-9_-]{1,64}"))||new HashSet<>(rules).size()!=rules.size()||
            selected==null||selected.isEmpty()||selected.size()>24||selected.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V39.contains(x.source()))||
            selected.stream().map(SourceSelection::source).distinct().count()!=selected.size()||selected.stream().map(SourceSelection::importId).distinct().count()!=selected.size())return null;
        var old=httpComparisonLegacyRules(rules);
        var prior=selected.stream().filter(x->!RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selected.size()==1&&prior.isEmpty()?List.of():null;
        if(!f09SelectionShape(old,prior))return null;
        boolean allowed=currentN09Family(old)?n09SelectionsAllowed(old,prior):currentLighthouseReportFamily(old)?lighthouseReportSelectionsAllowed(old,prior):lighthouseReportPriorSelectionsAllowed(old,prior);
        return allowed?prior:null;
    }
    static boolean httpComparisonSelectionsAllowed(List<String> rules,List<SourceSelection> selected){return httpComparisonResidualSelections(rules,selected)!=null;}
    static List<SourceSnapshot> httpComparisonLegacySources(List<String> r,List<SourceSnapshot> s){
        var res=httpComparisonResidualSelections(r,s.stream().map(x->new SourceSelection(x.source(),x.importId())).toList());if(res==null)throw invalid();
        return s.stream().filter(x->res.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String httpComparisonPriorRevision(List<String> r,List<SourceSnapshot> s){return httpComparisonOldRevision(httpComparisonLegacyRules(r),httpComparisonLegacySources(r,s));}
    static String httpComparisonOldRevision(List<String> old,List<SourceSnapshot> prior){
        if(old.isEmpty())return REVISION;
        return currentN09Family(old)?REVISION_V38:currentLighthouseReportFamily(old)?REVISION_V37:currentCrawlFamily(old)?REVISION_V36:currentF09Family(old)?REVISION_V35:currentAiPageFamily(old)?REVISION_V34:currentFeatureFamily(old)?REVISION_V33:
            currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,prior);
    }
    static Set<String> httpComparisonPlanSupported(List<String> r,List<SourceSnapshot> s){
        var old=httpComparisonLegacyRules(r);var prior=httpComparisonLegacySources(r,s);var a=new HashSet<String>(RetainedHarHttpComparisonStoredEvaluator.RULES);
        if(!old.isEmpty())a.addAll(planSupported(httpComparisonOldRevision(old,prior),old,prior));return Set.copyOf(a);
    }
    static Plan httpComparisonPriorView(Plan p){
        if(!REVISION_V39.equals(p.evaluatorRevision()))return p;
        var old=httpComparisonLegacyRules(p.ruleIds());var prior=httpComparisonLegacySources(p.ruleIds(),p.sources());var revision=httpComparisonOldRevision(old,prior);
        var a=old.isEmpty()?Set.<String>of():planSupported(revision,old,prior);
        return new Plan(p.planId(),p.projectId(),p.configVersionId(),p.catalogVersionId(),p.planHash(),p.createdAt(),p.expiresAt(),old,prior,p.maxAgeDays(),p.importantUrlSha256(),old.stream().filter(a::contains).toList(),old.stream().filter(x->!a.contains(x)).toList(),revision,p.graphPolicies(),p.witnessPolicies(),p.jointPolicies(),p.elmoLeaderPolicy(),p.n09Policy());
    }
    private List<Outcome> evaluateHttpComparison(Plan p,List<SourceData> receipts){
        var prior=httpComparisonPriorView(p);if(p.sources().size()!=receipts.size()||!currentHttpComparisonFamily(p.ruleIds())||
            !currentN09Family(prior.ruleIds())&&p.n09Policy()!=null)throw invalid();
        if(prior.ruleIds().isEmpty()&&(!p.graphPolicies().isEmpty()||!p.witnessPolicies().isEmpty()||p.jointPolicies()!=null||p.elmoLeaderPolicy()!=null))throw invalid();
        var seen=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData h=null;UUID ws=null;
        for(var d:receipts){var x=d.source();if(!p.sources().contains(x)||!seen.add(x.source())||!p.configVersionId().equals(x.configVersionId())||d.workspaceId()==null)throw invalid();
            if(ws==null)ws=d.workspaceId();else if(!ws.equals(d.workspaceId()))throw invalid();
            if(RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source()))h=d;else{if(d.httpComparison()!=null||!prior.sources().contains(x))throw invalid();oldData.add(d);}}
        var original=new HashMap<String,Outcome>();if(!prior.ruleIds().isEmpty())evaluate(prior,List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var result=new ArrayList<Outcome>();for(String id:p.ruleIds())result.add(RetainedHarHttpComparisonStoredEvaluator.RULES.contains(id)?RetainedHarHttpComparisonStoredEvaluator.outcome(p,id,h):Objects.requireNonNull(original.get(id)));
        validateHttpComparisonPartition(p,result);return List.copyOf(result);
    }
    private static void validateHttpComparisonPartition(Plan p,List<Outcome> outcomes){
        if(!outcomes.stream().map(Outcome::ruleId).toList().equals(p.ruleIds()))throw invalid();
        var others=new ArrayList<Outcome>();
        var seen=new HashSet<EvidenceRef>();
        for(var o:outcomes)if(RetainedHarHttpComparisonStoredEvaluator.RULES.contains(o.ruleId())){
            if(!"COMPLETED".equals(o.status())||o.complete()||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||o.omittedEvidenceCount()!=0||o.matchedEvidenceCount()!=o.evidence().size()||o.evidence().size()>25||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.manifestOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||("PARTIAL".equals(o.verdict())!=!o.evidence().isEmpty())||o.evidence().stream().anyMatch(x->!RetainedHarHttpComparisonStoredEvaluator.validRef(x)||!seen.add(x)))throw invalid();
        }else{if(o.evidence().stream().anyMatch(x->RetainedHarHttpComparisonStoredEvaluator.SOURCE.equals(x.source())||RetainedHarHttpComparisonStoredEvaluator.KIND.equals(x.kind())))throw invalid();others.add(o);}
        if(!others.isEmpty())validateV11Partition(httpComparisonPriorView(p),List.copyOf(others));
    }
    static boolean currentN09Family(List<String> r){return r!=null&&r.contains(RetainedPaaGscQuestionPairsStoredEvaluator.RULE);}
    static List<String> n09LegacyRules(List<String> r){return r.stream().filter(x->!RetainedPaaGscQuestionPairsStoredEvaluator.RULE.equals(x)).toList();}
    static boolean n09Source(String s){return RetainedPaaGscQuestionPairsStoredEvaluator.JOINT_SOURCE.equals(s)||RetainedPaaGscQuestionPairsStoredEvaluator.SERP_SOURCE.equals(s);}
    static List<SourceSelection> n09ResidualSelections(List<String> rules,List<SourceSelection> selected){
        if(!currentN09Family(rules)||!f09SelectionShape(rules,selected))return null;
        var old=n09LegacyRules(rules);
        if(old.isEmpty())return selected.size()==2&&selected.stream().allMatch(x->n09Source(x.source()))?List.of():null;
        for(var candidate:List.of(selected,selected.stream().filter(x->!RetainedPaaGscQuestionPairsStoredEvaluator.SERP_SOURCE.equals(x.source())).toList(),selected.stream().filter(x->!RetainedPaaGscQuestionPairsStoredEvaluator.JOINT_SOURCE.equals(x.source())).toList(),selected.stream().filter(x->!n09Source(x.source())).toList()).stream().distinct().toList()){
            if(currentLighthouseReportFamily(old)?lighthouseReportSelectionsAllowed(old,candidate):lighthouseReportPriorSelectionsAllowed(old,candidate))return candidate;
        }
        return null;
    }
    static boolean n09SelectionsAllowed(List<String> r,List<SourceSelection> s){return n09ResidualSelections(r,s)!=null;}
    static List<SourceSnapshot> n09LegacySources(List<String> r,List<SourceSnapshot> s){
        var res=n09ResidualSelections(r,s.stream().map(x->new SourceSelection(x.source(),x.importId())).toList());if(res==null)throw invalid();
        return s.stream().filter(x->res.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String n09PriorRevision(List<String> r,List<SourceSnapshot> s){
        var old=n09LegacyRules(r);var legacy=n09LegacySources(r,s);
        if(old.isEmpty())return REVISION;
        return currentLighthouseReportFamily(old)?REVISION_V37:currentCrawlFamily(old)?REVISION_V36:currentF09Family(old)?REVISION_V35:currentAiPageFamily(old)?REVISION_V34:currentFeatureFamily(old)?REVISION_V33:
            currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static Set<String> n09PlanSupported(List<String> r,List<SourceSnapshot> s){
        var old=n09LegacyRules(r);var legacy=n09LegacySources(r,s);var a=new HashSet<String>(Set.of(RetainedPaaGscQuestionPairsStoredEvaluator.RULE));
        if(!old.isEmpty())a.addAll(planSupported(n09PriorRevision(r,s),old,legacy));return Set.copyOf(a);
    }
    static Plan n09PriorView(Plan p){
        if(!REVISION_V38.equals(p.evaluatorRevision()))return p;
        var old=n09LegacyRules(p.ruleIds());var legacy=n09LegacySources(p.ruleIds(),p.sources());var prior=n09PriorRevision(p.ruleIds(),p.sources());
        var a=old.isEmpty()?Set.<String>of():planSupported(prior,old,legacy);
        return new Plan(p.planId(),p.projectId(),p.configVersionId(),p.catalogVersionId(),p.planHash(),p.createdAt(),p.expiresAt(),old,legacy,p.maxAgeDays(),p.importantUrlSha256(),old.stream().filter(a::contains).toList(),old.stream().filter(x->!a.contains(x)).toList(),prior,p.graphPolicies(),p.witnessPolicies(),p.jointPolicies(),p.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateN09(Plan p,List<SourceData> receipts){
        var legacy=n09PriorView(p);if(p.sources().size()!=receipts.size())throw invalid();
        String graph=graphRevision(p.evaluatorRevision(),p.ruleIds(),p.sources());
        if(elmoLeaderRevision(p.evaluatorRevision(),p.ruleIds(),p.sources())!=(p.elmoLeaderPolicy()!=null)||jointRevision(p.evaluatorRevision(),p.ruleIds(),p.sources())!=(p.jointPolicies()!=null)||!REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!p.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!p.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData j=null,s=null;UUID ws=null;
        for(var d:receipts){var x=d.source();if(!p.sources().contains(x)||!names.add(x.source())||!p.configVersionId().equals(x.configVersionId())||d.workspaceId()==null)throw invalid();
            if(ws==null)ws=d.workspaceId();else if(!ws.equals(d.workspaceId()))throw invalid();
            if(RetainedPaaGscQuestionPairsStoredEvaluator.JOINT_SOURCE.equals(x.source()))j=d;
            if(RetainedPaaGscQuestionPairsStoredEvaluator.SERP_SOURCE.equals(x.source()))s=d;
            if(legacy.sources().contains(x))oldData.add(d);else if(!n09Source(x.source()))throw invalid();}
        var original=new HashMap<String,Outcome>();if(!legacy.ruleIds().isEmpty())evaluate(legacy,List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var retained=RetainedPaaGscQuestionPairsStoredEvaluator.derive(p,j,s).outcome();
        var result=p.ruleIds().stream().map(id->RetainedPaaGscQuestionPairsStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();validateN09Partition(p,result);return result;
    }
    private static void validateN09Partition(Plan p,List<Outcome> outcomes){
        if(!outcomes.stream().map(Outcome::ruleId).toList().equals(p.ruleIds()))throw invalid();
        var others=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){if(RetainedPaaGscQuestionPairsStoredEvaluator.RULE.equals(o.ruleId())){if(seen)throw invalid();RetainedPaaGscQuestionPairsStoredEvaluator.validateResultShape(p,o);seen=true;}else{if(o.evidence().stream().anyMatch(x->RetainedPaaGscQuestionPairsStoredEvaluator.isKind(x.kind())))throw invalid();others.add(o);}}
        if(!seen)throw invalid();if(!others.isEmpty())validateV11Partition(n09PriorView(p),List.copyOf(others));
    }

    /** V37 admits the entire original list, trying the exact old source-only shape first.
     * Only the selected Lighthouse source may be removed from the computed legacy view. */
    static boolean currentLighthouseReportFamily(List<String> rules){return rules!=null&&rules.contains(RetainedLighthouseReportInventoryStoredEvaluator.RULE);}
    static List<String> lighthouseReportLegacyRules(List<String> rules){return rules.stream().filter(x->!RetainedLighthouseReportInventoryStoredEvaluator.RULE.equals(x)).toList();}
    static boolean lighthouseReportRule(String revision,String rule){return REVISION_V37.equals(revision)&&RetainedLighthouseReportInventoryStoredEvaluator.RULE.equals(rule);}
    static boolean lighthouseReportPriorSelectionsAllowed(List<String> rules,List<SourceSelection> selected){
        if(!f09SelectionShape(rules,selected)||currentLighthouseReportFamily(rules))return false;
        return currentCrawlFamily(rules)?crawlSelectionsAllowed(rules,selected):crawlPriorSelectionsAllowed(rules,selected);
    }
    static List<SourceSelection> lighthouseReportResidualSelections(List<String> rules,List<SourceSelection> selected){
        if(!currentLighthouseReportFamily(rules)||!f09SelectionShape(rules,selected))return null;
        var old=lighthouseReportLegacyRules(rules);
        if(old.isEmpty())return selected.size()==1&&RetainedLighthouseReportInventoryStoredEvaluator.SOURCE.equals(selected.getFirst().source())?List.of():null;
        if(lighthouseReportPriorSelectionsAllowed(old,selected))return selected;
        var without=selected.stream().filter(x->!RetainedLighthouseReportInventoryStoredEvaluator.SOURCE.equals(x.source())).toList();
        return without.size()!=selected.size()&&lighthouseReportPriorSelectionsAllowed(old,without)?without:null;
    }
    static boolean lighthouseReportSelectionsAllowed(List<String> rules,List<SourceSelection> selected){return lighthouseReportResidualSelections(rules,selected)!=null;}
    static List<SourceSnapshot> lighthouseReportLegacySources(List<String> rules,List<SourceSnapshot> sources){
        var residual=lighthouseReportResidualSelections(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList());
        if(residual==null)throw invalid();
        return sources.stream().filter(x->residual.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String lighthouseReportPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=lighthouseReportLegacyRules(rules);var legacy=lighthouseReportLegacySources(rules,sources);
        if(old.isEmpty())return REVISION;
        return currentCrawlFamily(old)?REVISION_V36:currentF09Family(old)?REVISION_V35:currentAiPageFamily(old)?REVISION_V34:currentFeatureFamily(old)?REVISION_V33:
            currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:
            currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static Set<String> lighthouseReportPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        var old=lighthouseReportLegacyRules(rules);var legacy=lighthouseReportLegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(RetainedLighthouseReportInventoryStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(lighthouseReportPriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    // This is a Java evaluator view only, never persisted or passed as an SQL plan row.
    static Plan lighthouseReportPriorPlan(Plan plan){
        var old=lighthouseReportLegacyRules(plan.ruleIds());var legacy=lighthouseReportLegacySources(plan.ruleIds(),plan.sources());
        var prior=lighthouseReportPriorRevision(plan.ruleIds(),plan.sources());var admitted=old.isEmpty()?Set.<String>of():planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    static Plan lighthouseReportPriorView(Plan plan){return REVISION_V37.equals(plan.evaluatorRevision())?lighthouseReportPriorPlan(plan):plan;}
    private List<Outcome> evaluateLighthouseReport(Plan plan,List<SourceData> receipts){
        var legacy=lighthouseReportPriorPlan(plan);if(plan.sources().size()!=receipts.size())throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData lighthouse=null;UUID workspace=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId())||d.workspaceId()==null)throw invalid();
            if(workspace==null)workspace=d.workspaceId();else if(!workspace.equals(d.workspaceId()))throw invalid();
            if(RetainedLighthouseReportInventoryStoredEvaluator.SOURCE.equals(ss.source()))lighthouse=d;
            if(legacy.sources().contains(ss))oldData.add(d);
            else if(!RetainedLighthouseReportInventoryStoredEvaluator.SOURCE.equals(ss.source()))throw invalid();
        }
        var original=new HashMap<String,Outcome>();
        if(!legacy.ruleIds().isEmpty())evaluate(legacy,List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var retained=RetainedLighthouseReportInventoryStoredEvaluator.outcome(plan,lighthouse);
        var result=plan.ruleIds().stream().map(id->RetainedLighthouseReportInventoryStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateLighthouseReportPartition(plan,result);return result;
    }
    private static void validateLighthouseReportPartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!outcomes.stream().map(Outcome::ruleId).toList().equals(plan.ruleIds()))throw invalid();
        var selected=plan.sources().stream().filter(x->RetainedLighthouseReportInventoryStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var other=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(RetainedLighthouseReportInventoryStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();RetainedLighthouseReportInventoryStoredEvaluator.validateResult(plan,o,selected);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->RetainedLighthouseReportInventoryStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                other.add(o);
            }
        }
        if(!seen||other.size()!=lighthouseReportLegacyRules(plan.ruleIds()).size()||outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>5395+(selected!=null?1:0))throw invalid();
        if(!other.isEmpty())validateV11Partition(lighthouseReportPriorPlan(plan),List.copyOf(other));
    }

    /** V36 admits the entire original list, trying the exact old source-only shape first.
     * Only the selected CrawlSEO source may be removed from the computed legacy view. */
    static boolean currentCrawlFamily(List<String> rules){return rules!=null&&rules.contains(RetainedCrawlSeoCompletionStoredEvaluator.RULE);}
    static List<String> crawlLegacyRules(List<String> rules){return rules.stream().filter(x->!RetainedCrawlSeoCompletionStoredEvaluator.RULE.equals(x)).toList();}
    static boolean crawlRule(String revision,String rule){return REVISION_V36.equals(revision)&&RetainedCrawlSeoCompletionStoredEvaluator.RULE.equals(rule);}
    static boolean crawlPriorSelectionsAllowed(List<String> rules,List<SourceSelection> selected){
        if(!f09SelectionShape(rules,selected)||currentCrawlFamily(rules))return false;
        return currentF09Family(rules)?f09SelectionsAllowed(rules,selected):f09PriorSelectionsAllowed(rules,selected);
    }
    static List<SourceSelection> crawlResidualSelections(List<String> rules,List<SourceSelection> selected){
        if(!currentCrawlFamily(rules)||!f09SelectionShape(rules,selected))return null;
        var old=crawlLegacyRules(rules);
        if(old.isEmpty())return selected.size()==1&&RetainedCrawlSeoCompletionStoredEvaluator.SOURCE.equals(selected.getFirst().source())?List.of():null;
        if(crawlPriorSelectionsAllowed(old,selected))return selected;
        var without=selected.stream().filter(x->!RetainedCrawlSeoCompletionStoredEvaluator.SOURCE.equals(x.source())).toList();
        return without.size()!=selected.size()&&crawlPriorSelectionsAllowed(old,without)?without:null;
    }
    static boolean crawlSelectionsAllowed(List<String> rules,List<SourceSelection> selected){return crawlResidualSelections(rules,selected)!=null;}
    static List<SourceSnapshot> crawlLegacySources(List<String> rules,List<SourceSnapshot> sources){
        var residual=crawlResidualSelections(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList());
        if(residual==null)throw invalid();
        return sources.stream().filter(x->residual.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String crawlPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=crawlLegacyRules(rules);var legacy=crawlLegacySources(rules,sources);
        if(old.isEmpty())return REVISION;
        return currentF09Family(old)?REVISION_V35:currentAiPageFamily(old)?REVISION_V34:currentFeatureFamily(old)?REVISION_V33:
            currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:
            currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static Set<String> crawlPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        var old=crawlLegacyRules(rules);var legacy=crawlLegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(RetainedCrawlSeoCompletionStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(crawlPriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    // This is a Java evaluator view only, never persisted or passed as an SQL plan row.
    static Plan crawlPriorPlan(Plan plan){
        var old=crawlLegacyRules(plan.ruleIds());var legacy=crawlLegacySources(plan.ruleIds(),plan.sources());
        var prior=crawlPriorRevision(plan.ruleIds(),plan.sources());var admitted=old.isEmpty()?Set.<String>of():planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    static Plan crawlPriorView(Plan plan){return REVISION_V36.equals(plan.evaluatorRevision())?crawlPriorPlan(plan):plan;}
    private List<Outcome> evaluateCrawl(Plan plan,List<SourceData> receipts){
        var legacy=crawlPriorPlan(plan);if(plan.sources().size()!=receipts.size())throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData crawl=null;UUID workspace=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId())||d.workspaceId()==null)throw invalid();
            if(workspace==null)workspace=d.workspaceId();else if(!workspace.equals(d.workspaceId()))throw invalid();
            if(RetainedCrawlSeoCompletionStoredEvaluator.SOURCE.equals(ss.source()))crawl=d;
            if(legacy.sources().contains(ss))oldData.add(d);
            else if(!RetainedCrawlSeoCompletionStoredEvaluator.SOURCE.equals(ss.source()))throw invalid();
        }
        var original=new HashMap<String,Outcome>();
        if(!legacy.ruleIds().isEmpty())evaluate(legacy,List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var retained=RetainedCrawlSeoCompletionStoredEvaluator.outcome(plan,crawl);
        var result=plan.ruleIds().stream().map(id->RetainedCrawlSeoCompletionStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateCrawlPartition(plan,result);return result;
    }
    private static void validateCrawlPartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!outcomes.stream().map(Outcome::ruleId).toList().equals(plan.ruleIds()))throw invalid();
        var selected=plan.sources().stream().filter(x->RetainedCrawlSeoCompletionStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var other=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(RetainedCrawlSeoCompletionStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();RetainedCrawlSeoCompletionStoredEvaluator.validateResult(plan,o,selected);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->RetainedCrawlSeoCompletionStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                other.add(o);
            }
        }
        if(!seen||other.size()!=crawlLegacyRules(plan.ruleIds()).size()||outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>5394+(selected!=null?1:0))throw invalid();
        if(!other.isEmpty())validateV11Partition(crawlPriorPlan(plan),List.copyOf(other));
    }

    /** V35 projects only selection shape, never retries a failed proof or changes the actual originals. */
    static boolean currentF09Family(List<String> rules){return rules!=null&&rules.contains(RetainedF09PagePairStoredEvaluator.RULE);}
    static boolean f09Rule(String revision,String rule){return REVISION_V35.equals(revision)&&RetainedF09PagePairStoredEvaluator.RULE.equals(rule);}
    static List<String> f09LegacyRules(List<String> rules){return rules.stream().filter(x->!RetainedF09PagePairStoredEvaluator.RULE.equals(x)).toList();}
    private static boolean f09SelectionShape(List<String> rules,List<SourceSelection> selected){
        return rules!=null&&!rules.isEmpty()&&rules.size()<=184&&rules.stream().noneMatch(x->x==null||!x.matches("[A-Za-z0-9_-]{1,64}"))&&new HashSet<>(rules).size()==rules.size()&&
            selected!=null&&!selected.isEmpty()&&selected.size()<=(currentRanksFamily(rules)||currentHostFamily(rules)||currentOverlapFamily(rules)?23:22)&&
            selected.stream().noneMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V30.contains(x.source()))&&
            selected.stream().map(SourceSelection::source).distinct().count()==selected.size()&&selected.stream().map(SourceSelection::importId).distinct().count()==selected.size();
    }
    static boolean f09PriorSelectionsAllowed(List<String> rules,List<SourceSelection> selected){
        if(!f09SelectionShape(rules,selected)||currentF09Family(rules))return false;
        return currentAiPageFamily(rules)?aiPageSelectionsAllowed(rules,selected):aiPagePriorSelectionsAllowed(rules,selected);
    }
    static List<SourceSelection> f09ResidualSelections(List<String> rules,List<SourceSelection> selected){
        if(!currentF09Family(rules)||!f09SelectionShape(rules,selected))return null;
        var old=f09LegacyRules(rules);
        if(old.isEmpty())return selected.size()==2&&selected.stream().anyMatch(x->RetainedF09PagePairStoredEvaluator.PAGE_SOURCE.equals(x.source()))&&selected.stream().anyMatch(x->RetainedF09PagePairStoredEvaluator.OPEN_SOURCE.equals(x.source()))?List.of():null;
        if(f09PriorSelectionsAllowed(old,selected))return selected;
        var noOpen=selected.stream().filter(x->!RetainedF09PagePairStoredEvaluator.OPEN_SOURCE.equals(x.source())).toList();
        if(noOpen.size()!=selected.size()&&f09PriorSelectionsAllowed(old,noOpen))return noOpen;
        var noPage=selected.stream().filter(x->!RetainedF09PagePairStoredEvaluator.PAGE_SOURCE.equals(x.source())).toList();
        if(noPage.size()!=selected.size()&&f09PriorSelectionsAllowed(old,noPage))return noPage;
        if(noOpen.size()==selected.size()||noPage.size()==selected.size())return null;
        var neither=noOpen.stream().filter(x->!RetainedF09PagePairStoredEvaluator.PAGE_SOURCE.equals(x.source())).toList();
        return f09PriorSelectionsAllowed(old,neither)?neither:null;
    }
    static boolean f09SelectionsAllowed(List<String> rules,List<SourceSelection> selected){
        return f09ResidualSelections(rules,selected)!=null;
    }
    static List<SourceSnapshot> f09LegacySources(List<String> rules,List<SourceSnapshot> sources){
        var selected=sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList();
        if(!f09SelectionsAllowed(rules,selected))throw invalid();
        var residual=f09ResidualSelections(rules,selected);
        return sources.stream().filter(x->residual.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String f09PriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=f09LegacyRules(rules);var legacy=f09LegacySources(rules,sources);
        if(old.isEmpty())throw invalid();
        return currentAiPageFamily(old)?REVISION_V34:currentFeatureFamily(old)?REVISION_V33:currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:
            currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static Set<String> f09PlanSupported(List<String> rules,List<SourceSnapshot> sources){
        var old=f09LegacyRules(rules);var legacy=f09LegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(RetainedF09PagePairStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(f09PriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static Plan f09PriorPlan(Plan plan){
        var old=f09LegacyRules(plan.ruleIds());var legacy=f09LegacySources(plan.ruleIds(),plan.sources());
        var prior=f09PriorRevision(plan.ruleIds(),plan.sources());var admitted=planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateF09(Plan plan,List<SourceData> receipts){
        var legacy=f09LegacySources(plan.ruleIds(),plan.sources());
        if(plan.sources().size()!=receipts.size())throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData page=null,open=null;UUID workspace=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId())||d.workspaceId()==null)throw invalid();
            if(workspace==null)workspace=d.workspaceId();else if(!workspace.equals(d.workspaceId()))throw invalid();
            if(RetainedF09PagePairStoredEvaluator.PAGE_SOURCE.equals(ss.source()))page=d;
            if(RetainedF09PagePairStoredEvaluator.OPEN_SOURCE.equals(ss.source()))open=d;
            if(legacy.contains(ss))oldData.add(d);
            else if(!RetainedF09PagePairStoredEvaluator.PAGE_SOURCE.equals(ss.source())&&!RetainedF09PagePairStoredEvaluator.OPEN_SOURCE.equals(ss.source()))throw invalid();
        }
        var original=new HashMap<String,Outcome>();
        if(!f09LegacyRules(plan.ruleIds()).isEmpty())evaluate(f09PriorPlan(plan),List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var retained=RetainedF09PagePairStoredEvaluator.outcome(plan,page,open);
        var result=plan.ruleIds().stream().map(id->RetainedF09PagePairStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateF09Partition(plan,result);return result;
    }
    private static void validateF09Partition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!outcomes.stream().map(Outcome::ruleId).toList().equals(plan.ruleIds()))throw invalid();
        var page=plan.sources().stream().filter(x->RetainedF09PagePairStoredEvaluator.PAGE_SOURCE.equals(x.source())).findFirst().orElse(null);
        var open=plan.sources().stream().filter(x->RetainedF09PagePairStoredEvaluator.OPEN_SOURCE.equals(x.source())).findFirst().orElse(null);
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(RetainedF09PagePairStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();RetainedF09PagePairStoredEvaluator.validateResult(plan,o,page,open);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->RetainedF09PagePairStoredEvaluator.isKind(r.kind())))throw invalid();legacy.add(o);
            }
        }
        if(!seen||legacy.size()!=f09LegacyRules(plan.ruleIds()).size()||outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>5294+(page!=null&&open!=null?100:0))throw invalid();
        if(!legacy.isEmpty())validateV11Partition(f09PriorPlan(plan),List.copyOf(legacy));
    }

    /** V34 has one broad legacy source: selection-only retention wins whenever the actual old
     * request is admissible. Never retry after fetching an unavailable or corrupt source. */
    static boolean currentAiPageFamily(List<String> rules){return rules!=null&&rules.contains(GscAiPageStoredEvaluator.RULE);}
    static boolean aiPageRule(String revision,String rule){return (REVISION_V34.equals(revision)||REVISION_V35.equals(revision))&&GscAiPageStoredEvaluator.RULE.equals(rule);}
    static List<String> aiPageLegacyRules(List<String> rules){return rules.stream().filter(x->!GscAiPageStoredEvaluator.RULE.equals(x)).toList();}
    static boolean aiPagePriorSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(rules==null||rules.isEmpty()||currentAiPageFamily(rules)||selections==null||selections.isEmpty())return false;
        boolean corpus=currentRanksFamily(rules)||currentHostFamily(rules)||currentOverlapFamily(rules);
        if(selections.size()>(corpus?23:22)||!corpus&&selections.stream().anyMatch(x->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentFeatureFamily(rules))return featureSelectionsAllowed(rules,selections);
        if(currentRanksFamily(rules))return rankSelectionsAllowed(rules,selections);
        if(currentHostFamily(rules))return hostSelectionsAllowed(rules,selections);
        if(currentOverlapFamily(rules))return overlapSelectionsAllowed(rules,selections);
        return currentCollectionFamily(rules)?collectionSelectionsAllowed(rules,selections):collectionPriorSelectionsAllowed(rules,selections);
    }
    static List<SourceSelection> aiPageResidualSelections(List<String> rules,List<SourceSelection> selections){
        var old=aiPageLegacyRules(rules);
        if(old.isEmpty())return selections.size()==1&&GscAiPageStoredEvaluator.SOURCE.equals(selections.getFirst().source())?List.of():null;
        if(aiPagePriorSelectionsAllowed(old,selections))return selections;
        var reduced=selections.stream().filter(x->!GscAiPageStoredEvaluator.SOURCE.equals(x.source())).toList();
        return reduced.size()!=selections.size()&&aiPagePriorSelectionsAllowed(old,reduced)?reduced:null;
    }
    static boolean aiPageSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentAiPageFamily(rules)||rules.size()>184||rules.stream().anyMatch(x->x==null||!x.matches("[A-Za-z0-9_-]{1,64}"))||new HashSet<>(rules).size()!=rules.size()||
            selections==null||selections.isEmpty()||selections.size()>(currentRanksFamily(rules)||currentHostFamily(rules)||currentOverlapFamily(rules)?23:22)||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V30.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        return aiPageResidualSelections(rules,selections)!=null;
    }
    static List<SourceSnapshot> aiPageLegacySources(List<String> rules,List<SourceSnapshot> sources){
        var selected=sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList();
        if(!aiPageSelectionsAllowed(rules,selected))throw invalid();
        var residual=aiPageResidualSelections(rules,selected);
        return sources.stream().filter(x->residual.contains(new SourceSelection(x.source(),x.importId()))).toList();
    }
    static String aiPagePriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=aiPageLegacyRules(rules);var legacy=aiPageLegacySources(rules,sources);
        if(old.isEmpty())throw invalid();
        return currentFeatureFamily(old)?REVISION_V33:currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:
            currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static Set<String> aiPagePlanSupported(List<String> rules,List<SourceSnapshot> sources){
        var old=aiPageLegacyRules(rules);var legacy=aiPageLegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(GscAiPageStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(aiPagePriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static Plan aiPagePriorPlan(Plan plan){
        var old=aiPageLegacyRules(plan.ruleIds());var legacy=aiPageLegacySources(plan.ruleIds(),plan.sources());
        var prior=aiPagePriorRevision(plan.ruleIds(),plan.sources());var admitted=planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateAiPage(Plan plan,List<SourceData> receipts){
        var legacy=aiPageLegacySources(plan.ruleIds(),plan.sources());
        if(plan.sources().size()!=receipts.size())throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var oldData=new ArrayList<SourceData>();SourceData page=null;UUID workspace=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId())||d.workspaceId()==null)throw invalid();
            if(workspace==null)workspace=d.workspaceId();else if(!workspace.equals(d.workspaceId()))throw invalid();
            if(GscAiPageStoredEvaluator.SOURCE.equals(ss.source()))page=d;
            if(legacy.contains(ss))oldData.add(d);
            else if(!GscAiPageStoredEvaluator.SOURCE.equals(ss.source()))throw invalid();
        }
        var original=new HashMap<String,Outcome>();
        if(!aiPageLegacyRules(plan.ruleIds()).isEmpty())evaluate(aiPagePriorPlan(plan),List.copyOf(oldData)).forEach(o->original.put(o.ruleId(),o));
        var retained=GscAiPageStoredEvaluator.outcome(plan,page);
        var result=plan.ruleIds().stream().map(id->GscAiPageStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateAiPagePartition(plan,result);return result;
    }
    private static void validateAiPagePartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!outcomes.stream().map(Outcome::ruleId).toList().equals(plan.ruleIds()))throw invalid();
        var source=plan.sources().stream().filter(x->GscAiPageStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(GscAiPageStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();GscAiPageStoredEvaluator.validateResult(plan,o,source);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->GscAiPageStoredEvaluator.KIND.equals(r.kind())))throw invalid();legacy.add(o);
            }
        }
        boolean corpus=plan.sources().stream().anyMatch(x->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source()));
        int corpusCap=!corpus?0:(plan.ruleIds().contains(SerpCorpusOverlapStoredEvaluator.RULE)?45:0)+(plan.ruleIds().contains(SerpCorpusHostStoredEvaluator.RULE)?100:0)+(plan.ruleIds().contains(SerpCorpusMemberRanksStoredEvaluator.RULE)?10:0);
        int featureCap=plan.ruleIds().contains(SerpFeatureBlockStoredEvaluator.RULE)&&plan.sources().stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source()))?100:0;
        if(!seen||legacy.size()!=aiPageLegacyRules(plan.ruleIds()).size()||outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>4939+corpusCap+featureCap+(source==null?0:100))throw invalid();
        if(!legacy.isEmpty())validateV11Partition(aiPagePriorPlan(plan),List.copyOf(legacy));
    }

    /** V33 retains the explicit V045 source only for old F family rules in the immediate residual. */
    static boolean currentFeatureFamily(List<String> rules){return rules!=null&&rules.contains(SerpFeatureBlockStoredEvaluator.RULE);}
    static boolean featureRule(String revision,String rule){return (REVISION_V33.equals(revision)||REVISION_V34.equals(revision)||REVISION_V35.equals(revision))&&SerpFeatureBlockStoredEvaluator.RULE.equals(rule);}
    static List<String> featureLegacyRules(List<String> rules){return rules.stream().filter(x->!SerpFeatureBlockStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> featureLegacySources(List<String> rules,List<SourceSnapshot> sources){
        return currentSerpRevision(featureLegacyRules(rules))!=null?sources:serpLegacySources(sources);
    }
    static String featurePriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=featureLegacyRules(rules);var legacy=featureLegacySources(rules,sources);
        if(old.isEmpty())throw invalid();
        return currentRanksFamily(old)?REVISION_V32:currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:
            currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static boolean featureSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentFeatureFamily(rules)||rules.stream().anyMatch(Objects::isNull)||new HashSet<>(rules).size()!=rules.size()||
            selections==null||selections.isEmpty()||selections.size()>23||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V30.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=featureLegacyRules(rules);
        if(old.stream().allMatch(SerpAdvancedStoredEvaluator.SUPPORTED_V15::contains)){
            if(selections.size()!=1||!SerpAdvancedStoredEvaluator.SOURCE.equals(selections.getFirst().source()))return false;
            if(old.isEmpty())return true;
        }
        var legacy=currentSerpRevision(old)!=null?selections:selections.stream().filter(x->!SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(legacy.isEmpty())return false;
        if(currentRanksFamily(old))return rankSelectionsAllowed(old,legacy);
        if(currentHostFamily(old))return hostSelectionsAllowed(old,legacy);
        if(currentOverlapFamily(old))return overlapSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source()))||legacy.size()>22)return false;
        return currentCollectionFamily(old)?collectionSelectionsAllowed(old,legacy):collectionPriorSelectionsAllowed(old,legacy);
    }
    static Set<String> featurePlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!featureSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=featureLegacyRules(rules);var legacy=featureLegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(SerpFeatureBlockStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(featurePriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static Plan featurePriorPlan(Plan plan){
        var old=featureLegacyRules(plan.ruleIds());var legacy=featureLegacySources(plan.ruleIds(),plan.sources());
        var prior=featurePriorRevision(plan.ruleIds(),plan.sources());var admitted=planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateFeatureBlocks(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!featureSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacy=new ArrayList<SourceData>();SourceData serp=null;
        var old=featureLegacyRules(plan.ruleIds());boolean shared=currentSerpRevision(old)!=null;
        UUID workspace=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId())||d.workspaceId()==null)throw invalid();
            if(workspace==null)workspace=d.workspaceId();else if(!workspace.equals(d.workspaceId()))throw invalid();
            if(SerpAdvancedStoredEvaluator.SOURCE.equals(ss.source())){
                if(d.serpAdvanced()==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||
                    d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||
                    d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||
                    d.elmoAuditManifest()!=null||d.canonryAgentJourney()!=null||d.serpCorpus()!=null||!serpAdvancedSnapshot(d.serpAdvanced().snapshot()).equals(ss))throw invalid();
                serp=d;if(shared)legacy.add(d);
            }else{
                if(d.serpAdvanced()!=null||ss.serpAdvanced()!=null)throw invalid();
                legacy.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!old.isEmpty())evaluate(featurePriorPlan(plan),List.copyOf(legacy)).forEach(o->original.put(o.ruleId(),o));
        var retained=SerpFeatureBlockStoredEvaluator.outcome(plan,serp);
        var result=plan.ruleIds().stream().map(id->SerpFeatureBlockStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateFeaturePartition(plan,result);return result;
    }
    private static void validateFeaturePartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!outcomes.stream().map(Outcome::ruleId).toList().equals(plan.ruleIds()))throw invalid();
        var source=plan.sources().stream().filter(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var corpus=plan.sources().stream().anyMatch(x->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source()));
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(SerpFeatureBlockStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();
                SerpFeatureBlockStoredEvaluator.validateResult(plan,o,source);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->SerpFeatureBlockStoredEvaluator.KIND.equals(r.kind())||
                    SerpAdvancedStoredEvaluator.SOURCE.equals(r.source())&&!serpRule(plan.evaluatorRevision(),o.ruleId())))throw invalid();
                legacy.add(o);
            }
        }
        int corpusCap=!corpus?0:(plan.ruleIds().contains(SerpCorpusOverlapStoredEvaluator.RULE)?45:0)+
            (plan.ruleIds().contains(SerpCorpusHostStoredEvaluator.RULE)?100:0)+(plan.ruleIds().contains(SerpCorpusMemberRanksStoredEvaluator.RULE)?10:0);
        if(!seen||legacy.size()!=featureLegacyRules(plan.ruleIds()).size()||
            outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>4939+corpusCap+(source==null?0:100))throw invalid();
        if(!legacy.isEmpty())validateV11Partition(featurePriorPlan(plan),List.copyOf(legacy));
    }

    /** V32 removes only N-15 at the immediate boundary; V31/V30 keep the one shared source. */
    static boolean currentRanksFamily(List<String> rules){return rules!=null&&rules.contains(SerpCorpusMemberRanksStoredEvaluator.RULE);}
    static boolean rankRule(String revision,String rule){return (REVISION_V32.equals(revision)||REVISION_V33.equals(revision)||REVISION_V34.equals(revision)||REVISION_V35.equals(revision))&&SerpCorpusMemberRanksStoredEvaluator.RULE.equals(rule);}
    static List<String> rankLegacyRules(List<String> rules){return rules.stream().filter(x->!SerpCorpusMemberRanksStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> rankLegacySources(List<String> rules,List<SourceSnapshot> sources){
        var old=rankLegacyRules(rules);
        return currentHostFamily(old)||currentOverlapFamily(old)?sources:overlapLegacySources(sources);
    }
    static String rankPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=rankLegacyRules(rules);var legacy=rankLegacySources(rules,sources);
        if(old.isEmpty())throw invalid();
        return currentHostFamily(old)?REVISION_V31:currentOverlapFamily(old)?REVISION_V30:currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static boolean rankSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentRanksFamily(rules)||rules.stream().anyMatch(Objects::isNull)||new HashSet<>(rules).size()!=rules.size()||
            selections==null||selections.isEmpty()||selections.size()>23||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V30.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=rankLegacyRules(rules);
        if(old.isEmpty())return selections.size()==1&&SerpCorpusMemberRanksStoredEvaluator.SOURCE.equals(selections.getFirst().source());
        if(currentHostFamily(old))return hostSelectionsAllowed(old,selections);
        if(currentOverlapFamily(old))return overlapSelectionsAllowed(old,selections);
        var legacy=selections.stream().filter(x->!SerpCorpusMemberRanksStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(legacy.isEmpty()||legacy.size()>22)return false;
        return currentCollectionFamily(old)?collectionSelectionsAllowed(old,legacy):collectionPriorSelectionsAllowed(old,legacy);
    }
    static Set<String> rankPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!rankSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=rankLegacyRules(rules);var legacy=rankLegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(SerpCorpusMemberRanksStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(rankPriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static Plan rankPriorPlan(Plan plan){
        var old=rankLegacyRules(plan.ruleIds());var legacy=rankLegacySources(plan.ruleIds(),plan.sources());
        var prior=rankPriorRevision(plan.ruleIds(),plan.sources());var admitted=planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateRanks(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!rankSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacy=new ArrayList<SourceData>();SourceData corpus=null;
        var old=rankLegacyRules(plan.ruleIds());boolean shared=currentHostFamily(old)||currentOverlapFamily(old);
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(SerpCorpusMemberRanksStoredEvaluator.SOURCE.equals(ss.source())){
                corpus=d;if(shared)legacy.add(d);
            }else{
                if(d.serpCorpus()!=null||ss.serpCorpus()!=null)throw invalid();
                legacy.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!old.isEmpty())evaluate(rankPriorPlan(plan),List.copyOf(legacy)).forEach(o->original.put(o.ruleId(),o));
        var retained=SerpCorpusMemberRanksStoredEvaluator.outcome(plan,corpus);
        var result=plan.ruleIds().stream().map(id->SerpCorpusMemberRanksStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateRankPartition(plan,result);return result;
    }
    private static void validateRankPartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!outcomes.stream().map(Outcome::ruleId).toList().equals(plan.ruleIds()))throw invalid();
        var source=plan.sources().stream().filter(x->SerpCorpusMemberRanksStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(SerpCorpusMemberRanksStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();
                SerpCorpusMemberRanksStoredEvaluator.validateResult(plan,o,source);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->SerpCorpusMemberRanksStoredEvaluator.KIND.equals(r.kind())||
                    SerpCorpusMemberRanksStoredEvaluator.SOURCE.equals(r.source())&&!(overlapRule(plan.evaluatorRevision(),o.ruleId())||hostRule(plan.evaluatorRevision(),o.ruleId()))))throw invalid();
                legacy.add(o);
            }
        }
        int corpusCap=source==null?0:10+(plan.ruleIds().contains(SerpCorpusOverlapStoredEvaluator.RULE)?45:0)+(plan.ruleIds().contains(SerpCorpusHostStoredEvaluator.RULE)?100:0);
        if(!seen||legacy.size()!=rankLegacyRules(plan.ruleIds()).size()||
            outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>4939+corpusCap)throw invalid();
        if(!legacy.isEmpty())validateV11Partition(rankPriorPlan(plan),List.copyOf(legacy));
    }

    /** V31 keeps the shared corpus in its immediate V30 residual only when N-03 remains active. */
    static boolean corpusRevision(String revision){return REVISION_V30.equals(revision)||REVISION_V31.equals(revision)||REVISION_V32.equals(revision)||REVISION_V33.equals(revision)||REVISION_V34.equals(revision)||REVISION_V35.equals(revision);}
    static boolean currentHostFamily(List<String> rules){return rules!=null&&rules.contains(SerpCorpusHostStoredEvaluator.RULE);}
    static boolean hostRule(String revision,String rule){return (REVISION_V31.equals(revision)||REVISION_V32.equals(revision)||REVISION_V33.equals(revision)||REVISION_V34.equals(revision)||REVISION_V35.equals(revision))&&SerpCorpusHostStoredEvaluator.RULE.equals(rule);}
    static List<String> hostLegacyRules(List<String> rules){return rules.stream().filter(x->!SerpCorpusHostStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> hostLegacySources(List<String> rules,List<SourceSnapshot> sources){
        return currentOverlapFamily(hostLegacyRules(rules))?sources:overlapLegacySources(sources);
    }
    static String hostPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=hostLegacyRules(rules);var legacy=hostLegacySources(rules,sources);
        if(old.isEmpty())throw invalid();
        return currentOverlapFamily(old)?REVISION_V30:currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static boolean hostSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentHostFamily(rules)||selections==null||selections.isEmpty()||selections.size()>23||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V30.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=hostLegacyRules(rules);
        if(old.isEmpty())return selections.size()==1&&SerpCorpusHostStoredEvaluator.SOURCE.equals(selections.getFirst().source());
        if(currentOverlapFamily(old))return overlapSelectionsAllowed(old,selections);
        var legacy=selections.stream().filter(x->!SerpCorpusHostStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(legacy.isEmpty()||legacy.size()>22)return false;
        return currentCollectionFamily(old)?collectionSelectionsAllowed(old,legacy):collectionPriorSelectionsAllowed(old,legacy);
    }
    static Set<String> hostPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!hostSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=hostLegacyRules(rules);var legacy=hostLegacySources(rules,sources);
        var admitted=new HashSet<String>(Set.of(SerpCorpusHostStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(hostPriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static Plan hostPriorPlan(Plan plan){
        var old=hostLegacyRules(plan.ruleIds());var legacy=hostLegacySources(plan.ruleIds(),plan.sources());
        var prior=hostPriorRevision(plan.ruleIds(),plan.sources());var admitted=planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateHost(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!hostSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacy=new ArrayList<SourceData>();SourceData corpus=null;
        boolean shared=currentOverlapFamily(hostLegacyRules(plan.ruleIds()));
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(SerpCorpusHostStoredEvaluator.SOURCE.equals(ss.source())){
                corpus=d;if(shared)legacy.add(d);
            }else{
                if(d.serpCorpus()!=null||ss.serpCorpus()!=null)throw invalid();
                legacy.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!hostLegacyRules(plan.ruleIds()).isEmpty())evaluate(hostPriorPlan(plan),List.copyOf(legacy)).forEach(o->original.put(o.ruleId(),o));
        var retained=SerpCorpusHostStoredEvaluator.outcome(plan,corpus);
        var result=plan.ruleIds().stream().map(id->SerpCorpusHostStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateHostPartition(plan,result);return result;
    }
    private static void validateHostPartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!new HashSet<>(outcomes.stream().map(Outcome::ruleId).toList()).equals(new HashSet<>(plan.ruleIds())))throw invalid();
        var source=plan.sources().stream().filter(x->SerpCorpusHostStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(SerpCorpusHostStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();
                SerpCorpusHostStoredEvaluator.validateResult(plan,o,source);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->SerpCorpusHostStoredEvaluator.KIND.equals(r.kind())||SerpCorpusMemberRanksStoredEvaluator.KIND.equals(r.kind())||
                    SerpCorpusHostStoredEvaluator.SOURCE.equals(r.source())&&!overlapRule(plan.evaluatorRevision(),o.ruleId())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||legacy.size()!=hostLegacyRules(plan.ruleIds()).size()||
            outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>5084)throw invalid();
        if(!legacy.isEmpty())validateV11Partition(hostPriorPlan(plan),List.copyOf(legacy));
    }

    /** V30 is an outer independent corpus source. Residual selection and evaluation use the exact previous family. */
    static boolean currentOverlapFamily(List<String> rules){return rules!=null&&rules.contains(SerpCorpusOverlapStoredEvaluator.RULE);}
    static boolean overlapRule(String revision,String rule){return corpusRevision(revision)&&SerpCorpusOverlapStoredEvaluator.RULE.equals(rule);}
    static List<String> overlapLegacyRules(List<String> rules){return rules.stream().filter(x->!SerpCorpusOverlapStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> overlapLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String overlapPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=overlapLegacyRules(rules);var legacy=overlapLegacySources(sources);
        return currentCollectionFamily(old)?REVISION_V29:collectionPriorRevision(old,legacy);
    }
    static boolean overlapSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentOverlapFamily(rules)||selections==null||selections.isEmpty()||selections.size()>23||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V30.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=overlapLegacyRules(rules);
        var legacy=selections.stream().filter(x->!SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selections.size()==1&&legacy.isEmpty();
        if(legacy.isEmpty()||legacy.size()>22)return false;
        return currentCollectionFamily(old)?collectionSelectionsAllowed(old,legacy):collectionPriorSelectionsAllowed(old,legacy);
    }
    static Set<String> overlapPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!overlapSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=overlapLegacyRules(rules);var legacy=overlapLegacySources(sources);
        var admitted=new HashSet<String>(Set.of(SerpCorpusOverlapStoredEvaluator.RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(overlapPriorRevision(rules,sources),old,legacy));
        return Set.copyOf(admitted);
    }
    static Plan overlapPriorPlan(Plan plan){
        var old=overlapLegacyRules(plan.ruleIds());var legacy=overlapLegacySources(plan.sources());
        if(old.isEmpty())throw invalid();
        var prior=overlapPriorRevision(plan.ruleIds(),plan.sources());var admitted=planSupported(prior,old,legacy);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,legacy,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateOverlap(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!overlapSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacy=new ArrayList<SourceData>();SourceData corpus=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(SerpCorpusOverlapStoredEvaluator.SOURCE.equals(ss.source()))corpus=d;
            else{
                if(d.serpCorpus()!=null||ss.serpCorpus()!=null)throw invalid();
                legacy.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!overlapLegacyRules(plan.ruleIds()).isEmpty())evaluate(overlapPriorPlan(plan),List.copyOf(legacy)).forEach(o->original.put(o.ruleId(),o));
        var retained=SerpCorpusOverlapStoredEvaluator.outcome(plan,corpus);
        var result=plan.ruleIds().stream().map(id->SerpCorpusOverlapStoredEvaluator.RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateOverlapPartition(plan,result);return result;
    }
    private static void validateOverlapPartition(Plan plan,List<Outcome> outcomes){
        if(outcomes.size()!=plan.ruleIds().size()||!new HashSet<>(outcomes.stream().map(Outcome::ruleId).toList()).equals(new HashSet<>(plan.ruleIds())))throw invalid();
        var source=plan.sources().stream().filter(x->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        for(var o:outcomes){
            if(SerpCorpusOverlapStoredEvaluator.RULE.equals(o.ruleId())){
                if(seen)throw invalid();
                SerpCorpusOverlapStoredEvaluator.validateResult(plan,o,source);seen=true;
            }else{
                if(o.evidence().stream().anyMatch(r->SerpCorpusOverlapStoredEvaluator.SOURCE.equals(r.source())||SerpCorpusOverlapStoredEvaluator.KIND.equals(r.kind())||SerpCorpusHostStoredEvaluator.KIND.equals(r.kind())||SerpCorpusMemberRanksStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||legacy.size()!=overlapLegacyRules(plan.ruleIds()).size()||
            outcomes.stream().flatMap(o->o.evidence().stream()).distinct().count()>4984)throw invalid();
        if(!legacy.isEmpty())validateV11Partition(overlapPriorPlan(plan),List.copyOf(legacy));
    }

    /** V29 adds only a retained owner-declared 90-full-day query-row inventory. The source set is never rewritten. */
    static final String COLLECTION_RULE="N-01",COLLECTION_SOURCE="GSC_QUERY_CSV";
    private static final String COLLECTION_POSITIVE="RETAINED_OWNER_DECLARED_GSC_QUERY_ROWS_90D",
        COLLECTION_INCOMPATIBLE="FRESH_COMPATIBLE_OWNER_DECLARED_QUERY_90D_REQUIRED",
        COLLECTION_EMPTY="NO_RETAINED_POSITIVE_GSC_QUERY_ROWS";
    private static final List<String> COLLECTION_MISSING=List.of("APPROVED_BUSINESS_SCOPE","APPROVED_KEYWORD_INVENTORY","COMPETITOR_KEYWORD_OBSERVATIONS",
        "INDEPENDENT_GSC_VERIFICATION","MARKET_LANGUAGE_AND_QUERY_TEXT","QUERY_PAGE_POSITION_CONCORDANCE","SEMANTIC_COVERAGE_VERIFICATION");
    private static final java.time.ZoneId COLLECTION_ZONE=java.time.ZoneId.of("America/Los_Angeles");
    static boolean currentCollectionFamily(List<String> rules){return rules!=null&&rules.contains(COLLECTION_RULE);}
    static boolean collectionRule(String revision,String rule){return (REVISION_V29.equals(revision)||corpusRevision(revision))&&COLLECTION_RULE.equals(rule);}
    static List<String> collectionLegacyRules(List<String> rules){return rules.stream().filter(x->!COLLECTION_RULE.equals(x)).toList();}
    static String collectionPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=collectionLegacyRules(rules);
        if(currentPricingFamily(old))return REVISION_V28;
        if(currentReachabilityFamily(old))return REVISION_V27;
        if(currentSameasFamily(old))return REVISION_V26;
        if(currentFreshnessFamily(old))return REVISION_V25;
        if(currentLastmodFamily(old))return REVISION_V24;
        if(currentJourneyFamily(old))return REVISION_V23;
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,sources);
    }
    static boolean collectionSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentCollectionFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=collectionLegacyRules(rules);
        if(old.isEmpty())return selections.size()==1&&COLLECTION_SOURCE.equals(selections.getFirst().source());
        return collectionPriorSelectionsAllowed(old,selections);
    }
    private static boolean collectionPriorSelectionsAllowed(List<String> old,List<SourceSelection> selections){
        if(currentPricingFamily(old))return pricingSelectionsAllowed(old,selections);
        if(currentReachabilityFamily(old))return reachabilitySelectionsAllowed(old,selections);
        if(currentSameasFamily(old))return sameasSelectionsAllowed(old,selections);
        if(currentFreshnessFamily(old))return freshnessSelectionsAllowed(old,selections);
        if(currentLastmodFamily(old))return lastmodSelectionsAllowed(old,selections);
        if(currentJourneyFamily(old))return journeySelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,selections);
        if(selections.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,selections);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,selections);
        if(selections.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,selections);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,selections):legacySelectionsAllowed(old,selections);
    }
    static Set<String> collectionPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!collectionSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=collectionLegacyRules(rules);var admitted=new HashSet<String>(Set.of(COLLECTION_RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(collectionPriorRevision(rules,sources),old,sources));
        return Set.copyOf(admitted);
    }
    private static Plan collectionPriorPlan(Plan plan){
        var old=collectionLegacyRules(plan.ruleIds());var prior=collectionPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,plan.sources());
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,plan.sources(),plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    /** The immutable SQL source proof verifies the normalized digest, preview, property and owner binding.
     * Re-derive receipt shape and frozen observation before even the incompatible/empty paths. */
    static Outcome collectionOutcome(Plan plan,SourceData data){
        if(data==null)return collectionResult(COLLECTION_INCOMPATIBLE,List.of());
        var src=data.source();var r=data.receipt();
        if(!COLLECTION_SOURCE.equals(src.source())||!plan.sources().contains(src)||!plan.configVersionId().equals(src.configVersionId())||
            src.importedAt()==null||src.importedAt().isAfter(plan.createdAt())||src.startDate()==null||src.endDate()==null||
            !"PROPERTY_LEVEL_ONLY".equals(src.attribution())||src.expectedDomain()==null||src.expectedDomain().isBlank()||
            (src.propertyKind()==null||!Set.of("DOMAIN","URL_PREFIX").contains(src.propertyKind()))||!"OVERALL".equals(src.scope())||
            (src.searchType()==null||!Set.of("WEB","IMAGE","VIDEO","NEWS").contains(src.searchType()))||src.ownerDeclaredFinal()==null||
            data.workspaceId()==null||!data.workspaceId().toString().equals(str(r,"workspaceId"))||
            !bool(obj(r,"declared"),"confirmOnlyDeclaredFilters")||
            src.bindingRevision()==null||!src.bindingRevision().matches("[0-9a-f]{64}"))throw invalid();
        var a=parseAnalytics(plan,data);
        long period=java.time.temporal.ChronoUnit.DAYS.between(src.startDate(),src.endDate());
        if(period<0||period>89||src.endDate().isAfter(src.importedAt().atZone(COLLECTION_ZONE).toLocalDate()))throw invalid();
        var observed=src.endDate().plusDays(1).atStartOfDay(COLLECTION_ZONE).toInstant();
        boolean unknown=observed.isAfter(src.importedAt());
        String basis=unknown?"UNKNOWN":"OWNER_DECLARED_REPORT_END";
        String freshness=unknown?"UNKNOWN":observed.isBefore(plan.createdAt().minusSeconds((long)plan.maxAgeDays()*86400))?"STALE":"FRESH";
        if(!Objects.equals(src.observationAt(),unknown?null:observed)||!basis.equals(src.ageBasis())||!freshness.equals(src.freshness()))throw invalid();
        if(!a.fresh()||!"WEB".equals(src.searchType())||!Boolean.TRUE.equals(src.ownerDeclaredFinal())||period!=89||
            !src.endDate().isBefore(plan.createdAt().atZone(COLLECTION_ZONE).toLocalDate()))return collectionResult(COLLECTION_INCOMPATIBLE,List.of());
        var refs=a.queries().stream().filter(q->q.impressions()!=null&&q.impressions()>0).map(QueryRow::ref).toList();
        return collectionResult(refs.isEmpty()?COLLECTION_EMPTY:COLLECTION_POSITIVE,refs);
    }
    private static Outcome collectionResult(String reason,List<EvidenceRef> refs){
        var missing=new TreeSet<>(COLLECTION_MISSING);
        if(COLLECTION_INCOMPATIBLE.equals(reason))missing.add("FRESH_COMPATIBLE_IMPORT");
        if(COLLECTION_EMPTY.equals(reason))missing.add("RETAINED_POSITIVE_GSC_QUERY_ROWS");
        return outcome(COLLECTION_RULE,"COMPLETED",refs.isEmpty()?"NO_DATA":"PARTIAL",List.of(reason),List.copyOf(missing),refs,List.of());
    }
    private List<Outcome> evaluateQueryCollection(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!collectionSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();SourceData query=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(COLLECTION_SOURCE.equals(ss.source())){
                if(d.receipt()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||
                    d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||
                    d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.elmoAuditManifest()!=null||d.canonryAgentJourney()!=null)throw invalid();
                query=d;
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!collectionLegacyRules(plan.ruleIds()).isEmpty())evaluate(collectionPriorPlan(plan),receipts).forEach(o->original.put(o.ruleId(),o));
        var retained=collectionOutcome(plan,query);
        var result=plan.ruleIds().stream().map(id->COLLECTION_RULE.equals(id)?retained:Objects.requireNonNull(original.get(id))).toList();
        validateCollectionPartition(plan,result);return result;
    }
    private static void validateCollectionPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();boolean seen=false;
        var source=plan.sources().stream().filter(x->COLLECTION_SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(!COLLECTION_RULE.equals(o.ruleId())){
                for(var ref:o.evidence())if(COLLECTION_SOURCE.equals(ref.source())&&!(("N-07".equals(o.ruleId())&&Set.of("QUERY","SUMMARY").contains(ref.kind()))||("A-16".equals(o.ruleId())&&"SUMMARY".equals(ref.kind()))))throw invalid();
                legacy.add(o);continue;
            }
            if(seen||o.complete()||!"COMPLETED".equals(o.status())||o.reasonCodes().size()!=1||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||
                o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.manifestOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||
                o.matchedEvidenceCount()<0||o.matchedEvidenceCount()>1000||o.evidence().size()!=Math.min(100,o.matchedEvidenceCount())||
                o.omittedEvidenceCount()!=o.matchedEvidenceCount()-o.evidence().size())throw invalid();
            String reason=o.reasonCodes().getFirst();var missing=new TreeSet<>(COLLECTION_MISSING);
            if(o.matchedEvidenceCount()>0){if(!"PARTIAL".equals(o.verdict())||!COLLECTION_POSITIVE.equals(reason))throw invalid();}
            else{if(!"NO_DATA".equals(o.verdict()))throw invalid();if(COLLECTION_INCOMPATIBLE.equals(reason))missing.add("FRESH_COMPATIBLE_IMPORT");
                else if(COLLECTION_EMPTY.equals(reason))missing.add("RETAINED_POSITIVE_GSC_QUERY_ROWS");else throw invalid();}
            if(!List.copyOf(missing).equals(o.missingSources()))throw invalid();
            int prev=0;for(var ref:o.evidence()){
                if(source==null||!COLLECTION_SOURCE.equals(ref.source())||!"QUERY".equals(ref.kind())||!source.importId().equals(ref.importId())||
                    ref.ordinal()==null||ref.ordinal()<=prev||ref.ordinal()>1000)throw invalid();prev=ref.ordinal();
            }
            seen=true;
        }
        if(!seen||legacy.size()!=collectionLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(collectionPriorPlan(plan),List.copyOf(legacy));
        // N01 consumes the existing base evidence partition; it does not add another quota.
        var extendedSources=Set.of(BrowserComparisonStoredEvaluator.SOURCE,SerpAdvancedStoredEvaluator.SOURCE,LighthouseDeliveryStoredEvaluator.SOURCE,
            HarImageResponseStoredEvaluator.SOURCE,CanonryTrafficEventsStoredEvaluator.SOURCE,ElmoAgentReadinessStoredEvaluator.SOURCE,ElmoArticlePassagesStoredEvaluator.SOURCE,
            HarVideoResponseStoredEvaluator.SOURCE,ElmoAuditManifestStoredEvaluator.SOURCE,CanonryAgentJourneyStoredEvaluator.SOURCE);
        if(outcomes.stream().flatMap(o->o.evidence().stream()).filter(r->!extendedSources.contains(r.source())).distinct().count()>v11LegacyEvidenceLimit(plan))throw invalid();
    }

    /** V28 selects only the N26 interpretation; S01, M63, M56, N10 and M70 keep their exact original residual authority. */
    private static boolean pricingManifestRetained(List<String> rules){return currentManifestFamily(rules)||currentLastmodFamily(rules)||currentFreshnessFamily(rules)||currentSameasFamily(rules)||currentReachabilityFamily(rules);}
    static boolean currentPricingFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAuditManifestStoredEvaluator.PRICING_RULE);}
    static boolean pricingRule(String revision,String rule){return ((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))&&ElmoAuditManifestStoredEvaluator.PRICING_RULE.equals(rule);}
    static List<String> pricingLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAuditManifestStoredEvaluator.PRICING_RULE.equals(x)).toList();}
    static List<SourceSnapshot> pricingLegacySources(List<String> rules,List<SourceSnapshot> sources){
        if(pricingManifestRetained(pricingLegacyRules(rules)))return List.copyOf(sources);
        return sources.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
    }
    static String pricingPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=pricingLegacyRules(rules);var legacy=pricingLegacySources(rules,sources);
        if(currentReachabilityFamily(old))return REVISION_V27;
        if(currentSameasFamily(old))return REVISION_V26;
        if(currentFreshnessFamily(old))return REVISION_V25;
        if(currentLastmodFamily(old))return REVISION_V24;
        if(currentJourneyFamily(old))return REVISION_V23;
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean pricingSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentPricingFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=pricingLegacyRules(rules);
        var legacy=pricingManifestRetained(old)?List.copyOf(selections):selections.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selections.size()==1&&legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentReachabilityFamily(old))return reachabilitySelectionsAllowed(old,legacy);
        if(currentSameasFamily(old))return sameasSelectionsAllowed(old,legacy);
        if(currentFreshnessFamily(old))return freshnessSelectionsAllowed(old,legacy);
        if(currentLastmodFamily(old))return lastmodSelectionsAllowed(old,legacy);
        if(currentJourneyFamily(old))return journeySelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> pricingPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!pricingSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=pricingLegacyRules(rules);var admitted=new HashSet<String>(Set.of(ElmoAuditManifestStoredEvaluator.PRICING_RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(pricingPriorRevision(rules,sources),old,pricingLegacySources(rules,sources)));
        return Set.copyOf(admitted);
    }
    static Outcome pricingOutcome(String rule,ElmoAuditManifestStoredEvaluator.Verified source){
        var outcome=ElmoAuditManifestStoredEvaluator.evaluatePricing(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAuditManifestStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan pricingPriorPlan(Plan plan){
        var old=pricingLegacyRules(plan.ruleIds());var oldSources=pricingLegacySources(plan.ruleIds(),plan.sources());String prior=pricingPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluatePricing(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!pricingSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAuditManifestStoredEvaluator.Verified manifest=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ss.source())){
                manifest=d.elmoAuditManifest();
                if(manifest==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.canonryAgentJourney()!=null||!elmoAuditManifestSnapshot(manifest.snapshot()).equals(ss))throw invalid();
                var ctx=manifest.context();
                var expected=new ElmoAuditManifestStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
                if(pricingManifestRetained(pricingLegacyRules(plan.ruleIds())))legacyData.add(d);
            }else{
                if(d.elmoAuditManifest()!=null||ss.elmoAuditManifest()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!pricingLegacyRules(plan.ruleIds()).isEmpty())evaluate(pricingPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=manifest;var result=plan.ruleIds().stream().map(id->pricingRule(plan.evaluatorRevision(),id)?pricingOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validatePricingPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();var manifestUnion=new HashSet<EvidenceRef>();boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(pricingRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.manifestOutcome()==null||!o.manifestOutcome().pricing()||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>1||
                    !o.verdict().equals(o.manifestOutcome().verdict())||!o.reasonCodes().equals(o.manifestOutcome().reasonCodes())||!o.missingSources().equals(o.manifestOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.manifestOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new ElmoAuditManifestStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.manifestOutcome().evidence()))throw invalid();
                seen=true;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAuditManifestStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()!=35)throw invalid();
                    manifestUnion.add(ref);
                }
            }else{
                if(o.manifestOutcome()!=null&&o.manifestOutcome().pricing())throw invalid();
                if(pricingManifestRetained(List.of(o.ruleId()))){
                    for(var ref:o.evidence())if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source()))manifestUnion.add(ref);
                }else if(o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||manifestUnion.size()>(source==null?0:currentManifestFamily(plan.ruleIds())?39:1+(currentLastmodFamily(plan.ruleIds())?1:0)+(currentFreshnessFamily(plan.ruleIds())?1:0)+(currentSameasFamily(plan.ruleIds())?1:0)+(currentReachabilityFamily(plan.ruleIds())?1:0))||legacy.size()!=pricingLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(pricingPriorPlan(plan),List.copyOf(legacy));
    }
    /** V27 selects only the M63 interpretation; S01, M56, N10 and M70 keep their exact original residual authority. */
    private static boolean reachabilityManifestRetained(List<String> rules){return currentManifestFamily(rules)||currentLastmodFamily(rules)||currentFreshnessFamily(rules)||currentSameasFamily(rules);}
    static boolean currentReachabilityFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAuditManifestStoredEvaluator.REACHABILITY_RULE);}
    static boolean reachabilityRule(String revision,String rule){return (((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))&&ElmoAuditManifestStoredEvaluator.REACHABILITY_RULE.equals(rule);}
    static List<String> reachabilityLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAuditManifestStoredEvaluator.REACHABILITY_RULE.equals(x)).toList();}
    static List<SourceSnapshot> reachabilityLegacySources(List<String> rules,List<SourceSnapshot> sources){
        if(reachabilityManifestRetained(reachabilityLegacyRules(rules)))return List.copyOf(sources);
        return sources.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
    }
    static String reachabilityPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=reachabilityLegacyRules(rules);var legacy=reachabilityLegacySources(rules,sources);
        if(currentSameasFamily(old))return REVISION_V26;
        if(currentFreshnessFamily(old))return REVISION_V25;
        if(currentLastmodFamily(old))return REVISION_V24;
        if(currentJourneyFamily(old))return REVISION_V23;
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean reachabilitySelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentReachabilityFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=reachabilityLegacyRules(rules);
        var legacy=reachabilityManifestRetained(old)?List.copyOf(selections):selections.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selections.size()==1&&legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentSameasFamily(old))return sameasSelectionsAllowed(old,legacy);
        if(currentFreshnessFamily(old))return freshnessSelectionsAllowed(old,legacy);
        if(currentLastmodFamily(old))return lastmodSelectionsAllowed(old,legacy);
        if(currentJourneyFamily(old))return journeySelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> reachabilityPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!reachabilitySelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=reachabilityLegacyRules(rules);var admitted=new HashSet<String>(Set.of(ElmoAuditManifestStoredEvaluator.REACHABILITY_RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(reachabilityPriorRevision(rules,sources),old,reachabilityLegacySources(rules,sources)));
        return Set.copyOf(admitted);
    }
    static Outcome reachabilityOutcome(String rule,ElmoAuditManifestStoredEvaluator.Verified source){
        var outcome=ElmoAuditManifestStoredEvaluator.evaluateReachability(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAuditManifestStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan reachabilityPriorPlan(Plan plan){
        var old=reachabilityLegacyRules(plan.ruleIds());var oldSources=reachabilityLegacySources(plan.ruleIds(),plan.sources());String prior=reachabilityPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateReachability(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!reachabilitySelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAuditManifestStoredEvaluator.Verified manifest=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ss.source())){
                manifest=d.elmoAuditManifest();
                if(manifest==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.canonryAgentJourney()!=null||!elmoAuditManifestSnapshot(manifest.snapshot()).equals(ss))throw invalid();
                var ctx=manifest.context();
                var expected=new ElmoAuditManifestStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
                if(reachabilityManifestRetained(reachabilityLegacyRules(plan.ruleIds())))legacyData.add(d);
            }else{
                if(d.elmoAuditManifest()!=null||ss.elmoAuditManifest()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!reachabilityLegacyRules(plan.ruleIds()).isEmpty())evaluate(reachabilityPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=manifest;var result=plan.ruleIds().stream().map(id->reachabilityRule(plan.evaluatorRevision(),id)?reachabilityOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateReachabilityPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();var manifestUnion=new HashSet<EvidenceRef>();boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(reachabilityRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.manifestOutcome()==null||!o.manifestOutcome().reachability()||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>1||
                    !o.verdict().equals(o.manifestOutcome().verdict())||!o.reasonCodes().equals(o.manifestOutcome().reasonCodes())||!o.missingSources().equals(o.manifestOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.manifestOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new ElmoAuditManifestStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.manifestOutcome().evidence()))throw invalid();
                seen=true;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAuditManifestStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()!=6)throw invalid();
                    manifestUnion.add(ref);
                }
            }else{
                if(o.manifestOutcome()!=null&&(o.manifestOutcome().pricing()||o.manifestOutcome().reachability()))throw invalid();
                if(reachabilityManifestRetained(List.of(o.ruleId()))){
                    for(var ref:o.evidence())if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source()))manifestUnion.add(ref);
                }else if(o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||manifestUnion.size()>(source==null?0:currentManifestFamily(plan.ruleIds())?39:1+(currentLastmodFamily(plan.ruleIds())?1:0)+(currentFreshnessFamily(plan.ruleIds())?1:0)+(currentSameasFamily(plan.ruleIds())?1:0))||legacy.size()!=reachabilityLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(reachabilityPriorPlan(plan),List.copyOf(legacy));
    }
    /** V26 selects only the M56 interpretation; S01, N10 and M70 keep their exact original residual authority. */
    private static boolean sameasManifestRetained(List<String> rules){return currentManifestFamily(rules)||currentLastmodFamily(rules)||currentFreshnessFamily(rules);}
    static boolean currentSameasFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAuditManifestStoredEvaluator.SAMEAS_RULE);}
    static boolean sameasRule(String revision,String rule){return ((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))&&ElmoAuditManifestStoredEvaluator.SAMEAS_RULE.equals(rule);}
    static List<String> sameasLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SAMEAS_RULE.equals(x)).toList();}
    static List<SourceSnapshot> sameasLegacySources(List<String> rules,List<SourceSnapshot> sources){
        if(sameasManifestRetained(sameasLegacyRules(rules)))return List.copyOf(sources);
        return sources.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
    }
    static String sameasPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=sameasLegacyRules(rules);var legacy=sameasLegacySources(rules,sources);
        if(currentFreshnessFamily(old))return REVISION_V25;
        if(currentLastmodFamily(old))return REVISION_V24;
        if(currentJourneyFamily(old))return REVISION_V23;
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean sameasSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentSameasFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=sameasLegacyRules(rules);
        var legacy=sameasManifestRetained(old)?List.copyOf(selections):selections.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selections.size()==1&&legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentFreshnessFamily(old))return freshnessSelectionsAllowed(old,legacy);
        if(currentLastmodFamily(old))return lastmodSelectionsAllowed(old,legacy);
        if(currentJourneyFamily(old))return journeySelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> sameasPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!sameasSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=sameasLegacyRules(rules);var admitted=new HashSet<String>(Set.of(ElmoAuditManifestStoredEvaluator.SAMEAS_RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(sameasPriorRevision(rules,sources),old,sameasLegacySources(rules,sources)));
        return Set.copyOf(admitted);
    }
    static Outcome sameasOutcome(String rule,ElmoAuditManifestStoredEvaluator.Verified source){
        var outcome=ElmoAuditManifestStoredEvaluator.evaluateSameas(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAuditManifestStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan sameasPriorPlan(Plan plan){
        var old=sameasLegacyRules(plan.ruleIds());var oldSources=sameasLegacySources(plan.ruleIds(),plan.sources());String prior=sameasPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateSameas(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!sameasSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAuditManifestStoredEvaluator.Verified manifest=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ss.source())){
                manifest=d.elmoAuditManifest();
                if(manifest==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.canonryAgentJourney()!=null||!elmoAuditManifestSnapshot(manifest.snapshot()).equals(ss))throw invalid();
                var ctx=manifest.context();
                var expected=new ElmoAuditManifestStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
                if(sameasManifestRetained(sameasLegacyRules(plan.ruleIds())))legacyData.add(d);
            }else{
                if(d.elmoAuditManifest()!=null||ss.elmoAuditManifest()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!sameasLegacyRules(plan.ruleIds()).isEmpty())evaluate(sameasPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=manifest;var result=plan.ruleIds().stream().map(id->sameasRule(plan.evaluatorRevision(),id)?sameasOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateSameasPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();var manifestUnion=new HashSet<EvidenceRef>();boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(sameasRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.manifestOutcome()==null||!o.manifestOutcome().sameas()||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>1||
                    !o.verdict().equals(o.manifestOutcome().verdict())||!o.reasonCodes().equals(o.manifestOutcome().reasonCodes())||!o.missingSources().equals(o.manifestOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.manifestOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new ElmoAuditManifestStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.manifestOutcome().evidence()))throw invalid();
                seen=true;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAuditManifestStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()!=28)throw invalid();
                    manifestUnion.add(ref);
                }
            }else{
                if(o.manifestOutcome()!=null&&(o.manifestOutcome().sameas()||(o.manifestOutcome().pricing()||o.manifestOutcome().reachability())))throw invalid();
                if(sameasManifestRetained(List.of(o.ruleId()))){
                    for(var ref:o.evidence())if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source()))manifestUnion.add(ref);
                }else if(o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||manifestUnion.size()>(source==null?0:currentManifestFamily(plan.ruleIds())?39:1+(currentLastmodFamily(plan.ruleIds())?1:0)+(currentFreshnessFamily(plan.ruleIds())?1:0))||legacy.size()!=sameasLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(sameasPriorPlan(plan),List.copyOf(legacy));
    }
    /** V25 selects only the N10 interpretation; S01 and M70 keep their exact original residual authority. */
    private static boolean manifestRetained(List<String> rules){return currentManifestFamily(rules)||currentLastmodFamily(rules);}
    static boolean currentFreshnessFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAuditManifestStoredEvaluator.FRESHNESS_RULE);}
    static boolean freshnessRule(String revision,String rule){return (((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))&&ElmoAuditManifestStoredEvaluator.FRESHNESS_RULE.equals(rule);}
    static List<String> freshnessLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAuditManifestStoredEvaluator.FRESHNESS_RULE.equals(x)).toList();}
    static List<SourceSnapshot> freshnessLegacySources(List<String> rules,List<SourceSnapshot> sources){
        if(manifestRetained(freshnessLegacyRules(rules)))return List.copyOf(sources);
        return sources.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
    }
    static String freshnessPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=freshnessLegacyRules(rules);var legacy=freshnessLegacySources(rules,sources);
        if(currentLastmodFamily(old))return REVISION_V24;
        if(currentJourneyFamily(old))return REVISION_V23;
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean freshnessSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentFreshnessFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=freshnessLegacyRules(rules);
        var legacy=manifestRetained(old)?List.copyOf(selections):selections.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selections.size()==1&&legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentLastmodFamily(old))return lastmodSelectionsAllowed(old,legacy);
        if(currentJourneyFamily(old))return journeySelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> freshnessPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!freshnessSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=freshnessLegacyRules(rules);var admitted=new HashSet<String>(Set.of(ElmoAuditManifestStoredEvaluator.FRESHNESS_RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(freshnessPriorRevision(rules,sources),old,freshnessLegacySources(rules,sources)));
        return Set.copyOf(admitted);
    }
    static Outcome freshnessOutcome(String rule,ElmoAuditManifestStoredEvaluator.Verified source){
        var outcome=ElmoAuditManifestStoredEvaluator.evaluateFreshness(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAuditManifestStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan freshnessPriorPlan(Plan plan){
        var old=freshnessLegacyRules(plan.ruleIds());var oldSources=freshnessLegacySources(plan.ruleIds(),plan.sources());String prior=freshnessPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateFreshness(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!freshnessSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAuditManifestStoredEvaluator.Verified manifest=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ss.source())){
                manifest=d.elmoAuditManifest();
                if(manifest==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.canonryAgentJourney()!=null||!elmoAuditManifestSnapshot(manifest.snapshot()).equals(ss))throw invalid();
                var ctx=manifest.context();
                var expected=new ElmoAuditManifestStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
                if(manifestRetained(freshnessLegacyRules(plan.ruleIds())))legacyData.add(d);
            }else{
                if(d.elmoAuditManifest()!=null||ss.elmoAuditManifest()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!freshnessLegacyRules(plan.ruleIds()).isEmpty())evaluate(freshnessPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=manifest;var result=plan.ruleIds().stream().map(id->freshnessRule(plan.evaluatorRevision(),id)?freshnessOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateFreshnessPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();var manifestUnion=new HashSet<EvidenceRef>();boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(freshnessRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.manifestOutcome()==null||!o.manifestOutcome().freshness()||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>1||
                    !o.verdict().equals(o.manifestOutcome().verdict())||!o.reasonCodes().equals(o.manifestOutcome().reasonCodes())||!o.missingSources().equals(o.manifestOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.manifestOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new ElmoAuditManifestStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.manifestOutcome().evidence()))throw invalid();
                seen=true;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAuditManifestStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()!=31)throw invalid();
                    manifestUnion.add(ref);
                }
            }else{
                if(o.manifestOutcome()!=null&&(o.manifestOutcome().freshness()||o.manifestOutcome().sameas()||(o.manifestOutcome().pricing()||o.manifestOutcome().reachability())))throw invalid();
                if(manifestRetained(List.of(o.ruleId()))){
                    for(var ref:o.evidence())if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source()))manifestUnion.add(ref);
                }else if(o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||manifestUnion.size()>(source==null?0:currentManifestFamily(plan.ruleIds())?39:currentLastmodFamily(plan.ruleIds())?2:1)||legacy.size()!=freshnessLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(freshnessPriorPlan(plan),List.copyOf(legacy));
    }
    /** V24 selects only the M70 interpretation; S01 keeps its exact original residual authority. */
    static boolean currentLastmodFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAuditManifestStoredEvaluator.LASTMOD_RULE);}
    static boolean lastmodRule(String revision,String rule){return ((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))&&ElmoAuditManifestStoredEvaluator.LASTMOD_RULE.equals(rule);}
    static List<String> lastmodLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAuditManifestStoredEvaluator.LASTMOD_RULE.equals(x)).toList();}
    static List<SourceSnapshot> lastmodLegacySources(List<String> rules,List<SourceSnapshot> sources){
        if(currentManifestFamily(lastmodLegacyRules(rules)))return List.copyOf(sources);
        return sources.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
    }
    static String lastmodPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=lastmodLegacyRules(rules);var legacy=lastmodLegacySources(rules,sources);
        if(currentJourneyFamily(old))return REVISION_V23;
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean lastmodSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentLastmodFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=lastmodLegacyRules(rules);
        var legacy=currentManifestFamily(old)?List.copyOf(selections):selections.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return selections.size()==1&&legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentJourneyFamily(old))return journeySelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> lastmodPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!lastmodSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=lastmodLegacyRules(rules);var admitted=new HashSet<String>(Set.of(ElmoAuditManifestStoredEvaluator.LASTMOD_RULE));
        if(!old.isEmpty())admitted.addAll(planSupported(lastmodPriorRevision(rules,sources),old,lastmodLegacySources(rules,sources)));
        return Set.copyOf(admitted);
    }
    static Outcome lastmodOutcome(String rule,ElmoAuditManifestStoredEvaluator.Verified source){
        var outcome=ElmoAuditManifestStoredEvaluator.evaluateLastmod(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAuditManifestStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    /** Exact source evidence admission is the union of independently eligible selected rules. */
    static ru.adops.app.connector.elmo.ElmoAuditManifestReportParser.Check manifestEvidence(String revision,List<String> rules,ElmoAuditManifestStoredEvaluator.Verified source,int ordinal){
        if(corpusRevision(revision)||REVISION_V29.equals(revision)||REVISION_V28.equals(revision)){
            if(currentManifestFamily(rules)&&ElmoAuditManifestStoredEvaluator.eligible(source))return ElmoAuditManifestStoredEvaluator.evidence(source,ordinal);
            if(currentPricingFamily(rules)&&ordinal==35)return ElmoAuditManifestStoredEvaluator.pricingEvidence(source,ordinal);
            if(currentReachabilityFamily(rules)&&ordinal==6)return ElmoAuditManifestStoredEvaluator.reachabilityEvidence(source,ordinal);
            if(currentLastmodFamily(rules)&&ordinal==24)return ElmoAuditManifestStoredEvaluator.lastmodEvidence(source,ordinal);
            if(currentSameasFamily(rules)&&ordinal==28)return ElmoAuditManifestStoredEvaluator.sameasEvidence(source,ordinal);
            if(currentFreshnessFamily(rules)&&ordinal==31)return ElmoAuditManifestStoredEvaluator.freshnessEvidence(source,ordinal);
            throw invalid();
        }
        if(REVISION_V27.equals(revision)){
            if(currentManifestFamily(rules)&&ElmoAuditManifestStoredEvaluator.eligible(source))return ElmoAuditManifestStoredEvaluator.evidence(source,ordinal);
            if(currentReachabilityFamily(rules)&&ordinal==6)return ElmoAuditManifestStoredEvaluator.reachabilityEvidence(source,ordinal);
            if(currentLastmodFamily(rules)&&ordinal==24)return ElmoAuditManifestStoredEvaluator.lastmodEvidence(source,ordinal);
            if(currentSameasFamily(rules)&&ordinal==28)return ElmoAuditManifestStoredEvaluator.sameasEvidence(source,ordinal);
            if(currentFreshnessFamily(rules)&&ordinal==31)return ElmoAuditManifestStoredEvaluator.freshnessEvidence(source,ordinal);
            throw invalid();
        }
        if(REVISION_V26.equals(revision)){
            if(currentManifestFamily(rules)&&ElmoAuditManifestStoredEvaluator.eligible(source))return ElmoAuditManifestStoredEvaluator.evidence(source,ordinal);
            if(currentLastmodFamily(rules)&&ordinal==24)return ElmoAuditManifestStoredEvaluator.lastmodEvidence(source,ordinal);
            if(currentSameasFamily(rules)&&ordinal==28)return ElmoAuditManifestStoredEvaluator.sameasEvidence(source,ordinal);
            if(currentFreshnessFamily(rules)&&ordinal==31)return ElmoAuditManifestStoredEvaluator.freshnessEvidence(source,ordinal);
            throw invalid();
        }
        if(REVISION_V25.equals(revision)){
            if(currentManifestFamily(rules)&&ElmoAuditManifestStoredEvaluator.eligible(source))return ElmoAuditManifestStoredEvaluator.evidence(source,ordinal);
            if(currentLastmodFamily(rules)&&ordinal==24)return ElmoAuditManifestStoredEvaluator.lastmodEvidence(source,ordinal);
            if(currentFreshnessFamily(rules)&&ordinal==31)return ElmoAuditManifestStoredEvaluator.freshnessEvidence(source,ordinal);
            throw invalid();
        }
        if(!REVISION_V24.equals(revision))return ElmoAuditManifestStoredEvaluator.evidence(source,ordinal);
        if(currentManifestFamily(rules)&&ElmoAuditManifestStoredEvaluator.eligible(source))return ElmoAuditManifestStoredEvaluator.evidence(source,ordinal);
        if(currentLastmodFamily(rules))return ElmoAuditManifestStoredEvaluator.lastmodEvidence(source,ordinal);
        throw invalid();
    }
    private static Plan lastmodPriorPlan(Plan plan){
        var old=lastmodLegacyRules(plan.ruleIds());var oldSources=lastmodLegacySources(plan.ruleIds(),plan.sources());String prior=lastmodPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateLastmod(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!lastmodSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAuditManifestStoredEvaluator.Verified manifest=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ss.source())){
                manifest=d.elmoAuditManifest();
                if(manifest==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.canonryAgentJourney()!=null||!elmoAuditManifestSnapshot(manifest.snapshot()).equals(ss))throw invalid();
                var ctx=manifest.context();
                var expected=new ElmoAuditManifestStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
                if(currentManifestFamily(plan.ruleIds()))legacyData.add(d);
            }else{
                if(d.elmoAuditManifest()!=null||ss.elmoAuditManifest()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!lastmodLegacyRules(plan.ruleIds()).isEmpty())evaluate(lastmodPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=manifest;var result=plan.ruleIds().stream().map(id->lastmodRule(plan.evaluatorRevision(),id)?lastmodOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateLastmodPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();var manifestUnion=new HashSet<EvidenceRef>();boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(lastmodRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.manifestOutcome()==null||!o.manifestOutcome().lastmod()||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.canonryAgentJourneyOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>1||
                    !o.verdict().equals(o.manifestOutcome().verdict())||!o.reasonCodes().equals(o.manifestOutcome().reasonCodes())||!o.missingSources().equals(o.manifestOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.manifestOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new ElmoAuditManifestStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.manifestOutcome().evidence()))throw invalid();
                seen=true;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAuditManifestStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()!=24)throw invalid();
                    manifestUnion.add(ref);
                }
            }else{
                if(o.manifestOutcome()!=null&&(o.manifestOutcome().lastmod()||o.manifestOutcome().freshness()||o.manifestOutcome().sameas()||(o.manifestOutcome().pricing()||o.manifestOutcome().reachability())))throw invalid();
                if(currentManifestFamily(List.of(o.ruleId()))){
                    for(var ref:o.evidence())if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source()))manifestUnion.add(ref);
                }else if(o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||manifestUnion.size()>(source==null?0:currentManifestFamily(plan.ruleIds())?39:1)||legacy.size()!=lastmodLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(lastmodPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentJourneyFamily(List<String> rules){return rules!=null&&rules.contains(CanonryAgentJourneyStoredEvaluator.RULE);}
    static boolean journeyRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision))&&CanonryAgentJourneyStoredEvaluator.RULE.equals(rule);}
    static List<String> journeyLegacyRules(List<String> rules){return rules.stream().filter(x->!CanonryAgentJourneyStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> journeyLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String journeyPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=journeyLegacyRules(rules);var legacy=journeyLegacySources(sources);
        if(currentManifestFamily(old))return REVISION_V22;
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean journeySelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentJourneyFamily(rules)||selections==null||selections.isEmpty()||selections.size()>22||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=journeyLegacyRules(rules);var legacy=selections.stream().filter(x->!CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentManifestFamily(old))return manifestSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> journeyPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!journeySelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=journeyLegacyRules(rules);var admitted=new HashSet<String>(CanonryAgentJourneyStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(journeyPriorRevision(rules,sources),old,journeyLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome journeyOutcome(String rule,CanonryAgentJourneyStoredEvaluator.Verified source){
        var outcome=CanonryAgentJourneyStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(CanonryAgentJourneyStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan journeyPriorPlan(Plan plan){
        var old=journeyLegacyRules(plan.ruleIds());var oldSources=journeyLegacySources(plan.sources());String prior=journeyPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateJourney(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!journeySelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();CanonryAgentJourneyStoredEvaluator.Verified journey=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(CanonryAgentJourneyStoredEvaluator.SOURCE.equals(ss.source())){
                journey=d.canonryAgentJourney();
                if(journey==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||d.elmoAuditManifest()!=null||!canonryAgentJourneySnapshot(journey.snapshot()).equals(ss))throw invalid();
                var ctx=journey.context();
                var expected=new CanonryAgentJourneyStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.canonryAgentJourney()!=null||ss.canonryAgentJourney()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!journeyLegacyRules(plan.ruleIds()).isEmpty())evaluate(journeyPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=journey;var result=plan.ruleIds().stream().map(id->journeyRule(plan.evaluatorRevision(),id)?journeyOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateJourneyPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(journeyRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.canonryAgentJourneyOutcome()==null||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.manifestOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>100||
                    !o.verdict().equals(o.canonryAgentJourneyOutcome().verdict())||!o.reasonCodes().equals(o.canonryAgentJourneyOutcome().reasonCodes())||!o.missingSources().equals(o.canonryAgentJourneyOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.canonryAgentJourneyOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new CanonryAgentJourneyStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.canonryAgentJourneyOutcome().evidence()))throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!CanonryAgentJourneyStoredEvaluator.SOURCE.equals(ref.source())||!CanonryAgentJourneyStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>100)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.canonryAgentJourneyOutcome()!=null||o.evidence().stream().anyMatch(r->CanonryAgentJourneyStoredEvaluator.SOURCE.equals(r.source())||CanonryAgentJourneyStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:100)||legacy.size()!=journeyLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(journeyPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentManifestFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAuditManifestStoredEvaluator.RULE);}
    static boolean manifestRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision))&&ElmoAuditManifestStoredEvaluator.RULE.equals(rule);}
    static List<String> manifestLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAuditManifestStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> manifestLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String manifestPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=manifestLegacyRules(rules);var legacy=manifestLegacySources(sources);
        if(currentVideoFamily(old))return REVISION_V21;
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean manifestSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentManifestFamily(rules)||selections==null||selections.isEmpty()||selections.size()>21||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V22.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=manifestLegacyRules(rules);var legacy=selections.stream().filter(x->!ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentVideoFamily(old))return videoSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> manifestPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!manifestSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=manifestLegacyRules(rules);var admitted=new HashSet<String>(ElmoAuditManifestStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(manifestPriorRevision(rules,sources),old,manifestLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome manifestOutcome(String rule,ElmoAuditManifestStoredEvaluator.Verified source){
        var outcome=ElmoAuditManifestStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAuditManifestStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan manifestPriorPlan(Plan plan){
        var old=manifestLegacyRules(plan.ruleIds());var oldSources=manifestLegacySources(plan.sources());String prior=manifestPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateManifest(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!manifestSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAuditManifestStoredEvaluator.Verified manifest=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAuditManifestStoredEvaluator.SOURCE.equals(ss.source())){
                manifest=d.elmoAuditManifest();
                if(manifest==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||d.harVideoResponse()!=null||!elmoAuditManifestSnapshot(manifest.snapshot()).equals(ss))throw invalid();
                var ctx=manifest.context();
                var expected=new ElmoAuditManifestStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.elmoAuditManifest()!=null||ss.elmoAuditManifest()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!manifestLegacyRules(plan.ruleIds()).isEmpty())evaluate(manifestPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=manifest;var result=plan.ruleIds().stream().map(id->manifestRule(plan.evaluatorRevision(),id)?manifestOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateManifestPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAuditManifestStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(manifestRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.manifestOutcome()==null||(o.manifestOutcome().lastmod()||o.manifestOutcome().freshness()||o.manifestOutcome().sameas()||o.manifestOutcome().reachability()||o.manifestOutcome().pricing())||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.videoOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>39||
                    !o.verdict().equals(o.manifestOutcome().verdict())||!o.reasonCodes().equals(o.manifestOutcome().reasonCodes())||!o.missingSources().equals(o.manifestOutcome().missingSources())||
                    o.matchedEvidenceCount()!=o.manifestOutcome().matchedEvidenceCount()||
                    !o.evidence().stream().map(r->new ElmoAuditManifestStoredEvaluator.Ref(r.kind(),r.ordinal())).toList().equals(o.manifestOutcome().evidence()))throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAuditManifestStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAuditManifestStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>39)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.manifestOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAuditManifestStoredEvaluator.SOURCE.equals(r.source())||ElmoAuditManifestStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:39)||legacy.size()!=manifestLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(manifestPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentVideoFamily(List<String> rules){return rules!=null&&rules.contains(HarVideoResponseStoredEvaluator.RULE);}
    static boolean videoRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision))&&HarVideoResponseStoredEvaluator.RULE.equals(rule);}
    static List<String> videoLegacyRules(List<String> rules){return rules.stream().filter(x->!HarVideoResponseStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> videoLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String videoPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=videoLegacyRules(rules);var legacy=videoLegacySources(sources);
        if(currentPassagesFamily(old))return REVISION_V20;
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean videoSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentVideoFamily(rules)||selections==null||selections.isEmpty()||selections.size()>20||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V21.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=videoLegacyRules(rules);var legacy=selections.stream().filter(x->!HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentPassagesFamily(old))return passagesSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> videoPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!videoSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=videoLegacyRules(rules);var admitted=new HashSet<String>(HarVideoResponseStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(videoPriorRevision(rules,sources),old,videoLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome videoOutcome(String rule,HarVideoResponseStoredEvaluator.Verified source){
        var outcome=HarVideoResponseStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(HarVideoResponseStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan videoPriorPlan(Plan plan){
        var old=videoLegacyRules(plan.ruleIds());var oldSources=videoLegacySources(plan.sources());String prior=videoPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateVideo(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!videoSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();HarVideoResponseStoredEvaluator.Verified video=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(HarVideoResponseStoredEvaluator.SOURCE.equals(ss.source())){
                video=d.harVideoResponse();
                if(video==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||d.elmoArticlePassages()!=null||!harVideoResponseSnapshot(video.snapshot()).equals(ss))throw invalid();
                var ctx=video.context();
                var expected=new HarVideoResponseStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOriginSha256());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.harVideoResponse()!=null||ss.harVideoResponse()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!videoLegacyRules(plan.ruleIds()).isEmpty())evaluate(videoPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=video;var result=plan.ruleIds().stream().map(id->videoRule(plan.evaluatorRevision(),id)?videoOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateVideoPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->HarVideoResponseStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(videoRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.videoOutcome()==null||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.passagesOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>100)throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!HarVideoResponseStoredEvaluator.SOURCE.equals(ref.source())||!HarVideoResponseStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>2000)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.videoOutcome()!=null||o.evidence().stream().anyMatch(r->HarVideoResponseStoredEvaluator.SOURCE.equals(r.source())||HarVideoResponseStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:100)||legacy.size()!=videoLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(videoPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentPassagesFamily(List<String> rules){return rules!=null&&rules.contains(ElmoArticlePassagesStoredEvaluator.RULE);}
    static boolean passagesRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision))&&ElmoArticlePassagesStoredEvaluator.RULE.equals(rule);}
    static List<String> passagesLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoArticlePassagesStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> passagesLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String passagesPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=passagesLegacyRules(rules);var legacy=passagesLegacySources(sources);
        if(currentReadinessFamily(old))return REVISION_V19;
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean passagesSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentPassagesFamily(rules)||selections==null||selections.isEmpty()||selections.size()>19||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V20.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=passagesLegacyRules(rules);var legacy=selections.stream().filter(x->!ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentReadinessFamily(old))return readinessSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> passagesPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!passagesSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=passagesLegacyRules(rules);var admitted=new HashSet<String>(ElmoArticlePassagesStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(passagesPriorRevision(rules,sources),old,passagesLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome passagesOutcome(String rule,ElmoArticlePassagesStoredEvaluator.Verified source){
        var outcome=ElmoArticlePassagesStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoArticlePassagesStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan passagesPriorPlan(Plan plan){
        var old=passagesLegacyRules(plan.ruleIds());var oldSources=passagesLegacySources(plan.sources());String prior=passagesPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluatePassages(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!passagesSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoArticlePassagesStoredEvaluator.Verified passages=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoArticlePassagesStoredEvaluator.SOURCE.equals(ss.source())){
                passages=d.elmoArticlePassages();
                if(passages==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||d.elmoAgentReadiness()!=null||!elmoArticlePassagesSnapshot(passages.snapshot()).equals(ss))throw invalid();
                var ctx=passages.context();
                var expected=new ElmoArticlePassagesStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.elmoArticlePassages()!=null||ss.elmoArticlePassages()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!passagesLegacyRules(plan.ruleIds()).isEmpty())evaluate(passagesPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=passages;var result=plan.ruleIds().stream().map(id->passagesRule(plan.evaluatorRevision(),id)?passagesOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validatePassagesPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(passagesRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.passagesOutcome()==null||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.readinessOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>100)throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoArticlePassagesStoredEvaluator.SOURCE.equals(ref.source())||!ElmoArticlePassagesStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>100)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.passagesOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoArticlePassagesStoredEvaluator.SOURCE.equals(r.source())||ElmoArticlePassagesStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:100)||legacy.size()!=passagesLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(passagesPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentReadinessFamily(List<String> rules){return rules!=null&&rules.contains(ElmoAgentReadinessStoredEvaluator.RULE);}
    static boolean readinessRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision))&&ElmoAgentReadinessStoredEvaluator.RULE.equals(rule);}
    static List<String> readinessLegacyRules(List<String> rules){return rules.stream().filter(x->!ElmoAgentReadinessStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> readinessLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String readinessPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=readinessLegacyRules(rules);var legacy=readinessLegacySources(sources);
        if(currentTrafficFamily(old))return REVISION_V18;
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean readinessSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentReadinessFamily(rules)||selections==null||selections.isEmpty()||selections.size()>18||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V19.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=readinessLegacyRules(rules);var legacy=selections.stream().filter(x->!ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentTrafficFamily(old))return trafficSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> readinessPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!readinessSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=readinessLegacyRules(rules);var admitted=new HashSet<String>(ElmoAgentReadinessStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(readinessPriorRevision(rules,sources),old,readinessLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome readinessOutcome(String rule,ElmoAgentReadinessStoredEvaluator.Verified source){
        var outcome=ElmoAgentReadinessStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(ElmoAgentReadinessStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,null,outcome);
    }
    private static Plan readinessPriorPlan(Plan plan){
        var old=readinessLegacyRules(plan.ruleIds());var oldSources=readinessLegacySources(plan.sources());String prior=readinessPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateReadiness(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!readinessSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();ElmoAgentReadinessStoredEvaluator.Verified readiness=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(ElmoAgentReadinessStoredEvaluator.SOURCE.equals(ss.source())){
                readiness=d.elmoAgentReadiness();
                if(readiness==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||d.canonryTrafficEvents()!=null||!elmoAgentReadinessSnapshot(readiness.snapshot()).equals(ss))throw invalid();
                var ctx=readiness.context();
                var expected=new ElmoAgentReadinessStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOrigin());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.elmoAgentReadiness()!=null||ss.elmoAgentReadiness()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!readinessLegacyRules(plan.ruleIds()).isEmpty())evaluate(readinessPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=readiness;var result=plan.ruleIds().stream().map(id->readinessRule(plan.evaluatorRevision(),id)?readinessOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateReadinessPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(readinessRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.readinessOutcome()==null||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.trafficOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>100)throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!ElmoAgentReadinessStoredEvaluator.SOURCE.equals(ref.source())||!ElmoAgentReadinessStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>100)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.readinessOutcome()!=null||o.evidence().stream().anyMatch(r->ElmoAgentReadinessStoredEvaluator.SOURCE.equals(r.source())||ElmoAgentReadinessStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:100)||legacy.size()!=readinessLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(readinessPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentTrafficFamily(List<String> rules){return rules!=null&&rules.contains(CanonryTrafficEventsStoredEvaluator.RULE);}
    static boolean trafficRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision))&&CanonryTrafficEventsStoredEvaluator.RULE.equals(rule);}
    static List<String> trafficLegacyRules(List<String> rules){return rules.stream().filter(x->!CanonryTrafficEventsStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> trafficLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String trafficPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=trafficLegacyRules(rules);var legacy=trafficLegacySources(sources);
        if(currentHarFamily(old))return REVISION_V17;
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean trafficSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentTrafficFamily(rules)||selections==null||selections.isEmpty()||selections.size()>17||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V18.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=trafficLegacyRules(rules);var legacy=selections.stream().filter(x->!CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentHarFamily(old))return harSelectionsAllowed(old,legacy);
        if(legacy.stream().anyMatch(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> trafficPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!trafficSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=trafficLegacyRules(rules);var admitted=new HashSet<String>(CanonryTrafficEventsStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(trafficPriorRevision(rules,sources),old,trafficLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome trafficOutcome(String rule,CanonryTrafficEventsStoredEvaluator.Verified source){
        var outcome=CanonryTrafficEventsStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(CanonryTrafficEventsStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,null,outcome);
    }
    private static Plan trafficPriorPlan(Plan plan){
        var old=trafficLegacyRules(plan.ruleIds());var oldSources=trafficLegacySources(plan.sources());String prior=trafficPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateTraffic(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!trafficSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();CanonryTrafficEventsStoredEvaluator.Verified traffic=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(CanonryTrafficEventsStoredEvaluator.SOURCE.equals(ss.source())){
                traffic=d.canonryTrafficEvents();
                if(traffic==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||d.harImageResponse()!=null||!canonryTrafficEventsSnapshot(traffic.snapshot()).equals(ss))throw invalid();
                var ctx=traffic.context();
                var expected=new CanonryTrafficEventsStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOriginSha256());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.canonryTrafficEvents()!=null||ss.canonryTrafficEvents()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!trafficLegacyRules(plan.ruleIds()).isEmpty())evaluate(trafficPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=traffic;var result=plan.ruleIds().stream().map(id->trafficRule(plan.evaluatorRevision(),id)?trafficOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateTrafficPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(trafficRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.trafficOutcome()==null||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.harOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>100)throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!CanonryTrafficEventsStoredEvaluator.SOURCE.equals(ref.source())||!CanonryTrafficEventsStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>2000)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.trafficOutcome()!=null||o.evidence().stream().anyMatch(r->CanonryTrafficEventsStoredEvaluator.SOURCE.equals(r.source())||CanonryTrafficEventsStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:100)||legacy.size()!=trafficLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(trafficPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentHarFamily(List<String> rules){return rules!=null&&rules.contains(HarImageResponseStoredEvaluator.RULE);}
    static boolean harRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V17.equals(revision))&&HarImageResponseStoredEvaluator.RULE.equals(rule);}
    static List<String> harLegacyRules(List<String> rules){return rules.stream().filter(x->!HarImageResponseStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> harLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!HarImageResponseStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String harPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=harLegacyRules(rules);var legacy=harLegacySources(sources);
        if(currentDeliveryFamily(old))return REVISION_V16;
        String serp=currentSerpRevision(old);if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean harSelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentHarFamily(rules)||selections==null||selections.isEmpty()||selections.size()>16||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V17.contains(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=harLegacyRules(rules);var legacy=selections.stream().filter(x->!HarImageResponseStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty();
        if(legacy.isEmpty())return false;
        if(currentDeliveryFamily(old))return deliverySelectionsAllowed(old,legacy);
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(legacy.stream().anyMatch(x->SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())))return false;
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> harPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!harSelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=harLegacyRules(rules);var admitted=new HashSet<String>(HarImageResponseStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(harPriorRevision(rules,sources),old,harLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome harOutcome(String rule,HarImageResponseStoredEvaluator.Verified source){
        var outcome=HarImageResponseStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(HarImageResponseStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,null,outcome);
    }
    private static Plan harPriorPlan(Plan plan){
        var old=harLegacyRules(plan.ruleIds());var oldSources=harLegacySources(plan.sources());String prior=harPriorRevision(plan.ruleIds(),plan.sources());
        var admitted=planSupported(prior,old,oldSources);
        return new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
            prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
    }
    private List<Outcome> evaluateHar(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!harSelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();HarImageResponseStoredEvaluator.Verified har=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(HarImageResponseStoredEvaluator.SOURCE.equals(ss.source())){
                har=d.harImageResponse();
                if(har==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||d.lighthouseDelivery()!=null||!harImageResponseSnapshot(har.snapshot()).equals(ss))throw invalid();
                var ctx=har.context();
                var expected=new HarImageResponseStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOriginSha256());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.harImageResponse()!=null||ss.harImageResponse()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!harLegacyRules(plan.ruleIds()).isEmpty())evaluate(harPriorPlan(plan),List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        var verified=har;var result=plan.ruleIds().stream().map(id->harRule(plan.evaluatorRevision(),id)?harOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static void validateHarPartition(Plan plan,List<Outcome> outcomes){
        var legacy=new ArrayList<Outcome>();int count=0;boolean seen=false;
        var source=plan.sources().stream().filter(x->HarImageResponseStoredEvaluator.SOURCE.equals(x.source())).findFirst().orElse(null);
        for(var o:outcomes){
            if(harRule(plan.evaluatorRevision(),o.ruleId())){
                if(seen||o.harOutcome()==null||o.complete()||!"COMPLETED".equals(o.status())||!Set.of("PARTIAL","NO_DATA").contains(o.verdict())||
                    o.browserOutcome()!=null||o.canonryOutcome()!=null||o.serpOutcome()!=null||o.deliveryOutcome()!=null||o.witnessGroups()!=null||o.jointWitnessGroups()!=null||
                    o.matchedEvidenceCount()!=o.evidence().size()||o.omittedEvidenceCount()!=0||o.evidence().size()>100)throw invalid();
                seen=true;int last=0;
                for(var ref:o.evidence()){
                    if(source==null||!HarImageResponseStoredEvaluator.SOURCE.equals(ref.source())||!HarImageResponseStoredEvaluator.KIND.equals(ref.kind())||
                        !source.importId().equals(ref.importId())||ref.ordinal()==null||ref.ordinal()<=last||ref.ordinal()>2000)throw invalid();
                    last=ref.ordinal();count++;
                }
            }else{
                if(o.harOutcome()!=null||o.evidence().stream().anyMatch(r->HarImageResponseStoredEvaluator.SOURCE.equals(r.source())||HarImageResponseStoredEvaluator.KIND.equals(r.kind())))throw invalid();
                legacy.add(o);
            }
        }
        if(!seen||count>(source==null?0:100)||legacy.size()!=harLegacyRules(plan.ruleIds()).size())throw invalid();
        if(!legacy.isEmpty())validateV11Partition(harPriorPlan(plan),List.copyOf(legacy));
    }
    static boolean currentDeliveryFamily(List<String> rules){return rules!=null&&rules.contains(LighthouseDeliveryStoredEvaluator.RULE);}
    static boolean deliveryRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V17.equals(revision)||REVISION_V16.equals(revision))&&LighthouseDeliveryStoredEvaluator.RULE.equals(rule);}
    static List<String> deliveryLegacyRules(List<String> rules){return rules.stream().filter(x->!LighthouseDeliveryStoredEvaluator.RULE.equals(x)).toList();}
    static List<SourceSnapshot> deliveryLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String deliveryPriorRevision(List<String> rules,List<SourceSnapshot> sources){
        var old=deliveryLegacyRules(rules);var legacy=deliveryLegacySources(sources);String serp=currentSerpRevision(old);
        if(serp!=null)return serp;
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean deliverySelectionsAllowed(List<String> rules,List<SourceSelection> selections){
        if(!currentDeliveryFamily(rules)||selections==null||selections.isEmpty()||selections.size()>15||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V17.contains(x.source())||HarImageResponseStoredEvaluator.SOURCE.equals(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=deliveryLegacyRules(rules);var legacy=selections.stream().filter(x->!LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(old.isEmpty())return legacy.isEmpty(); // only explicit delivery source can support a delivery-only plan
        if(legacy.isEmpty())return false;
        String serp=currentSerpRevision(old);if(serp!=null)return serpSelectionsAllowed(serp,old,legacy);
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> deliveryPlanSupported(List<String> rules,List<SourceSnapshot> sources){
        if(!deliverySelectionsAllowed(rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=deliveryLegacyRules(rules);var admitted=new HashSet<String>(LighthouseDeliveryStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(deliveryPriorRevision(rules,sources),old,deliveryLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome deliveryOutcome(String rule,LighthouseDeliveryStoredEvaluator.Verified source){
        var outcome=LighthouseDeliveryStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(LighthouseDeliveryStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,null,outcome);
    }
    private List<Outcome> evaluateDelivery(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!deliverySelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var old=deliveryLegacyRules(plan.ruleIds());var oldSources=deliveryLegacySources(plan.sources());String prior=deliveryPriorRevision(plan.ruleIds(),plan.sources());
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();LighthouseDeliveryStoredEvaluator.Verified delivery=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(LighthouseDeliveryStoredEvaluator.SOURCE.equals(ss.source())){
                delivery=d.lighthouseDelivery();
                if(delivery==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||d.serpAdvanced()!=null||!lighthouseDeliverySnapshot(delivery.snapshot()).equals(ss))throw invalid();
                var ctx=delivery.context();
                var expected=new LighthouseDeliveryStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOriginSha256());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.lighthouseDelivery()!=null||ss.lighthouseDelivery()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!old.isEmpty()){
            var admitted=planSupported(prior,old,oldSources);
            var priorPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
                prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
            evaluate(priorPlan,List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        }
        var verified=delivery;var result=plan.ruleIds().stream().map(id->deliveryRule(plan.evaluatorRevision(),id)?deliveryOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    static boolean currentSerpFamily(List<String> rules){return rules!=null&&rules.stream().anyMatch(x->x!=null&&SerpAdvancedStoredEvaluator.SUPPORTED.contains(x));}
    static boolean serpRevision(String revision){return REVISION_V14.equals(revision)||REVISION_V15.equals(revision);}
    static String currentSerpRevision(List<String> rules){return rules!=null&&rules.contains("S-12")?REVISION_V15:currentSerpFamily(rules)?REVISION_V14:null;}
    static Set<String> serpFamily(String revision){return REVISION_V15.equals(revision)?SerpAdvancedStoredEvaluator.SUPPORTED_V15:REVISION_V14.equals(revision)?SerpAdvancedStoredEvaluator.SUPPORTED:Set.of();}
    static boolean serpRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V17.equals(revision)||REVISION_V16.equals(revision))?SerpAdvancedStoredEvaluator.SUPPORTED_V15.contains(rule):serpFamily(revision).contains(rule);}
    static boolean serpGroupRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V17.equals(revision)||REVISION_V16.equals(revision)||serpRevision(revision))&&SerpAdvancedStoredEvaluator.SUPPORTED.contains(rule);}
    static boolean serpPositionRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V17.equals(revision)||REVISION_V16.equals(revision)||REVISION_V15.equals(revision))&&"S-12".equals(rule);}
    static List<String> serpLegacyRules(List<String> rules){return serpLegacyRules(REVISION_V14,rules);}
    static List<String> serpLegacyRules(String revision,List<String> rules){return rules.stream().filter(x->!serpFamily(revision).contains(x)).toList();}
    static List<SourceSnapshot> serpLegacySources(List<SourceSnapshot> sources){return sources.stream().filter(x->!SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())).toList();}
    static String serpPriorRevision(List<String> rules,List<SourceSnapshot> sources){return serpPriorRevision(REVISION_V14,rules,sources);}
    static String serpPriorRevision(String revision,List<String> rules,List<SourceSnapshot> sources){
        var old=serpLegacyRules(revision,rules);var legacy=serpLegacySources(sources);
        return currentCanonryFamily(old)?REVISION_V13:canonryPriorRevision(old,legacy);
    }
    static boolean serpSelectionsAllowed(List<String> rules,List<SourceSelection> selections){return serpSelectionsAllowed(REVISION_V14,rules,selections);}
    static boolean serpSelectionsAllowed(String revision,List<String> rules,List<SourceSelection> selections){
        if(!serpRevision(revision)||!(REVISION_V15.equals(revision)?rules!=null&&rules.contains("S-12"):currentSerpFamily(rules))||selections==null||selections.isEmpty()||selections.size()>14||
            selections.stream().anyMatch(x->x==null||x.importId()==null||x.source()==null||!SOURCES_V17.contains(x.source())||HarImageResponseStoredEvaluator.SOURCE.equals(x.source())||LighthouseDeliveryStoredEvaluator.SOURCE.equals(x.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=serpLegacyRules(revision,rules);var legacy=selections.stream().filter(x->!SerpAdvancedStoredEvaluator.SOURCE.equals(x.source())).toList();
        if(legacy.isEmpty())return old.isEmpty();
        if(currentCanonryFamily(old))return canonrySelectionsAllowed(old,legacy);
        String browser=currentBrowserRevision(old);return browser!=null?browserSelectionsAllowed(browser,old,legacy):legacySelectionsAllowed(old,legacy);
    }
    static Set<String> serpPlanSupported(List<String> rules,List<SourceSnapshot> sources){return serpPlanSupported(REVISION_V14,rules,sources);}
    static Set<String> serpPlanSupported(String revision,List<String> rules,List<SourceSnapshot> sources){
        if(!serpSelectionsAllowed(revision,rules,sources.stream().map(x->new SourceSelection(x.source(),x.importId())).toList()))throw invalid();
        var old=serpLegacyRules(revision,rules);var admitted=new HashSet<String>(serpFamily(revision));
        if(!old.isEmpty())admitted.addAll(planSupported(serpPriorRevision(revision,rules,sources),old,serpLegacySources(sources)));
        return Set.copyOf(admitted);
    }
    static Outcome serpOutcome(String rule,SerpAdvancedStoredEvaluator.Verified source){return serpOutcome(REVISION_V14,rule,source);}
    static Outcome serpOutcome(String revision,String rule,SerpAdvancedStoredEvaluator.Verified source){
        if(!serpRule(revision,rule))throw invalid();
        var outcome=REVISION_V15.equals(revision)||REVISION_V16.equals(revision)||REVISION_V17.equals(revision)||REVISION_V18.equals(revision)||REVISION_V19.equals(revision)||REVISION_V20.equals(revision)||REVISION_V21.equals(revision)||REVISION_V22.equals(revision)||REVISION_V23.equals(revision)||REVISION_V24.equals(revision)||REVISION_V25.equals(revision)||(((corpusRevision(revision)||REVISION_V29.equals(revision)||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))?SerpAdvancedStoredEvaluator.evaluateV15(rule,source):SerpAdvancedStoredEvaluator.evaluate(rule,source);var refs=new ArrayList<EvidenceRef>();
        for(var ref:outcome.evidence()){if(source==null)throw invalid();refs.add(new EvidenceRef(SerpAdvancedStoredEvaluator.SOURCE,source.snapshot().importId(),ref.kind(),ref.ordinal()));}
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,null,outcome);
    }
    private List<Outcome> evaluateSerp(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!serpSelectionsAllowed(plan.evaluatorRevision(),plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var old=serpLegacyRules(plan.evaluatorRevision(),plan.ruleIds());var oldSources=serpLegacySources(plan.sources());String prior=serpPriorRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();SerpAdvancedStoredEvaluator.Verified serp=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(SerpAdvancedStoredEvaluator.SOURCE.equals(ss.source())){
                serp=d.serpAdvanced();
                if(serp==null||d.receipt()!=null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||d.canonryPageFinding()!=null||!serpAdvancedSnapshot(serp.snapshot()).equals(ss))throw invalid();
                var ctx=serp.context();
                var expected=new SerpAdvancedStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedOriginSha256(),ctx.declaredProjectHostSha256());
                if(!expected.equals(ctx))throw invalid();
            }else{
                if(d.serpAdvanced()!=null||ss.serpAdvanced()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!old.isEmpty()||!legacyData.isEmpty()){
            var admitted=planSupported(prior,old,oldSources);
            var priorPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                old,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
                prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
            evaluate(priorPlan,List.copyOf(legacyData)).forEach(x->original.put(x.ruleId(),x));
        }
        var verified=serp;var result=plan.ruleIds().stream().map(id->serpRule(plan.evaluatorRevision(),id)?serpOutcome(plan.evaluatorRevision(),id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    static boolean extendedRevision(String revision){return REVISION_V41.equals(revision)||REVISION_V40.equals(revision)||REVISION_V39.equals(revision)||REVISION_V38.equals(revision)||REVISION_V37.equals(revision)||REVISION_V36.equals(revision)||((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V17.equals(revision)||REVISION_V16.equals(revision)||serpRevision(revision)||REVISION_V13.equals(revision)||browserRevision(revision);}
    static boolean canonryRule(String revision,String rule){return (((((((corpusRevision(revision)||REVISION_V29.equals(revision))||REVISION_V28.equals(revision))||REVISION_V27.equals(revision))||REVISION_V26.equals(revision))||REVISION_V25.equals(revision))||REVISION_V24.equals(revision))||REVISION_V23.equals(revision)||REVISION_V22.equals(revision)||REVISION_V21.equals(revision)||REVISION_V20.equals(revision)||REVISION_V19.equals(revision)||REVISION_V18.equals(revision)||REVISION_V13.equals(revision)||REVISION_V17.equals(revision)||REVISION_V16.equals(revision)||serpRevision(revision))&&CanonryPageFindingStoredEvaluator.SUPPORTED.contains(rule);}
    static boolean currentCanonryFamily(List<String> rules){return rules!=null&&rules.stream().anyMatch(x->x!=null&&CanonryPageFindingStoredEvaluator.SUPPORTED.contains(x));}
    static List<String> canonryLegacyRules(List<String> rules){return rules.stream().filter(x->!CanonryPageFindingStoredEvaluator.SUPPORTED.contains(x)).toList();}
    static String effectiveBrowserRevision(String revision,List<String> rules){
        if(REVISION_V41.equals(revision))return currentBrowserRevision(n08LegacyRules(rules));
        if(REVISION_V40.equals(revision))return currentBrowserRevision(n12LegacyRules(rules));
        if(REVISION_V39.equals(revision))return currentBrowserRevision(httpComparisonLegacyRules(rules));
        if(REVISION_V38.equals(revision))return currentBrowserRevision(n09LegacyRules(rules));
        if(REVISION_V37.equals(revision))return currentBrowserRevision(lighthouseReportLegacyRules(rules));
        if(REVISION_V36.equals(revision))return currentBrowserRevision(crawlLegacyRules(rules));
        if(REVISION_V35.equals(revision))return currentBrowserRevision(f09LegacyRules(rules));
        if(REVISION_V34.equals(revision))return currentBrowserRevision(aiPageLegacyRules(rules));
        if(REVISION_V33.equals(revision))return effectiveBrowserRevision(REVISION_V32,featureLegacyRules(rules));
        if(REVISION_V32.equals(revision))return effectiveBrowserRevision(REVISION_V31,rankLegacyRules(rules));
        if(REVISION_V31.equals(revision))return effectiveBrowserRevision(REVISION_V30,hostLegacyRules(rules));
        if(REVISION_V30.equals(revision))return effectiveBrowserRevision(REVISION_V29,overlapLegacyRules(rules));
        if(REVISION_V29.equals(revision))return effectiveBrowserRevision(REVISION_V28,collectionLegacyRules(rules));
        if(REVISION_V28.equals(revision))return effectiveBrowserRevision(REVISION_V27,pricingLegacyRules(rules));
        if(REVISION_V27.equals(revision))return effectiveBrowserRevision(REVISION_V26,reachabilityLegacyRules(rules));
        if(REVISION_V26.equals(revision))return effectiveBrowserRevision(REVISION_V25,sameasLegacyRules(rules));
        if(REVISION_V25.equals(revision))return effectiveBrowserRevision(REVISION_V24,freshnessLegacyRules(rules));
        if(REVISION_V24.equals(revision))return effectiveBrowserRevision(REVISION_V23,lastmodLegacyRules(rules));
        if(REVISION_V23.equals(revision))return effectiveBrowserRevision(REVISION_V22,journeyLegacyRules(rules));
        if(REVISION_V22.equals(revision))return effectiveBrowserRevision(REVISION_V21,manifestLegacyRules(rules));
        if(REVISION_V21.equals(revision))return effectiveBrowserRevision(REVISION_V20,videoLegacyRules(rules));
        if(REVISION_V20.equals(revision))return effectiveBrowserRevision(REVISION_V19,passagesLegacyRules(rules));
        if(REVISION_V19.equals(revision))return effectiveBrowserRevision(REVISION_V18,readinessLegacyRules(rules));
        if(REVISION_V18.equals(revision))return effectiveBrowserRevision(REVISION_V17,trafficLegacyRules(rules));
        if(REVISION_V17.equals(revision))return currentBrowserRevision(canonryLegacyRules(serpLegacyRules(REVISION_V15,deliveryLegacyRules(harLegacyRules(rules)))));
        if(REVISION_V16.equals(revision))return currentBrowserRevision(canonryLegacyRules(serpLegacyRules(REVISION_V15,deliveryLegacyRules(rules))));
        if(serpRevision(revision))return currentBrowserRevision(canonryLegacyRules(serpLegacyRules(revision,rules)));
        if(REVISION_V13.equals(revision))return currentBrowserRevision(canonryLegacyRules(rules));
        return browserRevision(revision)?revision:null;
    }
    static boolean browserRuleForPlan(String revision,List<String> rules,String rule){
        return browserRule(effectiveBrowserRevision(revision,rules),rule);
    }
    static String canonryPriorRevision(List<String> selected,List<SourceSnapshot> sources){
        var old=canonryLegacyRules(selected);String browser=currentBrowserRevision(old);if(browser!=null)return browser;
        if(sources.stream().anyMatch(s->BrowserComparisonStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        if(old.contains(ElmoLeaderStoredEvaluator.RULE))return REVISION_V10;
        if(old.contains(Ga4AiReferralStoredEvaluator.SUPPORTED_RULE))return REVISION_V9;
        if(sources.stream().anyMatch(s->Ga4AiReferralStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        if(old.stream().anyMatch(LighthouseStoredEvaluator.SUPPORTED::contains))return REVISION_V8;
        if(sources.stream().anyMatch(s->LighthouseStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        if(old.stream().anyMatch(GscJointStoredEvaluator.SUPPORTED::contains))return REVISION_V7;
        if(sources.stream().anyMatch(s->GscJointStoredEvaluator.SOURCE.equals(s.source())))throw invalid();
        return old.stream().anyMatch(CanonryWitnessEvaluator.SUPPORTED::contains)?REVISION_V6:effectiveLegacyRevision(old,sources);
    }
    static boolean canonrySelectionsAllowed(List<String> chosen,List<SourceSelection> selections){
        if(!currentCanonryFamily(chosen)||selections==null||selections.isEmpty()||selections.size()>13||
            selections.stream().anyMatch(s->s==null||s.importId()==null||s.source()==null||!SOURCES_V17.contains(s.source())||HarImageResponseStoredEvaluator.SOURCE.equals(s.source())||SerpAdvancedStoredEvaluator.SOURCE.equals(s.source())||LighthouseDeliveryStoredEvaluator.SOURCE.equals(s.source()))||
            selections.stream().map(SourceSelection::source).distinct().count()!=selections.size()||
            selections.stream().map(SourceSelection::importId).distinct().count()!=selections.size())return false;
        var old=canonryLegacyRules(chosen);String browser=currentBrowserRevision(old);
        return browser!=null?browserSelectionsAllowed(browser,old,selections):legacySelectionsAllowed(old,selections);
    }
    static Set<String> canonryPlanSupported(List<String> selected,List<SourceSnapshot> sources){
        if(!canonrySelectionsAllowed(selected,sources.stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var old=canonryLegacyRules(selected);var admitted=new HashSet<String>(CanonryPageFindingStoredEvaluator.SUPPORTED);
        if(!old.isEmpty())admitted.addAll(planSupported(canonryPriorRevision(selected,sources),old,sources));return Set.copyOf(admitted);
    }
    static Outcome canonryOutcome(String rule,CanonryPageFindingStoredEvaluator.Verified source){
        var outcome=CanonryPageFindingStoredEvaluator.evaluate(rule,source);
        var refs=new ArrayList<EvidenceRef>();for(var ref:outcome.evidence()){
            if(source==null)throw invalid();refs.add(new EvidenceRef("CANONRY",source.snapshot().importId(),ref.kind(),ref.ordinal()));
        }
        return new Outcome(rule,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,
            outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount(),null,null,null,outcome);
    }
    private List<Outcome> evaluateCanonryFindings(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||!canonrySelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        var old=canonryLegacyRules(plan.ruleIds());String prior=canonryPriorRevision(plan.ruleIds(),plan.sources());
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(elmoLeaderRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.elmoLeaderPolicy()!=null)||
            jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();CanonryPageFindingStoredEvaluator.Verified canonry=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if("CANONRY".equals(ss.source())){
                canonry=d.canonryPageFinding();
                if(canonry==null||d.receipt()==null||d.workspaceId()==null||d.joint()!=null||d.lighthouse()!=null||d.ga4AiReferral()!=null||d.browserComparison()!=null||!canonryFindingSnapshot(canonry.snapshot()).equals(ss))throw invalid();
                var ctx=canonry.context();
                var expected=new CanonryPageFindingStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),ss.importId(),plan.createdAt(),plan.maxAgeDays(),ctx.expectedDomain());
                if(!expected.equals(ctx)||!canonryRawEquals(canonry,d.receipt()))throw invalid();
                // Old Canonry paths use the same immutable receipt and reference slots, not a second source.
                legacyData.add(new SourceData(ss,d.receipt(),d.workspaceId()));
            }else{
                if(d.canonryPageFinding()!=null)throw invalid();legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!old.isEmpty()||!legacyData.isEmpty()){
            var admitted=planSupported(prior,old,plan.sources());
            var legacyPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                old,plan.sources(),plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
                prior,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies(),plan.elmoLeaderPolicy());
            evaluate(legacyPlan,List.copyOf(legacyData)).forEach(o->original.put(o.ruleId(),o));
        }
        var verified=canonry;
        var result=plan.ruleIds().stream().map(id->canonryRule(plan.evaluatorRevision(),id)?canonryOutcome(id,verified):Objects.requireNonNull(original.get(id))).toList();
        validateV11Partition(plan,result);return result;
    }
    private static boolean canonryRawEquals(CanonryPageFindingStoredEvaluator.Verified verified,JsonNode raw){
        try{return verified.receipt().equals(GRAPH_JSON.treeToValue(raw,ru.adops.app.connector.canonry.CanonryConnector.Receipt.class));}
        catch(Exception e){return false;}
    }
    private List<Outcome> evaluateV10(Plan plan,List<SourceData> receipts){
        if(plan.elmoLeaderPolicy()==null||!v10SelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList())||plan.sources().size()!=receipts.size())throw invalid();
        var old=v10LegacyRules(plan.ruleIds());var effective=v10LegacyRevision(plan.ruleIds(),plan.sources());
        var graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources())!=(plan.jointPolicies()!=null)||
            !REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||!REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var seen=new HashSet<String>();SourceData elmo=null;
        for(var d:receipts){if(!plan.sources().contains(d.source())||!seen.add(d.source().source())||!plan.configVersionId().equals(d.source().configVersionId()))throw invalid();
            if(ElmoLeaderStoredEvaluator.SOURCE.equals(d.source().source()))elmo=d;}
        var witness=ElmoLeaderStoredEvaluator.evaluate(plan,elmo);
        var results=new HashMap<String,Outcome>();
        if(!old.isEmpty()){
            var admitted=planSupported(effective,old,plan.sources());
            var prior=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                old,plan.sources(),plan.maxAgeDays(),plan.importantUrlSha256(),old.stream().filter(admitted::contains).toList(),old.stream().filter(x->!admitted.contains(x)).toList(),
                effective,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies());
            evaluate(prior,receipts).forEach(x->results.put(x.ruleId(),x));
        }
        results.put(ElmoLeaderStoredEvaluator.RULE,witness);
        var out=plan.ruleIds().stream().map(id->Objects.requireNonNull(results.get(id))).toList();
        if(out.stream().flatMap(o->o.evidence().stream()).distinct().count()>(REVISION_V9.equals(effective)?3600:3500))throw invalid();
        return out;
    }
    private List<Outcome> evaluateV9(Plan plan,List<SourceData> receipts){
        var oldRules=v9LegacyRules(plan.ruleIds());var oldSources=v9LegacySources(plan.sources());
        if(plan.sources().size()!=receipts.size()||!v9SelectionsAllowed(plan.ruleIds(),plan.sources().stream().map(s->new SourceSelection(s.source(),s.importId())).toList()))throw invalid();
        String effective=v9LegacyRevision(plan.ruleIds(),plan.sources());
        String graph=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        boolean joint=jointRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        if(joint!=(plan.jointPolicies()!=null)||!REVISION_V5.equals(graph)&&!REVISION_V6.equals(graph)&&!plan.graphPolicies().isEmpty()||
            !REVISION_V6.equals(graph)&&!plan.witnessPolicies().isEmpty())throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();Ga4AiReferralStoredEvaluator.Verified ga4=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(Ga4AiReferralStoredEvaluator.SOURCE.equals(ss.source())){
                ga4=d.ga4AiReferral();
                if(ga4==null||d.receipt()!=null||d.joint()!=null||d.lighthouse()!=null||d.workspaceId()==null||!ga4AiReferralSnapshot(ga4.snapshot()).equals(ss))
                    throw new StoredImportRepository.Problem(500,"INVALID_STORED_SOURCE");
                var ctx=ga4.context();
                var expected=new Ga4AiReferralStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ctx.expectedOrigin(),plan.createdAt(),plan.maxAgeDays(),ss.importId());
                if(!expected.equals(ctx))throw new StoredImportRepository.Problem(500,"INVALID_STORED_SOURCE");
            }else{
                if(d.ga4AiReferral()!=null||ss.ga4AiReferral()!=null)throw new StoredImportRepository.Problem(500,"INVALID_STORED_SOURCE");
                legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!oldRules.isEmpty()){
            var admitted=planSupported(effective,oldRules,oldSources);
            var prior=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                oldRules,oldSources,plan.maxAgeDays(),plan.importantUrlSha256(),oldRules.stream().filter(admitted::contains).toList(),
                oldRules.stream().filter(x->!admitted.contains(x)).toList(),effective,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies());
            // Only the outer V9 plan requires at least one source; a residual selected LH rule may legitimately see none.
            (REVISION_V8.equals(effective)?evaluateV8(prior,List.copyOf(legacyData),true):evaluate(prior,List.copyOf(legacyData))).forEach(o->original.put(o.ruleId(),o));
        }
        var result=new ArrayList<Outcome>();
        for(String id:plan.ruleIds()){
            if(!Ga4AiReferralStoredEvaluator.SUPPORTED_RULE.equals(id)){result.add(Objects.requireNonNull(original.get(id)));continue;}
            var outcome=Ga4AiReferralStoredEvaluator.evaluate(id,ga4);
            var refs=new ArrayList<EvidenceRef>();
            for(var ref:outcome.evidence()){
                if(ga4==null)throw invalid();
                refs.add(new EvidenceRef(Ga4AiReferralStoredEvaluator.SOURCE,ga4.snapshot().importId(),ref.kind(),ref.ordinal()));
            }
            result.add(new Outcome(id,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,outcome.matchedEvidenceCount(),outcome.omittedEvidenceCount()));
        }
        return List.copyOf(result);
    }
    private List<Outcome> evaluateV8(Plan plan,List<SourceData> receipts,boolean nestedV9){
        if(!nestedV9&&plan.sources().isEmpty()||plan.sources().size()!=receipts.size()||receipts.size()>11||
            plan.ruleIds().stream().noneMatch(LighthouseStoredEvaluator.SUPPORTED::contains))throw invalid();
        var legacyRules=v8LegacyRules(plan.ruleIds());var legacySources=v8LegacySources(plan.sources());
        String legacy=v8LegacyRevision(plan.ruleIds(),plan.sources());
        var graphRevision=graphRevision(plan.evaluatorRevision(),plan.ruleIds(),plan.sources());
        boolean joint=REVISION_V7.equals(legacy);
        if(joint!=(plan.jointPolicies()!=null)||!REVISION_V5.equals(graphRevision)&&!REVISION_V6.equals(graphRevision)&&!plan.graphPolicies().isEmpty()||
            !REVISION_V6.equals(graphRevision)&&!plan.witnessPolicies().isEmpty())throw invalid();
        int cap=switch(legacy){case REVISION_V7->10;case REVISION_V6,REVISION_V5->9;case REVISION_V4,REVISION_V3->8;case REVISION_V2->5;case REVISION->4;default->throw invalid();};
        if(legacySources.size()>cap)throw invalid();
        if(joint){
            var old=v7LegacyRevision(legacyRules,legacySources);
            int oldCap=switch(old){case REVISION_V6,REVISION_V5->9;case REVISION_V4,REVISION_V3->8;case REVISION_V2->5;case REVISION->4;default->throw invalid();};
            if(legacySources.stream().filter(x->!GscJointStoredEvaluator.SOURCE.equals(x.source())).count()>oldCap)throw invalid();
        }
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();LighthouseStoredEvaluator.Verified lighthouse=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(LighthouseStoredEvaluator.SOURCE.equals(ss.source())){
                lighthouse=d.lighthouse();
                if(lighthouse==null||d.receipt()!=null||d.joint()!=null||d.workspaceId()==null||!lighthouseSnapshot(lighthouse.snapshot()).equals(ss))throw invalid();
                var expected=new LighthouseStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.expectedDomain(),plan.createdAt(),plan.maxAgeDays(),ss.importId());
                if(!expected.equals(lighthouse.context()))throw invalid();
            }else{
                if(d.lighthouse()!=null||ss.lighthouse()!=null||d.joint()!=null&&!GscJointStoredEvaluator.SOURCE.equals(ss.source()))throw invalid();
                legacyData.add(d);
            }
        }
        var original=new HashMap<String,Outcome>();
        if(!legacyRules.isEmpty()){
            var admitted=joint?v7PlanSupported(legacyRules,legacySources):REVISION_V6.equals(legacy)?v6PlanSupported(legacyRules,legacySources):legacySupported(legacy);
            var prior=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                legacyRules,legacySources,plan.maxAgeDays(),plan.importantUrlSha256(),legacyRules.stream().filter(admitted::contains).toList(),
                legacyRules.stream().filter(x->!admitted.contains(x)).toList(),legacy,plan.graphPolicies(),plan.witnessPolicies(),plan.jointPolicies());
            evaluate(prior,List.copyOf(legacyData)).forEach(o->original.put(o.ruleId(),o));
        }
        var result=new ArrayList<Outcome>();
        for(String id:plan.ruleIds()){
            if(!LighthouseStoredEvaluator.SUPPORTED.contains(id)){result.add(Objects.requireNonNull(original.get(id)));continue;}
            var outcome=LighthouseStoredEvaluator.evaluate(id,lighthouse);
            var refs=new ArrayList<EvidenceRef>();
            for(var ref:outcome.evidence()){
                if(lighthouse==null)throw invalid();
                refs.add(new EvidenceRef(LighthouseStoredEvaluator.SOURCE,lighthouse.snapshot().importId(),ref.kind(),ref.ordinal()));
            }
            result.add(new Outcome(id,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,outcome.matchedEvidenceCount(),0));
        }
        return List.copyOf(result);
    }
    private List<Outcome> evaluateV7(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||receipts.size()>10||plan.jointPolicies()==null||
            plan.ruleIds().stream().noneMatch(GscJointStoredEvaluator.SUPPORTED::contains))throw invalid();
        var names=new HashSet<String>();var legacyData=new ArrayList<SourceData>();GscJointStoredEvaluator.Verified joint=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(GscJointStoredEvaluator.SOURCE.equals(ss.source())){
                joint=d.joint();if(joint==null||d.receipt()!=null||d.workspaceId()==null||!jointSnapshot(joint.snapshot()).equals(ss))throw invalid();
                var expected=new GscJointStoredEvaluator.Context(d.workspaceId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),ss.expectedDomain(),plan.createdAt(),plan.maxAgeDays(),ss.importId());
                if(!expected.equals(joint.context()))throw invalid();
            }else{
                if(d.joint()!=null)throw invalid();legacyData.add(d);
            }
        }
        var policies=new TreeMap<String,GscJointStoredEvaluator.Policy>();
        for(var policy:GscJointStoredEvaluator.canonicalPolicies(plan.ruleIds(),plan.jointPolicies(),joint))policies.put(policy.ruleId(),policy);
        var legacyRules=plan.ruleIds().stream().filter(id->!GscJointStoredEvaluator.SUPPORTED.contains(id)).toList();
        var legacySources=plan.sources().stream().filter(x->!GscJointStoredEvaluator.SOURCE.equals(x.source())).toList();
        String legacy=v7LegacyRevision(plan.ruleIds(),plan.sources());
        Set<String> admitted=REVISION_V6.equals(legacy)?v6PlanSupported(legacyRules,legacySources):legacySupported(legacy);
        var original=new HashMap<String,Outcome>();
        if(!legacyRules.isEmpty()){
            var oldPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                legacyRules,legacySources,plan.maxAgeDays(),plan.importantUrlSha256(),legacyRules.stream().filter(admitted::contains).toList(),
                legacyRules.stream().filter(id->!admitted.contains(id)).toList(),legacy,plan.graphPolicies(),plan.witnessPolicies());
            evaluate(oldPlan,List.copyOf(legacyData)).forEach(o->original.put(o.ruleId(),o));
        }
        var result=new ArrayList<Outcome>();
        for(String id:plan.ruleIds()){
            if(!GscJointStoredEvaluator.SUPPORTED.contains(id)){result.add(Objects.requireNonNull(original.get(id)));continue;}
            var outcome=GscJointStoredEvaluator.evaluate(id,policies.get(id),joint);
            var refs=new ArrayList<EvidenceRef>();
            for(var ref:outcome.evidence()){
                if(joint==null)throw invalid();refs.add(new EvidenceRef(GscJointStoredEvaluator.SOURCE,joint.snapshot().importId(),ref.kind(),ref.ordinal()));
            }
            result.add(new Outcome(id,"COMPLETED",outcome.verdict(),false,outcome.reasonCodes(),outcome.missingSources(),refs,outcome.matchedEvidenceCount(),0,null,outcome.jointWitnessGroups()));
        }
        return List.copyOf(result);
    }
    private List<Outcome> evaluateV6(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||receipts.size()>9||plan.ruleIds().stream().noneMatch(CanonryWitnessEvaluator.SUPPORTED::contains))throw invalid();
        var names=new HashSet<String>();SourceData graph=null;
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(GRAPH_SOURCE.equals(ss.source()))graph=d;
        }
        var policies=new TreeMap<String,CanonryWitnessEvaluator.Policy>();
        for(var p:plan.witnessPolicies())if(p==null||!plan.ruleIds().contains(p.ruleId())||policies.put(p.ruleId(),p)!=null)throw invalid();
        // Preserve the exact old evaluator for the old subset, including V5's special missing-source behavior
        // only if that subset independently selected V5 (explicit graph source or old graph rule).
        var legacyRules=plan.ruleIds().stream().filter(id->!CanonryWitnessEvaluator.SUPPORTED.contains(id)).toList();
        var original=new HashMap<String,Outcome>();
        if(!legacyRules.isEmpty()){

            String revision=effectiveLegacyRevision(legacyRules,plan.sources());
            Set<String> admitted=legacySupported(revision);
            var legacyPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
                legacyRules,plan.sources(),plan.maxAgeDays(),plan.importantUrlSha256(),legacyRules.stream().filter(admitted::contains).toList(),
                legacyRules.stream().filter(x->!admitted.contains(x)).toList(),revision,plan.graphPolicies());
            evaluate(legacyPlan,receipts).forEach(o->original.put(o.ruleId(),o));
        }
        // Only the real immutable S3i source row supplied by the repository can become a positive witness.
        // Null eligibility represents absent/stale/incompatible/unverified source, not a negative site fact.
        ru.adops.app.connector.canonry.CanonryGraphConnector.Receipt receipt=null;CanonryGraphEvaluator.Selection selection=null;
        if(graph!=null){
            var ss=graph.source();
            if(ss.sourceTrust()==null&&graph.workspaceId()!=null&&"FRESH".equals(ss.freshness())&&"SELECTED_RUN_CREATED_AT".equals(ss.ageBasis())&&ss.observationAt()!=null&&
                "v7.200.0".equals(ss.sourceVersion())&&"canonry-stored-graph-v1".equals(ss.normalizerRevision())&&ss.bindingRevision()!=null&&ss.bindingRevision().matches("[0-9a-f]{64}")&&
                ss.normalizedSha256()!=null&&ss.normalizedSha256().matches("[0-9a-f]{64}")){
                try{
                    var decoded=GRAPH_JSON.treeToValue(graph.receipt(),ru.adops.app.connector.canonry.CanonryGraphConnector.Receipt.class);
                    if(decoded!=null&&Objects.equals(ss.observationAt(),decoded.observedAt())&&ss.importedAt()!=null&&decoded.fetchedAt()!=null&&
                        !decoded.fetchedAt().isAfter(ss.importedAt())&&!ss.importedAt().isAfter(plan.createdAt())){
                        selection=new CanonryGraphEvaluator.Selection(graph.workspaceId(),plan.projectId(),plan.configVersionId(),ss.importId(),ss.normalizedSha256(),plan.createdAt(),plan.maxAgeDays());receipt=decoded;
                    }
                }catch(com.fasterxml.jackson.core.JsonProcessingException|IllegalArgumentException incompatible){/* no observation */}
            }
        }
        var result=new ArrayList<Outcome>();
        for(String id:plan.ruleIds()){
            if(!CanonryWitnessEvaluator.SUPPORTED.contains(id)){result.add(Objects.requireNonNull(original.get(id)));continue;}
            var o=CanonryWitnessEvaluator.evaluate(id,policies.get(id),selection,receipt);var refs=new ArrayList<EvidenceRef>();
            for(var ref:o.evidence()){
                if(graph==null)throw invalid();refs.add(new EvidenceRef(GRAPH_SOURCE,graph.source().importId(),ref.kind(),ref.ordinal()));
            }
            result.add(new Outcome(id,"COMPLETED",o.verdict(),false,o.reasonCodes(),o.missingSources(),refs,o.matchedEvidenceCount(),0,o.witnessGroups()));
        }
        return List.copyOf(result);
    }
    private List<Outcome> evaluateV5(Plan plan,List<SourceData> receipts){
        if(plan.sources().size()!=receipts.size()||receipts.size()>9||plan.graphPolicies()==null)throw invalid();
        var names=new HashSet<String>();SourceData graph=null;var legacyData=new ArrayList<SourceData>();
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||!names.add(ss.source())||!plan.configVersionId().equals(ss.configVersionId()))throw invalid();
            if(GRAPH_SOURCE.equals(ss.source()))graph=d;else legacyData.add(d);
        }
        if(graph==null&&plan.ruleIds().stream().noneMatch(CanonryGraphEvaluator.SUPPORTED::contains))throw invalid();
        var policies=new TreeMap<String,CanonryGraphEvaluator.Policy>();
        for(var p:plan.graphPolicies()){
            if(p==null||!plan.ruleIds().contains(p.ruleId())||policies.put(p.ruleId(),p)!=null)throw invalid();
        }
        // Graph evidence is intentionally never fed into old rules. Reuse historical
        // algorithm on exactly the old source-set, plus v4's known missing-source behavior.
        var legacyRules=plan.ruleIds().stream().filter(id->!CanonryGraphEvaluator.SUPPORTED.contains(id)).toList();
        var legacySources=plan.sources().stream().filter(x->!GRAPH_SOURCE.equals(x.source())).toList();
        String legacy=legacyRules.stream().anyMatch(NEW_RULES::contains)?REVISION_V4:
            legacySources.stream().anyMatch(x->NEW_SOURCES.contains(x.source()))?REVISION_V3:
            legacySources.stream().anyMatch(x->"GSC_PAGE_CSV".equals(x.source()))?REVISION_V2:REVISION;
        var legacyPlan=new Plan(plan.planId(),plan.projectId(),plan.configVersionId(),plan.catalogVersionId(),plan.planHash(),plan.createdAt(),plan.expiresAt(),
            legacyRules,legacySources,plan.maxAgeDays(),plan.importantUrlSha256(),plan.supportedRuleIds(),plan.unsupportedRuleIds(),legacy);
        var original=new HashMap<String,Outcome>();
        evaluate(legacyPlan,List.copyOf(legacyData)).forEach(o->original.put(o.ruleId(),o));
        ru.adops.app.connector.canonry.CanonryGraphConnector.Receipt receipt=null;CanonryGraphEvaluator.Selection selection=null;
        if(graph!=null){
            var ss=graph.source();
            // The repository owns the durable source digest and current binding checks.
            // No public receipt or raw provider response enters this pure evaluator.
            if(ss.sourceTrust()!=null||graph.workspaceId()==null)throw invalid();
            if("FRESH".equals(ss.freshness())&&"SELECTED_RUN_CREATED_AT".equals(ss.ageBasis())&&ss.observationAt()!=null&&
                "v7.200.0".equals(ss.sourceVersion())&&"canonry-stored-graph-v1".equals(ss.normalizerRevision())){
                try{receipt=GRAPH_JSON.treeToValue(graph.receipt(),ru.adops.app.connector.canonry.CanonryGraphConnector.Receipt.class);}
                catch(com.fasterxml.jackson.core.JsonProcessingException e){throw invalid();}
                if(receipt==null||!Objects.equals(ss.observationAt(),receipt.observedAt())||ss.importedAt()==null||
                    receipt.fetchedAt()==null||receipt.fetchedAt().isAfter(ss.importedAt())||ss.importedAt().isAfter(plan.createdAt()))throw invalid();
                selection=new CanonryGraphEvaluator.Selection(graph.workspaceId(),plan.projectId(),plan.configVersionId(),ss.importId(),ss.normalizedSha256(),plan.createdAt(),plan.maxAgeDays());
            }
        }
        var result=new ArrayList<Outcome>();
        for(String id:plan.ruleIds()){
            if(CanonryGraphEvaluator.SUPPORTED.contains(id)){
                var o=CanonryGraphEvaluator.evaluate(id,policies.get(id),selection,receipt);
                var refs=new ArrayList<EvidenceRef>();for(var ref:o.evidence()){
                    if(graph==null)throw invalid();refs.add(new EvidenceRef(GRAPH_SOURCE,graph.source().importId(),ref.kind(),ref.ordinal()));
                }
                result.add(new Outcome(id,"COMPLETED",o.verdict(),false,o.reasonCodes(),o.missingSources(),refs,o.matchedEvidenceCount(),0));continue;
            }
            var o=Objects.requireNonNull(original.get(id));
            if(o.status().equals("SKIPPED")){
                if(id.equals("N-07"))o=queryOutcome(null);
                else if(id.equals("N-11"))o=landingOutcome(null,null);
                else if(id.equals("M-X7")){var missing=new ArrayList<>(manualMissing(id));missing.add("FRESH_COMPATIBLE_IMPORT");
                    o=outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),missing,List.of(),List.of());}
            }
            result.add(o);
        }
        return List.copyOf(result);
    }
    private static void addCategory(Map<String,TreeSet<EvidenceRef>> categories,String reason,EvidenceRef ref){
        categories.computeIfAbsent(reason,k->new TreeSet<>(ORDER)).add(ref);
    }
    private static boolean positiveIntegral(JsonNode n){return n.isIntegralNumber()&&n.canConvertToLong()&&n.longValue()>0;}
    private static boolean actualText(JsonNode o){
        return o.path("answerState").asText().equals("TEXT_RETAINED")&&positiveIntegral(o.path("answerChars"))&&o.path("answerSha256").isTextual()&&o.path("answerSha256").asText().matches("[a-f0-9]{64}");
    }
    private static boolean cited(JsonNode o){return o.path("citations").isArray()&&!o.path("citations").isEmpty();}
    private static boolean assessed(JsonNode o){var a=o.path("brandAssessment");return actualText(o)&&o.path("judgeState").asText().equals("RETAINED_EXPERIMENTAL")&&
        a.isObject()&&a.path("mentioned").isBoolean()&&a.path("mentioned").booleanValue()&&Set.of("POSITIVE","NEUTRAL","NEGATIVE","MIXED").contains(a.path("sentiment").asText());}
    private static final Set<String> ELMO_PROVIDERS=Set.of("searchapi","olostep","brightdata","oxylabs","cloro","openai-api","anthropic-api","mistral-api","gemini-api","zai-api","dataforseo","openrouter");
    private static Outcome providerCandidate(String id,Map<String,Source> sources,Set<String> important){
        var categories=new TreeMap<String,TreeSet<EvidenceRef>>();
        var crawl=sources.get("CRAWLSEO");var canonry=sources.get("CANONRY");var open=sources.get("OPENSEO");var elmo=sources.get("ELMO");
        switch(id){
            case "M-12"->{
                if(canonry!=null){int ordinal=0;for(var p:arr(canonry.receipt(),"pages")){ordinal++;
                    if(bool(p,"sameDomain")&&Objects.equals(intOrNull(p,"httpStatus"),200)&&Boolean.FALSE.equals(boolOrNull(p,"canonicalSameUrl")))
                        addCategory(categories,"RETAINED_CANONICAL_DIFFERS",ref(canonry.snapshot(),"PAGE",ordinal));}}
                if(crawl!=null)for(var i:crawl.issues())if(i.sameDomain()&&i.type().equals("MISSING_CANONICAL"))addCategory(categories,"PROVIDER_CANONICAL_MISSING",i.ref());
            }
            case "M-16"->{
                if(crawl!=null)for(var i:crawl.issues())if(i.sameDomain()&&i.type().equals("SLOW_PAGE"))addCategory(categories,"PROVIDER_SLOW_PAGE_CANDIDATE",i.ref());
                if(open!=null){int ordinal=0;for(var p:arr(open.receipt(),"pages")){ordinal++;
                    if(bool(p,"sameDomain")&&Objects.equals(intOrNull(p,"statusCode"),200)&&"OK".equals(str(p,"fetchClass"))&&positiveIntegral(p.path("responseTimeMs")))
                        addCategory(categories,"RETAINED_HTTP_RESPONSE_TIME",ref(open.snapshot(),"PAGE",ordinal));}}
            }
            case "M-X2"->{if(open!=null)for(var p:open.pages())if(p.sameDomain()&&p.loaded()&&!p.indexable()&&important.contains(p.sha()))
                addCategory(categories,"IMPORTANT_URL_TECHNICAL_INDEXABILITY_CANDIDATE",p.ref());}
            case "F-03"->{if(crawl!=null)for(var i:crawl.issues())if(i.sameDomain()){
                if(i.type().equals("MISSING_SCHEMA"))addCategory(categories,"PROVIDER_SCHEMA_CANDIDATE",i.ref());
                if(Set.of("LLMS_TXT_INVALID","LLMS_TXT_INCOMPLETE","LLMS_FULL_DUPLICATE").contains(i.type()))addCategory(categories,"PROVIDER_LLMS_CANDIDATE",i.ref());
            }}
            default->{
                if(elmo!=null){var o=obj(elmo.receipt(),"observation");boolean text=actualText(o),sentiment=assessed(o);
                    String reason=switch(id){
                        case "M-V3"->text&&cited(o)?"RETAINED_CITATION_OBSERVATION":null;
                        case "M-V4"->sentiment?"EXPERIMENTAL_SENTIMENT_OBSERVATION":null;
                        case "N-36"->text?"RETAINED_MENTION_AND_CITATION_FLAGS":null;
                        case "N-40"->sentiment&&Set.of("NEGATIVE","MIXED").contains(o.path("brandAssessment").path("sentiment").asText())?"EXPERIMENTAL_NEGATIVE_SENTIMENT_CANDIDATE":null;
                        case "N-42"->text&&o.path("brandMentioned").isBoolean()&&!o.path("brandMentioned").booleanValue()?"PROVIDER_REPORTED_MENTION_ABSENT_CANDIDATE":null;
                        case "A-10"->"RETAINED_SAMPLE_METADATA";
                        case "S-09"->text&&cited(o)&&Set.of("claude","perplexity").contains(o.path("model").asText())&&ELMO_PROVIDERS.contains(o.path("provider").asText())?"RETAINED_MODEL_EXECUTION_OBSERVATION":null;
                        default->throw invalid();
                    };
                    if(reason!=null)addCategory(categories,reason,elmo.metadata());
                }
            }
        }
        var missing=new TreeSet<>(PROVIDER_MISSING.get(id));
        if(categories.isEmpty()){missing.add("FRESH_COMPATIBLE_IMPORT");return outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),List.copyOf(missing),List.of(),List.of());}
        var refs=new TreeSet<EvidenceRef>(ORDER);var witnesses=new ArrayList<EvidenceRef>();
        for(var c:categories.values()){refs.addAll(c);witnesses.add(c.getFirst());}
        return outcome(id,"COMPLETED","PARTIAL",List.copyOf(categories.keySet()),List.copyOf(missing),List.copyOf(refs),witnesses);
    }
    private static Source parse(Plan plan,SourceData d){
        var s=d.source();var r=d.receipt();
        if("GSC_PAGE_CSV".equals(s.source()))return parseManual(plan,d);
        if(r==null||!r.isObject()||!str(r,"projectId").equals(plan.projectId().toString())||
            !str(r,s.source().equals("CRAWLSEO")?"importId":"runId").equals(s.importId().toString())||
            !str(r,"sourceVersion").equals(s.sourceVersion())||
            !str(r,s.source().equals("CRAWLSEO")?"normalizerRevision":"revision").equals(s.normalizerRevision()))throw invalid();
        List<Page> pages=new ArrayList<>();List<Issue> issues=new ArrayList<>();
        switch(s.source()){
            case "OPENSEO" -> {
                requireVersion(s,"v0.1.37","openseo-stored-audit-v1");
                if(!"COMPLETED".equals(str(obj(r,"metadata"),"status")))throw invalid();
                int n=0;for(var p:arr(r,"pages")){n++;Integer status=intOrNull(p,"statusCode");
                    pages.add(new Page(ref(s,"PAGE",n),sha(p,"urlSha256"),bool(p,"sameDomain"),status,
                        "OK".equals(str(p,"fetchClass"))&&Objects.equals(status,200),bool(p,"indexable"),
                        count(p,"h1Count"),count(p,"imagesMissingAlt"),bool(p,"missingTitle"),boolOrNull(p,"hasTitle"),boolOrNull(p,"hasMetaDescription")));}
                n=0;for(var i:arr(r,"issues"))issues.add(new Issue(ref(s,"ISSUE",++n),sha(i,"urlSha256"),bool(i,"sameDomain"),str(i,"issueType")));
            }
            case "CRAWLSEO" -> {
                requireVersion(s,"v0.4.0","crawlseo-issues-v1");int n=0;
                for(var i:arr(r,"issues"))issues.add(new Issue(ref(s,"ISSUE",++n),sha(i,"urlSha256"),bool(i,"sameDomain"),str(i,"type")));
            }
            case "CANONRY" -> {
                requireVersion(s,"v7.200.0","canonry-readiness-v1");int n=0;
                for(var p:arr(r,"pages"))pages.add(new Page(ref(s,"PAGE",++n),sha(p,"urlSha256"),bool(p,"sameDomain"),intOrNull(p,"httpStatus"),false,false,null,null,null,null,null));
            }
            case "ELMO" -> {requireVersion(s,"v0.8.2","elmo-run-v2-relative-sha");obj(r,"observation");}
            default -> throw invalid();
        }
        return new Source(s,r,List.copyOf(pages),List.copyOf(issues),List.of());
    }
    private static Source parseManual(Plan plan,SourceData d){
        var s=d.source();var r=d.receipt();requireVersion(s,"owner-upload-v1","gsc-page-csv-v1");
        // V018 receipt.importId is the server-created preview identity, not terminal import ID.
        // V019 storage function verifies that exact immutable confirmed preview/receipt link and config.
        var m=obj(r,"declared");
        if(!str(r,"projectId").equals(plan.projectId().toString())||!str(r,"configVersionId").equals(plan.configVersionId().toString())||
            !str(r,"revision").equals(s.normalizerRevision())||!"OWNER_UPLOADED_UNVERIFIED".equals(str(r,"sourceTrust"))||!"OWNER_UPLOADED_UNVERIFIED".equals(s.sourceTrust())||
            !sha(r,"normalizedSha256").equals(s.normalizedSha256())||!sha(m,"sitePropertySha256").equals(s.propertySha256())||
            !str(m,"searchType").equals(s.searchType())||!str(m,"scope").equals(s.scope())||
            !str(m,"startDate").equals(s.startDate().toString())||!str(m,"endDate").equals(s.endDate().toString())||
            !Objects.equals(boolOrNull(m,"ownerDeclaredFinal"),s.ownerDeclaredFinal())||!"America/Los_Angeles".equals(str(m,"timezone"))||
            bool(r,"populationCoverageKnown")||bool(r,"authorizesMetricPass"))throw invalid();
        List<ManualRow> rows=new ArrayList<>();int n=0;
        var a=arr(r,"rows");if(a.size()>1000||count(r,"returnedRows")!=a.size())throw invalid();
        for(var row:a){n++;if(count(row,"ordinal")!=n)throw invalid();rows.add(new ManualRow(ref(s,"PAGE",n),sha(row,"urlSha256"),positiveLongOrNull(row,"clicks"),positiveLongOrNull(row,"impressions"),positiveDecimalOrNull(row,"position")));}
        return new Source(s,r,List.of(),List.of(),List.copyOf(rows));
    }
    private static Long positiveLongOrNull(JsonNode row,String field){var n=field(row,field);if(n.isNull())return null;if(!n.isIntegralNumber()||!n.canConvertToLong()||n.longValue()<=0)throw invalid();return n.longValue();}
    private static java.math.BigDecimal positiveDecimalOrNull(JsonNode row,String field){var n=field(row,field);if(n.isNull())return null;if(!n.isNumber()||n.decimalValue().signum()<=0)throw invalid();return n.decimalValue();}
    private static boolean freshManual(Source manual){return manual.fresh()&&"WEB".equals(manual.snapshot().searchType())&&"OVERALL".equals(manual.snapshot().scope());}
    private static List<String> manualMissing(String id){
        if(id.equals("M-X7"))return List.of("VERIFIED_GSC","QUERY_PAGE_REPORT","BING","COMPARABLE_PERIODS");
        var missing=new ArrayList<>(MISSING.get(id));missing.add("VERIFIED_GSC");return List.copyOf(missing);
    }
    private static Outcome augment(String id,Outcome base,Map<String,Source> sources,Source manual){
        // Independent, authenticated historical failures always dominate. Never attach a manual row to FAIL.
        if(base.verdict().equals("FAIL"))return base;
        if(id.equals("M-X7")){
            if(!freshManual(manual)){var missing=new ArrayList<>(manualMissing(id));missing.add("FRESH_COMPATIBLE_IMPORT");
                return outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),missing,List.of(),List.of());}
            var opportunities=manual.manualRows().stream().filter(r->r.impressions()!=null&&r.impressions()>=100&&r.position()!=null&&r.position().compareTo(java.math.BigDecimal.valueOf(4))>=0&&r.position().compareTo(java.math.BigDecimal.valueOf(20))<=0).map(ManualRow::ref).toList();
            return outcome(id,"COMPLETED","PARTIAL",List.of(opportunities.isEmpty()?"OWNER_DECLARED_SAMPLE_ONLY":"OWNER_DECLARED_PAGE_OPPORTUNITY"),
                manualMissing(id),opportunities.isEmpty()?List.of(manual.metadata()):opportunities,List.of());
        }
        if(id.equals("A-16")){
            // Manual report age is declaration only; even stale is PARTIAL. Authentic failures handled above.
            var reason=switch(manual.snapshot().freshness()){case "FRESH"->"OWNER_DECLARED_REPORT_FRESH";case "STALE"->"OWNER_DECLARED_REPORT_STALE";default->"OWNER_DECLARED_REPORT_UNVERIFIED";};
            var refs=new ArrayList<EvidenceRef>();refs.add(manual.metadata());refs.addAll(base.evidence());
            var reasons=new ArrayList<String>();reasons.add(reason);if(!base.evidence().isEmpty())reasons.addAll(base.reasonCodes());
            return outcome(id,"COMPLETED","PARTIAL",reasons,manualMissing(id),refs,List.of(manual.metadata()));
        }
        if(!freshManual(manual))return base;
        var fresh=sources.values().stream().filter(Source::fresh).toList();
        if(id.equals("M-06")){
            var clicked=manual.manualRows().stream().filter(r->r.clicks()!=null&&r.clicks()>0).toList();if(clicked.isEmpty())return base;
            var candidates=clicked.stream().map(ManualRow::ref).toList();
            Map<String,EvidenceRef> clickedByHash=new HashMap<>();clicked.forEach(r->clickedByHash.put(r.sha(),r.ref()));
            // The optional HTTP-error link is exact SHA equality with an actual retained same-domain page, not generic broken-link summary.
            var compatible=of(fresh,"OPENSEO","CANONRY");
            var matched=compatible.stream().flatMap(src->src.pages().stream()).filter(Page::sameDomain)
                .filter(p->httpError(p.status())&&clickedByHash.containsKey(p.sha())).toList();
            var providerRefs=matched.stream().map(Page::ref).toList();
            var reasons=new ArrayList<String>();reasons.add("OWNER_DECLARED_HISTORICAL_LANDING");
            if(matched.isEmpty())return outcome(id,"COMPLETED","PARTIAL",reasons,manualMissing(id),candidates,List.of(candidates.getFirst()));
            reasons.add("HTTP_ERROR_CANDIDATE");
            // If capped, do not retain any provider page without its manual match.
            var all=new TreeSet<>(ORDER);all.addAll(candidates);all.addAll(providerRefs);var retained=new LinkedHashSet<EvidenceRef>();
            for(var page:matched){var next=new LinkedHashSet<>(retained);next.add(page.ref());next.add(clickedByHash.get(page.sha()));if(next.size()<=100)retained=next;else break;}
            for(var ref:candidates){if(retained.size()==100)break;retained.add(ref);}
            var refs=retained.stream().sorted(ORDER).toList();
            return new Outcome(id,"COMPLETED","PARTIAL",false,reasons,manualMissing(id),refs,all.size(),all.size()-refs.size());
        }
        if(id.equals("M-34")||id.equals("M-35")){
            boolean title=id.equals("M-34");var compatible=of(fresh,"CRAWLSEO","OPENSEO");
            Map<String,List<EvidenceRef>> issueByHash=new HashMap<>();
            for(var src:compatible)for(var issue:src.issues())if(issue.sameDomain()&&candidateIssue(issue,title))issueByHash.computeIfAbsent(issue.sha(),k->new ArrayList<>()).add(issue.ref());
            var pairs=new ArrayList<List<EvidenceRef>>();
            for(var row:manual.manualRows())if(row.impressions()!=null&&row.impressions()>0&&issueByHash.containsKey(row.sha()))
                for(var issue:issueByHash.get(row.sha()))pairs.add(List.of(row.ref(),issue));
            if(pairs.isEmpty())return base;
            // Each retained manual PAGE must have its exact retained issue witness, even across cap 100.
            var providerRefs=join(pages(compatible,p->p.loaded()&&p.indexable()&&(title?Boolean.TRUE.equals(p.missingTitle())||Boolean.FALSE.equals(p.hasTitle()):Boolean.FALSE.equals(p.hasDescription()))),
                issues(compatible,i->candidateIssue(i,title)));
            var all=new TreeSet<>(ORDER);all.addAll(providerRefs);pairs.forEach(all::addAll);
            var retained=new LinkedHashSet<EvidenceRef>();
            for(var pair:pairs){var next=new LinkedHashSet<>(retained);next.addAll(pair);if(next.size()<=100){retained=next;}else break;}
            for(var ref:providerRefs.stream().sorted(ORDER).toList()){if(retained.size()==100)break;retained.add(ref);}
            var refs=retained.stream().sorted(ORDER).toList();
            return new Outcome(id,"COMPLETED","PARTIAL",false,List.of("OWNER_DECLARED_IMPRESSION_CANDIDATE",title?"TITLE_CANDIDATE":"DESCRIPTION_CANDIDATE"),manualMissing(id),refs,all.size(),all.size()-refs.size());
        }
        return base;
    }
    private static boolean candidateIssue(Issue i,boolean title){
        if(i.ref().source().equals("CRAWLSEO"))return (title?Set.of("MISSING_TITLE","DUPLICATE_TITLE"):Set.of("MISSING_DESCRIPTION","DUPLICATE_DESCRIPTION")).contains(i.type());
        return i.ref().source().equals("OPENSEO")&&(title?Set.of("missing-title","duplicate-title"):Set.of("missing-meta-description","duplicate-meta-description")).contains(i.type());
    }
    private static void requireVersion(SourceSnapshot s,String version,String revision){
        if(!version.equals(s.sourceVersion())||!revision.equals(s.normalizerRevision()))throw invalid();
    }
    private static Outcome rule(String id,Map<String,Source> sources,Set<String> important){
        if(!SUPPORTED.contains(id))return outcome(id,"SKIPPED","NO_DATA",List.of("RULE_UNSUPPORTED"),List.of(),List.of(),List.of());
        var fresh=sources.values().stream().filter(Source::fresh).toList();
        return switch(id){
            case "M-05" -> {
                var compatible=of(fresh,"OPENSEO","CRAWLSEO");
                var fail=issues(compatible,i->i.ref().source().equals("OPENSEO")&&Set.of("redirect-chain","redirect-loop").contains(i.type()));
                var partial=join(pages(compatible,p->p.ref().source().equals("OPENSEO")&&p.status()!=null&&REDIRECTS.contains(p.status())),
                    issues(compatible,i->i.ref().source().equals("CRAWLSEO")&&i.type().equals("REDIRECT")));
                yield decide(id,compatible,fail,"REDIRECT_CHAIN_OR_LOOP",partial,"REDIRECT_OBSERVED_NO_REFERRER",List.of());
            }
            case "M-06" -> {
                var compatible=of(fresh,"OPENSEO","CANONRY","CRAWLSEO");
                var fail=pages(compatible,p->httpError(p.status())&&important.contains(p.sha()));
                var partial=join(pages(compatible,p->httpError(p.status())),
                    issues(compatible,i->i.ref().source().equals("CRAWLSEO")?i.type().equals("BROKEN_LINK"):
                        Set.of("broken-page","server-error","broken-internal-link").contains(i.type())));
                yield decide(id,compatible,fail,"IMPORTANT_URL_HTTP_ERROR",partial,"HTTP_ERROR_CANDIDATE",List.of());
            }
            case "M-33" -> {
                var compatible=of(fresh,"OPENSEO");var fail=new ArrayList<EvidenceRef>();var witness=new ArrayList<EvidenceRef>();
                for(var src:compatible){
                    Map<String,List<Issue>> byHash=new HashMap<>();
                    for(var issue:src.issues())if(issue.sameDomain()&&issue.type().equals("missing-h1"))byHash.computeIfAbsent(issue.sha(),k->new ArrayList<>()).add(issue);
                    for(var p:src.pages())if(p.sameDomain()&&p.loaded()&&Objects.equals(p.h1(),0L)&&byHash.containsKey(p.sha())){
                        fail.add(p.ref());var matching=byHash.get(p.sha());matching.forEach(i->fail.add(i.ref()));
                        // Retain at least one matching pair even when sorted evidence exceeds cap.
                        if(witness.isEmpty()){witness.add(p.ref());witness.add(matching.getFirst().ref());}
                    }
                }
                var partial=join(pages(compatible,p->p.loaded()&&Objects.equals(p.h1(),0L)),issues(compatible,i->i.type().equals("missing-h1")));
                yield decide(id,compatible,fail,"MISSING_H1_ON_LOADED_PAGE",partial,"H1_CANDIDATE",witness);
            }
            case "M-34","M-35" -> {
                var compatible=of(fresh,"OPENSEO","CRAWLSEO");boolean title=id.equals("M-34");
                // Exact provider vocabulary, never cross-match unrecognized source tokens.
                var candidates=join(pages(compatible,p->p.loaded()&&p.indexable()&&(title?
                        Boolean.TRUE.equals(p.missingTitle())||Boolean.FALSE.equals(p.hasTitle()):Boolean.FALSE.equals(p.hasDescription()))),
                    issues(compatible,i->i.ref().source().equals("CRAWLSEO")?(title?Set.of("MISSING_TITLE","DUPLICATE_TITLE"):Set.of("MISSING_DESCRIPTION","DUPLICATE_DESCRIPTION")).contains(i.type()):
                        (title?Set.of("missing-title","duplicate-title"):Set.of("missing-meta-description","duplicate-meta-description")).contains(i.type())));
                yield decide(id,compatible,List.of(),"",candidates,title?"TITLE_CANDIDATE":"DESCRIPTION_CANDIDATE",List.of());
            }
            case "M-41" -> {
                var compatible=of(fresh,"OPENSEO","CRAWLSEO");
                var refs=join(pages(compatible,p->p.loaded()&&p.missingAlt()!=null&&p.missingAlt()>0),
                    issues(compatible,i->i.ref().source().equals("CRAWLSEO")?i.type().equals("MISSING_ALT"):i.type().equals("images-missing-alt")));
                yield decide(id,compatible,List.of(),"",refs,"ALT_CANDIDATE",List.of());
            }
            case "M-77" -> {
                var compatible=of(fresh,"CANONRY");var failure=compatible.stream().filter(s->
                    bool(obj(s.receipt(),"crawl"),"hasCrawlData")&&(!bool(obj(s.receipt(),"crawl"),"complete")||"PARTIAL".equals(str(s.receipt(),"runStatus")))).map(Source::metadata).toList();
                var observed=compatible.stream().filter(s->bool(obj(s.receipt(),"crawl"),"hasCrawlData")||bool(obj(s.receipt(),"score"),"hasData")).map(Source::metadata).toList();
                yield decide(id,compatible,failure,"CANONRY_CRAWL_INCOMPLETE",observed,"CANONRY_RETAINED_SNAPSHOT",List.of());
            }
            case "A-16" -> {
                var compatible=sources.values().stream().filter(s->CRAWL.contains(s.name())).toList();
                var stale=compatible.stream().filter(s->"STALE".equals(s.snapshot().freshness())).map(Source::metadata).toList();
                var limited=compatible.stream().filter(StoredImportEvaluator::coverageLimited).map(Source::metadata).toList();
                if(!stale.isEmpty()||!limited.isEmpty()){
                    var reasons=new ArrayList<String>();if(!stale.isEmpty())reasons.add("SOURCE_STALE");if(!limited.isEmpty())reasons.add("SOURCE_COVERAGE_LIMIT");
                    yield outcome(id,"COMPLETED","FAIL",reasons,MISSING.get(id),join(stale,limited),List.of());
                }
                if(compatible.isEmpty())yield noData(id);
                yield outcome(id,"COMPLETED","PARTIAL",List.of("SOURCE_COMPLETENESS_UNPROVEN"),MISSING.get(id),compatible.stream().map(Source::metadata).toList(),List.of());
            }
            case "N-47","M-V2" -> {
                var compatible=of(fresh,"ELMO");
                yield decide(id,compatible,List.of(),"",compatible.stream().map(Source::metadata).toList(),
                    id.equals("N-47")?"QUERY_FANOUT_RETAINED":"SINGLE_MODEL_RUN_RETAINED",List.of());
            }
            default -> throw invalid();
        };
    }
    private static boolean coverageLimited(Source s){
        var r=s.receipt();
        return switch(s.name()){
            case "OPENSEO" -> !arr(r,"crawlStopTypes").isEmpty()||limited(r,"pagesCoverage")||limited(r,"issuesCoverage");
            case "CRAWLSEO" -> Set.of("PARTIAL_LIMIT","PARTIAL_INCONSISTENT_COUNTS").contains(str(r,"coverage"));
            case "CANONRY" -> bool(obj(r,"crawl"),"hasCrawlData")&&!bool(obj(r,"crawl"),"complete")||limited(r,"pageCoverage")||limited(r,"issueListCoverage");
            default -> false;
        };
    }
    private static boolean limited(JsonNode r,String field){return "PARTIAL_LIMIT".equals(str(obj(r,field),"state"));}
    private static boolean httpError(Integer status){return status!=null&&(status==404||status==410||status==429||status>=500&&status<=599);}
    private static Outcome decide(String id,List<Source> compatible,List<EvidenceRef> fail,String failReason,List<EvidenceRef> partial,String partialReason,List<EvidenceRef> witness){
        if(!fail.isEmpty())return outcome(id,"COMPLETED","FAIL",List.of(failReason),MISSING.get(id),fail,witness);
        if(!partial.isEmpty())return outcome(id,"COMPLETED","PARTIAL",List.of(partialReason),MISSING.get(id),partial,List.of());
        if(!compatible.isEmpty())return outcome(id,"COMPLETED","PARTIAL",List.of("NO_KNOWN_FAILURE_IN_RETAINED_SAMPLE"),MISSING.get(id),compatible.stream().map(Source::metadata).toList(),List.of());
        return noData(id);
    }
    private static Outcome noData(String id){
        var missing=new ArrayList<>(MISSING.get(id));missing.add("FRESH_COMPATIBLE_IMPORT");
        return outcome(id,"COMPLETED","NO_DATA",List.of("SOURCE_MISSING_OR_STALE"),missing,List.of(),List.of());
    }
    private static Outcome outcome(String rule,String status,String verdict,List<String> reason,List<String> missing,List<EvidenceRef> refs,List<EvidenceRef> witness){
        var all=new TreeSet<>(ORDER);all.addAll(refs);var retained=new LinkedHashSet<EvidenceRef>();
        for(var w:witness){if(!all.contains(w))throw invalid();retained.add(w);}
        for(var e:all){if(retained.size()==100)break;retained.add(e);}
        var sorted=retained.stream().sorted(ORDER).toList();
        return new Outcome(rule,status,verdict,false,List.copyOf(reason),List.copyOf(missing),sorted,all.size(),all.size()-sorted.size());
    }
    private static List<Source> of(List<Source> source,String... names){Set<String> n=Set.of(names);return source.stream().filter(s->n.contains(s.name())).toList();}
    private static List<EvidenceRef> pages(List<Source> source,Predicate<Page> test){return source.stream().flatMap(s->s.pages().stream()).filter(Page::sameDomain).filter(test).map(Page::ref).toList();}
    private static List<EvidenceRef> issues(List<Source> source,Predicate<Issue> test){return source.stream().flatMap(s->s.issues().stream()).filter(Issue::sameDomain).filter(test).map(Issue::ref).toList();}
    private static List<EvidenceRef> join(List<EvidenceRef> a,List<EvidenceRef> b){var result=new ArrayList<>(a);result.addAll(b);return result;}
    private static EvidenceRef ref(SourceSnapshot s,String kind,int n){return new EvidenceRef(s.source(),s.importId(),kind,n);}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid stored normalized source snapshot");}
    private static JsonNode field(JsonNode r,String k){if(r==null||!r.isObject()||!r.has(k))throw invalid();return r.get(k);}
    private static JsonNode obj(JsonNode r,String k){var n=field(r,k);if(!n.isObject())throw invalid();return n;}
    private static JsonNode arr(JsonNode r,String k){var n=field(r,k);if(!n.isArray()||n.size()>10000)throw invalid();return n;}
    private static String str(JsonNode r,String k){var n=field(r,k);if(!n.isTextual()||n.textValue().isBlank())throw invalid();return n.textValue();}
    private static String sha(JsonNode r,String k){String s=str(r,k);if(!s.matches("[a-f0-9]{64}"))throw invalid();return s;}
    private static Boolean boolOrNull(JsonNode r,String k){var n=field(r,k);if(n.isNull())return null;if(!n.isBoolean())throw invalid();return n.booleanValue();}
    private static boolean bool(JsonNode r,String k){Boolean n=boolOrNull(r,k);if(n==null)throw invalid();return n;}
    private static Integer intOrNull(JsonNode r,String k){var n=field(r,k);if(n.isNull())return null;if(!n.isIntegralNumber()||!n.canConvertToInt())throw invalid();return n.intValue();}
    private static long count(JsonNode r,String k){var n=field(r,k);if(!n.isIntegralNumber()||!n.canConvertToLong()||n.longValue()<0)throw invalid();return n.longValue();}
}
