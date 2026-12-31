-- SYNTHETIC TEST FIXTURE ONLY. V011 normal lifecycle through original guards.
-- No calls to CrawlSEO/provider/target, no trigger bypass, no fabricated normalized hash.
\set ON_ERROR_STOP on
BEGIN;
SELECT set_config('adops.workspace_id', :'workspace', true) AS w,
 set_config('adops.crawlseo_enabled','on',true) AS g,
 set_config('adops.crawlseo_binding_sha256',repeat('a',64),true) AS b,
 set_config('adops.v078_fixture_project',:'project',true) AS p,
 set_config('adops.v078_fixture_config',:'config',true) AS c,
 set_config('adops.v078_fixture_owner',:'owner',true) AS o,
 set_config('adops.v078_fixture_import',:'import_id',true) AS i,
 set_config('adops.v078_fixture_token',:'fixture_token',true) AS t,
 set_config('adops.v078_fixture_raw',:'fixture_raw',true) AS raw \gset
DO $fixture$
DECLARE w uuid:=current_setting('adops.workspace_id')::uuid;p uuid:=current_setting('adops.v078_fixture_project')::uuid;c uuid:=current_setting('adops.v078_fixture_config')::uuid;
 actor text:=current_setting('adops.v078_fixture_owner');i uuid:=current_setting('adops.v078_fixture_import')::uuid;
 conn uuid:=gen_random_uuid();intent uuid:=gen_random_uuid();binding text:=repeat('a',64);raw_bytes bytea:=decode(current_setting('adops.v078_fixture_raw'),'base64');
 raw jsonb:=convert_from(raw_bytes,'UTF8')::jsonb;site_id0 text:=raw#>>'{site,id}';crawl_id0 text:=raw#>>'{crawl,id}';
 started timestamptz:=(raw#>>'{crawl,startedAt}')::timestamptz;finished timestamptz:=(raw#>>'{crawl,finishedAt}')::timestamptz;
 fetched timestamptz;issuer_hash text;rows0 jsonb;coverage0 text;total0 bigint:=(raw->>'total')::bigint;counts jsonb:=raw->'bySeverity';
BEGIN
 IF current_setting('adops.v078_fixture_token')<>'V078_LOCAL_SYNTHETIC_ONLY' OR site_id0<>'synthetic-v078-private-site' OR crawl_id0<>'synthetic-v078-private-'||i::text
 OR raw#>>'{site,domain}'<>'example.com' OR raw#>>'{crawl,status}'<>'COMPLETED' OR NOT EXISTS(
  SELECT 1 FROM s1_project a JOIN s1_config b ON (b.workspace_id,b.project_id,b.id)=(a.workspace_id,a.id,a.current_config_id)
  WHERE (a.workspace_id,a.id,a.current_config_id)=(w,p,c) AND a.name LIKE 'V078 Synthetic Fixture%' AND b.payload->>'siteUrl'='https://example.com/'
 ) THEN RAISE EXCEPTION 'V078 fixture scope refused';END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements(raw->'issues') e WHERE e->>'url' NOT LIKE 'https://example.com/synthetic-v078-private-%')
 THEN RAISE EXCEPTION 'V078 nonfixture issue refused';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('severity',e->>'severity','type',e->>'type','urlSha256',encode(sha256(convert_to(e->>'url','UTF8')),'hex'),'sameDomain',true) ORDER BY ord),'[]'::jsonb)
 INTO rows0 FROM jsonb_array_elements(raw->'issues') WITH ORDINALITY AS item(e,ord);
 coverage0:=CASE WHEN jsonb_array_length(rows0)<>least(500,total0) OR EXISTS(SELECT 1 FROM jsonb_array_elements(rows0) e GROUP BY e->>'severity' HAVING count(*)>(counts->>(e->>'severity'))::bigint)
                 THEN 'PARTIAL_INCONSISTENT_COUNTS' WHEN total0>jsonb_array_length(rows0) THEN 'PARTIAL_LIMIT' ELSE 'COMPLETE_VISIBLE_ISSUE_LIST' END;
 INSERT INTO s3_crawlseo_import(workspace_id,project_id,id,connector_id,binding_sha256,config_version_id,site_id,expected_domain,crawl_id,source_version,requested_limit,created_by,idem_key,request_sha256,status,attempt)
 VALUES(w,p,i,conn,binding,c,site_id0,'example.com',crawl_id0,'v0.4.0',500,actor,gen_random_uuid()::text,binding,'QUEUED',0);
 UPDATE s3_crawlseo_import SET status='RUNNING' WHERE (workspace_id,project_id,id)=(w,p,i);
 SELECT request_sha256 INTO STRICT issuer_hash FROM s3_crawlseo_import WHERE (workspace_id,project_id,id)=(w,p,i);
 INSERT INTO s3_crawlseo_intent(workspace_id,project_id,import_id,id,attempt,connector_id,binding_sha256,request_sha256,method,endpoint_path,requested_limit)
 VALUES(w,p,i,intent,1,conn,binding,issuer_hash,'GET','/api/v1/sites/'||site_id0||'/crawls/'||crawl_id0||'/issues?limit=500',500);
 fetched:=clock_timestamp();
 INSERT INTO s3_crawlseo_result(workspace_id,project_id,import_id,intent_id,attempt,connector_id,binding_sha256,site_id,crawl_id,source_version,normalizer_revision,
 fetched_at,crawl_started_at,crawl_finished_at,pages_found,provider_issues_found,health_score,visible_total,by_severity,noindex_pages,noindex_warning,requested_limit,coverage,issues,raw_response_sha256,raw_response_bytes,normalized_sha256,authorizes_metric_pass)
 VALUES(w,p,i,intent,1,conn,binding,site_id0,crawl_id0,'v0.4.0','crawlseo-issues-v1',fetched,started,finished,(raw#>>'{crawl,pagesFound}')::bigint,
 (raw#>>'{crawl,issuesFound}')::bigint,(raw#>>'{crawl,healthScore}')::int,total0,counts,(raw->>'noindexPages')::bigint,nullif(raw->'noindexWarning','null'::jsonb),500,coverage0,
 rows0,encode(sha256(raw_bytes),'hex'),octet_length(raw_bytes),binding,false);
 UPDATE s3_crawlseo_import SET status='COMPLETED' WHERE (workspace_id,project_id,id)=(w,p,i);
END $fixture$;
-- Deferred V011 atomicity validates original terminal import and completed event.
COMMIT;
\echo :import_id
