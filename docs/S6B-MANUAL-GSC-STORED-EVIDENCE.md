# S6b — local, unverified manual GSC PAGE evidence

Stored-import plan endpoints retain prior request/response semantics for four existing providers; up to five explicit immutable completed imports can now be selected, one per exact source. `GSC_PAGE_CSV` uses only owner-confirmed V018 imports (not unconfirmed previews). It pins source version `owner-upload-v1`, normalizer `gsc-page-csv-v1`, preview hash as binding revision, normalized receipt SHA, confirmation import time and owner-declared report-end timestamp (Pacific midnight following inclusive endDate if already elapsed, otherwise unknown). This observation is not authenticated Google time. Source snapshots expose only redacted property SHA, expected exact domain, search type/scope, dates, owner declared final flag and OWNER_UPLOADED_UNVERIFIED trust; no raw URL/property/filter/file.

Prior v1 stored plans/runs retain exact historical evaluator/version/hash and wire shape, including replay. A new plan containing manual PAGE source freezes `stored-import-evaluator-v2`; plan and run expose revision, source and manual-only evidence expose trust. No implicit latest source.

Fresh WEB OVERALL manual rows:
- M-X7 is PARTIAL only. Positive known impressions ≥100 and position 4..20 are an owner-declared candidate PAGE witness; if none, fresh retained sample SUMMARY only, never absence/zero. Missing verified GSC, query×page, Bing and comparable periods remains explicit.
- M06: positive known clicks support historical landing PARTIAL. Optional actual same-domain HTTP error PAGE pairs only by exact same URL SHA and actual code (404/410/429/5xx); never mark that URL important implicitly.
- M34/M35: positive impressions and exact SHA matching retained fresh provider issue witness only, both refs retained. No canonical/query join; title/description intent or verified impressions not inferred.
- A16: owner-declared freshness/unknown/stale metadata SUMMARY is PARTIAL regardless search type/scope. Independent existing provider failures dominate and never have manual evidence attached.
- AI/nonWEB/stale/unknown manual PAGE never supports M-X7/M06/M34/M35. N07 remains unsupported (no query×page). Unavailable/encoded-zero values stay null, not inferred zero.
- All results remain incomplete, no manual PASS/FAIL, no increase in informative coverage/quality. Exact pair-capped deduplication retains every selected manual row's real companion witness.

No new provider request, Google authorization, query×page fabrication, site scan or catalog readiness change. Tested synthetic owner-confirmed CSV-to-stored run through actual HTTP and PostgreSQL; old v1 real HTTP and immutable persistence regressions preserved.
