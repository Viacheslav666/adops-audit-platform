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

## Optional offline single-document bundle

With Python 3 and PyYAML (LibYAML-enabled), run from the repository root:

```sh
python3 contracts/bundle_openapi.py /tmp/adops-openapi-bundled.yaml
```

The bundler loads only the five explicit local companions, restores their
canonical internal component references and refuses unresolved external
references. It does not expand all historical schemas, call any provider or
download any resource. It refuses to overwrite an existing output or the
source contracts. The bundled file is a local verification/consumer artifact;
keep the canonical and companion source files in version control.
