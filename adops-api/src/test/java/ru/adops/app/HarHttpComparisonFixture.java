package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

/** Independent ordered serializer and token oracle for explicit synthetic V081 test artifacts. */
final class HarHttpComparisonFixture {
    static final ObjectMapper JSON=new ObjectMapper();
    static final String CATALOG="2026-12-23-v1", ORIGIN="https://example.com";
    static final String BASE="synthetic-http-comparison-", RESOURCE="/har/devtools-ea72e560/";
    static final String SCHEMA="har-http-comparison-owner-file-v1", ADAPTER="har-http-comparison-offline-v1",
        SOURCE="HAR_HTTP_COMPARISON_OWNER", NORMALIZER="devtools-har-1.2-http-comparison-v1", BINDING="har-http-comparison-binding-v1";
    static final String CONDITIONAL="CONDITIONAL_GET", LOWER="LOWERCASE_REDIRECT";
    static final String C304="CONDITIONAL_304_REPORTED", C200="CONDITIONAL_200_REPORTED",
        L301="LOWERCASE_301_REPORTED", L200="LOWERCASE_BOTH_200_REPORTED";
    static final String PREVIEW_TIME="2026-01-03T00:00:00.123456Z", EXPIRES_TIME="2026-01-03T00:15:00.123456Z";
    static final UUID FIX_WS=UUID.fromString("00000000-0000-0000-0000-000000000001"),
        FIX_PROJECT=UUID.fromString("00000000-0000-0000-0000-000000000002"),
        FIX_CONFIG=UUID.fromString("00000000-0000-0000-0000-000000000003"),
        FIX_RECEIPT=UUID.fromString("00000000-0000-0000-0000-000000000004");
    static final List<String> FILE_KEYS=List.of("schema","adapterRevision","nativeFileSha256","nativeFileBytes","nativeHarVersion",
        "creatorProduct","expectedOriginSha256","manifestFileSha256","manifestFileBytes","nativeEntriesCount","counts","pairs");
    static final List<String> RECEIPT_KEYS=List.of("receiptId","workspaceId","projectId","configVersionId","catalogVersionId",
        "expectedOriginSha256","source","sourceVersion","normalizerRevision","bindingRevision","sourceTrust","authorizesMetricPass",
        "populationCoverageKnown","parsedAt","fileSha256","fileBytes","bindingSha256","declarationSha256","normalizedSha256",
        "nativeHarVersion","nativeFileSha256","nativeFileBytes","adapterRevision","creatorProduct","manifestFileSha256",
        "manifestFileBytes","nativeEntriesCount","counts","pairs");
    static final List<String> COUNT_KEYS=List.of("declaredPairCount","conditionalPairCount","lowercasePairCount","retainedPairCount",
        "unavailablePairCount","conditional304Count","conditional200Count","lowercase301Count","lowercaseBoth200Count");
    static final List<String> HEADER_STATES=List.of("accept","acceptLanguage","acceptEncoding","acceptCharset");
    private HarHttpComparisonFixture(){}
    static byte[] resource(String path)throws Exception{
        try(var in=HarHttpComparisonFixture.class.getResourceAsStream(RESOURCE+path)){
            if(in==null)throw new AssertionError("Missing sealed synthetic fixture: "+path);
            return in.readAllBytes();
        }
    }
    static byte[] masked(boolean extended)throws Exception{return resource(BASE+(extended?"extended-":"")+"writer-output.masked.json");}
    static byte[] nativeHar(boolean extended)throws Exception{return resource(BASE+(extended?"extended-":"")+"writer-output.har.json");}
    static byte[] manifest(boolean extended)throws Exception{return resource(BASE+(extended?"extended-":"")+"pairs.json");}
    static String sha(String s){return sha(s.getBytes(StandardCharsets.UTF_8));}
    static String sha(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(Exception e){throw new AssertionError(e);}}
    static byte[] bytes(JsonNode n){try{return JSON.writeValueAsBytes(n);}catch(Exception e){throw new AssertionError(e);}}
    static ObjectNode parse(byte[] value){try{return (ObjectNode)JSON.readTree(value);}catch(Exception e){throw new AssertionError(e);}}
    static String token(String s){return s==null?"N":"V"+s.getBytes(StandardCharsets.UTF_8).length+":"+s;}
    static String tokens(String... values){StringBuilder b=new StringBuilder();for(String v:values)b.append(token(v));return b.toString();}
    // ObjectNode insertion order explicitly supplied by the spec and preserved by fixture builders.
    static String nested(JsonNode n){
        if(n==null||n.isNull())return token(null);
        if(n.isArray()){StringBuilder b=new StringBuilder(token(Integer.toString(n.size())));for(var v:n)b.append(nested(v));return b.toString();}
        if(n.isObject()){StringBuilder b=new StringBuilder(token("1"));for(var v:n)b.append(nested(v));return b.toString();}
        return token(n.isBoolean()?(n.booleanValue()?"1":"0"):n.asText());
    }
    static String fields(JsonNode n,List<String> names){StringBuilder b=new StringBuilder();for(String k:names)b.append(nested(n.get(k)));return b.toString();}
    static String binding(ObjectNode r){return sha(token(BINDING)+fields(r,List.of("workspaceId","projectId","configVersionId","catalogVersionId","expectedOriginSha256","source","sourceVersion","normalizerRevision","bindingRevision","adapterRevision")));}
    static String declaration(ObjectNode r){return sha(tokens("har-http-comparison-declaration-v1","1","1","1","1")+fields(r,List.of("nativeHarVersion","nativeFileSha256","nativeFileBytes","adapterRevision","creatorProduct","manifestFileSha256","manifestFileBytes","nativeEntriesCount")));}
    static String normalized(ObjectNode r){return sha(token("har-http-comparison-receipt-v1")+fields(r,RECEIPT_KEYS.stream().filter(k->!k.equals("normalizedSha256")).toList()));}
    static String previewHash(ObjectNode r,String actor,String created,String expires){return sha(token("har-http-comparison-preview-v1")+fields(r,List.of("workspaceId","projectId","configVersionId","catalogVersionId"))+tokens(actor,r.path("receiptId").asText(),created,expires,r.path("normalizedSha256").asText()));}
    static String requestHash(UUID ws,UUID p,String actor,String key,UUID preview,String hash){return sha(tokens("har-http-comparison-confirm-v1",ws.toString(),p.toString(),actor,key,preview.toString(),hash,"1"));}
    static ObjectNode projectFile(ObjectNode r){
        var f=JSON.createObjectNode();for(String k:FILE_KEYS){if(k.equals("schema"))f.put(k,SCHEMA);else f.set(k,r.get(k));}return f;
    }
    static ObjectNode manifestProjection(JsonNode pairs){
        var m=JSON.createObjectNode().put("schema","har-http-comparison-pairs-v1");var a=m.putArray("pairs");
        for(var pair:pairs){var row=a.addObject();for(String k:List.of("family","firstNativeOrdinal","secondNativeOrdinal"))row.set(k,pair.get(k));}
        return m;
    }
    static ObjectNode file(ArrayNode pairs,int entries,String nativeTag){
        byte[] manifest=bytes(manifestProjection(pairs));
        var f=JSON.createObjectNode().put("schema",SCHEMA).put("adapterRevision",ADAPTER).put("nativeFileSha256",sha("unit-only-masked-"+nativeTag))
            .put("nativeFileBytes",123).put("nativeHarVersion","1.2").put("creatorProduct","WEBINSPECTOR_WEBKIT_537_36").put("expectedOriginSha256",sha(ORIGIN))
            .put("manifestFileSha256",sha(manifest)).put("manifestFileBytes",manifest.length).put("nativeEntriesCount",entries);
        f.set("counts",counts(pairs));f.set("pairs",pairs);return f;
    }
    static ObjectNode counts(JsonNode pairs){
        var c=JSON.createObjectNode();for(String k:COUNT_KEYS)c.put(k,0);
        for(var p:pairs){
            inc(c,"declaredPairCount");inc(c,p.path("family").asText().equals(CONDITIONAL)?"conditionalPairCount":"lowercasePairCount");
            if(p.path("observation").isNull()){inc(c,"unavailablePairCount");continue;}inc(c,"retainedPairCount");
            switch(p.path("outcome").asText()){
                case C304 -> inc(c,"conditional304Count");case C200 -> inc(c,"conditional200Count");
                case L301 -> inc(c,"lowercase301Count");case L200 -> inc(c,"lowercaseBoth200Count");
                default -> throw new AssertionError("Unexpected synthetic outcome");
            }
        }return c;
    }
    private static void inc(ObjectNode c,String k){c.put(k,c.path(k).asInt()+1);}
    static ObjectNode pair(String family,int first,int second,String outcome,ObjectNode observation){
        var p=JSON.createObjectNode().put("family",family).put("firstNativeOrdinal",first).put("secondNativeOrdinal",second).put("outcome",outcome);
        p.set("observation",observation==null?com.fasterxml.jackson.databind.node.NullNode.getInstance():observation);return p;
    }
    static String time(int ordinal){return String.format(Locale.ROOT,"2026-01-01T00:00:00.%03d000Z",ordinal);}
    private static ObjectNode common(int first,int second,String firstHash,String secondHash,int firstStatus,int secondStatus,boolean vary){
        var o=JSON.createObjectNode().put("firstStartedAt",time(first)).put("secondStartedAt",time(second))
            .put("firstUrlSha256",firstHash).put("secondUrlSha256",secondHash).put("firstStatus",firstStatus).put("secondStatus",secondStatus);
        for(String h:HEADER_STATES)o.put(h,vary?"SINGLE_LITERAL_MATCH":"BOTH_ABSENT");
        var names=o.putArray("varyNames");if(vary)for(String name:List.of("accept","accept-charset","accept-encoding","accept-language"))names.add(name);
        return o;
    }
    static ObjectNode conditional(int first,int second,String hash,boolean is304,boolean vary){
        var o=common(first,second,hash,hash,200,is304?304:200,vary)
            .put("baselineEtag","SINGLE_VALID_STRONG").put("baselineLastModified","SINGLE_VALID_IMF_FIXDATE")
            .put("repeatIfNoneMatch","SINGLE_LITERAL_MATCH").put("repeatIfModifiedSince","SINGLE_LITERAL_MATCH")
            .put("repeatEtag",is304?"ABSENT":"SINGLE_LITERAL_MATCH").put("repeatLastModified","SINGLE_LITERAL_MATCH")
            .put("repeatBodySize",is304?"WRITER_REPORTED_ZERO_304":"WRITER_REPORTED_POSITIVE_200");
        return pair(CONDITIONAL,first,second,is304?C304:C200,o);
    }
    static ObjectNode lower(int first,int second,String firstHash,String secondHash,boolean redirect,boolean vary){
        var o=common(first,second,firstHash,secondHash,redirect?301:200,200,vary).put("lowerDerivedUrlSha256",secondHash)
            .put("firstLocationState",redirect?"SINGLE_LITERAL_RESOLVED_TO_SECOND":"ABSENT");
        if(redirect)o.put("firstResolvedLocationSha256",secondHash);else o.putNull("firstResolvedLocationSha256");
        return pair(LOWER,first,second,redirect?L301:L200,o);
    }
    static ObjectNode shared(boolean valid){
        var a=JSON.createArrayNode();String h=sha("synthetic-exact-lower"),mixed=sha("synthetic-Mixed");
        if(valid){a.add(conditional(2,3,h,false,false));a.add(lower(1,2,mixed,h,true,false));}
        // Same URL, time, status and Accept/Vary tuple for ordinal3, but conditional repeat requires both conditional headers.
        else {a.add(conditional(1,3,h,false,false));a.add(lower(2,3,mixed,h,true,false));}
        return file(a,3,valid?"valid-shared":"impossible-shared-repeat");
    }
    static ObjectNode dense(){
        var a=JSON.createArrayNode();for(int i=1;i<=25;i++)a.add(conditional(i*2-1,i*2,sha("dense-conditional-"+i),i%2==0,true));
        for(int i=1;i<=25;i++)a.add(lower(49+i*2,50+i*2,sha("dense-Mixed-"+i),sha("dense-mixed-"+i),i%2==0,true));
        return file(a,100,"dense");
    }
    static ObjectNode unavailable(){
        var a=JSON.createArrayNode();int i=0;
        for(String reason:List.of("ENTRY","SCOPE","TIME","HEADERS","REPRESENTATION","STATUS","REDIRECT","VALIDATORS","BODY")){
            int first=++i*2-1;a.add(pair(i%2==0||reason.equals("BODY")?CONDITIONAL:LOWER,first,first+1,"UNAVAILABLE_"+reason,null));
        }
        return file(a,18,"all-unavailable");
    }
    static ObjectNode receipt(ObjectNode f,UUID ws,UUID project,UUID config,UUID id,String parsed){
        var r=JSON.createObjectNode();
        for(String k:RECEIPT_KEYS)switch(k){
            case "receiptId" -> r.put(k,id.toString());case "workspaceId" -> r.put(k,ws.toString());case "projectId" -> r.put(k,project.toString());case "configVersionId" -> r.put(k,config.toString());
            case "catalogVersionId" -> r.put(k,CATALOG);case "source" -> r.put(k,SOURCE);case "sourceVersion" -> r.put(k,"owner-upload-v1");
            case "normalizerRevision" -> r.put(k,NORMALIZER);case "bindingRevision" -> r.put(k,BINDING);case "sourceTrust" -> r.put(k,"OWNER_UPLOADED_UNVERIFIED");
            case "authorizesMetricPass","populationCoverageKnown" -> r.put(k,false);case "parsedAt" -> r.put(k,parsed);
            case "fileSha256","bindingSha256","declarationSha256","normalizedSha256" -> r.put(k,"0".repeat(64));case "fileBytes" -> r.put(k,1);
            default -> r.set(k,f.get(k).deepCopy());
        }
        return rehash(r,true,true);
    }
    static ObjectNode rehash(ObjectNode r,boolean file,boolean manifest){
        if(manifest){byte[] m=bytes(manifestProjection(r.path("pairs")));r.put("manifestFileSha256",sha(m)).put("manifestFileBytes",m.length);}
        if(file){byte[] b=bytes(projectFile(r));r.put("fileSha256",sha(b)).put("fileBytes",b.length);}
        r.put("bindingSha256",binding(r));r.put("declarationSha256",declaration(r));r.put("normalizedSha256",normalized(r));return r;
    }
}
