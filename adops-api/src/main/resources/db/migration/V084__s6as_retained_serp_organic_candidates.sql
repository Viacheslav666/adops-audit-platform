-- V084 S6as: retained organic candidate set from exact immutable V045 source.

ALTER TABLE s6_stored_plan DROP CONSTRAINT s6_stored_plan_graph_policies_check;

ALTER TABLE s6_stored_plan ADD CONSTRAINT s6_stored_plan_graph_policies_check CHECK(jsonb_typeof(graph_policies)='array' AND jsonb_array_length(graph_policies)<=CASE WHEN evaluator_revision IN ('stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') THEN 5 ELSE 3 END);

ALTER TABLE s6_stored_plan DROP CONSTRAINT s6_stored_plan_evaluator_revision_check;

ALTER TABLE s6_stored_plan ADD CONSTRAINT s6_stored_plan_evaluator_revision_check CHECK(evaluator_revision IN ('stored-import-evaluator-v1','stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND (evaluator_revision IN ('stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR graph_policies='[]'::jsonb));

ALTER TABLE s6_stored_plan DROP CONSTRAINT s6_stored_plan_joint_revision_check;

ALTER TABLE s6_stored_plan ADD CONSTRAINT s6_stored_plan_joint_revision_check CHECK((evaluator_revision='stored-import-evaluator-v7' OR (evaluator_revision IN ('stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND rule_ids ?| ARRAY['N-05','F-08']))=(joint_policies IS NOT NULL));

ALTER TABLE s6_stored_plan DROP CONSTRAINT s6l_elmo_policy_revision;

ALTER TABLE s6_stored_plan ADD CONSTRAINT s6l_elmo_policy_revision CHECK((evaluator_revision='stored-import-evaluator-v10' OR (evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND rule_ids ? 'F-17'))=(elmo_leader_policy IS NOT NULL));

ALTER TABLE s6_stored_evidence DROP CONSTRAINT s6_stored_evidence_kind_check;

ALTER TABLE s6_stored_evidence ADD CONSTRAINT s6_stored_evidence_kind_check CHECK(kind IN ('SERP_N08_ORGANIC_ROW','N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q','LIGHTHOUSE_REPORT_META','CRAWLSEO_COMPLETION','GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW','GSC_AI_PAGE_ROW','PAGE','ISSUE','SUMMARY','CRAWL','OBSERVATION','QUERY','LANDING','EDGE','QUERY_PAGE_DAY','LIGHTHOUSE_RESOURCE','LIGHTHOUSE_AUDIT','GA4_AI_REFERRAL_ROW','BROWSER_PROFILE','SERP_ROW','SERP_FEATURE_BLOCK','LIGHTHOUSE_DELIVERY_ROW','HAR_IMAGE_RESPONSE_ROW','CANONRY_TRAFFIC_ROW','ELMO_AGENT_READINESS_ROW','ELMO_ARTICLE_PASSAGE_ROW','HAR_VIDEO_RESPONSE_ROW','ELMO_AUDIT_MANIFEST_ROW','CANONRY_AGENT_EVENT_ROW','SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS','HAR_HTTP_COMPARISON_PAIR','GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW') AND (kind<>'CRAWLSEO_COMPLETION' OR (source='CRAWLSEO' AND ordinal IS NULL)) AND (kind<>'GSC_F09_PAGE_ROW' OR (source='GSC_PAGE_CSV' AND ordinal IS NOT NULL)) AND (kind<>'OPENSEO_F09_PAGE_ROW' OR (source='OPENSEO' AND ordinal IS NOT NULL)) AND (kind<>'GSC_AI_PAGE_ROW' OR (source='GSC_PAGE_CSV' AND ordinal IS NOT NULL)) AND (kind<>'EDGE' OR source='CANONRY_GRAPH') AND ((kind IN ('QUERY_PAGE_DAY','N09_GSC_SEED','N09_GSC_QUERY'))=(source='GSC_QUERY_PAGE_DAY_CSV')) AND (source<>'GSC_QUERY_PAGE_DAY_CSV' OR ordinal IS NOT NULL) AND ((kind IN ('LIGHTHOUSE_RESOURCE','LIGHTHOUSE_AUDIT','LIGHTHOUSE_REPORT_META'))=(source='LIGHTHOUSE_REPORT')) AND (source<>'LIGHTHOUSE_REPORT' OR ((kind='LIGHTHOUSE_REPORT_META')=(ordinal IS NULL))) AND ((kind='GA4_AI_REFERRAL_ROW')=(source='GA4_AI_REFERRAL_CSV')) AND (source<>'GA4_AI_REFERRAL_CSV' OR ordinal IS NOT NULL) AND ((kind='BROWSER_PROFILE')=(source='BROWSER_COMPARISON_REPORT')) AND (source<>'BROWSER_COMPARISON_REPORT' OR ordinal IS NOT NULL) AND ((kind IN ('SERP_ROW','SERP_FEATURE_BLOCK','N09_SERP_Q','SERP_N08_ORGANIC_ROW'))=(source='SERP_ADVANCED_OWNER')) AND (source<>'SERP_ADVANCED_OWNER' OR ordinal IS NOT NULL) AND ((kind='LIGHTHOUSE_DELIVERY_ROW')=(source='LIGHTHOUSE_DELIVERY_OWNER')) AND (source<>'LIGHTHOUSE_DELIVERY_OWNER' OR ordinal IS NOT NULL) AND ((kind='HAR_IMAGE_RESPONSE_ROW')=(source='HAR_IMAGE_RESPONSE_OWNER')) AND (source<>'HAR_IMAGE_RESPONSE_OWNER' OR ordinal IS NOT NULL) AND ((kind='CANONRY_TRAFFIC_ROW')=(source='CANONRY_TRAFFIC_EVENTS_OWNER')) AND (source<>'CANONRY_TRAFFIC_EVENTS_OWNER' OR ordinal IS NOT NULL) AND ((kind='ELMO_AGENT_READINESS_ROW')=(source='ELMO_AGENT_READINESS_OWNER')) AND (source<>'ELMO_AGENT_READINESS_OWNER' OR ordinal IS NOT NULL) AND ((kind='ELMO_ARTICLE_PASSAGE_ROW')=(source='ELMO_ARTICLE_PASSAGES_OWNER')) AND (source<>'ELMO_ARTICLE_PASSAGES_OWNER' OR ordinal IS NOT NULL) AND ((kind='HAR_VIDEO_RESPONSE_ROW')=(source='HAR_VIDEO_RESPONSE_OWNER')) AND (source<>'HAR_VIDEO_RESPONSE_OWNER' OR ordinal IS NOT NULL) AND ((kind='ELMO_AUDIT_MANIFEST_ROW')=(source='ELMO_AUDIT_MANIFEST_OWNER')) AND (source<>'ELMO_AUDIT_MANIFEST_OWNER' OR ordinal IS NOT NULL) AND ((kind='CANONRY_AGENT_EVENT_ROW')=(source='CANONRY_AGENT_JOURNEY_OWNER')) AND (source<>'CANONRY_AGENT_JOURNEY_OWNER' OR ordinal IS NOT NULL) AND ((kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS'))=(source='SERP_ADVANCED_CORPUS_OWNER')) AND (source<>'SERP_ADVANCED_CORPUS_OWNER' OR ordinal IS NOT NULL) AND ((kind='HAR_HTTP_COMPARISON_PAIR')=(source='HAR_HTTP_COMPARISON_OWNER')) AND (source<>'HAR_HTTP_COMPARISON_OWNER' OR ordinal IS NOT NULL) AND (kind<>'GSC_N12_PAGE_ROW' OR (source='GSC_PAGE_CSV' AND ordinal IS NOT NULL)) AND (kind<>'OPENSEO_N12_PAGE_ROW' OR (source='OPENSEO' AND ordinal IS NOT NULL)));


ALTER TABLE s6_stored_evidence DROP CONSTRAINT s6_stored_evidence_ordinal_check;
ALTER TABLE s6_stored_evidence ADD CONSTRAINT s6_stored_evidence_ordinal_check CHECK(ordinal BETWEEN 1 AND CASE WHEN kind='SERP_N08_ORGANIC_ROW' THEN 500 WHEN kind='GSC_N12_PAGE_ROW' THEN 1000 WHEN kind='OPENSEO_N12_PAGE_ROW' THEN 500 WHEN kind='HAR_HTTP_COMPARISON_PAIR' THEN 50 WHEN kind IN ('N09_GSC_SEED','N09_GSC_QUERY') THEN 1000 WHEN kind='N09_SERP_Q' THEN 50000 WHEN kind='GSC_F09_PAGE_ROW' THEN 1000 WHEN kind='OPENSEO_F09_PAGE_ROW' THEN 500 WHEN kind='GSC_AI_PAGE_ROW' THEN 1000 WHEN kind='SERP_CORPUS_MEMBER_RANKS' THEN 10 WHEN kind='SERP_CORPUS_HOST' THEN 100 WHEN kind='SERP_CORPUS_PAIR' THEN 45 WHEN kind='CANONRY_AGENT_EVENT_ROW' THEN 100 WHEN kind='ELMO_AUDIT_MANIFEST_ROW' THEN 39 WHEN kind='HAR_VIDEO_RESPONSE_ROW' THEN 2000 WHEN kind='ELMO_ARTICLE_PASSAGE_ROW' THEN 100 WHEN kind='ELMO_AGENT_READINESS_ROW' THEN 100 WHEN kind='CANONRY_TRAFFIC_ROW' THEN 2000 WHEN kind='HAR_IMAGE_RESPONSE_ROW' THEN 2000 WHEN kind='LIGHTHOUSE_DELIVERY_ROW' THEN 1000 WHEN kind='SERP_FEATURE_BLOCK' THEN 500 WHEN kind='SERP_ROW' THEN 50000 WHEN kind='BROWSER_PROFILE' THEN 200 WHEN kind='LIGHTHOUSE_RESOURCE' THEN 1500 WHEN kind='LIGHTHOUSE_AUDIT' THEN 3 WHEN kind='GA4_AI_REFERRAL_ROW' THEN 1000 WHEN (source,kind) IN (('GSC_PAGE_CSV','PAGE'),('GSC_QUERY_CSV','QUERY'),('GA4_LANDING_CURRENT_CSV','LANDING'),('GA4_LANDING_BASELINE_CSV','LANDING'),('CANONRY_GRAPH','EDGE'),('GSC_QUERY_PAGE_DAY_CSV','QUERY_PAGE_DAY')) THEN 1000 ELSE 500 END);
ALTER TABLE s6_stored_plan DROP CONSTRAINT s6ao_n09_policy_revision;
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6ao_n09_policy_revision CHECK(n09_policy IS NULL OR evaluator_revision='stored-import-evaluator-v38' OR (evaluator_revision='stored-import-evaluator-v39' AND rule_ids ? 'N-09') OR (evaluator_revision='stored-import-evaluator-v40' AND rule_ids ? 'N-09') OR (evaluator_revision='stored-import-evaluator-v41' AND rule_ids ? 'N-09'));
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6as_v41_required_rule CHECK(evaluator_revision<>'stored-import-evaluator-v41' OR rule_ids ? 'N-08');

CREATE FUNCTION s6as_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision='stored-import-evaluator-v41' THEN rules-'N-08' ELSE rules END
$$;

CREATE FUNCTION s6as_prior_selections_allowed(rules jsonb,sources jsonb) RETURNS boolean LANGUAGE plpgsql IMMUTABLE STRICT AS $$
BEGIN
 IF jsonb_typeof(rules) IS DISTINCT FROM 'array' OR jsonb_typeof(sources) IS DISTINCT FROM 'array' THEN RETURN false;END IF;
 IF jsonb_array_length(rules) NOT BETWEEN 1 AND 184 OR jsonb_array_length(sources) NOT BETWEEN 1 AND ((CASE WHEN rules ?| ARRAY['N-03','N-14','N-15'] THEN 23 ELSE 22 END)+(CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='HAR_HTTP_COMPARISON_OWNER') THEN 1 ELSE 0 END))
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(rules) j WHERE jsonb_typeof(j) IS DISTINCT FROM 'string' OR NOT coalesce(j#>>'{}' ~ '^[A-Za-z0-9_-]{1,64}$',false))
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(rules))<>jsonb_array_length(rules)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR j->>'source' NOT IN ('CRAWLSEO','CANONRY','OPENSEO','ELMO','GSC_PAGE_CSV','GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV','CANONRY_GRAPH','GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER','HAR_HTTP_COMPARISON_OWNER') OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string' OR NOT coalesce(j->>'importId'~*'^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$',false)) THEN RETURN false;END IF;
 IF (SELECT count(DISTINCT j->>'source') FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources)
 OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources) THEN RETURN false;END IF;

 IF rules ? 'N-08' THEN RETURN false;END IF;
 -- Exact V40 closed subset: only N12 adds the outer V40 layer. Its released
 -- fast path proves that removing N12 retains this complete source set; the
 -- full original shape, cardinality and parsed UUID checks have already run.
 IF rules ?& ARRAY['N-12','N-01','F-09','S-07','S-17']
 AND rules <@ '["N-12","N-01","F-09","S-07","S-17","S-06","N-04","N-03","N-14","N-15","N-09","M-24","M-X3"]'::jsonb
 AND EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='GSC_QUERY_CSV')
 AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE NOT ((j->>'source') IN ('GSC_QUERY_CSV','GSC_PAGE_CSV','OPENSEO','LIGHTHOUSE_REPORT','CRAWLSEO')
  OR (j->>'source'='SERP_ADVANCED_OWNER' AND rules ?| ARRAY['N-04','N-09'])
  OR (j->>'source'='GSC_QUERY_PAGE_DAY_CSV' AND rules ? 'N-09')
  OR (j->>'source'='SERP_ADVANCED_CORPUS_OWNER' AND rules ?| ARRAY['N-03','N-14','N-15'])
  OR (j->>'source'='HAR_HTTP_COMPARISON_OWNER' AND rules ?| ARRAY['M-24','M-X3']))) THEN RETURN true;END IF;
 IF rules ? 'N-12' THEN
  BEGIN PERFORM s6ar_residual_sources('stored-import-evaluator-v40',rules,sources);RETURN true;
  EXCEPTION WHEN raise_exception THEN
   IF SQLERRM IN ('S6ar pure rule requires PAGE and OpenSEO','S6ar invalid retained prior selection') THEN RETURN false;END IF;RAISE;
  END;
 END IF;
 RETURN s6ar_prior_selections_allowed(rules,sources);
END $$;

CREATE FUNCTION s6as_residual_sources(revision text,rules jsonb,sources jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE old_rules jsonb;old_sources jsonb;selections jsonb;candidate jsonb;
DECLARE rules_n int;sources_n int;distinct_rules int;distinct_sources int;bad_rules boolean;bad_sources boolean;source_names text[];source_ids text[];
BEGIN
 IF revision<>'stored-import-evaluator-v41' THEN RETURN sources;END IF;
 IF jsonb_typeof(rules) IS DISTINCT FROM 'array' OR NOT rules ? 'N-08' OR jsonb_typeof(sources) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S6as invalid original selection';END IF;
 -- Preserve the original cardinality/shape/duplicate error classes, but
 -- inspect each bounded JSON array once. Invalid original shape must be
 -- rejected before any UUID cast; only a validated canonical UUID string
 -- reaches the parsed-UUID distinctness check.
 rules_n:=jsonb_array_length(rules);sources_n:=jsonb_array_length(sources);
 IF rules_n NOT BETWEEN 1 AND 184 OR sources_n NOT BETWEEN 1 AND 24 THEN RAISE EXCEPTION 'S6as invalid original shape';END IF;
 SELECT bool_or(jsonb_typeof(j) IS DISTINCT FROM 'string' OR NOT coalesce(j#>>'{}' ~ '^[A-Za-z0-9_-]{1,64}$',false)),count(DISTINCT j#>>'{}')::int
 INTO bad_rules,distinct_rules FROM jsonb_array_elements(rules) j;
 IF bad_rules OR distinct_rules<>rules_n THEN RAISE EXCEPTION 'S6as invalid original shape';END IF;
 SELECT bool_or(jsonb_typeof(j) IS DISTINCT FROM 'object' OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR j->>'source' NOT IN ('CRAWLSEO','CANONRY','OPENSEO','ELMO','GSC_PAGE_CSV','GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV','CANONRY_GRAPH','GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER','HAR_HTTP_COMPARISON_OWNER') OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string' OR NOT coalesce(j->>'importId'~*'^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$',false)),
 count(DISTINCT j->>'source')::int,array_agg(j->>'source'),array_agg(j->>'importId')
 INTO bad_sources,distinct_sources,source_names,source_ids FROM jsonb_array_elements(sources) j;
 IF bad_sources OR sources_n>((CASE WHEN rules ?| ARRAY['N-03','N-14','N-15'] THEN 23 ELSE 22 END)+(CASE WHEN 'HAR_HTTP_COMPARISON_OWNER'=ANY(source_names) THEN 1 ELSE 0 END)) THEN RAISE EXCEPTION 'S6as invalid original shape';END IF;
 IF distinct_sources<>sources_n OR (SELECT count(DISTINCT v::uuid) FROM unnest(source_ids) v)<>sources_n THEN RAISE EXCEPTION 'S6as duplicate original selection';END IF;


 old_rules:=s6as_residual_rules(revision,rules);
 IF jsonb_array_length(old_rules)=0 THEN
  IF jsonb_array_length(sources)<>1 OR sources->0->>'source'<>'SERP_ADVANCED_OWNER' THEN RAISE EXCEPTION 'S6as pure rule requires sole SERP';END IF;
  RETURN '[]'::jsonb;
 END IF;
 -- Exact V40 closed subset: only N12 adds the outer V40 layer. Its released
 -- fast path proves that removing N12 retains this complete source set; the
 -- full original shape, cardinality and parsed UUID checks have already run.
 IF old_rules ?& ARRAY['N-12','N-01','F-09','S-07','S-17']
 AND old_rules <@ '["N-12","N-01","F-09","S-07","S-17","S-06","N-04","N-03","N-14","N-15","N-09","M-24","M-X3"]'::jsonb
 AND 'GSC_QUERY_CSV'=ANY(source_names)
 AND source_names <@ (ARRAY['GSC_QUERY_CSV','GSC_PAGE_CSV','OPENSEO','LIGHTHOUSE_REPORT','CRAWLSEO']
  || CASE WHEN old_rules ?| ARRAY['N-04','N-09'] THEN ARRAY['SERP_ADVANCED_OWNER'] ELSE ARRAY[]::text[] END
  || CASE WHEN old_rules ? 'N-09' THEN ARRAY['GSC_QUERY_PAGE_DAY_CSV'] ELSE ARRAY[]::text[] END
  || CASE WHEN old_rules ?| ARRAY['N-03','N-14','N-15'] THEN ARRAY['SERP_ADVANCED_CORPUS_OWNER'] ELSE ARRAY[]::text[] END
  || CASE WHEN old_rules ?| ARRAY['M-24','M-X3'] THEN ARRAY['HAR_HTTP_COMPARISON_OWNER'] ELSE ARRAY[]::text[] END) THEN RETURN sources;END IF;
 SELECT jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord) INTO selections FROM jsonb_array_elements(sources) WITH ORDINALITY t(j,ord);
 IF s6as_prior_selections_allowed(old_rules,selections) THEN RETURN sources;END IF;
 IF 'SERP_ADVANCED_OWNER'=ANY(source_names) THEN
  SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO candidate FROM jsonb_array_elements(sources) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'SERP_ADVANCED_OWNER';
  IF jsonb_array_length(candidate)>0 THEN
   SELECT jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord) INTO selections FROM jsonb_array_elements(candidate) WITH ORDINALITY t(j,ord);
   IF s6as_prior_selections_allowed(old_rules,selections) THEN RETURN candidate;END IF;
  END IF;
 END IF;
 RAISE EXCEPTION 'S6as invalid retained prior selection';
END $$;

CREATE FUNCTION s6as_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE r jsonb;s jsonb;
BEGIN
 IF p.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v41' THEN RETURN p.evaluator_revision;END IF;
 IF p.rule_ids IS NULL OR p.sources IS NULL THEN RAISE EXCEPTION 'S6as invalid original selector';END IF;
 r:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
 -- Rule-priority branches do not inspect sources; preserve the original error for any non-array input.
 IF jsonb_typeof(p.sources) IS DISTINCT FROM 'array' THEN PERFORM jsonb_array_elements(p.sources);END IF;
 IF r='[]'::jsonb THEN RETURN 'stored-import-evaluator-v1';END IF;
 IF r ? 'N-12' THEN RETURN 'stored-import-evaluator-v40';END IF;
 IF r ?| ARRAY['M-24','M-X3'] THEN RETURN 'stored-import-evaluator-v39';END IF;
 IF r ? 'N-09' THEN RETURN 'stored-import-evaluator-v38';END IF;
 IF r ? 'S-07' THEN RETURN 'stored-import-evaluator-v37';
 ELSIF r ? 'S-17' THEN RETURN 'stored-import-evaluator-v36';
 ELSIF r ? 'F-09' THEN RETURN 'stored-import-evaluator-v35';
 ELSIF r ? 'S-06' THEN RETURN 'stored-import-evaluator-v34';
 ELSIF r ? 'N-04' THEN RETURN 'stored-import-evaluator-v33';
 ELSIF r ? 'N-15' THEN RETURN 'stored-import-evaluator-v32';
 ELSIF r ? 'N-14' THEN RETURN 'stored-import-evaluator-v31';
 ELSIF r ? 'N-03' THEN RETURN 'stored-import-evaluator-v30';
 ELSIF r ? 'N-01' THEN RETURN 'stored-import-evaluator-v29';
 ELSIF r ? 'N-26' THEN RETURN 'stored-import-evaluator-v28';
 ELSIF r ? 'M-63' THEN RETURN 'stored-import-evaluator-v27';
 ELSIF r ? 'M-56' THEN RETURN 'stored-import-evaluator-v26';
 ELSIF r ? 'N-10' THEN RETURN 'stored-import-evaluator-v25';
 ELSIF r ? 'M-70' THEN RETURN 'stored-import-evaluator-v24';
 ELSIF r ? 'S-02' THEN RETURN 'stored-import-evaluator-v23';
 ELSIF r ? 'S-01' THEN RETURN 'stored-import-evaluator-v22';
 ELSIF r ? 'M-68' THEN RETURN 'stored-import-evaluator-v21';
 ELSIF r ? 'F-06' THEN RETURN 'stored-import-evaluator-v20';
 ELSIF r ? 'M-66' THEN RETURN 'stored-import-evaluator-v19';
 ELSIF r ? 'M-65' THEN RETURN 'stored-import-evaluator-v18';
 ELSIF r ? 'M-07' THEN RETURN 'stored-import-evaluator-v17';
 ELSIF r ? 'M-X8' THEN RETURN 'stored-import-evaluator-v16';
 ELSIF r ? 'S-12' THEN RETURN 'stored-import-evaluator-v15';
 ELSIF r ?| ARRAY['N-44','N-45','N-46'] THEN RETURN 'stored-import-evaluator-v14';
 ELSIF r ?| ARRAY['M-76','F-12','N-43'] THEN RETURN 'stored-import-evaluator-v13';
 ELSIF r ? 'M-23' THEN RETURN 'stored-import-evaluator-v12';
 ELSIF r ?| ARRAY['M-18','M-19','M-25'] THEN RETURN 'stored-import-evaluator-v11';
 ELSIF r ? 'F-17' THEN RETURN 'stored-import-evaluator-v10';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6k_new_rule(j)) THEN RETURN 'stored-import-evaluator-v9';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6j_new_rule(j)) THEN RETURN 'stored-import-evaluator-v8';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6i_new_rule(j)) THEN RETURN 'stored-import-evaluator-v7';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6h_new_rule(j)) THEN RETURN 'stored-import-evaluator-v6';
 END IF;
 s:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 RETURN CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2'
 ELSE 'stored-import-evaluator-v1' END;
END $$;



CREATE FUNCTION s6as_bound_serp(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;old_rules jsonb;old_sources jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v41' OR NOT p.rule_ids ? 'N-08' OR p.catalog_version IS DISTINCT FROM '2026-12-23-v1' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6as exact plan identity';END IF;
 IF jsonb_typeof(p.important_url_sha256) IS DISTINCT FROM 'array' OR jsonb_array_length(p.important_url_sha256)>100
 OR p.important_url_sha256 IS DISTINCT FROM (SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]'::jsonb) FROM jsonb_array_elements(p.important_url_sha256) j)
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(p.important_url_sha256))<>jsonb_array_length(p.important_url_sha256)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(p.important_url_sha256) j WHERE jsonb_typeof(j) IS DISTINCT FROM 'string' OR NOT coalesce(j#>>'{}' ~ '^[0-9a-f]{64}$',false)) THEN RAISE EXCEPTION 'S6as invalid frozen important URL commitments';END IF;
 old_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);old_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF old_rules<>'[]'::jsonb AND NOT s6as_prior_selections_allowed(old_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(old_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6as invalid retained prior selection';END IF;
 SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 IF NOT FOUND THEN RETURN NULL;END IF;
 data:=s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
 IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6as frozen source snapshot';END IF;
 RETURN data;
 EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

CREATE FUNCTION s6as_candidate_rows(receipt jsonb,declared_host_sha text,important jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE item jsonb;typ text;dev text;os_name text;native_count bigint;prev bigint:=0;item_n bigint;rank_n bigint;rank_abs bigint;page_n bigint;st text;location_n bigint;
DECLARE conflicts boolean;eligible_n int;own_n int;external_n int;answer_rows jsonb;result_reason text;found_matched int:=0;
DECLARE empty_sha constant text:='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
BEGIN
 IF jsonb_typeof(receipt) IS DISTINCT FROM 'object' OR NOT coalesce(declared_host_sha ~ '^[0-9a-f]{64}$',false) OR declared_host_sha=empty_sha OR jsonb_typeof(important) IS DISTINCT FROM 'array' OR jsonb_array_length(important)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(important))<>jsonb_array_length(important) OR EXISTS(SELECT 1 FROM jsonb_array_elements(important) j WHERE jsonb_typeof(j) IS DISTINCT FROM 'string' OR NOT coalesce(j#>>'{}' ~ '^[0-9a-f]{64}$',false)) THEN RAISE EXCEPTION 'S6as invalid candidate inputs';END IF;
 native_count:=s3d_count(receipt,'nativeItemsCount');
 st:=s3o_serp_advanced_enum(receipt,'nativeItemsState',ARRAY['NOT_AVAILABLE','ARRAY_RETAINED']);
 IF native_count>500 OR jsonb_typeof(receipt->'items') IS DISTINCT FROM 'array' OR jsonb_array_length(receipt->'items')>100 OR jsonb_array_length(receipt->'items')>native_count OR (st='NOT_AVAILABLE' AND (native_count<>0 OR jsonb_array_length(receipt->'items')<>0)) THEN RAISE EXCEPTION 'S6as invalid candidate roster';END IF;
 PERFORM s3o_serp_advanced_observed_time(receipt,'observedAt');
 dev:=s3o_serp_advanced_enum(receipt,'device',ARRAY['DESKTOP','MOBILE']);
 os_name:=s3o_serp_advanced_enum(receipt,'os',ARRAY['WINDOWS','MACOS','ANDROID','IOS']);
 location_n:=s3d_count(receipt,'locationCode');
 IF (dev='DESKTOP' AND os_name NOT IN ('WINDOWS','MACOS')) OR (dev='MOBILE' AND os_name NOT IN ('ANDROID','IOS')) OR location_n NOT BETWEEN 1 AND 2147483647 OR jsonb_typeof(receipt->'languageCode') IS DISTINCT FROM 'string' OR length(receipt->>'languageCode')>22 OR NOT coalesce(receipt->>'languageCode' ~ '^[a-z]{2,3}(-[a-z0-9]{2,8}){0,2}$',false) THEN RAISE EXCEPTION 'S6as invalid candidate context';END IF;
 FOR item IN SELECT j FROM jsonb_array_elements(receipt->'items') WITH ORDINALITY t(j,ord) ORDER BY ord LOOP
  IF s3d_shape(item,ARRAY['itemOrdinal','type','rankGroup','rankAbsolute','page','position','url','details']) IS NOT TRUE THEN RAISE EXCEPTION 'S6as invalid item shape';END IF;
  item_n:=s3d_count(item,'itemOrdinal');rank_n:=s3d_count(item,'rankGroup');rank_abs:=s3d_count(item,'rankAbsolute');page_n:=s3d_count(item,'page');
  IF item_n NOT BETWEEN 1 AND native_count OR item_n<=prev OR rank_n NOT BETWEEN 1 AND 1000 OR rank_abs NOT BETWEEN 1 AND 1000 OR page_n NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6as invalid item ordinal/rank';END IF;
  prev:=item_n;typ:=s3o_serp_advanced_enum(item,'type',ARRAY['ORGANIC','FEATURED_SNIPPET','PEOPLE_ALSO_ASK','AI_OVERVIEW']);
  PERFORM s3o_serp_advanced_enum(item,'position',ARRAY['LEFT','RIGHT']);
  IF typ IN ('ORGANIC','FEATURED_SNIPPET') THEN
   IF item->'details' IS DISTINCT FROM 'null'::jsonb THEN RAISE EXCEPTION 'S6as invalid item detail';END IF;
   PERFORM s3o_serp_advanced_url(item->'url');
  ELSIF item->'url' IS DISTINCT FROM 'null'::jsonb THEN RAISE EXCEPTION 'S6as invalid nested URL';END IF;
 END LOOP;
 WITH eligible AS MATERIALIZED(SELECT j AS obj,(j#>>'{url,urlSha256}') COLLATE "C" AS url_sha,(j#>>'{url,hostSha256}') COLLATE "C" AS host_sha,(j->>'rankGroup')::int AS rg,(j->>'rankAbsolute')::int AS ra,(j->>'itemOrdinal')::int AS item_no FROM jsonb_array_elements(receipt->'items') j WHERE j->>'type'='ORGANIC' AND (j->>'rankGroup')::int BETWEEN 1 AND 10 AND j#>>'{url,state}'='USABLE'),
 dedup AS MATERIALIZED(SELECT DISTINCT ON (url_sha) * FROM eligible ORDER BY url_sha,rg,ra,item_no),
 own AS MATERIALIZED(SELECT * FROM dedup WHERE host_sha=declared_host_sha COLLATE "C" AND important ? url_sha),
 ext AS MATERIALIZED(SELECT DISTINCT ON (host_sha) * FROM dedup WHERE host_sha<>declared_host_sha COLLATE "C" ORDER BY host_sha,rg,ra,item_no),
 chosen AS (SELECT obj,rg,ra,item_no,0 AS priority FROM own UNION ALL SELECT obj,rg,ra,item_no,1 FROM (SELECT * FROM ext ORDER BY rg,ra,item_no LIMIT 5) top_ext)
 SELECT (SELECT EXISTS(SELECT 1 FROM eligible GROUP BY url_sha HAVING count(DISTINCT host_sha)>1)),(SELECT count(*)::int FROM eligible),(SELECT count(*)::int FROM own),(SELECT count(*)::int FROM ext),
 (SELECT coalesce(jsonb_agg(jsonb_build_object('itemOrdinal',obj->'itemOrdinal','role',CASE WHEN priority=0 THEN 'OWN_DECLARED_TARGET' ELSE 'NONMATCHING_EXACT_HOST_CANDIDATE' END,'rankGroup',obj->'rankGroup','rankAbsolute',obj->'rankAbsolute','page',obj->'page','position',obj->'position','observedAt',receipt->'observedAt','locationCode',receipt->'locationCode','languageCode',receipt->'languageCode','device',receipt->'device','os',receipt->'os') ORDER BY priority,rg,ra,item_no),'[]'::jsonb) FROM chosen)
 INTO conflicts,eligible_n,own_n,external_n,answer_rows;
 IF eligible_n=0 THEN result_reason:='N08_NO_RETAINED_TOP10_ORGANIC_ROWS';
 ELSIF conflicts THEN result_reason:='N08_AMBIGUOUS_URL_HOST_DECLARATION';
 ELSIF jsonb_array_length(important)=0 THEN result_reason:='N08_OWNER_TARGET_COMMITMENT_REQUIRED';
 ELSIF own_n=0 THEN result_reason:='N08_NO_RETAINED_DECLARED_OWN_TARGET';
 ELSIF own_n>1 THEN result_reason:='N08_MULTIPLE_RETAINED_DECLARED_OWN_TARGETS';
 ELSIF external_n<3 THEN result_reason:='N08_INSUFFICIENT_EXTERNAL_HOST_CANDIDATES';
 ELSE result_reason:='RETAINED_N08_TOP10_ORGANIC_CANDIDATES';found_matched:=1+external_n;
  IF found_matched NOT BETWEEN 4 AND 100 OR jsonb_array_length(answer_rows)<>least(found_matched,6) THEN RAISE EXCEPTION 'S6as invalid candidate cardinality';END IF;
 END IF;
 RETURN jsonb_build_object('reason',result_reason,'matched',found_matched,'rows',CASE WHEN found_matched=0 THEN '[]'::jsonb ELSE answer_rows END);
 EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE; WHEN OTHERS THEN RAISE EXCEPTION 'S6as invalid candidate inputs';
END $$;

CREATE FUNCTION s6as_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE data jsonb;src jsonb;derived jsonb;reason text;extra text;matched int:=0;refs jsonb:='[]';
DECLARE missing text[]:=ARRAY['AI_OVERVIEW_REFERENCE_SCOPE_REVIEW','APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE','COMPARABLE_PAGE_SELECTION_REVIEW','CONTENT_BLOCK_COMPARISON','INDEPENDENT_NATIVE_SERP_VERIFICATION','OWN_PAGE_CONTENT_EVIDENCE','PEER_PAGE_CONTENT_EVIDENCE','REPRESENTATIVE_SERP_COVERAGE','ROBOTS_AND_ACCESS_VERIFICATION','VERIFIED_QUERY_INTENT_MATCH','VERIFIED_URL_ORIGIN_AND_OWNERSHIP'];
BEGIN
 data:=s6as_bound_serp(p);
 IF data IS NULL THEN reason:='OWNER_SELECTED_N08_SERP_REPORT_REQUIRED';extra:='OWNER_SELECTED_SERP_REPORT';
 ELSE src:=data->'source';
  IF src->>'freshness'='STALE' THEN reason:='N08_FRESH_SERP_REPORT_REQUIRED';extra:='FRESH_COMPATIBLE_SERP_REPORT';
  ELSIF data#>>'{receipt,spellState}'='CORRECTION_REPORTED' THEN reason:='N08_SERP_QUERY_CORRECTION_REPORTED';extra:='UNCORRECTED_REPORTED_QUERY_CONTEXT';
  ELSE
   derived:=s6as_candidate_rows(data->'receipt',src->>'declaredProjectHostSha256',p.important_url_sha256);
   reason:=derived->>'reason';matched:=(derived->>'matched')::int;
   extra:=CASE reason WHEN 'N08_NO_RETAINED_TOP10_ORGANIC_ROWS' THEN 'RETAINED_TOP10_USABLE_ORGANIC_ROWS' WHEN 'N08_AMBIGUOUS_URL_HOST_DECLARATION' THEN 'CONSISTENT_RETAINED_URL_HOST_DECLARATIONS' WHEN 'N08_OWNER_TARGET_COMMITMENT_REQUIRED' THEN 'OWNER_DECLARED_TARGET_URL_COMMITMENT' WHEN 'N08_NO_RETAINED_DECLARED_OWN_TARGET' THEN 'RETAINED_DECLARED_OWN_TARGET' WHEN 'N08_MULTIPLE_RETAINED_DECLARED_OWN_TARGETS' THEN 'UNAMBIGUOUS_RETAINED_OWN_TARGET' WHEN 'N08_INSUFFICIENT_EXTERNAL_HOST_CANDIDATES' THEN 'THREE_TO_FIVE_RETAINED_EXTERNAL_HOST_CANDIDATES' ELSE NULL END;
   SELECT coalesce(jsonb_agg(jsonb_build_object('source','SERP_ADVANCED_OWNER','importId',src->>'importId','kind','SERP_N08_ORGANIC_ROW','ordinal',(j->>'itemOrdinal')::int) ORDER BY ord),'[]'::jsonb) INTO refs FROM jsonb_array_elements(derived->'rows') WITH ORDINALITY t(j,ord);
  END IF;
 END IF;
 IF extra IS NOT NULL THEN missing:=array_append(missing,extra);END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',matched,'omitted',matched-jsonb_array_length(refs),'refs',refs);
 EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

CREATE FUNCTION s6as_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;
BEGIN
 IF r.rule_id IS DISTINCT FROM 'N-08' THEN RAISE EXCEPTION 'S6as result rule';END IF;
 expected:=s6as_expected(p);
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>6 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6as result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=row_ref.source AND (j->>'importId')::uuid=row_ref.import_id AND row_ref.normalized_sha256=j->>'normalizedSha256');
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6as exact organic candidate witness';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6ar_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE r jsonb;s jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;

BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev IS DISTINCT FROM 'stored-import-evaluator-v40' THEN RETURN v084_rev;END IF;
 IF p.rule_ids IS NULL OR p.sources IS NULL THEN RAISE EXCEPTION 'S6ar invalid original selector';END IF;
 r:=s6ar_residual_rules(v084_rev,v084_rules);
 -- Rule-priority branches do not inspect sources; preserve the original error for any non-array input.
 IF jsonb_typeof(p.sources) IS DISTINCT FROM 'array' THEN PERFORM jsonb_array_elements(p.sources);END IF;
 IF r='[]'::jsonb THEN RETURN 'stored-import-evaluator-v1';END IF;
 IF r ?| ARRAY['M-24','M-X3'] THEN RETURN 'stored-import-evaluator-v39';END IF;
 IF r ? 'N-09' THEN RETURN 'stored-import-evaluator-v38';END IF;
 IF r ? 'S-07' THEN RETURN 'stored-import-evaluator-v37';
 ELSIF r ? 'S-17' THEN RETURN 'stored-import-evaluator-v36';
 ELSIF r ? 'F-09' THEN RETURN 'stored-import-evaluator-v35';
 ELSIF r ? 'S-06' THEN RETURN 'stored-import-evaluator-v34';
 ELSIF r ? 'N-04' THEN RETURN 'stored-import-evaluator-v33';
 ELSIF r ? 'N-15' THEN RETURN 'stored-import-evaluator-v32';
 ELSIF r ? 'N-14' THEN RETURN 'stored-import-evaluator-v31';
 ELSIF r ? 'N-03' THEN RETURN 'stored-import-evaluator-v30';
 ELSIF r ? 'N-01' THEN RETURN 'stored-import-evaluator-v29';
 ELSIF r ? 'N-26' THEN RETURN 'stored-import-evaluator-v28';
 ELSIF r ? 'M-63' THEN RETURN 'stored-import-evaluator-v27';
 ELSIF r ? 'M-56' THEN RETURN 'stored-import-evaluator-v26';
 ELSIF r ? 'N-10' THEN RETURN 'stored-import-evaluator-v25';
 ELSIF r ? 'M-70' THEN RETURN 'stored-import-evaluator-v24';
 ELSIF r ? 'S-02' THEN RETURN 'stored-import-evaluator-v23';
 ELSIF r ? 'S-01' THEN RETURN 'stored-import-evaluator-v22';
 ELSIF r ? 'M-68' THEN RETURN 'stored-import-evaluator-v21';
 ELSIF r ? 'F-06' THEN RETURN 'stored-import-evaluator-v20';
 ELSIF r ? 'M-66' THEN RETURN 'stored-import-evaluator-v19';
 ELSIF r ? 'M-65' THEN RETURN 'stored-import-evaluator-v18';
 ELSIF r ? 'M-07' THEN RETURN 'stored-import-evaluator-v17';
 ELSIF r ? 'M-X8' THEN RETURN 'stored-import-evaluator-v16';
 ELSIF r ? 'S-12' THEN RETURN 'stored-import-evaluator-v15';
 ELSIF r ?| ARRAY['N-44','N-45','N-46'] THEN RETURN 'stored-import-evaluator-v14';
 ELSIF r ?| ARRAY['M-76','F-12','N-43'] THEN RETURN 'stored-import-evaluator-v13';
 ELSIF r ? 'M-23' THEN RETURN 'stored-import-evaluator-v12';
 ELSIF r ?| ARRAY['M-18','M-19','M-25'] THEN RETURN 'stored-import-evaluator-v11';
 ELSIF r ? 'F-17' THEN RETURN 'stored-import-evaluator-v10';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6k_new_rule(j)) THEN RETURN 'stored-import-evaluator-v9';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6j_new_rule(j)) THEN RETURN 'stored-import-evaluator-v8';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6i_new_rule(j)) THEN RETURN 'stored-import-evaluator-v7';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6h_new_rule(j)) THEN RETURN 'stored-import-evaluator-v6';
 END IF;
 s:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 RETURN CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2'
 ELSE 'stored-import-evaluator-v1' END;
END $$;


CREATE OR REPLACE FUNCTION s6ar_bound_page(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3_gsc_page_import%ROWTYPE;pr s3_gsc_page_preview%ROWTYPE;q jsonb;m jsonb;parsed timestamptz;observed timestamptz;basis text:='OWNER_DECLARED_REPORT_END';fresh text;meta jsonb;
DECLARE w uuid:=p.workspace_id;c uuid:=p.config_version_id;i uuid;at_time timestamptz:=p.created_at;max_age int:=p.max_age_days;
DECLARE data jsonb;compact boolean;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision NOT IN ('stored-import-evaluator-v40','stored-import-evaluator-v41') OR NOT p.rule_ids ? 'N-12' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6ar compact actual plan identity';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev IS DISTINCT FROM 'stored-import-evaluator-v40' THEN RAISE EXCEPTION 'S6ar exact effective V40 identity';END IF;
 compact:=EXISTS(SELECT 1 FROM s6_stored_run b WHERE (b.workspace_id,b.project_id,b.plan_id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id()));
 IF NOT compact THEN PERFORM s6ar_residual_sources(v084_rev,v084_rules,v084_sources);END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v084_sources) j WHERE j->>'source'='GSC_PAGE_CSV')>1 THEN RAISE EXCEPTION 'S6ar bound PAGE count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v084_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
 IF NOT FOUND THEN
  IF jsonb_array_length(v084_rules-'N-12')=0 THEN RAISE EXCEPTION 'S6ar required PAGE source';END IF;
  RETURN NULL;
 END IF;
 IF NOT compact THEN
  data:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ar frozen original snapshot';END IF;
  RETURN data->'receipt';
 END IF;
 -- Exact same-creation p and run already proved the full original graph/snapshot.
 -- Direct/history lookups without that context must use full proof above.
 i:=(src->>'importId')::uuid;
 SELECT * INTO im FROM s3_gsc_page_import WHERE (workspace_id,project_id,id)=(w,p.project_id,i) AND status='COMPLETED';
 IF NOT FOUND OR NOT isfinite(im.created_at) OR im.created_at>at_time OR NOT coalesce(im.idem_key~'^[A-Za-z0-9._:-]{16,128}$',false) OR im.request_sha256 IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('previewId',im.preview_id,'previewHash',im.preview_hash,'confirmOwnerUpload',true)::text,'UTF8')),'hex') THEN RAISE EXCEPTION 'S6ar original import identity';END IF;
 SELECT * INTO pr FROM s3_gsc_page_preview WHERE (workspace_id,project_id,id,config_version_id,preview_hash,created_by)=(im.workspace_id,im.project_id,im.preview_id,c,im.preview_hash,im.created_by);
 IF NOT FOUND OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes' OR im.created_at<pr.created_at
 OR pr.expected_domain IS DISTINCT FROM (SELECT substring(payload->>'siteUrl' FROM '^https?://([^/:?#]+)') FROM s1_config WHERE (workspace_id,project_id,id)=(w,p.project_id,c)) THEN RAISE EXCEPTION 'S6ar original preview identity';END IF;
 -- Empty path is identity, materializing the actual JSONB once before repeated access.
 q:=pr.receipt #> ARRAY[]::text[];m:=q->'declared';
 IF jsonb_typeof(q->'parsedAt') IS DISTINCT FROM 'string' OR NOT coalesce(q->>'parsedAt'~'^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{1,9})?Z$',false) THEN RAISE EXCEPTION 'S6ar invalid original parsed timestamp';END IF;
 parsed:=(q->>'parsedAt')::timestamptz;
 IF NOT isfinite(parsed) OR parsed>pr.created_at THEN RAISE EXCEPTION 'S6ar original receipt chronology';END IF;

 IF NOT s3f_shape(q,ARRAY['workspaceId','projectId','configVersionId','importId','revision','sourceTrust','declared','rawFileSha256','rawFileBytes','normalizedSha256','parsedAt','coverage','returnedRows','rows','populationCoverageKnown','authorizesMetricPass'])
 OR ROW(q->>'workspaceId',q->>'projectId',q->>'configVersionId',q->>'importId',q->>'revision',q->>'sourceTrust',q->>'coverage') IS DISTINCT FROM ROW(pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.id::text,'gsc-page-csv-v1','OWNER_UPLOADED_UNVERIFIED','OWNER_EXPORTED_TOP_ROWS_UNKNOWN')
 OR q->'populationCoverageKnown' IS DISTINCT FROM 'false'::jsonb OR q->'authorizesMetricPass' IS DISTINCT FROM 'false'::jsonb
 OR NOT s3f_sha(q->'normalizedSha256') OR q->>'normalizedSha256' IS DISTINCT FROM src->>'normalizedSha256'
 OR jsonb_typeof(q->'returnedRows') IS DISTINCT FROM 'number' OR NOT coalesce(q->>'returnedRows'~'^[0-9]{1,4}$',false) OR (q->>'returnedRows')::int NOT BETWEEN 0 AND 1000 OR jsonb_typeof(q->'rows') IS DISTINCT FROM 'array' OR jsonb_array_length(q->'rows')<>(q->>'returnedRows')::int
 OR NOT s3f_shape(m,ARRAY['propertyKind','sitePropertySha256','startDate','endDate','timezone','searchType','scope','ownerDeclaredFinal','countryEquals','deviceEquals','pageEqualsSha256','confirmOnlyDeclaredFilters','locale','delimiter','decimal','ctrFormat','mapping'])
 OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR NOT coalesce(m->>'scope' IN ('OVERALL','GENERATIVE_AI'),false) OR NOT coalesce(m->>'searchType' IN ('WEB','IMAGE','VIDEO','NEWS','DISCOVER','GOOGLE_NEWS','WEB_MULTIMODAL'),false)
 OR NOT s3f_sha(m->'sitePropertySha256') OR NOT coalesce(m->>'propertyKind' IN ('URL_PREFIX','DOMAIN'),false) OR m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb AND m->'ownerDeclaredFinal' IS DISTINCT FROM 'false'::jsonb
 OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb THEN RAISE EXCEPTION 'S6ar compact receipt identity';END IF;
 observed:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 IF observed IS NULL OR NOT isfinite(observed) OR observed>im.created_at THEN observed:=NULL;basis:='UNKNOWN';fresh:='UNKNOWN';
 ELSIF observed<at_time-make_interval(secs=>max_age*86400) THEN fresh:='STALE';ELSE fresh:='FRESH';END IF;
 meta:=jsonb_build_object('source','GSC_PAGE_CSV','importId',im.id,'configVersionId',pr.config_version_id,'sourceVersion','owner-upload-v1','normalizerRevision',q->>'revision','bindingRevision',pr.preview_hash,'normalizedSha256',q->>'normalizedSha256','importedAt',to_char(im.created_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'observationAt',CASE WHEN observed IS NULL THEN NULL ELSE to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"') END,'ageBasis',basis,'freshness',fresh,'sourceTrust','OWNER_UPLOADED_UNVERIFIED','propertySha256',m->>'sitePropertySha256','expectedDomain',pr.expected_domain,'searchType',m->>'searchType','scope',m->>'scope','startDate',m->>'startDate','endDate',m->>'endDate','ownerDeclaredFinal',m->'ownerDeclaredFinal');

 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ar compact frozen PAGE snapshot';END IF;
 RETURN q;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6ar_bound_openseo(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;r s3_openseo_import%ROWTYPE;res s3_openseo_result%ROWTYPE;q jsonb;m jsonb;observed timestamptz;fresh text;meta jsonb;
DECLARE data jsonb;compact boolean;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision NOT IN ('stored-import-evaluator-v40','stored-import-evaluator-v41') OR NOT p.rule_ids ? 'N-12' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6ar compact actual plan identity';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev IS DISTINCT FROM 'stored-import-evaluator-v40' THEN RAISE EXCEPTION 'S6ar exact effective V40 identity';END IF;
 compact:=EXISTS(SELECT 1 FROM s6_stored_run b WHERE (b.workspace_id,b.project_id,b.plan_id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id()));
 IF NOT compact THEN PERFORM s6ar_residual_sources(v084_rev,v084_rules,v084_sources);END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v084_sources) j WHERE j->>'source'='OPENSEO')>1 THEN RAISE EXCEPTION 'S6ar explicit OpenSEO count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v084_sources) j WHERE j->>'source'='OPENSEO';
 IF NOT FOUND THEN
  IF jsonb_array_length(v084_rules-'N-12')=0 THEN RAISE EXCEPTION 'S6ar required OpenSEO source';END IF;
  RETURN NULL;
 END IF;
 IF NOT compact THEN
  data:=s6al_openseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ar frozen original snapshot';END IF;
  RETURN data->'receipt';
 END IF;
 -- Exact same-creation p and run already proved the full original graph/snapshot.
 -- Direct/history lookups without that context must use full proof above.
 SELECT * INTO r FROM s3_openseo_import WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,(src->>'importId')::uuid);
 IF NOT FOUND OR r.status IS DISTINCT FROM 'COMPLETED' OR r.config_version_id IS DISTINCT FROM p.config_version_id OR r.attempt<>1 OR r.source_version IS DISTINCT FROM 'v0.1.37' OR r.finished_at IS NULL OR NOT isfinite(r.finished_at) OR r.finished_at>p.created_at OR r.request_sha256 IS DISTINCT FROM s3_openseo_request_digest(r)
 OR r.expected_domain IS DISTINCT FROM (SELECT substring(payload->>'siteUrl' FROM '^https?://([^/:?#]+)') FROM s1_config WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.config_version_id)) THEN RAISE EXCEPTION 'S6ar compact original import identity';END IF;
 SELECT * INTO res FROM s3_openseo_result WHERE (workspace_id,project_id,import_id)=(r.workspace_id,r.project_id,r.id);
 IF NOT FOUND OR res.attempt<>r.attempt OR res.connector_id IS DISTINCT FROM r.connector_id OR res.binding_sha256 IS DISTINCT FROM r.binding_sha256 OR res.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' OR res.authorizes_metric_pass IS DISTINCT FROM false THEN RAISE EXCEPTION 'S6ar compact result binding';END IF;
 q:=res.receipt #> ARRAY[]::text[];m:=q->'metadata';
 IF NOT s3c_shape(q,ARRAY['workspaceId','projectId','connectorId','runId','sourceVersion','revision','providerProjectId','providerAuditId','metadata','auditCoverage','crawlStopTypes','pagesCoverage','pages','issuesCoverage','summary','issues','sources'])
 OR ROW(q->>'workspaceId',q->>'projectId',q->>'connectorId',q->>'runId',q->>'sourceVersion',q->>'revision',q->>'providerProjectId',q->>'providerAuditId') IS DISTINCT FROM ROW(r.workspace_id::text,r.project_id::text,r.connector_id::text,r.id::text,r.source_version,'openseo-stored-audit-v1',r.provider_project_id,r.provider_audit_id)
 OR m->>'status' IS DISTINCT FROM 'COMPLETED' OR m->>'auditId' IS DISTINCT FROM r.provider_audit_id OR jsonb_typeof(q->'pages') IS DISTINCT FROM 'array' OR jsonb_array_length(q->'pages')>500 THEN RAISE EXCEPTION 'S6ar compact receipt identity';END IF;
 observed:=s3c_time(m,'completedAt');
 IF observed>r.started_at OR observed>r.finished_at THEN RAISE EXCEPTION 'S6ar compact chronology';END IF;
 fresh:=CASE WHEN observed<p.created_at-make_interval(secs=>p.max_age_days*86400) THEN 'STALE' ELSE 'FRESH' END;
 meta:=jsonb_build_object('source','OPENSEO','importId',r.id,'configVersionId',r.config_version_id,'sourceVersion',r.source_version,'normalizerRevision',q->>'revision','bindingRevision',r.binding_sha256,'normalizedSha256',res.normalized_sha256,'importedAt',to_char(r.finished_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'observationAt',to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'ageBasis','AUDIT_COMPLETED','freshness',fresh);
 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ar compact frozen original snapshot';END IF;
 RETURN q;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6ar_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE prior_rules jsonb;prior_sources jsonb;actual s6_stored_plan%ROWTYPE;gs jsonb;os jsonb;data jsonb;q jsonb;o jsonb;m jsonb;derived jsonb;pair jsonb;report_end timestamptz;refs jsonb:='[]';matched int:=0;reason text;
DECLARE missing text[]:=ARRAY['CANONICAL_NOINDEX_VERIFICATION','COMPLETE_SITE_URL_INVENTORY','CURRENT_SITE_AVAILABILITY_VERIFICATION','GA4_ORGANIC_LANDING_SESSIONS','GSC_DAILY_COVERAGE_VERIFICATION','INDEPENDENT_GSC_VERIFICATION','PRIOR_PERIOD_COMPARISON','PUBLICATION_SEASONALITY_CONTEXT','URL_GA4_SCOPE_RECONCILIATION'];
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision NOT IN ('stored-import-evaluator-v40','stored-import-evaluator-v41') OR NOT p.rule_ids ? 'N-12' OR p.catalog_version IS DISTINCT FROM '2026-12-23-v1' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6ar exact expected plan identity';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev IS DISTINCT FROM 'stored-import-evaluator-v40' THEN RAISE EXCEPTION 'S6ar exact effective V40 identity';END IF;
 prior_rules:=s6ar_residual_rules(v084_rev,v084_rules);prior_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 IF prior_rules<>'[]'::jsonb AND NOT s6ar_prior_selections_allowed(prior_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(prior_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6ar invalid retained prior selection';END IF;
 SELECT j INTO gs FROM jsonb_array_elements(v084_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
 SELECT j INTO os FROM jsonb_array_elements(v084_sources) j WHERE j->>'source'='OPENSEO';
 IF gs IS NOT NULL THEN
  data:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(gs->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (data->'source')::text COLLATE "C" IS DISTINCT FROM gs::text COLLATE "C" THEN RAISE EXCEPTION 'S6ar frozen PAGE snapshot';END IF;
  q:=data->'receipt';m:=q->'declared';report_end:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 END IF;
 IF os IS NOT NULL THEN
  data:=s6al_openseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(os->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (data->'source')::text COLLATE "C" IS DISTINCT FROM os::text COLLATE "C" THEN RAISE EXCEPTION 'S6ar frozen OpenSEO snapshot';END IF;
  o:=data->'receipt';
 END IF;
 IF gs IS NULL OR os IS NULL THEN
  reason:='OWNER_SELECTED_N12_SOURCES_REQUIRED';
  IF gs IS NULL THEN missing:=array_append(missing,'OWNER_SELECTED_GSC_PAGE_REPORT');END IF;
  IF os IS NULL THEN missing:=array_append(missing,'OWNER_SELECTED_OPENSEO_AUDIT');END IF;
 ELSIF m->>'scope' IS DISTINCT FROM 'OVERALL' OR m->>'searchType' IS DISTINCT FROM 'WEB' THEN reason:='N12_GSC_SCOPE_INCOMPATIBLE';missing:=array_append(missing,'GSC_WEB_OVERALL_PAGE_SCOPE');
 ELSIF m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb OR (m->>'endDate')::date-(m->>'startDate')::date<>89 OR report_end>(gs->>'importedAt')::timestamptz OR report_end>p.created_at OR (m->>'endDate')::date>=(p.created_at AT TIME ZONE 'America/Los_Angeles')::date OR gs->'observationAt'='null'::jsonb THEN reason:='N12_GSC_PERIOD_NOT_DECLARED_COMPLETE';missing:=array_append(missing,'COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD');
 ELSIF m->'countryEquals' IS DISTINCT FROM 'null'::jsonb OR m->'deviceEquals' IS DISTINCT FROM 'null'::jsonb OR m->'pageEqualsSha256' IS DISTINCT FROM 'null'::jsonb THEN reason:='N12_GSC_DECLARED_FILTERS_PRESENT';missing:=array_append(missing,'GSC_FILTER_FREE_OWNER_DECLARATION');
 ELSIF gs->>'freshness' IS DISTINCT FROM 'FRESH' OR os->>'freshness' IS DISTINCT FROM 'FRESH' THEN
  reason:='N12_FRESH_SOURCES_REQUIRED';
  IF gs->>'freshness' IS DISTINCT FROM 'FRESH' THEN missing:=array_append(missing,'FRESH_GSC_PAGE_REPORT');END IF;
  IF os->>'freshness' IS DISTINCT FROM 'FRESH' THEN missing:=array_append(missing,'FRESH_OPENSEO_AUDIT');END IF;
 ELSE
  derived:=s6ar_pair_rows(q,o,(gs->>'importedAt')::timestamptz,(os->>'importedAt')::timestamptz,p.created_at,p.max_age_days,NULL,NULL);
  matched:=(derived->>'matched')::int;
  IF matched=0 THEN reason:='NO_RETAINED_N12_ENCODED_ZERO_PAGE_PAIR';missing:=array_append(missing,'RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS');
  ELSE
   reason:='RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS';
   FOR pair IN SELECT j FROM jsonb_array_elements(derived->'rows') WITH ORDINALITY t(j,ord) ORDER BY ord LOOP
    refs:=refs||jsonb_build_array(jsonb_build_object('source','GSC_PAGE_CSV','importId',gs->>'importId','kind','GSC_N12_PAGE_ROW','ordinal',(pair#>>'{gscN12PageRow,pageOrdinal}')::int),jsonb_build_object('source','OPENSEO','importId',os->>'importId','kind','OPENSEO_N12_PAGE_ROW','ordinal',(pair#>>'{openSeoN12PageRow,pageOrdinal}')::int));
   END LOOP;
   IF jsonb_array_length(refs)<>least(matched,100) OR matched NOT BETWEEN 2 AND 1000 OR matched%2<>0 THEN RAISE EXCEPTION 'S6ar exact pair prefix';END IF;
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',matched,'omitted',greatest(0,matched-100),'refs',refs);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

CREATE OR REPLACE FUNCTION s6aq_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE r jsonb;s jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 v083_rev:=s6ar_prior_revision(p);
 IF v083_rev IS DISTINCT FROM 'stored-import-evaluator-v39' THEN RETURN v083_rev;END IF;
 IF p.rule_ids IS NULL OR p.sources IS NULL THEN RAISE EXCEPTION 'S6aq invalid original selector';END IF;
 v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);r:=s6aq_residual_rules(v083_rev,v083_rules);
 -- Rule-priority branches do not inspect sources; preserve the original error for any non-array input.
 IF jsonb_typeof(p.sources) IS DISTINCT FROM 'array' THEN PERFORM jsonb_array_elements(p.sources);END IF;
 IF r ? 'N-09' THEN RETURN 'stored-import-evaluator-v38';END IF;
 IF r ? 'S-07' THEN RETURN 'stored-import-evaluator-v37';
 ELSIF r ? 'S-17' THEN RETURN 'stored-import-evaluator-v36';
 ELSIF r ? 'F-09' THEN RETURN 'stored-import-evaluator-v35';
 ELSIF r ? 'S-06' THEN RETURN 'stored-import-evaluator-v34';
 ELSIF r ? 'N-04' THEN RETURN 'stored-import-evaluator-v33';
 ELSIF r ? 'N-15' THEN RETURN 'stored-import-evaluator-v32';
 ELSIF r ? 'N-14' THEN RETURN 'stored-import-evaluator-v31';
 ELSIF r ? 'N-03' THEN RETURN 'stored-import-evaluator-v30';
 ELSIF r ? 'N-01' THEN RETURN 'stored-import-evaluator-v29';
 ELSIF r ? 'N-26' THEN RETURN 'stored-import-evaluator-v28';
 ELSIF r ? 'M-63' THEN RETURN 'stored-import-evaluator-v27';
 ELSIF r ? 'M-56' THEN RETURN 'stored-import-evaluator-v26';
 ELSIF r ? 'N-10' THEN RETURN 'stored-import-evaluator-v25';
 ELSIF r ? 'M-70' THEN RETURN 'stored-import-evaluator-v24';
 ELSIF r ? 'S-02' THEN RETURN 'stored-import-evaluator-v23';
 ELSIF r ? 'S-01' THEN RETURN 'stored-import-evaluator-v22';
 ELSIF r ? 'M-68' THEN RETURN 'stored-import-evaluator-v21';
 ELSIF r ? 'F-06' THEN RETURN 'stored-import-evaluator-v20';
 ELSIF r ? 'M-66' THEN RETURN 'stored-import-evaluator-v19';
 ELSIF r ? 'M-65' THEN RETURN 'stored-import-evaluator-v18';
 ELSIF r ? 'M-07' THEN RETURN 'stored-import-evaluator-v17';
 ELSIF r ? 'M-X8' THEN RETURN 'stored-import-evaluator-v16';
 ELSIF r ? 'S-12' THEN RETURN 'stored-import-evaluator-v15';
 ELSIF r ?| ARRAY['N-44','N-45','N-46'] THEN RETURN 'stored-import-evaluator-v14';
 ELSIF r ?| ARRAY['M-76','F-12','N-43'] THEN RETURN 'stored-import-evaluator-v13';
 ELSIF r ? 'M-23' THEN RETURN 'stored-import-evaluator-v12';
 ELSIF r ?| ARRAY['M-18','M-19','M-25'] THEN RETURN 'stored-import-evaluator-v11';
 ELSIF r ? 'F-17' THEN RETURN 'stored-import-evaluator-v10';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6k_new_rule(j)) THEN RETURN 'stored-import-evaluator-v9';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6j_new_rule(j)) THEN RETURN 'stored-import-evaluator-v8';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6i_new_rule(j)) THEN RETURN 'stored-import-evaluator-v7';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6h_new_rule(j)) THEN RETURN 'stored-import-evaluator-v6';
 END IF;
 v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO s FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 RETURN CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2'
 ELSE 'stored-import-evaluator-v1' END;
END $$;

CREATE OR REPLACE FUNCTION s6aq_bound_source(p s6_stored_plan,run_id uuid) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;im s3_har_http_comparison_import%ROWTYPE;pr s3_har_http_comparison_preview%ROWTYPE;r jsonb;origin_sha text;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision NOT IN ('stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') THEN RAISE EXCEPTION 'S6aq exact plan identity';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
 IF v083_rev IS DISTINCT FROM 'stored-import-evaluator-v39' OR NOT v083_rules ?| ARRAY['M-24','M-X3'] THEN RAISE EXCEPTION 'S6aq exact prior identity';END IF;
 IF run_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM s6_stored_run b WHERE (b.workspace_id,b.project_id,b.id,b.plan_id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,run_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id())) THEN RAISE EXCEPTION 'S6aq wrong creation transaction';END IF;
 IF run_id IS NULL THEN
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  PERFORM s6aq_residual_sources(v083_rev,v083_rules,v083_sources);
 ELSE
  -- In same creation, full source-only Q was proved and N12 removes only PAGE/O.
  -- H cannot be removed or substituted by that projection.
  v083_sources:=v084_sources;
 END IF;
 SELECT j INTO src FROM jsonb_array_elements(v083_sources) j WHERE j->>'source'='HAR_HTTP_COMPARISON_OWNER';
 IF NOT FOUND THEN RETURN NULL;END IF;
 IF run_id IS NULL THEN
  data:=s6aq_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6aq frozen original snapshot';END IF;
  RETURN data;
 END IF;
 -- The actual same-creation run above already proved the full original V081
 -- immutable graph, all source snapshots and the prior selector. This compact
 -- leaf binds the same immutable originals; independent COMMIT/read still prove all.
 SELECT * INTO im FROM s3_har_http_comparison_import WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,(src->>'importId')::uuid);
 IF NOT FOUND THEN RAISE EXCEPTION 'S6aq compact original import';END IF;
 SELECT * INTO pr FROM s3_har_http_comparison_preview WHERE (workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by)=(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by);
 IF NOT FOUND THEN RAISE EXCEPTION 'S6aq compact original preview';END IF;
 r:=pr.receipt #> ARRAY[]::text[];pr.receipt:=r;origin_sha:=s6ap_har_http_comparison_origin_sha(pr.workspace_id,pr.project_id,pr.config_version_id);
 IF im.config_version_id IS DISTINCT FROM p.config_version_id OR im.catalog_version IS DISTINCT FROM p.catalog_version OR origin_sha IS NULL OR pr.catalog_version IS DISTINCT FROM '2026-12-23-v1' OR pr.created_by IS NULL
 OR NOT EXISTS(SELECT 1 FROM s1_member WHERE (workspace_id,principal)=(pr.workspace_id,pr.created_by)) OR pr.created_at IS NULL OR pr.expires_at IS NULL OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.created_at>clock_timestamp() OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes'
 OR pr.file_sha256 IS DISTINCT FROM r->>'fileSha256' OR pr.native_file_sha256 IS DISTINCT FROM r->>'nativeFileSha256' OR pr.binding_sha256 IS DISTINCT FROM r->>'bindingSha256' OR pr.declaration_sha256 IS DISTINCT FROM r->>'declarationSha256'
 OR pr.preview_hash IS DISTINCT FROM s6ap_har_http_comparison_preview_digest(pr)
 OR ROW(r->>'receiptId',r->>'workspaceId',r->>'projectId',r->>'configVersionId',r->>'catalogVersionId',r->>'expectedOriginSha256') IS DISTINCT FROM ROW(pr.id::text,pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.catalog_version::text,origin_sha)
 OR ROW(pr.already_held_native_report,pr.authorized_project_scope,pr.no_personal_secrets_or_restricted_data,pr.acknowledge_unverified_and_no_coverage) IS DISTINCT FROM ROW(true,true,true,true)
 OR im.id IS NULL OR im.id=pr.id OR im.status IS DISTINCT FROM 'COMMITTED' OR im.confirm_import IS DISTINCT FROM true OR NOT coalesce(im.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false)
 OR im.created_at IS NULL OR NOT isfinite(im.created_at) OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at OR im.created_at>clock_timestamp() OR im.created_at>p.created_at OR im.request_sha256 IS DISTINCT FROM s6ap_har_http_comparison_request_digest(im)
 OR src->>'configVersionId' IS DISTINCT FROM im.config_version_id::text OR src->>'normalizedSha256' IS DISTINCT FROM r->>'normalizedSha256' OR src->>'importedAt' IS DISTINCT FROM s3m_ai_referral_time(im.created_at) OR (src->'receiptSummary')::text COLLATE "C" IS DISTINCT FROM (r-'pairs')::text COLLATE "C" THEN RAISE EXCEPTION 'S6aq compact original identity';END IF;
 RETURN jsonb_build_object('source',src,'receipt',r,'proof',jsonb_build_object('previewId',pr.id,'previewCreatedAt',s3m_ai_referral_time(pr.created_at),'previewExpiresAt',s3m_ai_referral_time(pr.expires_at),'previewHash',pr.preview_hash,'importCreatedAt',s3m_ai_referral_time(im.created_at),'requestSha256',im.request_sha256));
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6ao_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE r jsonb;s jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev IS DISTINCT FROM 'stored-import-evaluator-v38' THEN RETURN v082_rev;END IF;
 IF v082_rules IS NULL OR v082_sources IS NULL THEN RAISE EXCEPTION 'S6ao invalid original selector';END IF;
 s:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
 r:=s6ao_residual_rules(v082_rev,v082_rules);
 IF r ? 'S-07' THEN RETURN 'stored-import-evaluator-v37';
 ELSIF r ? 'S-17' THEN RETURN 'stored-import-evaluator-v36';
 ELSIF r ? 'F-09' THEN RETURN 'stored-import-evaluator-v35';
 ELSIF r ? 'S-06' THEN RETURN 'stored-import-evaluator-v34';
 ELSIF r ? 'N-04' THEN RETURN 'stored-import-evaluator-v33';
 ELSIF r ? 'N-15' THEN RETURN 'stored-import-evaluator-v32';
 ELSIF r ? 'N-14' THEN RETURN 'stored-import-evaluator-v31';
 ELSIF r ? 'N-03' THEN RETURN 'stored-import-evaluator-v30';
 ELSIF r ? 'N-01' THEN RETURN 'stored-import-evaluator-v29';
 ELSIF r ? 'N-26' THEN RETURN 'stored-import-evaluator-v28';
 ELSIF r ? 'M-63' THEN RETURN 'stored-import-evaluator-v27';
 ELSIF r ? 'M-56' THEN RETURN 'stored-import-evaluator-v26';
 ELSIF r ? 'N-10' THEN RETURN 'stored-import-evaluator-v25';
 ELSIF r ? 'M-70' THEN RETURN 'stored-import-evaluator-v24';
 ELSIF r ? 'S-02' THEN RETURN 'stored-import-evaluator-v23';
 ELSIF r ? 'S-01' THEN RETURN 'stored-import-evaluator-v22';
 ELSIF r ? 'M-68' THEN RETURN 'stored-import-evaluator-v21';
 ELSIF r ? 'F-06' THEN RETURN 'stored-import-evaluator-v20';
 ELSIF r ? 'M-66' THEN RETURN 'stored-import-evaluator-v19';
 ELSIF r ? 'M-65' THEN RETURN 'stored-import-evaluator-v18';
 ELSIF r ? 'M-07' THEN RETURN 'stored-import-evaluator-v17';
 ELSIF r ? 'M-X8' THEN RETURN 'stored-import-evaluator-v16';
 ELSIF r ? 'S-12' THEN RETURN 'stored-import-evaluator-v15';
 ELSIF r ?| ARRAY['N-44','N-45','N-46'] THEN RETURN 'stored-import-evaluator-v14';
 ELSIF r ?| ARRAY['M-76','F-12','N-43'] THEN RETURN 'stored-import-evaluator-v13';
 ELSIF r ? 'M-23' THEN RETURN 'stored-import-evaluator-v12';
 ELSIF r ?| ARRAY['M-18','M-19','M-25'] THEN RETURN 'stored-import-evaluator-v11';
 ELSIF r ? 'F-17' THEN RETURN 'stored-import-evaluator-v10';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6k_new_rule(j)) THEN RETURN 'stored-import-evaluator-v9';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6j_new_rule(j)) THEN RETURN 'stored-import-evaluator-v8';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6i_new_rule(j)) THEN RETURN 'stored-import-evaluator-v7';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6h_new_rule(j)) THEN RETURN 'stored-import-evaluator-v6';
 END IF;
 RETURN CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2'
 ELSE 'stored-import-evaluator-v1' END;
END $$;


CREATE OR REPLACE FUNCTION s6ao_bound_sources(p s6_stored_plan,run_id uuid) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;j jsonb;s jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR v082_rev IS DISTINCT FROM 'stored-import-evaluator-v38' OR NOT v082_rules ? 'N-09' THEN RAISE EXCEPTION 'S6ao exact plan identity';END IF;
 IF run_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM s6_stored_run r WHERE (r.workspace_id,r.project_id,r.id,r.plan_id,r.plan_hash,r.created_by,r.creation_txid)=(p.workspace_id,p.project_id,run_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id())) THEN RAISE EXCEPTION 'S6ao wrong creation transaction';END IF;
 PERFORM s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
 FOR src IN SELECT value FROM jsonb_array_elements(v082_sources) LOOP
 IF src->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN
  IF run_id IS NULL THEN j:=s6ao_joint_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);ELSE
  DECLARE w uuid:=p.workspace_id;pid uuid:=p.project_id;c uuid:=p.config_version_id;i uuid:=(src->>'importId')::uuid;at_time timestamptz:=p.created_at;max_age int:=p.max_age_days;strict_current boolean:=false;
DECLARE pr s3_gsc_joint_preview%ROWTYPE;imp s3_gsc_joint_import%ROWTYPE;data jsonb;domain text;observed timestamptz;fresh text;meta jsonb;
BEGIN
 IF strict_current IS NULL OR max_age IS NULL OR max_age NOT BETWEEN 1 AND 90 OR at_time IS NULL OR NOT isfinite(at_time) THEN RAISE EXCEPTION 'S6 joint source unavailable'; END IF;
 SELECT * INTO imp FROM s3_gsc_joint_import WHERE (workspace_id,project_id,id)=(w,pid,i);
 IF NOT FOUND THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
 SELECT * INTO pr FROM s3_gsc_joint_preview WHERE (workspace_id,project_id,id)=(w,pid,imp.preview_id);
 IF NOT FOUND OR imp.confirm_owner_upload IS DISTINCT FROM true OR NOT coalesce(imp.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false) OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR NOT isfinite(imp.created_at) OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes' OR pr.catalog_version<>'2026-12-23-v1' OR pr.preview_hash IS DISTINCT FROM imp.preview_hash
  OR imp.created_by IS DISTINCT FROM pr.created_by OR imp.created_at<pr.created_at OR imp.created_at>=pr.expires_at OR imp.created_at>at_time
  OR imp.request_sha256 IS DISTINCT FROM encode(sha256(s3f_digest_field('gsc-query-page-day-confirm-v1')||s3f_digest_field(w::text)||s3f_digest_field(pid::text)||s3f_digest_field(imp.created_by)||s3f_digest_field(imp.preview_id::text)||s3f_digest_field(imp.preview_hash)||s3f_digest_field('true')),'hex')
 THEN RAISE EXCEPTION 'S6 joint source unavailable or config mismatch';END IF;
 SELECT substring(payload->>'siteUrl' FROM '^https?://([^/:?#]+)') INTO domain FROM s1_config WHERE (workspace_id,project_id,id)=(w,pid,pr.config_version_id);
 IF NOT FOUND OR pr.expected_domain IS DISTINCT FROM domain
 THEN RAISE EXCEPTION 'S6 joint source unavailable or config mismatch';END IF;
 data:=pr.receipt;
 IF ROW(data->>'workspaceId',data->>'projectId',data->>'configVersionId',data->>'catalogVersionId',data->>'expectedDomain') IS DISTINCT FROM ROW(w::text,pid::text,c::text,pr.catalog_version::text,domain) THEN RAISE EXCEPTION 'S6ao compact joint identity';END IF;
 IF pr.preview_hash IS DISTINCT FROM data->>'normalizedSha256' THEN RAISE EXCEPTION 'S6 joint source immutable digest mismatch';END IF;
 observed:=(((data->>'dateEnd')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 IF observed IS NULL OR observed>imp.created_at OR observed>at_time THEN RAISE EXCEPTION 'S6 joint source invalid observation time';END IF;
 IF pr.config_version_id IS DISTINCT FROM c OR (strict_current AND c IS DISTINCT FROM (SELECT current_config_id FROM s1_project WHERE (workspace_id,id)=(w,pid))) THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
 fresh:=CASE WHEN extract(epoch FROM at_time-observed)>max_age*86400 THEN 'STALE' ELSE 'FRESH' END;
 meta:=jsonb_build_object('source','GSC_QUERY_PAGE_DAY_CSV','importId',i,'configVersionId',c,'sourceVersion',data->>'sourceVersion',
  'normalizerRevision',data->>'revision','bindingRevision',s6i_declaration_digest(data),'normalizedSha256',pr.preview_hash,
  'importedAt',to_char(imp.created_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
  'observationAt',to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'ageBasis','OWNER_DECLARED_REPORT_END','freshness',fresh,
  'sourceTrust',data->>'sourceTrust','propertySha256',data->>'sitePropertySha256','expectedDomain',domain,'propertyKind',data->>'propertyKind',
  'searchType',data->>'searchType','scope',data->>'scope','startDate',data->>'dateStart','endDate',data->>'dateEnd','country',data->>'country','device',data->>'device',
  'ownerDeclaredFinal',true,'sourceTimeZone',data->>'sourceTimeZone','grain',data->>'grain','dataStateDeclared',data->>'dataStateDeclared',
  'confirmOnlyDeclaredFilters',data->'confirmOnlyDeclaredFilters','csvFormatRevision',data->>'csvFormatRevision','reportedCtrConsistencyVerified',data->'reportedCtrConsistencyVerified',
  'populationCoverageKnown',data->'populationCoverageKnown','authorizesMetricPass',data->'authorizesMetricPass');
 j:=jsonb_build_object('source',meta,'receipt',data,'confirmation',jsonb_build_object('importId',i,'previewHash',pr.preview_hash,'confirmOwnerUpload',true,
  'previewCreatedAt',to_char(pr.created_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'importedAt',to_char(imp.created_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"')));
END;
  END IF;
  IF (j->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ao original joint snapshot';END IF;
 ELSIF src->>'source'='SERP_ADVANCED_OWNER' THEN
  IF run_id IS NULL THEN s:=s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);ELSE
  DECLARE ws uuid:=p.workspace_id;pid uuid:=p.project_id;cfg uuid:=p.config_version_id;cat text:=p.catalog_version;i uuid:=(src->>'importId')::uuid;plan_at timestamptz:=p.created_at;max_age int:=p.max_age_days;strict_current boolean:=false;
DECLARE im s3o_serp_advanced_import%ROWTYPE;pr s3o_serp_advanced_preview%ROWTYPE;r jsonb;observed timestamptz;fresh text;meta jsonb;host_sha text;origin_sha text;
BEGIN
 IF strict_current IS NULL OR plan_at IS NULL OR NOT isfinite(plan_at) OR max_age IS NULL OR max_age NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 SELECT * INTO im FROM s3o_serp_advanced_import WHERE (workspace_id,project_id,id)=(ws,pid,i);
 IF NOT FOUND THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
 BEGIN
  SELECT * INTO pr FROM s3o_serp_advanced_preview WHERE (workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by)=(ws,pid,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by);
  IF NOT FOUND OR cat<>'2026-12-23-v1' OR im.created_at>plan_at THEN RAISE EXCEPTION 'S6ao original immutable SERP proof';END IF;
  origin_sha:=s3o_serp_advanced_origin_sha(pr.workspace_id,pr.project_id,pr.config_version_id);
 IF origin_sha IS NULL OR pr.catalog_version<>'2026-12-23-v1' OR pr.created_at IS NULL OR pr.expires_at IS NULL OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.created_at>clock_timestamp() OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes'
 OR pr.file_sha256 IS DISTINCT FROM pr.receipt->>'fileSha256' OR pr.native_file_sha256 IS DISTINCT FROM pr.receipt->>'nativeFileSha256' OR pr.binding_sha256 IS DISTINCT FROM pr.receipt->>'bindingSha256' OR pr.declaration_sha256 IS DISTINCT FROM pr.receipt->>'declarationSha256'
 OR pr.preview_hash IS DISTINCT FROM s3o_serp_advanced_preview_digest(pr) THEN RAISE EXCEPTION 'S3o preview envelope';END IF;
 IF ROW(pr.receipt->>'receiptId',pr.receipt->>'workspaceId',pr.receipt->>'projectId',pr.receipt->>'configVersionId',pr.receipt->>'catalogVersionId',pr.receipt->>'expectedOriginSha256') IS DISTINCT FROM ROW(pr.id::text,pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.catalog_version::text,origin_sha) OR ROW(pr.already_held_native_report,pr.authorized_project_scope,pr.no_personal_secrets_or_restricted_data,pr.acknowledge_unverified_and_no_coverage) IS DISTINCT FROM ROW(true,true,true,true) THEN RAISE EXCEPTION 'S6ao compact SERP identity';END IF;
 IF ROW(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by)
 IS DISTINCT FROM ROW(pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)
 OR im.id IS NULL OR im.id=pr.id OR im.status IS DISTINCT FROM 'COMMITTED' OR im.confirm_import IS DISTINCT FROM true OR NOT coalesce(im.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false)
 OR im.created_at IS NULL OR NOT isfinite(im.created_at) OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at OR im.created_at>clock_timestamp() OR im.request_sha256 IS DISTINCT FROM s3o_serp_advanced_request_digest(im) THEN RAISE EXCEPTION 'S3o import envelope';END IF;

  r:=pr.receipt;observed:=s3o_serp_advanced_observed_time(r,'observedAt');host_sha:=s6p_declared_project_host_sha(ws,pid,im.config_version_id);
  IF host_sha IS NULL OR host_sha='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855' OR observed>pr.created_at OR observed>plan_at OR s3n_browser_comparison_time(r,'parsedAt')>pr.created_at THEN RAISE EXCEPTION 'S6p immutable time/scope';END IF;
  IF im.config_version_id IS DISTINCT FROM cfg OR (strict_current AND NOT EXISTS(SELECT 1 FROM s1_project WHERE (workspace_id,id,current_config_id)=(ws,pid,cfg))) THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
  fresh:=CASE WHEN observed<plan_at-make_interval(secs=>least(max_age,30)*86400) THEN 'STALE' ELSE 'FRESH' END;
  meta:=jsonb_build_object('source','SERP_ADVANCED_OWNER','importId',i,'configVersionId',cfg,'sourceVersion',r->'sourceVersion','normalizerRevision',r->'normalizerRevision','bindingRevision',r->'bindingRevision','normalizedSha256',r->'normalizedSha256','importedAt',s3m_ai_referral_time(im.created_at),'observationAt',s3m_ai_referral_time(observed),'ageBasis','OWNER_DECLARED_SERP_OBSERVATION','freshness',fresh,'sourceTrust',r->'sourceTrust','declaredProjectHostSha256',host_sha,'receipt',r-'items');
  s:=jsonb_build_object('source',meta,'receipt',r,'proof',jsonb_build_object('previewId',pr.id,'previewCreatedAt',s3m_ai_referral_time(pr.created_at),'previewExpiresAt',s3m_ai_referral_time(pr.expires_at),'previewHash',pr.preview_hash,'importCreatedAt',s3m_ai_referral_time(im.created_at),'requestSha256',im.request_sha256));

 END;END;
  END IF;
  IF (s->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ao original SERP snapshot';END IF;
 END IF;
 END LOOP;
 PERFORM s6ao_n09_policy(p.n09_policy,j->'source',s->'source');
 RETURN jsonb_build_object('joint',j,'serp',s);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6an_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE r jsonb;s jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  r:=s6ao_residual_rules(v082_rev,v082_rules);s:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF s6ao_prior_revision(p)<>'stored-import-evaluator-v37' THEN RETURN s6ao_prior_revision(p);END IF;
  s:=s6an_residual_sources('stored-import-evaluator-v37',r,s);r:=s6an_residual_rules('stored-import-evaluator-v37',r);
 ELSE
 IF v082_rev IS DISTINCT FROM 'stored-import-evaluator-v37' THEN RETURN v082_rev;END IF;
 IF v082_rules IS NULL OR v082_sources IS NULL THEN RAISE EXCEPTION 'S6an invalid original selector';END IF;
 s:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
 r:=s6an_residual_rules(v082_rev,v082_rules);END IF;
 IF r ? 'S-17' THEN RETURN 'stored-import-evaluator-v36';
 ELSIF r ? 'F-09' THEN RETURN 'stored-import-evaluator-v35';
 ELSIF r ? 'S-06' THEN RETURN 'stored-import-evaluator-v34';
 ELSIF r ? 'N-04' THEN RETURN 'stored-import-evaluator-v33';
 ELSIF r ? 'N-15' THEN RETURN 'stored-import-evaluator-v32';
 ELSIF r ? 'N-14' THEN RETURN 'stored-import-evaluator-v31';
 ELSIF r ? 'N-03' THEN RETURN 'stored-import-evaluator-v30';
 ELSIF r ? 'N-01' THEN RETURN 'stored-import-evaluator-v29';
 ELSIF r ? 'N-26' THEN RETURN 'stored-import-evaluator-v28';
 ELSIF r ? 'M-63' THEN RETURN 'stored-import-evaluator-v27';
 ELSIF r ? 'M-56' THEN RETURN 'stored-import-evaluator-v26';
 ELSIF r ? 'N-10' THEN RETURN 'stored-import-evaluator-v25';
 ELSIF r ? 'M-70' THEN RETURN 'stored-import-evaluator-v24';
 ELSIF r ? 'S-02' THEN RETURN 'stored-import-evaluator-v23';
 ELSIF r ? 'S-01' THEN RETURN 'stored-import-evaluator-v22';
 ELSIF r ? 'M-68' THEN RETURN 'stored-import-evaluator-v21';
 ELSIF r ? 'F-06' THEN RETURN 'stored-import-evaluator-v20';
 ELSIF r ? 'M-66' THEN RETURN 'stored-import-evaluator-v19';
 ELSIF r ? 'M-65' THEN RETURN 'stored-import-evaluator-v18';
 ELSIF r ? 'M-07' THEN RETURN 'stored-import-evaluator-v17';
 ELSIF r ? 'M-X8' THEN RETURN 'stored-import-evaluator-v16';
 ELSIF r ? 'S-12' THEN RETURN 'stored-import-evaluator-v15';
 ELSIF r ?| ARRAY['N-44','N-45','N-46'] THEN RETURN 'stored-import-evaluator-v14';
 ELSIF r ?| ARRAY['M-76','F-12','N-43'] THEN RETURN 'stored-import-evaluator-v13';
 ELSIF r ? 'M-23' THEN RETURN 'stored-import-evaluator-v12';
 ELSIF r ?| ARRAY['M-18','M-19','M-25'] THEN RETURN 'stored-import-evaluator-v11';
 ELSIF r ? 'F-17' THEN RETURN 'stored-import-evaluator-v10';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6k_new_rule(j)) THEN RETURN 'stored-import-evaluator-v9';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6j_new_rule(j)) THEN RETURN 'stored-import-evaluator-v8';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6i_new_rule(j)) THEN RETURN 'stored-import-evaluator-v7';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6h_new_rule(j)) THEN RETURN 'stored-import-evaluator-v6';
 END IF;
 RETURN CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2'
 ELSE 'stored-import-evaluator-v1' END;
END $$;


CREATE OR REPLACE FUNCTION s6an_bound_lighthouse(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR (v082_rev IS DISTINCT FROM 'stored-import-evaluator-v37' AND (v082_rev IS DISTINCT FROM 'stored-import-evaluator-v38' OR s6ao_prior_revision(p) IS DISTINCT FROM 'stored-import-evaluator-v37')) OR NOT v082_rules ? 'S-07' THEN RAISE EXCEPTION 'S6an exact plan identity';END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN PERFORM s6an_residual_sources('stored-import-evaluator-v37',s6ao_residual_rules(v082_rev,v082_rules),s6ao_residual_sources(v082_rev,v082_rules,v082_sources));ELSE PERFORM s6an_residual_sources(v082_rev,v082_rules,v082_sources);END IF;
 SELECT j INTO src FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT';
 IF src IS NULL THEN RETURN NULL;END IF;
 data:=s6an_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
 IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6an frozen original snapshot';END IF;
 RETURN data;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6am_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE r jsonb;s jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  r:=s6ao_residual_rules(v082_rev,v082_rules);s:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF s6ao_prior_revision(p)='stored-import-evaluator-v37' THEN
   IF s6an_prior_revision(p)<>'stored-import-evaluator-v36' THEN RETURN s6an_prior_revision(p);END IF;
   s:=s6an_residual_sources('stored-import-evaluator-v37',r,s);r:=s6an_residual_rules('stored-import-evaluator-v37',r);
  ELSIF s6ao_prior_revision(p)<>'stored-import-evaluator-v36' THEN RETURN s6ao_prior_revision(p);END IF;
  s:=s6am_residual_sources('stored-import-evaluator-v36',r,s);r:=s6am_residual_rules('stored-import-evaluator-v36',r);
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  IF s6an_prior_revision(p)<>'stored-import-evaluator-v36' THEN RETURN s6an_prior_revision(p);END IF;
  s:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);r:=s6an_residual_rules(v082_rev,v082_rules);
  s:=s6am_residual_sources('stored-import-evaluator-v36',r,s);r:=s6am_residual_rules('stored-import-evaluator-v36',r);
 ELSE
  IF v082_rev IS DISTINCT FROM 'stored-import-evaluator-v36' THEN RETURN v082_rev;END IF;
  IF v082_rules IS NULL OR v082_sources IS NULL THEN RAISE EXCEPTION 'S6am invalid original selector';END IF;
  s:=s6am_residual_sources(v082_rev,v082_rules,v082_sources);
  r:=s6am_residual_rules(v082_rev,v082_rules);
 END IF;
 IF r ? 'F-09' THEN RETURN 'stored-import-evaluator-v35';
 ELSIF r ? 'S-06' THEN RETURN 'stored-import-evaluator-v34';
 ELSIF r ? 'N-04' THEN RETURN 'stored-import-evaluator-v33';
 ELSIF r ? 'N-15' THEN RETURN 'stored-import-evaluator-v32';
 ELSIF r ? 'N-14' THEN RETURN 'stored-import-evaluator-v31';
 ELSIF r ? 'N-03' THEN RETURN 'stored-import-evaluator-v30';
 ELSIF r ? 'N-01' THEN RETURN 'stored-import-evaluator-v29';
 ELSIF r ? 'N-26' THEN RETURN 'stored-import-evaluator-v28';
 ELSIF r ? 'M-63' THEN RETURN 'stored-import-evaluator-v27';
 ELSIF r ? 'M-56' THEN RETURN 'stored-import-evaluator-v26';
 ELSIF r ? 'N-10' THEN RETURN 'stored-import-evaluator-v25';
 ELSIF r ? 'M-70' THEN RETURN 'stored-import-evaluator-v24';
 ELSIF r ? 'S-02' THEN RETURN 'stored-import-evaluator-v23';
 ELSIF r ? 'S-01' THEN RETURN 'stored-import-evaluator-v22';
 ELSIF r ? 'M-68' THEN RETURN 'stored-import-evaluator-v21';
 ELSIF r ? 'F-06' THEN RETURN 'stored-import-evaluator-v20';
 ELSIF r ? 'M-66' THEN RETURN 'stored-import-evaluator-v19';
 ELSIF r ? 'M-65' THEN RETURN 'stored-import-evaluator-v18';
 ELSIF r ? 'M-07' THEN RETURN 'stored-import-evaluator-v17';
 ELSIF r ? 'M-X8' THEN RETURN 'stored-import-evaluator-v16';
 ELSIF r ? 'S-12' THEN RETURN 'stored-import-evaluator-v15';
 ELSIF r ?| ARRAY['N-44','N-45','N-46'] THEN RETURN 'stored-import-evaluator-v14';
 ELSIF r ?| ARRAY['M-76','F-12','N-43'] THEN RETURN 'stored-import-evaluator-v13';
 ELSIF r ? 'M-23' THEN RETURN 'stored-import-evaluator-v12';
 ELSIF r ?| ARRAY['M-18','M-19','M-25'] THEN RETURN 'stored-import-evaluator-v11';
 ELSIF r ? 'F-17' THEN RETURN 'stored-import-evaluator-v10';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6k_new_rule(j)) THEN RETURN 'stored-import-evaluator-v9';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6j_new_rule(j)) THEN RETURN 'stored-import-evaluator-v8';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6i_new_rule(j)) THEN RETURN 'stored-import-evaluator-v7';
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6h_new_rule(j)) THEN RETURN 'stored-import-evaluator-v6';
 END IF;
 RETURN CASE WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(r) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2'
 ELSE 'stored-import-evaluator-v1' END;
END $$;


CREATE OR REPLACE FUNCTION s6am_bound_crawlseo(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;imp s3_crawlseo_import%ROWTYPE;res s3_crawlseo_result%ROWTYPE;fresh text;meta jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR ((v082_rev NOT IN ('stored-import-evaluator-v36','stored-import-evaluator-v37') OR (v082_rev='stored-import-evaluator-v37' AND s6an_prior_revision(p) IS DISTINCT FROM 'stored-import-evaluator-v36')) AND NOT (v082_rev='stored-import-evaluator-v38' AND (s6ao_prior_revision(p)='stored-import-evaluator-v36' OR (s6ao_prior_revision(p)='stored-import-evaluator-v37' AND s6an_prior_revision(p)='stored-import-evaluator-v36')))) OR NOT v082_rules ? 'S-17' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6am compact actual plan identity';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='CRAWLSEO')>1 THEN RAISE EXCEPTION 'S6am explicit CrawlSEO count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='CRAWLSEO';
 IF NOT FOUND THEN
  IF jsonb_array_length(CASE WHEN v082_rev='stored-import-evaluator-v38' THEN v082_rules-ARRAY['N-09','S-17','S-07'] WHEN v082_rev='stored-import-evaluator-v37' THEN v082_rules-ARRAY['S-17','S-07'] ELSE v082_rules-'S-17' END)=0 THEN RAISE EXCEPTION 'S6am required CrawlSEO';END IF;
  RETURN NULL;
 END IF;
 SELECT * INTO imp FROM s3_crawlseo_import WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,(src->>'importId')::uuid);
 IF NOT FOUND OR imp.status IS DISTINCT FROM 'COMPLETED' OR imp.attempt<>1 OR imp.config_version_id IS DISTINCT FROM p.config_version_id OR imp.source_version IS DISTINCT FROM 'v0.4.0' OR imp.finished_at IS NULL OR NOT isfinite(imp.finished_at) OR imp.finished_at>p.created_at OR imp.request_sha256 IS DISTINCT FROM s3_crawlseo_request_digest(imp)
 OR imp.expected_domain IS DISTINCT FROM (SELECT substring(payload->>'siteUrl' FROM '^https?://([a-z0-9.-]+)/') FROM s1_config WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.config_version_id)) THEN RAISE EXCEPTION 'S6am compact original import';END IF;
 SELECT * INTO res FROM s3_crawlseo_result WHERE (workspace_id,project_id,import_id)=(imp.workspace_id,imp.project_id,imp.id);
 IF NOT FOUND OR ROW(res.attempt,res.connector_id,res.binding_sha256,res.site_id,res.crawl_id,res.source_version,res.requested_limit) IS DISTINCT FROM ROW(imp.attempt,imp.connector_id,imp.binding_sha256,imp.site_id,imp.crawl_id,imp.source_version,imp.requested_limit)
 OR res.normalizer_revision IS DISTINCT FROM 'crawlseo-issues-v1' OR res.authorizes_metric_pass IS DISTINCT FROM false OR res.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256'
 OR NOT isfinite(res.crawl_started_at) OR NOT isfinite(res.crawl_finished_at) OR NOT isfinite(res.fetched_at) OR res.crawl_started_at>res.crawl_finished_at OR res.crawl_finished_at>res.fetched_at OR res.fetched_at>imp.finished_at THEN RAISE EXCEPTION 'S6am compact original receipt';END IF;
 fresh:=CASE WHEN res.crawl_finished_at<p.created_at-make_interval(secs=>p.max_age_days*86400) THEN 'STALE' ELSE 'FRESH' END;
 meta:=jsonb_build_object('source','CRAWLSEO','importId',imp.id,'configVersionId',imp.config_version_id,'sourceVersion',imp.source_version,'normalizerRevision',res.normalizer_revision,'bindingRevision',imp.binding_sha256,'normalizedSha256',res.normalized_sha256,'importedAt',to_char(imp.finished_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'observationAt',to_char(res.crawl_finished_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'ageBasis','CRAWL_FINISHED','freshness',fresh);
 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6am compact frozen original snapshot';END IF;
 RETURN s3_crawlseo_normalized(res);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6am_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;refs jsonb:='[]';matched int:=0;reason text;
DECLARE missing text[]:=ARRAY['ALERT_CONFIGURATION_VERIFICATION','ALERT_DELIVERY_TEST','ALERT_DEDUPLICATION_VERIFICATION','ALERT_SIGNATURE_OR_SMTP_TEST','CRAWL_SCHEDULE_RECONCILIATION','LIST_CRAWLS_VERIFICATION'];
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR ((v082_rev NOT IN ('stored-import-evaluator-v36','stored-import-evaluator-v37') OR (v082_rev='stored-import-evaluator-v37' AND s6an_prior_revision(p) IS DISTINCT FROM 'stored-import-evaluator-v36')) AND NOT (v082_rev='stored-import-evaluator-v38' AND (s6ao_prior_revision(p)='stored-import-evaluator-v36' OR (s6ao_prior_revision(p)='stored-import-evaluator-v37' AND s6an_prior_revision(p)='stored-import-evaluator-v36')))) OR NOT v082_rules ? 'S-17' THEN RAISE EXCEPTION 'S6am exact expected plan identity';END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN PERFORM s6am_residual_sources('stored-import-evaluator-v36',v082_rules-ARRAY['N-09','S-07'],CASE WHEN s6ao_prior_revision(p)='stored-import-evaluator-v37' THEN s6an_residual_sources('stored-import-evaluator-v37',s6ao_residual_rules(v082_rev,v082_rules),s6ao_residual_sources(v082_rev,v082_rules,v082_sources)) ELSE s6ao_residual_sources(v082_rev,v082_rules,v082_sources) END);ELSIF v082_rev='stored-import-evaluator-v37' THEN PERFORM s6am_residual_sources('stored-import-evaluator-v36',s6an_residual_rules(v082_rev,v082_rules),s6an_residual_sources(v082_rev,v082_rules,v082_sources));ELSE PERFORM s6am_residual_sources(v082_rev,v082_rules,v082_sources);END IF;
 SELECT j INTO src FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='CRAWLSEO';
 IF src IS NULL THEN reason:='OWNER_SELECTED_CRAWLSEO_IMPORT_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_CRAWLSEO_IMPORT');
 ELSE
  data:=s6am_crawlseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6am frozen original snapshot';END IF;
  IF src->>'freshness' IS DISTINCT FROM 'FRESH' THEN reason:='S17_FRESH_CRAWLSEO_REQUIRED';missing:=array_append(missing,'FRESH_CRAWLSEO_COMPLETION');
  ELSE reason:='RETAINED_CRAWLSEO_COMPLETION';matched:=1;refs:=jsonb_build_array(jsonb_build_object('source','CRAWLSEO','importId',src->>'importId','kind','CRAWLSEO_COMPLETION','ordinal',NULL));END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=1 THEN 'PARTIAL' ELSE 'NO_DATA' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',matched,'omitted',0,'refs',refs);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6m_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') THEN
  IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
  RETURN (SELECT CASE WHEN v078_rev='stored-import-evaluator-v35' THEN (
  WITH retained_selector AS MATERIALIZED (SELECT s6p_legacy_rules(v078_rev,v078_rules) AS prior_rules)
  SELECT CASE WHEN prior_rules ? 'F-17' THEN 'stored-import-evaluator-v10'
 WHEN prior_rules ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(prior_rules) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(prior_rules) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(prior_rules,s6p_legacy_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false,true) END FROM retained_selector
 ) ELSE CASE WHEN v078_rev NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN v078_rev
 WHEN s6p_legacy_rules(v078_rev,v078_rules) ? 'F-17' THEN 'stored-import-evaluator-v10'
 WHEN s6p_legacy_rules(v078_rev,v078_rules) ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6p_legacy_rules(v078_rev,v078_rules)) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6p_legacy_rules(v078_rev,v078_rules)) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(s6p_legacy_rules(v078_rev,v078_rules),s6p_legacy_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false,true) END END);
 ELSE
  RETURN (SELECT CASE WHEN v082_rev='stored-import-evaluator-v35' THEN (
  WITH retained_selector AS MATERIALIZED (SELECT s6p_legacy_rules(v082_rev,v082_rules) AS prior_rules)
  SELECT CASE WHEN prior_rules ? 'F-17' THEN 'stored-import-evaluator-v10'
 WHEN prior_rules ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(prior_rules) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(prior_rules) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(prior_rules,s6p_legacy_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false,false,true) END FROM retained_selector
 ) ELSE CASE WHEN v082_rev NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN v082_rev
 WHEN s6p_legacy_rules(v082_rev,v082_rules) ? 'F-17' THEN 'stored-import-evaluator-v10'
 WHEN s6p_legacy_rules(v082_rev,v082_rules) ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6p_legacy_rules(v082_rev,v082_rules)) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6p_legacy_rules(v082_rev,v082_rules)) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(s6p_legacy_rules(v082_rev,v082_rules),s6p_legacy_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false,false,true) END END);
 END IF;
END $$;


CREATE OR REPLACE FUNCTION s6l_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') THEN
  IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
  RETURN (SELECT CASE WHEN v078_rev='stored-import-evaluator-v35' THEN (
  WITH retained_selector AS MATERIALIZED (SELECT s6m_prior_revision(p) AS prior_revision)
  SELECT CASE WHEN prior_revision<>'stored-import-evaluator-v10' THEN prior_revision
 WHEN v078_rules ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v078_rules) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v078_rules) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(
 CASE WHEN v078_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_rules(v078_rev,v078_rules)-'F-17' ELSE v078_rules-'F-17' END,
 CASE WHEN v078_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)) ELSE v078_sources END,
 false,false,true) END FROM retained_selector
 ) ELSE CASE WHEN s6m_prior_revision(p)<>'stored-import-evaluator-v10' THEN s6m_prior_revision(p)
 WHEN v078_rules ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v078_rules) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v078_rules) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(
 CASE WHEN v078_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_rules(v078_rev,v078_rules)-'F-17' ELSE v078_rules-'F-17' END,
 CASE WHEN v078_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)) ELSE v078_sources END,
 false,false,true) END END);
 ELSE
  RETURN (SELECT CASE WHEN v082_rev='stored-import-evaluator-v35' THEN (
  WITH retained_selector AS MATERIALIZED (SELECT s6m_prior_revision(p) AS prior_revision)
  SELECT CASE WHEN prior_revision<>'stored-import-evaluator-v10' THEN prior_revision
 WHEN v082_rules ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v082_rules) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v082_rules) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(
 CASE WHEN v082_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_rules(v082_rev,v082_rules)-'F-17' ELSE v082_rules-'F-17' END,
 CASE WHEN v082_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)) ELSE v082_sources END,
 false,false,true) END FROM retained_selector
 ) ELSE CASE WHEN s6m_prior_revision(p)<>'stored-import-evaluator-v10' THEN s6m_prior_revision(p)
 WHEN v082_rules ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v082_rules) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(v082_rules) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(
 CASE WHEN v082_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_rules(v082_rev,v082_rules)-'F-17' ELSE v082_rules-'F-17' END,
 CASE WHEN v082_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6p_legacy_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)) ELSE v082_sources END,
 false,false,true) END END);
 END IF;
END $$;


CREATE OR REPLACE FUNCTION s6h_legacy_revision(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  -- Only pure immutable nested selector calls consume p in this helper.
  -- The complete original V41 selector and projection succeeded above;
  -- reuse that projected value locally, never the persisted plan/proof.
  p.evaluator_revision:=v084_rev;p.rule_ids:=v084_rules;p.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') THEN
  IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
  RETURN (SELECT CASE WHEN v078_rev='stored-import-evaluator-v35' THEN (
  WITH retained_selector AS MATERIALIZED (SELECT s6l_prior_revision(p) AS prior_revision)
  SELECT CASE WHEN prior_revision='stored-import-evaluator-v9' THEN s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false,false)
 WHEN prior_revision='stored-import-evaluator-v8' THEN s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false)
 WHEN prior_revision='stored-import-evaluator-v7' THEN s6i_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false)
 WHEN prior_revision<>'stored-import-evaluator-v6' THEN prior_revision
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v078_rev,v078_rules)) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END))) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v078_rev,v078_rules)) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END))) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END))) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END FROM retained_selector
 ) ELSE CASE WHEN s6l_prior_revision(p)='stored-import-evaluator-v9' THEN s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false,false)
 WHEN s6l_prior_revision(p)='stored-import-evaluator-v8' THEN s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false)
 WHEN s6l_prior_revision(p)='stored-import-evaluator-v7' THEN s6i_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false)
 WHEN s6l_prior_revision(p)<>'stored-import-evaluator-v6' THEN s6l_prior_revision(p)
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v078_rev,v078_rules)) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END))) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v078_rev,v078_rules)) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END))) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END))) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END END);
 ELSE
  RETURN (SELECT CASE WHEN v082_rev='stored-import-evaluator-v35' THEN (
  WITH retained_selector AS MATERIALIZED (SELECT s6l_prior_revision(p) AS prior_revision)
  SELECT CASE WHEN prior_revision='stored-import-evaluator-v9' THEN s6k_legacy_revision(s6ag_residual_rules(v082_rev,v082_rules),s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false,false,false)
 WHEN prior_revision='stored-import-evaluator-v8' THEN s6j_legacy_revision(s6ag_residual_rules(v082_rev,v082_rules),s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false,false)
 WHEN prior_revision='stored-import-evaluator-v7' THEN s6i_legacy_revision(s6ag_residual_rules(v082_rev,v082_rules),s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false)
 WHEN prior_revision<>'stored-import-evaluator-v6' THEN prior_revision
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v082_rev,v082_rules)) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END))) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v082_rev,v082_rules)) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END))) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END))) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END FROM retained_selector
 ) ELSE CASE WHEN s6l_prior_revision(p)='stored-import-evaluator-v9' THEN s6k_legacy_revision(s6ag_residual_rules(v082_rev,v082_rules),s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false,false,false)
 WHEN s6l_prior_revision(p)='stored-import-evaluator-v8' THEN s6j_legacy_revision(s6ag_residual_rules(v082_rev,v082_rules),s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false,false)
 WHEN s6l_prior_revision(p)='stored-import-evaluator-v7' THEN s6i_legacy_revision(s6ag_residual_rules(v082_rev,v082_rules),s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END)),false)
 WHEN s6l_prior_revision(p)<>'stored-import-evaluator-v6' THEN s6l_prior_revision(p)
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v082_rev,v082_rules)) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END))) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(v082_rev,v082_rules)) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END))) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(v082_rev,(CASE WHEN v082_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v082_rev,v082_rules,v082_sources) ELSE v082_sources END))) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END END);
 END IF;
END $$;


CREATE OR REPLACE FUNCTION s6d_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;DECLARE total int;DECLARE missing text[];DECLARE rs jsonb;DECLARE selected jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p THEN RAISE EXCEPTION 'S6d plan binding mismatch';END IF;
 IF NOT s6d_new_rule(rid) OR s6h_legacy_revision(p) NOT IN ('stored-import-evaluator-v4','stored-import-evaluator-v5') OR NOT v078_rules ? rid THEN RAISE EXCEPTION 'S6d invalid v4 rule';END IF;
 missing:=CASE rid
  WHEN 'M-12' THEN ARRAY['PARAMETER_POLICY','USER_CANONICAL','GOOGLE_CANONICAL','URL_INSPECTION']
  WHEN 'M-16' THEN ARRAY['CRUX_P75','DEVICE_CONTEXT','LIGHTHOUSE','VITALS_HISTORY']
  WHEN 'M-X2' THEN ARRAY['GSC_INDEX_STATUS','URL_INSPECTION','APPROVED_SITEMAP']
  WHEN 'F-03' THEN ARRAY['SCHEMA_VALIDATOR','LLMS_CONTENT','API_INVENTORY','VISIBLE_CONTENT','RELEASE_MATCH']
  WHEN 'M-V3' THEN ARRAY['CITATION_TEXT','REPEATED_RUNS','MARKET_FILTERS','CITATION_CLASSIFICATION']
  WHEN 'M-V4' THEN ARRAY['RESPONSE_TEXT','HUMAN_VERIFICATION','REPEATED_RUNS','MARKET_FILTERS']
  WHEN 'N-36' THEN ARRAY['RESPONSE_TEXT','RECOMMENDATION_REVIEW','PROMPT_CLASSIFICATION','REPEATED_RUNS']
  WHEN 'N-40' THEN ARRAY['RESPONSE_TEXT','FACT_VERIFICATION','HUMAN_VERIFICATION','REPEATED_RUNS']
  WHEN 'N-42' THEN ARRAY['RESPONSE_TEXT','PROMPT_CLASSIFICATION','BRAND_DICTIONARY','REPEATED_RUNS']
  WHEN 'A-10' THEN ARRAY['PROMPT_PLAN','EXPECTED_RUNS','LANGUAGE_CONTEXT','FAILURE_INVENTORY','REPEATED_RUNS']
  WHEN 'S-09' THEN ARRAY['CONFIGURED_MODELS','PROVIDER_AVAILABILITY','MATCHED_PROMPT','REPEATED_RUNS'] END;
 WITH data AS MATERIALIZED(
  SELECT j->>'source' AS source,(j->>'importId')::uuid AS import_id,
    s6_source_data(p.workspace_id,p.project_id,p.config_version_id,j->>'source',(j->>'importId')::uuid,p.created_at,p.max_age_days,false)->'receipt' AS receipt
  FROM jsonb_array_elements(CASE WHEN v078_rev='stored-import-evaluator-v35' THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END) j
  WHERE j->>'freshness'='FRESH' AND (
   rid='M-12' AND j->>'source' IN ('CANONRY','CRAWLSEO') OR
   rid='M-16' AND j->>'source' IN ('CRAWLSEO','OPENSEO') OR
   rid='M-X2' AND j->>'source'='OPENSEO' OR rid='F-03' AND j->>'source'='CRAWLSEO' OR
   rid IN ('M-V3','M-V4','N-36','N-40','N-42','A-10','S-09') AND j->>'source'='ELMO')
 ), witnesses AS (
  SELECT d.source,d.import_id,'PAGE'::text AS kind,x.ordinality::int AS ordinal,
   CASE rid WHEN 'M-12' THEN 'RETAINED_CANONICAL_DIFFERS' WHEN 'M-16' THEN 'RETAINED_HTTP_RESPONSE_TIME' ELSE 'IMPORTANT_URL_TECHNICAL_INDEXABILITY_CANDIDATE' END AS reason
  FROM data d CROSS JOIN LATERAL jsonb_array_elements(d.receipt->'pages') WITH ORDINALITY x(row,ordinality)
  WHERE x.row->'sameDomain'='true'::jsonb AND (
   rid='M-12' AND d.source='CANONRY' AND x.row->>'httpStatus'='200' AND x.row->'canonicalSameUrl'='false'::jsonb OR
   rid='M-16' AND d.source='OPENSEO' AND x.row->>'statusCode'='200' AND x.row->>'fetchClass'='OK' AND coalesce((x.row->>'responseTimeMs')::numeric,0)>0 OR
   rid='M-X2' AND d.source='OPENSEO' AND x.row->>'statusCode'='200' AND x.row->>'fetchClass'='OK' AND x.row->'indexable'='false'::jsonb AND p.important_url_sha256 ? (x.row->>'urlSha256'))
  UNION ALL
  SELECT d.source,d.import_id,'ISSUE',x.ordinality::int,
   CASE rid WHEN 'M-12' THEN 'PROVIDER_CANONICAL_MISSING' WHEN 'M-16' THEN 'PROVIDER_SLOW_PAGE_CANDIDATE' ELSE CASE WHEN x.row->>'type'='MISSING_SCHEMA' THEN 'PROVIDER_SCHEMA_CANDIDATE' ELSE 'PROVIDER_LLMS_CANDIDATE' END END
  FROM data d CROSS JOIN LATERAL jsonb_array_elements(d.receipt->'issues') WITH ORDINALITY x(row,ordinality)
  WHERE d.source='CRAWLSEO' AND x.row->'sameDomain'='true'::jsonb AND (
   rid='M-12' AND x.row->>'type'='MISSING_CANONICAL' OR rid='M-16' AND x.row->>'type'='SLOW_PAGE' OR
   rid='F-03' AND x.row->>'type' IN ('MISSING_SCHEMA','LLMS_TXT_INVALID','LLMS_TXT_INCOMPLETE','LLMS_FULL_DUPLICATE'))
  UNION ALL
  SELECT d.source,d.import_id,'OBSERVATION',NULL::int,
   CASE rid WHEN 'M-V3' THEN 'RETAINED_CITATION_OBSERVATION' WHEN 'M-V4' THEN 'EXPERIMENTAL_SENTIMENT_OBSERVATION' WHEN 'N-36' THEN 'RETAINED_MENTION_AND_CITATION_FLAGS'
    WHEN 'N-40' THEN 'EXPERIMENTAL_NEGATIVE_SENTIMENT_CANDIDATE' WHEN 'N-42' THEN 'PROVIDER_REPORTED_MENTION_ABSENT_CANDIDATE'
    WHEN 'A-10' THEN 'RETAINED_SAMPLE_METADATA' WHEN 'S-09' THEN 'RETAINED_MODEL_EXECUTION_OBSERVATION' END
  FROM data d CROSS JOIN LATERAL (SELECT d.receipt->'observation' AS o) a
  WHERE d.source='ELMO' AND jsonb_typeof(a.o)='object' AND (rid='A-10' OR (
   a.o->>'answerState'='TEXT_RETAINED' AND coalesce((a.o->>'answerChars')::numeric,0)>0 AND s3f_sha(a.o->'answerSha256') AND (
    rid='M-V3' AND jsonb_array_length(a.o->'citations')>0 OR
    rid='M-V4' AND a.o->>'judgeState'='RETAINED_EXPERIMENTAL' AND a.o#>'{brandAssessment,mentioned}'='true'::jsonb AND a.o#>>'{brandAssessment,sentiment}' IN ('POSITIVE','NEUTRAL','NEGATIVE','MIXED') OR
    rid='N-36' OR
    rid='N-40' AND a.o->>'judgeState'='RETAINED_EXPERIMENTAL' AND a.o#>'{brandAssessment,mentioned}'='true'::jsonb AND a.o#>>'{brandAssessment,sentiment}' IN ('NEGATIVE','MIXED') OR
    rid='N-42' AND a.o->'brandMentioned'='false'::jsonb OR
    rid='S-09' AND a.o->>'model' IN ('claude','perplexity') AND a.o->>'provider' IN ('searchapi','olostep','brightdata','oxylabs','cloro','openai-api','anthropic-api','mistral-api','gemini-api','zai-api','dataforseo','openrouter') AND jsonb_array_length(a.o->'citations')>0)))
 ), ranked AS (
  SELECT *,row_number() OVER(PARTITION BY reason ORDER BY source COLLATE "C",import_id,kind COLLATE "C",ordinal NULLS FIRST) AS category_rank FROM witnesses
 ), limited AS (
  SELECT * FROM ranked ORDER BY (category_rank=1) DESC,source COLLATE "C",import_id,kind COLLATE "C",ordinal NULLS FIRST LIMIT 100
 )
 SELECT (SELECT count(*)::int FROM witnesses),
        (SELECT coalesce(jsonb_agg(reason ORDER BY reason COLLATE "C"),'[]'::jsonb) FROM (SELECT DISTINCT reason FROM witnesses) t),
        (SELECT coalesce(jsonb_agg(jsonb_build_object('source',source,'importId',import_id,'kind',kind,'ordinal',ordinal) ORDER BY source COLLATE "C",import_id,kind COLLATE "C",ordinal NULLS FIRST),'[]'::jsonb) FROM limited)
 INTO total,rs,selected;
 IF total=0 THEN missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');rs:='["SOURCE_MISSING_OR_STALE"]'::jsonb;END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN total=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',rs,'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',total,'omitted',greatest(0,total-100),'refs',selected);
END $$;


CREATE OR REPLACE FUNCTION s6e_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;DECLARE pol jsonb;DECLARE src jsonb;DECLARE data jsonb;
DECLARE urls jsonb;DECLARE nodes jsonb;DECLARE links jsonb;DECLARE adjacency jsonb;DECLARE incoming jsonb;
DECLARE item jsonb;DECLARE link jsonb;DECLARE page jsonb;DECLARE target int;DECLARE from_page int;DECLARE to_page int;DECLARE root_page int;
DECLARE refs jsonb:='[]';DECLARE reasons text[]:='{}';DECLARE missing text[];DECLARE no_data text;
DECLARE visited boolean[];DECLARE previous_page int[];DECLARE previous_edge int[];DECLARE distances int[];
DECLARE queue int[];DECLARE head int;DECLARE here int;DECLARE next_page int;DECLARE examined int;DECLARE found_target boolean;
DECLARE cursor_page int;DECLARE total int;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6h_legacy_revision(p)<>'stored-import-evaluator-v5' OR NOT v078_rules ? rid OR s6e_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6e plan/rule binding';END IF;
 missing:=CASE rid WHEN 'M-31' THEN ARRAY['EDITOR_REVIEW','LANGUAGE_CONTEXT','TEMPLATE_INVENTORY'] WHEN 'M-38' THEN ARRAY['FULL_LINK_INVENTORY','GSC','SITEMAP_XML','TEMPLATE_CLASSIFICATION'] ELSE ARRAY['PAGINATION_INTENT','RENDERED_DOM','TARGET_HTTP_CURRENT'] END;
 SELECT j INTO pol FROM jsonb_array_elements(p.graph_policies) j WHERE j->>'ruleId'=rid;
 IF pol IS NULL THEN no_data:='GRAPH_POLICY_REQUIRED';
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_GRAPH' AND j->>'freshness'='FRESH' AND j->>'ageBasis'='SELECTED_RUN_CREATED_AT';
  IF src IS NULL THEN no_data:='FRESH_COMPATIBLE_GRAPH_REQUIRED';
  ELSE
   data:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,'CANONRY_GRAPH',(src->>'importId')::uuid,p.created_at,p.max_age_days,false)->'receipt';
   IF data IS NULL OR data->>'runStatus' NOT IN ('COMPLETED','PARTIAL') OR (data->>'fetchedAt')::timestamptz>p.created_at THEN no_data:='FRESH_COMPATIBLE_GRAPH_REQUIRED';END IF;
  END IF;
 END IF;
 IF no_data IS NULL THEN
  -- Duplicate URL hashes are ambiguous and removed for all endpoints/intermediates.
  WITH unique_urls AS (SELECT row->>'urlSha256' AS h,min(ord)::int AS ordinal FROM jsonb_array_elements(data->'pages') WITH ORDINALITY t(row,ord) GROUP BY row->>'urlSha256' HAVING count(*)=1)
  SELECT coalesce(jsonb_object_agg(h,ordinal),'{}'::jsonb) INTO urls FROM unique_urls;
  SELECT coalesce(jsonb_object_agg(row->>'nodeKeySha256',ord),'{}'::jsonb) INTO nodes FROM jsonb_array_elements(data->'pages') WITH ORDINALITY t(row,ord)
   WHERE urls ? (row->>'urlSha256');
  SELECT coalesce(jsonb_agg(jsonb_build_object('a',nodes->(row->>'sourceNodeKeySha256'),'b',nodes->(row->>'targetNodeKeySha256'),'e',ord) ORDER BY ord),'[]'::jsonb) INTO links
   FROM jsonb_array_elements(data->'edges') WITH ORDINALITY t(row,ord)
   WHERE row->>'relation'='ANCHOR' AND row->'internal'='true'::jsonb AND row->'followable'='true'::jsonb
    AND (row->>'followableOccurrences')::bigint>0 AND (row->>'occurrences')::bigint>=(row->>'followableOccurrences')::bigint
    AND row->>'sourceNodeKeySha256'<>row->>'targetNodeKeySha256'
    AND nodes ? (row->>'sourceNodeKeySha256') AND nodes ? (row->>'targetNodeKeySha256')
    AND (urls->>(row->>'sourceUrlSha256'))::int=(nodes->>(row->>'sourceNodeKeySha256'))::int
    AND (urls->>(row->>'targetUrlSha256'))::int=(nodes->>(row->>'targetNodeKeySha256'))::int;
  SELECT coalesce(jsonb_object_agg(a,arr),'{}'::jsonb) INTO adjacency FROM (SELECT j->>'a' AS a,jsonb_agg(j ORDER BY (j->>'e')::int) AS arr FROM jsonb_array_elements(links) j GROUP BY j->>'a') t;
  SELECT coalesce(jsonb_object_agg(b,j),'{}'::jsonb) INTO incoming FROM (SELECT DISTINCT ON (j->>'b') j->>'b' AS b,j FROM jsonb_array_elements(links) j ORDER BY j->>'b',(j->>'e')::int) t;
  root_page:=(urls->>(data#>>'{crawl,rootUrlSha256}'))::int;
  IF root_page IS NOT NULL AND data->'pages'->(root_page-1)->>'nodeKeySha256' IS DISTINCT FROM data#>>'{crawl,rootNodeSha256}' THEN root_page:=NULL;END IF;
  IF rid='M-31' THEN
   FOR item IN SELECT j FROM jsonb_array_elements(pol->'targets') j LOOP
    target:=(urls->>(item->>'urlSha256'))::int;IF target IS NULL THEN CONTINUE;END IF;
    page:=data->'pages'->(target-1);
    IF NOT s3f_sha(page->'pathSha256') OR NOT s3f_sha(page->'parentPathSha256') OR page->>'pathDepth' IS NULL OR (page->>'pathDepth')::int<0 THEN CONTINUE;END IF;
    reasons:=array_append(reasons,CASE WHEN page->>'parentPathSha256'=item->>'expectedParentPathSha256' THEN 'RETAINED_HIERARCHY_MATCH' ELSE 'RETAINED_HIERARCHY_MISMATCH_CANDIDATE' END);
    refs:=refs||jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',target));
   END LOOP;
  ELSIF rid='M-38' THEN
   FOR item IN SELECT j FROM jsonb_array_elements(pol->'importantTargetUrlSha256') j LOOP
    target:=(urls->>(item#>>'{}'))::int;IF target IS NULL THEN CONTINUE;END IF;
    found_target:=false;
    IF root_page IS NOT NULL AND root_page<>target THEN
     visited:=array_fill(false,ARRAY[500]);previous_page:=array_fill(NULL::int,ARRAY[500]);previous_edge:=array_fill(NULL::int,ARRAY[500]);distances:=array_fill(0,ARRAY[500]);
     queue:=ARRAY[root_page];visited[root_page]:=true;head:=1;examined:=0;
     <<bfs>> WHILE head<=cardinality(queue) LOOP
      here:=queue[head];head:=head+1;
      IF distances[here]>=8 THEN CONTINUE;END IF;
      FOR link IN SELECT j FROM jsonb_array_elements(coalesce(adjacency->(here::text),'[]')) j LOOP
       examined:=examined+1;IF examined>1000 THEN EXIT bfs;END IF;
       next_page:=(link->>'b')::int;IF visited[next_page] THEN CONTINUE;END IF;
       IF cardinality(queue)>=500 THEN EXIT bfs;END IF;
       visited[next_page]:=true;previous_page[next_page]:=here;previous_edge[next_page]:=(link->>'e')::int;distances[next_page]:=distances[here]+1;
       IF next_page=target THEN found_target:=true;EXIT bfs;END IF;
       queue:=array_append(queue,next_page);
      END LOOP;
     END LOOP bfs;
    END IF;
    IF found_target THEN
     reasons:=array_append(reasons,'RETAINED_FOLLOWABLE_PATH');cursor_page:=target;
     WHILE cursor_page<>root_page LOOP
      refs:=refs||jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',cursor_page),jsonb_build_object('kind','EDGE','ordinal',previous_edge[cursor_page]));
      cursor_page:=previous_page[cursor_page];
     END LOOP;
     refs:=refs||jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',root_page));
    ELSE
     link:=incoming->(target::text);IF link IS NOT NULL THEN
      reasons:=array_append(reasons,'RETAINED_INBOUND_ANCHOR');
      refs:=refs||jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',link->'a'),jsonb_build_object('kind','PAGE','ordinal',link->'b'),jsonb_build_object('kind','EDGE','ordinal',link->'e'));
     END IF;
    END IF;
   END LOOP;
  ELSE
   FOR item IN SELECT j FROM jsonb_array_elements(pol->'pairs') j LOOP
    from_page:=(urls->>(item->>'fromUrlSha256'))::int;to_page:=(urls->>(item->>'toUrlSha256'))::int;
    IF from_page IS NULL OR to_page IS NULL OR coalesce((data->'pages'->(from_page-1)->>'httpStatus')::int,0) NOT BETWEEN 200 AND 599 OR coalesce((data->'pages'->(to_page-1)->>'httpStatus')::int,0) NOT BETWEEN 200 AND 599 THEN CONTINUE;END IF;
    SELECT j INTO link FROM jsonb_array_elements(coalesce(adjacency->(from_page::text),'[]')) j WHERE (j->>'b')::int=to_page LIMIT 1;
    IF NOT FOUND THEN CONTINUE;END IF;
    reasons:=array_append(reasons,'RETAINED_PAGINATION_ANCHOR');
    page:=data->'pages'->(to_page-1);
    IF s3f_sha(page->'canonicalUrlSha256') AND page->>'canonicalUrlSha256'<>page->>'urlSha256' THEN reasons:=array_append(reasons,'RETAINED_PAGINATION_CANONICAL_OTHER');END IF;
    refs:=refs||jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',link->'a'),jsonb_build_object('kind','PAGE','ordinal',link->'b'),jsonb_build_object('kind','EDGE','ordinal',link->'e'));
   END LOOP;
  END IF;
  SELECT coalesce(jsonb_agg(jsonb_build_object('source','CANONRY_GRAPH','importId',src->>'importId','kind',kind,'ordinal',ordinal) ORDER BY kind COLLATE "C",ordinal),'[]'::jsonb) INTO refs FROM (SELECT DISTINCT j->>'kind' AS kind,(j->>'ordinal')::int AS ordinal FROM jsonb_array_elements(refs) j) t;
  IF jsonb_array_length(refs)=0 THEN no_data:='NO_RETAINED_GRAPH_WITNESS';END IF;
 END IF;
 IF no_data IS NOT NULL THEN reasons:=ARRAY[no_data];IF no_data='FRESH_COMPATIBLE_GRAPH_REQUIRED' THEN missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');END IF;END IF;
 total:=jsonb_array_length(refs);IF total>100 THEN RAISE EXCEPTION 'S6e graph witness cap';END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN total=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM (SELECT DISTINCT unnest(reasons) AS v) t),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',total,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6h_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;DECLARE pol jsonb;DECLARE src jsonb;DECLARE source_snapshot jsonb;DECLARE data jsonb;
DECLARE urls jsonb;DECLARE nodes jsonb;DECLARE links jsonb;DECLARE adjacency jsonb;
DECLARE item jsonb;DECLARE link jsonb;DECLARE forward_link jsonb;DECLARE reverse_link jsonb;DECLARE target int;DECLARE hub_page int;DECLARE child_page int;DECLARE root_page int;
DECLARE witness_list jsonb:='[]';DECLARE chain jsonb;DECLARE refs jsonb:='[]';DECLARE reason text;DECLARE missing text[];DECLARE no_data text;
DECLARE visited boolean[];DECLARE previous_page int[];DECLARE previous_edge int[];DECLARE distances int[];
DECLARE queue int[];DECLARE head int;DECLARE here int;DECLARE next_page int;DECLARE examined int;DECLARE found_target boolean;
DECLARE cursor_page int;DECLARE total int;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR NOT (s6l_prior_revision(p)='stored-import-evaluator-v6' OR (s6l_prior_revision(p)='stored-import-evaluator-v7' AND s6i_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false,true)='stored-import-evaluator-v6')) OR NOT v078_rules ? rid OR s6h_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6h plan/rule binding';END IF;
 missing:=CASE rid WHEN 'N-17' THEN ARRAY['COMPETITOR_NAVIGATION','TASK_MAPPING','NAVIGATION_LABELS_EDITOR_REVIEW'] ELSE ARRAY['TOPIC_MAP','CMS_FACT_FRESHNESS','EDITOR_REVIEW'] END;
 SELECT j INTO pol FROM jsonb_array_elements(p.graph_policies) j WHERE j->>'ruleId'=rid;
 IF pol IS NULL THEN no_data:='GRAPH_POLICY_REQUIRED';
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_GRAPH' AND j->>'freshness'='FRESH' AND j->>'ageBasis'='SELECTED_RUN_CREATED_AT';
  IF src IS NULL THEN no_data:='FRESH_COMPATIBLE_GRAPH_REQUIRED';
  ELSE
   source_snapshot:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,'CANONRY_GRAPH',(src->>'importId')::uuid,p.created_at,p.max_age_days,true);
   data:=source_snapshot->'receipt';
   IF source_snapshot->'source' IS DISTINCT FROM src OR data IS NULL OR data->>'runStatus' NOT IN ('COMPLETED','PARTIAL')
   -- S3i stores microsecond-normalized Instant strings. Compare exact epoch nanoseconds, not PG rounding,
   -- against the existing frozen snapshot clock as the Java decoder does.
   OR s6_geo_epoch_ns(data->>'observedAt') IS DISTINCT FROM extract(epoch FROM (src->>'observationAt')::timestamptz)*1000000000
   OR s6_geo_epoch_ns(data->>'observedAt')>s6_geo_epoch_ns(data->>'fetchedAt')
   OR s6_geo_epoch_ns(data->>'fetchedAt')>extract(epoch FROM (src->>'importedAt')::timestamptz)*1000000000
   OR s6_geo_epoch_ns(data->>'fetchedAt')>extract(epoch FROM p.created_at)*1000000000
   OR NOT EXISTS(SELECT 1 FROM s3_canonry_graph_import a JOIN s3_canonry_graph_result v ON (a.workspace_id,a.project_id,a.id)=(v.workspace_id,v.project_id,v.import_id)
     JOIN s3_canonry_graph_event e ON (e.workspace_id,e.project_id,e.import_id,e.event,e.attempt)=(a.workspace_id,a.project_id,a.id,'COMPLETED',1)
     WHERE (a.workspace_id,a.project_id,a.id,a.config_version_id)=(p.workspace_id,p.project_id,(src->>'importId')::uuid,p.config_version_id)
      AND a.status='COMPLETED' AND a.attempt=1 AND v.attempt=1 AND a.source_version='v7.200.0' AND v.receipt->>'revision'='canonry-stored-graph-v1'
      AND a.request_sha256=s3_canonry_graph_request_digest(a) AND a.binding_sha256=src->>'bindingRevision' AND v.binding_sha256=a.binding_sha256 AND v.normalized_sha256=src->>'normalizedSha256'
      AND v.connector_id=a.connector_id AND NOT v.authorizes_metric_pass AND v.recorded_at<=a.finished_at AND a.finished_at<=p.created_at)
   THEN no_data:='FRESH_COMPATIBLE_GRAPH_REQUIRED';END IF;
  END IF;
 END IF;
 IF no_data IS NULL THEN
  -- Same S6e positive edge qualification; only exact unique retained URL + node match.
  WITH unique_urls AS (SELECT row->>'urlSha256' AS h,min(ord)::int AS ordinal FROM jsonb_array_elements(data->'pages') WITH ORDINALITY t(row,ord) GROUP BY row->>'urlSha256' HAVING count(*)=1)
  SELECT coalesce(jsonb_object_agg(h,ordinal),'{}'::jsonb) INTO urls FROM unique_urls;
  SELECT coalesce(jsonb_object_agg(row->>'nodeKeySha256',ord),'{}'::jsonb) INTO nodes FROM jsonb_array_elements(data->'pages') WITH ORDINALITY t(row,ord)
   WHERE urls ? (row->>'urlSha256');
  SELECT coalesce(jsonb_agg(jsonb_build_object('a',nodes->(row->>'sourceNodeKeySha256'),'b',nodes->(row->>'targetNodeKeySha256'),'e',ord) ORDER BY ord),'[]'::jsonb) INTO links
   FROM jsonb_array_elements(data->'edges') WITH ORDINALITY t(row,ord)
   WHERE row->>'relation'='ANCHOR' AND row->'internal'='true'::jsonb AND row->'followable'='true'::jsonb
    AND (row->>'followableOccurrences')::bigint>0 AND (row->>'occurrences')::bigint>=(row->>'followableOccurrences')::bigint
    AND row->>'sourceNodeKeySha256'<>row->>'targetNodeKeySha256'
    AND nodes ? (row->>'sourceNodeKeySha256') AND nodes ? (row->>'targetNodeKeySha256')
    AND (urls->>(row->>'sourceUrlSha256'))::int=(nodes->>(row->>'sourceNodeKeySha256'))::int
    AND (urls->>(row->>'targetUrlSha256'))::int=(nodes->>(row->>'targetNodeKeySha256'))::int;
  SELECT coalesce(jsonb_object_agg(a,arr),'{}'::jsonb) INTO adjacency FROM (SELECT j->>'a' AS a,jsonb_agg(j ORDER BY (j->>'e')::int) AS arr FROM jsonb_array_elements(links) j GROUP BY j->>'a') t;
  IF rid='N-17' THEN
   root_page:=(urls->>(data#>>'{crawl,rootUrlSha256}'))::int;
   IF root_page IS NOT NULL AND data->'pages'->(root_page-1)->>'nodeKeySha256' IS DISTINCT FROM data#>>'{crawl,rootNodeSha256}' THEN root_page:=NULL;END IF;
   FOR item IN SELECT j FROM jsonb_array_elements(pol->'ownTargetUrlSha256') j LOOP
    target:=(urls->>(item#>>'{}'))::int;IF target IS NULL OR root_page IS NULL OR root_page=target THEN CONTINUE;END IF;
    visited:=array_fill(false,ARRAY[500]);previous_page:=array_fill(NULL::int,ARRAY[500]);previous_edge:=array_fill(NULL::int,ARRAY[500]);distances:=array_fill(0,ARRAY[500]);
    queue:=ARRAY[root_page];visited[root_page]:=true;head:=1;examined:=0;found_target:=false;
    <<own_bfs>> WHILE head<=cardinality(queue) LOOP
     here:=queue[head];head:=head+1;
     IF distances[here]>=8 THEN CONTINUE;END IF;
     FOR link IN SELECT j FROM jsonb_array_elements(coalesce(adjacency->(here::text),'[]')) j LOOP
      examined:=examined+1;IF examined>1000 THEN EXIT own_bfs;END IF;
      next_page:=(link->>'b')::int;IF visited[next_page] THEN CONTINUE;END IF;
      IF cardinality(queue)>=500 THEN EXIT own_bfs;END IF;
      visited[next_page]:=true;previous_page[next_page]:=here;previous_edge[next_page]:=(link->>'e')::int;distances[next_page]:=distances[here]+1;
      IF next_page=target THEN found_target:=true;EXIT own_bfs;END IF;
      queue:=array_append(queue,next_page);
     END LOOP;
    END LOOP own_bfs;
    IF found_target THEN
     chain:=jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',target));cursor_page:=target;
     WHILE cursor_page<>root_page LOOP
      chain:=jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',previous_page[cursor_page]),jsonb_build_object('kind','EDGE','ordinal',previous_edge[cursor_page]))||chain;
      cursor_page:=previous_page[cursor_page];
     END LOOP;
     witness_list:=witness_list||jsonb_build_array(jsonb_build_object('targetUrlSha256',item#>>'{}','refs',chain));
    END IF;
   END LOOP;
   reason:='RETAINED_OWN_NAVIGATION_PATH';
  ELSE
   FOR item IN SELECT j FROM jsonb_array_elements(pol->'pairs') j LOOP
    hub_page:=(urls->>(item->>'hubUrlSha256'))::int;child_page:=(urls->>(item->>'childUrlSha256'))::int;
    IF hub_page IS NULL OR child_page IS NULL OR hub_page=child_page THEN CONTINUE;END IF;
    SELECT j INTO forward_link FROM jsonb_array_elements(coalesce(adjacency->(hub_page::text),'[]')) j WHERE (j->>'b')::int=child_page ORDER BY (j->>'e')::int LIMIT 1;
    IF NOT FOUND THEN CONTINUE;END IF;
    SELECT j INTO reverse_link FROM jsonb_array_elements(coalesce(adjacency->(child_page::text),'[]')) j WHERE (j->>'b')::int=hub_page ORDER BY (j->>'e')::int LIMIT 1;
    IF NOT FOUND THEN CONTINUE;END IF;
    chain:=jsonb_build_array(jsonb_build_object('kind','PAGE','ordinal',hub_page),jsonb_build_object('kind','EDGE','ordinal',forward_link->'e'),jsonb_build_object('kind','PAGE','ordinal',child_page),jsonb_build_object('kind','EDGE','ordinal',reverse_link->'e'));
    witness_list:=witness_list||jsonb_build_array(jsonb_build_object('hubUrlSha256',item->>'hubUrlSha256','childUrlSha256',item->>'childUrlSha256','refs',chain));
   END LOOP;
   reason:='RETAINED_RECIPROCAL_ANCHOR_PAIR';
  END IF;
  SELECT coalesce(jsonb_agg(jsonb_build_object('source','CANONRY_GRAPH','importId',src->>'importId','kind',kind,'ordinal',ordinal) ORDER BY kind COLLATE "C",ordinal),'[]'::jsonb)
   INTO refs FROM (SELECT DISTINCT r->>'kind' AS kind,(r->>'ordinal')::int AS ordinal FROM jsonb_array_elements(witness_list) g CROSS JOIN LATERAL jsonb_array_elements(g->'refs') r) distinct_refs;
  IF jsonb_array_length(refs)=0 THEN no_data:='NO_RETAINED_GRAPH_WITNESS';END IF;
 END IF;
 IF no_data IS NOT NULL THEN reason:=no_data;IF no_data='FRESH_COMPATIBLE_GRAPH_REQUIRED' THEN missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');END IF;END IF;
 total:=jsonb_array_length(refs);IF total>(CASE WHEN rid='N-17' THEN 85 ELSE 80 END) THEN RAISE EXCEPTION 'S6h whole witness cap';END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN total=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',total,'omitted',0,'refs',refs,'witnessGroups',witness_list);
END $$;


CREATE OR REPLACE FUNCTION s6i_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE; pol jsonb;src jsonb;source_data jsonb;rows_data jsonb;urls jsonb; item jsonb; row_a jsonb;row_b jsonb;
DECLARE witness_list jsonb:='[]';week_list jsonb;refs jsonb:='[]';ordinals int[]:='{}';pair_ordinals int[];missing text[];reason text;eligible_inventory int:=0;
DECLARE wk int;start_day date;lo date;hi date;ordinal_a int;ordinal_b int;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR NOT (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,true,true)='stored-import-evaluator-v7')) OR NOT v078_rules ? rid OR s6i_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6i plan/rule binding';END IF;
 missing:=CASE rid WHEN 'N-05' THEN ARRAY['SEMANTIC_CLUSTER_MAP_VALIDATION','FULL_QUERY_PAGE_COVERAGE','INTENT_REVIEW'] ELSE ARRAY['FULL_QUERY_PAGE_COVERAGE','TOPIC_INTENT_MAP','SITE_MIGRATION_HISTORY','LANGUAGE_REVIEW'] END;
 SELECT j INTO pol FROM jsonb_array_elements(p.joint_policies) j WHERE j->>'ruleId'=rid;
 IF pol IS NULL THEN reason:='JOINT_POLICY_REQUIRED';
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV';
  IF src IS NULL OR src->>'freshness'<>'FRESH' THEN reason:='FRESH_COMPATIBLE_JOINT_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
  ELSE
   IF v082_rev='stored-import-evaluator-v38' THEN source_data:=s6ao_joint_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);ELSE
   source_data:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,'GSC_QUERY_PAGE_DAY_CSV',(src->>'importId')::uuid,p.created_at,p.max_age_days,false);END IF;
   IF v082_rev='stored-import-evaluator-v38' AND (source_data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   IF source_data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6i immutable joint snapshot mismatch';END IF;
   rows_data:=source_data#>'{receipt,rows}';start_day:=(source_data#>>'{receipt,dateStart}')::date;
   SELECT coalesce(jsonb_object_agg(j->>'urlSha256',true),'{}'::jsonb) INTO urls FROM jsonb_array_elements(rows_data) j;
   IF rid='N-05' THEN
    FOR item IN SELECT j FROM jsonb_array_elements(pol->'mappings') j LOOP
     IF NOT urls ? (item->>'expectedUrlSha256') OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(item->'allowedAlternativeUrlSha256') a(h) WHERE NOT urls ? a.h) THEN CONTINUE;END IF;
     eligible_inventory:=eligible_inventory+1;
     SELECT j INTO row_a FROM jsonb_array_elements(rows_data) j WHERE j->>'querySha256'=item->>'querySha256' AND j->>'country'=item->>'country' AND j->>'device'=item->>'device'
      AND (j->>'impressions')::numeric>0 AND j->>'urlSha256'<>item->>'expectedUrlSha256' AND NOT (item->'allowedAlternativeUrlSha256') ? (j->>'urlSha256')
      ORDER BY (j->>'date') COLLATE "C",(j->>'urlSha256') COLLATE "C",(j->>'ordinal')::int LIMIT 1;
     IF FOUND THEN
      ordinal_a:=(row_a->>'ordinal')::int;
      witness_list:=witness_list||jsonb_build_array(item||jsonb_build_object('actualUrlSha256',row_a->>'urlSha256','refs',jsonb_build_array(jsonb_build_object('kind','QUERY_PAGE_DAY','ordinal',ordinal_a))));
      ordinals:=array_append(ordinals,ordinal_a);
     END IF;
    END LOOP;
   ELSE
    FOR item IN SELECT j FROM jsonb_array_elements(pol->'pairs') j LOOP
     IF NOT urls ? (item->>'urlASha256') OR NOT urls ? (item->>'urlBSha256') THEN CONTINUE;END IF;
     eligible_inventory:=eligible_inventory+1;week_list:='[]';pair_ordinals:='{}';
     FOR wk IN 0..7 LOOP
      lo:=start_day+7*wk;hi:=lo+6;
      SELECT j INTO row_a FROM jsonb_array_elements(rows_data) j WHERE j->>'querySha256'=item->>'querySha256' AND j->>'country'=item->>'country' AND j->>'device'=item->>'device'
       AND (j->>'impressions')::numeric>0 AND j->>'urlSha256'=item->>'urlASha256' AND (j->>'date')::date BETWEEN lo AND hi
       ORDER BY (j->>'date') COLLATE "C",(j->>'ordinal')::int LIMIT 1;
      IF NOT FOUND THEN CONTINUE;END IF;
      SELECT j INTO row_b FROM jsonb_array_elements(rows_data) j WHERE j->>'querySha256'=item->>'querySha256' AND j->>'country'=item->>'country' AND j->>'device'=item->>'device'
       AND (j->>'impressions')::numeric>0 AND j->>'urlSha256'=item->>'urlBSha256' AND (j->>'date')::date BETWEEN lo AND hi
       ORDER BY (j->>'date') COLLATE "C",(j->>'ordinal')::int LIMIT 1;
      IF NOT FOUND THEN CONTINUE;END IF;
      ordinal_a:=(row_a->>'ordinal')::int;ordinal_b:=(row_b->>'ordinal')::int;
      week_list:=week_list||jsonb_build_array(jsonb_build_object('weekIndex',wk,'refs',jsonb_build_array(jsonb_build_object('kind','QUERY_PAGE_DAY','ordinal',ordinal_a),jsonb_build_object('kind','QUERY_PAGE_DAY','ordinal',ordinal_b))));
      pair_ordinals:=pair_ordinals||ARRAY[ordinal_a,ordinal_b];
      EXIT WHEN jsonb_array_length(week_list)=3;
     END LOOP;
     IF jsonb_array_length(week_list)=3 THEN witness_list:=witness_list||jsonb_build_array(item||jsonb_build_object('weeks',week_list));ordinals:=ordinals||pair_ordinals;END IF;
    END LOOP;
   END IF;
   reason:=CASE WHEN eligible_inventory=0 THEN 'JOINT_POLICY_INVENTORY_UNAVAILABLE' WHEN jsonb_array_length(witness_list)=0 THEN 'NO_RETAINED_JOINT_WITNESS'
     WHEN rid='N-05' THEN 'RETAINED_QUERY_PAGE_PLAN_MISMATCH_CANDIDATE' ELSE 'RETAINED_QUERY_MULTI_PAGE_REPEATED_VISIBILITY_CANDIDATE' END;
  END IF;
 END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source','GSC_QUERY_PAGE_DAY_CSV','importId',src->>'importId','kind','QUERY_PAGE_DAY','ordinal',n) ORDER BY n),'[]'::jsonb) INTO refs FROM (SELECT DISTINCT x.n FROM unnest(ordinals) x(n)) q;
 RETURN jsonb_build_object('verdict',CASE WHEN jsonb_array_length(witness_list)>0 THEN 'PARTIAL' ELSE 'NO_DATA' END,'reasonCodes',jsonb_build_array(reason),
  'missingSources',(SELECT jsonb_agg(s ORDER BY s COLLATE "C") FROM unnest(missing) m(s)),'matched',jsonb_array_length(refs),'refs',refs,'jointWitnessGroups',witness_list);
END $$;


CREATE OR REPLACE FUNCTION s6j_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;audits jsonb;audit_row jsonb;refs jsonb:='[]';missing text[];reason text;audit_order int;total int;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR NOT (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),true,true,true)='stored-import-evaluator-v8')) OR NOT v078_rules ? rid OR s6j_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6j plan/rule binding';END IF;
 missing:=CASE rid
  WHEN 'M-13' THEN ARRAY['ACTUAL_TRANSFER_BYTES','INTERACTION_COVERAGE','TEMPLATE_BUDGET']
  WHEN 'M-14' THEN ARRAY['ACTUAL_TRANSFER_BYTES','INTERACTION_COVERAGE','RENDER_BLOCKING_DIAGNOSTICS','TEMPLATE_BUDGET']
  WHEN 'M-17' THEN ARRAY['ACTUAL_DISPLAYED_IMAGE_DIMENSIONS','ACTUAL_IMAGE_FORMAT','ACTUAL_NATURAL_IMAGE_DIMENSIONS','GALLERY_VIEWPORT_REVIEW','IMAGE_QUALITY_REVIEW']
  ELSE ARRAY['EXPECTED_TEMPLATE_DEVICE_INVENTORY','INDEPENDENT_TRANSFER_VALIDATION','UNCOVERED_TEMPLATE_DEVICE_MEASUREMENTS'] END;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT';
 IF src IS NOT NULL THEN
  IF (v082_rev='stored-import-evaluator-v37' OR (v082_rev='stored-import-evaluator-v38' AND v082_rules ? 'S-07')) THEN data:=s6an_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);ELSE data:=s6j_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);END IF;
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  audits:=data#>'{receipt,audits}';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_LIGHTHOUSE_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF rid='S-04' THEN
  IF EXISTS(SELECT 1 FROM jsonb_array_elements(audits) j WHERE j->>'state'<>'MEASURED') THEN reason:='LIGHTHOUSE_DIAGNOSTIC_UNAVAILABLE';
  ELSE
   reason:='RETAINED_LIGHTHOUSE_DIAGNOSTIC_AVAILABILITY';
   SELECT jsonb_agg(jsonb_build_object('source','LIGHTHOUSE_REPORT','importId',src->>'importId','kind','LIGHTHOUSE_AUDIT','ordinal',ord) ORDER BY ord) INTO refs FROM generate_series(1,3) ord;
  END IF;
 ELSE
  audit_order:=CASE rid WHEN 'M-13' THEN 1 WHEN 'M-14' THEN 2 ELSE 3 END;
  audit_row:=audits->(audit_order-1);
  IF audit_row->>'state'<>'MEASURED' THEN reason:='LIGHTHOUSE_DIAGNOSTIC_UNAVAILABLE';
  ELSIF jsonb_array_length(audit_row->'items')=0 THEN reason:='NO_RETAINED_LIGHTHOUSE_RESOURCE';
  ELSE
   reason:=CASE rid WHEN 'M-13' THEN 'RETAINED_UNUSED_JS_DIAGNOSTIC_CANDIDATE' WHEN 'M-14' THEN 'RETAINED_UNUSED_CSS_DIAGNOSTIC_CANDIDATE' ELSE 'RETAINED_RESPONSIVE_IMAGE_SIZE_CANDIDATE' END;
   SELECT jsonb_agg(jsonb_build_object('source','LIGHTHOUSE_REPORT','importId',src->>'importId','kind','LIGHTHOUSE_RESOURCE','ordinal',(audit_order-1)*500+(j->>'ordinal')::int) ORDER BY (j->>'ordinal')::int)
     INTO refs FROM jsonb_array_elements(audit_row->'items') j;
  END IF;
 END IF;
 total:=jsonb_array_length(refs);
 RETURN jsonb_build_object('verdict',CASE WHEN total=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',total,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6k_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;refs jsonb:='[]';missing text[];reason text;total int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6l_prior_revision(p)<>'stored-import-evaluator-v9' OR NOT v078_rules ? rid OR s6k_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6k plan/rule binding';END IF;
 missing:=ARRAY['CAMPAIGN_PROVENANCE','COMPARABLE_PERIOD_TOTALS','FULL_SESSION_SCOPE_COVERAGE','KEY_EVENTS_AND_REVENUE','SUBDOMAIN_AND_QUERY_GRANULARITY','VERIFIED_PROVIDER_ATTRIBUTION'];
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GA4_AI_REFERRAL_CSV';
 IF src IS NOT NULL THEN
  data:=s6k_ga4_ai_referral_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='SOURCE_MISSING_OR_STALE';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  WITH positive AS MATERIALIZED(SELECT (j->>'ordinal')::int AS ord FROM jsonb_array_elements(data#>'{receipt,rows}') j
   WHERE j->>'classification'='KNOWN_REFERRAL_PATH' AND j->>'sessionsState'='POSITIVE' AND (j->>'reportedSessions')::numeric>0),
   retained AS(SELECT ord FROM positive ORDER BY ord LIMIT 100)
  SELECT (SELECT count(*)::int FROM positive),coalesce(jsonb_agg(jsonb_build_object('source','GA4_AI_REFERRAL_CSV','importId',src->>'importId','kind','GA4_AI_REFERRAL_ROW','ordinal',ord) ORDER BY ord),'[]'::jsonb)
   INTO total,refs FROM retained;
  reason:=CASE WHEN total>0 THEN 'REPORTED_AI_HOST_REFERRAL_SESSION_ROW' ELSE 'NO_RETAINED_POSITIVE_REPORTED_REFERRAL_ROW' END;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN total=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),
  'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',total,'omitted',total-jsonb_array_length(refs),'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6l_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;obs jsonb;refs jsonb:='[]';missing text[];reason text;total int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6m_prior_revision(p)<>'stored-import-evaluator-v10' OR rid<>'F-17' OR NOT v078_rules ? rid OR p.elmo_leader_policy IS DISTINCT FROM s6l_policy(p.elmo_leader_policy) THEN RAISE EXCEPTION 'S6l plan/rule binding';END IF;
 missing:=ARRAY['COMPETITOR_LEADERSHIP_VERIFICATION','HISTORICAL_PROMPT_INTENT','HISTORICAL_PROMPT_LANGUAGE_VERSION','MANUAL_CY_ARCHIVE','REPEATED_COMPARABLE_RESPONSES','RESPONSE_TEXT_CONTEXT','VERIFIED_ENTITY_DISAMBIGUATION'];
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO';
 IF src IS NOT NULL THEN
  data:=s6l_elmo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  obs:=data#>'{receipt,observation}';
  IF src->>'freshness'='FRESH' AND obs->>'answerState'='TEXT_RETAINED' AND (obs->>'answerChars')::int>0 AND obs->'brandMentioned'='true'::jsonb AND EXISTS(SELECT 1 FROM jsonb_array_elements_text(obs->'competitorsMentionedSha256') h WHERE (p.elmo_leader_policy->'leaderNameSha256') ? h) THEN
   total:=1;refs:=jsonb_build_array(jsonb_build_object('source','ELMO','importId',src->>'importId','kind','OBSERVATION','ordinal',NULL));
  END IF;
 END IF;
 IF total=1 THEN reason:='OWNER_DECLARED_LEADER_SAME_RESPONSE_PROVIDER_LABEL_CANDIDATE';
 ELSE reason:='NO_ELIGIBLE_RETAINED_CO_OCCURRENCE';missing:=array_append(missing,'FRESH_COMPATIBLE_POSITIVE_OBSERVATION');END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN total=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',total,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6m_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;g jsonb;a jsonb;b jsonb;
DECLARE cutoff timestamptz;gidx int;idx int;start_idx int;end_idx int;flat_a int;flat_b int;client int;scroll int;diff text[];a_state text;b_state text;
DECLARE all_ord int[]:='{}';kept_ord int[]:='{}';candidate int[];combined int[];retaining boolean:=true;group_item jsonb;
DECLARE groups_found jsonb:='[]';refs jsonb:='[]';missing text[];reason text;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6p_browser_revision(v078_rev,v078_rules) NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') OR s6n_browser_rule(s6p_browser_revision(v078_rev,v078_rules),rid) IS DISTINCT FROM true OR NOT v078_rules ? rid THEN RAISE EXCEPTION 'S6m expected rule binding';END IF;
 missing:=CASE rid
 WHEN 'M-23' THEN ARRAY['CANONICAL_INTENT_REVIEW','COMPLETE_TEMPLATE_LANGUAGE_INVENTORY','NEAR_DUPLICATE_SIMILARITY','VERIFIED_BROWSER_CAPTURE','VERIFIED_CONTENT_EXTRACTION','VERIFIED_RELEASE_CONTEXT']
 WHEN 'M-18' THEN ARRAY['MANUAL_MOBILE_USABILITY','PRIMARY_CONTROL_VISIBILITY','TEMPLATE_DEVICE_INVENTORY','VERIFIED_BROWSER_CAPTURE']
 WHEN 'M-19' THEN ARRAY['CRITICAL_CONTENT_SEMANTIC_REVIEW','FULL_RENDERED_DOM_AND_LINKS','ROBOTS_SCHEMA_PARITY','TEMPLATE_DEVICE_INVENTORY','VERIFIED_BROWSER_CAPTURE','VERIFIED_RELEASE_CONTEXT']
 ELSE ARRAY['GSC_URL_INSPECTION','IMPORTANT_FACTS_REVIEW','SOURCE_HTML_COMPARISON','TEMPLATE_URL_INVENTORY','VERIFIED_BROWSER_CAPTURE','VERIFIED_RELEASE_CONTEXT'] END;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT';
 IF src IS NOT NULL THEN
  data:=s6m_browser_comparison_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src OR (s6p_browser_revision(v078_rev,v078_rules)='stored-import-evaluator-v12' AND src#>>'{receipt,expectedOriginSha256}'='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='BROWSER_COMPARISON_SOURCE_MISSING_OR_STALE';missing:=array_append(missing,'FRESH_COMPATIBLE_BROWSER_REPORT');
 ELSE
  cutoff:=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400);
  IF rid='M-23' THEN
   IF data#>>'{receipt,browserVersion}' IS NOT NULL AND data#>>'{receipt,releaseSha256}' IS NOT NULL
    AND data#>>'{receipt,locale}' IS NOT NULL AND data#>>'{receipt,region}' IS NOT NULL AND data#>>'{receipt,contextSha256}' IS NOT NULL THEN
    WITH eligible AS (
     SELECT (entry.j->>'groupOrdinal')::int AS group_n,entry.j->>'pageUrlSha256' AS page_sha,
      (entry.j->>'mainSelectorSha256') COLLATE "C" AS selector_sha,(prof.j->>'userAgentSha256') COLLATE "C" AS ua_sha,
      (prof.j#>>'{mainText,sha256}') COLLATE "C" AS text_sha,(prof.j#>>'{mainText,codePointCount}')::int AS chars,
      (prof.j->>'capturedAt')::timestamptz AS captured
     FROM jsonb_array_elements(data#>'{receipt,groups}') entry(j) CROSS JOIN LATERAL (SELECT entry.j->'profiles'->0 AS j) prof
     WHERE prof.j->>'profileOrdinal'='1' AND prof.j->>'profile'='DESKTOP_JS_ON' AND prof.j->>'state'='CAPTURED'
      AND prof.j->'finalMatchesTarget'='true'::jsonb AND prof.j->'httpStatus'='200'::jsonb AND (prof.j->>'capturedAt')::timestamptz>=cutoff
      AND prof.j#>>'{mainText,state}'='MEASURED_NONEMPTY' AND (prof.j#>>'{mainText,codePointCount}')::int BETWEEN 1 AND 1000000
      AND prof.j#>>'{mainText,sha256}'~'^[0-9a-f]{64}$' AND prof.j#>>'{mainText,sha256}'<>'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
      AND prof.j->>'userAgentSha256'~'^[0-9a-f]{64}$' AND prof.j->>'userAgentSha256'<>'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
      AND entry.j->>'mainSelectorSha256'~'^[0-9a-f]{64}$' AND entry.j->>'mainSelectorSha256'<>'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
      AND entry.j->>'pageUrlSha256'~'^[0-9a-f]{64}$' AND entry.j->>'pageUrlSha256'<>'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
    ), adjacency AS (
     SELECT *,lag(group_n) OVER by_fingerprint AS previous_group,lag(captured) OVER by_fingerprint AS previous_capture,lag(page_sha) OVER by_fingerprint AS previous_page
     FROM eligible WINDOW by_fingerprint AS (PARTITION BY selector_sha,ua_sha,text_sha,chars ORDER BY captured,group_n)
    ), pairs AS (
     SELECT least(group_n,previous_group) AS l, greatest(group_n,previous_group) AS r,chars
     FROM adjacency WHERE previous_group IS NOT NULL AND captured-previous_capture<=interval '600 seconds' AND page_sha COLLATE "C"<>previous_page COLLATE "C"
    )
    SELECT coalesce(jsonb_agg(jsonb_build_object('kind','CROSS_PAGE_MAIN_TEXT_EQUAL','leftGroupOrdinal',l,'rightGroupOrdinal',r,'leftProfileOrdinal',1,'rightProfileOrdinal',1,'leftEvidenceOrdinal',(l-1)*4+1,'rightEvidenceOrdinal',(r-1)*4+1,'codePointCount',chars) ORDER BY l,r),'[]'::jsonb)
     INTO groups_found FROM pairs;
    SELECT coalesce(array_agg(DISTINCT v ORDER BY v),'{}'::int[]) INTO all_ord FROM jsonb_array_elements(groups_found) j CROSS JOIN LATERAL unnest(ARRAY[(j->>'leftEvidenceOrdinal')::int,(j->>'rightEvidenceOrdinal')::int]) v;
    kept_ord:=all_ord;
    IF cardinality(all_ord)>50 OR jsonb_array_length(groups_found)>49 THEN RAISE EXCEPTION 'S6n impossible adjacency bound';END IF;
   END IF;
  ELSE
  FOR g IN SELECT j.value FROM jsonb_array_elements(data#>'{receipt,groups}') WITH ORDINALITY AS j(value,ord) ORDER BY j.ord LOOP
   gidx:=(g->>'groupOrdinal')::int;start_idx:=CASE WHEN rid='M-25' THEN 4 ELSE 2 END;end_idx:=CASE WHEN rid='M-25' THEN 4 ELSE 3 END;
   FOR idx IN start_idx..end_idx LOOP
    b:=g->'profiles'->(idx-1);flat_b:=(gidx-1)*4+idx;
    IF b->>'state'<>'CAPTURED' OR (b->>'capturedAt')::timestamptz<cutoff THEN CONTINUE;END IF;
    IF rid='M-18' THEN
     IF b->>'documentClientWidthCssPx' IS NULL OR b->>'documentScrollWidthCssPx' IS NULL THEN CONTINUE;END IF;
     client:=(b->>'documentClientWidthCssPx')::int;scroll:=(b->>'documentScrollWidthCssPx')::int;
     IF scroll-client<2 THEN CONTINUE;END IF;
     candidate:=ARRAY[flat_b];
     group_item:=jsonb_build_object('kind','MOBILE_OVERFLOW','groupOrdinal',gidx,'profileOrdinal',idx,'evidenceOrdinal',flat_b,'clientWidthCssPx',client,'scrollWidthCssPx',scroll,'deltaCssPx',scroll-client);
    ELSE
     a:=g->'profiles'->0;flat_a:=(gidx-1)*4+1;
     IF a->>'state'<>'CAPTURED' OR (a->>'capturedAt')::timestamptz<cutoff THEN CONTINUE;END IF;
     IF rid='M-19' THEN
      IF (idx=2 AND g->'pairDesktopMobile360Eligible'<>'true'::jsonb) OR (idx=3 AND g->'pairDesktopMobile390Eligible'<>'true'::jsonb) THEN CONTINUE;END IF;
      diff:='{}';a_state:=a#>>'{canonical,state}';b_state:=b#>>'{canonical,state}';
      IF (a_state='SINGLE' AND b_state='SINGLE' AND a#>>'{canonical,hrefSha256}'<>b#>>'{canonical,hrefSha256}') OR (a_state='SINGLE' AND b_state='ABSENT') OR (a_state='ABSENT' AND b_state='SINGLE') THEN diff:=array_append(diff,'CANONICAL');END IF;
      IF a->>'h1Count' IS NOT NULL AND b->>'h1Count' IS NOT NULL AND a->>'h1Count'<>b->>'h1Count' THEN diff:=array_append(diff,'H1_COUNT');END IF;
      IF a#>>'{mainText,state}' IN ('MEASURED_EMPTY','MEASURED_NONEMPTY') AND b#>>'{mainText,state}' IN ('MEASURED_EMPTY','MEASURED_NONEMPTY') AND a#>>'{mainText,sha256}'<>b#>>'{mainText,sha256}' THEN diff:=array_append(diff,'MAIN_TEXT');END IF;
      IF a#>>'{title,state}' IN ('MEASURED_EMPTY','MEASURED_NONEMPTY') AND b#>>'{title,state}' IN ('MEASURED_EMPTY','MEASURED_NONEMPTY') AND a#>>'{title,sha256}'<>b#>>'{title,sha256}' THEN diff:=array_append(diff,'TITLE');END IF;
      IF cardinality(diff)=0 THEN CONTINUE;END IF;
      candidate:=ARRAY[flat_a,flat_b];
      group_item:=jsonb_build_object('kind','DESKTOP_MOBILE_SIGNAL_MISMATCH','groupOrdinal',gidx,'desktopProfileOrdinal',1,'mobileProfileOrdinal',idx,'desktopEvidenceOrdinal',flat_a,'mobileEvidenceOrdinal',flat_b,'differingFields',to_jsonb(diff));
     ELSE
      IF g->'pairDesktopJsToggleEligible'<>'true'::jsonb OR b#>>'{mainText,state}'<>'MEASURED_EMPTY' OR a#>>'{mainText,state}'<>'MEASURED_NONEMPTY' THEN CONTINUE;END IF;
      candidate:=ARRAY[flat_b,flat_a];
      group_item:=jsonb_build_object('kind','JS_TOGGLE_MAIN_TEXT_GAP','groupOrdinal',gidx,'jsOffProfileOrdinal',4,'jsOnProfileOrdinal',1,'jsOffEvidenceOrdinal',flat_b,'jsOnEvidenceOrdinal',flat_a);
     END IF;
    END IF;
    SELECT array_agg(DISTINCT n ORDER BY n) INTO all_ord FROM unnest(all_ord||candidate) n;
    IF retaining THEN
     SELECT array_agg(DISTINCT n ORDER BY n) INTO combined FROM unnest(kept_ord||candidate) n;
     IF cardinality(combined)>100 THEN retaining:=false;
     ELSE kept_ord:=combined;groups_found:=groups_found||jsonb_build_array(group_item);END IF;
    END IF;
   END LOOP;
  END LOOP;
  END IF;
  IF cardinality(all_ord)=0 THEN reason:='NO_ELIGIBLE_RETAINED_BROWSER_WITNESS';missing:=array_append(missing,'FRESH_COMPATIBLE_POSITIVE_OBSERVATION');
  ELSE reason:=CASE rid WHEN 'M-23' THEN 'OWNER_DECLARED_EQUAL_MAIN_TEXT_FINGERPRINT_CANDIDATE' WHEN 'M-18' THEN 'OWNER_DECLARED_MOBILE_HORIZONTAL_OVERFLOW_CANDIDATE' WHEN 'M-19' THEN 'OWNER_DECLARED_DESKTOP_MOBILE_MEASURED_SIGNAL_MISMATCH' ELSE 'OWNER_DECLARED_JS_TOGGLE_MAIN_TEXT_EMPTY_NONEMPTY' END;END IF;
 END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source','BROWSER_COMPARISON_REPORT','importId',src->>'importId','kind','BROWSER_PROFILE','ordinal',n) ORDER BY n),'[]'::jsonb) INTO refs FROM unnest(kept_ord) n;
 RETURN jsonb_build_object('verdict',CASE WHEN cardinality(all_ord)=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',cardinality(all_ord),'omitted',cardinality(all_ord)-cardinality(kept_ord),'refs',refs,'browserWitnessGroups',groups_found);
END $$;


CREATE OR REPLACE FUNCTION s6m_resolve_groups(p s6_stored_plan,rid uuid,expected jsonb) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE result jsonb:='[]';g jsonb;src jsonb;fields text[];k text;e uuid;ordinal_n int;public_key text;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT';
 FOR g IN SELECT j.value FROM jsonb_array_elements(expected->'browserWitnessGroups') WITH ORDINALITY AS j(value,ord) ORDER BY j.ord LOOP
  fields:=CASE g->>'kind' WHEN 'MOBILE_OVERFLOW' THEN ARRAY['evidenceOrdinal'] WHEN 'DESKTOP_MOBILE_SIGNAL_MISMATCH' THEN ARRAY['desktopEvidenceOrdinal','mobileEvidenceOrdinal'] WHEN 'JS_TOGGLE_MAIN_TEXT_GAP' THEN ARRAY['jsOffEvidenceOrdinal','jsOnEvidenceOrdinal'] WHEN 'CROSS_PAGE_MAIN_TEXT_EQUAL' THEN CASE WHEN s6p_browser_revision(v078_rev,v078_rules)='stored-import-evaluator-v12' THEN ARRAY['leftEvidenceOrdinal','rightEvidenceOrdinal'] ELSE NULL END ELSE NULL END;
  IF fields IS NULL THEN RAISE EXCEPTION 'S6n unknown witness group kind or revision';END IF;
  FOREACH k IN ARRAY fields LOOP
   ordinal_n:=(g->>k)::int;public_key:=replace(k,'Ordinal','Id');
   SELECT id INTO e FROM s6_stored_evidence WHERE (workspace_id,project_id,run_id,source,import_id,kind,ordinal)=(p.workspace_id,p.project_id,rid,'BROWSER_COMPARISON_REPORT',(src->>'importId')::uuid,'BROWSER_PROFILE',ordinal_n) AND normalized_sha256=src->>'normalizedSha256';
   IF NOT FOUND THEN RAISE EXCEPTION 'S6m missing exact group evidence';END IF;
   g:=(g-k)||jsonb_build_object(public_key,e);
  END LOOP;
  result:=result||jsonb_build_array(g);
 END LOOP;
 RETURN result;
END $$;


CREATE OR REPLACE FUNCTION s6o_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;ic jsonb;missing text[];reason text;grp jsonb:='[]';refs jsonb:='[]';n int:=0;eligible boolean;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6p_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v13' OR s6o_rule(rid) IS NOT TRUE OR NOT v078_rules ? rid THEN RAISE EXCEPTION 'S6o authoritative plan binding';END IF;
 missing:=CASE rid WHEN 'M-76' THEN ARRAY['OWNER_APPROVED_ACTION_REGISTRY','PAGE_LEVEL_DECLARATION_REVIEW','VERIFIED_INTERFACE_BEHAVIOR','VERIFIED_INTERFACE_DESTINATION']
 WHEN 'F-12' THEN ARRAY['BUSINESS_PRIMARY_DOCUMENTS','EDITORIAL_APPLICABILITY_REVIEW','VERIFIED_AUTHOR_IDENTITY_CREDENTIALS','VERIFIED_MEDIA_FACTS','VERIFIED_TRUST_PAGE_CONTENT']
 ELSE ARRAY['EDITORIAL_REVIEW','EXACT_CONTENT_FRAGMENT_CONTEXT','SEMANTIC_ANSWER_VALIDATION','VERIFIED_QUERY_INTENT'] END;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY';
 IF src IS NOT NULL THEN
  data:=s6o_canonry_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';ic:=q->'issueCoverage';
 END IF;
 eligible:=coalesce(src->>'freshness'='FRESH' AND q->>'runStatus' IN ('COMPLETED','PARTIAL') AND q#>>'{score,historicalDomainVerified}'='true'
 AND q#>>'{crawl,hasCrawlData}'='true' AND q#>>'{crawl,detailsAvailable}'='true' AND q#>>'{crawl,schemaVersion}'='2.0' AND q#>>'{crawl,engineVersion}'='8.2.0'
 AND ic->>'state' IN ('AVAILABLE','PARTIAL') AND ic->>'pageFindings' IN ('AVAILABLE','PARTIAL') AND ic->>'attemptIdSha256' IS NOT NULL AND ic->>'attemptIdSha256'<>'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
 AND (ic->>'auditedPages')::int>=1 AND (ic->>'pagesWithFindingEvidence')::int>=1 AND q#>>'{issueListCoverage,state}' IN ('COMPLETE_RETAINED','PARTIAL_LIMIT')
 AND s6o_epoch_ns(ic->>'observedAt')>=extract(epoch FROM p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400))*1000000000,false);
 IF NOT eligible THEN reason:='CANONRY_SOURCE_MISSING_STALE_OR_UNSUPPORTED';missing:=array_append(missing,'FRESH_COMPATIBLE_CANONRY_FINDINGS');
 ELSE
  WITH issue_rows AS (
   SELECT j AS item,ord::int AS issue_ord FROM jsonb_array_elements(q->'issues') WITH ORDINALITY t(j,ord)
   WHERE s6o_label_rule(j)=rid AND (j->>'affectedPages')::bigint>=1 AND jsonb_array_length(j->'exampleUrlSha256') BETWEEN 1 AND 3
  ), examples AS (
   SELECT issue_ord,item,e.value AS sha,e.ord::int AS example_ord,count(*) OVER(PARTITION BY issue_ord,e.value COLLATE "C") AS hash_count
   FROM issue_rows CROSS JOIN LATERAL jsonb_array_elements_text(item->'exampleUrlSha256') WITH ORDINALITY e(value,ord)
  ), pages AS (
   SELECT j AS page,ord::int AS page_ord,(j->>'urlSha256') COLLATE "C" AS sha,count(*) OVER(PARTITION BY (j->>'urlSha256') COLLATE "C") AS hash_count
   FROM jsonb_array_elements(q->'pages') WITH ORDINALITY t(j,ord)
  ), pairs AS (
   SELECT e.issue_ord,e.example_ord,p0.page_ord,e.item
   FROM examples e JOIN pages p0 ON e.sha COLLATE "C"=p0.sha WHERE e.hash_count=1 AND p0.hash_count=1
   AND p0.page->'sameDomain'='true'::jsonb AND p0.page->>'fetchState'='html' AND p0.page->'httpStatus'='200'::jsonb AND p0.page->>'auditState'='success'
  )
  SELECT coalesce(jsonb_agg(jsonb_build_object('kind','CANONRY_RETAINED_PAGE_FINDING','issueOrdinal',issue_ord,'exampleOrdinal',example_ord,'pageOrdinal',page_ord,'issueEvidenceOrdinal',issue_ord,'pageEvidenceOrdinal',page_ord,'factorId',item->'factorId','code',item->'code','findingType',item->'findingType','disposition',item->'disposition','observedAt',ic->'observedAt') ORDER BY issue_ord,example_ord,page_ord),'[]'::jsonb)
   INTO grp FROM pairs;
  SELECT coalesce(jsonb_agg(jsonb_build_object('source','CANONRY','importId',src->>'importId','kind',kind,'ordinal',ord) ORDER BY kind COLLATE "C",ord),'[]'::jsonb) INTO refs
   FROM (SELECT DISTINCT 'ISSUE'::text AS kind,(j->>'issueOrdinal')::int AS ord FROM jsonb_array_elements(grp) j UNION SELECT 'PAGE'::text,(j->>'pageOrdinal')::int FROM jsonb_array_elements(grp) j) all_refs;
  n:=jsonb_array_length(refs);
  IF jsonb_array_length(grp)>(CASE rid WHEN 'M-76' THEN 9 WHEN 'F-12' THEN 12 ELSE 3 END) OR n>(CASE rid WHEN 'M-76' THEN 12 WHEN 'F-12' THEN 16 ELSE 4 END) THEN RAISE EXCEPTION 'S6o impossible retained bounds';END IF;
  IF n=0 THEN reason:='NO_ELIGIBLE_RETAINED_CANONRY_PAGE_FINDING';missing:=array_append(missing,'RETAINED_SCOPED_PAGE_FINDING');
  ELSE reason:=CASE rid WHEN 'M-76' THEN 'CANONRY_RETAINED_AGENT_EXPOSURE_STRUCTURAL_FINDING' WHEN 'F-12' THEN 'CANONRY_RETAINED_AUTHORSHIP_TRUST_MARKUP_FINDING' ELSE 'CANONRY_RETAINED_DIRECT_ANSWER_HEURISTIC_FINDING' END;END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN n=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',n,'omitted',0,'refs',refs,'canonryIssueWitnessGroups',grp);
END $$;


CREATE OR REPLACE FUNCTION s6o_resolve_groups(p s6_stored_plan,run_id uuid,expected jsonb) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE result jsonb:='[]';g jsonb;src jsonb;k text;kind_n text;e uuid;ordinal_n int;public_key text;run_ref uuid:=run_id;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY';
 FOR g IN SELECT j.value FROM jsonb_array_elements(expected->'canonryIssueWitnessGroups') WITH ORDINALITY AS j(value,ord) ORDER BY j.ord LOOP
  IF g->>'kind'<>'CANONRY_RETAINED_PAGE_FINDING' THEN RAISE EXCEPTION 'S6o exact group kind';END IF;
  FOREACH k IN ARRAY ARRAY['issueEvidenceOrdinal','pageEvidenceOrdinal'] LOOP
   ordinal_n:=(g->>k)::int;public_key:=replace(k,'Ordinal','Id');kind_n:=CASE k WHEN 'issueEvidenceOrdinal' THEN 'ISSUE' ELSE 'PAGE' END;
   SELECT ev.id INTO e FROM s6_stored_evidence ev WHERE (ev.workspace_id,ev.project_id,ev.run_id,ev.source,ev.import_id,ev.kind,ev.ordinal)=(p.workspace_id,p.project_id,run_ref,'CANONRY',(src->>'importId')::uuid,kind_n,ordinal_n) AND ev.normalized_sha256=src->>'normalizedSha256';
   IF NOT FOUND THEN RAISE EXCEPTION 'S6o exact same-run issue/page ref required';END IF;
   g:=(g-k)||jsonb_build_object(public_key,e);
  END LOOP;
  result:=result||jsonb_build_array(g);
 END LOOP;
 RETURN result;
END $$;


CREATE OR REPLACE FUNCTION s6p_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;host_sha text;missing text[];reason text;grp jsonb:='[]';refs jsonb:='[]';matched int:=0;retained int:=0;row_n int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6r_prior_outer_revision(v078_rev,v078_rules) NOT IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') OR s6p_rule(rid) IS NOT TRUE OR NOT v078_rules ? rid THEN RAISE EXCEPTION 'S6p authoritative plan binding';END IF;
 missing:=CASE rid WHEN 'N-44' THEN ARRAY['REPRESENTATIVE_SERP_COVERAGE','VERIFIED_OWNER_VISIBILITY','VERIFIED_QUERY_MARKET_CONTEXT','VERIFIED_SERP_SOURCE_IDENTITY']
 WHEN 'N-45' THEN ARRAY['EDITORIAL_REVIEW','REPRESENTATIVE_SERP_COVERAGE','VERIFIED_QUERY_MARKET_CONTEXT','VERIFIED_QUESTION_AND_ANSWER_CONTENT']
 ELSE ARRAY['REPRESENTATIVE_SERP_COVERAGE','VERIFIED_AI_OVERVIEW_CONTENT','VERIFIED_OWNER_VISIBILITY','VERIFIED_QUERY_MARKET_CONTEXT','VERIFIED_REFERENCE_ATTRIBUTION'] END;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 IF src IS NOT NULL THEN
  data:=(CASE WHEN v082_rev='stored-import-evaluator-v38' THEN s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false) ELSE s6p_serp_advanced_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false) END);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';host_sha:=src->>'declaredProjectHostSha256';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN reason:='SERP_SOURCE_MISSING_OR_STALE';missing:=array_append(missing,'FRESH_COMPATIBLE_SERP_REPORT');
 ELSE
  WITH idx AS MATERIALIZED (SELECT flat_ordinal AS ord,serp_row AS j,(serp_row->>'itemOrdinal')::int AS item_n FROM s6p_serp_rows(q)),
  blocks AS MATERIALIZED (SELECT ord,j,item_n FROM idx WHERE j->>'rowKind'='BLOCK'),
  groups_all AS (
   SELECT b.ord AS parent,NULL::int AS child,jsonb_build_object('kind','SERP_FEATURED_SNIPPET_SOURCE','itemOrdinal',b.item_n,'blockEvidenceOrdinal',b.ord,'observedAt',q->'observedAt','declaredProjectHostHashMatch',b.j#>>'{block,url,hostSha256}'=host_sha) AS g
   FROM blocks b WHERE rid='N-44' AND b.j#>>'{block,type}'='FEATURED_SNIPPET' AND b.j#>>'{block,url,state}'='USABLE'
   UNION ALL
   SELECT b.ord,c.ord,jsonb_build_object('kind','SERP_PAA_QUESTION','itemOrdinal',b.item_n,'questionOrdinal',c.j#>'{question,questionOrdinal}','blockEvidenceOrdinal',b.ord,'questionEvidenceOrdinal',c.ord,'observedAt',q->'observedAt','retainedAnswerCount',jsonb_array_length(c.j#>'{question,answers}'),'usableAnswerCount',a.usable,'declaredProjectHostMatchedAnswerCount',a.matched)
   FROM blocks b JOIN idx c ON c.item_n=b.item_n AND c.j->>'rowKind'='QUESTION'
   CROSS JOIN LATERAL (SELECT count(*) FILTER(WHERE x#>>'{url,state}'='USABLE')::int AS usable,count(*) FILTER(WHERE x#>>'{url,state}'='USABLE' AND x#>>'{url,hostSha256}'=host_sha)::int AS matched FROM jsonb_array_elements(c.j#>'{question,answers}') x) a
   WHERE rid='N-45' AND b.j#>>'{block,type}'='PEOPLE_ALSO_ASK'
   UNION ALL
   SELECT b.ord,c.ord,jsonb_build_object('kind','SERP_AI_OVERVIEW_REFERENCE','itemOrdinal',b.item_n,'referenceLocation',c.j->'referenceLocation','elementOrdinal',c.j->'elementOrdinal','referenceOrdinal',c.j#>'{reference,referenceOrdinal}','blockEvidenceOrdinal',b.ord,'referenceEvidenceOrdinal',c.ord,'observedAt',q->'observedAt','declaredProjectHostHashMatch',c.j#>>'{reference,url,hostSha256}'=host_sha)
   FROM blocks b JOIN idx c ON c.item_n=b.item_n AND c.j->>'rowKind'='REFERENCE'
   WHERE rid='N-46' AND b.j#>>'{block,type}'='AI_OVERVIEW' AND c.j#>>'{reference,url,state}'='USABLE'
  ), ordered AS MATERIALIZED (
   SELECT parent,child,g,CASE WHEN rid='N-44' THEN row_number() OVER(ORDER BY parent,child) ELSE row_number() OVER(ORDER BY parent,child)+dense_rank() OVER(ORDER BY parent) END AS used
   FROM groups_all
  ), retained_groups AS MATERIALIZED (SELECT parent,child,g FROM ordered WHERE used<=100),
  all_refs AS (SELECT parent AS ord FROM ordered UNION SELECT child FROM ordered WHERE child IS NOT NULL),
  kept_refs AS (SELECT parent AS ord FROM retained_groups UNION SELECT child FROM retained_groups WHERE child IS NOT NULL)
  SELECT (SELECT count(*)::int FROM idx),(SELECT count(*)::int FROM all_refs),(SELECT count(*)::int FROM kept_refs),
   (SELECT coalesce(jsonb_agg(g ORDER BY parent,child),'[]'::jsonb) FROM retained_groups),
   (SELECT coalesce(jsonb_agg(jsonb_build_object('source','SERP_ADVANCED_OWNER','importId',src->>'importId','kind','SERP_ROW','ordinal',ord) ORDER BY ord),'[]'::jsonb) FROM kept_refs)
   INTO row_n,matched,retained,grp,refs;
  IF row_n>50000 OR matched>row_n OR retained>100 OR retained>matched OR jsonb_array_length(grp)>100 THEN RAISE EXCEPTION 'S6p impossible row/group bounds';END IF;
  IF matched=0 THEN reason:='NO_ELIGIBLE_RETAINED_SERP_FEATURE';missing:=array_append(missing,CASE rid WHEN 'N-44' THEN 'RETAINED_FEATURED_SNIPPET_SOURCE' WHEN 'N-45' THEN 'RETAINED_PAA_QUESTION' ELSE 'RETAINED_AI_OVERVIEW_REFERENCE' END);
  ELSE reason:=CASE rid WHEN 'N-44' THEN 'SERP_RETAINED_FEATURED_SNIPPET_WITH_SOURCE' WHEN 'N-45' THEN 'SERP_RETAINED_PEOPLE_ALSO_ASK_QUESTION' ELSE 'SERP_RETAINED_AI_OVERVIEW_REFERENCE' END;END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',matched-retained,'refs',refs,'serpWitnessGroups',grp);
END $$;


CREATE OR REPLACE FUNCTION s6p_resolve_groups(p s6_stored_plan,run_id uuid,expected jsonb) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE result jsonb:='[]';g jsonb;src jsonb;k text;e uuid;ordinal_n int;public_key text;run_ref uuid:=run_id;fields text[];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 FOR g IN SELECT j.value FROM jsonb_array_elements(expected->'serpWitnessGroups') WITH ORDINALITY AS j(value,ord) ORDER BY j.ord LOOP
  fields:=CASE g->>'kind' WHEN 'SERP_FEATURED_SNIPPET_SOURCE' THEN ARRAY['blockEvidenceOrdinal'] WHEN 'SERP_PAA_QUESTION' THEN ARRAY['blockEvidenceOrdinal','questionEvidenceOrdinal'] WHEN 'SERP_AI_OVERVIEW_REFERENCE' THEN ARRAY['blockEvidenceOrdinal','referenceEvidenceOrdinal'] ELSE NULL END;
  IF fields IS NULL THEN RAISE EXCEPTION 'S6p exact group kind';END IF;
  FOREACH k IN ARRAY fields LOOP
   ordinal_n:=(g->>k)::int;public_key:=replace(k,'Ordinal','Id');
   SELECT ev.id INTO e FROM s6_stored_evidence ev WHERE (ev.workspace_id,ev.project_id,ev.run_id,ev.source,ev.import_id,ev.kind,ev.ordinal)=(p.workspace_id,p.project_id,run_ref,'SERP_ADVANCED_OWNER',(src->>'importId')::uuid,'SERP_ROW',ordinal_n) AND ev.normalized_sha256=src->>'normalizedSha256';
   IF NOT FOUND THEN RAISE EXCEPTION 'S6p exact same-run typed evidence ref';END IF;
   g:=(g-k)||jsonb_build_object(public_key,e);
  END LOOP;
  result:=result||jsonb_build_array(g);
 END LOOP;
 RETURN result;
END $$;


CREATE OR REPLACE FUNCTION s6q_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;host_sha text;missing text[]:=ARRAY['COMPETITOR_SET_AND_RANK_HISTORY','FIXED_CORE_AND_COMPARABLE_DEPTH','INDEPENDENT_QUERY_MARKET_VERIFICATION','MONITORING_CADENCE'];reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6r_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v15' OR NOT v078_rules ? 'S-12' THEN RAISE EXCEPTION 'S6q authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 IF src IS NOT NULL THEN
  data:=s6p_serp_advanced_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';host_sha:=src->>'declaredProjectHostSha256';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_SERP_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_SERP_REPORT');
 ELSIF q->>'spellState'<>'NONE_REPORTED' THEN
  reason:='SERP_QUERY_CORRECTION_REPORTED';missing:=array_append(missing,'UNCORRECTED_REPORTED_QUERY_CONTEXT');
 ELSE
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','SERP_ADVANCED_OWNER','importId',src->>'importId','kind','SERP_ROW','ordinal',flat_ordinal) ORDER BY flat_ordinal),'[]'::jsonb)
   INTO matched,refs FROM s6p_serp_rows(q)
   WHERE serp_row->>'rowKind'='BLOCK' AND serp_row#>>'{block,type}'='ORGANIC' AND serp_row#>>'{block,url,state}'='USABLE' AND (serp_row#>>'{block,url,hostSha256}') COLLATE "C"=host_sha COLLATE "C";
  IF matched>100 THEN RAISE EXCEPTION 'S6q impossible retained organic count';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_PROJECT_ORGANIC_POSITION';missing:=array_append(missing,'RETAINED_DECLARED_PROJECT_ORGANIC_POSITION');
  ELSE reason:='RETAINED_DECLARED_ORGANIC_POSITION';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6r_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['AMP_VALIDATION','BACKUP_OWNER_EVIDENCE','CACHE_POLICY_AND_EFFECTIVENESS','COMPRESSION_HEADERS_AND_ACTUAL_SAVINGS','INDEPENDENT_REPORT_VERIFICATION','MALWARE_OWNER_EVIDENCE','REPRESENTATIVE_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;retained int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6s_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v16' OR NOT v078_rules ? 'M-X8' THEN RAISE EXCEPTION 'S6r authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER';
 IF src IS NOT NULL THEN
  data:=s6r_lighthouse_delivery_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_LIGHTHOUSE_DELIVERY_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  WITH eligible AS MATERIALIZED (
   SELECT a.ord AS audit_n,(item.j->>'ordinal')::int+CASE WHEN a.ord=2 THEN 500 ELSE 0 END AS slot,
    row_number() OVER(PARTITION BY a.ord ORDER BY (item.j->>'ordinal')::int) AS pick
   FROM jsonb_array_elements(q->'audits') WITH ORDINALITY a(j,ord)
   CROSS JOIN LATERAL jsonb_array_elements(a.j->'items') item(j)
   WHERE a.j->>'state'='MEASURED' AND (item.j->>'wastedBytes')::bigint>0
  ), kept AS MATERIALIZED (SELECT slot FROM eligible ORDER BY pick,audit_n LIMIT 100)
  SELECT (SELECT count(*)::int FROM eligible),(SELECT count(*)::int FROM kept),
   (SELECT coalesce(jsonb_agg(jsonb_build_object('source','LIGHTHOUSE_DELIVERY_OWNER','importId',src->>'importId','kind','LIGHTHOUSE_DELIVERY_ROW','ordinal',slot) ORDER BY slot),'[]'::jsonb) FROM kept)
   INTO matched,retained,refs;
  IF matched>200 OR retained<>least(matched,100) THEN RAISE EXCEPTION 'S6r impossible retained delivery count';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_DELIVERY_DIAGNOSTIC';missing:=array_append(missing,'RETAINED_POSITIVE_DELIVERY_DIAGNOSTIC');
  ELSE reason:='RETAINED_DELIVERY_DIAGNOSTIC_CANDIDATE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',matched-retained,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6s_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['DOM_IMAGE_MEMBERSHIP','FINAL_RESOURCE_AND_MIME_VERIFICATION','IMAGE_DECODE_AND_NATURAL_WIDTH','INDEPENDENT_REPORT_VERIFICATION','LAZY_LOAD_AND_VIEWPORT_COVERAGE','REPEATED_CLEAN_CONTEXT','REPRESENTATIVE_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;cutoff timestamptz;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6t_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v17' OR NOT v078_rules ? 'M-07' THEN RAISE EXCEPTION 'S6s authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER';
 IF src IS NOT NULL THEN
  data:=s6s_har_image_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_HAR_IMAGE_RESPONSE_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  cutoff:=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400);
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','HAR_IMAGE_RESPONSE_OWNER','importId',src->>'importId','kind','HAR_IMAGE_RESPONSE_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
   INTO matched,refs FROM jsonb_array_elements(q->'rows') x(j)
   WHERE (x.j->>'reportedStatus')::int IN (404,410) AND s3q_har_image_response_native_time(x.j,'startedAt')>=cutoff;
  IF matched>100 OR matched<>jsonb_array_length(q->'rows') OR matched<>(q#>>'{counts,retainedCount}')::int THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_HAR_IMAGE_RESPONSE';missing:=array_append(missing,'RETAINED_POSITIVE_HAR_IMAGE_RESPONSE');
  ELSE reason:='RETAINED_HAR_IMAGE_RESPONSE_CANDIDATE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6t_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_CRAWLER_IDENTITY','COMPLETE_TRAFFIC_COVERAGE','INDEPENDENT_MANIFEST_VERIFICATION','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_TIME_WINDOW'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;cutoff timestamptz;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6v_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v18' OR NOT v078_rules ? 'M-65' THEN RAISE EXCEPTION 'S6t authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER';
 IF src IS NOT NULL THEN
  data:=s6t_canonry_traffic_events_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_CANONRY_TRAFFIC_EVENTS_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  cutoff:=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400);
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','CANONRY_TRAFFIC_EVENTS_OWNER','importId',src->>'importId','kind','CANONRY_TRAFFIC_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
   INTO matched,refs FROM jsonb_array_elements(q->'rows') x(j)
   WHERE x.j->>'verificationStatus'='verified' AND (x.j->>'status')::int BETWEEN 100 AND 599 AND (x.j->>'hits')::bigint>0 AND s3r_canonry_traffic_events_native_time(x.j,'tsHour')>=cutoff;
  IF matched>100 OR matched<>jsonb_array_length(q->'rows') OR matched<>(q#>>'{counts,retainedCount}')::int THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_CANONRY_TRAFFIC_EVENT';missing:=array_append(missing,'RETAINED_POSITIVE_CANONRY_TRAFFIC_EVENT');
  ELSE reason:='RETAINED_CANONRY_TRAFFIC_EVENT_CANDIDATE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6v_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_PAGE_CONTENT','BROWSER_RENDER_COMPARISON','IMPORTANT_FACT_VERIFICATION','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_PAGE_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6w_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v19' OR NOT v078_rules ? 'M-66' THEN RAISE EXCEPTION 'S6v authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER';
 IF src IS NOT NULL THEN
  data:=s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AGENT_READINESS_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','ELMO_AGENT_READINESS_OWNER','importId',src->>'importId','kind','ELMO_AGENT_READINESS_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
   INTO matched,refs FROM jsonb_array_elements(q->'rows') x(j)
   WHERE q->>'reportedCheckStatus' IN ('warn','fail');
  IF matched>100 OR matched<>jsonb_array_length(q->'rows') OR matched<>(q->>'affectedPageCount')::int THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_ELMO_AGENT_READINESS_PAGE';missing:=array_append(missing,'RETAINED_AFFECTED_PAGE_REFERENCE');
  ELSE reason:='RETAINED_ELMO_AGENT_READINESS_PAGE_CANDIDATE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6w_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_ANSWER_CONTENT','EDITORIAL_ACCEPTANCE','EXPECTED_QUESTION_INTENT','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_EDITORIAL_COVERAGE','REQUIRED_FACTS_AND_CONDITIONS'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6x_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v20' OR NOT v078_rules ? 'F-06' THEN RAISE EXCEPTION 'S6w authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER';
 IF src IS NOT NULL THEN
  data:=s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_ARTICLE_PASSAGES_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','ELMO_ARTICLE_PASSAGES_OWNER','importId',src->>'importId','kind','ELMO_ARTICLE_PASSAGE_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
   INTO matched,refs FROM jsonb_array_elements(q->'rows') x(j)
   WHERE q->>'reportedCheckStatus' IN ('warn','fail');
  IF matched>100 OR matched<>jsonb_array_length(q->'rows') OR matched<>(q->>'affectedPageCount')::int THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_ELMO_ARTICLE_PASSAGE_PAGE';missing:=array_append(missing,'RETAINED_REPORTED_WEAK_PAGE_REFERENCE');
  ELSE reason:='RETAINED_ELMO_ARTICLE_PASSAGE_PAGE_CANDIDATE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6x_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_BOT_ACCESS','ACTUAL_DOM_LINKS','ACTUAL_VIDEO_PLAYBACK','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_ASSET_COVERAGE','VERIFIED_WIRE_HTTP_AND_MIME'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6y_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v21' OR NOT v078_rules ? 'M-68' THEN RAISE EXCEPTION 'S6x authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER';
 IF src IS NOT NULL THEN
  data:=s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_HAR_VIDEO_RESPONSE_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','HAR_VIDEO_RESPONSE_OWNER','importId',src->>'importId','kind','HAR_VIDEO_RESPONSE_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
   INTO matched,refs FROM jsonb_array_elements(q->'rows') x(j)
   WHERE ((x.j->>'reportedStatus')::int IN (404,410) AND x.j->>'candidateKind'='REPORTED_HTTP_NOT_FOUND') OR ((x.j->>'reportedStatus')::int=200 AND x.j->>'candidateKind'='REPORTED_NONVIDEO_MIME_HTTP200' AND x.j->>'reportedMime' IN ('text/html','application/json'));
  IF matched>100 OR matched<>jsonb_array_length(q->'rows') OR matched<>(q#>>'{counts,retainedCount}')::int THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF matched=0 THEN reason:='NO_RETAINED_HAR_VIDEO_RESPONSE_ROW';missing:=array_append(missing,'RETAINED_REPORTED_VIDEO_RESPONSE');
  ELSE reason:='RETAINED_HAR_VIDEO_RESPONSE_CANDIDATE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6y_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_AUDIT_EXECUTION','CROSS_TOOL_CONCORDANCE','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_AUDIT_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6z_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v22' OR NOT v078_rules ? 'S-01' THEN RAISE EXCEPTION 'S6y authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER';
 IF src IS NOT NULL THEN
  data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AUDIT_MANIFEST_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF (SELECT count(DISTINCT j->>'group') FROM jsonb_array_elements(q->'checks') j WHERE j->>'reportedStatus' IN ('pass','warn','fail'))<>3 THEN
  reason:='REPORTED_ELMO_AUDIT_STATUS_GROUPS_INSUFFICIENT';missing:=array_append(missing,'REPORTED_EVALUATED_STATUS_EACH_GROUP');
 ELSE
  SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','ELMO_AUDIT_MANIFEST_OWNER','importId',src->>'importId','kind','ELMO_AUDIT_MANIFEST_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
   INTO matched,refs FROM jsonb_array_elements(q->'checks') x(j);
  IF matched<>39 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  reason:='RETAINED_ELMO_AUDIT_STATUS_MANIFEST';
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6z_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_AGENT_AUTHENTICATION','ACTUAL_HTTP_RESPONSE_VERIFICATION','ACTUAL_TASK_SESSION_CONTINUITY','INDEPENDENT_NATIVE_REPORT_VERIFICATION','REPRESENTATIVE_SEQUENCE_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;first_error int;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6aa_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v23' OR NOT v078_rules ? 'S-02' THEN RAISE EXCEPTION 'S6z authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER';
 IF src IS NOT NULL THEN
  data:=s6z_canonry_agent_journey_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_CANONRY_AGENT_JOURNEY_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF jsonb_array_length(q->'rows')<2 OR EXISTS(SELECT 1 FROM jsonb_array_elements(q->'rows') j WHERE j->>'reportedMethod' IS DISTINCT FROM 'GET' OR j->>'reportedVerificationStatus' IS DISTINCT FROM 'verified' OR j->>'reportedTrust' IS DISTINCT FROM 'verified' OR j->'reportedTrustReasons' IS DISTINCT FROM '["ip-in-published-list","documented-user-agent"]'::jsonb OR jsonb_typeof(j->'verificationManifestSha256') IS DISTINCT FROM 'string' OR (j->>'verificationManifestSha256') !~ '^[0-9a-f]{64}$') THEN
  reason:='RETAINED_CANONRY_AGENT_JOURNEY_SEQUENCE_INSUFFICIENT';missing:=array_append(missing,'REPORTED_VERIFIED_SEQUENCE');
 ELSE
  SELECT min((j->>'ordinal')::int) INTO first_error FROM jsonb_array_elements(q->'rows') j WHERE (j->>'reportedStatus')::int BETWEEN 400 AND 599;
  IF first_error IS NULL THEN reason:='NO_REPORTED_CANONRY_AGENT_JOURNEY_HTTP_ERROR';missing:=array_append(missing,'RETAINED_REPORTED_HTTP_ERROR');
  ELSE
   SELECT count(*)::int,coalesce(jsonb_agg(jsonb_build_object('source','CANONRY_AGENT_JOURNEY_OWNER','importId',src->>'importId','kind','CANONRY_AGENT_EVENT_ROW','ordinal',(x.j->>'ordinal')::int) ORDER BY (x.j->>'ordinal')::int),'[]'::jsonb)
    INTO matched,refs FROM jsonb_array_elements(q->'rows') x(j);
   IF matched NOT BETWEEN 2 AND 100 OR matched<>(q->>'reportedEventCount')::int OR first_error NOT BETWEEN 1 AND matched THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   reason:='RETAINED_CANONRY_AGENT_JOURNEY_ERROR_SEQUENCE';
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6aa_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_SITEMAP_ENTRY_VERIFICATION','CMS_CONTENT_CHANGE_HISTORY','INDEPENDENT_NATIVE_REPORT_VERIFICATION','LASTMOD_DATE_ACCURACY','REPRESENTATIVE_SITEMAP_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6ab_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v24' OR NOT v078_rules ? 'M-70' THEN RAISE EXCEPTION 'S6aa authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER';
 IF src IS NOT NULL THEN
  data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data#>'{receipt,checks,23}';
  IF jsonb_array_length(data#>'{receipt,checks}')<>39 OR jsonb_typeof(q) IS DISTINCT FROM 'object' OR (SELECT count(*) FROM jsonb_object_keys(q))<>4 OR q->'ordinal' IS DISTINCT FROM '24'::jsonb OR q->>'checkId' IS DISTINCT FROM 'sitemap-lastmod' OR q->>'group' IS DISTINCT FROM 'read' OR q->>'reportedStatus' IS NULL OR q->>'reportedStatus' NOT IN ('warn','pass','fail','not_checked','info') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AUDIT_MANIFEST_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF q->>'reportedStatus'<>'warn' THEN
  reason:='NO_RETAINED_ELMO_SITEMAP_LASTMOD_WARNING';missing:=array_append(missing,'RETAINED_REPORTED_SITEMAP_LASTMOD_WARNING');
 ELSE
  reason:='RETAINED_ELMO_SITEMAP_LASTMOD_WARNING';matched:=1;
  refs:=jsonb_build_array(jsonb_build_object('source','ELMO_AUDIT_MANIFEST_OWNER','importId',src->>'importId','kind','ELMO_AUDIT_MANIFEST_ROW','ordinal',24));
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ab_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_CONTENT_FACT_VALIDITY','ACTUAL_PAGE_DATE_VERIFICATION','GSC_PAGE_TRAFFIC_PRIORITY','INDEPENDENT_NATIVE_REPORT_VERIFICATION','OWNER_CONTENT_VALIDITY_REGISTRY','REPRESENTATIVE_CONTENT_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6ac_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v25' OR NOT v078_rules ? 'N-10' THEN RAISE EXCEPTION 'S6ab authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER';
 IF src IS NOT NULL THEN
  data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data#>'{receipt,checks,30}';
  IF jsonb_array_length(data#>'{receipt,checks}')<>39 OR jsonb_typeof(q) IS DISTINCT FROM 'object' OR (SELECT count(*) FROM jsonb_object_keys(q))<>4 OR q->'ordinal' IS DISTINCT FROM '31'::jsonb OR q->>'checkId' IS DISTINCT FROM 'content-freshness' OR q->>'group' IS DISTINCT FROM 'understand' OR q->>'reportedStatus' IS NULL OR q->>'reportedStatus' NOT IN ('warn','pass','fail','not_checked','info') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AUDIT_MANIFEST_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF q->>'reportedStatus'<>'warn' THEN
  reason:='NO_RETAINED_ELMO_CONTENT_FRESHNESS_WARNING';missing:=array_append(missing,'RETAINED_REPORTED_CONTENT_FRESHNESS_WARNING');
 ELSE
  reason:='RETAINED_ELMO_CONTENT_FRESHNESS_WARNING';matched:=1;
  refs:=jsonb_build_array(jsonb_build_object('source','ELMO_AUDIT_MANIFEST_OWNER','importId',src->>'importId','kind','ELMO_AUDIT_MANIFEST_ROW','ordinal',31));
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ac_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_VISIBLE_SOCIAL_LINK_VERIFICATION','INDEPENDENT_NATIVE_REPORT_VERIFICATION','OWNER_SOCIAL_PROFILE_REGISTRY','PROFILE_OWNERSHIP_CONFIRMATION','PROFILE_STATUS_VERIFICATION','REPRESENTATIVE_MARKET_LANGUAGE_COVERAGE','SOCIAL_PROFILE_URL_CONCORDANCE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6ad_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v26' OR NOT v078_rules ? 'M-56' THEN RAISE EXCEPTION 'S6ac authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER';
 IF src IS NOT NULL THEN
  data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data#>'{receipt,checks,27}';
  IF jsonb_array_length(data#>'{receipt,checks}')<>39 OR jsonb_typeof(q) IS DISTINCT FROM 'object' OR (SELECT count(*) FROM jsonb_object_keys(q))<>4 OR q->'ordinal' IS DISTINCT FROM '28'::jsonb OR q->>'checkId' IS DISTINCT FROM 'json-ld-sameas' OR q->>'group' IS DISTINCT FROM 'understand' OR q->>'reportedStatus' IS NULL OR q->>'reportedStatus' NOT IN ('warn','pass','fail','not_checked','info') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AUDIT_MANIFEST_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF q->>'reportedStatus' NOT IN ('warn','fail') THEN
  reason:='NO_RETAINED_ELMO_JSON_LD_SAMEAS_ISSUE';missing:=array_append(missing,'RETAINED_REPORTED_JSON_LD_SAMEAS_ISSUE');
 ELSE
  reason:='RETAINED_ELMO_JSON_LD_SAMEAS_ISSUE';matched:=1;
  refs:=jsonb_build_array(jsonb_build_object('source','ELMO_AUDIT_MANIFEST_OWNER','importId',src->>'importId','kind','ELMO_AUDIT_MANIFEST_ROW','ordinal',28));
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ad_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_AI_BOT_UA_RESPONSE_DETAILS','CURRENT_SITE_RESPONSE_VERIFICATION','INDEPENDENT_NATIVE_REPORT_VERIFICATION','PROBE_SCOPE_AND_COVERAGE_VERIFICATION','VERIFIED_REAL_BOT_AVAILABILITY'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6ae_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v27' OR NOT v078_rules ? 'M-63' THEN RAISE EXCEPTION 'S6ad authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER';
 IF src IS NOT NULL THEN
  data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data#>'{receipt,checks,5}';
  IF jsonb_array_length(data#>'{receipt,checks}')<>39 OR jsonb_typeof(q) IS DISTINCT FROM 'object' OR (SELECT count(*) FROM jsonb_object_keys(q))<>4 OR q->'ordinal' IS DISTINCT FROM '6'::jsonb OR q->>'checkId' IS DISTINCT FROM 'bot-reachability' OR q->>'group' IS DISTINCT FROM 'reach' OR q->>'reportedStatus' IS NULL OR q->>'reportedStatus' NOT IN ('warn','pass','fail','not_checked','info') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AUDIT_MANIFEST_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF q->>'reportedStatus' NOT IN ('pass','warn','fail') THEN
  reason:='NO_RETAINED_ELMO_BOT_REACHABILITY_STATUS';missing:=array_append(missing,'RETAINED_REPORTED_BOT_REACHABILITY_STATUS');
 ELSE
  reason:='RETAINED_ELMO_BOT_REACHABILITY_STATUS';matched:=1;
  refs:=jsonb_build_array(jsonb_build_object('source','ELMO_AUDIT_MANIFEST_OWNER','importId',src->>'importId','kind','ELMO_AUDIT_MANIFEST_ROW','ordinal',6));
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ae_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;
DECLARE missing text[]:=ARRAY['ACTUAL_VISIBLE_PRICE_AND_TERMS','APPROVED_BUSINESS_REFERENCE','CONTACT_GUARANTEE_RETURN_VERIFICATION','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MARKET_CURRENCY_OFFER_CONCORDANCE','PRICING_LINK_AND_DESTINATION_VERIFICATION','REPRESENTATIVE_PAGE_COVERAGE'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6af_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v28' OR NOT v078_rules ? 'N-26' THEN RAISE EXCEPTION 'S6ae authoritative plan binding';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER';
 IF src IS NOT NULL THEN
  data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data#>'{receipt,checks,34}';
  IF jsonb_array_length(data#>'{receipt,checks}')<>39 OR jsonb_typeof(q) IS DISTINCT FROM 'object' OR (SELECT count(*) FROM jsonb_object_keys(q))<>4 OR q->'ordinal' IS DISTINCT FROM '35'::jsonb OR q->>'checkId' IS DISTINCT FROM 'pricing' OR q->>'group' IS DISTINCT FROM 'understand' OR q->>'reportedStatus' IS NULL OR q->>'reportedStatus' NOT IN ('warn','pass','fail','not_checked','info') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness'<>'FRESH' THEN
  reason:='FRESH_COMPATIBLE_ELMO_AUDIT_MANIFEST_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSIF q->>'reportedStatus' NOT IN ('info','pass','warn') THEN
  reason:='NO_RETAINED_ELMO_HOMEPAGE_PRICING_LINK_STATUS';missing:=array_append(missing,'RETAINED_REPORTED_HOMEPAGE_PRICING_LINK_STATUS');
 ELSE
  reason:='RETAINED_ELMO_HOMEPAGE_PRICING_LINK_STATUS';matched:=1;
  refs:=jsonb_build_array(jsonb_build_object('source','ELMO_AUDIT_MANIFEST_OWNER','importId',src->>'importId','kind','ELMO_AUDIT_MANIFEST_ROW','ordinal',35));
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6af_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;q jsonb;m jsonb;start_d date;end_d date;
DECLARE missing text[]:=ARRAY['APPROVED_BUSINESS_SCOPE','APPROVED_KEYWORD_INVENTORY','COMPETITOR_KEYWORD_OBSERVATIONS','INDEPENDENT_GSC_VERIFICATION','MARKET_LANGUAGE_AND_QUERY_TEXT','QUERY_PAGE_POSITION_CONCORDANCE','SEMANTIC_COVERAGE_VERIFICATION'];
DECLARE reason text;refs jsonb:='[]';matched int:=0;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR s6ag_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v29' OR NOT v078_rules ? 'N-01' THEN RAISE EXCEPTION 'S6af authoritative plan binding';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_QUERY_CSV')>1 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_QUERY_CSV';
 IF src IS NOT NULL THEN
  -- The immutable plan/run proof independently verifies the full normalized digest.
  -- Reuse that frozen source here, checking the exact retained declaration and row identity.
  data:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,'GSC_QUERY_CSV',(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF data->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=data->'receipt';m:=q->'declared';
  IF NOT s3f_shape(q,ARRAY['workspaceId','projectId','configVersionId','importId','revision','sourceTrust','declared','rawFileSha256','rawFileBytes','normalizedSha256','parsedAt','coverage','returnedRows','rows','populationCoverageKnown','authorizesMetricPass'])
   OR ROW(q->>'workspaceId',q->>'projectId',q->>'configVersionId',q->>'revision',q->>'sourceTrust',q->>'coverage') IS DISTINCT FROM ROW(p.workspace_id::text,p.project_id::text,p.config_version_id::text,'gsc-query-csv-v1','OWNER_UPLOADED_UNVERIFIED','OWNER_EXPORTED_TOP_ROWS_UNKNOWN')
   OR q->>'normalizedSha256' IS DISTINCT FROM src->>'normalizedSha256' OR NOT s3f_sha(q->'normalizedSha256')
   OR src->>'sourceVersion' IS DISTINCT FROM 'owner-upload-v1' OR src->>'attribution' IS DISTINCT FROM 'PROPERTY_LEVEL_ONLY'
   OR q->'populationCoverageKnown' IS DISTINCT FROM 'false'::jsonb OR q->'authorizesMetricPass' IS DISTINCT FROM 'false'::jsonb
   OR jsonb_typeof(q->'returnedRows') IS DISTINCT FROM 'number' OR NOT coalesce(q->>'returnedRows'~'^[0-9]{1,4}$',false) OR jsonb_typeof(q->'rows') IS DISTINCT FROM 'array'
   OR NOT s3f_shape(m,ARRAY['propertyKind','sitePropertySha256','startDate','endDate','timezone','searchType','scope','ownerDeclaredFinal','countryEquals','deviceEquals','confirmOnlyDeclaredFilters','locale','delimiter','decimal','ctrFormat','mapping'])
   OR NOT s3f_sha(m->'sitePropertySha256') OR NOT coalesce(m->>'propertyKind' IN ('URL_PREFIX','DOMAIN'),false)
   OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR NOT coalesce(m->>'searchType' IN ('WEB','IMAGE','VIDEO','NEWS'),false)
   OR m->>'scope' IS DISTINCT FROM 'OVERALL' OR jsonb_typeof(m->'ownerDeclaredFinal') IS DISTINCT FROM 'boolean'
   OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb
   OR jsonb_typeof(m->'startDate') IS DISTINCT FROM 'string' OR jsonb_typeof(m->'endDate') IS DISTINCT FROM 'string'
   OR NOT coalesce(m->>'startDate'~'^\d{4}-\d{2}-\d{2}$',false) OR NOT coalesce(m->>'endDate'~'^\d{4}-\d{2}-\d{2}$',false)
  THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  start_d:=(m->>'startDate')::date;end_d:=(m->>'endDate')::date;
  IF end_d<start_d OR end_d-start_d>=90 OR end_d>((src->>'importedAt')::timestamptz AT TIME ZONE 'America/Los_Angeles')::date
   OR (q->>'returnedRows')::int NOT BETWEEN 0 AND 1000 OR jsonb_array_length(q->'rows')<>(q->>'returnedRows')::int
   OR (SELECT count(DISTINCT j->>'querySha256') FROM jsonb_array_elements(q->'rows') j)<>(q->>'returnedRows')::int
   OR EXISTS(SELECT 1 FROM jsonb_array_elements(q->'rows') WITH ORDINALITY x(j,ord)
    WHERE NOT s3f_shape(j,ARRAY['ordinal','querySha256','clicks','impressions','ctr','position','n07Candidate','zeroEncoded'])
     OR jsonb_typeof(j->'ordinal') IS DISTINCT FROM 'number' OR j->>'ordinal' IS DISTINCT FROM ord::text OR NOT s3f_sha(j->'querySha256')
     OR jsonb_typeof(j->'zeroEncoded') IS DISTINCT FROM 'array'
     OR (j->'impressions' IS DISTINCT FROM 'null'::jsonb AND NOT (CASE WHEN jsonb_typeof(j->'impressions')='number' AND coalesce(j->>'impressions'~'^[0-9]{1,16}$',false)
       THEN (j->>'impressions')::numeric BETWEEN 1 AND 9007199254740991 AND NOT j->'zeroEncoded' ? 'IMPRESSIONS' ELSE false END)))
  THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF src IS NULL OR src->>'freshness' IS DISTINCT FROM 'FRESH' OR m->>'searchType' IS DISTINCT FROM 'WEB' OR m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb
  OR end_d-start_d<>89 OR end_d>=(p.created_at AT TIME ZONE 'America/Los_Angeles')::date THEN
  reason:='FRESH_COMPATIBLE_OWNER_DECLARED_QUERY_90D_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
 ELSE
  SELECT count(*)::int INTO matched FROM jsonb_array_elements(q->'rows') j WHERE coalesce((j->>'impressions')::numeric,0)>0;
  IF matched=0 THEN
   reason:='NO_RETAINED_POSITIVE_GSC_QUERY_ROWS';missing:=array_append(missing,'RETAINED_POSITIVE_GSC_QUERY_ROWS');
  ELSE
   reason:='RETAINED_OWNER_DECLARED_GSC_QUERY_ROWS_90D';
   SELECT coalesce(jsonb_agg(jsonb_build_object('source','GSC_QUERY_CSV','importId',src->>'importId','kind','QUERY','ordinal',ord) ORDER BY ord),'[]'::jsonb) INTO refs
    FROM (SELECT (j->>'ordinal')::int ord FROM jsonb_array_elements(q->'rows') j WHERE coalesce((j->>'impressions')::numeric,0)>0 ORDER BY ord LIMIT 100) retained;
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',greatest(0,matched-100),'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ag_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE r jsonb;src jsonb;pair jsonb;ord int;n int;f int;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_INCOMPLETE_DEPTH_REVIEW','MANUAL_MIXED_INTENT_REVIEW','REPRESENTATIVE_SERP_COVERAGE','SIGNIFICANT_URL_PARAMETER_REVIEW'];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v078_rev NOT IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-03' THEN RAISE EXCEPTION 'S6ag expected pair rule';END IF;
 r:=s6ag_bound_corpus(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_CORPUS_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_CORPUS');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
  n:=(src#>>'{receiptSummary,coreCount}')::int;f:=(src#>>'{receiptSummary,freshEligibleCount}')::int;
  IF f<2 THEN reason:='FRESH_ELIGIBLE_SERP_CORPUS_PAIR_REQUIRED';missing:=array_append(missing,'FRESH_ELIGIBLE_SERP_CORPUS_PAIR');
  ELSE
   FOR ord IN 1..n*(n-1)/2 LOOP
    pair:=s6ag_pair(r,p.created_at,p.max_age_days,ord);
    IF pair IS NOT NULL THEN refs:=refs||jsonb_build_array(jsonb_build_object('source','SERP_ADVANCED_CORPUS_OWNER','importId',src->>'importId','kind','SERP_CORPUS_PAIR','ordinal',ord));matched:=matched+1;END IF;
   END LOOP;
   IF matched=0 THEN reason:='NO_RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS';missing:=array_append(missing,'RETAINED_SERP_CORPUS_PAIR_WITH_THREE_COMMON_URLS');
   ELSE reason:='RETAINED_SERP_CORPUS_PAIR_THREE_COMMON_URLS';END IF;
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ah_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE r jsonb;src jsonb;hosts jsonb;f int;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['APPROVED_HOST_GROUPING_RULE','APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','COMPETITORS_DOMAIN_LABS_OBSERVATIONS','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_GEOGRAPHY_OFFER_AUDIENCE_REVIEW','MANUAL_INCOMPLETE_DEPTH_REVIEW','MANUAL_RELEVANT_COMPETITOR_SELECTION','REPRESENTATIVE_SERP_COVERAGE','VERIFIED_QUERY_CLUSTER_MEMBERSHIP'];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v078_rev NOT IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-14' THEN RAISE EXCEPTION 'S6ah expected host rule';END IF;
 r:=s6ag_bound_corpus(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_CORPUS_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_CORPUS');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
  f:=(src#>>'{receiptSummary,freshEligibleCount}')::int;
  hosts:=s6ah_hosts(r,p.created_at,p.max_age_days,NULL);
  matched:=jsonb_array_length(hosts);
  IF f=0 THEN
   IF matched<>0 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   reason:='FRESH_ELIGIBLE_SERP_CORPUS_MEMBER_REQUIRED';missing:=array_append(missing,'FRESH_ELIGIBLE_SERP_CORPUS_MEMBER');
  ELSE
   IF matched NOT BETWEEN 1 AND least(100,10*f) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   SELECT jsonb_agg(jsonb_build_object('source','SERP_ADVANCED_CORPUS_OWNER','importId',src->>'importId','kind','SERP_CORPUS_HOST','ordinal',(j->>'hostOrdinal')::int) ORDER BY (j->>'hostOrdinal')::int) INTO refs FROM jsonb_array_elements(hosts) j;
   reason:='RETAINED_SERP_CORPUS_HOST_QUERY_INVENTORY';
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ai_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE r jsonb;src jsonb;members jsonb;hosts jsonb;statuses jsonb;actual_statuses jsonb;host_rows jsonb;member_rows jsonb;f int;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['APPROVED_HOST_GROUPING_RULE','APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','APPROVED_RELEVANT_COMPETITOR_SET','GEO_AI_OVERVIEW_CITATION_OBSERVATIONS','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_INCOMPLETE_DEPTH_REVIEW','OPENSEO_SAVED_KEYWORDS_SNAPSHOT','VERIFIED_COMPARABLE_QUERY_PERIODS','VERIFIED_VISIBILITY_DENOMINATORS'];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v078_rev NOT IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-15' THEN RAISE EXCEPTION 'S6ai expected member rank rule';END IF;
 r:=s6ag_bound_corpus(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_CORPUS_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_CORPUS');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
  f:=(src#>>'{receiptSummary,freshEligibleCount}')::int;
  members:=s6ai_member_ranks(r,p.created_at,p.max_age_days,NULL);
  matched:=jsonb_array_length(members);
  SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',(j->>'ordinal')::int,'observedAt',j->'observedAt') ORDER BY (j->>'ordinal')::int),'[]'::jsonb) INTO statuses FROM jsonb_array_elements(src#>'{receiptSummary,memberStatuses}') j WHERE j->'eligibleDepth10'='true'::jsonb AND j->'freshAtPlan'='true'::jsonb;
  SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',(j->>'memberOrdinal')::int,'observedAt',j->'observedAt') ORDER BY (j->>'memberOrdinal')::int),'[]'::jsonb) INTO actual_statuses FROM jsonb_array_elements(members) j;
  IF matched IS DISTINCT FROM f OR matched NOT BETWEEN 0 AND 10 OR statuses IS DISTINCT FROM actual_statuses THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF v078_rules ? 'N-14' THEN
   -- Independent compact typed projection from the SAME already-bound receipt.
   -- Compare exact masked membership; never re-prove the original payload here.
   hosts:=s6ah_hosts(r,p.created_at,p.max_age_days,NULL);
   SELECT coalesce(jsonb_agg(jsonb_build_array((h->>'hostOrdinal')::int,(m->>'memberOrdinal')::int,ord::int,m->'observedAt') ORDER BY (h->>'hostOrdinal')::int,(m->>'memberOrdinal')::int,ord::int),'[]'::jsonb) INTO host_rows
   FROM jsonb_array_elements(hosts) h CROSS JOIN LATERAL jsonb_array_elements(h->'memberMatches') m CROSS JOIN LATERAL jsonb_array_elements_text(m->'itemOrdinals') x(ord);
   SELECT coalesce(jsonb_agg(jsonb_build_array((h->>'hostOrdinal')::int,(m->>'memberOrdinal')::int,(q->>'itemOrdinal')::int,m->'observedAt') ORDER BY (h->>'hostOrdinal')::int,(m->>'memberOrdinal')::int,(q->>'itemOrdinal')::int),'[]'::jsonb) INTO member_rows
   FROM jsonb_array_elements(members) m CROSS JOIN LATERAL jsonb_array_elements(m->'hostMatches') h CROSS JOIN LATERAL jsonb_array_elements(h->'rows') q;
   IF host_rows IS DISTINCT FROM member_rows THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END IF;
  IF f=0 THEN reason:='FRESH_ELIGIBLE_SERP_CORPUS_MEMBER_REQUIRED';missing:=array_append(missing,'FRESH_ELIGIBLE_SERP_CORPUS_MEMBER');
  ELSE
   SELECT jsonb_agg(jsonb_build_object('source','SERP_ADVANCED_CORPUS_OWNER','importId',src->>'importId','kind','SERP_CORPUS_MEMBER_RANKS','ordinal',(j->>'memberOrdinal')::int) ORDER BY (j->>'memberOrdinal')::int) INTO refs FROM jsonb_array_elements(members) j;
   reason:='RETAINED_SERP_CORPUS_MEMBER_HOST_BEST_RANKS';
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6aj_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE r jsonb;src jsonb;blocks jsonb;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE','CONTENT_TYPE_CLASSIFICATION','INDEPENDENT_NATIVE_SERP_VERIFICATION','LOCAL_PACK_OBSERVATIONS','MANUAL_AMBIGUOUS_INTENT_REVIEW','REPRESENTATIVE_SERP_COVERAGE','TARGET_PAGE_CONTENT_EVIDENCE','VERIFIED_QUERY_INTENT_MATCH'];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v078_rev NOT IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-04' THEN RAISE EXCEPTION 'S6aj expected feature block rule';END IF;
 r:=s6aj_bound_serp(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_REPORT_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_REPORT');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
  blocks:=s6aj_feature_blocks(r,p.created_at,p.max_age_days,NULL);matched:=jsonb_array_length(blocks);
  IF src->>'freshness'='STALE' THEN reason:='FRESH_COMPATIBLE_SERP_REPORT_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_SERP_REPORT');
  ELSIF r->>'spellState'='CORRECTION_REPORTED' THEN reason:='SERP_QUERY_CORRECTION_REPORTED';missing:=array_append(missing,'UNCORRECTED_REPORTED_QUERY_CONTEXT');
  ELSIF matched=0 THEN reason:='NO_RETAINED_SERP_FEATURE_BLOCK';missing:=array_append(missing,'RETAINED_SERP_FEATURE_BLOCKS');
  ELSE
   SELECT jsonb_agg(jsonb_build_object('source','SERP_ADVANCED_OWNER','importId',src->>'importId','kind','SERP_FEATURE_BLOCK','ordinal',(j->>'itemOrdinal')::int) ORDER BY (j->>'itemOrdinal')::int) INTO refs FROM jsonb_array_elements(blocks) j;
   reason:='RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS';
  END IF;
  IF (src->>'freshness'='STALE' OR r->>'spellState'='CORRECTION_REPORTED') AND matched<>0 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',0,'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ak_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE q jsonb;src jsonb;m jsonb;derived jsonb;observed timestamptz;imported timestamptz;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['DAILY_AI_TOTALS','DROPPED_OUT_PAGE_EVIDENCE','INDEX_STATUS_OBSERVATIONS','INDEPENDENT_GSC_VERIFICATION','SCHEDULED_INDEX_MONITORING'];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v078_rev NOT IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'S-06' THEN RAISE EXCEPTION 'S6ak expected AI PAGE rule';END IF;
 q:=s6ak_bound_page(p);
 IF q IS NULL THEN reason:='OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_GSC_PAGE_REPORT');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
  m:=q->'declared';imported:=(src->>'importedAt')::timestamptz;
  observed:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
  IF m->>'scope' IS DISTINCT FROM 'GENERATIVE_AI' OR m->>'searchType' IS DISTINCT FROM 'WEB' THEN reason:='GSC_AI_PAGE_SCOPE_INCOMPATIBLE';missing:=array_append(missing,'GSC_AI_WEB_PAGE_SCOPE');
  ELSIF m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb OR observed>imported OR observed>p.created_at OR (m->>'endDate')::date>=(p.created_at AT TIME ZONE 'America/Los_Angeles')::date THEN reason:='GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE';missing:=array_append(missing,'COMPLETE_OWNER_DECLARED_GSC_PERIOD');
  ELSIF src->>'freshness' IS DISTINCT FROM 'FRESH' THEN reason:='FRESH_GSC_AI_PAGE_REPORT_REQUIRED';missing:=array_append(missing,'FRESH_GSC_AI_PAGE_REPORT');
  ELSE
   derived:=s6ak_ai_page_rows(q,imported,p.created_at,p.max_age_days,NULL);matched:=(derived->>'matched')::int;
   IF matched=0 THEN reason:='NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS';missing:=array_append(missing,'RETAINED_POSITIVE_GSC_AI_PAGE_ROWS');
   ELSE
    reason:='RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS';
    SELECT coalesce(jsonb_agg(jsonb_build_object('source','GSC_PAGE_CSV','importId',src->>'importId','kind','GSC_AI_PAGE_ROW','ordinal',(j->>'pageOrdinal')::int) ORDER BY (j->>'pageOrdinal')::int),'[]'::jsonb) INTO refs FROM jsonb_array_elements(derived->'rows') j;
    IF jsonb_array_length(refs)<>least(matched,100) THEN RAISE EXCEPTION 'S6ak invalid qualifying prefix';END IF;
   END IF;
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(x ORDER BY x COLLATE "C") FROM unnest(missing) x),'matched',matched,'omitted',greatest(0,matched-100),'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6al_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;gs jsonb;os jsonb;gd jsonb;od jsonb;q jsonb;o jsonb;m jsonb;derived jsonb;pair jsonb;refs jsonb:='[]';matched int:=0;report_end timestamptz;reason text;
DECLARE missing text[]:=ARRAY['CONTENT_GAP_INSPECTION','CONTROLLED_PERIOD_COMPARISON','GA4_ORGANIC_LANDING_KEY_EVENTS','INDEPENDENT_GSC_VERIFICATION','INTENT_ALIGNMENT_EVIDENCE','LIVE_INTEGRATION_VERIFICATION','URL_VARIANT_REVIEW'];
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR v078_rev IS DISTINCT FROM 'stored-import-evaluator-v35' OR NOT v078_rules ? 'F-09' THEN RAISE EXCEPTION 'S6al exact expected plan binding';END IF;
 BEGIN
  PERFORM s6al_residual_sources(v078_rev,v078_rules,v078_sources);
 EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END;
 SELECT j INTO gs FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
 SELECT j INTO os FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='OPENSEO';
 IF gs IS NOT NULL THEN
  gd:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(gs->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (gd->'source')::text COLLATE "C" IS DISTINCT FROM gs::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  q:=gd->'receipt';m:=q->'declared';report_end:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 END IF;
 IF os IS NOT NULL THEN
  od:=s6al_openseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(os->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (od->'source')::text COLLATE "C" IS DISTINCT FROM os::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  o:=od->'receipt';
 END IF;
 IF gs IS NULL OR os IS NULL THEN
  reason:='OWNER_SELECTED_F09_SOURCES_REQUIRED';
  IF gs IS NULL THEN missing:=array_append(missing,'OWNER_SELECTED_GSC_PAGE_REPORT');END IF;
  IF os IS NULL THEN missing:=array_append(missing,'OWNER_SELECTED_OPENSEO_AUDIT');END IF;
 ELSIF m->>'scope' IS DISTINCT FROM 'OVERALL' OR m->>'searchType' IS DISTINCT FROM 'WEB' THEN reason:='F09_GSC_SCOPE_INCOMPATIBLE';missing:=array_append(missing,'GSC_WEB_OVERALL_PAGE_SCOPE');
 ELSIF m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb OR report_end>(gs->>'importedAt')::timestamptz OR report_end>p.created_at OR (m->>'endDate')::date>=(p.created_at AT TIME ZONE 'America/Los_Angeles')::date THEN reason:='F09_GSC_PERIOD_NOT_DECLARED_COMPLETE';missing:=array_append(missing,'COMPLETE_OWNER_DECLARED_GSC_PERIOD');
 ELSIF gs->>'freshness' IS DISTINCT FROM 'FRESH' OR os->>'freshness' IS DISTINCT FROM 'FRESH' THEN
  reason:='F09_FRESH_SOURCES_REQUIRED';
  IF gs->>'freshness' IS DISTINCT FROM 'FRESH' THEN missing:=array_append(missing,'FRESH_GSC_PAGE_REPORT');END IF;
  IF os->>'freshness' IS DISTINCT FROM 'FRESH' THEN missing:=array_append(missing,'FRESH_OPENSEO_AUDIT');END IF;
 ELSE
  derived:=s6al_pair_rows(q,o,(gs->>'importedAt')::timestamptz,(os->>'importedAt')::timestamptz,p.created_at,p.max_age_days,NULL,NULL);
  matched:=(derived->>'matched')::int;
  IF matched=0 THEN reason:='NO_RETAINED_F09_PAGE_PAIR';missing:=array_append(missing,'RETAINED_F09_PAGE_PAIRS');
  ELSE
   reason:='RETAINED_F09_PAGE_PAIRS';
   FOR pair IN SELECT j FROM jsonb_array_elements(derived->'rows') WITH ORDINALITY t(j,ord) ORDER BY ord LOOP
    refs:=refs||jsonb_build_array(jsonb_build_object('source','GSC_PAGE_CSV','importId',gs->>'importId','kind','GSC_F09_PAGE_ROW','ordinal',(pair#>>'{gscF09PageRow,pageOrdinal}')::int),jsonb_build_object('source','OPENSEO','importId',os->>'importId','kind','OPENSEO_F09_PAGE_ROW','ordinal',(pair#>>'{openSeoF09PageRow,pageOrdinal}')::int));
   END LOOP;
   IF jsonb_array_length(refs)<>least(matched,100) OR matched NOT BETWEEN 2 AND 1000 OR matched%2<>0 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END IF;
 END IF;
 RETURN jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',matched,'omitted',greatest(0,matched-100),'refs',refs);
END $$;


CREATE OR REPLACE FUNCTION s6ag_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF r.rule_id IS DISTINCT FROM 'N-03' THEN RAISE EXCEPTION 'S6ag result rule';END IF;
 expected:=s6ag_expected(p);
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>45 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6ag result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE row_ref.normalized_sha256=src->>'normalizedSha256';
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ag exact retained SERP overlap';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6ah_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF r.rule_id IS DISTINCT FROM 'N-14' THEN RAISE EXCEPTION 'S6ah result rule';END IF;
 expected:=s6ah_expected(p);
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6ah result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE row_ref.normalized_sha256=src->>'normalizedSha256';
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ah exact retained SERP host inventory';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6ai_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF r.rule_id IS DISTINCT FROM 'N-15' THEN RAISE EXCEPTION 'S6ai result rule';END IF;
 expected:=s6ai_expected(p);
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>10 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6ai result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE row_ref.normalized_sha256=src->>'normalizedSha256';
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ai exact retained SERP member ranks';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6aj_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF r.rule_id IS DISTINCT FROM 'N-04' THEN RAISE EXCEPTION 'S6aj result rule';END IF;
 expected:=s6aj_expected(p);
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6aj result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE row_ref.normalized_sha256=src->>'normalizedSha256';
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6aj exact retained SERP feature blocks';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6ak_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF r.rule_id IS DISTINCT FROM 'S-06' THEN RAISE EXCEPTION 'S6ak result rule';END IF;
 expected:=s6ak_expected(p);
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6ak result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE row_ref.normalized_sha256=src->>'normalizedSha256';
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ak exact retained Google AI PAGE rows';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6al_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF r.rule_id IS DISTINCT FROM 'F-09' THEN RAISE EXCEPTION 'S6al result rule';END IF;
 expected:=s6al_expected(p);
 IF jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6al result evidence shape';END IF;
 SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
 FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
 JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(r.workspace_id,r.project_id,r.run_id,ids.id::uuid)
 WHERE EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=row_ref.source AND (j->>'importId')::uuid=row_ref.import_id AND row_ref.normalized_sha256=j->>'normalizedSha256');
 IF r.workspace_id IS DISTINCT FROM p.workspace_id OR r.project_id IS DISTINCT FROM p.project_id OR r.catalog_version IS DISTINCT FROM p.catalog_version
 OR NOT EXISTS(SELECT 1 FROM s6_stored_run run_ref WHERE (run_ref.workspace_id,run_ref.project_id,run_ref.id,run_ref.plan_id)=(r.workspace_id,r.project_id,r.run_id,p.id))
 OR r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM expected->>'verdict'
 OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM expected->'missingSources'
 OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (expected->>'omitted')::int
 OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM jsonb_array_length(r.evidence_ids)
 OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6al exact retained F09 pairs';END IF;
 RETURN true;
END $$;


CREATE OR REPLACE FUNCTION s6ag_bound_corpus(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3x_serp_corpus_import%ROWTYPE;pr s3x_serp_corpus_preview%ROWTYPE;r jsonb;meta jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND v082_rules ?& ARRAY['N-01','S-07','S-17','F-09'] AND jsonb_array_length(v082_rules-ARRAY['N-09','N-01','F-09','S-06','N-04','N-03','N-14','N-15','S-17','S-07'])=0
 AND p.workspace_id IS NOT DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid
 AND EXISTS(SELECT 1 FROM s6_stored_plan a JOIN s6_stored_run b ON (a.workspace_id,a.project_id,a.id)=(b.workspace_id,b.project_id,b.plan_id)
   WHERE (a.workspace_id,a.project_id,a.id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id())
     AND a IS NOT DISTINCT FROM p AND a.sources::text COLLATE "C" IS NOT DISTINCT FROM p.sources::text COLLATE "C") THEN
  -- Same creation only: exact actual plan and run proved this closed N01
  -- family. This is the identical ordered projection used by evidence_guard.
  -- All original compact receipt/snapshot guards below are unchanged.
  v078_rules:=v082_rules-ARRAY['N-09','S-07','S-17'];
  SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO v078_sources
   FROM jsonb_array_elements(v082_sources) WITH ORDINALITY t(j,ord)
   WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','CRAWLSEO')
     AND (j->>'source'<>'SERP_ADVANCED_OWNER' OR v082_rules ? 'N-04');
  v078_rev:='stored-import-evaluator-v35';
 ELSIF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C"
 OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR NOT ((v078_rev='stored-import-evaluator-v30' AND v078_rules ? 'N-03') OR (v078_rev='stored-import-evaluator-v31' AND v078_rules ? 'N-14') OR (v078_rev='stored-import-evaluator-v32' AND v078_rules ? 'N-15') OR (v078_rev IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ?| ARRAY['N-03','N-14','N-15'])) THEN RAISE EXCEPTION 'S6ag bound plan identity';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER')>1 THEN RAISE EXCEPTION 'S6ag bound source count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
 IF NOT FOUND THEN
  IF jsonb_array_length(s6ag_residual_rules(v078_rev,v078_rules))=0 THEN RAISE EXCEPTION 'S6ag required corpus';END IF;
  RETURN NULL;
 END IF;
 SELECT * INTO im FROM s3x_serp_corpus_import WHERE (workspace_id,project_id,id,config_version_id,catalog_version)=(p.workspace_id,p.project_id,(src->>'importId')::uuid,p.config_version_id,p.catalog_version) AND status='COMMITTED';
 IF NOT FOUND OR NOT isfinite(im.created_at) OR im.created_at>p.created_at OR im.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' THEN RAISE EXCEPTION 'S6ag bound import identity';END IF;
 SELECT * INTO pr FROM s3x_serp_corpus_preview WHERE (workspace_id,project_id,id,config_version_id,catalog_version,created_by,source_set_sha256,core_sha256,normalized_sha256,preview_hash)=(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.created_by,im.source_set_sha256,im.core_sha256,im.normalized_sha256,im.preview_hash);
 IF NOT FOUND OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at THEN RAISE EXCEPTION 'S6ag bound preview identity';END IF;
 -- Materialize this actual receipt once in V34; older revisions retain the prior path.
 IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN r:=pr.receipt #> ARRAY[]::text[];ELSE r:=pr.receipt;END IF;
 IF ROW(r->>'receiptId',r->>'workspaceId',r->>'projectId',r->>'configVersionId',r->>'catalogVersionId',r->>'sourceSetSha256',r->>'coreSha256',r->>'normalizedSha256') IS DISTINCT FROM ROW(pr.id::text,pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.catalog_version::text,pr.source_set_sha256::text,pr.core_sha256::text,pr.normalized_sha256::text)
 -- V34 full original bound proof independently ran above and runs at deferred/history boundaries.
 OR (v078_rev NOT IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND s3x_serp_corpus_normalized_digest(r) IS DISTINCT FROM im.normalized_sha256) THEN RAISE EXCEPTION 'S6ag compact receipt digest';END IF;
 meta:=s6ag_corpus_snapshot(r,im.id,im.created_at,p.created_at,p.max_age_days);
 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ag compact frozen snapshot';END IF;
 RETURN r;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6aj_bound_serp(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3o_serp_advanced_import%ROWTYPE;pr s3o_serp_advanced_preview%ROWTYPE;r jsonb;meta jsonb;observed timestamptz;parsed timestamptz;host_sha text;origin_sha text;fresh text;
DECLARE empty_sha constant text:='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND v082_rules ?& ARRAY['N-01','S-07','S-17','F-09'] AND jsonb_array_length(v082_rules-ARRAY['N-09','N-01','F-09','S-06','N-04','N-03','N-14','N-15','S-17','S-07'])=0
 AND p.workspace_id IS NOT DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid
 AND EXISTS(SELECT 1 FROM s6_stored_plan a JOIN s6_stored_run b ON (a.workspace_id,a.project_id,a.id)=(b.workspace_id,b.project_id,b.plan_id)
   WHERE (a.workspace_id,a.project_id,a.id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id())
     AND a IS NOT DISTINCT FROM p AND a.sources::text COLLATE "C" IS NOT DISTINCT FROM p.sources::text COLLATE "C") THEN
  -- Same creation only: exact actual plan and run proved this closed N01
  -- family. This is the identical ordered projection used by evidence_guard.
  -- All original compact receipt/snapshot guards below are unchanged.
  v078_rules:=v082_rules-ARRAY['N-09','S-07','S-17'];
  SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO v078_sources
   FROM jsonb_array_elements(v082_sources) WITH ORDINALITY t(j,ord)
   WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','CRAWLSEO')
     AND (j->>'source'<>'SERP_ADVANCED_OWNER' OR v082_rules ? 'N-04');
  v078_rev:='stored-import-evaluator-v35';
 ELSIF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR v078_rev NOT IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-04' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6aj actual plan binding';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER')>1 THEN RAISE EXCEPTION 'S6aj bound source count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 IF NOT FOUND THEN
  IF jsonb_array_length(s6ak_residual_rules(v078_rev,v078_rules)-ARRAY['N-04','N-44','N-45','N-46','S-12'])=0 THEN RAISE EXCEPTION 'S6aj required standalone SERP';END IF;
  RETURN NULL;
 END IF;
 SELECT * INTO im FROM s3o_serp_advanced_import WHERE (workspace_id,project_id,id,config_version_id,catalog_version)=(p.workspace_id,p.project_id,(src->>'importId')::uuid,p.config_version_id,p.catalog_version) AND status='COMMITTED';
 IF NOT FOUND OR im.confirm_import IS DISTINCT FROM true OR im.id=im.preview_id OR NOT isfinite(im.created_at) OR im.created_at>p.created_at OR NOT coalesce(im.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false) OR im.request_sha256 IS DISTINCT FROM s3o_serp_advanced_request_digest(im) THEN RAISE EXCEPTION 'S6aj bound import identity';END IF;
 SELECT * INTO pr FROM s3o_serp_advanced_preview WHERE (workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by)=(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by);
 IF NOT FOUND OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes' OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at THEN RAISE EXCEPTION 'S6aj bound preview identity';END IF;
 -- Materialize this actual receipt once in V34; older revisions retain the prior path.
 IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN r:=pr.receipt #> ARRAY[]::text[];ELSE r:=pr.receipt;END IF;
 origin_sha:=s3o_serp_advanced_origin_sha(p.workspace_id,p.project_id,p.config_version_id);
 host_sha:=s6p_declared_project_host_sha(p.workspace_id,p.project_id,p.config_version_id);
 IF origin_sha IS NULL OR origin_sha=empty_sha OR host_sha IS NULL OR host_sha=empty_sha
 OR ROW(r->>'receiptId',r->>'workspaceId',r->>'projectId',r->>'configVersionId',r->>'catalogVersionId',r->>'expectedOriginSha256',r->>'fileSha256',r->>'nativeFileSha256',r->>'bindingSha256',r->>'declarationSha256',r->>'normalizedSha256')
 IS DISTINCT FROM ROW(pr.id::text,pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.catalog_version::text,origin_sha,pr.file_sha256::text,pr.native_file_sha256::text,pr.binding_sha256::text,pr.declaration_sha256::text,src->>'normalizedSha256')
 OR ROW(r->>'source',r->>'sourceVersion',r->>'normalizerRevision',r->>'bindingRevision',r->>'sourceTrust',r->>'adapterRevision') IS DISTINCT FROM ROW('SERP_ADVANCED_OWNER','owner-upload-v1','dataforseo-google-organic-task-get-advanced-v1','serp-advanced-binding-v1','OWNER_UPLOADED_UNVERIFIED','serp-advanced-offline-v1') OR r->'authorizesMetricPass' IS DISTINCT FROM 'false'::jsonb OR r->'populationCoverageKnown' IS DISTINCT FROM 'false'::jsonb THEN RAISE EXCEPTION 'S6aj compact receipt identity';END IF;
 observed:=s3o_serp_advanced_observed_time(r,'observedAt');parsed:=s3n_browser_comparison_time(r,'parsedAt');
 IF observed>pr.created_at OR observed>p.created_at OR parsed>pr.created_at THEN RAISE EXCEPTION 'S6aj compact receipt chronology';END IF;
 fresh:=CASE WHEN observed<p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400) THEN 'STALE' ELSE 'FRESH' END;
 meta:=jsonb_build_object('source','SERP_ADVANCED_OWNER','importId',im.id,'configVersionId',p.config_version_id,'sourceVersion',r->'sourceVersion','normalizerRevision',r->'normalizerRevision','bindingRevision',r->'bindingRevision','normalizedSha256',r->'normalizedSha256','importedAt',s3m_ai_referral_time(im.created_at),'observationAt',s3m_ai_referral_time(observed),'ageBasis','OWNER_DECLARED_SERP_OBSERVATION','freshness',fresh,'sourceTrust',r->'sourceTrust','declaredProjectHostSha256',host_sha,'receipt',r-'items');
 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6aj frozen standalone SERP snapshot';END IF;
 RETURN r;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6ak_bound_page(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3_gsc_page_import%ROWTYPE;pr s3_gsc_page_preview%ROWTYPE;q jsonb;m jsonb;parsed timestamptz;observed timestamptz;basis text:='OWNER_DECLARED_REPORT_END';fresh text;meta jsonb;
DECLARE w uuid:=p.workspace_id;c uuid:=p.config_version_id;i uuid;at_time timestamptz:=p.created_at;max_age int:=p.max_age_days;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND v082_rules ?& ARRAY['N-01','S-07','S-17','F-09'] AND jsonb_array_length(v082_rules-ARRAY['N-09','N-01','F-09','S-06','N-04','N-03','N-14','N-15','S-17','S-07'])=0
 AND p.workspace_id IS NOT DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid
 AND EXISTS(SELECT 1 FROM s6_stored_plan a JOIN s6_stored_run b ON (a.workspace_id,a.project_id,a.id)=(b.workspace_id,b.project_id,b.plan_id)
   WHERE (a.workspace_id,a.project_id,a.id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id())
     AND a IS NOT DISTINCT FROM p AND a.sources::text COLLATE "C" IS NOT DISTINCT FROM p.sources::text COLLATE "C") THEN
  -- Same creation only: exact actual plan and run proved this closed N01
  -- family. This is the identical ordered projection used by evidence_guard.
  -- All original compact receipt/snapshot guards below are unchanged.
  v078_rules:=v082_rules-ARRAY['N-09','S-07','S-17'];
  SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO v078_sources
   FROM jsonb_array_elements(v082_sources) WITH ORDINALITY t(j,ord)
   WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','CRAWLSEO')
     AND (j->>'source'<>'SERP_ADVANCED_OWNER' OR v082_rules ? 'N-04');
  v078_rev:='stored-import-evaluator-v35';
 ELSIF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR NOT ((v078_rev='stored-import-evaluator-v34' AND v078_rules ? 'S-06') OR (v078_rev='stored-import-evaluator-v35' AND v078_rules ? 'F-09')) OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6ak compact actual plan identity';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV')>1 THEN RAISE EXCEPTION 'S6ak bound PAGE count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
 IF NOT FOUND THEN
  IF (v078_rev='stored-import-evaluator-v34' AND jsonb_array_length(v078_rules-'S-06')=0) OR (v078_rev='stored-import-evaluator-v35' AND jsonb_array_length(v078_rules-'F-09')=0) THEN RAISE EXCEPTION 'S6ak required PAGE source';END IF;
  RETURN NULL;
 END IF;
 i:=(src->>'importId')::uuid;
 SELECT * INTO im FROM s3_gsc_page_import WHERE (workspace_id,project_id,id)=(w,p.project_id,i) AND status='COMPLETED';
 IF NOT FOUND OR NOT isfinite(im.created_at) OR im.created_at>at_time OR NOT coalesce(im.idem_key~'^[A-Za-z0-9._:-]{16,128}$',false) OR im.request_sha256 IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('previewId',im.preview_id,'previewHash',im.preview_hash,'confirmOwnerUpload',true)::text,'UTF8')),'hex') THEN RAISE EXCEPTION 'S6ak original import identity';END IF;
 SELECT * INTO pr FROM s3_gsc_page_preview WHERE (workspace_id,project_id,id,config_version_id,preview_hash,created_by)=(im.workspace_id,im.project_id,im.preview_id,c,im.preview_hash,im.created_by);
 IF NOT FOUND OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes' OR im.created_at<pr.created_at
 OR pr.expected_domain IS DISTINCT FROM (SELECT substring(payload->>'siteUrl' FROM '^https?://([^/:?#]+)') FROM s1_config WHERE (workspace_id,project_id,id)=(w,p.project_id,c)) THEN RAISE EXCEPTION 'S6ak original preview identity';END IF;
 -- Empty path is identity, materializing the actual JSONB once before repeated access.
 q:=pr.receipt #> ARRAY[]::text[];m:=q->'declared';
 IF jsonb_typeof(q->'parsedAt') IS DISTINCT FROM 'string' OR NOT coalesce(q->>'parsedAt'~'^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{1,9})?Z$',false) THEN RAISE EXCEPTION 'S6ak invalid original parsed timestamp';END IF;
 parsed:=(q->>'parsedAt')::timestamptz;
 IF NOT isfinite(parsed) OR parsed>pr.created_at THEN RAISE EXCEPTION 'S6ak original receipt chronology';END IF;

 IF NOT s3f_shape(q,ARRAY['workspaceId','projectId','configVersionId','importId','revision','sourceTrust','declared','rawFileSha256','rawFileBytes','normalizedSha256','parsedAt','coverage','returnedRows','rows','populationCoverageKnown','authorizesMetricPass'])
 OR ROW(q->>'workspaceId',q->>'projectId',q->>'configVersionId',q->>'importId',q->>'revision',q->>'sourceTrust',q->>'coverage') IS DISTINCT FROM ROW(pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.id::text,'gsc-page-csv-v1','OWNER_UPLOADED_UNVERIFIED','OWNER_EXPORTED_TOP_ROWS_UNKNOWN')
 OR q->'populationCoverageKnown' IS DISTINCT FROM 'false'::jsonb OR q->'authorizesMetricPass' IS DISTINCT FROM 'false'::jsonb
 OR NOT s3f_sha(q->'normalizedSha256') OR q->>'normalizedSha256' IS DISTINCT FROM src->>'normalizedSha256'
 OR jsonb_typeof(q->'returnedRows') IS DISTINCT FROM 'number' OR NOT coalesce(q->>'returnedRows'~'^[0-9]{1,4}$',false) OR (q->>'returnedRows')::int NOT BETWEEN 0 AND 1000 OR jsonb_typeof(q->'rows') IS DISTINCT FROM 'array' OR jsonb_array_length(q->'rows')<>(q->>'returnedRows')::int
 OR NOT s3f_shape(m,ARRAY['propertyKind','sitePropertySha256','startDate','endDate','timezone','searchType','scope','ownerDeclaredFinal','countryEquals','deviceEquals','pageEqualsSha256','confirmOnlyDeclaredFilters','locale','delimiter','decimal','ctrFormat','mapping'])
 OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR NOT coalesce(m->>'scope' IN ('OVERALL','GENERATIVE_AI'),false) OR NOT coalesce(m->>'searchType' IN ('WEB','IMAGE','VIDEO','NEWS','DISCOVER','GOOGLE_NEWS','WEB_MULTIMODAL'),false)
 OR NOT s3f_sha(m->'sitePropertySha256') OR NOT coalesce(m->>'propertyKind' IN ('URL_PREFIX','DOMAIN'),false) OR m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb AND m->'ownerDeclaredFinal' IS DISTINCT FROM 'false'::jsonb
 OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb THEN RAISE EXCEPTION 'S6ak compact receipt identity';END IF;
 observed:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 IF observed IS NULL OR NOT isfinite(observed) OR observed>im.created_at THEN observed:=NULL;basis:='UNKNOWN';fresh:='UNKNOWN';
 ELSIF observed<at_time-make_interval(secs=>max_age*86400) THEN fresh:='STALE';ELSE fresh:='FRESH';END IF;
 meta:=jsonb_build_object('source','GSC_PAGE_CSV','importId',im.id,'configVersionId',pr.config_version_id,'sourceVersion','owner-upload-v1','normalizerRevision',q->>'revision','bindingRevision',pr.preview_hash,'normalizedSha256',q->>'normalizedSha256','importedAt',to_char(im.created_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'observationAt',CASE WHEN observed IS NULL THEN NULL ELSE to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"') END,'ageBasis',basis,'freshness',fresh,'sourceTrust','OWNER_UPLOADED_UNVERIFIED','propertySha256',m->>'sitePropertySha256','expectedDomain',pr.expected_domain,'searchType',m->>'searchType','scope',m->>'scope','startDate',m->>'startDate','endDate',m->>'endDate','ownerDeclaredFinal',m->'ownerDeclaredFinal');

 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ak compact frozen PAGE snapshot';END IF;
 RETURN q;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6al_bound_openseo(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;r s3_openseo_import%ROWTYPE;res s3_openseo_result%ROWTYPE;q jsonb;m jsonb;observed timestamptz;fresh text;meta jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND v082_rules ?& ARRAY['N-01','S-07','S-17','F-09'] AND jsonb_array_length(v082_rules-ARRAY['N-09','N-01','F-09','S-06','N-04','N-03','N-14','N-15','S-17','S-07'])=0
 AND p.workspace_id IS NOT DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid
 AND EXISTS(SELECT 1 FROM s6_stored_plan a JOIN s6_stored_run b ON (a.workspace_id,a.project_id,a.id)=(b.workspace_id,b.project_id,b.plan_id)
   WHERE (a.workspace_id,a.project_id,a.id,b.plan_hash,b.created_by,b.creation_txid)=(p.workspace_id,p.project_id,p.id,p.plan_hash,p.created_by,pg_current_xact_id())
     AND a IS NOT DISTINCT FROM p AND a.sources::text COLLATE "C" IS NOT DISTINCT FROM p.sources::text COLLATE "C") THEN
  -- Same creation only: exact actual plan and run proved this closed N01
  -- family. This is the identical ordered projection used by evidence_guard.
  -- All original compact receipt/snapshot guards below are unchanged.
  v078_rules:=v082_rules-ARRAY['N-09','S-07','S-17'];
  SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO v078_sources
   FROM jsonb_array_elements(v082_sources) WITH ORDINALITY t(j,ord)
   WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','CRAWLSEO')
     AND (j->>'source'<>'SERP_ADVANCED_OWNER' OR v082_rules ? 'N-04');
  v078_rev:='stored-import-evaluator-v35';
 ELSIF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR v078_rev IS DISTINCT FROM 'stored-import-evaluator-v35' OR NOT v078_rules ? 'F-09' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6al compact actual plan identity';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='OPENSEO')>1 THEN RAISE EXCEPTION 'S6al explicit OpenSEO count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='OPENSEO';
 IF NOT FOUND THEN
  IF jsonb_array_length(v078_rules-'F-09')=0 THEN RAISE EXCEPTION 'S6al required OpenSEO source';END IF;RETURN NULL;
 END IF;
 SELECT * INTO r FROM s3_openseo_import WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,(src->>'importId')::uuid);
 IF NOT FOUND OR r.status IS DISTINCT FROM 'COMPLETED' OR r.config_version_id IS DISTINCT FROM p.config_version_id OR r.attempt<>1 OR r.source_version IS DISTINCT FROM 'v0.1.37' OR r.finished_at IS NULL OR NOT isfinite(r.finished_at) OR r.finished_at>p.created_at OR r.request_sha256 IS DISTINCT FROM s3_openseo_request_digest(r)
 OR r.expected_domain IS DISTINCT FROM (SELECT substring(payload->>'siteUrl' FROM '^https?://([^/:?#]+)') FROM s1_config WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.config_version_id)) THEN RAISE EXCEPTION 'S6al compact original import identity';END IF;
 SELECT * INTO res FROM s3_openseo_result WHERE (workspace_id,project_id,import_id)=(r.workspace_id,r.project_id,r.id);
 IF NOT FOUND OR res.attempt<>r.attempt OR res.connector_id IS DISTINCT FROM r.connector_id OR res.binding_sha256 IS DISTINCT FROM r.binding_sha256 OR res.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' OR res.authorizes_metric_pass IS DISTINCT FROM false THEN RAISE EXCEPTION 'S6al compact result binding';END IF;
 q:=res.receipt #> ARRAY[]::text[];m:=q->'metadata';
 IF NOT s3c_shape(q,ARRAY['workspaceId','projectId','connectorId','runId','sourceVersion','revision','providerProjectId','providerAuditId','metadata','auditCoverage','crawlStopTypes','pagesCoverage','pages','issuesCoverage','summary','issues','sources'])
 OR ROW(q->>'workspaceId',q->>'projectId',q->>'connectorId',q->>'runId',q->>'sourceVersion',q->>'revision',q->>'providerProjectId',q->>'providerAuditId') IS DISTINCT FROM ROW(r.workspace_id::text,r.project_id::text,r.connector_id::text,r.id::text,r.source_version,'openseo-stored-audit-v1',r.provider_project_id,r.provider_audit_id)
 OR m->>'status' IS DISTINCT FROM 'COMPLETED' OR m->>'auditId' IS DISTINCT FROM r.provider_audit_id OR jsonb_typeof(q->'pages') IS DISTINCT FROM 'array' OR jsonb_array_length(q->'pages')>500 THEN RAISE EXCEPTION 'S6al compact receipt identity';END IF;
 observed:=s3c_time(m,'completedAt');
 IF observed>r.started_at OR observed>r.finished_at THEN RAISE EXCEPTION 'S6al compact chronology';END IF;
 fresh:=CASE WHEN observed<p.created_at-make_interval(secs=>p.max_age_days*86400) THEN 'STALE' ELSE 'FRESH' END;
 meta:=jsonb_build_object('source','OPENSEO','importId',r.id,'configVersionId',r.config_version_id,'sourceVersion',r.source_version,'normalizerRevision',q->>'revision','bindingRevision',r.binding_sha256,'normalizedSha256',res.normalized_sha256,'importedAt',to_char(r.finished_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'observationAt',to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'ageBasis','AUDIT_COMPLETED','freshness',fresh);
 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6al compact frozen original snapshot';END IF;
 RETURN q;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;


CREATE OR REPLACE FUNCTION s6m_plan_digest(p s6_stored_plan) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') OR v083_rev='stored-import-evaluator-v39' OR v084_rev='stored-import-evaluator-v40' OR p.evaluator_revision='stored-import-evaluator-v41' THEN
  IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
  RETURN (SELECT encode(sha256(convert_to((
 jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',p.evaluator_revision,'workspaceId',p.workspace_id,'projectId',p.project_id,'planId',p.id,'createdBy',p.created_by,'configVersionId',p.config_version_id,'catalogVersionId',p.catalog_version,'createdEpoch',extract(epoch FROM p.created_at),'expiresEpoch',extract(epoch FROM p.expires_at),'ruleIds',p.rule_ids,'sources',p.sources,'maxAgeDays',p.max_age_days,'importantUrlSha256',p.important_url_sha256)
 ||CASE WHEN v078_rules='[]'::jsonb THEN '{}'::jsonb WHEN s6k_legacy_revision(s6p_legacy_rules(v078_rev,v078_rules)-'F-17',s6p_legacy_sources(v078_rev,(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END)),false,false,true) IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') THEN jsonb_build_object('graphPolicies',p.graph_policies) ELSE '{}'::jsonb END
 ||CASE WHEN v078_rules ?| ARRAY['N-05','F-08'] THEN jsonb_build_object('jointPolicies',p.joint_policies) ELSE '{}'::jsonb END
 ||CASE WHEN v078_rules='[]'::jsonb THEN '{}'::jsonb WHEN s6m_prior_revision(p)='stored-import-evaluator-v10' THEN jsonb_build_object('elmoLeaderPolicy',p.elmo_leader_policy) ELSE '{}'::jsonb END
 ||CASE WHEN v082_rev='stored-import-evaluator-v38' THEN jsonb_build_object('n09Policy',p.n09_policy) ELSE '{}'::jsonb END
 )::text,'UTF8')),'hex'));
 ELSE
  RETURN (SELECT encode(sha256(convert_to((
 jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',p.evaluator_revision,'workspaceId',p.workspace_id,'projectId',p.project_id,'planId',p.id,'createdBy',p.created_by,'configVersionId',p.config_version_id,'catalogVersionId',p.catalog_version,'createdEpoch',extract(epoch FROM p.created_at),'expiresEpoch',extract(epoch FROM p.expires_at),'ruleIds',p.rule_ids,'sources',p.sources,'maxAgeDays',p.max_age_days,'importantUrlSha256',p.important_url_sha256)
 ||CASE WHEN s6k_legacy_revision(s6p_legacy_rules(p.evaluator_revision,p.rule_ids)-'F-17',s6p_legacy_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,false,true) IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') THEN jsonb_build_object('graphPolicies',p.graph_policies) ELSE '{}'::jsonb END
 ||CASE WHEN p.rule_ids ?| ARRAY['N-05','F-08'] THEN jsonb_build_object('jointPolicies',p.joint_policies) ELSE '{}'::jsonb END
 ||CASE WHEN s6m_prior_revision(p)='stored-import-evaluator-v10' THEN jsonb_build_object('elmoLeaderPolicy',p.elmo_leader_policy) ELSE '{}'::jsonb END
 )::text,'UTF8')),'hex'));
 END IF;
END $$;


CREATE OR REPLACE FUNCTION s6_plan_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE f09_active boolean;DECLARE ai_active boolean;DECLARE ai_rules jsonb;DECLARE ai_sources jsonb;DECLARE item jsonb;DECLARE snapshots jsonb:='[]';DECLARE rule text;DECLARE n int;DECLARE v7 boolean;DECLARE old_revision text;DECLARE joint_source jsonb;DECLARE old_count int;DECLARE v8 boolean;DECLARE effective_revision text;DECLARE policy_rules jsonb;DECLARE legacy_count int;DECLARE v9 boolean;DECLARE old_source_count int;DECLARE v10 boolean;DECLARE prior_revision text;DECLARE base_revision text;DECLARE base_count int;DECLARE v11 boolean;DECLARE v12 boolean;DECLARE v13 boolean;DECLARE v14 boolean;DECLARE v15 boolean;DECLARE v16 boolean;DECLARE v17 boolean;DECLARE v18 boolean;DECLARE v19 boolean;DECLARE v20 boolean;DECLARE v21 boolean;DECLARE v22 boolean;DECLARE v23 boolean;DECLARE v24 boolean;DECLARE v25 boolean;DECLARE v26 boolean;DECLARE v27 boolean;DECLARE v33 boolean;DECLARE v33_rules jsonb;DECLARE v33_sources jsonb;DECLARE v32 boolean;DECLARE v32_rules jsonb;DECLARE v32_sources jsonb;DECLARE v31 boolean;DECLARE v31_rules jsonb;DECLARE v31_sources jsonb;DECLARE v30 boolean;DECLARE v30_rules jsonb;DECLARE v30_sources jsonb;DECLARE v29 boolean;DECLARE v29_rules jsonb;DECLARE v28 boolean;DECLARE v28_sources jsonb;DECLARE v28_rules jsonb;DECLARE v27_sources jsonb;DECLARE v27_rules jsonb;DECLARE v26_sources jsonb;DECLARE v26_rules jsonb;DECLARE v25_sources jsonb;DECLARE v25_rules jsonb;DECLARE prior_sources jsonb;DECLARE prior_rules jsonb;DECLARE journey_sources jsonb;DECLARE journey_rules jsonb;DECLARE manifest_sources jsonb;DECLARE manifest_rules jsonb;DECLARE video_sources jsonb;DECLARE video_rules jsonb;DECLARE passages_sources jsonb;DECLARE passages_rules jsonb;DECLARE readiness_sources jsonb;DECLARE readiness_rules jsonb;DECLARE traffic_sources jsonb;DECLARE traffic_rules jsonb;DECLARE har_residual_sources jsonb;DECLARE har_residual_rules jsonb;DECLARE prior_source_selection jsonb;DECLARE serp_revision text;DECLARE outer_rules jsonb;DECLARE outer_sources jsonb;DECLARE legacy_sources jsonb;DECLARE legacy_rules jsonb;DECLARE pr s6_stored_plan%ROWTYPE;
DECLARE v080_active boolean;v080_rules jsonb;v080_sources jsonb;v080_joint jsonb;v080_serp jsonb;
DECLARE v079_active boolean;v079_rules jsonb;v079_sources jsonb;
DECLARE v078_active boolean;v078_rules jsonb;v078_sources jsonb;v078_rev text;v078_src jsonb;v078_data jsonb;
DECLARE v082_active boolean;v082_original_rules jsonb;v082_h jsonb;v082_old_rules jsonb;v082_old_sources jsonb;
DECLARE v083_active boolean;v083_original_rules jsonb;v083_old_rules jsonb;v083_old_sources jsonb;v083_page jsonb;v083_open jsonb;v083_item jsonb;
DECLARE v084_active boolean;v084_original_rules jsonb;v084_old_rules jsonb;v084_old_sources jsonb;v084_serp jsonb;v084_item jsonb;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 IF NEW.catalog_version<>'2026-12-23-v1' OR NEW.config_version_id IS DISTINCT FROM (SELECT current_config_id FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id)) THEN RAISE EXCEPTION 'S6 stale config';END IF;
 IF (SELECT count(*) FROM s6_stored_plan WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id))>=1000 THEN RAISE EXCEPTION 'S6 plan capacity';END IF;
 IF jsonb_typeof(NEW.rule_ids)<>'array' OR jsonb_array_length(NEW.rule_ids) NOT BETWEEN 1 AND 184 OR jsonb_typeof(NEW.sources)<>'array' OR jsonb_array_length(NEW.sources) NOT BETWEEN 1 AND (CASE WHEN NEW.rule_ids ?| ARRAY['M-24','M-X3'] THEN 24 ELSE 23 END) OR jsonb_typeof(NEW.important_url_sha256)<>'array' OR jsonb_array_length(NEW.important_url_sha256)>100 THEN RAISE EXCEPTION 'S6 invalid plan shape'; END IF;

 v084_active:=NEW.rule_ids ? 'N-08';
 IF v084_active THEN
  IF NEW.max_age_days NOT BETWEEN 1 AND 90 OR NEW.max_age_days IS NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6as invalid original input shape';END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.rule_ids) j WHERE NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=NEW.catalog_version AND rule_id=j)) THEN RAISE EXCEPTION 'S6as missing catalog rule';END IF;
  IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.important_url_sha256))<>jsonb_array_length(NEW.important_url_sha256) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6 invalid important URL hash';END IF;
  v084_original_rules:=NEW.rule_ids;v084_old_rules:=s6as_residual_rules('stored-import-evaluator-v41',NEW.rule_ids);v084_old_sources:=s6as_residual_sources('stored-import-evaluator-v41',NEW.rule_ids,NEW.sources);
  IF v084_old_rules<>'[]'::jsonb AND NOT s6as_prior_selections_allowed(v084_old_rules,v084_old_sources) THEN RAISE EXCEPTION 'S6as invalid retained prior selection';END IF;
  NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';
  SELECT j INTO v084_item FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
  IF FOUND THEN v084_serp:=s6ao_serp_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(v084_item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source';END IF;
  IF v084_old_rules='[]'::jsonb THEN
   IF NEW.graph_policies IS DISTINCT FROM '[]'::jsonb OR NEW.joint_policies IS NOT NULL OR NEW.elmo_leader_policy IS NOT NULL OR NEW.n09_policy IS NOT NULL THEN RAISE EXCEPTION 'S6as pure plan policy';END IF;
   NEW.sources:=jsonb_build_array(v084_serp);
   SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
   NEW.evaluator_revision:='stored-import-evaluator-v41';pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;
  END IF;
  NEW.rule_ids:=v084_old_rules;NEW.sources:=v084_old_sources;
 END IF;
 v083_active:=NEW.rule_ids ? 'N-12';
 IF v083_active THEN
  IF NEW.max_age_days NOT BETWEEN 1 AND 90 OR NEW.max_age_days IS NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6ar invalid original input shape';END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.rule_ids) j WHERE NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=NEW.catalog_version AND rule_id=j)) THEN RAISE EXCEPTION 'S6ar missing catalog rule';END IF;
  IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.important_url_sha256))<>jsonb_array_length(NEW.important_url_sha256) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6 invalid important URL hash';END IF;
  v083_original_rules:=NEW.rule_ids;v083_old_rules:=s6ar_residual_rules('stored-import-evaluator-v40',NEW.rule_ids);v083_old_sources:=s6ar_residual_sources('stored-import-evaluator-v40',NEW.rule_ids,NEW.sources);
  IF v083_old_rules<>'[]'::jsonb AND NOT s6ar_prior_selections_allowed(v083_old_rules,v083_old_sources) THEN RAISE EXCEPTION 'S6ar invalid retained prior selection';END IF;
  -- Freeze a single plan clock and prove all explicit PAGE/OpenSEO originals before applying old policy.
  -- Reuse these exact local snapshots in the same guard, including shared sources in chosen T.
  IF NOT v084_active THEN NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';END IF;
  FOR v083_item IN SELECT j FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source' IN ('GSC_PAGE_CSV','OPENSEO') ORDER BY j->>'source' LOOP
   IF v083_item->>'source'='GSC_PAGE_CSV' THEN v083_page:=s6ak_gsc_ai_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(v083_item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source';
   ELSE v083_open:=s6al_openseo_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(v083_item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source';END IF;
  END LOOP;
  IF jsonb_array_length(v083_old_rules)=0 THEN
   IF NEW.graph_policies IS DISTINCT FROM '[]'::jsonb OR NEW.joint_policies IS NOT NULL OR NEW.elmo_leader_policy IS NOT NULL OR NEW.n09_policy IS NOT NULL THEN RAISE EXCEPTION 'S6ar pure plan policy';END IF;
   NEW.sources:=jsonb_build_array(v083_page,v083_open);
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;
  END IF;
  -- NEW is unpersisted; use only the selected source-only prior arrays for released policy/old guards.
  NEW.rule_ids:=v083_old_rules;NEW.sources:=v083_old_sources;
 END IF;
 v082_active:=NEW.rule_ids ?| ARRAY['M-24','M-X3'];
 IF v082_active THEN
  IF EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6aq invalid original input shape';END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.rule_ids) j WHERE NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=NEW.catalog_version AND rule_id=j)) THEN RAISE EXCEPTION 'S6aq missing catalog rule';END IF;
  v082_original_rules:=NEW.rule_ids;v082_old_rules:=s6aq_residual_rules('stored-import-evaluator-v39',NEW.rule_ids);
  v082_old_sources:=s6aq_residual_sources('stored-import-evaluator-v39',NEW.rule_ids,NEW.sources);
  SELECT j INTO v082_h FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='HAR_HTTP_COMPARISON_OWNER';
  IF jsonb_array_length(v082_old_rules)=0 THEN
   IF NEW.graph_policies IS DISTINCT FROM '[]'::jsonb OR NEW.joint_policies IS NOT NULL OR NEW.elmo_leader_policy IS NOT NULL OR NEW.n09_policy IS NOT NULL THEN RAISE EXCEPTION 'S6aq pure plan policy';END IF;
   IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.important_url_sha256))<>jsonb_array_length(NEW.important_url_sha256) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6 invalid important URL hash';END IF;
   IF NOT v083_active AND NOT v084_active THEN NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';END IF;NEW.evaluator_revision:='stored-import-evaluator-v39';
   NEW.sources:=jsonb_build_array(s6aq_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(v082_h->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(NEW.rule_ids) j;
   SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
   IF v083_active THEN
   IF v083_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_page);END IF;
   IF v083_open IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='OPENSEO') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_open);END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v083_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';
  END IF;
  IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;
  END IF;
  -- Unpersisted NEW holds the prior semantic arrays only while the released
  -- creation policy builds the old snapshots. Restore the original selection
  -- and outer revision before any digest/return; no projected row is written or
  -- passed to any actual-plan identity/proof function.
  NEW.rule_ids:=v082_old_rules;NEW.sources:=v082_old_sources;
 ELSIF EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='HAR_HTTP_COMPARISON_OWNER') THEN RAISE EXCEPTION 'S6aq source requires selected new rule';END IF;
 v080_active:=NEW.rule_ids ? 'N-09';
 IF v080_active THEN
  PERFORM s6ao_n09_policy(NEW.n09_policy,NULL,NULL);
  IF EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6ao invalid original input shape';END IF;
  v080_rules:=s6ao_residual_rules('stored-import-evaluator-v38',NEW.rule_ids);v080_sources:=s6ao_residual_sources('stored-import-evaluator-v38',NEW.rule_ids,NEW.sources);
 ELSE
  IF NEW.n09_policy IS NOT NULL THEN RAISE EXCEPTION USING ERRCODE='P0001',MESSAGE='INVALID_N09_POLICY';END IF;
  v080_rules:=NEW.rule_ids;v080_sources:=NEW.sources;
 END IF;
 v079_active:=v080_rules ? 'S-07';
 IF v079_active THEN
  IF EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6an invalid original input shape';END IF;
  v079_rules:=s6an_residual_rules('stored-import-evaluator-v37',v080_rules);v079_sources:=s6an_residual_sources('stored-import-evaluator-v37',v080_rules,v080_sources);
 ELSE v079_rules:=v080_rules;v079_sources:=v080_sources;END IF;
 v078_active:=v079_rules ? 'S-17';
 IF v078_active AND EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6am invalid original input shape';END IF;
 IF v079_active THEN
  IF v078_active THEN v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v079_rules);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v079_rules,v079_sources);ELSE v078_rules:=v079_rules;v078_sources:=v079_sources;END IF;
 ELSE IF v078_active THEN v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v080_rules);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v080_rules,v080_sources);ELSE v078_rules:=v080_rules;v078_sources:=v080_sources;END IF;END IF;
 IF (v079_active OR v078_active OR v080_active) AND jsonb_array_length(v078_rules)=0 AND (v079_active OR v080_active) THEN
  IF NEW.graph_policies IS DISTINCT FROM '[]'::jsonb OR NEW.joint_policies IS NOT NULL OR NEW.elmo_leader_policy IS NOT NULL THEN RAISE EXCEPTION 'S6an pure plan policy';END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.rule_ids) j WHERE NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=NEW.catalog_version AND rule_id=j)) THEN RAISE EXCEPTION 'S6an missing catalog rule';END IF;
  IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.important_url_sha256))<>jsonb_array_length(NEW.important_url_sha256) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6 invalid important URL hash';END IF;
  IF NOT v083_active AND NOT v084_active THEN NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';END IF;NEW.evaluator_revision:=CASE WHEN v080_active THEN 'stored-import-evaluator-v38' ELSE 'stored-import-evaluator-v37' END;
  FOR item IN SELECT j FROM jsonb_array_elements(NEW.sources) j ORDER BY j->>'source' LOOP
   IF v083_active AND item->>'source'='GSC_PAGE_CSV' THEN snapshots:=snapshots||jsonb_build_array(v083_page);
  ELSIF v083_active AND item->>'source'='OPENSEO' THEN snapshots:=snapshots||jsonb_build_array(v083_open);
  ELSIF v080_active AND item->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN v078_data:=s6ao_joint_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true);v080_joint:=v078_data->'source';
   ELSIF v080_active AND item->>'source'='SERP_ADVANCED_OWNER' THEN v078_data:=CASE WHEN v084_active THEN jsonb_build_object('source',v084_serp) ELSE s6ao_serp_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true) END;v080_serp:=v078_data->'source';
   ELSIF item->>'source'='LIGHTHOUSE_REPORT' THEN v078_data:=s6an_lighthouse_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true);
   ELSIF v078_active AND item->>'source'='CRAWLSEO' THEN v078_data:=s6am_crawlseo_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true);
   ELSE RAISE EXCEPTION 'S6an invalid pure source';END IF;
   snapshots:=snapshots||jsonb_build_array(v078_data->'source');
  END LOOP;
  NEW.sources:=snapshots;IF v080_active THEN NEW.n09_policy:=s6ao_n09_policy(NEW.n09_policy,v080_joint,v080_serp);END IF;
  SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
  IF v082_active THEN
   IF v082_h IS NOT NULL THEN NEW.sources:=NEW.sources||jsonb_build_array(s6aq_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(v082_h->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v082_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v39';
  END IF;
  IF v083_active THEN
   IF v083_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_page);END IF;
   IF v083_open IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='OPENSEO') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_open);END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v083_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';
  END IF;
  IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;
 END IF;
 IF v078_active AND jsonb_array_length(v078_rules)=0 THEN
  IF NEW.graph_policies IS DISTINCT FROM '[]'::jsonb OR NEW.joint_policies IS NOT NULL OR NEW.elmo_leader_policy IS NOT NULL THEN RAISE EXCEPTION 'S6am pure plan policy';END IF;
  IF NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=NEW.catalog_version AND rule_id='S-17') THEN RAISE EXCEPTION 'S6am missing catalog rule';END IF;
  IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.important_url_sha256))<>jsonb_array_length(NEW.important_url_sha256) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6 invalid important URL hash';END IF;
  IF NOT v083_active AND NOT v084_active THEN NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';END IF;
  NEW.evaluator_revision:='stored-import-evaluator-v36';
  v078_data:=s6am_crawlseo_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(NEW.sources->0->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true);
  NEW.sources:=jsonb_build_array(v078_data->'source');
  SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
  IF v082_active THEN
   IF v082_h IS NOT NULL THEN NEW.sources:=NEW.sources||jsonb_build_array(s6aq_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(v082_h->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v082_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v39';
  END IF;
  IF v083_active THEN
   IF v083_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_page);END IF;
   IF v083_open IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='OPENSEO') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_open);END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v083_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';
  END IF;
  IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;
 END IF;
 f09_active:=v078_rules ? 'F-09';
 ai_active:=v078_rules ? 'S-06';
 -- Creation input must be exact two-key selections BEFORE any source-only projection.
 IF (ai_active OR f09_active) AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6ak invalid original selection shape';END IF;
 ai_rules:=CASE WHEN f09_active THEN s6ak_residual_rules('stored-import-evaluator-v35',v078_rules) WHEN ai_active THEN s6ak_residual_rules('stored-import-evaluator-v34',v078_rules) ELSE v078_rules END;
 ai_sources:=CASE WHEN f09_active THEN s6ak_residual_sources('stored-import-evaluator-v35',v078_rules,v078_sources) WHEN ai_active THEN s6ak_residual_sources('stored-import-evaluator-v34',v078_rules,v078_sources) ELSE v078_sources END;
 v33:=ai_rules ? 'N-04';
 v33_rules:=s6aj_residual_rules(CASE WHEN v33 THEN 'stored-import-evaluator-v33' ELSE 'stored-import-evaluator-v32' END,ai_rules);
 v33_sources:=s6aj_residual_sources(CASE WHEN v33 THEN 'stored-import-evaluator-v33' ELSE 'stored-import-evaluator-v32' END,ai_rules,ai_sources);
 IF v33 AND ((jsonb_array_length(ai_rules-ARRAY['N-04','N-44','N-45','N-46','S-12'])=0 AND (jsonb_array_length(ai_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(ai_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) OR (jsonb_array_length(v33_rules)>0 AND jsonb_array_length(v33_sources)=0)) THEN RAISE EXCEPTION 'S6aj invalid residual source selection';END IF;
 v32:=v33_rules ? 'N-15';
 v32_rules:=s6ai_residual_rules(CASE WHEN v32 THEN 'stored-import-evaluator-v32' ELSE 'stored-import-evaluator-v31' END,v33_rules);
 v32_sources:=s6ai_residual_sources(CASE WHEN v32 THEN 'stored-import-evaluator-v32' ELSE 'stored-import-evaluator-v31' END,v33_rules,v33_sources);
 IF v32 AND ((jsonb_array_length(v32_rules)=0 AND (jsonb_array_length(v33_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v33_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(v32_rules)>0 AND jsonb_array_length(v32_sources)=0)) THEN RAISE EXCEPTION 'S6ai invalid residual source selection';END IF;
 v31:=v32_rules ? 'N-14';
 v31_rules:=s6ah_residual_rules(CASE WHEN v31 THEN 'stored-import-evaluator-v31' ELSE 'stored-import-evaluator-v30' END,v32_rules);
 v31_sources:=s6ah_residual_sources(CASE WHEN v31 THEN 'stored-import-evaluator-v31' ELSE 'stored-import-evaluator-v30' END,v32_rules,v32_sources);
 v30:=v31_rules ? 'N-03';
 IF NOT (v30 OR v31 OR v32) AND jsonb_array_length(ai_sources)>22 THEN RAISE EXCEPTION 'S6 invalid plan shape';END IF;
 IF v31 AND ((jsonb_array_length(v31_rules)=0 AND (jsonb_array_length(v32_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v32_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(v31_rules)>0 AND jsonb_array_length(v31_sources)=0)) THEN RAISE EXCEPTION 'S6ah invalid residual source selection';END IF;
 v30_rules:=s6ag_residual_rules(CASE WHEN v30 THEN 'stored-import-evaluator-v30' ELSE 'stored-import-evaluator-v29' END,v31_rules);
 v30_sources:=s6ag_residual_sources(CASE WHEN v30 THEN 'stored-import-evaluator-v30' ELSE 'stored-import-evaluator-v29' END,v31_sources);
 IF jsonb_array_length(v30_sources)>22 OR (NOT (v30 OR v31 OR v32) AND EXISTS(SELECT 1 FROM jsonb_array_elements(ai_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))
 OR (v30 AND ((jsonb_array_length(v30_rules)=0 AND (jsonb_array_length(v31_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v31_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(v30_rules)>0 AND jsonb_array_length(v30_sources)=0))) THEN RAISE EXCEPTION 'S6ag invalid residual source selection';END IF;
 v29:=v30_rules ? 'N-01';
 v29_rules:=s6af_residual_rules(CASE WHEN v29 THEN 'stored-import-evaluator-v29' ELSE 'stored-import-evaluator-v28' END,v30_rules);
 IF v29 AND jsonb_array_length(v29_rules)=0 AND (jsonb_array_length(v30_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v30_sources) j WHERE j->>'source'='GSC_QUERY_CSV')) THEN RAISE EXCEPTION 'S6af invalid residual source selection';END IF;
 v14:=v29_rules ?| ARRAY['N-44','N-45','N-46'];
 v15:=v29_rules ? 'S-12';
 v16:=v29_rules ? 'M-X8';
 v17:=v29_rules ? 'M-07';
 v18:=v29_rules ? 'M-65';
 v19:=v29_rules ? 'M-66';
 v20:=v29_rules ? 'F-06';
 v21:=v29_rules ? 'M-68';
 v22:=v29_rules ? 'S-01';
 v23:=v29_rules ? 'S-02';
 v24:=v29_rules ? 'M-70';
 v28:=v29_rules ? 'N-26';
 v28_rules:=s6ae_residual_rules(CASE WHEN v28 THEN 'stored-import-evaluator-v28' ELSE 'stored-import-evaluator-v27' END,v29_rules);
 v28_sources:=s6ae_residual_sources(CASE WHEN v28 THEN 'stored-import-evaluator-v28' ELSE 'stored-import-evaluator-v27' END,v29_rules,v30_sources);
 IF v28 AND ((jsonb_array_length(v28_rules)=0 AND (jsonb_array_length(v30_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v30_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v28_rules)>0 AND jsonb_array_length(v28_sources)=0)) THEN RAISE EXCEPTION 'S6ae invalid residual source selection';END IF;
 v27:=v29_rules ? 'M-63';
 v27_rules:=s6ad_residual_rules(CASE WHEN v27 THEN 'stored-import-evaluator-v27' ELSE 'stored-import-evaluator-v26' END,v28_rules);
 v27_sources:=s6ad_residual_sources(CASE WHEN v27 THEN 'stored-import-evaluator-v27' ELSE 'stored-import-evaluator-v26' END,v28_rules,v28_sources);
 IF v27 AND ((jsonb_array_length(v27_rules)=0 AND (jsonb_array_length(v28_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v28_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v27_rules)>0 AND jsonb_array_length(v27_sources)=0)) THEN RAISE EXCEPTION 'S6ad invalid residual source selection';END IF;
 v26:=v29_rules ? 'M-56';
 v26_rules:=s6ac_residual_rules(CASE WHEN v26 THEN 'stored-import-evaluator-v26' ELSE 'stored-import-evaluator-v25' END,v27_rules);
 v26_sources:=s6ac_residual_sources(CASE WHEN v26 THEN 'stored-import-evaluator-v26' ELSE 'stored-import-evaluator-v25' END,v27_rules,v27_sources);
 IF v26 AND ((jsonb_array_length(v26_rules)=0 AND (jsonb_array_length(v27_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v27_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v26_rules)>0 AND jsonb_array_length(v26_sources)=0)) THEN RAISE EXCEPTION 'S6ac invalid residual source selection';END IF;
 v25:=v29_rules ? 'N-10';
 v25_rules:=s6ab_residual_rules(CASE WHEN v25 THEN 'stored-import-evaluator-v25' ELSE 'stored-import-evaluator-v24' END,v26_rules);
 v25_sources:=s6ab_residual_sources(CASE WHEN v25 THEN 'stored-import-evaluator-v25' ELSE 'stored-import-evaluator-v24' END,v26_rules,v26_sources);
 IF v25 AND ((jsonb_array_length(v25_rules)=0 AND (jsonb_array_length(v26_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v26_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v25_rules)>0 AND jsonb_array_length(v25_sources)=0)) THEN RAISE EXCEPTION 'S6ab invalid residual source selection';END IF;
 prior_rules:=s6aa_residual_rules(CASE WHEN v24 THEN 'stored-import-evaluator-v24' ELSE 'stored-import-evaluator-v23' END,v25_rules);
 prior_sources:=s6aa_residual_sources(CASE WHEN v24 THEN 'stored-import-evaluator-v24' ELSE 'stored-import-evaluator-v23' END,v25_rules,v25_sources);
 IF v24 AND ((jsonb_array_length(prior_rules)=0 AND (jsonb_array_length(v25_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v25_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(prior_rules)>0 AND jsonb_array_length(prior_sources)=0)) THEN RAISE EXCEPTION 'S6aa invalid residual source selection';END IF;
 serp_revision:=CASE WHEN v23 THEN 'stored-import-evaluator-v23' WHEN v22 THEN 'stored-import-evaluator-v22' WHEN v21 THEN 'stored-import-evaluator-v21' WHEN v20 THEN 'stored-import-evaluator-v20' WHEN v19 THEN 'stored-import-evaluator-v19' WHEN v18 THEN 'stored-import-evaluator-v18' WHEN v17 THEN 'stored-import-evaluator-v17' WHEN v16 THEN 'stored-import-evaluator-v16' WHEN v15 THEN 'stored-import-evaluator-v15' WHEN v14 THEN 'stored-import-evaluator-v14' ELSE 'stored-import-evaluator-v13' END;
 journey_sources:=s6z_residual_sources(serp_revision,prior_sources);journey_rules:=s6z_residual_rules(serp_revision,prior_rules);
 IF (NOT v23 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER'))
 OR (v23 AND ((jsonb_array_length(journey_rules)=0 AND (jsonb_array_length(prior_sources)<>1 OR jsonb_array_length(journey_sources)<>0)) OR (jsonb_array_length(journey_rules)>0 AND jsonb_array_length(journey_sources)=0))) THEN RAISE EXCEPTION 'S6z invalid residual source selection';END IF;
 manifest_sources:=s6y_residual_sources(serp_revision,prior_sources);manifest_rules:=s6y_residual_rules(serp_revision,prior_rules);
 IF (NOT v22 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))
 OR (v22 AND ((jsonb_array_length(manifest_rules)=0 AND (jsonb_array_length(journey_sources)<>1 OR jsonb_array_length(manifest_sources)<>0)) OR (jsonb_array_length(manifest_rules)>0 AND jsonb_array_length(manifest_sources)=0))) THEN RAISE EXCEPTION 'S6y invalid residual source selection';END IF;
 video_sources:=s6x_residual_sources(serp_revision,prior_sources);video_rules:=s6x_residual_rules(serp_revision,prior_rules);
 IF (NOT v21 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER'))
 OR (v21 AND ((jsonb_array_length(video_rules)=0 AND (jsonb_array_length(manifest_sources)<>1 OR jsonb_array_length(video_sources)<>0)) OR (jsonb_array_length(video_rules)>0 AND jsonb_array_length(video_sources)=0))) THEN RAISE EXCEPTION 'S6x invalid residual source selection';END IF;
 passages_sources:=s6w_residual_sources(serp_revision,prior_sources);passages_rules:=s6w_residual_rules(serp_revision,prior_rules);
 IF (NOT v20 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER'))
 OR (v20 AND ((jsonb_array_length(passages_rules)=0 AND (jsonb_array_length(video_sources)<>1 OR jsonb_array_length(passages_sources)<>0)) OR (jsonb_array_length(passages_rules)>0 AND jsonb_array_length(passages_sources)=0))) THEN RAISE EXCEPTION 'S6w invalid residual source selection';END IF;
 readiness_sources:=s6v_residual_sources(serp_revision,prior_sources);readiness_rules:=s6v_residual_rules(serp_revision,prior_rules);
 IF (NOT v19 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER'))
 OR (v19 AND ((jsonb_array_length(readiness_rules)=0 AND (jsonb_array_length(passages_sources)<>1 OR jsonb_array_length(readiness_sources)<>0)) OR (jsonb_array_length(readiness_rules)>0 AND jsonb_array_length(readiness_sources)=0))) THEN RAISE EXCEPTION 'S6v invalid residual source selection';END IF;
 traffic_sources:=s6t_residual_sources(serp_revision,prior_sources);traffic_rules:=s6t_residual_rules(serp_revision,prior_rules);
 IF (NOT v18 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER'))
 OR (v18 AND ((jsonb_array_length(traffic_rules)=0 AND (jsonb_array_length(readiness_sources)<>1 OR jsonb_array_length(traffic_sources)<>0)) OR (jsonb_array_length(traffic_rules)>0 AND jsonb_array_length(traffic_sources)=0))) THEN RAISE EXCEPTION 'S6t invalid residual source selection';END IF;
 har_residual_sources:=s6s_residual_sources(serp_revision,prior_sources);
 har_residual_rules:=CASE WHEN v17 THEN traffic_rules-'M-07' ELSE traffic_rules END;
 IF (NOT v17 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER'))
 OR (v17 AND ((jsonb_array_length(har_residual_rules)=0 AND (jsonb_array_length(traffic_sources)<>1 OR jsonb_array_length(har_residual_sources)<>0)) OR (jsonb_array_length(har_residual_rules)>0 AND jsonb_array_length(har_residual_sources)=0))) THEN RAISE EXCEPTION 'S6s invalid residual source selection';END IF;
 prior_source_selection:=s6r_residual_sources(serp_revision,prior_sources);
 IF (NOT v16 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER'))
 OR (v16 AND ((jsonb_array_length(har_residual_rules-'M-X8')=0 AND (jsonb_array_length(har_residual_sources)<>1 OR jsonb_array_length(prior_source_selection)<>0)) OR (jsonb_array_length(har_residual_rules-'M-X8')>0 AND jsonb_array_length(prior_source_selection)=0))) THEN RAISE EXCEPTION 'S6r invalid residual source selection';END IF;
 outer_rules:=s6p_residual_rules(serp_revision,prior_rules);
 outer_sources:=s6p_residual_sources(serp_revision,prior_sources);
 IF (NOT (v14 OR v15) AND (jsonb_array_length(prior_source_selection)>13 OR EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER')))
 OR ((v14 OR v15) AND jsonb_array_length(outer_rules)>0 AND jsonb_array_length(outer_sources)=0)
 OR ((v14 OR v15 OR v16 OR v17 OR v18 OR v19 OR v20 OR v21 OR v22 OR v23 OR v24 OR v25 OR v26 OR v27 OR v28 OR v29 OR v30 OR v31 OR v32 OR v33) AND (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(ai_sources) j)<>jsonb_array_length(ai_sources)) THEN RAISE EXCEPTION 'S6p invalid residual source selection';END IF;
 v13:=outer_rules ?| ARRAY['M-76','F-12','N-43'];
 v12:=outer_rules ? 'M-23';
 v11:=v12 OR outer_rules ?| ARRAY['M-18','M-19','M-25'];
 legacy_rules:=CASE WHEN v11 THEN s6n_residual_rules(CASE WHEN v12 THEN 'stored-import-evaluator-v12' ELSE 'stored-import-evaluator-v11' END,outer_rules) ELSE outer_rules END;
 IF v13 THEN legacy_rules:=s6o_residual_rules('stored-import-evaluator-v13',legacy_rules);END IF;
 legacy_sources:=CASE WHEN v11 THEN s6m_residual_sources(outer_sources) ELSE outer_sources END;
 IF (v13 AND (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(ai_sources) j)<>jsonb_array_length(ai_sources)) OR (NOT v11 AND (jsonb_array_length(outer_sources)>12 OR EXISTS(SELECT 1 FROM jsonb_array_elements(outer_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT'))) OR
    (v11 AND ((jsonb_array_length(legacy_rules)>0 AND jsonb_array_length(legacy_sources)=0)
      OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(ai_sources) j)<>jsonb_array_length(ai_sources))) THEN RAISE EXCEPTION 'S6m invalid residual source selection';END IF;
 v10:=legacy_rules ? 'F-17';
 IF v10 THEN NEW.elmo_leader_policy:=s6l_policy(NEW.elmo_leader_policy);
 ELSIF NEW.elmo_leader_policy IS NOT NULL THEN RAISE EXCEPTION 'S6l unexpected Elmo leader policy';END IF;
 v9:=EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6k_new_rule(j));
 SELECT count(*)::int INTO old_source_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'<>'GA4_AI_REFERRAL_CSV';
 IF (NOT v9 AND (jsonb_array_length(legacy_sources)>11 OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GA4_AI_REFERRAL_CSV'))) OR old_source_count>11 THEN RAISE EXCEPTION 'S6k GA4 session-source requires selected new rule';END IF;
 IF v9 AND (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(legacy_sources) j)<>jsonb_array_length(legacy_sources) THEN RAISE EXCEPTION 'S6k duplicate selected import';END IF;
 v8:=EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6j_new_rule(j));
 v7:=EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6i_new_rule(j));
 IF NOT v8 AND (old_source_count>10 OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT')) THEN RAISE EXCEPTION 'S6j Lighthouse source requires selected new rule';END IF;
 SELECT count(*)::int INTO legacy_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV');
 IF NOT v7 AND (NEW.joint_policies IS NOT NULL OR legacy_count>9 OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV')) THEN RAISE EXCEPTION 'S6i joint source/policy requires selected new rule';END IF;
 IF v7 AND legacy_count>10 THEN RAISE EXCEPTION 'S6i too many sources';END IF;
 IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.rule_ids))<>jsonb_array_length(NEW.rule_ids) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.rule_ids) j WHERE jsonb_typeof(j)<>'string' OR NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=NEW.catalog_version AND rule_id=j#>>'{}')) THEN RAISE EXCEPTION 'S6 invalid catalog rules';END IF;
 IF (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.important_url_sha256))<>jsonb_array_length(NEW.important_url_sha256) OR EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6 invalid important URL hash';END IF;
 IF (SELECT count(DISTINCT j->>'source') FROM jsonb_array_elements(NEW.sources) j)<>jsonb_array_length(NEW.sources) THEN RAISE EXCEPTION 'S6 duplicate source';END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) a JOIN jsonb_array_elements(NEW.sources) b ON (a->>'importId')::uuid=(b->>'importId')::uuid WHERE a->>'source'='GA4_LANDING_CURRENT_CSV' AND b->>'source'='GA4_LANDING_BASELINE_CSV') THEN RAISE EXCEPTION 'S6c distinct GA4 imports required';END IF;
 IF NOT v083_active AND NOT v084_active THEN NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';END IF;
 FOR item IN SELECT j FROM jsonb_array_elements(NEW.sources) j ORDER BY j->>'source' LOOP
  IF jsonb_typeof(item)<>'object' OR (SELECT count(*) FROM jsonb_object_keys(item))<>2 OR NOT item ?& ARRAY['source','importId'] OR jsonb_typeof(item->'source')<>'string' OR jsonb_typeof(item->'importId')<>'string' THEN RAISE EXCEPTION 'S6 invalid source selection';END IF;
  IF v080_active AND item->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN
   v080_joint:=s6ao_joint_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source';
   snapshots:=snapshots||jsonb_build_array(v080_joint);joint_source:=v080_joint;
  ELSIF v080_active AND item->>'source'='SERP_ADVANCED_OWNER' THEN
   v080_serp:=CASE WHEN v084_active THEN v084_serp ELSE s6ao_serp_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source' END;
   snapshots:=snapshots||jsonb_build_array(v080_serp);
  ELSIF v079_active AND item->>'source'='LIGHTHOUSE_REPORT' THEN
   snapshots:=snapshots||jsonb_build_array(s6an_lighthouse_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v078_active AND item->>'source'='CRAWLSEO' THEN
   snapshots:=snapshots||jsonb_build_array(s6am_crawlseo_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF f09_active AND item->>'source'='OPENSEO' THEN
   snapshots:=snapshots||jsonb_build_array(s6al_openseo_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF (ai_active OR f09_active) AND item->>'source'='GSC_PAGE_CSV' THEN
   snapshots:=snapshots||jsonb_build_array(s6ak_gsc_ai_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF (v30 OR v31 OR v32) AND item->>'source'='SERP_ADVANCED_CORPUS_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6ag_corpus_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v23 AND item->>'source'='CANONRY_AGENT_JOURNEY_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6z_canonry_agent_journey_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF (v22 OR v24 OR v25 OR v26 OR v27 OR v28) AND item->>'source'='ELMO_AUDIT_MANIFEST_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6y_elmo_audit_manifest_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v21 AND item->>'source'='HAR_VIDEO_RESPONSE_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6x_har_video_response_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v20 AND item->>'source'='ELMO_ARTICLE_PASSAGES_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6w_elmo_article_passages_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v19 AND item->>'source'='ELMO_AGENT_READINESS_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6v_elmo_agent_readiness_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v18 AND item->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6t_canonry_traffic_events_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v17 AND item->>'source'='HAR_IMAGE_RESPONSE_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6s_har_image_response_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v16 AND item->>'source'='LIGHTHOUSE_DELIVERY_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(s6r_lighthouse_delivery_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF (v14 OR v15 OR v33) AND item->>'source'='SERP_ADVANCED_OWNER' THEN
   snapshots:=snapshots||jsonb_build_array(CASE WHEN v084_active THEN v084_serp ELSE s6p_serp_advanced_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source' END);
  ELSIF v13 AND item->>'source'='CANONRY' THEN
   snapshots:=snapshots||jsonb_build_array(s6o_canonry_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v11 AND item->>'source'='BROWSER_COMPARISON_REPORT' THEN
   snapshots:=snapshots||jsonb_build_array(s6m_browser_comparison_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF v10 AND item->>'source'='ELMO' THEN
   snapshots:=snapshots||jsonb_build_array(s6l_elmo_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF item->>'source' IN ('LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV') THEN
   snapshots:=snapshots||jsonb_build_array(s6_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,item->>'source',(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
  ELSIF item->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN
   joint_source:=s6_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,item->>'source',(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source';
   snapshots:=snapshots||jsonb_build_array(joint_source);
  ELSE
   snapshots:=snapshots||jsonb_build_array(s6_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,item->>'source',(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days)->'source');
  END IF;
 END LOOP;
 NEW.sources:=snapshots;
 IF v080_active THEN NEW.n09_policy:=s6ao_n09_policy(NEW.n09_policy,v080_joint,v080_serp);v080_sources:=s6ao_residual_sources('stored-import-evaluator-v38',NEW.rule_ids,NEW.sources);ELSE v080_sources:=NEW.sources;END IF;
 IF v079_active THEN v079_sources:=s6an_residual_sources('stored-import-evaluator-v37',v080_rules,v080_sources);IF v078_active THEN v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v079_rules,v079_sources);ELSE v078_sources:=v079_sources;END IF;
 ELSIF v078_active THEN v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v080_rules,v080_sources);ELSE v078_sources:=v080_sources;END IF;
 ai_sources:=CASE WHEN f09_active THEN s6ak_residual_sources('stored-import-evaluator-v35',v078_rules,v078_sources) WHEN ai_active THEN s6ak_residual_sources('stored-import-evaluator-v34',v078_rules,v078_sources) ELSE v078_sources END;
 v33_sources:=s6aj_residual_sources(CASE WHEN v33 THEN 'stored-import-evaluator-v33' ELSE 'stored-import-evaluator-v32' END,ai_rules,ai_sources);
 v32_sources:=s6ai_residual_sources(CASE WHEN v32 THEN 'stored-import-evaluator-v32' ELSE 'stored-import-evaluator-v31' END,v33_rules,v33_sources);
 v31_sources:=s6ah_residual_sources(CASE WHEN v31 THEN 'stored-import-evaluator-v31' ELSE 'stored-import-evaluator-v30' END,v32_rules,v32_sources);
 v30_sources:=s6ag_residual_sources(CASE WHEN v30 THEN 'stored-import-evaluator-v30' ELSE 'stored-import-evaluator-v29' END,v31_sources);
 v28_sources:=s6ae_residual_sources(CASE WHEN v28 THEN 'stored-import-evaluator-v28' ELSE 'stored-import-evaluator-v27' END,v29_rules,v30_sources);
 v27_sources:=s6ad_residual_sources(CASE WHEN v27 THEN 'stored-import-evaluator-v27' ELSE 'stored-import-evaluator-v26' END,v28_rules,v28_sources);
 v26_sources:=s6ac_residual_sources(CASE WHEN v26 THEN 'stored-import-evaluator-v26' ELSE 'stored-import-evaluator-v25' END,v27_rules,v27_sources);
 v25_sources:=s6ab_residual_sources(CASE WHEN v25 THEN 'stored-import-evaluator-v25' ELSE 'stored-import-evaluator-v24' END,v26_rules,v26_sources);
 prior_sources:=s6aa_residual_sources(CASE WHEN v24 THEN 'stored-import-evaluator-v24' ELSE 'stored-import-evaluator-v23' END,v25_rules,v25_sources);
 outer_sources:=s6p_residual_sources(serp_revision,prior_sources);
 legacy_sources:=CASE WHEN v11 THEN s6m_residual_sources(outer_sources) ELSE outer_sources END;
 effective_revision:=CASE WHEN v9 THEN s6k_legacy_revision(legacy_rules,legacy_sources,false,true,true) WHEN v8 THEN s6j_legacy_revision(legacy_rules,legacy_sources,true,true) WHEN v7 THEN 'stored-import-evaluator-v7' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6h_new_rule(j)) THEN 'stored-import-evaluator-v6' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END;
 IF v10 OR v11 OR v13 OR v14 OR v15 OR v16 OR v17 OR v18 OR v19 OR v20 OR v21 OR v22 OR v23 OR v24 OR v25 OR v26 OR v27 OR v28 OR v29 OR v30 OR v31 OR v32 OR v33 THEN
   prior_revision:=CASE WHEN v9 THEN 'stored-import-evaluator-v9' WHEN v8 THEN 'stored-import-evaluator-v8' ELSE effective_revision END;
   base_revision:=s6k_legacy_revision(legacy_rules-'F-17',legacy_sources,false,false,false);
   SELECT count(*)::int INTO base_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('GA4_AI_REFERRAL_CSV','LIGHTHOUSE_REPORT','GSC_QUERY_PAGE_DAY_CSV','CANONRY_GRAPH');
   IF jsonb_array_length(legacy_sources)>(CASE prior_revision WHEN 'stored-import-evaluator-v9' THEN 12 WHEN 'stored-import-evaluator-v8' THEN 11 WHEN 'stored-import-evaluator-v7' THEN 10 WHEN 'stored-import-evaluator-v6' THEN 9 WHEN 'stored-import-evaluator-v5' THEN 9 WHEN 'stored-import-evaluator-v4' THEN 8 WHEN 'stored-import-evaluator-v3' THEN 8 WHEN 'stored-import-evaluator-v2' THEN 5 ELSE 4 END)
    OR base_count>(CASE base_revision WHEN 'stored-import-evaluator-v5' THEN 8 WHEN 'stored-import-evaluator-v4' THEN 8 WHEN 'stored-import-evaluator-v3' THEN 8 WHEN 'stored-import-evaluator-v2' THEN 5 ELSE 4 END) THEN RAISE EXCEPTION 'S6l legacy source cap';END IF;
 END IF;
 NEW.evaluator_revision:=CASE WHEN v080_active THEN 'stored-import-evaluator-v38' WHEN v079_active THEN 'stored-import-evaluator-v37' WHEN v078_active THEN 'stored-import-evaluator-v36' WHEN f09_active THEN 'stored-import-evaluator-v35' WHEN ai_active THEN 'stored-import-evaluator-v34' WHEN v33 THEN 'stored-import-evaluator-v33' WHEN v32 THEN 'stored-import-evaluator-v32' WHEN v31 THEN 'stored-import-evaluator-v31' WHEN v30 THEN 'stored-import-evaluator-v30' WHEN v29 THEN 'stored-import-evaluator-v29' WHEN v28 THEN 'stored-import-evaluator-v28' WHEN v27 THEN 'stored-import-evaluator-v27' WHEN v26 THEN 'stored-import-evaluator-v26' WHEN v25 THEN 'stored-import-evaluator-v25' WHEN v24 THEN 'stored-import-evaluator-v24' WHEN v23 THEN 'stored-import-evaluator-v23' WHEN v22 THEN 'stored-import-evaluator-v22' WHEN v21 THEN 'stored-import-evaluator-v21' WHEN v20 THEN 'stored-import-evaluator-v20' WHEN v19 THEN 'stored-import-evaluator-v19' WHEN v18 THEN 'stored-import-evaluator-v18' WHEN v17 THEN 'stored-import-evaluator-v17' WHEN v16 THEN 'stored-import-evaluator-v16' WHEN v15 THEN 'stored-import-evaluator-v15' WHEN v14 THEN 'stored-import-evaluator-v14' WHEN v13 THEN 'stored-import-evaluator-v13' WHEN v12 THEN 'stored-import-evaluator-v12' WHEN v11 THEN 'stored-import-evaluator-v11' WHEN v10 THEN 'stored-import-evaluator-v10' WHEN v9 THEN 'stored-import-evaluator-v9' WHEN v8 THEN 'stored-import-evaluator-v8' ELSE effective_revision END;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(NEW.rule_ids) j;
 pr:=NEW;IF v080_active OR v079_active OR v078_active THEN v078_rev:=s6am_prior_revision(pr);ELSE v078_rev:=NEW.evaluator_revision;END IF;
 legacy_rules:=s6p_legacy_rules(v078_rev,v078_rules);
 SELECT coalesce(jsonb_agg(j),'[]'::jsonb) INTO policy_rules FROM jsonb_array_elements(legacy_rules) j WHERE NOT ((v8 AND s6j_new_rule(j#>>'{}')) OR (v9 AND s6k_new_rule(j#>>'{}')) OR (v10 AND j#>>'{}'='F-17'));
 SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
 IF v7 THEN
  old_revision:=CASE WHEN v9 THEN s6k_legacy_revision(legacy_rules,legacy_sources,false,false,true) WHEN v8 THEN s6j_legacy_revision(legacy_rules,legacy_sources,false,true) ELSE s6i_legacy_revision(legacy_rules,legacy_sources,true) END;
  SELECT count(*)::int INTO old_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV');
  IF old_revision='stored-import-evaluator-v6' THEN NEW.graph_policies:=s6h_policies(NEW.graph_policies,policy_rules);
  ELSIF old_revision='stored-import-evaluator-v5' THEN NEW.graph_policies:=s6e_policies(NEW.graph_policies,policy_rules);
  ELSIF NEW.graph_policies<>'[]'::jsonb OR old_count>8 THEN RAISE EXCEPTION 'S6e graph-only policy revision required';END IF;
  IF old_count>9 THEN RAISE EXCEPTION 'S6i too many legacy sources';END IF;
  IF v080_active THEN SELECT j INTO joint_source FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV';END IF;
  NEW.joint_policies:=s6i_policies(coalesce(NEW.joint_policies,'[]'::jsonb),policy_rules,joint_source);
 ELSIF effective_revision='stored-import-evaluator-v6' THEN NEW.graph_policies:=s6h_policies(NEW.graph_policies,policy_rules);
 ELSIF effective_revision='stored-import-evaluator-v5' THEN NEW.graph_policies:=s6e_policies(NEW.graph_policies,policy_rules);
 ELSIF NEW.graph_policies<>'[]'::jsonb OR legacy_count>8 THEN RAISE EXCEPTION 'S6e graph-only policy revision required';END IF;
 IF v080_active OR v079_active OR v078_active OR f09_active OR ai_active OR v11 OR v13 OR v14 OR v15 OR v16 OR v17 OR v18 OR v19 OR v20 OR v21 OR v22 OR v23 OR v24 OR v25 OR v26 OR v27 OR v28 OR v29 OR v30 OR v31 OR v32 OR v33 THEN
  IF v12 AND EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT' AND j#>>'{receipt,expectedOriginSha256}'='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF v082_active THEN
   IF v082_h IS NOT NULL THEN NEW.sources:=NEW.sources||jsonb_build_array(s6aq_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(v082_h->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v082_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v39';
  END IF;
  IF v083_active THEN
   IF v083_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_page);END IF;
   IF v083_open IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='OPENSEO') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_open);END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v083_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';
  END IF;
  IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;END IF;
 IF v082_active THEN
  IF v082_active THEN
   IF v082_h IS NOT NULL THEN NEW.sources:=NEW.sources||jsonb_build_array(s6aq_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(v082_h->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v082_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v39';
  END IF;
  IF v083_active THEN
   IF v083_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_page);END IF;
   IF v083_open IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='OPENSEO') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_open);END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v083_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';
  END IF;
  IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;
 END IF;
 IF v083_active THEN
   IF v083_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_page);END IF;
   IF v083_open IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='OPENSEO') THEN NEW.sources:=NEW.sources||jsonb_build_array(v083_open);END IF;
   SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
   SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v083_original_rules) j;
   NEW.evaluator_revision:='stored-import-evaluator-v40';
  END IF;
  IF v083_active OR v084_active THEN IF v084_active THEN
 IF v084_serp IS NOT NULL AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN NEW.sources:=NEW.sources||jsonb_build_array(v084_serp);END IF;
 SELECT jsonb_agg(j ORDER BY j->>'source') INTO NEW.sources FROM jsonb_array_elements(NEW.sources) j;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(v084_original_rules) j;
 NEW.evaluator_revision:='stored-import-evaluator-v41';
 END IF;
 pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;END IF;
 NEW.plan_hash:=encode(sha256(convert_to((jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',NEW.evaluator_revision,'workspaceId',NEW.workspace_id,'projectId',NEW.project_id,'planId',NEW.id,'createdBy',NEW.created_by,'configVersionId',NEW.config_version_id,'catalogVersionId',NEW.catalog_version,'createdEpoch',extract(epoch FROM NEW.created_at),'expiresEpoch',extract(epoch FROM NEW.expires_at),'ruleIds',NEW.rule_ids,'sources',NEW.sources,'maxAgeDays',NEW.max_age_days,'importantUrlSha256',NEW.important_url_sha256)||CASE WHEN (NOT (v8 OR v9) OR jsonb_array_length(policy_rules)>0) AND (effective_revision IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') OR (v7 AND old_revision IN ('stored-import-evaluator-v5','stored-import-evaluator-v6'))) THEN jsonb_build_object('graphPolicies',NEW.graph_policies) ELSE '{}'::jsonb END||CASE WHEN v7 THEN jsonb_build_object('jointPolicies',NEW.joint_policies) ELSE '{}'::jsonb END||CASE WHEN v10 THEN jsonb_build_object('elmoLeaderPolicy',NEW.elmo_leader_policy) ELSE '{}'::jsonb END)::text,'UTF8')),'hex');
 RETURN NEW;
END $$;


CREATE OR REPLACE FUNCTION s6m_plan_proof(p s6_stored_plan) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;f09_active boolean;ai_active boolean;ai_rules jsonb;ai_sources jsonb;feature_active boolean;feature_residual_rules jsonb;feature_residual_sources jsonb;rank_active boolean;rank_residual_rules jsonb;rank_residual_sources jsonb;host_active boolean;pair_active boolean;host_residual_rules jsonb;host_residual_sources jsonb;corpus_residual_rules jsonb;corpus_residual_sources jsonb;src jsonb;data jsonb;residual_rules jsonb;residual_sources jsonb;effective text;base_revision text;n int;base_count int;cap int;legacy_count int;graph_revision text;policy_rules jsonb;joint_source jsonb;prior_sources jsonb;prior_rules jsonb;prior_revision text;v25_rules jsonb;v25_sources jsonb;v26_rules jsonb;v26_sources jsonb;v27_rules jsonb;v27_sources jsonb;v28_rules jsonb;v28_sources jsonb;
DECLARE v080_joint jsonb;v080_serp jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;v078_active boolean;v078_data jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE v083_page jsonb;v083_open jsonb;v084_serp_data jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR (p.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C") OR p.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR (p.evaluator_revision='stored-import-evaluator-v41' AND p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid) OR p.catalog_version<>'2026-12-23-v1' OR NOT ((p.evaluator_revision='stored-import-evaluator-v11' AND p.rule_ids ?| ARRAY['M-18','M-19','M-25']) OR (p.evaluator_revision='stored-import-evaluator-v12' AND p.rule_ids ? 'M-23') OR (p.evaluator_revision='stored-import-evaluator-v13' AND p.rule_ids ?| ARRAY['M-76','F-12','N-43']) OR (p.evaluator_revision='stored-import-evaluator-v14' AND p.rule_ids ?| ARRAY['N-44','N-45','N-46']) OR (p.evaluator_revision='stored-import-evaluator-v15' AND p.rule_ids ? 'S-12') OR (p.evaluator_revision='stored-import-evaluator-v16' AND p.rule_ids ? 'M-X8') OR (p.evaluator_revision='stored-import-evaluator-v17' AND p.rule_ids ? 'M-07') OR (p.evaluator_revision='stored-import-evaluator-v18' AND p.rule_ids ? 'M-65') OR (p.evaluator_revision='stored-import-evaluator-v19' AND p.rule_ids ? 'M-66') OR (p.evaluator_revision='stored-import-evaluator-v20' AND p.rule_ids ? 'F-06') OR (p.evaluator_revision='stored-import-evaluator-v21' AND p.rule_ids ? 'M-68') OR (p.evaluator_revision='stored-import-evaluator-v22' AND p.rule_ids ? 'S-01') OR (p.evaluator_revision='stored-import-evaluator-v23' AND p.rule_ids ? 'S-02') OR (p.evaluator_revision='stored-import-evaluator-v24' AND p.rule_ids ? 'M-70') OR (p.evaluator_revision='stored-import-evaluator-v25' AND p.rule_ids ? 'N-10') OR (p.evaluator_revision='stored-import-evaluator-v26' AND p.rule_ids ? 'M-56') OR (p.evaluator_revision='stored-import-evaluator-v27' AND p.rule_ids ? 'M-63') OR (p.evaluator_revision='stored-import-evaluator-v28' AND p.rule_ids ? 'N-26') OR (p.evaluator_revision='stored-import-evaluator-v29' AND p.rule_ids ? 'N-01') OR (p.evaluator_revision='stored-import-evaluator-v30' AND p.rule_ids ? 'N-03') OR (p.evaluator_revision='stored-import-evaluator-v31' AND p.rule_ids ? 'N-14') OR (p.evaluator_revision='stored-import-evaluator-v32' AND p.rule_ids ? 'N-15') OR (p.evaluator_revision='stored-import-evaluator-v33' AND p.rule_ids ? 'N-04') OR (p.evaluator_revision='stored-import-evaluator-v34' AND p.rule_ids ? 'S-06') OR (p.evaluator_revision='stored-import-evaluator-v35' AND p.rule_ids ? 'F-09') OR (p.evaluator_revision='stored-import-evaluator-v36' AND p.rule_ids ? 'S-17') OR (p.evaluator_revision='stored-import-evaluator-v37' AND p.rule_ids ? 'S-07') OR (p.evaluator_revision='stored-import-evaluator-v38' AND p.rule_ids ? 'N-09') OR (p.evaluator_revision='stored-import-evaluator-v39' AND p.rule_ids ?| ARRAY['M-24','M-X3']) OR (p.evaluator_revision='stored-import-evaluator-v40' AND p.rule_ids ? 'N-12') OR (p.evaluator_revision='stored-import-evaluator-v41' AND p.rule_ids ? 'N-08'))
 OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.created_at>clock_timestamp() OR p.expires_at IS DISTINCT FROM p.created_at+interval '15 minutes' OR p.max_age_days NOT BETWEEN 1 AND 90
 OR jsonb_typeof(p.rule_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(p.rule_ids) NOT BETWEEN 1 AND 184
 THEN RAISE EXCEPTION 'S6m frozen plan proof';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  IF v083_rules<>'[]'::jsonb AND NOT s6ar_prior_selections_allowed(v083_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6ar invalid retained prior selection';END IF;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;

 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  IF v084_rules<>'[]'::jsonb AND NOT s6as_prior_selections_allowed(v084_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(v084_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6as invalid retained prior selection';END IF;
  IF NOT v084_rules ? 'N-09' AND p.n09_policy IS NOT NULL THEN RAISE EXCEPTION 'S6as unexpected N09 policy';END IF;
  FOR src IN SELECT j FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER' LOOP
   v084_serp_data:=s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (v084_serp_data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END LOOP;
 END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  IF NOT v083_rules ? 'N-09' AND p.n09_policy IS NOT NULL THEN RAISE EXCEPTION 'S6ar unexpected N09 policy';END IF;
  FOR src IN SELECT j FROM jsonb_array_elements(p.sources) j WHERE j->>'source' IN ('GSC_PAGE_CSV','OPENSEO') LOOP
   IF src->>'source'='GSC_PAGE_CSV' THEN
    v083_page:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);data:=v083_page;
   ELSE
    v083_open:=s6al_openseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);data:=v083_open;
   END IF;
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END LOOP;
 END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  PERFORM s6aq_residual_sources(v083_rev,v083_rules,v083_sources);
  PERFORM s6aq_bound_source(p,NULL);
 END IF;
 IF (v083_rev='stored-import-evaluator-v39' AND jsonb_array_length(v082_rules)=0) OR (v084_rev='stored-import-evaluator-v40' AND jsonb_array_length(v083_rules)=0) OR (p.evaluator_revision='stored-import-evaluator-v41' AND v084_rules='[]'::jsonb) THEN
 IF (SELECT count(DISTINCT j->>'source') FROM jsonb_array_elements(p.sources) j)<>jsonb_array_length(p.sources)
 OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(p.sources) j)<>jsonb_array_length(p.sources)
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(p.rule_ids))<>jsonb_array_length(p.rule_ids)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(p.rule_ids) j WHERE jsonb_typeof(j)<>'string' OR NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=p.catalog_version AND rule_id=j#>>'{}')) THEN RAISE EXCEPTION 'S6m frozen plan identity';END IF;
 IF p.rule_ids IS DISTINCT FROM (SELECT jsonb_agg(j ORDER BY j#>>'{}') FROM jsonb_array_elements(p.rule_ids) j)
 OR p.sources IS DISTINCT FROM (SELECT jsonb_agg(j ORDER BY j->>'source') FROM jsonb_array_elements(p.sources) j)
 OR jsonb_typeof(p.important_url_sha256) IS DISTINCT FROM 'array' OR jsonb_array_length(p.important_url_sha256)>100
 OR p.important_url_sha256 IS DISTINCT FROM (SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]'::jsonb) FROM jsonb_array_elements(p.important_url_sha256) j)
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(p.important_url_sha256))<>jsonb_array_length(p.important_url_sha256)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(p.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6m frozen plan order';END IF;

  IF p.graph_policies IS DISTINCT FROM '[]'::jsonb OR p.joint_policies IS NOT NULL OR p.elmo_leader_policy IS NOT NULL OR p.n09_policy IS NOT NULL OR p.plan_hash IS DISTINCT FROM s6m_plan_digest(p) THEN RAISE EXCEPTION 'S6aq frozen pure policy/digest';END IF;
  RETURN true;
 END IF;
 v078_active:=v082_rev='stored-import-evaluator-v36' OR (v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND v082_rules ? 'S-17');
 IF (v078_active OR v082_rev='stored-import-evaluator-v37') AND v082_rev<>'stored-import-evaluator-v38' THEN
  BEGIN
   IF v082_rev='stored-import-evaluator-v37' THEN v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);ELSE v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources);END IF;
  EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END;
 END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF NOT ((v078_active OR v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38')) AND jsonb_array_length(v078_rules)=0) THEN
 f09_active:=v078_rev='stored-import-evaluator-v35';
 ai_active:=v078_rev='stored-import-evaluator-v34' OR (f09_active AND v078_rules ? 'S-06');
 IF ai_active OR f09_active THEN
  IF jsonb_typeof(v078_sources) IS DISTINCT FROM 'array' OR jsonb_array_length(v078_sources) NOT BETWEEN 1 AND (CASE WHEN v078_rules ?| ARRAY['N-03','N-14','N-15'] THEN 23 ELSE 22 END) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 ELSE
 IF jsonb_typeof(v078_sources) IS DISTINCT FROM 'array' OR jsonb_array_length(v078_sources) NOT BETWEEN 1 AND ((CASE WHEN (v078_rev='stored-import-evaluator-v33' OR s6r_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15')) AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 14 ELSE 13 END)+CASE WHEN s6s_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v16' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6t_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v17' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6v_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v18' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6w_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v19' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6x_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v20' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6y_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v21' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER') THEN 1 ELSE 0 END+CASE WHEN (s6z_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v22' OR s6af_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28')) AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6aa_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v23' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER') THEN 1 ELSE 0 END+CASE WHEN v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 1 ELSE 0 END) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 END IF;
 IF (SELECT count(DISTINCT j->>'source') FROM jsonb_array_elements(p.sources) j)<>jsonb_array_length(p.sources)
 OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(p.sources) j)<>jsonb_array_length(p.sources)
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(p.rule_ids))<>jsonb_array_length(p.rule_ids)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(p.rule_ids) j WHERE jsonb_typeof(j)<>'string' OR NOT EXISTS(SELECT 1 FROM catalog_rule WHERE version=p.catalog_version AND rule_id=j#>>'{}')) THEN RAISE EXCEPTION 'S6m frozen plan identity';END IF;
 IF p.rule_ids IS DISTINCT FROM (SELECT jsonb_agg(j ORDER BY j#>>'{}') FROM jsonb_array_elements(p.rule_ids) j)
 OR p.sources IS DISTINCT FROM (SELECT jsonb_agg(j ORDER BY j->>'source') FROM jsonb_array_elements(p.sources) j)
 OR jsonb_typeof(p.important_url_sha256) IS DISTINCT FROM 'array' OR jsonb_array_length(p.important_url_sha256)>100
 OR p.important_url_sha256 IS DISTINCT FROM (SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]'::jsonb) FROM jsonb_array_elements(p.important_url_sha256) j)
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(p.important_url_sha256))<>jsonb_array_length(p.important_url_sha256)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(p.important_url_sha256) j WHERE jsonb_typeof(j)<>'string' OR j#>>'{}' !~ '^[0-9a-f]{64}$') THEN RAISE EXCEPTION 'S6m frozen plan order';END IF;
 IF v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND jsonb_array_length(v078_rules)=0 THEN
  IF p.graph_policies IS DISTINCT FROM '[]'::jsonb OR p.joint_policies IS NOT NULL OR p.elmo_leader_policy IS NOT NULL THEN RAISE EXCEPTION 'S6an frozen pure policy';END IF;
  FOR src IN SELECT j FROM jsonb_array_elements(v082_sources) j LOOP
   IF v082_rev='stored-import-evaluator-v38' AND src->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN data:=s6ao_joint_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);v080_joint:=data->'source';
   ELSIF p.evaluator_revision='stored-import-evaluator-v41' AND src->>'source'='SERP_ADVANCED_OWNER' THEN data:=v084_serp_data;v080_serp:=data->'source';
   ELSIF v082_rev='stored-import-evaluator-v38' AND src->>'source'='SERP_ADVANCED_OWNER' THEN data:=CASE WHEN p.evaluator_revision='stored-import-evaluator-v41' THEN v084_serp_data ELSE s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false) END;v080_serp:=data->'source';
   ELSIF src->>'source'='LIGHTHOUSE_REPORT' THEN data:=s6an_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   ELSIF v078_active AND src->>'source'='CRAWLSEO' THEN data:=s6am_crawlseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   ELSE RAISE EXCEPTION 'S6an invalid pure source';END IF;
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END LOOP;
  IF v082_rev='stored-import-evaluator-v38' THEN PERFORM s6ao_n09_policy(p.n09_policy,v080_joint,v080_serp);END IF;
  IF p.plan_hash IS DISTINCT FROM s6m_plan_digest(p) THEN RAISE EXCEPTION 'S6an frozen plan digest';END IF;
  RETURN true;
 END IF;
 IF v078_active AND jsonb_array_length(v082_rules)=1 THEN
  IF p.graph_policies IS DISTINCT FROM '[]'::jsonb OR p.joint_policies IS NOT NULL OR p.elmo_leader_policy IS NOT NULL THEN RAISE EXCEPTION 'S6am frozen pure policy';END IF;
  src:=v082_sources->0;
  v078_data:=s6am_crawlseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  IF (v078_data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF p.plan_hash IS DISTINCT FROM s6m_plan_digest(p) THEN RAISE EXCEPTION 'S6am frozen plan digest';END IF;
  RETURN true;
 END IF;
 ai_rules:=CASE WHEN ai_active OR f09_active THEN s6ak_residual_rules(v078_rev,v078_rules) ELSE v078_rules END;
 IF f09_active THEN
  BEGIN PERFORM s6al_residual_sources(v078_rev,v078_rules,v078_sources);
  EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END;
 END IF;
 ai_sources:=CASE WHEN ai_active OR f09_active THEN s6ak_residual_sources(v078_rev,v078_rules,v078_sources) ELSE v078_sources END;
 feature_active:=v078_rev='stored-import-evaluator-v33' OR ((ai_active OR f09_active) AND v078_rules ? 'N-04');
 feature_residual_rules:=s6aj_residual_rules(v078_rev,v078_rules);
 feature_residual_sources:=s6aj_residual_sources(v078_rev,v078_rules,v078_sources);
 IF feature_active AND ((jsonb_array_length(ai_rules-ARRAY['N-04','N-44','N-45','N-46','S-12'])=0 AND (jsonb_array_length(ai_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(ai_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) OR (jsonb_array_length(feature_residual_rules)>0 AND jsonb_array_length(feature_residual_sources)=0)) THEN RAISE EXCEPTION 'S6aj frozen residual source selection';END IF;
 rank_active:=v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND feature_residual_rules ? 'N-15';
 rank_residual_rules:=CASE WHEN rank_active THEN s6ai_residual_rules('stored-import-evaluator-v32',feature_residual_rules) ELSE feature_residual_rules END;
 rank_residual_sources:=CASE WHEN rank_active THEN s6ai_residual_sources('stored-import-evaluator-v32',feature_residual_rules,feature_residual_sources) ELSE feature_residual_sources END;
 IF rank_active AND ((jsonb_array_length(rank_residual_rules)=0 AND (jsonb_array_length(feature_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(feature_residual_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(rank_residual_rules)>0 AND jsonb_array_length(rank_residual_sources)=0)) THEN RAISE EXCEPTION 'S6ai frozen residual source selection';END IF;
 host_active:=v078_rev IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND rank_residual_rules ? 'N-14';
 host_residual_rules:=CASE WHEN host_active THEN s6ah_residual_rules('stored-import-evaluator-v31',rank_residual_rules) ELSE rank_residual_rules END;
 host_residual_sources:=CASE WHEN host_active THEN s6ah_residual_sources('stored-import-evaluator-v31',rank_residual_rules,rank_residual_sources) ELSE rank_residual_sources END;
 IF host_active AND ((jsonb_array_length(host_residual_rules)=0 AND (jsonb_array_length(rank_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(rank_residual_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(host_residual_rules)>0 AND jsonb_array_length(host_residual_sources)=0)) THEN RAISE EXCEPTION 'S6ah frozen residual source selection';END IF;
 pair_active:=v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND host_residual_rules ? 'N-03';
 corpus_residual_rules:=s6ag_residual_rules(v078_rev,v078_rules);corpus_residual_sources:=s6ag_residual_sources(v078_rev,feature_residual_sources);
 IF ((NOT (v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32') OR ((feature_active OR ai_active OR f09_active) AND v078_rules ?| ARRAY['N-03','N-14','N-15']))) AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))
 OR (pair_active AND ((jsonb_array_length(corpus_residual_rules)=0 AND (jsonb_array_length(host_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(host_residual_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(corpus_residual_rules)>0 AND jsonb_array_length(corpus_residual_sources)=0))) THEN RAISE EXCEPTION 'S6ag frozen residual source selection';END IF;
 IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' AND jsonb_array_length(s6af_residual_rules(v078_rev,v078_rules))=0 AND (jsonb_array_length(corpus_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(corpus_residual_sources) j WHERE j->>'source'='GSC_QUERY_CSV')) THEN RAISE EXCEPTION 'S6af frozen residual source selection';END IF;
 v28_rules:=s6ae_residual_rules(v078_rev,v078_rules);
 v28_sources:=s6ae_residual_sources(v078_rev,v078_rules,v078_sources);
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v28' AND ((jsonb_array_length(v28_rules)=0 AND (jsonb_array_length(corpus_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(corpus_residual_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v28_rules)>0 AND jsonb_array_length(v28_sources)=0)) THEN RAISE EXCEPTION 'S6ae frozen residual source selection';END IF;
 v27_rules:=s6ad_residual_rules(v078_rev,v078_rules);
 v27_sources:=s6ad_residual_sources(v078_rev,v078_rules,v078_sources);
 IF s6ae_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v27' AND ((jsonb_array_length(v27_rules)=0 AND (jsonb_array_length(v28_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v28_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v27_rules)>0 AND jsonb_array_length(v27_sources)=0)) THEN RAISE EXCEPTION 'S6ad frozen residual source selection';END IF;
 v26_rules:=s6ac_residual_rules(v078_rev,v078_rules);
 v26_sources:=s6ac_residual_sources(v078_rev,v078_rules,v078_sources);
 IF s6ad_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v26' AND ((jsonb_array_length(v26_rules)=0 AND (jsonb_array_length(v27_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v27_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v26_rules)>0 AND jsonb_array_length(v26_sources)=0)) THEN RAISE EXCEPTION 'S6ac frozen residual source selection';END IF;
 v25_rules:=s6ab_residual_rules(v078_rev,v078_rules);
 v25_sources:=s6ab_residual_sources(v078_rev,v078_rules,v078_sources);
 IF s6ac_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v25' AND ((jsonb_array_length(v25_rules)=0 AND (jsonb_array_length(v26_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v26_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v25_rules)>0 AND jsonb_array_length(v25_sources)=0)) THEN RAISE EXCEPTION 'S6ab frozen residual source selection';END IF;
 prior_revision:=s6aa_prior_outer_revision(v078_rev,v078_rules);
 prior_rules:=s6aa_residual_rules(v078_rev,v078_rules);
 prior_sources:=s6aa_residual_sources(v078_rev,v078_rules,v078_sources);
 IF s6ab_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v24' AND ((jsonb_array_length(prior_rules)=0 AND (jsonb_array_length(v25_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v25_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(prior_rules)>0 AND jsonb_array_length(prior_sources)=0)) THEN RAISE EXCEPTION 'S6aa frozen residual source selection';END IF;
 residual_rules:=s6p_legacy_rules(v078_rev,v078_rules);residual_sources:=s6p_legacy_sources(v078_rev,ai_sources);effective:=s6l_prior_revision(p);
 cap:=CASE effective WHEN 'stored-import-evaluator-v9' THEN 12 WHEN 'stored-import-evaluator-v8' THEN 11 WHEN 'stored-import-evaluator-v7' THEN 10 WHEN 'stored-import-evaluator-v6' THEN 9 WHEN 'stored-import-evaluator-v5' THEN 9 WHEN 'stored-import-evaluator-v4' THEN 8 WHEN 'stored-import-evaluator-v3' THEN 8 WHEN 'stored-import-evaluator-v2' THEN 5 ELSE 4 END;
 base_revision:=s6k_legacy_revision(residual_rules-'F-17',residual_sources,false,false,false);
 SELECT count(*)::int INTO base_count FROM jsonb_array_elements(residual_sources) j WHERE j->>'source' NOT IN ('GA4_AI_REFERRAL_CSV','LIGHTHOUSE_REPORT','GSC_QUERY_PAGE_DAY_CSV','CANONRY_GRAPH');
 IF (prior_revision<>'stored-import-evaluator-v23' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER'))
 OR (prior_revision='stored-import-evaluator-v23' AND ((jsonb_array_length(s6z_residual_rules(prior_revision,prior_rules))=0 AND (jsonb_array_length(prior_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER'))) OR (jsonb_array_length(s6z_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6z_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6z_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v22' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))
 OR (s6z_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v22' AND ((jsonb_array_length(s6y_residual_rules(prior_revision,prior_rules))=0 AND (jsonb_array_length(s6z_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(s6y_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6y_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6y_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v21' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER'))
 OR (s6y_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v21' AND ((jsonb_array_length(s6x_residual_rules(prior_revision,prior_rules))=0 AND (jsonb_array_length(s6y_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER'))) OR (jsonb_array_length(s6x_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6x_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6x_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v20' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER'))
 OR (s6x_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v20' AND ((jsonb_array_length(s6w_residual_rules(prior_revision,prior_rules))=0 AND (jsonb_array_length(s6x_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER'))) OR (jsonb_array_length(s6w_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6w_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6w_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v19' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER'))
 OR (s6w_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v19' AND ((jsonb_array_length(s6v_residual_rules(prior_revision,prior_rules))=0 AND (jsonb_array_length(s6w_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER'))) OR (jsonb_array_length(s6v_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6v_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6v_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v18' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER'))
 OR (s6v_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v18' AND ((jsonb_array_length(s6t_residual_rules(prior_revision,prior_rules))=0 AND (jsonb_array_length(s6v_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER'))) OR (jsonb_array_length(s6t_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6t_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6t_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v17' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER'))
 OR (s6t_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v17' AND ((jsonb_array_length(s6t_residual_rules(prior_revision,prior_rules)-'M-07')=0 AND (jsonb_array_length(s6t_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER'))) OR (jsonb_array_length(s6t_residual_rules(prior_revision,prior_rules)-'M-07')>0 AND jsonb_array_length(s6s_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6s_prior_outer_revision(prior_revision,prior_rules)<>'stored-import-evaluator-v16' AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER'))
 OR (s6s_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v16' AND ((jsonb_array_length((CASE WHEN s6t_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v17' THEN s6t_residual_rules(prior_revision,prior_rules)-'M-07' ELSE s6t_residual_rules(prior_revision,prior_rules) END)-'M-X8')=0 AND (jsonb_array_length(s6s_residual_sources(prior_revision,prior_sources))<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER'))) OR (jsonb_array_length((CASE WHEN s6t_prior_outer_revision(prior_revision,prior_rules)='stored-import-evaluator-v17' THEN s6t_residual_rules(prior_revision,prior_rules)-'M-07' ELSE s6t_residual_rules(prior_revision,prior_rules) END)-'M-X8')>0 AND jsonb_array_length(s6r_residual_sources(prior_revision,prior_sources))=0)))
 OR (s6r_prior_outer_revision(prior_revision,prior_rules) NOT IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER')) OR (prior_revision IN ('stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND jsonb_array_length(s6p_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6p_residual_sources(prior_revision,prior_sources))=0)
 OR (prior_revision IN ('stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND s6p_browser_revision(prior_revision,prior_rules) NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT')) OR jsonb_array_length(residual_sources)>cap OR (jsonb_array_length(residual_rules)>0 AND jsonb_array_length(residual_sources)=0)
 OR base_count>(CASE base_revision WHEN 'stored-import-evaluator-v5' THEN 8 WHEN 'stored-import-evaluator-v4' THEN 8 WHEN 'stored-import-evaluator-v3' THEN 8 WHEN 'stored-import-evaluator-v2' THEN 5 ELSE 4 END)
 OR (NOT residual_rules ? 'M-V7' AND EXISTS(SELECT 1 FROM jsonb_array_elements(residual_sources) j WHERE j->>'source'='GA4_AI_REFERRAL_CSV'))
 OR (NOT EXISTS(SELECT 1 FROM jsonb_array_elements_text(residual_rules) j WHERE s6j_new_rule(j)) AND EXISTS(SELECT 1 FROM jsonb_array_elements(residual_sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT'))
 OR (NOT residual_rules ?| ARRAY['N-05','F-08'] AND (p.joint_policies IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements(residual_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV')))
 OR (residual_rules ? 'F-17' AND p.elmo_leader_policy IS DISTINCT FROM s6l_policy(p.elmo_leader_policy)) OR (NOT residual_rules ? 'F-17' AND p.elmo_leader_policy IS NOT NULL) THEN RAISE EXCEPTION 'S6m frozen plan admission';END IF;
 graph_revision:=s6k_legacy_revision(residual_rules-'F-17',residual_sources,false,false,true);
 SELECT coalesce(jsonb_agg(j),'[]'::jsonb) INTO policy_rules FROM jsonb_array_elements(residual_rules) j WHERE NOT (s6j_new_rule(j#>>'{}') OR s6k_new_rule(j#>>'{}') OR j#>>'{}'='F-17');
 IF graph_revision='stored-import-evaluator-v6' THEN
  IF p.graph_policies IS DISTINCT FROM s6h_policies(p.graph_policies,policy_rules) THEN RAISE EXCEPTION 'S6m frozen graph policy';END IF;
 ELSIF graph_revision='stored-import-evaluator-v5' THEN
  IF p.graph_policies IS DISTINCT FROM s6e_policies(p.graph_policies,policy_rules) THEN RAISE EXCEPTION 'S6m frozen graph policy';END IF;
 ELSIF p.graph_policies IS DISTINCT FROM '[]'::jsonb THEN RAISE EXCEPTION 'S6m frozen graph policy';END IF;
 IF residual_rules ?| ARRAY['N-05','F-08'] THEN
  SELECT j INTO joint_source FROM jsonb_array_elements(residual_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV';
  IF p.joint_policies IS DISTINCT FROM s6i_policies(p.joint_policies,policy_rules,joint_source) THEN RAISE EXCEPTION 'S6m frozen joint policy';END IF;
 END IF;
 FOR src IN SELECT j FROM jsonb_array_elements(v082_sources) j LOOP
  IF v084_rev='stored-import-evaluator-v40' AND src->>'source'='GSC_PAGE_CSV' THEN data:=v083_page;
  ELSIF v084_rev='stored-import-evaluator-v40' AND src->>'source'='OPENSEO' THEN data:=v083_open;
  ELSIF v082_rev='stored-import-evaluator-v38' AND src->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN data:=s6ao_joint_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);v080_joint:=data->'source';
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF v082_rev='stored-import-evaluator-v38' AND src->>'source'='SERP_ADVANCED_OWNER' THEN data:=CASE WHEN p.evaluator_revision='stored-import-evaluator-v41' THEN v084_serp_data ELSE s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false) END;v080_serp:=data->'source';
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF (v082_rev='stored-import-evaluator-v37' OR (v082_rev='stored-import-evaluator-v38' AND v082_rules ? 'S-07')) AND src->>'source'='LIGHTHOUSE_REPORT' THEN
   data:=s6an_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF v078_active AND src->>'source'='CRAWLSEO' THEN
   data:=s6am_crawlseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF f09_active AND src->>'source'='OPENSEO' THEN
   data:=s6al_openseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF (ai_active OR f09_active) AND src->>'source'='GSC_PAGE_CSV' THEN
   data:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND src->>'source'='SERP_ADVANCED_CORPUS_OWNER' THEN
   data:=s6ag_corpus_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF s6aa_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v23' AND src->>'source'='CANONRY_AGENT_JOURNEY_OWNER' THEN
   data:=s6z_canonry_agent_journey_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF (s6z_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v22' OR s6af_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28')) AND src->>'source'='ELMO_AUDIT_MANIFEST_OWNER' THEN
   data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6y_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v21' AND src->>'source'='HAR_VIDEO_RESPONSE_OWNER' THEN
   data:=s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6x_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v20' AND src->>'source'='ELMO_ARTICLE_PASSAGES_OWNER' THEN
   data:=s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6w_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v19' AND src->>'source'='ELMO_AGENT_READINESS_OWNER' THEN
   data:=s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6v_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v18' AND src->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
   data:=s6t_canonry_traffic_events_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6t_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v17' AND src->>'source'='HAR_IMAGE_RESPONSE_OWNER' THEN
   data:=s6s_har_image_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6s_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v16' AND src->>'source'='LIGHTHOUSE_DELIVERY_OWNER' THEN
   data:=s6r_lighthouse_delivery_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF (feature_active OR s6r_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15')) AND src->>'source'='SERP_ADVANCED_OWNER' THEN
   data:=CASE WHEN p.evaluator_revision='stored-import-evaluator-v41' THEN v084_serp_data ELSE s6p_serp_advanced_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false) END;
  ELSIF s6p_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v13' AND src->>'source'='CANONRY' THEN
   data:=s6o_canonry_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF src->>'source'='BROWSER_COMPARISON_REPORT' THEN
   data:=s6m_browser_comparison_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6m_prior_revision(p)='stored-import-evaluator-v10' AND src->>'source'='ELMO' THEN
   data:=s6l_elmo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF src->>'source' IN ('LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','GSC_QUERY_PAGE_DAY_CSV') THEN
   data:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSE
   data:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true);
  END IF;
  IF data->'source' IS DISTINCT FROM src OR (feature_active AND src->>'source'='SERP_ADVANCED_OWNER' AND (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C") OR (s6p_browser_revision(v078_rev,v078_rules)='stored-import-evaluator-v12' AND src->>'source'='BROWSER_COMPARISON_REPORT' AND src#>>'{receipt,expectedOriginSha256}'='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END LOOP;
 IF v082_rev='stored-import-evaluator-v38' THEN PERFORM s6ao_n09_policy(p.n09_policy,v080_joint,v080_serp);END IF;
 IF p.plan_hash IS DISTINCT FROM s6m_plan_digest(p) THEN RAISE EXCEPTION 'S6m frozen plan digest';END IF;
 RETURN true;
EXCEPTION WHEN lock_not_available THEN
 IF p.evaluator_revision IN ('stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') THEN RAISE;END IF;
 RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_RESULT';
 WHEN OTHERS THEN
 IF SQLERRM IN ('INVALID_STORED_SOURCE','SOURCE_IMPORT_UNAVAILABLE','INVALID_N09_POLICY') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_RESULT';
END $$;


CREATE OR REPLACE FUNCTION s6_run_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;DECLARE src jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE v083_data jsonb;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 SELECT * INTO p FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(NEW.workspace_id,NEW.project_id,NEW.plan_id);
 IF NOT FOUND OR s6l_prior_revision(p) NOT IN ('stored-import-evaluator-v1','stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9') OR NEW.created_by<>p.created_by OR NEW.plan_hash<>p.plan_hash OR p.expires_at<=clock_timestamp() OR p.config_version_id IS DISTINCT FROM (SELECT current_config_id FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id)) THEN RAISE EXCEPTION 'S6 stale/unapproved plan';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  IF v083_rules<>'[]'::jsonb AND NOT s6ar_prior_selections_allowed(v083_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6ar invalid retained prior selection';END IF;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;

 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  IF v084_rules<>'[]'::jsonb AND NOT s6as_prior_selections_allowed(v084_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(v084_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6as invalid retained prior selection';END IF;

  FOR src IN SELECT j FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER' LOOP
   v083_data:=s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true);
   IF (v083_data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END LOOP;
 END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' AND v084_rules='[]'::jsonb THEN
  PERFORM s6m_plan_proof(p);
  NEW.created_at:=clock_timestamp();NEW.finished_at:=NEW.created_at;NEW.creation_txid:=pg_current_xact_id();
  NEW.request_sha256:=encode(sha256(convert_to(jsonb_build_object('planId',p.id,'planHash',p.plan_hash)::text,'UTF8')),'hex');RETURN NEW;
 END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  FOR src IN SELECT j FROM jsonb_array_elements(p.sources) j WHERE j->>'source' IN ('GSC_PAGE_CSV','OPENSEO') LOOP
   IF src->>'source'='GSC_PAGE_CSV' THEN v083_data:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true);
   ELSE v083_data:=s6al_openseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true);END IF;
   IF (v083_data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  END LOOP;
  IF v083_rules='[]'::jsonb THEN
   PERFORM s6m_plan_proof(p);
   NEW.created_at:=clock_timestamp();NEW.finished_at:=NEW.created_at;NEW.creation_txid:=pg_current_xact_id();
   NEW.request_sha256:=encode(sha256(convert_to(jsonb_build_object('planId',p.id,'planHash',p.plan_hash)::text,'UTF8')),'hex');RETURN NEW;
  END IF;
 END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  SELECT j INTO src FROM jsonb_array_elements(v083_sources) j WHERE j->>'source'='HAR_HTTP_COMPARISON_OWNER';
  IF FOUND AND (s6aq_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END IF;
 IF v082_rev='stored-import-evaluator-v36' AND v082_rules='["S-17"]'::jsonb THEN
  src:=v082_sources->0;
  IF (s6am_crawlseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  PERFORM s6m_plan_proof(p);
  NEW.created_at:=clock_timestamp();NEW.finished_at:=NEW.created_at;NEW.creation_txid:=pg_current_xact_id();
  NEW.request_sha256:=encode(sha256(convert_to(jsonb_build_object('planId',p.id,'planHash',p.plan_hash)::text,'UTF8')),'hex');RETURN NEW;
 END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') OR v078_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR s6m_prior_revision(p)='stored-import-evaluator-v10' OR s6l_prior_revision(p) IN ('stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9') THEN
  FOR src IN SELECT j FROM jsonb_array_elements(v082_sources) j LOOP
   IF (v084_rev='stored-import-evaluator-v40' AND src->>'source' IN ('GSC_PAGE_CSV','OPENSEO')) OR (p.evaluator_revision='stored-import-evaluator-v41' AND src->>'source'='SERP_ADVANCED_OWNER') THEN
    -- Exact same strict original binding was verified above within this raw run guard.
    NULL;
   ELSIF v082_rev='stored-import-evaluator-v38' AND src->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN
    IF (s6ao_joint_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF v082_rev='stored-import-evaluator-v38' AND src->>'source'='SERP_ADVANCED_OWNER' THEN
    IF (s6ao_serp_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF (v082_rev='stored-import-evaluator-v37' OR (v082_rev='stored-import-evaluator-v38' AND v082_rules ? 'S-07')) AND src->>'source'='LIGHTHOUSE_REPORT' THEN
    IF (s6an_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF (v082_rev='stored-import-evaluator-v36' OR (v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND v082_rules ? 'S-17')) AND src->>'source'='CRAWLSEO' THEN
    IF (s6am_crawlseo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND (src->>'source' IN ('GSC_PAGE_CSV','SERP_ADVANCED_OWNER') OR (v078_rev='stored-import-evaluator-v35' AND src->>'source'='OPENSEO')) THEN
    -- Lock/current config checked above; the mandatory independent full plan proof below
    -- verifies these same immutable originals once before any child insert.
    IF p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR src->>'configVersionId' IS DISTINCT FROM p.config_version_id::text OR (src->>'source'='GSC_PAGE_CSV' AND NOT ((v078_rev='stored-import-evaluator-v34' AND v078_rules ? 'S-06') OR (v078_rev='stored-import-evaluator-v35' AND v078_rules ? 'F-09'))) OR (src->>'source'='SERP_ADVANCED_OWNER' AND NOT v078_rules ?| ARRAY['N-04','N-44','N-45','N-46','S-12']) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF src->>'source'='SERP_ADVANCED_CORPUS_OWNER' THEN
    -- The lock/current config checks above and mandatory full s6m_plan_proof below
    -- bind this same immutable plan. No repeated original proof in this loop.
    IF NOT ((v078_rev='stored-import-evaluator-v30' AND v078_rules ? 'N-03') OR (v078_rev='stored-import-evaluator-v31' AND v078_rules ? 'N-14') OR (v078_rev='stored-import-evaluator-v32' AND v078_rules ? 'N-15') OR (v078_rev IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ?| ARRAY['N-03','N-14','N-15'])) OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR src->>'configVersionId' IS DISTINCT FROM p.config_version_id::text THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6aa_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v23' AND src->>'source'='CANONRY_AGENT_JOURNEY_OWNER' THEN
     IF s6z_canonry_agent_journey_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF (s6z_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v22' OR s6af_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28')) AND src->>'source'='ELMO_AUDIT_MANIFEST_OWNER' THEN
    IF s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6y_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v21' AND src->>'source'='HAR_VIDEO_RESPONSE_OWNER' THEN
    IF s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6x_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v20' AND src->>'source'='ELMO_ARTICLE_PASSAGES_OWNER' THEN
    IF s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6w_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v19' AND src->>'source'='ELMO_AGENT_READINESS_OWNER' THEN
    IF s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6v_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v18' AND src->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
    IF s6t_canonry_traffic_events_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6t_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v17' AND src->>'source'='HAR_IMAGE_RESPONSE_OWNER' THEN
    IF s6s_har_image_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6s_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v16' AND src->>'source'='LIGHTHOUSE_DELIVERY_OWNER' THEN
    IF s6r_lighthouse_delivery_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF ((v078_rev='stored-import-evaluator-v33' OR (v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-04')) OR s6r_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15')) AND src->>'source'='SERP_ADVANCED_OWNER' THEN
    IF s6p_serp_advanced_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6p_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v13' AND src->>'source'='CANONRY' THEN
    IF s6o_canonry_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6p_browser_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') AND src->>'source'='BROWSER_COMPARISON_REPORT' THEN
    IF s6m_browser_comparison_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6m_prior_revision(p)='stored-import-evaluator-v10' AND src->>'source'='ELMO' THEN
    IF s6l_elmo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF src->>'source'='GA4_AI_REFERRAL_CSV' THEN
    IF s6l_prior_revision(p)<>'stored-import-evaluator-v9' OR s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF src->>'source'='LIGHTHOUSE_REPORT' THEN
    IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true,true,true)='stored-import-evaluator-v8')) OR s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6j immutable Lighthouse source mismatch';END IF;
   ELSIF src->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN
    IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),false,true,true)='stored-import-evaluator-v7')) OR s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6i immutable joint source mismatch';END IF;
   ELSIF s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6e immutable source mismatch';END IF;
  END LOOP;
 END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR v082_rev='stored-import-evaluator-v38' OR v078_rev IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37') THEN PERFORM s6m_plan_proof(p);END IF;
 NEW.created_at:=clock_timestamp();NEW.finished_at:=NEW.created_at;NEW.creation_txid:=pg_current_xact_id();
 NEW.request_sha256:=encode(sha256(convert_to(jsonb_build_object('planId',p.id,'planHash',p.plan_hash)::text,'UTF8')),'hex');RETURN NEW;
END $$;


CREATE OR REPLACE FUNCTION s6_evidence_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;DECLARE s jsonb;DECLARE paired_page jsonb;DECLARE paired_open jsonb;DECLARE page_src jsonb;DECLARE open_src jsonb;DECLARE payload jsonb;DECLARE arr jsonb;DECLARE joint_row jsonb;DECLARE audit_row jsonb;DECLARE audit_order int;DECLARE original_ordinal int;DECLARE v34_host_ordinal_allowed boolean;DECLARE v34_ordinal_allowed boolean;DECLARE v34_feature_count int;DECLARE v34_member jsonb;DECLARE v34_observed timestamptz;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE h_data jsonb;h_pair jsonb;
BEGIN
 p:=s6_child_plan(NEW.workspace_id,NEW.project_id,NEW.run_id);
 SELECT j INTO s FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id;
 IF NOT FOUND OR NEW.normalized_sha256<>s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6 unbound evidence';END IF;
 IF NEW.kind='SERP_N08_ORGANIC_ROW' THEN
  IF p.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v41' OR NOT p.rule_ids ? 'N-08' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 500 OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6as invalid candidate evidence revision';END IF;
  payload:=s6as_expected(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id AND j->>'kind'=NEW.kind AND (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6as invalid candidate ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.kind IN ('GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW') THEN
  IF p.evaluator_revision NOT IN ('stored-import-evaluator-v40','stored-import-evaluator-v41') OR NOT p.rule_ids ? 'N-12'
   OR (NEW.kind='GSC_N12_PAGE_ROW' AND NEW.source IS DISTINCT FROM 'GSC_PAGE_CSV') OR (NEW.kind='OPENSEO_N12_PAGE_ROW' AND NEW.source IS DISTINCT FROM 'OPENSEO')
   OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND (CASE WHEN NEW.kind='GSC_N12_PAGE_ROW' THEN 1000 ELSE 500 END) OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6ar invalid pair evidence revision';END IF;
  SELECT j INTO page_src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_PAGE_CSV';
  SELECT j INTO open_src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='OPENSEO';
  IF page_src IS NULL OR open_src IS NULL THEN RAISE EXCEPTION 'S6ar pair requires both originals';END IF;
  paired_page:=s6ar_bound_page(p);paired_open:=s6ar_bound_openseo(p);
  payload:=s6ar_pair_rows(paired_page,paired_open,(page_src->>'importedAt')::timestamptz,(open_src->>'importedAt')::timestamptz,p.created_at,p.max_age_days,NEW.kind,NEW.ordinal);
  IF (payload->>'matched')::int IS DISTINCT FROM 2 OR jsonb_array_length(payload->'rows') IS DISTINCT FROM 1 THEN RAISE EXCEPTION 'S6ar invalid retained pair ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='HAR_HTTP_COMPARISON_OWNER' OR NEW.kind='HAR_HTTP_COMPARISON_PAIR' THEN
  IF p.evaluator_revision NOT IN ('stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR NEW.source IS DISTINCT FROM 'HAR_HTTP_COMPARISON_OWNER' OR NEW.kind IS DISTINCT FROM 'HAR_HTTP_COMPARISON_PAIR' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 50 OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6aq invalid pair evidence revision';END IF;
  h_data:=s6aq_bound_source(p,NEW.run_id);h_pair:=h_data#>'{receipt,pairs}'->(NEW.ordinal-1);
  IF h_data IS NULL OR h_data#>>'{source,freshness}' IS DISTINCT FROM 'FRESH' OR h_data#>>'{source,importId}' IS DISTINCT FROM NEW.import_id::text OR h_pair IS NULL OR h_pair->'observation' IS NULL OR h_pair->'observation'='null'::jsonb OR NOT ((h_pair->>'family'='CONDITIONAL_GET' AND p.rule_ids ? 'M-24') OR (h_pair->>'family'='LOWERCASE_REDIRECT' AND p.rule_ids ? 'M-X3')) THEN RAISE EXCEPTION 'S6aq invalid retained pair ordinal';END IF;
  RETURN NEW;
 END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v40','stored-import-evaluator-v41') AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v083_sources) j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id) THEN RAISE EXCEPTION 'S6ar evidence not admitted to prior projection';END IF;
 IF NEW.kind IN ('N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q') THEN
  IF v082_rev IS DISTINCT FROM 'stored-import-evaluator-v38' OR NOT v082_rules ? 'N-09' THEN RAISE EXCEPTION 'S6ao invalid pair evidence revision';END IF;
  DECLARE js jsonb;ss jsonb;joint_receipt jsonb;serp_receipt jsonb;seed jsonb;allowed boolean;
  BEGIN
   -- Actual same-creation p is returned by s6_child_plan. Run guard has
   -- independently re-verified BOTH full original acquisition graphs, frozen
   -- snapshots and policy. Leaf loads exact immutable scoped receipts without
   -- rebuilding their metadata/digests on every ordinal; COMMIT/read still
   -- re-prove the full originals and complete expected-set independently.
   SELECT j INTO js FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV';
   SELECT j INTO ss FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
   IF js IS NULL OR ss IS NULL OR p.n09_policy IS NULL OR js->>'freshness' IS DISTINCT FROM 'FRESH' OR ss->>'freshness' IS DISTINCT FROM 'FRESH' THEN RAISE EXCEPTION 'S6ao invalid retained source eligibility';END IF;
   PERFORM s6ao_n09_policy(p.n09_policy,js,ss);
   SELECT CASE WHEN v083_rev='stored-import-evaluator-v39' THEN pr.receipt #> ARRAY[]::text[] ELSE pr.receipt END INTO joint_receipt FROM s3_gsc_joint_import im JOIN s3_gsc_joint_preview pr ON (pr.workspace_id,pr.project_id,pr.id)=(im.workspace_id,im.project_id,im.preview_id)
    WHERE (im.workspace_id,im.project_id,im.id,pr.config_version_id,pr.catalog_version)=(p.workspace_id,p.project_id,(js->>'importId')::uuid,p.config_version_id,p.catalog_version)
     AND im.confirm_owner_upload AND im.created_by=pr.created_by AND im.created_at<=p.created_at
     AND im.preview_hash=pr.preview_hash AND pr.preview_hash=js->>'normalizedSha256' AND pr.preview_hash=pr.receipt->>'normalizedSha256';
   SELECT CASE WHEN v083_rev='stored-import-evaluator-v39' THEN pr.receipt #> ARRAY[]::text[] ELSE pr.receipt END INTO serp_receipt FROM s3o_serp_advanced_import im JOIN s3o_serp_advanced_preview pr ON (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)=(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by)
    WHERE (im.workspace_id,im.project_id,im.id,im.config_version_id,im.catalog_version)=(p.workspace_id,p.project_id,(ss->>'importId')::uuid,p.config_version_id,p.catalog_version)
     AND im.status='COMMITTED' AND im.confirm_import AND im.created_at<=p.created_at
     AND pr.already_held_native_report AND pr.authorized_project_scope AND pr.no_personal_secrets_or_restricted_data AND pr.acknowledge_unverified_and_no_coverage
     AND pr.receipt->>'normalizedSha256'=ss->>'normalizedSha256';
   IF joint_receipt IS NULL OR serp_receipt IS NULL OR serp_receipt->>'spellState' IS DISTINCT FROM 'NONE_REPORTED' OR serp_receipt->>'nativeItemsState' IS DISTINCT FROM 'ARRAY_RETAINED' THEN RAISE EXCEPTION 'S6ao invalid retained source eligibility';END IF;
   -- Full independent V034 proof verified contiguous row ordinals; check the
   -- exact row ordinal again when reading by its zero-based JSON array index.
   seed:=joint_receipt->'rows'->((p.n09_policy->>'seedRowOrdinal')::int-1);
   IF seed IS NULL OR seed->'ordinal' IS DISTINCT FROM p.n09_policy->'seedRowOrdinal' OR coalesce((seed->>'impressions')::bigint,0)<=0 OR seed->'querySha256' IS DISTINCT FROM serp_receipt->'querySha256' OR (seed->>'date')::date IS DISTINCT FROM ((serp_receipt->>'observedAt')::timestamptz AT TIME ZONE 'America/Los_Angeles')::date THEN RAISE EXCEPTION 'S6ao invalid retained seed';END IF;
   -- Independent V045 proof checked all retained original item/child shapes,
   -- ordered unique numeric ordinals and typed array counts. V046 emits one
   -- BLOCK per item, a QUESTION per PAA child, and a REFERENCE per AIO top/
   -- direct-element reference (not an AIO element or expanded PAA answer).
   -- The preceding width plus BLOCK and child ROW_NUMBER is precisely its
   -- original flattened question ordinal, including sparse native ordinals.
   -- The complete historical/commit proof still uses original s6p_serp_rows
   -- in s6ao_pair_rows; this compact leaf requires only the exact prefix.
   WITH native_items AS MATERIALIZED(
    SELECT (j->>'itemOrdinal')::int AS item_n,j->>'type' AS typ,j->'details' AS d FROM jsonb_array_elements(serp_receipt->'items') j),
   item_offsets AS MATERIALIZED(
    SELECT item_n,typ,d,coalesce(sum(1+CASE typ
      WHEN 'PEOPLE_ALSO_ASK' THEN jsonb_array_length(d->'questions')
      WHEN 'AI_OVERVIEW' THEN jsonb_array_length(d->'references')+coalesce((SELECT sum(jsonb_array_length(el->'references')) FROM jsonb_array_elements(d->'elements') el),0)
      ELSE 0 END) OVER (ORDER BY item_n ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING),0) AS preceding_width
    FROM native_items),
   native_questions AS MATERIALIZED(
    SELECT (preceding_width+1+row_number() OVER(PARTITION BY item_n ORDER BY (qq->>'questionOrdinal')::int))::int AS flat_ordinal,qq->>'questionSha256' AS hash
    FROM item_offsets CROSS JOIN LATERAL jsonb_array_elements(CASE typ WHEN 'PEOPLE_ALSO_ASK' THEN d->'questions' ELSE '[]'::jsonb END) qq),
   q AS MATERIALIZED(SELECT DISTINCT ON (hash COLLATE "C") flat_ordinal,hash FROM native_questions ORDER BY hash COLLATE "C",flat_ordinal),
   candidates AS MATERIALIZED(
    SELECT q.flat_ordinal,g AS gsc FROM q JOIN jsonb_array_elements(joint_receipt->'rows') g ON q.hash=(g->>'querySha256')),
   retained AS MATERIALIZED(
    SELECT flat_ordinal,gsc FROM candidates
    WHERE gsc->'date'=seed->'date' AND gsc->'urlSha256'=seed->'urlSha256' AND (gsc->>'impressions')::bigint>0 AND gsc->'country'=p.n09_policy->'country' AND gsc->'device'=p.n09_policy->'device' ORDER BY flat_ordinal LIMIT 49)
   SELECT EXISTS(SELECT 1 FROM retained WHERE CASE NEW.kind WHEN 'N09_GSC_SEED' THEN NEW.source='GSC_QUERY_PAGE_DAY_CSV' AND NEW.ordinal=(p.n09_policy->>'seedRowOrdinal')::int WHEN 'N09_GSC_QUERY' THEN NEW.source='GSC_QUERY_PAGE_DAY_CSV' AND (gsc->>'ordinal')::int=NEW.ordinal WHEN 'N09_SERP_Q' THEN NEW.source='SERP_ADVANCED_OWNER' AND flat_ordinal=NEW.ordinal ELSE false END) INTO allowed;
   IF NOT allowed THEN RAISE EXCEPTION 'S6ao invalid retained original ordinal';END IF;
  END;
  RETURN NEW;
 END IF;
 IF NEW.kind='LIGHTHOUSE_REPORT_META' THEN
  IF v082_rev NOT IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') OR NOT v082_rules ? 'S-07' OR NEW.source IS DISTINCT FROM 'LIGHTHOUSE_REPORT' OR NEW.ordinal IS NOT NULL THEN RAISE EXCEPTION 'S6an invalid report metadata evidence';END IF;
  payload:=s6an_expected(p);
  IF payload->>'verdict' IS DISTINCT FROM 'PARTIAL' THEN RAISE EXCEPTION 'S6an no qualifying report metadata';END IF;
  RETURN NEW;
 END IF;
 IF NEW.kind='CRAWLSEO_COMPLETION' THEN
  IF v082_rev NOT IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') OR NOT v082_rules ? 'S-17' OR NEW.source IS DISTINCT FROM 'CRAWLSEO' OR NEW.ordinal IS NOT NULL OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6am invalid completion physical evidence';END IF;
  payload:=s6am_bound_crawlseo(p);
  IF payload IS NULL OR s->>'freshness' IS DISTINCT FROM 'FRESH' THEN RAISE EXCEPTION 'S6am no qualifying completion physical evidence';END IF;
  RETURN NEW;
 END IF;
 IF v082_rev='stored-import-evaluator-v36' AND v082_rules='["S-17"]'::jsonb THEN RAISE EXCEPTION 'S6am pure completion evidence only';END IF;
 -- Exact same-creation V8 leaf; prior admission and full immutable source proof in run guard.
 IF v082_rev='stored-import-evaluator-v37' AND NEW.source='LIGHTHOUSE_REPORT' AND v082_rules ?| ARRAY['M-13','M-14','M-17','S-04'] AND jsonb_array_length(v082_rules-ARRAY['S-07','M-13','M-14','M-17','S-04'])=0 AND jsonb_array_length(v082_sources)=1 THEN
  IF s->>'freshness'<>'FRESH' OR NEW.ordinal IS NULL THEN RAISE EXCEPTION 'S6j invalid Lighthouse evidence';END IF;
  -- Same-transaction run guard has revalidated the complete receipt and digest.
  SELECT pr.receipt INTO payload
   FROM s3_lighthouse_report_import imp JOIN s3_lighthouse_report_preview pr ON (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.raw_file_sha256)=(imp.workspace_id,imp.project_id,imp.preview_id,imp.config_version_id,imp.raw_file_sha256)
   WHERE (imp.workspace_id,imp.project_id,imp.id,imp.config_version_id)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id)
    AND imp.confirm_owner_upload AND pr.confirm_existing_owner_report AND imp.created_by=pr.created_by
    AND imp.preview_hash=pr.preview_hash AND imp.preview_hash=NEW.normalized_sha256 AND imp.created_at<=p.created_at;
  IF NOT FOUND THEN RAISE EXCEPTION 'S6j invalid Lighthouse evidence snapshot';END IF;
  IF NEW.kind='LIGHTHOUSE_RESOURCE' AND NEW.ordinal BETWEEN 1 AND 1500 THEN
   audit_order:=(NEW.ordinal-1)/500+1;original_ordinal:=(NEW.ordinal-1)%500+1;
   audit_row:=payload->'audits'->(audit_order-1);
   IF audit_row->>'state' IS DISTINCT FROM 'MEASURED' OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(audit_row->'items') j WHERE (j->>'ordinal')::int=original_ordinal AND (j->>'wastedBytes')::numeric>0) THEN RAISE EXCEPTION 'S6j invalid Lighthouse resource ordinal';END IF;
  ELSIF NEW.kind='LIGHTHOUSE_AUDIT' AND NEW.ordinal BETWEEN 1 AND 3 THEN
   IF payload->'audits'->(NEW.ordinal-1)->>'state' IS DISTINCT FROM 'MEASURED' THEN RAISE EXCEPTION 'S6j invalid Lighthouse audit ordinal';END IF;
  ELSE RAISE EXCEPTION 'S6j invalid Lighthouse evidence kind';END IF;
  RETURN NEW;
 END IF;
 IF v082_rev='stored-import-evaluator-v38' AND v082_rules ?& ARRAY['N-01','S-07','S-17','F-09'] AND jsonb_array_length(v082_rules-ARRAY['N-09','N-01','F-09','S-06','N-04','N-03','N-14','N-15','S-17','S-07'])=0 THEN
  -- Same creation only: actual p and creation_txid above. Exact closed N01
  -- family was admitted by run guard. J cannot survive Q, S can survive
  -- iff N04 is selected, then V37 drops LH and V36 drops C. The actual
  -- original order is retained. All historical/direct proofs run Q in full.
  v078_rules:=v082_rules-ARRAY['N-09','S-07','S-17'];
  SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO v078_sources
   FROM jsonb_array_elements(v082_sources) WITH ORDINALITY t(j,ord)
   WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','CRAWLSEO')
     AND (j->>'source'<>'SERP_ADVANCED_OWNER' OR v082_rules ? 'N-04');
  v078_rev:='stored-import-evaluator-v35';
 ELSIF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(p) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND (jsonb_array_length(v078_rules)=0 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id)) THEN RAISE EXCEPTION 'S6ao evidence not admitted to prior projection';END IF;
 IF v082_rev='stored-import-evaluator-v37' AND NEW.kind NOT IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW','GSC_AI_PAGE_ROW','SERP_FEATURE_BLOCK','SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS') THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
  IF jsonb_array_length(v078_rules)=0 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id) THEN RAISE EXCEPTION 'S6an evidence not admitted to prior projection';END IF;
 END IF;
 -- The outer projection can drop only CRAWLSEO. Avoid repeating its pure
 -- nested selector for typed leaves (full proof already ran in run guard).
 IF v082_rev='stored-import-evaluator-v36' AND NEW.source IN ('CRAWLSEO','OPENSEO','GSC_PAGE_CSV','LIGHTHOUSE_REPORT','GSC_QUERY_PAGE_DAY_CSV','CANONRY_GRAPH') AND NEW.kind NOT IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW','GSC_AI_PAGE_ROW') THEN
  v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources);
  IF NEW.source='CRAWLSEO' AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CRAWLSEO') THEN RAISE EXCEPTION 'S6am CrawlSEO not admitted to prior evidence';END IF;
 END IF;
 IF NEW.kind IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW') THEN
  IF v078_rev IS DISTINCT FROM 'stored-import-evaluator-v35' OR NOT v078_rules ? 'F-09' OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' OR NEW.ordinal IS NULL OR (NEW.kind='GSC_F09_PAGE_ROW' AND (NEW.source IS DISTINCT FROM 'GSC_PAGE_CSV' OR NEW.ordinal NOT BETWEEN 1 AND 1000)) OR (NEW.kind='OPENSEO_F09_PAGE_ROW' AND (NEW.source IS DISTINCT FROM 'OPENSEO' OR NEW.ordinal NOT BETWEEN 1 AND 500)) THEN RAISE EXCEPTION 'S6al invalid paired physical evidence';END IF;
  SELECT j INTO page_src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
  SELECT j INTO open_src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='OPENSEO';
  IF page_src IS NULL OR open_src IS NULL THEN RAISE EXCEPTION 'S6al unbound paired physical evidence';END IF;
  -- s6_child_plan binds this exact immutable plan to the current creation transaction.
  paired_page:=s6ak_bound_page(p);paired_open:=s6al_bound_openseo(p);
  IF v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND v082_rules ?& ARRAY['N-01','F-09','S-07','S-17']
     AND jsonb_array_length(v082_rules-ARRAY['N-09','N-01','F-09','S-06','N-04','N-03','N-14','N-15','S-17','S-07'])=0 THEN
   -- Same creation only (the actual scoped plan/run was bound by s6_child_plan).
   -- The complete original PAGE and OpenSEO row, shape, chronology and digest
   -- proofs ran in s6_run_guard before this insert. Both compact helpers above
   -- re-bind these exact immutable receipts. Only the exact qualifying prefix
   -- membership is needed here; do not rebuild or revalidate typed witness rows
   -- per ordinal. The independent full s6al_pair_rows proof is unchanged.
   v34_ordinal_allowed:=false;
   DECLARE gm jsonb;om jsonb;m jsonb;target_g int;target_open int;target_hash text;target_count int;start_d date;end_d date;page_observed timestamptz;open_observed timestamptz;page_imported timestamptz;open_imported timestamptz;
   BEGIN
    IF paired_page IS NOT NULL AND paired_open IS NOT NULL THEN
     gm:=paired_page->'rows';om:=paired_open->'pages';m:=paired_page->'declared';
     page_imported:=(page_src->>'importedAt')::timestamptz;open_imported:=(open_src->>'importedAt')::timestamptz;
     IF page_imported IS NULL OR open_imported IS NULL OR NOT isfinite(page_imported) OR NOT isfinite(open_imported) OR page_imported>p.created_at OR open_imported>p.created_at
      OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 OR jsonb_typeof(gm) IS DISTINCT FROM 'array' OR jsonb_array_length(gm)>1000
      OR jsonb_typeof(om) IS DISTINCT FROM 'array' OR jsonb_array_length(om)>500 OR jsonb_typeof(m) IS DISTINCT FROM 'object' OR jsonb_typeof(paired_open->'metadata') IS DISTINCT FROM 'object' THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
     start_d:=(m->>'startDate')::date;end_d:=(m->>'endDate')::date;
     IF start_d IS NULL OR end_d IS NULL OR NOT isfinite(start_d) OR NOT isfinite(end_d) OR end_d<start_d OR end_d-start_d>=90 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
     page_observed:=((end_d+1)::timestamp AT TIME ZONE 'America/Los_Angeles');open_observed:=s3c_time(paired_open->'metadata','completedAt');
     IF paired_open#>>'{metadata,status}' IS DISTINCT FROM 'COMPLETED' OR open_observed>open_imported THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
     IF NEW.kind='GSC_F09_PAGE_ROW' AND NEW.ordinal<=jsonb_array_length(gm) THEN
      target_g:=NEW.ordinal;target_hash:=gm->(target_g-1)->>'urlSha256';
      IF gm->(target_g-1)->>'ordinal' IS DISTINCT FROM target_g::text OR NOT coalesce(s3f_sha(gm->(target_g-1)->'urlSha256'),false) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
      SELECT count(*)::int,min(ord)::int INTO target_count,target_open FROM jsonb_array_elements(om) WITH ORDINALITY t(j,ord) WHERE (j->>'urlSha256') COLLATE "C"=target_hash COLLATE "C";
      IF target_count<>1 THEN target_open:=NULL;END IF;
     ELSIF NEW.kind='OPENSEO_F09_PAGE_ROW' AND NEW.ordinal<=jsonb_array_length(om) THEN
      target_open:=NEW.ordinal;target_hash:=s3c_sha(om->(target_open-1),'urlSha256');
      SELECT count(*)::int,min(ord)::int INTO target_count,target_g FROM jsonb_array_elements(gm) WITH ORDINALITY t(j,ord) WHERE (j->>'urlSha256') COLLATE "C"=target_hash COLLATE "C";
      IF target_count>1 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
     END IF;
     IF target_g IS NOT NULL AND target_open IS NOT NULL AND m->>'scope'='OVERALL' AND m->>'searchType'='WEB' AND m->'ownerDeclaredFinal'='true'::jsonb AND m->>'timezone'='America/Los_Angeles' AND m->'confirmOnlyDeclaredFilters'='true'::jsonb
      AND page_observed<=page_imported AND page_observed<=p.created_at AND end_d<(p.created_at AT TIME ZONE 'America/Los_Angeles')::date AND page_observed>=p.created_at-make_interval(secs=>p.max_age_days*86400) AND open_observed>=p.created_at-make_interval(secs=>p.max_age_days*86400) THEN
      -- PAGE URL identities are globally unique (full original proof).
      -- Restrict only the hash partitions relevant to the positive PAGE
      -- prefix; group ALL OpenSEO rows within each of those partitions,
      -- including any failed/foreign duplicate. Exact first 50 original
      -- PAGE ordinals remains the same as the full paired-row projection.
      WITH gm_prefix AS MATERIALIZED(
       SELECT ord::int AS gsc_ord,(j->>'urlSha256') COLLATE "C" AS hash
       FROM jsonb_array_elements(gm) WITH ORDINALITY t(j,ord)
       WHERE ord<=target_g AND j->>'ordinal'=ord::text AND (j->>'impressions')::numeric BETWEEN 1 AND 9007199254740991 AND (j->>'position')::numeric BETWEEN 4 AND 20),
      open_roster AS MATERIALIZED(
       SELECT gp.hash,min(t.ord)::int AS open_ord
       FROM jsonb_array_elements(om) WITH ORDINALITY t(j,ord) JOIN gm_prefix gp ON gp.hash=(j->>'urlSha256') COLLATE "C"
       GROUP BY gp.hash HAVING count(*)=1 AND bool_and(j->'sameDomain'='true'::jsonb AND j->>'fetchClass'='OK' AND j->'statusCode'='200'::jsonb AND j->'indexable'='true'::jsonb)),
      prefix AS MATERIALIZED(
       SELECT gsc_ord,open_ord FROM gm_prefix JOIN open_roster USING(hash) ORDER BY gsc_ord LIMIT 50)
      SELECT EXISTS(SELECT 1 FROM prefix WHERE gsc_ord=target_g AND open_ord=target_open) INTO v34_ordinal_allowed;
     END IF;
    END IF;
   EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
    WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
   END;
   IF v34_ordinal_allowed IS NOT TRUE THEN RAISE EXCEPTION 'S6al invalid qualifying paired original ordinal';END IF;
  ELSE
   IF paired_page IS NULL OR paired_open IS NULL OR jsonb_array_length(s6al_pair_rows(paired_page,paired_open,(page_src->>'importedAt')::timestamptz,(open_src->>'importedAt')::timestamptz,p.created_at,p.max_age_days,NEW.kind,NEW.ordinal)->'rows')<>1 THEN RAISE EXCEPTION 'S6al invalid qualifying paired original ordinal';END IF;
  END IF;
  RETURN NEW;
 END IF;
 IF NEW.kind='GSC_AI_PAGE_ROW' THEN
  IF v078_rev NOT IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'S-06' OR NEW.source IS DISTINCT FROM 'GSC_PAGE_CSV' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6ak invalid AI PAGE evidence';END IF;
  payload:=s6ak_bound_page(p);
  IF payload IS NULL OR jsonb_array_length(s6ak_ai_page_rows(payload,(s->>'importedAt')::timestamptz,p.created_at,p.max_age_days,NEW.ordinal)->'rows')<>1 THEN RAISE EXCEPTION 'S6ak invalid original qualifying PAGE ordinal';END IF;
  RETURN NEW;
 END IF;
 IF v078_rev='stored-import-evaluator-v35' AND NEW.source='OPENSEO' AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(s6ak_residual_sources(v078_rev,v078_rules,v078_sources)) j WHERE j->>'source'='OPENSEO') THEN RAISE EXCEPTION 'S6al OpenSEO not admitted to prior evidence';END IF;
 IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND NEW.source='GSC_PAGE_CSV' AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(s6ak_residual_sources(v078_rev,v078_rules,v078_sources)) j WHERE j->>'source'='GSC_PAGE_CSV') THEN RAISE EXCEPTION 'S6ak PAGE not admitted to prior evidence';END IF;
 IF NEW.kind='SERP_FEATURE_BLOCK' THEN
  IF v078_rev NOT IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-04' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 500 OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6aj invalid feature block evidence';END IF;
  payload:=s6aj_bound_serp(p);
  IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN
   -- Same-creation full original V045 proof preceded this actual bound receipt.
   -- The physical leaf needs only exact original ordinal/type and eligibility,
   -- not the complete feature projection. Full expected-set proof is unchanged.
   BEGIN
    IF payload IS NULL THEN v34_ordinal_allowed:=false;
    ELSE
     v34_observed:=s3o_serp_advanced_observed_time(payload,'observedAt');
     IF v34_observed>p.created_at THEN RAISE EXCEPTION 'S6aj invalid observed time';END IF;
     IF payload->>'spellState'<>'NONE_REPORTED' OR v34_observed<p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400) THEN v34_ordinal_allowed:=false;
     ELSE
      SELECT count(*)::int,coalesce(bool_or(item->>'type' IN ('FEATURED_SNIPPET','PEOPLE_ALSO_ASK')),false)
      INTO v34_feature_count,v34_ordinal_allowed
      FROM jsonb_array_elements(payload->'items') AS feature_items(item) WHERE item->'itemOrdinal'=to_jsonb(NEW.ordinal);
      IF v34_feature_count>1 THEN RAISE EXCEPTION 'S6aj duplicate original ordinal';END IF;
      v34_ordinal_allowed:=v34_feature_count=1 AND v34_ordinal_allowed;
     END IF;
    END IF;
   EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
    WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
   END;
   IF payload IS NULL OR v34_ordinal_allowed IS NOT TRUE THEN RAISE EXCEPTION 'S6aj invalid original feature block ordinal or eligibility';END IF;
  ELSE
  IF payload IS NULL OR jsonb_array_length(s6aj_feature_blocks(payload,p.created_at,p.max_age_days,NEW.ordinal))<>1 THEN RAISE EXCEPTION 'S6aj invalid original feature block ordinal or eligibility';END IF;
  END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='SERP_ADVANCED_CORPUS_OWNER' OR NEW.kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS') THEN
  -- Same creation transaction bound by s6_child_plan; full original proof in s6_run_guard.
  IF NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6 unbound evidence';END IF;
  IF NEW.kind='SERP_CORPUS_MEMBER_RANKS' THEN
   IF v078_rev NOT IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-15' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_CORPUS_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 10 THEN RAISE EXCEPTION 'S6ai invalid corpus member rank evidence';END IF;
   payload:=s6ag_bound_corpus(p);
   IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN
    -- Exact original member ordinal, not a renumbered fresh-member roster.
    -- The same-creation full corpus proof established all ten rows and hashes
    -- for each eligible member; full expected-set member rank proof is unchanged.
    BEGIN
     v34_member:=payload->'members'->(NEW.ordinal-1);
     IF v34_member IS NULL THEN v34_ordinal_allowed:=false;
     ELSE
      v34_observed:=s3o_serp_advanced_observed_time(v34_member,'observedAt');
      IF v34_observed>p.created_at THEN RAISE EXCEPTION 'S6ai host chronology';END IF;
      v34_ordinal_allowed:=v34_member->'eligibleDepth10'='true'::jsonb AND v34_observed>=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400);
     END IF;
    EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
     WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
    END;
    IF payload IS NULL OR v34_ordinal_allowed IS NOT TRUE THEN RAISE EXCEPTION 'S6ai invalid corpus member rank ordinal or eligibility';END IF;
   ELSE
   IF payload IS NULL OR jsonb_array_length(s6ai_member_ranks(payload,p.created_at,p.max_age_days,NEW.ordinal))<>1 THEN RAISE EXCEPTION 'S6ai invalid corpus member rank ordinal or eligibility';END IF;
   END IF;
  ELSIF NEW.kind='SERP_CORPUS_HOST' THEN
   IF v078_rev NOT IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-14' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_CORPUS_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6ah invalid corpus host evidence';END IF;
   payload:=s6ag_bound_corpus(p);
   IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN
    -- The same-creation run guard independently proved this actual immutable corpus
    -- and every original V045 member. The bound leaf above rechecks exact plan,
    -- import, preview and frozen source snapshot. Derive only the requested host
    -- eligibility: the C-sorted distinct eligible roster includes stale members.
    -- The existing full s6ah_hosts(NULL) is still computed at result and independent
    -- deferred/history proof boundaries; older revisions retain the original leaf.
    BEGIN
     WITH member_freshness AS MATERIALIZED (
      SELECT member->'rows' AS member_rows,
       s3o_serp_advanced_observed_time(member,'observedAt')>=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400) AS fresh
      FROM jsonb_array_elements(payload->'members') AS members(member)
      WHERE member->'eligibleDepth10'='true'::jsonb
     ), eligible_rows AS (
      SELECT (row_value#>>'{url,hostSha256}') COLLATE "C" AS host_hash,mf.fresh
      FROM member_freshness mf CROSS JOIN LATERAL jsonb_array_elements(mf.member_rows) AS eligible_member_rows(row_value)
     ), roster AS (
      SELECT row_number() OVER(ORDER BY host_hash COLLATE "C") AS host_ordinal,bool_or(fresh) AS fresh
      FROM eligible_rows GROUP BY host_hash
     )
     SELECT EXISTS(SELECT 1 FROM roster WHERE host_ordinal=NEW.ordinal AND fresh) INTO v34_host_ordinal_allowed;
    EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
     WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
    END;
    IF payload IS NULL OR v34_host_ordinal_allowed IS NOT TRUE THEN RAISE EXCEPTION 'S6ah invalid corpus host ordinal or eligibility';END IF;
   ELSE
   IF payload IS NULL OR jsonb_array_length(s6ah_hosts(payload,p.created_at,p.max_age_days,NEW.ordinal))<>1 THEN RAISE EXCEPTION 'S6ah invalid corpus host ordinal or eligibility';END IF;
   END IF;
  ELSE
   IF v078_rev NOT IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') OR NOT v078_rules ? 'N-03' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_CORPUS_OWNER' OR NEW.kind IS DISTINCT FROM 'SERP_CORPUS_PAIR' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 45 THEN RAISE EXCEPTION 'S6ag invalid corpus evidence';END IF;
   payload:=s6ag_bound_corpus(p);
   IF payload IS NULL OR NEW.ordinal>((payload->>'coreCount')::int*((payload->>'coreCount')::int-1))/2 THEN RAISE EXCEPTION 'S6ag invalid corpus pair ordinal or eligibility';END IF;
   IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN
    -- The existing exact ordinal formula enumerates the original complete roster.
    -- Both members must be eligible and fresh, and share >=3 DISTINCT exact URL
    -- hashes. The physical leaf checks existence only; full pair witness groups
    -- remain independently derived by the original helper at every full boundary.
    BEGIN
     WITH pair_indexes AS (
      SELECT li,ri
      FROM generate_series(1,(payload->>'coreCount')::int-1) AS left_indexes(li)
      CROSS JOIN LATERAL generate_series(li+1,(payload->>'coreCount')::int) AS right_indexes(ri)
      WHERE ((li-1)*(2*(payload->>'coreCount')::int-li))/2+(ri-li)=NEW.ordinal
     ), pair_members AS MATERIALIZED (
      SELECT payload->'members'->(li-1) AS left_member,payload->'members'->(ri-1) AS right_member FROM pair_indexes
     )
     SELECT EXISTS(SELECT 1 FROM pair_members pm
      WHERE pm.left_member->'eligibleDepth10'='true'::jsonb AND pm.right_member->'eligibleDepth10'='true'::jsonb
       AND s3o_serp_advanced_observed_time(pm.left_member,'observedAt') BETWEEN p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400) AND p.created_at
       AND s3o_serp_advanced_observed_time(pm.right_member,'observedAt') BETWEEN p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400) AND p.created_at
       AND (SELECT count(*) FROM (
        SELECT (row_value#>>'{url,urlSha256}') COLLATE "C" FROM jsonb_array_elements(pm.left_member->'rows') AS left_rows(row_value)
        INTERSECT
        SELECT (row_value#>>'{url,urlSha256}') COLLATE "C" FROM jsonb_array_elements(pm.right_member->'rows') AS right_rows(row_value)
       ) common_urls)>=3
     ) INTO v34_ordinal_allowed;
    EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
     WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
    END;
    IF v34_ordinal_allowed IS NOT TRUE THEN RAISE EXCEPTION 'S6ag invalid corpus pair ordinal or eligibility';END IF;
   ELSE
   IF s6ag_pair(payload,p.created_at,p.max_age_days,NEW.ordinal) IS NULL THEN RAISE EXCEPTION 'S6ag invalid corpus pair ordinal or eligibility';END IF;
   END IF;
  END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='CANONRY_AGENT_JOURNEY_OWNER' THEN
  IF s6aa_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v23' OR NOT v078_rules ? 'S-02' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'CANONRY_AGENT_EVENT_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6z invalid journey evidence';END IF;
  payload:=s6z_expected(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6z invalid original journey ordinal or sequence eligibility';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v28' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ae invalid manifest evidence';END IF;
  payload:=s6ae_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ae invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v27' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ad invalid manifest evidence';END IF;
  payload:=s6ad_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ad invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v26' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ac invalid manifest evidence';END IF;
  payload:=s6ac_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ac invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v25' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ab invalid manifest evidence';END IF;
  payload:=s6ab_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ab invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v24' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6aa invalid manifest evidence';END IF;
  IF v078_rules ? 'S-01' THEN
   payload:=s6y_expected(p);
   IF EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RETURN NEW;END IF;
  END IF;
  payload:=s6aa_expected(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6aa invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' THEN
  IF s6z_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v22' OR NOT v078_rules ? 'S-01' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6y invalid manifest evidence';END IF;
  payload:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR (SELECT count(DISTINCT j->>'group') FROM jsonb_array_elements(payload#>'{receipt,checks}') j WHERE j->>'reportedStatus' IN ('pass','warn','fail'))<>3
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,checks}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6y invalid original check ordinal or eligibility';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='HAR_VIDEO_RESPONSE_OWNER' THEN
  IF s6y_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v21' OR NOT v078_rules ? 'M-68' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'HAR_VIDEO_RESPONSE_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 2000 THEN RAISE EXCEPTION 'S6x invalid video evidence';END IF;
  payload:=s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR NEW.ordinal=(payload#>>'{receipt,documentOrdinal}')::int OR NEW.ordinal>(payload#>>'{receipt,counts,nativeEntriesCount}')::int
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,rows}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6x invalid original retained video ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_ARTICLE_PASSAGES_OWNER' THEN
  IF s6x_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v20' OR NOT v078_rules ? 'F-06' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_ARTICLE_PASSAGE_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6w invalid article_passages evidence';END IF;
  payload:=s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR payload#>>'{receipt,reportedCheckStatus}' NOT IN ('warn','fail')
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,rows}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6w invalid original affected article_passages ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AGENT_READINESS_OWNER' THEN
  IF s6w_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v19' OR NOT v078_rules ? 'M-66' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AGENT_READINESS_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6v invalid readiness evidence';END IF;
  payload:=s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR payload#>>'{receipt,reportedCheckStatus}' NOT IN ('warn','fail')
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,rows}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6v invalid original affected readiness ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
  IF s6v_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v18' OR NOT v078_rules ? 'M-65' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'CANONRY_TRAFFIC_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 2000 THEN RAISE EXCEPTION 'S6t invalid traffic evidence';END IF;
  -- Same creation transaction run guard already revalidated the complete V052
  -- receipt/preview/import proof. The actual original retained ordinal is required.
  SELECT pr.receipt INTO payload FROM s3_canonry_traffic_events_import im JOIN s3_canonry_traffic_events_preview pr ON
   (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)=
   (im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by)
   WHERE (im.workspace_id,im.project_id,im.id,im.config_version_id,im.catalog_version)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id,p.catalog_version)
    AND im.status='COMMITTED' AND im.confirm_import AND pr.receipt->>'normalizedSha256'=NEW.normalized_sha256 AND im.created_at<=p.created_at;
  IF NOT FOUND OR NEW.ordinal>(payload#>>'{counts,nativeEventRowsCount}')::int
   OR s3r_canonry_traffic_events_native_time(payload,'windowStart') < p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400)
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'rows') j WHERE (j->>'ordinal')::int=NEW.ordinal AND j->>'verificationStatus'='verified' AND (j->>'status')::int BETWEEN 100 AND 599 AND (j->>'hits')::bigint>0 AND s3r_canonry_traffic_events_native_time(j,'tsHour')>=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400)) THEN RAISE EXCEPTION 'S6t invalid original retained traffic ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='HAR_IMAGE_RESPONSE_OWNER' THEN
  IF s6t_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v17' OR NOT v078_rules ? 'M-07' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'HAR_IMAGE_RESPONSE_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 2000 THEN RAISE EXCEPTION 'S6s invalid HAR evidence';END IF;
  -- Same creation transaction run guard already revalidated the complete V050
  -- receipt/preview/import proof. The actual original retained ordinal is required.
  SELECT pr.receipt INTO payload FROM s3_har_image_response_import im JOIN s3_har_image_response_preview pr ON
   (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)=
   (im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by)
   WHERE (im.workspace_id,im.project_id,im.id,im.config_version_id,im.catalog_version)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id,p.catalog_version)
    AND im.status='COMMITTED' AND im.confirm_import AND pr.receipt->>'normalizedSha256'=NEW.normalized_sha256 AND im.created_at<=p.created_at;
  IF NOT FOUND OR NEW.ordinal=(payload->>'documentOrdinal')::int OR NEW.ordinal>(payload#>>'{counts,nativeEntriesCount}')::int
   OR s3q_har_image_response_native_time(payload,'documentStartedAt') < p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400)
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'rows') j WHERE (j->>'ordinal')::int=NEW.ordinal AND (j->>'reportedStatus')::int IN (404,410) AND s3q_har_image_response_native_time(j,'startedAt')>=p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400)) THEN RAISE EXCEPTION 'S6s invalid original retained HAR ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='LIGHTHOUSE_DELIVERY_OWNER' THEN
  IF s6s_prior_outer_revision(v078_rev,v078_rules)<>'stored-import-evaluator-v16' OR NOT v078_rules ? 'M-X8' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'LIGHTHOUSE_DELIVERY_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 THEN RAISE EXCEPTION 'S6r invalid delivery evidence';END IF;
  -- Same creation transaction run guard already revalidated the complete V048
  -- receipt/preview/import proof. Check this original retained ordinal directly.
  SELECT pr.receipt INTO payload FROM s3_lighthouse_delivery_import im JOIN s3_lighthouse_delivery_preview pr ON
   (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.file_sha256,pr.native_file_sha256,pr.binding_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)=
   (im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by)
   WHERE (im.workspace_id,im.project_id,im.id,im.config_version_id,im.catalog_version)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id,p.catalog_version)
    AND im.status='COMMITTED' AND im.confirm_import AND pr.receipt->>'normalizedSha256'=NEW.normalized_sha256 AND im.created_at<=p.created_at;
  IF NOT FOUND THEN RAISE EXCEPTION 'S6r missing bound delivery receipt';END IF;
  audit_order:=CASE WHEN NEW.ordinal<=500 THEN 0 ELSE 1 END;
  original_ordinal:=NEW.ordinal-audit_order*500;
  audit_row:=payload->'audits'->audit_order;
  IF audit_row->>'state' IS DISTINCT FROM 'MEASURED' OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(audit_row->'items') j WHERE (j->>'ordinal')::int=original_ordinal AND (j->>'wastedBytes')::bigint>0) THEN RAISE EXCEPTION 'S6r invalid original retained delivery ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='SERP_ADVANCED_OWNER' THEN
  IF NOT ((s6r_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v14' AND v078_rules ?| ARRAY['N-44','N-45','N-46']) OR (s6r_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v15' AND v078_rules ? 'S-12')) OR s->>'freshness'<>'FRESH' OR NEW.kind<>'SERP_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 50000 THEN RAISE EXCEPTION 'S6p invalid SERP evidence';END IF;
  -- Original run guard revalidates full source; exact eligible flat refs/group/link union checked at result/deferred commit.
  RETURN NEW;
 END IF;
 IF NEW.source='BROWSER_COMPARISON_REPORT' THEN
  IF s6p_browser_revision(v078_rev,v078_rules) NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') OR NOT ((s6p_browser_revision(v078_rev,v078_rules)='stored-import-evaluator-v11' AND v078_rules ?| ARRAY['M-18','M-19','M-25']) OR (s6p_browser_revision(v078_rev,v078_rules)='stored-import-evaluator-v12' AND v078_rules ? 'M-23')) OR s->>'freshness'<>'FRESH' OR NEW.kind<>'BROWSER_PROFILE' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 200 THEN RAISE EXCEPTION 'S6m invalid browser evidence';END IF;
  -- Same creation transaction run guard independently verified the whole receipt and digest.
  SELECT pr.receipt INTO payload
   FROM s3n_browser_comparison_import im JOIN s3n_browser_comparison_preview pr ON
    (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.raw_file_sha256,pr.declaration_sha256,pr.run_sha256,pr.preview_hash,pr.created_by)=
    (im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.raw_file_sha256,im.declaration_sha256,im.run_sha256,im.preview_hash,im.created_by)
   WHERE (im.workspace_id,im.project_id,im.id,im.config_version_id,im.catalog_version)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id,p.catalog_version)
    AND im.status='COMMITTED' AND im.confirm_existing_report AND pr.receipt->>'normalizedSha256'=NEW.normalized_sha256 AND im.created_at<=p.created_at;
  IF NOT FOUND THEN RAISE EXCEPTION 'S6m missing bound browser receipt';END IF;
  audit_row:=payload->'groups'->((NEW.ordinal-1)/4)->'profiles'->((NEW.ordinal-1)%4);
  IF audit_row->>'state' IS DISTINCT FROM 'CAPTURED' OR (audit_row->>'profileOrdinal')::int IS DISTINCT FROM (NEW.ordinal-1)%4+1 OR (audit_row->>'capturedAt')::timestamptz < p.created_at-make_interval(secs=>least(p.max_age_days,30)*86400) THEN RAISE EXCEPTION 'S6m invalid retained browser profile';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='GA4_AI_REFERRAL_CSV' THEN
  IF s6l_prior_revision(p)<>'stored-import-evaluator-v9' OR NOT v078_rules ? 'M-V7' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'GA4_AI_REFERRAL_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 THEN RAISE EXCEPTION 'S6k invalid GA4 session-source evidence';END IF;
  -- Same-transaction run guard independently revalidated whole immutable receipt and envelope.
  SELECT pr.receipt INTO payload
   FROM s3_ga4_ai_referral_import imp JOIN s3_ga4_ai_referral_preview pr ON
    (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.catalog_version,pr.raw_file_sha256,pr.declaration_sha256,pr.preview_hash,pr.created_by)=
    (imp.workspace_id,imp.project_id,imp.preview_id,imp.config_version_id,imp.catalog_version,imp.raw_file_sha256,imp.declaration_sha256,imp.preview_hash,imp.created_by)
   WHERE (imp.workspace_id,imp.project_id,imp.id,imp.config_version_id)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id)
    AND imp.confirm_owner_upload AND imp.status='COMMITTED' AND pr.receipt->>'normalizedSha256'=NEW.normalized_sha256 AND imp.created_at<=p.created_at;
  IF NOT FOUND OR payload#>>ARRAY['rows',(NEW.ordinal-1)::text,'ordinal'] IS DISTINCT FROM NEW.ordinal::text
   OR payload#>>ARRAY['rows',(NEW.ordinal-1)::text,'classification'] IS DISTINCT FROM 'KNOWN_REFERRAL_PATH'
   OR payload#>>ARRAY['rows',(NEW.ordinal-1)::text,'sessionsState'] IS DISTINCT FROM 'POSITIVE'
   OR coalesce((payload#>>ARRAY['rows',(NEW.ordinal-1)::text,'reportedSessions'])::numeric,0)<=0
   OR (SELECT count(*) FROM jsonb_array_elements(payload->'rows') j WHERE j->>'classification'='KNOWN_REFERRAL_PATH' AND j->>'sessionsState'='POSITIVE' AND (j->>'ordinal')::int<=NEW.ordinal)>100
  THEN RAISE EXCEPTION 'S6k invalid retained GA4 session-source ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='LIGHTHOUSE_REPORT' THEN
  IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true,true,true)='stored-import-evaluator-v8')) OR s->>'freshness'<>'FRESH' OR NEW.ordinal IS NULL THEN RAISE EXCEPTION 'S6j invalid Lighthouse evidence';END IF;
  -- Same-transaction run guard has revalidated the complete receipt and digest.
  SELECT pr.receipt INTO payload
   FROM s3_lighthouse_report_import imp JOIN s3_lighthouse_report_preview pr ON (pr.workspace_id,pr.project_id,pr.id,pr.config_version_id,pr.raw_file_sha256)=(imp.workspace_id,imp.project_id,imp.preview_id,imp.config_version_id,imp.raw_file_sha256)
   WHERE (imp.workspace_id,imp.project_id,imp.id,imp.config_version_id)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id)
    AND imp.confirm_owner_upload AND pr.confirm_existing_owner_report AND imp.created_by=pr.created_by
    AND imp.preview_hash=pr.preview_hash AND imp.preview_hash=NEW.normalized_sha256 AND imp.created_at<=p.created_at;
  IF NOT FOUND THEN RAISE EXCEPTION 'S6j invalid Lighthouse evidence snapshot';END IF;
  IF NEW.kind='LIGHTHOUSE_RESOURCE' AND NEW.ordinal BETWEEN 1 AND 1500 THEN
   audit_order:=(NEW.ordinal-1)/500+1;original_ordinal:=(NEW.ordinal-1)%500+1;
   audit_row:=payload->'audits'->(audit_order-1);
   IF audit_row->>'state' IS DISTINCT FROM 'MEASURED' OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(audit_row->'items') j WHERE (j->>'ordinal')::int=original_ordinal AND (j->>'wastedBytes')::numeric>0) THEN RAISE EXCEPTION 'S6j invalid Lighthouse resource ordinal';END IF;
  ELSIF NEW.kind='LIGHTHOUSE_AUDIT' AND NEW.ordinal BETWEEN 1 AND 3 THEN
   IF payload->'audits'->(NEW.ordinal-1)->>'state' IS DISTINCT FROM 'MEASURED' THEN RAISE EXCEPTION 'S6j invalid Lighthouse audit ordinal';END IF;
  ELSE RAISE EXCEPTION 'S6j invalid Lighthouse evidence kind';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='GSC_QUERY_PAGE_DAY_CSV' THEN
  IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),false,true,true)='stored-import-evaluator-v7')) OR s->>'freshness'<>'FRESH' OR NEW.kind<>'QUERY_PAGE_DAY' OR NEW.ordinal IS NULL THEN RAISE EXCEPTION 'S6i invalid joint evidence';END IF;
  -- The run insertion in this same transaction independently verified the whole receipt/digest.
  -- Re-read only the exact immutable selected row here; result guard re-derives entire groups independently.
  SELECT pr.receipt->'rows'->(NEW.ordinal-1) INTO joint_row
   FROM s3_gsc_joint_import imp JOIN s3_gsc_joint_preview pr ON (pr.workspace_id,pr.project_id,pr.id)=(imp.workspace_id,imp.project_id,imp.preview_id)
   WHERE (imp.workspace_id,imp.project_id,imp.id,pr.config_version_id)=(NEW.workspace_id,NEW.project_id,NEW.import_id,p.config_version_id)
    AND imp.confirm_owner_upload AND imp.preview_hash=pr.preview_hash AND imp.preview_hash=NEW.normalized_sha256 AND imp.created_at<=p.created_at;
  IF NOT FOUND OR NEW.ordinal<1 OR (joint_row->>'ordinal')::int IS DISTINCT FROM NEW.ordinal OR coalesce((joint_row->>'impressions')::numeric,0)<=0
  THEN RAISE EXCEPTION 'S6i invalid joint evidence ordinal or snapshot';END IF;
  RETURN NEW;
 END IF;
 payload:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,NEW.source,NEW.import_id,p.created_at,p.max_age_days,false)->'receipt';
 IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' AND NEW.source='GSC_QUERY_CSV' AND NEW.kind='QUERY' THEN
  -- Same creation transaction run guard verified the entire receipt/digest; do not rehash per row.
  -- The exact N01 and prior N07 result proofs and physical union decide which ordinals may remain.
  IF s->>'freshness' IS DISTINCT FROM 'FRESH' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 THEN RAISE EXCEPTION 'S6af invalid query evidence';END IF;
  audit_row:=payload->'rows'->(NEW.ordinal-1);
  IF audit_row->>'ordinal' IS DISTINCT FROM NEW.ordinal::text OR NOT s3f_sha(audit_row->'querySha256') OR jsonb_typeof(audit_row->'impressions') IS DISTINCT FROM 'number' OR coalesce((audit_row->>'impressions')::numeric,0)<=0 THEN RAISE EXCEPTION 'S6af invalid query evidence';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='CANONRY_GRAPH' THEN
  IF s6h_legacy_revision(p)<>'stored-import-evaluator-v5' OR s->>'freshness'<>'FRESH' OR NEW.kind NOT IN ('PAGE','EDGE') THEN RAISE EXCEPTION 'S6e invalid graph evidence';END IF;
  arr:=CASE NEW.kind WHEN 'PAGE' THEN payload->'pages' ELSE payload->'edges' END;
 ELSIF NEW.source='GSC_PAGE_CSV' THEN
  IF s6h_legacy_revision(p) NOT IN ('stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') THEN RAISE EXCEPTION 'S6b manual evidence requires v2';END IF;
  IF NEW.kind='SUMMARY' AND NEW.ordinal IS NULL THEN RETURN NEW;
  ELSIF NEW.kind='PAGE' THEN arr:=payload->'rows';
  ELSE RAISE EXCEPTION 'S6b invalid manual evidence kind';END IF;
 ELSIF NEW.source IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV') THEN
  IF s6h_legacy_revision(p) NOT IN ('stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') THEN RAISE EXCEPTION 'S6c manual evidence requires v3';END IF;
  IF NEW.kind='SUMMARY' AND NEW.ordinal IS NULL THEN RETURN NEW;
  ELSIF (NEW.source='GSC_QUERY_CSV' AND NEW.kind='QUERY') OR (NEW.source IN ('GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV') AND NEW.kind='LANDING') THEN arr:=payload->'rows';
  ELSE RAISE EXCEPTION 'S6c invalid manual evidence kind';END IF;
 ELSIF NEW.kind='PAGE' THEN arr:=payload->'pages';ELSIF NEW.kind='ISSUE' THEN arr:=payload->'issues';ELSIF NEW.kind='SUMMARY' AND NEW.source='OPENSEO' THEN arr:=payload->'summary';
 ELSIF NEW.kind='CRAWL' AND NEW.source IN ('CRAWLSEO','CANONRY','OPENSEO') AND NEW.ordinal IS NULL THEN RETURN NEW;
 ELSIF NEW.kind='OBSERVATION' AND NEW.source='ELMO' AND jsonb_typeof(payload->'observation')='object' AND NEW.ordinal IS NULL THEN RETURN NEW;
 ELSIF NEW.kind='SUMMARY' AND NEW.ordinal IS NULL THEN RETURN NEW;
 ELSE RAISE EXCEPTION 'S6 unsupported evidence kind';END IF;
 IF NEW.ordinal IS NULL OR jsonb_typeof(arr) IS DISTINCT FROM 'array' OR NEW.ordinal>jsonb_array_length(arr) THEN RAISE EXCEPTION 'S6 invalid evidence ordinal';END IF;
 RETURN NEW;
END $$;


CREATE OR REPLACE FUNCTION s6_result_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;DECLARE ev jsonb;DECLARE n int;DECLARE e s6_stored_evidence%ROWTYPE;DECLARE src jsonb;DECLARE data jsonb;DECLARE row_data jsonb;DECLARE page_hashes text[]:='{}';DECLARE issue_hashes text[]:='{}';DECLARE witnessed boolean:=false;DECLARE manual_hashes text[]:='{}';DECLARE candidate_hashes text[]:='{}';DECLARE manual_present boolean:=false;DECLARE current_rows jsonb:='{}';DECLARE baseline_rows jsonb:='{}';DECLARE curr jsonb;DECLARE base jsonb;DECLARE k text;DECLARE lower_found boolean:=false;DECLARE query_present boolean:=false;DECLARE eligible_count int:=0;DECLARE lower_count int:=0;DECLARE kept_lower_count int:=0;DECLARE current_payload jsonb;DECLARE baseline_payload jsonb;DECLARE compatible boolean:=false;DECLARE expected jsonb;DECLARE actual_refs jsonb;DECLARE legacy_revision text;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
BEGIN
 p:=s6_child_plan(NEW.workspace_id,NEW.project_id,NEW.run_id);
 IF NEW.catalog_version<>p.catalog_version OR NOT p.rule_ids ? NEW.rule_id THEN RAISE EXCEPTION 'S6 rule not selected';END IF;
 IF NOT s1_fixture_code_list_valid(NEW.reason_codes,1,32,'^[A-Z0-9_]{1,64}$') OR NOT s1_fixture_code_list_valid(NEW.missing_sources,0,32,'^[A-Z0-9_.-]{1,64}$') OR jsonb_array_length(NEW.reason_codes)<1 OR jsonb_typeof(NEW.evidence_ids)<>'array' OR jsonb_array_length(NEW.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.evidence_ids))<>jsonb_array_length(NEW.evidence_ids) OR NEW.matched_evidence_count<>jsonb_array_length(NEW.evidence_ids)+NEW.omitted_evidence_count THEN RAISE EXCEPTION 'S6 invalid result shape';END IF;
 n:=jsonb_array_length(NEW.evidence_ids);
 IF p.evaluator_revision='stored-import-evaluator-v41' AND NEW.rule_id='N-08' THEN PERFORM s6as_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='SERP_N08_ORGANIC_ROW') THEN RAISE EXCEPTION 'S6as candidate evidence only for active N08';END IF;

 IF p.evaluator_revision IN ('stored-import-evaluator-v40','stored-import-evaluator-v41') AND NEW.rule_id='N-12' THEN PERFORM s6ar_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind IN ('GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW')) THEN RAISE EXCEPTION 'S6ar paired evidence only for active N12';END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND NEW.rule_id IN ('M-24','M-X3') THEN PERFORM s6aq_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='HAR_HTTP_COMPARISON_PAIR' OR row_ref.source='HAR_HTTP_COMPARISON_OWNER') THEN RAISE EXCEPTION 'S6aq evidence only for selected new rule';END IF;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(p);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND NEW.rule_id='N-09' THEN PERFORM s6ao_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind IN ('N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q')) THEN RAISE EXCEPTION 'S6ao evidence only for N09';END IF;
 IF v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND NEW.rule_id='S-07' THEN PERFORM s6an_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='LIGHTHOUSE_REPORT_META') THEN RAISE EXCEPTION 'S6an metadata evidence only for S07';END IF;
 IF v082_rev IN ('stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38') AND NEW.rule_id='S-17' THEN PERFORM s6am_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='CRAWLSEO_COMPLETION') THEN RAISE EXCEPTION 'S6am completion evidence only for active S17';END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(p);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(p);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(p);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(p);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 legacy_revision:=s6h_legacy_revision(p);
 IF v078_rev='stored-import-evaluator-v35' AND NEW.rule_id='F-09' THEN PERFORM s6al_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW')) THEN RAISE EXCEPTION 'S6al paired physical evidence only for active F09';END IF;
 IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND NEW.rule_id='S-06' THEN PERFORM s6ak_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='GSC_AI_PAGE_ROW') THEN RAISE EXCEPTION 'S6ak AI PAGE evidence only for active S-06';END IF;
 IF v078_rev IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND NEW.rule_id='N-04' THEN PERFORM s6aj_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='SERP_FEATURE_BLOCK') THEN RAISE EXCEPTION 'S6aj feature blocks only for active N-04';END IF;
 IF v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND NEW.rule_id='N-15' THEN PERFORM s6ai_rule_proof(p,NEW);RETURN NEW;END IF;
 IF v078_rev IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND NEW.rule_id='N-14' THEN PERFORM s6ah_rule_proof(p,NEW);RETURN NEW;END IF;
 IF v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND NEW.rule_id='N-03' THEN PERFORM s6ag_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='SERP_ADVANCED_CORPUS_OWNER' OR row_ref.kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS')) THEN
  IF v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN RAISE EXCEPTION 'S6ai corpus evidence only for selected N-03/N-14/N-15';ELSIF v078_rev='stored-import-evaluator-v31' THEN RAISE EXCEPTION 'S6ah corpus evidence only for selected N-03/N-14';ELSE RAISE EXCEPTION 'S6ag corpus evidence only for selected V30 N-03';END IF;
 END IF;
 IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' AND NEW.rule_id='N-01' THEN PERFORM s6af_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' AND NEW.rule_id<>'N-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='GSC_QUERY_CSV' AND row_ref.kind='QUERY') THEN RAISE EXCEPTION 'S6af unexpected query evidence in prior rule';END IF;
 IF s6aa_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v23' AND NEW.rule_id='S-02' THEN PERFORM s6z_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='CANONRY_AGENT_JOURNEY_OWNER') THEN RAISE EXCEPTION 'S6z journey evidence only for selected V23 S-02';END IF;
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v28' AND NEW.rule_id='N-26' THEN PERFORM s6ae_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ae_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v27' AND NEW.rule_id='M-63' THEN PERFORM s6ad_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ad_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v26' AND NEW.rule_id='M-56' THEN PERFORM s6ac_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ac_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v25' AND NEW.rule_id='N-10' THEN PERFORM s6ab_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ab_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v24' AND NEW.rule_id='M-70' THEN PERFORM s6aa_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6z_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v22' AND NEW.rule_id='S-01' THEN PERFORM s6y_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='ELMO_AUDIT_MANIFEST_OWNER') THEN RAISE EXCEPTION 'S6y manifest evidence only for selected V22 S-01';END IF;
 IF s6y_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v21' AND NEW.rule_id='M-68' THEN PERFORM s6x_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='HAR_VIDEO_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6x video evidence only for selected V21 M-68';END IF;
 IF s6x_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v20' AND NEW.rule_id='F-06' THEN PERFORM s6w_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='ELMO_ARTICLE_PASSAGES_OWNER') THEN RAISE EXCEPTION 'S6w article_passages evidence only for selected V20 F-06';END IF;
 IF s6w_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v19' AND NEW.rule_id='M-66' THEN PERFORM s6v_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='ELMO_AGENT_READINESS_OWNER') THEN RAISE EXCEPTION 'S6v readiness evidence only for selected V19 M-66';END IF;
 IF s6v_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v18' AND NEW.rule_id='M-65' THEN PERFORM s6t_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='CANONRY_TRAFFIC_EVENTS_OWNER') THEN RAISE EXCEPTION 'S6t traffic evidence only for selected V18 M-65';END IF;
 IF s6t_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v17' AND NEW.rule_id='M-07' THEN PERFORM s6s_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='HAR_IMAGE_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6s HAR evidence only for selected V17 M-07';END IF;
 IF s6s_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v16' AND NEW.rule_id='M-X8' THEN PERFORM s6r_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='LIGHTHOUSE_DELIVERY_OWNER') THEN RAISE EXCEPTION 'S6r delivery evidence only for selected V16 M-X8';END IF;
 IF s6r_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v15' AND NEW.rule_id='S-12' THEN PERFORM s6q_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6r_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') AND s6p_rule(NEW.rule_id) THEN PERFORM s6p_rule_proof(p,NEW);RETURN NEW;END IF;
 IF NEW.serp_witness_groups IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='SERP_ADVANCED_OWNER') THEN RAISE EXCEPTION 'S6p SERP witness only for selected V14 family';END IF;
 IF s6p_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v13' AND s6o_rule(NEW.rule_id) THEN PERFORM s6o_rule_proof(p,NEW);RETURN NEW;END IF;
 IF NEW.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6o Canonry groups require V13 selected family';END IF;
 IF s6p_browser_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') AND s6n_browser_rule(s6p_browser_revision(v078_rev,v078_rules),NEW.rule_id) THEN
  PERFORM s6m_rule_proof(p,NEW);
  RETURN NEW;
 END IF;
 IF NEW.browser_witness_groups IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='BROWSER_COMPARISON_REPORT') THEN RAISE EXCEPTION 'S6m browser witness only for selected V11 family';END IF;
 IF s6m_prior_revision(p)='stored-import-evaluator-v10' AND NEW.rule_id='F-17' THEN
  expected:=s6l_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>(expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n
   OR NEW.witness_groups IS NOT NULL OR NEW.joint_witness_groups IS NOT NULL
   THEN RAISE EXCEPTION 'S6l exact retained Elmo same-response witness required';END IF;
  RETURN NEW;
 END IF;
 IF s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_new_rule(NEW.rule_id) THEN
  expected:=s6k_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>(expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n
   OR NEW.witness_groups IS NOT NULL OR NEW.joint_witness_groups IS NOT NULL
   THEN RAISE EXCEPTION 'S6k exact retained GA4 session-source witness aggregate required';END IF;
  RETURN NEW;
 END IF;
 IF (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true,true,true)='stored-import-evaluator-v8')) AND s6j_new_rule(NEW.rule_id) THEN
  expected:=s6j_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>0
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n
   OR NEW.witness_groups IS NOT NULL OR NEW.joint_witness_groups IS NOT NULL
   THEN RAISE EXCEPTION 'S6j exact whole retained Lighthouse diagnostic required';END IF;
  RETURN NEW;
 END IF;
 IF (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),false,true,true)='stored-import-evaluator-v7')) AND s6i_new_rule(NEW.rule_id) THEN
  expected:=s6i_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>0
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n
   OR NEW.joint_witness_groups IS DISTINCT FROM expected->'jointWitnessGroups' OR NEW.witness_groups IS NOT NULL
   THEN RAISE EXCEPTION 'S6i exact whole retained joint witness aggregate required';END IF;
  RETURN NEW;
 END IF;
 IF NEW.joint_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6i joint witnesses only for new selected rules';END IF;
 IF (s6l_prior_revision(p)='stored-import-evaluator-v6' OR (s6l_prior_revision(p)='stored-import-evaluator-v7' AND s6i_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),false,true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(v078_rev,v078_rules),s6ag_residual_sources(v078_rev,s6aj_residual_sources(v078_rev,v078_rules,v078_sources)),false,false,true)='stored-import-evaluator-v6')) AND s6h_new_rule(NEW.rule_id) THEN
  expected:=s6h_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>0
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n
   OR NEW.witness_groups IS DISTINCT FROM expected->'witnessGroups' THEN RAISE EXCEPTION 'S6h exact whole retained graph witness aggregate required';END IF;
  RETURN NEW;
 END IF;
 IF NEW.witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6h witness witness_list only for new selected rules';END IF;
 IF NOT (s6_supported_rule(NEW.rule_id) OR (legacy_revision IN ('stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND NEW.rule_id='M-X7') OR (legacy_revision IN ('stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND NEW.rule_id IN ('N-07','N-11')) OR (legacy_revision IN ('stored-import-evaluator-v4','stored-import-evaluator-v5') AND s6d_new_rule(NEW.rule_id)) OR (legacy_revision='stored-import-evaluator-v5' AND s6e_new_rule(NEW.rule_id))) THEN
  IF NEW.status<>'SKIPPED' OR NEW.verdict<>'NO_DATA' OR n<>0 OR NEW.matched_evidence_count<>0 THEN RAISE EXCEPTION 'S6 unsupported verdict';END IF;
 ELSIF NEW.status<>'COMPLETED' THEN RAISE EXCEPTION 'S6 supported result status';END IF;
 IF NEW.verdict IN ('FAIL','PARTIAL') AND n=0 OR NEW.verdict='NO_DATA' AND (n<>0 OR NEW.matched_evidence_count<>0) THEN RAISE EXCEPTION 'S6 evidence completeness';END IF;
 IF legacy_revision='stored-import-evaluator-v5' AND s6e_new_rule(NEW.rule_id) THEN
  expected:=s6e_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>(expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n THEN RAISE EXCEPTION 'S6e exact retained graph witness aggregate required';END IF;
  RETURN NEW;
 END IF;
 IF legacy_revision IN ('stored-import-evaluator-v4','stored-import-evaluator-v5') AND s6d_new_rule(NEW.rule_id) THEN
  expected:=s6d_expected(p,NEW.rule_id);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
   FROM jsonb_array_elements_text(NEW.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,ids.id::uuid);
  IF NEW.status<>'COMPLETED' OR NEW.complete OR NEW.verdict IS DISTINCT FROM expected->>'verdict'
   OR NEW.reason_codes IS DISTINCT FROM expected->'reasonCodes' OR NEW.missing_sources IS DISTINCT FROM expected->'missingSources'
   OR NEW.matched_evidence_count<>(expected->>'matched')::int OR NEW.omitted_evidence_count<>(expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM expected->'refs' OR jsonb_array_length(actual_refs)<>n THEN RAISE EXCEPTION 'S6d exact retained provider witness aggregate required';END IF;
  RETURN NEW;
 END IF;
 FOR ev IN SELECT j FROM jsonb_array_elements(NEW.evidence_ids) j LOOP
  SELECT * INTO e FROM s6_stored_evidence WHERE (workspace_id,project_id,run_id,id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,(ev#>>'{}')::uuid);
  IF NOT FOUND THEN RAISE EXCEPTION 'S6 cross-run evidence';END IF;
  IF e.source='GA4_AI_REFERRAL_CSV' THEN RAISE EXCEPTION 'S6k GA4 session-source evidence isolated to selected rule';END IF;
  IF e.source='LIGHTHOUSE_REPORT' THEN RAISE EXCEPTION 'S6j Lighthouse evidence isolated to selected diagnostic';END IF;
  IF e.source='GSC_QUERY_PAGE_DAY_CSV' THEN RAISE EXCEPTION 'S6i joint evidence isolated to selected joint rule';END IF;
  IF e.source='CANONRY_GRAPH' THEN RAISE EXCEPTION 'S6e graph evidence isolated to selected graph rule';END IF;
  IF NEW.rule_id='N-07' AND e.source<>'GSC_QUERY_CSV' OR NEW.rule_id='N-11' AND e.source NOT IN ('GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV') THEN RAISE EXCEPTION 'S6c incompatible rule evidence';END IF;
  IF e.source IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV') THEN
   IF legacy_revision NOT IN ('stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') OR NEW.verdict<>'PARTIAL' OR NEW.rule_id NOT IN ('A-16','N-07','N-11') THEN RAISE EXCEPTION 'S6c unverified manual evidence cannot support this result';END IF;
   SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=e.source;
   data:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,e.source,e.import_id,p.created_at,p.max_age_days,false)->'receipt';
   row_data:=CASE WHEN e.kind IN ('QUERY','LANDING') THEN data->'rows'->(e.ordinal-1) ELSE NULL END;
   IF NEW.rule_id='A-16' THEN
    IF e.kind<>'SUMMARY' OR NOT (NEW.reason_codes ? CASE WHEN e.source='GA4_LANDING_BASELINE_CSV' THEN 'OWNER_DECLARED_BASELINE_PERIOD' WHEN src->>'freshness'='FRESH' THEN 'OWNER_DECLARED_REPORT_FRESH' WHEN src->>'freshness'='STALE' THEN 'OWNER_DECLARED_REPORT_STALE' ELSE 'OWNER_DECLARED_REPORT_UNVERIFIED' END) THEN RAISE EXCEPTION 'S6c report age reason mismatch';END IF;
   ELSIF NEW.rule_id='N-07' THEN
    IF e.source<>'GSC_QUERY_CSV' OR src->>'freshness'<>'FRESH' OR src->>'searchType'<>'WEB' OR src->>'scope'<>'OVERALL' OR src->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb OR (src->>'endDate')::date-(src->>'startDate')::date<>27 THEN RAISE EXCEPTION 'S6c unsuitable query declaration';END IF;
    IF e.kind='QUERY' THEN
     IF row_data->'n07Candidate' IS DISTINCT FROM 'true'::jsonb OR coalesce((row_data->>'impressions')::numeric,0)<100 OR coalesce((row_data->>'position')::numeric,0) NOT BETWEEN 4 AND 20 OR NOT NEW.reason_codes ? 'OWNER_DECLARED_QUERY_OPPORTUNITY' OR NEW.reason_codes ? 'OWNER_DECLARED_QUERY_SAMPLE_ONLY' THEN RAISE EXCEPTION 'S6c invalid query candidate';END IF;
    ELSIF e.kind='SUMMARY' THEN
     IF NOT NEW.reason_codes ? 'OWNER_DECLARED_QUERY_SAMPLE_ONLY' OR NEW.reason_codes ? 'OWNER_DECLARED_QUERY_OPPORTUNITY' OR EXISTS(SELECT 1 FROM jsonb_array_elements(data->'rows') j WHERE j->'n07Candidate'='true'::jsonb AND coalesce((j->>'impressions')::numeric,0)>=100) THEN RAISE EXCEPTION 'S6c query sample contradicted';END IF;
    ELSE RAISE EXCEPTION 'S6c query kind mismatch';END IF;
    query_present:=true;
   ELSE
    IF e.source NOT IN ('GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV') OR e.kind<>'LANDING' OR row_data->>'landingKind' IS DISTINCT FROM 'PATH' OR coalesce((row_data->>'sessions')::numeric,0)<=0 OR NOT s3f_sha(row_data->'landingPathSha256') THEN RAISE EXCEPTION 'S6c invalid landing row';END IF;
    k:=row_data->>'landingPathSha256';
    IF e.source='GA4_LANDING_CURRENT_CSV' THEN current_rows:=current_rows||jsonb_build_object(k,row_data->'sessions');ELSE baseline_rows:=baseline_rows||jsonb_build_object(k,row_data->'sessions');END IF;
   END IF;
  ELSIF e.source='GSC_PAGE_CSV' THEN
   IF legacy_revision NOT IN ('stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') OR NEW.verdict<>'PARTIAL' OR NEW.rule_id NOT IN ('M-X7','M-06','M-34','M-35','A-16') THEN RAISE EXCEPTION 'S6b unverified manual evidence cannot support this result';END IF;
   manual_present:=true;
   SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=e.source;
   data:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,e.source,e.import_id,p.created_at,p.max_age_days,false)->'receipt';
   row_data:=CASE WHEN e.kind='PAGE' THEN data->'rows'->(e.ordinal-1) ELSE NULL END;
   IF NEW.rule_id='A-16' THEN
    IF e.kind<>'SUMMARY' OR NOT (NEW.reason_codes ? CASE src->>'freshness' WHEN 'FRESH' THEN 'OWNER_DECLARED_REPORT_FRESH' WHEN 'STALE' THEN 'OWNER_DECLARED_REPORT_STALE' ELSE 'OWNER_DECLARED_REPORT_UNVERIFIED' END) THEN RAISE EXCEPTION 'S6b manual age reason mismatch';END IF;
   ELSIF NEW.rule_id='M-X7' AND e.kind='SUMMARY' THEN
    IF src->>'freshness'<>'FRESH' OR src->>'searchType'<>'WEB' OR src->>'scope'<>'OVERALL' OR NOT NEW.reason_codes ? 'OWNER_DECLARED_SAMPLE_ONLY' THEN RAISE EXCEPTION 'S6b manual sample reason mismatch';END IF;
   ELSE
    IF e.kind<>'PAGE' OR src->>'freshness'<>'FRESH' OR src->>'searchType'<>'WEB' OR src->>'scope'<>'OVERALL' THEN RAISE EXCEPTION 'S6b unsuitable manual row';END IF;
    IF NEW.rule_id='M-X7' AND (NOT NEW.reason_codes ? 'OWNER_DECLARED_PAGE_OPPORTUNITY' OR coalesce((row_data->>'impressions')::numeric,0)<100 OR coalesce((row_data->>'position')::numeric,0) NOT BETWEEN 4 AND 20) THEN RAISE EXCEPTION 'S6b unsupported opportunity';
    ELSIF NEW.rule_id='M-06' AND (NOT NEW.reason_codes ? 'OWNER_DECLARED_HISTORICAL_LANDING' OR coalesce((row_data->>'clicks')::numeric,0)<=0) THEN RAISE EXCEPTION 'S6b unsupported landing';
    ELSIF NEW.rule_id IN ('M-34','M-35') THEN
     IF NOT NEW.reason_codes ? 'OWNER_DECLARED_IMPRESSION_CANDIDATE' OR coalesce((row_data->>'impressions')::numeric,0)<=0 THEN RAISE EXCEPTION 'S6b unsupported impression candidate';END IF;
     manual_hashes:=array_append(manual_hashes,row_data->>'urlSha256');
    END IF;
   END IF;
  ELSIF legacy_revision IN ('stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND NEW.verdict='PARTIAL' AND NEW.rule_id IN ('M-34','M-35') AND e.kind='ISSUE' AND e.source IN ('CRAWLSEO','OPENSEO') THEN
   SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=e.source;
   data:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,e.source,e.import_id,p.created_at,p.max_age_days,false)->'receipt';
   row_data:=data->'issues'->(e.ordinal-1);
   IF src->>'freshness'='FRESH' AND row_data->>'sameDomain'='true' AND
    ((e.source='CRAWLSEO' AND (CASE NEW.rule_id WHEN 'M-34' THEN row_data->>'type' IN ('MISSING_TITLE','DUPLICATE_TITLE') ELSE row_data->>'type' IN ('MISSING_DESCRIPTION','DUPLICATE_DESCRIPTION') END))
    OR (e.source='OPENSEO' AND (CASE NEW.rule_id WHEN 'M-34' THEN row_data->>'issueType' IN ('missing-title','duplicate-title') ELSE row_data->>'issueType' IN ('missing-meta-description','duplicate-meta-description') END))) THEN candidate_hashes:=array_append(candidate_hashes,row_data->>'urlSha256');END IF;
  END IF;
  IF NEW.verdict='FAIL' THEN
   SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=e.source;
   IF NEW.rule_id<>'A-16' AND src->>'freshness'<>'FRESH' THEN RAISE EXCEPTION 'S6 stale source failure';END IF;
   data:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,e.source,e.import_id,p.created_at,p.max_age_days,false)->'receipt';
   row_data:=CASE e.kind WHEN 'PAGE' THEN data->'pages'->(e.ordinal-1) WHEN 'ISSUE' THEN data->'issues'->(e.ordinal-1) ELSE NULL END;
   IF NEW.rule_id='M-05' THEN
    IF e.source<>'OPENSEO' OR e.kind<>'ISSUE' OR row_data->>'sameDomain'<>'true' OR row_data->>'issueType' NOT IN ('redirect-chain','redirect-loop') THEN RAISE EXCEPTION 'S6 missing redirect witness';END IF;
    witnessed:=true;
   ELSIF NEW.rule_id='M-06' THEN
    IF e.source NOT IN ('CANONRY','OPENSEO') OR e.kind<>'PAGE' OR row_data->>'sameDomain'<>'true' OR NOT p.important_url_sha256 ? (row_data->>'urlSha256') OR NOT (coalesce((CASE e.source WHEN 'CANONRY' THEN row_data->>'httpStatus' ELSE row_data->>'statusCode' END)::int,0) IN (404,410,429) OR coalesce((CASE e.source WHEN 'CANONRY' THEN row_data->>'httpStatus' ELSE row_data->>'statusCode' END)::int,0) BETWEEN 500 AND 599) THEN RAISE EXCEPTION 'S6 missing important URL HTTP error witness';END IF;
    witnessed:=true;
   ELSIF NEW.rule_id='M-33' THEN
    IF e.source<>'OPENSEO' OR row_data->>'sameDomain'<>'true' THEN RAISE EXCEPTION 'S6 missing H1 witness';END IF;
    IF e.kind='PAGE' AND row_data->>'fetchClass'='OK' AND (row_data->>'statusCode')::int=200 AND (row_data->>'h1Count')::int=0 THEN page_hashes:=array_append(page_hashes,row_data->>'urlSha256');
    ELSIF e.kind='ISSUE' AND row_data->>'issueType'='missing-h1' THEN issue_hashes:=array_append(issue_hashes,row_data->>'urlSha256');
    ELSE RAISE EXCEPTION 'S6 invalid H1 witness';END IF;
   ELSIF NEW.rule_id='M-77' THEN
    IF e.source<>'CANONRY' OR e.kind<>'CRAWL' OR data#>>'{crawl,hasCrawlData}'<>'true' OR data#>>'{crawl,complete}'<>'false' THEN RAISE EXCEPTION 'S6 missing incomplete crawl witness';END IF;
    witnessed:=true;
   ELSIF NEW.rule_id='A-16' THEN
    IF e.source NOT IN ('CRAWLSEO','CANONRY','OPENSEO') OR e.kind<>'CRAWL' THEN RAISE EXCEPTION 'S6 invalid source coverage witness';END IF;
    IF (NEW.reason_codes ? 'SOURCE_STALE' AND src->>'freshness'='STALE') OR (NEW.reason_codes ? 'SOURCE_COVERAGE_LIMIT' AND
      (CASE e.source WHEN 'CRAWLSEO' THEN data->>'coverage' IN ('PARTIAL_LIMIT','PARTIAL_INCONSISTENT_COUNTS')
       WHEN 'OPENSEO' THEN jsonb_array_length(data->'crawlStopTypes')>0 OR data#>>'{pagesCoverage,state}'='PARTIAL_LIMIT' OR data#>>'{issuesCoverage,state}'='PARTIAL_LIMIT'
       ELSE (data#>>'{crawl,hasCrawlData}'='true' AND data#>>'{crawl,complete}'='false') OR data#>>'{pageCoverage,state}'='PARTIAL_LIMIT' OR data#>>'{issueListCoverage,state}'='PARTIAL_LIMIT' END)) THEN witnessed:=true;
    ELSE RAISE EXCEPTION 'S6 source not stale or limited';END IF;
   END IF;
  END IF;
 END LOOP;
 IF legacy_revision IN ('stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND NEW.rule_id='N-07' THEN
  SELECT j INTO src FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_QUERY_CSV';
  compatible:=src IS NOT NULL AND src->>'freshness'='FRESH' AND src->>'searchType'='WEB' AND src->>'scope'='OVERALL'
    AND src->'ownerDeclaredFinal'='true'::jsonb AND (src->>'endDate')::date-(src->>'startDate')::date=27;
  IF compatible IS TRUE THEN
   data:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,'GSC_QUERY_CSV',(src->>'importId')::uuid,p.created_at,p.max_age_days,false)->'receipt';
   SELECT count(*)::int INTO eligible_count FROM jsonb_array_elements(data->'rows') j WHERE j->'n07Candidate'='true'::jsonb AND coalesce((j->>'impressions')::numeric,0)>=100;
   IF NEW.verdict<>'PARTIAL' OR NOT query_present OR NEW.matched_evidence_count<>greatest(1,eligible_count) OR n<>least(100,greatest(1,eligible_count))
    OR (eligible_count>0 AND NOT NEW.reason_codes ? 'OWNER_DECLARED_QUERY_OPPORTUNITY') OR (eligible_count=0 AND NOT NEW.reason_codes ? 'OWNER_DECLARED_QUERY_SAMPLE_ONLY') THEN
    RAISE EXCEPTION 'S6c exact retained query aggregate required';END IF;
  ELSIF NEW.verdict<>'NO_DATA' THEN RAISE EXCEPTION 'S6c query declaration is not eligible';END IF;
 END IF;
 IF legacy_revision IN ('stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND NEW.rule_id='N-11' THEN
  SELECT j INTO curr FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GA4_LANDING_CURRENT_CSV';
  SELECT j INTO base FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GA4_LANDING_BASELINE_CSV';
  compatible:=NOT (curr IS NULL OR base IS NULL OR curr->>'importId'=base->>'importId' OR curr->>'freshness'<>'FRESH' OR base->>'freshness' NOT IN ('FRESH','STALE')
   OR (curr->>'endDate')::date-(curr->>'startDate')::date<>27 OR (base->>'endDate')::date-(base->>'startDate')::date<>27
   OR (base->>'endDate')::date+1<>(curr->>'startDate')::date
   OR curr->>'propertyIdSha256' IS DISTINCT FROM base->>'propertyIdSha256' OR curr->>'originSha256' IS DISTINCT FROM base->>'originSha256'
   OR curr->>'expectedOrigin' IS DISTINCT FROM base->>'expectedOrigin' OR curr->>'propertyTimezone' IS DISTINCT FROM base->>'propertyTimezone'
   OR curr->>'configVersionId' IS DISTINCT FROM base->>'configVersionId'
   OR curr->>'thresholding' IS DISTINCT FROM 'NOT_APPLIED' OR curr->>'sampling' IS DISTINCT FROM 'NOT_APPLIED'
   OR base->>'thresholding' IS DISTINCT FROM 'NOT_APPLIED' OR base->>'sampling' IS DISTINCT FROM 'NOT_APPLIED'
   OR curr->>'sessionSource' IS DISTINCT FROM 'google' OR base->>'sessionSource' IS DISTINCT FROM 'google'
   OR curr->>'sessionMedium' IS DISTINCT FROM 'organic' OR base->>'sessionMedium' IS DISTINCT FROM 'organic'
   OR curr->'confirmSingleWebHostname' IS DISTINCT FROM 'true'::jsonb OR base->'confirmSingleWebHostname' IS DISTINCT FROM 'true'::jsonb
   OR curr->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb OR base->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb);
  IF compatible IS TRUE THEN
   current_payload:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,'GA4_LANDING_CURRENT_CSV',(curr->>'importId')::uuid,p.created_at,p.max_age_days,false)->'receipt';
   baseline_payload:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,'GA4_LANDING_BASELINE_CSV',(base->>'importId')::uuid,p.created_at,p.max_age_days,false)->'receipt';
   -- Bounded exact intersection of retained positive PATH rows, not unseen report population.
   SELECT count(*)::int,count(*) FILTER (WHERE (a.value->>'sessions')::numeric<(b.value->>'sessions')::numeric)::int INTO eligible_count,lower_count
    FROM jsonb_array_elements(current_payload->'rows') a(value) JOIN jsonb_array_elements(baseline_payload->'rows') b(value)
     ON a.value->>'landingPathSha256'=b.value->>'landingPathSha256'
    WHERE a.value->>'landingKind'='PATH' AND b.value->>'landingKind'='PATH' AND (a.value->>'sessions')::numeric>0 AND (b.value->>'sessions')::numeric>0;
  ELSE eligible_count:=0;END IF;
  IF eligible_count=0 THEN
   IF NEW.verdict<>'NO_DATA' THEN RAISE EXCEPTION 'S6c no compatible positive retained GA4 pairs';END IF;
  ELSE
   IF NEW.verdict<>'PARTIAL' OR current_rows='{}'::jsonb OR (SELECT array_agg(key ORDER BY key) FROM jsonb_each(current_rows)) IS DISTINCT FROM (SELECT array_agg(key ORDER BY key) FROM jsonb_each(baseline_rows))
    OR NEW.matched_evidence_count<>2*eligible_count OR n<>least(100,2*eligible_count) THEN RAISE EXCEPTION 'S6c exact retained GA4 pair aggregate required';END IF;
   FOR k IN SELECT key FROM jsonb_each(current_rows) LOOP
    IF (current_rows->>k)::numeric<(baseline_rows->>k)::numeric THEN kept_lower_count:=kept_lower_count+1;END IF;
   END LOOP;
   IF kept_lower_count<>least(50,lower_count) THEN RAISE EXCEPTION 'S6c lower retained GA4 pairs must be prioritized';END IF;
   IF lower_count>0 THEN
    IF NOT NEW.reason_codes ? 'OWNER_DECLARED_GA4_LOWER_RETAINED_SESSIONS' OR NEW.reason_codes ? 'OWNER_DECLARED_GA4_COMPARABLE_RETAINED_SESSIONS' THEN RAISE EXCEPTION 'S6c lower retained mismatch';END IF;
   ELSIF NOT NEW.reason_codes ? 'OWNER_DECLARED_GA4_COMPARABLE_RETAINED_SESSIONS' OR NEW.reason_codes ? 'OWNER_DECLARED_GA4_LOWER_RETAINED_SESSIONS' THEN RAISE EXCEPTION 'S6c comparable retained mismatch';END IF;
  END IF;
 END IF;
 IF NEW.rule_id='M-X7' AND NEW.verdict='PARTIAL' AND NOT manual_present THEN RAISE EXCEPTION 'S6b opportunity requires manual evidence';END IF;
 IF cardinality(manual_hashes)>0 AND NOT (manual_hashes<@candidate_hashes) THEN RAISE EXCEPTION 'S6b manual candidate requires matching retained issue';END IF;
 IF NEW.rule_id='M-33' AND page_hashes&&issue_hashes THEN witnessed:=true;END IF;
 IF NEW.verdict='FAIL' AND (NOT witnessed OR NOT ((NEW.rule_id='M-05' AND NEW.reason_codes ? 'REDIRECT_CHAIN_OR_LOOP') OR (NEW.rule_id='M-06' AND NEW.reason_codes ? 'IMPORTANT_URL_HTTP_ERROR') OR (NEW.rule_id='M-33' AND NEW.reason_codes ? 'MISSING_H1_ON_LOADED_PAGE') OR (NEW.rule_id='M-77' AND NEW.reason_codes ? 'CANONRY_CRAWL_INCOMPLETE') OR (NEW.rule_id='A-16' AND (NEW.reason_codes ? 'SOURCE_STALE' OR NEW.reason_codes ? 'SOURCE_COVERAGE_LIMIT')))) THEN RAISE EXCEPTION 'S6 unsupported failure reason';END IF;
 RETURN NEW;
END $$;


CREATE OR REPLACE FUNCTION s6m_run_proof(w uuid,pid uuid,run_id uuid) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE pl s6_stored_plan%ROWTYPE;rr s6_stored_run%ROWTYPE;r s6_stored_rule_result%ROWTYPE;ev s6_stored_evidence%ROWTYPE;
DECLARE f09_expected jsonb;f09_gsc_n int;f09_open_n int;old_open_allowed boolean:=true;
DECLARE src jsonb;expected jsonb;actual_refs jsonb;corpus_expected jsonb;host_expected jsonb;member_expected jsonb;feature_expected jsonb;feature_n int;ai_expected jsonb;ai_n int;ai_prior_page_allowed boolean:=true;member_n int;corpus_n int;host_n int;prior_query_refs jsonb;compatible_n07 boolean:=false;legacy_revision text;effective text;n int;legacy_cap int;legacy_n int;browser_n int;serp_n int;delivery_n int;har_n int;traffic_n int;readiness_n int;passages_n int;video_n int;manifest_n int;journey_n int;
DECLARE v080_seed_n int;v080_query_n int;v080_serp_n int;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;v078_n int;v079_n int;v078_active boolean;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE n12_gsc_n int;n12_open_n int;n12_cap int;
DECLARE h_count int;h_cap int;n08_count int;n08_cap int;n08_evidence_count int:=0;n08_result s6_stored_rule_result%ROWTYPE;
BEGIN
 SELECT * INTO rr FROM s6_stored_run WHERE (workspace_id,project_id,id)=(w,pid,run_id);
 IF NOT FOUND THEN RAISE EXCEPTION 'S6m run unavailable';END IF;
 SELECT * INTO pl FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(w,pid,rr.plan_id);
 IF NOT FOUND OR pl.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR s6m_plan_proof(pl) IS NOT TRUE
 OR rr.created_by IS DISTINCT FROM pl.created_by OR rr.plan_hash IS DISTINCT FROM pl.plan_hash OR rr.status IS DISTINCT FROM 'COMPLETED_PARTIAL'
 OR rr.request_sha256 IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('planId',pl.id,'planHash',pl.plan_hash)::text,'UTF8')),'hex')
 OR NOT isfinite(rr.created_at) OR rr.created_at>clock_timestamp() OR rr.created_at<pl.created_at OR rr.created_at>=pl.expires_at OR rr.finished_at IS DISTINCT FROM rr.created_at
 THEN RAISE EXCEPTION 'S6m run envelope';END IF;
 IF pl.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(pl);v084_rules:=s6as_residual_rules(pl.evaluator_revision,pl.rule_ids);
  v084_sources:=s6as_residual_sources(pl.evaluator_revision,pl.rule_ids,pl.sources);
 ELSE v084_rev:=pl.evaluator_revision;v084_rules:=pl.rule_ids;v084_sources:=pl.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(pl);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(pl);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
 ELSE v082_rev:=v083_rev;v082_rules:=v083_rules;v082_sources:=v083_sources;END IF;
 SELECT count(*) INTO h_count FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND (e.kind='HAR_HTTP_COMPARISON_PAIR' OR e.source='HAR_HTTP_COMPARISON_OWNER');
 h_cap:=CASE WHEN v083_rev='stored-import-evaluator-v39' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v083_sources) j WHERE j->>'source'='HAR_HTTP_COMPARISON_OWNER') THEN (CASE WHEN pl.rule_ids ? 'M-24' THEN 25 ELSE 0 END)+(CASE WHEN pl.rule_ids ? 'M-X3' THEN 25 ELSE 0 END) ELSE 0 END;
 IF h_count>h_cap THEN RAISE EXCEPTION 'S6aq historical pair partition cap';END IF;
 SELECT count(*) FILTER(WHERE kind='GSC_N12_PAGE_ROW'),count(*) FILTER(WHERE kind='OPENSEO_N12_PAGE_ROW') INTO n12_gsc_n,n12_open_n
 FROM s6_stored_evidence WHERE (workspace_id,project_id,s6_stored_evidence.run_id)=(w,pid,rr.id);
 n12_cap:=CASE WHEN v084_rev='stored-import-evaluator-v40' AND pl.rule_ids ? 'N-12'
  AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='GSC_PAGE_CSV') AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='OPENSEO') THEN 50 ELSE 0 END;
 IF n12_gsc_n<>n12_open_n OR n12_gsc_n>n12_cap THEN RAISE EXCEPTION 'S6ar historical pair partition cap';END IF;

 SELECT count(*) INTO n08_count FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.kind='SERP_N08_ORGANIC_ROW';
 n08_cap:=CASE WHEN pl.evaluator_revision='stored-import-evaluator-v41' AND pl.rule_ids ? 'N-08' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 6 ELSE 0 END;
 IF n08_count>n08_cap THEN RAISE EXCEPTION 'S6as historical candidate partition cap';END IF;
 IF pl.evaluator_revision='stored-import-evaluator-v41' AND v084_rules='[]'::jsonb THEN
  SELECT * INTO n08_result FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND x.rule_id='N-08';
  IF NOT FOUND OR (SELECT count(*) FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id))<>1 THEN RAISE EXCEPTION 'S6as incomplete pure rule union';END IF;
  PERFORM s6as_rule_proof(pl,n08_result);
  IF (SELECT count(*) FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id))<>jsonb_array_length(n08_result.evidence_ids) THEN RAISE EXCEPTION 'S6as incomplete pure evidence union';END IF;
  RETURN true;
 END IF;
 IF v084_rev='stored-import-evaluator-v40' AND v083_rules='[]'::jsonb THEN
  IF pl.evaluator_revision='stored-import-evaluator-v41' THEN
   SELECT * INTO n08_result FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND x.rule_id='N-08';
   IF NOT FOUND THEN RAISE EXCEPTION 'S6as missing mixed N08';END IF;
   PERFORM s6as_rule_proof(pl,n08_result);n08_evidence_count:=jsonb_array_length(n08_result.evidence_ids);
  END IF;
  SELECT * INTO r FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND x.rule_id='N-12';
  IF NOT FOUND OR (SELECT count(*) FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id))<>(CASE WHEN pl.evaluator_revision='stored-import-evaluator-v41' THEN 2 ELSE 1 END) THEN RAISE EXCEPTION 'S6ar incomplete pure rule union';END IF;
  PERFORM s6ar_rule_proof(pl,r);
  IF (SELECT count(*) FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id))<>jsonb_array_length(r.evidence_ids)+n08_evidence_count THEN RAISE EXCEPTION 'S6ar incomplete pure evidence union';END IF;
  RETURN true;
 END IF;
 v078_active:=v082_rev='stored-import-evaluator-v36' OR (v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND v082_rules ? 'S-17');
 IF pl.evaluator_revision NOT IN ('stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND v078_active AND v082_rules='["S-17"]'::jsonb THEN
  SELECT * INTO r FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND x.rule_id='S-17';
  IF NOT FOUND OR (SELECT count(*) FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id))<>1 THEN RAISE EXCEPTION 'S6am incomplete pure rule union';END IF;
  PERFORM s6am_rule_proof(pl,r);
  IF (SELECT count(*) FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id))<>jsonb_array_length(r.evidence_ids) THEN RAISE EXCEPTION 'S6am incomplete pure evidence union';END IF;
  RETURN true;
 END IF;
 IF v082_rev='stored-import-evaluator-v38' THEN
  v078_rev:=s6ao_prior_revision(pl);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(pl);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(pl);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(pl);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(pl);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(pl);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 effective:=s6l_prior_revision(pl);legacy_revision:=s6h_legacy_revision(pl);
 IF v078_rev='stored-import-evaluator-v35' THEN old_open_allowed:=EXISTS(SELECT 1 FROM jsonb_array_elements(s6ak_residual_sources(v078_rev,v078_rules,v078_sources)) j WHERE j->>'source'='OPENSEO');END IF;
 IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') THEN ai_prior_page_allowed:=EXISTS(SELECT 1 FROM jsonb_array_elements(s6ak_residual_sources(v078_rev,v078_rules,v078_sources)) j WHERE j->>'source'='GSC_PAGE_CSV');END IF;
 legacy_cap:=CASE WHEN effective='stored-import-evaluator-v9' THEN 3600 ELSE 3500 END;
 SELECT count(*) FILTER(WHERE kind='N09_GSC_SEED'),count(*) FILTER(WHERE kind='N09_GSC_QUERY'),count(*) FILTER(WHERE kind='N09_SERP_Q') INTO v080_seed_n,v080_query_n,v080_serp_n FROM s6_stored_evidence WHERE (workspace_id,project_id,s6_stored_evidence.run_id)=(w,pid,rr.id);
 IF v080_seed_n>1 OR v080_query_n<>v080_serp_n OR v080_query_n>49 OR ((v080_seed_n=0)<>(v080_query_n=0)) OR (v080_seed_n>0 AND (v082_rev<>'stored-import-evaluator-v38' OR NOT v082_rules ? 'N-09' OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV') OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) THEN RAISE EXCEPTION 'S6ao exact pair partition';END IF;
 SELECT count(*) FILTER(WHERE kind='LIGHTHOUSE_REPORT_META')::int,count(*) FILTER(WHERE kind='CRAWLSEO_COMPLETION')::int,count(*) FILTER(WHERE kind='GSC_F09_PAGE_ROW')::int,count(*) FILTER(WHERE kind='OPENSEO_F09_PAGE_ROW')::int,count(*) FILTER(WHERE kind='GSC_AI_PAGE_ROW')::int,count(*) FILTER(WHERE NOT (kind='HAR_HTTP_COMPARISON_PAIR' AND source='HAR_HTTP_COMPARISON_OWNER') AND kind NOT IN ('N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q','LIGHTHOUSE_REPORT_META','CRAWLSEO_COMPLETION','GSC_AI_PAGE_ROW','GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW','GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW') AND source NOT IN ('BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER'))::int,count(*) FILTER(WHERE source='BROWSER_COMPARISON_REPORT')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_OWNER' AND kind='SERP_ROW')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_OWNER' AND kind='SERP_FEATURE_BLOCK')::int,count(*) FILTER(WHERE source='LIGHTHOUSE_DELIVERY_OWNER')::int,count(*) FILTER(WHERE source='HAR_IMAGE_RESPONSE_OWNER')::int,count(*) FILTER(WHERE source='CANONRY_TRAFFIC_EVENTS_OWNER')::int,count(*) FILTER(WHERE source='ELMO_AGENT_READINESS_OWNER')::int,count(*) FILTER(WHERE source='ELMO_ARTICLE_PASSAGES_OWNER')::int,count(*) FILTER(WHERE source='HAR_VIDEO_RESPONSE_OWNER')::int,count(*) FILTER(WHERE source='ELMO_AUDIT_MANIFEST_OWNER')::int,count(*) FILTER(WHERE source='CANONRY_AGENT_JOURNEY_OWNER')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_CORPUS_OWNER' AND kind='SERP_CORPUS_PAIR')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_CORPUS_OWNER' AND kind='SERP_CORPUS_HOST')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_CORPUS_OWNER' AND kind='SERP_CORPUS_MEMBER_RANKS')::int INTO v079_n,v078_n,f09_gsc_n,f09_open_n,ai_n,legacy_n,browser_n,serp_n,feature_n,delivery_n,har_n,traffic_n,readiness_n,passages_n,video_n,manifest_n,journey_n,corpus_n,host_n,member_n FROM s6_stored_evidence WHERE (workspace_id,project_id,s6_stored_evidence.run_id)=(w,pid,rr.id);
 IF v079_n>(CASE WHEN v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND v082_rules ? 'S-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT') THEN 1 ELSE 0 END) THEN RAISE EXCEPTION 'S6an report metadata partition cap';END IF;
 IF v078_n>(CASE WHEN v078_active AND EXISTS(SELECT 1 FROM jsonb_array_elements(v082_sources) j WHERE j->>'source'='CRAWLSEO') THEN 1 ELSE 0 END) THEN RAISE EXCEPTION 'S6am completion evidence partition cap';END IF;
 IF f09_gsc_n<>f09_open_n OR f09_gsc_n>(CASE WHEN v078_rev='stored-import-evaluator-v35' AND v078_rules ? 'F-09' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV') AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='OPENSEO') THEN 50 ELSE 0 END) THEN RAISE EXCEPTION 'S6al distinct paired physical partition cap';END IF;
 IF ai_n>(CASE WHEN v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'S-06' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 100 ELSE 0 END) OR feature_n>(CASE WHEN v078_rev IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-04' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 100 ELSE 0 END) OR member_n>(CASE WHEN v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-15' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 10 ELSE 0 END) OR host_n>(CASE WHEN v078_rev IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-14' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 100 ELSE 0 END) OR corpus_n>(CASE WHEN v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-03' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 45 ELSE 0 END) OR journey_n>(CASE WHEN s6aa_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v23' AND v078_rules ? 'S-02' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER') THEN 100 ELSE 0 END) OR manifest_n>(CASE WHEN s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v28' THEN jsonb_array_length(s6ae_manifest_refs(pl)) WHEN s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v27' THEN jsonb_array_length(s6ad_manifest_refs(pl)) WHEN s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v26' THEN jsonb_array_length(s6ac_manifest_refs(pl)) WHEN s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v25' THEN jsonb_array_length(s6ab_manifest_refs(pl)) WHEN s6z_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v22' AND v078_rules ? 'S-01' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER') THEN 39 WHEN s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v24' AND v078_rules ? 'M-70' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER') THEN 1 ELSE 0 END) OR video_n>(CASE WHEN s6y_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v21' AND v078_rules ? 'M-68' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER') THEN 100 ELSE 0 END) OR passages_n>(CASE WHEN s6x_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v20' AND v078_rules ? 'F-06' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER') THEN 100 ELSE 0 END) OR readiness_n>(CASE WHEN s6w_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v19' AND v078_rules ? 'M-66' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER') THEN 100 ELSE 0 END) OR traffic_n>(CASE WHEN s6v_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v18' AND v078_rules ? 'M-65' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER') THEN 100 ELSE 0 END) OR har_n>(CASE WHEN s6t_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v17' AND v078_rules ? 'M-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER') THEN 100 ELSE 0 END) OR delivery_n>(CASE WHEN s6s_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v16' AND v078_rules ? 'M-X8' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER') THEN 100 ELSE 0 END) OR legacy_n>legacy_cap OR browser_n>200 OR serp_n>(CASE WHEN NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 0 WHEN s6r_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v15' THEN 100 + CASE WHEN v078_rules ?| ARRAY['N-44','N-45','N-46'] THEN 300 ELSE 0 END ELSE 300 END) OR (serp_n>0 AND (s6r_prior_outer_revision(v078_rev,v078_rules) NOT IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) OR (browser_n>0 AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT')) THEN RAISE EXCEPTION 'S6m distinct evidence partition cap';END IF;
 IF (SELECT count(*) FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id))<>jsonb_array_length(pl.rule_ids)
 OR EXISTS(SELECT 1 FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND NOT pl.rule_ids ? x.rule_id)
 OR EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND NOT EXISTS(SELECT 1 FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND x.evidence_ids ? e.id::text))
 THEN RAISE EXCEPTION 'S6m incomplete exact rule/evidence union';END IF;

 IF v078_rev='stored-import-evaluator-v35' AND v078_rules ? 'F-09' THEN
  -- Full plan/original proof has already run above in this SAME STABLE invocation.
  -- Re-bind both actual immutable receipts at the same snapshot with existing compact helpers.
  -- Keep the independent full s6al_expected(p) proof for direct calls and result guards.
  -- Do not move this local block before the full s6m_plan_proof(pl) run-envelope check.
  DECLARE actual s6_stored_plan%ROWTYPE;gs jsonb;os jsonb;q jsonb;o jsonb;m jsonb;derived jsonb;pair jsonb;refs jsonb:='[]';matched int:=0;report_end timestamptz;reason text;
  DECLARE missing text[]:=ARRAY['CONTENT_GAP_INSPECTION','CONTROLLED_PERIOD_COMPARISON','GA4_ORGANIC_LANDING_KEY_EVENTS','INDEPENDENT_GSC_VERIFICATION','INTENT_ALIGNMENT_EVIDENCE','LIVE_INTEGRATION_VERIFICATION','URL_VARIANT_REVIEW'];
  BEGIN
   SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(pl.workspace_id,pl.project_id,pl.id);
   IF NOT FOUND OR actual IS DISTINCT FROM pl OR actual.sources::text COLLATE "C" IS DISTINCT FROM pl.sources::text COLLATE "C" OR pl.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR v078_rev IS DISTINCT FROM 'stored-import-evaluator-v35' OR NOT v078_rules ? 'F-09' THEN RAISE EXCEPTION 'S6al exact expected plan binding';END IF;
   BEGIN
    PERFORM s6al_residual_sources(v078_rev,v078_rules,v078_sources);
   EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END;
   SELECT j INTO gs FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_PAGE_CSV';
   SELECT j INTO os FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='OPENSEO';
   IF gs IS NOT NULL THEN
    q:=s6ak_bound_page(pl);
    IF q IS NULL THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
    m:=q->'declared';report_end:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
   END IF;
   IF os IS NOT NULL THEN
    o:=s6al_bound_openseo(pl);
    IF o IS NULL THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   END IF;
   IF gs IS NULL OR os IS NULL THEN
    reason:='OWNER_SELECTED_F09_SOURCES_REQUIRED';
    IF gs IS NULL THEN missing:=array_append(missing,'OWNER_SELECTED_GSC_PAGE_REPORT');END IF;
    IF os IS NULL THEN missing:=array_append(missing,'OWNER_SELECTED_OPENSEO_AUDIT');END IF;
   ELSIF m->>'scope' IS DISTINCT FROM 'OVERALL' OR m->>'searchType' IS DISTINCT FROM 'WEB' THEN reason:='F09_GSC_SCOPE_INCOMPATIBLE';missing:=array_append(missing,'GSC_WEB_OVERALL_PAGE_SCOPE');
   ELSIF m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb OR report_end>(gs->>'importedAt')::timestamptz OR report_end>pl.created_at OR (m->>'endDate')::date>=(pl.created_at AT TIME ZONE 'America/Los_Angeles')::date THEN reason:='F09_GSC_PERIOD_NOT_DECLARED_COMPLETE';missing:=array_append(missing,'COMPLETE_OWNER_DECLARED_GSC_PERIOD');
   ELSIF gs->>'freshness' IS DISTINCT FROM 'FRESH' OR os->>'freshness' IS DISTINCT FROM 'FRESH' THEN
    reason:='F09_FRESH_SOURCES_REQUIRED';
    IF gs->>'freshness' IS DISTINCT FROM 'FRESH' THEN missing:=array_append(missing,'FRESH_GSC_PAGE_REPORT');END IF;
    IF os->>'freshness' IS DISTINCT FROM 'FRESH' THEN missing:=array_append(missing,'FRESH_OPENSEO_AUDIT');END IF;
   ELSE
    derived:=s6al_pair_rows(q,o,(gs->>'importedAt')::timestamptz,(os->>'importedAt')::timestamptz,pl.created_at,pl.max_age_days,NULL,NULL);
    matched:=(derived->>'matched')::int;
    IF matched=0 THEN reason:='NO_RETAINED_F09_PAGE_PAIR';missing:=array_append(missing,'RETAINED_F09_PAGE_PAIRS');
    ELSE
     reason:='RETAINED_F09_PAGE_PAIRS';
     FOR pair IN SELECT j FROM jsonb_array_elements(derived->'rows') WITH ORDINALITY t(j,ord) ORDER BY ord LOOP
      refs:=refs||jsonb_build_array(jsonb_build_object('source','GSC_PAGE_CSV','importId',gs->>'importId','kind','GSC_F09_PAGE_ROW','ordinal',(pair#>>'{gscF09PageRow,pageOrdinal}')::int),jsonb_build_object('source','OPENSEO','importId',os->>'importId','kind','OPENSEO_F09_PAGE_ROW','ordinal',(pair#>>'{openSeoF09PageRow,pageOrdinal}')::int));
     END LOOP;
     IF jsonb_array_length(refs)<>least(matched,100) OR matched NOT BETWEEN 2 AND 1000 OR matched%2<>0 THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
    END IF;
   END IF;
   f09_expected:=jsonb_build_object('verdict',CASE WHEN matched=0 THEN 'NO_DATA' ELSE 'PARTIAL' END,'reasonCodes',jsonb_build_array(reason),'missingSources',(SELECT jsonb_agg(v ORDER BY v COLLATE "C") FROM unnest(missing) v),'matched',matched,'omitted',greatest(0,matched-100),'refs',refs);
  END;
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.kind COLLATE "C",e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.kind IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW');
  IF actual_refs IS DISTINCT FROM (SELECT coalesce(jsonb_agg(j ORDER BY (j->>'kind') COLLATE "C",(j->>'ordinal')::int),'[]'::jsonb) FROM jsonb_array_elements(f09_expected->'refs') j) THEN RAISE EXCEPTION 'S6al exact paired physical evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.kind='GSC_F09_PAGE_ROW' AND e.source<>'GSC_PAGE_CSV') OR (e.kind='OPENSEO_F09_PAGE_ROW' AND e.source<>'OPENSEO') OR (e.source='OPENSEO' AND e.kind NOT IN ('OPENSEO_F09_PAGE_ROW','OPENSEO_N12_PAGE_ROW') AND NOT old_open_allowed))) THEN RAISE EXCEPTION 'S6al original/prior evidence binding';END IF;
 IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'S-06' THEN
  -- Full original proof was executed independently above. One local exact expected union.
  ai_expected:=s6ak_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='GSC_PAGE_CSV' AND e.kind='GSC_AI_PAGE_ROW';
  IF actual_refs IS DISTINCT FROM ai_expected->'refs' THEN RAISE EXCEPTION 'S6ak exact retained AI PAGE evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.kind='GSC_AI_PAGE_ROW' AND e.source<>'GSC_PAGE_CSV') OR (e.source='GSC_PAGE_CSV' AND e.kind NOT IN ('GSC_AI_PAGE_ROW','GSC_F09_PAGE_ROW','GSC_N12_PAGE_ROW') AND NOT ai_prior_page_allowed))) THEN RAISE EXCEPTION 'S6ak evidence prior/source binding';END IF;
 IF v078_rev IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-04' THEN
  -- Full original proof already performed above. Independent expected set, exactly once.
  feature_expected:=s6aj_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_OWNER' AND e.kind='SERP_FEATURE_BLOCK';
  IF actual_refs IS DISTINCT FROM feature_expected->'refs' THEN RAISE EXCEPTION 'S6aj exact retained feature block evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.source='SERP_ADVANCED_OWNER') IS DISTINCT FROM (e.kind IN ('SERP_ROW','SERP_FEATURE_BLOCK','N09_SERP_Q','SERP_N08_ORGANIC_ROW')))) THEN RAISE EXCEPTION 'S6aj SERP kind/source binding';END IF;
 IF v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-03' THEN
  -- Full plan/original proof completed above. Compute compact expected union once.
  corpus_expected:=s6ag_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_CORPUS_OWNER' AND e.kind='SERP_CORPUS_PAIR';
  IF actual_refs IS DISTINCT FROM corpus_expected->'refs' THEN RAISE EXCEPTION 'S6ag exact corpus evidence union';END IF;
 END IF;
 IF v078_rev IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-14' THEN
  host_expected:=s6ah_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_CORPUS_OWNER' AND e.kind='SERP_CORPUS_HOST';
  IF actual_refs IS DISTINCT FROM host_expected->'refs' THEN RAISE EXCEPTION 'S6ah exact corpus host evidence union';END IF;
 END IF;
 IF v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND v078_rules ? 'N-15' THEN
  member_expected:=s6ai_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_CORPUS_OWNER' AND e.kind='SERP_CORPUS_MEMBER_RANKS';
  IF actual_refs IS DISTINCT FROM member_expected->'refs' THEN RAISE EXCEPTION 'S6ai exact corpus member rank evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.source='SERP_ADVANCED_CORPUS_OWNER') IS DISTINCT FROM (e.kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS')))) THEN RAISE EXCEPTION 'S6ah corpus evidence kind/source binding';END IF;
 IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' THEN
  expected:=s6af_expected(pl);
  compatible_n07:=v078_rules ? 'N-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'='GSC_QUERY_CSV' AND j->>'freshness'='FRESH' AND j->>'searchType'='WEB' AND j->>'scope'='OVERALL' AND j->'ownerDeclaredFinal'='true'::jsonb AND (j->>'endDate')::date-(j->>'startDate')::date=27);
  -- The 90-day and 28-day QUERY predicates cannot both be eligible on the same unique source.
  -- Existing immutable N07 result proof remains authoritative for its retained 28-day refs.
  IF compatible_n07 THEN
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO prior_query_refs
    FROM s6_stored_evidence e JOIN s6_stored_rule_result x ON (x.workspace_id,x.project_id,x.run_id)=(e.workspace_id,e.project_id,e.run_id)
    WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='GSC_QUERY_CSV' AND e.kind='QUERY' AND x.rule_id='N-07' AND x.evidence_ids ? e.id::text;
   expected:=jsonb_set(expected,'{refs}',(expected->'refs')||prior_query_refs);
  END IF;
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='GSC_QUERY_CSV' AND e.kind='QUERY';
  IF actual_refs IS DISTINCT FROM expected->'refs' THEN RAISE EXCEPTION 'S6af exact query evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v28' THEN
  expected:=s6ae_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ae exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v27' THEN
  expected:=s6ad_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ad exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v26' THEN
  expected:=s6ac_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ac exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v25' THEN
  expected:=s6ab_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ab exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v24' AND EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER' GROUP BY e.source,e.import_id,e.kind,e.ordinal HAVING count(*)<>1) THEN RAISE EXCEPTION 'S6aa duplicate shared evidence row';END IF;
 FOR ev IN SELECT * FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) LOOP
  IF ev.kind='SERP_N08_ORGANIC_ROW' THEN
   IF pl.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v41' OR NOT pl.rule_ids ? 'N-08' OR ev.source IS DISTINCT FROM 'SERP_ADVANCED_OWNER' OR ev.ordinal IS NULL OR ev.ordinal NOT BETWEEN 1 AND 500 THEN RAISE EXCEPTION 'S6as invalid historical candidate';END IF;
   SELECT j INTO src FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'=ev.source AND (j->>'importId')::uuid=ev.import_id;
   IF NOT FOUND OR ev.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' OR src->>'freshness' IS DISTINCT FROM 'FRESH' THEN RAISE EXCEPTION 'S6as unbound historical candidate';END IF;
   CONTINUE;
  END IF;
  IF ev.kind IN ('GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW') THEN
   IF v084_rev IS DISTINCT FROM 'stored-import-evaluator-v40' OR NOT pl.rule_ids ? 'N-12'
    OR (ev.kind='GSC_N12_PAGE_ROW' AND ev.source IS DISTINCT FROM 'GSC_PAGE_CSV') OR (ev.kind='OPENSEO_N12_PAGE_ROW' AND ev.source IS DISTINCT FROM 'OPENSEO')
    OR ev.ordinal IS NULL OR ev.ordinal NOT BETWEEN 1 AND (CASE WHEN ev.kind='GSC_N12_PAGE_ROW' THEN 1000 ELSE 500 END) THEN RAISE EXCEPTION 'S6ar invalid historical pair';END IF;
   SELECT j INTO src FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'=ev.source AND (j->>'importId')::uuid=ev.import_id;
   IF NOT FOUND OR ev.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' OR src->>'freshness' IS DISTINCT FROM 'FRESH' THEN RAISE EXCEPTION 'S6ar unbound historical pair';END IF;
   CONTINUE;
  END IF;
  IF ev.kind='HAR_HTTP_COMPARISON_PAIR' OR ev.source='HAR_HTTP_COMPARISON_OWNER' THEN
   IF v083_rev IS DISTINCT FROM 'stored-import-evaluator-v39' OR ev.kind IS DISTINCT FROM 'HAR_HTTP_COMPARISON_PAIR' OR ev.source IS DISTINCT FROM 'HAR_HTTP_COMPARISON_OWNER' OR ev.ordinal IS NULL OR ev.ordinal NOT BETWEEN 1 AND 50 THEN RAISE EXCEPTION 'S6aq invalid historical pair';END IF;
   SELECT j INTO src FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'=ev.source AND (j->>'importId')::uuid=ev.import_id;
   IF NOT FOUND OR ev.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' OR src->>'freshness' IS DISTINCT FROM 'FRESH' THEN RAISE EXCEPTION 'S6aq unbound historical pair';END IF;
   CONTINUE;
  END IF;
  SELECT j INTO src FROM jsonb_array_elements(CASE WHEN ev.kind IN ('N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q','CRAWLSEO_COMPLETION','LIGHTHOUSE_REPORT_META') THEN v082_sources ELSE v078_sources END) j WHERE j->>'source'=ev.source AND (j->>'importId')::uuid=ev.import_id;
  IF NOT FOUND OR ev.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' THEN RAISE EXCEPTION 'S6m unbound historical evidence';END IF;
 END LOOP;
 FOR r IN SELECT * FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) LOOP
  IF r.catalog_version IS DISTINCT FROM pl.catalog_version OR NOT s1_fixture_code_list_valid(r.reason_codes,1,32,'^[A-Z0-9_]{1,64}$') OR NOT s1_fixture_code_list_valid(r.missing_sources,0,32,'^[A-Z0-9_.-]{1,64}$')
   OR jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids)
   OR r.matched_evidence_count<>jsonb_array_length(r.evidence_ids)+r.omitted_evidence_count THEN RAISE EXCEPTION 'S6m historical result shape';END IF;
  n:=jsonb_array_length(r.evidence_ids);
  IF pl.evaluator_revision='stored-import-evaluator-v41' AND r.rule_id='N-08' THEN PERFORM s6as_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind='SERP_N08_ORGANIC_ROW') THEN RAISE EXCEPTION 'S6as candidate evidence only for active N08';END IF;

  IF v084_rev='stored-import-evaluator-v40' AND r.rule_id='N-12' THEN PERFORM s6ar_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind IN ('GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW')) THEN RAISE EXCEPTION 'S6ar paired evidence only for active N12';END IF;
  IF v083_rev='stored-import-evaluator-v39' AND r.rule_id IN ('M-24','M-X3') THEN PERFORM s6aq_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind='HAR_HTTP_COMPARISON_PAIR' OR e.source='HAR_HTTP_COMPARISON_OWNER') THEN RAISE EXCEPTION 'S6aq evidence only for selected new rule';END IF;
  IF v082_rev='stored-import-evaluator-v38' AND r.rule_id='N-09' THEN PERFORM s6ao_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind IN ('N09_GSC_SEED','N09_GSC_QUERY','N09_SERP_Q')) THEN RAISE EXCEPTION 'S6ao evidence only for N09';END IF;
  IF v082_rev IN ('stored-import-evaluator-v37','stored-import-evaluator-v38') AND r.rule_id='S-07' THEN PERFORM s6an_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind='LIGHTHOUSE_REPORT_META') THEN RAISE EXCEPTION 'S6an metadata evidence only for S07';END IF;
  IF v078_active AND r.rule_id='S-17' THEN PERFORM s6am_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind='CRAWLSEO_COMPLETION') THEN RAISE EXCEPTION 'S6am completion evidence only for active S17';END IF;
  IF v078_rev='stored-import-evaluator-v35' AND r.rule_id='F-09' THEN
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
   IF r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM f09_expected->>'verdict' OR r.reason_codes IS DISTINCT FROM f09_expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM f09_expected->'missingSources'
   OR r.matched_evidence_count IS DISTINCT FROM (f09_expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (f09_expected->>'omitted')::int OR actual_refs IS DISTINCT FROM f09_expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM n
   OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6al exact ordered retained pairs';END IF;
   CONTINUE;
  END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW')) THEN RAISE EXCEPTION 'S6al paired physical evidence only for active F09';END IF;
  IF v078_rev IN ('stored-import-evaluator-v34','stored-import-evaluator-v35') AND r.rule_id='S-06' THEN
   -- All physical rows were scope/digest checked above. Reuse this boundary's
   -- locally derived expected union (not a caller value or cross-transaction cache).
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
   IF r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM ai_expected->>'verdict'
   OR r.reason_codes IS DISTINCT FROM ai_expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM ai_expected->'missingSources'
   OR r.matched_evidence_count IS DISTINCT FROM (ai_expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (ai_expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM ai_expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM n
   OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ak exact retained AI PAGE rows';END IF;
   CONTINUE;
  END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind='GSC_AI_PAGE_ROW') THEN RAISE EXCEPTION 'S6ak AI PAGE evidence only for active S-06';END IF;
  IF v078_rev IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND r.rule_id='N-04' THEN
   -- All physical rows were scope/digest checked above. Reuse this boundary's
   -- locally derived expected union (not a caller value or cross-transaction cache).
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
   IF r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM feature_expected->>'verdict'
   OR r.reason_codes IS DISTINCT FROM feature_expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM feature_expected->'missingSources'
   OR r.matched_evidence_count IS DISTINCT FROM (feature_expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (feature_expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM feature_expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM n
   OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6aj exact retained SERP feature blocks';END IF;
   CONTINUE;
  END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.kind='SERP_FEATURE_BLOCK') THEN RAISE EXCEPTION 'S6aj feature blocks only for active N-04';END IF;
  IF v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND r.rule_id='N-15' THEN
   -- All physical rows were scope/digest checked above. Reuse this boundary's
   -- locally derived expected union (not a caller value or cross-transaction cache).
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
   IF r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM member_expected->>'verdict'
   OR r.reason_codes IS DISTINCT FROM member_expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM member_expected->'missingSources'
   OR r.matched_evidence_count IS DISTINCT FROM (member_expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (member_expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM member_expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM n
   OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ai exact retained SERP member ranks';END IF;
   CONTINUE;
  END IF;
  IF v078_rev IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND r.rule_id='N-14' THEN
   -- All physical rows were scope/digest checked above. Reuse this boundary's
   -- locally derived expected union (not a caller value or cross-transaction cache).
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
   IF r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM host_expected->>'verdict'
   OR r.reason_codes IS DISTINCT FROM host_expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM host_expected->'missingSources'
   OR r.matched_evidence_count IS DISTINCT FROM (host_expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (host_expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM host_expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM n
   OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ah exact retained SERP host inventory';END IF;
   CONTINUE;
  END IF;
  IF v078_rev IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') AND r.rule_id='N-03' THEN
   -- All physical rows were scope/digest checked above. Reuse this boundary's
   -- locally derived expected union (not a caller value or cross-transaction cache).
   SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
   IF r.status IS DISTINCT FROM 'COMPLETED' OR r.complete IS DISTINCT FROM false OR r.verdict IS DISTINCT FROM corpus_expected->>'verdict'
   OR r.reason_codes IS DISTINCT FROM corpus_expected->'reasonCodes' OR r.missing_sources IS DISTINCT FROM corpus_expected->'missingSources'
   OR r.matched_evidence_count IS DISTINCT FROM (corpus_expected->>'matched')::int OR r.omitted_evidence_count IS DISTINCT FROM (corpus_expected->>'omitted')::int
   OR actual_refs IS DISTINCT FROM corpus_expected->'refs' OR jsonb_array_length(actual_refs) IS DISTINCT FROM n
   OR r.serp_witness_groups IS NOT NULL OR r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.browser_witness_groups IS NOT NULL OR r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6ag exact retained SERP overlap';END IF;
   CONTINUE;
  END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='SERP_ADVANCED_CORPUS_OWNER' OR e.kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS')) THEN
   IF v078_rev IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35') THEN RAISE EXCEPTION 'S6ai corpus evidence only for selected N-03/N-14/N-15';ELSIF v078_rev='stored-import-evaluator-v31' THEN RAISE EXCEPTION 'S6ah corpus evidence only for selected N-03/N-14';ELSE RAISE EXCEPTION 'S6ag corpus evidence only for selected V30 N-03';END IF;
  END IF;
  IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' AND r.rule_id='N-01' THEN PERFORM s6af_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ag_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v29' AND (r.rule_id<>'N-07' OR NOT compatible_n07) AND EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='GSC_QUERY_CSV' AND e.kind='QUERY') THEN RAISE EXCEPTION 'S6af unexpected query evidence in prior rule';END IF;
  IF s6aa_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v23' AND r.rule_id='S-02' THEN PERFORM s6z_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='CANONRY_AGENT_JOURNEY_OWNER') THEN RAISE EXCEPTION 'S6z unexpected journey evidence in prior rule';END IF;
  IF s6af_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v28' AND r.rule_id='N-26' THEN PERFORM s6ae_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ae_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v27' AND r.rule_id='M-63' THEN PERFORM s6ad_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ad_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v26' AND r.rule_id='M-56' THEN PERFORM s6ac_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ac_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v25' AND r.rule_id='N-10' THEN PERFORM s6ab_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ab_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v24' AND r.rule_id='M-70' THEN PERFORM s6aa_rule_proof(pl,r);CONTINUE;END IF;
  IF s6z_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v22' AND r.rule_id='S-01' THEN PERFORM s6y_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='ELMO_AUDIT_MANIFEST_OWNER') THEN RAISE EXCEPTION 'S6y unexpected manifest evidence in prior rule';END IF;
  IF s6y_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v21' AND r.rule_id='M-68' THEN PERFORM s6x_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='HAR_VIDEO_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6x unexpected video evidence in prior rule';END IF;
  IF s6x_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v20' AND r.rule_id='F-06' THEN PERFORM s6w_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='ELMO_ARTICLE_PASSAGES_OWNER') THEN RAISE EXCEPTION 'S6w unexpected article_passages evidence in prior rule';END IF;
  IF s6w_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v19' AND r.rule_id='M-66' THEN PERFORM s6v_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='ELMO_AGENT_READINESS_OWNER') THEN RAISE EXCEPTION 'S6v unexpected readiness evidence in prior rule';END IF;
  IF s6v_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v18' AND r.rule_id='M-65' THEN PERFORM s6t_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='CANONRY_TRAFFIC_EVENTS_OWNER') THEN RAISE EXCEPTION 'S6t unexpected traffic evidence in prior rule';END IF;
  IF s6t_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v17' AND r.rule_id='M-07' THEN PERFORM s6s_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='HAR_IMAGE_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6s unexpected HAR evidence in prior rule';END IF;
  IF s6s_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v16' AND r.rule_id='M-X8' THEN PERFORM s6r_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='LIGHTHOUSE_DELIVERY_OWNER') THEN RAISE EXCEPTION 'S6r unexpected delivery evidence in prior rule';END IF;
  IF s6r_prior_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v15' AND r.rule_id='S-12' THEN PERFORM s6q_rule_proof(pl,r);CONTINUE;END IF;
  IF s6r_prior_outer_revision(v078_rev,v078_rules) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') AND s6p_rule(r.rule_id) THEN PERFORM s6p_rule_proof(pl,r);CONTINUE;END IF;
  IF r.serp_witness_groups IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='SERP_ADVANCED_OWNER') THEN RAISE EXCEPTION 'S6p unexpected SERP witness in prior rule';END IF;
  IF s6p_outer_revision(v078_rev,v078_rules)='stored-import-evaluator-v13' AND s6o_rule(r.rule_id) THEN PERFORM s6o_rule_proof(pl,r);CONTINUE;END IF;
  IF r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6o unexpected group for prior rule';END IF;
  IF s6n_browser_rule(s6p_browser_revision(v078_rev,v078_rules),r.rule_id) THEN PERFORM s6m_rule_proof(pl,r);CONTINUE;END IF;
  IF r.browser_witness_groups IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='BROWSER_COMPARISON_REPORT') THEN RAISE EXCEPTION 'S6m browser witness in old rule';END IF;
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',row_ref.source,'importId',row_ref.import_id,'kind',row_ref.kind,'ordinal',row_ref.ordinal) ORDER BY ids.ordinality),'[]'::jsonb) INTO actual_refs
    FROM jsonb_array_elements_text(r.evidence_ids) WITH ORDINALITY ids(id,ordinality)
    JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(w,pid,rr.id,ids.id::uuid);
  IF jsonb_array_length(actual_refs)<>n THEN RAISE EXCEPTION 'S6m missing/cross-run legacy evidence';END IF;
  expected:=NULL;
  IF r.rule_id='F-17' AND s6m_prior_revision(pl)='stored-import-evaluator-v10' THEN expected:=s6l_expected(pl,r.rule_id);
  ELSIF s6k_new_rule(r.rule_id) THEN expected:=s6k_expected(pl,r.rule_id);
  ELSIF s6j_new_rule(r.rule_id) THEN expected:=s6j_expected(pl,r.rule_id);
  ELSIF s6i_new_rule(r.rule_id) THEN expected:=s6i_expected(pl,r.rule_id);
  ELSIF s6h_new_rule(r.rule_id) THEN expected:=s6h_expected(pl,r.rule_id);
  ELSIF s6e_new_rule(r.rule_id) AND legacy_revision='stored-import-evaluator-v5' THEN expected:=s6e_expected(pl,r.rule_id);
  ELSIF s6d_new_rule(r.rule_id) AND legacy_revision IN ('stored-import-evaluator-v4','stored-import-evaluator-v5') THEN expected:=s6d_expected(pl,r.rule_id);
  END IF;
  IF expected IS NOT NULL THEN
   IF r.status<>'COMPLETED' OR r.complete OR r.verdict IS DISTINCT FROM expected->>'verdict' OR r.reason_codes IS DISTINCT FROM expected->'reasonCodes'
    OR r.missing_sources IS DISTINCT FROM expected->'missingSources' OR r.matched_evidence_count IS DISTINCT FROM (expected->>'matched')::int
    OR r.omitted_evidence_count IS DISTINCT FROM coalesce((expected->>'omitted')::int,0) OR actual_refs IS DISTINCT FROM expected->'refs'
    OR r.witness_groups IS DISTINCT FROM expected->'witnessGroups' OR r.joint_witness_groups IS DISTINCT FROM expected->'jointWitnessGroups'
    THEN RAISE EXCEPTION 'S6m legacy exact witness drift';END IF;
  ELSE
   -- Keep V1-3 generic output semantics and guards; Java also verifies its prior recorded projection.
   IF r.witness_groups IS NOT NULL OR r.joint_witness_groups IS NOT NULL OR r.complete THEN RAISE EXCEPTION 'S6m unexpected legacy group';END IF;
   IF NOT (s6_supported_rule(r.rule_id) OR (legacy_revision IN ('stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND r.rule_id='M-X7') OR (legacy_revision IN ('stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5') AND r.rule_id IN ('N-07','N-11'))) THEN
    IF r.status<>'SKIPPED' OR r.verdict<>'NO_DATA' OR n<>0 OR r.matched_evidence_count<>0 THEN RAISE EXCEPTION 'S6m unsupported historical verdict';END IF;
   ELSIF r.status<>'COMPLETED' THEN RAISE EXCEPTION 'S6m historical result status';END IF;
   IF (r.verdict IN ('FAIL','PARTIAL') AND n=0) OR (r.verdict='NO_DATA' AND (n<>0 OR r.matched_evidence_count<>0)) THEN RAISE EXCEPTION 'S6m legacy result completeness';END IF;
  END IF;
 END LOOP;
 RETURN true;
EXCEPTION WHEN lock_not_available THEN
 IF pl.evaluator_revision IN ('stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') THEN RAISE;END IF;
 RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_RESULT';
 WHEN OTHERS THEN
 IF SQLERRM='INVALID_STORED_SOURCE' OR SQLERRM='SOURCE_IMPORT_UNAVAILABLE' THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_RESULT';
END $$;

CREATE OR REPLACE FUNCTION s6_run_commit() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;
BEGIN
 SELECT * INTO p FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(NEW.workspace_id,NEW.project_id,NEW.plan_id);
 IF p.evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') THEN PERFORM s6m_run_proof(NEW.workspace_id,NEW.project_id,NEW.id);RETURN NULL;END IF;
 IF (SELECT count(*) FROM s6_stored_rule_result WHERE (workspace_id,project_id,run_id)=(NEW.workspace_id,NEW.project_id,NEW.id))<>jsonb_array_length(p.rule_ids)
 OR EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(NEW.workspace_id,NEW.project_id,NEW.id) AND NOT EXISTS(SELECT 1 FROM s6_stored_rule_result rr WHERE (rr.workspace_id,rr.project_id,rr.run_id)=(e.workspace_id,e.project_id,e.run_id) AND rr.evidence_ids ? e.id::text))
 OR (p.evaluator_revision='stored-import-evaluator-v10' AND s6l_prior_revision(p)<>'stored-import-evaluator-v9' AND (SELECT count(*) FROM s6_stored_evidence WHERE (workspace_id,project_id,run_id)=(NEW.workspace_id,NEW.project_id,NEW.id))>3500)
 OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND (SELECT count(*) FROM s6_stored_evidence WHERE (workspace_id,project_id,run_id)=(NEW.workspace_id,NEW.project_id,NEW.id))>3600)
 THEN RAISE EXCEPTION 'S6 incomplete atomic run';END IF;RETURN NULL;
END $$;

REVOKE ALL ON FUNCTION s6as_residual_rules(text,jsonb) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_prior_selections_allowed(jsonb,jsonb) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_residual_sources(text,jsonb,jsonb) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_prior_revision(s6_stored_plan) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_bound_serp(s6_stored_plan) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_candidate_rows(jsonb,text,jsonb) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_expected(s6_stored_plan) FROM PUBLIC;
REVOKE ALL ON FUNCTION s6as_rule_proof(s6_stored_plan,s6_stored_rule_result) FROM PUBLIC;
