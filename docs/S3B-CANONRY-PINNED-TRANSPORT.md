# S3b: concrete administrator-pinned Canonry v7.200.0 transport

Complements the pure read-existing connector and standard-port domain patch. No network request is performed by construction, no default bean or runtime activation. This does not start Canonry audits, schedule, AI visibility research, use provider credits or edit data. Initial profile is a single explicit stored run in one authorized Canonry provider project.

## Server construction

```java
// Illustrative placeholders; configure only after operator verification and explicit authorization.
var binding = new CanonryConnector.Binding(workspaceId, projectId, connectionId,
    URI.create("https://canonry.internal:8443"), "server-secret-ref",
    CanonryConnector.VERSION, "provider_project_name", "provider_project_id", "authorized-site.example.com");
var pin = new PublicAddress(new byte[] {10, 1, 2, 3}); // example admin-approved address only
var transport = CanonryPinnedTransport.systemTrust(binding, pin, explicitStoredProviderRunId, scopedSecretProvider);
var connector = new CanonryConnector(binding, transport, Clock.systemUTC());
// One transport instance per fenced source import attempt; never reuse after finish, rejection or ambiguity.
```

Illustrative deployment config (not yet a registered property schema):

```yaml
canonry:
  enabled: false
  version: v7.200.0
  adminOrigin: https://canonry.internal:8443
  adminPin: 10.1.2.3
  workspaceId: '<workspace UUID>'
  projectId: '<project UUID>'
  connectionId: '<server-generated connection UUID>'
  providerProjectName: '<explicit provider project name>'
  providerProjectId: '<verified stable provider project ID>'
  expectedDomain: '<authorized canonical site domain>'
  credentialRef: '<server-managed project-scoped read-only API key reference>'
```

No keys, numeric pins, URL origins or route parameters accepted as arbitrary user request fields. `SecretProvider.resolve(workspaceId,projectId,connectorId,credentialRef,budget)` returns a fresh owned char[] from trusted storage. Wrapper validates exact frozen identity/route/query before lookup, then erases char[] in finally; no credentials included in exceptions, request DTOs or receipts. Require operator-verified restricted project-read credential and installation pin/version; full-access bootstrap API key is not acceptable. Credential ref and provider origin remain internal. Secret lookup must itself honor budget (wrapper rejects late callback before socket action; cannot forcibly cancel arbitrary uncooperative storage code). Disable sensitive JVM TLS/HTTP debug or packet capture in production.

## Narrow transport and budgets

`CanonryPinnedHttp11` accepts only typed `Route.PROJECT/SCORE/CRAWL/PAGES/ISSUES/PROJECT_RECHECK` and expected run fixed in config. One exact GET; path/query rendered by code (project GET has no query; score/crawl explicit runId; pages runId/limit100/sort=url; issues runId/limit25; continuation cursor base64url ≤256/2048 respectively). No arbitrary URI, methods, headers, fallback scan, redirects, proxy, cookies, connection pooling, hidden retries, system DNS. Original TLS SNI and HTTPS endpoint identification with stock SunJSSE PKIX + certificate validity; direct numeric socket, verified actual peer/port pre-handshake and prior to sole credential-bearing request. Reuses existing strict HTTP/1.x response parser and existing CrawlSEO admin pin/key validator without broadening CrawlSEO routes or public-target policy. Admin explicitly allowlists public or RFC1918/ULA pin, rejects loopback/link-local/multicast/mapped/metadata addresses and ambiguous .0/.255. Normal admin truststore, no trust-all/no client key managers, no optional online certificate issuer/revocation retrieval. Offline PKIX is not live revocation checking. Network egress must independently restrict exact approved pin:port. Response ≤32KiB header/framing controls, ≤128 header values, ≤1MiB body, no compression/upgrades/trailers/ambiguous framing, no truncated receipt. Remaining deadline watchdog closes raw first, then TLS and cancels task. Response only status, media type, encoding, bounded body. Credential-bearing request byte[] wiped after write/finally; JSSE/JVM memory cannot be guaranteed to erase immediately.

`CanonryPinnedTransport` wraps one session, synchronized, exact project → score → crawl → optional pages and issues → project recheck. ≤14 GET total, ≤5 batches each pages/issues, ≤4MiB cumulative actual body bytes and ≤60s monotonic total from first call, ≤10s per call inclusive secret lookup. Remaining byte/time budget checked before I/O, cap lower than caller limit when needed. It validates continuation cursor equals exact preceding response `nextCursor` (bounded strict JSON), rejects skips while continuation pending before batch cap, cursor replay and post-finish reuse. All errors permanently close session; non-200 status returned for stable adapter mapping and prevents retry. Budget enforcement in process is not durable lease/restart or authorization; runtime source workflow must reserve each GET/byte cap and bind its raw response SHA/bytes/time to ordered stored `SourceEvidence`. No retry after ambiguous call or restart without new authorized attempt. This archive does not activate DB or workflow.

## Verification

Offline Java21 test suite `-pl adops-api -am -Dtest=CanonryPinnedHttp11Test,CanonryPinnedTransportTest,CanonryConnectorTest -Dsurefire.failIfNoSpecifiedTests=false test`: 8 actual mapped loopback TLS fixture tests, 8 session wrapper fixtures, 9 pure connector tests (25 total). Genuine TLS exact SNI/Host/Bearer and route/query, trusted/untrusted/wrong cert and peer no credential bytes, one redirect dial only, malformed/compression/body/deadline bounds, exact project metadata GET with no query, cursor from preceding response, scope/replay/order/14 call and aggregate body cap, all scoped keys wiped, no retry after 429. No external connection, DNS, production credential, provider API or deployment tested. Local mapping is a test-only package seam, not production egress proof.
