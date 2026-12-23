package ru.adops.app;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.Instant;
import java.util.*;
import static ru.adops.app.LiveModels.*;
import static ru.adops.app.ScopeModels.Items;

/** Control plane only: reads, previews, explicit consent and durable run requests never execute I/O. */
@Service
class LiveService {
    private static final List<String> SUPPORTED=List.of("M-08");
    private static final ScopeModels.Limits LIMITS=new ScopeModels.Limits(32,64,4194304,32768,3,1,120000);
    private final OwnershipAccess access;
    private final ScopeSetupGate setup;
    private final LivePilotGate gate;
    private final FutureAuditDraftRepository drafts;
    private final DomainScopeRepository scopes;
    private final ControlledTxtVerificationRepository controlled;
    private final LiveConsentRepository consents;
    private final LiveRunRepository runs;
    private final LiveEvidenceResultRepository evidence;
    private final PlanOnlyService projects;
    private final TransactionTemplate readTx;
    LiveService(OwnershipAccess access,ScopeSetupGate setup,LivePilotGate gate,FutureAuditDraftRepository drafts,
        DomainScopeRepository scopes,ControlledTxtVerificationRepository controlled,LiveConsentRepository consents,
        LiveRunRepository runs,LiveEvidenceResultRepository evidence,PlanOnlyService projects,PlatformTransactionManager tx){
        this.access=access;this.setup=setup;this.gate=gate;this.drafts=drafts;this.scopes=scopes;this.controlled=controlled;this.consents=consents;
        this.runs=runs;this.evidence=evidence;this.projects=projects;readTx=new TransactionTemplate(tx);readTx.setReadOnly(true);readTx.setTimeout(5);
    }
    private void authorize(UUID ws,UUID p,String actor,boolean write){
        if(TransactionSynchronizationManager.isActualTransactionActive())throw new IllegalStateException("Live operation requires own transaction boundaries");
        readTx.executeWithoutResult(s->access.authorize(ws,p,actor,write));
    }
    private void requireAvailable(UUID ws){
        if(!setup.enabled(ws))throw new PlanOnlyProblem(HttpStatus.FORBIDDEN,"SCOPE_SETUP_DISABLED","Scope setup disabled");
        if(!gate.liveAvailable(ws))throw new PlanOnlyProblem(HttpStatus.SERVICE_UNAVAILABLE,"LIVE_HTTP_UNAVAILABLE","Controlled live HTTP unavailable");
    }
    public Capability capability(UUID ws,UUID p,String actor){
        authorize(ws,p,actor,false);return capability(ws);
    }
    private Capability capability(UUID ws){
        var b=new ArrayList<>(gate.blockers(ws));if(!setup.enabled(ws))b.add("SCOPE_SETUP_DISABLED");
        return new Capability(setup.enabled(ws)&&gate.proofAvailable(ws),setup.enabled(ws)&&gate.liveAvailable(ws),List.copyOf(b),SUPPORTED);
    }
    public Optional<ControlledProof> proof(UUID ws,UUID p,UUID claim,String actor){
        authorize(ws,p,actor,false);
        var state=readTx.execute(t->{access.authorize(ws,p,actor,false);return scopes.claims(ws,p).stream().filter(c->c.claim().id().equals(claim)).findFirst().orElseThrow(PlanOnlyProblem::missing);});
        return controlled.controlledProof(ws,p,claim,actor).map(proof->{
            String status=state.revocation()!=null?"REVOKED":!proof.validUntil().isAfter(Instant.now())||!state.claim().expiresAt().isAfter(Instant.now())?"EXPIRED":"VERIFIED";
            return new ControlledProof(proof.attemptId(),proof.observedAt(),proof.validUntil(),"CONTROLLED_DNS_TXT",proof.receiptSha256(),status,false);
        });
    }
    private record DraftScope(FutureAuditDraftRepository.DraftState draft,DomainScopeRepository.Scope scope,boolean current){}
    private DraftScope draftScope(UUID ws,UUID p,UUID id,String actor){
        var draft=drafts.list(ws,p,actor).stream().filter(d->d.draft().id().equals(id)).findFirst()
            .orElseThrow(()->new PlanOnlyProblem(HttpStatus.NOT_FOUND,"DRAFT_NOT_FOUND","Audit draft not found"));
        return readTx.execute(t->{
            access.authorize(ws,p,actor,false);
            var scope=scopes.getScope(ws,p,draft.draft().scopeVersionId()).orElseThrow(PlanOnlyProblem::missing);
            boolean current=scopes.scopes(ws,p).stream().max(Comparator.comparingInt(DomainScopeRepository.Scope::version)).map(s->s.id().equals(scope.id())).orElse(false);
            return new DraftScope(draft,scope,current);
        });
    }
    public Preview preview(UUID ws,UUID p,UUID draftId,String actor,PreviewRequest request){
        authorize(ws,p,actor,true);
        if(request==null||request.missingUrl()==null||!Boolean.TRUE.equals(request.confirmKnownMissing()))
            throw PlanOnlyProblem.bad("INVALID_LIVE_PREVIEW","Explicit known missing URL confirmation required");
        var ds=draftScope(ws,p,draftId,actor);var d=ds.draft().draft();var scope=ds.scope();
        String missing=request.missingUrl();var targets=scope.targets().stream().map(DomainScopeRepository.Target::url).toList();
        if(!targets.contains(missing)||!d.selectedRuleIds().contains("M-08"))throw PlanOnlyProblem.bad("INVALID_LIVE_PREVIEW","Select exact scoped missing URL and M-08");
        var blockers=new ArrayList<>(capability(ws).blockers());
        if(!ds.draft().status().equals("PREPARED"))blockers.add("DRAFT_INACTIVE");
        if(!ds.current())blockers.add("SCOPE_STALE");
        if(!readTx.execute(t->projects.getProject(ws,actor,p)).configVersionId().equals(d.configVersionId()))blockers.add("CONFIG_STALE");
        var proofs=new ArrayList<Proof>();
        for(UUID claim:scope.targets().stream().map(DomainScopeRepository.Target::claimId).distinct().sorted().toList()){
            var proof=proof(ws,p,claim,actor);
            if(proof.isEmpty()||!proof.get().status().equals("VERIFIED")){if(!blockers.contains("CONTROLLED_PROOF_REQUIRED"))blockers.add("CONTROLLED_PROOF_REQUIRED");}
            else {var x=proof.get();proofs.add(new Proof(claim,x.attemptId(),x.validUntil(),x.receiptSha256()));}
        }
        if(!blockers.isEmpty())return previewView(null,null,d,scope,missing,proofs,null,false,blockers);
        try{
            var approved=consents.preview(ws,p,actor,draftId,missing,true);
            var bound=approved.proofBindings().stream().map(x->new Proof(x.claimId(),x.attemptId(),x.validUntil(),x.receiptSha256())).toList();
            return previewView(approved.id(),approved.previewSha256(),d,scope,approved.missingUrl(),bound,approved.expiresAt(),true,List.of());
        }catch(LiveConsentRepository.Problem ex){
            // Preview state may change after the advisory preflight; repository never persists blocked state.
            if(ex.status()==409)return previewView(null,null,d,scope,missing,proofs,null,false,List.of(ex.code()));
            throw ex;
        }
    }
    private Preview previewView(UUID id,String digest,FutureAuditDraftRepository.Draft d,DomainScopeRepository.Scope scope,
        String missing,List<Proof> proofs,Instant expires,boolean eligible,List<String> blockers){
        var ids=d.selectedRuleIds();return new Preview(id,digest,d.id(),scope.id(),scope.scopeSha256(),d.configVersionId(),d.catalogVersion(),
            ids,supported(ids),unsupported(ids),scope.targets().stream().map(DomainScopeRepository.Target::url).toList(),missing,List.copyOf(proofs),
            LIMITS,1,2,expires,eligible,List.copyOf(blockers),0,"USD");
    }
    private static List<String> supported(List<String> ids){return ids.stream().filter(SUPPORTED::contains).toList();}
    private static List<String> unsupported(List<String> ids){return ids.stream().filter(x->!SUPPORTED.contains(x)).toList();}
    public Consent approve(UUID ws,UUID p,String actor,Approve body){
        authorize(ws,p,actor,true);requireAvailable(ws);
        if(body==null||body.previewId()==null||!hash(body.previewSha256()))throw PlanOnlyProblem.bad("INVALID_LIVE_CONSENT","Preview ID and SHA-256 required");
        var approved=consents.approve(ws,p,actor,body.previewId(),body.previewSha256());
        var state=consents.listConsents(ws,p,actor).stream().filter(c->c.consent().id().equals(approved.id())).findFirst().orElseThrow();
        return consent(state.consent(),state.status());
    }
    public Items<Consent> consents(UUID ws,UUID p,String actor){
        authorize(ws,p,actor,false);var states=consents.listConsents(ws,p,actor);
        return new Items<>(states.stream().limit(100).map(s->consent(s.consent(),s.status())).toList(),states.size());
    }
    public Consent revoke(UUID ws,UUID p,String actor,UUID consent){
        authorize(ws,p,actor,true);var c=consents.revoke(ws,p,actor,consent);return consent(c.consent(),c.status());
    }
    private static Consent consent(LiveConsentRepository.Consent c,String status){return new Consent(c.id(),c.consentSha256(),c.previewId(),c.expiresAt(),status);}
    private static boolean hash(String s){return s!=null&&s.matches("[0-9a-f]{64}");}
    public Run launch(UUID ws,UUID p,String actor,String key,Launch body){
        authorize(ws,p,actor,true);
        if(body==null||body.consentId()==null||!hash(body.consentSha256())||key==null||!key.matches("[A-Za-z0-9._:-]{16,128}"))
            throw PlanOnlyProblem.bad("INVALID_LAUNCH","Consent, hash and idempotency key required");
        var replay=runs.replay(ws,p,actor,body.consentId(),body.consentSha256(),key);
        if(replay.isPresent())return mapRun(ws,p,actor,replay.get().id());
        requireAvailable(ws);
        var r=runs.launch(ws,p,actor,body.consentId(),body.consentSha256(),key);
        return mapRun(ws,p,actor,r.id());
    }
    public Items<Run> runs(UUID ws,UUID p,String actor){
        authorize(ws,p,actor,false);var items=runs.list(ws,p,actor);
        return new Items<>(items.stream().limit(100).map(r->mapRun(ws,p,actor,r.id())).toList(),items.size());
    }
    public Run run(UUID ws,UUID p,UUID id,String actor){authorize(ws,p,actor,false);return mapRun(ws,p,actor,id);}
    public Items<RuleState> rules(UUID ws,UUID p,UUID id,String actor){
        authorize(ws,p,actor,false);var snapshot=runs.snapshot(ws,p,id,actor).orElseThrow(PlanOnlyProblem::missing);
        return new Items<>(snapshot.jobs().stream().map(j->{
            Boolean complete=j.complete();
            if(complete==null&&!j.status().equals("QUEUED")&&!j.status().equals("RUNNING"))complete=false;
            return new RuleState(j.ruleId(),j.status(),j.verdict(),j.reason(),complete,j.reason()==null?List.of():List.of(j.reason()),
                j.evidenceId()==null?List.of():List.of(j.evidenceId().toString()),List.of());
        }).toList());
    }
    public Items<Evidence> evidence(UUID ws,UUID p,UUID id,String actor){
        authorize(ws,p,actor,false);runs.get(ws,p,id,actor).orElseThrow(PlanOnlyProblem::missing);
        return new Items<>(evidence.evidence(ws,p,id,actor).stream().map(e->new Evidence(e.id(),e.ruleId(),e.source(),e.observedAt(),e.observedAt(),e.artifactSha256(),"JSON",e.artifactBytes(),e.normalizerRevision())).toList());
    }
    public Run cancel(UUID ws,UUID p,UUID id,String actor){
        authorize(ws,p,actor,true);runs.cancel(ws,p,id,actor);return mapRun(ws,p,actor,id);
    }
    private Run mapRun(UUID ws,UUID p,String actor,UUID id){
        var snapshot=runs.snapshot(ws,p,id,actor).orElseThrow(PlanOnlyProblem::missing);
        var r=snapshot.run();var jobs=snapshot.jobs();
            var execution=new LinkedHashMap<String,Integer>();for(String s:List.of("QUEUED","RUNNING","COMPLETED","ERROR","SKIPPED","CANCELLED"))execution.put(s,0);
            var verdicts=new LinkedHashMap<String,Integer>();for(String s:List.of("PASS","FAIL","PARTIAL","NO_DATA","NOT_APPLICABLE","MANUAL_REVIEW"))verdicts.put(s,0);
            int informative=0,passed=0;var ids=new ArrayList<String>();
            for(var j:jobs){ids.add(j.ruleId());execution.merge(j.status(),1,Integer::sum);if(j.verdict()!=null)verdicts.merge(j.verdict(),1,Integer::sum);
                if(Boolean.TRUE.equals(j.complete())&&("PASS".equals(j.verdict())||"FAIL".equals(j.verdict()))){informative++;if("PASS".equals(j.verdict()))passed++;}}
            if(jobs.size()!=r.selected())throw new IllegalStateException("Live job count inconsistent");
            var pv=consents.getPreview(ws,p,r.previewId(),actor).orElseThrow();
            int eligible=r.selected()-verdicts.get("NOT_APPLICABLE");
            return new Run(r.id(),r.projectId(),r.status(),r.createdAt(),pv.configVersionId(),pv.catalogVersion(),r.selected(),execution,verdicts,r.mode(),informative,
                new PlanOnlyModels.Coverage(informative,eligible,eligible==0?null:(double)informative/eligible),informative==0?null:(double)passed/informative,
                r.consentId(),r.previewId(),pv.scopeVersionId(),supported(ids),unsupported(ids));
    }
}
