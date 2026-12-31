#!/usr/bin/env python3
"""Offline, owner-held DevTools HAR 1.2 HTTP comparison masker. No network or capture."""
import argparse
import datetime as dt
import hashlib
import json
import os
import re
import stat
from decimal import Decimal, DecimalException

MAX_NATIVE=8_388_608
MAX_FILE=65_536
PRIVATE_SUFFIXES=(".home",".corp",".localdomain",".intranet",".private",".home.arpa",".localhost",".local",".internal",".lan",".test",".invalid",".example",".onion",".arpa")
DENIED_SEGMENTS=frozenset("admin administrator account accounts login signin sign-in logout checkout cart payment billing profile auth oauth api private internal dashboard user users reset token password".split())
class Problem(ValueError):
    def __init__(self,code="INVALID_HAR_HTTP_COMPARISON_REPORT",ordinal=None):
        self.code=code;self.ordinal=ordinal
        super().__init__(code)
    def __str__(self):
        return self.code+("" if self.ordinal is None else f" ordinal={self.ordinal}")

def reject(code="INVALID_HAR_HTTP_COMPARISON_REPORT"):
    raise Problem(code)
def digest(b):
    return hashlib.sha256(b if isinstance(b,bytes) else b.encode("utf-8")).hexdigest()
def pairs(values):
    out={}
    for k,v in values:
        if k in out:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        out[k]=v
    return out
def object_(v):
    if type(v) is not dict:reject()
    return v
def required(n,k):
    if k not in n:reject()
    return n[k]
def arr(v,maxlen):
    if type(v) is not list or len(v)>maxlen:reject()
    return v

def scalar(v,maxlen):
    if type(v) is not str:reject()
    try:
        if len(v.encode("utf-8","strict"))>maxlen:reject()
    except UnicodeError:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    return v
# Bounded lexical pass before full native json.loads; no interpretation of ignored strings.
LEX=re.compile(r'[\t\n\r ]+|"(?:[^"\\\x00-\x1f]|\\(?:["\\/bfnrt]|u[0-9A-Fa-f]{4}))*"|(?:-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)|true|false|null|[{}\[\],:]')
def lexical_check(text):
    p=depth=tokens=0
    while p<len(text):
        m=LEX.match(text,p)
        if not m:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        v=m.group();p=m.end()
        if v[0] in "\t\n\r " or v in ",:":continue
        tokens+=1
        if tokens>500000:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        if v in ("{","["):
            depth+=1
            if depth>64:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        elif v in ("}","]"):
            depth-=1
            if depth<0:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        elif v[0] in "-0123456789" and len(v)>128:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        elif v.startswith('"'):
            # Validate bounded key UTF-8 before parsing whole tree; values bounded by native bytes.
            at=p
            while at<len(text) and text[at] in "\t\n\r ":at+=1
            if at<len(text) and text[at]==":":
                if len(v)>1538:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
                key=json.loads(v)
                if len(key.encode("utf-8","strict"))>256:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    if depth:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
