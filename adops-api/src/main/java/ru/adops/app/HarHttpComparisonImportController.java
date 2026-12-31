package ru.adops.app;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.Collections;
import java.util.UUID;
import static ru.adops.app.HarHttpComparisonImportRepository.*;

/** Existing project and tenant authorization; offline only; never a browser or external API connector. */
@RestController
@RequestMapping("/api/v1/projects/{id}")
class HarHttpComparisonImportController {
    private static final String W="X-Workspace-Id";
    private final HarHttpComparisonImportService service;
    HarHttpComparisonImportController(HarHttpComparisonImportService service){this.service=service;}
    private static UUID ws(HttpServletRequest request){
        var headers=Collections.list(request.getHeaders(W));
        if(headers.isEmpty()||headers.size()==1&&headers.getFirst().isBlank())throw new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.INVALID_HAR_HTTP_COMPARISON_HEADERS);
        if(headers.size()!=1)throw new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.INVALID_HAR_HTTP_COMPARISON_HEADERS);
        try{
            String raw=headers.getFirst();UUID u=UUID.fromString(raw);
            if(!u.toString().equals(raw))throw new IllegalArgumentException();return u;
        }catch(IllegalArgumentException ex){throw new HarHttpComparisonProblem(HarHttpComparisonProblem.Code.INVALID_HAR_HTTP_COMPARISON_HEADERS);}
    }
    private static String key(HttpServletRequest request){
        var headers=Collections.list(request.getHeaders("Idempotency-Key"));
        // Service validates after actual OWNER authorization, even when the header is ambiguous.
        return headers.size()==1?headers.getFirst():null;
    }
    // No @RequestBody allocation; the service proves actual current tenant OWNER before reading.
    @PostMapping("/har-http-comparison-import-previews") @ResponseStatus(HttpStatus.CREATED)
    Preview preview(@PathVariable UUID id,Authentication auth,HttpServletRequest request){
        HarHttpComparisonUploadFilter.requireCanonicalPost(request,id,HarHttpComparisonUploadFilter.PREVIEWS);
        return service.preview(ws(request),id,auth.getName(),request);
    }
    @GetMapping("/har-http-comparison-import-previews/{previewId}")
    Preview getPreview(@PathVariable UUID id,@PathVariable UUID previewId,Authentication auth,HttpServletRequest request){
        HarHttpComparisonUploadFilter.requireCanonicalGet(request,id,HarHttpComparisonUploadFilter.PREVIEWS,previewId);
        return service.getPreview(ws(request),id,auth.getName(),previewId);
    }
    @PostMapping("/har-http-comparison-imports") @ResponseStatus(HttpStatus.CREATED)
    Import confirm(@PathVariable UUID id,Authentication auth,HttpServletRequest request){
        HarHttpComparisonUploadFilter.requireCanonicalPost(request,id,HarHttpComparisonUploadFilter.IMPORTS);
        return service.confirm(ws(request),id,auth.getName(),key(request),request);
    }
    @GetMapping("/har-http-comparison-imports")
    ScopeModels.Items<ImportSummary> history(@PathVariable UUID id,Authentication auth,HttpServletRequest request){
        HarHttpComparisonUploadFilter.requireCanonicalGet(request,id,HarHttpComparisonUploadFilter.IMPORTS,null);
        return service.history(ws(request),id,auth.getName());
    }
    @GetMapping("/har-http-comparison-imports/{importId}")
    Import get(@PathVariable UUID id,@PathVariable UUID importId,Authentication auth,HttpServletRequest request){
        HarHttpComparisonUploadFilter.requireCanonicalGet(request,id,HarHttpComparisonUploadFilter.IMPORTS,importId);
        return service.get(ws(request),id,auth.getName(),importId);
    }
}
