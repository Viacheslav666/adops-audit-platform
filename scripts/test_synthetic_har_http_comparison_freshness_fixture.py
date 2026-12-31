#!/usr/bin/env python3
"""Actual synthetic producer derivative checks; no network or new owner capture."""
import datetime as dt
import hashlib
import io
import json
from contextlib import redirect_stderr
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import synthetic_har_http_comparison_freshness_fixture as fixture

class SyntheticHarHttpComparisonFreshnessTest(unittest.TestCase):
    def test_exact_zero_shift_of_all_three_sealed_fixtures(self):
        for name in fixture.SEALED:
            with self.subTest(name=name):
                raw,manifest=fixture.read_fixture(name)
                changed,unchanged,masked=fixture.derive_fixture(name,0)
                self.assertEqual(changed,raw)
                self.assertEqual(unchanged,manifest)
                _,_,_,_,_,size,digest=fixture.SEALED[name]
                self.assertEqual((len(masked),hashlib.sha256(masked).hexdigest()),(size,digest))
                self.assertEqual(masked,fixture.derive_fixture(name,0)[2])

    def test_dense_positive_negative_and_runtime_clock_shift_preserve_metadata(self):
        raw,manifest=fixture.read_fixture("dense")
        untouched=json.loads(raw)
        fixed_clock=dt.datetime(2026,6,17,12,30,0,123000,tzinfo=dt.timezone.utc)
        anchor=dt.datetime.fromisoformat(untouched["log"]["entries"][0]["startedDateTime"].replace("Z","+00:00"))
        delta=fixed_clock-dt.timedelta(days=1)-anchor
        clock_shift=delta.days*86400000+delta.seconds*1000+delta.microseconds//1000
        for shift in (-600001,-1,1,600000,clock_shift):
            with self.subTest(shift=shift):
                moved,paired,masked=fixture.derive_fixture("dense",shift)
                self.assertEqual(paired,manifest)
                self.assertEqual(len(moved),len(raw))
                changed=json.loads(moved)
                for src,dst in zip(untouched["log"]["pages"]+untouched["log"]["entries"],
                                   changed["log"]["pages"]+changed["log"]["entries"]):
                    # Independent actual UTC comparison; all non-time fields,
                    # including response header values, remain exactly equal.
                    a=dt.datetime.fromisoformat(src["startedDateTime"].replace("Z","+00:00"))
                    b=dt.datetime.fromisoformat(dst["startedDateTime"].replace("Z","+00:00"))
                    self.assertEqual(b-a,dt.timedelta(milliseconds=shift))
                    self.assertEqual({k:v for k,v in dst.items() if k!="startedDateTime"},
                                     {k:v for k,v in src.items() if k!="startedDateTime"})
                result=json.loads(masked)
                self.assertEqual(result["counts"],{
                    "declaredPairCount":50,"conditionalPairCount":25,"lowercasePairCount":25,
                    "retainedPairCount":50,"unavailablePairCount":0,"conditional304Count":13,
                    "conditional200Count":12,"lowercase301Count":13,"lowercaseBoth200Count":12})
                self.assertEqual(result["nativeFileSha256"],hashlib.sha256(moved).hexdigest())
                self.assertEqual(result["manifestFileSha256"],hashlib.sha256(manifest).hexdigest())
                self.assertEqual(len(result["pairs"]),50)
                self.assertTrue(all(p["observation"]["varyNames"]==
                    ["accept","accept-charset","accept-encoding","accept-language"] for p in result["pairs"]))

    def test_original_fixtures_shift_without_changing_unavailable_partitions(self):
        for name,expected in (("primary",0),("extended",6)):
            with self.subTest(name=name):
                _,_,base=fixture.derive_fixture(name,0)
                _,_,later=fixture.derive_fixture(name,1234567)
                old=json.loads(base);new=json.loads(later)
                self.assertEqual(old["counts"],new["counts"])
                self.assertEqual(new["counts"]["unavailablePairCount"],expected)
                self.assertEqual([p["outcome"] for p in old["pairs"]],[p["outcome"] for p in new["pairs"]])
                self.assertEqual([p for p in old["pairs"] if p["observation"] is None],
                                 [p for p in new["pairs"] if p["observation"] is None])

    def test_unknown_native_manifest_derivative_and_invalid_shift_rejected(self):
        raw,manifest=fixture.read_fixture("primary")
        moved,_,_=fixture.derive_fixture("primary",1)
        for args in (("missing",raw,manifest,0),("dense",raw,manifest,0),
                     ("primary",raw+b"\n",manifest,0),("primary",raw,manifest+b"\n",0),
                     ("primary",moved,manifest,0),("primary",raw,manifest,True),
                     ("primary",raw,manifest,1.0),("primary",raw,manifest,"1"),
                     ("primary",raw,manifest,fixture.MAX_SHIFT_MS),
                     ("primary",raw,manifest,-fixture.MAX_SHIFT_MS),
                     ("primary",raw,manifest,fixture.MAX_SHIFT_MS+1)):
            with self.subTest(name=args[0],shift=args[3]):
                with self.assertRaises(fixture.FixtureError):
                    fixture.derive_bytes(*args)

    def test_strict_timestamp_and_overflow(self):
        for text,shift,masked in (
            ("2026-02-29T00:00:00.000Z",0,False),
            ("1969-12-31T23:59:59.999Z",0,False),
            ("2026-01-01T00:00:60.000Z",0,False),
            ("2026-01-01T24:00:00.000Z",0,False),
            ("2026-01-01T00:00:00.00Z",0,False),
            ("2026-01-01T00:00:00.000+00:00",0,False),
            ("2026-01-01T00:00:00.000001Z",0,True),
            ("1970-01-01T00:00:00.000Z",-1,False),
            ("9999-12-31T23:59:59.999Z",1,False)):
            with self.subTest(text=text,shift=shift):
                with self.assertRaises(fixture.FixtureError):
                    fixture.shift_time(text,shift,masked)
        self.assertEqual(fixture.shift_time("2024-02-28T23:59:59.999Z",1),"2024-02-29T00:00:00.000Z")
        self.assertEqual(fixture.shift_time("2026-01-01T00:00:00.000000Z",-1,True),
                         "2025-12-31T23:59:59.999000Z")

    def test_cli_args_only_existing_sealed_names_and_canonical_signed_shift(self):
        with patch.object(fixture,"write_distinct") as output:
            for name,shift in (("missing","1"),("primary","-0"),("primary","+1"),
                               ("primary","01"),("primary","1.0"),("primary","1e3")):
                with self.subTest(name=name,shift=shift),redirect_stderr(io.StringIO()) as err:
                    self.assertEqual(fixture.main(["--fixture",name,"--shift-ms",shift,"--output","new-mask.json"]),2)
                    self.assertEqual(err.getvalue(),"INVALID_SYNTHETIC_HAR_HTTP_COMPARISON_FIXTURE\n")
            output.assert_not_called()
            self.assertEqual(fixture.main(["--fixture","primary","--shift-ms","-1","--output","new-mask.json"]),0)
            output.assert_called_once()
            path,_,overwrite,_,masked=output.call_args.args
            self.assertEqual(path,"new-mask.json");self.assertFalse(overwrite)
            self.assertEqual(masked,fixture.derive_fixture("primary",-1)[2])

    def test_cli_exclusive_new_masked_file(self):
        # Actual filesystem entry-point gate, run in CI writable scratch.
        with tempfile.TemporaryDirectory() as d:
            out=Path(d)/"derived.masked.json"
            args=["--fixture","primary","--shift-ms","123","--output",str(out)]
            self.assertEqual(fixture.main(args),0)
            expected=fixture.derive_fixture("primary",123)[2]
            self.assertEqual(out.read_bytes(),expected)
            with redirect_stderr(io.StringIO()) as err:
                self.assertEqual(fixture.main(args),2)
                self.assertEqual(err.getvalue(),"INVALID_SYNTHETIC_HAR_HTTP_COMPARISON_FIXTURE\n")
            self.assertEqual(out.read_bytes(),expected)

if __name__=="__main__":
    unittest.main()
