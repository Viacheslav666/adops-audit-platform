package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/** Synthetic-only native evidence, actual sealed DevTools bytes -> exact V081 offline masker. */
final class HarHttpComparisonFreshNativeFixture {
    static final String H="HAR_HTTP_COMPARISON_OWNER", KIND="HAR_HTTP_COMPARISON_PAIR", REV="stored-import-evaluator-v39";
    static final String CONDITIONAL="CONDITIONAL_GET", LOWER="LOWERCASE_REDIRECT";
    static final String M24="M-24", MX3="M-X3", FRESH_REQUIRED="FRESH_COMPATIBLE_HAR_HTTP_COMPARISON_REQUIRED";
    private static final Instant SEALED_FIRST=Instant.parse("2026-01-01T00:00:00.010000Z");
    private static final Path SCRIPTS=Path.of("..","scripts").toAbsolutePath().normalize();
    private HarHttpComparisonFreshNativeFixture(){}
    record Mask(byte[] bytes, JsonNode file, long shiftMs){
        int count(String key){return file.path("counts").path(key).asInt();}
        Instant anchor(){Instant first=null;for(JsonNode pair:file.path("pairs"))if(!pair.path("observation").isNull()){
            Instant at=Instant.parse(pair.path("observation").path("firstStartedAt").asText());if(first==null||at.isBefore(first))first=at;}
            return first;
        }
    }
    static Mask make(String fixture,Instant first,String subset)throws Exception{
        assertTrue(Set.of("primary","extended","dense").contains(fixture));
        assertTrue(Set.of("all","unavailable","conditional","lower").contains(subset));
        long shift=first.truncatedTo(ChronoUnit.MILLIS).toEpochMilli()-SEALED_FIRST.toEpochMilli();
        Path directory=Files.createTempDirectory("adops-v082-synthetic-");
        Path output=directory.resolve("masked.json");
        try{
            List<String> cmd;
            if(subset.equals("all")){
                cmd=List.of("python3",SCRIPTS.resolve("synthetic_har_http_comparison_freshness_fixture.py").toString(),
                    "--fixture",fixture,"--shift-ms",Long.toString(shift),"--output",output.toString());
            }else{
                // Only an explicitly sealed repository fixture enters derive_fixture; subset selection is a new
                // explicit synthetic native manifest, not an edited mask or fabricated receipt.
                cmd=List.of("python3","-B","-c","""
                    import sys,json,os
                    from pathlib import Path
                    sys.path.insert(0,sys.argv[1])
                    from synthetic_har_http_comparison_freshness_fixture import derive_fixture
                    from normalize_saved_har_http_comparison import normalize
                    raw,manifest,original=derive_fixture(sys.argv[2],int(sys.argv[3]))
                    selected=json.loads(manifest)
                    subset=sys.argv[4]
                    if subset=='unavailable':
                        assert sys.argv[2]=='extended'
                        selected['pairs']=selected['pairs'][4:]
                    elif subset in ('conditional','lower'):
                        family='CONDITIONAL_GET' if subset=='conditional' else 'LOWERCASE_REDIRECT'
                        selected['pairs']=[p for p in selected['pairs'] if p['family']==family]
                    else: raise AssertionError('unexpected synthetic subset')
                    explicit=json.dumps(selected,ensure_ascii=True,separators=(',',':')).encode('ascii')
                    out=normalize(raw,explicit,'https://example.com')
                    fd=os.open(sys.argv[5],os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
                    with os.fdopen(fd,'wb') as f: f.write(out)
                    """,SCRIPTS.toString(),fixture,Long.toString(shift),subset,output.toString());
            }
            ProcessBuilder pb=new ProcessBuilder(cmd).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD);
            pb.environment().put("PYTHONDONTWRITEBYTECODE","1");
            Process proc=pb.start();
            if(!proc.waitFor(30,TimeUnit.SECONDS)){proc.destroyForcibly();throw new AssertionError("Synthetic native conversion timed out");}
            assertEquals(0,proc.exitValue(),"Sealed native conversion must succeed");
            byte[] mask=Files.readAllBytes(output);assertTrue(mask.length<=65536);
            JsonNode f=HarHttpComparisonFixture.JSON.readTree(mask);
            assertEquals("har-http-comparison-owner-file-v1",f.path("schema").asText());
            assertEquals(HarHttpComparisonFixture.sha("https://example.com"),f.path("expectedOriginSha256").asText());
            assertEquals(f.path("counts"),HarHttpComparisonFixture.counts(f.path("pairs")));
            if(subset.equals("all")){
                var sealed=HarHttpComparisonFixture.JSON.readTree(HarHttpComparisonFixture.resource("synthetic-http-comparison-"+(fixture.equals("primary")?"":fixture+"-")+"writer-output.masked.json"));
                // Independent byte-shift oracle: native commitment changes, every other non-time field stays exact.
                var expected=(com.fasterxml.jackson.databind.node.ObjectNode)sealed.deepCopy();
                expected.set("nativeFileSha256",f.path("nativeFileSha256"));assertEquals(sealed.path("nativeFileBytes"),f.path("nativeFileBytes"));
                for(JsonNode p:expected.path("pairs"))if(!p.path("observation").isNull()){
                    var ob=(com.fasterxml.jackson.databind.node.ObjectNode)p.path("observation");
                    for(String name:List.of("firstStartedAt","secondStartedAt")){
                        Instant moved=Instant.parse(ob.path(name).asText()).plusMillis(shift);
                        ob.put(name,java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSS'Z'",Locale.ROOT).withZone(ZoneOffset.UTC).format(moved));
                    }
                }
                assertEquals(expected,f);
                assertEquals(first.truncatedTo(ChronoUnit.MILLIS),new Mask(mask,f,shift).anchor());
            }else if(subset.equals("unavailable")){
                assertEquals(6,f.path("pairs").size());assertEquals(0,f.path("counts").path("retainedPairCount").asInt());
                assertNull(new Mask(mask,f,shift).anchor());
            }else{
                String family=subset.equals("conditional")?CONDITIONAL:LOWER;
                for(JsonNode pair:f.path("pairs"))assertEquals(family,pair.path("family").asText());
            }
            return new Mask(mask,f,shift);
        }finally{Files.deleteIfExists(output);Files.deleteIfExists(directory);}
    }
    static List<String> missing(String rule,String extra){
        var result=new TreeSet<String>(rule.equals(M24)?List.of(
            "INDEPENDENT_IF_MODIFIED_SINCE_BEHAVIOR","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
            "REPRESENTATIVE_RESOURCE_COVERAGE","VERIFIED_CACHEABILITY","VERIFIED_SERVER_CONDITIONAL_BEHAVIOR",
            "VERIFIED_UNCHANGED_REPRESENTATION","VERIFIED_WIRE_HTTP_BODY"):List.of(
            "INDEPENDENT_NATIVE_REPORT_VERIFICATION","REPRESENTATIVE_CASE_PATH_COVERAGE","VERIFIED_CANONICAL_LINK",
            "VERIFIED_CASE_INSENSITIVE_ROUTE","VERIFIED_CONTENT_EQUIVALENCE","VERIFIED_REDIRECT_CHAIN_OR_CAUSALITY","VERIFIED_WIRE_HTTP"));
        if(extra!=null)result.add(extra);return List.copyOf(result);
    }
    static String family(String rule){return rule.equals(M24)?CONDITIONAL:LOWER;}
    static String positive(String rule){return rule.equals(M24)?"RETAINED_CONDITIONAL_HTTP_PAIRS":"RETAINED_LOWERCASE_HTTP_PAIRS";}
    static String noFamily(String rule){return rule.equals(M24)?"RETAINED_CONDITIONAL_HTTP_PAIR":"RETAINED_LOWERCASE_HTTP_PAIR";}
    static List<Integer> positions(JsonNode file,String rule){
        var positions=new ArrayList<Integer>();var pairs=file.path("pairs");for(int i=0;i<pairs.size();i++){
            var p=pairs.get(i);if(family(rule).equals(p.path("family").asText())&&!p.path("observation").isNull())positions.add(i+1);
        }return List.copyOf(positions);
    }
    static JsonNode typed(JsonNode file,int ordinal){
        var pair=(com.fasterxml.jackson.databind.node.ObjectNode)file.path("pairs").get(ordinal-1).deepCopy();
        var obs=(com.fasterxml.jackson.databind.node.ObjectNode)pair.path("observation");
        assertFalse(obs.isNull()); // strip commitments only; preserve every actual retained finite state
        obs.remove(List.of("firstUrlSha256","secondUrlSha256","lowerDerivedUrlSha256","firstResolvedLocationSha256"));
        pair.put("pairOrdinal",ordinal);return pair;
    }
}
