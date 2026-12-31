import json
import unittest
from datetime import datetime, timezone
from synthetic_crawlseo_completion_fixture import PRIVATE, make_raw, witness

class CrawlSeoCompletionFixtureTest(unittest.TestCase):
    now=datetime(2026,12,31,8,1,2,987654,tzinfo=timezone.utc)
    crawl=PRIVATE+"fixture"

    def test_exact_native_variants(self):
        for variant, coverage, count in (("fresh","COMPLETE_VISIBLE_ISSUE_LIST",2),("zero","COMPLETE_VISIBLE_ISSUE_LIST",0),
             ("stale","COMPLETE_VISIBLE_ISSUE_LIST",2),("partial","PARTIAL_LIMIT",500),("inconsistent","PARTIAL_INCONSISTENT_COUNTS",2),
             ("dense","COMPLETE_VISIBLE_ISSUE_LIST",500)):
            with self.subTest(variant=variant):
                raw=make_raw(variant,self.crawl,self.now)
                self.assertEqual(raw,make_raw(variant,self.crawl,self.now))
                row,receipt=witness(raw,self.crawl,self.now)
                self.assertEqual(receipt["coverage"],coverage)
                self.assertEqual(len(receipt["issues"]),count)
                self.assertEqual(row["durationSeconds"],"0.000000" if variant=="zero" else "721.123456")
                self.assertEqual(row["pagesFound"],0 if variant=="zero" else 500 if variant=="dense" else 11)
                self.assertNotIn(PRIVATE,json.dumps((row,receipt)))

    def test_negative_native_values(self):
        raw=make_raw("fresh",self.crawl,self.now)
        for key,val in (("status","RUNNING"),("pagesFound","11"),("pagesFound",-1),("pagesFound",2147483648),
                        ("startedAt","2027-01-01T00:00:00Z"),("finishedAt","2027-01-01T00:00:00Z"),("id",PRIVATE+"wrong")):
            with self.subTest(key=key,val=val):
                doc=json.loads(raw);doc["crawl"][key]=val
                with self.assertRaises((AssertionError,ValueError)):
                    witness(json.dumps(doc).encode(),self.crawl,self.now)

    def test_issue_list_is_not_crawl_completion_count(self):
        raw=make_raw("inconsistent",self.crawl,self.now)
        row,receipt=witness(raw,self.crawl,self.now)
        self.assertEqual(row["pagesFound"],11)
        self.assertEqual(receipt["coverage"],"PARTIAL_INCONSISTENT_COUNTS")
        self.assertEqual(json.loads(raw)["crawl"]["status"],"COMPLETED")
        self.assertNotEqual(json.loads(raw)["crawl"]["issuesFound"],json.loads(raw)["total"])
