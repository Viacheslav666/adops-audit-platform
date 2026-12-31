"""Exercise actual native parser and exact retained questions, not mock rows."""
import hashlib
import json
import unittest
from synthetic_paa_gsc_question_pairs_fixture import native_fixture, normalized_fixture, question_title, QUESTION_PREFIX
from synthetic_serp_feature_block_fixture import normalized_fixture as old_fixture, QUERY_PREFIX

AT = '2026-12-30T20:00:00Z'
ID = 'v080-shared-feature'
H = lambda s: hashlib.sha256(s.encode('utf-8')).hexdigest()


def rows(variant):
    report = json.loads(normalized_fixture(variant, ID, AT))
    assert report['nativeFileSha256'] == hashlib.sha256(native_fixture(variant, ID, AT)).hexdigest()
    return report, [r for r in report['items'] if r['type'] == 'PEOPLE_ALSO_ASK']


class QuestionPairsFixturesTest(unittest.TestCase):
    def test_dense_exact_native_shape_and_question_digests(self):
        report, paa = rows('dense')
        prior = json.loads(old_fixture('joint', ID, AT))
        self.assertEqual(len(report['items']), report['nativeItemsCount'])
        self.assertEqual(len(report['items']), 100)
        self.assertEqual(len(paa), 45)
        self.assertEqual(report['querySha256'], H(QUERY_PREFIX + ID))
        qs = [len(r['details']['questions']) for r in paa]
        self.assertEqual(qs, [30, 20] + [0] * 43)
        flattened = [q for p in paa for q in p['details']['questions']]
        self.assertEqual([q['questionSha256'] for q in flattened], [H(QUESTION_PREFIX + str(n)) for n in range(1,51)])
        self.assertTrue(all(q['expandedState'] == 'NOT_AVAILABLE' and q['answers'] == [] for q in flattened))
        paa[0]['details']['questions'] = []
        paa[1]['details']['questions'] = []
        self.assertEqual(report['items'], prior['items'])
    def test_seed_echo_duplicate_title_and_exact_ordinals(self):
        report, paa = rows('seed')
        self.assertEqual([x['itemOrdinal'] for x in paa], [5,7])
        self.assertEqual([[x['questionOrdinal'] for x in p['details']['questions']] for p in paa], [[1,2,3], [1]])
        self.assertEqual([[x['questionSha256'] for x in p['details']['questions']] for p in paa],
                         [[report['querySha256'], H(question_title(ID,1)), H(question_title(ID,1))], [H(question_title(ID,2))]])
        self.assertEqual(report['spellState'], 'NONE_REPORTED')
    def test_corrected_and_empty_never_fake_rows(self):
        corrected, paa = rows('corrected')
        seed, seed_paa = rows('seed')
        self.assertEqual(corrected['spellState'], 'CORRECTION_REPORTED')
        self.assertEqual(paa, seed_paa)
        empty, none = rows('empty')
        self.assertEqual(none, [])
        self.assertTrue(any(x['listed'] for x in empty['typeSummary']))
        unavailable, none = rows('unavailable')
        self.assertEqual(unavailable['nativeItemsState'], 'NOT_AVAILABLE')
        self.assertEqual(none, [])
    def test_literal_unicode_is_not_normalized(self):
        _, paa = rows('unicode')
        digest = paa[1]['details']['questions'][1]['questionSha256']
        self.assertEqual(digest, H('synthetic-v080-é-question'))
        self.assertNotEqual(digest, H('synthetic-v080-e\u0301-question'))


if __name__ == '__main__':
    unittest.main()
