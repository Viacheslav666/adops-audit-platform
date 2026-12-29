package ru.adops.app;

import ru.adops.app.connector.serp.SerpCorpusReceipt;
import java.time.Instant;
import java.util.*;

import static ru.adops.app.StoredImportRepository.*;

/** Retained exact-host query inventory. Hashes are local grouping keys, not evidence DTOs. */
final class SerpCorpusHostStoredEvaluator {
    private SerpCorpusHostStoredEvaluator(){}
    static final String RULE="N-14",SOURCE=SerpCorpusOverlapStoredEvaluator.SOURCE,KIND="SERP_CORPUS_HOST",
        ABSENT=SerpCorpusOverlapStoredEvaluator.ABSENT,INSUFFICIENT="FRESH_ELIGIBLE_SERP_CORPUS_MEMBER_REQUIRED",
        POSITIVE="RETAINED_SERP_CORPUS_HOST_QUERY_INVENTORY";
    static final int MAX_HOSTS=100;
    private static final List<String> MISSING=List.of("APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION",
        "APPROVED_QUERY_INVENTORY","COMPETITORS_DOMAIN_LABS_OBSERVATIONS","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
        "MANUAL_GEOGRAPHY_OFFER_AUDIENCE_REVIEW","MANUAL_INCOMPLETE_DEPTH_REVIEW","MANUAL_RELEVANT_COMPETITOR_SELECTION",
        "REPRESENTATIVE_SERP_COVERAGE","VERIFIED_QUERY_CLUSTER_MEMBERSHIP");
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("INVALID_STORED_SOURCE");}
    private static void require(boolean valid){if(!valid)throw invalid();}
    record HostMember(int memberOrdinal,String observedAt,List<Integer> itemOrdinals){
        HostMember{itemOrdinals=List.copyOf(itemOrdinals);}
    }
    record Host(int hostOrdinal,int matchedQueryCount,List<HostMember> memberMatches){
        Host{memberMatches=List.copyOf(memberMatches);}
    }

    /** Called only by fromProven with the independently verified V071 receipt and frozen statuses. */
    static List<Host> derive(List<SerpCorpusReceipt.Member> members,SerpCorpusOverlapStoredEvaluator.ReceiptSummary summary){
        var statuses=summary.memberStatuses();
        require(members.size()==statuses.size());
        var roster=new TreeMap<String,List<HostMember>>();
        for(int i=0;i<members.size();i++){
            var status=statuses.get(i);var member=members.get(i);
            if(!status.eligibleDepth10())continue;
            require(member.rows().size()==10);
            var grouped=new TreeMap<String,List<Integer>>();
            int rank=0,previousOrdinal=0,previousAbsolute=0;
            for(var row:member.rows()){
                require(row.itemOrdinal()>previousOrdinal&&row.itemOrdinal()<=500&&row.rankGroup()==++rank&&
                    row.rankAbsolute()>previousAbsolute&&row.url()!=null&&"USABLE".equals(row.url().state())&&
                    SerpCorpusReceipt.validSha(row.url().urlSha256())&&SerpCorpusReceipt.validSha(row.url().hostSha256()));
                previousOrdinal=row.itemOrdinal();previousAbsolute=row.rankAbsolute();
                grouped.computeIfAbsent(row.url().hostSha256(),h->new ArrayList<>()).add(row.itemOrdinal());
            }
            for(var entry:grouped.entrySet()){
                var matches=roster.computeIfAbsent(entry.getKey(),h->new ArrayList<>());
                if(status.freshAtPlan())matches.add(new HostMember(status.ordinal(),status.observedAt(),entry.getValue()));
            }
        }
        require(roster.size()<=10*summary.eligibleDepth10Count());
        var hosts=new ArrayList<Host>();int ordinal=0;
        for(var matches:roster.values()){
            ordinal++;
            if(!matches.isEmpty())hosts.add(new Host(ordinal,matches.size(),matches));
        }
        validateHosts(hosts,summary);
        return List.copyOf(hosts);
    }
    static void validateHost(Host host){
        require(host!=null&&host.hostOrdinal()>=1&&host.hostOrdinal()<=MAX_HOSTS&&host.matchedQueryCount()>=1&&
            host.matchedQueryCount()<=10&&host.matchedQueryCount()==host.memberMatches().size());
        int prevMember=0;
        for(var member:host.memberMatches()){
            require(member!=null&&member.memberOrdinal()>prevMember&&member.memberOrdinal()<=10);
            prevMember=member.memberOrdinal();
            try{var t=Instant.parse(member.observedAt());require(t.getNano()==0&&t.toString().equals(member.observedAt()));SerpCorpusReceipt.time(t);}
            catch(RuntimeException e){throw invalid();}
            require(!member.itemOrdinals().isEmpty()&&member.itemOrdinals().size()<=10);
            int prevItem=0;
            for(var item:member.itemOrdinals()){require(item!=null&&item>prevItem&&item<=500);prevItem=item;}
        }
    }
    static void validateHosts(List<Host> hosts,SerpCorpusOverlapStoredEvaluator.ReceiptSummary summary){
        int f=summary.freshEligibleCount();
        require(hosts.size()<=MAX_HOSTS&&hosts.size()<=10*f&&(f==0)==hosts.isEmpty());
        var seen=new HashMap<Integer,Set<Integer>>();int prev=0;
        for(var host:hosts){
            validateHost(host);
            require(host.hostOrdinal()>prev&&host.hostOrdinal()<=10*summary.eligibleDepth10Count()&&host.matchedQueryCount()<=f);
            prev=host.hostOrdinal();
            for(var member:host.memberMatches()){
                require(member.memberOrdinal()<=summary.coreCount());
                var status=summary.memberStatuses().get(member.memberOrdinal()-1);
                require(status.eligibleDepth10()&&status.freshAtPlan()&&status.observedAt().equals(member.observedAt()));
                var items=seen.computeIfAbsent(member.memberOrdinal(),k->new HashSet<>());
                for(var item:member.itemOrdinals())require(items.add(item));
            }
        }
        for(var status:summary.memberStatuses())if(status.eligibleDepth10()&&status.freshAtPlan())
            require(seen.getOrDefault(status.ordinal(),Set.of()).size()==10);
        require(seen.size()==f);
    }

    static Outcome outcome(Plan plan,SourceData data){
        if(data==null)return result(ABSENT,List.of());
        SerpCorpusOverlapStoredEvaluator.requireCorpus(plan,data);
        var verified=data.serpCorpus();var summary=verified.snapshot().receiptSummary();
        validateHosts(verified.hosts(),summary);
        var refs=verified.hosts().stream().map(h->new EvidenceRef(SOURCE,verified.snapshot().importId(),KIND,h.hostOrdinal())).toList();
        return result(summary.freshEligibleCount()==0?INSUFFICIENT:POSITIVE,refs);
    }
    private static Outcome result(String reason,List<EvidenceRef> refs){
        var missing=new TreeSet<>(MISSING);
        switch(reason){
            case ABSENT->missing.add("OWNER_SELECTED_SERP_CORPUS");
            case INSUFFICIENT->missing.add("FRESH_ELIGIBLE_SERP_CORPUS_MEMBER");
            case POSITIVE->{}
            default->throw invalid();
        }
        return new Outcome(RULE,"COMPLETED",refs.isEmpty()?"NO_DATA":"PARTIAL",false,List.of(reason),List.copyOf(missing),refs,refs.size(),0);
    }
    static void validateResult(Plan plan,Outcome o,SourceSnapshot source){
        require(o!=null&&RULE.equals(o.ruleId())&&!o.complete()&&"COMPLETED".equals(o.status())&&o.witnessGroups()==null&&o.jointWitnessGroups()==null&&
            o.browserOutcome()==null&&o.canonryOutcome()==null&&o.serpOutcome()==null&&o.deliveryOutcome()==null&&o.harOutcome()==null&&
            o.trafficOutcome()==null&&o.readinessOutcome()==null&&o.passagesOutcome()==null&&o.videoOutcome()==null&&o.manifestOutcome()==null&&
            o.canonryAgentJourneyOutcome()==null&&o.evidence().size()<=MAX_HOSTS);
        if(source==null){require(o.evidence().isEmpty()&&o.equals(result(ABSENT,List.of())));return;}
        var s=source.serpCorpus();SerpCorpusOverlapStoredEvaluator.validateSnapshot(s,plan.createdAt(),plan.maxAgeDays());
        int f=s.receiptSummary().freshEligibleCount();
        require(serpCorpusSnapshot(s).equals(source)&&plan.configVersionId().equals(s.configVersionId())&&o.evidence().size()<=10*f&&
            (f==0)==o.evidence().isEmpty());
        int prev=0;
        for(var ref:o.evidence()){
            require(SOURCE.equals(ref.source())&&s.importId().equals(ref.importId())&&KIND.equals(ref.kind())&&ref.ordinal()!=null&&
                ref.ordinal()>prev&&ref.ordinal()<=10*s.receiptSummary().eligibleDepth10Count());prev=ref.ordinal();
        }
        require(o.equals(result(f==0?INSUFFICIENT:POSITIVE,o.evidence())));
    }
}
