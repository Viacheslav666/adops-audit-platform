# S3x / V071 - immutable owner-selected corpus of saved SERP reports

## 1. Scope and release gate

Baseline: canonical repository Viacheslav666/adops-audit-platform, main commit
6cad7c33275230ed712436bb7db33ef21620741d; foundation run 52468444692 and
staging run 52468444674 passed (1189 backend and 481 frontend tests). This is
a source-only increment. The catalog is unchanged; evaluation capabilities
remain v1=62/184, v2=102/184 (38 HTTP + 62 stored + 2 GEO), and no stored
plan/run/result revision or evaluator is introduced. V29 stays current.
No new stored source selection, catalog mapping, provider call, target
navigation, OAuth, payment, scheduling, production deployment, or native
upload route. Future evaluator V072/N-03 is explicitly outside this increment.

The source is an immutable OWNER-declared selected core of 2-10 previously
committed same-project V045 Google organic advanced SERP receipts. It is
not an authenticated SERP, complete query universe, complete top ten,
semantic/intent cluster, estimate of ranking or coverage, evidence of
provider requested depth, or authorization of metric PASS. Retained
rank groups are evidence only of what is present in the saved reports.
Source query/URL/host hashes are pseudonyms, never claim anonymity or
recover preimages. Raw native data, queries, URLs, credentials, titles,
content and actor/idempotency metadata never enter a new corpus receipt or
HTTP response. No new private data is published; fixtures are synthetic
and existing source Drive access remains unchanged.

Future N-03 may use pairwise intersections of at least three DISTINCT
retained usable URL hashes, only for eligible fresh same-corpus members;
a positive witness is PARTIAL, not transitive clustering, semantic intent,
population coverage, negative evidence or PASS. Freshness will be evaluated
per member from the frozen audit plan timestamp, inclusive cutoff
planAt - min(30,maxAgeDays)*86400 exact UTC seconds, both members fresh;
newest aggregate timestamp never rescues a stale member. N-15 requires
separate explicit competitor roster/denominator/comparable history;
neither is implemented in V071.

Pinned V045-V047 references (Git blob SHA-1, all existing behavior remains):
- V045 f8433627d8cb846124bb1df3b6512fc7f85c815f
- V046 f11159d34aa0ca8895e34e0fa332ff9a1e9e1ec4
- V047 56ed75e907ab17f9475ddb4c1b5f50638757eb29
- scripts/normalize_saved_serp_advanced.py 545fc29f368fa65cf966d0fe198b95db743f06c0
- existing native gate ccbd52d9006b4d61a24370fe435fd4f7e6b38c5b
- SerpAdvancedReportParser 6f9de4526c15b909510ed18a975d2b193fda47ad
- SerpAdvancedImportRepository 263fcd8ff7e0dc5546d1fea0dfcbcba4b88dce69
- existing stored decoder ce17e6ac7a19efb8eb0b4042e3ba691ada1d04eb
- existing SerpAdvancedPanel 6591bf84bfd7b50f8f162fb2aedd9bcf02f493da

## 2. Closed HTTP contract

All paths under /api/v1/projects/{projectId}; exactly five operations:

| Method | Path | Success |
|---|---|---|
| POST | /serp-corpus-previews | 201 Preview |
| GET | /serp-corpus-previews/{previewId} | 200 Preview |
| POST | /serp-corpora | 201 Corpus (including exact replay) |
| GET | /serp-corpora | 200 History |
| GET | /serp-corpora/{corpusId} | 200 Corpus |

No GET preview collection, PUT/PATCH/DELETE, alternate route, or provider
operation. Canonical lowercase standard UUID strings for every ID, canonical
X-Workspace-Id, exact route/method/raw query and no query except list's one
optional cursor. The exact catalog string is "2026-12-23-v1", inherited from
V045 parser/repository/SQL guard/V046 loader; do not broaden across versions.

POST preview: exact JSON with all and only these fields, max 4096 bytes:

    {
      "configVersionId": "<uuid>",
      "catalogVersionId": "2026-12-23-v1",
      "members": [
        {"importId": "<uuid>", "normalizedSha256": "<sha256>"}
      ],
      "confirmAuthorizedAggregation": true,
      "confirmDeclaredSelectedCore": true,
      "acknowledgeUnverifiedAndNoCoverage": true
    }

The example array is schematic: exact accepted length 2..10 distinct
import IDs, each pair has exactly its two fields. SHA-256 string is
64 lowercase ASCII hexadecimal, nonempty SHA (not SHA-256 of empty input),
inherited from V045; no null/empty value, extra key, or duplicate ID.
Any order accepted, normalize selected pairs by ascending UUID lexical
lowercase string (NOT Java UUID.compareTo signed ordering).
Literal booleans true; no coercion. No client context, observation, projected
ranks, counters or digest except expected original normalized SHA.

POST confirm: max 512 bytes, exactly
{"previewId":"<uuid>","previewHash":"<sha256>","confirmCorpus":true}.
Exactly one canonical Idempotency-Key matching [A-Za-z0-9._:-]{16,128},
no Idempotency-Key on other operations. The confirmation key is distinct
from V045 import keys and not returned or logged.

