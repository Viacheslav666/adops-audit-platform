"""Generate bounded synthetic CrawlSEO v0.4.0 issues responses; no provider call.
The Java QA suite exercises the actual connector parser/worker. This standalone
oracle checks our fixture native shape, hashes, issue coverage and time facts.
"""
from datetime import datetime, timedelta, timezone
from decimal import Decimal
import hashlib
import json
from urllib.parse import urlparse

PRIVATE = "synthetic-v078-private-"
SITE = PRIVATE + "site"
DOMAIN = "example.com"
SEVERITIES = ("CRITICAL", "WARNING", "INFO")
TYPES = frozenset(("BROKEN_LINK","REDIRECT","MISSING_TITLE","MISSING_DESCRIPTION","DUPLICATE_TITLE","DUPLICATE_DESCRIPTION","MISSING_H1","MULTIPLE_H1",
                   "MISSING_ALT","MISSING_CANONICAL","MISSING_ROBOTS","MISSING_SITEMAP","MISSING_SCHEMA","SLOW_PAGE","MIXED_CONTENT","LARGE_PAGE",
                   "LLMS_TXT_INVALID","LLMS_TXT_INCOMPLETE","LLMS_FULL_DUPLICATE"))


def utc(value):
    assert value.tzinfo is not None
    return value.astimezone(timezone.utc).isoformat(timespec="microseconds").replace("+00:00", "Z")


def instant(value):
    assert isinstance(value, str) and value.endswith("Z")
    return datetime.fromisoformat(value.replace("Z", "+00:00"))


def make_raw(variant, crawl_id, now):
    assert variant in ("fresh", "zero", "stale", "partial", "inconsistent", "dense")
    assert crawl_id.startswith(PRIVATE) and len(crawl_id) <= 128
    finished = now.astimezone(timezone.utc) - (timedelta(days=40) if variant == "stale" else timedelta(hours=1))
    started = finished - (timedelta(0) if variant == "zero" else timedelta(seconds=721, microseconds=123456))
    count = 0 if variant == "zero" else 500 if variant in ("dense","partial") else 2
    rows = [{"severity":"WARNING","type":"MISSING_H1","url":"https://example.com/"+PRIVATE+str(i),
             "message":PRIVATE+"message-"+str(i)} for i in range(count)]
    # Real V011 permits partial-limit (500 of 501) and inconsistent severity counts.
    total = 501 if variant == "partial" else count
    by = {"CRITICAL":0,"WARNING":total,"INFO":0}
    if variant == "inconsistent":
        by = {"CRITICAL":total,"WARNING":0,"INFO":0}
    raw = {"site":{"id":SITE,"domain":DOMAIN}, "crawl":{"id":crawl_id,"status":"COMPLETED","startedAt":utc(started),
           "finishedAt":utc(finished),"pagesFound":0 if variant=="zero" else 500 if variant=="dense" else 11,
           "issuesFound":total+2,"healthScore":None}, "total":total,"bySeverity":by,"noindexPages":0,"noindexWarning":None,"issues":rows}
    return json.dumps(raw, ensure_ascii=False, separators=(",",":")).encode("utf-8")


def witness(raw, crawl_id, fetched_at):
    """Independent native synthetic contract oracle (not the production parser)."""
    assert 0 < len(raw) <= 1048576
    x=json.loads(raw)
    assert x["site"]=={"id":SITE,"domain":DOMAIN} and x["crawl"]["id"]==crawl_id and x["crawl"]["status"]=="COMPLETED"
    c=x["crawl"];started,finished=instant(c["startedAt"]),instant(c["finishedAt"])
    assert started <= finished <= fetched_at
    def bounded(n):
        assert type(n) is int and 0 <= n <= 2147483647
        return n
    for v in (c["pagesFound"],c["issuesFound"],x["total"],x["noindexPages"]):bounded(v)
    score=c["healthScore"]
    assert score is None or bounded(score)<=100
    assert set(x["bySeverity"])==set(SEVERITIES)
    counts={s:bounded(x["bySeverity"][s]) for s in SEVERITIES}
    assert sum(counts.values())==x["total"] and len(x["issues"])<=min(500,x["total"])
    if x["noindexWarning"] is not None:
        n,f=(bounded(x["noindexWarning"][k]) for k in ("noindexPages","fetchedPages"))
        assert 1<=f and n<=f and n<=x["noindexPages"] and n*5>=f*4
    listed={s:0 for s in SEVERITIES};redacted=[]
    for row in x["issues"]:
        assert row["severity"] in SEVERITIES and row["type"] in TYPES and isinstance(row["message"],str) and len(row["message"])<=8192
        url=row["url"];assert isinstance(url,str) and len(url)<=8192
        u=urlparse(url);same=u.scheme in ("http","https") and u.hostname==DOMAIN and u.username is None and (u.port is None or (u.scheme=="http" and u.port==80) or (u.scheme=="https" and u.port==443))
        redacted.append({"severity":row["severity"],"type":row["type"],"urlSha256":hashlib.sha256(url.encode()).hexdigest(),"sameDomain":same})
        listed[row["severity"]]+=1
    coverage=("PARTIAL_INCONSISTENT_COUNTS" if len(redacted)!=min(500,x["total"]) or any(listed[s]>counts[s] for s in SEVERITIES)
              else "PARTIAL_LIMIT" if x["total"]>len(redacted) else "COMPLETE_VISIBLE_ISSUE_LIST")
    delta=finished-started
    duration=Decimal(delta.days*86400+delta.seconds)+Decimal(delta.microseconds)/1000000
    return ({"crawlStartedAt":utc(started),"crawlFinishedAt":utc(finished),"durationSeconds":format(duration,".6f"),"pagesFound":c["pagesFound"]},
            {"coverage":coverage,"issues":redacted,"rawResponseSha256":hashlib.sha256(raw).hexdigest(),"rawResponseBytes":len(raw)})
