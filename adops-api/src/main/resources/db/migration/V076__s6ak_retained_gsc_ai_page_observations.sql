-- V076 retained owner-declared Google AI Search PAGE observations (S-06); no native acquisition/index/total claim.
-- Independent V018 original proof and compact same-bound evidence leaf; no historical migration edits.
ALTER TABLE s6_stored_plan DROP CONSTRAINT s6_stored_plan_graph_policies_check;
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6_stored_plan_graph_policies_check CHECK(jsonb_typeof(graph_policies)='array' AND jsonb_array_length(graph_policies)<=CASE WHEN evaluator_revision IN ('stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN 5 ELSE 3 END);
ALTER TABLE s6_stored_plan DROP CONSTRAINT s6_stored_plan_evaluator_revision_check;
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6_stored_plan_evaluator_revision_check CHECK(evaluator_revision IN ('stored-import-evaluator-v1','stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND (evaluator_revision IN ('stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR graph_policies='[]'::jsonb));
ALTER TABLE s6_stored_plan DROP CONSTRAINT s6_stored_plan_joint_revision_check;
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6_stored_plan_joint_revision_check CHECK((evaluator_revision='stored-import-evaluator-v7' OR (evaluator_revision IN ('stored-import-evaluator-v8','stored-import-evaluator-v9','stored-import-evaluator-v10','stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND rule_ids ?| ARRAY['N-05','F-08']))=(joint_policies IS NOT NULL));
ALTER TABLE s6_stored_plan DROP CONSTRAINT s6l_elmo_policy_revision;
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6l_elmo_policy_revision CHECK((evaluator_revision='stored-import-evaluator-v10' OR (evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND rule_ids ? 'F-17'))=(elmo_leader_policy IS NOT NULL));
ALTER TABLE s6_stored_plan ADD CONSTRAINT s6ak_v34_required_rule CHECK(evaluator_revision<>'stored-import-evaluator-v34' OR rule_ids ? 'S-06');
ALTER TABLE s6_stored_evidence DROP CONSTRAINT s6_stored_evidence_kind_check;
ALTER TABLE s6_stored_evidence ADD CONSTRAINT s6_stored_evidence_kind_check CHECK(kind IN ('GSC_AI_PAGE_ROW','PAGE','ISSUE','SUMMARY','CRAWL','OBSERVATION','QUERY','LANDING','EDGE','QUERY_PAGE_DAY','LIGHTHOUSE_RESOURCE','LIGHTHOUSE_AUDIT','GA4_AI_REFERRAL_ROW','BROWSER_PROFILE','SERP_ROW','SERP_FEATURE_BLOCK','LIGHTHOUSE_DELIVERY_ROW','HAR_IMAGE_RESPONSE_ROW','CANONRY_TRAFFIC_ROW','ELMO_AGENT_READINESS_ROW','ELMO_ARTICLE_PASSAGE_ROW','HAR_VIDEO_RESPONSE_ROW','ELMO_AUDIT_MANIFEST_ROW','CANONRY_AGENT_EVENT_ROW','SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS') AND (kind<>'GSC_AI_PAGE_ROW' OR (source='GSC_PAGE_CSV' AND ordinal IS NOT NULL)) AND (kind<>'EDGE' OR source='CANONRY_GRAPH') AND ((kind='QUERY_PAGE_DAY')=(source='GSC_QUERY_PAGE_DAY_CSV')) AND (source<>'GSC_QUERY_PAGE_DAY_CSV' OR ordinal IS NOT NULL) AND ((kind IN ('LIGHTHOUSE_RESOURCE','LIGHTHOUSE_AUDIT'))=(source='LIGHTHOUSE_REPORT')) AND (source<>'LIGHTHOUSE_REPORT' OR ordinal IS NOT NULL) AND ((kind='GA4_AI_REFERRAL_ROW')=(source='GA4_AI_REFERRAL_CSV')) AND (source<>'GA4_AI_REFERRAL_CSV' OR ordinal IS NOT NULL) AND ((kind='BROWSER_PROFILE')=(source='BROWSER_COMPARISON_REPORT')) AND (source<>'BROWSER_COMPARISON_REPORT' OR ordinal IS NOT NULL) AND ((kind IN ('SERP_ROW','SERP_FEATURE_BLOCK'))=(source='SERP_ADVANCED_OWNER')) AND (source<>'SERP_ADVANCED_OWNER' OR ordinal IS NOT NULL) AND ((kind='LIGHTHOUSE_DELIVERY_ROW')=(source='LIGHTHOUSE_DELIVERY_OWNER')) AND (source<>'LIGHTHOUSE_DELIVERY_OWNER' OR ordinal IS NOT NULL) AND ((kind='HAR_IMAGE_RESPONSE_ROW')=(source='HAR_IMAGE_RESPONSE_OWNER')) AND (source<>'HAR_IMAGE_RESPONSE_OWNER' OR ordinal IS NOT NULL) AND ((kind='CANONRY_TRAFFIC_ROW')=(source='CANONRY_TRAFFIC_EVENTS_OWNER')) AND (source<>'CANONRY_TRAFFIC_EVENTS_OWNER' OR ordinal IS NOT NULL) AND ((kind='ELMO_AGENT_READINESS_ROW')=(source='ELMO_AGENT_READINESS_OWNER')) AND (source<>'ELMO_AGENT_READINESS_OWNER' OR ordinal IS NOT NULL) AND ((kind='ELMO_ARTICLE_PASSAGE_ROW')=(source='ELMO_ARTICLE_PASSAGES_OWNER')) AND (source<>'ELMO_ARTICLE_PASSAGES_OWNER' OR ordinal IS NOT NULL) AND ((kind='HAR_VIDEO_RESPONSE_ROW')=(source='HAR_VIDEO_RESPONSE_OWNER')) AND (source<>'HAR_VIDEO_RESPONSE_OWNER' OR ordinal IS NOT NULL) AND ((kind='ELMO_AUDIT_MANIFEST_ROW')=(source='ELMO_AUDIT_MANIFEST_OWNER')) AND (source<>'ELMO_AUDIT_MANIFEST_OWNER' OR ordinal IS NOT NULL) AND ((kind='CANONRY_AGENT_EVENT_ROW')=(source='CANONRY_AGENT_JOURNEY_OWNER')) AND (source<>'CANONRY_AGENT_JOURNEY_OWNER' OR ordinal IS NOT NULL) AND ((kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS'))=(source='SERP_ADVANCED_CORPUS_OWNER')) AND (source<>'SERP_ADVANCED_CORPUS_OWNER' OR ordinal IS NOT NULL));
ALTER TABLE s6_stored_evidence DROP CONSTRAINT s6_stored_evidence_ordinal_check;
ALTER TABLE s6_stored_evidence ADD CONSTRAINT s6_stored_evidence_ordinal_check CHECK(ordinal BETWEEN 1 AND CASE WHEN kind='GSC_AI_PAGE_ROW' THEN 1000 WHEN kind='SERP_CORPUS_MEMBER_RANKS' THEN 10 WHEN kind='SERP_CORPUS_HOST' THEN 100 WHEN kind='SERP_CORPUS_PAIR' THEN 45 WHEN kind='CANONRY_AGENT_EVENT_ROW' THEN 100 WHEN kind='ELMO_AUDIT_MANIFEST_ROW' THEN 39 WHEN kind='HAR_VIDEO_RESPONSE_ROW' THEN 2000 WHEN kind='ELMO_ARTICLE_PASSAGE_ROW' THEN 100 WHEN kind='ELMO_AGENT_READINESS_ROW' THEN 100 WHEN kind='CANONRY_TRAFFIC_ROW' THEN 2000 WHEN kind='HAR_IMAGE_RESPONSE_ROW' THEN 2000 WHEN kind='LIGHTHOUSE_DELIVERY_ROW' THEN 1000 WHEN kind='SERP_FEATURE_BLOCK' THEN 500 WHEN kind='SERP_ROW' THEN 50000 WHEN kind='BROWSER_PROFILE' THEN 200 WHEN kind='LIGHTHOUSE_RESOURCE' THEN 1500 WHEN kind='LIGHTHOUSE_AUDIT' THEN 3 WHEN kind='GA4_AI_REFERRAL_ROW' THEN 1000 WHEN (source,kind) IN (('GSC_PAGE_CSV','PAGE'),('GSC_QUERY_CSV','QUERY'),('GA4_LANDING_CURRENT_CSV','LANDING'),('GA4_LANDING_BASELINE_CSV','LANDING'),('CANONRY_GRAPH','EDGE'),('GSC_QUERY_PAGE_DAY_CSV','QUERY_PAGE_DAY')) THEN 1000 ELSE 500 END);





CREATE FUNCTION s6ak_prior_outer_revision(revision text,rules jsonb) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision='stored-import-evaluator-v34' THEN 'stored-import-evaluator-v33' ELSE revision END
$$;

CREATE FUNCTION s6ak_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision='stored-import-evaluator-v34' THEN rules-'S-06' ELSE rules END
$$;

CREATE FUNCTION s6ak_prior_selections_allowed(rules jsonb,sources jsonb) RETURNS boolean LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE v7 boolean;DECLARE old_revision text;DECLARE old_count int;DECLARE v8 boolean;DECLARE effective_revision text;DECLARE legacy_count int;DECLARE v9 boolean;DECLARE old_source_count int;DECLARE v10 boolean;DECLARE prior_revision text;DECLARE base_revision text;DECLARE base_count int;DECLARE v11 boolean;DECLARE v12 boolean;DECLARE v13 boolean;DECLARE v14 boolean;DECLARE v15 boolean;DECLARE v16 boolean;DECLARE v17 boolean;DECLARE v18 boolean;DECLARE v19 boolean;DECLARE v20 boolean;DECLARE v21 boolean;DECLARE v22 boolean;DECLARE v23 boolean;DECLARE v24 boolean;DECLARE v25 boolean;DECLARE v26 boolean;DECLARE v27 boolean;DECLARE v33 boolean;DECLARE v33_rules jsonb;DECLARE v33_sources jsonb;DECLARE v32 boolean;DECLARE v32_rules jsonb;DECLARE v32_sources jsonb;DECLARE v31 boolean;DECLARE v31_rules jsonb;DECLARE v31_sources jsonb;DECLARE v30 boolean;DECLARE v30_rules jsonb;DECLARE v30_sources jsonb;DECLARE v29 boolean;DECLARE v29_rules jsonb;DECLARE v28 boolean;DECLARE v28_sources jsonb;DECLARE v28_rules jsonb;DECLARE v27_sources jsonb;DECLARE v27_rules jsonb;DECLARE v26_sources jsonb;DECLARE v26_rules jsonb;DECLARE v25_sources jsonb;DECLARE v25_rules jsonb;DECLARE prior_sources jsonb;DECLARE prior_rules jsonb;DECLARE journey_sources jsonb;DECLARE journey_rules jsonb;DECLARE manifest_sources jsonb;DECLARE manifest_rules jsonb;DECLARE video_sources jsonb;DECLARE video_rules jsonb;DECLARE passages_sources jsonb;DECLARE passages_rules jsonb;DECLARE readiness_sources jsonb;DECLARE readiness_rules jsonb;DECLARE traffic_sources jsonb;DECLARE traffic_rules jsonb;DECLARE har_residual_sources jsonb;DECLARE har_residual_rules jsonb;DECLARE prior_source_selection jsonb;DECLARE serp_revision text;DECLARE outer_rules jsonb;DECLARE outer_sources jsonb;DECLARE legacy_sources jsonb;DECLARE legacy_rules jsonb;
BEGIN
 -- Exact old repository top-level source-only conditions; no catalog/proof/policy lookup here.
 IF jsonb_typeof(rules) IS DISTINCT FROM 'array' OR jsonb_typeof(sources) IS DISTINCT FROM 'array' THEN RETURN false;END IF;
 IF jsonb_array_length(rules) NOT BETWEEN 1 AND 184 OR jsonb_array_length(sources) NOT BETWEEN 1 AND 23
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(rules) j WHERE jsonb_typeof(j) IS DISTINCT FROM 'string' OR NOT coalesce(j#>>'{}' ~ '^[A-Za-z0-9_-]{1,64}$',false))
 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(rules))<>jsonb_array_length(rules)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR j->>'source' NOT IN ('CRAWLSEO','CANONRY','OPENSEO','ELMO','GSC_PAGE_CSV','GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV','CANONRY_GRAPH','GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER') OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string' OR NOT coalesce(j->>'importId'~*'^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$',false)) THEN RETURN false;END IF;
 IF (SELECT count(DISTINCT j->>'source') FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources)
 OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources) THEN RETURN false;END IF;
 -- Exact short path for the released pure C/F-top and N01-only gates: no legacy source can survive.
 -- This is a source-selection predicate only. All full actual proof is still independent.
 IF jsonb_array_length(rules-ARRAY['N-04','N-03','N-14','N-15'])=0 THEN
  IF rules ?| ARRAY['N-03','N-14','N-15'] THEN
   IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN RETURN false;END IF;
   RETURN NOT EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'<>'SERP_ADVANCED_CORPUS_OWNER' AND (NOT rules ? 'N-04' OR j->>'source'<>'SERP_ADVANCED_OWNER'));
  END IF;
  RETURN jsonb_array_length(sources)=1 AND sources->0->>'source'='SERP_ADVANCED_OWNER';
 END IF;
 IF rules='["N-01"]'::jsonb THEN RETURN jsonb_array_length(sources)=1 AND sources->0->>'source'='GSC_QUERY_CSV';END IF;
 IF jsonb_array_length(sources)>(CASE WHEN rules ?| ARRAY['N-04','N-15','N-14','N-03'] THEN 23 WHEN rules ?| ARRAY['N-01','N-26','M-63','M-56','N-10','M-70','S-02'] THEN 22 WHEN rules ? 'S-01' THEN 21 WHEN rules ? 'M-68' THEN 20 WHEN rules ? 'F-06' THEN 19 WHEN rules ? 'M-66' THEN 18 WHEN rules ? 'M-65' THEN 17 WHEN rules ? 'M-07' THEN 16 WHEN rules ? 'M-X8' THEN 15 WHEN rules ?| ARRAY['S-12','N-44','N-45','N-46'] THEN 14 WHEN rules ?| ARRAY['M-76','F-12','N-43','M-23','M-18','M-19','M-25'] THEN 13 WHEN rules ? 'M-V7' THEN 12 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(rules) j WHERE s6j_new_rule(j)) THEN 11 WHEN rules ?| ARRAY['N-05','F-08'] THEN 10 ELSE 9 END) THEN RETURN false;END IF;
 IF NOT (rules ?| ARRAY['N-03','N-14','N-15']) AND EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN RETURN false;END IF;
 -- Source-only graph cap from old repository (no graph policies examined).
 IF NOT (rules ?| ARRAY['N-17','F-07'] OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(rules) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='CANONRY_GRAPH'))
 AND (SELECT count(*) FROM jsonb_array_elements(sources) j WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER'))>8 THEN RETURN false;END IF;
 v33:=rules ? 'N-04';
 v33_rules:=s6aj_residual_rules(CASE WHEN v33 THEN 'stored-import-evaluator-v33' ELSE 'stored-import-evaluator-v32' END,rules);
 v33_sources:=s6aj_residual_sources(CASE WHEN v33 THEN 'stored-import-evaluator-v33' ELSE 'stored-import-evaluator-v32' END,rules,sources);
 IF v33 AND ((jsonb_array_length(rules-ARRAY['N-04','N-44','N-45','N-46','S-12'])=0 AND (jsonb_array_length(sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) OR (jsonb_array_length(v33_rules)>0 AND jsonb_array_length(v33_sources)=0)) THEN RETURN false;END IF;
 v32:=v33_rules ? 'N-15';
 v32_rules:=s6ai_residual_rules(CASE WHEN v32 THEN 'stored-import-evaluator-v32' ELSE 'stored-import-evaluator-v31' END,v33_rules);
 v32_sources:=s6ai_residual_sources(CASE WHEN v32 THEN 'stored-import-evaluator-v32' ELSE 'stored-import-evaluator-v31' END,v33_rules,v33_sources);
 IF v32 AND ((jsonb_array_length(v32_rules)=0 AND (jsonb_array_length(v33_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v33_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(v32_rules)>0 AND jsonb_array_length(v32_sources)=0)) THEN RETURN false;END IF;
 v31:=v32_rules ? 'N-14';
 v31_rules:=s6ah_residual_rules(CASE WHEN v31 THEN 'stored-import-evaluator-v31' ELSE 'stored-import-evaluator-v30' END,v32_rules);
 v31_sources:=s6ah_residual_sources(CASE WHEN v31 THEN 'stored-import-evaluator-v31' ELSE 'stored-import-evaluator-v30' END,v32_rules,v32_sources);
 v30:=v31_rules ? 'N-03';
 IF NOT (v30 OR v31 OR v32) AND jsonb_array_length(sources)>22 THEN RETURN false;END IF;
 IF v31 AND ((jsonb_array_length(v31_rules)=0 AND (jsonb_array_length(v32_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v32_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(v31_rules)>0 AND jsonb_array_length(v31_sources)=0)) THEN RETURN false;END IF;
 v30_rules:=s6ag_residual_rules(CASE WHEN v30 THEN 'stored-import-evaluator-v30' ELSE 'stored-import-evaluator-v29' END,v31_rules);
 v30_sources:=s6ag_residual_sources(CASE WHEN v30 THEN 'stored-import-evaluator-v30' ELSE 'stored-import-evaluator-v29' END,v31_sources);
 IF jsonb_array_length(v30_sources)>22 OR (NOT (v30 OR v31 OR v32) AND EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))
 OR (v30 AND ((jsonb_array_length(v30_rules)=0 AND (jsonb_array_length(v31_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v31_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(v30_rules)>0 AND jsonb_array_length(v30_sources)=0))) THEN RETURN false;END IF;
 v29:=v30_rules ? 'N-01';
 v29_rules:=s6af_residual_rules(CASE WHEN v29 THEN 'stored-import-evaluator-v29' ELSE 'stored-import-evaluator-v28' END,v30_rules);
 IF v29 AND jsonb_array_length(v29_rules)=0 AND (jsonb_array_length(v30_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v30_sources) j WHERE j->>'source'='GSC_QUERY_CSV')) THEN RETURN false;END IF;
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
 IF v28 AND ((jsonb_array_length(v28_rules)=0 AND (jsonb_array_length(v30_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v30_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v28_rules)>0 AND jsonb_array_length(v28_sources)=0)) THEN RETURN false;END IF;
 v27:=v29_rules ? 'M-63';
 v27_rules:=s6ad_residual_rules(CASE WHEN v27 THEN 'stored-import-evaluator-v27' ELSE 'stored-import-evaluator-v26' END,v28_rules);
 v27_sources:=s6ad_residual_sources(CASE WHEN v27 THEN 'stored-import-evaluator-v27' ELSE 'stored-import-evaluator-v26' END,v28_rules,v28_sources);
 IF v27 AND ((jsonb_array_length(v27_rules)=0 AND (jsonb_array_length(v28_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v28_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v27_rules)>0 AND jsonb_array_length(v27_sources)=0)) THEN RETURN false;END IF;
 v26:=v29_rules ? 'M-56';
 v26_rules:=s6ac_residual_rules(CASE WHEN v26 THEN 'stored-import-evaluator-v26' ELSE 'stored-import-evaluator-v25' END,v27_rules);
 v26_sources:=s6ac_residual_sources(CASE WHEN v26 THEN 'stored-import-evaluator-v26' ELSE 'stored-import-evaluator-v25' END,v27_rules,v27_sources);
 IF v26 AND ((jsonb_array_length(v26_rules)=0 AND (jsonb_array_length(v27_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v27_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v26_rules)>0 AND jsonb_array_length(v26_sources)=0)) THEN RETURN false;END IF;
 v25:=v29_rules ? 'N-10';
 v25_rules:=s6ab_residual_rules(CASE WHEN v25 THEN 'stored-import-evaluator-v25' ELSE 'stored-import-evaluator-v24' END,v26_rules);
 v25_sources:=s6ab_residual_sources(CASE WHEN v25 THEN 'stored-import-evaluator-v25' ELSE 'stored-import-evaluator-v24' END,v26_rules,v26_sources);
 IF v25 AND ((jsonb_array_length(v25_rules)=0 AND (jsonb_array_length(v26_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v26_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v25_rules)>0 AND jsonb_array_length(v25_sources)=0)) THEN RETURN false;END IF;
 prior_rules:=s6aa_residual_rules(CASE WHEN v24 THEN 'stored-import-evaluator-v24' ELSE 'stored-import-evaluator-v23' END,v25_rules);
 prior_sources:=s6aa_residual_sources(CASE WHEN v24 THEN 'stored-import-evaluator-v24' ELSE 'stored-import-evaluator-v23' END,v25_rules,v25_sources);
 IF v24 AND ((jsonb_array_length(prior_rules)=0 AND (jsonb_array_length(v25_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v25_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(prior_rules)>0 AND jsonb_array_length(prior_sources)=0)) THEN RETURN false;END IF;
 serp_revision:=CASE WHEN v23 THEN 'stored-import-evaluator-v23' WHEN v22 THEN 'stored-import-evaluator-v22' WHEN v21 THEN 'stored-import-evaluator-v21' WHEN v20 THEN 'stored-import-evaluator-v20' WHEN v19 THEN 'stored-import-evaluator-v19' WHEN v18 THEN 'stored-import-evaluator-v18' WHEN v17 THEN 'stored-import-evaluator-v17' WHEN v16 THEN 'stored-import-evaluator-v16' WHEN v15 THEN 'stored-import-evaluator-v15' WHEN v14 THEN 'stored-import-evaluator-v14' ELSE 'stored-import-evaluator-v13' END;
 journey_sources:=s6z_residual_sources(serp_revision,prior_sources);journey_rules:=s6z_residual_rules(serp_revision,prior_rules);
 IF (NOT v23 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER'))
 OR (v23 AND ((jsonb_array_length(journey_rules)=0 AND (jsonb_array_length(prior_sources)<>1 OR jsonb_array_length(journey_sources)<>0)) OR (jsonb_array_length(journey_rules)>0 AND jsonb_array_length(journey_sources)=0))) THEN RETURN false;END IF;
 manifest_sources:=s6y_residual_sources(serp_revision,prior_sources);manifest_rules:=s6y_residual_rules(serp_revision,prior_rules);
 IF (NOT v22 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))
 OR (v22 AND ((jsonb_array_length(manifest_rules)=0 AND (jsonb_array_length(journey_sources)<>1 OR jsonb_array_length(manifest_sources)<>0)) OR (jsonb_array_length(manifest_rules)>0 AND jsonb_array_length(manifest_sources)=0))) THEN RETURN false;END IF;
 video_sources:=s6x_residual_sources(serp_revision,prior_sources);video_rules:=s6x_residual_rules(serp_revision,prior_rules);
 IF (NOT v21 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER'))
 OR (v21 AND ((jsonb_array_length(video_rules)=0 AND (jsonb_array_length(manifest_sources)<>1 OR jsonb_array_length(video_sources)<>0)) OR (jsonb_array_length(video_rules)>0 AND jsonb_array_length(video_sources)=0))) THEN RETURN false;END IF;
 passages_sources:=s6w_residual_sources(serp_revision,prior_sources);passages_rules:=s6w_residual_rules(serp_revision,prior_rules);
 IF (NOT v20 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER'))
 OR (v20 AND ((jsonb_array_length(passages_rules)=0 AND (jsonb_array_length(video_sources)<>1 OR jsonb_array_length(passages_sources)<>0)) OR (jsonb_array_length(passages_rules)>0 AND jsonb_array_length(passages_sources)=0))) THEN RETURN false;END IF;
 readiness_sources:=s6v_residual_sources(serp_revision,prior_sources);readiness_rules:=s6v_residual_rules(serp_revision,prior_rules);
 IF (NOT v19 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER'))
 OR (v19 AND ((jsonb_array_length(readiness_rules)=0 AND (jsonb_array_length(passages_sources)<>1 OR jsonb_array_length(readiness_sources)<>0)) OR (jsonb_array_length(readiness_rules)>0 AND jsonb_array_length(readiness_sources)=0))) THEN RETURN false;END IF;
 traffic_sources:=s6t_residual_sources(serp_revision,prior_sources);traffic_rules:=s6t_residual_rules(serp_revision,prior_rules);
 IF (NOT v18 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER'))
 OR (v18 AND ((jsonb_array_length(traffic_rules)=0 AND (jsonb_array_length(readiness_sources)<>1 OR jsonb_array_length(traffic_sources)<>0)) OR (jsonb_array_length(traffic_rules)>0 AND jsonb_array_length(traffic_sources)=0))) THEN RETURN false;END IF;
 har_residual_sources:=s6s_residual_sources(serp_revision,prior_sources);
 har_residual_rules:=CASE WHEN v17 THEN traffic_rules-'M-07' ELSE traffic_rules END;
 IF (NOT v17 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER'))
 OR (v17 AND ((jsonb_array_length(har_residual_rules)=0 AND (jsonb_array_length(traffic_sources)<>1 OR jsonb_array_length(har_residual_sources)<>0)) OR (jsonb_array_length(har_residual_rules)>0 AND jsonb_array_length(har_residual_sources)=0))) THEN RETURN false;END IF;
 prior_source_selection:=s6r_residual_sources(serp_revision,prior_sources);
 IF (NOT v16 AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER'))
 OR (v16 AND ((jsonb_array_length(har_residual_rules-'M-X8')=0 AND (jsonb_array_length(har_residual_sources)<>1 OR jsonb_array_length(prior_source_selection)<>0)) OR (jsonb_array_length(har_residual_rules-'M-X8')>0 AND jsonb_array_length(prior_source_selection)=0))) THEN RETURN false;END IF;
 outer_rules:=s6p_residual_rules(serp_revision,prior_rules);
 outer_sources:=s6p_residual_sources(serp_revision,prior_sources);
 IF (NOT (v14 OR v15) AND (jsonb_array_length(prior_source_selection)>13 OR EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER')))
 OR ((v14 OR v15) AND jsonb_array_length(outer_rules)>0 AND jsonb_array_length(outer_sources)=0)
 OR ((v14 OR v15 OR v16 OR v17 OR v18 OR v19 OR v20 OR v21 OR v22 OR v23 OR v24 OR v25 OR v26 OR v27 OR v28 OR v29 OR v30 OR v31 OR v32 OR v33) AND (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources)) THEN RETURN false;END IF;
 v13:=outer_rules ?| ARRAY['M-76','F-12','N-43'];
 v12:=outer_rules ? 'M-23';
 v11:=v12 OR outer_rules ?| ARRAY['M-18','M-19','M-25'];
 legacy_rules:=CASE WHEN v11 THEN s6n_residual_rules(CASE WHEN v12 THEN 'stored-import-evaluator-v12' ELSE 'stored-import-evaluator-v11' END,outer_rules) ELSE outer_rules END;
 IF v13 THEN legacy_rules:=s6o_residual_rules('stored-import-evaluator-v13',legacy_rules);END IF;
 legacy_sources:=CASE WHEN v11 THEN s6m_residual_sources(outer_sources) ELSE outer_sources END;
 IF (v13 AND (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources)) OR (NOT v11 AND (jsonb_array_length(outer_sources)>12 OR EXISTS(SELECT 1 FROM jsonb_array_elements(outer_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT'))) OR
    (v11 AND ((jsonb_array_length(legacy_rules)>0 AND jsonb_array_length(legacy_sources)=0)
      OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources))) THEN RETURN false;END IF;
 v10:=legacy_rules ? 'F-17';
 v9:=EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6k_new_rule(j));
 SELECT count(*)::int INTO old_source_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'<>'GA4_AI_REFERRAL_CSV';
 IF (NOT v9 AND (jsonb_array_length(legacy_sources)>11 OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GA4_AI_REFERRAL_CSV'))) OR old_source_count>11 THEN RETURN false;END IF;
 IF v9 AND (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(legacy_sources) j)<>jsonb_array_length(legacy_sources) THEN RETURN false;END IF;
 v8:=EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6j_new_rule(j));
 v7:=EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6i_new_rule(j));
 IF NOT v8 AND (old_source_count>10 OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT')) THEN RETURN false;END IF;
 SELECT count(*)::int INTO legacy_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV');
 IF NOT v7 AND (legacy_count>9 OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV')) THEN RETURN false;END IF;
 IF v7 AND legacy_count>10 THEN RETURN false;END IF;
 effective_revision:=CASE WHEN v9 THEN s6k_legacy_revision(legacy_rules,legacy_sources,false,true,true) WHEN v8 THEN s6j_legacy_revision(legacy_rules,legacy_sources,true,true) WHEN v7 THEN 'stored-import-evaluator-v7' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6h_new_rule(j)) THEN 'stored-import-evaluator-v6' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(legacy_rules) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3' WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END;
 IF v10 OR v11 OR v13 OR v14 OR v15 OR v16 OR v17 OR v18 OR v19 OR v20 OR v21 OR v22 OR v23 OR v24 OR v25 OR v26 OR v27 OR v28 OR v29 OR v30 OR v31 OR v32 OR v33 THEN
   prior_revision:=CASE WHEN v9 THEN 'stored-import-evaluator-v9' WHEN v8 THEN 'stored-import-evaluator-v8' ELSE effective_revision END;
   base_revision:=s6k_legacy_revision(legacy_rules-'F-17',legacy_sources,false,false,false);
   SELECT count(*)::int INTO base_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('GA4_AI_REFERRAL_CSV','LIGHTHOUSE_REPORT','GSC_QUERY_PAGE_DAY_CSV','CANONRY_GRAPH');
   IF jsonb_array_length(legacy_sources)>(CASE prior_revision WHEN 'stored-import-evaluator-v9' THEN 12 WHEN 'stored-import-evaluator-v8' THEN 11 WHEN 'stored-import-evaluator-v7' THEN 10 WHEN 'stored-import-evaluator-v6' THEN 9 WHEN 'stored-import-evaluator-v5' THEN 9 WHEN 'stored-import-evaluator-v4' THEN 8 WHEN 'stored-import-evaluator-v3' THEN 8 WHEN 'stored-import-evaluator-v2' THEN 5 ELSE 4 END)
    OR base_count>(CASE base_revision WHEN 'stored-import-evaluator-v5' THEN 8 WHEN 'stored-import-evaluator-v4' THEN 8 WHEN 'stored-import-evaluator-v3' THEN 8 WHEN 'stored-import-evaluator-v2' THEN 5 ELSE 4 END) THEN RETURN false;END IF;
 END IF;
 -- Exact old source-only graph/legacy cap from the creation guard; policies still validated independently.
 IF v7 THEN
  old_revision:=CASE WHEN v9 THEN s6k_legacy_revision(legacy_rules,legacy_sources,false,false,true) WHEN v8 THEN s6j_legacy_revision(legacy_rules,legacy_sources,false,true) ELSE s6i_legacy_revision(legacy_rules,legacy_sources,true) END;
  SELECT count(*)::int INTO old_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV');
  IF old_count>9 OR (old_revision NOT IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') AND old_count>8) THEN RETURN false;END IF;
 ELSIF effective_revision NOT IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') AND legacy_count>8 THEN RETURN false;END IF;
 RETURN true;
END $$;

-- Retain-first source-only projection. Frozen metadata is retained verbatim; only exact pairs are tested.
CREATE FUNCTION s6ak_residual_sources(revision text,rules jsonb,sources jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE old_rules jsonb;selections jsonb;reduced jsonb;reduced_selections jsonb;
BEGIN
 IF revision<>'stored-import-evaluator-v34' THEN RETURN sources;END IF;
 IF jsonb_typeof(rules) IS DISTINCT FROM 'array' OR NOT rules ? 'S-06' OR jsonb_typeof(sources) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S6ak invalid selection shape';END IF;
 IF jsonb_array_length(sources) NOT BETWEEN 1 AND (CASE WHEN rules ?| ARRAY['N-03','N-14','N-15'] THEN 23 ELSE 22 END)
 OR EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE jsonb_typeof(j) IS DISTINCT FROM 'object' OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR j->>'source' NOT IN ('CRAWLSEO','CANONRY','OPENSEO','ELMO','GSC_PAGE_CSV','GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV','CANONRY_GRAPH','GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER') OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string' OR NOT coalesce(j->>'importId'~*'^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$',false)) THEN RAISE EXCEPTION 'S6ak invalid selection shape';END IF;
 IF (SELECT count(DISTINCT j->>'source') FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources)
 OR (SELECT count(DISTINCT (j->>'importId')::uuid) FROM jsonb_array_elements(sources) j)<>jsonb_array_length(sources) THEN RAISE EXCEPTION 'S6ak duplicate selected source';END IF;
 old_rules:=s6ak_residual_rules(revision,rules);
 IF jsonb_array_length(old_rules)=0 THEN
  IF jsonb_array_length(sources)<>1 OR sources->0->>'source' IS DISTINCT FROM 'GSC_PAGE_CSV' THEN RAISE EXCEPTION 'S6ak required PAGE source';END IF;
  RETURN '[]'::jsonb;
 END IF;
 SELECT jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord) INTO selections FROM jsonb_array_elements(sources) WITH ORDINALITY t(j,ord);
 IF s6ak_prior_selections_allowed(old_rules,selections) THEN RETURN sources;END IF;
 SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb),coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb)
 INTO reduced,reduced_selections FROM jsonb_array_elements(sources) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'GSC_PAGE_CSV';
 IF jsonb_array_length(reduced)<jsonb_array_length(sources) AND s6ak_prior_selections_allowed(old_rules,reduced_selections) THEN RETURN reduced;END IF;
 RAISE EXCEPTION 'S6ak invalid residual source selection';
END $$;

CREATE OR REPLACE FUNCTION s6aj_prior_outer_revision(revision text,rules jsonb) RETURNS text LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE prior_revision text;
BEGIN
 prior_revision:=s6ak_prior_outer_revision(revision,rules);
 RETURN CASE WHEN prior_revision='stored-import-evaluator-v33' THEN 'stored-import-evaluator-v32' ELSE prior_revision END;
END $$;

CREATE OR REPLACE FUNCTION s6aj_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6ak_residual_rules(revision,rules)-'N-04' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6aj_residual_sources(revision text,rules jsonb,sources jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE prior_sources jsonb;
BEGIN
 prior_sources:=CASE WHEN revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(revision,rules,sources) ELSE sources END;
 RETURN CASE WHEN (revision='stored-import-evaluator-v33' OR (revision='stored-import-evaluator-v34' AND rules ? 'N-04')) AND NOT (rules-'N-04') ?| ARRAY['N-44','N-45','N-46','S-12'] THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(prior_sources) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'SERP_ADVANCED_OWNER') ELSE prior_sources END;
END $$;

CREATE OR REPLACE FUNCTION s6ai_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6aj_residual_rules(revision,rules)-'N-15' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6ai_residual_sources(revision text,rules jsonb,sources jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE prior_sources jsonb;
BEGIN
 prior_sources:=s6aj_residual_sources(revision,rules,sources);
 RETURN CASE WHEN revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND NOT (s6ai_residual_rules(revision,rules)) ?| ARRAY['N-14','N-03'] THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(prior_sources) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'SERP_ADVANCED_CORPUS_OWNER') ELSE prior_sources END;
END $$;

CREATE OR REPLACE FUNCTION s6ah_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6ai_residual_rules(revision,rules)-'N-14' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6ag_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6ah_residual_rules(revision,rules)-'N-03' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6ag_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(sources) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'SERP_ADVANCED_CORPUS_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6z_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6ag_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'CANONRY_AGENT_JOURNEY_OWNER') ELSE s6ag_residual_sources(revision,sources) END
$$;

CREATE OR REPLACE FUNCTION s6z_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6aa_residual_rules(revision,rules)-'S-02' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6y_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6z_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'ELMO_AUDIT_MANIFEST_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6y_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6z_residual_rules(revision,rules)-'S-01' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6x_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6y_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'HAR_VIDEO_RESPONSE_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6x_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6y_residual_rules(revision,rules)-'M-68' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6w_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6x_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'ELMO_ARTICLE_PASSAGES_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6w_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6x_residual_rules(revision,rules)-'F-06' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6v_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6w_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'ELMO_AGENT_READINESS_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6v_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6w_residual_rules(revision,rules)-'M-66' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6t_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6v_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'CANONRY_TRAFFIC_EVENTS_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6t_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6v_residual_rules(revision,rules)-'M-65' ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6s_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6t_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'HAR_IMAGE_RESPONSE_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6r_prior_outer_revision(revision text,rules jsonb) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision NOT IN ('stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN revision
 WHEN rules ? 'S-12' THEN 'stored-import-evaluator-v15'
 WHEN rules ?| ARRAY['N-44','N-45','N-46'] THEN 'stored-import-evaluator-v14'
 WHEN rules ?| ARRAY['M-76','F-12','N-43'] THEN 'stored-import-evaluator-v13'
 WHEN rules ? 'M-23' THEN 'stored-import-evaluator-v12'
 WHEN rules ?| ARRAY['M-18','M-19','M-25'] THEN 'stored-import-evaluator-v11'
 ELSE s6s_prior_outer_revision(revision,rules) END
$$;

CREATE OR REPLACE FUNCTION s6r_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6s_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'LIGHTHOUSE_DELIVERY_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6p_residual_rules(revision text,rules jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6t_residual_rules(revision,rules)) WITH ORDINALITY t(j,ord) WHERE NOT s6p_rule(j#>>'{}') AND NOT (revision IN ('stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND j#>>'{}'='S-12') AND NOT (revision IN ('stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND j#>>'{}'='M-X8') AND NOT (revision IN ('stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND j#>>'{}'='M-07')) ELSE rules END
$$;

CREATE OR REPLACE FUNCTION s6p_residual_sources(revision text,sources jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision IN ('stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN (SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(s6r_residual_sources(revision,sources)) WITH ORDINALITY t(j,ord) WHERE j->>'source'<>'SERP_ADVANCED_OWNER') ELSE sources END
$$;

CREATE OR REPLACE FUNCTION s6p_outer_revision(revision text,rules jsonb) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN revision NOT IN ('stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN revision
 WHEN rules ?| ARRAY['M-76','F-12','N-43'] THEN 'stored-import-evaluator-v13'
 WHEN rules ? 'M-23' THEN 'stored-import-evaluator-v12'
 WHEN rules ?| ARRAY['M-18','M-19','M-25'] THEN 'stored-import-evaluator-v11' ELSE 'stored-import-evaluator-v14' END
$$;

CREATE OR REPLACE FUNCTION s6m_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN p.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN p.evaluator_revision
 WHEN s6p_legacy_rules(p.evaluator_revision,p.rule_ids) ? 'F-17' THEN 'stored-import-evaluator-v10'
 WHEN s6p_legacy_rules(p.evaluator_revision,p.rule_ids) ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6p_legacy_rules(p.evaluator_revision,p.rule_ids)) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6p_legacy_rules(p.evaluator_revision,p.rule_ids)) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(s6p_legacy_rules(p.evaluator_revision,p.rule_ids),s6p_legacy_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,false,true) END
$$;

CREATE OR REPLACE FUNCTION s6l_prior_revision(p s6_stored_plan) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN s6m_prior_revision(p)<>'stored-import-evaluator-v10' THEN s6m_prior_revision(p)
 WHEN p.rule_ids ? 'M-V7' THEN 'stored-import-evaluator-v9'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(p.rule_ids) j WHERE s6j_new_rule(j)) THEN 'stored-import-evaluator-v8'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(p.rule_ids) j WHERE s6i_new_rule(j)) THEN 'stored-import-evaluator-v7'
 ELSE s6k_legacy_revision(
 CASE WHEN p.evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6p_legacy_rules(p.evaluator_revision,p.rule_ids)-'F-17' ELSE p.rule_ids-'F-17' END,
 CASE WHEN p.evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN s6p_legacy_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)) ELSE p.sources END,
 false,false,true) END
$$;

CREATE OR REPLACE FUNCTION s6h_legacy_revision(p s6_stored_plan) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT CASE WHEN s6l_prior_revision(p)='stored-import-evaluator-v9' THEN s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,false,false)
 WHEN s6l_prior_revision(p)='stored-import-evaluator-v8' THEN s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,false)
 WHEN s6l_prior_revision(p)='stored-import-evaluator-v7' THEN s6i_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false)
 WHEN s6l_prior_revision(p)<>'stored-import-evaluator-v6' THEN s6l_prior_revision(p)
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(p.evaluator_revision,p.rule_ids)) j WHERE s6e_new_rule(j)) OR EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END))) j WHERE j->>'source'='CANONRY_GRAPH') THEN 'stored-import-evaluator-v5'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements_text(s6ag_residual_rules(p.evaluator_revision,p.rule_ids)) j WHERE s6d_new_rule(j)) THEN 'stored-import-evaluator-v4'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END))) j WHERE j->>'source' IN ('GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV')) THEN 'stored-import-evaluator-v3'
 WHEN EXISTS(SELECT 1 FROM jsonb_array_elements(s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END))) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 'stored-import-evaluator-v2' ELSE 'stored-import-evaluator-v1' END
$$;

CREATE OR REPLACE FUNCTION s6m_plan_digest(p s6_stored_plan) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT encode(sha256(convert_to((
 jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',p.evaluator_revision,'workspaceId',p.workspace_id,'projectId',p.project_id,'planId',p.id,'createdBy',p.created_by,'configVersionId',p.config_version_id,'catalogVersionId',p.catalog_version,'createdEpoch',extract(epoch FROM p.created_at),'expiresEpoch',extract(epoch FROM p.expires_at),'ruleIds',p.rule_ids,'sources',p.sources,'maxAgeDays',p.max_age_days,'importantUrlSha256',p.important_url_sha256)
 ||CASE WHEN s6k_legacy_revision(s6p_legacy_rules(p.evaluator_revision,p.rule_ids)-'F-17',s6p_legacy_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,false,true) IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') THEN jsonb_build_object('graphPolicies',p.graph_policies) ELSE '{}'::jsonb END
 ||CASE WHEN p.rule_ids ?| ARRAY['N-05','F-08'] THEN jsonb_build_object('jointPolicies',p.joint_policies) ELSE '{}'::jsonb END
 ||CASE WHEN s6m_prior_revision(p)='stored-import-evaluator-v10' THEN jsonb_build_object('elmoLeaderPolicy',p.elmo_leader_policy) ELSE '{}'::jsonb END
 )::text,'UTF8')),'hex')
$$;

CREATE OR REPLACE FUNCTION s6j_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;data jsonb;audits jsonb;audit_row jsonb;refs jsonb:='[]';missing text[];reason text;audit_order int;total int;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR NOT (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),true,true,true)='stored-import-evaluator-v8')) OR NOT p.rule_ids ? rid OR s6j_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6j plan/rule binding';END IF;
 missing:=CASE rid
  WHEN 'M-13' THEN ARRAY['ACTUAL_TRANSFER_BYTES','INTERACTION_COVERAGE','TEMPLATE_BUDGET']
  WHEN 'M-14' THEN ARRAY['ACTUAL_TRANSFER_BYTES','INTERACTION_COVERAGE','RENDER_BLOCKING_DIAGNOSTICS','TEMPLATE_BUDGET']
  WHEN 'M-17' THEN ARRAY['ACTUAL_DISPLAYED_IMAGE_DIMENSIONS','ACTUAL_IMAGE_FORMAT','ACTUAL_NATURAL_IMAGE_DIMENSIONS','GALLERY_VIEWPORT_REVIEW','IMAGE_QUALITY_REVIEW']
  ELSE ARRAY['EXPECTED_TEMPLATE_DEVICE_INVENTORY','INDEPENDENT_TRANSFER_VALIDATION','UNCOVERED_TEMPLATE_DEVICE_MEASUREMENTS'] END;
 SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='LIGHTHOUSE_REPORT';
 IF src IS NOT NULL THEN
  data:=s6j_lighthouse_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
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

CREATE OR REPLACE FUNCTION s6i_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE; pol jsonb;src jsonb;source_data jsonb;rows_data jsonb;urls jsonb; item jsonb; row_a jsonb;row_b jsonb;
DECLARE witness_list jsonb:='[]';week_list jsonb;refs jsonb:='[]';ordinals int[]:='{}';pair_ordinals int[];missing text[];reason text;eligible_inventory int:=0;
DECLARE wk int;start_day date;lo date;hi date;ordinal_a int;ordinal_b int;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR NOT (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,true,true)='stored-import-evaluator-v7')) OR NOT p.rule_ids ? rid OR s6i_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6i plan/rule binding';END IF;
 missing:=CASE rid WHEN 'N-05' THEN ARRAY['SEMANTIC_CLUSTER_MAP_VALIDATION','FULL_QUERY_PAGE_COVERAGE','INTENT_REVIEW'] ELSE ARRAY['FULL_QUERY_PAGE_COVERAGE','TOPIC_INTENT_MAP','SITE_MIGRATION_HISTORY','LANGUAGE_REVIEW'] END;
 SELECT j INTO pol FROM jsonb_array_elements(p.joint_policies) j WHERE j->>'ruleId'=rid;
 IF pol IS NULL THEN reason:='JOINT_POLICY_REQUIRED';
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_QUERY_PAGE_DAY_CSV';
  IF src IS NULL OR src->>'freshness'<>'FRESH' THEN reason:='FRESH_COMPATIBLE_JOINT_REQUIRED';missing:=array_append(missing,'FRESH_COMPATIBLE_IMPORT');
  ELSE
   source_data:=s6_source_data(p.workspace_id,p.project_id,p.config_version_id,'GSC_QUERY_PAGE_DAY_CSV',(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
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

CREATE OR REPLACE FUNCTION s6h_expected(p s6_stored_plan,rid text) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;DECLARE pol jsonb;DECLARE src jsonb;DECLARE source_snapshot jsonb;DECLARE data jsonb;
DECLARE urls jsonb;DECLARE nodes jsonb;DECLARE links jsonb;DECLARE adjacency jsonb;
DECLARE item jsonb;DECLARE link jsonb;DECLARE forward_link jsonb;DECLARE reverse_link jsonb;DECLARE target int;DECLARE hub_page int;DECLARE child_page int;DECLARE root_page int;
DECLARE witness_list jsonb:='[]';DECLARE chain jsonb;DECLARE refs jsonb:='[]';DECLARE reason text;DECLARE missing text[];DECLARE no_data text;
DECLARE visited boolean[];DECLARE previous_page int[];DECLARE previous_edge int[];DECLARE distances int[];
DECLARE queue int[];DECLARE head int;DECLARE here int;DECLARE next_page int;DECLARE examined int;DECLARE found_target boolean;
DECLARE cursor_page int;DECLARE total int;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR NOT (s6l_prior_revision(p)='stored-import-evaluator-v6' OR (s6l_prior_revision(p)='stored-import-evaluator-v7' AND s6i_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,(CASE WHEN p.evaluator_revision='stored-import-evaluator-v34' THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END)),false,false,true)='stored-import-evaluator-v6')) OR NOT p.rule_ids ? rid OR s6h_new_rule(rid) IS DISTINCT FROM true THEN RAISE EXCEPTION 'S6h plan/rule binding';END IF;
 missing:=CASE rid WHEN 'N-17' THEN ARRAY['COMPETITOR_NAVIGATION','TASK_MAPPING','NAVIGATION_LABELS_EDITOR_REVIEW'] ELSE ARRAY['TOPIC_MAP','CMS_FACT_FRESHNESS','EDITOR_REVIEW'] END;
 SELECT j INTO pol FROM jsonb_array_elements(p.graph_policies) j WHERE j->>'ruleId'=rid;
 IF pol IS NULL THEN no_data:='GRAPH_POLICY_REQUIRED';
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='CANONRY_GRAPH' AND j->>'freshness'='FRESH' AND j->>'ageBasis'='SELECTED_RUN_CREATED_AT';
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

-- Full independent original V018 normalized, preview and request proof.
-- Stored createdAt assignments are later than the original acceptance clock reads.
CREATE FUNCTION s6ak_gsc_ai_source_data(w uuid,p uuid,c uuid,i uuid,at_time timestamptz,max_age int,strict_current boolean) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE im s3_gsc_page_import%ROWTYPE;pr s3_gsc_page_preview%ROWTYPE;q jsonb;m jsonb;map jsonb;r jsonb;z jsonb;k text;n int:=0;cols int;count_val numeric;clicks numeric;impressions numeric;ctr numeric;start_d date;end_d date;today date;parsed timestamptz;observed timestamptz;basis text:='OWNER_DECLARED_REPORT_END';fresh text;meta jsonb;
BEGIN
 IF w IS NULL OR p IS NULL OR c IS NULL OR i IS NULL OR at_time IS NULL OR NOT isfinite(at_time) OR max_age IS NULL OR max_age NOT BETWEEN 1 AND 90 OR strict_current IS NULL OR w IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid THEN RAISE EXCEPTION 'S6ak invalid original source scope';END IF;
 IF strict_current AND c IS DISTINCT FROM (SELECT current_config_id FROM s1_project WHERE (workspace_id,id)=(w,p)) THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
 SELECT * INTO im FROM s3_gsc_page_import WHERE (workspace_id,project_id,id)=(w,p,i);
 IF NOT FOUND THEN
  IF strict_current THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
  RAISE EXCEPTION 'S6ak original import missing';
 END IF;
 SELECT * INTO pr FROM s3_gsc_page_preview WHERE (workspace_id,project_id,id)=(im.workspace_id,im.project_id,im.preview_id);
 IF NOT FOUND THEN RAISE EXCEPTION 'S6ak original preview missing';END IF;
 IF pr.config_version_id IS DISTINCT FROM c THEN
  IF strict_current THEN RAISE EXCEPTION USING ERRCODE='P0002',MESSAGE='SOURCE_IMPORT_UNAVAILABLE';END IF;
  RAISE EXCEPTION 'S6ak original preview config';
 END IF;
 IF im.status IS DISTINCT FROM 'COMPLETED' OR NOT isfinite(im.created_at) OR im.created_at>at_time OR NOT coalesce(im.idem_key~'^[A-Za-z0-9._:-]{16,128}$',false) OR im.request_sha256 IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('previewId',im.preview_id,'previewHash',im.preview_hash,'confirmOwnerUpload',true)::text,'UTF8')),'hex') THEN RAISE EXCEPTION 'S6ak original import identity';END IF;
 IF pr.preview_hash IS DISTINCT FROM im.preview_hash OR pr.created_by IS DISTINCT FROM im.created_by OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes' OR im.created_at<pr.created_at
 OR pr.expected_domain IS DISTINCT FROM (SELECT substring(payload->>'siteUrl' FROM '^https?://([^/:?#]+)') FROM s1_config WHERE (workspace_id,project_id,id)=(w,p,c)) THEN RAISE EXCEPTION 'S6ak original preview identity';END IF;
 -- Empty path is identity, materializing the actual JSONB once before repeated access.
 q:=pr.receipt #> ARRAY[]::text[];m:=q->'declared';
 IF jsonb_typeof(q->'parsedAt') IS DISTINCT FROM 'string' OR NOT coalesce(q->>'parsedAt'~'^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{1,9})?Z$',false) THEN RAISE EXCEPTION 'S6ak invalid original parsed timestamp';END IF;
 parsed:=(q->>'parsedAt')::timestamptz;
 IF NOT isfinite(parsed) OR parsed>pr.created_at THEN RAISE EXCEPTION 'S6ak original receipt chronology';END IF;
 IF octet_length(q::text)>1048576 OR NOT s3f_shape(q,ARRAY['workspaceId','projectId','configVersionId','importId','revision','sourceTrust','declared','rawFileSha256','rawFileBytes','normalizedSha256','parsedAt','coverage','returnedRows','rows','populationCoverageKnown','authorizesMetricPass'])
 OR ROW(q->>'workspaceId',q->>'projectId',q->>'configVersionId',q->>'importId',q->>'revision',q->>'sourceTrust',q->>'coverage') IS DISTINCT FROM ROW(pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.id::text,'gsc-page-csv-v1','OWNER_UPLOADED_UNVERIFIED','OWNER_EXPORTED_TOP_ROWS_UNKNOWN')
 OR q->'populationCoverageKnown' IS DISTINCT FROM 'false'::jsonb OR q->'authorizesMetricPass' IS DISTINCT FROM 'false'::jsonb OR NOT s3f_sha(q->'rawFileSha256') OR NOT s3f_sha(q->'normalizedSha256')
 OR jsonb_typeof(q->'rawFileBytes') IS DISTINCT FROM 'number' OR NOT coalesce(q->>'rawFileBytes' ~ '^[0-9]{1,7}$',false) OR (q->>'rawFileBytes')::int NOT BETWEEN 1 AND 1048576
 OR jsonb_typeof(q->'returnedRows') IS DISTINCT FROM 'number' OR NOT coalesce(q->>'returnedRows' ~ '^[0-9]{1,4}$',false) OR (q->>'returnedRows')::int NOT BETWEEN 0 AND 1000 OR jsonb_typeof(q->'rows') IS DISTINCT FROM 'array' OR jsonb_array_length(q->'rows')<>(q->>'returnedRows')::int THEN RAISE EXCEPTION 'S3f invalid receipt shape/binding';END IF;
 IF NOT s3f_shape(m,ARRAY['propertyKind','sitePropertySha256','startDate','endDate','timezone','searchType','scope','ownerDeclaredFinal','countryEquals','deviceEquals','pageEqualsSha256','confirmOnlyDeclaredFilters','locale','delimiter','decimal','ctrFormat','mapping'])
 OR NOT coalesce(m->>'propertyKind' IN ('URL_PREFIX','DOMAIN'),false) OR NOT s3f_sha(m->'sitePropertySha256') OR NOT s3f_sha(m->'pageEqualsSha256',true)
 OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR NOT coalesce(m->>'searchType' IN ('WEB','IMAGE','VIDEO','NEWS','DISCOVER','GOOGLE_NEWS','WEB_MULTIMODAL'),false)
 OR NOT coalesce(m->>'scope' IN ('OVERALL','GENERATIVE_AI'),false) OR jsonb_typeof(m->'ownerDeclaredFinal') IS DISTINCT FROM 'boolean'
 OR NOT (m->'countryEquals'='null'::jsonb OR (jsonb_typeof(m->'countryEquals')='string' AND m->>'countryEquals' ~ '^[A-Z]{3}$'))
 OR NOT (m->'deviceEquals'='null'::jsonb OR m->>'deviceEquals' IN ('DESKTOP','MOBILE','TABLET'))
 OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb OR NOT coalesce(m->>'locale' IN ('EN','RU','OTHER'),false) OR NOT coalesce(m->>'delimiter' IN ('COMMA','SEMICOLON'),false)
 OR NOT coalesce(m->>'decimal' IN ('DOT','COMMA'),false) OR NOT coalesce(m->>'ctrFormat' IN ('PERCENT_SUFFIX','FRACTION'),false) THEN RAISE EXCEPTION 'S3f invalid declaration';END IF;
 IF m->>'propertyKind'='DOMAIN' AND m->>'sitePropertySha256'<>encode(sha256(convert_to('sc-domain:'||pr.expected_domain,'UTF8')),'hex') THEN RAISE EXCEPTION 'S3f domain property hash mismatch';END IF;
 IF jsonb_typeof(m->'startDate') IS DISTINCT FROM 'string' OR jsonb_typeof(m->'endDate') IS DISTINCT FROM 'string' OR NOT coalesce(m->>'startDate'~'^\d{4}-\d{2}-\d{2}$',false) OR NOT coalesce(m->>'endDate'~'^\d{4}-\d{2}-\d{2}$',false) THEN RAISE EXCEPTION 'S3f date shape';END IF;
 start_d:=(m->>'startDate')::date;end_d:=(m->>'endDate')::date;today:=greatest((parsed AT TIME ZONE 'America/Los_Angeles')::date,end_d);
 IF NOT isfinite(start_d) OR NOT isfinite(end_d) OR end_d<start_d OR end_d-start_d>=90 OR today>(pr.created_at AT TIME ZONE 'America/Los_Angeles')::date OR start_d<(today-interval '16 months')::date OR (m->>'scope'='GENERATIVE_AI' AND (m->>'searchType' NOT IN ('WEB','WEB_MULTIMODAL','DISCOVER') OR start_d<date '2026-05-18')) THEN RAISE EXCEPTION 'S3f invalid date/filter range';END IF;
 cols:=CASE WHEN m->>'scope'='GENERATIVE_AI' OR m->>'searchType' IN ('DISCOVER','GOOGLE_NEWS') THEN 4 ELSE 5 END;map:=m->'mapping';
 IF NOT s3f_shape(map,ARRAY['page','clicks','impressions','ctr','position']) OR (cols=4 AND map->'position' IS DISTINCT FROM 'null'::jsonb) THEN RAISE EXCEPTION 'S3f invalid mapping';END IF;
 FOREACH k IN ARRAY (CASE WHEN cols=4 THEN ARRAY['page','clicks','impressions','ctr'] ELSE ARRAY['page','clicks','impressions','ctr','position'] END) LOOP
  IF jsonb_typeof(map->k) IS DISTINCT FROM 'number' OR NOT coalesce(map->>k~'^[0-4]$',false) OR (map->>k)::int>=cols THEN RAISE EXCEPTION 'S3f invalid mapping index';END IF;
 END LOOP;
 IF (SELECT count(DISTINCT value) FROM jsonb_each(map) WHERE value<>'null'::jsonb)<>cols THEN RAISE EXCEPTION 'S3f duplicate mapping index';END IF;
 IF (SELECT count(DISTINCT j->>'urlSha256') FROM jsonb_array_elements(q->'rows') j)<>(q->>'returnedRows')::int THEN RAISE EXCEPTION 'S3f duplicate row identity';END IF;
 FOR r IN SELECT j FROM jsonb_array_elements(q->'rows') j LOOP
  n:=n+1;
  IF NOT s3f_shape(r,ARRAY['ordinal','urlSha256','clicks','impressions','ctr','position','zeroEncoded']) OR jsonb_typeof(r->'ordinal') IS DISTINCT FROM 'number' OR r->>'ordinal' IS DISTINCT FROM n::text OR NOT s3f_sha(r->'urlSha256') OR (m->'pageEqualsSha256'<>'null'::jsonb AND r->>'urlSha256'<>m->>'pageEqualsSha256')
  OR jsonb_typeof(r->'zeroEncoded') IS DISTINCT FROM 'array' OR jsonb_array_length(r->'zeroEncoded')>4 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements(r->'zeroEncoded'))<>jsonb_array_length(r->'zeroEncoded') THEN RAISE EXCEPTION 'S3f invalid row identity';END IF;
  FOREACH k IN ARRAY ARRAY['clicks','impressions','ctr','position'] LOOP
   IF r->k<>'null'::jsonb THEN
    IF jsonb_typeof(r->k) IS DISTINCT FROM 'number' OR length(r->>k)>32 OR (r->>k)::numeric<=0 OR r->'zeroEncoded' ? upper(k) THEN RAISE EXCEPTION 'S3f invalid positive metric';END IF;
    count_val:=(r->>k)::numeric;
    IF k IN ('clicks','impressions') AND (NOT coalesce(r->>k~'^[0-9]{1,16}$',false) OR count_val>9007199254740991) OR k='ctr' AND (count_val>1 OR scale(count_val)>10) OR k='position' AND (count_val NOT BETWEEN 1 AND 1000000 OR scale(count_val)>8) THEN RAISE EXCEPTION 'S3f metric range';END IF;
   END IF;
  END LOOP;
  FOR z IN SELECT j FROM jsonb_array_elements(r->'zeroEncoded') j LOOP
   IF jsonb_typeof(z) IS DISTINCT FROM 'string' OR z#>>'{}' NOT IN ('CLICKS','IMPRESSIONS','CTR','POSITION') OR r->lower(z#>>'{}') IS DISTINCT FROM 'null'::jsonb THEN RAISE EXCEPTION 'S3f invalid encoded zero';END IF;
  END LOOP;
  IF cols=4 AND (r->'position' IS DISTINCT FROM 'null'::jsonb OR r->'zeroEncoded' ? 'POSITION') THEN RAISE EXCEPTION 'S3f position not applicable';END IF;
  clicks:=(r->>'clicks')::numeric;impressions:=(r->>'impressions')::numeric;ctr:=(r->>'ctr')::numeric;
  IF clicks>impressions OR (clicks IS NOT NULL AND r->'zeroEncoded' ? 'IMPRESSIONS') OR (ctr IS NOT NULL AND (r->'zeroEncoded' ? 'CLICKS' OR r->'zeroEncoded' ? 'IMPRESSIONS')) THEN RAISE EXCEPTION 'S3f inconsistent metrics';END IF;
 END LOOP;
 IF s3f_normalized_digest(q,pr.expected_domain)<>q->>'normalizedSha256' THEN RAISE EXCEPTION 'S3f normalized digest mismatch';END IF;

 IF pr.preview_hash IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('workspaceId',pr.workspace_id,'projectId',pr.project_id,'previewId',pr.id,'createdBy',pr.created_by,'configVersionId',pr.config_version_id,'expectedDomain',pr.expected_domain,'createdEpoch',extract(epoch FROM pr.created_at),'expiresEpoch',extract(epoch FROM pr.expires_at),'receipt',q)::text,'UTF8')),'hex') THEN RAISE EXCEPTION 'S6ak original preview digest';END IF;
 observed:=(((m->>'endDate')::date+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 IF observed IS NULL OR NOT isfinite(observed) OR observed>im.created_at THEN observed:=NULL;basis:='UNKNOWN';fresh:='UNKNOWN';
 ELSIF observed<at_time-make_interval(secs=>max_age*86400) THEN fresh:='STALE';ELSE fresh:='FRESH';END IF;
 meta:=jsonb_build_object('source','GSC_PAGE_CSV','importId',im.id,'configVersionId',pr.config_version_id,'sourceVersion','owner-upload-v1','normalizerRevision',q->>'revision','bindingRevision',pr.preview_hash,'normalizedSha256',q->>'normalizedSha256','importedAt',to_char(im.created_at AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),'observationAt',CASE WHEN observed IS NULL THEN NULL ELSE to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"') END,'ageBasis',basis,'freshness',fresh,'sourceTrust','OWNER_UPLOADED_UNVERIFIED','propertySha256',m->>'sitePropertySha256','expectedDomain',pr.expected_domain,'searchType',m->>'searchType','scope',m->>'scope','startDate',m->>'startDate','endDate',m->>'endDate','ownerDeclaredFinal',m->'ownerDeclaredFinal');
 RETURN jsonb_build_object('source',meta,'receipt',q);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN no_data_found THEN
  IF strict_current AND SQLERRM='SOURCE_IMPORT_UNAVAILABLE' THEN RAISE;END IF;
  RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

-- Compact same-creation lookup; never an independent admission or history proof.
CREATE FUNCTION s6ak_bound_page(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3_gsc_page_import%ROWTYPE;pr s3_gsc_page_preview%ROWTYPE;q jsonb;m jsonb;parsed timestamptz;observed timestamptz;basis text:='OWNER_DECLARED_REPORT_END';fresh text;meta jsonb;
DECLARE w uuid:=p.workspace_id;c uuid:=p.config_version_id;i uuid;at_time timestamptz:=p.created_at;max_age int:=p.max_age_days;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v34' OR NOT p.rule_ids ? 'S-06' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6ak compact actual plan identity';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_PAGE_CSV')>1 THEN RAISE EXCEPTION 'S6ak bound PAGE count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_PAGE_CSV';
 IF NOT FOUND THEN
  IF jsonb_array_length(p.rule_ids-'S-06')=0 THEN RAISE EXCEPTION 'S6ak required PAGE source';END IF;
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

-- Actual qualifying retained PAGE rows; nullable requested original ordinal selects a single bounded leaf.
CREATE FUNCTION s6ak_ai_page_rows(q jsonb,imported_at timestamptz,plan_at timestamptz,max_age int,requested_ordinal int) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE m jsonb:=q->'declared';original_rows jsonb:=q->'rows';r jsonb;rows jsonb:='[]';count_now int:=0;n int:=0;start_d date;end_d date;observed timestamptz;markers jsonb;clicks numeric;impressions numeric;positive boolean;
BEGIN
 IF q IS NULL OR imported_at IS NULL OR plan_at IS NULL OR NOT isfinite(imported_at) OR NOT isfinite(plan_at) OR imported_at>plan_at OR max_age IS NULL OR max_age NOT BETWEEN 1 AND 90 OR (requested_ordinal IS NOT NULL AND requested_ordinal NOT BETWEEN 1 AND 1000) OR jsonb_typeof(original_rows) IS DISTINCT FROM 'array' OR jsonb_array_length(original_rows)>1000 THEN RAISE EXCEPTION 'S6ak invalid row proof input';END IF;
 start_d:=(m->>'startDate')::date;end_d:=(m->>'endDate')::date;
 IF start_d IS NULL OR end_d IS NULL OR NOT isfinite(start_d) OR NOT isfinite(end_d) OR end_d<start_d OR end_d-start_d>=90 THEN RAISE EXCEPTION 'S6ak invalid PAGE period';END IF;
 observed:=((end_d+1)::timestamp AT TIME ZONE 'America/Los_Angeles');
 IF m->>'scope' IS DISTINCT FROM 'GENERATIVE_AI' OR m->>'searchType' IS DISTINCT FROM 'WEB' OR m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb
 OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb
 OR start_d<date '2026-05-18' OR observed>imported_at OR observed>plan_at OR end_d>=(plan_at AT TIME ZONE 'America/Los_Angeles')::date OR observed<plan_at-make_interval(secs=>max_age*86400) THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
 IF requested_ordinal IS NOT NULL THEN
  IF requested_ordinal>jsonb_array_length(original_rows) THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
  -- The full original boundary established contiguity; direct index and exact ordinal are checked again.
  IF requested_ordinal>100 AND (SELECT count(*) FROM (SELECT 1 FROM jsonb_array_elements(original_rows) WITH ORDINALITY t(j,ord) WHERE ord<requested_ordinal AND (j->>'clicks' IS NOT NULL OR j->>'impressions' IS NOT NULL) LIMIT 100) earlier)>=100 THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
 END IF;
 FOR r IN SELECT j FROM jsonb_array_elements(CASE WHEN requested_ordinal IS NULL THEN original_rows ELSE jsonb_build_array(original_rows->(requested_ordinal-1)) END) WITH ORDINALITY t(j,ord) ORDER BY ord LOOP
  n:=CASE WHEN requested_ordinal IS NULL THEN n+1 ELSE requested_ordinal END;
  IF NOT s3f_shape(r,ARRAY['ordinal','urlSha256','clicks','impressions','ctr','position','zeroEncoded'])
  OR jsonb_typeof(r->'ordinal') IS DISTINCT FROM 'number' OR r->>'ordinal' IS DISTINCT FROM n::text OR NOT s3f_sha(r->'urlSha256') OR jsonb_typeof(r->'zeroEncoded') IS DISTINCT FROM 'array'
  OR jsonb_array_length(r->'zeroEncoded')>3 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements(r->'zeroEncoded'))<>jsonb_array_length(r->'zeroEncoded') OR r->'position' IS DISTINCT FROM 'null'::jsonb
  OR EXISTS(SELECT 1 FROM jsonb_array_elements(r->'zeroEncoded') z WHERE jsonb_typeof(z) IS DISTINCT FROM 'string' OR z#>>'{}' NOT IN ('CLICKS','IMPRESSIONS','CTR') OR r->lower(z#>>'{}') IS DISTINCT FROM 'null'::jsonb)
  OR (r->'clicks' IS DISTINCT FROM 'null'::jsonb AND NOT coalesce((CASE WHEN jsonb_typeof(r->'clicks')='number' AND r->>'clicks'~'^[0-9]{1,16}$' THEN (r->>'clicks')::numeric BETWEEN 1 AND 9007199254740991 AND NOT r->'zeroEncoded' ? 'CLICKS' ELSE false END),false))
  OR (r->'impressions' IS DISTINCT FROM 'null'::jsonb AND NOT coalesce((CASE WHEN jsonb_typeof(r->'impressions')='number' AND r->>'impressions'~'^[0-9]{1,16}$' THEN (r->>'impressions')::numeric BETWEEN 1 AND 9007199254740991 AND NOT r->'zeroEncoded' ? 'IMPRESSIONS' ELSE false END),false)) THEN RAISE EXCEPTION 'S6ak invalid original row identity';END IF;
  clicks:=(r->>'clicks')::numeric;impressions:=(r->>'impressions')::numeric;
  IF clicks>impressions OR (clicks IS NOT NULL AND r->'zeroEncoded' ? 'IMPRESSIONS') THEN RAISE EXCEPTION 'S6ak inconsistent original metrics';END IF;
  positive:=clicks IS NOT NULL OR impressions IS NOT NULL;
  IF positive THEN
   count_now:=count_now+1;
   IF count_now<=100 THEN
    markers:=(CASE WHEN r->'zeroEncoded' ? 'CLICKS' THEN '["CLICKS"]'::jsonb ELSE '[]'::jsonb END)||(CASE WHEN r->'zeroEncoded' ? 'IMPRESSIONS' THEN '["IMPRESSIONS"]'::jsonb ELSE '[]'::jsonb END);
    rows:=rows||jsonb_build_array(jsonb_build_object('pageOrdinal',n,'clicks',clicks,'impressions',impressions,'zeroEncoded',markers,'startDate',m->>'startDate','endDate',m->>'endDate','reportEndAt',to_char(observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"')));
   END IF;
  END IF;
 END LOOP;
 RETURN jsonb_build_object('matched',count_now,'rows',rows);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

CREATE FUNCTION s6ak_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE q jsonb;src jsonb;m jsonb;derived jsonb;observed timestamptz;imported timestamptz;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['DAILY_AI_TOTALS','DROPPED_OUT_PAGE_EVIDENCE','INDEX_STATUS_OBSERVATIONS','INDEPENDENT_GSC_VERIFICATION','SCHEDULED_INDEX_MONITORING'];
BEGIN
 IF p.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v34' OR NOT p.rule_ids ? 'S-06' THEN RAISE EXCEPTION 'S6ak expected AI PAGE rule';END IF;
 q:=s6ak_bound_page(p);
 IF q IS NULL THEN reason:='OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_GSC_PAGE_REPORT');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_PAGE_CSV';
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

CREATE FUNCTION s6ak_rule_proof(p s6_stored_plan,r s6_stored_rule_result) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE expected jsonb;actual_refs jsonb;src jsonb;
BEGIN
 IF r.rule_id IS DISTINCT FROM 'S-06' THEN RAISE EXCEPTION 'S6ak result rule';END IF;
 expected:=s6ak_expected(p);
 SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_PAGE_CSV';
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

CREATE OR REPLACE FUNCTION s6ag_bound_corpus(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3x_serp_corpus_import%ROWTYPE;pr s3x_serp_corpus_preview%ROWTYPE;r jsonb;meta jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C"
 OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR NOT ((p.evaluator_revision='stored-import-evaluator-v30' AND p.rule_ids ? 'N-03') OR (p.evaluator_revision='stored-import-evaluator-v31' AND p.rule_ids ? 'N-14') OR (p.evaluator_revision='stored-import-evaluator-v32' AND p.rule_ids ? 'N-15') OR (p.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND p.rule_ids ?| ARRAY['N-03','N-14','N-15'])) THEN RAISE EXCEPTION 'S6ag bound plan identity';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER')>1 THEN RAISE EXCEPTION 'S6ag bound source count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
 IF NOT FOUND THEN
  IF jsonb_array_length(s6ag_residual_rules(p.evaluator_revision,p.rule_ids))=0 THEN RAISE EXCEPTION 'S6ag required corpus';END IF;
  RETURN NULL;
 END IF;
 SELECT * INTO im FROM s3x_serp_corpus_import WHERE (workspace_id,project_id,id,config_version_id,catalog_version)=(p.workspace_id,p.project_id,(src->>'importId')::uuid,p.config_version_id,p.catalog_version) AND status='COMMITTED';
 IF NOT FOUND OR NOT isfinite(im.created_at) OR im.created_at>p.created_at OR im.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' THEN RAISE EXCEPTION 'S6ag bound import identity';END IF;
 SELECT * INTO pr FROM s3x_serp_corpus_preview WHERE (workspace_id,project_id,id,config_version_id,catalog_version,created_by,source_set_sha256,core_sha256,normalized_sha256,preview_hash)=(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.created_by,im.source_set_sha256,im.core_sha256,im.normalized_sha256,im.preview_hash);
 IF NOT FOUND OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at THEN RAISE EXCEPTION 'S6ag bound preview identity';END IF;
 -- Materialize this actual receipt once in V34; older revisions retain the prior path.
 IF p.evaluator_revision='stored-import-evaluator-v34' THEN r:=pr.receipt #> ARRAY[]::text[];ELSE r:=pr.receipt;END IF;
 IF ROW(r->>'receiptId',r->>'workspaceId',r->>'projectId',r->>'configVersionId',r->>'catalogVersionId',r->>'sourceSetSha256',r->>'coreSha256',r->>'normalizedSha256') IS DISTINCT FROM ROW(pr.id::text,pr.workspace_id::text,pr.project_id::text,pr.config_version_id::text,pr.catalog_version::text,pr.source_set_sha256::text,pr.core_sha256::text,pr.normalized_sha256::text)
 -- V34 full original bound proof independently ran above and runs at deferred/history boundaries.
 OR (p.evaluator_revision<>'stored-import-evaluator-v34' AND s3x_serp_corpus_normalized_digest(r) IS DISTINCT FROM im.normalized_sha256) THEN RAISE EXCEPTION 'S6ag compact receipt digest';END IF;
 meta:=s6ag_corpus_snapshot(r,im.id,im.created_at,p.created_at,p.max_age_days);
 IF meta::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION 'S6ag compact frozen snapshot';END IF;
 RETURN r;
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

CREATE OR REPLACE FUNCTION s6aj_bound_serp(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3o_serp_advanced_import%ROWTYPE;pr s3o_serp_advanced_preview%ROWTYPE;r jsonb;meta jsonb;observed timestamptz;parsed timestamptz;host_sha text;origin_sha text;fresh text;
DECLARE empty_sha constant text:='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C" OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR p.evaluator_revision NOT IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-04' OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.max_age_days NOT BETWEEN 1 AND 90 THEN RAISE EXCEPTION 'S6aj actual plan binding';END IF;
 IF (SELECT count(*) FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER')>1 THEN RAISE EXCEPTION 'S6aj bound source count';END IF;
 SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
 IF NOT FOUND THEN
  IF jsonb_array_length(s6ak_residual_rules(p.evaluator_revision,p.rule_ids)-ARRAY['N-04','N-44','N-45','N-46','S-12'])=0 THEN RAISE EXCEPTION 'S6aj required standalone SERP';END IF;
  RETURN NULL;
 END IF;
 SELECT * INTO im FROM s3o_serp_advanced_import WHERE (workspace_id,project_id,id,config_version_id,catalog_version)=(p.workspace_id,p.project_id,(src->>'importId')::uuid,p.config_version_id,p.catalog_version) AND status='COMMITTED';
 IF NOT FOUND OR im.confirm_import IS DISTINCT FROM true OR im.id=im.preview_id OR NOT isfinite(im.created_at) OR im.created_at>p.created_at OR NOT coalesce(im.idem_key ~ '^[A-Za-z0-9._:-]{16,128}$',false) OR im.request_sha256 IS DISTINCT FROM s3o_serp_advanced_request_digest(im) THEN RAISE EXCEPTION 'S6aj bound import identity';END IF;
 SELECT * INTO pr FROM s3o_serp_advanced_preview WHERE (workspace_id,project_id,id,config_version_id,catalog_version,file_sha256,native_file_sha256,binding_sha256,declaration_sha256,preview_hash,created_by)=(im.workspace_id,im.project_id,im.preview_id,im.config_version_id,im.catalog_version,im.file_sha256,im.native_file_sha256,im.binding_sha256,im.declaration_sha256,im.preview_hash,im.created_by);
 IF NOT FOUND OR NOT isfinite(pr.created_at) OR NOT isfinite(pr.expires_at) OR pr.expires_at IS DISTINCT FROM pr.created_at+interval '15 minutes' OR im.created_at<pr.created_at OR im.created_at>=pr.expires_at THEN RAISE EXCEPTION 'S6aj bound preview identity';END IF;
 -- Materialize this actual receipt once in V34; older revisions retain the prior path.
 IF p.evaluator_revision='stored-import-evaluator-v34' THEN r:=pr.receipt #> ARRAY[]::text[];ELSE r:=pr.receipt;END IF;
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

CREATE OR REPLACE FUNCTION s6aj_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE r jsonb;src jsonb;blocks jsonb;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE','CONTENT_TYPE_CLASSIFICATION','INDEPENDENT_NATIVE_SERP_VERIFICATION','LOCAL_PACK_OBSERVATIONS','MANUAL_AMBIGUOUS_INTENT_REVIEW','REPRESENTATIVE_SERP_COVERAGE','TARGET_PAGE_CONTENT_EVIDENCE','VERIFIED_QUERY_INTENT_MATCH'];
BEGIN
 IF p.evaluator_revision NOT IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-04' THEN RAISE EXCEPTION 'S6aj expected feature block rule';END IF;
 r:=s6aj_bound_serp(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_REPORT_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_REPORT');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER';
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

CREATE OR REPLACE FUNCTION s6ag_expected(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE r jsonb;src jsonb;pair jsonb;ord int;n int;f int;matched int:=0;refs jsonb:='[]';reason text;
DECLARE missing text[]:=ARRAY['APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION','APPROVED_QUERY_INVENTORY','INDEPENDENT_NATIVE_REPORT_VERIFICATION','MANUAL_INCOMPLETE_DEPTH_REVIEW','MANUAL_MIXED_INTENT_REVIEW','REPRESENTATIVE_SERP_COVERAGE','SIGNIFICANT_URL_PARAMETER_REVIEW'];
BEGIN
 IF p.evaluator_revision NOT IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-03' THEN RAISE EXCEPTION 'S6ag expected pair rule';END IF;
 r:=s6ag_bound_corpus(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_CORPUS_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_CORPUS');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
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
BEGIN
 IF p.evaluator_revision NOT IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-14' THEN RAISE EXCEPTION 'S6ah expected host rule';END IF;
 r:=s6ag_bound_corpus(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_CORPUS_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_CORPUS');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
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
BEGIN
 IF p.evaluator_revision NOT IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-15' THEN RAISE EXCEPTION 'S6ai expected member rank rule';END IF;
 r:=s6ag_bound_corpus(p);
 IF r IS NULL THEN reason:='OWNER_SELECTED_SERP_CORPUS_REQUIRED';missing:=array_append(missing,'OWNER_SELECTED_SERP_CORPUS');
 ELSE
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER';
  f:=(src#>>'{receiptSummary,freshEligibleCount}')::int;
  members:=s6ai_member_ranks(r,p.created_at,p.max_age_days,NULL);
  matched:=jsonb_array_length(members);
  SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',(j->>'ordinal')::int,'observedAt',j->'observedAt') ORDER BY (j->>'ordinal')::int),'[]'::jsonb) INTO statuses FROM jsonb_array_elements(src#>'{receiptSummary,memberStatuses}') j WHERE j->'eligibleDepth10'='true'::jsonb AND j->'freshAtPlan'='true'::jsonb;
  SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',(j->>'memberOrdinal')::int,'observedAt',j->'observedAt') ORDER BY (j->>'memberOrdinal')::int),'[]'::jsonb) INTO actual_statuses FROM jsonb_array_elements(members) j;
  IF matched IS DISTINCT FROM f OR matched NOT BETWEEN 0 AND 10 OR statuses IS DISTINCT FROM actual_statuses THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  IF p.rule_ids ? 'N-14' THEN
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

CREATE OR REPLACE FUNCTION s6m_plan_proof(p s6_stored_plan) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;ai_active boolean;ai_rules jsonb;ai_sources jsonb;feature_active boolean;feature_residual_rules jsonb;feature_residual_sources jsonb;rank_active boolean;rank_residual_rules jsonb;rank_residual_sources jsonb;host_active boolean;pair_active boolean;host_residual_rules jsonb;host_residual_sources jsonb;corpus_residual_rules jsonb;corpus_residual_sources jsonb;src jsonb;data jsonb;residual_rules jsonb;residual_sources jsonb;effective text;base_revision text;n int;base_count int;cap int;legacy_count int;graph_revision text;policy_rules jsonb;joint_source jsonb;prior_sources jsonb;prior_rules jsonb;prior_revision text;v25_rules jsonb;v25_sources jsonb;v26_rules jsonb;v26_sources jsonb;v27_rules jsonb;v27_sources jsonb;v28_rules jsonb;v28_sources jsonb;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR (p.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C") OR p.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR p.catalog_version<>'2026-12-23-v1' OR NOT ((p.evaluator_revision='stored-import-evaluator-v11' AND p.rule_ids ?| ARRAY['M-18','M-19','M-25']) OR (p.evaluator_revision='stored-import-evaluator-v12' AND p.rule_ids ? 'M-23') OR (p.evaluator_revision='stored-import-evaluator-v13' AND p.rule_ids ?| ARRAY['M-76','F-12','N-43']) OR (p.evaluator_revision='stored-import-evaluator-v14' AND p.rule_ids ?| ARRAY['N-44','N-45','N-46']) OR (p.evaluator_revision='stored-import-evaluator-v15' AND p.rule_ids ? 'S-12') OR (p.evaluator_revision='stored-import-evaluator-v16' AND p.rule_ids ? 'M-X8') OR (p.evaluator_revision='stored-import-evaluator-v17' AND p.rule_ids ? 'M-07') OR (p.evaluator_revision='stored-import-evaluator-v18' AND p.rule_ids ? 'M-65') OR (p.evaluator_revision='stored-import-evaluator-v19' AND p.rule_ids ? 'M-66') OR (p.evaluator_revision='stored-import-evaluator-v20' AND p.rule_ids ? 'F-06') OR (p.evaluator_revision='stored-import-evaluator-v21' AND p.rule_ids ? 'M-68') OR (p.evaluator_revision='stored-import-evaluator-v22' AND p.rule_ids ? 'S-01') OR (p.evaluator_revision='stored-import-evaluator-v23' AND p.rule_ids ? 'S-02') OR (p.evaluator_revision='stored-import-evaluator-v24' AND p.rule_ids ? 'M-70') OR (p.evaluator_revision='stored-import-evaluator-v25' AND p.rule_ids ? 'N-10') OR (p.evaluator_revision='stored-import-evaluator-v26' AND p.rule_ids ? 'M-56') OR (p.evaluator_revision='stored-import-evaluator-v27' AND p.rule_ids ? 'M-63') OR (p.evaluator_revision='stored-import-evaluator-v28' AND p.rule_ids ? 'N-26') OR (p.evaluator_revision='stored-import-evaluator-v29' AND p.rule_ids ? 'N-01') OR (p.evaluator_revision='stored-import-evaluator-v30' AND p.rule_ids ? 'N-03') OR (p.evaluator_revision='stored-import-evaluator-v31' AND p.rule_ids ? 'N-14') OR (p.evaluator_revision='stored-import-evaluator-v32' AND p.rule_ids ? 'N-15') OR (p.evaluator_revision='stored-import-evaluator-v33' AND p.rule_ids ? 'N-04') OR (p.evaluator_revision='stored-import-evaluator-v34' AND p.rule_ids ? 'S-06'))
 OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.created_at>clock_timestamp() OR p.expires_at IS DISTINCT FROM p.created_at+interval '15 minutes' OR p.max_age_days NOT BETWEEN 1 AND 90
 OR jsonb_typeof(p.rule_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(p.rule_ids) NOT BETWEEN 1 AND 184
 THEN RAISE EXCEPTION 'S6m frozen plan proof';END IF;
 ai_active:=p.evaluator_revision='stored-import-evaluator-v34';
 IF ai_active THEN
  IF jsonb_typeof(p.sources) IS DISTINCT FROM 'array' OR jsonb_array_length(p.sources) NOT BETWEEN 1 AND (CASE WHEN p.rule_ids ?| ARRAY['N-03','N-14','N-15'] THEN 23 ELSE 22 END) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 ELSE
 IF jsonb_typeof(p.sources) IS DISTINCT FROM 'array' OR jsonb_array_length(p.sources) NOT BETWEEN 1 AND ((CASE WHEN (p.evaluator_revision='stored-import-evaluator-v33' OR s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15')) AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 14 ELSE 13 END)+CASE WHEN s6s_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v16' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6t_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v17' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6v_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v18' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6w_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v19' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6x_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v20' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6y_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v21' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER') THEN 1 ELSE 0 END+CASE WHEN (s6z_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v22' OR s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28')) AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER') THEN 1 ELSE 0 END+CASE WHEN s6aa_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v23' AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER') THEN 1 ELSE 0 END+CASE WHEN p.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 1 ELSE 0 END) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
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
 ai_rules:=CASE WHEN ai_active THEN s6ak_residual_rules(p.evaluator_revision,p.rule_ids) ELSE p.rule_ids END;
 ai_sources:=CASE WHEN ai_active THEN s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources) ELSE p.sources END;
 feature_active:=p.evaluator_revision='stored-import-evaluator-v33' OR (ai_active AND p.rule_ids ? 'N-04');
 feature_residual_rules:=s6aj_residual_rules(p.evaluator_revision,p.rule_ids);
 feature_residual_sources:=s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF feature_active AND ((jsonb_array_length(ai_rules-ARRAY['N-04','N-44','N-45','N-46','S-12'])=0 AND (jsonb_array_length(ai_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(ai_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) OR (jsonb_array_length(feature_residual_rules)>0 AND jsonb_array_length(feature_residual_sources)=0)) THEN RAISE EXCEPTION 'S6aj frozen residual source selection';END IF;
 rank_active:=p.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND feature_residual_rules ? 'N-15';
 rank_residual_rules:=CASE WHEN rank_active THEN s6ai_residual_rules('stored-import-evaluator-v32',feature_residual_rules) ELSE feature_residual_rules END;
 rank_residual_sources:=CASE WHEN rank_active THEN s6ai_residual_sources('stored-import-evaluator-v32',feature_residual_rules,feature_residual_sources) ELSE feature_residual_sources END;
 IF rank_active AND ((jsonb_array_length(rank_residual_rules)=0 AND (jsonb_array_length(feature_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(feature_residual_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(rank_residual_rules)>0 AND jsonb_array_length(rank_residual_sources)=0)) THEN RAISE EXCEPTION 'S6ai frozen residual source selection';END IF;
 host_active:=p.evaluator_revision IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND rank_residual_rules ? 'N-14';
 host_residual_rules:=CASE WHEN host_active THEN s6ah_residual_rules('stored-import-evaluator-v31',rank_residual_rules) ELSE rank_residual_rules END;
 host_residual_sources:=CASE WHEN host_active THEN s6ah_residual_sources('stored-import-evaluator-v31',rank_residual_rules,rank_residual_sources) ELSE rank_residual_sources END;
 IF host_active AND ((jsonb_array_length(host_residual_rules)=0 AND (jsonb_array_length(rank_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(rank_residual_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(host_residual_rules)>0 AND jsonb_array_length(host_residual_sources)=0)) THEN RAISE EXCEPTION 'S6ah frozen residual source selection';END IF;
 pair_active:=p.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND host_residual_rules ? 'N-03';
 corpus_residual_rules:=s6ag_residual_rules(p.evaluator_revision,p.rule_ids);corpus_residual_sources:=s6ag_residual_sources(p.evaluator_revision,feature_residual_sources);
 IF ((NOT (p.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32') OR ((feature_active OR ai_active) AND p.rule_ids ?| ARRAY['N-03','N-14','N-15']))) AND EXISTS(SELECT 1 FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))
 OR (pair_active AND ((jsonb_array_length(corpus_residual_rules)=0 AND (jsonb_array_length(host_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(host_residual_sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER'))) OR (jsonb_array_length(corpus_residual_rules)>0 AND jsonb_array_length(corpus_residual_sources)=0))) THEN RAISE EXCEPTION 'S6ag frozen residual source selection';END IF;
 IF s6ag_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v29' AND jsonb_array_length(s6af_residual_rules(p.evaluator_revision,p.rule_ids))=0 AND (jsonb_array_length(corpus_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(corpus_residual_sources) j WHERE j->>'source'='GSC_QUERY_CSV')) THEN RAISE EXCEPTION 'S6af frozen residual source selection';END IF;
 v28_rules:=s6ae_residual_rules(p.evaluator_revision,p.rule_ids);
 v28_sources:=s6ae_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v28' AND ((jsonb_array_length(v28_rules)=0 AND (jsonb_array_length(corpus_residual_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(corpus_residual_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v28_rules)>0 AND jsonb_array_length(v28_sources)=0)) THEN RAISE EXCEPTION 'S6ae frozen residual source selection';END IF;
 v27_rules:=s6ad_residual_rules(p.evaluator_revision,p.rule_ids);
 v27_sources:=s6ad_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF s6ae_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v27' AND ((jsonb_array_length(v27_rules)=0 AND (jsonb_array_length(v28_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v28_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v27_rules)>0 AND jsonb_array_length(v27_sources)=0)) THEN RAISE EXCEPTION 'S6ad frozen residual source selection';END IF;
 v26_rules:=s6ac_residual_rules(p.evaluator_revision,p.rule_ids);
 v26_sources:=s6ac_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF s6ad_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v26' AND ((jsonb_array_length(v26_rules)=0 AND (jsonb_array_length(v27_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v27_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v26_rules)>0 AND jsonb_array_length(v26_sources)=0)) THEN RAISE EXCEPTION 'S6ac frozen residual source selection';END IF;
 v25_rules:=s6ab_residual_rules(p.evaluator_revision,p.rule_ids);
 v25_sources:=s6ab_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF s6ac_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v25' AND ((jsonb_array_length(v25_rules)=0 AND (jsonb_array_length(v26_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v26_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(v25_rules)>0 AND jsonb_array_length(v25_sources)=0)) THEN RAISE EXCEPTION 'S6ab frozen residual source selection';END IF;
 prior_revision:=s6aa_prior_outer_revision(p.evaluator_revision,p.rule_ids);
 prior_rules:=s6aa_residual_rules(p.evaluator_revision,p.rule_ids);
 prior_sources:=s6aa_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
 IF s6ab_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v24' AND ((jsonb_array_length(prior_rules)=0 AND (jsonb_array_length(v25_sources)<>1 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v25_sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER'))) OR (jsonb_array_length(prior_rules)>0 AND jsonb_array_length(prior_sources)=0)) THEN RAISE EXCEPTION 'S6aa frozen residual source selection';END IF;
 residual_rules:=s6p_legacy_rules(p.evaluator_revision,p.rule_ids);residual_sources:=s6p_legacy_sources(p.evaluator_revision,ai_sources);effective:=s6l_prior_revision(p);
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
 OR (s6r_prior_outer_revision(prior_revision,prior_rules) NOT IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER')) OR (prior_revision IN ('stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND jsonb_array_length(s6p_residual_rules(prior_revision,prior_rules))>0 AND jsonb_array_length(s6p_residual_sources(prior_revision,prior_sources))=0)
 OR (prior_revision IN ('stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND s6p_browser_revision(prior_revision,prior_rules) NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') AND EXISTS(SELECT 1 FROM jsonb_array_elements(prior_sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT')) OR jsonb_array_length(residual_sources)>cap OR (jsonb_array_length(residual_rules)>0 AND jsonb_array_length(residual_sources)=0)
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
 FOR src IN SELECT j FROM jsonb_array_elements(p.sources) j LOOP
  IF ai_active AND src->>'source'='GSC_PAGE_CSV' THEN
   data:=s6ak_gsc_ai_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF p.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND src->>'source'='SERP_ADVANCED_CORPUS_OWNER' THEN
   data:=s6ag_corpus_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
   IF (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C" THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  ELSIF s6aa_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v23' AND src->>'source'='CANONRY_AGENT_JOURNEY_OWNER' THEN
   data:=s6z_canonry_agent_journey_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF (s6z_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v22' OR s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28')) AND src->>'source'='ELMO_AUDIT_MANIFEST_OWNER' THEN
   data:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6y_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v21' AND src->>'source'='HAR_VIDEO_RESPONSE_OWNER' THEN
   data:=s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6x_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v20' AND src->>'source'='ELMO_ARTICLE_PASSAGES_OWNER' THEN
   data:=s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6w_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v19' AND src->>'source'='ELMO_AGENT_READINESS_OWNER' THEN
   data:=s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6v_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v18' AND src->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
   data:=s6t_canonry_traffic_events_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6t_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v17' AND src->>'source'='HAR_IMAGE_RESPONSE_OWNER' THEN
   data:=s6s_har_image_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6s_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v16' AND src->>'source'='LIGHTHOUSE_DELIVERY_OWNER' THEN
   data:=s6r_lighthouse_delivery_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF (feature_active OR s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15')) AND src->>'source'='SERP_ADVANCED_OWNER' THEN
   data:=s6p_serp_advanced_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,false);
  ELSIF s6p_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v13' AND src->>'source'='CANONRY' THEN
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
  IF data->'source' IS DISTINCT FROM src OR (feature_active AND src->>'source'='SERP_ADVANCED_OWNER' AND (data->'source')::text COLLATE "C" IS DISTINCT FROM src::text COLLATE "C") OR (s6p_browser_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v12' AND src->>'source'='BROWSER_COMPARISON_REPORT' AND src#>>'{receipt,expectedOriginSha256}'='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 END LOOP;
 IF p.plan_hash IS DISTINCT FROM s6m_plan_digest(p) THEN RAISE EXCEPTION 'S6m frozen plan digest';END IF;
 RETURN true;
EXCEPTION WHEN OTHERS THEN
 IF SQLERRM='INVALID_STORED_SOURCE' OR SQLERRM='SOURCE_IMPORT_UNAVAILABLE' THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_RESULT';
END $$;

CREATE OR REPLACE FUNCTION s6_plan_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE ai_active boolean;DECLARE ai_rules jsonb;DECLARE ai_sources jsonb;DECLARE item jsonb;DECLARE snapshots jsonb:='[]';DECLARE rule text;DECLARE n int;DECLARE v7 boolean;DECLARE old_revision text;DECLARE joint_source jsonb;DECLARE old_count int;DECLARE v8 boolean;DECLARE effective_revision text;DECLARE policy_rules jsonb;DECLARE legacy_count int;DECLARE v9 boolean;DECLARE old_source_count int;DECLARE v10 boolean;DECLARE prior_revision text;DECLARE base_revision text;DECLARE base_count int;DECLARE v11 boolean;DECLARE v12 boolean;DECLARE v13 boolean;DECLARE v14 boolean;DECLARE v15 boolean;DECLARE v16 boolean;DECLARE v17 boolean;DECLARE v18 boolean;DECLARE v19 boolean;DECLARE v20 boolean;DECLARE v21 boolean;DECLARE v22 boolean;DECLARE v23 boolean;DECLARE v24 boolean;DECLARE v25 boolean;DECLARE v26 boolean;DECLARE v27 boolean;DECLARE v33 boolean;DECLARE v33_rules jsonb;DECLARE v33_sources jsonb;DECLARE v32 boolean;DECLARE v32_rules jsonb;DECLARE v32_sources jsonb;DECLARE v31 boolean;DECLARE v31_rules jsonb;DECLARE v31_sources jsonb;DECLARE v30 boolean;DECLARE v30_rules jsonb;DECLARE v30_sources jsonb;DECLARE v29 boolean;DECLARE v29_rules jsonb;DECLARE v28 boolean;DECLARE v28_sources jsonb;DECLARE v28_rules jsonb;DECLARE v27_sources jsonb;DECLARE v27_rules jsonb;DECLARE v26_sources jsonb;DECLARE v26_rules jsonb;DECLARE v25_sources jsonb;DECLARE v25_rules jsonb;DECLARE prior_sources jsonb;DECLARE prior_rules jsonb;DECLARE journey_sources jsonb;DECLARE journey_rules jsonb;DECLARE manifest_sources jsonb;DECLARE manifest_rules jsonb;DECLARE video_sources jsonb;DECLARE video_rules jsonb;DECLARE passages_sources jsonb;DECLARE passages_rules jsonb;DECLARE readiness_sources jsonb;DECLARE readiness_rules jsonb;DECLARE traffic_sources jsonb;DECLARE traffic_rules jsonb;DECLARE har_residual_sources jsonb;DECLARE har_residual_rules jsonb;DECLARE prior_source_selection jsonb;DECLARE serp_revision text;DECLARE outer_rules jsonb;DECLARE outer_sources jsonb;DECLARE legacy_sources jsonb;DECLARE legacy_rules jsonb;DECLARE pr s6_stored_plan%ROWTYPE;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 IF NEW.catalog_version<>'2026-12-23-v1' OR NEW.config_version_id IS DISTINCT FROM (SELECT current_config_id FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id)) THEN RAISE EXCEPTION 'S6 stale config';END IF;
 IF (SELECT count(*) FROM s6_stored_plan WHERE (workspace_id,project_id)=(NEW.workspace_id,NEW.project_id))>=1000 THEN RAISE EXCEPTION 'S6 plan capacity';END IF;
 IF jsonb_typeof(NEW.rule_ids)<>'array' OR jsonb_array_length(NEW.rule_ids) NOT BETWEEN 1 AND 184 OR jsonb_typeof(NEW.sources)<>'array' OR jsonb_array_length(NEW.sources) NOT BETWEEN 1 AND 23 OR jsonb_typeof(NEW.important_url_sha256)<>'array' OR jsonb_array_length(NEW.important_url_sha256)>100 THEN RAISE EXCEPTION 'S6 invalid plan shape'; END IF;
 ai_active:=NEW.rule_ids ? 'S-06';
 -- Creation input must be exact two-key selections BEFORE any source-only projection.
 IF ai_active AND EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE NOT s3f_shape(j,ARRAY['source','importId']) OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string') THEN RAISE EXCEPTION 'S6ak invalid original selection shape';END IF;
 ai_rules:=CASE WHEN ai_active THEN s6ak_residual_rules('stored-import-evaluator-v34',NEW.rule_ids) ELSE NEW.rule_ids END;
 ai_sources:=CASE WHEN ai_active THEN s6ak_residual_sources('stored-import-evaluator-v34',NEW.rule_ids,NEW.sources) ELSE NEW.sources END;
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
 NEW.created_at:=clock_timestamp();NEW.expires_at:=NEW.created_at+interval '15 minutes';
 FOR item IN SELECT j FROM jsonb_array_elements(NEW.sources) j ORDER BY j->>'source' LOOP
  IF jsonb_typeof(item)<>'object' OR (SELECT count(*) FROM jsonb_object_keys(item))<>2 OR NOT item ?& ARRAY['source','importId'] OR jsonb_typeof(item->'source')<>'string' OR jsonb_typeof(item->'importId')<>'string' THEN RAISE EXCEPTION 'S6 invalid source selection';END IF;
  IF ai_active AND item->>'source'='GSC_PAGE_CSV' THEN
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
   snapshots:=snapshots||jsonb_build_array(s6p_serp_advanced_source_data(NEW.workspace_id,NEW.project_id,NEW.config_version_id,NEW.catalog_version,(item->>'importId')::uuid,NEW.created_at,NEW.max_age_days,true)->'source');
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
 ai_sources:=CASE WHEN ai_active THEN s6ak_residual_sources('stored-import-evaluator-v34',NEW.rule_ids,NEW.sources) ELSE NEW.sources END;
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
 NEW.evaluator_revision:=CASE WHEN ai_active THEN 'stored-import-evaluator-v34' WHEN v33 THEN 'stored-import-evaluator-v33' WHEN v32 THEN 'stored-import-evaluator-v32' WHEN v31 THEN 'stored-import-evaluator-v31' WHEN v30 THEN 'stored-import-evaluator-v30' WHEN v29 THEN 'stored-import-evaluator-v29' WHEN v28 THEN 'stored-import-evaluator-v28' WHEN v27 THEN 'stored-import-evaluator-v27' WHEN v26 THEN 'stored-import-evaluator-v26' WHEN v25 THEN 'stored-import-evaluator-v25' WHEN v24 THEN 'stored-import-evaluator-v24' WHEN v23 THEN 'stored-import-evaluator-v23' WHEN v22 THEN 'stored-import-evaluator-v22' WHEN v21 THEN 'stored-import-evaluator-v21' WHEN v20 THEN 'stored-import-evaluator-v20' WHEN v19 THEN 'stored-import-evaluator-v19' WHEN v18 THEN 'stored-import-evaluator-v18' WHEN v17 THEN 'stored-import-evaluator-v17' WHEN v16 THEN 'stored-import-evaluator-v16' WHEN v15 THEN 'stored-import-evaluator-v15' WHEN v14 THEN 'stored-import-evaluator-v14' WHEN v13 THEN 'stored-import-evaluator-v13' WHEN v12 THEN 'stored-import-evaluator-v12' WHEN v11 THEN 'stored-import-evaluator-v11' WHEN v10 THEN 'stored-import-evaluator-v10' WHEN v9 THEN 'stored-import-evaluator-v9' WHEN v8 THEN 'stored-import-evaluator-v8' ELSE effective_revision END;
 SELECT jsonb_agg(j ORDER BY j#>>'{}') INTO NEW.rule_ids FROM jsonb_array_elements(NEW.rule_ids) j;
 legacy_rules:=s6p_legacy_rules(NEW.evaluator_revision,NEW.rule_ids);
 SELECT coalesce(jsonb_agg(j),'[]'::jsonb) INTO policy_rules FROM jsonb_array_elements(legacy_rules) j WHERE NOT ((v8 AND s6j_new_rule(j#>>'{}')) OR (v9 AND s6k_new_rule(j#>>'{}')) OR (v10 AND j#>>'{}'='F-17'));
 SELECT coalesce(jsonb_agg(j ORDER BY j#>>'{}'),'[]') INTO NEW.important_url_sha256 FROM jsonb_array_elements(NEW.important_url_sha256) j;
 IF v7 THEN
  old_revision:=CASE WHEN v9 THEN s6k_legacy_revision(legacy_rules,legacy_sources,false,false,true) WHEN v8 THEN s6j_legacy_revision(legacy_rules,legacy_sources,false,true) ELSE s6i_legacy_revision(legacy_rules,legacy_sources,true) END;
  SELECT count(*)::int INTO old_count FROM jsonb_array_elements(legacy_sources) j WHERE j->>'source' NOT IN ('GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV');
  IF old_revision='stored-import-evaluator-v6' THEN NEW.graph_policies:=s6h_policies(NEW.graph_policies,policy_rules);
  ELSIF old_revision='stored-import-evaluator-v5' THEN NEW.graph_policies:=s6e_policies(NEW.graph_policies,policy_rules);
  ELSIF NEW.graph_policies<>'[]'::jsonb OR old_count>8 THEN RAISE EXCEPTION 'S6e graph-only policy revision required';END IF;
  IF old_count>9 THEN RAISE EXCEPTION 'S6i too many legacy sources';END IF;
  NEW.joint_policies:=s6i_policies(coalesce(NEW.joint_policies,'[]'::jsonb),policy_rules,joint_source);
 ELSIF effective_revision='stored-import-evaluator-v6' THEN NEW.graph_policies:=s6h_policies(NEW.graph_policies,policy_rules);
 ELSIF effective_revision='stored-import-evaluator-v5' THEN NEW.graph_policies:=s6e_policies(NEW.graph_policies,policy_rules);
 ELSIF NEW.graph_policies<>'[]'::jsonb OR legacy_count>8 THEN RAISE EXCEPTION 'S6e graph-only policy revision required';END IF;
 IF ai_active OR v11 OR v13 OR v14 OR v15 OR v16 OR v17 OR v18 OR v19 OR v20 OR v21 OR v22 OR v23 OR v24 OR v25 OR v26 OR v27 OR v28 OR v29 OR v30 OR v31 OR v32 OR v33 THEN
  IF v12 AND EXISTS(SELECT 1 FROM jsonb_array_elements(NEW.sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT' AND j#>>'{receipt,expectedOriginSha256}'='e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855') THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
  pr:=NEW;NEW.plan_hash:=s6m_plan_digest(pr);RETURN NEW;END IF;
 NEW.plan_hash:=encode(sha256(convert_to((jsonb_build_object('mode','STORED_IMPORT_ONLY','evaluatorRevision',NEW.evaluator_revision,'workspaceId',NEW.workspace_id,'projectId',NEW.project_id,'planId',NEW.id,'createdBy',NEW.created_by,'configVersionId',NEW.config_version_id,'catalogVersionId',NEW.catalog_version,'createdEpoch',extract(epoch FROM NEW.created_at),'expiresEpoch',extract(epoch FROM NEW.expires_at),'ruleIds',NEW.rule_ids,'sources',NEW.sources,'maxAgeDays',NEW.max_age_days,'importantUrlSha256',NEW.important_url_sha256)||CASE WHEN (NOT (v8 OR v9) OR jsonb_array_length(policy_rules)>0) AND (effective_revision IN ('stored-import-evaluator-v5','stored-import-evaluator-v6') OR (v7 AND old_revision IN ('stored-import-evaluator-v5','stored-import-evaluator-v6'))) THEN jsonb_build_object('graphPolicies',NEW.graph_policies) ELSE '{}'::jsonb END||CASE WHEN v7 THEN jsonb_build_object('jointPolicies',NEW.joint_policies) ELSE '{}'::jsonb END||CASE WHEN v10 THEN jsonb_build_object('elmoLeaderPolicy',NEW.elmo_leader_policy) ELSE '{}'::jsonb END)::text,'UTF8')),'hex');
 RETURN NEW;
END $$;

CREATE OR REPLACE FUNCTION s6_run_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;DECLARE src jsonb;
BEGIN
 PERFORM s2_lock_project(NEW.workspace_id,NEW.project_id,NEW.created_by,true);
 SELECT * INTO p FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(NEW.workspace_id,NEW.project_id,NEW.plan_id);
 IF NOT FOUND OR s6l_prior_revision(p) NOT IN ('stored-import-evaluator-v1','stored-import-evaluator-v2','stored-import-evaluator-v3','stored-import-evaluator-v4','stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9') OR NEW.created_by<>p.created_by OR NEW.plan_hash<>p.plan_hash OR p.expires_at<=clock_timestamp() OR p.config_version_id IS DISTINCT FROM (SELECT current_config_id FROM s1_project WHERE (workspace_id,id)=(NEW.workspace_id,NEW.project_id)) THEN RAISE EXCEPTION 'S6 stale/unapproved plan';END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR s6m_prior_revision(p)='stored-import-evaluator-v10' OR s6l_prior_revision(p) IN ('stored-import-evaluator-v5','stored-import-evaluator-v6','stored-import-evaluator-v7','stored-import-evaluator-v8','stored-import-evaluator-v9') THEN
  FOR src IN SELECT j FROM jsonb_array_elements(p.sources) j LOOP
   IF p.evaluator_revision='stored-import-evaluator-v34' AND src->>'source' IN ('GSC_PAGE_CSV','SERP_ADVANCED_OWNER') THEN
    -- Lock/current config checked above; the mandatory independent full plan proof below
    -- verifies these same immutable originals once before any child insert.
    IF p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR src->>'configVersionId' IS DISTINCT FROM p.config_version_id::text OR (src->>'source'='GSC_PAGE_CSV' AND NOT p.rule_ids ? 'S-06') OR (src->>'source'='SERP_ADVANCED_OWNER' AND NOT p.rule_ids ?| ARRAY['N-04','N-44','N-45','N-46','S-12']) THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF src->>'source'='SERP_ADVANCED_CORPUS_OWNER' THEN
    -- The lock/current config checks above and mandatory full s6m_plan_proof below
    -- bind this same immutable plan. No repeated original proof in this loop.
    IF NOT ((p.evaluator_revision='stored-import-evaluator-v30' AND p.rule_ids ? 'N-03') OR (p.evaluator_revision='stored-import-evaluator-v31' AND p.rule_ids ? 'N-14') OR (p.evaluator_revision='stored-import-evaluator-v32' AND p.rule_ids ? 'N-15') OR (p.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND p.rule_ids ?| ARRAY['N-03','N-14','N-15'])) OR p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid OR src->>'configVersionId' IS DISTINCT FROM p.config_version_id::text THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6aa_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v23' AND src->>'source'='CANONRY_AGENT_JOURNEY_OWNER' THEN
     IF s6z_canonry_agent_journey_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF (s6z_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v22' OR s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28')) AND src->>'source'='ELMO_AUDIT_MANIFEST_OWNER' THEN
    IF s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6y_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v21' AND src->>'source'='HAR_VIDEO_RESPONSE_OWNER' THEN
    IF s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6x_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v20' AND src->>'source'='ELMO_ARTICLE_PASSAGES_OWNER' THEN
    IF s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6w_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v19' AND src->>'source'='ELMO_AGENT_READINESS_OWNER' THEN
    IF s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6v_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v18' AND src->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
    IF s6t_canonry_traffic_events_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6t_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v17' AND src->>'source'='HAR_IMAGE_RESPONSE_OWNER' THEN
    IF s6s_har_image_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6s_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v16' AND src->>'source'='LIGHTHOUSE_DELIVERY_OWNER' THEN
    IF s6r_lighthouse_delivery_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF ((p.evaluator_revision='stored-import-evaluator-v33' OR (p.evaluator_revision='stored-import-evaluator-v34' AND p.rule_ids ? 'N-04')) OR s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15')) AND src->>'source'='SERP_ADVANCED_OWNER' THEN
    IF s6p_serp_advanced_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6p_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v13' AND src->>'source'='CANONRY' THEN
    IF s6o_canonry_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6p_browser_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') AND src->>'source'='BROWSER_COMPARISON_REPORT' THEN
    IF s6m_browser_comparison_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF s6m_prior_revision(p)='stored-import-evaluator-v10' AND src->>'source'='ELMO' THEN
    IF s6l_elmo_source_data(p.workspace_id,p.project_id,p.config_version_id,(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF src->>'source'='GA4_AI_REFERRAL_CSV' THEN
    IF s6l_prior_revision(p)<>'stored-import-evaluator-v9' OR s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
   ELSIF src->>'source'='LIGHTHOUSE_REPORT' THEN
    IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true,true,true)='stored-import-evaluator-v8')) OR s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6j immutable Lighthouse source mismatch';END IF;
   ELSIF src->>'source'='GSC_QUERY_PAGE_DAY_CSV' THEN
    IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),false,true,true)='stored-import-evaluator-v7')) OR s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days,true)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6i immutable joint source mismatch';END IF;
   ELSIF s6_source_data(p.workspace_id,p.project_id,p.config_version_id,src->>'source',(src->>'importId')::uuid,p.created_at,p.max_age_days)->'source' IS DISTINCT FROM src THEN RAISE EXCEPTION 'S6e immutable source mismatch';END IF;
  END LOOP;
 END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN PERFORM s6m_plan_proof(p);END IF;
 NEW.created_at:=clock_timestamp();NEW.finished_at:=NEW.created_at;NEW.creation_txid:=pg_current_xact_id();
 NEW.request_sha256:=encode(sha256(convert_to(jsonb_build_object('planId',p.id,'planHash',p.plan_hash)::text,'UTF8')),'hex');RETURN NEW;
END $$;

CREATE OR REPLACE FUNCTION s6_evidence_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;DECLARE s jsonb;DECLARE payload jsonb;DECLARE arr jsonb;DECLARE joint_row jsonb;DECLARE audit_row jsonb;DECLARE audit_order int;DECLARE original_ordinal int;DECLARE v34_host_ordinal_allowed boolean;DECLARE v34_ordinal_allowed boolean;DECLARE v34_feature_count int;DECLARE v34_member jsonb;DECLARE v34_observed timestamptz;
BEGIN
 p:=s6_child_plan(NEW.workspace_id,NEW.project_id,NEW.run_id);
 SELECT j INTO s FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id;
 IF NOT FOUND OR NEW.normalized_sha256<>s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6 unbound evidence';END IF;
 IF NEW.kind='GSC_AI_PAGE_ROW' THEN
  IF p.evaluator_revision IS DISTINCT FROM 'stored-import-evaluator-v34' OR NOT p.rule_ids ? 'S-06' OR NEW.source IS DISTINCT FROM 'GSC_PAGE_CSV' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6ak invalid AI PAGE evidence';END IF;
  payload:=s6ak_bound_page(p);
  IF payload IS NULL OR jsonb_array_length(s6ak_ai_page_rows(payload,(s->>'importedAt')::timestamptz,p.created_at,p.max_age_days,NEW.ordinal)->'rows')<>1 THEN RAISE EXCEPTION 'S6ak invalid original qualifying PAGE ordinal';END IF;
  RETURN NEW;
 END IF;
 IF p.evaluator_revision='stored-import-evaluator-v34' AND NEW.source='GSC_PAGE_CSV' AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(s6ak_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)) j WHERE j->>'source'='GSC_PAGE_CSV') THEN RAISE EXCEPTION 'S6ak PAGE not admitted to prior evidence';END IF;
 IF NEW.kind='SERP_FEATURE_BLOCK' THEN
  IF p.evaluator_revision NOT IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-04' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 500 OR NEW.normalized_sha256 IS DISTINCT FROM s->>'normalizedSha256' THEN RAISE EXCEPTION 'S6aj invalid feature block evidence';END IF;
  payload:=s6aj_bound_serp(p);
  IF p.evaluator_revision='stored-import-evaluator-v34' THEN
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
   IF p.evaluator_revision NOT IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-15' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_CORPUS_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 10 THEN RAISE EXCEPTION 'S6ai invalid corpus member rank evidence';END IF;
   payload:=s6ag_bound_corpus(p);
   IF p.evaluator_revision='stored-import-evaluator-v34' THEN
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
   IF p.evaluator_revision NOT IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-14' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_CORPUS_OWNER' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6ah invalid corpus host evidence';END IF;
   payload:=s6ag_bound_corpus(p);
   IF p.evaluator_revision='stored-import-evaluator-v34' THEN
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
   IF p.evaluator_revision NOT IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR NOT p.rule_ids ? 'N-03' OR NEW.source IS DISTINCT FROM 'SERP_ADVANCED_CORPUS_OWNER' OR NEW.kind IS DISTINCT FROM 'SERP_CORPUS_PAIR' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 45 THEN RAISE EXCEPTION 'S6ag invalid corpus evidence';END IF;
   payload:=s6ag_bound_corpus(p);
   IF payload IS NULL OR NEW.ordinal>((payload->>'coreCount')::int*((payload->>'coreCount')::int-1))/2 THEN RAISE EXCEPTION 'S6ag invalid corpus pair ordinal or eligibility';END IF;
   IF p.evaluator_revision='stored-import-evaluator-v34' THEN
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
  IF s6aa_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v23' OR NOT p.rule_ids ? 'S-02' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'CANONRY_AGENT_EVENT_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6z invalid journey evidence';END IF;
  payload:=s6z_expected(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6z invalid original journey ordinal or sequence eligibility';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v28' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ae invalid manifest evidence';END IF;
  payload:=s6ae_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ae invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v27' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ad invalid manifest evidence';END IF;
  payload:=s6ad_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ad invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v26' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ac invalid manifest evidence';END IF;
  payload:=s6ac_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ac invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v25' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6ab invalid manifest evidence';END IF;
  payload:=s6ab_manifest_refs(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload) j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6ab invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' AND s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v24' THEN
  IF s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6aa invalid manifest evidence';END IF;
  IF p.rule_ids ? 'S-01' THEN
   payload:=s6y_expected(p);
   IF EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RETURN NEW;END IF;
  END IF;
  payload:=s6aa_expected(p);
  IF NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload->'refs') j WHERE j=jsonb_build_object('source',NEW.source,'importId',NEW.import_id,'kind',NEW.kind,'ordinal',NEW.ordinal)) THEN RAISE EXCEPTION 'S6aa invalid exact rule union ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AUDIT_MANIFEST_OWNER' THEN
  IF s6z_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v22' OR NOT p.rule_ids ? 'S-01' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AUDIT_MANIFEST_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 39 THEN RAISE EXCEPTION 'S6y invalid manifest evidence';END IF;
  payload:=s6y_elmo_audit_manifest_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR (SELECT count(DISTINCT j->>'group') FROM jsonb_array_elements(payload#>'{receipt,checks}') j WHERE j->>'reportedStatus' IN ('pass','warn','fail'))<>3
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,checks}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6y invalid original check ordinal or eligibility';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='HAR_VIDEO_RESPONSE_OWNER' THEN
  IF s6y_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v21' OR NOT p.rule_ids ? 'M-68' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'HAR_VIDEO_RESPONSE_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 2000 THEN RAISE EXCEPTION 'S6x invalid video evidence';END IF;
  payload:=s6x_har_video_response_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR NEW.ordinal=(payload#>>'{receipt,documentOrdinal}')::int OR NEW.ordinal>(payload#>>'{receipt,counts,nativeEntriesCount}')::int
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,rows}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6x invalid original retained video ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_ARTICLE_PASSAGES_OWNER' THEN
  IF s6x_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v20' OR NOT p.rule_ids ? 'F-06' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_ARTICLE_PASSAGE_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6w invalid article_passages evidence';END IF;
  payload:=s6w_elmo_article_passages_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR payload#>>'{receipt,reportedCheckStatus}' NOT IN ('warn','fail')
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,rows}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6w invalid original affected article_passages ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='ELMO_AGENT_READINESS_OWNER' THEN
  IF s6w_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v19' OR NOT p.rule_ids ? 'M-66' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'ELMO_AGENT_READINESS_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 100 THEN RAISE EXCEPTION 'S6v invalid readiness evidence';END IF;
  payload:=s6v_elmo_agent_readiness_source_data(p.workspace_id,p.project_id,p.config_version_id,p.catalog_version,NEW.import_id,p.created_at,p.max_age_days,false);
  IF payload->'source' IS DISTINCT FROM s OR payload#>>'{receipt,normalizedSha256}' IS DISTINCT FROM NEW.normalized_sha256
   OR payload#>>'{receipt,reportedCheckStatus}' NOT IN ('warn','fail')
   OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(payload#>'{receipt,rows}') j WHERE (j->>'ordinal')::int=NEW.ordinal) THEN RAISE EXCEPTION 'S6v invalid original affected readiness ordinal';END IF;
  RETURN NEW;
 END IF;
 IF NEW.source='CANONRY_TRAFFIC_EVENTS_OWNER' THEN
  IF s6v_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v18' OR NOT p.rule_ids ? 'M-65' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'CANONRY_TRAFFIC_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 2000 THEN RAISE EXCEPTION 'S6t invalid traffic evidence';END IF;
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
  IF s6t_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v17' OR NOT p.rule_ids ? 'M-07' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'HAR_IMAGE_RESPONSE_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 2000 THEN RAISE EXCEPTION 'S6s invalid HAR evidence';END IF;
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
  IF s6s_prior_outer_revision(p.evaluator_revision,p.rule_ids)<>'stored-import-evaluator-v16' OR NOT p.rule_ids ? 'M-X8' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'LIGHTHOUSE_DELIVERY_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 THEN RAISE EXCEPTION 'S6r invalid delivery evidence';END IF;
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
  IF NOT ((s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v14' AND p.rule_ids ?| ARRAY['N-44','N-45','N-46']) OR (s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v15' AND p.rule_ids ? 'S-12')) OR s->>'freshness'<>'FRESH' OR NEW.kind<>'SERP_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 50000 THEN RAISE EXCEPTION 'S6p invalid SERP evidence';END IF;
  -- Original run guard revalidates full source; exact eligible flat refs/group/link union checked at result/deferred commit.
  RETURN NEW;
 END IF;
 IF NEW.source='BROWSER_COMPARISON_REPORT' THEN
  IF s6p_browser_revision(p.evaluator_revision,p.rule_ids) NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') OR NOT ((s6p_browser_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v11' AND p.rule_ids ?| ARRAY['M-18','M-19','M-25']) OR (s6p_browser_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v12' AND p.rule_ids ? 'M-23')) OR s->>'freshness'<>'FRESH' OR NEW.kind<>'BROWSER_PROFILE' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 200 THEN RAISE EXCEPTION 'S6m invalid browser evidence';END IF;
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
  IF s6l_prior_revision(p)<>'stored-import-evaluator-v9' OR NOT p.rule_ids ? 'M-V7' OR s->>'freshness'<>'FRESH' OR NEW.kind<>'GA4_AI_REFERRAL_ROW' OR NEW.ordinal IS NULL OR NEW.ordinal NOT BETWEEN 1 AND 1000 THEN RAISE EXCEPTION 'S6k invalid GA4 session-source evidence';END IF;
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
  IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true,true,true)='stored-import-evaluator-v8')) OR s->>'freshness'<>'FRESH' OR NEW.ordinal IS NULL THEN RAISE EXCEPTION 'S6j invalid Lighthouse evidence';END IF;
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
  IF NOT (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),false,true,true)='stored-import-evaluator-v7')) OR s->>'freshness'<>'FRESH' OR NEW.kind<>'QUERY_PAGE_DAY' OR NEW.ordinal IS NULL THEN RAISE EXCEPTION 'S6i invalid joint evidence';END IF;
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
 IF s6ag_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v29' AND NEW.source='GSC_QUERY_CSV' AND NEW.kind='QUERY' THEN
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
BEGIN
 p:=s6_child_plan(NEW.workspace_id,NEW.project_id,NEW.run_id);legacy_revision:=s6h_legacy_revision(p);
 IF NEW.catalog_version<>p.catalog_version OR NOT p.rule_ids ? NEW.rule_id THEN RAISE EXCEPTION 'S6 rule not selected';END IF;
 IF NOT s1_fixture_code_list_valid(NEW.reason_codes,1,32,'^[A-Z0-9_]{1,64}$') OR NOT s1_fixture_code_list_valid(NEW.missing_sources,0,32,'^[A-Z0-9_.-]{1,64}$') OR jsonb_array_length(NEW.reason_codes)<1 OR jsonb_typeof(NEW.evidence_ids)<>'array' OR jsonb_array_length(NEW.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(NEW.evidence_ids))<>jsonb_array_length(NEW.evidence_ids) OR NEW.matched_evidence_count<>jsonb_array_length(NEW.evidence_ids)+NEW.omitted_evidence_count THEN RAISE EXCEPTION 'S6 invalid result shape';END IF;
 n:=jsonb_array_length(NEW.evidence_ids);
 IF p.evaluator_revision='stored-import-evaluator-v34' AND NEW.rule_id='S-06' THEN PERFORM s6ak_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='GSC_AI_PAGE_ROW') THEN RAISE EXCEPTION 'S6ak AI PAGE evidence only for active S-06';END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND NEW.rule_id='N-04' THEN PERFORM s6aj_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.kind='SERP_FEATURE_BLOCK') THEN RAISE EXCEPTION 'S6aj feature blocks only for active N-04';END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND NEW.rule_id='N-15' THEN PERFORM s6ai_rule_proof(p,NEW);RETURN NEW;END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND NEW.rule_id='N-14' THEN PERFORM s6ah_rule_proof(p,NEW);RETURN NEW;END IF;
 IF p.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND NEW.rule_id='N-03' THEN PERFORM s6ag_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='SERP_ADVANCED_CORPUS_OWNER' OR row_ref.kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS')) THEN
  IF p.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN RAISE EXCEPTION 'S6ai corpus evidence only for selected N-03/N-14/N-15';ELSIF p.evaluator_revision='stored-import-evaluator-v31' THEN RAISE EXCEPTION 'S6ah corpus evidence only for selected N-03/N-14';ELSE RAISE EXCEPTION 'S6ag corpus evidence only for selected V30 N-03';END IF;
 END IF;
 IF s6ag_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v29' AND NEW.rule_id='N-01' THEN PERFORM s6af_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ag_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v29' AND NEW.rule_id<>'N-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='GSC_QUERY_CSV' AND row_ref.kind='QUERY') THEN RAISE EXCEPTION 'S6af unexpected query evidence in prior rule';END IF;
 IF s6aa_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v23' AND NEW.rule_id='S-02' THEN PERFORM s6z_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='CANONRY_AGENT_JOURNEY_OWNER') THEN RAISE EXCEPTION 'S6z journey evidence only for selected V23 S-02';END IF;
 IF s6af_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v28' AND NEW.rule_id='N-26' THEN PERFORM s6ae_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ae_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v27' AND NEW.rule_id='M-63' THEN PERFORM s6ad_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ad_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v26' AND NEW.rule_id='M-56' THEN PERFORM s6ac_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ac_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v25' AND NEW.rule_id='N-10' THEN PERFORM s6ab_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6ab_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v24' AND NEW.rule_id='M-70' THEN PERFORM s6aa_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6z_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v22' AND NEW.rule_id='S-01' THEN PERFORM s6y_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='ELMO_AUDIT_MANIFEST_OWNER') THEN RAISE EXCEPTION 'S6y manifest evidence only for selected V22 S-01';END IF;
 IF s6y_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v21' AND NEW.rule_id='M-68' THEN PERFORM s6x_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='HAR_VIDEO_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6x video evidence only for selected V21 M-68';END IF;
 IF s6x_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v20' AND NEW.rule_id='F-06' THEN PERFORM s6w_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='ELMO_ARTICLE_PASSAGES_OWNER') THEN RAISE EXCEPTION 'S6w article_passages evidence only for selected V20 F-06';END IF;
 IF s6w_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v19' AND NEW.rule_id='M-66' THEN PERFORM s6v_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='ELMO_AGENT_READINESS_OWNER') THEN RAISE EXCEPTION 'S6v readiness evidence only for selected V19 M-66';END IF;
 IF s6v_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v18' AND NEW.rule_id='M-65' THEN PERFORM s6t_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='CANONRY_TRAFFIC_EVENTS_OWNER') THEN RAISE EXCEPTION 'S6t traffic evidence only for selected V18 M-65';END IF;
 IF s6t_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v17' AND NEW.rule_id='M-07' THEN PERFORM s6s_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='HAR_IMAGE_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6s HAR evidence only for selected V17 M-07';END IF;
 IF s6s_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v16' AND NEW.rule_id='M-X8' THEN PERFORM s6r_rule_proof(p,NEW);RETURN NEW;END IF;
 IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='LIGHTHOUSE_DELIVERY_OWNER') THEN RAISE EXCEPTION 'S6r delivery evidence only for selected V16 M-X8';END IF;
 IF s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v15' AND NEW.rule_id='S-12' THEN PERFORM s6q_rule_proof(p,NEW);RETURN NEW;END IF;
 IF s6r_prior_outer_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') AND s6p_rule(NEW.rule_id) THEN PERFORM s6p_rule_proof(p,NEW);RETURN NEW;END IF;
 IF NEW.serp_witness_groups IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(NEW.evidence_ids) j(id) JOIN s6_stored_evidence row_ref ON (row_ref.workspace_id,row_ref.project_id,row_ref.run_id,row_ref.id)=(NEW.workspace_id,NEW.project_id,NEW.run_id,j.id::uuid) WHERE row_ref.source='SERP_ADVANCED_OWNER') THEN RAISE EXCEPTION 'S6p SERP witness only for selected V14 family';END IF;
 IF s6p_outer_revision(p.evaluator_revision,p.rule_ids)='stored-import-evaluator-v13' AND s6o_rule(NEW.rule_id) THEN PERFORM s6o_rule_proof(p,NEW);RETURN NEW;END IF;
 IF NEW.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6o Canonry groups require V13 selected family';END IF;
 IF s6p_browser_revision(p.evaluator_revision,p.rule_ids) IN ('stored-import-evaluator-v11','stored-import-evaluator-v12') AND s6n_browser_rule(s6p_browser_revision(p.evaluator_revision,p.rule_ids),NEW.rule_id) THEN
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
 IF (s6l_prior_revision(p)='stored-import-evaluator-v8' OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true,true,true)='stored-import-evaluator-v8')) AND s6j_new_rule(NEW.rule_id) THEN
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
 IF (s6l_prior_revision(p)='stored-import-evaluator-v7' OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true,true)='stored-import-evaluator-v7') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),false,true,true)='stored-import-evaluator-v7')) AND s6i_new_rule(NEW.rule_id) THEN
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
 IF (s6l_prior_revision(p)='stored-import-evaluator-v6' OR (s6l_prior_revision(p)='stored-import-evaluator-v7' AND s6i_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v8' AND s6j_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),false,true)='stored-import-evaluator-v6') OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND s6k_legacy_revision(s6ag_residual_rules(p.evaluator_revision,p.rule_ids),s6ag_residual_sources(p.evaluator_revision,s6aj_residual_sources(p.evaluator_revision,p.rule_ids,p.sources)),false,false,true)='stored-import-evaluator-v6')) AND s6h_new_rule(NEW.rule_id) THEN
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
   SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=e.source;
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
   SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=e.source;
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
   SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=e.source;
   data:=s6_source_data(NEW.workspace_id,NEW.project_id,p.config_version_id,e.source,e.import_id,p.created_at,p.max_age_days,false)->'receipt';
   row_data:=data->'issues'->(e.ordinal-1);
   IF src->>'freshness'='FRESH' AND row_data->>'sameDomain'='true' AND
    ((e.source='CRAWLSEO' AND (CASE NEW.rule_id WHEN 'M-34' THEN row_data->>'type' IN ('MISSING_TITLE','DUPLICATE_TITLE') ELSE row_data->>'type' IN ('MISSING_DESCRIPTION','DUPLICATE_DESCRIPTION') END))
    OR (e.source='OPENSEO' AND (CASE NEW.rule_id WHEN 'M-34' THEN row_data->>'issueType' IN ('missing-title','duplicate-title') ELSE row_data->>'issueType' IN ('missing-meta-description','duplicate-meta-description') END))) THEN candidate_hashes:=array_append(candidate_hashes,row_data->>'urlSha256');END IF;
  END IF;
  IF NEW.verdict='FAIL' THEN
   SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'=e.source;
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
  SELECT j INTO src FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GSC_QUERY_CSV';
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
  SELECT j INTO curr FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GA4_LANDING_CURRENT_CSV';
  SELECT j INTO base FROM jsonb_array_elements(p.sources) j WHERE j->>'source'='GA4_LANDING_BASELINE_CSV';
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
DECLARE src jsonb;expected jsonb;actual_refs jsonb;corpus_expected jsonb;host_expected jsonb;member_expected jsonb;feature_expected jsonb;feature_n int;ai_expected jsonb;ai_n int;ai_prior_page_allowed boolean:=true;member_n int;corpus_n int;host_n int;prior_query_refs jsonb;compatible_n07 boolean:=false;legacy_revision text;effective text;n int;legacy_cap int;legacy_n int;browser_n int;serp_n int;delivery_n int;har_n int;traffic_n int;readiness_n int;passages_n int;video_n int;manifest_n int;journey_n int;
BEGIN
 SELECT * INTO rr FROM s6_stored_run WHERE (workspace_id,project_id,id)=(w,pid,run_id);
 IF NOT FOUND THEN RAISE EXCEPTION 'S6m run unavailable';END IF;
 SELECT * INTO pl FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(w,pid,rr.plan_id);
 IF NOT FOUND OR pl.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') OR s6m_plan_proof(pl) IS NOT TRUE
 OR rr.created_by IS DISTINCT FROM pl.created_by OR rr.plan_hash IS DISTINCT FROM pl.plan_hash OR rr.status IS DISTINCT FROM 'COMPLETED_PARTIAL'
 OR rr.request_sha256 IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('planId',pl.id,'planHash',pl.plan_hash)::text,'UTF8')),'hex')
 OR NOT isfinite(rr.created_at) OR rr.created_at>clock_timestamp() OR rr.created_at<pl.created_at OR rr.created_at>=pl.expires_at OR rr.finished_at IS DISTINCT FROM rr.created_at
 THEN RAISE EXCEPTION 'S6m run envelope';END IF;
 effective:=s6l_prior_revision(pl);legacy_revision:=s6h_legacy_revision(pl);
 IF pl.evaluator_revision='stored-import-evaluator-v34' THEN ai_prior_page_allowed:=EXISTS(SELECT 1 FROM jsonb_array_elements(s6ak_residual_sources(pl.evaluator_revision,pl.rule_ids,pl.sources)) j WHERE j->>'source'='GSC_PAGE_CSV');END IF;
 legacy_cap:=CASE WHEN effective='stored-import-evaluator-v9' THEN 3600 ELSE 3500 END;
 SELECT count(*) FILTER(WHERE kind='GSC_AI_PAGE_ROW')::int,count(*) FILTER(WHERE kind<>'GSC_AI_PAGE_ROW' AND source NOT IN ('BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER'))::int,count(*) FILTER(WHERE source='BROWSER_COMPARISON_REPORT')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_OWNER' AND kind='SERP_ROW')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_OWNER' AND kind='SERP_FEATURE_BLOCK')::int,count(*) FILTER(WHERE source='LIGHTHOUSE_DELIVERY_OWNER')::int,count(*) FILTER(WHERE source='HAR_IMAGE_RESPONSE_OWNER')::int,count(*) FILTER(WHERE source='CANONRY_TRAFFIC_EVENTS_OWNER')::int,count(*) FILTER(WHERE source='ELMO_AGENT_READINESS_OWNER')::int,count(*) FILTER(WHERE source='ELMO_ARTICLE_PASSAGES_OWNER')::int,count(*) FILTER(WHERE source='HAR_VIDEO_RESPONSE_OWNER')::int,count(*) FILTER(WHERE source='ELMO_AUDIT_MANIFEST_OWNER')::int,count(*) FILTER(WHERE source='CANONRY_AGENT_JOURNEY_OWNER')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_CORPUS_OWNER' AND kind='SERP_CORPUS_PAIR')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_CORPUS_OWNER' AND kind='SERP_CORPUS_HOST')::int,count(*) FILTER(WHERE source='SERP_ADVANCED_CORPUS_OWNER' AND kind='SERP_CORPUS_MEMBER_RANKS')::int INTO ai_n,legacy_n,browser_n,serp_n,feature_n,delivery_n,har_n,traffic_n,readiness_n,passages_n,video_n,manifest_n,journey_n,corpus_n,host_n,member_n FROM s6_stored_evidence WHERE (workspace_id,project_id,s6_stored_evidence.run_id)=(w,pid,rr.id);
 IF ai_n>(CASE WHEN pl.evaluator_revision='stored-import-evaluator-v34' AND pl.rule_ids ? 'S-06' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='GSC_PAGE_CSV') THEN 100 ELSE 0 END) OR feature_n>(CASE WHEN pl.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-04' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 100 ELSE 0 END) OR member_n>(CASE WHEN pl.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-15' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 10 ELSE 0 END) OR host_n>(CASE WHEN pl.evaluator_revision IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-14' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 100 ELSE 0 END) OR corpus_n>(CASE WHEN pl.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-03' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_CORPUS_OWNER') THEN 45 ELSE 0 END) OR journey_n>(CASE WHEN s6aa_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v23' AND pl.rule_ids ? 'S-02' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='CANONRY_AGENT_JOURNEY_OWNER') THEN 100 ELSE 0 END) OR manifest_n>(CASE WHEN s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v28' THEN jsonb_array_length(s6ae_manifest_refs(pl)) WHEN s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v27' THEN jsonb_array_length(s6ad_manifest_refs(pl)) WHEN s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v26' THEN jsonb_array_length(s6ac_manifest_refs(pl)) WHEN s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v25' THEN jsonb_array_length(s6ab_manifest_refs(pl)) WHEN s6z_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v22' AND pl.rule_ids ? 'S-01' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER') THEN 39 WHEN s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v24' AND pl.rule_ids ? 'M-70' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='ELMO_AUDIT_MANIFEST_OWNER') THEN 1 ELSE 0 END) OR video_n>(CASE WHEN s6y_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v21' AND pl.rule_ids ? 'M-68' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='HAR_VIDEO_RESPONSE_OWNER') THEN 100 ELSE 0 END) OR passages_n>(CASE WHEN s6x_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v20' AND pl.rule_ids ? 'F-06' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='ELMO_ARTICLE_PASSAGES_OWNER') THEN 100 ELSE 0 END) OR readiness_n>(CASE WHEN s6w_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v19' AND pl.rule_ids ? 'M-66' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='ELMO_AGENT_READINESS_OWNER') THEN 100 ELSE 0 END) OR traffic_n>(CASE WHEN s6v_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v18' AND pl.rule_ids ? 'M-65' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='CANONRY_TRAFFIC_EVENTS_OWNER') THEN 100 ELSE 0 END) OR har_n>(CASE WHEN s6t_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v17' AND pl.rule_ids ? 'M-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='HAR_IMAGE_RESPONSE_OWNER') THEN 100 ELSE 0 END) OR delivery_n>(CASE WHEN s6s_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v16' AND pl.rule_ids ? 'M-X8' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='LIGHTHOUSE_DELIVERY_OWNER') THEN 100 ELSE 0 END) OR legacy_n>legacy_cap OR browser_n>200 OR serp_n>(CASE WHEN NOT EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER') THEN 0 WHEN s6r_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v15' THEN 100 + CASE WHEN pl.rule_ids ?| ARRAY['N-44','N-45','N-46'] THEN 300 ELSE 0 END ELSE 300 END) OR (serp_n>0 AND (s6r_prior_outer_revision(pl.evaluator_revision,pl.rule_ids) NOT IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='SERP_ADVANCED_OWNER'))) OR (browser_n>0 AND NOT EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='BROWSER_COMPARISON_REPORT')) THEN RAISE EXCEPTION 'S6m distinct evidence partition cap';END IF;
 IF (SELECT count(*) FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id))<>jsonb_array_length(pl.rule_ids)
 OR EXISTS(SELECT 1 FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND NOT pl.rule_ids ? x.rule_id)
 OR EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND NOT EXISTS(SELECT 1 FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) AND x.evidence_ids ? e.id::text))
 THEN RAISE EXCEPTION 'S6m incomplete exact rule/evidence union';END IF;

 IF pl.evaluator_revision='stored-import-evaluator-v34' AND pl.rule_ids ? 'S-06' THEN
  -- Full original proof was executed independently above. One local exact expected union.
  ai_expected:=s6ak_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='GSC_PAGE_CSV' AND e.kind='GSC_AI_PAGE_ROW';
  IF actual_refs IS DISTINCT FROM ai_expected->'refs' THEN RAISE EXCEPTION 'S6ak exact retained AI PAGE evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.kind='GSC_AI_PAGE_ROW' AND e.source<>'GSC_PAGE_CSV') OR (e.source='GSC_PAGE_CSV' AND e.kind<>'GSC_AI_PAGE_ROW' AND NOT ai_prior_page_allowed))) THEN RAISE EXCEPTION 'S6ak evidence prior/source binding';END IF;
 IF pl.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-04' THEN
  -- Full original proof already performed above. Independent expected set, exactly once.
  feature_expected:=s6aj_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_OWNER' AND e.kind='SERP_FEATURE_BLOCK';
  IF actual_refs IS DISTINCT FROM feature_expected->'refs' THEN RAISE EXCEPTION 'S6aj exact retained feature block evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.source='SERP_ADVANCED_OWNER') IS DISTINCT FROM (e.kind IN ('SERP_ROW','SERP_FEATURE_BLOCK')))) THEN RAISE EXCEPTION 'S6aj SERP kind/source binding';END IF;
 IF pl.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-03' THEN
  -- Full plan/original proof completed above. Compute compact expected union once.
  corpus_expected:=s6ag_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_CORPUS_OWNER' AND e.kind='SERP_CORPUS_PAIR';
  IF actual_refs IS DISTINCT FROM corpus_expected->'refs' THEN RAISE EXCEPTION 'S6ag exact corpus evidence union';END IF;
 END IF;
 IF pl.evaluator_revision IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-14' THEN
  host_expected:=s6ah_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_CORPUS_OWNER' AND e.kind='SERP_CORPUS_HOST';
  IF actual_refs IS DISTINCT FROM host_expected->'refs' THEN RAISE EXCEPTION 'S6ah exact corpus host evidence union';END IF;
 END IF;
 IF pl.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND pl.rule_ids ? 'N-15' THEN
  member_expected:=s6ai_expected(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='SERP_ADVANCED_CORPUS_OWNER' AND e.kind='SERP_CORPUS_MEMBER_RANKS';
  IF actual_refs IS DISTINCT FROM member_expected->'refs' THEN RAISE EXCEPTION 'S6ai exact corpus member rank evidence union';END IF;
 END IF;
 IF EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND ((e.source='SERP_ADVANCED_CORPUS_OWNER') IS DISTINCT FROM (e.kind IN ('SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS')))) THEN RAISE EXCEPTION 'S6ah corpus evidence kind/source binding';END IF;
 IF s6ag_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v29' THEN
  expected:=s6af_expected(pl);
  compatible_n07:=pl.rule_ids ? 'N-07' AND EXISTS(SELECT 1 FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'='GSC_QUERY_CSV' AND j->>'freshness'='FRESH' AND j->>'searchType'='WEB' AND j->>'scope'='OVERALL' AND j->'ownerDeclaredFinal'='true'::jsonb AND (j->>'endDate')::date-(j->>'startDate')::date=27);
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
 IF s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v28' THEN
  expected:=s6ae_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ae exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v27' THEN
  expected:=s6ad_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ad exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v26' THEN
  expected:=s6ac_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ac exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v25' THEN
  expected:=s6ab_manifest_refs(pl);
  SELECT coalesce(jsonb_agg(jsonb_build_object('source',e.source,'importId',e.import_id,'kind',e.kind,'ordinal',e.ordinal) ORDER BY e.ordinal,e.id),'[]'::jsonb) INTO actual_refs FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER';
  IF actual_refs IS DISTINCT FROM expected THEN RAISE EXCEPTION 'S6ab exact shared evidence union';END IF;
 END IF;
 IF s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v24' AND EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) AND e.source='ELMO_AUDIT_MANIFEST_OWNER' GROUP BY e.source,e.import_id,e.kind,e.ordinal HAVING count(*)<>1) THEN RAISE EXCEPTION 'S6aa duplicate shared evidence row';END IF;
 FOR ev IN SELECT * FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(w,pid,rr.id) LOOP
  SELECT j INTO src FROM jsonb_array_elements(pl.sources) j WHERE j->>'source'=ev.source AND (j->>'importId')::uuid=ev.import_id;
  IF NOT FOUND OR ev.normalized_sha256 IS DISTINCT FROM src->>'normalizedSha256' THEN RAISE EXCEPTION 'S6m unbound historical evidence';END IF;
 END LOOP;
 FOR r IN SELECT * FROM s6_stored_rule_result x WHERE (x.workspace_id,x.project_id,x.run_id)=(w,pid,rr.id) LOOP
  IF r.catalog_version IS DISTINCT FROM pl.catalog_version OR NOT s1_fixture_code_list_valid(r.reason_codes,1,32,'^[A-Z0-9_]{1,64}$') OR NOT s1_fixture_code_list_valid(r.missing_sources,0,32,'^[A-Z0-9_.-]{1,64}$')
   OR jsonb_typeof(r.evidence_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(r.evidence_ids)>100 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements_text(r.evidence_ids))<>jsonb_array_length(r.evidence_ids)
   OR r.matched_evidence_count<>jsonb_array_length(r.evidence_ids)+r.omitted_evidence_count THEN RAISE EXCEPTION 'S6m historical result shape';END IF;
  n:=jsonb_array_length(r.evidence_ids);
  IF pl.evaluator_revision='stored-import-evaluator-v34' AND r.rule_id='S-06' THEN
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
  IF pl.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34') AND r.rule_id='N-04' THEN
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
  IF pl.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND r.rule_id='N-15' THEN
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
  IF pl.evaluator_revision IN ('stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND r.rule_id='N-14' THEN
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
  IF pl.evaluator_revision IN ('stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') AND r.rule_id='N-03' THEN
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
   IF pl.evaluator_revision IN ('stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN RAISE EXCEPTION 'S6ai corpus evidence only for selected N-03/N-14/N-15';ELSIF pl.evaluator_revision='stored-import-evaluator-v31' THEN RAISE EXCEPTION 'S6ah corpus evidence only for selected N-03/N-14';ELSE RAISE EXCEPTION 'S6ag corpus evidence only for selected V30 N-03';END IF;
  END IF;
  IF s6ag_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v29' AND r.rule_id='N-01' THEN PERFORM s6af_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ag_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v29' AND (r.rule_id<>'N-07' OR NOT compatible_n07) AND EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='GSC_QUERY_CSV' AND e.kind='QUERY') THEN RAISE EXCEPTION 'S6af unexpected query evidence in prior rule';END IF;
  IF s6aa_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v23' AND r.rule_id='S-02' THEN PERFORM s6z_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='CANONRY_AGENT_JOURNEY_OWNER') THEN RAISE EXCEPTION 'S6z unexpected journey evidence in prior rule';END IF;
  IF s6af_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v28' AND r.rule_id='N-26' THEN PERFORM s6ae_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ae_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v27' AND r.rule_id='M-63' THEN PERFORM s6ad_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ad_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v26' AND r.rule_id='M-56' THEN PERFORM s6ac_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ac_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v25' AND r.rule_id='N-10' THEN PERFORM s6ab_rule_proof(pl,r);CONTINUE;END IF;
  IF s6ab_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v24' AND r.rule_id='M-70' THEN PERFORM s6aa_rule_proof(pl,r);CONTINUE;END IF;
  IF s6z_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v22' AND r.rule_id='S-01' THEN PERFORM s6y_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='ELMO_AUDIT_MANIFEST_OWNER') THEN RAISE EXCEPTION 'S6y unexpected manifest evidence in prior rule';END IF;
  IF s6y_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v21' AND r.rule_id='M-68' THEN PERFORM s6x_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='HAR_VIDEO_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6x unexpected video evidence in prior rule';END IF;
  IF s6x_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v20' AND r.rule_id='F-06' THEN PERFORM s6w_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='ELMO_ARTICLE_PASSAGES_OWNER') THEN RAISE EXCEPTION 'S6w unexpected article_passages evidence in prior rule';END IF;
  IF s6w_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v19' AND r.rule_id='M-66' THEN PERFORM s6v_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='ELMO_AGENT_READINESS_OWNER') THEN RAISE EXCEPTION 'S6v unexpected readiness evidence in prior rule';END IF;
  IF s6v_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v18' AND r.rule_id='M-65' THEN PERFORM s6t_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='CANONRY_TRAFFIC_EVENTS_OWNER') THEN RAISE EXCEPTION 'S6t unexpected traffic evidence in prior rule';END IF;
  IF s6t_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v17' AND r.rule_id='M-07' THEN PERFORM s6s_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='HAR_IMAGE_RESPONSE_OWNER') THEN RAISE EXCEPTION 'S6s unexpected HAR evidence in prior rule';END IF;
  IF s6s_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v16' AND r.rule_id='M-X8' THEN PERFORM s6r_rule_proof(pl,r);CONTINUE;END IF;
  IF EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='LIGHTHOUSE_DELIVERY_OWNER') THEN RAISE EXCEPTION 'S6r unexpected delivery evidence in prior rule';END IF;
  IF s6r_prior_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v15' AND r.rule_id='S-12' THEN PERFORM s6q_rule_proof(pl,r);CONTINUE;END IF;
  IF s6r_prior_outer_revision(pl.evaluator_revision,pl.rule_ids) IN ('stored-import-evaluator-v14','stored-import-evaluator-v15') AND s6p_rule(r.rule_id) THEN PERFORM s6p_rule_proof(pl,r);CONTINUE;END IF;
  IF r.serp_witness_groups IS NOT NULL OR EXISTS(SELECT 1 FROM jsonb_array_elements_text(r.evidence_ids) ids(id) JOIN s6_stored_evidence e ON (e.workspace_id,e.project_id,e.run_id,e.id)=(w,pid,rr.id,ids.id::uuid) WHERE e.source='SERP_ADVANCED_OWNER') THEN RAISE EXCEPTION 'S6p unexpected SERP witness in prior rule';END IF;
  IF s6p_outer_revision(pl.evaluator_revision,pl.rule_ids)='stored-import-evaluator-v13' AND s6o_rule(r.rule_id) THEN PERFORM s6o_rule_proof(pl,r);CONTINUE;END IF;
  IF r.canonry_issue_witness_groups IS NOT NULL THEN RAISE EXCEPTION 'S6o unexpected group for prior rule';END IF;
  IF s6n_browser_rule(s6p_browser_revision(pl.evaluator_revision,pl.rule_ids),r.rule_id) THEN PERFORM s6m_rule_proof(pl,r);CONTINUE;END IF;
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
EXCEPTION WHEN OTHERS THEN
 IF SQLERRM='INVALID_STORED_SOURCE' OR SQLERRM='SOURCE_IMPORT_UNAVAILABLE' THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';END IF;
 RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_RESULT';
END $$;

CREATE OR REPLACE FUNCTION s6_run_commit() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;
BEGIN
 SELECT * INTO p FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(NEW.workspace_id,NEW.project_id,NEW.plan_id);
 IF p.evaluator_revision IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34') THEN PERFORM s6m_run_proof(NEW.workspace_id,NEW.project_id,NEW.id);RETURN NULL;END IF;
 IF (SELECT count(*) FROM s6_stored_rule_result WHERE (workspace_id,project_id,run_id)=(NEW.workspace_id,NEW.project_id,NEW.id))<>jsonb_array_length(p.rule_ids)
 OR EXISTS(SELECT 1 FROM s6_stored_evidence e WHERE (e.workspace_id,e.project_id,e.run_id)=(NEW.workspace_id,NEW.project_id,NEW.id) AND NOT EXISTS(SELECT 1 FROM s6_stored_rule_result rr WHERE (rr.workspace_id,rr.project_id,rr.run_id)=(e.workspace_id,e.project_id,e.run_id) AND rr.evidence_ids ? e.id::text))
 OR (p.evaluator_revision='stored-import-evaluator-v10' AND s6l_prior_revision(p)<>'stored-import-evaluator-v9' AND (SELECT count(*) FROM s6_stored_evidence WHERE (workspace_id,project_id,run_id)=(NEW.workspace_id,NEW.project_id,NEW.id))>3500)
 OR (s6l_prior_revision(p)='stored-import-evaluator-v9' AND (SELECT count(*) FROM s6_stored_evidence WHERE (workspace_id,project_id,run_id)=(NEW.workspace_id,NEW.project_id,NEW.id))>3600)
 THEN RAISE EXCEPTION 'S6 incomplete atomic run';END IF;RETURN NULL;
END $$;

REVOKE EXECUTE ON FUNCTION s6ak_prior_outer_revision(text,jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_residual_rules(text,jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_prior_selections_allowed(jsonb,jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_residual_sources(text,jsonb,jsonb) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_gsc_ai_source_data(uuid,uuid,uuid,uuid,timestamptz,int,boolean) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_bound_page(s6_stored_plan) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_ai_page_rows(jsonb,timestamptz,timestamptz,int,int) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_expected(s6_stored_plan) FROM PUBLIC;
REVOKE EXECUTE ON FUNCTION s6ak_rule_proof(s6_stored_plan,s6_stored_rule_result) FROM PUBLIC;