Preview response exact fields in logical order:
previewId,previewHash,projectId,configVersionId,catalogVersionId,
createdAt,expiresAt,receipt.
Corpus response exact fields:
corpusId,previewId,previewHash,projectId,configVersionId,catalogVersionId,
createdAt,status="COMMITTED",receipt.
History exact fields items (array length 0..1 of full proved Corpus) and
nextCursor (canonical UUID or null). No actor, raw source, key or proof
envelope in responses. All fields present; no extra fields/nulls other
than explicitly allowed. Preview expiry is visible but not a read guard.
Successful and corpus-specific error responses no-store.

List: optional raw query exactly cursor=<canonical prior corpus UUID>.
No empty, duplicate, encoded, other or multiple parameters. Validate
cursor row exists in same scoped history (generic 404 on unavailable).
Stable order created_at DESC, id DESC and matching strict keyset tuple
comparison. Read scoped cursor's immutable sort key, then at most two
candidate IDs/metadata WITHOUT full proof to determine whether there is
more; prove only the first returned item, independently in SQL and Java.
Return nextCursor equal to returned corpusId iff another row exists, else
null; empty always null. No offset or unbounded historical proof. Detail,
preview and replay always fully prove the returned object and originals.

### Authentication and framing

Preserve global Spring session 401/default CSRF; the global OWNER/VIEWER
role is insufficient. Every operation requires authenticated current DB
membership and project existence, irrespective of cached JWT/UI role.
POST and GET preview additionally require current OWNER, and GET preview
is accessible only to its creating actor. Mutation has CSRF enforced before
body parsing, and current OWNER/project membership before any allocation or
body read. Current member can read historical corpora (including viewer
or owner-demoted actor; no current config restriction). Confirm authentication
precedes key/body interpretation and any replay. No actor-specific preview
data on history. Use existing 404 project-not-found and 403 access-denied
conventions without scope leak.

New isolated early OncePerRequestFilter analogous to existing V045, before
any form/multipart handling at HIGHEST_PRECEDENCE for this family;
recognize malformed/encoded aliases only for rejection. Check observable
servlet route, request URI/method/raw query/workspace header and framing;
controller rechecks before use. Reject Content-Encoding including identity,
Transfer-Encoding, duplicate Content-Length/Type when observable, invalid
canonical nonnegative integer lengths and inconsistent servlet lengths.
POST HTTP/1.x unknown length rejected; HTTP/2 unknown length allowed only
bounded read after authorization. GET known positive length rejected.
For GET HTTP/2 unknown length, after authorization and before repo work,
consume at most one byte to establish no body; reject if any byte. No
claim of detecting header tricks already normalized by edge/container.
Strict single application/json with optional UTF-8 charset; no forms,
multipart or redirect. Body reader max+1 bytes after auth, enforce declared
length equality if known, strict UTF-8 decoder REPORT, no BOM, duplicate
or trailing JSON, unpaired surrogate/control, unknown keys, nonintegral
numbers or coercion. Configure depth<=8, max token count 192, scalar max
128 chars, field names max64; only declared shapes accepted. Wipe byte/char
buffers; source-free parse errors, no raw request/response/report logging.

infra/nginx.conf: isolated exact corpus locations plus catch for invalid
family subpaths/aliases analogous to V045, without modifying old route
order or behavior. Preview cap 4KiB, confirm cap 512B, generic family
<=4KiB, matching client body buffer bounds; access_log off, error_log
/dev/null, observable TE/CE rejection, proxy_request_buffering off,
proxy_next_upstream off, proxy_intercept_errors off, Cache-Control no-store
always and ETag hidden. Edge redacted application/problem+json 400 and
413 exact problem shape and codes INVALID_SERP_CORPUS_HEADERS and
SERP_CORPUS_LIMIT. Real nginx HTTP/1.x and servlet-visible adversaries;
H2 unknown-length mock coverage. Preserve V045 framing, auth and timeouts.

### Errors

Corpus problem body all and only type="about:blank",title,status,detail,code.
Generic fixed text, no IDs, raw PG messages, hashes, member counts, report
data, key, stack trace or raw source. No source-specific field/ordinal.
Existing global framework session/CSRF/access response convention unchanged.
Corpus-specific closed codes:

| HTTP | Codes |
|---|---|
| 400 | INVALID_SERP_CORPUS_FORMAT, INVALID_SERP_CORPUS_HEADERS, INVALID_SERP_CORPUS_CONFIRMATION, INVALID_SERP_CORPUS_SCOPE |
| 404 | PROJECT_NOT_FOUND, SERP_CORPUS_PREVIEW_NOT_FOUND, SERP_CORPUS_NOT_FOUND |
| 403 | WORKSPACE_ACCESS_DENIED (existing convention) |
| 409 | SERP_CORPUS_CONFIG_STALE, SERP_CORPUS_SOURCE_UNAVAILABLE, SERP_CORPUS_SOURCE_DIGEST_MISMATCH, SERP_CORPUS_CONTEXT_MISMATCH, SERP_CORPUS_DUPLICATE_QUERY, SERP_CORPUS_PREVIEW_MISMATCH, SERP_CORPUS_PREVIEW_EXPIRED, SERP_CORPUS_PREVIEW_USED, SERP_CORPUS_DUPLICATE_SET, SERP_CORPUS_PREVIEW_LIMIT, SERP_CORPUS_IMPORT_LIMIT, IDEMPOTENCY_CONFLICT |
| 413 | SERP_CORPUS_LIMIT, SERP_CORPUS_SOURCE_LIMIT |
| 415 | SERP_CORPUS_MEDIA_UNSUPPORTED |
| 429 | SERP_CORPUS_PREVIEW_RATE_LIMIT |
| 500 | INVALID_STORED_SERP_CORPUS |
| 503 | SERVICE_UNAVAILABLE |

