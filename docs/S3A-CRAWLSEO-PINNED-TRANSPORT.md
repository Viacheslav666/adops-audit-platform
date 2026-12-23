# S3a: concrete administrator-pinned CrawlSEO transport

Complements the v0.4.0 read-existing connector contract. No public controller, bean, deployment, actual CrawlSEO request, provider subscription or API key is enabled by this change. The source-version setting is operator-attested: verify the pinned CrawlSEO deployment/tag and its account-level read API first.

## Server construction

Application-only construction, after independent admin/tenant authorization and egress configuration:

```java
// Illustrative placeholders only; do not activate/default-register.
var binding = new CrawlSeoConnector.Binding(workspaceId, projectId, connectionId,
    URI.create("https://crawlseo.internal:8443"), "server-secret-ref",
    CrawlSeoConnector.VERSION, "provider_site_id", "authorized-site.example.com");
var pin = new PublicAddress(new byte[] {10, 1, 2, 3}); // example admin-approved address only
var transport = CrawlSeoPinnedTransport.systemTrust(binding, pin, scopedSecretProvider);
var connector = new CrawlSeoConnector(binding, transport, Clock.systemUTC());
// Import only a current authorized server job for the explicit provider crawl ID.
```

Illustrative deployment config (not yet a registered property schema):

```yaml
crawlseo:
  enabled: false
  version: v0.4.0
  adminOrigin: https://crawlseo.internal:8443
  adminPin: 10.1.2.3
  workspaceId: '<workspace UUID>'
  projectId: '<project UUID>'
  connectionId: '<server-generated connection UUID>'
  providerSiteId: '<explicit provider site ID>'
  expectedDomain: '<authorized canonical site domain>'
  credentialRef: '<server-managed secret reference>'
```

No keys, URLs, credentials or numeric pins are accepted as arbitrary end-user request fields. Configuration/approval/storage for each tenant-specific binding and scoped credential provider are separate gates; no generic user-controlled connector is registered. `SecretProvider.resolve(workspaceId,projectId,connectorId,credentialRef,budget)` returns a fresh owned char[] from trusted storage. Wrapper validates exact frozen identity, path/query, origin and ref before lookup; key is erased in finally, and no credentials are included in exceptions, request DTOs or receipts. Secret lookup must itself honor budget (the wrapper can reject a late callback and prevent socket action, not cancel arbitrary uncooperative storage code). No shared or default key. Credential ref and raw source URI remain internal; do not expose in dashboard logs. Treat production JVM TLS/HTTP debug or packet capture as sensitive and disable them.

## Transport

Separate `CrawlSeoPinnedHttp11` only supports one exact GET `/api/v1/sites/{siteId}/crawls/{crawlId}/issues?limit=N`. Absolute user URI, `latest`, severity filter, redirects, cookies/proxies, connection pooling, hidden retries, system DNS, generic headers and methods are unsupported. HTTPS origin and port fixed in config; direct numeric socket (no DNS), original TLS SNI and HTTPS endpoint identification with SunJSSE PKIX + certificate validity, verified numeric peer/port pre-handshake and prior to the only credential-bearing request. Normal truststore, no trust-all/no client key managers, no optional online certificate issuer/revocation retrieval. Offline PKIX is not live revocation checking. Admin may explicitly pin public or RFC1918/ULA address for their self-hosted provider; deny loopback, link-local, multicast, unspecified, mapped, metadata ranges including AWS IPv6 metadata prefix, and conservatively IPv4 .0/.255. This is deliberately separate from, and does not widen, the public target SSRF guard. Network-level egress allowlist to exact approved pin:port must still be configured and independently verified before enabling. No implicit default port route other than HTTPS 443 when absent.

Total 10s maximum, connect/read ≤3s, one deadline from start of scoped secret lookup with remaining network budget, raw watchdog closes socket during blocked write/handshake/read; raw first then TLS close, cancel task. Response uses existing strict HTTP/1.x parser with 32KiB total framing/header controls, ≤128 header values, ≤1MiB body, no compression, no upgrades or malformed framing, no chunk extensions/trailers, no truncation passed as evidence. Strict media types/status handled by parent adapter. Redirect status observed only; it is not acted on. Response headers other than single content-type/encoding are discarded (no cookie or Location retained). No credential values in exceptions/receipts/toString. In-memory request bytes wiped after write/finally; JSSE/JVM internal memory cannot be guaranteed to erase immediately.

## Evidence

Java21 offline Maven fixture tests: seven direct transport tests, three scoped-secret wrapper tests, ten existing read adapter tests; 20 total. Ephemeral local TLS fixture uses test-only mapped logical private pin with verified actual local connection, certificate trust/name mismatch and wrong peer before any credential bytes, genuine TLS SNI/Host/Bearer and exact request target, redirect one dial, body/header ambiguity and no-compression denial, timeout/cleanup, rejected pins and invalid keys before socket. This proves local HTTP/TLS behavior under controlled tests, not production network egress or certificate truststore readiness. No real external network/credential.
