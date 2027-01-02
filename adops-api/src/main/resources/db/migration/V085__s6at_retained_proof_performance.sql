-- V085: preserve all V41 evidence, identity, validation, ACL, and selection semantics. Reuse completed pure local projections; canonical byte encoding unchanged.

-- V085 performance only: reuse prior immutable projections. No proof, ACL or revision change.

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
  -- Reuse the completely validated V40 selector projection in nested pure helpers only.
  p.evaluator_revision:=v083_rev;p.rule_ids:=v083_rules;p.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  -- Reuse the same already-computed V39 projection for lower pure helpers only.
  p.evaluator_revision:=v082_rev;p.rule_ids:=v082_rules;p.sources:=v082_sources;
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
  -- Reuse the completely validated V40 selector projection in nested pure helpers only.
  p.evaluator_revision:=v083_rev;p.rule_ids:=v083_rules;p.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  -- Reuse the same already-computed V39 projection for lower pure helpers only.
  p.evaluator_revision:=v082_rev;p.rule_ids:=v082_rules;p.sources:=v082_sources;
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
  -- Reuse the completely validated V40 selector projection in nested pure helpers only.
  p.evaluator_revision:=v083_rev;p.rule_ids:=v083_rules;p.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  -- Reuse the same already-computed V39 projection for lower pure helpers only.
  p.evaluator_revision:=v082_rev;p.rule_ids:=v082_rules;p.sources:=v082_sources;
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
  -- Reuse the completely validated V40 selector projection in nested pure helpers only.
  p.evaluator_revision:=v083_rev;p.rule_ids:=v083_rules;p.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  -- Reuse the same already-computed V39 projection for lower pure helpers only.
  p.evaluator_revision:=v082_rev;p.rule_ids:=v082_rules;p.sources:=v082_sources;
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
  -- Reuse the completely validated V40 selector projection in nested pure helpers only.
  p.evaluator_revision:=v083_rev;p.rule_ids:=v083_rules;p.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  -- Reuse the same already-computed V39 projection for lower pure helpers only.
  p.evaluator_revision:=v082_rev;p.rule_ids:=v082_rules;p.sources:=v082_sources;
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
  -- Reuse the completely validated V40 selector projection in nested pure helpers only.
  p.evaluator_revision:=v083_rev;p.rule_ids:=v083_rules;p.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(p);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  -- Reuse the same already-computed V39 projection for lower pure helpers only.
  p.evaluator_revision:=v082_rev;p.rule_ids:=v082_rules;p.sources:=v082_sources;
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

-- V085 performance only: reuse exact completed immutable local selector prefixes;
-- original actual plan, source proof, snapshot and trigger semantics remain unchanged.

CREATE OR REPLACE FUNCTION s6ag_bound_corpus(p s6_stored_plan) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;src jsonb;im s3x_serp_corpus_import%ROWTYPE;pr s3x_serp_corpus_preview%ROWTYPE;r jsonb;meta jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE selector_plan s6_stored_plan%ROWTYPE;
BEGIN
 -- Only the pure selector sees this local projection; all row identity, proof,
 -- scoped reads and snapshots continue to use original p unchanged.
 selector_plan:=p;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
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
DECLARE selector_plan s6_stored_plan%ROWTYPE;
BEGIN
 -- Only the pure selector sees this local projection; all row identity, proof,
 -- scoped reads and snapshots continue to use original p unchanged.
 selector_plan:=p;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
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
DECLARE selector_plan s6_stored_plan%ROWTYPE;
BEGIN
 -- Only the pure selector sees this local projection; all row identity, proof,
 -- scoped reads and snapshots continue to use original p unchanged.
 selector_plan:=p;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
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
DECLARE selector_plan s6_stored_plan%ROWTYPE;
BEGIN
 -- Only the pure selector sees this local projection; all row identity, proof,
 -- scoped reads and snapshots continue to use original p unchanged.
 selector_plan:=p;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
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

CREATE OR REPLACE FUNCTION s6_evidence_guard() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE p s6_stored_plan%ROWTYPE;DECLARE s jsonb;DECLARE paired_page jsonb;DECLARE paired_open jsonb;DECLARE page_src jsonb;DECLARE open_src jsonb;DECLARE payload jsonb;DECLARE arr jsonb;DECLARE joint_row jsonb;DECLARE audit_row jsonb;DECLARE audit_order int;DECLARE original_ordinal int;DECLARE v34_host_ordinal_allowed boolean;DECLARE v34_ordinal_allowed boolean;DECLARE v34_feature_count int;DECLARE v34_member jsonb;DECLARE v34_observed timestamptz;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE selector_plan s6_stored_plan%ROWTYPE;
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
 -- Only the pure selector sees this local projection; all row identity, proof,
 -- scoped reads and snapshots continue to use original p unchanged.
 selector_plan:=p;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=v082_rules-ARRAY['S-07','S-17'];v078_sources:=v082_sources;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=CASE WHEN v082_rules ? 'F-09' THEN 'stored-import-evaluator-v35'
 WHEN v082_rules ? 'S-06' THEN 'stored-import-evaluator-v34'
 WHEN v082_rules ? 'N-04' THEN 'stored-import-evaluator-v33'
 WHEN v082_rules ? 'N-15' THEN 'stored-import-evaluator-v32'
 WHEN v082_rules ? 'N-14' THEN 'stored-import-evaluator-v31'
 WHEN v082_rules ? 'N-03' THEN 'stored-import-evaluator-v30' ELSE s6am_prior_revision(selector_plan) END;v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=v082_sources; ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 IF v082_rev='stored-import-evaluator-v38' AND (jsonb_array_length(v078_rules)=0 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(v078_sources) j WHERE j->>'source'=NEW.source AND (j->>'importId')::uuid=NEW.import_id)) THEN RAISE EXCEPTION 'S6ao evidence not admitted to prior projection';END IF;
 IF v082_rev='stored-import-evaluator-v37' AND NEW.kind NOT IN ('GSC_F09_PAGE_ROW','OPENSEO_F09_PAGE_ROW','GSC_AI_PAGE_ROW','SERP_FEATURE_BLOCK','SERP_CORPUS_PAIR','SERP_CORPUS_HOST','SERP_CORPUS_MEMBER_RANKS') THEN
  v078_rev:=s6an_prior_revision(selector_plan);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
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

-- V085 performance only: single validated shape pass and exact candidate hash semijoin.