401 is existing session mechanism. SQLSTATE mapping uses new disjoint
P71A0..P71AF (never P072x): A0 stale, A1 preview lifetime, A2 preview
rolling rate, A3 scope, A4 preview mismatch, A5 expiry, A6 used, A7
duplicate set, A8 import limit, A9 idem conflict, AA preview not found,
AB source unavailable, AC source digest mismatch, AD context mismatch,
AE duplicate query, AF source cap. Map exact typed SQLSTATE and validated
integrity errors only; original proof errors and persisted inconsistency
become redacted XX000 INVALID_STORED_SERP_CORPUS. Lock 55P03, query timeout
57014 and unavailability become generic 503, not conflicts or success.
In historical proofs, any originally user-conflict constraint violation,
missing source, corrupt context/digest/oversize of persisted supposedly
valid data is integrity 500, never an invitation to select another source.

## 3. Source selection and independent original proof

Creation is explicit, never auto/latest. Under current OWNER scope and
same project row lock, read current config and catalog as above, derive
expected origin from existing s3o_serp_advanced_origin_sha and independently
the V045 Java expectedOrigin+SHA against exact frozen s1_config site.
Require each selected V045 COMMITTED import and its exact original preview
composite binding (all original workspace/project/id/config/catalog/file/
native/binding/declaration/preview hash/creator fields). Current scope,
config and project checked before expensive proof. Original actor can
differ from corpus actor; the original row's own creator/binding is proved,
and current OWNER explicitly authorizes same-project same-config aggregation.

Preflight BEFORE any proof or row expansion: check selection shape, count,
IDs and exact scoped COMMITTED import cardinality first (without requiring
preview join to distinguish unavailable from corrupt scoped row); separately
verify exact original preview composite join/cardinality for those scoped
rows. Missing/mismatched preview for an existing exact scoped committed row
is integrity 500, not SOURCE_UNAVAILABLE. Then in separate statement (or
forced MATERIALIZED preflight barrier) compute aggregate actual
sum(octet_length(pr.receipt::text)). Maximum 2,097,152 bytes for selected
original full JSONB receipts, each existing DB receipt cap 1,048,576 bytes;
V045 Java limit 524,288 bytes applies to reconstructed canonical FILE,
not entire receipt. Existing V045 max 100 top-level retained items per
report, not 100 provider items. Source size cap provisional until actual
restricted PostgreSQL benchmark; reduce consistently across contract if
necessary, never enlarge timeout or omit proof. Cap+1 rejection before
heavy proof is a mandatory adversarial test. Do not query or prove all
existing original source rows, only selected IDs. Missing/foreign/wrong
scope, config, catalog or not committed => generic 409 SOURCE_UNAVAILABLE
in create; a scoped stored pair that is corrupt => redacted 500. Match
caller expected normalized SHA only AFTER full original proof; valid
different value => 409 SOURCE_DIGEST_MISMATCH.

Independently SQL and Java derive from the direct original V045 joined
pair, not a SQL-generated corpus projection as Java input, not a client
receipt, and not V046 s6p source loader (extra host/rank/freshness assumptions).
SQL must invoke original s3o_serp_advanced_import_proof(pr,im) IS TRUE
which proves original preview and committed binding. Java must use actual
SerpAdvancedReportParser.decodeReceipt (reconstruct canonical file and
validate typed receipt); independently check exact original envelope as
V045 mapImport/validateDetail: same scope/config/catalog/origin/frozen
site, receipt ID=original preview ID, original parsedAt/observedAt<=
original previewCreatedAt, 15m expiry, original preview hash with actual
TEXT creator, import ID!=preview ID/status/confirm flag/actor and same
binding, original import time >=original preview and <original expiry,
original request confirmation digest using actual original actor and key.
Source table columns for original file/native/binding/declaration/hash
and receipt must agree; verify actual independent proof, do not trust
query metadata. No replacement of corrupt source, no raw original file
transfer. Use exact original V045 source/revision/adapter constants.

Before source read in Java obtain DB time under same project lock;
independent Java derivation uses this time only to check original import
time <= candidate asOf. Receipt contains no candidate preview timestamp.
Trigger sets new authoritative clock_timestamp() and independently
derives receipt using that actual asOf. Final readback Java verifies
actual DB timestamp, TTL, source chronology and preview envelope digest.
Clock regression which violates chronology is redacted integrity failure;
never alter original times. All original observedAt<=original preview
createdAt<=original import createdAt<=frozen corpus preview createdAt;
original parsedAt<=original preview createdAt. Original proof itself
requires commit time not in its DB future. Valid stale/historical original
source accepted, no wall-clock freshness at import. On historical
proof use frozen corpus preview createdAt, not now or new config.
Confirm must recheck current config, but the frozen original proof is
as of preview, not confirmation.

