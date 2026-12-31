"""V080 synthetic real PAA children on unchanged V075 native fixture shapes.
Only explicit offline inputs, no provider or target access.
"""
import argparse
import hashlib
import json
import sys
from synthetic_serp_feature_block_fixture import ORIGIN, QUERY_PREFIX, native_fixture as previous
from normalize_saved_serp_advanced import normalize

VARIANTS = ('dense', 'seed', 'corrected', 'empty', 'unavailable', 'unicode')
QUESTION_PREFIX = 'synthetic-v080-question-'


def question_title(query_id, ordinal):
    if not isinstance(ordinal, int) or not 1 <= ordinal <= 50:
        raise ValueError('Explicit bounded question ordinal required')
    return f'{QUESTION_PREFIX}{query_id}-{ordinal:02d}'


def native_fixture(variant, query_id, observed_at):
    if variant not in VARIANTS:
        raise ValueError('Explicit V080 synthetic variant required')
    shape = {'dense': 'joint', 'seed': 'mixed', 'corrected': 'corrected', 'empty': 'empty', 'unavailable': 'empty', 'unicode': 'mixed'}[variant]
    native = json.loads(previous(shape, query_id, observed_at))
    result = native['tasks'][0]['result'][0]
    paa = [x for x in result['items'] if x['type'] == 'people_also_ask']
    def child(title):
        return dict(type='people_also_ask_element', title=title, expanded_element=None)
    if variant == 'dense':
        assert len(paa) == 45 and len(result['items']) == 100
        paa[0]['items'] = [child(QUESTION_PREFIX + str(n)) for n in range(1, 31)]
        paa[1]['items'] = [child(QUESTION_PREFIX + str(n)) for n in range(31, 51)]
    elif variant in ('seed', 'corrected', 'unicode'):
        assert len(paa) == 2
        one = question_title(query_id, 1)
        paa[0]['items'] = [child(QUERY_PREFIX + query_id), child(one), child(one)]
        paa[1]['items'] = [child(question_title(query_id, 2))]
        if variant == 'unicode':
            paa[1]['items'].append(child('synthetic-v080-é-question'))
    else:
        assert not paa
        if variant == 'unavailable':
            result['items'] = None
            result["items_count"] = 0
    return json.dumps(native, separators=(',', ':'), ensure_ascii=True).encode('ascii')


def normalized_fixture(variant, query_id, observed_at):
    raw = native_fixture(variant, query_id, observed_at)
    masked = normalize(raw, ORIGIN)
    parsed = json.loads(masked)
    assert parsed['nativeFileSha256'] == hashlib.sha256(raw).hexdigest()
    assert parsed['nativeFileBytes'] == len(raw) and parsed['observedAt'] == observed_at
    for term in (QUERY_PREFIX, QUESTION_PREFIX, 'synthetic-v075-title', 'synthetic-v075-answer', 'google.com', 'example.com'):
        assert term.encode('ascii') not in masked
    return masked


def main():
    parser = argparse.ArgumentParser(description='Generate synthetic V080 native PAA children via original offline masker')
    parser.add_argument('--variant', choices=VARIANTS, required=True)
    parser.add_argument('--query-id', required=True)
    parser.add_argument('--observed-at', required=True)
    args = parser.parse_args()
    sys.stdout.buffer.write(normalized_fixture(args.variant, args.query_id, args.observed_at))


if __name__ == '__main__':
    main()
