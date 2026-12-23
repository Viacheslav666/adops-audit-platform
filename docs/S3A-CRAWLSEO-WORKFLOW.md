# CrawlSEO read-existing coordinator (S3a)

The operator may import historical issues for one explicit already completed CrawlSEO v0.4.0 crawl. This is **source history**, not a new scan, local crawl, or an audit verdict. Every import/result has `authorizesMetricPass=false`. There is no discovery/latest operation, creation or rescan POST at provider, paid operation, or catalog readiness change. No external traffic was performed in development/acceptance.

## Server-only configuration

All gates default false. An administrator may configure precisely one reviewed binding on an isolated dev/test installation, after approving network egress separately. A configured bootstrap OWNER must poll the exact bound workspace (the service does not pretend other workspaces have a worker).

* `ADOPS_CRAWLSEO_ENABLED`, `ADOPS_CRAWLSEO_EGRESS_APPROVED`, `ADOPS_CRAWLSEO_WORKER_ENABLED`
* `ADOPS_CRAWLSEO_WORKSPACE_ID`, `ADOPS_CRAWLSEO_PROJECT_ID`, `ADOPS_CRAWLSEO_CONNECTOR_ID`: exact UUIDs, never accepted as configuration from an end-user request.
* `ADOPS_CRAWLSEO_ORIGIN`: canonical HTTPS administrative endpoint, no path/query/fragment/userinfo. `ADOPS_CRAWLSEO_PIN`: reviewed exact IPv4 numeric address, concrete pinned transport validates public/private eligibility; no OS DNS fallback, redirects or proxies.
* `ADOPS_CRAWLSEO_SITE_ID`, `ADOPS_CRAWLSEO_EXPECTED_DOMAIN`: source site ID and canonical exact project host.
* `ADOPS_CRAWLSEO_CREDENTIAL_REF`: administrative credential revision/reference. `ADOPS_CRAWLSEO_API_KEY`: secret environment injection only, never persisted or returned. Use deployment secret store and rotate reference when changing credential identity. Provider key requires safe bearer characters and length <=1024. No default credential or shared generic transport bean.
* TLS uses strict system trust and pin transport; gate initializes contexts only, not sockets. No enablement in non-dev/test profile in this pilot.

Binding SHA-256 binds workspace/project/connector/source version/origin/site/domain/credential reference/pin, with a pinned newline-delimited v1 representation; actual secret excluded. Current project config host is checked in service and under DB project lock. Config version and binding changes fence queued/reserved imports. Disabled/missing binding permits reading history and cancellation; an old queued job whose binding/connector is removed or changed to another ID may remain queued until explicit owner cancellation; no stale request is dispatched. Exact replay of ALL reviewed fields returns existing history even disabled. The immutable POST snapshot is checked under project lock; stale config or same connector identifier with changed binding returns 409 IMPORT_PREVIEW_STALE before reservation; reused key with different expected fields returns IDEMPOTENCY_CONFLICT. Import history echoes the masked revision. Do not retry with a new key after ambiguous response.

## API and durable boundary

Routes under `/api/v1/projects/{id}` honor X-Workspace-Id, authentication, membership and CSRF, OWNER create/cancel only. GET crawlseo-connection returns masked available/connectorId/sourceVersion/siteId/expectedDomain/configVersionId/bindingRevision/blockers. POST crawlseo-imports accepts only connectorId, exact crawlId, confirmReadExisting=true, configVersionId, siteId, expectedDomain, bindingRevision, and Idempotency-Key; returns 202. GET crawlseo-imports returns newest 100 + exact total; GET /{importId} detail; POST /{importId}/cancel idempotently cancels nonterminal run. No raw URLs from provider, messages, credentials, origin, pin, raw body, or raw exception returned. A normalized URL hash and sameDomain are not a target or permission to fetch it.

Queue is durable, one active import/project, 10/hour, 1000 history. Once committed, a single exact reserved GET can be executed. One attempt only; intent replay never dispatches, no automatic retry after uncertain network response. Durable normalized result accepted only for still-active matching claim, same source/site/crawl/config/binding/lease, and matching committed reservation. Cancellation prevents stale writes. Provider errors map to safe reason enum. Partial or inconsistent provider coverage remains visible, not promoted to local rule PASS.

## Acceptance

`CrawlSeoWorkflowPostgresTest`: fresh actual PG with V001–V011, non-superuser runtime; actual TLS loopback lab maps test socket only, verified exact configured private pin/host and one GET then durable normalized history, owner/viewer, default disabled, cancellation, exact replay after disabling. Pure connector/pin transport tests independently exercise strict TLS/auth and response validation. MockMvc full Boot test checks auth/CSRF/unknown-field rejection and default unavailable without new import (hosted Testcontainers CI; local reduced checkout lacks app entry class). No real CrawlSEO credentials or provider requests used.
