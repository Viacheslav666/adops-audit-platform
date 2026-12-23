# S3f — manual Search Console Pages CSV import

This offline operator workflow is not authenticated Google Search Console access. No OAuth, Google request, GSC live connector, file path, file download, scanner, AI or billing is invoked. Staging permits the same tenant-scoped local workflow. Existing catalog readiness is not changed.

## Review and confirm

An OWNER provides an explicit current project config, exact property, search type and scope, Pacific-time inclusive date range, optional country/device/exact-page filter, declared final flag, confirmation that only declared filters apply, locale/delimiter/decimal/CTR format and exact zero-based column indexes. The only accepted upload encoding is canonical padded base64 in a strict UTF-8 JSON object. The decoded CSV limit is 1 MiB, normalized rows at most 1,000. The HTTP stream is bounded at 1.5 MiB before JSON decoding, encoded/decoded lengths checked before base64 allocation, duplicate keys and unknown fields rejected. No raw filename, ZIP, raw upload/header names or URL/query contents persist. The restricted nginx path permits base64 overhead with in-memory buffer / request buffering disabled; unrelated paths retain existing body limits.

1. POST `/api/v1/projects/{id}/gsc-page-import-previews` (201), CSRF and workspace scope required. Input schema follows OpenAPI. Preview has immutable hash/result and expires in 15 minutes. GET exact preview is creator OWNER only. No import appears in history before confirmation.
2. POST `/gsc-page-imports` (201) with exact preview ID/hash, explicit confirmOwnerUpload=true and Idempotency-Key. Same exact key replay returns original immutable result even when current config changes/preview expires; a different key cannot reuse a preview.
3. GET `/gsc-page-imports` and GET detail (member scoped) show completed owner-uploaded receipt only. No worker, network, cancellation or implicit latest import.

## Semantics

Rows are positive values or null (unknown/unavailable); explicit source zero is null plus zeroEncoded marker, never inferred absence or known zero. Exact URL hash and row ordinal survive; raw URL is never displayed or fetched. Source trust is OWNER_UPLOADED_UNVERIFIED, populationCoverageKnown=false, authorizesMetricPass=false, coverage OWNER_EXPORTED_TOP_ROWS_UNKNOWN even when 0 or 1000 rows. The reported dates and filters are owner's declarations, not proof of Google authenticated access or completeness. Domain properties still restrict rows to the exact current project host; URL-prefix properties additionally restrict scheme, port and path. Retained CSV rows are not an audit verdict or evidence of complete search performance.

## Verification

Pure parser and HTTP-body unit tests plus actual local full Boot HTTP and PostgreSQL workflow; tests use synthetic files only, no Google or user file. Tests cover strict body/canonical encoding, unknown fields, scope, positive and encoded-zero values, raw SHA and privacy, empty export, valid base64 above 1 MiB legacy proxy threshold, CSRF, explicit confirmation, historical exact replay and stale config. Hosted nginx browser smoke is a separate CI check.
