"""Pinned V045 adapter synthetic corpus fixture gate."""
import hashlib
import json
import unittest
from synthetic_serp_corpus_fixture import (VARIANTS, PRIVATE_TITLE, QUERY_PREFIX, PRIVATE_URL,
    native_fixture, normalized_fixture)

class SyntheticSerpCorpusFixtureTest(unittest.TestCase):
    def item(self, variant):
        return json.loads(normalized_fixture(variant))

    def test_exact_native_digest_unique_source_and_masking(self):
        digests = set()
        for variant in VARIANTS:
            raw = native_fixture(variant)
            masked = normalized_fixture(variant)
            data = json.loads(masked)
            self.assertEqual(data["nativeFileSha256"], hashlib.sha256(raw).hexdigest())
            self.assertEqual(data["nativeFileBytes"], len(raw))
            self.assertEqual(data["adapterRevision"], "serp-advanced-offline-v1")
            self.assertNotIn(data["nativeFileSha256"], digests)
            digests.add(data["nativeFileSha256"])
            for term in (PRIVATE_TITLE, QUERY_PREFIX, PRIVATE_URL, "google.com"):
                self.assertNotIn(term.encode(), masked)

    def test_eligible_distinct_queries_and_duplicate_url_occurrences(self):
        a,b = self.item("alpha"),self.item("beta")
        self.assertNotEqual(a["querySha256"],b["querySha256"])
        self.assertEqual(a["querySha256"],self.item("duplicate-query")["querySha256"])
        self.assertEqual(a["observedAt"][:10],b["observedAt"][:10])
        self.assertNotEqual(a["observedAt"],b["observedAt"])
        for src in (a,b):
            rows=[r for r in src["items"] if r["type"]=="ORGANIC" and r["rankGroup"]<=10]
            self.assertEqual([r["rankGroup"] for r in rows],list(range(1,11)))
            self.assertEqual(rows[0]["url"]["urlSha256"],rows[1]["url"]["urlSha256"])
            self.assertEqual(rows[0]["itemOrdinal"],2)
            self.assertNotEqual(rows[0]["rankAbsolute"],rows[0]["rankGroup"])
            self.assertTrue(all(r["url"]["state"]=="USABLE" for r in rows))
            self.assertTrue(any(r["rankGroup"]==11 for r in src["items"]))

    def test_explicit_ineligibility_inputs_and_context(self):
        ranks=lambda v:[r["rankGroup"] for r in self.item(v)["items"] if r["type"]=="ORGANIC" and r["rankGroup"]<=10]
        self.assertNotIn(7,ranks("gamma"))
        self.assertEqual(ranks("duplicate-rank").count(9),2)
        self.assertNotEqual(ranks("rank-order"),sorted(ranks("rank-order")))
        self.assertEqual(self.item("correction")["spellState"],"CORRECTION_REPORTED")
        self.assertEqual(self.item("unavailable")["nativeItemsState"],"NOT_AVAILABLE")
        self.assertTrue(any(r["url"] and r["url"]["state"]=="UNSAFE_OR_UNSUPPORTED" for r in self.item("unsafe")["items"]))
        self.assertNotEqual(self.item("adjacent-day")["observedAt"][:10],self.item("alpha")["observedAt"][:10])
        self.assertNotEqual(self.item("context")["locationCode"],self.item("alpha")["locationCode"])

if __name__ == "__main__":
    unittest.main()
