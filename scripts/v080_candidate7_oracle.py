"""Detached V080 candidate7 diagnostic only: emit synthetic PostgreSQL oracle SQL."""
from pathlib import Path
import hashlib, json
from synthetic_paa_gsc_question_pairs_fixture import normalized_fixture

ROOT = Path(__file__).resolve().parents[1]
def gitsha(path):
    b = path.read_bytes()
    return hashlib.sha1(f"blob {len(b)}\0".encode() + b).hexdigest()
MIG = ROOT / "adops-api/src/main/resources/db/migration"
assert gitsha(next(MIG.glob("V080__*.sql"))) == "78e2ad0abfb798726f335ec6b4dca24bd24d8e51"
assert gitsha(next(MIG.glob("V046__*.sql"))) == "f11159d34aa0ca8895e34e0fa332ff9a1e9e1ec4"
assert gitsha(next(MIG.glob("V018__*.sql"))) == "7a05b0591631a74af1d4d68f4449d37f992cb704"
print(r"\set ON_ERROR_STOP on")
print("CREATE FUNCTION s3f_digest_field(v text) RETURNS bytea LANGUAGE sql IMMUTABLE AS $$\n SELECT CASE WHEN v IS NULL THEN int4send(-1) ELSE int4send(octet_length(convert_to(v,'UTF8')))||convert_to(v,'UTF8') END;\n$$;\n\nCREATE FUNCTION old_page(q jsonb,domain text) RETURNS text LANGUAGE plpgsql IMMUTABLE AS $$\nDECLARE m jsonb:=q->'declared';DECLARE r jsonb;DECLARE z jsonb;DECLARE v text;DECLARE b bytea:=''::bytea;\nBEGIN\n FOREACH v IN ARRAY ARRAY[q->>'revision',q->>'sourceTrust',q->>'workspaceId',q->>'projectId',q->>'configVersionId',domain,q->>'rawFileSha256',m->>'propertyKind',m->>'sitePropertySha256',m->>'startDate',m->>'endDate',m->>'timezone',m->>'searchType',m->>'scope',m->>'ownerDeclaredFinal',m->>'countryEquals',m->>'deviceEquals',m->>'pageEqualsSha256',m->>'confirmOnlyDeclaredFilters',m->>'locale',m->>'delimiter',m->>'decimal',m->>'ctrFormat',m#>>'{mapping,page}',m#>>'{mapping,clicks}',m#>>'{mapping,impressions}',m#>>'{mapping,ctr}',m#>>'{mapping,position}',q->>'returnedRows'] LOOP b:=b||s3f_digest_field(v);END LOOP;\n FOR r IN SELECT j FROM jsonb_array_elements(q->'rows') j LOOP\n  FOREACH v IN ARRAY ARRAY[r->>'ordinal',r->>'urlSha256',r->>'clicks',r->>'impressions',trim_scale((r->>'ctr')::numeric)::text,trim_scale((r->>'position')::numeric)::text,jsonb_array_length(r->'zeroEncoded')::text] LOOP b:=b||s3f_digest_field(v);END LOOP;\n  FOR z IN SELECT j FROM jsonb_array_elements(r->'zeroEncoded') j LOOP b:=b||s3f_digest_field(z#>>'{}');END LOOP;\n END LOOP;\n RETURN encode(sha256(b),'hex');\nEND $$;\n\nCREATE OR REPLACE FUNCTION s3f_normalized_digest(q jsonb,domain text) RETURNS text LANGUAGE plpgsql IMMUTABLE AS $$\nDECLARE m jsonb:=q->'declared';DECLARE r jsonb;DECLARE z jsonb;DECLARE v text;DECLARE b bytea:=''::bytea;DECLARE row_bytes bytea;DECLARE chunks bytea[]:=ARRAY[]::bytea[];\nBEGIN\n FOREACH v IN ARRAY ARRAY[q->>'revision',q->>'sourceTrust',q->>'workspaceId',q->>'projectId',q->>'configVersionId',domain,q->>'rawFileSha256',m->>'propertyKind',m->>'sitePropertySha256',m->>'startDate',m->>'endDate',m->>'timezone',m->>'searchType',m->>'scope',m->>'ownerDeclaredFinal',m->>'countryEquals',m->>'deviceEquals',m->>'pageEqualsSha256',m->>'confirmOnlyDeclaredFilters',m->>'locale',m->>'delimiter',m->>'decimal',m->>'ctrFormat',m#>>'{mapping,page}',m#>>'{mapping,clicks}',m#>>'{mapping,impressions}',m#>>'{mapping,ctr}',m#>>'{mapping,position}',q->>'returnedRows'] LOOP b:=b||s3f_digest_field(v);END LOOP;\n FOR r IN SELECT j FROM jsonb_array_elements(q->'rows') j LOOP\n  row_bytes:=''::bytea;\n  FOREACH v IN ARRAY ARRAY[r->>'ordinal',r->>'urlSha256',r->>'clicks',r->>'impressions',trim_scale((r->>'ctr')::numeric)::text,trim_scale((r->>'position')::numeric)::text,jsonb_array_length(r->'zeroEncoded')::text] LOOP row_bytes:=row_bytes||s3f_digest_field(v);END LOOP;\n  FOR z IN SELECT j FROM jsonb_array_elements(r->'zeroEncoded') j LOOP row_bytes:=row_bytes||s3f_digest_field(z#>>'{}');END LOOP;\n  chunks:=array_append(chunks,row_bytes);\n END LOOP;\n RETURN encode(sha256(b||coalesce((SELECT string_agg(x.v,''::bytea ORDER BY x.ord) FROM unnest(chunks) WITH ORDINALITY AS x(v,ord)),''::bytea)),'hex');\nEND $$;\n\nCREATE FUNCTION s6p_serp_rows(receipt jsonb) RETURNS TABLE(flat_ordinal int,serp_row jsonb) LANGUAGE sql IMMUTABLE STRICT AS $$\n WITH items AS MATERIALIZED(SELECT j AS item,(j->>'itemOrdinal')::int AS item_n,j->>'type' AS typ,j->'details' AS d FROM jsonb_array_elements(receipt->'items') j),\n rows AS (\n  SELECT item_n,0 AS major,0 AS el_n,0 AS ch_n,\n   jsonb_build_object('rowKind','BLOCK','itemOrdinal',item_n,'block',jsonb_build_object('type',item->'type','rankGroup',item->'rankGroup','rankAbsolute',item->'rankAbsolute','page',item->'page','position',item->'position','url',item->'url','detailsSummary',\n    CASE typ WHEN 'PEOPLE_ALSO_ASK' THEN jsonb_build_object('questionsState',d->'questionsState','retainedQuestions',jsonb_array_length(d->'questions'),'otherChildCount',d->'otherChildCount')\n     WHEN 'AI_OVERVIEW' THEN jsonb_build_object('asynchronous',d->'asynchronous','markdownState',d->'markdownState','elementsState',d->'elementsState','retainedElements',jsonb_array_length(d->'elements'),'otherElementCount',d->'otherElementCount','referencesState',d->'referencesState','retainedTopReferences',jsonb_array_length(d->'references'),'otherReferenceCount',d->'otherReferenceCount') ELSE NULL END)) AS body\n  FROM items\n  UNION ALL\n  SELECT item_n,1,0,(q->>'questionOrdinal')::int,jsonb_build_object('rowKind','QUESTION','itemOrdinal',item_n,'question',q)\n  FROM items CROSS JOIN LATERAL jsonb_array_elements(CASE typ WHEN 'PEOPLE_ALSO_ASK' THEN d->'questions' ELSE '[]'::jsonb END) q\n  UNION ALL\n  SELECT item_n,1,0,(ref->>'referenceOrdinal')::int,jsonb_build_object('rowKind','REFERENCE','itemOrdinal',item_n,'referenceLocation','TOP_LEVEL','elementOrdinal',NULL,'elementTextState',NULL,'reference',ref)\n  FROM items CROSS JOIN LATERAL jsonb_array_elements(CASE typ WHEN 'AI_OVERVIEW' THEN d->'references' ELSE '[]'::jsonb END) ref\n  UNION ALL\n  SELECT item_n,2,(el->>'elementOrdinal')::int,(ref->>'referenceOrdinal')::int,jsonb_build_object('rowKind','REFERENCE','itemOrdinal',item_n,'referenceLocation','DIRECT_ELEMENT','elementOrdinal',el->'elementOrdinal','elementTextState',el->'textState','reference',ref)\n  FROM items CROSS JOIN LATERAL jsonb_array_elements(CASE typ WHEN 'AI_OVERVIEW' THEN d->'elements' ELSE '[]'::jsonb END) el\n  CROSS JOIN LATERAL jsonb_array_elements(el->'references') ref\n ), numbered AS (SELECT row_number() OVER(ORDER BY item_n,major,el_n,ch_n)::int AS n,body FROM rows)\n SELECT n,body||jsonb_build_object('flatOrdinal',n) FROM numbered ORDER BY n\n$$;\n\nCREATE FUNCTION old_prefix(joint_receipt jsonb,serp_receipt jsonb,policy jsonb) RETURNS jsonb LANGUAGE plpgsql AS $$\nDECLARE seed jsonb; result jsonb;\nBEGIN\n   SELECT value INTO seed FROM jsonb_array_elements(joint_receipt->'rows') WHERE value->'ordinal'=policy->'seedRowOrdinal';\n   IF seed IS NULL OR coalesce((seed->>'impressions')::bigint,0)<=0 OR seed->'querySha256' IS DISTINCT FROM serp_receipt->'querySha256' OR (seed->>'date')::date IS DISTINCT FROM ((serp_receipt->>'observedAt')::timestamptz AT TIME ZONE 'America/Los_Angeles')::date THEN RAISE EXCEPTION 'S6ao invalid retained seed';END IF;\n   -- Identical original earliest native question, positive exact seed cohort,\n   -- literal masked hash join and first49 whole pairs as s6ao_pair_rows.\n   -- The leaf needs only membership, not the typed JSON projection/counters.\n   WITH q AS MATERIALIZED(SELECT DISTINCT ON (serp_row#>>'{question,questionSha256}' COLLATE \"C\") flat_ordinal,serp_row FROM s6p_serp_rows(serp_receipt) WHERE serp_row->>'rowKind'='QUESTION' ORDER BY serp_row#>>'{question,questionSha256}' COLLATE \"C\",flat_ordinal),\n   gsc AS MATERIALIZED(SELECT g AS row,g->>'querySha256' AS hash FROM jsonb_array_elements(joint_receipt->'rows') g WHERE g->'date'=seed->'date' AND g->'urlSha256'=seed->'urlSha256' AND (g->>'impressions')::bigint>0 AND g->'country'=policy->'country' AND g->'device'=policy->'device'),\n   retained AS MATERIALIZED(SELECT q.flat_ordinal,gsc.row AS gsc FROM q JOIN gsc ON gsc.hash=q.serp_row#>>'{question,questionSha256}' ORDER BY flat_ordinal LIMIT 49)\n   SELECT coalesce(jsonb_agg(jsonb_build_array(flat_ordinal,(gsc->>'ordinal')::int) ORDER BY flat_ordinal),'[]'::jsonb) INTO result FROM retained;\n RETURN result;\nEND $$;\n\nCREATE FUNCTION new_prefix(joint_receipt jsonb,serp_receipt jsonb,policy jsonb) RETURNS jsonb LANGUAGE plpgsql AS $$\nDECLARE seed jsonb; result jsonb;\nBEGIN\n   -- Full independent V034 proof verified contiguous row ordinals; check the\n   -- exact row ordinal again when reading by its zero-based JSON array index.\n   seed:=joint_receipt->'rows'->((policy->>'seedRowOrdinal')::int-1);\n   IF seed IS NULL OR seed->'ordinal' IS DISTINCT FROM policy->'seedRowOrdinal' OR coalesce((seed->>'impressions')::bigint,0)<=0 OR seed->'querySha256' IS DISTINCT FROM serp_receipt->'querySha256' OR (seed->>'date')::date IS DISTINCT FROM ((serp_receipt->>'observedAt')::timestamptz AT TIME ZONE 'America/Los_Angeles')::date THEN RAISE EXCEPTION 'S6ao invalid retained seed';END IF;\n   -- Independent V045 proof checked all retained original item/child shapes,\n   -- ordered unique numeric ordinals and typed array counts. V046 emits one\n   -- BLOCK per item, a QUESTION per PAA child, and a REFERENCE per AIO top/\n   -- direct-element reference (not an AIO element or expanded PAA answer).\n   -- The preceding width plus BLOCK and child ROW_NUMBER is precisely its\n   -- original flattened question ordinal, including sparse native ordinals.\n   -- The complete historical/commit proof still uses original s6p_serp_rows\n   -- in s6ao_pair_rows; this compact leaf requires only the exact prefix.\n   WITH native_items AS MATERIALIZED(\n    SELECT (j->>'itemOrdinal')::int AS item_n,j->>'type' AS typ,j->'details' AS d FROM jsonb_array_elements(serp_receipt->'items') j),\n   item_offsets AS MATERIALIZED(\n    SELECT item_n,typ,d,coalesce(sum(1+CASE typ\n      WHEN 'PEOPLE_ALSO_ASK' THEN jsonb_array_length(d->'questions')\n      WHEN 'AI_OVERVIEW' THEN jsonb_array_length(d->'references')+coalesce((SELECT sum(jsonb_array_length(el->'references')) FROM jsonb_array_elements(d->'elements') el),0)\n      ELSE 0 END) OVER (ORDER BY item_n ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING),0) AS preceding_width\n    FROM native_items),\n   native_questions AS MATERIALIZED(\n    SELECT (preceding_width+1+row_number() OVER(PARTITION BY item_n ORDER BY (qq->>'questionOrdinal')::int))::int AS flat_ordinal,qq->>'questionSha256' AS hash\n    FROM item_offsets CROSS JOIN LATERAL jsonb_array_elements(CASE typ WHEN 'PEOPLE_ALSO_ASK' THEN d->'questions' ELSE '[]'::jsonb END) qq),\n   q AS MATERIALIZED(SELECT DISTINCT ON (hash COLLATE \"C\") flat_ordinal,hash FROM native_questions ORDER BY hash COLLATE \"C\",flat_ordinal),\n   candidates AS MATERIALIZED(\n    SELECT q.flat_ordinal,g AS gsc FROM q JOIN jsonb_array_elements(joint_receipt->'rows') g ON q.hash=(g->>'querySha256')),\n   retained AS MATERIALIZED(\n    SELECT flat_ordinal,gsc FROM candidates\n    WHERE gsc->'date'=seed->'date' AND gsc->'urlSha256'=seed->'urlSha256' AND (gsc->>'impressions')::bigint>0 AND gsc->'country'=policy->'country' AND gsc->'device'=policy->'device' ORDER BY flat_ordinal LIMIT 49)\n   SELECT coalesce(jsonb_agg(jsonb_build_array(flat_ordinal,(gsc->>'ordinal')::int) ORDER BY flat_ordinal),'[]'::jsonb) INTO result FROM retained;\n RETURN result;\nEND $$;\n\nCREATE FUNCTION s6ao_pair_rows(joint_receipt jsonb,serp_receipt jsonb,policy jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$\n WITH seed AS MATERIALIZED(SELECT j AS row FROM jsonb_array_elements(joint_receipt->'rows') j WHERE j->'ordinal'=policy->'seedRowOrdinal'),\n q AS MATERIALIZED(SELECT DISTINCT ON (serp_row#>>'{question,questionSha256}' COLLATE \"C\") flat_ordinal,serp_row FROM s6p_serp_rows(serp_receipt) WHERE serp_row->>'rowKind'='QUESTION' ORDER BY serp_row#>>'{question,questionSha256}' COLLATE \"C\",flat_ordinal),\n gsc AS MATERIALIZED(SELECT g AS row,g->>'querySha256' AS hash FROM seed CROSS JOIN jsonb_array_elements(joint_receipt->'rows') g WHERE g->'date'=seed.row->'date' AND g->'urlSha256'=seed.row->'urlSha256' AND (g->>'impressions')::bigint>0 AND g->'country'=policy->'country' AND g->'device'=policy->'device'),\n eligible AS MATERIALIZED(SELECT q.flat_ordinal,q.serp_row,gsc.row AS gsc FROM q JOIN gsc ON gsc.hash=q.serp_row#>>'{question,questionSha256}'),\n retained AS MATERIALIZED(SELECT * FROM eligible ORDER BY flat_ordinal LIMIT 49),\n pair AS (SELECT flat_ordinal,jsonb_build_object('seedRowOrdinal',policy->'seedRowOrdinal','gscRowOrdinal',gsc->'ordinal','serpFlatOrdinal',flat_ordinal,'itemOrdinal',serp_row->'itemOrdinal','questionOrdinal',serp_row#>'{question,questionOrdinal}','reportDate',gsc->'date','device',policy->'device') AS shared,gsc FROM retained)\n SELECT jsonb_build_object('eligiblePairs',(SELECT count(*) FROM eligible),'seed',CASE WHEN EXISTS(SELECT 1 FROM retained) THEN (SELECT jsonb_build_object('seedRowOrdinal',policy->'seedRowOrdinal','reportDate',row->'date','impressions',row->'impressions','country',policy->'country','device',policy->'device','locationCode',policy->'locationCode','serpObservedAt',serp_receipt->'observedAt') FROM seed) ELSE NULL END,\n 'pairs',(SELECT coalesce(jsonb_agg(jsonb_build_object('n09GscQuery',shared||jsonb_build_object('impressions',gsc->'impressions','country',policy->'country'),'n09SerpQuestion',shared||jsonb_build_object('locationCode',policy->'locationCode','observedAt',serp_receipt->'observedAt')) ORDER BY flat_ordinal),'[]'::jsonb) FROM pair));\n$$;\n")
print("CREATE TABLE native(variant text,s jsonb);")
for variant in ["dense","seed","unicode","empty","unavailable"]:
    actual = normalized_fixture(variant, "diag-"+variant, "2026-12-30T20:00:00Z").decode("utf8")
    assert "$fixture$" not in actual
    print("INSERT INTO native VALUES ('"+variant+"',$fixture$"+actual+"$fixture$::jsonb);")
