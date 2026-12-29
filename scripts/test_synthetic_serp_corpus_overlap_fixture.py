"""Deterministic native V072 adapter vectors, no live acquisition."""
import json
import unittest
from synthetic_serp_corpus_overlap_fixture import normalized_fixture, VARIANTS

OBSERVED = "2001-01-02T03:04:05Z"  # Pure offline test only; real PG uses DB time.


class SyntheticSerpCorpusOverlapFixtureTest(unittest.TestCase):
    def item(self, variant, query="vector", density=0):
        return json.loads(normalized_fixture(variant, query, density, OBSERVED))

    @staticmethod
    def top10(item):
        return [r for r in item["items"] if r["type"]=="ORGANIC" and r["rankGroup"]<=10]

    @classmethod
    def distinct(cls, item):
        return {r["url"]["urlSha256"] for r in cls.top10(item) if r["url"]["state"]=="USABLE"}

    def test_exact_common_groups_not_duplicate_multiplicity(self):
        full,three,two=(self.item(x,x) for x in ("overlap10","overlap3","overlap2"))
        self.assertEqual(len({x["querySha256"] for x in (full,three,two)}),3)
        for obj in (full,three,two):
            self.assertEqual(obj["observedAt"],OBSERVED)
            self.assertEqual([r["rankGroup"] for r in self.top10(obj)],list(range(1,11)))
            self.assertEqual([r["itemOrdinal"] for r in self.top10(obj)],[1,2,3,5,6,7,8,9,10,11])
        self.assertEqual(len(self.distinct(full)),10)
        self.assertEqual(len(self.distinct(full)&self.distinct(three)),3)
        self.assertEqual(len(self.distinct(full)&self.distinct(two)),2)
        hashes=[r["url"]["urlSha256"] for r in self.top10(three)]
        self.assertEqual(hashes[0],hashes[3])
        self.assertEqual(hashes[1],hashes[4])

    def test_dense_shape_canonical_and_masked(self):
        data=[self.item("overlap10","dense-"+str(i),8 if i<8 else 9) for i in range(10)]
        self.assertEqual(len({x["querySha256"] for x in data}),10)
        self.assertEqual(len({x["nativeFileSha256"] for x in data}),10)
        for obj in data:
            self.assertEqual(obj["observedAt"],OBSERVED)
            self.assertEqual(len(self.top10(obj)),10)
            self.assertEqual(self.distinct(obj),self.distinct(data[0]))
            self.assertEqual(sum(r["type"]=="AI_OVERVIEW" for r in obj["items"]),90)
        for i in range(10):
            for j in range(i+1,10):
                self.assertEqual(len(self.distinct(data[i])&self.distinct(data[j])),10)

    def test_ineligible_vectors(self):
        self.assertEqual(self.item("correction")["spellState"],"CORRECTION_REPORTED")
        self.assertEqual(self.item("not-retained")["nativeItemsState"],"NOT_AVAILABLE")
        self.assertNotIn(6,[r["rankGroup"] for r in self.top10(self.item("missing"))])
        self.assertEqual([r["rankGroup"] for r in self.top10(self.item("duplicate-rank"))].count(5),2)
        self.assertLess(self.top10(self.item("rank-order"))[5]["rankGroup"],self.top10(self.item("rank-order"))[4]["rankGroup"])
        self.assertLess(self.top10(self.item("backward-absolute"))[4]["rankAbsolute"],self.top10(self.item("backward-absolute"))[3]["rankAbsolute"])
        self.assertTrue(any(r["url"]["state"]=="UNSAFE_OR_UNSUPPORTED" for r in self.top10(self.item("unsafe"))))


if __name__ == "__main__":
    unittest.main()