Exact compatible context across all members: source/version/normalizer/
binding/adapter V045 constants, expectedOriginSha256, nativeApiVersion,
searchDomainSha256, locationCode, languageCode, device and os; all
observedAt UTC dates identical (not necessarily same second).
Reject mismatch 409 CONTEXT_MISMATCH, duplicate querySha256 even for
different import IDs/files => 409 DUPLICATE_QUERY. Use all valid selected
members, including locally ineligible ones, in denominator.

## 4. Canonical projection and digest contract

All JSON objects exact shape, all declared fields present. Receipt field
order is logical serialization/token order, not PostgreSQL object key order:

receiptId (new preview UUID), workspaceId, projectId, configVersionId,
catalogVersionId, expectedOriginSha256,
source="SERP_ADVANCED_CORPUS_OWNER", sourceVersion="owner-selection-v1",
normalizerRevision="retained-serp-top10-corpus-v1",
bindingRevision="serp-corpus-binding-v1",
sourceTrust="OWNER_UPLOADED_UNVERIFIED",
populationCoverageKnown=false, authorizesMetricPass=false,
nativeApiVersion, searchDomainSha256, locationCode, languageCode, device,
os, declaredUtcDay, observedAtMin, observedAtMax, coreCount,
eligibleDepth10Count, coreSha256, sourceSetSha256, members,
normalizedSha256.

declaredUtcDay is exact yyyy-mm-dd UTC; observedAt bounds are inclusive
actual min/max of ALL member timestamps and canonical V045 whole-second
UTC (no fraction; equal permitted). Native context exact original enums
and limits (native version digits with 1..3 dot-separated suffixes; <=32
chars; locationCode positive Java signed int; language code lowercase
V045 pattern <=22; DESKTOP/WINDOWS|MACOS, MOBILE/ANDROID|IOS).
No stored freshness or time inferred from file names; all time values obey
finite epoch..9999 bounds defined below.
coreCount integer 2..10, eligibleDepth10Count derived integer 0..coreCount.

Member exact ordered fields:
importId,normalizedSha256,querySha256,observedAt,importCreatedAt,spellState,
nativeItemsState,eligibleDepth10,eligibilityReason,rows.
Here normalizedSha256 is ORIGINAL receipt digest, not new corpus digest.
importCreatedAt uses exact UTC six microdigits via V045 timestamp format.
SpellState NONE_REPORTED|CORRECTION_REPORTED; nativeItemsState
ARRAY_RETAINED|NOT_AVAILABLE. Each retained row exact ordered fields:
itemOrdinal,rankGroup,rankAbsolute,page,position,url; URL has exact ordered
state,urlSha256,hostSha256. All integers strict, no decimal/exponent at
HTTP/Java. itemOrdinal 1..500 strictly ascending in retained order,
rankGroup 1..10 by projection, rankAbsolute 1..1000, page 1..100,
position LEFT|RIGHT (nonnull); original organic URL nonnull typed USABLE
(two original nonempty lowercase SHA), UNAVAILABLE or UNSAFE_OR_UNSUPPORTED
(both hashes null). Member source query, URL, host and original/source
digest hashes match V045 validation (not empty-input hash).
Do not normalize or infer URL identity equivalence from hash similarity.

Project EVERY retained original top-level ORGANIC row of rankGroup 1..10,
including repeated rank groups or duplicate URL hashes, in strictly
ascending original itemOrdinal; no flattening, featured snippets, PAA/AIO
or their descendants, listed-only counts, rank renumbering, sorting by
best rank or dedup. Rows length 0..100. Eligibility true iff
nativeItemsState ARRAY_RETAINED and spellState NONE_REPORTED, exactly one
row in each rankGroup 1..10, every such row USABLE, and after ordering by
rankGroup 1..10 the original itemOrdinal and rankAbsolute are strictly
increasing. Do not require rankAbsolute==rankGroup or unique URLs.
Multiple occurrences of the same URL hash in different ranks are
legitimate, preserved; future intersection uses distinct hash sets only.
Ineligible member retains all projected rows and remains in denominator;
no inferred absent ranking or zero position.

eligibilityReason is null if true; otherwise first failure precedence:
NATIVE_ITEMS_NOT_RETAINED, QUERY_CORRECTION_REPORTED,
DUPLICATE_RANK_GROUP, MISSING_RANK_GROUP, NON_USABLE_URL,
RANK_ORDER_INCONSISTENT. Ineligible with no rows does not imply empty
SERP. Duplicates are checked before missing ranks. Sort members by
querySha256 ascending ASCII then lexical import ID (tie impossible after
duplicate-query rejection). Selected_sources order is separate, lexical
UUID ascending. Java comparator comparing UUID::toString (NOT UUID.compareTo);
SQL text ordering COLLATE "C" for query SHA and UUID text where applicable.
Seal golden vectors crossing UUID high bit and ASCII sorting.

Canonical scalar token T(x): for null one ASCII byte N, otherwise ASCII V
+ canonical decimal byte length of exact UTF-8 bytes + ASCII ':' + bytes.
Booleans are scalar "1"/"0", integers canonical decimal, UUID lowercase
text, strings exact validated. Arrays token(count) then each element in
canonical order; nested object token("1") then declared ordered field
values (no key bytes). Null object token N only when permitted by shape.
Validate shapes and types BEFORE digest. Domain string token first;
all concatenations are bytes, not JSON text, no implicit hex decoding.
Every digest is SHA-256 lowercase 64 hex. Use the existing proven
s3o_serp_advanced_token/scalar semantics; new independent SQL and Java
typed field traversal and validation.