print(r"""
CREATE FUNCTION h(t text) RETURNS text LANGUAGE sql IMMUTABLE STRICT AS $$ SELECT encode(sha256(convert_to(t,'UTF8')),'hex') $$;
CREATE FUNCTION mock_serp(n int,salt int) RETURNS jsonb LANGUAGE plpgsql IMMUTABLE AS $$
 DECLARE i int;k int;e int;typ text;q jsonb;refs jsonb;er jsonb;els jsonb;d jsonb;items jsonb:='[]';
 BEGIN
  FOR i IN 1..n LOOP
   typ:=(ARRAY['ORGANIC','PEOPLE_ALSO_ASK','FEATURED_SNIPPET','AI_OVERVIEW'])[(i+salt)%4+1];d:=NULL;
   IF typ='PEOPLE_ALSO_ASK' THEN
    q:='[]';FOR k IN 1..((i*7+salt)%15) LOOP
     q:=q||jsonb_build_array(jsonb_build_object('questionOrdinal',k*2,'questionSha256',CASE WHEN (i+k+salt)%37=0 THEN h('root-'||salt) ELSE h('q-'||((i*3+k+salt)%120)) END,'expandedState','ARRAY_RETAINED','otherExpandedCount',0,'answers',jsonb_build_array(jsonb_build_object('answerOrdinal',1,'textState','NONEMPTY','url',NULL))));
    END LOOP;
    d:=jsonb_build_object('questionsState','ARRAY_RETAINED','otherChildCount',jsonb_array_length(q),'questions',q);
   ELSIF typ='AI_OVERVIEW' THEN
    refs:='[]';els:='[]';FOR k IN 1..((salt*2+i)%7) LOOP
     refs:=refs||jsonb_build_array(jsonb_build_object('referenceOrdinal',k*2,'url',NULL));
    END LOOP;
    FOR e IN 1..((i+salt)%5) LOOP
     er:='[]';FOR k IN 1..((e+i+salt)%6) LOOP
      er:=er||jsonb_build_array(jsonb_build_object('referenceOrdinal',k*2,'url',NULL));
     END LOOP;
     els:=els||jsonb_build_array(jsonb_build_object('elementOrdinal',e*2,'textState','NONEMPTY','referencesState','ARRAY_RETAINED','otherReferenceCount',jsonb_array_length(er),'references',er));
    END LOOP;
    d:=jsonb_build_object('asynchronous',false,'markdownState','NONEMPTY','elementsState','ARRAY_RETAINED','otherElementCount',jsonb_array_length(els),'elements',els,'referencesState','ARRAY_RETAINED','otherReferenceCount',jsonb_array_length(refs),'references',refs);
   END IF;
   items:=items||jsonb_build_array(jsonb_build_object('itemOrdinal',i*3,'type',typ,'rankGroup',i,'rankAbsolute',i+salt%3,'page',1,'position','LEFT','url',NULL,'details',d));
  END LOOP;
  RETURN jsonb_build_object('querySha256',h('root-'||salt),'observedAt','2026-12-30T20:00:00Z','items',items);
 END $$;
CREATE FUNCTION mock_joint(n int,salt int,seed_n int) RETURNS jsonb LANGUAGE sql IMMUTABLE AS $$
 SELECT jsonb_build_object('rows',(SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',i,'querySha256',CASE WHEN i=seed_n THEN h('root-'||salt) WHEN i<=120 THEN h('q-'||(i-1)) WHEN i<=240 THEN h('q-'||(i-121)) WHEN i<=360 THEN h('q-'||(i-241)) ELSE h('filler-'||i) END,'urlSha256',CASE WHEN i BETWEEN 121 AND 240 AND i<>seed_n THEN h('other-page') ELSE h('seed-page') END,
 'date',CASE WHEN i BETWEEN 241 AND 360 AND i<>seed_n THEN '2026-12-29' ELSE '2026-12-30' END,'country','USA','device','DESKTOP','impressions',CASE WHEN i=seed_n THEN i+7 WHEN (i+salt)%11=0 THEN NULL ELSE i+7 END) ORDER BY i),'[]'::jsonb) FROM generate_series(1,n)i))
$$;
CREATE FUNCTION native_joint(serp jsonb,n int) RETURNS jsonb LANGUAGE sql IMMUTABLE AS $$
 WITH hashes AS MATERIALIZED(SELECT DISTINCT ON (serp_row#>>'{question,questionSha256}') flat_ordinal,serp_row#>>'{question,questionSha256}' AS hash FROM s6p_serp_rows(serp) WHERE serp_row->>'rowKind'='QUESTION' AND serp_row#>>'{question,questionSha256}'<>serp->>'querySha256' ORDER BY serp_row#>>'{question,questionSha256}',flat_ordinal), q AS MATERIALIZED (SELECT hash,row_number() OVER (ORDER BY flat_ordinal) AS rn FROM hashes)
 SELECT jsonb_build_object('rows',(SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',i,'querySha256',case when i=1 then serp->>'querySha256' else coalesce(q.hash,h('filler-'||i)) end,'urlSha256',h('same-page'),'date','2026-12-30','country','USA','device','DESKTOP','impressions',7+i) ORDER BY i),'[]'::jsonb) FROM generate_series(1,n)i LEFT JOIN q ON q.rn=i-1))
$$;
CREATE FUNCTION compare_prefix(j jsonb,s jsonb,p jsonb) RETURNS jsonb LANGUAGE plpgsql AS $$
 DECLARE a jsonb;b jsonb;f jsonb;ast text;bst text;am text;bm text;full_count int;
 BEGIN
  BEGIN a:=old_prefix(j,s,p); EXCEPTION WHEN OTHERS THEN GET STACKED DIAGNOSTICS ast=RETURNED_SQLSTATE,am=MESSAGE_TEXT; END;
  BEGIN b:=new_prefix(j,s,p); EXCEPTION WHEN OTHERS THEN GET STACKED DIAGNOSTICS bst=RETURNED_SQLSTATE,bm=MESSAGE_TEXT; END;
  IF ROW(a,ast,am) IS DISTINCT FROM ROW(b,bst,bm) THEN RAISE EXCEPTION 'exact prefix mismatch'; END IF;
  IF ast IS NULL THEN
   f:=s6ao_pair_rows(j,s,p);full_count:=(f->>'eligiblePairs')::int;
   SELECT coalesce(jsonb_agg(jsonb_build_array((x#>>'{n09SerpQuestion,serpFlatOrdinal}')::int,(x#>>'{n09GscQuery,gscRowOrdinal}')::int) ORDER BY (x#>>'{n09SerpQuestion,serpFlatOrdinal}')::int),'[]') INTO a FROM jsonb_array_elements(f->'pairs') x;
   IF a IS DISTINCT FROM b OR jsonb_array_length(b)<>least(full_count,49) THEN RAISE EXCEPTION 'full independent V046 projection differs';END IF;
  END IF;
  RETURN jsonb_build_object('result',b,'state',ast,'eligible',full_count);
 END $$;
DO $$
 DECLARE i int;z record;j jsonb;s jsonb;p jsonb;r jsonb;n int;seed_n int;admitted int:=0;unavailable int:=0;items int:=0;pairs int:=0;vcount int:=0;bad int:=0;omitted int:=0;native_n int:=0;t timestamptz;
 BEGIN
  t:=clock_timestamp();
  FOR i IN 1..320 LOOP
   n:=CASE WHEN i%5=0 THEN 1000 ELSE (i*49)%300+1 END;seed_n:=(i*17)%n+1;
   j:=mock_joint(n,i,seed_n);s:=mock_serp((i*31)%100,i);p:=jsonb_build_object('seedRowOrdinal',seed_n,'country','USA','device','DESKTOP','locationCode',2840,'ownerDeclaredMarketPair',true);
   r:=compare_prefix(j,s,p);vcount:=vcount+1;items:=items+jsonb_array_length(s->'items');
   IF r->>'state' IS NOT NULL THEN RAISE EXCEPTION 'unexpected valid mock source rejection'; END IF;
   pairs:=pairs+jsonb_array_length(r->'result');omitted:=omitted+greatest(0,(r->>'eligible')::int-jsonb_array_length(r->'result'));IF jsonb_array_length(r->'result')>0 THEN admitted:=admitted+1;ELSE unavailable:=unavailable+1;END IF;
   IF i%20=0 THEN
    r:=compare_prefix(jsonb_set(j,ARRAY['rows',(seed_n-1)::text,'querySha256'],to_jsonb(h('wrong-seed'))),s,p);IF r->>'state' IS NULL THEN RAISE EXCEPTION 'wrong seed should reject';END IF;bad:=bad+1;
    r:=compare_prefix(j,jsonb_set(s,'{observedAt}','"2026-12-29T20:00:00Z"'),p);IF r->>'state' IS NULL THEN RAISE EXCEPTION 'wrong day should reject';END IF;bad:=bad+1;
    r:=compare_prefix(jsonb_set(j,ARRAY['rows',(seed_n-1)::text,'impressions'],'null'),s,p);IF r->>'state' IS NULL THEN RAISE EXCEPTION 'zero seed should reject';END IF;bad:=bad+1;
    r:=compare_prefix(j,s,jsonb_set(p,'{country}','"GBR"'));IF r->>'state' IS NOT NULL OR jsonb_array_length(r->'result')<>0 THEN RAISE EXCEPTION 'wrong cohort must empty';END IF;bad:=bad+1;
   END IF;
  END LOOP;
  FOR z IN SELECT * FROM native LOOP
   s:=z.s;j:=native_joint(s,1000);p:=jsonb_build_object('seedRowOrdinal',1,'country','USA','device','DESKTOP','locationCode',2840,'ownerDeclaredMarketPair',true);
   r:=compare_prefix(j,s,p);IF r->>'state' IS NOT NULL THEN RAISE EXCEPTION 'actual native input rejected';END IF;
   IF z.variant='dense' AND (r->>'eligible')::int<>50 THEN RAISE EXCEPTION 'dense count differs';END IF;
   native_n:=native_n+1;pairs:=pairs+jsonb_array_length(r->'result');items:=items+jsonb_array_length(s->'items');omitted:=omitted+greatest(0,(r->>'eligible')::int-jsonb_array_length(r->'result'));
  END LOOP;
  IF vcount<>320 OR native_n<>5 OR admitted<100 OR unavailable=0 OR bad<>64 OR omitted=0 THEN RAISE EXCEPTION 'prefix oracle coverage incomplete';END IF;
  RAISE NOTICE 'Candidate7 prefix actual PG PASS synthetic contexts %, independent native writer variants %, positives %, empty %, negative %, top items %, exact pairs %, omitted %, zero mismatch, elapsed %',vcount,native_n,admitted,unavailable,bad,items,pairs,omitted,clock_timestamp()-t;
 END $$;
DO $$
 DECLARE j jsonb;s jsonb;p jsonb;old_t timestamptz;new_t timestamptz;t timestamptz;old_r jsonb;new_r jsonb;i int;last_flat int;vectors int;bad int;accepted int;forged int;
 BEGIN 
  SELECT x.s INTO s FROM native x WHERE variant='dense'; j:=native_joint(s,1000);p:=jsonb_build_object('seedRowOrdinal',1,'country','USA','device','DESKTOP','locationCode',2840,'ownerDeclaredMarketPair',true);
  old_r:=old_prefix(j,s,p); new_r:=new_prefix(j,s,p);IF old_r IS DISTINCT FROM new_r OR jsonb_array_length(new_r)<>49 THEN RAISE EXCEPTION 'dense prefix mismatch';END IF;
  SELECT max(flat_ordinal) INTO last_flat FROM s6p_serp_rows(s) WHERE serp_row->>'rowKind'='QUESTION';
  IF EXISTS(SELECT 1 FROM jsonb_array_elements(new_r) e WHERE (e->>0)::int=last_flat OR (e->>1)::int=51) THEN RAISE EXCEPTION 'omitted fiftieth pair leaked';END IF;
  -- The actual evidence table CHECK binds N09_GSC_QUERY/N09_GSC_SEED to J and N09_SERP_Q to S; fold that source-kind CHECK into both leaf-membership views.
  SELECT count(*),count(*) FILTER(WHERE a.ok IS DISTINCT FROM b.ok),count(*) FILTER(WHERE a.ok),count(*) FILTER(WHERE a.ok AND (kind='UNKNOWN' OR src='UNKNOWN' OR (kind IN ('N09_GSC_SEED','N09_GSC_QUERY') AND src<>'GSC_QUERY_PAGE_DAY_CSV') OR (kind='N09_SERP_Q' AND src<>'SERP_ADVANCED_OWNER') OR ord IS NULL OR ord<1)) INTO vectors,bad,accepted,forged
   FROM (VALUES('N09_GSC_SEED'),('N09_GSC_QUERY'),('N09_SERP_Q'),('UNKNOWN')) k(kind)
   CROSS JOIN (VALUES('GSC_QUERY_PAGE_DAY_CSV'),('SERP_ADVANCED_OWNER'),('UNKNOWN')) sf(src)
   CROSS JOIN (SELECT series.value AS ord FROM generate_series(-1,1001) AS series(value) UNION ALL SELECT NULL::int) o
   CROSS JOIN LATERAL (SELECT EXISTS(SELECT 1 FROM jsonb_array_elements(old_r) e WHERE CASE kind WHEN 'N09_GSC_SEED' THEN src='GSC_QUERY_PAGE_DAY_CSV' AND ord=1 WHEN 'N09_GSC_QUERY' THEN src='GSC_QUERY_PAGE_DAY_CSV' AND (e->>1)::int=ord WHEN 'N09_SERP_Q' THEN src='SERP_ADVANCED_OWNER' AND (e->>0)::int=ord ELSE false END) AS ok) a
   CROSS JOIN LATERAL (SELECT EXISTS(SELECT 1 FROM jsonb_array_elements(new_r) e WHERE CASE kind WHEN 'N09_GSC_SEED' THEN src='GSC_QUERY_PAGE_DAY_CSV' AND ord=1 WHEN 'N09_GSC_QUERY' THEN src='GSC_QUERY_PAGE_DAY_CSV' AND (e->>1)::int=ord WHEN 'N09_SERP_Q' THEN src='SERP_ADVANCED_OWNER' AND (e->>0)::int=ord ELSE false END) AS ok) b;
  IF vectors<>12048 OR bad<>0 OR accepted<>99 OR forged<>0 THEN RAISE EXCEPTION 'dense leaf membership mismatch';END IF;
  RAISE NOTICE 'Candidate7 dense 12048 kind/source-constrained physical leaf predicates exact; admitted99, forged0, omitted pair absent';
  t:=clock_timestamp(); FOR i IN 1..99 LOOP PERFORM old_prefix(j,s,p); END LOOP;old_t:=clock_timestamp();
  FOR i IN 1..99 LOOP PERFORM new_prefix(j,s,p); END LOOP;new_t:=clock_timestamp();
  RAISE NOTICE 'actual native dense 99 repeated leaf prefixes old ms %, new ms %, admitted pairs %',extract(epoch FROM old_t-t)*1000,extract(epoch FROM new_t-old_t)*1000,jsonb_array_length(new_r);
 END $$;
CREATE TABLE pages (n int primary key,q jsonb);
INSERT INTO pages SELECT n,jsonb_build_object('revision','gsc-page-csv-v1','sourceTrust','OWNER_UPLOADED_UNVERIFIED','workspaceId','fixture-w','projectId','fixture-p','configVersionId','fixture-c','rawFileSha256',h('unicode-é'),'declared',jsonb_build_object('propertyKind','DOMAIN','sitePropertySha256',h('sc-domain:example.com'),'startDate','2026-12-01','endDate','2026-12-30','timezone','America/Los_Angeles','searchType','WEB','scope','OVERALL','ownerDeclaredFinal',true,'countryEquals',null,'deviceEquals',null,'pageEqualsSha256',null,'confirmOnlyDeclaredFilters',true,'locale','RU','delimiter','SEMICOLON','decimal','COMMA','ctrFormat','PERCENT_SUFFIX','mapping',jsonb_build_object('page',0,'clicks',1,'impressions',2,'ctr',3,'position',4)),'returnedRows',n,'rows',(SELECT coalesce(jsonb_agg(jsonb_build_object('ordinal',i,'urlSha256',h('row-'||i),'clicks',case when i%2=0 then NULL else 3 end,'impressions',i+20,'ctr',case when i%2=0 then NULL else 0.12500000 end,'position',case when i%3=0 then NULL else 2.000000000 end,'zeroEncoded',case when i%2=0 then '["CLICKS","CTR"]'::jsonb else '[]'::jsonb end) ORDER BY i),'[]') FROM generate_series(1,n)i)) FROM unnest(ARRAY[0,1,2,5,50,100,500,1000])n;
DO $$
 DECLARE j jsonb;a text;b text;t timestamptz;old_t timestamptz;new_t timestamptz;
 BEGIN
  IF EXISTS(SELECT 1 FROM pages WHERE old_page(q,'example.com') IS DISTINCT FROM s3f_normalized_digest(q,'example.com')) THEN RAISE EXCEPTION 'page size digest mismatch';END IF;
  SELECT q INTO j FROM pages WHERE n=1000;t:=clock_timestamp();a:=old_page(j,'example.com');old_t:=clock_timestamp();b:=s3f_normalized_digest(j,'example.com');new_t:=clock_timestamp();IF a IS DISTINCT FROM b THEN RAISE EXCEPTION 'page digest mismatch';END IF;
  RAISE NOTICE 'PAGE 1000 rows digest old ms %, new ms %, exact 8 valid size matches',extract(epoch FROM old_t-t)*1000,extract(epoch FROM new_t-old_t)*1000;
 END $$;
CREATE FUNCTION compare_page(r jsonb,d text) RETURNS bool LANGUAGE plpgsql AS $$
DECLARE a text;b text;ast text;bst text;am text;bm text;
BEGIN
 BEGIN a:=old_page(r,d);EXCEPTION WHEN OTHERS THEN GET STACKED DIAGNOSTICS ast=RETURNED_SQLSTATE,am=MESSAGE_TEXT;END;
 BEGIN b:=s3f_normalized_digest(r,d);EXCEPTION WHEN OTHERS THEN GET STACKED DIAGNOSTICS bst=RETURNED_SQLSTATE,bm=MESSAGE_TEXT;END;
 RETURN ROW(a,ast,am) IS NOT DISTINCT FROM ROW(b,bst,bm);
END $$;
CREATE TEMP TABLE variants(q jsonb);
INSERT INTO variants SELECT q FROM pages;
INSERT INTO variants VALUES(NULL),('null'),('1'),('[]'),('{}'),('{"rows":[],"revision":null}'),('{"rows":[{},null,1,[1],[]]}'),('{"rows":[{"ctr":"nan","position":"3.000","zeroEncoded":["X",null,"Y"]}]}');
INSERT INTO variants SELECT q||jsonb_build_object(k,v) FROM pages CROSS JOIN LATERAL jsonb_object_keys(q)k CROSS JOIN (VALUES('null'::jsonb),('1'),('true'),('[]'),('{}'),('"bogus"'))x(v) WHERE n IN (0,1,2,5);
INSERT INTO variants SELECT jsonb_set(q,ARRAY['declared',k],v,true) FROM pages CROSS JOIN LATERAL jsonb_object_keys(q->'declared')k CROSS JOIN (VALUES('null'::jsonb),('1'),('true'),('[]'),('{}'),('"bogus"'))x(v) WHERE n IN (0,1,5);
INSERT INTO variants SELECT jsonb_set(q,ARRAY['rows','0',k],v,true) FROM pages CROSS JOIN LATERAL jsonb_object_keys(q#>'{rows,0}')k CROSS JOIN (VALUES('null'::jsonb),('1'),('true'),('[]'),('{}'),('"bogus"'),('"01"'),('"é"'),('["CTR","CLICKS"]'))x(v) WHERE n IN (1,2,5);
DO $$
 DECLARE total_n int;bad int;
 BEGIN
  SELECT count(*)*2,count(*) FILTER(WHERE NOT compare_page(q,'example.com'))+count(*) FILTER(WHERE NOT compare_page(q,NULL)) INTO total_n,bad FROM variants;
  IF total_n<1000 OR bad<>0 THEN RAISE EXCEPTION 'PAGE differential failure';END IF;
  RAISE NOTICE 'Candidate7 PAGE actual PG PASS % digest/SQLSTATE/message vectors, zero mismatch',total_n;
 END $$;
""")