CREATE OR REPLACE FUNCTION s6ar_residual_sources(revision text,rules jsonb,sources jsonb) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE STRICT AS $$
DECLARE old_rules jsonb;old_sources jsonb;selections jsonb;candidate jsonb;remove_kinds text[];mask int;
DECLARE rules_n int;sources_n int;distinct_rules int;distinct_sources int;bad_rules boolean;bad_sources boolean;source_names text[];source_ids text[];
BEGIN
 IF revision<>'stored-import-evaluator-v40' THEN RETURN sources;END IF;
 IF jsonb_typeof(rules) IS DISTINCT FROM 'array' OR NOT rules ? 'N-12' OR jsonb_typeof(sources) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S6ar invalid original selection';END IF;
 -- Preserve the original cardinality/shape/duplicate error classes, but
 -- inspect each bounded JSON array once. Invalid original shape must be
 -- rejected before any UUID cast; only a validated canonical UUID string
 -- reaches the parsed-UUID distinctness check.
 rules_n:=jsonb_array_length(rules);sources_n:=jsonb_array_length(sources);
 IF rules_n NOT BETWEEN 1 AND 184 OR sources_n NOT BETWEEN 1 AND 24 THEN RAISE EXCEPTION 'S6ar invalid original shape';END IF;
 SELECT bool_or(jsonb_typeof(j) IS DISTINCT FROM 'string' OR NOT coalesce(j#>>'{}' ~ '^[A-Za-z0-9_-]{1,64}$',false)),count(DISTINCT j#>>'{}')::int
 INTO bad_rules,distinct_rules FROM jsonb_array_elements(rules) j;
 IF bad_rules OR distinct_rules<>rules_n THEN RAISE EXCEPTION 'S6ar invalid original shape';END IF;
 SELECT bool_or(jsonb_typeof(j) IS DISTINCT FROM 'object' OR jsonb_typeof(j->'source') IS DISTINCT FROM 'string' OR j->>'source' NOT IN ('CRAWLSEO','CANONRY','OPENSEO','ELMO','GSC_PAGE_CSV','GSC_QUERY_CSV','GA4_LANDING_CURRENT_CSV','GA4_LANDING_BASELINE_CSV','CANONRY_GRAPH','GSC_QUERY_PAGE_DAY_CSV','LIGHTHOUSE_REPORT','GA4_AI_REFERRAL_CSV','BROWSER_COMPARISON_REPORT','SERP_ADVANCED_OWNER','LIGHTHOUSE_DELIVERY_OWNER','HAR_IMAGE_RESPONSE_OWNER','CANONRY_TRAFFIC_EVENTS_OWNER','ELMO_AGENT_READINESS_OWNER','ELMO_ARTICLE_PASSAGES_OWNER','HAR_VIDEO_RESPONSE_OWNER','ELMO_AUDIT_MANIFEST_OWNER','CANONRY_AGENT_JOURNEY_OWNER','SERP_ADVANCED_CORPUS_OWNER','HAR_HTTP_COMPARISON_OWNER') OR jsonb_typeof(j->'importId') IS DISTINCT FROM 'string' OR NOT coalesce(j->>'importId'~*'^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$',false)),
 count(DISTINCT j->>'source')::int,array_agg(j->>'source'),array_agg(j->>'importId')
 INTO bad_sources,distinct_sources,source_names,source_ids FROM jsonb_array_elements(sources) j;
 IF bad_sources OR sources_n>((CASE WHEN rules ?| ARRAY['N-03','N-14','N-15'] THEN 23 ELSE 22 END)+(CASE WHEN 'HAR_HTTP_COMPARISON_OWNER'=ANY(source_names) THEN 1 ELSE 0 END)) THEN RAISE EXCEPTION 'S6ar invalid original shape';END IF;
 IF distinct_sources<>sources_n OR (SELECT count(DISTINCT v::uuid) FROM unnest(source_ids) v)<>sources_n THEN RAISE EXCEPTION 'S6ar duplicate original selection';END IF;

 old_rules:=s6ar_residual_rules(revision,rules);
 IF jsonb_array_length(old_rules)=0 THEN
  IF jsonb_array_length(sources)<>2 OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='GSC_PAGE_CSV') OR NOT EXISTS(SELECT 1 FROM jsonb_array_elements(sources) j WHERE j->>'source'='OPENSEO') THEN RAISE EXCEPTION 'S6ar pure rule requires PAGE and OpenSEO';END IF;
  RETURN '[]'::jsonb;
 END IF;
 -- Exact source-only fast branch: with N01 as a mandatory nonempty lower base, each
 -- listed newer mixed family admits its own optional sources and strips only those.
 -- F09 can retain PAGE/OpenSEO, S06 PAGE, S07 Lighthouse, S17 CrawlSEO, N04
 -- standalone SERP, N09 joint and standalone SERP, C corpus, and B HAR. Each family
 -- projects recursively to the same admitted N01 + QUERY base. All other shapes
 -- below execute the exact ordered released Q loop. Original shape/caps/uniqueness
 -- above are unchanged; independent authorization boundaries still execute full Q.
 IF old_rules ?& ARRAY['N-01','F-09','S-07','S-17']
 AND old_rules <@ '["N-01","F-09","S-07","S-17","S-06","N-04","N-03","N-14","N-15","N-09","M-24","M-X3"]'::jsonb
 AND 'GSC_QUERY_CSV'=ANY(source_names)
 AND source_names <@ (ARRAY['GSC_QUERY_CSV','GSC_PAGE_CSV','OPENSEO','LIGHTHOUSE_REPORT','CRAWLSEO']
  || CASE WHEN old_rules ?| ARRAY['N-04','N-09'] THEN ARRAY['SERP_ADVANCED_OWNER'] ELSE ARRAY[]::text[] END
  || CASE WHEN old_rules ? 'N-09' THEN ARRAY['GSC_QUERY_PAGE_DAY_CSV'] ELSE ARRAY[]::text[] END
  || CASE WHEN old_rules ?| ARRAY['N-03','N-14','N-15'] THEN ARRAY['SERP_ADVANCED_CORPUS_OWNER'] ELSE ARRAY[]::text[] END
  || CASE WHEN old_rules ?| ARRAY['M-24','M-X3'] THEN ARRAY['HAR_HTTP_COMPARISON_OWNER'] ELSE ARRAY[]::text[] END) THEN RETURN sources;END IF;
 FOR mask IN 0..3 LOOP
  remove_kinds:=CASE mask WHEN 0 THEN ARRAY[]::text[] WHEN 1 THEN ARRAY['OPENSEO'] WHEN 2 THEN ARRAY['GSC_PAGE_CSV'] ELSE ARRAY['OPENSEO','GSC_PAGE_CSV'] END;
  IF mask<>0 AND (SELECT count(*) FROM jsonb_array_elements(sources) j WHERE j->>'source'=ANY(remove_kinds))<>cardinality(remove_kinds) THEN CONTINUE;END IF;
  IF mask=0 THEN candidate:=sources;ELSE
   SELECT coalesce(jsonb_agg(j ORDER BY ord),'[]'::jsonb) INTO candidate FROM jsonb_array_elements(sources) WITH ORDINALITY t(j,ord) WHERE NOT (j->>'source'=ANY(remove_kinds));
  END IF;
  IF jsonb_array_length(candidate)=0 THEN CONTINUE;END IF;
  SELECT jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord) INTO selections FROM jsonb_array_elements(candidate) WITH ORDINALITY t(j,ord);
  IF s6ar_prior_selections_allowed(old_rules,selections) THEN RETURN candidate;END IF;
 END LOOP;
 RAISE EXCEPTION 'S6ar invalid retained prior selection';
END $$;

