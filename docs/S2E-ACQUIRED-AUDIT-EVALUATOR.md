# S2e: typed acquired evidence bridge

Pure `ru.adops.domain.audit.AcquiredAuditEvaluator` connects `GuardedHttpWalk.Result` to existing revision-pinned `FixtureHttpEvaluator`, `RobotsEvaluator`, `SitemapEvaluator` and `MetaRobotsEvaluator`. No network adapter, DNS, HTTP, renderer, provider or scheduler is added or invoked. The server worker must obtain all evidence with current ownership/approval, durable admission quotas, run lease fencing and bounded acquisition. S2d single-target pilot is unchanged.

## Server contracts

- `AuditPlan(PlanBinding, ApprovedTargets, Set<URI> acquisitionRoots, List<HttpEvidenceModel.Plan> httpRules, RobotsPlan, SitemapEvaluator.Policy, MetaPlan)` freezes exact, canonical S2a scope-url-v1 URL inventory, including explicit independent acquisition roots. Maximum 100 exact URLs, ≤500 HTTP probes total, ≤500 meta findings/robots requests, explicit per-page agents, bounded sitemap locations/documents. Each rule probe/request/expected destination/document/page is explicitly approved. M01 four-origin inventory supplied by frozen rule profile; no origin/path inference or automatic target addition. Policy and source identity must equal tenant/project/run/plan hash. It is not proof of authorization or a runtime flag. Rule-specific policy booleans (Canonry/render/legacy alias/308 applicability) must be frozen by the server's chosen approved profile, not passed by the customer.
- `Acquisition(URI requested, Instant observedAt, EvidenceBinding binding, String artifactSha256, GuardedHttpWalk.Result walk)` wraps a server-created, persisted/redacted artifact identity, source ID and SHA-256 metadata, after an actual guarded walk. Not a client request contract. Source authenticity, digest verification against immutable artifact store, current run lease/tenant binding and timestamp capture must happen at server ingress; a Java record alone does not authenticate evidence. Exact requested root, plan IDs, approved hops, public numeric peer, TLS flag consistency, redirect trace chain, limits, framing completeness and counters are checked again. Unplanned/duplicate/cross-plan/contradictory receipts fail closed before evaluation (worker should classify inconsistent evidence as failure, not PASS). Empty or stale observations remain unknown. Evidence body and header bytes bounded per walk and 32MB aggregate. Raw response body/headers are not part of `AuditResult`.
- `evaluate(AuditPlan,List<Acquisition>) -> AuditResult` reports immutable HTTP and indexing result maps and per-acquisition source end/reason/artifact identity/digest/observedAt. All source IDs are server-owned. Indexing findings preserve local vs parent verdicts and artifact references. Unapproved sitemap-discovered loc values are hashed/redacted (no raw unapproved URLs, credentials or query values exposed or acquired). A sitemap loc is never a fetch instruction. No evidence is synthesized for missing providers, body, policy or scope.

## Semantic mapping and known limitations

| Check | Mapping |
|---|---|
| M01 | Explicit direct canonical baseline plus all four expected origins, redirect hops with exact planned destination; evaluator can PASS only with complete profile/trace. |
| M02 | Explicit same-path HTTP→HTTPS trace; required Canonry absence stays PARTIAL per profile. |
| M03 | Slash-policy trace; independent canonical and sitemap metadata absent in current guard, so HTTP success alone is PARTIAL. Known redirect defect may FAIL. |
| M04 | Explicit legacy alias trace only; existing explicit N/A policy preserved. |
| M08 | Same pure missing-URL evaluation, complete response 404/410, unavailable statuses NO_DATA. |
| M10 | Successful guard HTTPS hop attests handshake/chain/hostname validation, but no certificate dates → PARTIAL. Guard denial/error or missing TLS receipt cannot assert a chain/expiry defect → NO_DATA. A future trusted TLS metadata adapter is needed for full M10. |
| M26 | Exact direct robots response, no redirect-content substitution, local rules parsed; required CrawlSEO/GSC source gap prevents parent PASS. |
| M27 | Preapproved sitemap document bodies and exact directly observed page status only; canonical/noindex facts unknown, no discovered page or child acquisition. Provider gaps remain PARTIAL/NO_DATA unless known defect. |
| M28 | Exact direct HTML/status/X-Robots-Tag receipt, body completeness; static result only. Required renderer/Canonry sources per frozen policy remain missing. Known restrictive directive remains FAIL. No redirect-final HTML substituted for original URL. |

`GuardedHttpWalk.End` mapped to transport error, policy-blocked or limit-reached completion without converting failures into content findings. Redirect omitted due S2d redirect limit yields incomplete trace, not PASS. Known status/Location defects can FAIL even if the scope blocks following (completeness remains false). Existing evaluators own verdict semantics; no parallel duplicate evaluator is introduced. No artifact body persisted. Follow-up integration still requires multi-target durable budget admission, immutable plan/profile and source delivery, verified storage, cancellation/lease policy, real TLS dates/canonical/sitemap page metadata acquisition and renderer/provider adapters. Do not mark comprehensive live audit or missing source PASS.

## Verification

Offline Java21 Maven `-f adops-domain/pom.xml -Dtest=AcquiredAuditEvaluatorTest test`, 10/10 synthetic guard+mapping tests. Four mirrors, canonical trace, missing Canonry/metadata, legacy known defect, redirect limit, TLS partial/unknown, M08, robots/sitemap/meta local-parent semantics, no discovery/content substitution, redaction of unapproved sitemap loc, stale/duplicate/mismatched/forged receipt rejection. No real network.
