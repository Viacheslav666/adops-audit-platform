"""Synthetic, already-held owner-declared PAGE fixtures; never contacts Google or target.
Reserved URL strings are data, not browsing targets. Uses actual Pacific calendar date.
"""
import base64
import csv
import hashlib
import io
from datetime import datetime, timedelta
from zoneinfo import ZoneInfo

PACIFIC=ZoneInfo("America/Los_Angeles")
PRIVATE_PREFIX="https://example.com/synthetic-v076-private-"
AI_START="2026-05-18"
HEADER=("Page","Clicks","Impressions","CTR")
SPARSE=(("1","20","5%"),("0","0","0%"),("0","10","0%"),
        ("7","-","-"),("-","-","5%"),("-","-","-"),("-","13","-"))
ZERO_ONLY=(("0","0","0%"),("-","-","-"),("-","-","5%"))

def build_csv(variant="sparse", overall=False):
    if variant=="sparse": rows=SPARSE
    elif variant=="empty": rows=ZERO_ONLY
    elif variant=="dense": rows=tuple(("0","10","0%") if n%4==0 else
        ("7","-","-") if n%4==1 else ("-","13","-") if n%4==2 else ("1","20","5%")
        for n in range(1000))
    else: raise ValueError("unknown fixture variant")
    out=io.StringIO(newline="")
    writer=csv.writer(out,lineterminator="\n")
    writer.writerow(HEADER+(("Position",) if overall else ()))
    for n,row in enumerate(rows,1):
        writer.writerow((f"{PRIVATE_PREFIX}{n:04d}",)+row+(("3",) if overall else ()))
    return out.getvalue().encode("ascii")

def owner_body(config_version_id, variant="sparse", *, back=2, days=1,
               scope="GENERATIVE_AI",search_type="WEB",final=True):
    end=datetime.now(PACIFIC).date()-timedelta(days=back)
    start=end-timedelta(days=days-1)
    if scope=="GENERATIVE_AI" and start.isoformat()<AI_START:
        raise ValueError("fixture requires post-AI_START Pacific dates")
    overall=scope=="OVERALL" and search_type=="WEB"
    raw=build_csv(variant,overall)
    return raw,{"configVersionId":config_version_id,"property":"https://example.com/",
        "searchType":search_type,"scope":scope,"startDate":start.isoformat(),"endDate":end.isoformat(),
        "country":None,"device":None,"pageEquals":None,"ownerDeclaredFinal":final,
        "confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA",
        "decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
        "columnMap":{"page":0,"clicks":1,"impressions":2,"ctr":3,"position":4 if overall else None},
        "fileBase64":base64.b64encode(raw).decode("ascii")}

def expected_positive(variant="sparse"):
    """Expected original ordinals and masked known-count values, not an actual provider result."""
    raw=build_csv(variant)
    rows=list(csv.reader(io.StringIO(raw.decode("ascii"))))[1:]
    result=[]
    for ordinal,row in enumerate(rows,1):
        clicks=None if row[1] in ("0","-") else int(row[1])
        impressions=None if row[2] in ("0","-") else int(row[2])
        if clicks is None and impressions is None:continue
        markers=[field for field,value in zip(("CLICKS","IMPRESSIONS"),row[1:3]) if value=="0"]
        result.append({"pageOrdinal":ordinal,"clicks":clicks,"impressions":impressions,"zeroEncoded":markers})
    return result

def verify_receipt(receipt, raw):
    """Check actual HTTP receipt against original synthetic CSV (not native proof or parser substitute)."""
    original=list(csv.reader(io.StringIO(raw.decode("ascii"))))[1:]
    assert receipt["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
    assert receipt["rawFileSha256"]==hashlib.sha256(raw).hexdigest() and receipt["rawFileBytes"]==len(raw)
    assert receipt["rowCount"]==len(original) and receipt["populationCoverageKnown"] is False
    assert receipt["authorizesMetricPass"] is False
    assert len(receipt["rows"])==len(original)
    for i,(r,fields) in enumerate(zip(receipt["rows"],original),1):
        assert r["ordinal"]==i and r["urlSha256"]==hashlib.sha256(fields[0].encode("ascii")).hexdigest()
        assert set(r)=={"ordinal","urlSha256","clicks","impressions","ctr","position","zeroEncoded"}
        assert r["clicks"]==(None if fields[1] in ("0","-") else int(fields[1]))
        assert r["impressions"]==(None if fields[2] in ("0","-") else int(fields[2]))
        assert [x for x in r["zeroEncoded"] if x in ("CLICKS","IMPRESSIONS")]==[
            field for field,value in zip(("CLICKS","IMPRESSIONS"),fields[1:3]) if value=="0"]