coreSha256 = SHA256(T("serp-corpus-core-v1") +
  T(workspaceId)+T(projectId)+T(catalogVersionId)+T(expectedOriginSha256)+
  T(nativeApiVersion)+T(searchDomainSha256)+T(locationCode)+T(languageCode)+
  T(device)+T(os)+T(coreCount)+each sorted querySha256 token).
Excludes config ID, actual date/time and source IDs, ranks/rows/observations.
Future comparison must separately check frozen config/core/time/roster;
core hash alone grants no scope or comparability.

sourceSetSha256 = SHA256(T("serp-corpus-source-set-v1")+
  T(workspaceId)+T(projectId)+T(configVersionId)+T(catalogVersionId)+T(n)+
  each lexical importId token followed by its original normalizedSha256 token).

normalizedSha256 = SHA256(T("serp-corpus-normalized-v1") +
  tokenized top-level receipt fields in above order excluding normalizedSha256).
Top-level uses domain then fields (no extra object marker at top level),
members array and nested objects use their markers above.
Receipt excludes application/corpus preview timestamps other than original
observations/import times; new preview UUID is part of receipt binding.

previewHash = SHA256(T("serp-corpus-preview-v1")+
  T(ws)+T(p)+T(cfg)+T(cat)+T(actor)+T(previewId)+T(createdAt)+T(expiresAt)+
  T("1")+T("1")+T("1")+T(normalizedSha256)).
Flags correspond in declared preview request order to the three true
acknowledgements. Actor is actual TEXT principal, not UUID.

requestSha256 = SHA256(T("serp-corpus-confirm-v1")+
  T(ws)+T(p)+T(actor)+T(idemKey)+T(previewId)+T(previewHash)+T("1")).

Use V045 Java timestamp and s3m_ai_referral_time for exact UTC six microdigits
on envelope timestamps, epoch..9999-12-31T23:59:59.999999Z finite, expiry
must also be within bounds; observed timestamps canonical whole-second UTC,
epoch..9999-12-31T23:59:59Z. TTL exactly 15 minutes. Do not use database
session time zone, wall time or lexical formatting that changes microdigits.

## 5. Migration, lifecycle, constraints, security

New V071__s3x_serp_corpus_owner_source.sql only; no prior migrations edited.
Two new tables:

s3x_serp_corpus_preview: workspace_id uuid, project_id uuid, id uuid,
config_version_id uuid, catalog_version varchar(64), created_by TEXT
(not UUID; s1_member principal FK), created_at timestamptz, expires_at
timestamptz, receipt jsonb object <=524288 actual octet_length(receipt::text),
selected_sources jsonb exact canonical ordered array of pairs 2..10 and
<=4096 actual octet length, source_set_sha256/core_sha256/normalized_sha256/
preview_hash lower SHA, confirm_authorized_aggregation,
confirm_declared_selected_core, acknowledge_unverified_and_no_coverage
true booleans. All columns NOT NULL. PK(workspace_id,project_id,id),
UNIQUE(workspace_id,id), UNIQUE including entire exact preview binding for
import composite FK: workspace_id,project_id,id,config_version_id,
catalog_version,created_by,source_set_sha256,core_sha256,normalized_sha256,
preview_hash. FK(workspace_id,created_by) to s1_member(workspace_id,principal);
FK(workspace_id,project_id,config_version_id) to s1_config same fields;
catalog_version FK catalog_version(version). Check TTL exactly 15m.
Index history/quota (workspace_id,project_id,created_at DESC,id DESC).

s3x_serp_corpus_import: workspace_id uuid,project_id uuid,id uuid,preview_id
uuid,config_version_id uuid,catalog_version varchar(64),created_by TEXT,
created_at timestamptz,status="COMMITTED",idem_key varchar(128),request_sha256,
confirm_corpus=true,source_set_sha256,core_sha256,normalized_sha256,preview_hash
(all NOT NULL, exact SHA/idem/status checks). No receipt copy. PK(ws,p,id),
UNIQUE(ws,id), UNIQUE(ws,p,preview_id), UNIQUE(ws,p,created_by,idem_key),
UNIQUE(ws,p,cfg,cat,source_set_sha256). Check id!=preview_id.
Same scope/member/config/catalog FKs, and composite FK with preview_id in
place of id and SAME frozen preview binding listed above. History index
(workspace_id,project_id,created_at DESC,id DESC). Do not alter V045
membership or source FKs. Original selected_sources references are checked
against original immutable scoped committed rows by guard/proof each time;
no independent client-supplied membership/receipt relationship, no new
child table. Reuse an original source in distinct selected sets permitted.

Both ENABLE + FORCE RLS using exact existing workspace GUC policy
(adops.workspace_id) with USING and WITH CHECK, plus immutable UPDATE,
DELETE, TRUNCATE triggers via s2_immutable. Current application role
authorization and s2_lock_project(ws,p,actor TEXT,true) mutation recheck
under row lock; use actual TEXT principal. Runtime SELECT/INSERT only,
never UPDATE/DELETE/TRUNCATE/grant option; no PUBLIC table/function rights,
no worker access. Invoker-only functions, no privilege escalation or
SECURITY DEFINER, exact new ACLs; no old grant widening. Existing trust
boundary scoped application runtime principal, not claim arbitrary malicious
DB credentials cannot set GUC.

