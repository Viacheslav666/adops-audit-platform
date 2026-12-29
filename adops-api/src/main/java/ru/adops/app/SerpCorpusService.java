package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import java.util.*;
import ru.adops.app.connector.serp.SerpCorpusReceipt;
import ru.adops.app.connector.serp.SerpCorpusReceipt.Selection;
import static ru.adops.app.SerpCorpusProblem.Code.*;
import static ru.adops.app.SerpCorpusRepository.*;

/** Explicit owner selection of already committed offline source reports. */
@Service
final class SerpCorpusService {
    private final SerpCorpusRepository repo;
    SerpCorpusService(SerpCorpusRepository repo){this.repo=repo;}

    Preview preview(UUID ws,UUID p,String actor,HttpServletRequest request){
        repo.authorize(ws,p,actor,true);
        ObjectNode input=(ObjectNode)SerpCorpusBody.read(request,SerpCorpusBody.MAX_REQUEST_BYTES);
        try{
            exact(input,INVALID_SERP_CORPUS_FORMAT,"configVersionId","catalogVersionId","members","confirmAuthorizedAggregation",
                "confirmDeclaredSelectedCore","acknowledgeUnverifiedAndNoCoverage");
            UUID cfg=uuid(input,"configVersionId",INVALID_SERP_CORPUS_FORMAT);
            if(!SerpCorpusReceipt.CATALOG.equals(string(input,"catalogVersionId",64,INVALID_SERP_CORPUS_FORMAT)))
                throw new SerpCorpusProblem(INVALID_SERP_CORPUS_SCOPE);
            for(String flag:List.of("confirmAuthorizedAggregation","confirmDeclaredSelectedCore","acknowledgeUnverifiedAndNoCoverage"))
                if(!confirmed(input,flag))throw new SerpCorpusProblem(INVALID_SERP_CORPUS_CONFIRMATION);
            JsonNode members=input.get("members");
            if(!members.isArray()||members.size()<2||members.size()>SerpCorpusReceipt.MAX_MEMBERS)throw SerpCorpusBody.invalid();
            List<Selection> picked=new ArrayList<>();
            Set<UUID> distinct=new HashSet<>();
            for(JsonNode member:members){
                exact(member,INVALID_SERP_CORPUS_FORMAT,"importId","normalizedSha256");
                UUID id=uuid(member,"importId",INVALID_SERP_CORPUS_FORMAT);
                String hash=string(member,"normalizedSha256",64,INVALID_SERP_CORPUS_FORMAT);
                if(!distinct.add(id)||!SerpCorpusReceipt.validSha(hash))throw SerpCorpusBody.invalid();
                picked.add(new Selection(id,hash));
            }
            return repo.preview(ws,p,actor,cfg,SerpCorpusReceipt.canonicalSelection(picked));
        }finally{input.removeAll();}
    }
    Corpus confirm(UUID ws,UUID p,String actor,HttpServletRequest request){
        repo.authorize(ws,p,actor,true);
        var keys=Collections.list(request.getHeaders("Idempotency-Key"));
        String key=keys.size()==1?keys.getFirst():null;
        if(key==null||!key.matches("[A-Za-z0-9._:-]{16,128}"))throw SerpCorpusBody.headers();
        ObjectNode input=(ObjectNode)SerpCorpusBody.read(request,SerpCorpusBody.MAX_CONFIRM_BYTES);
        try{
            exact(input,INVALID_SERP_CORPUS_CONFIRMATION,"previewId","previewHash","confirmCorpus");
            String hash=string(input,"previewHash",64,INVALID_SERP_CORPUS_CONFIRMATION);
            if(!SerpCorpusReceipt.validSha(hash)||!confirmed(input,"confirmCorpus"))throw new SerpCorpusProblem(INVALID_SERP_CORPUS_CONFIRMATION);
            return repo.confirm(ws,p,actor,uuid(input,"previewId",INVALID_SERP_CORPUS_CONFIRMATION),hash,key);
        }finally{input.removeAll();}
    }
    private void getGate(UUID ws,UUID p,String actor,boolean owner,HttpServletRequest request){
        repo.authorize(ws,p,actor,owner);
        SerpCorpusRequestFilter.requireEmptyGet(request);
    }
    Preview getPreview(UUID ws,UUID p,String actor,UUID id,HttpServletRequest request){
        getGate(ws,p,actor,true,request);return repo.getPreview(ws,p,actor,id);
    }
    Corpus get(UUID ws,UUID p,String actor,UUID id,HttpServletRequest request){
        getGate(ws,p,actor,false,request);return repo.getCorpus(ws,p,actor,id);
    }
    History history(UUID ws,UUID p,String actor,UUID cursor,HttpServletRequest request){
        getGate(ws,p,actor,false,request);return repo.history(ws,p,actor,cursor);
    }
    private static void exact(JsonNode n,SerpCorpusProblem.Code code,String... fields){
        if(n==null||!n.isObject()||n.size()!=fields.length||!Arrays.stream(fields).allMatch(n::has))throw new SerpCorpusProblem(code);
    }
    private static String string(JsonNode n,String key,int max,SerpCorpusProblem.Code code){
        JsonNode v=n.get(key);if(v==null||!v.isTextual()||v.textValue().isBlank()||v.textValue().length()>max)throw new SerpCorpusProblem(code);
        return v.textValue();
    }
    private static boolean confirmed(JsonNode n,String key){
        JsonNode v=n.get(key);return v!=null&&v.isBoolean()&&v.booleanValue();
    }
    private static UUID uuid(JsonNode n,String key,SerpCorpusProblem.Code code){
        String s=string(n,key,36,code);try{UUID u=UUID.fromString(s);if(!u.toString().equals(s))throw new IllegalArgumentException();return u;}
        catch(IllegalArgumentException ex){throw new SerpCorpusProblem(code);}
    }
}
