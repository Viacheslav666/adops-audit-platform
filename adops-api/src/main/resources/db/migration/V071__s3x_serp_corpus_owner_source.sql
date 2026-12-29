-- V071 S3x: immutable owner-selected corpus of saved V045 SERP sources.
-- Source only; no native upload, provider activity, stored revision or evaluator.
CREATE TABLE s3x_serp_corpus_preview (
 workspace_id uuid NOT NULL,project_id uuid NOT NULL,id uuid NOT NULL,config_version_id uuid NOT NULL,
 catalog_version varchar(64) NOT NULL REFERENCES catalog_version(version),
 created_by text NOT NULL,created_at timestamptz NOT NULL DEFAULT clock_timestamp(),expires_at timestamptz NOT NULL,
 receipt jsonb NOT NULL CHECK(jsonb_typeof(receipt)='object' AND octet_length(receipt::text)<=524288),
 selected_sources jsonb NOT NULL CHECK(jsonb_typeof(selected_sources)='array' AND octet_length(selected_sources::text)<=4096),
 source_set_sha256 varchar(64) NOT NULL CHECK(source_set_sha256 ~ '^[0-9a-f]{64}$'),
 core_sha256 varchar(64) NOT NULL CHECK(core_sha256 ~ '^[0-9a-f]{64}$'),
 normalized_sha256 varchar(64) NOT NULL CHECK(normalized_sha256 ~ '^[0-9a-f]{64}$'),
 preview_hash varchar(64) NOT NULL CHECK(preview_hash ~ '^[0-9a-f]{64}$'),
 confirm_authorized_aggregation boolean NOT NULL CHECK(confirm_authorized_aggregation),
 confirm_declared_selected_core boolean NOT NULL CHECK(confirm_declared_selected_core),
 acknowledge_unverified_and_no_coverage boolean NOT NULL CHECK(acknowledge_unverified_and_no_coverage),
 PRIMARY KEY(workspace_id,project_id,id),UNIQUE(workspace_id,id),
 UNIQUE(workspace_id,project_id,id,config_version_id,catalog_version,created_by,source_set_sha256,core_sha256,normalized_sha256,preview_hash),
 FOREIGN KEY(workspace_id,created_by) REFERENCES s1_member(workspace_id,principal),
 FOREIGN KEY(workspace_id,project_id,config_version_id) REFERENCES s1_config(workspace_id,project_id,id),
 CHECK(expires_at=created_at+interval '15 minutes')
);
CREATE TABLE s3x_serp_corpus_import (
 workspace_id uuid NOT NULL,project_id uuid NOT NULL,id uuid NOT NULL,preview_id uuid NOT NULL,config_version_id uuid NOT NULL,
 catalog_version varchar(64) NOT NULL REFERENCES catalog_version(version),
 created_by text NOT NULL,created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
 status varchar(12) NOT NULL DEFAULT 'COMMITTED' CHECK(status='COMMITTED'),
 idem_key varchar(128) NOT NULL CHECK(idem_key ~ '^[A-Za-z0-9._:-]{16,128}$'),
 request_sha256 varchar(64) NOT NULL CHECK(request_sha256 ~ '^[0-9a-f]{64}$'),
 confirm_corpus boolean NOT NULL CHECK(confirm_corpus),
 source_set_sha256 varchar(64) NOT NULL CHECK(source_set_sha256 ~ '^[0-9a-f]{64}$'),
 core_sha256 varchar(64) NOT NULL CHECK(core_sha256 ~ '^[0-9a-f]{64}$'),
 normalized_sha256 varchar(64) NOT NULL CHECK(normalized_sha256 ~ '^[0-9a-f]{64}$'),
 preview_hash varchar(64) NOT NULL CHECK(preview_hash ~ '^[0-9a-f]{64}$'),
 PRIMARY KEY(workspace_id,project_id,id),UNIQUE(workspace_id,id),
 UNIQUE(workspace_id,project_id,preview_id),UNIQUE(workspace_id,project_id,created_by,idem_key),
 UNIQUE(workspace_id,project_id,config_version_id,catalog_version,source_set_sha256),
 FOREIGN KEY(workspace_id,created_by) REFERENCES s1_member(workspace_id,principal),
 FOREIGN KEY(workspace_id,project_id,config_version_id) REFERENCES s1_config(workspace_id,project_id,id),
 FOREIGN KEY(workspace_id,project_id,preview_id,config_version_id,catalog_version,created_by,source_set_sha256,core_sha256,normalized_sha256,preview_hash)
 REFERENCES s3x_serp_corpus_preview(workspace_id,project_id,id,config_version_id,catalog_version,created_by,source_set_sha256,core_sha256,normalized_sha256,preview_hash),
 CHECK(id<>preview_id)
);
CREATE INDEX s3x_serp_corpus_preview_history ON s3x_serp_corpus_preview(workspace_id,project_id,created_at DESC,id DESC);
CREATE INDEX s3x_serp_corpus_import_history ON s3x_serp_corpus_import(workspace_id,project_id,created_at DESC,id DESC);
ALTER TABLE s3x_serp_corpus_preview ENABLE ROW LEVEL SECURITY;
ALTER TABLE s3x_serp_corpus_preview FORCE ROW LEVEL SECURITY;
ALTER TABLE s3x_serp_corpus_import ENABLE ROW LEVEL SECURITY;
ALTER TABLE s3x_serp_corpus_import FORCE ROW LEVEL SECURITY;
CREATE POLICY s3x_serp_corpus_preview_scope ON s3x_serp_corpus_preview USING(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid) WITH CHECK(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid);
CREATE POLICY s3x_serp_corpus_import_scope ON s3x_serp_corpus_import USING(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid) WITH CHECK(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid);

