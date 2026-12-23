# S6d stored provider candidates — evaluator revision 4

No new source types/routes or network/worker. Select current-config immutable confirmed stored imports via existing STORED_IMPORT_ONLY plan/run and exact replay. Revision v4 is selected if any of the eleven new rule IDs is requested, even if source missing. Otherwise historical source-driven v1/v2/v3 and their immutable digests remain unchanged. V4 supports all original thirteen plus these eleven (24). Original rules invoke established source-set behavior; optional M-X7/N07/N11 missing applicable input returns COMPLETED NO_DATA, not unsupported. No external API/OAuth/crawl/model launch.

New rule evidence only authentic provider receipt from compatible fresh source; all incomplete PARTIAL with exact positive observed candidate else COMPLETED NO_DATA, never PASS/FAIL/N/A or manual CSV evidence:
- M-12 same-domain retained Canonry HTTP200 canonicalSameUrl=false or CrawlSEO MISSING_CANONICAL.
- M-16 same-domain CrawlSEO SLOW_PAGE or OpenSEO OK/200 positive responseTimeMs (observed numeric timing, not threshold/Lighthouse).
- M-X2 same-domain OK/200 nonindexable OpenSEO page with exact owner important hash (technical candidate, not GSC indexed status).
- F-03 same-domain CrawlSEO MISSING_SCHEMA and/or LLMS_TXT_INVALID, LLMS_TXT_INCOMPLETE, LLMS_FULL_DUPLICATE.
- M-V3 Elmo actual retained answer state+valid SHA+positive chars and citations nonempty.
- M-V4 same actual answer, RETAINED_EXPERIMENTAL judge, brandAssessment mentioned and recognized sentiment.
- N-36 actual answer metadata retained flags, not actual wording/recommendation.
- N-40 same experimental assessment with NEGATIVE or MIXED sentiment candidate.
- N-42 actual answer and provider-reported brandMentioned=false, not independently proven absence.
- A-10 any fresh Elmo retained sample metadata, even no extracted answer (no inference that text available).
- S-09 actual answer+citations, exact claude/perplexity normalized model, recognized nonnull provider excluding stub. Does not verify current availability, expose provider secrets or execute the model.

Evidence PAGE/ISSUE original retained ordinal (1-based), OBSERVATION metadata exactly once, immutable provider SHA and import ID; no raw text or scoring. Exact distinct set sorted by source/import/kind/ordinal, all observed reason categories sorted; reserve smallest ref of each category then fill to100 sorted, matched all and omitted exact count. Missing sources explicitly listed, complete=false, coverage/informative/quality unchanged. Existing authenticated old rule FAIL remains unchanged and independent, no manual witness in new rules. V025 independently validates candidate witness/revision/caps.

Tests prepared for all eleven, foreign/stale/null/unsupported/owner-uploaded negatives, stub negative, multi-category cap retention and prior rule behavior; actual Boot/PG loopback test imports synthetic existing OpenSEO receipt through durable queue/read intent then local plan/run, checks original FAIL + new PARTIAL/NO_DATA, historical replay and zero additional provider I/O. Final hosted CI verification required; no external provider request.
