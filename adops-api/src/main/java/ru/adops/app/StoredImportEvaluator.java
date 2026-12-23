package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import java.util.function.Predicate;
import static ru.adops.app.StoredImportRepository.*;

/** Versioned, local-only evaluation of explicitly bound immutable provider receipts.
 * No acquisition, no provider clients, no arbitrary request JSON. Does not authorize PASS. */
final class StoredImportEvaluator {
    static final String REVISION="stored-import-evaluator-v1";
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
    record Source(SourceSnapshot snapshot,JsonNode receipt,List<Page> pages,List<Issue> issues){
        String name(){return snapshot.source();}
        boolean fresh(){return "FRESH".equals(snapshot.freshness());}
        EvidenceRef metadata(){return new EvidenceRef(name(),snapshot.importId(),name().equals("ELMO")?"OBSERVATION":"CRAWL",null);}
    }

    List<Outcome> evaluate(Plan plan,List<SourceData> receipts){
        Objects.requireNonNull(plan);Objects.requireNonNull(receipts);
        if(plan.sources().size()!=receipts.size()||receipts.size()>4)throw invalid();
        Map<String,Source> sources=new TreeMap<>();
        for(var d:receipts){
            var ss=d.source();if(!plan.sources().contains(ss)||sources.containsKey(ss.source()))throw invalid();
            sources.put(ss.source(),parse(plan,d));
        }
        List<Outcome> results=new ArrayList<>();
        for(String rule:plan.ruleIds())results.add(rule(rule,sources,new HashSet<>(plan.importantUrlSha256())));
        return List.copyOf(results);
    }
    private static Source parse(Plan plan,SourceData d){
        var s=d.source();var r=d.receipt();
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
        return new Source(s,r,List.copyOf(pages),List.copyOf(issues));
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
