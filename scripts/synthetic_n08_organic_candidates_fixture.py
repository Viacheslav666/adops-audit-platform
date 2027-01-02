"""V084 local native synthetic SERP candidates through the unchanged V045 masker.
No provider, target, real data or wall-clock acquisition. The conflicting variant
is deliberately a normalized owner-mask adversary, NOT output of the native adapter.
"""
import argparse
import hashlib
import json
import sys
from synthetic_serp_feature_block_fixture import ORIGIN, native_fixture as previous
from synthetic_paa_gsc_question_pairs_fixture import native_fixture as paa_previous
from normalize_saved_serp_advanced import normalize

VARIANTS = ('three', 'four', 'sparse', 'two', 'noeligible', 'corrected', 'conflicting')
OWN = ORIGIN + '/n08-own'
OTHER = ORIGIN + '/n08-other'

def native_fixture(variant, query_id, observed_at):
    if variant not in VARIANTS or variant == 'conflicting':
        raise ValueError('Explicit native V084 variant required')
    source = json.loads(previous('corrected' if variant == 'corrected' else 'mixed', query_id, observed_at))
    result = source['tasks'][0]['result'][0]
    prior_paa = json.loads(paa_previous('seed', query_id, observed_at))['tasks'][0]['result'][0]['items']
    def organic(rank, absolute, url=None, page=1, position='left'):
        row = dict(type='organic', rank_group=rank, rank_absolute=absolute, page=page, position=position)
        if url is not None:
            row['url'] = url
        return row
    def skipped():
        return dict(type='results_container', items=[organic(1, 1, OWN)])
    def peer(letter, path='fixture-item'):
        return 'https://peer-' + letter + '.example.com/' + path
    count = {'three':3, 'four':4, 'sparse':7, 'two':2, 'noeligible':7, 'corrected':7}[variant]
    # Original ordinal 2 is intentionally absent from the retained top-level array.
    rows = [organic(10,100,OWN), skipped(), organic(3,50,peer('a','first')),
            organic(3,30,OWN,2,'right'),
            dict(type='featured_snippet', rank_group=1, rank_absolute=2, page=1, position='left', url=OWN),
            organic(2,12,peer('b')), organic(2,11,peer('a','first')),
            organic(1,9,peer('a','second'),2,'right')]
    for index,(letter,group,absolute) in enumerate((('c',2,12),('d',10,10),('e',10,10),('f',10,11),('g',10,12)), start=3):
        rows.append(organic(group,absolute,peer(letter)) if count>=index else skipped())
    rows += [organic(1,1,OTHER), organic(11,13,peer('x')), organic(1,14,peer('unsafe')+'?q=x'), organic(1,15)]
    # Independently retained PAA blocks are not organic candidates, even when
    # their questions refer to the same declared export. Existing N04/N09 may use them.
    rows += [row for row in prior_paa if row['type']=='people_also_ask']
    if variant == 'noeligible':
        for row in rows:
            if row['type']=='organic':
                row['rank_group']=11
    result['items']=rows
    result['items_count']=len(rows)
    return json.dumps(source,separators=(',',':'),ensure_ascii=True).encode('ascii')

def normalized_fixture(variant,query_id,observed_at):
    raw=native_fixture('sparse' if variant=='conflicting' else variant,query_id,observed_at)
    masked=normalize(raw,ORIGIN)
    parsed=json.loads(masked)
    assert parsed['nativeFileSha256']==hashlib.sha256(raw).hexdigest()
    assert parsed['nativeFileBytes']==len(raw)
    assert parsed['observedAt']==observed_at
    if variant=='conflicting':
        # This is an explicitly artificial normalized owner-mask input, not a
        # claimed native round-trip. Same literal digest, independent host declaration.
        rows={item['itemOrdinal']:item for item in parsed['items']}
        assert rows[3]['url']['urlSha256']==rows[7]['url']['urlSha256']
        rows[7]['url']['hostSha256']=hashlib.sha256(b'synthetic-conflicting-exact-host').hexdigest()
        parsed['nativeFileSha256']=hashlib.sha256(b'synthetic-owner-mask-adversary-v084').hexdigest()
        masked=json.dumps(parsed,separators=(',',':'),ensure_ascii=True).encode('ascii')
    for raw_term in (OWN,OTHER,'example.com','google.com','fixture-item','synthetic-v075-query-'):
        assert raw_term.encode('ascii') not in masked
    return masked

def main():
    parser=argparse.ArgumentParser(description='Synthetic V084 owner-held SERP import; offline only')
    parser.add_argument('--variant',choices=VARIANTS,required=True)
    parser.add_argument('--query-id',required=True)
    parser.add_argument('--observed-at',required=True)
    options=parser.parse_args()
    sys.stdout.buffer.write(normalized_fixture(options.variant,options.query_id,options.observed_at))

if __name__=='__main__':
    main()
