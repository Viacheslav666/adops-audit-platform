"""Deterministic native V073 exact-host adapter vectors; no live acquisition."""
import hashlib
import json
import unittest
from synthetic_serp_corpus_host_fixture import normalized_fixture

OBSERVED = "2001-01-02T03:04:05Z"  # Pure offline test only; real PG uses DB time.


class SyntheticSerpCorpusHostFixtureTest(unittest.TestCase):
    def item(self, variant, query="vector", density=0):
        obj = json.loads(normalized_fixture(variant, query, density, OBSERVED))
        self.assertEqual(obj["observedAt"], OBSERVED)
        return obj

    @staticmethod
    def top10(item):
        return [r for r in item["items"] if r["type"] == "ORGANIC" and r["rankGroup"] <= 10]

    @classmethod
    def hosts(cls, item):
        return {r["url"]["hostSha256"] for r in cls.top10(item) if r["url"]["state"] == "USABLE"}

    @classmethod
    def urls(cls, item):
        return {r["url"]["urlSha256"] for r in cls.top10(item) if r["url"]["state"] == "USABLE"}

    def test_exact_repeat_and_subdomain_hosts(self):
        obj = self.item("repeat")
        rows = self.top10(obj)
        self.assertEqual([r["rankGroup"] for r in rows], list(range(1,11)))
        self.assertEqual([r["itemOrdinal"] for r in rows], [1,2,3,5,6,7,8,9,10,11])
        self.assertEqual(len(self.hosts(obj)), 8)
        self.assertEqual(len(self.urls(obj)), 9)
        host = lambda text: hashlib.sha256(text.encode("ascii")).hexdigest()
        self.assertEqual([r["url"]["hostSha256"] for r in rows[:3]], [host("example.com")]*3)
        self.assertEqual(rows[3]["url"]["hostSha256"], host("www.example.com"))
        self.assertEqual(rows[0]["url"]["urlSha256"], rows[2]["url"]["urlSha256"])
        self.assertNotEqual(rows[0]["url"]["urlSha256"], rows[1]["url"]["urlSha256"])

    def test_dense_disjoint_and_joint(self):
        for variant, host_count, shared in (("standalone", 100, 0), ("joint", 71, 3)):
            objs = [self.item(variant, "dense-"+str(i), 8 if i<8 else 9) for i in range(10)]
            self.assertEqual(len({x["querySha256"] for x in objs}), 10)
            self.assertEqual(len({x["nativeFileSha256"] for x in objs}), 10)
            self.assertEqual(len(set().union(*(self.hosts(x) for x in objs))), host_count)
            for i, obj in enumerate(objs):
                self.assertEqual([r["rankGroup"] for r in self.top10(obj)], list(range(1,11)))
                self.assertEqual(sum(r["type"]=="AI_OVERVIEW" for r in obj["items"]),90)
                self.assertEqual(len(self.hosts(obj)), 10 if variant=="standalone" else 8)
                for other in objs[:i]:
                    self.assertEqual(len(self.urls(obj)&self.urls(other)), shared)
                    self.assertEqual(len(self.hosts(obj)&self.hosts(other)), 0 if shared==0 else 1)

    def test_missing_and_invalid_parameters(self):
        self.assertNotIn(6,[r["rankGroup"] for r in self.top10(self.item("missing"))])
        with self.assertRaises(ValueError):
            normalized_fixture("standalone", "bad/query", 0, OBSERVED)
        with self.assertRaises(ValueError):
            normalized_fixture("joint", "valid", 21, OBSERVED)
        with self.assertRaises(ValueError):
            normalized_fixture("repeat", "valid", 0, OBSERVED[:-1])


if __name__ == "__main__":
    unittest.main()
