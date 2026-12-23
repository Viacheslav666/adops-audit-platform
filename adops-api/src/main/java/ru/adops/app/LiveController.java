package ru.adops.app;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.UUID;
import static ru.adops.app.LiveModels.*;
import static ru.adops.app.ScopeModels.Items;

@RestController
@RequestMapping("/api/v1/projects/{id}")
class LiveController {
    private static final String W="X-Workspace-Id";
    private final LiveService service;
    LiveController(LiveService service){this.service=service;}
    private static UUID ws(String raw){
        if(raw==null||raw.isBlank())throw PlanOnlyProblem.bad("WORKSPACE_REQUIRED","X-Workspace-Id header required");
        try{UUID u=UUID.fromString(raw);if(!u.toString().equalsIgnoreCase(raw))throw new IllegalArgumentException();return u;}
        catch(IllegalArgumentException ex){throw PlanOnlyProblem.bad("INVALID_WORKSPACE","Invalid workspace identifier");}
    }
    @GetMapping("/live-capability")
    Capability capability(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,Authentication auth){return service.capability(ws(w),id,auth.getName());}
    @GetMapping("/domain-claims/{claimId}/controlled-proof")
    Object proof(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID claimId,Authentication auth){
        var proof=service.proof(ws(w),id,claimId,auth.getName());return proof.<Object>map(x->x).orElse(com.fasterxml.jackson.databind.node.NullNode.getInstance());
    }
    @PostMapping("/audit-drafts/{draftId}/live-preview")
    Preview preview(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID draftId,@RequestBody PreviewRequest body,Authentication auth){
        return service.preview(ws(w),id,draftId,auth.getName(),body);
    }
    @PostMapping("/audit-drafts/{draftId}/live-preview-v2")
    V2Preview previewV2(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID draftId,@RequestBody V2PreviewRequest body,Authentication auth){
        return service.previewV2(ws(w),id,draftId,auth.getName(),body);
    }
    @PostMapping("/audit-drafts/{draftId}/live-preview-v3")
    V2Preview previewV3(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID draftId,@RequestBody V3PreviewRequest body,Authentication auth){return service.previewV3(ws(w),id,draftId,auth.getName(),body);}
    @PostMapping("/audit-drafts/{draftId}/live-preview-v4")
    V2Preview previewV4(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID draftId,@RequestBody V4PreviewRequest body,Authentication auth){return service.previewV4(ws(w),id,draftId,auth.getName(),body);}
    @PostMapping("/audit-drafts/{draftId}/live-preview-v5")
    V2Preview previewV5(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID draftId,@RequestBody V5PreviewRequest body,Authentication auth){return service.previewV5(ws(w),id,draftId,auth.getName(),body);}
    @GetMapping("/live-consents")
    Items<Consent> consents(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,Authentication auth){return service.consents(ws(w),id,auth.getName());}
    @PostMapping("/live-consents") @ResponseStatus(HttpStatus.CREATED)
    Consent approve(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@RequestBody Approve body,Authentication auth){return service.approve(ws(w),id,auth.getName(),body);}
    @PostMapping("/live-consents/{consentId}/revoke")
    Consent revoke(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID consentId,Authentication auth,
                   @RequestBody(required=false) OwnershipModels.EmptyRequest body){return service.revoke(ws(w),id,auth.getName(),consentId);}
    @PostMapping("/live-runs") @ResponseStatus(HttpStatus.ACCEPTED)
    Run launch(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@RequestHeader(name="Idempotency-Key",required=false) String key,
               @RequestBody Launch body,Authentication auth){return service.launch(ws(w),id,auth.getName(),key,body);}
    @GetMapping("/live-runs")
    Items<Run> runs(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,Authentication auth){return service.runs(ws(w),id,auth.getName());}
    @GetMapping("/live-runs/{runId}")
    Run run(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth){return service.run(ws(w),id,runId,auth.getName());}
    @GetMapping("/live-runs/{runId}/rules")
    Items<RuleState> rules(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth){return service.rules(ws(w),id,runId,auth.getName());}
    @GetMapping("/live-runs/{runId}/evidence")
    Items<Evidence> evidence(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth){return service.evidence(ws(w),id,runId,auth.getName());}
    @PostMapping("/live-runs/{runId}/cancel")
    Run cancel(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth,
               @RequestBody(required=false) OwnershipModels.EmptyRequest body){return service.cancel(ws(w),id,runId,auth.getName());}
}
