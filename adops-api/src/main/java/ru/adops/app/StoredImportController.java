package ru.adops.app;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.UUID;
import static ru.adops.app.StoredImportService.*;
import static ru.adops.app.StoredImportRepository.*;

@RestController
@RequestMapping("/api/v1/projects/{id}")
class StoredImportController {
    private static final String W="X-Workspace-Id";
    private final StoredImportService service;
    StoredImportController(StoredImportService service){this.service=service;}
    private static UUID ws(String raw){
        if(raw==null||raw.isBlank())throw PlanOnlyProblem.bad("WORKSPACE_REQUIRED","X-Workspace-Id header required");
        try{UUID u=UUID.fromString(raw);if(!u.toString().equalsIgnoreCase(raw))throw new IllegalArgumentException();return u;}
        catch(IllegalArgumentException ex){throw PlanOnlyProblem.bad("INVALID_WORKSPACE","Invalid workspace identifier");}
    }
    @PostMapping("/stored-import-plans") @ResponseStatus(HttpStatus.CREATED)
    PlanView create(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,Authentication auth,@RequestBody JsonNode body){
        return service.create(ws(w),id,auth.getName(),body);}
    @GetMapping("/stored-import-plans/{planId}")
    PlanView plan(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID planId,Authentication auth){
        return service.getPlan(ws(w),id,auth.getName(),planId);}
    @PostMapping("/stored-import-runs") @ResponseStatus(HttpStatus.CREATED)
    RunView launch(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@RequestHeader(name="Idempotency-Key",required=false) String key,
        @RequestBody JsonNode body,Authentication auth){return service.launch(ws(w),id,auth.getName(),key,body);}
    @GetMapping("/stored-import-runs")
    ScopeModels.Items<RunView> history(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,Authentication auth){
        return service.history(ws(w),id,auth.getName());}
    @GetMapping("/stored-import-runs/{runId}")
    RunView run(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth){
        return service.get(ws(w),id,auth.getName(),runId);}
    @GetMapping("/stored-import-runs/{runId}/rules")
    ScopeModels.Items<RuleView> rules(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth){
        return service.rules(ws(w),id,auth.getName(),runId);}
    @GetMapping("/stored-import-runs/{runId}/evidence")
    ScopeModels.Items<EvidenceView> evidence(@RequestHeader(name=W,required=false) String w,@PathVariable UUID id,@PathVariable UUID runId,Authentication auth){
        return service.evidence(ws(w),id,auth.getName(),runId);}
}
