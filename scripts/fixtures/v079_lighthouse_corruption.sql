-- NEGATIVE INTEGRITY TEST ONLY; guarded exact disposable workspace/project/import.
\set ON_ERROR_STOP on
BEGIN;
SELECT set_config('adops.workspace_id', :'workspace', true) AS w,
 set_config('adops.v079_fixture_project',:'project',true) AS p,
 set_config('adops.v079_fixture_import',:'import_id',true) AS i,
 set_config('adops.v079_fixture_config',:'config',true) AS c,
 set_config('adops.v079_fixture_owner',:'owner',true) AS a,
 set_config('adops.v079_fixture_token',:'fixture_token',true) AS t,
 set_config('adops.v079_fixture_mode',:'fixture_mode',true) AS m \gset
DO $fixture$
DECLARE w uuid:=current_setting('adops.workspace_id')::uuid;p uuid:=current_setting('adops.v079_fixture_project')::uuid;i uuid:=current_setting('adops.v079_fixture_import')::uuid;
 c uuid:=current_setting('adops.v079_fixture_config')::uuid;a text:=current_setting('adops.v079_fixture_owner');mode text:=current_setting('adops.v079_fixture_mode');n int;
BEGIN
 IF mode NOT IN ('corrupt','restore') OR current_setting('adops.v079_fixture_token')<>'V079_LOCAL_SYNTHETIC_ONLY' OR a<>'fixture-owner' OR NOT EXISTS(
  SELECT 1 FROM s1_project x JOIN s3_lighthouse_report_import b ON (b.workspace_id,b.project_id)=(x.workspace_id,x.id)
  JOIN s3_lighthouse_report_preview pr ON (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.raw_file_sha256)=(w,p,b.preview_id,c,b.raw_file_sha256)
  WHERE (x.workspace_id,x.id,b.id,b.config_version_id)=(w,p,i,c) AND x.name LIKE 'V079 Synthetic Fixture%'
    AND b.created_by=a AND pr.created_by=a AND pr.expected_domain='example.com'
    AND pr.receipt->>'declaredOrigin'='PSI_NATIVE_LHR_EXPORT'
    AND pr.receipt->>'pageUrlSha256'=encode(sha256(convert_to('https://example.com/synthetic-v079-private-zero','UTF8')),'hex')
 ) THEN RAISE EXCEPTION 'V079 fixture scope refused';END IF;
 ALTER TABLE s3_lighthouse_report_import DISABLE TRIGGER s3l_lighthouse_import_immutable;
 UPDATE s3_lighthouse_report_import AS b SET request_sha256=CASE mode WHEN 'corrupt' THEN repeat('f',64)
   ELSE encode(sha256(s3l_lighthouse_token('lighthouse-owner-report-confirm-v1')||s3l_lighthouse_token(b.workspace_id::text)||s3l_lighthouse_token(b.project_id::text)||s3l_lighthouse_token(b.created_by)||s3l_lighthouse_token(b.preview_id::text)||s3l_lighthouse_token(b.preview_hash)||s3l_lighthouse_token('true')),'hex') END
 WHERE (workspace_id,project_id,id,config_version_id)=(w,p,i,c);
 GET DIAGNOSTICS n=ROW_COUNT;IF n<>1 THEN RAISE EXCEPTION 'V079 fixture source not found';END IF;
 ALTER TABLE s3_lighthouse_report_import ENABLE TRIGGER s3l_lighthouse_import_immutable;
END $fixture$;
COMMIT;
