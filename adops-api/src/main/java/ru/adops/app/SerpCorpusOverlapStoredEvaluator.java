package ru.adops.app;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.adops.app.connector.serp.SerpCorpusReceipt;

import java.time.*;
import java.util.*;

import static ru.adops.app.StoredImportRepository.*;

/** V30: retained organic overlap among explicitly selected, independently proved saved SERP reports. */
final class SerpCorpusOverlapStoredEvaluator {
    private SerpCorpusOverlapStoredEvaluator(){}
    static final String RULE="N-03", SOURCE=SerpCorpusReceipt.SOURCE, KIND="SERP_CORPUS_PAIR",
        AGE_BASIS="OWNER_DECLARED_CORPUS_OLDEST_OBSERVATION",
        ABSENT="OWNER_SELECTED_SERP_CORPUS_REQUIRED", INSUFFICIENT="FRESH_ELIGIBLE_SERP_CORPUS_PAIR_REQUIRED",
        NO_OVERLAP="NO_RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS",
        POSITIVE="RETAINED_SERP_CORPUS_PAIR_THREE_COMMON_URLS";
    static final int MAX_PAIRS=45;
    private static final List<String> MISSING=List.of("APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION",
        "APPROVED_QUERY_INVENTORY","INDEPENDENT_NATIVE_REPORT_VERIFICATION","MANUAL_INCOMPLETE_DEPTH_REVIEW",
        "MANUAL_MIXED_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE","SIGNIFICANT_URL_PARAMETER_REVIEW");
    private static final ObjectMapper JSON=new ObjectMapper();
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("INVALID_STORED_SOURCE");}
    private static void require(boolean valid){if(!valid)throw invalid();}
    static int choose2(int n){require(n>=0&&n<=10);return n*(n-1)/2;}
    static int pairOrdinal(int n,int i,int j){require(n>=2&&n<=10&&i>=1&&i<j&&j<=n);return ((i-1)*(2*n-i))/2+j-i;}
    private static Instant seconds(String s){
        try{Instant t=Instant.parse(s);require(t.getNano()==0&&t.toString().equals(s));SerpCorpusReceipt.time(t);return t;}
        catch(RuntimeException e){throw invalid();}
    }
    private static Instant micros(String s){
        try{Instant t=Instant.parse(s);require(SerpCorpusReceipt.time(t).equals(s));return t;}
        catch(RuntimeException e){throw invalid();}
    }
    private static boolean sha(String s){return SerpCorpusReceipt.validSha(s);}
    private static void validateTime(Instant at){try{SerpCorpusReceipt.time(at);}catch(RuntimeException e){throw invalid();}}
    private static boolean fresh(Instant observed,Instant at,int age){
        return !observed.isBefore(at.minusSeconds(Math.min(30,age)*86400L))&&!observed.isAfter(at);
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    record MemberStatus(int ordinal,String observedAt,boolean eligibleDepth10,boolean freshAtPlan){}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    record ReceiptSummary(String expectedOriginSha256,String nativeApiVersion,String searchDomainSha256,int locationCode,
        String languageCode,String device,String os,String declaredUtcDay,String observedAtMin,String observedAtMax,
        String coreSha256,String sourceSetSha256,int coreCount,int eligibleDepth10Count,int freshEligibleCount,
        int selectedPairCount,int eligiblePairCount,int freshComparablePairCount,List<MemberStatus> memberStatuses){
        ReceiptSummary{memberStatuses=List.copyOf(memberStatuses);}
        @Override public String toString(){return "SerpCorpusOverlapSummary[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS)
    record Snapshot(String source,UUID importId,UUID configVersionId,String sourceVersion,String normalizerRevision,
        String bindingRevision,String normalizedSha256,String importedAt,String observationAt,String ageBasis,String freshness,
        String sourceTrust,boolean populationCoverageKnown,boolean authorizesMetricPass,ReceiptSummary receiptSummary){
        @Override public String toString(){return "SerpCorpusOverlapSnapshot[redacted]";}
    }
    record CommonUrlGroup(List<Integer> leftItemOrdinals,List<Integer> rightItemOrdinals){
        CommonUrlGroup{leftItemOrdinals=List.copyOf(leftItemOrdinals);rightItemOrdinals=List.copyOf(rightItemOrdinals);}
    }
    record Pair(int pairOrdinal,int leftMemberOrdinal,int rightMemberOrdinal,String leftObservedAt,String rightObservedAt,
        int commonDistinctUrlCount,List<CommonUrlGroup> commonUrlGroups){
        Pair{commonUrlGroups=List.copyOf(commonUrlGroups);}
    }

    /** Only the repository's independent V071 Java proof may enter this derivation.
     * Raw hashes never become the projected snapshot or pair DTO. The verified value is local to one transaction. */
    static final class Verified {
        private final UUID workspaceId,projectId;
        private final String catalog;
        private final Instant planAt;
        private final int age;
        private final Snapshot snapshot;
        private final List<Pair> pairs;
        private final List<SerpCorpusHostStoredEvaluator.Host> hosts;
        private final List<SerpCorpusMemberRanksStoredEvaluator.MemberRanks> memberRanks;
        private Verified(UUID ws,UUID p,String catalog,Instant at,int age,Snapshot snapshot,List<Pair> pairs,List<SerpCorpusHostStoredEvaluator.Host> hosts,List<SerpCorpusMemberRanksStoredEvaluator.MemberRanks> memberRanks){
            this.workspaceId=ws;this.projectId=p;this.catalog=catalog;this.planAt=at;this.age=age;
            this.snapshot=snapshot;this.pairs=List.copyOf(pairs);this.hosts=List.copyOf(hosts);this.memberRanks=List.copyOf(memberRanks);
        }
        Snapshot snapshot(){return snapshot;}
        List<Pair> pairs(){return pairs;}
        List<SerpCorpusHostStoredEvaluator.Host> hosts(){return hosts;}
        SerpCorpusHostStoredEvaluator.Host host(int ordinal){return hosts.stream().filter(x->x.hostOrdinal()==ordinal).findFirst().orElseThrow(SerpCorpusOverlapStoredEvaluator::invalid);}
        List<SerpCorpusMemberRanksStoredEvaluator.MemberRanks> memberRanks(){return memberRanks;}
        SerpCorpusMemberRanksStoredEvaluator.MemberRanks memberRanks(int ordinal){return memberRanks.stream().filter(x->x.memberOrdinal()==ordinal).findFirst().orElseThrow(SerpCorpusOverlapStoredEvaluator::invalid);}
        Pair pair(int ordinal){return pairs.stream().filter(x->x.pairOrdinal()==ordinal).findFirst().orElseThrow(SerpCorpusOverlapStoredEvaluator::invalid);}
        boolean matches(Plan plan,SourceData data){
            return Objects.equals(workspaceId,data.workspaceId())&&Objects.equals(projectId,plan.projectId())&&
                Objects.equals(catalog,plan.catalogVersionId())&&planAt.equals(plan.createdAt())&&age==plan.maxAgeDays()&&
                snapshot.configVersionId().equals(plan.configVersionId())&&snapshot.equals(data.source().serpCorpus())&&
                plan.sources().contains(data.source())&&serpCorpusSnapshot(snapshot).equals(data.source());
        }
        @Override public String toString(){return "VerifiedSerpCorpusOverlap[redacted]";}
    }

    static Verified fromProven(UUID ws,UUID p,UUID cfg,String catalog,UUID id,Instant planAt,int age,SerpCorpusRepository.Corpus corpus){
        require(ws!=null&&p!=null&&cfg!=null&&id!=null&&SerpCorpusReceipt.CATALOG.equals(catalog)&&age>=1&&age<=90);
        validateTime(planAt);
        require(corpus!=null&&id.equals(corpus.corpusId())&&p.equals(corpus.projectId())&&cfg.equals(corpus.configVersionId())&&
            catalog.equals(corpus.catalogVersionId())&&"COMMITTED".equals(corpus.status()));
        var receipt=corpus.receipt();
        require(receipt!=null&&corpus.previewId().equals(receipt.receiptId())&&ws.equals(receipt.workspaceId())&&p.equals(receipt.projectId())&&
            cfg.equals(receipt.configVersionId())&&catalog.equals(receipt.catalogVersionId())&&SOURCE.equals(receipt.source())&&
            SerpCorpusReceipt.VERSION.equals(receipt.sourceVersion())&&SerpCorpusReceipt.NORMALIZER.equals(receipt.normalizerRevision())&&
            SerpCorpusReceipt.BINDING.equals(receipt.bindingRevision())&&SerpCorpusReceipt.TRUST.equals(receipt.sourceTrust())&&
            !receipt.populationCoverageKnown()&&!receipt.authorizesMetricPass()&&sha(receipt.normalizedSha256()));
        var imported=micros(corpus.createdAt());require(!imported.isAfter(planAt));
        int n=receipt.members().size();require(n>=2&&n<=10&&n==receipt.coreCount());
        var statuses=new ArrayList<MemberStatus>();
        String previous="";
        for(var member:receipt.members()){
            require(sha(member.querySha256())&&member.querySha256().compareTo(previous)>0);
            previous=member.querySha256();
            var observed=seconds(member.observedAt());
            require(!observed.isAfter(micros(member.importCreatedAt()))&&!micros(member.importCreatedAt()).isAfter(imported));
            statuses.add(new MemberStatus(statuses.size()+1,member.observedAt(),member.eligibleDepth10(),fresh(observed,planAt,age)));
        }
        int eligible=(int)statuses.stream().filter(MemberStatus::eligibleDepth10).count();
        int comparable=(int)statuses.stream().filter(x->x.eligibleDepth10()&&x.freshAtPlan()).count();
        require(eligible==receipt.eligibleDepth10Count());
        var summary=new ReceiptSummary(receipt.expectedOriginSha256(),receipt.nativeApiVersion(),receipt.searchDomainSha256(),receipt.locationCode(),
            receipt.languageCode(),receipt.device(),receipt.os(),receipt.declaredUtcDay(),receipt.observedAtMin(),receipt.observedAtMax(),
            receipt.coreSha256(),receipt.sourceSetSha256(),n,eligible,comparable,choose2(n),choose2(eligible),choose2(comparable),statuses);
        var snapshot=new Snapshot(SOURCE,id,cfg,SerpCorpusReceipt.VERSION,SerpCorpusReceipt.NORMALIZER,SerpCorpusReceipt.BINDING,
            receipt.normalizedSha256(),corpus.createdAt(),SerpCorpusReceipt.time(seconds(receipt.observedAtMin())),AGE_BASIS,
            statuses.stream().allMatch(MemberStatus::freshAtPlan)?"FRESH":"STALE",SerpCorpusReceipt.TRUST,false,false,summary);
        validateSnapshot(snapshot,planAt,age);
        var hashGroups=new ArrayList<Map<String,List<Integer>>>();
        for(int i=0;i<n;i++)hashGroups.add(statuses.get(i).eligibleDepth10()?groups(receipt.members().get(i)):Map.of());
        var pairs=new ArrayList<Pair>();
        for(int i=1;i<=n;i++)for(int j=i+1;j<=n;j++){
            var l=statuses.get(i-1);var r=statuses.get(j-1);
            if(!l.eligibleDepth10()||!l.freshAtPlan()||!r.eligibleDepth10()||!r.freshAtPlan())continue;
            var left=hashGroups.get(i-1);var right=hashGroups.get(j-1);
            var common=left.keySet().stream().filter(right::containsKey).map(h->new CommonUrlGroup(left.get(h),right.get(h)))
                .sorted(Comparator.comparingInt(g->g.leftItemOrdinals().getFirst())).toList();
            if(common.size()>=3)pairs.add(new Pair(pairOrdinal(n,i,j),i,j,l.observedAt(),r.observedAt(),common.size(),common));
        }
        var hosts=SerpCorpusHostStoredEvaluator.derive(receipt.members(),summary);
        var memberRanks=SerpCorpusMemberRanksStoredEvaluator.derive(receipt.members(),summary);
        SerpCorpusMemberRanksStoredEvaluator.validateHostPartition(memberRanks,hosts);
        return new Verified(ws,p,catalog,planAt,age,snapshot,pairs,hosts,memberRanks);
    }

    private static Map<String,List<Integer>> groups(SerpCorpusReceipt.Member m){
        require(m.rows().size()==10);
        var grouped=new HashMap<String,List<Integer>>();
        int prevOrdinal=0,prevAbsolute=0,rank=0;
        for(var row:m.rows()){
            require(row.itemOrdinal()>prevOrdinal&&row.itemOrdinal()<=500&&row.rankGroup()==++rank&&row.rankAbsolute()>prevAbsolute&&
                row.url()!=null&&"USABLE".equals(row.url().state())&&sha(row.url().urlSha256()));
            prevOrdinal=row.itemOrdinal();prevAbsolute=row.rankAbsolute();
            grouped.computeIfAbsent(row.url().urlSha256(),x->new ArrayList<>()).add(row.itemOrdinal());
        }
        var result=new HashMap<String,List<Integer>>();
        grouped.forEach((key,ords)->result.put(key,List.copyOf(ords)));
        return Map.copyOf(result);
    }

    static void validatePair(Pair p){
        require(p!=null&&p.leftMemberOrdinal()>=1&&p.leftMemberOrdinal()<p.rightMemberOrdinal()&&p.rightMemberOrdinal()<=10&&
            p.pairOrdinal()>=1&&p.pairOrdinal()<=MAX_PAIRS&&p.commonDistinctUrlCount()>=3&&p.commonDistinctUrlCount()<=10&&
            p.commonDistinctUrlCount()==p.commonUrlGroups().size());
        require(seconds(p.leftObservedAt()).atOffset(ZoneOffset.UTC).toLocalDate().equals(seconds(p.rightObservedAt()).atOffset(ZoneOffset.UTC).toLocalDate()));
        boolean possible=false;for(int n=p.rightMemberOrdinal();n<=10;n++)if(pairOrdinal(n,p.leftMemberOrdinal(),p.rightMemberOrdinal())==p.pairOrdinal())possible=true;
        require(possible);
        var left=new HashSet<Integer>();var right=new HashSet<Integer>();int last=0;
        for(var g:p.commonUrlGroups()){
            require(g!=null&&!g.leftItemOrdinals().isEmpty()&&!g.rightItemOrdinals().isEmpty()&&g.leftItemOrdinals().getFirst()>last);
            last=g.leftItemOrdinals().getFirst();
            validateOrdinals(g.leftItemOrdinals(),left);validateOrdinals(g.rightItemOrdinals(),right);
        }
        require(left.size()<=10&&right.size()<=10);
    }
    private static void validateOrdinals(List<Integer> ords,Set<Integer> side){
        require(!ords.isEmpty()&&ords.size()<=10);
        int prev=0;for(Integer o:ords){require(o!=null&&o>prev&&o<=500&&side.add(o));prev=o;}
    }

    static Snapshot decodeSnapshot(JsonNode row){
        try{
            var s=JSON.treeToValue(row,Snapshot.class);
            require(row.equals(JSON.valueToTree(s))); // exact closed shape, no coercion, missing/extra or null fields
            validateSnapshot(s,null,0);return s;
        }catch(Exception e){throw invalid();}
    }

    static void validateSnapshot(Snapshot s,Instant planAt,int age){
        require(s!=null&&SOURCE.equals(s.source())&&s.importId()!=null&&s.configVersionId()!=null&&
            SerpCorpusReceipt.VERSION.equals(s.sourceVersion())&&SerpCorpusReceipt.NORMALIZER.equals(s.normalizerRevision())&&
            SerpCorpusReceipt.BINDING.equals(s.bindingRevision())&&sha(s.normalizedSha256())&&AGE_BASIS.equals(s.ageBasis())&&
            SerpCorpusReceipt.TRUST.equals(s.sourceTrust())&&!s.populationCoverageKnown()&&!s.authorizesMetricPass()&&
            s.receiptSummary()!=null);
        Instant imported=micros(s.importedAt()),observation=micros(s.observationAt());
        if(planAt!=null){validateTime(planAt);require(age>=1&&age<=90&&!imported.isAfter(planAt));}
        var r=s.receiptSummary();int n=r.memberStatuses().size();
        require(n>=2&&n<=10&&n==r.coreCount()&&sha(r.expectedOriginSha256())&&sha(r.searchDomainSha256())&&
            sha(r.coreSha256())&&sha(r.sourceSetSha256())&&r.nativeApiVersion()!=null&&r.nativeApiVersion().length()<=32&&r.nativeApiVersion().matches("[0-9]+(?:\\.[0-9]+){1,3}")&&r.locationCode()>0&&
            r.languageCode()!=null&&r.languageCode().length()<=22&&r.languageCode().matches("[a-z]{2,3}(?:-[a-z0-9]{2,8}){0,2}")&&
            r.device()!=null&&Set.of("DESKTOP","MOBILE").contains(r.device())&&r.os()!=null&&Set.of("WINDOWS","MACOS","ANDROID","IOS").contains(r.os())&&
            ("DESKTOP".equals(r.device())==Set.of("WINDOWS","MACOS").contains(r.os())));
        int e=0,f=0,k=0;boolean allFresh=true;Instant min=null,max=null;
        for(var m:r.memberStatuses()){
            require(m!=null&&m.ordinal()==++k);
            Instant t=seconds(m.observedAt());
            require(!t.isAfter(imported)&&t.atOffset(ZoneOffset.UTC).toLocalDate().toString().equals(r.declaredUtcDay()));
            if(planAt!=null)require(m.freshAtPlan()==fresh(t,planAt,age));
            if(m.eligibleDepth10())e++;
            if(m.eligibleDepth10()&&m.freshAtPlan())f++;
            allFresh&=m.freshAtPlan();
            if(min==null||t.isBefore(min))min=t;
            if(max==null||t.isAfter(max))max=t;
        }
        require(observation.equals(min)&&seconds(r.observedAtMin()).equals(min)&&seconds(r.observedAtMax()).equals(max)&&
            (allFresh?"FRESH":"STALE").equals(s.freshness())&&e==r.eligibleDepth10Count()&&f==r.freshEligibleCount()&&
            choose2(n)==r.selectedPairCount()&&choose2(e)==r.eligiblePairCount()&&choose2(f)==r.freshComparablePairCount());
    }
    static void requireCorpus(Plan plan,SourceData data){
        require(data!=null&&data.serpCorpus()!=null&&data.serpCorpus().matches(plan,data)&&data.receipt()==null&&data.joint()==null&&
            data.lighthouse()==null&&data.ga4AiReferral()==null&&data.browserComparison()==null&&data.canonryPageFinding()==null&&
            data.serpAdvanced()==null&&data.lighthouseDelivery()==null&&data.harImageResponse()==null&&data.canonryTrafficEvents()==null&&
            data.elmoAgentReadiness()==null&&data.elmoArticlePassages()==null&&data.harVideoResponse()==null&&
            data.elmoAuditManifest()==null&&data.canonryAgentJourney()==null);
    }
    static Outcome outcome(Plan plan,SourceData data){
        if(data==null)return result(ABSENT,List.of());
        requireCorpus(plan,data);
        var v=data.serpCorpus();var refs=v.pairs().stream().map(p->new EvidenceRef(SOURCE,v.snapshot().importId(),KIND,p.pairOrdinal())).toList();
        return result(v.snapshot().receiptSummary().freshEligibleCount()<2?INSUFFICIENT:refs.isEmpty()?NO_OVERLAP:POSITIVE,refs);
    }
    private static Outcome result(String reason,List<EvidenceRef> refs){
        var missing=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->missing.add("OWNER_SELECTED_SERP_CORPUS");
            case INSUFFICIENT->missing.add("FRESH_ELIGIBLE_SERP_CORPUS_PAIR");
            case NO_OVERLAP->missing.add("RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS");
            case POSITIVE->{}
            default->throw invalid();
        }
        return new Outcome(RULE,"COMPLETED",refs.isEmpty()?"NO_DATA":"PARTIAL",false,List.of(reason),List.copyOf(missing),refs,refs.size(),0);
    }
    static void validateResult(Plan plan,Outcome o,SourceSnapshot source){
        require(o!=null&&RULE.equals(o.ruleId())&&!o.complete()&&"COMPLETED".equals(o.status())&&o.witnessGroups()==null&&o.jointWitnessGroups()==null&&
            o.browserOutcome()==null&&o.canonryOutcome()==null&&o.serpOutcome()==null&&o.deliveryOutcome()==null&&o.harOutcome()==null&&
            o.trafficOutcome()==null&&o.readinessOutcome()==null&&o.passagesOutcome()==null&&o.videoOutcome()==null&&o.manifestOutcome()==null&&
            o.canonryAgentJourneyOutcome()==null&&o.evidence().size()<=MAX_PAIRS);
        int prev=0;
        if(source==null){require(o.evidence().isEmpty()&&o.equals(result(ABSENT,List.of())));return;}
        var s=source.serpCorpus();validateSnapshot(s,plan.createdAt(),plan.maxAgeDays());
        require(serpCorpusSnapshot(s).equals(source)&&plan.configVersionId().equals(s.configVersionId())&&o.evidence().size()<=s.receiptSummary().freshComparablePairCount());
        for(var ref:o.evidence()){
            require(SOURCE.equals(ref.source())&&s.importId().equals(ref.importId())&&KIND.equals(ref.kind())&&ref.ordinal()!=null&&
                ref.ordinal()>prev&&ref.ordinal()<=s.receiptSummary().selectedPairCount());
            prev=ref.ordinal();
            boolean eligiblePair=false;var statuses=s.receiptSummary().memberStatuses();int n=statuses.size();
            for(int i=1;i<=n;i++)for(int j=i+1;j<=n;j++)if(pairOrdinal(n,i,j)==prev){
                var l=statuses.get(i-1);var r=statuses.get(j-1);
                eligiblePair=l.eligibleDepth10()&&l.freshAtPlan()&&r.eligibleDepth10()&&r.freshAtPlan();
            }
            require(eligiblePair);
        }
        String reason=s.receiptSummary().freshEligibleCount()<2?INSUFFICIENT:o.evidence().isEmpty()?NO_OVERLAP:POSITIVE;
        require(o.equals(result(reason,o.evidence())));
    }
}
