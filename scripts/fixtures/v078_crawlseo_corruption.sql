-- NEGATIVE INTEGRITY TEST ONLY; disposable fixture DB and exact guarded test row.
-- Normal V011 lifecycle fixture above does not disable guards.
\set ON_ERROR_STOP on
BEGIN;
SELECT set_config('adops.workspace_id', :'workspace', true) AS w,
 set_config('adops.v078_fixture_project',:'project',true) AS p,
 set_config('adops.v078_fixture_import',:'import_id',true) AS i,
 set_config('adops.v078_fixture_token',:'fixture_token',true) AS t,
 set_config('adops.v078_fixture_mode',:'fixture_mode',true) AS m \gset
DO $fixture$
DECLARE w uuid:=current_setting('adops.workspace_id')::uuid;p uuid:=current_setting('adops.v078_fixture_project')::uuid;i uuid:=current_setting('adops.v078_fixture_import')::uuid;
 mode text:=current_setting('adops.v078_fixture_mode');n int;
BEGIN
 IF mode NOT IN ('corrupt','restore') OR current_setting('adops.v078_fixture_token')<>'V078_LOCAL_SYNTHETIC_ONLY' OR NOT EXISTS(
  SELECT 1 FROM s1_project a JOIN s3_crawlseo_import b ON (b.workspace_id,b.project_id)=(a.workspace_id,a.id)
  WHERE (a.workspace_id,a.id,b.id)=(w,p,i) AND a.name LIKE 'V078 Synthetic Fixture%' AND b.site_id='synthetic-v078-private-site'
    AND b.crawl_id='synthetic-v078-private-'||i::text AND b.status='COMPLETED'
 ) THEN RAISE EXCEPTION 'V078 fixture scope refused';END IF;
 ALTER TABLE s3_crawlseo_result DISABLE TRIGGER s3_immutable;
 UPDATE s3_crawlseo_result AS r SET normalized_sha256=CASE mode WHEN 'corrupt' THEN repeat('f',64)
   ELSE encode(sha256(convert_to(s3_crawlseo_normalized(r)::text,'UTF8')),'hex') END
 WHERE (workspace_id,project_id,import_id)=(w,p,i);
 GET DIAGNOSTICS n=ROW_COUNT;IF n<>1 THEN RAISE EXCEPTION 'V078 fixture source not found';END IF;
 ALTER TABLE s3_crawlseo_result ENABLE TRIGGER s3_immutable;
END $fixture$;
COMMIT;
