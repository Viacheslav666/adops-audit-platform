# Pinned DevTools H50 HTTP comparison fixture (synthetic only)

The upstream source files and exact license are unchanged from [NOTICE.md](NOTICE.md) and [NOTICE-http-comparison.md](NOTICE-http-comparison.md), pinned ChromeDevTools/devtools-frontend commit [ea72e5609fa4c0441a917d9c1c24a9cf1ac278cb](https://github.com/ChromeDevTools/devtools-frontend/commit/ea72e5609fa4c0441a917d9c1c24a9cf1ac278cb), not a Chrome release. Exact Git pins for Writer.ts (00e3d3e32c0afd5ebb3ce293ffb421d989c24bf4), Log.ts (939b5af18070e2a477e53436fa4f6eaca0dc0ac1), ResourceType.ts (90883e7291531255da802cd19342186d578bfffa), PageLoad.ts (76b8fd66aa4fe120d185f528d25c1cafa65c0b1e), LICENSE (513e8a6a0a1d9a42818b02fd46b31fe88c653400). Existing V081 primary/extended raw, manifest, masked fixtures and original harness are unchanged.

Run from repository root:

```sh
node --experimental-vm-modules scripts/check_pinned_devtools_har_http_comparison_dense_writer.mjs
python3 scripts/test_synthetic_har_http_comparison_freshness_fixture.py
```

The separate H50 harness uses the same disclosed narrow synthetic NetworkRequest and transitive module shims as the original V081 harness, verifies Git blob pins, and executes the four unchanged source modules in Node vm.SourceTextModule. Actual pinned Writer output is generated twice from the same deterministic inputs and compared byte-for-byte, including exact sealed raw fixture and separate local manifest replay. The HAR fixture contains 101 native entries (anchor ordinal 1 explicitly not selected), chronological 10 ms gaps, original ordinals 2..101 selected exactly once in 50 interleaved pairs. There are 25 conditional and 25 lowercase pairs, all retained by the unchanged V081 offline adapter; 13 conditional 304, 12 conditional 200, 13 lowercase 301/200, 12 lowercase both200. Every retained observation models literal equality for all four Accept request headers and identical response Vary sets with all four permitted names. All chosen ordinals are distinct. All URL, header and validator values are synthetic under the reserved example.com namespace, never contacted. No user/provider data, browser capture, outbound requests, DNS, authentication or raw response text. The synthetic creator WebInspector/537.36 is not authenticity or a Chrome release.

| File | Bytes | SHA-256 |
|---|---:|---|
| synthetic-http-comparison-dense-writer-output.har.json | 210756 | 3b404e227e9fec43797d9a6daaddc945679526aaab3ab391b36b950decff6dce |
| synthetic-http-comparison-dense-pairs.json | 4020 | a1f3b65eebca5763d0b69ac49713ad4533c7b5c2dbfef71b3bb151cc083e308c |
| synthetic-http-comparison-dense-writer-output.masked.json | 46408 | 737cd87bfcf279dff28c267e73696ed083064b08bf7789013a18869daf43e1c5 |

The 46,408-byte sealed masked fixture (2,546 lexical tokens) is actual output from the unchanged V081 offline adapter, independently normalized twice byte-for-byte. The V081 adapter file Git blob is 7dd91c5b546ad91c1fb15ac3926776eaccbbfe46. The normalized bytes, explicit original ordinals, all four finite outcome counts, all four Accept matches and sorted Vary names are checked. None are actual site coverage, cache efficiency, canonical equivalence, or a full audit result.

## Explicit relative test-clock derivatives

All committed native timestamps remain the original fixed synthetic UTC instant in January 2026. Never label those fixture timestamps as current or fresh when running a later browser or database test. For a test with a specified clock, calculate an integer-millisecond delta externally and pass it to the separate strict synthetic-only helper. For example (one-day shift, no current-freshness claim):

```sh
python3 scripts/synthetic_har_http_comparison_freshness_fixture.py --fixture dense --shift-ms 86400000 --output /tmp/h50-derived.masked.json
```

The caller supplies the entire clock relationship, not an implicit system-now adjustment. The CLI has only explicit fixture choices primary, extended, dense; canonical signed integer shift milliseconds; and new exclusive masked output path. Never uploads raw HAR or local manifest; never overwrites an existing file. Python helper `derive_fixture(name, shift_ms)` returns (timestamp-shifted synthetic native bytes, original manifest bytes, actual V081 derived mask bytes) for local tests. It accepts only the exact registered sealed raw/manifest SHA-256 and length pairs; rejects arbitrary bytes, wrong fixture pair, prior derivatives, malformed timestamps and UTC overflow. It shifts **only** each native log.pages[*]/entries[*].startedDateTime by the exact same integer millisecond delta, asserting deep equality except timestamps and exact byte inverse. Raw header values, including Last-Modified, and original manifest are unchanged. It invokes the original V081 adapter on both original and derived bytes and independently proves that the only normalized fields changed are native-byte SHA/size and exposed retained timestamps. It does not infer a freshness result; that is the V082 evaluation contract at its explicit run time. Derived files are ephemeral synthetic test artifacts, never new source fixtures presented as live evidence.

Validation performed with actual Node 24.24 isolated pinned Writer/Log execution and Python standard library adapter normalization using in-memory exact fixture bytes. The original V081 Writer check re-executed byte-identically for all four raw/manifest fixtures. Six freshness tests executed successfully in the read-only local environment (including exact zero shift for all three sealed files, independent UTC delta comparison and every non-time native field, invalid/overflow/adversarial inputs, unchanged unavailable counts, explicit CLI argument handling). The seventh test in the suite verifies actual exclusive new file creation and duplicate-output rejection in writable CI scratch; the read-only independent run did not execute that filesystem-only gate. No production service or site was contacted.
