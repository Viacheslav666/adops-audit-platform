"""Synthetic exact-literal pairing inputs (reserved URLs are data, never fetched)."""
import base64,csv,hashlib,io
from datetime import datetime,timedelta,timezone
from zoneinfo import ZoneInfo
PACIFIC=ZoneInfo("America/Los_Angeles")
PRIVATE_PREFIX="https://example.com/synthetic-v077-private-"
PAGE_ROWS=(("z","0","1","0%","4"),("b","1","2","50%","9"),("d","1","5","20%","12"),
           ("m","-","10","-","20"),("x","1","5","20%","3"),("q","1","10","10%","8"),
           ("a","2","5","40%","19.12345678"))
OPEN_ROWS=(("a",True,200,"OK",True),("b",True,200,"OK",True),("b",True,404,"ERROR",True),
           ("m",True,200,"OK",True),("q",True,500,"ERROR",True),("x",True,200,"OK",True),("z",True,200,"OK",True))
def build_csv(scope="OVERALL",variant="sparse"):
    if variant not in ("sparse","empty"):raise ValueError("unknown fixture")
    overall=scope=="OVERALL";out=io.StringIO(newline="");writer=csv.writer(out,lineterminator="\n")
    writer.writerow(("Page","Clicks","Impressions","CTR")+(("Position",) if overall else ()))
    for suffix,clicks,impressions,ctr,position in PAGE_ROWS:
        if variant=="empty":suffix="unmatched-"+suffix
        writer.writerow((PRIVATE_PREFIX+suffix,clicks,impressions,ctr)+((position,) if overall else ()))
    return out.getvalue().encode("ascii")
def owner_body(config_version_id,variant="sparse",*,scope="OVERALL",final=True,back=2):
    if scope not in ("OVERALL","GENERATIVE_AI"):raise ValueError("unknown scope")
    end=datetime.now(PACIFIC).date()-timedelta(days=back);raw=build_csv(scope,variant)
    return raw,{"configVersionId":config_version_id,"property":"https://example.com/",
        "searchType":"WEB","scope":scope,"startDate":end.isoformat(),"endDate":end.isoformat(),"country":None,
        "device":None,"pageEquals":None,"ownerDeclaredFinal":final,"confirmOnlyDeclaredFilters":True,
        "locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
        "columnMap":{"page":0,"clicks":1,"impressions":2,"ctr":3,"position":4 if scope=="OVERALL" else None},
        "fileBase64":base64.b64encode(raw).decode("ascii")}
def expected_pairs():
    """Independent literal join oracle (retained row cardinality before eligibility)."""
    out=[]
    for g,(suffix,clicks,impressions,_,position) in enumerate(PAGE_ROWS,1):
        matches=[(n,o) for n,o in enumerate(OPEN_ROWS,1) if o[0]==suffix]
        if len(matches)!=1 or not 4<=float(position)<=20:continue
        n,o=matches[0]
        if o[1:]!=(True,200,"OK",True):continue
        out.append({"pageOrdinal":g,"openSeoPageOrdinal":n,"impressions":int(impressions),
                    "clicks":None if clicks in ("0","-") else int(clicks),"clicksZeroEncoded":clicks=="0","position":float(position)})
    return out
def verify_receipt(receipt,raw,scope="OVERALL"):
    rows=list(csv.reader(io.StringIO(raw.decode("ascii"))))[1:]
    assert receipt["rawFileSha256"]==hashlib.sha256(raw).hexdigest() and receipt["rawFileBytes"]==len(raw)
    assert receipt["rowCount"]==len(rows) and receipt["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
    assert receipt["populationCoverageKnown"] is False and receipt["authorizesMetricPass"] is False
    assert receipt["scope"]==scope and receipt["searchType"]=="WEB" and len(receipt["rows"])==len(rows)
    for n,(actual,original) in enumerate(zip(receipt["rows"],rows),1):
        assert actual["ordinal"]==n and actual["urlSha256"]==hashlib.sha256(original[0].encode("ascii")).hexdigest()
        assert actual["clicks"]==(None if original[1] in ("0","-") else int(original[1]))
        assert actual["impressions"]==int(original[2])
        assert ("CLICKS" in actual["zeroEncoded"])==(original[1]=="0")
        assert actual["position"]==(float(original[4]) if scope=="OVERALL" else None)
def report_end(end):
    return datetime.combine(datetime.fromisoformat(end).date()+timedelta(days=1),datetime.min.time(),PACIFIC).astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
