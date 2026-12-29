package ru.adops.app;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.Collections;
import java.util.UUID;
import static ru.adops.app.SerpCorpusRepository.*;

/** Existing project and tenant authorization; offline only; never a browser or external API connector. */
@RestController
@RequestMapping("/api/v1/projects/{id}")
class SerpCorpusController {
    private static final String W="X-Workspace-Id";
    private final SerpCorpusService service;
    SerpCorpusController(SerpCorpusService service){this.service=service;}
    private static UUID ws(HttpServletRequest request){
        var headers=Collections.list(request.getHeaders(W));
        if(headers.isEmpty()||headers.size()==1&&headers.getFirst().isBlank())throw new SerpCorpusProblem(SerpCorpusProblem.Code.INVALID_SERP_CORPUS_HEADERS);
        if(headers.size()!=1)throw new SerpCorpusProblem(SerpCorpusProblem.Code.INVALID_SERP_CORPUS_HEADERS);
        try{
            String raw=headers.getFirst();UUID u=UUID.fromString(raw);
            if(!u.toString().equals(raw))throw new IllegalArgumentException();return u;
        }catch(IllegalArgumentException ex){throw new SerpCorpusProblem(SerpCorpusProblem.Code.INVALID_SERP_CORPUS_HEADERS);}
    }
    // No @RequestBody allocation; the service proves actual current tenant OWNER before reading.
    @PostMapping("/serp-corpus-previews") @ResponseStatus(HttpStatus.CREATED)
    Preview preview(@PathVariable UUID id,Authentication auth,HttpServletRequest request){
        SerpCorpusRequestFilter.requireCanonicalPost(request,id,SerpCorpusRequestFilter.PREVIEWS);
        return service.preview(ws(request),id,auth.getName(),request);
    }
    @GetMapping("/serp-corpus-previews/{previewId}")
    Preview getPreview(@PathVariable UUID id,@PathVariable UUID previewId,Authentication auth,HttpServletRequest request){
        SerpCorpusRequestFilter.requireCanonicalGet(request,id,SerpCorpusRequestFilter.PREVIEWS,previewId);
        return service.getPreview(ws(request),id,auth.getName(),previewId,request);
    }
    @PostMapping("/serp-corpora") @ResponseStatus(HttpStatus.CREATED)
    Corpus confirm(@PathVariable UUID id,Authentication auth,HttpServletRequest request){
        SerpCorpusRequestFilter.requireCanonicalPost(request,id,SerpCorpusRequestFilter.IMPORTS);
        return service.confirm(ws(request),id,auth.getName(),request);
    }
    @GetMapping("/serp-corpora")
    History history(@PathVariable UUID id,Authentication auth,HttpServletRequest request){
        SerpCorpusRequestFilter.requireCanonicalGet(request,id,SerpCorpusRequestFilter.IMPORTS,null);
        return service.history(ws(request),id,auth.getName(),SerpCorpusRequestFilter.cursor(request),request);
    }
    @GetMapping("/serp-corpora/{corpusId}")
    Corpus get(@PathVariable UUID id,@PathVariable UUID corpusId,Authentication auth,HttpServletRequest request){
        SerpCorpusRequestFilter.requireCanonicalGet(request,id,SerpCorpusRequestFilter.IMPORTS,corpusId);
        return service.get(ws(request),id,auth.getName(),corpusId,request);
    }
}
