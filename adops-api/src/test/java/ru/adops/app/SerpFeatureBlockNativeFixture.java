package ru.adops.app;

import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

/** Produce only explicitly timed synthetic V075 native fixtures via unchanged V045 adapter. */
public final class SerpFeatureBlockNativeFixture {
    private SerpFeatureBlockNativeFixture(){}
    public static byte[] make(String variant,String id,Instant observation)throws Exception{
        if(!observation.equals(observation.truncatedTo(ChronoUnit.SECONDS)))
            throw new IllegalArgumentException("Expected synthetic observation at whole UTC seconds");
        var script=Path.of("..","scripts","synthetic_serp_feature_block_fixture.py").toAbsolutePath().normalize();
        var process=new ProcessBuilder("python3","-B",script.toString(),"--variant",variant,"--query-id",id,
            "--observed-at",observation.toString()).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try{
            byte[] out=process.getInputStream().readNBytes(524289);
            if(!process.waitFor(20,TimeUnit.SECONDS)||process.exitValue()!=0||out.length==0||out.length>524288)
                throw new AssertionError("Synthetic V075 pinned native SERP producer did not emit valid bounded output");
            return out;
        }finally{if(process.isAlive())process.destroyForcibly();}
    }
}