SQL responsibilities (coordinate exact signatures and helper inventory
between SQL/Java/role owners; no extra public surface):
- s3x_serp_corpus_derive(ws,p,cfg,cat,preview_id,selected_sources,as_of):
  independently preflight, prove and derive compact canonical receipt
  with original V045 evidence and domain digests; only selected IDs.
- typed digest helpers for core,set,normalized,preview,request; no generic
  unvalidated field hashing or composition from client claims.
- s3x_serp_corpus_preview_guard(): enforce current OWNER, lock, current
  config/catalog/origin, DB time TTL, caps/quotas and declarations; compare
  independently derived expected receipt to Java-proposed exact JSONB
  canonical text. REQUIRED NEW.receipt::text IS NOT DISTINCT FROM
  expected_receipt::text; reject discrepancy before assigning canonical
  generated receipt. JSONB semantic equality alone is insufficient
  (numeric 1 equals 1.0); strict Java integer shape and PG-observable
  canonical numeric scale must agree. Also exact selected_sources JSONB
  text comparison to canonical ordered array and exact scalar digest
  columns. Validate source/hash/context before guard accepts any row.
  Authoritative preview hash generated as V045 pattern after setting
  DB time; placeholders are permitted only for derived preview hash,
  not to silently repair forged receipt or other client fields.
- s3x_serp_corpus_preview_proof(pr): full independent original derivation
  AS OF stored preview created_at; frozen config/catalog/scope/actor/
  flags/TTL/digest validation; exact text equality to independently
  regenerated receipt and selected_sources; recomputed actual digest,
  never trust stored counters. No current cfg gate on history.
- s3x_serp_corpus_import_guard(): recheck current OWNER/project lock;
  independently verify frozen preview and import binding and DB-created
  time, status, id/key/confirmation/request hash before INSERT.
- s3x_serp_corpus_import_proof(pr,im): historical exact preview proof
  plus immutable import scope/actor/id/status/confirm/time/digest/key/
  request proof, no current requirement.
All SQL entry points fully scope and validate inputs, use strict canonical
JSON text shape, and revoke PUBLIC EXECUTE by exact signatures. Historical
proof failures redacted as above; guard conflict only for valid inputs
and otherwise-valid stored rows. Role readiness checks exact full final
function-name/signature/prefix/count lists agreed before integration.

### Preview and confirmation order

Preview transaction under same project lock. Current config exact;
wrong literal catalog syntactic scope error. DB clock authoritative after
lock; same-origin and source valid; new source quotas independent of V045:
100 lifetime previews/project, 10 rolling-hour previews/project where
created_at > now-interval '1 hour' (exact boundary excluded), and 100
committed imports/project. Check lifetime then hourly rate under lock.
Existing V045 100 lifetime + 10 hourly preview and 100 import quotas and
unique file/native hashes unchanged; selecting existing commits creates
no V045 import or preview and consumes no V045 quota. Never auto-upload.

Confirmation: after current OWNER scope, lock, query exact same actor/
workspace/project key FIRST, before current cfg/preview existence/used/
expiry. If existing key, fully prove historical committed row and its
original sources; exact request body/hash digest match -> return same
immutable ID/envelope/receipt (201), mismatch -> 409 IDEMPOTENCY_CONFLICT.
Replay allowed after config rotation and preview expiry, while still current
OWNER. No cross-actor key collisions or key disclosure. No direct SQL
duplicate replay; unique + guard reject duplicate inserts; application
handles exact replay. New-key confirmation loads exact actor-scoped preview,
proves original sources frozen asOf and verifies all binding. Otherwise
valid row conflict precedence:
PREVIEW_NOT_FOUND, PREVIEW_MISMATCH, CONFIG_STALE, PREVIEW_EXPIRED,
PREVIEW_USED, DUPLICATE_SET, IMPORT_LIMIT.
If a proof reached detects corruption -> redacted 500, never return
user conflict as if corrupted data valid. SQL guard rechecks exact conditions
and independently proves full frozen receipt before accepting insert.
DB clock >=preview created and strictly <expiry; if regression/invalid
time -> integrity failure; never treat expired as fresh because source
history valid. Duplicate original set same exact ws/p/cfg/cat (same IDs
and original SHA even reversed input order) blocked; distinct overlapping
sets permitted. Source history and preview read unrestricted by current cfg
but bound to old frozen config. Creating actor must still be current OWNER
for GET preview; member read history can survive demotion.

### Transaction/performance rules

Preserve original V045 repository 10s transaction timeout, original runtime
role lock_timeout=3s, idle_in_transaction_session_timeout=15s (no explicit
statement_timeout in bootstrap). New dedicated transaction template <=15s,
JDBC statement timeout from remaining transaction time; Java work/wall clock
also included in full measured end-to-end budget. Verify SHOW actual role
settings. Never raise timeout, alter role, suppress proof or skip tests.
Same-key concurrent second request may 503/55P03 after 3s lock wait for
dense corpus: require exactly one committed winner/no duplicate; explicit
same-key retry after completion returns exact replay, not both concurrent
201 guarantee. A 503/transport unknown outcome retains pending confirmation.

