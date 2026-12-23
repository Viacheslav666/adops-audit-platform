# S1c — concrete JDK pinned HTTP/1.1 acquisition adapter

**Status:** implementation and synthetic local verification only; not wired into API/worker, default PLAN_ONLY unchanged. No real external target or DNS/provider request. This archive adds 3 Java domain classes, 2 test classes and this document, on top of S1b guard + deadline patch. No dependency/POM changes.

## Verified JDK contract

Inspected actual JDK 21.0.13.1 APIs with javap and local JDK src.zip Javadoc/source:

- java.net.InetAddress.getByAddress(byte[]) does not perform reverse lookup.
- java.net.Socket(Proxy.NO_PROXY) explicitly uses direct socket path; InetSocketAddress(InetAddress, port) is already numerically resolved.
- javax.net.ssl.SSLSocketFactory.createSocket(Socket, host, port, autoClose) layers SSL over the existing connected socket. Host is logical identity.
- SSLParameters.setEndpointIdentificationAlgorithm, setServerNames, setApplicationProtocols support HTTPS hostname checking, explicit SNI and HTTP/1.1 ALPN; see JDK javax/net/ssl/SSLParameters.java.
- Stock SunJSSE PKIXValidator and CertPath Builder read com.sun.net.ssl.checkRevocation and com.sun.security.enableAIAcaIssuers; these optional network-fetch modes are unsupported. No external documentation/request required for these checks.

## Implementation behavior

`PinnedSocketHttp11Connector.systemTrust()` constructs stock SunJSSE PKIX from the administrator-controlled JVM truststore, initialized with no client key managers, and numeric direct sockets. Public pin is independently validated again; canonical URL, original host, logical port, TLS name and all budgets must match. One selected raw IP, one connect, no fallback. Socket peer bytes/port are verified before TLS and HTTP writes, again before HTTP and receipt. Layering a TLS socket preserves original logical Host and explicit SNI, HTTPS endpoint identification and TLS1.2/1.3, ALPN http/1.1 (empty ALPN allowed for HTTP/1.1 compatibility); checks peer cert present, peer host and leaf validity now. Normal PKIX chain and hostname validation is mandatory. The request is an origin-form GET with fixed Host/Accept-Encoding: identity/Connection: close/User-Agent and no ambient headers, cookies, client keys or credentials. No HTTP URL client, system DNS, proxy selection, redirects, retries, pooled sockets, HTTP/2 or upgrade.

Optional AIA/OCSP/CRL online retrieval must be disabled at approved JVM startup; factory/get refuse known enabling properties rather than issuing hidden calls. This implements standard offline trust+hostname checks, not online revocation or a separate verified certificate evidence artifact. Strict runtime trust configuration, reviewed trust anchors, no custom socket/security provider/global override, no runtime changes to those settings, and infrastructure-level egress restrictions remain mandatory. No untrusted app/config request can choose a fixture SSL factory/dialer; those seams are package-private and used only in test sources. Production independently refuses private/loopback pins.

Socket connect/read timeouts are bounded by supplied per-phase durations and monotonic total remaining time. One daemon deadline scheduler closes the raw socket, including during blocked handshake/write/read. Finally closes raw first, then layered TLS, and cancels the scheduled closure (remove-on-cancel, daemon core can time out). It is not a general interrupter of arbitrary injected blocking implementations. Bound concurrency and controlled runtime remain needed. The parser also recalculates read timeout from the absolute monotonic deadline before every read.

