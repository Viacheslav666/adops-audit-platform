# Pinned DevTools HAR HTTP comparison fixtures (synthetic only)

The upstream files and exact BSD-style license are unchanged from [NOTICE.md](NOTICE.md), using ChromeDevTools/devtools-frontend commit [ea72e5609fa4c0441a917d9c1c24a9cf1ac278cb](https://github.com/ChromeDevTools/devtools-frontend/commit/ea72e5609fa4c0441a917d9c1c24a9cf1ac278cb), not a Chrome release. Exact Git blob pins verified for Writer.ts (00e3d3e32c0afd5ebb3ce293ffb421d989c24bf4), Log.ts (939b5af18070e2a477e53436fa4f6eaca0dc0ac1), ResourceType.ts (90883e7291531255da802cd19342186d578bfffa), PageLoad.ts (76b8fd66aa4fe120d185f528d25c1cafa65c0b1e) and LICENSE (513e8a6a0a1d9a42818b02fd46b31fe88c653400). All five repository-local bytes were independently compared with the files at that exact public upstream commit.

Run from repository root:

```sh
node --experimental-vm-modules scripts/check_pinned_devtools_har_http_comparison_writer.mjs
```

Verified with Node v24.24.0. The harness independently verifies the Git pins, transpiles the four unchanged source modules using Node's built-in TypeScript transform, and executes actual Writer.harStringForRequests, Log, ResourceType and PageLoad with synthetic mock NetworkRequest inputs only. The existing minimal transitive module shims are reused. The responseHeaderValue input shim mirrors the pinned NetworkRequest.computeHeaderValue case-insensitive lookup and comma-space aggregation (Set-Cookie's newline aggregation mirrors the upstream branch but is not exercised). The synthetic HTTP responseHeadersText and transferSize model inputs make Log's writer-reported bodySize positive on the repeat 200 case; for 304 or a cached request, Log emits bodySize=0 independently of raw content. No actual on-wire body is observed or inferred.

The writer serializes the original native header arrays and its own response.redirectURL, chronological startedDateTime values, response._error, response._fetchedViaServiceWorker and _fromCache when present. Input arrays are deliberately reversed before Writer sorts them. The primary and extended exports are each independently generated twice and compared byte-for-byte, never edited after generation. The harness also verifies the exact sealed fixture bytes. The local pair manifest is separately produced by the synthetic owner-selection harness, not a native HAR property or proof of causal request pairing. All names, URLs, validators and manifest choices are synthetic. URLs are under the reserved example.com namespace and are never contacted. There is no browser, navigation, DNS, HTTP request, provider or owner HAR acquisition. No authorization, cookies, request body, raw response content text, real IP, or other real user data are included.

| File | Bytes | SHA-256 |
|---|---:|---|
| synthetic-http-comparison-writer-output.har.json | 7925 | 383eca8a2ac689a047f7fd7b948e35f9f2b2a839e48cc0905ae81f59385d6ceb |
| synthetic-http-comparison-pairs.json | 206 | 383652b3b01eab256130407a0ff769bff2d2b3ed13fa8fbffd37269c1c8f996c |
| synthetic-http-comparison-extended-writer-output.har.json | 32182 | 50ee00aaadfeefdbe29cdc64062292ec8af649ba151487bfd6cc6acb39639a93 |
| synthetic-http-comparison-extended-pairs.json | 835 | 97d6880329bc1f24971d41dc0416d77e51710e0d6b610b062b1be0b9d2b5c992 |

Primary: an unselected anchor at native ordinal 1, conditional GET baseline 200 and same-URL repeat 304 (2,3), and mixed-case 301 and lowercase 200 (4,5). Baseline contains one strong ETag and one canonical IMF-fixdate Last-Modified; repeat request has both exact conditional headers, and repeat response has the same two validators. For the redirect pair the single Location and writer response.redirectURL are the same root-relative lowercase path.

Extended: identical first five native entries, followed by conditional 200/200 with unchanged returned validators and writer-reported bodySize=256 (6,7), case 200/200 without Location (8,9), ETag mismatch (10,11), duplicate case-insensitive ETag (12,13), single-validator-only (14,15), wrong redirect target (16,17), protocol-relative Location (18,19), and cached repeat 304 (20,21). These are explicit synthetic input scenarios, not product evaluation outcomes; the source parser must establish any supported eligibility and the later evaluator contract determines whether retained evidence exists.

The creator WebInspector/537.36 is the declared synthetic AppleWebKit product, not browser authenticity or release verification. Sanitization by the pinned writer is not general secret removal; this fixture's header allowlist is intentionally synthetic. The native output establishes field grammar and deterministic mock observations only, not current HTTP behavior, independent owner or server proof, cache efficiency, wire-byte absence, request causality, representation identity, case-insensitive routing, canonical markup, or a full audit result. Keep the fixture labeled synthetic.
