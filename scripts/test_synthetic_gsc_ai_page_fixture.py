"""Check exact raw fixture shape/byte/ordinal oracle. Actual Java parser exercised by hosted native HTTP tests."""
import base64
import csv
import io
import unittest
from synthetic_gsc_ai_page_fixture import build_csv, expected_positive, owner_body, PRIVATE_PREFIX

class SyntheticGscAiPageFixtureTest(unittest.TestCase):
    def test_sparse_original_ordinal_markers(self):
        rows=list(csv.reader(io.StringIO(build_csv().decode("ascii"))))
        self.assertEqual(len(rows),8)
        self.assertTrue(all(len(r)==4 for r in rows))
        self.assertEqual([x["pageOrdinal"] for x in expected_positive()],[1,3,4,7])
        self.assertEqual(expected_positive()[1],{"pageOrdinal":3,"clicks":None,"impressions":10,"zeroEncoded":["CLICKS"]})
        self.assertEqual(expected_positive()[2],{"pageOrdinal":4,"clicks":7,"impressions":None,"zeroEncoded":[]})
    def test_dense_positive_1000_prefix(self):
        raw=build_csv("dense"); rows=list(csv.reader(io.StringIO(raw.decode("ascii"))))[1:]
        self.assertLessEqual(len(raw),1048576)
        self.assertEqual(len(rows),1000)
        self.assertEqual(len(set(x[0] for x in rows)),1000)
        self.assertTrue(all(x[0].startswith(PRIVATE_PREFIX) for x in rows))
        q=expected_positive("dense")
        self.assertEqual(len(q),1000)
        self.assertEqual([x["pageOrdinal"] for x in q[:100]],list(range(1,101)))
    def test_empty_and_scope_mapping(self):
        self.assertEqual(expected_positive("empty"),[])
        raw,p=owner_body("00000000-0000-4000-8000-000000000001")
        self.assertEqual(base64.b64decode(p["fileBase64"],validate=True),raw)
        self.assertIsNone(p["columnMap"]["position"])
        self.assertEqual(p["scope"],"GENERATIVE_AI")
        overall,op=owner_body("00000000-0000-4000-8000-000000000001",scope="OVERALL")
        self.assertEqual(op["columnMap"]["position"],4)
        self.assertTrue(all(len(x)==5 for x in csv.reader(io.StringIO(overall.decode("ascii")))))

if __name__=="__main__":unittest.main()
