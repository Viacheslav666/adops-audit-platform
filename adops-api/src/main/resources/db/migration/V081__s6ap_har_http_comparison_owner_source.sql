-- V081 / S6ap: owner-held offline masked HAR HTTP comparison pairs source, no native upload/acquisition/evaluator admission.
CREATE TABLE s3_har_http_comparison_preview (
 workspace_id uuid NOT NULL,project_id uuid NOT NULL,id uuid NOT NULL,config_version_id uuid NOT NULL,
 catalog_version varchar(64) NOT NULL REFERENCES catalog_version(version),
 file_sha256 varchar(64) NOT NULL CHECK(file_sha256 ~ '^[0-9a-f]{64}$'),
 native_file_sha256 varchar(64) NOT NULL CHECK(native_file_sha256 ~ '^[0-9a-f]{64}$'),
 binding_sha256 varchar(64) NOT NULL CHECK(binding_sha256 ~ '^[0-9a-f]{64}$'),
 declaration_sha256 varchar(64) NOT NULL CHECK(declaration_sha256 ~ '^[0-9a-f]{64}$'),
 created_by text NOT NULL,created_at timestamptz NOT NULL DEFAULT clock_timestamp(),expires_at timestamptz NOT NULL,
 receipt jsonb NOT NULL CHECK(jsonb_typeof(receipt)='object' AND octet_length(receipt::text)<=1048576),
 preview_hash varchar(64) NOT NULL CHECK(preview_hash ~ '^[0-9a-f]{64}$'),
 already_held_native_report boolean NOT NULL CHECK(already_held_native_report),
 authorized_project_scope boolean NOT NULL CHECK(authorized_project_scope),
 no_personal_secrets_or_restricted_data boolean NOT NULL CHECK(no_personal_secrets_or_restricted_data),
 acknowledge_unverified_and_no_coverage boolean NOT NULL CHECK(acknowledge_unverified_and_no_coverage),
 PRIMARY KEY(workspace_id,project_id,id),UNIQUE(workspace_id,id),
 UNIQUE(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by),
 FOREIGN KEY(workspace_id,created_by) REFERENCES s1_member(workspace_id,principal),
 FOREIGN KEY(workspace_id,project_id,config_version_id) REFERENCES s1_config(workspace_id,project_id,id),
 CHECK(expires_at=created_at+interval '15 minutes')
);
CREATE TABLE s3_har_http_comparison_import (
 workspace_id uuid NOT NULL,project_id uuid NOT NULL,id uuid NOT NULL,preview_id uuid NOT NULL,config_version_id uuid NOT NULL,
 catalog_version varchar(64) NOT NULL REFERENCES catalog_version(version),
 file_sha256 varchar(64) NOT NULL CHECK(file_sha256 ~ '^[0-9a-f]{64}$'),
 native_file_sha256 varchar(64) NOT NULL CHECK(native_file_sha256 ~ '^[0-9a-f]{64}$'),
 binding_sha256 varchar(64) NOT NULL CHECK(binding_sha256 ~ '^[0-9a-f]{64}$'),
 declaration_sha256 varchar(64) NOT NULL CHECK(declaration_sha256 ~ '^[0-9a-f]{64}$'),
 preview_hash varchar(64) NOT NULL CHECK(preview_hash ~ '^[0-9a-f]{64}$'),
 created_by text NOT NULL,created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
 confirm_import boolean NOT NULL CHECK(confirm_import),
 idem_key varchar(128) NOT NULL CHECK(idem_key ~ '^[A-Za-z0-9._:-]{16,128}$'),
 request_sha256 varchar(64) NOT NULL CHECK(request_sha256 ~ '^[0-9a-f]{64}$'),
 status varchar(12) NOT NULL DEFAULT 'COMMITTED' CHECK(status='COMMITTED'),
 PRIMARY KEY(workspace_id,project_id,id),UNIQUE(workspace_id,id),
 UNIQUE(workspace_id,project_id,preview_id),UNIQUE(workspace_id,project_id,created_by,idem_key),
 UNIQUE(workspace_id,project_id,config_version_id,catalog_version,file_sha256),
 UNIQUE(workspace_id,project_id,config_version_id,catalog_version,native_file_sha256),
 FOREIGN KEY(workspace_id,created_by) REFERENCES s1_member(workspace_id,principal),
 FOREIGN KEY(workspace_id,project_id,config_version_id) REFERENCES s1_config(workspace_id,project_id,id),
 FOREIGN KEY(workspace_id,project_id,preview_id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by)
 REFERENCES s3_har_http_comparison_preview(workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by),
 CHECK(id<>preview_id)
);
CREATE INDEX s6ap_har_http_comparison_preview_history ON s3_har_http_comparison_preview(workspace_id,project_id,created_at DESC,id);
CREATE INDEX s6ap_har_http_comparison_import_history ON s3_har_http_comparison_import(workspace_id,project_id,created_at DESC,id);
ALTER TABLE s3_har_http_comparison_preview ENABLE ROW LEVEL SECURITY;
ALTER TABLE s3_har_http_comparison_preview FORCE ROW LEVEL SECURITY;
ALTER TABLE s3_har_http_comparison_import ENABLE ROW LEVEL SECURITY;
ALTER TABLE s3_har_http_comparison_import FORCE ROW LEVEL SECURITY;
CREATE POLICY s6ap_har_http_comparison_preview_scope ON s3_har_http_comparison_preview USING(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid) WITH CHECK(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid);
CREATE POLICY s6ap_har_http_comparison_import_scope ON s3_har_http_comparison_import USING(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid) WITH CHECK(workspace_id=nullif(current_setting('adops.workspace_id',true),'')::uuid);





CREATE FUNCTION s6ap_har_http_comparison_token(t text) RETURNS bytea LANGUAGE sql IMMUTABLE AS $$
 SELECT CASE WHEN t IS NULL THEN convert_to('N','UTF8') ELSE convert_to('V'||octet_length(convert_to(t,'UTF8'))::text||':','UTF8')||convert_to(t,'UTF8') END
$$;

