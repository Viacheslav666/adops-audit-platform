# S6a — deterministic stored-import evaluation

This mode consumes only selected, already completed immutable provider imports from the current project/configuration. It uses no HTTP acquisition, external provider, billing, scanner, AI, queue or worker. Plan and result persistence are tenant-scoped, transactional and replay-safe. No catalog readiness statuses change.

## Contract

- Owner: POST `/api/v1/projects/{id}/stored-import-plans` (201); explicit config/catalog, selected 1–184 unique rule IDs, 1–4 exact source/import IDs (one per source), 1–90 day age policy, 0–100 explicitly selected important URL SHA256 digests. Plan expires after 15 min and freezes source snapshots, normalized evidence digest and freshness evaluated at creation.
- Member: GET `/stored-import-plans/{planId}` preserves historical provenance.
- Owner: POST `/stored-import-runs` (201), exact plan ID/hash and Idempotency-Key. Synchronous local evaluation and terminal persistence, no new run on exact replay; a different key cannot reuse a plan, changed configuration or expired plan cannot launch anew.
- Member: GET `/stored-import-runs` last 100 with total; GET detail, `/rules`, `/evidence`. Evidence rows are exact source/import ID/hash and original normalized array ordinal (1-based), or metadata CRAWL/OBSERVATION with null ordinal. Shared refs deduplicated; at most 100 per rule; matched/omitted counts count distinct evidence references, not violation totals. M33 retains a matching PAGE+ISSUE witness before truncation.

## Supported semantics (stored-import-evaluator-v1)

M05 explicit same-domain OpenSEO redirect-chain/loop can FAIL. Mere 301/302/307/308 or CrawlSEO REDIRECT is PARTIAL; 304 not counted.
M06 only explicit owner-important same-domain page SHA with actual 404/410/429/5xx in OpenSEO/Canonry can FAIL; other candidate observations/links are PARTIAL without GSC.
M33 only same-domain OpenSEO HTTP 200 loaded page (fetch OK), h1Count zero AND same SHA missing-h1 issue can FAIL; no text/DOM/intent evidence.
M34/M35 title/description and M41 ALT candidate signals are PARTIAL, never PASS or inferred failures.
M77 known incomplete Canonry crawl is FAIL; retained score/crawl only PARTIAL.
A16 applies only to crawl sources: age stale or explicit coverage limit independently FAIL; unknown age alone is not stale; no GSC/GA4/baseline.
N47 and M-V2 use fresh Elmo observation only, PARTIAL without broader query/model/prompt plan; no inferred search/response quality.
No positive candidate with compatible fresh source yields PARTIAL (no known failure in the retained sample), missing/stale sources NO_DATA, unsupported rule SKIPPED NO_DATA. Every result complete=false; no PASS, informative=0, coverage numerator=0, quality=null. This means observed defects are useful, not a complete site audit. Evidence references contain no raw provider body, secret URL or credential.

## Verification

Pure fixture unit suite checks six tests for metrics, freshness, known failure priority, unsupported data, malformed receipts and bounded witness preservation. A separate actual Boot HTTP + PostgreSQL test creates project/current config, imports explicitly selected OpenSEO result via in-memory trusted fixture with real durable intent/response/write, verifies CSRF, unknown field denial, M05/M06/M33 FAIL, M41/A16 PARTIAL, unsupported M08 NO_DATA, exact plan detail, idempotent terminal replay, linked source evidence and unchanged provider intent/call count. No network to site/provider. Separate V017 storage tests validate exact restricted staging roles.
