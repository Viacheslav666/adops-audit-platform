-- SYNTHETIC TEST FIXTURE ONLY. Disposable local CI PostgreSQL, exact guarded V015 lifecycle.
-- No provider requests, no trigger bypass, no role grants; only fixture-named local project.
\set ON_ERROR_STOP on
BEGIN;
SELECT set_config('adops.workspace_id', :'workspace', true) AS w,
 set_config('adops.openseo_enabled','on',true) AS g,
 set_config('adops.openseo_binding_sha256',repeat('a',64),true) AS b,
 set_config('adops.v083_fixture_project',:'project',true) AS p,
 set_config('adops.v083_fixture_config',:'config',true) AS c,
 set_config('adops.v083_fixture_owner',:'owner',true) AS o,
 set_config('adops.v083_fixture_import',:'import_id',true) AS i,
 set_config('adops.v083_fixture_token',:'fixture_token',true) AS t,
 set_config('adops.v083_fixture_variant',:'fixture_variant',true) AS v \gset
DO $fixture$
DECLARE w uuid:=current_setting('adops.workspace_id')::uuid;p uuid:=current_setting('adops.v083_fixture_project')::uuid;c uuid:=current_setting('adops.v083_fixture_config')::uuid;
 actor text:=current_setting('adops.v083_fixture_owner');variant text:=current_setting('adops.v083_fixture_variant');i uuid:=current_setting('adops.v083_fixture_import')::uuid;conn uuid:=gen_random_uuid();binding text:=repeat('a',64);
 provider_project text:='fixture-project';provider_audit text:='fixture-audit-'||i::text;
 endpoints text[]:=ARRAY['LIST','PAGES','ISSUES','RECHECK'];row_total int;idx int:=0; ep text;tool text;tool_wire text;pg int;ri uuid;request_sha text;raw_sha text;raw_body text;body_bytes int;captured timestamptz;
 fetched text;completed text;started text;completed_at timestamptz;metadata_raw jsonb;payload jsonb;raw_pages jsonb:='[]';pages jsonb:='[]';sources jsonb:='[]';receipt jsonb;url0 text;id0 text;r record;
