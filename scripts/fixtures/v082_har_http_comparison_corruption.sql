-- NEGATIVE INTEGRITY TEST ONLY; guarded exact disposable workspace/project/import.
\set ON_ERROR_STOP on
BEGIN;
SELECT set_config('adops.workspace_id', :'workspace', true) AS w,
 set_config('adops.v082_fixture_project',:'project',true) AS p,
 set_config('adops.v082_fixture_import',:'import_id',true) AS i,
 set_config('adops.v082_fixture_config',:'config',true) AS c,
 set_config('adops.v082_fixture_owner',:'owner',true) AS a,
 set_config('adops.v082_fixture_file_sha',:'file_sha',true) AS f,
 set_config('adops.v082_fixture_token',:'fixture_token',true) AS t,
 set_config('adops.v082_fixture_mode',:'fixture_mode',true) AS m \gset
DO $fixture$
DECLARE w uuid:=current_setting('adops.workspace_id')::uuid;p uuid:=current_setting('adops.v082_fixture_project')::uuid;i uuid:=current_setting('adops.v082_fixture_import')::uuid;
 c uuid:=current_setting('adops.v082_fixture_config')::uuid;a text:=current_setting('adops.v082_fixture_owner');mode text:=current_setting('adops.v082_fixture_mode');f text:=current_setting('adops.v082_fixture_file_sha');n int;
BEGIN
 IF mode NOT IN ('corrupt','restore') OR current_setting('adops.v082_fixture_token')<>'V082_LOCAL_SYNTHETIC_ONLY' OR a<>'fixture-owner' OR f!~'^[0-9a-f]{64}$' OR NOT EXISTS(
  SELECT 1 FROM s1_project x JOIN s3_har_http_comparison_import b ON (b.workspace_id,b.project_id)=(x.workspace_id,x.id)
  JOIN s3_har_http_comparison_preview pr ON (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.file_sha256)=(w,p,b.preview_id,c,b.file_sha256)
  WHERE (x.workspace_id,x.id,b.id,b.config_version_id)=(w,p,i,c) AND x.name LIKE 'V082 Synthetic Fixture%'
    AND b.created_by=a AND pr.created_by=a AND b.file_sha256=f
    AND pr.receipt->>'expectedOriginSha256'=encode(sha256(convert_to('https://example.com','UTF8')),'hex')
    AND pr.receipt->'counts'->>'retainedPairCount'='4' AND pr.receipt->'counts'->>'unavailablePairCount'='6'
 ) THEN RAISE EXCEPTION 'V082 fixture scope refused';END IF;
 ALTER TABLE s3_har_http_comparison_import DISABLE TRIGGER s6ap_har_http_comparison_import_immutable;
 UPDATE s3_har_http_comparison_import AS b SET request_sha256=CASE mode WHEN 'corrupt' THEN repeat('f',64)
   ELSE s6ap_har_http_comparison_request_digest(b) END
 WHERE (workspace_id,project_id,id,config_version_id,file_sha256)=(w,p,i,c,f);
 GET DIAGNOSTICS n=ROW_COUNT;IF n<>1 THEN RAISE EXCEPTION 'V082 fixture source not found';END IF;
 ALTER TABLE s3_har_http_comparison_import ENABLE TRIGGER s6ap_har_http_comparison_import_immutable;
END $fixture$;
COMMIT;
