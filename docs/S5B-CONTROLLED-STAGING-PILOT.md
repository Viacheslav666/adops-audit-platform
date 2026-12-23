# S5b controlled staging pilot (explicit opt-in only)

Ordinary staging and the local OIDC lab stay offline. No production profile is enabled. No deployment, real OIDC, site, provider or payment is represented by the local tests.

Administrative operator must use an audited external compose override, not the default staging compose, with exact profiles `staging,pilot-egress` (or additionally `oidc-local-lab` solely for the loopback test fixture), `ADOPS_PILOT_EGRESS_ENABLED=true` and an absolute read-only mount path `ADOPS_PILOT_POLICY_FILE`. Example shape (placeholders, not deployable credentials):

```json
{"revision":"pilot-v1","expiresAt":"2026-12-24T00:00:00Z","entries":[{"workspaceId":"existing-workspace-uuid","projectId":"existing-project-uuid","ownerPrincipals":["oidc:<64-lowerhex>"],"features":{"SCOPE_SETUP":"<sha256>","DNS_PROOF":"<sha256>","LIVE_HTTP":"<sha256>","ELMO":"<bindingRevision>"}}]}
```

Policy exact strict UTF-8 no duplicate/unknown fields, ≤64 KiB, unique workspace/project pairs (≤20) in staging allowlist, 1..10 exact hashed preprovisioned OIDC owner identities, known features only, UTC expiry after startup and ≤30 days. File must not be writable by runtime or symlink; any replacement/removal/digest change denies immediately rather than expanding the in-memory snapshot; restart required for newly reviewed policy. No email identifiers, dev credentials, fixture/simulated proof activation or user-uploaded policy. Current scoped OWNER is rechecked in DB using exact project; staged readiness must already verify DB role+catalog. Existing explicit feature enable/egress/worker flags and concrete numeric pin binding remain necessary and false by default. Per-provider credentials supplied via absolute read-only `ADOPS_<PROVIDER>_API_KEY_FILE`; direct environment key denied in pilot; secret values never part of policy or logs.

Feature digests use lowercase SHA256(UTF-8), joined with newline and no trailing newline:
- SCOPE_SETUP: literal `scope-setup-v1`
- DNS_PROOF: `controlled-dns-v1`, exact canonical numeric IPv4, configured TLS hostname, resolver ID, resolver revision
- LIVE_HTTP: `live-http-policy-v1`, DNS_PROOF digest, `http-live-m08-v1`, `acquired-audit-v1`, `live-http-pilot-v1`, `live-http-audit-v2`, `approved-targets-v1`. Live also requires scoped DNS_PROOF and SCOPE_SETUP approvals.
- CRAWLSEO/CANONRY/OPENSEO/ELMO: existing exact masked bindingRevision; same configured connector/project/provider IDs/domain/origin/credential reference and pin.

New mutations are owner/policy-scoped. Exact historical read and idempotent replay still work without physical calls; cancellation/revocation remains available to current owner even if the policy expired. Runtime workers poll exact provider binding or authorized project pairs, never another project. Before every durable intent and again immediately before physical connect (including separate DNS A/AAAA connections), verify current owner of immutable run/import, active lease, project, feature/digest and unexpired unchanged policy. TXT proof uses exact pending attempt and current unrevoked claim. Hook denial charges reserved quota conservatively where applicable, no retry/dial. Existing database triggers/fences independently enforce immutable scope/consent/binding. No generic egress.

Verify deployment network isolation, trusted IdP, real provider authorization and review exact policy out of band before any first real operation; this archive does not perform those actions.