`StrictHttp11Response` parses one final HTTP/1.0 or HTTP/1.1 response, refuses informational/101, malformed CRLF, bad status/header names, folding, duplicate/conflicting Content-Length/Transfer-Encoding, compression (other than identity), unsupported transfer codings, chunk extensions/trailers, and chunked HTTP/1.0. Bounds control bytes (status, header and chunk framing combined), header count and chunk count; body buffer capacity is allocated at no more than caller cap (exact known length when smaller), and reads never request beyond remaining application-byte budget. Transfer-Encoding: chunked de-frames within budget; Content-Length must match on complete responses; early EOF on declared length is malformed. Over-limit content returns a bounded honest incomplete receipt without reading extra bytes; close-delimited at exact cap is conservatively incomplete. Body/header buffers and defensive receipt copies are bounded; kernel/JSSE internal packet buffering/TLS record overhead is not a literal wire-byte counter. Deployment needs independent egress/rate quotas. Never consume a second response or reuse connection; untrusted bodies/headers remain subject to artifact redaction and access/retention. Unsupported legitimate response variations are fail-closed, not false PASS.

`ControlledRawDnsResolver` wraps a required administrator-controlled `Backend` contract with both A and AAAA completeness, exact absolute question and raw typed records, count and elapsed timeout, no system DNS/fallback, rejects mixed forbidden/raw-mapped answers. This is **not** a concrete DNS wire client. Backend must authenticate/verify resolver origin, all A+AAAA and CNAME chain completeness, raw bytes, truncation, network/answer/depth limits and actual cancellation/timeouts before allocating. No runtime backend provided, no external DNS call. Guard continues to select/check pin and authorize each DNS/dial step.

## Synthetic verification

JDK21 / Maven offline, isolated copy of same domain parent/POM:
```
mvn -o -f adops-domain/pom.xml -B -ntp test
```

**42 tests passed, zero failures/errors/skips:** 26 existing S1b guard (deadline patch), 12 new concrete connector/parser/DNS contract tests, 4 actual isolated loopback socket/JSSE tests. No external website or resolver access.

- In-memory Socket test captures already-resolved numeric endpoint and exact fixed HTTP wire request/Host; forbidden pin before socket open, mismatched peer before write, single attempt/redirect response not followed, bounded length/chunk/close-delimited, malformed framing and compression rejection, control/header caps, 304, watchdog closes fake blocked write/cancels task, controlled raw A/AAAA completeness and mapped rejection.
- Actual HTTPS fixture uses ephemeral keytool-generated test certificate+test-only truststore, an isolated localhost TLS listener, and package-private test dialer mapping public logical numeric endpoint to loopback (production refuses loopback). Real SunJSSE: trusted fixture succeeds and server observes original example.com SNI and exact Host; wrong hostname and untrusted fixture certificate fail with zero HTTP bytes. Actual local plain HTTP read timeout closes connection. Test seam reports mapped logical peer, so these prove request contract and real JSSE verification, **not** a production kernel/egress proof that public pin was the actual authorized destination.
- No production DNS backend, authorization gate implementation, egress proof, actual public socket connection, provider, live project scan, raw evidence blob store or catalogue readiness change. No browser path exposed.

## Release blockers

1. Merge guard + deadline patch, independent repo-wide CI and review. Keep default no outbound and immutable catalogue readiness.
2. Persist verified scope/ownership/plan hash, durable admission fence, attempt/cancel and budget checks before every DNS/dial. Confirm no request, config, plugin or untrusted service can replace trusted implementations.
3. Build/verify actual complete controlled DNS backend (raw A/AAAA, CNAME/truncation/race handling), reviewed current special-purpose IP ranges and deployment routes, egress restriction. Prove numeric peer on real deployment-approved controlled destination and no ambient proxy/DNS/hidden fallbacks, including actual firewall traces. Tests deliberately do not contact any such site.
4. Confirm JVM trust policy and no online cert fetching, no test roots/client keys, bounded socket/executor/concurrency behavior under load; review framing/parser with security tests before enabling. Optional online certificate validation requires explicit secure policy rather than hidden retrieval. No claim M10 certificate-specific evidence merely from successful HTTP receipt; evaluator must use trusted observed certificate facts.
5. Sanitize/redact verified response evidence; bind exact plan/tenant/project/run/job/attempt/probe/artifact digest/freshness/source in durable append-only pipeline. No PASS from missing/unavailable/partial input. Only then allow a separately authorized read-only controlled domain. No paid integrations or auto-remediation.
