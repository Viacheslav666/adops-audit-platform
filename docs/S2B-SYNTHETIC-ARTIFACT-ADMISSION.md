# S2b — internal synthetic artifact persistence and simulated admission

V007 is additive. V001–V006 remain unchanged. No public API, live DNS, dial, network access, production authorization or user upload is introduced. Existing PLAN_ONLY behavior is unchanged.

## Storage
`FixtureBlobRepository` stores server-generated fixture bytes only, bound to existing scoped V004 evidence and the current FIXTURE_ONLY attempt. The database checks byte length and SHA-256, limits each blob to 1 MiB and distinct bytes per project to 16 MiB, and forbids unreferenced committed blobs. Deduplication is project-local; exact replay returns the prior reference without increasing storage. Reads rehash the bytes and require the current active claim. Rows are append-only and protected by forced RLS. Quota checks serialize on the project row. Blob/reference persistence is one short transaction; it is not a public storage or download interface.

## Simulation
`SimulatedAdmissionRepository` opens one immutable simulated session per FIXTURE_ONLY run, pinned to the current scope hash/version and current fixture-only proof references. Every admission/completion rechecks scope, proof expiry/revocation, attempt fence, cancellation and session deadline. The session expires after 30 seconds; retries do not reset it. DNS and dial are recorded simulation intents only, never reusable real network capability tokens. DNS and dial each cap at 10/session; body reservations cap at 1 MiB cumulative; header reservation at 32 KiB/request; open dial concurrency 1; hop index 0–3. Each dial consumes one matching, unused DNS intent; a later hop depends on successful completion of the preceding simulated dial. Exact active replay is free; conflicting replay is rejected; stale replay is denied before idempotency. Reservations are never refunded. Old open dials can conservatively block further dials until the session expires. Completion is append-only, and stale/cancelled/revoked attempts cannot finalize.

## Verification
The pre-reset local PostgreSQL 17.12 run passed 25/25 evidence, fixture-result, scope and S2b tests. The cloud reset removed its transient logs; the production migration was reconstructed with the exact independently tested SHA-256 `5f1bfa2007a07cffe1edaa4c5cdb11860a8ccc2932fc7df127e723995ee470b4`. The restored test sources must be rerun before claiming the restored archive's execution as verified. An independent backend harness had passed on the same V007 hash before reset. Static analyst QA approved restored production sources, no P0 concerns.

Testcontainers defaults to PostgreSQL 17.7; an explicitly supplied fresh loopback PG database can be used via `adops.s2b.fixture.pg.url`. No real website/provider/network operations are performed.

## Release gates
This is a dev/test fixture foundation, not live scanning. Production remains blocked. Before real ingestion, design and verify reference/evidence cardinality limits and retention/deletion lifecycle; the existing 16 MiB distinct-blob cap alone does not bound reference count or allow cleanup. Add real ownership proof, production authorization, outbound allowlist/SSRF hardening, durable transport coupling, billing/operational quotas, deployment tests, and explicit go-live approval separately. Synthetic proof/intents never establish production eligibility.
