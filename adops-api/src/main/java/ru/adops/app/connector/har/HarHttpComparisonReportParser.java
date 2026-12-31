package ru.adops.app.connector.har;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ru.adops.app.connector.browser.BrowserComparisonReportParser;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.time.format.DateTimeFormatterBuilder;
import java.util.*;

/** Owner-held finite, masked HAR comparison observations only: no acquisition, raw validator proof, canonical or coverage. */
public final class HarHttpComparisonReportParser {
    public static final String SCHEMA="har-http-comparison-owner-file-v1",ADAPTER_REVISION="har-http-comparison-offline-v1",
        SOURCE_KIND="HAR_HTTP_COMPARISON_OWNER",SOURCE_VERSION="owner-upload-v1",NORMALIZER_REVISION="devtools-har-1.2-http-comparison-v1",
        BINDING_REVISION="har-http-comparison-binding-v1",SOURCE_TRUST="OWNER_UPLOADED_UNVERIFIED",CATALOG="2026-12-23-v1";
    public static final int MIN_FILE_BYTES=1,MAX_FILE_BYTES=65536,MIN_BASE64_CHARS=4,MAX_BASE64_CHARS=87384,MAX_NATIVE_BYTES=8388608;
    public static final String EMPTY_SHA="e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
    private static final String INVALID="INVALID_HAR_HTTP_COMPARISON_REPORT",FORMAT="INVALID_HAR_HTTP_COMPARISON_FORMAT",SCOPE="INVALID_HAR_HTTP_COMPARISON_SCOPE",LIMIT="HAR_HTTP_COMPARISON_FILE_LIMIT";
    private static final ObjectMapper JSON=new ObjectMapper(JsonFactory.builder().streamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(6)
        .maxStringLength(128).maxNameLength(64).maxNumberLength(12).maxTokenCount(4000).maxDocumentLength(MAX_FILE_BYTES).build())
        .disable(JsonFactory.Feature.CANONICALIZE_FIELD_NAMES).disable(JsonFactory.Feature.INTERN_FIELD_NAMES)
        .disable(StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION).enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build()).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final ObjectMapper MODEL=new ObjectMapper().setSerializationInclusion(JsonInclude.Include.ALWAYS);
    private static final java.time.format.DateTimeFormatter MICRO=new DateTimeFormatterBuilder().appendInstant(6).toFormatter();
    private static final String[] FILE_KEYS={"schema","adapterRevision","nativeFileSha256","nativeFileBytes","nativeHarVersion","creatorProduct","expectedOriginSha256","manifestFileSha256","manifestFileBytes","nativeEntriesCount","counts","pairs"},
        RECEIPT_KEYS={"receiptId","workspaceId","projectId","configVersionId","catalogVersionId","expectedOriginSha256","source","sourceVersion","normalizerRevision","bindingRevision","sourceTrust","authorizesMetricPass","populationCoverageKnown","parsedAt","fileSha256","fileBytes","bindingSha256","declarationSha256","normalizedSha256","nativeHarVersion","nativeFileSha256","nativeFileBytes","adapterRevision","creatorProduct","manifestFileSha256","manifestFileBytes","nativeEntriesCount","counts","pairs"},
        COUNTS_KEYS={"declaredPairCount","conditionalPairCount","lowercasePairCount","retainedPairCount","unavailablePairCount","conditional304Count","conditional200Count","lowercase301Count","lowercaseBoth200Count"},
        COMMON_KEYS={"firstStartedAt","secondStartedAt","firstUrlSha256","secondUrlSha256","firstStatus","secondStatus","accept","acceptLanguage","acceptEncoding","acceptCharset","varyNames"},
        CONDITIONAL_KEYS={"baselineEtag","baselineLastModified","repeatIfNoneMatch","repeatIfModifiedSince","repeatEtag","repeatLastModified","repeatBodySize"},
        LOWER_KEYS={"lowerDerivedUrlSha256","firstLocationState","firstResolvedLocationSha256"};
    private static final Set<String> UNAVAILABLE=Set.of("UNAVAILABLE_ENTRY","UNAVAILABLE_SCOPE","UNAVAILABLE_TIME","UNAVAILABLE_HEADERS","UNAVAILABLE_REPRESENTATION","UNAVAILABLE_STATUS","UNAVAILABLE_REDIRECT","UNAVAILABLE_VALIDATORS","UNAVAILABLE_BODY");
    private static final Set<String> VARY=Set.of("accept","accept-charset","accept-encoding","accept-language");
    private HarHttpComparisonReportParser(){}
    public static final class Problem extends IllegalArgumentException{
        private final String code;private final Integer ordinal;
        private Problem(String code,Integer ordinal){super(code,null);this.code=code;this.ordinal=ordinal;}
        public String code(){return code;}public Integer ordinal(){return ordinal;}
        @Override public String toString(){return code;}
    }
    private static Problem problem(String code,Integer ordinal){return new Problem(code,ordinal);}
    private static Problem invalid(){return problem(INVALID,null);}
    public record Binding(UUID workspaceId,UUID projectId,UUID configVersionId,String catalogVersionId,String expectedOrigin){
        public Binding{
            if(workspaceId==null||projectId==null||configVersionId==null||!CATALOG.equals(catalogVersionId)||expectedOrigin==null||
                !expectedOrigin.equals(HarHttpComparisonReportParser.expectedOrigin(expectedOrigin)))throw problem(SCOPE,null);
        }
        @Override public String toString(){return "HarHttpComparisonBinding[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS) @JsonPropertyOrder({"declaredPairCount","conditionalPairCount","lowercasePairCount","retainedPairCount","unavailablePairCount","conditional304Count","conditional200Count","lowercase301Count","lowercaseBoth200Count"})
    public record Counts(int declaredPairCount,int conditionalPairCount,int lowercasePairCount,int retainedPairCount,int unavailablePairCount,int conditional304Count,int conditional200Count,int lowercase301Count,int lowercaseBoth200Count){}
    public sealed interface Observation permits ConditionalObservation,LowercaseObservation{
        String firstStartedAt(); String secondStartedAt(); String firstUrlSha256(); String secondUrlSha256();
        int firstStatus(); int secondStatus(); String accept(); String acceptLanguage();String acceptEncoding();String acceptCharset();List<String> varyNames();
    }
    @JsonInclude(JsonInclude.Include.ALWAYS) @JsonPropertyOrder({"firstStartedAt","secondStartedAt","firstUrlSha256","secondUrlSha256","firstStatus","secondStatus","accept","acceptLanguage","acceptEncoding","acceptCharset","varyNames","baselineEtag","baselineLastModified","repeatIfNoneMatch","repeatIfModifiedSince","repeatEtag","repeatLastModified","repeatBodySize"})
    public record ConditionalObservation(String firstStartedAt,String secondStartedAt,String firstUrlSha256,String secondUrlSha256,int firstStatus,int secondStatus,
        String accept,String acceptLanguage,String acceptEncoding,String acceptCharset,List<String> varyNames,
        String baselineEtag,String baselineLastModified,String repeatIfNoneMatch,String repeatIfModifiedSince,String repeatEtag,String repeatLastModified,String repeatBodySize) implements Observation{
        public ConditionalObservation{varyNames=List.copyOf(varyNames);}
        @Override public String toString(){return "ConditionalObservation[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS) @JsonPropertyOrder({"firstStartedAt","secondStartedAt","firstUrlSha256","secondUrlSha256","firstStatus","secondStatus","accept","acceptLanguage","acceptEncoding","acceptCharset","varyNames","lowerDerivedUrlSha256","firstLocationState","firstResolvedLocationSha256"})
    public record LowercaseObservation(String firstStartedAt,String secondStartedAt,String firstUrlSha256,String secondUrlSha256,int firstStatus,int secondStatus,
        String accept,String acceptLanguage,String acceptEncoding,String acceptCharset,List<String> varyNames,
        String lowerDerivedUrlSha256,String firstLocationState,String firstResolvedLocationSha256) implements Observation{
        public LowercaseObservation{varyNames=List.copyOf(varyNames);}
        @Override public String toString(){return "LowercaseObservation[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS) @JsonPropertyOrder({"family","firstNativeOrdinal","secondNativeOrdinal","outcome","observation"})
    public record Pair(String family,int firstNativeOrdinal,int secondNativeOrdinal,String outcome,Observation observation){
        @Override public String toString(){return "HarHttpComparisonPair[redacted]";}
    }
    @JsonPropertyOrder({"family","firstNativeOrdinal","secondNativeOrdinal"})
    private record ManifestPair(String family,int firstNativeOrdinal,int secondNativeOrdinal){}
    @JsonPropertyOrder({"schema","pairs"})
    private record Manifest(String schema,List<ManifestPair> pairs){}
    @JsonInclude(JsonInclude.Include.ALWAYS) @JsonPropertyOrder({"schema","adapterRevision","nativeFileSha256","nativeFileBytes","nativeHarVersion","creatorProduct","expectedOriginSha256","manifestFileSha256","manifestFileBytes","nativeEntriesCount","counts","pairs"})
    public record FileData(String schema,String adapterRevision,String nativeFileSha256,int nativeFileBytes,String nativeHarVersion,String creatorProduct,String expectedOriginSha256,String manifestFileSha256,int manifestFileBytes,int nativeEntriesCount,Counts counts,List<Pair> pairs){
        public FileData{pairs=List.copyOf(pairs);}
        @Override public String toString(){return "HarHttpComparisonFileData[redacted]";}
    }
    @JsonInclude(JsonInclude.Include.ALWAYS) @JsonPropertyOrder({"receiptId","workspaceId","projectId","configVersionId","catalogVersionId","expectedOriginSha256","source","sourceVersion","normalizerRevision","bindingRevision","sourceTrust","authorizesMetricPass","populationCoverageKnown","parsedAt","fileSha256","fileBytes","bindingSha256","declarationSha256","normalizedSha256","nativeHarVersion","nativeFileSha256","nativeFileBytes","adapterRevision","creatorProduct","manifestFileSha256","manifestFileBytes","nativeEntriesCount","counts","pairs"})
    public record Receipt(UUID receiptId,UUID workspaceId,UUID projectId,UUID configVersionId,String catalogVersionId,String expectedOriginSha256,String source,String sourceVersion,String normalizerRevision,String bindingRevision,String sourceTrust,boolean authorizesMetricPass,boolean populationCoverageKnown,String parsedAt,String fileSha256,int fileBytes,String bindingSha256,String declarationSha256,String normalizedSha256,String nativeHarVersion,String nativeFileSha256,int nativeFileBytes,String adapterRevision,String creatorProduct,String manifestFileSha256,int manifestFileBytes,int nativeEntriesCount,Counts counts,List<Pair> pairs){
        public Receipt{pairs=List.copyOf(pairs);}
        @Override public String toString(){return "HarHttpComparisonReceipt[redacted]";}
    }
    public static String expectedOrigin(String configuredSiteUrl){
        try{return BrowserComparisonReportParser.expectedOrigin(configuredSiteUrl);}catch(RuntimeException e){throw problem(SCOPE,null);}
    }
    /** Scoped configuration origin only, never rederive the declared page or resource URL hashes. */
    public static void verifyOrigin(Receipt r,String expected){if(r==null||expected==null||!expected.equals(expectedOrigin(expected))||!shaUtf8(expected).equals(r.expectedOriginSha256()))throw problem(SCOPE,null);}
    public static String timestamp(Instant at){
        try{if(at==null||at.getNano()%1000!=0||at.isBefore(Instant.EPOCH)||at.isAfter(Instant.parse("9999-12-31T23:59:59.999999Z")))throw invalid();return MICRO.format(at);}catch(RuntimeException e){throw invalid();}
    }
    private static Instant micro(String raw){try{var at=Instant.parse(raw);if(!timestamp(at).equals(raw))throw invalid();return at;}catch(RuntimeException e){throw invalid();}}
    public static byte[] decodeFile(String value){
        if(value==null)throw problem(FORMAT,null);int n=value.length();if(n>MAX_BASE64_CHARS)throw problem(LIMIT,null);
        if(n<MIN_BASE64_CHARS||n%4!=0)throw problem(FORMAT,null);
        int padding=value.endsWith("==")?2:value.endsWith("=")?1:0,data=n-padding;
        for(int i=0;i<data;i++)if(sextet(value.charAt(i))<0)throw problem(FORMAT,null);
        if(data==0||padding!=0&&(sextet(value.charAt(data-1))&(padding==2?15:3))!=0)throw problem(FORMAT,null);
        if(n/4*3-padding>MAX_FILE_BYTES)throw problem(LIMIT,null);
        if(n/4*3-padding<MIN_FILE_BYTES)throw problem(FORMAT,null);
        try{return Base64.getDecoder().decode(value);}catch(IllegalArgumentException e){throw problem(FORMAT,null);}
    }
    private static int sextet(char c){return c>='A'&&c<='Z'?c-'A':c>='a'&&c<='z'?c-'a'+26:c>='0'&&c<='9'?c-'0'+52:c=='+'?62:c=='/'?63:-1;}
    public static Receipt parse(Binding b,UUID receiptId,Instant parsedAt,byte[] raw){
        if(b==null||receiptId==null)throw problem(SCOPE,null);
        if(raw==null||raw.length<MIN_FILE_BYTES)throw problem(FORMAT,null);if(raw.length>MAX_FILE_BYTES)throw problem(LIMIT,null);
        for(byte v:raw)if(v<33||v>126||v=='\\')throw problem(FORMAT,null);
        try{
            var node=JSON.readTree(raw);var f=file(node);
            if(!Arrays.equals(raw,MODEL.writeValueAsBytes(f)))throw problem(FORMAT,null);
            String origin=shaUtf8(b.expectedOrigin());if(!origin.equals(f.expectedOriginSha256()))throw problem(SCOPE,null);
            return build(receiptId,b.workspaceId(),b.projectId(),b.configVersionId(),b.catalogVersionId(),timestamp(parsedAt),sha(raw),raw.length,f);
        }catch(Problem e){throw e;}catch(Exception e){throw problem(FORMAT,null);}
    }
    private static Instant nativeTime(String value){
        Instant at=micro(value);if(at.getNano()%1_000_000!=0)throw invalid();return at;
    }
    private record Identity(String time,String url,int status,String accept,String acceptLanguage,String acceptEncoding,String acceptCharset,List<String> varyNames){}
    private record Shared(Identity identity,boolean conditional,boolean first){}
    private static String[] concat(String[] a,String[] b){String[] r=Arrays.copyOf(a,a.length+b.length);System.arraycopy(b,0,r,a.length,b.length);return r;}
    private static void shared(Map<Integer,Shared> byOrdinal,int ordinal,Identity identity,boolean conditional,boolean first){
        Shared prev=byOrdinal.putIfAbsent(ordinal,new Shared(identity,conditional,first));
        if(prev!=null&&(prev.conditional()==conditional||!prev.identity().equals(identity)||conditional&&!first||prev.conditional()&&!prev.first()))throw invalid();
    }
    private static String relation(JsonNode n,String k){return one(n,k,"BOTH_ABSENT","SINGLE_LITERAL_MATCH");}
    private static List<String> vary(JsonNode n,Map<String,String> states){
        var list=array(n,"varyNames",4);var out=new ArrayList<String>();String previous=null;
        for(var item:list){
            if(!item.isTextual())throw invalid();String v=item.textValue();
            if(!VARY.contains(v)||previous!=null&&previous.compareTo(v)>=0||!"SINGLE_LITERAL_MATCH".equals(states.get(v)))throw invalid();
            out.add(v);previous=v;
        }
        return List.copyOf(out);
    }
    private static Observation observation(JsonNode n,boolean conditional,String outcome){
        shape(n,concat(COMMON_KEYS,conditional?CONDITIONAL_KEYS:LOWER_KEYS));
        String firstAt=text(n,"firstStartedAt",27),secondAt=text(n,"secondStartedAt",27);
        Instant start=nativeTime(firstAt),end=nativeTime(secondAt);
        if(!end.isAfter(start)||end.isAfter(start.plusSeconds(600)))throw invalid();
        String first=hash(n,"firstUrlSha256",false,true),second=hash(n,"secondUrlSha256",false,true);
        int status1=integer(n,"firstStatus",200,304),status2=integer(n,"secondStatus",200,304);
        String accept=relation(n,"accept"),language=relation(n,"acceptLanguage"),encoding=relation(n,"acceptEncoding"),charset=relation(n,"acceptCharset");
        List<String> vary=vary(n,Map.of("accept",accept,"accept-language",language,"accept-encoding",encoding,"accept-charset",charset));
        if(conditional){
            if(status1!=200||!first.equals(second))throw invalid();
            String etag=literal(n,"baselineEtag","SINGLE_VALID_STRONG"),lm=literal(n,"baselineLastModified","SINGLE_VALID_IMF_FIXDATE"),
                inm=literal(n,"repeatIfNoneMatch","SINGLE_LITERAL_MATCH"),ims=literal(n,"repeatIfModifiedSince","SINGLE_LITERAL_MATCH"),
                repeatTag=one(n,"repeatEtag","ABSENT","SINGLE_LITERAL_MATCH"),repeatLm=one(n,"repeatLastModified","ABSENT","SINGLE_LITERAL_MATCH"),
                body=one(n,"repeatBodySize","WRITER_REPORTED_ZERO_304","WRITER_REPORTED_POSITIVE_200");
            if(status2==304){
                if(!"CONDITIONAL_304_REPORTED".equals(outcome)||!"WRITER_REPORTED_ZERO_304".equals(body))throw invalid();
            }else if(status2==200){
                if(!"CONDITIONAL_200_REPORTED".equals(outcome)||!"WRITER_REPORTED_POSITIVE_200".equals(body)||!"SINGLE_LITERAL_MATCH".equals(repeatTag)||!"SINGLE_LITERAL_MATCH".equals(repeatLm))throw invalid();
            }else throw invalid();
            return new ConditionalObservation(firstAt,secondAt,first,second,status1,status2,accept,language,encoding,charset,vary,etag,lm,inm,ims,repeatTag,repeatLm,body);
        }
        String derived=hash(n,"lowerDerivedUrlSha256",false,true),location=one(n,"firstLocationState","SINGLE_LITERAL_RESOLVED_TO_SECOND","ABSENT"),
            resolved=hash(n,"firstResolvedLocationSha256",true,true);
        if(first.equals(second)||!derived.equals(second)||status2!=200)throw invalid();
        if(status1==301){
            if(!"LOWERCASE_301_REPORTED".equals(outcome)||!"SINGLE_LITERAL_RESOLVED_TO_SECOND".equals(location)||!second.equals(resolved))throw invalid();
        }else if(status1==200){
            if(!"LOWERCASE_BOTH_200_REPORTED".equals(outcome)||!"ABSENT".equals(location)||resolved!=null)throw invalid();
        }else throw invalid();
        return new LowercaseObservation(firstAt,secondAt,first,second,status1,status2,accept,language,encoding,charset,vary,derived,location,resolved);
    }
    private static FileData file(JsonNode n)throws Exception{
        shape(n,FILE_KEYS);
        String schema=literal(n,"schema",SCHEMA),adapter=literal(n,"adapterRevision",ADAPTER_REVISION),version=literal(n,"nativeHarVersion","1.2"),creator=literal(n,"creatorProduct","WEBINSPECTOR_WEBKIT_537_36");
        String nativeSha=hash(n,"nativeFileSha256",false,true),origin=hash(n,"expectedOriginSha256",false,true),manifestSha=hash(n,"manifestFileSha256",false,true);
        int nativeBytes=integer(n,"nativeFileBytes",1,MAX_NATIVE_BYTES),manifestBytes=integer(n,"manifestFileBytes",1,8192),entries=integer(n,"nativeEntriesCount",2,2000);
        var c=n.get("counts");shape(c,COUNTS_KEYS);
        int declared=integer(c,"declaredPairCount",1,50),conditionalCount=integer(c,"conditionalPairCount",0,25),lowerCount=integer(c,"lowercasePairCount",0,25),
            retained=integer(c,"retainedPairCount",0,50),unavailable=integer(c,"unavailablePairCount",0,50),
            conditional304=integer(c,"conditional304Count",0,50),conditional200=integer(c,"conditional200Count",0,50),lower301=integer(c,"lowercase301Count",0,50),lowerBoth=integer(c,"lowercaseBoth200Count",0,50);
        var pairs=array(n,"pairs",50);
        if(pairs.size()!=declared||declared!=conditionalCount+lowerCount||declared!=retained+unavailable||retained!=conditional304+conditional200+lower301+lowerBoth)throw invalid();
        Set<Integer> conditionalOrdinals=new HashSet<>(),lowerOrdinals=new HashSet<>();
        Map<Integer,Shared> shared=new HashMap<>();
        var declaredPairs=new ArrayList<ManifestPair>();var out=new ArrayList<Pair>();
        int index=0,actualConditional=0,actualLower=0,actualUnavailable=0,a304=0,a200=0,a301=0,aBoth=0;
        for(var item:pairs){
            index++;
            try{
                shape(item,"family","firstNativeOrdinal","secondNativeOrdinal","outcome","observation");
                String family=one(item,"family","CONDITIONAL_GET","LOWERCASE_REDIRECT");boolean conditional="CONDITIONAL_GET".equals(family);
                if(conditional){if(++actualConditional>25)throw invalid();}else if(++actualLower>25)throw invalid();
                int first=integer(item,"firstNativeOrdinal",1,entries),second=integer(item,"secondNativeOrdinal",1,entries);
                Set<Integer> seen=conditional?conditionalOrdinals:lowerOrdinals;
                if(first>=second||!seen.add(first)||!seen.add(second))throw invalid();
                String outcome=text(item,"outcome",64);JsonNode o=item.get("observation");Observation obs=null;
                if(UNAVAILABLE.contains(outcome)){
                    if(!o.isNull()||!conditional&&"UNAVAILABLE_BODY".equals(outcome))throw invalid();actualUnavailable++;
                }else{
                    obs=observation(o,conditional,outcome);
                    switch(outcome){case "CONDITIONAL_304_REPORTED"->a304++;case "CONDITIONAL_200_REPORTED"->a200++;
                        case "LOWERCASE_301_REPORTED"->a301++;case "LOWERCASE_BOTH_200_REPORTED"->aBoth++;default->throw invalid();}
                    shared(shared,first,new Identity(obs.firstStartedAt(),obs.firstUrlSha256(),obs.firstStatus(),obs.accept(),obs.acceptLanguage(),obs.acceptEncoding(),obs.acceptCharset(),obs.varyNames()),conditional,true);
                    shared(shared,second,new Identity(obs.secondStartedAt(),obs.secondUrlSha256(),obs.secondStatus(),obs.accept(),obs.acceptLanguage(),obs.acceptEncoding(),obs.acceptCharset(),obs.varyNames()),conditional,false);
                }
                declaredPairs.add(new ManifestPair(family,first,second));out.add(new Pair(family,first,second,outcome,obs));
            }catch(RuntimeException e){throw problem(INVALID,index);}
        }
        if(actualConditional!=conditionalCount||actualLower!=lowerCount||actualUnavailable!=unavailable||declared-actualUnavailable!=retained||
            a304!=conditional304||a200!=conditional200||a301!=lower301||aBoth!=lowerBoth)throw invalid();
        byte[] manifest=MODEL.writeValueAsBytes(new Manifest("har-http-comparison-pairs-v1",declaredPairs));
        if(manifest.length!=manifestBytes||!sha(manifest).equals(manifestSha))throw invalid();
        return new FileData(schema,adapter,nativeSha,nativeBytes,version,creator,origin,manifestSha,manifestBytes,entries,
            new Counts(declared,conditionalCount,lowerCount,retained,unavailable,conditional304,conditional200,lower301,lowerBoth),out);
    }
    private static Receipt build(UUID receiptId,UUID ws,UUID p,UUID cfg,String catalog,String parsed,String fileSha,int fileBytes,FileData f){
        String binding=digest(BINDING_REVISION,ws.toString(),p.toString(),cfg.toString(),catalog,f.expectedOriginSha256(),SOURCE_KIND,SOURCE_VERSION,NORMALIZER_REVISION,BINDING_REVISION,ADAPTER_REVISION);
        String declaration=digest("har-http-comparison-declaration-v1","1","1","1","1",f.nativeHarVersion(),f.nativeFileSha256(),Integer.toString(f.nativeFileBytes()),ADAPTER_REVISION,f.creatorProduct(),f.manifestFileSha256(),Integer.toString(f.manifestFileBytes()),Integer.toString(f.nativeEntriesCount()));
        var r=new Receipt(receiptId,ws,p,cfg,catalog,f.expectedOriginSha256(),SOURCE_KIND,SOURCE_VERSION,NORMALIZER_REVISION,BINDING_REVISION,SOURCE_TRUST,false,false,parsed,fileSha,fileBytes,binding,declaration,null,
            f.nativeHarVersion(),f.nativeFileSha256(),f.nativeFileBytes(),ADAPTER_REVISION,f.creatorProduct(),f.manifestFileSha256(),f.manifestFileBytes(),f.nativeEntriesCount(),f.counts(),f.pairs());
        return new Receipt(receiptId,ws,p,cfg,catalog,f.expectedOriginSha256(),SOURCE_KIND,SOURCE_VERSION,NORMALIZER_REVISION,BINDING_REVISION,SOURCE_TRUST,false,false,parsed,fileSha,fileBytes,binding,declaration,normalizedHash(r),
            f.nativeHarVersion(),f.nativeFileSha256(),f.nativeFileBytes(),ADAPTER_REVISION,f.creatorProduct(),f.manifestFileSha256(),f.manifestFileBytes(),f.nativeEntriesCount(),f.counts(),f.pairs());
    }
    public static Receipt decodeReceipt(JsonNode raw){
        try{
            shape(raw,RECEIPT_KEYS);var file=MODEL.createObjectNode();file.put("schema",SCHEMA);
            for(String key:FILE_KEYS)if(!"schema".equals(key))file.set(key,raw.get(key));
            var f=file(file);byte[] canonical=MODEL.writeValueAsBytes(f);
            if(canonical.length>MAX_FILE_BYTES)throw invalid();JSON.readTree(canonical);
            String catalog=literal(raw,"catalogVersionId",CATALOG),parsed=text(raw,"parsedAt",27);micro(parsed);
            String fileHash=hash(raw,"fileSha256",false,true);int fileBytes=integer(raw,"fileBytes",MIN_FILE_BYTES,MAX_FILE_BYTES);
            if(!sha(canonical).equals(fileHash)||canonical.length!=fileBytes)throw invalid();
            var expected=build(uuid(raw,"receiptId"),uuid(raw,"workspaceId"),uuid(raw,"projectId"),uuid(raw,"configVersionId"),catalog,parsed,fileHash,fileBytes,f);
            if(!MODEL.readTree(MODEL.writeValueAsBytes(expected)).equals(MODEL.readTree(MODEL.writeValueAsBytes(raw))))throw invalid();
            return expected;
        }catch(Exception e){throw problem("INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE",null);}
    }
    public static ObjectNode summary(Receipt r){ObjectNode n=MODEL.valueToTree(r);n.remove("pairs");return n;}
    public static String previewHash(Receipt r,String actor,Instant createdAt,Instant expiresAt){
        return digest("har-http-comparison-preview-v1",r.workspaceId().toString(),r.projectId().toString(),r.configVersionId().toString(),r.catalogVersionId(),actor,r.receiptId().toString(),timestamp(createdAt),timestamp(expiresAt),r.normalizedSha256());
    }
    public static String confirmHash(UUID w,UUID p,String actor,String key,UUID previewId,String previewHash){
        return digest("har-http-comparison-confirm-v1",w.toString(),p.toString(),actor,key,previewId.toString(),previewHash,"1");
    }
    public static String digest(String... fields){var md=md();for(var field:fields)token(md,field);return HexFormat.of().formatHex(md.digest());}
    private static String normalizedHash(Receipt r){
        var md=md();token(md,"har-http-comparison-receipt-v1");JsonNode n=MODEL.valueToTree(r);
        for(String key:RECEIPT_KEYS)if(!"normalizedSha256".equals(key))feed(md,n.get(key));return HexFormat.of().formatHex(md.digest());
    }
    private static void feed(MessageDigest md,JsonNode n){
        if(n==null||n.isNull()){token(md,null);return;}
        if(n.isArray()){token(md,Integer.toString(n.size()));for(var row:n)feed(md,row);}
        else if(n.isObject()){token(md,"1");n.elements().forEachRemaining(x->feed(md,x));}
        else if(n.isBoolean())token(md,n.booleanValue()?"1":"0");
        else if(n.isIntegralNumber())token(md,n.asText());
        else if(n.isTextual())token(md,n.textValue());else throw invalid();
    }
    private static void token(MessageDigest md,String value){if(value==null){md.update((byte)'N');return;}byte[] b=value.getBytes(StandardCharsets.UTF_8);md.update(("V"+b.length+":").getBytes(StandardCharsets.US_ASCII));md.update(b);}
    private static MessageDigest md(){try{return MessageDigest.getInstance("SHA-256");}catch(NoSuchAlgorithmException e){throw new IllegalStateException();}}
    public static String shaUtf8(String s){return sha(s.getBytes(StandardCharsets.UTF_8));}
    private static String sha(byte[] b){return HexFormat.of().formatHex(md().digest(b));}
    private static void shape(JsonNode n,String... keys){if(n==null||!n.isObject()||n.size()!=keys.length||Arrays.stream(keys).anyMatch(k->!n.has(k)))throw invalid();}
    private static JsonNode array(JsonNode n,String k,int max){var x=n.get(k);if(x==null||!x.isArray()||x.size()>max)throw invalid();return x;}
    private static String text(JsonNode n,String k,int max){var v=n.get(k);if(v==null||!v.isTextual()||v.textValue().isEmpty()||v.textValue().length()>max)throw invalid();return v.textValue();}
    private static String nullableText(JsonNode n,String k,int max){var v=n.get(k);if(v==null)throw invalid();return v.isNull()?null:text(n,k,max);}
    private static String one(JsonNode n,String k,String... values){String v=text(n,k,64);if(!Arrays.asList(values).contains(v))throw invalid();return v;}
    private static String literal(JsonNode n,String k,String expected){if(!expected.equals(text(n,k,128)))throw invalid();return expected;}
    private static String hash(JsonNode n,String k,boolean nullable,boolean nonempty){var v=nullable?nullableText(n,k,64):text(n,k,64);if(v!=null&&(!v.matches("[0-9a-f]{64}")||nonempty&&EMPTY_SHA.equals(v)))throw invalid();return v;}
    private static int integer(JsonNode n,String k,int min,int max){var v=n.get(k);if(v==null||!v.isIntegralNumber()||!v.canConvertToInt()||v.intValue()<min||v.intValue()>max)throw invalid();return v.intValue();}
    private static boolean bool(JsonNode n,String k){var v=n.get(k);if(v==null||!v.isBoolean())throw invalid();return v.booleanValue();}
    private static UUID uuid(JsonNode n,String k){String s=text(n,k,36);UUID v=UUID.fromString(s);if(!v.toString().equals(s))throw invalid();return v;}
}
