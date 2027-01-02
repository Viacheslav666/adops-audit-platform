-- NEGATIVE INTEGRITY TEST ONLY; guarded exact disposable V084 workspace/project/import. Project prefix also permits unchanged V083 OpenSEO synthetic lifecycle helper.
\set ON_ERROR_STOP on
BEGIN;
SELECT set_config('adops.workspace_id', :'workspace', true) AS w,
 set_config('adops.v084_fixture_project',:'project',true) AS p,
 set_config('adops.v084_fixture_import',:'import_id',true) AS i,
 set_config('adops.v084_fixture_config',:'config',true) AS c,
 set_config('adops.v084_fixture_owner',:'owner',true) AS a,
 set_config('adops.v084_fixture_token',:'fixture_token',true) AS t,
 set_config('adops.v084_fixture_mode',:'fixture_mode',true) AS m \gset
DO $fixture$
DECLARE w uuid:=current_setting('adops.workspace_id')::uuid;p uuid:=current_setting('adops.v084_fixture_project')::uuid;i uuid:=current_setting('adops.v084_fixture_import')::uuid;
 c uuid:=current_setting('adops.v084_fixture_config')::uuid;a text:=current_setting('adops.v084_fixture_owner');mode text:=current_setting('adops.v084_fixture_mode');n int;
BEGIN
 IF mode NOT IN ('corrupt','restore') OR current_setting('adops.v084_fixture_token')<>'V084_LOCAL_SYNTHETIC_ONLY' OR a<>'fixture-owner' OR NOT EXISTS(
  SELECT 1 FROM s1_project x JOIN s3o_serp_advanced_import b ON (b.workspace_id,b.project_id)=(x.workspace_id,x.id)
  JOIN s3o_serp_advanced_preview pr ON (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.file_sha256)=(w,p,b.preview_id,c,b.file_sha256)
  WHERE (x.workspace_id,x.id,b.id,b.config_version_id)=(w,p,i,c) AND x.name LIKE 'V083 Synthetic Fixture V084%'
    AND b.created_by=a AND pr.created_by=a
    AND pr.receipt->>'expectedOriginSha256'=encode(sha256(convert_to('https://example.com','UTF8')),'hex')
    AND pr.receipt->>'querySha256'=encode(sha256(convert_to('synthetic-v075-query-v084-browser','UTF8')),'hex')
 ) THEN RAISE EXCEPTION 'V084 fixture scope refused';END IF;
 ALTER TABLE s3o_serp_advanced_import DISABLE TRIGGER s3o_serp_advanced_import_immutable;
 UPDATE s3o_serp_advanced_import AS b SET request_sha256=CASE mode WHEN 'corrupt' THEN repeat('f',64)
   ELSE s3o_serp_advanced_request_digest(b) END
 WHERE (workspace_id,project_id,id,config_version_id)=(w,p,i,c);
 GET DIAGNOSTICS n=ROW_COUNT;IF n<>1 THEN RAISE EXCEPTION 'V084 fixture source not found';END IF;
 ALTER TABLE s3o_serp_advanced_import ENABLE TRIGGER s3o_serp_advanced_import_immutable;
END $fixture$;
COMMIT;