CREATE FUNCTION s6ap_har_http_comparison_scalar(v jsonb) RETURNS bytea LANGUAGE plpgsql IMMUTABLE AS $$
BEGIN
 IF v IS NULL OR v='null'::jsonb THEN RETURN s6ap_har_http_comparison_token(NULL);END IF;
 IF jsonb_typeof(v)='boolean' THEN RETURN s6ap_har_http_comparison_token(CASE WHEN v='true'::jsonb THEN '1' ELSE '0' END);END IF;
 IF jsonb_typeof(v) IN ('string','number') THEN RETURN s6ap_har_http_comparison_token(v#>>'{}');END IF;
 RAISE EXCEPTION 'S6ap scalar digest';
END $$;

CREATE FUNCTION s6ap_har_http_comparison_nested_tokens(j jsonb,kind text) RETURNS bytea LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE result bytea;fields text[];k text;sub text;v jsonb;
BEGIN
 IF j IS NULL OR j='null'::jsonb THEN RETURN s6ap_har_http_comparison_token(NULL);END IF;
 IF kind='varyName' THEN
  IF jsonb_typeof(j) IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S6ap digest vary scalar';END IF;
  RETURN s6ap_har_http_comparison_scalar(j);
 END IF;
 IF kind IN ('pair[]','varyNames[]') THEN
  IF jsonb_typeof(j) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S6ap digest array';END IF;
  result:=s6ap_har_http_comparison_token(jsonb_array_length(j)::text);sub:=CASE kind WHEN 'pair[]' THEN 'pair' ELSE 'varyName' END;
  FOR v IN SELECT e.value FROM jsonb_array_elements(j) WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP result:=result||s6ap_har_http_comparison_nested_tokens(v,sub);END LOOP;
  RETURN result;
 END IF;
 fields:=CASE kind
  WHEN 'counts' THEN ARRAY['declaredPairCount','conditionalPairCount','lowercasePairCount','retainedPairCount','unavailablePairCount','conditional304Count','conditional200Count','lowercase301Count','lowercaseBoth200Count']
  WHEN 'pair' THEN ARRAY['family','firstNativeOrdinal','secondNativeOrdinal','outcome','observation']
  WHEN 'conditional' THEN ARRAY['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames','baselineEtag','baselineLastModified','repeatIfNoneMatch','repeatIfModifiedSince','repeatEtag','repeatLastModified','repeatBodySize']
  WHEN 'lower' THEN ARRAY['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames','lowerDerivedUrlSha256','firstLocationState','firstResolvedLocationSha256']
  ELSE NULL END;
 IF fields IS NULL OR s3d_shape(j,fields) IS NOT TRUE THEN RAISE EXCEPTION 'S6ap digest object';END IF;
 result:=s6ap_har_http_comparison_token('1');
 FOREACH k IN ARRAY fields LOOP
  IF k='observation' THEN
   sub:=CASE j->>'family' WHEN 'CONDITIONAL_GET' THEN 'conditional' WHEN 'LOWERCASE_REDIRECT' THEN 'lower' ELSE NULL END;
   IF sub IS NULL THEN RAISE EXCEPTION 'S6ap digest family';END IF;
   result:=result||s6ap_har_http_comparison_nested_tokens(j->k,sub);
  ELSIF k='varyNames' THEN
   result:=result||s6ap_har_http_comparison_nested_tokens(j->k,'varyNames[]');
  ELSE
   result:=result||s6ap_har_http_comparison_scalar(j->k);
  END IF;
 END LOOP;
 RETURN result;
END $$;

CREATE FUNCTION s6ap_har_http_comparison_binding_digest(r jsonb) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE b bytea:=s6ap_har_http_comparison_token('har-http-comparison-binding-v1');k text;
BEGIN
 FOREACH k IN ARRAY ARRAY['workspaceId','projectId','configVersionId','catalogVersionId','expectedOriginSha256','source','sourceVersion','normalizerRevision','bindingRevision','adapterRevision'] LOOP b:=b||s6ap_har_http_comparison_scalar(r->k);END LOOP;
 RETURN encode(sha256(b),'hex');
END $$;

CREATE FUNCTION s6ap_har_http_comparison_declaration_digest(r jsonb,held boolean,scope boolean,no_secrets boolean,ack boolean) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE b bytea:=s6ap_har_http_comparison_token('har-http-comparison-declaration-v1');k text;
BEGIN
 b:=b||s6ap_har_http_comparison_scalar(to_jsonb(held))||s6ap_har_http_comparison_scalar(to_jsonb(scope))||s6ap_har_http_comparison_scalar(to_jsonb(no_secrets))||s6ap_har_http_comparison_scalar(to_jsonb(ack));
 FOREACH k IN ARRAY ARRAY['nativeHarVersion','nativeFileSha256','nativeFileBytes','adapterRevision','creatorProduct','manifestFileSha256','manifestFileBytes','nativeEntriesCount'] LOOP b:=b||s6ap_har_http_comparison_scalar(r->k);END LOOP;
 RETURN encode(sha256(b),'hex');
END $$;
CREATE FUNCTION s6ap_har_http_comparison_normalized_digest(r jsonb) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE b bytea:=s6ap_har_http_comparison_token('har-http-comparison-receipt-v1');k text;
BEGIN
 FOREACH k IN ARRAY ARRAY['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','expectedOriginSha256','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','authorizesMetricPass','populationCoverageKnown','parsedAt','fileSha256','fileBytes','bindingSha256','declarationSha256','nativeHarVersion','nativeFileSha256','nativeFileBytes','adapterRevision','creatorProduct','manifestFileSha256','manifestFileBytes','nativeEntriesCount'] LOOP b:=b||s6ap_har_http_comparison_scalar(r->k);END LOOP;
 b:=b||s6ap_har_http_comparison_nested_tokens(r->'counts','counts')||s6ap_har_http_comparison_nested_tokens(r->'pairs','pair[]');
 RETURN encode(sha256(b),'hex');
END $$;

CREATE FUNCTION s6ap_har_http_comparison_preview_digest(pr s3_har_http_comparison_preview) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT encode(sha256(s6ap_har_http_comparison_token('har-http-comparison-preview-v1')||s6ap_har_http_comparison_token(pr.workspace_id::text)||s6ap_har_http_comparison_token(pr.project_id::text)||s6ap_har_http_comparison_token(pr.config_version_id::text)||s6ap_har_http_comparison_token(pr.catalog_version)||s6ap_har_http_comparison_token(pr.created_by)||s6ap_har_http_comparison_token(pr.id::text)||s6ap_har_http_comparison_token(s3m_ai_referral_time(pr.created_at))||s6ap_har_http_comparison_token(s3m_ai_referral_time(pr.expires_at))||s6ap_har_http_comparison_token(pr.receipt->>'normalizedSha256')),'hex')
$$;

CREATE FUNCTION s6ap_har_http_comparison_request_digest(im s3_har_http_comparison_import) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT encode(sha256(s6ap_har_http_comparison_token('har-http-comparison-confirm-v1')||s6ap_har_http_comparison_token(im.workspace_id::text)||s6ap_har_http_comparison_token(im.project_id::text)||s6ap_har_http_comparison_token(im.created_by)||s6ap_har_http_comparison_token(im.idem_key)||s6ap_har_http_comparison_token(im.preview_id::text)||s6ap_har_http_comparison_token(im.preview_hash)||s6ap_har_http_comparison_scalar(to_jsonb(im.confirm_import))),'hex')
$$;

CREATE FUNCTION s6ap_har_http_comparison_origin_sha(w uuid,p uuid,c uuid) RETURNS text LANGUAGE sql STABLE STRICT AS $$
 SELECT s3n_browser_comparison_origin_sha(w,p,c)
$$;

CREATE FUNCTION s6ap_har_http_comparison_int(j jsonb,k text,low_n bigint,high_n bigint) RETURNS bigint LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE t text:=j->>k;n bigint;
BEGIN
 IF jsonb_typeof(j->k) IS DISTINCT FROM 'number' OR NOT coalesce(t~'^(0|[1-9][0-9]{0,11})$',false) THEN RAISE EXCEPTION 'S6ap integer shape';END IF;
 n:=t::bigint;IF n NOT BETWEEN low_n AND high_n THEN RAISE EXCEPTION 'S6ap integer bounds';END IF;RETURN n;
END $$;

CREATE FUNCTION s6ap_har_http_comparison_time(j jsonb,k text) RETURNS timestamptz LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE t timestamptz;
BEGIN
 IF jsonb_typeof(j->k) IS DISTINCT FROM 'string' OR NOT coalesce(j->>k~'^[0-9]{4}-[0-9]{2}-[0-9]{2}T([01][0-9]|2[0-3]):[0-5][0-9]:[0-5][0-9]\.[0-9]{6}Z$',false) THEN RAISE EXCEPTION 'S6ap time shape';END IF;
 t:=(j->>k)::timestamptz;
 IF NOT isfinite(t) OR t<'1970-01-01T00:00:00Z'::timestamptz OR t>'9999-12-31T23:59:59.999999Z'::timestamptz OR to_char(t AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"') IS DISTINCT FROM j->>k THEN RAISE EXCEPTION 'S6ap time value';END IF;
 RETURN t;
END $$;

CREATE FUNCTION s6ap_har_http_comparison_native_time(j jsonb,k text) RETURNS timestamptz LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE t timestamptz;
BEGIN
 t:=s6ap_har_http_comparison_time(j,k);
 IF right(j->>k,4) IS DISTINCT FROM '000Z' THEN RAISE EXCEPTION 'S6ap native millisecond precision';END IF;
 RETURN t;
END $$;

-- Structural reconstruction from already validated ASCII typed fields, NOT proof
-- of originally transmitted bytes or discarded HAR/URL preimages.
CREATE FUNCTION s6ap_har_http_comparison_canonical(j jsonb,kind text) RETURNS text LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE result text;fields text[];k text;sub text;v jsonb;first_value boolean:=true;
BEGIN
 -- Manifest reconstructed from original Pair5 array, including unavailable pairs.
 IF kind='manifest' THEN
  IF jsonb_typeof(j->'pairs') IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S6ap manifest array';END IF;
  result:='{"schema":"har-http-comparison-pairs-v1","pairs":[';
  FOR v IN SELECT e.value FROM jsonb_array_elements(j->'pairs') WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP
   IF s3d_shape(v,ARRAY['family','firstNativeOrdinal','secondNativeOrdinal','outcome','observation']) IS NOT TRUE THEN RAISE EXCEPTION 'S6ap manifest pair';END IF;
   result:=result||CASE WHEN first_value THEN '' ELSE ',' END||
    s6ap_har_http_comparison_canonical(v-ARRAY['outcome','observation'],'manifestPair');
   first_value:=false;
  END LOOP;
  RETURN result||']}';
 END IF;
 IF kind='varyName' THEN
  IF jsonb_typeof(j) IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S6ap canonical vary scalar';END IF;
  RETURN j::text;
 END IF;
 IF kind IN ('pair[]','varyNames[]') THEN
  IF jsonb_typeof(j) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S6ap canonical array';END IF;
  result:='[';sub:=CASE kind WHEN 'pair[]' THEN 'pair' ELSE 'varyName' END;
  FOR v IN SELECT e.value FROM jsonb_array_elements(j) WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP
   result:=result||CASE WHEN first_value THEN '' ELSE ',' END||s6ap_har_http_comparison_canonical(v,sub);first_value:=false;
  END LOOP;
  RETURN result||']';
 END IF;
 fields:=CASE kind
  WHEN 'file' THEN ARRAY['schema','adapterRevision','nativeFileSha256','nativeFileBytes','nativeHarVersion','creatorProduct','expectedOriginSha256','manifestFileSha256','manifestFileBytes','nativeEntriesCount','counts','pairs']
  WHEN 'counts' THEN ARRAY['declaredPairCount','conditionalPairCount','lowercasePairCount','retainedPairCount','unavailablePairCount','conditional304Count','conditional200Count','lowercase301Count','lowercaseBoth200Count']
  WHEN 'pair' THEN ARRAY['family','firstNativeOrdinal','secondNativeOrdinal','outcome','observation']
  WHEN 'conditional' THEN ARRAY['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames','baselineEtag','baselineLastModified','repeatIfNoneMatch','repeatIfModifiedSince','repeatEtag','repeatLastModified','repeatBodySize']
  WHEN 'lower' THEN ARRAY['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames','lowerDerivedUrlSha256','firstLocationState','firstResolvedLocationSha256']
  WHEN 'manifestPair' THEN ARRAY['family','firstNativeOrdinal','secondNativeOrdinal']
  ELSE NULL END;
 IF fields IS NULL OR s3d_shape(j,fields) IS NOT TRUE THEN RAISE EXCEPTION 'S6ap canonical object';END IF;
 result:='{';
 FOREACH k IN ARRAY fields LOOP
  v:=j->k;
  result:=result||CASE WHEN first_value THEN '' ELSE ',' END||to_json(k)::text||':'||
   CASE WHEN k='counts' THEN s6ap_har_http_comparison_canonical(v,'counts')
        WHEN k='pairs' THEN s6ap_har_http_comparison_canonical(v,'pair[]')
        WHEN k='varyNames' THEN s6ap_har_http_comparison_canonical(v,'varyNames[]')
        WHEN k='observation' THEN CASE WHEN v='null'::jsonb THEN 'null'
         WHEN j->>'family'='CONDITIONAL_GET' THEN s6ap_har_http_comparison_canonical(v,'conditional')
         WHEN j->>'family'='LOWERCASE_REDIRECT' THEN s6ap_har_http_comparison_canonical(v,'lower') ELSE NULL END
        WHEN jsonb_typeof(v) IN ('string','number','null','boolean') THEN v::text
        ELSE NULL END;
  IF result IS NULL THEN RAISE EXCEPTION 'S6ap canonical scalar';END IF;
  first_value:=false;
 END LOOP;
 RETURN result||'}';
END $$;

CREATE FUNCTION s6ap_har_http_comparison_validate(r jsonb,ws uuid,p uuid,cfg uuid,cat text,rid uuid,origin_sha text,recorded timestamptz,held boolean,scope boolean,no_secrets boolean,ack boolean) RETURNS void LANGUAGE plpgsql AS $$
DECLARE k text;c jsonb;item jsonb;obs jsonb;f jsonb;v jsonb;
DECLARE native_n bigint;first_ord bigint;second_ord bigint;first_status bigint;second_status bigint;
DECLARE family text;outcome text;first_url text;second_url text;first_at timestamptz;second_at timestamptz;
DECLARE seen_cond bigint[]:=ARRAY[]::bigint[];seen_lower bigint[]:=ARRAY[]::bigint[];
DECLARE actual_counts bigint[]:=ARRAY[0,0,0,0,0,0,0,0,0]::bigint[];count_names text[]:=ARRAY['declaredPairCount','conditionalPairCount','lowercasePairCount','retainedPairCount','unavailablePairCount','conditional304Count','conditional200Count','lowercase301Count','lowercaseBoth200Count'];idx int;
DECLARE seen_identity jsonb:='{}'::jsonb;identity jsonb;prior_identity jsonb;is_repeat boolean;side int;side_key text;ord_key text;
DECLARE vary_name text;prev_vary text;present_key text;
DECLARE tokens bigint;depth_n int;canonical_file text;canonical_manifest text;
DECLARE empty_sha constant text:='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
BEGIN
 IF r IS NULL OR octet_length(r::text)>1048576 OR s3d_shape(r,ARRAY['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','expectedOriginSha256','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','authorizesMetricPass','populationCoverageKnown','parsedAt','fileSha256','fileBytes','bindingSha256','declarationSha256','normalizedSha256','nativeHarVersion','nativeFileSha256','nativeFileBytes','adapterRevision','creatorProduct','manifestFileSha256','manifestFileBytes','nativeEntriesCount','counts','pairs']) IS NOT TRUE
 OR ws IS NULL OR p IS NULL OR cfg IS NULL OR rid IS NULL OR cat IS NULL OR origin_sha IS NULL OR recorded IS NULL OR NOT isfinite(recorded)
 OR held IS DISTINCT FROM true OR scope IS DISTINCT FROM true OR no_secrets IS DISTINCT FROM true OR ack IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6ap receipt envelope';END IF;
 FOREACH k IN ARRAY ARRAY['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','nativeHarVersion','adapterRevision','creatorProduct'] LOOP
  IF jsonb_typeof(r->k) IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S6ap scalar identity';END IF;
 END LOOP;
 IF ROW(r->>'receiptId',r->>'workspaceId',r->>'projectId',r->>'configVersionId',r->>'catalogVersionId',r->>'expectedOriginSha256',r->>'source',r->>'sourceVersion',r->>'normalizerRevision',r->>'bindingRevision',r->>'sourceTrust',r->>'nativeHarVersion',r->>'adapterRevision',r->>'creatorProduct')
 IS DISTINCT FROM ROW(rid::text,ws::text,p::text,cfg::text,cat,origin_sha,'HAR_HTTP_COMPARISON_OWNER','owner-upload-v1','devtools-har-1.2-http-comparison-v1','har-http-comparison-binding-v1','OWNER_UPLOADED_UNVERIFIED','1.2','har-http-comparison-offline-v1','WEBINSPECTOR_WEBKIT_537_36') OR cat<>'2026-12-23-v1'
 OR r->'authorizesMetricPass' IS DISTINCT FROM 'false'::jsonb OR r->'populationCoverageKnown' IS DISTINCT FROM 'false'::jsonb THEN RAISE EXCEPTION 'S6ap identity/trust';END IF;
 FOREACH k IN ARRAY ARRAY['expectedOriginSha256','fileSha256','nativeFileSha256','manifestFileSha256'] LOOP
  IF s3d_sha(r,k)=empty_sha THEN RAISE EXCEPTION 'S6ap nonempty digest';END IF;
 END LOOP;
 FOREACH k IN ARRAY ARRAY['bindingSha256','declarationSha256','normalizedSha256'] LOOP PERFORM s3d_sha(r,k);END LOOP;
 PERFORM s6ap_har_http_comparison_int(r,'fileBytes',1,65536);
 PERFORM s6ap_har_http_comparison_int(r,'nativeFileBytes',1,8388608);
 PERFORM s6ap_har_http_comparison_int(r,'manifestFileBytes',1,8192);
 native_n:=s6ap_har_http_comparison_int(r,'nativeEntriesCount',2,2000);
 IF s6ap_har_http_comparison_time(r,'parsedAt')>recorded THEN RAISE EXCEPTION 'S6ap parsed chronology';END IF;
 c:=r->'counts';
 IF s3d_shape(c,count_names) IS NOT TRUE OR jsonb_typeof(r->'pairs') IS DISTINCT FROM 'array' OR jsonb_array_length(r->'pairs') NOT BETWEEN 1 AND 50 THEN RAISE EXCEPTION 'S6ap count/pair shape';END IF;
 FOR item IN SELECT x.value FROM jsonb_array_elements(r->'pairs') WITH ORDINALITY x(value,ord) ORDER BY x.ord LOOP
  IF s3d_shape(item,ARRAY['family','firstNativeOrdinal','secondNativeOrdinal','outcome','observation']) IS NOT TRUE OR jsonb_typeof(item->'family') IS DISTINCT FROM 'string' OR jsonb_typeof(item->'outcome') IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S6ap pair shape';END IF;
  family:=item->>'family';outcome:=item->>'outcome';obs:=item->'observation';
  first_ord:=s6ap_har_http_comparison_int(item,'firstNativeOrdinal',1,native_n);second_ord:=s6ap_har_http_comparison_int(item,'secondNativeOrdinal',1,native_n);
  IF first_ord>=second_ord THEN RAISE EXCEPTION 'S6ap ordinal order';END IF;
  actual_counts[1]:=actual_counts[1]+1;
  IF family='CONDITIONAL_GET' THEN
   IF first_ord=ANY(seen_cond) OR second_ord=ANY(seen_cond) OR actual_counts[2]>=25 THEN RAISE EXCEPTION 'S6ap conditional ordinal/cap';END IF;
   seen_cond:=seen_cond||ARRAY[first_ord,second_ord];actual_counts[2]:=actual_counts[2]+1;
  ELSIF family='LOWERCASE_REDIRECT' THEN
   IF first_ord=ANY(seen_lower) OR second_ord=ANY(seen_lower) OR actual_counts[3]>=25 THEN RAISE EXCEPTION 'S6ap lowercase ordinal/cap';END IF;
   seen_lower:=seen_lower||ARRAY[first_ord,second_ord];actual_counts[3]:=actual_counts[3]+1;
  ELSE RAISE EXCEPTION 'S6ap pair family';END IF;
  IF outcome IN ('UNAVAILABLE_ENTRY','UNAVAILABLE_SCOPE','UNAVAILABLE_TIME','UNAVAILABLE_HEADERS','UNAVAILABLE_REPRESENTATION','UNAVAILABLE_STATUS','UNAVAILABLE_REDIRECT','UNAVAILABLE_VALIDATORS','UNAVAILABLE_BODY') THEN
   IF obs IS DISTINCT FROM 'null'::jsonb OR (family='LOWERCASE_REDIRECT' AND outcome='UNAVAILABLE_BODY') THEN RAISE EXCEPTION 'S6ap unavailable shape';END IF;
   actual_counts[5]:=actual_counts[5]+1;
   CONTINUE;
  END IF;
  IF family='CONDITIONAL_GET' THEN
   IF s3d_shape(obs,ARRAY['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames','baselineEtag','baselineLastModified','repeatIfNoneMatch','repeatIfModifiedSince','repeatEtag','repeatLastModified','repeatBodySize']) IS NOT TRUE THEN RAISE EXCEPTION 'S6ap conditional observation shape';END IF;
  ELSE
   IF s3d_shape(obs,ARRAY['firstStartedAt','secondStartedAt','firstUrlSha256','secondUrlSha256','firstStatus','secondStatus','accept','acceptLanguage','acceptEncoding','acceptCharset','varyNames','lowerDerivedUrlSha256','firstLocationState','firstResolvedLocationSha256']) IS NOT TRUE THEN RAISE EXCEPTION 'S6ap lowercase observation shape';END IF;
  END IF;
  first_at:=s6ap_har_http_comparison_native_time(obs,'firstStartedAt');second_at:=s6ap_har_http_comparison_native_time(obs,'secondStartedAt');
  IF second_at<=first_at OR second_at>first_at+interval '600 seconds' OR first_at>recorded OR second_at>recorded THEN RAISE EXCEPTION 'S6ap retained chronology';END IF;
  first_url:=s3d_sha(obs,'firstUrlSha256');second_url:=s3d_sha(obs,'secondUrlSha256');
  IF first_url=empty_sha OR second_url=empty_sha THEN RAISE EXCEPTION 'S6ap nonempty URL digest';END IF;
  first_status:=s6ap_har_http_comparison_int(obs,'firstStatus',200,304);second_status:=s6ap_har_http_comparison_int(obs,'secondStatus',200,304);
  FOREACH k IN ARRAY ARRAY['accept','acceptLanguage','acceptEncoding','acceptCharset'] LOOP
   IF jsonb_typeof(obs->k) IS DISTINCT FROM 'string' OR obs->>k NOT IN ('BOTH_ABSENT','SINGLE_LITERAL_MATCH') THEN RAISE EXCEPTION 'S6ap representation shape';END IF;
  END LOOP;
  IF jsonb_typeof(obs->'varyNames') IS DISTINCT FROM 'array' OR jsonb_array_length(obs->'varyNames')>4 THEN RAISE EXCEPTION 'S6ap vary shape';END IF;
  prev_vary:=NULL;
  FOR v IN SELECT x.value FROM jsonb_array_elements(obs->'varyNames') WITH ORDINALITY x(value,ord) ORDER BY x.ord LOOP
   IF jsonb_typeof(v) IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S6ap vary scalar';END IF;
   vary_name:=v#>>'{}';present_key:=CASE vary_name WHEN 'accept' THEN 'accept' WHEN 'accept-charset' THEN 'acceptCharset' WHEN 'accept-encoding' THEN 'acceptEncoding' WHEN 'accept-language' THEN 'acceptLanguage' ELSE NULL END;
   IF present_key IS NULL OR obs->>present_key IS DISTINCT FROM 'SINGLE_LITERAL_MATCH' OR (prev_vary IS NOT NULL AND vary_name COLLATE "C"<=prev_vary COLLATE "C") THEN RAISE EXCEPTION 'S6ap vary order/presence';END IF;
   prev_vary:=vary_name;
  END LOOP;
  IF family='CONDITIONAL_GET' THEN
   IF first_url<>second_url OR first_status<>200 OR
    obs->'baselineEtag' IS DISTINCT FROM '"SINGLE_VALID_STRONG"'::jsonb OR
    obs->'baselineLastModified' IS DISTINCT FROM '"SINGLE_VALID_IMF_FIXDATE"'::jsonb OR
    obs->'repeatIfNoneMatch' IS DISTINCT FROM '"SINGLE_LITERAL_MATCH"'::jsonb OR
    obs->'repeatIfModifiedSince' IS DISTINCT FROM '"SINGLE_LITERAL_MATCH"'::jsonb THEN RAISE EXCEPTION 'S6ap conditional baseline';END IF;
   FOREACH k IN ARRAY ARRAY['repeatEtag','repeatLastModified'] LOOP
    IF jsonb_typeof(obs->k) IS DISTINCT FROM 'string' OR obs->>k NOT IN ('ABSENT','SINGLE_LITERAL_MATCH') THEN RAISE EXCEPTION 'S6ap repeat validators';END IF;
   END LOOP;
   IF outcome='CONDITIONAL_304_REPORTED' AND second_status=304 AND obs->'repeatBodySize'='"WRITER_REPORTED_ZERO_304"'::jsonb THEN actual_counts[6]:=actual_counts[6]+1;
   ELSIF outcome='CONDITIONAL_200_REPORTED' AND second_status=200 AND obs->'repeatBodySize'='"WRITER_REPORTED_POSITIVE_200"'::jsonb
    AND obs->'repeatEtag'='"SINGLE_LITERAL_MATCH"'::jsonb AND obs->'repeatLastModified'='"SINGLE_LITERAL_MATCH"'::jsonb THEN actual_counts[7]:=actual_counts[7]+1;
   ELSE RAISE EXCEPTION 'S6ap conditional outcome';END IF;
  ELSE
   IF first_url=second_url OR second_status<>200 OR s3d_sha(obs,'lowerDerivedUrlSha256')<>second_url THEN RAISE EXCEPTION 'S6ap lowercase identity';END IF;
   IF outcome='LOWERCASE_301_REPORTED' AND first_status=301 AND obs->'firstLocationState'='"SINGLE_LITERAL_RESOLVED_TO_SECOND"'::jsonb THEN
    IF s3d_sha(obs,'firstResolvedLocationSha256')<>second_url THEN RAISE EXCEPTION 'S6ap lowercase location';END IF;
    actual_counts[8]:=actual_counts[8]+1;
   ELSIF outcome='LOWERCASE_BOTH_200_REPORTED' AND first_status=200 AND obs->'firstLocationState'='"ABSENT"'::jsonb AND obs->'firstResolvedLocationSha256'='null'::jsonb THEN actual_counts[9]:=actual_counts[9]+1;
   ELSE RAISE EXCEPTION 'S6ap lowercase outcome';END IF;
  END IF;
  -- Within-family ordinals are unique. Across families compare only exposed retained
  -- observations: conditional repeat requires both conditional request validators,
  -- lower-case roles require neither; hence only the baseline may be shared.
  FOR side IN 1..2 LOOP
   side_key:=CASE side WHEN 1 THEN 'first' ELSE 'second' END;ord_key:=(CASE side WHEN 1 THEN first_ord ELSE second_ord END)::text;
   is_repeat:=family='CONDITIONAL_GET' AND side=2;
   identity:=jsonb_build_object('url',obs->(side_key||'UrlSha256'),'time',obs->(side_key||'StartedAt'),'status',obs->(side_key||'Status'),
    'accept',obs->'accept','acceptLanguage',obs->'acceptLanguage','acceptEncoding',obs->'acceptEncoding','acceptCharset',obs->'acceptCharset','varyNames',obs->'varyNames');
   prior_identity:=seen_identity->ord_key;
   IF prior_identity IS NOT NULL THEN
    IF is_repeat OR prior_identity->'conditionalRepeat'='true'::jsonb OR prior_identity->'identity' IS DISTINCT FROM identity THEN RAISE EXCEPTION 'S6ap shared retained identity';END IF;
   ELSE
    seen_identity:=seen_identity||jsonb_build_object(ord_key,jsonb_build_object('conditionalRepeat',is_repeat,'identity',identity));
   END IF;
  END LOOP;
  actual_counts[4]:=actual_counts[4]+1;
 END LOOP;
 FOR idx IN 1..9 LOOP
  IF s6ap_har_http_comparison_int(c,count_names[idx],0,50)<>actual_counts[idx] THEN RAISE EXCEPTION 'S6ap pair count partition';END IF;
 END LOOP;
 f:=(r-ARRAY['receiptId','workspaceId','projectId','configVersionId','catalogVersionId','source','sourceVersion','normalizerRevision','bindingRevision','sourceTrust','authorizesMetricPass','populationCoverageKnown','parsedAt','fileSha256','fileBytes','bindingSha256','declarationSha256','normalizedSha256'])||jsonb_build_object('schema','har-http-comparison-owner-file-v1');
 WITH RECURSIVE tree(value,depth) AS (
  SELECT f,1 UNION ALL SELECT x.value,t.depth+1 FROM tree t CROSS JOIN LATERAL (
   SELECT value FROM jsonb_each(CASE WHEN jsonb_typeof(t.value)='object' THEN t.value ELSE '{}'::jsonb END)
   UNION ALL SELECT value FROM jsonb_array_elements(CASE WHEN jsonb_typeof(t.value)='array' THEN t.value ELSE '[]'::jsonb END)
  ) x(value)
 )
 SELECT sum(CASE jsonb_typeof(t.value) WHEN 'object' THEN 2+(SELECT count(*) FROM jsonb_object_keys(t.value)) WHEN 'array' THEN 2 ELSE 1 END),max(t.depth) INTO tokens,depth_n FROM tree t;
 IF tokens>4000 OR depth_n>6 THEN RAISE EXCEPTION 'S6ap global typed structure cap';END IF;
 -- These are canonical projections of closed typed states, not proof of any
 -- original native bytes, literal validator equality, or URL/Location preimage.
 canonical_file:=s6ap_har_http_comparison_canonical(f,'file');canonical_manifest:=s6ap_har_http_comparison_canonical(f,'manifest');
 IF octet_length(canonical_file) NOT BETWEEN 1 AND 65536 OR octet_length(canonical_file) IS DISTINCT FROM (r->>'fileBytes')::int
 OR encode(sha256(convert_to(canonical_file,'UTF8')),'hex') IS DISTINCT FROM r->>'fileSha256' THEN RAISE EXCEPTION 'S6ap canonical masked projection digest';END IF;
 IF octet_length(canonical_manifest) NOT BETWEEN 1 AND 8192 OR octet_length(canonical_manifest) IS DISTINCT FROM (r->>'manifestFileBytes')::int
 OR encode(sha256(convert_to(canonical_manifest,'UTF8')),'hex') IS DISTINCT FROM r->>'manifestFileSha256' THEN RAISE EXCEPTION 'S6ap canonical manifest projection digest';END IF;
 IF r->>'bindingSha256' IS DISTINCT FROM s6ap_har_http_comparison_binding_digest(r)
 OR r->>'declarationSha256' IS DISTINCT FROM s6ap_har_http_comparison_declaration_digest(r,held,scope,no_secrets,ack)
 OR r->>'normalizedSha256' IS DISTINCT FROM s6ap_har_http_comparison_normalized_digest(r) THEN RAISE EXCEPTION 'S6ap immutable digest';END IF;
END $$;

CREATE FUNCTION s6ap_har_http_comparison_preview_proof(pr s3_har_http_comparison_preview) RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE origin_sha text;
BEGIN
 origin_sha:=s6ap_har_http_comparison_origin_sha(pr.workspace_id,pr.project_id,pr.config_version_id);
 IF origin_sha IS NULL OR pr.catalog_version IS DISTINCT FROM '2026-12-23-v1' OR pr.created_by IS NULL
 OR NOT EXISTS(SELECT 1 FROM s1_member WHERE (workspace_id,principal)=(pr.workspace_id,pr.created_by)) OR pr.created_at IS NULL OR pr.expires_at IS NULL OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.created_at>clock_timestamp() OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes'
 OR pr.file_sha256 IS DISTINCT FROM pr.receipt->>'fileSha256' OR pr.native_file_sha256 IS DISTINCT FROM pr.receipt->>'nativeFileSha256' OR pr.binding_sha256 IS DISTINCT FROM pr.receipt->>'bindingSha256' OR pr.declaration_sha256 IS DISTINCT FROM pr.receipt->>'declarationSha256'
 OR pr.preview_hash IS DISTINCT FROM s6ap_har_http_comparison_preview_digest(pr) THEN RAISE EXCEPTION 'S6ap preview envelope';END IF;
 PERFORM s6ap_har_http_comparison_validate(pr.receipt,pr.workspace_id,pr.project_id,pr.config_version_id,pr.catalog_version,pr.id,origin_sha,pr.created_at,pr.already_held_native_report,pr.authorized_project_scope,pr.no_personal_secrets_or_restricted_data,pr.acknowledge_unverified_and_no_coverage);
 RETURN true;
EXCEPTION WHEN SQLSTATE '55P03' OR SQLSTATE '57014' THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE';
END $$;

CREATE FUNCTION s6ap_har_http_comparison_import_proof(pr s3_har_http_comparison_preview,im s3_har_http_comparison_import) RETURNS boolean LANGUAGE plpgsql AS $$
BEGIN
 IF s6ap_har_http_comparison_preview_proof(pr) IS NOT TRUE OR ROW(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by)
 IS DISTINCT FROM ROW(pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)
 OR im.id IS NULL OR im.id=pr.id OR im.status IS DISTINCT FROM 'COMMITTED' OR im.confirm_import IS DISTINCT FROM true OR NOT coalesce(im.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false)
 OR im.created_at IS NULL OR NOT isfinite(im.created_at) OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at OR im.created_at>clock_timestamp() OR im.request_sha256 IS DISTINCT FROM s6ap_har_http_comparison_request_digest(im) THEN RAISE EXCEPTION 'S6ap import envelope';END IF;
 RETURN true;
EXCEPTION WHEN SQLSTATE '55P03' OR SQLSTATE '57014' THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE';
END $$;

CREATE FUNCTION s6ap_har_http_comparison_preview_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE current_cfg uuid;pr s3_har_http_comparison_preview%ROWTYPE;origin_sha text;item jsonb;obs jsonb;latest_report timestamptz;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 SELECT current_config_id INTO current_cfg FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id);
 IF NEW.config_version_id IS DISTINCT FROM current_cfg OR NEW.catalog_version IS DISTINCT FROM '2026-12-23-v1' THEN RAISE SQLSTATE 'P0811' USING MESSAGE='HAR_HTTP_COMPARISON_CONFIG_STALE';END IF;
 origin_sha:=s6ap_har_http_comparison_origin_sha(NEW.workspace_id,NEW.project_id,NEW.config_version_id);
 IF origin_sha IS NULL OR NEW.receipt->>'expectedOriginSha256' IS DISTINCT FROM origin_sha THEN RAISE SQLSTATE 'P0814' USING MESSAGE='INVALID_HAR_HTTP_COMPARISON_SCOPE';END IF;
 NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';
 -- Actual DB preview clock bounds both retained starts. A future-report rejection
 -- is reserved for an otherwise valid receipt, not a way to hide corrupt input.
 BEGIN
  IF octet_length(NEW.receipt::text)>1048576 OR jsonb_typeof(NEW.receipt->'pairs') IS DISTINCT FROM 'array' OR jsonb_array_length(NEW.receipt->'pairs') NOT BETWEEN 1 AND 50 THEN RAISE EXCEPTION 'S6ap pair shape';END IF;
  latest_report:=NEW.created_at;
  FOR item IN SELECT x.value FROM jsonb_array_elements(NEW.receipt->'pairs') x LOOP
   obs:=item->'observation';
   IF obs IS DISTINCT FROM 'null'::jsonb THEN
    latest_report:=greatest(latest_report,s6ap_har_http_comparison_native_time(obs,'firstStartedAt'),s6ap_har_http_comparison_native_time(obs,'secondStartedAt'));
   END IF;
  END LOOP;
  IF latest_report>NEW.created_at THEN
   IF s6ap_har_http_comparison_time(NEW.receipt,'parsedAt')>NEW.created_at
    OR NEW.file_sha256 IS DISTINCT FROM NEW.receipt->>'fileSha256' OR NEW.native_file_sha256 IS DISTINCT FROM NEW.receipt->>'nativeFileSha256'
    OR NEW.binding_sha256 IS DISTINCT FROM NEW.receipt->>'bindingSha256' OR NEW.declaration_sha256 IS DISTINCT FROM NEW.receipt->>'declarationSha256' THEN RAISE EXCEPTION 'S6ap future envelope';END IF;
   PERFORM s6ap_har_http_comparison_validate(NEW.receipt,NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,NEW.id,origin_sha,latest_report,NEW.already_held_native_report,NEW.authorized_project_scope,NEW.no_personal_secrets_or_restricted_data,NEW.acknowledge_unverified_and_no_coverage);
  END IF;
 EXCEPTION WHEN SQLSTATE '55P03' OR SQLSTATE '57014' THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE';END;
 IF latest_report>NEW.created_at THEN RAISE SQLSTATE 'P0822' USING MESSAGE='INVALID_HAR_HTTP_COMPARISON_REPORT';END IF;
 IF (SELECT count(*) FROM s3_har_http_comparison_preview WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id))>=100 THEN RAISE SQLSTATE 'P0812' USING MESSAGE='HAR_HTTP_COMPARISON_PREVIEW_LIMIT';END IF;
 IF (SELECT count(*) FROM s3_har_http_comparison_preview WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id) AND created_at>NEW.created_at-interval '1 hour')>=10 THEN RAISE SQLSTATE 'P0813' USING MESSAGE='HAR_HTTP_COMPARISON_PREVIEW_RATE_LIMIT';END IF;
 pr:=NEW;NEW.preview_hash:=s6ap_har_http_comparison_preview_digest(pr);pr:=NEW;
 PERFORM s6ap_har_http_comparison_preview_proof(pr);RETURN NEW;
