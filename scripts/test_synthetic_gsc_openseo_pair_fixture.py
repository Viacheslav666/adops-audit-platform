"""Stdlib exact source fixture/oracle checks; real original guards exercised in browser/Java CI."""
import base64,csv,io,unittest
from synthetic_gsc_openseo_pair_fixture import build_csv,expected_pairs,owner_body,OPEN_ROWS,report_end
class SyntheticPairFixtureTest(unittest.TestCase):
    def test_exact_sparse_reciprocal_order(self):
        actual=expected_pairs()
        self.assertEqual([(r["pageOrdinal"],r["openSeoPageOrdinal"]) for r in actual],[(1,7),(4,4),(7,1)])
        self.assertEqual([r["clicks"] for r in actual],[None,None,2])
        self.assertEqual([r["clicksZeroEncoded"] for r in actual],[True,False,False])
        self.assertEqual([r["position"] for r in actual],[4,20,19.12345678])
        self.assertEqual(actual[0]["impressions"],1)
        self.assertEqual([o[0] for o in OPEN_ROWS],sorted(o[0] for o in OPEN_ROWS))
        self.assertEqual([o[2] for o in OPEN_ROWS if o[0]=="b"],[200,404])
    def test_native_csv_variants_and_identity(self):
        for scope in ("OVERALL","GENERATIVE_AI"):
            raw,body=owner_body("synthetic",scope=scope)
            self.assertEqual(raw,base64.b64decode(body["fileBase64"]))
            rows=list(csv.reader(io.StringIO(raw.decode("ascii"))))
            self.assertEqual(len(rows),8)
            self.assertEqual(len({r[0] for r in rows[1:]}),7)
            self.assertEqual(len(rows[0]),5 if scope=="OVERALL" else 4)
            self.assertEqual(body["columnMap"]["position"],4 if scope=="OVERALL" else None)
        self.assertTrue(set(r[0] for r in list(csv.reader(io.StringIO(build_csv(variant="empty").decode("ascii"))))[1:]).isdisjoint(
            r[0] for r in list(csv.reader(io.StringIO(build_csv().decode("ascii"))))[1:]))
    def test_pt_dst_end(self):
        self.assertEqual(report_end("2026-03-07"),"2026-03-08T08:00:00Z")
        self.assertEqual(report_end("2026-03-08"),"2026-03-09T07:00:00Z")
if __name__=="__main__":unittest.main()
