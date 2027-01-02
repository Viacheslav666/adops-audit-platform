# OpenAPI contract

The canonical entry point is [`openapi.yaml`](openapi.yaml), OpenAPI 3.1.
Open that file with an OpenAPI 3.1 / JSON Schema 2020-12 tool that resolves local
relative references. Keep the companion YAML files in the same directory.
They are part of the same contract, not separate APIs, and need no network access.

The V40 N-12 schema components and independent, ordered prior-selection
projections are separated by their roles:

- `openapi-v40-n12.yaml`: V40 plan and source envelope, masked N-12 evidence,
  ordinary rule results and evidence-list bounds.
- `openapi-v40-retain-all.yaml`: first candidate, keep all explicitly selected source kinds.
- `openapi-v40-without-openseo.yaml`: second candidate, project out OpenSEO only.
- `openapi-v40-without-gsc-page.yaml`: third candidate, project out GSC PAGE only.
- `openapi-v40-without-both.yaml`: fourth candidate, project out both kinds.

Each candidate contains source-only admissibility (Q), create-policy (C) and
frozen plan-response (P) schema predicates. The canonical V40 entry selects the
first admissible candidate. It never substitutes another source or retries a
candidate after policy or proof failure. These projections do not remove original
source snapshots or proof duties from the actual plan. Historical V1–39 schema
definitions and response contracts remain in the canonical entry.

## V41 retained organic candidate evidence

V41 adds only N-08 (115/184 evaluation paths, not coverage). The new
`openapi-v41-n08.yaml` contains current plan create/view, closed masked
organic evidence, exact rule reasons/counters and evidence-list partition.
`openapi-v41-admission.yaml` selects ordered source-only admissibility and
the corresponding create/view policy. Each `openapi-v41-retain-serp-*` and
`openapi-v41-drop-serp-*` family preserves the prior source-only (Q),
create-policy (C), and frozen response (P) predicates:

- `*-older.yaml`: exact pre-V40 source selector without active N-12.
- `*-n12-retain-all.yaml`, `*-n12-without-openseo.yaml`,
  `*-n12-without-gsc-page.yaml`, `*-n12-without-both.yaml`:
  exact ordered V40 candidates with the additional N-08 marker projected.

The outer V41 selection retains the original explicit SERP first, dropping it
from the older predicate only if the first Q fails. It never falls back
after policy, receipt or proof failure. Frozen original source snapshots and
all explicit proof obligations are unchanged. N-08 uses independently
revalidated saved V045 organic rows; exact declared owner URL commitment
and project host, nonmatching exact-host candidates, no content/ranking,
provider, ownership or competitor inference. The typed row contains no
URL/host/query text or digest. Only an actually active N-08 + SERP partition
can add six bounded physical rows; previous partitions and history remain
unchanged. Runtime is authoritative for cross-record identity, tenant scope,
receipt proof, chronological freshness, counters and unique ordered evidence.

The canonical root preserves seven V40 schema bodies as YAML anchor
annotations (ignored by JSON Schema) to retain all historical aliases in
the original root. The bundler drops those annotations after parsing and
resolves both versions of local component aliases; the original V40
companions are byte-identical.

## Optional offline single-document bundle

With Python 3 and PyYAML (LibYAML-enabled), run from the repository root:

```sh
python3 contracts/bundle_openapi.py /tmp/adops-openapi-bundled.yaml
```

The bundler loads only the explicitly allowlisted local V40/V41 companions, restores their
canonical internal component references and refuses unresolved external
references. It does not expand all historical schemas, call any provider or
download any resource. It refuses to overwrite an existing output or the
source contracts. The bundled file is a local verification/consumer artifact;
keep the canonical and companion source files in version control.