On create Java fetches preflight bounded original joined sources under
lock and derives projection independently once; SQL INSERT guard separately
derives/proves once. INSERT ... RETURNING stored receipt/envelope/derived
hash and compare to already independently proved Java candidate with
actual DB time and envelope. On new confirm Java independently rederives
frozen originals + preview; SQL guard independently reproofs frozen
preview and import binding; compare returning to proved Java receipt and
new envelope. Avoid redundant immediate full SQL reproof 2-3 times in
same transaction after successful guard. Historical detail/preview/list
item/replay always both proofs anew. No cross-request/per-row unchecked
caches, no removal of independent validations. Cap 10 members/2MiB is
provisional: measure maximum dense legitimate selected cohort in real
limited-role PostgreSQL for all four operations preview, confirm, detail
and one-item list including source proof, Java, serialization/network,
actual role timeouts and end-to-end <=15s each. Lower cap/page (already one)
consistently with reviewed contract if needed, not timeout/proof weakening.

## 6. Java / OpenAPI / UI implementation

Dedicated SerpCorpusController/Service/Repository/Problem/Advice/
RequestFilter/Body analogous to V045; independent typed pure
connector/serp/SerpCorpusReceipt codec/projector/digests; use original
V045 parser and exact original envelope validations, no dependence on SQL
projected rows or V046 source loader. Explicit scoped SQL data read.
Strict response serializers and DTO field ordering. OpenAPI exact five
routes, DTOs/closed enums/body sizes/method-specific headers/query/scoped
auth codes, no new global stored source/capability enum. README/docs source
only; no claims of active N-03. Do not modify real catalog and importer or
prior source/evaluation API. No new provider/browser crawl.

Project panel "Corpus of saved SERP reports" near existing SerpAdvancedPanel
(localized Russian label "Корпус сохранённых SERP"). OWNER explicit
checkboxes from actually validated committed current-config V045 receipt
summary (includes normalizedSha256 and cfg). Reuse/share existing loaded
summary list; existing listImports full proof up to100 rows under 10s must
not be fetched twice by new panel. If unavailable, visible error or
explicit ID + verified existing detail route; no bypass/auto-source.
No default first/latest/hidden selection, raw query/url/text input,
new native upload or automatic audit launch. Show masked short hashes,
observation date/context, eligibleDepth10Count/selected coreCount, selected
rows by source with original ordinal, rankGroup, rankAbsolute separately,
and localized explicit ineligibility reason/no zero rank. Include static
disclaimer owner-declared selected saved data, unverified hashes and no
coverage or semantic inference. Explicit 2..10 selected pairs; all three
acknowledgement controls initially false; explicit preview and separate
confirm. Viewer current member read history/detail only; owner-only new
and preview paths. One history entry + load next cursor, no automatically
selected corpus on create. Scope/config/catalog/selection changes visibly
clear unsent selection/preview and reevaluate expected source eligibility.

F5 recovery only non-sensitive pending confirm previewId, previewHash,
same idem key in exact actor/workspace/project-scoped storage (no full
receipt/raw sources); reread preview/committed proof before explicit
same-key replay; never auto-confirm/upload/new key/new preview. Current
config rotation clears UNSENT selection/preview but MUST NOT discard
already pending confirmation in same actor/workspace/project scope:
historical exact replay is valid after rotation/expiry. No automatic
replay or key replacement. Clear pending on actor/workspace/project
change or confirmed revocation, and after confirmed outcome; 503/unknown
transport retains pending. Old cfg historical receipt view no claim
current ownership/config and no automatic plan/run. Strict TypeScript
response decoder independent validation of exact shape, counters, order,
rank/eligibility/reason/URL states/hash/timestamps/context/flags and
internal digest consistency; cannot prove original private source from
API; no source authentication claim. Malformed response visible error,
never show green.

## 7. Mandatory acceptance and integration gates

Preserve all original tests, catalogs, migrations, guards and CI.
New tests use actual synthetic native V045 adapter output and committed
source upload/confirm flow, not fabricated persisted source receipts.
Pinned producer and fixture gate unchanged; generate distinct valid
synthetic sources through existing native normalizer, upload with actual
POST /serp-advanced-import-previews and /serp-advanced-imports, then
new corpus preview/confirm/read. No live provider/target navigation or
credentials/spend. Validate SQL/Java independence and real runtime role.

A. Projection and canonical digest unit/golden tests:
- mixed blocks, noncontiguous original ordinals, rankAbsolute != rankGroup,
  duplicate URL across valid distinct ranks (preserved); exact organic
  groups 1..10 only, rank11 excluded, nested items never flattened;
- missing/duplicate rank, UNAVAILABLE and UNSAFE_OR_UNSUPPORTED with null
  hashes, NOT_AVAILABLE, correction, backwards absolute/group/order,
  all-ineligible denom>=2 eligible=0; reason precedence, actual rows remain;
- valid stale date, same UTC day differing 00:00/23:59 whole seconds,
  adjacent date reject; context field/origin/cfg/catalog mismatch;
- duplicate query distinct IDs/files, caller SHA mismatch AFTER source proof,
  missing/foreign workspace/project/wrong cfg/not committed/preview-only
  source unavailable, corrupt exact scoped original -> redacted 500;
