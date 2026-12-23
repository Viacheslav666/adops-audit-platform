# Canonry read-existing source coordinator (S3b)

Import one explicitly selected existing Canonry v7.200.0 readiness run. This is historical **source evidence**, never metric PASS or site ownership proof. No provider run creation, live inspection, scan, billing, discovery of latest, arbitrary URL fetching or integration with existing v2 live audit verdicts. No real Canonry credentials or external provider traffic used during development.

## Administrative prerequisites

All three flags false by default: ADOPS_CANONRY_ENABLED, ADOPS_CANONRY_EGRESS_APPROVED, ADOPS_CANONRY_WORKER_ENABLED. A reviewed dev/test bootstrap OWNER worker must poll the exact bound workspace, otherwise unavailable. No support for enabling in production profile in this pilot. Server-only exact one connector:

* ADOPS_CANONRY_WORKSPACE_ID, ADOPS_CANONRY_PROJECT_ID, ADOPS_CANONRY_CONNECTOR_ID (UUIDs).
* ADOPS_CANONRY_ORIGIN canonical HTTPS provider endpoint, ADOPS_CANONRY_PIN exact reviewed numeric IPv4 (concrete pin policy includes supported private administrative targets, never loopback or metadata). No OS DNS, no redirects/proxies, no arbitrary request path.
* ADOPS_CANONRY_PROVIDER_PROJECT_NAME, ADOPS_CANONRY_PROVIDER_PROJECT_ID, ADOPS_CANONRY_EXPECTED_DOMAIN canonical exact project host.
* ADOPS_CANONRY_CREDENTIAL_REF administrative credential version/reference; ADOPS_CANONRY_API_KEY secret environment injection only, never persisted or returned. Use deployment secret store and change revision ref when credential identity changes. Controlled TLS exact hostname and pin; create a fresh concrete transport for each claimed explicit run.

Masked binding revision SHA-256 binds workspace/project/connector/source version/origin/provider name+ID/domain/pin/credential reference (no actual secret), exact config version independently bound under project lock. Operator must review returned connection fields and echo all on POST. Changed config or same connector ID with a different provider binding rejects a new key with 409 IMPORT_PREVIEW_STALE without reservation. Exact original key + all reviewed fields replay prior immutable history, even disabled; changed request under same key 409. Never auto-generate a replacement for an ambiguous key. Removal/change to a new connector UUID may leave old queued import until owner cancels; no stale dispatch.

## API

Scoped under /api/v1/projects/{id}, X-Workspace-Id, authentication, membership, CSRF. OWNER create/cancel only. GET canonry-connection masked available/connectorId/sourceVersion/providerProjectId/providerProjectName/expectedDomain/configVersionId/bindingRevision/blockers. POST canonry-imports with Idempotency-Key accepts connectorId/providerRunId/confirmReadExisting=true/configVersionId/providerProjectId/providerProjectName/expectedDomain/bindingRevision; no source URI, credentials or user cursor accepted. 202 durable import; GET canonry-imports latest100 + exact total; GET /{importId}; POST /{importId}/cancel. Normalize nested score/crawl/page coverage/pages/issue coverage/issues/sources exactly, with explicit null and partial/unavailable states. Every response authorizesMetricPass=false. Never return raw cursor/URI/body/token/upstream message; URL/key hashes are not target URLs or proof of ownership.

## Per-call durable safety

One active per project, 10 imports/hour, 1000 history; attempt1 and 90s lease. Concrete provider transport and connector jointly constrain ordered PROJECT → SCORE → CRAWL → PAGES(max5) → ISSUES(max5) → PROJECT_RECHECK (pages/issues conditional); max14 GET, 4MiB aggregate, 1MiB/call, 60s total and ≤10s/call. No retry or fallback. Read reservation commits before each physical GET with exact endpoint and SHA256 of exact server-derived URI (no raw cursor/path in DB). Wrapper reduces remaining network timeout by DB admission time. Response 200 bounded body immediately hash/count/time before completing intent, before connector's normalized parse; final receipt links every source by same ordered endpoint/request/body digest/length, observedAt ≤ fetchedAt ≤ finalization; no unbound source. Non-success or ambiguous response marks conservative charged failure/no receipt; cancellation/config/owner/lease fences prevent stale final result. No partial result on failed import, only honest provider-declared partial coverage in successful historical receipt.

Acceptance: Java21 pure Canonry connector/pinned transport fixture tests, fresh local PostgreSQL V001–V013 with non-superuser runtime + actual mapped loopback TLS lab 8 exact GET including cursor pages/issues and project recheck, exact persisted normalized receipt, replay disabled and stale descriptor/config, mid-import cancel and 429 no retry. Full Boot MockMvc default-off auth/CSRF/unknown-field test source included for hosted CI.