-- Exact selected-pair shape and canonical ASCII order; no client-supplied projection.
CREATE FUNCTION s3x_serp_corpus_selected(s jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE v jsonb;ids text[]:=ARRAY[]::text[];i text;h text;empty_sha constant text:='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';result jsonb;
BEGIN
 IF jsonb_typeof(s) IS DISTINCT FROM 'array' OR octet_length(s::text)>4096 THEN RAISE EXCEPTION 'S3x selected shape';END IF;
 IF jsonb_array_length(s) NOT BETWEEN 2 AND 10 THEN RAISE EXCEPTION 'S3x selected count';END IF;
 FOR v IN SELECT e.value FROM jsonb_array_elements(s) e(value) LOOP
  IF s3d_shape(v,ARRAY['importId','normalizedSha256']) IS NOT TRUE OR jsonb_typeof(v->'importId') IS DISTINCT FROM 'string' OR jsonb_typeof(v->'normalizedSha256') IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S3x selected pair shape';END IF;
  i:=v->>'importId';h:=v->>'normalizedSha256';
  IF i COLLATE "C" !~ '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$' OR h COLLATE "C" !~ '^[0-9a-f]{64}$' OR h=empty_sha OR i=ANY(ids) THEN RAISE EXCEPTION 'S3x selected identity';END IF;
  ids:=array_append(ids,i);
 END LOOP;
 SELECT jsonb_agg(e.value ORDER BY (e.value->>'importId') COLLATE "C") INTO result FROM jsonb_array_elements(s) e(value);
 RETURN result;
EXCEPTION WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SERP_CORPUS';
END $$;

-- Existing scalar token semantics, new exact typed field traversal.
CREATE FUNCTION s3x_serp_corpus_nested_tokens(j jsonb,kind text) RETURNS bytea LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE out_b bytea;fields text[];k text;sub text;v jsonb;typ text;
BEGIN
 IF kind IN ('member[]','row[]') THEN
  IF jsonb_typeof(j) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S3x digest array';END IF;
  IF (kind='member[]' AND jsonb_array_length(j) NOT BETWEEN 2 AND 10) OR (kind='row[]' AND jsonb_array_length(j)>100) THEN RAISE EXCEPTION 'S3x digest array bound';END IF;
  out_b:=s3o_serp_advanced_token(jsonb_array_length(j)::text);sub:=left(kind,length(kind)-2);
  FOR v IN SELECT e.value FROM jsonb_array_elements(j) WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP
   out_b:=out_b||s3x_serp_corpus_nested_tokens(v,sub);
  END LOOP;
  RETURN out_b;
 END IF;
 fields:=CASE kind
  WHEN 'receipt' THEN ARRAY['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','expectedOriginSha256','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','populationCoverageKnown','authorizesMetricPass','nativeApiVersion','searchDomainSha256','locationCode','languageCode','device','os','declaredUtcDay','observedAtMin','observedAtMax','coreCount','eligibleDepth10Count','coreSha256','sourceSetSha256','members','normalizedSha256']
  WHEN 'member' THEN ARRAY['importId','normalizedSha256','querySha256','observedAt','importCreatedAt','spellState','nativeItemsState','eligibleDepth10','eligibilityReason','rows']
  WHEN 'row' THEN ARRAY['itemOrdinal','rankGroup','rankAbsolute','page','position','url']
  WHEN 'url' THEN ARRAY['state','urlSha256','hostSha256']
  ELSE NULL END;
 IF fields IS NULL OR s3d_shape(j,fields) IS NOT TRUE THEN RAISE EXCEPTION 'S3x digest object shape';END IF;
 out_b:=CASE WHEN kind='receipt' THEN ''::bytea ELSE s3o_serp_advanced_token('1') END;
 FOREACH k IN ARRAY fields LOOP
  v:=j->k;
  sub:=CASE k WHEN 'members' THEN 'member[]' WHEN 'rows' THEN 'row[]' WHEN 'url' THEN 'url' ELSE NULL END;
  IF sub IS NOT NULL THEN
   out_b:=out_b||s3x_serp_corpus_nested_tokens(v,sub);
   CONTINUE;
  END IF;
  typ:=jsonb_typeof(v);
  IF k IN ('populationCoverageKnown','authorizesMetricPass','eligibleDepth10') THEN
   IF typ IS DISTINCT FROM 'boolean' THEN RAISE EXCEPTION 'S3x digest boolean';END IF;
  ELSIF k IN ('locationCode','coreCount','eligibleDepth10Count','itemOrdinal','rankGroup','rankAbsolute','page') THEN
   PERFORM s3d_count(j,k);
  ELSIF k IN ('eligibilityReason','urlSha256','hostSha256') THEN
   IF typ IS NULL OR typ NOT IN ('string','null') THEN RAISE EXCEPTION 'S3x digest nullable string';END IF;
  ELSE
   IF typ IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S3x digest string';END IF;
  END IF;
  IF kind='receipt' AND k='normalizedSha256' THEN CONTINUE;END IF;
  out_b:=out_b||s3o_serp_advanced_scalar(v);
 END LOOP;
 RETURN out_b;
END $$;
CREATE FUNCTION s3x_serp_corpus_core_digest(r jsonb) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE b bytea:=s3o_serp_advanced_token('serp-corpus-core-v1');k text;m jsonb;
BEGIN
 -- Only the independently generated typed receipt is used by derive.
 FOREACH k IN ARRAY ARRAY['workspaceId','projectId','catalogVersionId','expectedOriginSha256','nativeApiVersion','searchDomainSha256','locationCode','languageCode','device','os','coreCount'] LOOP
  IF k IN ('locationCode','coreCount') THEN PERFORM s3d_count(r,k);
  ELSIF jsonb_typeof(r->k) IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S3x core shape';END IF;
  b:=b||s3o_serp_advanced_scalar(r->k);
 END LOOP;
 IF jsonb_typeof(r->'members') IS DISTINCT FROM 'array' OR jsonb_array_length(r->'members') IS DISTINCT FROM (s3d_count(r,'coreCount')::int) OR jsonb_array_length(r->'members') NOT BETWEEN 2 AND 10 THEN RAISE EXCEPTION 'S3x core members';END IF;
 FOR m IN SELECT e.value FROM jsonb_array_elements(r->'members') e(value) ORDER BY (e.value->>'querySha256') COLLATE "C",(e.value->>'importId') COLLATE "C" LOOP
  PERFORM s3d_sha(m,'querySha256');
  b:=b||s3o_serp_advanced_scalar(m->'querySha256');
 END LOOP;
 RETURN encode(sha256(b),'hex');
END $$;
CREATE FUNCTION s3x_serp_corpus_source_set_digest(ws uuid,p uuid,cfg uuid,cat text,s jsonb) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE b bytea:=s3o_serp_advanced_token('serp-corpus-source-set-v1');m jsonb;selected jsonb;
BEGIN
 selected:=s3x_serp_corpus_selected(s);
 b:=b||s3o_serp_advanced_token(ws::text)||s3o_serp_advanced_token(p::text)||s3o_serp_advanced_token(cfg::text)||s3o_serp_advanced_token(cat)||s3o_serp_advanced_token(jsonb_array_length(selected)::text);
 FOR m IN SELECT e.value FROM jsonb_array_elements(selected) WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP
  b:=b||s3o_serp_advanced_scalar(m->'importId')||s3o_serp_advanced_scalar(m->'normalizedSha256');
 END LOOP;
 RETURN encode(sha256(b),'hex');
END $$;
CREATE FUNCTION s3x_serp_corpus_normalized_digest(r jsonb) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT encode(sha256(s3o_serp_advanced_token('serp-corpus-normalized-v1')||s3x_serp_corpus_nested_tokens(r,'receipt')),'hex')
$$;
CREATE FUNCTION s3x_serp_corpus_preview_digest(pr s3x_serp_corpus_preview) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT encode(sha256(s3o_serp_advanced_token('serp-corpus-preview-v1')||s3o_serp_advanced_token(pr.workspace_id::text)||s3o_serp_advanced_token(pr.project_id::text)||s3o_serp_advanced_token(pr.config_version_id::text)||s3o_serp_advanced_token(pr.catalog_version)||s3o_serp_advanced_token(pr.created_by)||s3o_serp_advanced_token(pr.id::text)||s3o_serp_advanced_token(s3m_ai_referral_time(pr.created_at))||s3o_serp_advanced_token(s3m_ai_referral_time(pr.expires_at))||s3o_serp_advanced_scalar(to_jsonb(pr.confirm_authorized_aggregation))||s3o_serp_advanced_scalar(to_jsonb(pr.confirm_declared_selected_core))||s3o_serp_advanced_scalar(to_jsonb(pr.acknowledge_unverified_and_no_coverage))||s3o_serp_advanced_token(pr.normalized_sha256)),'hex')
$$;
CREATE FUNCTION s3x_serp_corpus_request_digest(im s3x_serp_corpus_import) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT encode(sha256(s3o_serp_advanced_token('serp-corpus-confirm-v1')||s3o_serp_advanced_token(im.workspace_id::text)||s3o_serp_advanced_token(im.project_id::text)||s3o_serp_advanced_token(im.created_by)||s3o_serp_advanced_token(im.idem_key)||s3o_serp_advanced_token(im.preview_id::text)||s3o_serp_advanced_token(im.preview_hash)||s3o_serp_advanced_scalar(to_jsonb(im.confirm_corpus))),'hex')
$$;

-- Separate preflight statements deliberately precede expensive proof and any
-- projection. The original source tables/guards remain unchanged.
CREATE FUNCTION s3x_serp_corpus_derive(ws uuid,p uuid,cfg uuid,cat text,rid uuid,s jsonb,as_of timestamptz) RETURNS jsonb LANGUAGE plpgsql AS $$
DECLARE selected jsonb;n int;import_ids uuid[];matched bigint;joined_bytes bigint;origin_sha text;
DECLARE pair record;im s3o_serp_advanced_import%ROWTYPE;pr s3o_serp_advanced_preview%ROWTYPE;r jsonb;item jsonb;member_rows jsonb;
DECLARE source_context jsonb;context_now jsonb;members jsonb:='[]'::jsonb;query_hashes text[]:=ARRAY[]::text[];q text;reason text;
DECLARE observation timestamptz;observed_min timestamptz;observed_max timestamptz;obs_day text;day_now text;
DECLARE group_counts int[];g int;ord_now int;abs_now int;prev_ord int;prev_abs int;duplicate_group boolean;missing_group boolean;nonusable boolean;order_bad boolean;eligible_count int:=0;
DECLARE result jsonb;
DECLARE bound_min constant timestamptz:='1970-01-01T00:00:00Z'::timestamptz;
DECLARE bound_max constant timestamptz:='9999-12-31T23:59:59.999999Z'::timestamptz;
BEGIN
 IF ws IS NULL OR p IS NULL OR cfg IS NULL OR rid IS NULL OR ws IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR cat IS DISTINCT FROM '2026-12-23-v1' THEN
  RAISE SQLSTATE 'P71A3' USING MESSAGE='INVALID_SERP_CORPUS_SCOPE';
 END IF;
 IF as_of IS NULL OR NOT isfinite(as_of) OR as_of<bound_min OR as_of>bound_max OR as_of>clock_timestamp() THEN RAISE EXCEPTION 'S3x as-of time';END IF;
 origin_sha:=s3o_serp_advanced_origin_sha(ws,p,cfg);
 IF origin_sha IS NULL THEN RAISE SQLSTATE 'P71A3' USING MESSAGE='INVALID_SERP_CORPUS_SCOPE';END IF;
 selected:=s3x_serp_corpus_selected(s);n:=jsonb_array_length(selected);
 SELECT array_agg((e.value->>'importId')::uuid ORDER BY e.ord) INTO import_ids FROM jsonb_array_elements(selected) WITH ORDINALITY e(value,ord);
 SELECT count(*) INTO matched FROM s3o_serp_advanced_import oi
 WHERE (oi.workspace_id,oi.project_id,oi.config_version_id,oi.catalog_version)=(ws,p,cfg,cat) AND oi.id=ANY(import_ids) AND oi.status='COMMITTED';
 IF matched<>n THEN RAISE SQLSTATE 'P71AB' USING MESSAGE='SERP_CORPUS_SOURCE_UNAVAILABLE';END IF;
 -- Exact original composite join; an existing scoped committed row with a
 -- missing or mismatched preview is corruption, not an unavailable source.
 SELECT count(*),sum(octet_length(op.receipt::text)) INTO matched,joined_bytes
 FROM s3o_serp_advanced_import oi
 JOIN s3o_serp_advanced_preview op
 ON ROW(oi.workspace_id,oi.project_id,oi.preview_id,oi.config_version_id,oi.catalog_version,oi.file_sha256,oi.native_file_sha256,oi.binding_sha256,oi.declaration_sha256,oi.preview_hash,oi.created_by)
 =ROW(op.workspace_id,op.project_id,op.id,op.config_version_id,op.catalog_version,op.file_sha256,op.native_file_sha256,op.binding_sha256,op.declaration_sha256,op.preview_hash,op.created_by)
 WHERE (oi.workspace_id,oi.project_id,oi.config_version_id,oi.catalog_version)=(ws,p,cfg,cat) AND oi.id=ANY(import_ids) AND oi.status='COMMITTED';
 IF matched<>n OR joined_bytes IS NULL THEN RAISE EXCEPTION 'S3x original composite binding';END IF;
 IF joined_bytes>2097152 THEN RAISE SQLSTATE 'P71AF' USING MESSAGE='SERP_CORPUS_SOURCE_LIMIT';END IF;
 -- Bounded exact selected members only, still the ORIGINAL immutable pair.
 FOR pair IN
  SELECT oi AS source_import,op AS source_preview,e.value->>'normalizedSha256' AS expected_sha
  FROM jsonb_array_elements(selected) e(value)
  JOIN s3o_serp_advanced_import oi ON oi.id=(e.value->>'importId')::uuid
  JOIN s3o_serp_advanced_preview op
  ON ROW(oi.workspace_id,oi.project_id,oi.preview_id,oi.config_version_id,oi.catalog_version,oi.file_sha256,oi.native_file_sha256,oi.binding_sha256,oi.declaration_sha256,oi.preview_hash,oi.created_by)
  =ROW(op.workspace_id,op.project_id,op.id,op.config_version_id,op.catalog_version,op.file_sha256,op.native_file_sha256,op.binding_sha256,op.declaration_sha256,op.preview_hash,op.created_by)
  WHERE (oi.workspace_id,oi.project_id,oi.config_version_id,oi.catalog_version)=(ws,p,cfg,cat) AND oi.status='COMMITTED'
  ORDER BY (oi.id::text) COLLATE "C"
 LOOP
  im:=pair.source_import;pr:=pair.source_preview;
  IF s3o_serp_advanced_import_proof(pr,im) IS NOT TRUE THEN RAISE EXCEPTION 'S3x original proof';END IF;
  r:=pr.receipt;
  -- V045 proves scope, origin and chronology independently, still recheck
  -- actual timestamps against the frozen corpus time, never confirmation time.
  IF im.created_at<bound_min OR im.created_at>bound_max OR im.created_at>as_of OR pr.created_at<bound_min OR pr.created_at>bound_max
  OR pr.expires_at<bound_min OR pr.expires_at>bound_max OR r->>'expectedOriginSha256' IS DISTINCT FROM origin_sha THEN RAISE EXCEPTION 'S3x original chronology or origin';END IF;
  IF pair.expected_sha IS DISTINCT FROM r->>'normalizedSha256' THEN RAISE SQLSTATE 'P71AC' USING MESSAGE='SERP_CORPUS_SOURCE_DIGEST_MISMATCH';END IF;
  observation:=s3o_serp_advanced_observed_time(r,'observedAt');
  day_now:=to_char(observation AT TIME ZONE 'UTC','YYYY-MM-DD');
  context_now:=jsonb_build_object('nativeApiVersion',r->'nativeApiVersion','searchDomainSha256',r->'searchDomainSha256','locationCode',r->'locationCode','languageCode',r->'languageCode','device',r->'device','os',r->'os');
  IF source_context IS NULL THEN
   source_context:=context_now;obs_day:=day_now;observed_min:=observation;observed_max:=observation;
  ELSIF source_context::text COLLATE "C" IS DISTINCT FROM context_now::text COLLATE "C" OR obs_day IS DISTINCT FROM day_now THEN
   RAISE SQLSTATE 'P71AD' USING MESSAGE='SERP_CORPUS_CONTEXT_MISMATCH';
  END IF;
  observed_min:=least(observed_min,observation);observed_max:=greatest(observed_max,observation);
  q:=r->>'querySha256';
  IF q=ANY(query_hashes) THEN RAISE SQLSTATE 'P71AE' USING MESSAGE='SERP_CORPUS_DUPLICATE_QUERY';END IF;
  query_hashes:=array_append(query_hashes,q);
  member_rows:='[]'::jsonb;group_counts:=array_fill(0,ARRAY[10]);duplicate_group:=false;missing_group:=false;nonusable:=false;order_bad:=false;
  -- No flattening/renumbering and no exclusion of any repeated top-level
  -- organic occurrence: retain projected row order exactly as V045 proved it.
  FOR item IN SELECT e.value FROM jsonb_array_elements(r->'items') WITH ORDINALITY e(value,pos)
   WHERE e.value->>'type'='ORGANIC' AND (e.value->>'rankGroup')::int BETWEEN 1 AND 10 ORDER BY e.pos
  LOOP
   g:=(item->>'rankGroup')::int;group_counts[g]:=group_counts[g]+1;
   duplicate_group:=duplicate_group OR group_counts[g]>1;
   nonusable:=nonusable OR item->'url'->>'state'<>'USABLE';
   member_rows:=member_rows||jsonb_build_array(jsonb_build_object(
    'itemOrdinal',item->'itemOrdinal','rankGroup',item->'rankGroup','rankAbsolute',item->'rankAbsolute',
    'page',item->'page','position',item->'position','url',item->'url'));
  END LOOP;
  FOR g IN 1..10 LOOP missing_group:=missing_group OR group_counts[g]=0;END LOOP;
  -- Order criterion applies in rank-group order, not original item order.
  IF NOT duplicate_group AND NOT missing_group THEN
   prev_ord:=0;prev_abs:=0;
   FOR item IN SELECT e.value FROM jsonb_array_elements(member_rows) e(value) ORDER BY (e.value->>'rankGroup')::int LOOP
    ord_now:=(item->>'itemOrdinal')::int;abs_now:=(item->>'rankAbsolute')::int;
    order_bad:=order_bad OR ord_now<=prev_ord OR abs_now<=prev_abs;prev_ord:=ord_now;prev_abs:=abs_now;
   END LOOP;
  END IF;
  reason:=CASE
   WHEN r->>'nativeItemsState'<>'ARRAY_RETAINED' THEN 'NATIVE_ITEMS_NOT_RETAINED'
   WHEN r->>'spellState'<>'NONE_REPORTED' THEN 'QUERY_CORRECTION_REPORTED'
   WHEN duplicate_group THEN 'DUPLICATE_RANK_GROUP'
   WHEN missing_group THEN 'MISSING_RANK_GROUP'
   WHEN nonusable THEN 'NON_USABLE_URL'
   WHEN order_bad THEN 'RANK_ORDER_INCONSISTENT'
   ELSE NULL END;
  IF reason IS NULL THEN eligible_count:=eligible_count+1;END IF;
  members:=members||jsonb_build_array(jsonb_build_object(
   'importId',im.id::text,'normalizedSha256',r->'normalizedSha256','querySha256',r->'querySha256',
   'observedAt',r->'observedAt','importCreatedAt',s3m_ai_referral_time(im.created_at),'spellState',r->'spellState',
   'nativeItemsState',r->'nativeItemsState','eligibleDepth10',reason IS NULL,'eligibilityReason',reason,'rows',member_rows));
 END LOOP;
 IF jsonb_array_length(members)<>n THEN RAISE EXCEPTION 'S3x original member count changed';END IF;
 SELECT jsonb_agg(e.value ORDER BY (e.value->>'querySha256') COLLATE "C",(e.value->>'importId') COLLATE "C")
 INTO members FROM jsonb_array_elements(members) e(value);
 result:=source_context||jsonb_build_object(
  'receiptId',rid::text,'workspaceId',ws::text,'projectId',p::text,'configVersionId',cfg::text,'catalogVersionId',cat,'expectedOriginSha256',origin_sha,
  'source','SERP_ADVANCED_CORPUS_OWNER','sourceVersion','owner-selection-v1','normalizerRevision','retained-serp-top10-corpus-v1',
  'bindingRevision','serp-corpus-binding-v1','sourceTrust','OWNER_UPLOADED_UNVERIFIED','populationCoverageKnown',false,'authorizesMetricPass',false,
  'declaredUtcDay',obs_day,'observedAtMin',to_char(observed_min AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"'),
  'observedAtMax',to_char(observed_max AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"'),'coreCount',n,'eligibleDepth10Count',eligible_count,
  'coreSha256',repeat('0',64),'sourceSetSha256',s3x_serp_corpus_source_set_digest(ws,p,cfg,cat,selected),'members',members,'normalizedSha256',repeat('0',64));
 result:=jsonb_set(result,'{coreSha256}',to_jsonb(s3x_serp_corpus_core_digest(result)));
 result:=jsonb_set(result,'{normalizedSha256}',to_jsonb(s3x_serp_corpus_normalized_digest(result)));
 IF octet_length(result::text)>524288 THEN RAISE EXCEPTION 'S3x derived receipt cap';END IF;
 RETURN result;
EXCEPTION
 WHEN SQLSTATE 'P71A3' OR SQLSTATE 'P71AB' OR SQLSTATE 'P71AC' OR SQLSTATE 'P71AD' OR SQLSTATE 'P71AE' OR SQLSTATE 'P71AF' THEN RAISE;
 WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SERP_CORPUS';
END $$;

-- Historical proof never switches to current project configuration, nor
-- accepts expired/new-config replay without the original immutable proof.
CREATE FUNCTION s3x_serp_corpus_preview_proof(pr s3x_serp_corpus_preview) RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE expected jsonb;selected jsonb;
DECLARE bound_min constant timestamptz:='1970-01-01T00:00:00Z'::timestamptz;
DECLARE bound_max constant timestamptz:='9999-12-31T23:59:59.999999Z'::timestamptz;
BEGIN
 IF pr.id IS NULL OR pr.created_by IS NULL OR pr.catalog_version IS DISTINCT FROM '2026-12-23-v1'
 OR pr.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid
 OR pr.created_at IS NULL OR pr.expires_at IS NULL OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at)
 OR pr.created_at<bound_min OR pr.created_at>bound_max OR pr.created_at>clock_timestamp() OR pr.expires_at>bound_max
 OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes'
 OR pr.confirm_authorized_aggregation IS DISTINCT FROM true OR pr.confirm_declared_selected_core IS DISTINCT FROM true OR pr.acknowledge_unverified_and_no_coverage IS DISTINCT FROM true
 OR jsonb_typeof(pr.receipt) IS DISTINCT FROM 'object' OR octet_length(pr.receipt::text)>524288
 OR pr.preview_hash IS DISTINCT FROM s3x_serp_corpus_preview_digest(pr) THEN RAISE EXCEPTION 'S3x preview envelope';END IF;
 selected:=s3x_serp_corpus_selected(pr.selected_sources);
 IF pr.selected_sources::text COLLATE "C" IS DISTINCT FROM selected::text COLLATE "C" THEN RAISE EXCEPTION 'S3x selected order';END IF;
 expected:=s3x_serp_corpus_derive(pr.workspace_id,pr.project_id,pr.config_version_id,pr.catalog_version,pr.id,selected,pr.created_at);
 IF pr.receipt::text COLLATE "C" IS DISTINCT FROM expected::text COLLATE "C"
 OR pr.source_set_sha256 IS DISTINCT FROM expected->>'sourceSetSha256'
 OR pr.core_sha256 IS DISTINCT FROM expected->>'coreSha256'
 OR pr.normalized_sha256 IS DISTINCT FROM expected->>'normalizedSha256'
 OR pr.normalized_sha256 IS DISTINCT FROM s3x_serp_corpus_normalized_digest(pr.receipt)
 THEN RAISE EXCEPTION 'S3x immutable receipt proof';END IF;
 RETURN true;
EXCEPTION
 WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SERP_CORPUS';
END $$;
CREATE FUNCTION s3x_serp_corpus_import_proof(pr s3x_serp_corpus_preview,im s3x_serp_corpus_import) RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE bound_min constant timestamptz:='1970-01-01T00:00:00Z'::timestamptz;
DECLARE bound_max constant timestamptz:='9999-12-31T23:59:59.999999Z'::timestamptz;
BEGIN
 IF ROW(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.created_by,im.source_set_sha256,im.core_sha256,im.normalized_sha256,im.preview_hash)
 IS DISTINCT FROM ROW(pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.created_by,pr.source_set_sha256,pr.core_sha256,pr.normalized_sha256,pr.preview_hash)
 OR im.id IS NULL OR im.id=pr.id OR im.status IS DISTINCT FROM 'COMMITTED' OR im.confirm_corpus IS DISTINCT FROM true OR NOT coalesce(im.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false)
 OR im.created_at IS NULL OR NOT isfinite(im.created_at) OR im.created_at<bound_min OR im.created_at>bound_max OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at OR im.created_at>clock_timestamp()
 OR im.request_sha256 IS DISTINCT FROM s3x_serp_corpus_request_digest(im) THEN RAISE EXCEPTION 'S3x import envelope';END IF;
 IF s3x_serp_corpus_preview_proof(pr) IS NOT TRUE THEN RAISE EXCEPTION 'S3x preview proof';END IF;
 RETURN true;
EXCEPTION
 WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SERP_CORPUS';
END $$;
CREATE FUNCTION s3x_serp_corpus_preview_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE current_cfg uuid;origin_sha text;expected jsonb;selected jsonb;pr s3x_serp_corpus_preview%ROWTYPE;
DECLARE bound_min constant timestamptz:='1970-01-01T00:00:00Z'::timestamptz;
DECLARE bound_max constant timestamptz:='9999-12-31T23:59:59.999999Z'::timestamptz;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 SELECT current_config_id INTO current_cfg FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id);
 IF NEW.catalog_version IS DISTINCT FROM '2026-12-23-v1' THEN RAISE SQLSTATE 'P71A3' USING MESSAGE='INVALID_SERP_CORPUS_SCOPE';END IF;
 IF NEW.config_version_id IS DISTINCT FROM current_cfg THEN RAISE SQLSTATE 'P71A0' USING MESSAGE='SERP_CORPUS_CONFIG_STALE';END IF;
 origin_sha:=s3o_serp_advanced_origin_sha(NEW.workspace_id,NEW.project_id,NEW.config_version_id);
 IF origin_sha IS NULL THEN RAISE SQLSTATE 'P71A3' USING MESSAGE='INVALID_SERP_CORPUS_SCOPE';END IF;
 NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';
 IF NOT isfinite(NEW.created_at) OR NOT isfinite(NEW.expires_at) OR NEW.created_at<bound_min OR NEW.expires_at>bound_max THEN RAISE EXCEPTION 'S3x clock bounds';END IF;
 IF NEW.id IS NULL OR NEW.created_by IS NULL OR NEW.confirm_authorized_aggregation IS DISTINCT FROM true OR NEW.confirm_declared_selected_core IS DISTINCT FROM true OR NEW.acknowledge_unverified_and_no_coverage IS DISTINCT FROM true
 OR jsonb_typeof(NEW.receipt) IS DISTINCT FROM 'object' OR octet_length(NEW.receipt::text)>524288
 OR NOT coalesce(NEW.preview_hash ~ '^[0-9a-f]{64}$',false) THEN RAISE EXCEPTION 'S3x preview candidate';END IF;
 IF (SELECT count(*) FROM s3x_serp_corpus_preview WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id))>=100 THEN RAISE SQLSTATE 'P71A1' USING MESSAGE='SERP_CORPUS_PREVIEW_LIMIT';END IF;
 IF (SELECT count(*) FROM s3x_serp_corpus_preview WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id) AND created_at>NEW.created_at-interval '1 hour')>=10 THEN RAISE SQLSTATE 'P71A2' USING MESSAGE='SERP_CORPUS_PREVIEW_RATE_LIMIT';END IF;
 selected:=s3x_serp_corpus_selected(NEW.selected_sources);
 IF NEW.selected_sources::text COLLATE "C" IS DISTINCT FROM selected::text COLLATE "C" THEN RAISE EXCEPTION 'S3x selected order';END IF;
 expected:=s3x_serp_corpus_derive(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,NEW.id,selected,NEW.created_at);
 -- JSONB equality alone equates 1 and 1.0; compare the canonical PG
 -- observable representation before assigning generated values.
 IF NEW.receipt::text COLLATE "C" IS DISTINCT FROM expected::text COLLATE "C"
 OR NEW.source_set_sha256 IS DISTINCT FROM expected->>'sourceSetSha256'
 OR NEW.core_sha256 IS DISTINCT FROM expected->>'coreSha256'
 OR NEW.normalized_sha256 IS DISTINCT FROM expected->>'normalizedSha256'
 THEN RAISE EXCEPTION 'S3x candidate receipt mismatch';END IF;
 NEW.receipt:=expected;NEW.selected_sources:=selected;
 pr:=NEW;NEW.preview_hash:=s3x_serp_corpus_preview_digest(pr);
 -- No second original proof here: derive above is the independent SQL
 -- proof in this transaction; Java independently checks INSERT RETURNING.
 RETURN NEW;
