package ru.adops.app;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.adops.app.connector.serp.SerpAdvancedReportParser;
import ru.adops.app.connector.serp.SerpAdvancedReportParserTest;
import ru.adops.app.connector.serp.SerpAdvancedReportParser.*;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static ru.adops.app.StoredImportRepository.*;

/** Only synthetic local input. Native workflow masks come from the original Python
 * normalizer; pure mathematical vectors are explicitly synthetic normalized owner masks. */
final class N08NativeFixture {
    static final String RULE="N-08",REV="stored-import-evaluator-v41",SOURCE="SERP_ADVANCED_OWNER",KIND="SERP_N08_ORGANIC_ROW",
        OWN_ROLE="OWN_DECLARED_TARGET",PEER_ROLE="NONMATCHING_EXACT_HOST_CANDIDATE",
        OWN="https://example.com/n08-own",OTHER="https://example.com/n08-other",
        ABSENT="OWNER_SELECTED_N08_SERP_REPORT_REQUIRED",STALE="N08_FRESH_SERP_REPORT_REQUIRED",CORRECTED="N08_SERP_QUERY_CORRECTION_REPORTED",
        EMPTY="N08_NO_RETAINED_TOP10_ORGANIC_ROWS",AMBIGUOUS="N08_AMBIGUOUS_URL_HOST_DECLARATION",UNDECLARED="N08_OWNER_TARGET_COMMITMENT_REQUIRED",
        NO_OWN="N08_NO_RETAINED_DECLARED_OWN_TARGET",MULTIPLE="N08_MULTIPLE_RETAINED_DECLARED_OWN_TARGETS",INSUFFICIENT="N08_INSUFFICIENT_EXTERNAL_HOST_CANDIDATES",
        POS="RETAINED_N08_TOP10_ORGANIC_CANDIDATES";
    static final Map<String,String> EXTRA=Map.of(ABSENT,"OWNER_SELECTED_SERP_REPORT",STALE,"FRESH_COMPATIBLE_SERP_REPORT",
        CORRECTED,"UNCORRECTED_REPORTED_QUERY_CONTEXT",EMPTY,"RETAINED_TOP10_USABLE_ORGANIC_ROWS",AMBIGUOUS,"CONSISTENT_RETAINED_URL_HOST_DECLARATIONS",
        UNDECLARED,"OWNER_DECLARED_TARGET_URL_COMMITMENT",NO_OWN,"RETAINED_DECLARED_OWN_TARGET",MULTIPLE,"UNAMBIGUOUS_RETAINED_OWN_TARGET",
        INSUFFICIENT,"THREE_TO_FIVE_RETAINED_EXTERNAL_HOST_CANDIDATES");
    static final List<String> MISSING=List.of("AI_OVERVIEW_REFERENCE_SCOPE_REVIEW","APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","COMPARABLE_PAGE_SELECTION_REVIEW",
        "CONTENT_BLOCK_COMPARISON","INDEPENDENT_NATIVE_SERP_VERIFICATION","OWN_PAGE_CONTENT_EVIDENCE","PEER_PAGE_CONTENT_EVIDENCE","REPRESENTATIVE_SERP_COVERAGE",
        "ROBOTS_AND_ACCESS_VERIFICATION","VERIFIED_QUERY_INTENT_MATCH","VERIFIED_URL_ORIGIN_AND_OWNERSHIP");
    static List<String> missing(String reason){var result=new TreeSet<>(MISSING);if(!POS.equals(reason))result.add(Objects.requireNonNull(EXTRA.get(reason)));return List.copyOf(result);}
    static final UUID WS=SerpAdvancedReportParserTest.WS,PROJECT=SerpAdvancedReportParserTest.PROJECT,CONFIG=SerpAdvancedReportParserTest.CONFIG,
        PREVIEW=SerpAdvancedReportParserTest.RECEIPT_ID,IMPORT=new UUID(0,5);
    static final Instant OBS=Instant.parse("2026-01-01T00:00:00Z"),PARSED=OBS.plusSeconds(1),CREATED=OBS.plusSeconds(2),IMPORTED=OBS.plusSeconds(3),NOW=OBS.plusSeconds(3600);
    static final String ORIGIN="https://example.com",HOST_HASH=sha("example.com"),ORIGIN_HASH=sha(ORIGIN),HASH="a".repeat(64),CATALOG=SerpAdvancedReportParser.CATALOG;
    static final ObjectMapper J=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    static String sha(String x){return SerpAdvancedReportParser.shaUtf8(x);}
    static ObjectNode row(int ordinal,int group,int absolute,String url,String host){
        var r=J.createObjectNode().put("itemOrdinal",ordinal).put("type","ORGANIC").put("rankGroup",group).put("rankAbsolute",absolute)
            .put("page",ordinal%2==0?2:1).put("position",ordinal%2==0?"RIGHT":"LEFT");
        var u=r.putObject("url");
        if(url==null)u.put("state","UNAVAILABLE").putNull("urlSha256").putNull("hostSha256");
        else u.put("state","USABLE").put("urlSha256",sha(url)).put("hostSha256",sha(host));
        r.putNull("details");return r;
    }
    static ObjectNode own(int ordinal,int group,int absolute){return row(ordinal,group,absolute,OWN,"example.com");}
    static ObjectNode peer(int ordinal,int group,int absolute,int host,int page){String h="peer-"+host+".example.com";return row(ordinal,group,absolute,"https://"+h+"/page-"+page,h);}
    static ObjectNode normalized(List<ObjectNode> rows,boolean corrected)throws Exception{
        var r=(ObjectNode)J.readTree(SerpAdvancedReportParserTest.fixtureBytes());
        r.put("nativeItemsCount",rows.isEmpty()?0:rows.getLast().path("itemOrdinal").asInt());
        var a=r.putArray("items");rows.forEach(a::add);
        r.put("observedAt",OBS.toString());
        if(corrected)r.put("spellState","CORRECTION_REPORTED").put("correctionType","DID_YOU_MEAN").put("correctedQuerySha256",sha("synthetic-query-correction"));
        return r;
    }
    static byte[] nativeMask(String variant,String id,Instant observed)throws Exception{
        var script=Path.of("..","scripts","synthetic_n08_organic_candidates_fixture.py").toAbsolutePath().normalize();
        var process=new ProcessBuilder("python3","-B",script.toString(),"--variant",variant,"--query-id",id,"--observed-at",observed.toString())
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try{byte[] data=process.getInputStream().readNBytes(524289);assertTrue(process.waitFor(20,TimeUnit.SECONDS));assertEquals(0,process.exitValue());assertTrue(data.length>0&&data.length<=524288);return data;}
        finally{if(process.isAlive())process.destroyForcibly();}
    }
    static SourceData data(ObjectNode masked,Instant at,int age)throws Exception{
        var binding=new SerpAdvancedReportParser.Binding(WS,PROJECT,CONFIG,CATALOG,ORIGIN);
        var r=SerpAdvancedReportParser.parse(binding,PREVIEW,PARSED,J.writeValueAsBytes(masked));
        var context=new SerpAdvancedStoredEvaluator.Context(WS,PROJECT,CONFIG,CATALOG,IMPORT,at,age,ORIGIN_HASH,HOST_HASH);
        ObjectNode env=J.createObjectNode();ObjectNode s=env.putObject("source");
        s.put("source",SOURCE);s.put("importId",IMPORT.toString());s.put("configVersionId",CONFIG.toString());
        s.put("sourceVersion",r.sourceVersion());s.put("normalizerRevision",r.normalizerRevision());s.put("bindingRevision",r.bindingRevision());
        s.put("normalizedSha256",r.normalizedSha256());s.put("importedAt",SerpAdvancedReportParser.timestamp(IMPORTED));s.put("observationAt",SerpAdvancedReportParser.timestamp(Instant.parse(r.observedAt())));
        s.put("ageBasis",SerpAdvancedStoredEvaluator.AGE_BASIS);s.put("freshness",OBS.isBefore(context.threshold())?"STALE":"FRESH");
        s.put("sourceTrust",r.sourceTrust());s.put("declaredProjectHostSha256",HOST_HASH);s.set("receipt",SerpAdvancedReportParser.summary(r));env.set("receipt",J.valueToTree(r));
        ObjectNode proof=env.putObject("proof");proof.put("previewId",r.receiptId().toString());
        proof.put("previewCreatedAt",SerpAdvancedReportParser.timestamp(CREATED));proof.put("previewExpiresAt",SerpAdvancedReportParser.timestamp(CREATED.plusSeconds(900)));
        String hash=SerpAdvancedReportParser.previewHash(r,"owner-synthetic",CREATED,CREATED.plusSeconds(900));
        proof.put("previewHash",hash);proof.put("importCreatedAt",SerpAdvancedReportParser.timestamp(IMPORTED));
        proof.put("requestSha256",SerpAdvancedReportParser.confirmHash(WS,PROJECT,"owner-synthetic","fixture-key-12345678",PREVIEW,hash));
        var v=SerpAdvancedStoredReceiptDecoder.decode(context,env);
        return new SourceData(StoredImportRepository.serpAdvancedSnapshot(v.snapshot()),null,WS,null,null,null,null,null,v);
    }
    static Plan plan(SourceData data,Instant at,int age,List<String> important){
        var rules=data==null?List.of("N-01",RULE):List.of(RULE);
        var sources=data==null?List.of(new SourceSnapshot("GSC_QUERY_CSV",UUID.randomUUID(),CONFIG,"owner-upload-v1","synthetic",HASH,HASH,IMPORTED,OBS,"UNKNOWN","UNKNOWN")):List.of(data.source());
        return new Plan(UUID.randomUUID(),PROJECT,CONFIG,CATALOG,HASH,at,at.plusSeconds(900),rules,sources,age,important,rules,List.of(),REV);
    }
    record Oracle(String reason,int matched,List<Integer> ordinals){}
    static final Comparator<JsonNode> T=Comparator.comparingInt((JsonNode x)->x.path("rankGroup").asInt())
        .thenComparingInt(x->x.path("rankAbsolute").asInt()).thenComparingInt(x->x.path("itemOrdinal").asInt());
    static Oracle oracle(JsonNode root,List<String> important,boolean stale){
        if(root==null)return new Oracle(ABSENT,0,List.of());
        if(stale)return new Oracle(STALE,0,List.of());
        if(!"NONE_REPORTED".equals(root.path("spellState").asText()))return new Oracle(CORRECTED,0,List.of());
        var eligible=new ArrayList<JsonNode>();
        for(var item:root.path("items"))if("ORGANIC".equals(item.path("type").asText())&&item.path("rankGroup").asInt()<=10&&"USABLE".equals(item.path("url").path("state").asText()))eligible.add(item);
        if(eligible.isEmpty())return new Oracle(EMPTY,0,List.of());
        Map<String,String> hostForUrl=new HashMap<>();
        for(var item:eligible){String literal=item.path("url").path("urlSha256").asText(),host=item.path("url").path("hostSha256").asText();
            String previous=hostForUrl.putIfAbsent(literal,host);if(previous!=null&&!previous.equals(host))return new Oracle(AMBIGUOUS,0,List.of());}
        if(important.isEmpty())return new Oracle(UNDECLARED,0,List.of());
        eligible.sort(T);Set<String> seenUrls=new HashSet<>(),seenHosts=new HashSet<>();List<Integer> own=new ArrayList<>(),peers=new ArrayList<>();
        for(var item:eligible){String literal=item.path("url").path("urlSha256").asText(),host=item.path("url").path("hostSha256").asText();
            if(!seenUrls.add(literal))continue;
            if(HOST_HASH.equals(host)){if(important.contains(literal))own.add(item.path("itemOrdinal").asInt());}
            else if(seenHosts.add(host))peers.add(item.path("itemOrdinal").asInt());}
        if(own.isEmpty())return new Oracle(NO_OWN,0,List.of());
        if(own.size()!=1)return new Oracle(MULTIPLE,0,List.of());
        if(peers.size()<3)return new Oracle(INSUFFICIENT,0,List.of());
        var result=new ArrayList<>(own);result.addAll(peers.subList(0,Math.min(5,peers.size())));return new Oracle(POS,1+peers.size(),List.copyOf(result));
    }
    static List<ObjectNode> randomRows(Random gen,int count){
        var rows=new ArrayList<ObjectNode>();
        for(int i=1;i<=count;i++){int host=gen.nextInt(14),page=gen.nextInt(4),rank=1+gen.nextInt(12),abs=1+gen.nextInt(1000);
            var row=host==0?row(i*3,rank,abs,page==0?OWN:OTHER,"example.com"):
                peer(i*3,rank,abs,host,page);
            if(gen.nextInt(9)==0)row.putObject("url").put("state","UNAVAILABLE").putNull("urlSha256").putNull("hostSha256");
            rows.add(row);}
        return rows;
    }
}
