#!/usr/bin/env python3
"""V082 synthetic HAR freshness test helper, never an owner/production normalizer.

Only the three known sealed repository fixtures may enter this helper. The CLI
writes a derived MASKED file to a new explicit path; it does not write or
modify native files, manifests, repository fixtures, or application data.
"""
import argparse
import copy
import datetime as dt
import hashlib
import json
import os
from pathlib import Path
import re
import sys
from decimal import Decimal
from normalize_saved_har_http_comparison import normalize, read_regular, write_distinct

FIXTURE_ROOT=Path(__file__).resolve().parents[1]/"adops-api/src/test/resources/har/devtools-ea72e560"
PREFIX="synthetic-http-comparison-"
ORIGIN="https://example.com"
# (infix, native bytes, native SHA256, manifest bytes, manifest SHA256,
#  sealed masked bytes, sealed masked SHA256). No arbitrary input paths.
SEALED={
    "primary":("",7925,"383eca8a2ac689a047f7fd7b948e35f9f2b2a839e48cc0905ae81f59385d6ceb",
        206,"383652b3b01eab256130407a0ff769bff2d2b3ed13fa8fbffd37269c1c8f996c",
        2403,"f80f3205a205687c17cda97dbb35beecc7b30880a425ed8e6cb2f9a3399c7151"),
    "extended":("extended-",32182,"50ee00aaadfeefdbe29cdc64062292ec8af649ba151487bfd6cc6acb39639a93",
        835,"97d6880329bc1f24971d41dc0416d77e51710e0d6b610b062b1be0b9d2b5c992",
        4779,"891185f96bddbd98ba9d4cdc8ee27ad852314b21555bd8678fa84ce36487d745"),
    "dense":("dense-",210756,"3b404e227e9fec43797d9a6daaddc945679526aaab3ab391b36b950decff6dce",
        4020,"a1f3b65eebca5763d0b69ac49713ad4533c7b5c2dbfef71b3bb151cc083e308c",
        46408,"737cd87bfcf279dff28c267e73696ed083064b08bf7789013a18869daf43e1c5")
}
MAX_SHIFT_MS=253402300799999  # epoch to 9999-12-31T23:59:59.999Z
NATIVE_TIME=re.compile(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z",re.ASCII)
MASK_TIME=re.compile(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}000Z",re.ASCII)
NATIVE_FIELD=re.compile(br'("startedDateTime": ")([0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}Z)(")')
SHIFT_TEXT=re.compile(r"(?:0|-?[1-9][0-9]{0,14})",re.ASCII)

class FixtureError(ValueError):
    def __init__(self):
        super().__init__("INVALID_SYNTHETIC_HAR_HTTP_COMPARISON_FIXTURE")

def sha(raw):
    return hashlib.sha256(raw).hexdigest()

def validate_shift(shift_ms):
    if type(shift_ms) is not int or abs(shift_ms)>MAX_SHIFT_MS:
        raise FixtureError()

def shift_time(value,shift_ms,masked=False):
    validate_shift(shift_ms)
    pattern=MASK_TIME if masked else NATIVE_TIME
    precision="microseconds" if masked else "milliseconds"
    if not isinstance(value,str) or not pattern.fullmatch(value):
        raise FixtureError()
    try:
        original=dt.datetime.fromisoformat(value[:-1]+"+00:00")
        if original.year<1970 or original.isoformat(timespec=precision).replace("+00:00","Z")!=value:
            raise FixtureError()
        moved=original+dt.timedelta(milliseconds=shift_ms)
        if moved.year<1970:
            raise FixtureError()
        text=moved.isoformat(timespec=precision).replace("+00:00","Z")
        if not pattern.fullmatch(text):
            raise FixtureError()
        return text
    except (ValueError,OverflowError):
        raise FixtureError() from None

def sealed(name,raw,manifest):
    if name not in SEALED or type(raw) is not bytes or type(manifest) is not bytes:
        raise FixtureError()
    _,native_bytes,native_sha,manifest_bytes,manifest_sha,_,_=SEALED[name]
    if (len(raw),sha(raw),len(manifest),sha(manifest))!=(native_bytes,native_sha,manifest_bytes,manifest_sha):
        raise FixtureError()

def shift_native(name,raw,manifest,shift_ms):
    """Shift the exact sealed native fixture, byte-for-byte except start times."""
    validate_shift(shift_ms)
    sealed(name,raw,manifest)
    original=json.loads(raw,parse_float=Decimal)
    expected=copy.deepcopy(original)
    nodes=original["log"]["pages"]+original["log"]["entries"]
    expected_nodes=expected["log"]["pages"]+expected["log"]["entries"]
    originals=[node["startedDateTime"] for node in nodes]
    moved=[shift_time(value,shift_ms) for value in originals]
    matches=list(NATIVE_FIELD.finditer(raw))
    if [m.group(2).decode("ascii") for m in matches]!=originals:
        raise FixtureError()
    for node,value in zip(expected_nodes,moved):
        node["startedDateTime"]=value
    # Change only the 24-character timestamp strings. Preserve whitespace,
    # decimal lexemes, key order, all header values (especially Last-Modified),
    # transport metadata, and the original manifest byte-for-byte.
    iterator=iter(moved)
    shifted=NATIVE_FIELD.sub(lambda m:m.group(1)+next(iterator).encode("ascii")+m.group(3),raw)
    if len(shifted)!=len(raw) or json.loads(shifted,parse_float=Decimal)!=expected:
        raise FixtureError()
    original_iter=iter(originals)
    inverse=NATIVE_FIELD.sub(lambda m:m.group(1)+next(original_iter).encode("ascii")+m.group(3),shifted)
    if inverse!=raw:
        raise FixtureError()
    return shifted

def derive_bytes(name,raw,manifest,shift_ms):
    """Return (synthetic moved HAR, unchanged manifest, actual V081 mask).
    Reject any native or manifest input not exactly one of the allowlisted
    sealed fixture byte pairs, including previously shifted derivatives.
    """
    shifted=shift_native(name,raw,manifest,shift_ms)
    original=normalize(raw,manifest,ORIGIN)
    _,_,_,_,_,masked_bytes,masked_sha=SEALED[name]
    if (len(original),sha(original))!=(masked_bytes,masked_sha):
        raise FixtureError()
    derived=normalize(shifted,manifest,ORIGIN)
    # Independent mask equality: source-byte digest and the exposed native
    # start times are the ONLY fields allowed to change.
    expected=json.loads(original)
    expected["nativeFileSha256"]=sha(shifted)
    expected["nativeFileBytes"]=len(shifted)
    for pair in expected["pairs"]:
        observation=pair["observation"]
        if observation is not None:
            for field in ("firstStartedAt","secondStartedAt"):
                observation[field]=shift_time(observation[field],shift_ms,masked=True)
    if json.dumps(expected,ensure_ascii=True,separators=(",",":")).encode("ascii")!=derived:
        raise FixtureError()
    return shifted,manifest,derived

def fixture_paths(name):
    if name not in SEALED:
        raise FixtureError()
    infix=SEALED[name][0]
    return (FIXTURE_ROOT/(PREFIX+infix+"writer-output.har.json"),
            FIXTURE_ROOT/(PREFIX+infix+"pairs.json"))

def read_fixture(name):
    native_path,manifest_path=fixture_paths(name)
    flags=getattr(os,"O_NOFOLLOW",0)|getattr(os,"O_NONBLOCK",0)
    _,native_bytes,_,manifest_bytes,_,_,_=SEALED[name]
    raw,_=read_regular(native_path,flags,native_bytes)
    manifest,_=read_regular(manifest_path,flags,manifest_bytes)
    sealed(name,raw,manifest)
    return raw,manifest

def derive_fixture(name,shift_ms):
    """Load a fixed repository fixture, then derive exact masked test bytes."""
    raw,manifest=read_fixture(name)
    return derive_bytes(name,raw,manifest,shift_ms)

class ArgParser(argparse.ArgumentParser):
    def error(self,message):
        raise FixtureError()

def main(argv=None):
    try:
        p=ArgParser(description="Derive an explicit timestamp-shifted MASK from a sealed synthetic HAR fixture (test only)")
        p.add_argument("--fixture",required=True,choices=tuple(SEALED))
        p.add_argument("--shift-ms",required=True,help="signed canonical decimal integer milliseconds; caller supplies test clock")
        p.add_argument("--output",required=True,help="new distinct masked output file only, exclusive create")
        a=p.parse_args(argv)
        if not SHIFT_TEXT.fullmatch(a.shift_ms):
            raise FixtureError()
        shifted,manifest,masked=derive_fixture(a.fixture,int(a.shift_ms))
        flags=getattr(os,"O_NOFOLLOW",0)|getattr(os,"O_NONBLOCK",0)
        # Exclusive output creation (no overwrite option), no symlinks/hardlink aliases.
        write_distinct(a.output,flags,False,set(),masked)
        return 0
    except (OSError,ValueError,TypeError,KeyError,OverflowError,UnicodeError,RecursionError,MemoryError):
        print("INVALID_SYNTHETIC_HAR_HTTP_COMPARISON_FIXTURE",file=sys.stderr)
        return 2

if __name__=="__main__":
    raise SystemExit(main())