EXCEPTION
 WHEN SQLSTATE 'P71A0' OR SQLSTATE 'P71A1' OR SQLSTATE 'P71A2' OR SQLSTATE 'P71A3' OR SQLSTATE 'P71AB' OR SQLSTATE 'P71AC' OR SQLSTATE 'P71AD' OR SQLSTATE 'P71AE' OR SQLSTATE 'P71AF' THEN RAISE;
 WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SERP_CORPUS';
END $$;
CREATE FUNCTION s3x_serp_corpus_import_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE pr s3x_serp_corpus_preview%ROWTYPE;current_cfg uuid;im s3x_serp_corpus_import%ROWTYPE;
DECLARE bound_min constant timestamptz:='1970-01-01T00:00:00Z'::timestamptz;
DECLARE bound_max constant timestamptz:='9999-12-31T23:59:59.999999Z'::timestamptz;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 -- The app checks same actor/key replay first under this lock. The direct
 -- insert guard cannot replay an existing row; it always rejects duplicate keys.
 IF EXISTS(SELECT 1 FROM s3x_serp_corpus_import WHERE (workspace_id,project_id,created_by,idem_key)=(NEW.workspace_id,NEW.project_id,NEW.created_by,NEW.idem_key)) THEN RAISE SQLSTATE 'P71A9' USING MESSAGE='IDEMPOTENCY_CONFLICT';END IF;
 SELECT * INTO pr FROM s3x_serp_corpus_preview WHERE (workspace_id,project_id,id,created_by)=(NEW.workspace_id,NEW.project_id,NEW.preview_id,NEW.created_by);
 IF NOT FOUND THEN RAISE SQLSTATE 'P71AA' USING MESSAGE='SERP_CORPUS_PREVIEW_NOT_FOUND';END IF;
 IF NEW.preview_hash IS DISTINCT FROM pr.preview_hash THEN RAISE SQLSTATE 'P71A4' USING MESSAGE='SERP_CORPUS_PREVIEW_MISMATCH';END IF;
 SELECT current_config_id INTO current_cfg FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id);
 IF pr.config_version_id IS DISTINCT FROM current_cfg OR pr.catalog_version IS DISTINCT FROM '2026-12-23-v1' THEN RAISE SQLSTATE 'P71A0' USING MESSAGE='SERP_CORPUS_CONFIG_STALE';END IF;
 NEW.created_at:=clock_timestamp();
 IF NOT isfinite(NEW.created_at) OR NEW.created_at<bound_min OR NEW.created_at>bound_max OR NEW.created_at<pr.created_at THEN RAISE EXCEPTION 'S3x confirmation clock bounds';END IF;
 IF pr.expires_at<=NEW.created_at THEN RAISE SQLSTATE 'P71A5' USING MESSAGE='SERP_CORPUS_PREVIEW_EXPIRED';END IF;
 IF EXISTS(SELECT 1 FROM s3x_serp_corpus_import WHERE (workspace_id,project_id,preview_id)=(NEW.workspace_id,NEW.project_id,NEW.preview_id)) THEN RAISE SQLSTATE 'P71A6' USING MESSAGE='SERP_CORPUS_PREVIEW_USED';END IF;
 IF EXISTS(SELECT 1 FROM s3x_serp_corpus_import WHERE (workspace_id,project_id,config_version_id,catalog_version,source_set_sha256)=(pr.workspace_id,pr.project_id,pr.config_version_id,pr.catalog_version,pr.source_set_sha256)) THEN RAISE SQLSTATE 'P71A7' USING MESSAGE='SERP_CORPUS_DUPLICATE_SET';END IF;
 IF (SELECT count(*) FROM s3x_serp_corpus_import WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id))>=100 THEN RAISE SQLSTATE 'P71A8' USING MESSAGE='SERP_CORPUS_IMPORT_LIMIT';END IF;
 -- One independent frozen proof (including exact client-proposed request
 -- digest; unlike preview hash, the request digest is never overwritten).
 im:=NEW;
 IF s3x_serp_corpus_import_proof(pr,im) IS NOT TRUE THEN RAISE EXCEPTION 'S3x confirmation proof';END IF;
 RETURN NEW;