CREATE OR REPLACE FUNCTION s6ar_pair_rows(q jsonb,o jsonb,page_imported_at timestamptz,open_imported_at timestamptz,plan_at timestamptz,max_age int,requested_kind text,requested_ordinal int) RETURNS jsonb LANGUAGE plpgsql STABLE AS $$
DECLARE m jsonb:=q->'declared';gm jsonb:=q->'rows';om jsonb:=o->'pages';start_d date;end_d date;page_observed timestamptz;open_observed timestamptz;matched int:=0;rows jsonb:='[]';target_g int;target_open int;target_hash text;target_count int;target_row jsonb;original_row jsonb;original_ord int;metric_key text;metric_value numeric;marker jsonb;clicks numeric;impressions numeric;ctr numeric;status_value bigint;
BEGIN
 IF q IS NULL OR o IS NULL OR page_imported_at IS NULL OR open_imported_at IS NULL OR plan_at IS NULL OR NOT isfinite(page_imported_at) OR NOT isfinite(open_imported_at) OR NOT isfinite(plan_at) OR page_imported_at>plan_at OR open_imported_at>plan_at OR max_age IS NULL OR max_age NOT BETWEEN 1 AND 90
 OR (requested_kind IS NULL)<>(requested_ordinal IS NULL) OR (requested_kind IS NOT NULL AND (requested_kind NOT IN ('GSC_N12_PAGE_ROW','OPENSEO_N12_PAGE_ROW') OR requested_ordinal NOT BETWEEN 1 AND (CASE requested_kind WHEN 'GSC_N12_PAGE_ROW' THEN 1000 ELSE 500 END))) OR jsonb_typeof(gm) IS DISTINCT FROM 'array' OR jsonb_array_length(gm)>1000 OR jsonb_typeof(om) IS DISTINCT FROM 'array' OR jsonb_array_length(om)>500 OR jsonb_typeof(m) IS DISTINCT FROM 'object' OR jsonb_typeof(o->'metadata') IS DISTINCT FROM 'object' THEN RAISE EXCEPTION 'S6ar invalid row proof input';END IF;
 IF jsonb_typeof(m->'startDate') IS DISTINCT FROM 'string' OR jsonb_typeof(m->'endDate') IS DISTINCT FROM 'string' OR NOT coalesce(m->>'startDate'~'^\d{4}-\d{2}-\d{2}$',false) OR NOT coalesce(m->>'endDate'~'^\d{4}-\d{2}-\d{2}$',false)
 OR jsonb_typeof(m->'scope') IS DISTINCT FROM 'string' OR NOT coalesce(m->>'scope' IN ('OVERALL','GENERATIVE_AI'),false)
 OR jsonb_typeof(m->'searchType') IS DISTINCT FROM 'string' OR NOT coalesce(m->>'searchType' IN ('WEB','IMAGE','VIDEO','NEWS','DISCOVER','GOOGLE_NEWS','WEB_MULTIMODAL'),false)
 OR NOT (m ?& ARRAY['countryEquals','deviceEquals','pageEqualsSha256'])
 OR (m->'countryEquals'<>'null'::jsonb AND (jsonb_typeof(m->'countryEquals') IS DISTINCT FROM 'string' OR NOT coalesce(m->>'countryEquals'~'^[A-Z]{3}$',false)))
 OR (m->'deviceEquals'<>'null'::jsonb AND (jsonb_typeof(m->'deviceEquals') IS DISTINCT FROM 'string' OR NOT coalesce(m->>'deviceEquals' IN ('DESKTOP','MOBILE','TABLET'),false)))
 OR (m->'pageEqualsSha256'<>'null'::jsonb AND NOT coalesce(s3f_sha(m->'pageEqualsSha256'),false))
 OR jsonb_typeof(m->'ownerDeclaredFinal') IS DISTINCT FROM 'boolean' OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb THEN RAISE EXCEPTION 'S6ar invalid retained declaration shape';END IF;
 start_d:=(m->>'startDate')::date;end_d:=(m->>'endDate')::date;
 IF start_d IS NULL OR end_d IS NULL OR NOT isfinite(start_d) OR NOT isfinite(end_d) OR end_d<start_d OR end_d-start_d>=90 THEN RAISE EXCEPTION 'S6ar invalid PAGE period';END IF;
 page_observed:=((end_d+1)::timestamp AT TIME ZONE 'America/Los_Angeles');open_observed:=s3c_time(o->'metadata','completedAt');
 IF o#>>'{metadata,status}' IS DISTINCT FROM 'COMPLETED' OR open_observed>open_imported_at THEN RAISE EXCEPTION 'S6ar invalid OpenSEO chronology';END IF;
 -- Resolve only the requested actual original ordinal and any matching counterpart for a compact leaf.
 -- The independently verified bound receipt establishes all preceding row shapes; they are used only for the exact prefix predicate, not revalidated per leaf.
 IF requested_kind='GSC_N12_PAGE_ROW' THEN
  IF requested_ordinal>jsonb_array_length(gm) THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
  target_g:=requested_ordinal;target_row:=gm->(target_g-1);
  IF target_row->>'ordinal' IS DISTINCT FROM target_g::text OR NOT coalesce(s3f_sha(target_row->'urlSha256'),false) THEN RAISE EXCEPTION 'S6ar compact PAGE ordinal identity';END IF;
  target_hash:=target_row->>'urlSha256';
  SELECT count(*)::int,min(ord)::int INTO target_count,target_open FROM jsonb_array_elements(om) WITH ORDINALITY t(j,ord) WHERE (j->>'urlSha256') COLLATE "C"=target_hash COLLATE "C";
  IF target_count<>1 THEN target_open:=NULL;END IF;
 ELSIF requested_kind='OPENSEO_N12_PAGE_ROW' THEN
  IF requested_ordinal>jsonb_array_length(om) THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
  target_open:=requested_ordinal;target_hash:=s3c_sha(om->(target_open-1),'urlSha256');
  SELECT count(*)::int,min(ord)::int INTO target_count,target_g FROM jsonb_array_elements(gm) WITH ORDINALITY t(j,ord) WHERE (j->>'urlSha256') COLLATE "C"=target_hash COLLATE "C";
  IF target_count>1 THEN RAISE EXCEPTION 'S6ar duplicate original GSC URL';END IF;
 END IF;
 -- Independently fail closed on malformed direct helper inputs, before valid missing/stale/incompatible outcomes.
 -- For a full result check every original row; compact checks only its actual row and exact unique counterpart.
 FOR original_row,original_ord IN SELECT j,(CASE WHEN requested_kind IS NULL THEN ord::int ELSE target_g END) FROM jsonb_array_elements(CASE WHEN requested_kind IS NULL THEN gm WHEN target_g IS NOT NULL THEN jsonb_build_array(gm->(target_g-1)) ELSE '[]'::jsonb END) WITH ORDINALITY t(j,ord) LOOP
  IF NOT coalesce(s3f_shape(original_row,ARRAY['ordinal','urlSha256','clicks','impressions','ctr','position','zeroEncoded']),false)
  OR jsonb_typeof(original_row->'ordinal') IS DISTINCT FROM 'number' OR original_row->>'ordinal' IS DISTINCT FROM original_ord::text OR NOT coalesce(s3f_sha(original_row->'urlSha256'),false)
  OR jsonb_typeof(original_row->'zeroEncoded') IS DISTINCT FROM 'array' OR jsonb_array_length(original_row->'zeroEncoded')>4 OR (SELECT count(DISTINCT value) FROM jsonb_array_elements(original_row->'zeroEncoded'))<>jsonb_array_length(original_row->'zeroEncoded') THEN RAISE EXCEPTION 'S6ar malformed original PAGE row shape';END IF;
  FOREACH metric_key IN ARRAY ARRAY['clicks','impressions','ctr','position'] LOOP
   IF original_row->metric_key IS DISTINCT FROM 'null'::jsonb THEN
    IF jsonb_typeof(original_row->metric_key) IS DISTINCT FROM 'number' OR length(original_row->>metric_key)>32 OR (original_row->>metric_key)::numeric<=0 OR original_row->'zeroEncoded' ? upper(metric_key) THEN RAISE EXCEPTION 'S6ar malformed positive PAGE metric';END IF;
    metric_value:=(original_row->>metric_key)::numeric;
    IF (metric_key IN ('clicks','impressions') AND (NOT coalesce(original_row->>metric_key~'^[0-9]{1,16}$',false) OR metric_value>9007199254740991))
    OR (metric_key='ctr' AND (metric_value>1 OR scale(metric_value)>10)) OR (metric_key='position' AND (metric_value NOT BETWEEN 1 AND 1000000 OR scale(metric_value)>8)) THEN RAISE EXCEPTION 'S6ar invalid original PAGE metric range';END IF;
   END IF;
  END LOOP;
  FOR marker IN SELECT j FROM jsonb_array_elements(original_row->'zeroEncoded') j LOOP
   IF jsonb_typeof(marker) IS DISTINCT FROM 'string' OR marker#>>'{}' NOT IN ('CLICKS','IMPRESSIONS','CTR','POSITION') OR original_row->lower(marker#>>'{}') IS DISTINCT FROM 'null'::jsonb THEN RAISE EXCEPTION 'S6ar invalid encoded PAGE zero';END IF;
  END LOOP;
  clicks:=(original_row->>'clicks')::numeric;impressions:=(original_row->>'impressions')::numeric;ctr:=(original_row->>'ctr')::numeric;
  IF clicks>impressions OR (clicks IS NOT NULL AND original_row->'zeroEncoded' ? 'IMPRESSIONS') OR (ctr IS NOT NULL AND (original_row->'zeroEncoded' ? 'CLICKS' OR original_row->'zeroEncoded' ? 'IMPRESSIONS'))
  OR ((m->>'scope'='GENERATIVE_AI' OR m->>'searchType' IN ('DISCOVER','GOOGLE_NEWS')) AND (original_row->'position' IS DISTINCT FROM 'null'::jsonb OR original_row->'zeroEncoded' ? 'POSITION')) THEN RAISE EXCEPTION 'S6ar inconsistent original PAGE metrics';END IF;
 END LOOP;
 FOR original_row IN SELECT j FROM jsonb_array_elements(CASE WHEN requested_kind IS NULL THEN om WHEN target_open IS NOT NULL THEN jsonb_build_array(om->(target_open-1)) ELSE '[]'::jsonb END) j LOOP
  IF NOT coalesce(s3c_shape(original_row,ARRAY['idSha256','urlSha256','sameDomain','statusCode','fetchClass','indexable','crawlDepth','inSitemap','wordCount','h1Count','imagesTotal','imagesMissingAlt','internalLinks','responseTimeMs','missingTitle','hasTitle','hasMetaDescription']),false) THEN RAISE EXCEPTION 'S6ar malformed original OpenSEO row shape';END IF;
  PERFORM s3c_sha(original_row,'idSha256');PERFORM s3c_sha(original_row,'urlSha256');PERFORM s3c_bool(original_row,'sameDomain');
  status_value:=s3c_count(original_row,'statusCode',true);
  IF (status_value IS NOT NULL AND status_value NOT BETWEEN 100 AND 599) OR s3c_token(original_row,'fetchClass',32) NOT IN ('OK','BLOCKED','RATE_LIMITED','ERROR') THEN RAISE EXCEPTION 'S6ar malformed OpenSEO technical state';END IF;
  PERFORM s3c_bool(original_row,'indexable');PERFORM s3c_count(original_row,'crawlDepth',true);PERFORM s3c_bool(original_row,'inSitemap');PERFORM s3c_count(original_row,'wordCount');PERFORM s3c_count(original_row,'h1Count');
  IF s3c_count(original_row,'imagesMissingAlt')>s3c_count(original_row,'imagesTotal') THEN RAISE EXCEPTION 'S6ar inconsistent OpenSEO image counts';END IF;
  PERFORM s3c_count(original_row,'internalLinks');PERFORM s3c_count(original_row,'responseTimeMs',true);PERFORM s3c_bool(original_row,'missingTitle');PERFORM s3c_bool(original_row,'hasTitle',true);PERFORM s3c_bool(original_row,'hasMetaDescription',true);
 END LOOP;
 IF requested_kind IS NULL AND ((SELECT count(DISTINCT (j->>'urlSha256') COLLATE "C") FROM jsonb_array_elements(gm) j)<>jsonb_array_length(gm)
 OR (SELECT count(DISTINCT (j->>'idSha256') COLLATE "C") FROM jsonb_array_elements(om) j)<>jsonb_array_length(om)) THEN RAISE EXCEPTION 'S6ar duplicate original row identity';END IF;
 IF requested_kind IS NOT NULL AND (target_g IS NULL OR target_open IS NULL) THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
 IF m->>'scope' IS DISTINCT FROM 'OVERALL' OR m->>'searchType' IS DISTINCT FROM 'WEB' OR m->'ownerDeclaredFinal' IS DISTINCT FROM 'true'::jsonb OR m->>'timezone' IS DISTINCT FROM 'America/Los_Angeles' OR m->'confirmOnlyDeclaredFilters' IS DISTINCT FROM 'true'::jsonb OR end_d-start_d<>89 OR m->'countryEquals' IS DISTINCT FROM 'null'::jsonb OR m->'deviceEquals' IS DISTINCT FROM 'null'::jsonb OR m->'pageEqualsSha256' IS DISTINCT FROM 'null'::jsonb OR page_observed>page_imported_at OR page_observed>plan_at OR end_d>=(plan_at AT TIME ZONE 'America/Los_Angeles')::date OR page_observed<plan_at-make_interval(secs=>max_age*86400) OR open_observed<plan_at-make_interval(secs=>max_age*86400) THEN RETURN jsonb_build_object('matched',0,'rows',rows);END IF;
 -- Group *all* original OpenSEO rows before eligibility, including failed/foreign duplicates.
 -- Compact leaf limits preceding GSC scanning to requested original ordinal, then applies the same first-50 prefix.
 WITH gsc_candidates AS MATERIALIZED (
  SELECT ord::int AS gsc_ord,j,(j->>'urlSha256') COLLATE "C" AS hash
  FROM jsonb_array_elements(gm) WITH ORDINALITY t(j,ord)
  WHERE (target_g IS NULL OR ord<=target_g) AND j->>'ordinal'=ord::text
    AND j->'clicks'='null'::jsonb AND j->'zeroEncoded' ? 'CLICKS'
 ), open_roster AS MATERIALIZED (
  SELECT (j->>'urlSha256') COLLATE "C" AS hash,min(ord)::int AS open_ord
  FROM jsonb_array_elements(om) WITH ORDINALITY t(j,ord)
  -- A non-candidate hash cannot join any eligible GSC row. For each
  -- candidate hash, keep every original OpenSEO row, including failed
  -- and foreign duplicates, before the same cardinality/eligibility test.
  WHERE EXISTS (SELECT 1 FROM gsc_candidates gc WHERE gc.hash=(j->>'urlSha256') COLLATE "C")
  GROUP BY (j->>'urlSha256') COLLATE "C" HAVING count(*)=1
  AND bool_and(j->'sameDomain'='true'::jsonb AND j->>'fetchClass'='OK' AND j->'statusCode'='200'::jsonb AND j->'indexable'='true'::jsonb)
 ), eligible AS MATERIALIZED (
  SELECT gc.gsc_ord,gc.j,rr.open_ord
  FROM gsc_candidates gc JOIN open_roster rr ON rr.hash=gc.hash
 ), prefix AS (
  SELECT * FROM eligible ORDER BY gsc_ord LIMIT 50
 )
 SELECT (CASE WHEN requested_kind IS NULL THEN (SELECT count(*)::int*2 FROM eligible) ELSE count(*)::int*2 END),
  coalesce(jsonb_agg(jsonb_build_object('gscN12PageRow',jsonb_build_object('pageOrdinal',gsc_ord,'openSeoPageOrdinal',open_ord,'clicks',NULL::numeric,'clicksZeroEncoded',true,'impressions',(j->>'impressions')::numeric,'impressionsZeroEncoded',j->'zeroEncoded' ? 'IMPRESSIONS','startDate',m->>'startDate','endDate',m->>'endDate','reportEndAt',to_char(page_observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS"Z"'),'ownerDeclaredFilterFree',true),
   'openSeoN12PageRow',jsonb_build_object('pageOrdinal',open_ord,'gscPageOrdinal',gsc_ord,'statusCode',200,'fetchClass','OK','sameDomain',true,'providerReportedIndexable',true,'auditCompletedAt',to_char(open_observed AT TIME ZONE 'UTC','YYYY-MM-DD"T"HH24:MI:SS.US"Z"'))) ORDER BY gsc_ord),'[]'::jsonb)
 INTO matched,rows FROM prefix WHERE requested_kind IS NULL OR (requested_kind='GSC_N12_PAGE_ROW' AND gsc_ord=requested_ordinal) OR (requested_kind='OPENSEO_N12_PAGE_ROW' AND open_ord=requested_ordinal);
 RETURN jsonb_build_object('matched',matched,'rows',rows);
EXCEPTION WHEN lock_not_available OR query_canceled THEN RAISE;
 WHEN OTHERS THEN RAISE EXCEPTION USING ERRCODE='XX000',MESSAGE='INVALID_STORED_SOURCE';
END $$;

-- V085 performance-only replacement; original V080 proof semantics unchanged.
CREATE OR REPLACE FUNCTION s3o_serp_advanced_nested_tokens(j jsonb,kind text) RETURNS bytea LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE result bytea;chunks bytea[];fields text[];k text;sub text;v jsonb;
BEGIN
 IF j IS NULL OR j='null'::jsonb THEN RETURN s3o_serp_advanced_token(NULL);END IF;
 IF right(kind,2)='[]' THEN
  IF jsonb_typeof(j) IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S3o digest array';END IF;
  result:=s3o_serp_advanced_token(jsonb_array_length(j)::text);sub:=left(kind,length(kind)-2);
  -- Same recursive child tokens in exact original order. Large native arrays
  -- avoid repeatedly copying the growing bytea prefix; short arrays retain
  -- their existing low-overhead path. Child recursion/error order is unchanged.
  IF jsonb_array_length(j)>8 THEN
   chunks:=ARRAY[]::bytea[];
   FOR v IN SELECT e.value FROM jsonb_array_elements(j) WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP chunks:=array_append(chunks,s3o_serp_advanced_nested_tokens(v,sub));END LOOP;
   RETURN result||coalesce((SELECT string_agg(x.v,''::bytea ORDER BY x.ord) FROM unnest(chunks) WITH ORDINALITY AS x(v,ord)),''::bytea);
  END IF;
  FOR v IN SELECT e.value FROM jsonb_array_elements(j) WITH ORDINALITY e(value,ord) ORDER BY e.ord LOOP result:=result||s3o_serp_advanced_nested_tokens(v,sub);END LOOP;
  RETURN result;
 END IF;
 fields:=CASE kind
  WHEN 'summary' THEN ARRAY['type','listed']
  WHEN 'item' THEN ARRAY['itemOrdinal','type','rankGroup','rankAbsolute','page','position','url','details']
  WHEN 'url' THEN ARRAY['state','urlSha256','hostSha256']
  WHEN 'paa' THEN ARRAY['questionsState','questions','otherChildCount']
  WHEN 'question' THEN ARRAY['questionOrdinal','questionSha256','expandedState','answers','otherExpandedCount']
  WHEN 'answer' THEN ARRAY['answerOrdinal','url','textState']
  WHEN 'aio' THEN ARRAY['asynchronous','markdownState','elementsState','elements','otherElementCount','referencesState','references','otherReferenceCount']
  WHEN 'element' THEN ARRAY['elementOrdinal','textState','referencesState','references','otherReferenceCount']
  WHEN 'reference' THEN ARRAY['referenceOrdinal','url']
  WHEN 'counts' THEN ARRAY['retainedItems','otherTopItems','organicItems','featuredSnippetItems','paaItems','aioItems','paaQuestions','paaAnswers','aioElements','aioReferences','usableUrls','unavailableUrls','unsupportedUrls']
  ELSE NULL END;
 -- All typed field lists above have unique nonnull keys. Checking every expected
 -- key and an empty remainder is exactly the same object-shape predicate.
 IF fields IS NULL OR (CASE WHEN jsonb_typeof(j)='object' THEN j ?& fields AND (j-fields)='{}'::jsonb ELSE false END) IS NOT TRUE THEN RAISE EXCEPTION 'S3o digest object shape';END IF;
 result:=s3o_serp_advanced_token('1');
 -- Exact field order retained. Sequential assignments preserve the first failing
 -- scalar/nested child and avoid per-field loop/CASE dispatch on hot native rows.
 CASE kind
 WHEN 'summary' THEN
  result:=result||s3o_serp_advanced_scalar(j->'type');
  result:=result||s3o_serp_advanced_scalar(j->'listed');
 WHEN 'item' THEN
  result:=result||s3o_serp_advanced_scalar(j->'itemOrdinal');
  result:=result||s3o_serp_advanced_scalar(j->'type');
  result:=result||s3o_serp_advanced_scalar(j->'rankGroup');
  result:=result||s3o_serp_advanced_scalar(j->'rankAbsolute');
  result:=result||s3o_serp_advanced_scalar(j->'page');
  result:=result||s3o_serp_advanced_scalar(j->'position');
  result:=result||s3o_serp_advanced_nested_tokens(j->'url','url');
  result:=result||s3o_serp_advanced_nested_tokens(j->'details',CASE j->>'type' WHEN 'PEOPLE_ALSO_ASK' THEN 'paa' WHEN 'AI_OVERVIEW' THEN 'aio' ELSE 'null' END);
 WHEN 'url' THEN
  result:=result||s3o_serp_advanced_scalar(j->'state');
  result:=result||s3o_serp_advanced_scalar(j->'urlSha256');
  result:=result||s3o_serp_advanced_scalar(j->'hostSha256');
 WHEN 'paa' THEN
  result:=result||s3o_serp_advanced_scalar(j->'questionsState');
  result:=result||s3o_serp_advanced_nested_tokens(j->'questions','question[]');
  result:=result||s3o_serp_advanced_scalar(j->'otherChildCount');
 WHEN 'question' THEN
  result:=result||s3o_serp_advanced_scalar(j->'questionOrdinal');
  result:=result||s3o_serp_advanced_scalar(j->'questionSha256');
  result:=result||s3o_serp_advanced_scalar(j->'expandedState');
  result:=result||s3o_serp_advanced_nested_tokens(j->'answers','answer[]');
  result:=result||s3o_serp_advanced_scalar(j->'otherExpandedCount');
 WHEN 'answer' THEN
  result:=result||s3o_serp_advanced_scalar(j->'answerOrdinal');
  result:=result||s3o_serp_advanced_nested_tokens(j->'url','url');
  result:=result||s3o_serp_advanced_scalar(j->'textState');
 WHEN 'aio' THEN
  result:=result||s3o_serp_advanced_scalar(j->'asynchronous');
  result:=result||s3o_serp_advanced_scalar(j->'markdownState');
  result:=result||s3o_serp_advanced_scalar(j->'elementsState');
  result:=result||s3o_serp_advanced_nested_tokens(j->'elements','element[]');
  result:=result||s3o_serp_advanced_scalar(j->'otherElementCount');
  result:=result||s3o_serp_advanced_scalar(j->'referencesState');
  result:=result||s3o_serp_advanced_nested_tokens(j->'references','reference[]');
  result:=result||s3o_serp_advanced_scalar(j->'otherReferenceCount');
 WHEN 'element' THEN
  result:=result||s3o_serp_advanced_scalar(j->'elementOrdinal');
  result:=result||s3o_serp_advanced_scalar(j->'textState');
  result:=result||s3o_serp_advanced_scalar(j->'referencesState');
  result:=result||s3o_serp_advanced_nested_tokens(j->'references','reference[]');
  result:=result||s3o_serp_advanced_scalar(j->'otherReferenceCount');
 WHEN 'reference' THEN
  result:=result||s3o_serp_advanced_scalar(j->'referenceOrdinal');
  result:=result||s3o_serp_advanced_nested_tokens(j->'url','url');
 WHEN 'counts' THEN
  result:=result||s3o_serp_advanced_scalar(j->'retainedItems');
  result:=result||s3o_serp_advanced_scalar(j->'otherTopItems');
  result:=result||s3o_serp_advanced_scalar(j->'organicItems');
  result:=result||s3o_serp_advanced_scalar(j->'featuredSnippetItems');
  result:=result||s3o_serp_advanced_scalar(j->'paaItems');
  result:=result||s3o_serp_advanced_scalar(j->'aioItems');
  result:=result||s3o_serp_advanced_scalar(j->'paaQuestions');
  result:=result||s3o_serp_advanced_scalar(j->'paaAnswers');
  result:=result||s3o_serp_advanced_scalar(j->'aioElements');
  result:=result||s3o_serp_advanced_scalar(j->'aioReferences');
  result:=result||s3o_serp_advanced_scalar(j->'usableUrls');
  result:=result||s3o_serp_advanced_scalar(j->'unavailableUrls');
  result:=result||s3o_serp_advanced_scalar(j->'unsupportedUrls');
 ELSE RAISE EXCEPTION 'S3o digest object shape';
 END CASE;

 RETURN result;
END $$;
-- V085 performance only: evaluate immutable JSONB kind once; same byte tokens and errors.
CREATE OR REPLACE FUNCTION s3o_serp_advanced_scalar(v jsonb) RETURNS bytea LANGUAGE plpgsql IMMUTABLE AS $$
DECLARE typ text:=jsonb_typeof(v);
BEGIN
 IF typ IS NULL OR typ='null' THEN RETURN s3o_serp_advanced_token(NULL);END IF;
 IF typ='boolean' THEN RETURN s3o_serp_advanced_token(CASE WHEN v='true'::jsonb THEN '1' ELSE '0' END);END IF;
 IF typ IN ('string','number') THEN RETURN s3o_serp_advanced_token(v#>>'{}');END IF;
 RAISE EXCEPTION 'S3o scalar digest';
END $$;
-- V085 performance only: reuse prior immutable selector projections inside proof calls.
-- All original actual-row scope, identity, source, digest and evidence checks unchanged.
CREATE OR REPLACE FUNCTION s6m_plan_proof(p s6_stored_plan) RETURNS boolean LANGUAGE plpgsql STABLE AS $$
DECLARE actual s6_stored_plan%ROWTYPE;f09_active boolean;ai_active boolean;ai_rules jsonb;ai_sources jsonb;feature_active boolean;feature_residual_rules jsonb;feature_residual_sources jsonb;rank_active boolean;rank_residual_rules jsonb;rank_residual_sources jsonb;host_active boolean;pair_active boolean;host_residual_rules jsonb;host_residual_sources jsonb;corpus_residual_rules jsonb;corpus_residual_sources jsonb;src jsonb;data jsonb;residual_rules jsonb;residual_sources jsonb;effective text;base_revision text;n int;base_count int;cap int;legacy_count int;graph_revision text;policy_rules jsonb;joint_source jsonb;prior_sources jsonb;prior_rules jsonb;prior_revision text;v25_rules jsonb;v25_sources jsonb;v26_rules jsonb;v26_sources jsonb;v27_rules jsonb;v27_sources jsonb;v28_rules jsonb;v28_sources jsonb;
DECLARE v080_joint jsonb;v080_serp jsonb;
DECLARE v078_rev text;v078_rules jsonb;v078_sources jsonb;v078_active boolean;v078_data jsonb;
DECLARE v082_rev text;v082_rules jsonb;v082_sources jsonb;
DECLARE v084_rev text;v084_rules jsonb;v084_sources jsonb;
DECLARE v083_rev text;v083_rules jsonb;v083_sources jsonb;
DECLARE v083_page jsonb;v083_open jsonb;v084_serp_data jsonb;
DECLARE selector_plan s6_stored_plan%ROWTYPE;
BEGIN
 SELECT * INTO actual FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(p.workspace_id,p.project_id,p.id);
 IF NOT FOUND OR actual IS DISTINCT FROM p OR (p.evaluator_revision IN ('stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') AND actual.sources::text COLLATE "C" IS DISTINCT FROM p.sources::text COLLATE "C") OR p.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR (p.evaluator_revision='stored-import-evaluator-v41' AND p.workspace_id IS DISTINCT FROM nullif(current_setting('adops.workspace_id',true),'')::uuid) OR p.catalog_version<>'2026-12-23-v1' OR NOT ((p.evaluator_revision='stored-import-evaluator-v11' AND p.rule_ids ?| ARRAY['M-18','M-19','M-25']) OR (p.evaluator_revision='stored-import-evaluator-v12' AND p.rule_ids ? 'M-23') OR (p.evaluator_revision='stored-import-evaluator-v13' AND p.rule_ids ?| ARRAY['M-76','F-12','N-43']) OR (p.evaluator_revision='stored-import-evaluator-v14' AND p.rule_ids ?| ARRAY['N-44','N-45','N-46']) OR (p.evaluator_revision='stored-import-evaluator-v15' AND p.rule_ids ? 'S-12') OR (p.evaluator_revision='stored-import-evaluator-v16' AND p.rule_ids ? 'M-X8') OR (p.evaluator_revision='stored-import-evaluator-v17' AND p.rule_ids ? 'M-07') OR (p.evaluator_revision='stored-import-evaluator-v18' AND p.rule_ids ? 'M-65') OR (p.evaluator_revision='stored-import-evaluator-v19' AND p.rule_ids ? 'M-66') OR (p.evaluator_revision='stored-import-evaluator-v20' AND p.rule_ids ? 'F-06') OR (p.evaluator_revision='stored-import-evaluator-v21' AND p.rule_ids ? 'M-68') OR (p.evaluator_revision='stored-import-evaluator-v22' AND p.rule_ids ? 'S-01') OR (p.evaluator_revision='stored-import-evaluator-v23' AND p.rule_ids ? 'S-02') OR (p.evaluator_revision='stored-import-evaluator-v24' AND p.rule_ids ? 'M-70') OR (p.evaluator_revision='stored-import-evaluator-v25' AND p.rule_ids ? 'N-10') OR (p.evaluator_revision='stored-import-evaluator-v26' AND p.rule_ids ? 'M-56') OR (p.evaluator_revision='stored-import-evaluator-v27' AND p.rule_ids ? 'M-63') OR (p.evaluator_revision='stored-import-evaluator-v28' AND p.rule_ids ? 'N-26') OR (p.evaluator_revision='stored-import-evaluator-v29' AND p.rule_ids ? 'N-01') OR (p.evaluator_revision='stored-import-evaluator-v30' AND p.rule_ids ? 'N-03') OR (p.evaluator_revision='stored-import-evaluator-v31' AND p.rule_ids ? 'N-14') OR (p.evaluator_revision='stored-import-evaluator-v32' AND p.rule_ids ? 'N-15') OR (p.evaluator_revision='stored-import-evaluator-v33' AND p.rule_ids ? 'N-04') OR (p.evaluator_revision='stored-import-evaluator-v34' AND p.rule_ids ? 'S-06') OR (p.evaluator_revision='stored-import-evaluator-v35' AND p.rule_ids ? 'F-09') OR (p.evaluator_revision='stored-import-evaluator-v36' AND p.rule_ids ? 'S-17') OR (p.evaluator_revision='stored-import-evaluator-v37' AND p.rule_ids ? 'S-07') OR (p.evaluator_revision='stored-import-evaluator-v38' AND p.rule_ids ? 'N-09') OR (p.evaluator_revision='stored-import-evaluator-v39' AND p.rule_ids ?| ARRAY['M-24','M-X3']) OR (p.evaluator_revision='stored-import-evaluator-v40' AND p.rule_ids ? 'N-12') OR (p.evaluator_revision='stored-import-evaluator-v41' AND p.rule_ids ? 'N-08'))
 OR p.created_at IS NULL OR NOT isfinite(p.created_at) OR p.created_at>clock_timestamp() OR p.expires_at IS DISTINCT FROM p.created_at+interval '15 minutes' OR p.max_age_days NOT BETWEEN 1 AND 90
 OR jsonb_typeof(p.rule_ids) IS DISTINCT FROM 'array' OR jsonb_array_length(p.rule_ids) NOT BETWEEN 1 AND 184
 THEN RAISE EXCEPTION 'S6m frozen plan proof';END IF;
 -- Keep actual plan row untouched for every scope/digest/proof boundary.
 -- Only previously verified immutable selector projections are reused locally.
 selector_plan:=p;
 IF p.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(p);v084_rules:=s6as_residual_rules(p.evaluator_revision,p.rule_ids);
  v084_sources:=s6as_residual_sources(p.evaluator_revision,p.rule_ids,p.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=p.evaluator_revision;v084_rules:=p.rule_ids;v084_sources:=p.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  IF v083_rules<>'[]'::jsonb AND NOT s6ar_prior_selections_allowed(v083_rules,(SELECT coalesce(jsonb_agg(jsonb_build_object('source',j->'source','importId',j->'importId') ORDER BY ord),'[]'::jsonb) FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord))) THEN RAISE EXCEPTION 'S6ar invalid retained prior selection';END IF;
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(selector_plan);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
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
 residual_rules:=s6p_legacy_rules(v078_rev,v078_rules);residual_sources:=s6p_legacy_sources(v078_rev,ai_sources);effective:=s6l_prior_revision(selector_plan);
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
  ELSIF s6m_prior_revision(selector_plan)='stored-import-evaluator-v10' AND src->>'source'='ELMO' THEN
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
DECLARE selector_plan s6_stored_plan%ROWTYPE;
BEGIN
 SELECT * INTO rr FROM s6_stored_run WHERE (workspace_id,project_id,id)=(w,pid,run_id);
 IF NOT FOUND THEN RAISE EXCEPTION 'S6m run unavailable';END IF;
 SELECT * INTO pl FROM s6_stored_plan WHERE (workspace_id,project_id,id)=(w,pid,rr.plan_id);
 IF NOT FOUND OR pl.evaluator_revision NOT IN ('stored-import-evaluator-v11','stored-import-evaluator-v12','stored-import-evaluator-v13','stored-import-evaluator-v14','stored-import-evaluator-v15','stored-import-evaluator-v16','stored-import-evaluator-v17','stored-import-evaluator-v18','stored-import-evaluator-v19','stored-import-evaluator-v20','stored-import-evaluator-v21','stored-import-evaluator-v22','stored-import-evaluator-v23','stored-import-evaluator-v24','stored-import-evaluator-v25','stored-import-evaluator-v26','stored-import-evaluator-v27','stored-import-evaluator-v28','stored-import-evaluator-v29','stored-import-evaluator-v30','stored-import-evaluator-v31','stored-import-evaluator-v32','stored-import-evaluator-v33','stored-import-evaluator-v34','stored-import-evaluator-v35','stored-import-evaluator-v36','stored-import-evaluator-v37','stored-import-evaluator-v38','stored-import-evaluator-v39','stored-import-evaluator-v40','stored-import-evaluator-v41') OR s6m_plan_proof(pl) IS NOT TRUE
 OR rr.created_by IS DISTINCT FROM pl.created_by OR rr.plan_hash IS DISTINCT FROM pl.plan_hash OR rr.status IS DISTINCT FROM 'COMPLETED_PARTIAL'
 OR rr.request_sha256 IS DISTINCT FROM encode(sha256(convert_to(jsonb_build_object('planId',pl.id,'planHash',pl.plan_hash)::text,'UTF8')),'hex')
 OR NOT isfinite(rr.created_at) OR rr.created_at>clock_timestamp() OR rr.created_at<pl.created_at OR rr.created_at>=pl.expires_at OR rr.finished_at IS DISTINCT FROM rr.created_at
 THEN RAISE EXCEPTION 'S6m run envelope';END IF;
 -- Keep actual plan row untouched for every scope/digest/proof boundary.
 -- Only previously verified immutable selector projections are reused locally.
 selector_plan:=pl;
 IF pl.evaluator_revision='stored-import-evaluator-v41' THEN
  v084_rev:=s6as_prior_revision(pl);v084_rules:=s6as_residual_rules(pl.evaluator_revision,pl.rule_ids);
  v084_sources:=s6as_residual_sources(pl.evaluator_revision,pl.rule_ids,pl.sources);
  selector_plan.evaluator_revision:=v084_rev;selector_plan.rule_ids:=v084_rules;selector_plan.sources:=v084_sources;
 ELSE v084_rev:=pl.evaluator_revision;v084_rules:=pl.rule_ids;v084_sources:=pl.sources;END IF;
 IF v084_rev='stored-import-evaluator-v40' THEN
  v083_rev:=s6ar_prior_revision(selector_plan);v083_rules:=s6ar_residual_rules(v084_rev,v084_rules);
  v083_sources:=s6ar_residual_sources(v084_rev,v084_rules,v084_sources);
  selector_plan.evaluator_revision:=v083_rev;selector_plan.rule_ids:=v083_rules;selector_plan.sources:=v083_sources;
 ELSE v083_rev:=v084_rev;v083_rules:=v084_rules;v083_sources:=v084_sources;END IF;
 IF v083_rev='stored-import-evaluator-v39' THEN
  v082_rev:=s6aq_prior_revision(selector_plan);v082_rules:=s6aq_residual_rules(v083_rev,v083_rules);
  SELECT coalesce(jsonb_agg(t.j ORDER BY t.ord),'[]'::jsonb) INTO v082_sources FROM jsonb_array_elements(v083_sources) WITH ORDINALITY t(j,ord) WHERE t.j->>'source'<>'HAR_HTTP_COMPARISON_OWNER';
  selector_plan.evaluator_revision:=v082_rev;selector_plan.rule_ids:=v082_rules;selector_plan.sources:=v082_sources;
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
  v078_rev:=s6ao_prior_revision(selector_plan);v078_rules:=s6ao_residual_rules(v082_rev,v082_rules);v078_sources:=s6ao_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v37' THEN v078_rev:=s6an_prior_revision(selector_plan);v078_sources:=s6an_residual_sources('stored-import-evaluator-v37',v078_rules,v078_sources);v078_rules:=s6an_residual_rules('stored-import-evaluator-v37',v078_rules);END IF;
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v37' THEN
  v078_rev:=s6an_prior_revision(selector_plan);v078_rules:=s6an_residual_rules(v082_rev,v082_rules);v078_sources:=s6an_residual_sources(v082_rev,v082_rules,v082_sources);
  IF v078_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_sources:=s6am_residual_sources('stored-import-evaluator-v36',v078_rules,v078_sources);v078_rules:=s6am_residual_rules('stored-import-evaluator-v36',v078_rules);END IF;
 ELSIF v082_rev='stored-import-evaluator-v36' THEN v078_rev:=s6am_prior_revision(selector_plan);v078_rules:=s6am_residual_rules(v082_rev,v082_rules);v078_sources:=s6am_residual_sources(v082_rev,v082_rules,v082_sources); ELSE v078_rev:=v082_rev;v078_rules:=v082_rules;v078_sources:=v082_sources;END IF;
 effective:=s6l_prior_revision(selector_plan);legacy_revision:=s6h_legacy_revision(selector_plan);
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
  IF r.rule_id='F-17' AND s6m_prior_revision(selector_plan)='stored-import-evaluator-v10' THEN expected:=s6l_expected(pl,r.rule_id);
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
-- V085 performance only: exact normalized unsigned int count without text round-trip.
CREATE OR REPLACE FUNCTION s3c_count(j jsonb,k text,nullable boolean DEFAULT false) RETURNS bigint IMMUTABLE LANGUAGE plpgsql AS $$
DECLARE x jsonb:=j->k;DECLARE typ text:=jsonb_typeof(x);DECLARE n numeric;
BEGIN
 IF typ='null' AND nullable THEN RETURN NULL;END IF;
 IF typ IS DISTINCT FROM 'number' THEN RAISE EXCEPTION 'S3c invalid normalized count';END IF;
 -- JSONB numeric output has no leading sign for zero/nonnegative numbers;
 -- scale zero is exactly the original unsigned integer text shape. The
 -- int32 upper bound also guarantees at most ten decimal digits.
 n:=x::numeric;
 IF scale(n)<>0 OR n<0 OR n>2147483647 THEN RAISE EXCEPTION 'S3c invalid normalized count';END IF;
 RETURN n::bigint;
END; $$;

CREATE OR REPLACE FUNCTION s3d_count(j jsonb,k text,nullable boolean DEFAULT false) RETURNS bigint IMMUTABLE LANGUAGE plpgsql AS $$
DECLARE x jsonb:=j->k;DECLARE typ text:=jsonb_typeof(x);DECLARE n numeric;
BEGIN
 IF typ='null' AND nullable THEN RETURN NULL;END IF;
 IF typ IS DISTINCT FROM 'number' THEN RAISE EXCEPTION 'S3d invalid normalized count';END IF;
 -- JSONB numeric output has no leading sign for zero/nonnegative numbers;
 -- scale zero is exactly the original unsigned integer text shape. The
 -- int32 upper bound also guarantees at most ten decimal digits.
 n:=x::numeric;
 IF scale(n)<>0 OR n<0 OR n>2147483647 THEN RAISE EXCEPTION 'S3d invalid normalized count';END IF;
 RETURN n::bigint;
END; $$;
-- V085 performance only: exact zero marker membership/order without per-row SPI aggregate.
CREATE OR REPLACE FUNCTION s3k_joint_validate(r jsonb,ws uuid,p uuid,cfg uuid,cat text,domain text,recorded timestamptz) RETURNS void LANGUAGE plpgsql AS $$
DECLARE item jsonb; metric text; idx int:=0; row_day date; start_day date; end_day date; today date;
 root_country text; root_device text;
 clicks_val numeric; impressions_val numeric; ctr_val numeric; z jsonb; ordered_z jsonb;
BEGIN
 IF jsonb_typeof(r)='object' THEN r:=r #> ARRAY[]::text[];END IF;
 IF NOT s3f_shape(r,ARRAY['revision','sourceVersion','sourceTrust','workspaceId','projectId','configVersionId','catalogVersionId','expectedDomain','propertyKind','sitePropertySha256','dateStart','dateEnd','sourceTimeZone','searchType','scope','dataStateDeclared','country','device','grain','confirmOnlyDeclaredFilters','csvFormatRevision','reportedCtrConsistencyVerified','coverage','populationCoverageKnown','authorizesMetricPass','rawFileSha256','rawFileBytes','rowCount','retainedRowCount','rows','normalizedSha256']) THEN RAISE EXCEPTION 'S3k invalid retained receipt shape'; END IF;
 FOREACH metric IN ARRAY ARRAY['revision','sourceVersion','sourceTrust','workspaceId','projectId','configVersionId','catalogVersionId','expectedDomain','propertyKind','sitePropertySha256','dateStart','dateEnd','sourceTimeZone','searchType','scope','dataStateDeclared','country','device','grain','csvFormatRevision','coverage','rawFileSha256','normalizedSha256'] LOOP
   IF jsonb_typeof(r->metric) IS DISTINCT FROM 'string' THEN RAISE EXCEPTION 'S3k invalid retained text'; END IF;
 END LOOP;
 IF r->>'revision'<>'gsc-query-page-day-csv-v1' OR r->>'sourceVersion'<>'owner-upload-v1' OR r->>'sourceTrust'<>'OWNER_UPLOADED_UNVERIFIED'
  OR r->>'workspaceId'<>ws::text OR r->>'projectId'<>p::text OR r->>'configVersionId'<>cfg::text OR r->>'catalogVersionId'<>cat OR r->>'expectedDomain'<>domain
  OR r->>'propertyKind' NOT IN ('DOMAIN','URL_PREFIX') OR NOT s3f_sha(r->'sitePropertySha256') OR NOT s3f_sha(r->'rawFileSha256') OR NOT s3f_sha(r->'normalizedSha256')
  OR (r->>'propertyKind'='DOMAIN' AND r->>'sitePropertySha256'<>encode(sha256(convert_to('sc-domain:'||domain,'UTF8')),'hex'))
  OR r->>'sourceTimeZone'<>'America/Los_Angeles' OR r->>'searchType'<>'WEB' OR r->>'scope'<>'OVERALL' OR r->>'dataStateDeclared'<>'FINAL'
  OR NOT s3k_joint_country(r->>'country') OR r->>'device' NOT IN ('DESKTOP','MOBILE','TABLET') OR r->>'grain'<>'QUERY_PAGE_DAY_COUNTRY_DEVICE'
  OR r->'confirmOnlyDeclaredFilters'<>'true'::jsonb OR r->>'csvFormatRevision'<>'gsc-query-page-day-fixed-nine-v1'
  OR r->'reportedCtrConsistencyVerified'<>'false'::jsonb OR r->>'coverage'<>'OWNER_EXPORTED_TOP_ROWS_UNKNOWN'
  OR r->'populationCoverageKnown'<>'false'::jsonb OR r->'authorizesMetricPass'<>'false'::jsonb THEN RAISE EXCEPTION 'S3k invalid retained declarations'; END IF;
 IF r->>'dateStart' !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' OR r->>'dateEnd' !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' THEN RAISE EXCEPTION 'S3k invalid date'; END IF;
 start_day:=(r->>'dateStart')::date; end_day:=(r->>'dateEnd')::date; today:=(recorded AT TIME ZONE 'America/Los_Angeles')::date;
 IF to_char(start_day,'YYYY-MM-DD')<>r->>'dateStart' OR to_char(end_day,'YYYY-MM-DD')<>r->>'dateEnd'
  OR end_day-start_day<>55 OR end_day>=today OR start_day<(today-interval '16 months')::date THEN RAISE EXCEPTION 'S3k invalid PT window'; END IF;
 FOREACH metric IN ARRAY ARRAY['rawFileBytes','rowCount','retainedRowCount'] LOOP
   IF jsonb_typeof(r->metric) IS DISTINCT FROM 'number' OR r->>metric !~ '^(0|[1-9][0-9]{0,6})$' THEN RAISE EXCEPTION 'S3k invalid count'; END IF;
 END LOOP;
 IF (r->>'rawFileBytes')::int NOT BETWEEN 62 AND 1048576 OR (r->>'rowCount')::int NOT BETWEEN 0 AND 1000 OR r->>'rowCount'<>r->>'retainedRowCount'
  OR jsonb_typeof(r->'rows') IS DISTINCT FROM 'array' OR jsonb_array_length(r->'rows')<>(r->>'retainedRowCount')::int THEN RAISE EXCEPTION 'S3k invalid retained bounds'; END IF;
 root_country:=r->>'country'; root_device:=r->>'device';
 FOR item IN SELECT j.value FROM jsonb_array_elements(r->'rows') WITH ORDINALITY AS j(value,ord) ORDER BY j.ord LOOP
   idx:=idx+1;
   IF NOT s3f_shape(item,ARRAY['ordinal','date','querySha256','urlSha256','country','device','clicks','impressions','ctr','position','zeroEncoded'])
    OR jsonb_typeof(item->'ordinal') IS DISTINCT FROM 'number' OR item->>'ordinal' IS DISTINCT FROM idx::text
    OR jsonb_typeof(item->'date') IS DISTINCT FROM 'string' OR item->>'date' !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}$'
    OR NOT s3f_sha(item->'querySha256') OR NOT s3f_sha(item->'urlSha256')
    OR jsonb_typeof(item->'country') IS DISTINCT FROM 'string' OR item->>'country' IS DISTINCT FROM root_country
    OR jsonb_typeof(item->'device') IS DISTINCT FROM 'string' OR item->>'device' IS DISTINCT FROM root_device
    OR jsonb_typeof(item->'zeroEncoded') IS DISTINCT FROM 'array' THEN RAISE EXCEPTION 'S3k invalid retained row'; END IF;
   row_day:=(item->>'date')::date;
   IF to_char(row_day,'YYYY-MM-DD')<>item->>'date' OR row_day NOT BETWEEN start_day AND end_day THEN RAISE EXCEPTION 'S3k row outside PT window'; END IF;
   z:=item->'zeroEncoded';
   -- Same marker membership exactly once in the released canonical order.
   -- The equality check immediately below still rejects duplicates, unknown
   -- values and wrong order; this only removes a four-element SPI aggregate.
   ordered_z:=(CASE WHEN z ? 'CLICKS' THEN '["CLICKS"]'::jsonb ELSE '[]'::jsonb END)
    ||(CASE WHEN z ? 'IMPRESSIONS' THEN '["IMPRESSIONS"]'::jsonb ELSE '[]'::jsonb END)
    ||(CASE WHEN z ? 'CTR' THEN '["CTR"]'::jsonb ELSE '[]'::jsonb END)
    ||(CASE WHEN z ? 'POSITION' THEN '["POSITION"]'::jsonb ELSE '[]'::jsonb END);
   IF z IS DISTINCT FROM ordered_z THEN RAISE EXCEPTION 'S3k invalid zero markers'; END IF;
   FOREACH metric IN ARRAY ARRAY['clicks','impressions','ctr','position'] LOOP
     IF jsonb_typeof(item->metric) NOT IN ('number','null') OR (z ? upper(metric) AND jsonb_typeof(item->metric)<>'null') THEN RAISE EXCEPTION 'S3k invalid metric type/marker'; END IF;
     IF jsonb_typeof(item->metric)='number' THEN
       IF metric IN ('clicks','impressions') THEN
         IF item->>metric !~ '^[1-9][0-9]{0,15}$' OR (item->>metric)::numeric>9007199254740991 THEN RAISE EXCEPTION 'S3k invalid count metric'; END IF;
       ELSE
         IF item->>metric !~ '^(0|[1-9][0-9]{0,6})(\.[0-9]{1,8})?$' OR (item->>metric)::numeric<=0 OR
          (metric='ctr' AND (item->>metric)::numeric>1) OR (metric='position' AND (item->>metric)::numeric NOT BETWEEN 1 AND 1000000) THEN RAISE EXCEPTION 'S3k invalid decimal metric'; END IF;
       END IF;
     END IF;
   END LOOP;
   clicks_val:=CASE WHEN z ? 'CLICKS' THEN 0 ELSE (item->>'clicks')::numeric END;
   impressions_val:=CASE WHEN z ? 'IMPRESSIONS' THEN 0 ELSE (item->>'impressions')::numeric END;
   ctr_val:=(item->>'ctr')::numeric;
   IF clicks_val>impressions_val OR (ctr_val>0 AND (clicks_val=0 OR impressions_val=0)) THEN RAISE EXCEPTION 'S3k contradictory known metrics'; END IF;
 END LOOP;
 IF (SELECT count(DISTINCT (j.value->>'date',j.value->>'querySha256',j.value->>'urlSha256')) FROM jsonb_array_elements(r->'rows') AS j(value))<>idx THEN RAISE EXCEPTION 'S3k duplicate retained row'; END IF;
 IF s3k_joint_normalized_digest(r) IS DISTINCT FROM r->>'normalizedSha256' THEN RAISE EXCEPTION 'S3k normalized digest mismatch'; END IF;
END $$;