- sealed independent SQL/Java golden token/digest values incl NULL,
  flags, microseconds, lexical ASCII and cross-high-bit UUID order;
  input order permutation stable sourceSet/core, normalized preview-specific;
  tamper hash/rank/context/flag/time/UUID/row order/unknown/missing field;
  strict PG text equality catches 1.0 instead of 1 in stored JSONB and
  string/boolean/null/scale mismatch, full consistent rehashed forged
  receipt still rejected. Test 1e0, recognizing PG JSONB can normalize
  lexical form (only observable canonical JSONB representation enforced);
  HTTP exact decoder rejects nonintegral/exponent as specified.
- validate exact time epochs/finite bounds, regressed clock, authoritative
  DB preview createdAt and normalized digest not containing draft time.

B. Restricted PostgreSQL/API tests:
- two through ten actual committed synthetic uploads, including a dense
  maximum cohort near 2MiB sum of full original JSONB receipt bytes with
  realistic valid nested rows and up to100 top retained rows/member;
  generate native reports through pinned producer and normal flow, not
  fabricated canonical receipts. Demonstrate actual maximum preview,
  confirm, detail, one-item list duration <=15s each with full proofs and
  original role settings; SHOW lock_timeout/idle_in_transaction_session_timeout/
  statement_timeout. Over-cap reject before source proof via separate
  preflight regression. If any limit impossible, explicitly lower cap,
  update all DB/Java/TS/OpenAPI/docs/tests and rerun independent review;
  never relax existing V045/role/transaction timeouts.
- exact own quotas 100 lifetime previews, 10 rolling hour strict boundary,
  100 lifetime imports; import lifetime limit is defense-in-depth because the
  separate lifetime preview limit normally prevents a 101st committed import.
  Test each exact guard with an isolated controlled disposable fixture if
  needed, never weaken ordinary guard behavior. Only disposable unconfirmed
  corpus preview retime for rolling boundary with canonical hash/trigger
  reenabled, no mutation of original imports. Duplicate source set reversed order, distinct overlap
  allowed. No V045 quota consumption. 15m strict expiry; actor/key replay
  same immutable object after used/expiry/config rotation, changed body
  conflict, new key precedence, other actor isolation; same-key concurrency
  one winner plus retries including allowed 3s lock timeout 503, no duplicate.
- actual current noncreator viewer revocation (old source actor FK may
  prevent deletion), owner demotion viewer history read allowed new denied;
  no prior FK alteration. Current membership role checks under lock.
  Role direct fresh inserts independently forged exact attempted rows,
  source selection/scope/hash/digest/actor/lifecycle/cap/times/extra fields/
  JSON decimal shape/forged counters etc with exact intended diagnostic
  (unique/FK cannot accidentally mask guard tests). Disposable corruption
  only under controlled test with exact integrity failure and restoration;
  no live data. Historical errors 500, no raw exception output.
- runtime SELECT/INSERT only, deny UPDATE/DELETE/TRUNCATE, worker/PUBLIC
  table/functions deny, FORCE RLS cross-tenant with actual limited role,
  no grant option. Exact inventory readiness and missing/extra migration
  test, no widening of old ACLs. Update infra/staging/grants.sql
  two expected tables and exact new function ACLs/signatures, explicit
  revoke; StagingDatabaseRoleGuard.java all table/public/worker/mutation/
  grant option and function-name/prefix/count inventory; GscReadRepository.java
  readiness; StagingDatabaseRolesPostgresTest rangeClosed(1,70)->1..71.
  Actual exact ordered migration versions V001..V071 excluding V014=70.
  Search all other readiness/guard/test copies and append 71 consistently.
  No existing stored evaluator revision or unknown-V30 probes changed;
  no anti-inline helper changes in source-only increment.
- endpoint exact statuses/shapes/no-store, strict canonical query/cursor
  and path/header/framing, no body read before auth/CSRF, H2 unknown
  length bounded, idempotency key semantics, user-errors vs stored proof
  integrity, no raw URL/title/query/actor/key in response/log/receipt/error.

C. Frontend and actual browser:
- strict codec/test vectors including malformed rows, counts, eligibility,
  digest/context/flags/order, explicit checkboxes+acknowledgments+preview/
  confirm, scope/config rotation and no auto selection/launch, reuse old
  summary fetch, one-entry list cursor, F5 pending same-key recovery
  surviving config change, unknown transport, revocation, viewer denial.
- actual local nginx+browser HTTP flow pinned synthetic V045 adapter
  upload/confirm then new corpus preview/confirm/receipt/readback/F5/
  cursor/historical scope, real proxy framing/limits plus mocked viewer;
  no target navigation/provider. Real old original catalog importer and
  browser v1=62/184 v2=102/184 unchanged. No screenshots containing
  confidential/real source, no raw logging.
- If Hikari test context lifecycle fix is included, separate reviewed
  test-only commit with exact per-class contexts, all old tests retained;
  no unrelated SQL performance change or timeout weakening.

Full canonical branch foundation+staging, then fresh canonical main
foundation+staging PASS on exact candidate; inspect actual Maven and
frontend counts, no skipped/failures/errors, real restricted PostgreSQL,
native producer and browser/staging. Cap performance gate must be
measured and reported, not assumed. No capability increase until
separately approved and fully verified V072 N-03 evaluator.