BEGIN
 IF variant NOT IN ('fresh','stale','dense') OR current_setting('adops.v083_fixture_token')<>'V083_LOCAL_SYNTHETIC_ONLY' OR NOT EXISTS(
  SELECT 1 FROM s1_project a JOIN s1_config b ON (b.workspace_id,b.project_id,b.id)=(a.workspace_id,a.id,a.current_config_id)
  WHERE (a.workspace_id,a.id,a.current_config_id)=(w,p,c) AND a.name LIKE 'V083 Synthetic Fixture%' AND b.payload->>'siteUrl'='https://example.com/'
 ) THEN RAISE EXCEPTION 'V083 fixture scope refused';END IF;
 row_total:=CASE variant WHEN 'dense' THEN 55 ELSE 11 END;
 completed_at:=date_trunc('second',clock_timestamp())-CASE variant WHEN 'stale' THEN interval '40 days' ELSE interval '1 hour' END;
 completed:=to_char(completed_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"');
 started:=to_char((completed_at-interval '12 minutes') AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"');
 metadata_raw:=jsonb_build_object('id',provider_audit,'startUrl','https://example.com/','status','completed','trigger','manual','scheduledFor',NULL,
    'startedAt',started,'completedAt',completed,'pagesCrawled',row_total,'pagesTotal',row_total,'ranLighthouse',false,'renderedJavaScript',true);
 -- Preserve the exact sparse original order (including one ineligible duplicate).
 -- The dense variant has 55 distinct qualifying rows; the first 50 GSC ordinals
 -- map to OpenSEO ordinals 55..6. The actual original receipt is guarded below.
 FOR r IN
   SELECT * FROM (VALUES (1,'both',200,'ok'),(2,'dup',200,'ok'),(3,'case',200,'ok'),
       (4,'one',200,'ok'),(5,'dup',404,'error'),(6,'positive',200,'ok'),
       (7,'blank',200,'ok'),(8,'imp-only',200,'ok'),(9,'high',200,'ok'),
       (10,'failed',404,'error'),(11,'minus',200,'ok')) x(n,suffix,http,fetch_class)
   WHERE variant<>'dense'
   UNION ALL SELECT n,'dense-'||lpad((56-n)::text,3,'0'),200,'ok'
   FROM generate_series(1,55) n WHERE variant='dense'
   ORDER BY n
 LOOP
   url0:='https://example.com/n12/'||r.suffix;id0:='v083-row-'||r.n;
   raw_pages:=raw_pages||jsonb_build_array(jsonb_build_object('id',id0,'url',url0,'statusCode',r.http,'redirectUrl',NULL,'title','local title','metaDescription','local description',
    'h1Count',1,'wordCount',300,'imagesTotal',0,'imagesMissingAlt',0,'fetchClass',r.fetch_class,'responseTimeMs',20,'isIndexable',true,
    'crawlDepth',1,'inSitemap',true,'internalLinkCount',2,'missingTitle',false));
   pages:=pages||jsonb_build_array(jsonb_build_object('idSha256',encode(sha256(convert_to(id0,'UTF8')),'hex'),'urlSha256',encode(sha256(convert_to(url0,'UTF8')),'hex'),
    'sameDomain',true,'statusCode',r.http,'fetchClass',upper(r.fetch_class),'indexable',true,'crawlDepth',1,'inSitemap',true,'wordCount',300,'h1Count',1,
    'imagesTotal',0,'imagesMissingAlt',0,'internalLinks',2,'responseTimeMs',20,'missingTitle',false,'hasTitle',true,'hasMetaDescription',true));
 END LOOP;
 INSERT INTO s3_openseo_import(workspace_id,project_id,id,connector_id,binding_sha256,config_version_id,provider_project_id,expected_domain,provider_audit_id,source_version,created_by,idem_key,request_sha256,status,attempt)
 VALUES(w,p,i,conn,binding,c,provider_project,'example.com',provider_audit,'v0.1.37',actor,gen_random_uuid()::text,binding,'QUEUED',0);
 UPDATE s3_openseo_import SET status='RUNNING' WHERE (workspace_id,project_id,id)=(w,p,i);
 FOREACH ep IN ARRAY endpoints LOOP
  idx:=idx+1;ri:=gen_random_uuid();
  tool:=CASE ep WHEN 'PAGES' THEN 'GET_AUDIT_PAGES' WHEN 'ISSUES' THEN 'GET_AUDIT_ISSUES' ELSE 'LIST_SITE_AUDITS' END;
  tool_wire:=lower(tool);pg:=CASE ep WHEN 'PAGES' THEN 1 WHEN 'ISSUES' THEN 1 ELSE NULL END;
  request_sha:=encode(sha256(convert_to('{"jsonrpc":"2.0","id":'||idx||',"method":"tools/call","params":{"name":"'||tool_wire||'","arguments":{"projectId":"'||provider_project||'"'||CASE WHEN pg IS NULL THEN '' ELSE ',"auditId":"'||provider_audit||'","page":'||pg||',"limit":100'||CASE WHEN ep='PAGES' THEN ',"sort":"url","order":"asc"' ELSE '' END END||'}}}','UTF8')),'hex');
  payload:=(CASE ep WHEN 'PAGES' THEN jsonb_build_object('pages',raw_pages,'total',row_total,'page',pg)
                    WHEN 'ISSUES' THEN jsonb_build_object('summary','[]'::jsonb,'issues','[]'::jsonb,'total',0,'page',pg)
                    ELSE jsonb_build_object('audits',jsonb_build_array(metadata_raw)) END)
                    ||jsonb_build_object('meta',jsonb_build_object('projectId',provider_project,'url','https://dashboard.invalid/p/'||provider_project||'/audit'||CASE WHEN pg IS NULL THEN '' ELSE '?auditId='||provider_audit END));
  raw_body:=jsonb_build_object('jsonrpc','2.0','id',idx,'result',jsonb_build_object('content',jsonb_build_array(jsonb_build_object('type','text','text','local fixture only')),'structuredContent',payload))::text;
  body_bytes:=octet_length(convert_to(raw_body,'UTF8'));raw_sha:=encode(sha256(convert_to(raw_body,'UTF8')),'hex');
  INSERT INTO s3_openseo_intent(workspace_id,project_id,import_id,id,attempt,sequence,endpoint,tool,page,connector_id,binding_sha256,request_sha256,method,reserved_body_bytes,timeout_ms,deadline_at)
  VALUES(w,p,i,ri,1,idx,ep,tool,pg,conn,binding,request_sha,'POST',1048576,10000,clock_timestamp()+interval '10 seconds');
  captured:=clock_timestamp();
  INSERT INTO s3_openseo_response(workspace_id,project_id,import_id,intent_id,outcome,raw_response_sha256,raw_response_bytes,observed_at)
  VALUES(w,p,i,ri,'COMPLETE',raw_sha,body_bytes,captured);
  fetched:=to_char(captured AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"');
  sources:=sources||jsonb_build_array(jsonb_build_object('phase',ep,'tool',tool,'ordinal',idx,'requestSha256',request_sha,'rawResponseSha256',raw_sha,'rawResponseBytes',body_bytes,'fetchedAt',fetched));
 END LOOP;
 receipt:=jsonb_build_object('workspaceId',w,'projectId',p,'connectorId',conn,'runId',i,'sourceVersion','v0.1.37','revision','openseo-stored-audit-v1','providerProjectId',provider_project,'providerAuditId',provider_audit,
  'metadata',jsonb_build_object('auditId',provider_audit,'startUrlSha256',encode(sha256(convert_to('https://example.com/','UTF8')),'hex'),'status','COMPLETED','trigger','manual','scheduledFor',NULL,'startedAt',started,'completedAt',completed,'pagesCrawled',row_total,'pagesTotal',row_total,'ranLighthouse',false,'renderedJavaScript',true),
  'auditCoverage','COMPLETED_SITE_COVERAGE_UNKNOWN','crawlStopTypes','[]'::jsonb,
  'pagesCoverage',jsonb_build_object('state','COMPLETE_RETAINED','total',row_total,'returned',row_total),'pages',pages,
  'issuesCoverage',jsonb_build_object('state','COMPLETE_RETAINED','total',0,'returned',0),'summary','[]'::jsonb,'issues','[]'::jsonb,'sources',sources);
 INSERT INTO s3_openseo_result(workspace_id,project_id,import_id,attempt,connector_id,binding_sha256,receipt,normalized_sha256,authorizes_metric_pass)
 VALUES(w,p,i,1,conn,binding,receipt,binding,false);
 UPDATE s3_openseo_import SET status='COMPLETED' WHERE (workspace_id,project_id,id)=(w,p,i);
END $fixture$;
-- Deferred original V015 proof fires before completion.
COMMIT;
\echo :import_id
