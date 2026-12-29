"""Offline native V075 fixtures; no provider or target access."""
import hashlib
import json
import unittest
from synthetic_serp_feature_block_fixture import native_fixture, normalized_fixture

AT = "2026-12-29T00:00:00Z"


def rows(variant):
    j = json.loads(normalized_fixture(variant, "fixture-1", AT))
    assert j["observedAt"] == AT
    assert j["nativeFileSha256"] == hashlib.sha256(native_fixture(variant, "fixture-1", AT)).hexdigest()
    features = [x for x in j["items"] if x["type"] in ("FEATURED_SNIPPET", "PEOPLE_ALSO_ASK")]
    return j, features


class FeatureFixtureTest(unittest.TestCase):
    def test_standalone_exact_100_with_gaps(self):
        j, f = rows("standalone")
        self.assertEqual(len(f), 100)
        self.assertEqual(j["nativeItemsCount"], 106)
        self.assertEqual([x["itemOrdinal"] for x in f], sorted(set(range(1,107)) - {1,19,37,55,73,91}))
        self.assertEqual([x["type"] for x in f], ["FEATURED_SNIPPET", "PEOPLE_ALSO_ASK"] * 50)
        self.assertTrue(all(x["url"]["state"] == "UNAVAILABLE" for x in f[::2]))
        self.assertTrue(all(x["details"]["questions"] == [] for x in f[1::2]))
    def test_joint_exact_organic_and_90_unusable_or_empty_blocks(self):
        j, f = rows("joint")
        self.assertEqual(len(j["items"]), j["nativeItemsCount"])
        self.assertEqual([x["itemOrdinal"] for x in f], list(range(11,101)))
        self.assertEqual([x["type"] for x in f], ["FEATURED_SNIPPET", "PEOPLE_ALSO_ASK"] * 45)
        organic = [x for x in j["items"] if x["type"] == "ORGANIC"]
        self.assertEqual([x["rankGroup"] for x in organic], list(range(1,11)))
        self.assertEqual(len({x["url"]["urlSha256"] for x in organic}), 10)
        self.assertEqual(len({x["url"]["hostSha256"] for x in organic}), 8)
        self.assertEqual(len({x["url"]["hostSha256"] for x in organic[:3]}), 1)
        self.assertTrue(all(x["url"]["state"] == "UNAVAILABLE" for x in f[::2]))
        self.assertTrue(all(x["details"]["questions"] == [] for x in f[1::2]))
    def test_mixed_corrected_and_empty_independent_from_legacy_rows(self):
        j, f = rows("mixed")
        self.assertEqual([x["itemOrdinal"] for x in f], [2,4,5,7])
        self.assertEqual([x["url"]["state"] for x in f[:2]], ["USABLE", "UNSAFE_OR_UNSUPPORTED"])
        self.assertEqual([len(x["details"]["questions"]) for x in f[2:]], [1,0])
        self.assertEqual(j["spellState"], "NONE_REPORTED")
        corrected, corrected_features = rows("corrected")
        self.assertEqual(corrected["spellState"], "CORRECTION_REPORTED")
        self.assertEqual(corrected_features, f)
        empty, none = rows("empty")
        self.assertEqual(none, [])
        self.assertTrue(all(x["listed"] for x in empty["typeSummary"]))
        self.assertEqual(empty["nativeItemsCount"], 2)

if __name__ == "__main__":
    unittest.main()