def native_tree(raw):
    if type(raw) is not bytes or not raw:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    if len(raw)>MAX_NATIVE:reject("HAR_HTTP_COMPARISON_FILE_LIMIT")
    try:
        text=raw.decode("utf-8","strict")
        if text.startswith("\ufeff"):reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        lexical_check(text)
        tree=json.loads(text,object_pairs_hook=pairs,parse_float=Decimal,parse_constant=lambda _:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT"))
        stack=[tree]
        while stack:
            value=stack.pop()
            if type(value) is dict:
                for k,v in value.items():scalar(k,256);stack.append(v)
            elif type(value) is list:stack.extend(value)
            elif type(value) is str:scalar(value,MAX_NATIVE)
            elif type(value) is Decimal and not value.is_finite():reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        return object_(tree)
    except Problem:raise
    except (ValueError,UnicodeError,OverflowError,RecursionError,DecimalException,MemoryError):reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
def host_ok(host,maxlen=239):
    if type(host) is not str or not 1<=len(host)<=maxlen or host!=host.lower() or "." not in host or host=="home.arpa" or any(host.endswith(s) for s in PRIVATE_SUFFIXES):return False
    labels=host.split(".")
    for label in labels:
        if not re.fullmatch(r"[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?",label,re.ASCII) or re.fullmatch(r"0x[0-9a-f]+",label):return False
        if label.startswith("xn--"):
            try:
                if label.encode("ascii").decode("idna").encode("idna").decode("ascii").lower()!=label:return False
            except UnicodeError:return False
    return bool(re.fullmatch(r"[a-z]{2,63}",labels[-1],re.ASCII) or labels[-1].startswith("xn--"))
def canonical_origin(origin):
    if type(origin) is not str or not origin.startswith("https://") or not host_ok(origin[8:]):reject("INVALID_HAR_HTTP_COMPARISON_SCOPE")
    return origin


MAX_MANIFEST=8192
FAMILIES=("CONDITIONAL_GET","LOWERCASE_REDIRECT")
ACCEPT_NAMES=("accept","accept-language","accept-encoding","accept-charset")
ACCEPT_FIELDS=("accept","acceptLanguage","acceptEncoding","acceptCharset")
CREDENTIALS=frozenset(("authorization","proxy-authorization","cookie","set-cookie"))
CONDITIONAL_NAMES=frozenset(("if-none-match","if-modified-since","if-match","if-unmodified-since","if-range","range"))
EXTRA_CONDITIONALS=CONDITIONAL_NAMES-{"if-none-match","if-modified-since"}
CONSUMED=CREDENTIALS|CONDITIONAL_NAMES|frozenset(("cache-control","vary","location","etag","last-modified",*ACCEPT_NAMES))
REQUEST_PSEUDO=frozenset((":authority",":method",":path",":scheme"))
RESPONSE_PSEUDO=frozenset((":status",))
CACHE_BARE=frozenset(("public","no-cache","must-revalidate","proxy-revalidate","immutable"))
CACHE_NUMBER=frozenset(("max-age","s-maxage","stale-while-revalidate","stale-if-error","min-fresh"))
OUTCOME_COUNTS={
    "CONDITIONAL_304_REPORTED":"conditional304Count",
    "CONDITIONAL_200_REPORTED":"conditional200Count",
    "LOWERCASE_301_REPORTED":"lowercase301Count",
    "LOWERCASE_BOTH_200_REPORTED":"lowercaseBoth200Count",
}
HTTP_TOKEN=re.compile(r"[!#$%&'*+.^_`|~0-9A-Za-z-]{1,128}",re.ASCII)
SAFE_PATH=re.compile(r"/(?:[A-Za-z0-9._~-]+(?:/[A-Za-z0-9._~-]+)*/?)?",re.ASCII)
NATIVE_TIME=re.compile(r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}Z",re.ASCII)
ETAG=re.compile(r'"[\x21\x23-\x7e]{0,126}"',re.ASCII)
IMF_DATE=re.compile(r"(Mon|Tue|Wed|Thu|Fri|Sat|Sun), ([0-9]{2}) (Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec) ([0-9]{4}) ([0-9]{2}):([0-9]{2}):([0-9]{2}) GMT",re.ASCII)
WEEKDAYS=("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
MONTHS=("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
ASCII_LOWER=str.maketrans("ABCDEFGHIJKLMNOPQRSTUVWXYZ","abcdefghijklmnopqrstuvwxyz")

def canonical_json(value):
    return json.dumps(value,ensure_ascii=True,separators=(",",":"),sort_keys=False,allow_nan=False).encode("ascii")

def manifest_pairs(raw,native_count):
    if type(raw) is not bytes or not raw:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    if len(raw)>MAX_MANIFEST:reject("HAR_HTTP_COMPARISON_FILE_LIMIT")
    root=native_tree(raw)
    if list(root)!=["schema","pairs"] or root["schema"]!="har-http-comparison-pairs-v1":
        reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    items=root["pairs"]
    if type(items) is not list or not 1<=len(items)<=50:
        reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    used={family:set() for family in FAMILIES}
    counts={family:0 for family in FAMILIES}
    for item in items:
        if type(item) is not dict or list(item)!=["family","firstNativeOrdinal","secondNativeOrdinal"]:
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        family=item["family"]; first=item["firstNativeOrdinal"]; second=item["secondNativeOrdinal"]
        if (type(family) is not str or family not in FAMILIES
            or type(first) is not int or type(second) is not int
            or not 1<=first<second<=native_count):
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        if first in used[family] or second in used[family] or counts[family]>=25:
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        used[family].update((first,second));counts[family]+=1
    # Re-encode only after exact type/shape validation.
    if canonical_json(root)!=raw:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    return items

def url_path(value,origin):
    """Return exact lexical path, not a decoded or normalized URL."""
    if type(value) is not str or not value.isascii() or len(value)>2048 or not value.startswith(origin+"/"):
        return None
    path=value[len(origin):]
    if not SAFE_PATH.fullmatch(path):
        return None
    if any(segment in (".","..") or segment.lower() in DENIED_SEGMENTS for segment in path.split("/")):
        return None
    return path

def timestamp(value):
    if type(value) is not str or not NATIVE_TIME.fullmatch(value):
        return None
    try:
        at=dt.datetime.fromisoformat(value[:-1]+"+00:00")
        return at if at.year>=1970 else None
    except (ValueError,OverflowError):
        return None

def fixed6(at):
    return at.isoformat(timespec="microseconds").replace("+00:00","Z")

def entry_fields(entry):
    request=entry.get("request");response=entry.get("response")
    if type(request) is not dict or type(response) is not dict:return None
    request_size=request.get("bodySize");status=response.get("status");redirect=response.get("redirectURL")
    if (request.get("method")!="GET" or type(request_size) is not int or request_size!=0 or "postData" in request
        or type(status) is not int or not 100<=status<=599
        or type(redirect) is not str or len(redirect.encode("utf-8"))>2048
        or "_error" not in response or response["_error"] is not None
        or response.get("_fetchedViaServiceWorker") is not False or "_fromCache" in entry
        or type(request.get("cookies")) is not list or request["cookies"]
        or type(response.get("cookies")) is not list or response["cookies"]):
        return None
    return request,response

def header_fields(value,pseudo_names):
    if type(value) is not list or len(value)>256:return None
    seen={};pseudo_seen=set()
    for item in value:
        if type(item) is not dict or set(item)!={"name","value"}:return None
        name=item["name"];literal=item["value"]
        if (type(name) is not str or type(literal) is not str
            or len(literal.encode("utf-8"))>8192
            or any(ord(char)<32 or 127<=ord(char)<=159 for char in literal)):
            return None
        if name in pseudo_names:
            if name in pseudo_seen:return None
            pseudo_seen.add(name)
            continue
        if not HTTP_TOKEN.fullmatch(name):return None
        name=name.lower()
        if name in CREDENTIALS:return None
        if name in CONSUMED:
            if name in seen:return None
            seen[name]=literal
    return seen

def vary_names(headers):
    if "vary" not in headers:return ()
    value=headers["vary"]
    # The header shape has already rejected tabs, CR/LF and controls.
    if not value.isascii():return None
    names=[]
    for token in value.split(","):
        name=token.strip(" ").lower()
        if name not in ACCEPT_NAMES or name in names:return None
        names.append(name)
    return tuple(sorted(names)) if names else None

def cache_allowed(headers):
    if "cache-control" not in headers:return True
    value=headers["cache-control"]
    if not value.isascii():return False
    seen=set()
    for directive in value.split(","):
        directive=directive.strip(" ")
        if "=" in directive:
            name,number=directive.split("=",1)
            name=name.lower()
            if (name not in CACHE_NUMBER or not re.fullmatch(r"0|[1-9][0-9]{0,8}",number,re.ASCII)
                or int(number)>315360000):
                return False
        else:
            name=directive.lower()
            if name not in CACHE_BARE:return False
        if name in seen:return False
        seen.add(name)
    return bool(seen)

def representation(first_request,first_response,second_request,second_response):
    states={}
    for name,field in zip(ACCEPT_NAMES,ACCEPT_FIELDS):
        first=first_request.get(name);second=second_request.get(name)
        if first is None and second is None:
            states[field]="BOTH_ABSENT"
        elif (first is not None and second is not None and first==second
              and re.fullmatch(r"[ -~]{1,1024}",first,re.ASCII)
              and not first.startswith(" ") and not first.endswith(" ")):
            states[field]="SINGLE_LITERAL_MATCH"
        else:return None
    first_vary=vary_names(first_response);second_vary=vary_names(second_response)
    if first_vary is None or second_vary is None or first_vary!=second_vary:return None
    if any(states[ACCEPT_FIELDS[ACCEPT_NAMES.index(name)]]!="SINGLE_LITERAL_MATCH" for name in first_vary):
        return None
    if not all(cache_allowed(headers) for headers in (first_request,first_response,second_request,second_response)):
        return None
    return {**states,"varyNames":list(first_vary)}

def strong_etag(value):
    return type(value) is str and ETAG.fullmatch(value) is not None

def imf_fixdate(value):
    if type(value) is not str:return False
    match=IMF_DATE.fullmatch(value)
    if match is None:return False
    weekday,day,month,year,hour,minute,second=match.groups()
    try:
        date=dt.datetime(int(year),MONTHS.index(month)+1,int(day),int(hour),int(minute),int(second),tzinfo=dt.timezone.utc)
        return date.year>=1970 and WEEKDAYS[date.weekday()]==weekday
    except (ValueError,OverflowError):
        return False

def validators(first_request,first_response,second_request,second_response,status):
    if CONDITIONAL_NAMES.intersection(first_request) or EXTRA_CONDITIONALS.intersection(second_request):
        return None
    first_etag=first_response.get("etag");first_date=first_response.get("last-modified")
    if not strong_etag(first_etag) or not imf_fixdate(first_date):
        return None
    if (not strong_etag(second_request.get("if-none-match"))
        or not imf_fixdate(second_request.get("if-modified-since"))
        or second_request["if-none-match"]!=first_etag or second_request["if-modified-since"]!=first_date):
        return None
    states={"baselineEtag":"SINGLE_VALID_STRONG","baselineLastModified":"SINGLE_VALID_IMF_FIXDATE",
            "repeatIfNoneMatch":"SINGLE_LITERAL_MATCH","repeatIfModifiedSince":"SINGLE_LITERAL_MATCH"}
    for name,field,literal,valid in (("etag","repeatEtag",first_etag,strong_etag),
                                     ("last-modified","repeatLastModified",first_date,imf_fixdate)):
        if name not in second_response:
            if status==200:return None
            states[field]="ABSENT"
        elif valid(second_response[name]) and second_response[name]==literal:
            states[field]="SINGLE_LITERAL_MATCH"
        else:return None
    return states

def absent_redirect(response,headers):
    return response["redirectURL"]=="" and "location" not in headers

def classify(first_entry,second_entry,family,origin):
    """One explicit native pair. First failing stage has precedence; no raw details."""
    first=entry_fields(first_entry);second=entry_fields(second_entry)
    if first is None or second is None:return "UNAVAILABLE_ENTRY",None
    first_request,first_response=first;second_request,second_response=second
    first_url=first_request.get("url");second_url=second_request.get("url")
    first_path=url_path(first_url,origin);second_path=url_path(second_url,origin)
    if first_path is None or second_path is None:return "UNAVAILABLE_SCOPE",None
    lower=family=="LOWERCASE_REDIRECT"
    derived_url=None
    if lower:
        derived_path=first_path.translate(ASCII_LOWER)
        if first_path==derived_path or second_path!=derived_path:return "UNAVAILABLE_SCOPE",None
        derived_url=origin+derived_path
    elif first_url!=second_url:return "UNAVAILABLE_SCOPE",None
    first_at=timestamp(first_entry.get("startedDateTime"));second_at=timestamp(second_entry.get("startedDateTime"))
    if first_at is None or second_at is None or not dt.timedelta(0)<second_at-first_at<=dt.timedelta(seconds=600):
        return "UNAVAILABLE_TIME",None
    frq=header_fields(first_request.get("headers"),REQUEST_PSEUDO)
    frs=header_fields(first_response.get("headers"),RESPONSE_PSEUDO)
    srq=header_fields(second_request.get("headers"),REQUEST_PSEUDO)
    srs=header_fields(second_response.get("headers"),RESPONSE_PSEUDO)
    if any(headers is None for headers in (frq,frs,srq,srs)):return "UNAVAILABLE_HEADERS",None
    rep=representation(frq,frs,srq,srs)
    if rep is None:return "UNAVAILABLE_REPRESENTATION",None
    first_status=first_response["status"];second_status=second_response["status"]
    if lower:
        if first_status not in (301,200) or second_status!=200:return "UNAVAILABLE_STATUS",None
    elif first_status!=200 or second_status not in (304,200):return "UNAVAILABLE_STATUS",None
    resolved=None
    if not absent_redirect(second_response,srs):return "UNAVAILABLE_REDIRECT",None
    if lower and first_status==301:
        location=frs.get("location")
        if location is None or location!=first_response["redirectURL"]:return "UNAVAILABLE_REDIRECT",None
        raw=origin+location if location.startswith("/") else location
        if url_path(raw,origin) is None or raw!=second_url or raw!=derived_url:return "UNAVAILABLE_REDIRECT",None
        resolved=raw
    elif not absent_redirect(first_response,frs):return "UNAVAILABLE_REDIRECT",None

    if lower:
        if CONDITIONAL_NAMES.intersection(frq) or CONDITIONAL_NAMES.intersection(srq):
            return "UNAVAILABLE_VALIDATORS",None
        extra={"lowerDerivedUrlSha256":digest(derived_url),
               "firstLocationState":"SINGLE_LITERAL_RESOLVED_TO_SECOND" if resolved is not None else "ABSENT",
               "firstResolvedLocationSha256":digest(resolved) if resolved is not None else None}
        outcome="LOWERCASE_301_REPORTED" if first_status==301 else "LOWERCASE_BOTH_200_REPORTED"
    else:
        extra=validators(frq,frs,srq,srs,second_status)
        if extra is None:return "UNAVAILABLE_VALIDATORS",None
        size=second_response.get("bodySize")
        if type(size) is not int:return "UNAVAILABLE_BODY",None
        if second_status==304:
            if size!=0:return "UNAVAILABLE_BODY",None
            extra["repeatBodySize"]="WRITER_REPORTED_ZERO_304"
            outcome="CONDITIONAL_304_REPORTED"
        else:
            if not 1<=size<=2147483647:return "UNAVAILABLE_BODY",None
            extra["repeatBodySize"]="WRITER_REPORTED_POSITIVE_200"
            outcome="CONDITIONAL_200_REPORTED"
    observation={"firstStartedAt":fixed6(first_at),"secondStartedAt":fixed6(second_at),
                 "firstUrlSha256":digest(first_url),"secondUrlSha256":digest(second_url),
                 "firstStatus":first_status,"secondStatus":second_status,**rep,**extra}
    return outcome,observation

def lexical_count(node,depth=0):
    if isinstance(node,dict):
        if depth>=6:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        return 2+len(node)+sum(lexical_count(v,depth+1) for v in node.values())
    if isinstance(node,list):
        if depth>=6:reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        return 2+sum(lexical_count(v,depth+1) for v in node)
    return 1

def normalize(raw,manifest_raw,project_origin):
    origin=canonical_origin(project_origin);root=native_tree(raw)
    log=object_(required(root,"log"));creator=object_(required(log,"creator"))
    if required(log,"version")!="1.2" or required(creator,"name")!="WebInspector" or required(creator,"version")!="537.36":reject()
    entries=arr(required(log,"entries"),2000)
    if len(entries)<2:reject()
    for entry in entries:object_(entry)
    manifest=manifest_pairs(manifest_raw,len(entries))
    rows=[]
    counts={"declaredPairCount":len(manifest),"conditionalPairCount":0,"lowercasePairCount":0,
            "retainedPairCount":0,"unavailablePairCount":0,"conditional304Count":0,
            "conditional200Count":0,"lowercase301Count":0,"lowercaseBoth200Count":0}
    for pair in manifest:
        family=pair["family"]
        first=entries[pair["firstNativeOrdinal"]-1];second=entries[pair["secondNativeOrdinal"]-1]
        outcome,observation=classify(first,second,family,origin)
        counts["conditionalPairCount" if family=="CONDITIONAL_GET" else "lowercasePairCount"]+=1
        if observation is None:
            counts["unavailablePairCount"]+=1
        else:
            counts["retainedPairCount"]+=1
            counts[OUTCOME_COUNTS[outcome]]+=1
        rows.append({**pair,"outcome":outcome,"observation":observation})
    masked={"schema":"har-http-comparison-owner-file-v1","adapterRevision":"har-http-comparison-offline-v1",
            "nativeFileSha256":digest(raw),"nativeFileBytes":len(raw),"nativeHarVersion":"1.2",
            "creatorProduct":"WEBINSPECTOR_WEBKIT_537_36","expectedOriginSha256":digest(origin),
            "manifestFileSha256":digest(manifest_raw),"manifestFileBytes":len(manifest_raw),
            "nativeEntriesCount":len(entries),"counts":counts,"pairs":rows}
    if lexical_count(masked)>4000:reject("HAR_HTTP_COMPARISON_FILE_LIMIT")
    output=canonical_json(masked)
    if len(output)>MAX_FILE:reject("HAR_HTTP_COMPARISON_FILE_LIMIT")
    return output

class ArgParser(argparse.ArgumentParser):
    def error(self,message):reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")

def identity(st):
    return st.st_dev,st.st_ino

def read_regular(path,flags,limit):
    if os.path.islink(path):reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    fd=os.open(path,os.O_RDONLY|flags)
    with os.fdopen(fd,"rb") as file:
        st=os.fstat(file.fileno())
        path_stat=os.stat(path,follow_symlinks=False)
        if not stat.S_ISREG(st.st_mode) or not stat.S_ISREG(path_stat.st_mode) or identity(st)!=identity(path_stat):
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        if st.st_size>limit:reject("HAR_HTTP_COMPARISON_FILE_LIMIT")
        raw=file.read(limit+1)
        if len(raw)>limit:reject("HAR_HTTP_COMPARISON_FILE_LIMIT")
        return raw,st

def write_distinct(path,flags,overwrite,forbidden,masked):
    if os.path.lexists(path):
        st=os.stat(path,follow_symlinks=False)
        if not stat.S_ISREG(st.st_mode) or identity(st) in forbidden or not overwrite:
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
    fd=os.open(path,os.O_WRONLY|os.O_CREAT|flags|(0 if overwrite else os.O_EXCL),0o600)
    with os.fdopen(fd,"wb") as out:
        st=os.fstat(out.fileno())
        path_stat=os.stat(path,follow_symlinks=False)
        if (not stat.S_ISREG(st.st_mode) or not stat.S_ISREG(path_stat.st_mode)
            or identity(st)!=identity(path_stat) or identity(st) in forbidden):
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        # No O_TRUNC: check opened identity before writing/truncating, including hardlink aliases.
        if os.name=="posix" and hasattr(os,"fchmod"):
            os.fchmod(out.fileno(),0o600)
        os.ftruncate(out.fileno(),0)
        out.write(masked)

def main(argv=None):
    try:
        p=ArgParser(description="Mask an already-held local native DevTools HAR HTTP comparison report without network access")
        p.add_argument("--input",required=True);p.add_argument("--pairs-manifest",required=True)
        p.add_argument("--output",required=True);p.add_argument("--project-origin",required=True)
        p.add_argument("--overwrite",action="store_true",help="explicitly replace a distinct existing regular output file")
        a=p.parse_args(argv)
        flags=getattr(os,"O_NOFOLLOW",0)|getattr(os,"O_NONBLOCK",0)
        raw,src=read_regular(a.input,flags,MAX_NATIVE)
        manifest_raw,manifest=read_regular(a.pairs_manifest,flags,MAX_MANIFEST)
        masked=normalize(raw,manifest_raw,a.project_origin)
        # Explicit output path separation in addition to opened-inode checks.
        if os.path.realpath(a.output) in (os.path.realpath(a.input),os.path.realpath(a.pairs_manifest)):
            reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        for path,prior in ((a.input,src),(a.pairs_manifest,manifest)):
            now=os.stat(path,follow_symlinks=False)
            if not stat.S_ISREG(now.st_mode) or identity(now)!=identity(prior):
                reject("INVALID_HAR_HTTP_COMPARISON_FORMAT")
        write_distinct(a.output,flags,a.overwrite,{identity(src),identity(manifest)},masked)
        return 0
    except Problem as e:
        print(str(e),file=__import__("sys").stderr);return 2
    except (OSError,ValueError,UnicodeError,OverflowError,RecursionError,DecimalException,MemoryError):
        print("INVALID_HAR_HTTP_COMPARISON_FORMAT",file=__import__("sys").stderr);return 2

if __name__=="__main__":
    raise SystemExit(main())