END $$;

CREATE FUNCTION s6ap_har_http_comparison_import_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE pr s3_har_http_comparison_preview%ROWTYPE;current_cfg uuid;im s3_har_http_comparison_import%ROWTYPE;prior_im s3_har_http_comparison_import%ROWTYPE;origin_sha text;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 -- Repository first performs exact actor-scoped replay under this same lock. Insert trigger
 -- cannot return the existing row; direct duplicate keys are always prevented.
 SELECT * INTO prior_im FROM s3_har_http_comparison_import WHERE (workspace_id,project_id,created_by,idem_key)=(NEW.workspace_id,NEW.project_id,NEW.created_by,NEW.idem_key);
 IF FOUND THEN
  SELECT * INTO pr FROM s3_har_http_comparison_preview WHERE (workspace_id,project_id,id)=(prior_im.workspace_id,prior_im.project_id,prior_im.preview_id);
  IF NOT FOUND THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_HAR_HTTP_COMPARISON_SOURCE';END IF;
  PERFORM s6ap_har_http_comparison_import_proof(pr,prior_im);
  RAISE SQLSTATE 'P0820' USING MESSAGE='IDEMPOTENCY_CONFLICT';
 END IF;
 SELECT * INTO pr FROM s3_har_http_comparison_preview WHERE (workspace_id,project_id,id,created_by)=(NEW.workspace_id,NEW.project_id,NEW.preview_id,NEW.created_by);
 IF NOT FOUND THEN RAISE SQLSTATE 'P0821' USING MESSAGE='HAR_HTTP_COMPARISON_PREVIEW_NOT_FOUND';END IF;
 PERFORM s6ap_har_http_comparison_preview_proof(pr);
 IF NEW.preview_hash IS DISTINCT FROM pr.preview_hash THEN RAISE SQLSTATE 'P0815' USING MESSAGE='HAR_HTTP_COMPARISON_PREVIEW_MISMATCH';END IF;
 SELECT current_config_id INTO current_cfg FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id);
 origin_sha:=s6ap_har_http_comparison_origin_sha(pr.workspace_id,pr.project_id,pr.config_version_id);
 IF pr.config_version_id IS DISTINCT FROM current_cfg OR pr.catalog_version IS DISTINCT FROM '2026-12-23-v1' OR origin_sha IS NULL OR pr.receipt->>'expectedOriginSha256' IS DISTINCT FROM origin_sha THEN RAISE SQLSTATE 'P0811' USING MESSAGE='HAR_HTTP_COMPARISON_CONFIG_STALE';END IF;
 NEW.created_at:=clock_timestamp();
 IF pr.expires_at<=NEW.created_at THEN RAISE SQLSTATE 'P0816' USING MESSAGE='HAR_HTTP_COMPARISON_PREVIEW_EXPIRED';END IF;
 IF EXISTS(SELECT 1 FROM s3_har_http_comparison_import WHERE (workspace_id,project_id,preview_id)=(NEW.workspace_id,NEW.project_id,NEW.preview_id)) THEN RAISE SQLSTATE 'P0817' USING MESSAGE='HAR_HTTP_COMPARISON_PREVIEW_USED';END IF;
 IF EXISTS(SELECT 1 FROM s3_har_http_comparison_import WHERE (workspace_id,project_id,config_version_id,catalog_version)=(pr.workspace_id,pr.project_id,pr.config_version_id,pr.catalog_version) AND (file_sha256=pr.file_sha256 OR native_file_sha256=pr.native_file_sha256)) THEN RAISE SQLSTATE 'P0818' USING MESSAGE='HAR_HTTP_COMPARISON_DUPLICATE_REPORT';END IF;
 IF (SELECT count(*) FROM s3_har_http_comparison_import WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id))>=100 THEN RAISE SQLSTATE 'P0819' USING MESSAGE='HAR_HTTP_COMPARISON_IMPORT_LIMIT';END IF;
 im:=NEW;NEW.request_sha256:=s6ap_har_http_comparison_request_digest(im);im:=NEW;
 PERFORM s6ap_har_http_comparison_import_proof(pr,im);RETURN NEW;
