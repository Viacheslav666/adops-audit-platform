#!/usr/bin/env python3
"""Synthetic-only tests for the owner-held HAR HTTP comparison offline mask."""
import copy
import hashlib
import json
import os
from pathlib import Path
import stat
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

import normalize_saved_har_http_comparison as adapter

FIXTURES=Path(__file__).resolve().parents[1]/"adops-api/src/test/resources/har/devtools-ea72e560"
CLI=Path(__file__).with_name("normalize_saved_har_http_comparison.py")
ORIGIN="https://example.com"
COND="CONDITIONAL_GET"
LOWER="LOWERCASE_REDIRECT"
BASE="synthetic-http-comparison-writer-output"
EXT="synthetic-http-comparison-extended-writer-output"
BASE_MANIFEST="synthetic-http-comparison-pairs.json"
EXT_MANIFEST="synthetic-http-comparison-extended-pairs.json"

def native(entries):
    return {"log":{"version":"1.2","creator":{"name":"WebInspector","version":"537.36"},"entries":entries}}

def manifest(items):
    return adapter.canonical_json({"schema":"har-http-comparison-pairs-v1","pairs":[
        {"family":family,"firstNativeOrdinal":first,"secondNativeOrdinal":second} for family,first,second in items]})

def serialize(root):
    return json.dumps(root,ensure_ascii=True,separators=(",",":")).encode("ascii")

def header(name,value):
    return {"name":name,"value":value}

def put(headers,name,value):
    headers[:]=[entry for entry in headers if entry["name"].lower()!=name.lower()]
    if value is not None:headers.append(header(name,value))

def fixture(kind,extension):
    return (FIXTURES/(kind+extension)).read_bytes()

class AdapterTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.raw=fixture(BASE,".har.json")
        cls.manifest=(FIXTURES/BASE_MANIFEST).read_bytes()
        cls.ext_raw=fixture(EXT,".har.json")
        cls.ext_manifest=(FIXTURES/EXT_MANIFEST).read_bytes()
        cls.entries=json.loads(cls.ext_raw)["log"]["entries"]

    def selected(self,family=COND,repeat200=False,lower200=False):
        first,second=(6,7) if repeat200 else ((8,9) if lower200 else ((2,3) if family==COND else (4,5)))
        return copy.deepcopy([self.entries[first-1],self.entries[second-1]])

    def result(self,entries,family=COND):
        raw=serialize(native(entries))
        output=adapter.normalize(raw,manifest([(family,1,2)]),ORIGIN)
        decoded=json.loads(output)
        self.assertEqual(adapter.canonical_json(decoded),output)
        row=decoded["pairs"][0]
        if row["outcome"].startswith("UNAVAILABLE_"):
            self.assertIsNone(row["observation"])
            self.assertEqual(decoded["counts"]["retainedPairCount"],0)
            self.assertEqual(decoded["counts"]["unavailablePairCount"],1)
        else:self.assertIsInstance(row["observation"],dict)
        return row

    def outcome(self,entries,expected,family=COND):
        row=self.result(entries,family)
        self.assertEqual(row["outcome"],expected)
        return row["observation"]

    def mutate(self,expected,mutation,family=COND,repeat200=False,lower200=False):
        entries=self.selected(family,repeat200,lower200)
        mutation(*entries)
        return self.outcome(entries,expected,family)

    def test_exact_native_goldens_and_canonical_manifest(self):
        for kind,raw,decl,expected_sha,expected_outcomes in [
            (BASE,self.raw,self.manifest,"f80f3205a205687c17cda97dbb35beecc7b30880a425ed8e6cb2f9a3399c7151",
             ["CONDITIONAL_304_REPORTED","LOWERCASE_301_REPORTED"]),
            (EXT,self.ext_raw,self.ext_manifest,"891185f96bddbd98ba9d4cdc8ee27ad852314b21555bd8678fa84ce36487d745",
             ["CONDITIONAL_304_REPORTED","LOWERCASE_301_REPORTED","CONDITIONAL_200_REPORTED","LOWERCASE_BOTH_200_REPORTED",
              "UNAVAILABLE_VALIDATORS","UNAVAILABLE_HEADERS","UNAVAILABLE_VALIDATORS","UNAVAILABLE_REDIRECT",
              "UNAVAILABLE_REDIRECT","UNAVAILABLE_ENTRY"]),
        ]:
            with self.subTest(kind=kind):
                output=adapter.normalize(raw,decl,ORIGIN)
                self.assertEqual(output,adapter.normalize(raw,decl,ORIGIN))
                self.assertEqual(output,fixture(kind,".masked.json"))
                self.assertEqual(hashlib.sha256(output).hexdigest(),expected_sha)
                result=json.loads(output)
                self.assertEqual([row["outcome"] for row in result["pairs"]],expected_outcomes)
                projected=manifest([(p["family"],p["firstNativeOrdinal"],p["secondNativeOrdinal"]) for p in result["pairs"]])
                self.assertEqual(projected,decl)
                self.assertEqual(result["manifestFileSha256"],adapter.digest(decl))
                self.assertEqual(result["manifestFileBytes"],len(decl))
                self.assertEqual(result["nativeFileSha256"],adapter.digest(raw))
                self.assertEqual(result["nativeFileBytes"],len(raw))
                self.assertEqual(result["expectedOriginSha256"],adapter.digest(ORIGIN))
                self.assertEqual(adapter.canonical_json(result),output)
                for entry in json.loads(raw)["log"]["entries"]:
                    for side in ("request","response"):
                        for field in entry[side]["headers"]:
                            if field["name"].lower() in ("etag","last-modified","if-none-match","if-modified-since"):
                                literal=field["value"]
                                if literal:
                                    self.assertNotIn(adapter.digest(literal).encode(),output)
                                    self.assertNotIn(json.dumps(literal,ensure_ascii=True).encode(),output)
                self.assertNotIn(ORIGIN.encode(),output)

    def test_entry_first_failure_and_unselected_ignored(self):
        mutations=[
            lambda a,b:a.pop("request"),lambda a,b:b.__setitem__("response",[]),
            lambda a,b:a["request"].__setitem__("method","get"),
            lambda a,b:a["request"].__setitem__("bodySize",False),
            lambda a,b:a["request"].__setitem__("bodySize",0.0),
            lambda a,b:a["request"].__setitem__("postData",None),
            lambda a,b:b["response"].__setitem__("status",0),
            lambda a,b:b["response"].__setitem__("status","304"),
            lambda a,b:b["response"].__setitem__("status",304.0),
            lambda a,b:a["response"].__setitem__("redirectURL",None),
            lambda a,b:a["response"].__setitem__("redirectURL","é"*1025),
            lambda a,b:a["response"].pop("_error"),
            lambda a,b:a["response"].__setitem__("_error","ignored-secret"),
            lambda a,b:a["response"].pop("_fetchedViaServiceWorker"),
            lambda a,b:a["response"].__setitem__("_fetchedViaServiceWorker",0),
            lambda a,b:a["response"].__setitem__("_fetchedViaServiceWorker",True),
            lambda a,b:b.__setitem__("_fromCache",False),
            lambda a,b:a["request"].pop("cookies"),
            lambda a,b:b["response"].__setitem__("cookies",[{"irrelevant":"secret"}]),
            lambda a,b:a["request"].__setitem__("cookies",{}),
        ]
        for n,mutation in enumerate(mutations):
            with self.subTest(mutation=n):self.mutate("UNAVAILABLE_ENTRY",mutation)
        def both(a,b):
            a["request"]["method"]="POST"
            a["request"]["url"]="https://example.com/login"
            b["startedDateTime"]="not-a-time"
        self.mutate("UNAVAILABLE_ENTRY",both)
        selected=self.selected()
        selected[0]["pageref"]="other";selected[1].pop("pageref",None)
        selected[0]["_resourceType"]="other"
        root=native([{"unknown":"ignored"},*selected])
        root["log"]["pages"]={"bad":"ignored"}
        masked=json.loads(adapter.normalize(serialize(root),manifest([(COND,2,3)]),ORIGIN))
        self.assertEqual(masked["pairs"][0]["outcome"],"CONDITIONAL_304_REPORTED")

    def test_scope_and_exact_path_grammar(self):
        for path in ("/","/Public","/a._~-/b/","/Images/Logo.png"):
            obs=self.mutate("CONDITIONAL_304_REPORTED",lambda a,b:(
                a["request"].__setitem__("url",ORIGIN+path),b["request"].__setitem__("url",ORIGIN+path)))
            self.assertEqual(obs["firstUrlSha256"],adapter.digest(ORIGIN+path))
        for url in (
            "https://example.com","HTTPS://example.com/path","https://EXAMPLE.com/path","http://example.com/path",
            "https://other.example.com/path","https://example.com:443/path","https://user@example.com/path",
            ORIGIN+"/a?q=1",ORIGIN+"/a#fragment",ORIGIN+"/%61",ORIGIN+"/a//b",ORIGIN+"/a/./b",ORIGIN+"/a/../b",
            ORIGIN+"/a\\b",ORIGIN+"/two words",ORIGIN+"/é",ORIGIN+"/a:b",ORIGIN+"/a+b",ORIGIN+"/a\u0000",
            ORIGIN+"/a/LoGiN/b",ORIGIN+"/accounts",ORIGIN+"/a/private",ORIGIN+"/"+"x"*2048,
        ):
            self.mutate("UNAVAILABLE_SCOPE",lambda a,b:a["request"].__setitem__("url",url))
        self.mutate("UNAVAILABLE_SCOPE",lambda a,b:b["request"].__setitem__("url",ORIGIN+"/different"))
        self.mutate("UNAVAILABLE_SCOPE",lambda a,b:a["request"].__setitem__("url",b["request"]["url"]),LOWER)
        self.mutate("UNAVAILABLE_SCOPE",lambda a,b:b["request"].__setitem__("url",ORIGIN+"/other"),LOWER)
        self.assertEqual(adapter.canonical_origin("https://xn--bcher-kva.de"),"https://xn--bcher-kva.de")
        for bad in ("https://example.com/","https://example.com:443","https://EXAMPLE.com","http://example.com",
                    "https://127.0.0.1","https://foo.local","https://foo.home.arpa","https://0x7f.com",
                    "https://example.com.","https://foo","https://-foo.com","https://foo.invalid"):
            with self.assertRaisesRegex(adapter.Problem,"INVALID_HAR_HTTP_COMPARISON_SCOPE"):
                adapter.normalize(self.raw,self.manifest,bad)

    def test_timing_bound_and_precedence(self):
        def set_times(first,second):
            return lambda a,b:(a.__setitem__("startedDateTime",first),b.__setitem__("startedDateTime",second))
        for first,second in (
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:00:00.001Z"),
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:10:00.000Z"),
            ("2000-02-29T23:59:59.999Z","2000-03-01T00:00:00.000Z"),
            ("9999-12-31T23:59:59.998Z","9999-12-31T23:59:59.999Z"),
        ):
            obs=self.mutate("CONDITIONAL_304_REPORTED",set_times(first,second))
            self.assertEqual(obs["firstStartedAt"],first[:-1]+"000Z")
        for first,second in (
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:10:00.001Z"),
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:00:00.000Z"),
            ("2026-12-30T12:00:00.001Z","2026-12-30T12:00:00.000Z"),
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:00:00Z"),
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:00:00.000001Z"),
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:00:00.001+00:00"),
            ("2026-12-30T12:00:00.000Z","2026-12-30T12:00:60.000Z"),
            ("2026-02-29T12:00:00.000Z","2026-03-01T12:00:00.001Z"),
            ("1969-12-31T23:59:59.999Z","1970-01-01T00:00:00.000Z"),
        ):self.mutate("UNAVAILABLE_TIME",set_times(first,second))

    def test_headers_consumed_names_and_pseudo(self):
        for name in sorted(adapter.CONSUMED):
            self.mutate("UNAVAILABLE_HEADERS",lambda a,b:(
                a["request"]["headers"].append(header(name,"")),
                a["request"]["headers"].append(header(name.upper(),""))))
        for name in sorted(adapter.CREDENTIALS):
            for who in ("request","response"):
                self.mutate("UNAVAILABLE_HEADERS",lambda a,b:b[who]["headers"].append(header(name,"")))
        for value in (None,1,{},[{"name":"only"}],[{"name":"x","value":"v","extra":0}],
                      [header("","x")],[header("invalid name","x")],[header(":unknown","x")],
                      [header("X"*129,"x")],[header("X","é"*4097)],[header("X","bad\tvalue")],
                      [header("X","bad\rvalue")],[header("X","bad\u007fvalue")],[header("X","bad\u0085value")],
                      [header(":status","200")]):
            self.mutate("UNAVAILABLE_HEADERS",lambda a,b:a["request"].__setitem__("headers",value))
        self.mutate("UNAVAILABLE_HEADERS",lambda a,b:a["request"]["headers"].extend([header(":path","/a"),header(":path","/a")]))
        self.mutate("UNAVAILABLE_HEADERS",lambda a,b:a["response"]["headers"].append(header(":method","GET")))
        self.mutate("UNAVAILABLE_HEADERS",lambda a,b:a["request"]["headers"].extend([header("x","v")]*257))
        def ignored(a,b):
            a["request"]["headers"].extend([header("X-Unknown","OPAQUE-PERSONAL-SECRET"),header("x-unknown","é"),
                                            header(":path","different"),header("X!#$%&'*+.^_~|-"+chr(96),"ignored")])
            b["response"]["headers"].append(header(":status","999"))
        self.mutate("CONDITIONAL_304_REPORTED",ignored)

    def test_accept_vary_cache_exact_comparability(self):
        for name,field in zip(adapter.ACCEPT_NAMES,adapter.ACCEPT_FIELDS):
            for literal in ("a","a b","a"*1024):
                def good(a,b):
                    for entry in (a,b):put(entry["request"]["headers"],name,literal)
                    put(a["response"]["headers"],"Vary",name.title())
                    put(b["response"]["headers"],"Vary"," "+name.upper()+" ")
                obs=self.mutate("CONDITIONAL_304_REPORTED",good)
                self.assertEqual(obs[field],"SINGLE_LITERAL_MATCH")
                self.assertEqual(obs["varyNames"],[name])
            for literal in (""," "," a","a ","é","a"*1025):
                self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:(
                    put(a["request"]["headers"],name,literal),put(b["request"]["headers"],name,literal)))
            self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:put(a["request"]["headers"],name,"a"))
            self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:(
                put(a["request"]["headers"],name,"A"),put(b["request"]["headers"],name,"a")))
        for value in ("*","User-Agent","Accept,accept","accept,","",",accept","accept-encoding, unknown"):
            self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:(
                put(a["response"]["headers"],"vary",value),put(b["response"]["headers"],"vary",value)))
        self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:(
            put(a["response"]["headers"],"vary","accept"),put(b["response"]["headers"],"vary","accept")))
        self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:(
            put(a["request"]["headers"],"accept","a"),put(b["request"]["headers"],"accept","a"),
            put(a["response"]["headers"],"vary","accept")))
        def all_headers(a,b):
            for entry in (a,b):
                for name in adapter.ACCEPT_NAMES:put(entry["request"]["headers"],name,"same")
            put(a["response"]["headers"],"vary"," Accept-Language ,accept,Accept-Encoding,accept-charset ")
            put(b["response"]["headers"],"vary","accept-charset,accept-encoding,Accept,Accept-Language")
        obs=self.mutate("CONDITIONAL_304_REPORTED",all_headers)
        self.assertEqual(obs["varyNames"],sorted(adapter.ACCEPT_NAMES))
        good=("PUBLIC , no-cache,must-revalidate,proxy-revalidate,immutable,max-age=0,s-maxage=315360000,"
              "stale-while-revalidate=2,stale-if-error=3,min-fresh=5")
        self.mutate("CONDITIONAL_304_REPORTED",lambda a,b:(
            put(a["request"]["headers"],"Cache-Control",good),put(b["response"]["headers"],"cache-control"," max-age=1 ")))
        for bad in ("private","no-store","unknown","max-age=01","max-age=315360001","max-age=-1",
                    "max-age=1.0","max-age=\"1\"","max-age =1","max-age= 1","public, PUBLIC","public=1",
                    "public,","",",","no-cache=\"field\"","s-maxage=99999999999999999999999"):
            for who in ("request","response"):
                self.mutate("UNAVAILABLE_REPRESENTATION",lambda a,b:put(b[who]["headers"],"cache-control",bad))

    def test_status_redirect_and_location_exact(self):
        for status in (206,302,307,308,403,429,500):
            self.mutate("UNAVAILABLE_STATUS",lambda a,b:b["response"].__setitem__("status",status))
        self.mutate("UNAVAILABLE_STATUS",lambda a,b:a["response"].__setitem__("status",304))
        self.mutate("UNAVAILABLE_STATUS",lambda a,b:b["response"].__setitem__("status",304),LOWER)
        self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:put(a["response"]["headers"],"Location",""))
        self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:b["response"].__setitem__("redirectURL",ORIGIN+"/a"))
        def lower_location(a,b,value):
            a["response"]["redirectURL"]=value
            put(a["response"]["headers"],"location",value)
        entry=self.selected(LOWER)
        lower_absolute=entry[1]["request"]["url"]
        self.mutate("LOWERCASE_301_REPORTED",lambda a,b:lower_location(a,b,lower_absolute),LOWER)
        for location in ("","//example.com/lower","https://bad.example.com/lower","/a//b","/%61","/a/../b",
                         "/lower?query=1","/lower#fragment","/admin"," /lower","/lower ","/wrong"):
            self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:lower_location(a,b,location),LOWER)
        self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:put(a["response"]["headers"],"location",None),LOWER)
        self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:a["response"].__setitem__("redirectURL","/wrong"),LOWER)
        self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:put(b["response"]["headers"],"location",""),LOWER)
        self.mutate("UNAVAILABLE_REDIRECT",lambda a,b:put(a["response"]["headers"],"location",""),LOWER,lower200=True)

    def test_validator_literal_syntax_and_body(self):
        def set_validators(a,b,etag,date,returned=True):
            put(a["response"]["headers"],"etag",etag)
            put(a["response"]["headers"],"Last-Modified",date)
            put(b["request"]["headers"],"If-None-Match",etag)
            put(b["request"]["headers"],"If-Modified-Since",date)
            put(b["response"]["headers"],"ETAG",etag if returned else None)
            put(b["response"]["headers"],"last-modified",date if returned else None)
        date="Tue, 29 Feb 2000 12:34:56 GMT"
        for etag in ('""','"a,b"','"!"','"'+("x"*126)+'"'):
            obs=self.mutate("CONDITIONAL_304_REPORTED",lambda a,b:set_validators(a,b,etag,date))
            self.assertEqual(obs["repeatLastModified"],"SINGLE_LITERAL_MATCH")
        obs=self.mutate("CONDITIONAL_304_REPORTED",lambda a,b:set_validators(a,b,'""',date,False))
        self.assertEqual(obs["repeatEtag"],"ABSENT")
        self.assertEqual(obs["repeatLastModified"],"ABSENT")
        for etag in ('W/"a"','*','"a","b"',' "a"','"a" ','"a b"','"é"','"a"b"','"'+("x"*127)+'"'):
            self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:set_validators(a,b,etag,date))
        for bad_date in ("Mon, 29 Feb 2000 12:34:56 GMT","Tue, 29 feb 2000 12:34:56 GMT",
                         "Tue, 29 Feb 1900 12:34:56 GMT","Tue, 29 Feb 2000 12:34:60 GMT",
                         "Tue, 29 Feb 2000 24:34:56 GMT","Tue, 29 Feb 2000 12:34:56 UTC",
                         "Tue, 29 Feb 2000 12:34:56 GMT ","Tue, 9 Feb 2000 12:34:56 GMT",
                         "Tuesday, 29-Feb-00 12:34:56 GMT","Tue, 29 Feb 2000 12:34:56 gmt"):
            self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:set_validators(a,b,'"a"',bad_date))
        for name in adapter.CONDITIONAL_NAMES:
            self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(a["request"]["headers"],name,"value"))
            if name in adapter.EXTRA_CONDITIONALS:
                self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["request"]["headers"],name,"value"))
            self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["request"]["headers"],name,"value"),LOWER)
        for name in ("if-none-match","if-modified-since"):
            self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["request"]["headers"],name,None))
        self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["request"]["headers"],"if-none-match",'"different"'))
        self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["response"]["headers"],"etag",'"different"'))
        self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["response"]["headers"],"last-modified",date))
        self.mutate("UNAVAILABLE_VALIDATORS",lambda a,b:put(b["response"]["headers"],"etag",None),repeat200=True)
        for size in (-1,1,0.0,False,"0",None):
            self.mutate("UNAVAILABLE_BODY",lambda a,b:b["response"].__setitem__("bodySize",size))
        for size in (-1,0,1.0,True,"1",None,2147483648):
            self.mutate("UNAVAILABLE_BODY",lambda a,b:b["response"].__setitem__("bodySize",size),repeat200=True)
        for size in (1,2147483647):
            self.mutate("CONDITIONAL_200_REPORTED",lambda a,b:b["response"].__setitem__("bodySize",size),repeat200=True)
        self.mutate("LOWERCASE_301_REPORTED",lambda a,b:b["response"].__setitem__("bodySize",None),LOWER)
        self.mutate("CONDITIONAL_304_REPORTED",lambda a,b:a["response"].__setitem__("bodySize","unused"))

    def test_manifest_strictness_and_cross_family_native_reuse(self):
        bad=[
            b"", b" "+self.manifest, self.manifest+b"\n", self.manifest.replace(b"2",b"2.0",1),
            self.manifest.replace(b'"family"',b'"f\\u0061mily"',1),
            b'{"pairs":[],"schema":"har-http-comparison-pairs-v1"}',
            b'{"schema":"har-http-comparison-pairs-v1","pairs":[]}',
            b'{"schema":"har-http-comparison-pairs-v1","pairs":[],"extra":0}',
            b'{"schema":"har-http-comparison-pairs-v1","schema":"har-http-comparison-pairs-v1","pairs":[]}',
            manifest([("OTHER",1,2)]),manifest([(COND,True,2)]),manifest([(COND,1,False)]),
            manifest([(COND,2,1)]),manifest([(COND,1,1)]),manifest([(COND,0,2)]),
            manifest([(COND,1,99)]),manifest([(COND,1,2),(COND,1,2)]),
            manifest([(COND,1,2),(COND,2,3)]),
        ]
        for raw in bad:
            with self.assertRaises(adapter.Problem):adapter.normalize(self.raw,raw,ORIGIN)
        with self.assertRaisesRegex(adapter.Problem,"HAR_HTTP_COMPARISON_FILE_LIMIT"):
            adapter.normalize(self.raw,b" "*8193,ORIGIN)
        conditional=self.selected(COND,repeat200=True)
        lower=self.selected(LOWER,lower200=True)
        upper=ORIGIN+"/Upper"
        conditional[0]["request"]["url"]=upper
        conditional[1]["request"]["url"]=upper
        lower[1]["request"]["url"]=ORIGIN+"/upper"
        lower[1]["startedDateTime"]="2026-12-31T00:00:00.000Z"
        conditional[0]["startedDateTime"]="2026-12-30T23:59:59.900Z"
        conditional[1]["startedDateTime"]="2026-12-31T00:00:00.001Z"
        entries=[conditional[0],conditional[1],lower[1]]
        proof=json.loads(adapter.normalize(serialize(native(entries)),manifest([(LOWER,1,3),(COND,1,2)]),ORIGIN))
        self.assertEqual([p["outcome"] for p in proof["pairs"]],["LOWERCASE_BOTH_200_REPORTED","CONDITIONAL_200_REPORTED"])
        self.assertEqual(proof["pairs"][0]["observation"]["firstUrlSha256"],proof["pairs"][1]["observation"]["firstUrlSha256"])
        # Actual conditional repeat200 has validators, forcing lower reuse unavailable.
        lower[1]["startedDateTime"]="2026-12-31T00:00:00.002Z"
        entries=[conditional[0],conditional[1],lower[1]]
        proof=json.loads(adapter.normalize(serialize(native(entries)),manifest([(LOWER,2,3),(COND,1,2)]),ORIGIN))
        self.assertEqual([p["outcome"] for p in proof["pairs"]],["UNAVAILABLE_VALIDATORS","CONDITIONAL_200_REPORTED"])

    def test_maximum_valid_50_pairs_four_digit_ordinals_and_projection(self):
        entries=[{} for _ in range(1900)]
        pairs=[]
        for i in range(25):
            for family in (COND,LOWER):
                selected=self.selected(family,repeat200=(family==COND and i%2==1),lower200=(family==LOWER and i%2==1))
                if family==COND:
                    selected[0]["request"]["url"]=selected[1]["request"]["url"]=ORIGIN+"/cond-"+str(i)
                else:
                    selected[0]["request"]["url"]=ORIGIN+"/Upper-"+str(i)
                    selected[1]["request"]["url"]=ORIGIN+"/upper-"+str(i)
                    if selected[0]["response"]["status"]==301:
                        loc="/upper-"+str(i)
                        selected[0]["response"]["redirectURL"]=loc
                        put(selected[0]["response"]["headers"],"location",loc)
                for entry in selected:
                    for name in adapter.ACCEPT_NAMES:put(entry["request"]["headers"],name,"same")
                    put(entry["response"]["headers"],"vary",",".join(adapter.ACCEPT_NAMES))
                first=len(entries)+1
                entries.extend(selected)
                pairs.append((family,first,first+1))
        self.assertEqual(len(entries),2000)
        dec=manifest(pairs);root=native(entries);masked=adapter.normalize(serialize(root),dec,ORIGIN)
        proof=json.loads(masked)
        self.assertEqual(proof["counts"]["retainedPairCount"],50)
        self.assertEqual(proof["counts"]["unavailablePairCount"],0)
        self.assertEqual(proof["counts"]["conditionalPairCount"],25)
        self.assertEqual(proof["counts"]["lowercasePairCount"],25)
        self.assertLess(len(masked),48000)
        self.assertLess(adapter.lexical_count(proof),2600)
        self.assertLessEqual(len(dec),4226)
        print(f"V081 maximum synthetic mask: nativeEntries={len(entries)} pairs={len(pairs)} maskBytes={len(masked)} tokens={adapter.lexical_count(proof)} manifestBytes={len(dec)}")
        self.assertEqual(manifest([(p["family"],p["firstNativeOrdinal"],p["secondNativeOrdinal"]) for p in proof["pairs"]]),dec)
        with self.assertRaises(adapter.Problem):
            adapter.normalize(serialize(root),manifest([(COND,1+2*i,2+2*i) for i in range(26)]),ORIGIN)
        with self.assertRaises(adapter.Problem):
            adapter.normalize(serialize(root),manifest(pairs+[(LOWER,1,2)]),ORIGIN)
        root["log"]["entries"].append({})
        with self.assertRaises(adapter.Problem):adapter.normalize(serialize(root),dec,ORIGIN)

    def test_global_bounded_json_and_ignored_unsafe_fields(self):
        for raw in (
            b"",b"\xff",b"\xef\xbb\xbf"+self.raw,self.raw.rstrip()[:-1],
            b'{"log":{"version":"1.2","version":"1.2"}}',
            self.raw.rstrip()[:-1]+b',"ignored":"\\ud800"}',
            self.raw.rstrip()[:-1]+b',"ignored":NaN}',self.raw.rstrip()[:-1]+b',"ignored":Infinity}',
            self.raw.rstrip()[:-1]+b',"ignored":'+b'9'*129+b'}',
            self.raw.rstrip()[:-1]+b',"ignored":'+b'['*64+b'null'+b']'*64+b'}',
            self.raw.rstrip()[:-1]+b',"'+b'x'*257+b'":1}',
            self.raw.rstrip()[:-1]+b',"ignored":['+b'null,'*500000+b'null]}',
        ):
            with self.assertRaises(adapter.Problem):adapter.normalize(raw,self.manifest,ORIGIN)
        with self.assertRaisesRegex(adapter.Problem,"HAR_HTTP_COMPARISON_FILE_LIMIT"):
            adapter.normalize(b" "*(adapter.MAX_NATIVE+1),self.manifest,ORIGIN)
        for log in (
            {},{"version":"1.3","creator":{"name":"WebInspector","version":"537.36"},"entries":[{},{}]},
            {"version":"1.2","creator":{"name":"Other","version":"537.36"},"entries":[{},{}]},
            {"version":"1.2","creator":{"name":"WebInspector","version":537.36},"entries":[{},{}]},
            native([{}])["log"],native([{},None])["log"],
        ):
            with self.assertRaises(adapter.Problem):adapter.normalize(serialize({"log":log}),manifest([(COND,1,2)]),ORIGIN)
        selected=self.selected()
        sentinel="SYNTHETIC_IGNORED_SECRET"
        selected[0]["serverIPAddress"]=sentinel
        selected[0]["request"]["headers"].append(header("X-Ignored",sentinel))
        selected[1]["response"]["content"]={"text":sentinel}
        selected[1]["response"]["headers"].append(header("X-Ignored",sentinel))
        root=native(selected);root["ignored"]={"title":sentinel,"value":[123,1.5]}
        output=adapter.normalize(serialize(root),manifest([(COND,1,2)]),ORIGIN)
        self.assertNotIn(sentinel.encode(),output)
        self.assertNotIn(ORIGIN.encode(),output)
        self.assertEqual(json.loads(output)["pairs"][0]["outcome"],"CONDITIONAL_304_REPORTED")
        selected[0]["request"]["method"]="POST"
        output=adapter.normalize(serialize(root),manifest([(COND,1,2)]),ORIGIN)
        pair=json.loads(output)["pairs"][0]
        self.assertIsNone(pair["observation"])
        self.assertEqual(pair["outcome"],"UNAVAILABLE_ENTRY")
        self.assertNotIn(b"firstUrlSha256",output)
        self.assertNotIn(sentinel.encode(),output)

    def test_first_failure_precedence_and_exact_caps(self):
        def chain(*mutations):
            return lambda a,b:[mut(a,b) for mut in mutations]
        scope=lambda a,b:a["request"].__setitem__("url",ORIGIN+"/unsafe%20path")
        time=lambda a,b:b.__setitem__("startedDateTime","invalid")
        headers=lambda a,b:a["request"]["headers"].append(header("Cookie",""))
        representation=lambda a,b:put(a["request"]["headers"],"accept","mismatch")
        status=lambda a,b:b["response"].__setitem__("status",500)
        redirect=lambda a,b:put(a["response"]["headers"],"location","")
        validators=lambda a,b:put(b["request"]["headers"],"if-none-match",None)
        body=lambda a,b:b["response"].__setitem__("bodySize",False)
        cases=[("UNAVAILABLE_SCOPE",scope,time),("UNAVAILABLE_TIME",time,headers),
               ("UNAVAILABLE_HEADERS",headers,representation),("UNAVAILABLE_REPRESENTATION",representation,status),
               ("UNAVAILABLE_STATUS",status,redirect),("UNAVAILABLE_REDIRECT",redirect,validators),
               ("UNAVAILABLE_VALIDATORS",validators,body)]
        for expected,first,second in cases:self.mutate(expected,chain(second,first))
        def exact_headers(a,b):
            a["request"]["headers"]=[header("X"*128,"é"*4096)]+[header("unknown","v")]*255
        self.mutate("CONDITIONAL_304_REPORTED",exact_headers)
        padded=self.raw+b" "*(adapter.MAX_NATIVE-len(self.raw))
        result=json.loads(adapter.normalize(padded,self.manifest,ORIGIN))
        self.assertEqual(result["nativeFileBytes"],adapter.MAX_NATIVE)
        self.assertEqual(result["nativeFileSha256"],adapter.digest(padded))

    def test_native_lexical_exact_bounds(self):
        self.assertEqual(adapter.native_tree(serialize({"é"*128:"v"})),{"é"*128:"v"})
        with self.assertRaises(adapter.Problem):adapter.native_tree(serialize({"é"*128+"x":"v"}))
        self.assertEqual(adapter.native_tree(b'{"x":'+b'9'*128+b'}')["x"],int("9"*128))
        with self.assertRaises(adapter.Problem):adapter.native_tree(b'{"x":'+b'9'*129+b'}')
        self.assertEqual(adapter.native_tree(b'{"x":"\\ud83d\\ude00"}')["x"],"\U0001f600")
        with self.assertRaises(adapter.Problem):adapter.native_tree(b'{"x":"\\ud800"}')
        with self.assertRaises(adapter.Problem):adapter.native_tree(b'{"x":null,"\\u0078":false}')
        adapter.native_tree(b'{"x":'+b'['*63+b'0'+b']'*63+b'}')
        with self.assertRaises(adapter.Problem):adapter.native_tree(b'{"x":'+b'['*64+b'0'+b']'*64+b'}')
        self.assertEqual(len(adapter.native_tree(b'{"x":['+b'null,'*499994+b'null]}')["x"]),499995)
        with self.assertRaises(adapter.Problem):
            adapter.native_tree(b'{"x":['+b'null,'*499995+b'null]}')

    def test_cli_real_file_safety_and_golden(self):
        with tempfile.TemporaryDirectory() as temporary:
            directory=Path(temporary)
            source=directory/"opaque-native-secret.har"
            decl=directory/"opaque-pairs-secret.json"
            target=directory/"masked.json"
            source.write_bytes(self.raw);decl.write_bytes(self.manifest)
            def run(inp=source,pairs=decl,out=target,overwrite=False):
                args=[sys.executable,str(CLI),"--input",str(inp),"--pairs-manifest",str(pairs),
                      "--output",str(out),"--project-origin",ORIGIN]
                if overwrite:args.append("--overwrite")
                return subprocess.run(args,capture_output=True,timeout=15,check=False)
            def rejected(result):
                self.assertEqual(result.returncode,2)
                self.assertEqual(result.stdout,b"")
                self.assertRegex(result.stderr,rb"^(INVALID_HAR_HTTP_COMPARISON_(FORMAT|SCOPE|REPORT)|HAR_HTTP_COMPARISON_FILE_LIMIT)\n$")
                self.assertNotIn(b"opaque",result.stderr)
            result=run()
            self.assertEqual((result.returncode,result.stdout,result.stderr),(0,b"",b""))
            expected=fixture(BASE,".masked.json")
            self.assertEqual(target.read_bytes(),expected)
            if os.name=="posix":self.assertEqual(stat.S_IMODE(target.stat().st_mode),0o600)
            rejected(run())
            target.write_bytes(b"old")
            if os.name=="posix":target.chmod(0o644)
            result=run(overwrite=True)
            self.assertEqual((result.returncode,result.stdout,result.stderr),(0,b"",b""))
            self.assertEqual(target.read_bytes(),expected)
            if os.name=="posix":self.assertEqual(stat.S_IMODE(target.stat().st_mode),0o600)
            for alias in (source,decl):
                rejected(run(out=alias,overwrite=True))
            if os.name=="posix":
                for original in (source,decl):
                    link=directory/("hard-"+original.name)
                    os.link(original,link)
                    rejected(run(out=link,overwrite=True))
                    sym=directory/("sym-"+original.name)
                    sym.symlink_to(original)
                    rejected(run(out=sym,overwrite=True))
                rejected(run(inp=directory/("sym-"+source.name),out=directory/"out1"))
                rejected(run(pairs=directory/("sym-"+decl.name),out=directory/"out2"))
                fifo=directory/"fifo"
                os.mkfifo(fifo)
                rejected(run(inp=fifo,out=directory/"out3"))
                rejected(run(pairs=fifo,out=directory/"out4"))
                rejected(run(out=fifo,overwrite=True))
            rejected(run(out=directory,overwrite=True))
            rejected(run(inp=directory,out=directory/"out5"))
            invalid=directory/"opaque-invalid-secret"
            invalid.write_bytes(b'{"ignored":"secret",}')
            no_output=directory/"no-output"
            rejected(run(inp=invalid,out=no_output))
            self.assertFalse(no_output.exists())
            self.assertEqual(source.read_bytes(),self.raw)
            self.assertEqual(decl.read_bytes(),self.manifest)
            # Simulate destination inode changing after the lexical preflight.
            real_open=os.open
            def race(path,flags,mode=0o777):
                return real_open(source,flags,mode)
            with patch.object(adapter.os,"open",race):
                with self.assertRaises(adapter.Problem):
                    adapter.write_distinct(target,getattr(os,"O_NOFOLLOW",0),True,{adapter.identity(source.stat())},b"would-truncate")
            self.assertEqual(source.read_bytes(),self.raw)
            self.assertEqual(target.read_bytes(),expected)

if __name__=="__main__":
    unittest.main()
