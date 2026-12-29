package ru.adops.app;

import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

/** Produce only explicitly timed synthetic V072 native fixtures via the unchanged pinned offline V045 adapter. */
public final class SerpCorpusOverlapNativeFixture {
    private SerpCorpusOverlapNativeFixture(){}
    public static byte[] make(String variant,String id,int density,Instant observation)throws Exception{
        if(!observation.equals(observation.truncatedTo(ChronoUnit.SECONDS)))
            throw new IllegalArgumentException("Expected synthetic observation at whole UTC seconds");
        var script=Path.of("..","scripts","synthetic_serp_corpus_overlap_fixture.py").toAbsolutePath().normalize();
        var process=new ProcessBuilder("python3","-B",script.toString(),"--variant",variant,"--query-id",id,
            "--density",Integer.toString(density),"--observed-at",observation.toString())
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try{
            byte[] out=process.getInputStream().readNBytes(524289);
            if(!process.waitFor(20,TimeUnit.SECONDS)||process.exitValue()!=0||out.length==0||out.length>524288)
                throw new AssertionError("Synthetic V072 pinned native SERP producer did not emit valid bounded output");
            return out;
        }finally{if(process.isAlive())process.destroyForcibly();}
    }
}
