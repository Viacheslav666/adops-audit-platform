package ru.adops.app.connector.serp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.*;
import java.util.*;
import static ru.adops.app.connector.serp.SerpAdvancedReportParser.digest;

/** Source-only projection of independent, already-proved original V045 receipts. */
@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonPropertyOrder({"receiptId","workspaceId","projectId","configVersionId","catalogVersionId","expectedOriginSha256","source","sourceVersion","normalizerRevision","bindingRevision","sourceTrust","populationCoverageKnown","authorizesMetricPass","nativeApiVersion","searchDomainSha256","locationCode","languageCode","device","os","declaredUtcDay","observedAtMin","observedAtMax","coreCount","eligibleDepth10Count","coreSha256","sourceSetSha256","members","normalizedSha256"})
public record SerpCorpusReceipt(UUID receiptId,UUID workspaceId,UUID projectId,UUID configVersionId,
    String catalogVersionId,String expectedOriginSha256,String source,String sourceVersion,String normalizerRevision,
    String bindingRevision,String sourceTrust,boolean populationCoverageKnown,boolean authorizesMetricPass,
    String nativeApiVersion,String searchDomainSha256,int locationCode,String languageCode,String device,String os,
    String declaredUtcDay,String observedAtMin,String observedAtMax,int coreCount,int eligibleDepth10Count,
    String coreSha256,String sourceSetSha256,List<Member> members,String normalizedSha256) {

    public static final String CATALOG="2026-12-23-v1", SOURCE="SERP_ADVANCED_CORPUS_OWNER",
        VERSION="owner-selection-v1", NORMALIZER="retained-serp-top10-corpus-v1",
        BINDING="serp-corpus-binding-v1", TRUST="OWNER_UPLOADED_UNVERIFIED";
    public static final int MAX_MEMBERS=10, MAX_SOURCE_BYTES=2097152;
    private static final Instant LAST_MICRO=Instant.parse("9999-12-31T23:59:59.999999Z");
    public SerpCorpusReceipt { members=List.copyOf(members); }
    @Override public String toString(){return "SerpCorpusReceipt[redacted]";}

    @JsonPropertyOrder({"importId","normalizedSha256"})
    public record Selection(UUID importId,String normalizedSha256){
        @Override public String toString(){return "SerpCorpusSelection[redacted]";}
    }
    public record Original(UUID importId,Instant importCreatedAt,SerpAdvancedReportParser.Receipt receipt){
        @Override public String toString(){return "SerpCorpusOriginal[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonPropertyOrder({"itemOrdinal","rankGroup","rankAbsolute","page","position","url"})
    public record Row(int itemOrdinal,int rankGroup,int rankAbsolute,int page,String position,SerpAdvancedReportParser.Url url){}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonPropertyOrder({"importId","normalizedSha256","querySha256","observedAt","importCreatedAt","spellState","nativeItemsState","eligibleDepth10","eligibilityReason","rows"})
    public record Member(UUID importId,String normalizedSha256,String querySha256,String observedAt,String importCreatedAt,
        String spellState,String nativeItemsState,boolean eligibleDepth10,String eligibilityReason,List<Row> rows){
        public Member {rows=List.copyOf(rows);}
    }
    public enum Rejection { SOURCE_UNAVAILABLE,SOURCE_DIGEST_MISMATCH,CONTEXT_MISMATCH,DUPLICATE_QUERY,INTEGRITY }
    public static final class Problem extends RuntimeException {
        private final Rejection reason;
        Problem(Rejection reason){super(reason.name(),null,false,false);this.reason=reason;}
        public Rejection reason(){return reason;}
    }
    static Problem integrity(){return new Problem(Rejection.INTEGRITY);}
    public static boolean validSha(String h){return h!=null&&h.matches("[a-f0-9]{64}")&&!SerpAdvancedReportParser.EMPTY_SHA.equals(h);}
    public static String time(Instant i){
        if(i==null||i.isBefore(Instant.EPOCH)||i.isAfter(LAST_MICRO)||i.getNano()%1000!=0)throw integrity();
        return SerpAdvancedReportParser.timestamp(i);
    }
    public static List<Selection> canonicalSelection(List<Selection> input){
        if(input==null||input.size()<2||input.size()>MAX_MEMBERS)throw integrity();
        var ids=new HashSet<UUID>();
        for(var s:input)if(s==null||s.importId()==null||!ids.add(s.importId())||!validSha(s.normalizedSha256()))throw integrity();
        return input.stream().sorted(Comparator.comparing(s->s.importId().toString())).toList();
    }

    /** Caller passes only individually decoded and independently envelope-proved originals. */
    public static SerpCorpusReceipt derive(UUID ws,UUID p,UUID cfg,String cat,String originHash,UUID preview,
        List<Selection> picked,List<Original> originals,Instant asOf) {
        time(asOf);
        if(ws==null||p==null||cfg==null||preview==null||!CATALOG.equals(cat)||!validSha(originHash))throw integrity();
        var ordered=canonicalSelection(picked);
        var byId=new HashMap<UUID,Original>();
        for(var o:originals)if(o==null||o.importId()==null||o.receipt()==null||byId.put(o.importId(),o)!=null)throw integrity();
        if(byId.size()!=ordered.size())throw new Problem(Rejection.SOURCE_UNAVAILABLE);
        var members=new ArrayList<Member>();
        var queries=new HashSet<String>();
        SerpAdvancedReportParser.Receipt first=null;
        String day=null,min=null,max=null;
        for(var s:ordered){
            Original o=byId.get(s.importId());
            if(o==null)throw new Problem(Rejection.SOURCE_UNAVAILABLE);
            var r=o.receipt();
            if(!ws.equals(r.workspaceId())||!p.equals(r.projectId())||!cfg.equals(r.configVersionId())||
               !cat.equals(r.catalogVersionId())||!originHash.equals(r.expectedOriginSha256())||
               o.importCreatedAt()==null||o.importCreatedAt().isAfter(asOf)||Instant.parse(r.observedAt()).isAfter(o.importCreatedAt())||
               r.items().size()>100||!validSha(r.querySha256())||!validSha(r.normalizedSha256()))throw integrity();
            if(!s.normalizedSha256().equals(r.normalizedSha256()))throw new Problem(Rejection.SOURCE_DIGEST_MISMATCH);
            String date=Instant.parse(r.observedAt()).atOffset(ZoneOffset.UTC).toLocalDate().toString();
            if(first==null){first=r;day=date;min=r.observedAt();max=r.observedAt();}
            else if(!day.equals(date)||!sameContext(first,r))throw new Problem(Rejection.CONTEXT_MISMATCH);
            if(!queries.add(r.querySha256()))throw new Problem(Rejection.DUPLICATE_QUERY);
            if(r.observedAt().compareTo(min)<0)min=r.observedAt();
            if(r.observedAt().compareTo(max)>0)max=r.observedAt();
            List<Row> rows=r.items().stream().filter(i->"ORGANIC".equals(i.type())&&i.rankGroup()>=1&&i.rankGroup()<=10)
                .map(i->new Row(i.itemOrdinal(),i.rankGroup(),i.rankAbsolute(),i.page(),i.position(),i.url())).toList();
            String reason=reason(r.nativeItemsState(),r.spellState(),rows);
            members.add(new Member(o.importId(),r.normalizedSha256(),r.querySha256(),r.observedAt(),time(o.importCreatedAt()),
                r.spellState(),r.nativeItemsState(),reason==null,reason,rows));
        }
        members.sort(Comparator.comparing(Member::querySha256).thenComparing(m->m.importId().toString()));
        int eligible=(int)members.stream().filter(Member::eligibleDepth10).count();
        var core=new ArrayList<String>(List.of("serp-corpus-core-v1",ws.toString(),p.toString(),cat,originHash,
            first.nativeApiVersion(),first.searchDomainSha256(),Integer.toString(first.locationCode()),
            first.languageCode(),first.device(),first.os(),Integer.toString(members.size())));
        members.forEach(m->core.add(m.querySha256()));
        var set=new ArrayList<String>(List.of("serp-corpus-source-set-v1",ws.toString(),p.toString(),cfg.toString(),cat,Integer.toString(ordered.size())));
        ordered.forEach(s->{set.add(s.importId().toString());set.add(s.normalizedSha256());});
        String coreHash=digest(core.toArray(String[]::new)),setHash=digest(set.toArray(String[]::new));
        var payload=new SerpCorpusReceipt(preview,ws,p,cfg,cat,originHash,SOURCE,VERSION,NORMALIZER,BINDING,TRUST,false,false,
            first.nativeApiVersion(),first.searchDomainSha256(),first.locationCode(),first.languageCode(),first.device(),first.os(),
            day,min,max,members.size(),eligible,coreHash,setHash,members,null);
        String normalized=payload.normalizedDigest();
        return new SerpCorpusReceipt(preview,ws,p,cfg,cat,originHash,SOURCE,VERSION,NORMALIZER,BINDING,TRUST,false,false,
            first.nativeApiVersion(),first.searchDomainSha256(),first.locationCode(),first.languageCode(),first.device(),first.os(),
            day,min,max,members.size(),eligible,coreHash,setHash,members,normalized);
    }
    private static boolean sameContext(SerpAdvancedReportParser.Receipt a,SerpAdvancedReportParser.Receipt b){
        return a.source().equals(b.source())&&a.sourceVersion().equals(b.sourceVersion())&&a.normalizerRevision().equals(b.normalizerRevision())
            &&a.bindingRevision().equals(b.bindingRevision())&&a.adapterRevision().equals(b.adapterRevision())
            &&a.nativeApiVersion().equals(b.nativeApiVersion())&&a.searchDomainSha256().equals(b.searchDomainSha256())
            &&a.locationCode()==b.locationCode()&&a.languageCode().equals(b.languageCode())&&a.device().equals(b.device())&&a.os().equals(b.os());
    }
    public static String reason(String nativeState,String spell,List<Row> rows){
        if(!"ARRAY_RETAINED".equals(nativeState))return "NATIVE_ITEMS_NOT_RETAINED";
        if(!"NONE_REPORTED".equals(spell))return "QUERY_CORRECTION_REPORTED";
        var ranks=new TreeMap<Integer,Row>();
        for(var row:rows)if(ranks.put(row.rankGroup(),row)!=null)return "DUPLICATE_RANK_GROUP";
        for(int i=1;i<=10;i++)if(!ranks.containsKey(i))return "MISSING_RANK_GROUP";
        if(ranks.values().stream().anyMatch(r->r.url()==null||!"USABLE".equals(r.url().state())))return "NON_USABLE_URL";
        int ordinal=0,absolute=0;
        for(var row:ranks.values()){
            if(row.itemOrdinal()<=ordinal||row.rankAbsolute()<=absolute)return "RANK_ORDER_INCONSISTENT";
            ordinal=row.itemOrdinal();absolute=row.rankAbsolute();
        }
        return null;
    }
    private static void values(List<String> sink,Object... fields){
        for(Object value:fields)sink.add(value==null?null:value instanceof Boolean b?(b?"1":"0"):value.toString());
    }
    String normalizedDigest(){
        var v=new ArrayList<String>();
        values(v,"serp-corpus-normalized-v1",receiptId,workspaceId,projectId,configVersionId,catalogVersionId,expectedOriginSha256,
            source,sourceVersion,normalizerRevision,bindingRevision,sourceTrust,populationCoverageKnown,authorizesMetricPass,
            nativeApiVersion,searchDomainSha256,locationCode,languageCode,device,os,declaredUtcDay,observedAtMin,observedAtMax,
            coreCount,eligibleDepth10Count,coreSha256,sourceSetSha256,members.size());
        for(var m:members){
            values(v,"1",m.importId(),m.normalizedSha256(),m.querySha256(),m.observedAt(),m.importCreatedAt(),m.spellState(),
                m.nativeItemsState(),m.eligibleDepth10(),m.eligibilityReason(),m.rows().size());
            for(var row:m.rows()){
                values(v,"1",row.itemOrdinal(),row.rankGroup(),row.rankAbsolute(),row.page(),row.position(),"1",
                    row.url().state(),row.url().urlSha256(),row.url().hostSha256());
            }
        }
        return digest(v.toArray(String[]::new));
    }
    public String previewHash(String actor,Instant created,Instant expiry){
        return digest("serp-corpus-preview-v1",workspaceId.toString(),projectId.toString(),configVersionId.toString(),
            catalogVersionId,actor,receiptId.toString(),time(created),time(expiry),"1","1","1",normalizedSha256);
    }
    public static String requestHash(UUID ws,UUID project,String actor,String key,UUID previewId,String previewHash){
        return digest("serp-corpus-confirm-v1",ws.toString(),project.toString(),actor,key,previewId.toString(),previewHash,"1");
    }
}
