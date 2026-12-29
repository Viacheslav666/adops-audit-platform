package ru.adops.app;

import ru.adops.app.connector.serp.SerpCorpusReceipt;
import java.time.Instant;
import java.util.*;

import static ru.adops.app.StoredImportRepository.*;

/** Retained organic rank-group witnesses only. Raw identities are local grouping keys, not evidence DTOs. */
final class SerpCorpusMemberRanksStoredEvaluator {
    private SerpCorpusMemberRanksStoredEvaluator(){}
    static final String RULE="N-15",SOURCE=SerpCorpusOverlapStoredEvaluator.SOURCE,KIND="SERP_CORPUS_MEMBER_RANKS",
        ABSENT=SerpCorpusOverlapStoredEvaluator.ABSENT,INSUFFICIENT=SerpCorpusHostStoredEvaluator.INSUFFICIENT,
        POSITIVE="RETAINED_SERP_CORPUS_MEMBER_HOST_BEST_RANKS";
    static final int MAX_MEMBERS=10;
    private static final List<String> MISSING=List.of("APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION",
        "APPROVED_QUERY_INVENTORY","APPROVED_RELEVANT_COMPETITOR_SET","GEO_AI_OVERVIEW_CITATION_OBSERVATIONS",
        "INDEPENDENT_NATIVE_REPORT_VERIFICATION","MANUAL_INCOMPLETE_DEPTH_REVIEW","OPENSEO_SAVED_KEYWORDS_SNAPSHOT",
        "VERIFIED_COMPARABLE_QUERY_PERIODS","VERIFIED_VISIBILITY_DENOMINATORS");
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("INVALID_STORED_SOURCE");}
    private static void require(boolean valid){if(!valid)throw invalid();}
    record RankRow(int rankGroup,int itemOrdinal){}
    record HostMatch(int hostOrdinal,int minRankGroup,int bestItemOrdinal,List<RankRow> rows){
        HostMatch{rows=List.copyOf(rows);}
    }
    record MemberRanks(int memberOrdinal,String observedAt,List<HostMatch> hostMatches){
        MemberRanks{hostMatches=List.copyOf(hostMatches);}
    }
    private record Membership(int hostOrdinal,int memberOrdinal,String observedAt,int itemOrdinal){}

    /** Only the independently proved V071 members and frozen statuses enter this bounded derivation.
     * The sorted full eligible roster includes stale members before fresh witnesses are selected. */
    static List<MemberRanks> derive(List<SerpCorpusReceipt.Member> members,SerpCorpusOverlapStoredEvaluator.ReceiptSummary summary){
        var statuses=summary.memberStatuses();
        require(members.size()==statuses.size());
        var roster=new TreeSet<String>();
        var freshGroups=new TreeMap<Integer,Map<String,List<RankRow>>>();
        for(int i=0;i<members.size();i++){
            var status=statuses.get(i);var member=members.get(i);
            if(!status.eligibleDepth10())continue;
            require(member.rows().size()==10);
            var grouped=new TreeMap<String,List<RankRow>>();
            int rank=0,previousItem=0,previousAbsolute=0;
            for(var row:member.rows()){
                require(row.itemOrdinal()>previousItem&&row.itemOrdinal()<=500&&row.rankGroup()==++rank&&
                    row.rankAbsolute()>previousAbsolute&&row.url()!=null&&"USABLE".equals(row.url().state())&&
                    SerpCorpusReceipt.validSha(row.url().urlSha256())&&SerpCorpusReceipt.validSha(row.url().hostSha256()));
                previousItem=row.itemOrdinal();previousAbsolute=row.rankAbsolute();
                roster.add(row.url().hostSha256());
                if(status.freshAtPlan())grouped.computeIfAbsent(row.url().hostSha256(),h->new ArrayList<>()).add(new RankRow(row.rankGroup(),row.itemOrdinal()));
            }
            if(status.freshAtPlan())freshGroups.put(status.ordinal(),grouped);
        }
        require(roster.size()<=10*summary.eligibleDepth10Count());
        var ordinals=new HashMap<String,Integer>();int ordinal=0;
        for(var hash:roster)ordinals.put(hash,++ordinal);
        var result=new ArrayList<MemberRanks>();
        for(var member:freshGroups.entrySet()){
            var matches=new ArrayList<HostMatch>();
            for(var group:member.getValue().entrySet()){
                var rows=group.getValue();var best=rows.getFirst();
                matches.add(new HostMatch(ordinals.get(group.getKey()),best.rankGroup(),best.itemOrdinal(),rows));
            }
            matches.sort(Comparator.comparingInt(HostMatch::hostOrdinal));
            result.add(new MemberRanks(member.getKey(),statuses.get(member.getKey()-1).observedAt(),matches));
        }
        validateMembers(result,summary);
        return List.copyOf(result);
    }
    static void validateMemberRanks(MemberRanks member){
        require(member!=null&&member.memberOrdinal()>=1&&member.memberOrdinal()<=MAX_MEMBERS&&
            !member.hostMatches().isEmpty()&&member.hostMatches().size()<=10);
        try{var t=Instant.parse(member.observedAt());require(t.getNano()==0&&t.toString().equals(member.observedAt()));SerpCorpusReceipt.time(t);}
        catch(RuntimeException e){throw invalid();}
        int prevHost=0;var byRank=new TreeMap<Integer,Integer>();var items=new HashSet<Integer>();
        for(var group:member.hostMatches()){
            require(group!=null&&group.hostOrdinal()>prevHost&&group.hostOrdinal()<=SerpCorpusHostStoredEvaluator.MAX_HOSTS&&
                !group.rows().isEmpty()&&group.rows().size()<=10);
            prevHost=group.hostOrdinal();
            var best=group.rows().getFirst();
            require(best!=null&&group.minRankGroup()==best.rankGroup()&&group.bestItemOrdinal()==best.itemOrdinal());
            int prevRank=0;
            for(var row:group.rows()){
                require(row!=null&&row.rankGroup()>prevRank&&row.rankGroup()<=10&&row.itemOrdinal()>=1&&row.itemOrdinal()<=500&&
                    byRank.put(row.rankGroup(),row.itemOrdinal())==null&&items.add(row.itemOrdinal()));
                prevRank=row.rankGroup();
            }
        }
        require(byRank.size()==10&&items.size()==10);
        int expectedRank=0,prevItem=0;
        for(var entry:byRank.entrySet()){
            require(entry.getKey()==++expectedRank&&entry.getValue()>prevItem);
            prevItem=entry.getValue();
        }
    }
    static void validateMembers(List<MemberRanks> members,SerpCorpusOverlapStoredEvaluator.ReceiptSummary summary){
        var statuses=summary.memberStatuses();int f=summary.freshEligibleCount();
        require(members.size()==f&&f<=MAX_MEMBERS);
        var expected=statuses.stream().filter(s->s.eligibleDepth10()&&s.freshAtPlan()).toList();
        require(expected.size()==f);
        for(int i=0;i<f;i++){
            var member=members.get(i);var status=expected.get(i);
            validateMemberRanks(member);
            require(member.memberOrdinal()==status.ordinal()&&member.observedAt().equals(status.observedAt())&&member.memberOrdinal()<=summary.coreCount());
            for(var host:member.hostMatches())require(host.hostOrdinal()<=10*summary.eligibleDepth10Count());
        }
    }
    /** Both projections derive from original rows. Their closed tuple partitions must agree exactly. */
    static void validateHostPartition(List<MemberRanks> members,List<SerpCorpusHostStoredEvaluator.Host> hosts){
        var ranks=new HashSet<Membership>();var inventory=new HashSet<Membership>();
        for(var member:members)for(var host:member.hostMatches())for(var row:host.rows())
            require(ranks.add(new Membership(host.hostOrdinal(),member.memberOrdinal(),member.observedAt(),row.itemOrdinal())));
        for(var host:hosts)for(var member:host.memberMatches())for(var item:member.itemOrdinals())
            require(inventory.add(new Membership(host.hostOrdinal(),member.memberOrdinal(),member.observedAt(),item)));
        require(ranks.equals(inventory));
    }
    static Outcome outcome(Plan plan,SourceData data){
        if(data==null)return result(ABSENT,List.of());
        SerpCorpusOverlapStoredEvaluator.requireCorpus(plan,data);
        var verified=data.serpCorpus();var summary=verified.snapshot().receiptSummary();
        validateMembers(verified.memberRanks(),summary);
        if(StoredImportEvaluator.hostRule(plan.evaluatorRevision(),SerpCorpusHostStoredEvaluator.RULE)&&plan.ruleIds().contains(SerpCorpusHostStoredEvaluator.RULE))
            validateHostPartition(verified.memberRanks(),verified.hosts());
        var refs=verified.memberRanks().stream().map(m->new EvidenceRef(SOURCE,verified.snapshot().importId(),KIND,m.memberOrdinal())).toList();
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
            o.canonryAgentJourneyOutcome()==null&&o.evidence().size()<=MAX_MEMBERS);
        if(source==null){require(o.evidence().isEmpty()&&o.equals(result(ABSENT,List.of())));return;}
        var s=source.serpCorpus();SerpCorpusOverlapStoredEvaluator.validateSnapshot(s,plan.createdAt(),plan.maxAgeDays());
        int f=s.receiptSummary().freshEligibleCount();
        var refs=s.receiptSummary().memberStatuses().stream().filter(m->m.eligibleDepth10()&&m.freshAtPlan())
            .map(m->new EvidenceRef(SOURCE,s.importId(),KIND,m.ordinal())).toList();
        require(serpCorpusSnapshot(s).equals(source)&&plan.configVersionId().equals(s.configVersionId())&&refs.size()==f&&
            o.equals(result(f==0?INSUFFICIENT:POSITIVE,refs)));
    }
}
