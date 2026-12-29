package ru.adops.app;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/** Produce only synthetic provider-shaped data through the actual pinned offline normalizer. */
public final class SerpCorpusNativeFixture {
    private SerpCorpusNativeFixture(){}
    private static final String MAKE="""
        import json,sys
        sys.path.insert(0,sys.argv[1])
        import normalize_saved_serp_advanced as adapter
        variant=sys.argv[2]; query_id=sys.argv[3]; density=int(sys.argv[4])
        task="12345678-1234-1234-1234-123456789abc"
        query="synthetic-corpus-query-"+query_id
        if variant=="duplicate-query":query="synthetic-corpus-query-alpha"
        def block(kind,g,a,**kw):
            return dict(type=kind,rank_group=g,rank_absolute=a,page=1,position="left",**kw)
        groups=list(range(1,11))
        if variant=="missing":groups.remove(6)
        if variant=="duplicate-rank":groups[5]=5
        if variant=="backward-group":groups[4],groups[5]=groups[5],groups[4]
        items=[]
        for i,g in enumerate(groups,1):
            address="https://example.com/fixture-shared"
            if variant=="nonusable" and i==5:address=None
            if variant=="unsafe" and i==5:address="https://example.com/fixture?private=synthetic"
            absolute=i*2 if not (variant=="backward-absolute" and i==5) else 1
            if not density and i==4:
                items.append(dict(type="results_container",items=[block("organic",1,1,url="https://example.com/nested")]))
            items.append(block("organic",g,absolute,url=address,title="synthetic-title"))
        if density:
            ref=dict(type="ai_overview_reference",url="https://example.com/fixture-reference")
            for i in range(90):
                items.append(block("ai_overview",i+1,i+30,asynchronous_ai_overview=False,
                    items=[dict(type="ai_overview_element",text="synthetic-text",references=[ref]*density)],references=[]))
        else:
            items.extend([block("organic",11,23,url="https://example.com/fixture-rank11"),
                block("featured_snippet",1,24,url="https://example.com/fixture-snippet")])
        observed="2026-01-02 00:00:00 +00:00" if variant=="adjacent" else (
            "2026-01-01 23:59:59 +00:00" if variant=="late" else "2026-01-01 00:00:00 +00:00")
        spell=dict(type="did_you_mean",keyword="synthetic-correction") if variant=="correction" else None
        if variant=="not-retained":items=None
        loc=2841 if variant=="context" else 2840
        result=dict(keyword=query,type="organic",location_code=loc,language_code="en",se_domain="google.com",
            datetime=observed,spell=spell,item_types=["organic","featured_snippet","ai_overview"],
            items_count=len(items or []),items=items)
        root=dict(version="0.1.20260101",status_code=20000,tasks_count=1,tasks_error=0,tasks=[dict(id=task,
            status_code=20000,result_count=1,path=["v3","serp","google","organic","task_get","advanced",task],
            data=dict(api="serp",function="task_get",se="google",se_type="organic",device="desktop",os="windows",
            keyword=query,tag="synthetic-"+variant+"-"+query_id),result=[result])])
        sys.stdout.buffer.write(adapter.normalize(json.dumps(root,separators=(",",":")).encode("utf-8"),"https://example.com"))
        """;
    public static byte[] make(String variant,String id,int density)throws Exception{
        var process=new ProcessBuilder("python3","-B","-c",MAKE,Path.of("..","scripts").toAbsolutePath().normalize().toString(),
            variant,id,Integer.toString(density)).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try{
            byte[] out=process.getInputStream().readNBytes(524289);
            if(!process.waitFor(20,TimeUnit.SECONDS)||process.exitValue()!=0||out.length==0||out.length>524288)
                throw new AssertionError("Synthetic pinned SERP producer did not emit a valid bounded file");
            return out;
        }finally{if(process.isAlive())process.destroyForcibly();}
    }
}
