import json
import unittest
from datetime import datetime, timezone, timedelta
from synthetic_lighthouse_report_inventory_fixture import make_raw, VARIANTS, NATIVE_KEYS, utc

NOW = datetime(2026, 12, 31, 12, 15, 44, 123456, tzinfo=timezone.utc)

class FixtureTest(unittest.TestCase):
    def test_exact_native_profiles(self):
        for variant, (origin, days, states) in VARIANTS.items():
            raw, actual_origin = make_raw(variant, NOW)
            native = json.loads(raw)
            self.assertEqual(origin, actual_origin)
            self.assertEqual(native["fetchTime"], utc((NOW.replace(microsecond=0) if variant == "zero" else NOW) - timedelta(days=days)))
            self.assertEqual(native["requestedUrl"], native["mainDocumentUrl"])
            self.assertEqual(native["requestedUrl"], native["finalDisplayedUrl"])
            self.assertEqual(native["lighthouseVersion"], "12.8.2")
            self.assertEqual(native["gatherMode"], "navigation")
            for key, state in zip(NATIVE_KEYS, states):
                if state == "MISSING":
                    self.assertNotIn(key, native["audits"])
                elif state == "UNAVAILABLE":
                    self.assertEqual(native["audits"][key]["score"], None)
                else:
                    self.assertEqual(native["audits"][key]["scoreDisplayMode"], "metricSavings")

    def test_zero_and_final_optional(self):
        zero = json.loads(make_raw("zero", NOW)[0])
        self.assertNotIn("finalUrl", zero)
        self.assertTrue(zero["fetchTime"].endswith(".000000Z"))
        self.assertEqual(zero["audits"]["unused-javascript"]["details"]["items"], [])
        self.assertIn("uses-responsive-images", zero["audits"])
        self.assertNotIn("unused-css-rules", zero["audits"])

    def test_distinct_bytes_and_stale_precedence(self):
        raw = {make_raw(v, NOW)[0] for v in VARIANTS}
        self.assertEqual(len(raw), len(VARIANTS))
        self.assertEqual(VARIANTS["stale"], ("NATIVE_LOCAL", 31, ("MISSING", "UNAVAILABLE", "MISSING")))

if __name__ == "__main__":
    unittest.main()