END $$;

CREATE TRIGGER s6ap_har_http_comparison_preview_insert BEFORE INSERT ON s3_har_http_comparison_preview FOR EACH ROW EXECUTE FUNCTION s6ap_har_http_comparison_preview_guard();
CREATE TRIGGER s6ap_har_http_comparison_import_insert BEFORE INSERT ON s3_har_http_comparison_import FOR EACH ROW EXECUTE FUNCTION s6ap_har_http_comparison_import_guard();
CREATE TRIGGER s6ap_har_http_comparison_preview_immutable BEFORE UPDATE OR DELETE ON s3_har_http_comparison_preview FOR EACH ROW EXECUTE FUNCTION s2_immutable();
CREATE TRIGGER s6ap_har_http_comparison_import_immutable BEFORE UPDATE OR DELETE ON s3_har_http_comparison_import FOR EACH ROW EXECUTE FUNCTION s2_immutable();
CREATE TRIGGER s6ap_har_http_comparison_preview_no_truncate BEFORE TRUNCATE ON s3_har_http_comparison_preview FOR EACH STATEMENT EXECUTE FUNCTION s2_immutable();
CREATE TRIGGER s6ap_har_http_comparison_import_no_truncate BEFORE TRUNCATE ON s3_har_http_comparison_import FOR EACH STATEMENT EXECUTE FUNCTION s2_immutable();





REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_token(text) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_scalar(jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_nested_tokens(jsonb,text) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_binding_digest(jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_declaration_digest(jsonb,boolean,boolean,boolean,boolean) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_normalized_digest(jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_preview_digest(s3_har_http_comparison_preview) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_request_digest(s3_har_http_comparison_import) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_origin_sha(uuid,uuid,uuid) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_int(jsonb,text,bigint,bigint) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_time(jsonb,text) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_native_time(jsonb,text) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_canonical(jsonb,text) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_validate(jsonb,uuid,uuid,uuid,text,uuid,text,timestamptz,boolean,boolean,boolean,boolean) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_preview_proof(s3_har_http_comparison_preview) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_import_proof(s3_har_http_comparison_preview,s3_har_http_comparison_import) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_preview_guard() FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ap_har_http_comparison_import_guard() FROM PUBLIC;