EXCEPTION
 WHEN SQLSTATE 'P71A0' OR SQLSTATE 'P71A4' OR SQLSTATE 'P71A5' OR SQLSTATE 'P71A6' OR SQLSTATE 'P71A7' OR SQLSTATE 'P71A8' OR SQLSTATE 'P71A9' OR SQLSTATE 'P71AA' THEN RAISE;
 WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SERP_CORPUS';
END $$;
CREATE TRIGGER s3x_serp_corpus_preview_insert BEFORE INSERT ON s3x_serp_corpus_preview FOR EACH ROW EXECUTE FUNCTION s3x_serp_corpus_preview_guard();
CREATE TRIGGER s3x_serp_corpus_import_insert BEFORE INSERT ON s3x_serp_corpus_import FOR EACH ROW EXECUTE FUNCTION s3x_serp_corpus_import_guard();
CREATE TRIGGER s3x_serp_corpus_preview_immutable BEFORE UPDATE OR DELETE ON s3x_serp_corpus_preview FOR EACH ROW EXECUTE FUNCTION s2_immutable();
CREATE TRIGGER s3x_serp_corpus_import_immutable BEFORE UPDATE OR DELETE ON s3x_serp_corpus_import FOR EACH ROW EXECUTE FUNCTION s2_immutable();
CREATE TRIGGER s3x_serp_corpus_preview_no_truncate BEFORE TRUNCATE ON s3x_serp_corpus_preview FOR EACH STATEMENT EXECUTE FUNCTION s2_immutable();
CREATE TRIGGER s3x_serp_corpus_import_no_truncate BEFORE TRUNCATE ON s3x_serp_corpus_import FOR EACH STATEMENT EXECUTE FUNCTION s2_immutable();

-- Invoker-only; staging grants exact inventory.
REVOKE ALL ON TABLE s3x_serp_corpus_preview,s3x_serp_corpus_import FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_selected(jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_nested_tokens(jsonb,text) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_core_digest(jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_source_set_digest(uuid,uuid,uuid,text,jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_normalized_digest(jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_preview_digest(s3x_serp_corpus_preview) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_request_digest(s3x_serp_corpus_import) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_derive(uuid,uuid,uuid,text,uuid,jsonb,timestamptz) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_preview_proof(s3x_serp_corpus_preview) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_import_proof(s3x_serp_corpus_preview,s3x_serp_corpus_import) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_preview_guard() FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s3x_serp_corpus_import_guard() FROM PUBLIC;
