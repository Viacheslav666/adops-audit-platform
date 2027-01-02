"""V082 real local Chromium/API over already-held allowlisted synthetic DevTools HAR.
Viewer role is a UI-only mock; real member/RLS/owner proof is verified by PostgreSQL/Java.
No provider, target navigation, capture, or external traffic.
"""
import base64, hashlib, json, os, re, subprocess, time, uuid
from datetime import datetime, timedelta, timezone
from pathlib import Path
from urllib.parse import urlparse
from zoneinfo import ZoneInfo
from playwright.sync_api import sync_playwright, expect
from synthetic_har_http_comparison_freshness_fixture import read_fixture, derive_fixture
from normalize_saved_har_http_comparison import normalize

if (os.environ.get("ADOPS_SMOKE")!="fixture" or
    os.environ.get("ADOPS_HAR_HTTP_COMPARISON_PAIRS_UI_SMOKE")!="fixture" or
    os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner"):
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port
        and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b";catalog="2026-12-23-v1"
name="V082 Synthetic Fixture "+str(time.time_ns())
H="HAR_HTTP_COMPARISON_OWNER";Q="GSC_QUERY_CSV";rev="stored-import-evaluator-v39"
B=["M-24","M-X3"]
consents=("alreadyHeldNativeReport","authorizedProjectScope","noPersonalSecretsOrRestrictedData","acknowledgeUnverifiedAndNoCoverage")
missing={
 "M-24":["INDEPENDENT_IF_MODIFIED_SINCE_BEHAVIOR","INDEPENDENT_NATIVE_REPORT_VERIFICATION","REPRESENTATIVE_RESOURCE_COVERAGE","VERIFIED_CACHEABILITY","VERIFIED_SERVER_CONDITIONAL_BEHAVIOR","VERIFIED_UNCHANGED_REPRESENTATION","VERIFIED_WIRE_HTTP_BODY"],
 "M-X3":["INDEPENDENT_NATIVE_REPORT_VERIFICATION","REPRESENTATIVE_CASE_PATH_COVERAGE","VERIFIED_CANONICAL_LINK","VERIFIED_CASE_INSENSITIVE_ROUTE","VERIFIED_CONTENT_EQUIVALENCE","VERIFIED_REDIRECT_CHAIN_OR_CAUSALITY","VERIFIED_WIRE_HTTP"]}
fam={"M-24":"CONDITIONAL_GET","M-X3":"LOWERCASE_REDIRECT"}
pos={"M-24":"RETAINED_CONDITIONAL_HTTP_PAIRS","M-X3":"RETAINED_LOWERCASE_HTTP_PAIRS"}
missing_family={"M-24":"NO_RETAINED_CONDITIONAL_HTTP_PAIR","M-X3":"NO_RETAINED_LOWERCASE_HTTP_PAIR"}
extra_family={"M-24":"RETAINED_CONDITIONAL_HTTP_PAIR","M-X3":"RETAINED_LOWERCASE_HTTP_PAIR"}
stale="FRESH_COMPATIBLE_HAR_HTTP_COMPARISON_REQUIRED"
def sha(b):return hashlib.sha256(b).hexdigest()
def canonical(x):return json.dumps(x,separators=(",",":"),ensure_ascii=True).encode("ascii")
def stamp(x):return datetime.fromisoformat(x.replace("Z","+00:00"))
def synthetic(fixture,days,extra_ms=0,all_unavailable=False):
    raw,manifest=read_fixture(fixture)
    native=json.loads(raw)
    starts=[stamp(e["startedDateTime"]) for e in native["log"]["entries"]]
    desired=datetime.now(timezone.utc)-timedelta(days=days,minutes=5)
    delta=int((desired-min(starts)).total_seconds()*1000)+extra_ms
    shifted,unchanged,masked=derive_fixture(fixture,delta)
    assert unchanged==manifest and len(shifted)==len(raw)
    if all_unavailable:
        assert fixture=="extended"
        local=json.loads(manifest);local["pairs"]=local["pairs"][4:]
        masked=normalize(shifted,canonical(local),"https://example.com")
    return masked,json.loads(masked)
fresh,fresh_mask=synthetic("extended",1)
old,old_mask=synthetic("primary",40)
empty,empty_mask=synthetic("extended",2,1234,True)
dense,dense_mask=synthetic("dense",1)
assert fresh_mask["counts"]["retainedPairCount"]==4 and fresh_mask["counts"]["unavailablePairCount"]==6
assert old_mask["counts"]["retainedPairCount"]==2
assert empty_mask["counts"]["retainedPairCount"]==0 and empty_mask["counts"]["unavailablePairCount"]==6
assert dense_mask["counts"]["retainedPairCount"]==50 and dense_mask["counts"]["conditionalPairCount"]==dense_mask["counts"]["lowercasePairCount"]==25
# Test-only raw sentinels. Never print or log the source text.
native_data=json.loads(read_fixture("extended")[0])
private={e["request"]["url"] for e in native_data["log"]["entries"]}
values={h["value"] for e in native_data["log"]["entries"] for h in e["request"]["headers"]+e["response"]["headers"]
        if h["name"].lower() in {"etag","last-modified","if-none-match","if-modified-since"}}
private|=values|{sha(v.encode()) for v in values}
# Hash commitments may exist on masked source wire, but typed evidence and human UI cannot show them.
typed_hidden={"firstUrlSha256","secondUrlSha256","lowerDerivedUrlSha256","firstResolvedLocationSha256"}
hidden=set(private)
for mask in (fresh_mask,old_mask,empty_mask,dense_mask):
    for pair in mask["pairs"]:
        if pair["observation"]:
            hidden.update(v for k,v in pair["observation"].items() if k in typed_hidden and isinstance(v,str) and v)
    assert all(x.encode() not in canonical(mask) for x in private)
# Every log/export sentinel must be a nonempty string, including masks with nullable commitments.
assert all(isinstance(x,str) and x for x in hidden)
with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM");browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        ctx=browser.new_context(viewport={"width":1440,"height":900},accept_downloads=True,service_workers="block")
        blocked=[];leaks=[];details=[];ui_posts=[];viewer=False;allow_ui=None
        project=hp=hi=qp=qi=plans=runs=config_path=None
        def local_only(route):
            req=route.request;u=urlparse(req.url)
            if (u.scheme,u.hostname,u.port)!=(origin.scheme,origin.hostname,origin.port):
                blocked.append("external origin");route.abort();return
            if viewer and req.method=="GET" and u.path=="/api/v1/workspaces":
                response=route.fetch(max_redirects=0);assert response.status==200;body=response.json()
                for item in body["items"]:
                    if item["id"]==workspace:item["role"]="VIEWER"
                route.fulfill(response=response,json=body);return
            if req.method=="GET":
                if (hi and u.path.startswith(hi+"/")) or (hp and u.path.startswith(hp+"/")):details.append(u.path)
                route.continue_();return
            if req.method=="POST" and u.path in (plans,runs):
                if viewer or u.path!=allow_ui or u.query:
                    blocked.append("unexpected stored mutation");route.abort();return
                assert req.headers.get("x-workspace-id")==workspace
                ui_posts.append((u.path,req.headers.get("idempotency-key"),req.post_data_json))
                route.continue_();return
            if req.method=="POST" and u.path in ("/login","/api/v1/projects",config_path):route.continue_();return
            blocked.append("unexpected mutation");route.abort()
        ctx.route("**/*",local_only);page=ctx.new_page()
        def guard(text):
            if any(x in text for x in hidden):leaks.append("raw fixture in browser log")
        page.on("console",lambda m:guard(m.text));page.on("pageerror",lambda e:guard(str(e)))
        page.goto(base+"/",wait_until="domcontentloaded");page.get_by_role("link",name="Войти",exact=True).click()
        page.locator("input[name=username]").fill("fixture-owner");page.locator("input[name=password]").fill(os.environ["ADOPS_DEV_PASSWORD"]);page.locator("button[type=submit]").click()
        expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
        page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace)
        page.get_by_label("Название",exact=True).fill(name);page.get_by_label("Адрес сайта",exact=True).fill("https://example.com/")
        page.get_by_role("button",name="Создать проект",exact=True).click();expect(page.get_by_role("heading",name=name,exact=True)).to_be_visible(timeout=20000)
        selector=page.get_by_role("combobox",name="Проект",exact=True);option=selector.locator("option").filter(has_text=re.compile(rf"^{re.escape(name)} · версия 1$"))
        expect(option).to_have_count(1);p=option.get_attribute("value");assert p and re.fullmatch(r"[a-f0-9-]{36}",p)
        project="/api/v1/projects/"+p;hp=project+"/har-http-comparison-import-previews";hi=project+"/har-http-comparison-imports"
        qp=project+"/gsc-query-import-previews";qi=project+"/gsc-query-imports";plans=project+"/stored-import-plans";runs=project+"/stored-import-runs";config_path=project+"/config-versions"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def fetch(endpoint,status=200,h=None):
            assert endpoint.startswith("/api/v1/")
            rr=page.request.get(base+endpoint,headers=h or headers,max_redirects=0,timeout=30000)
            assert rr.status==status,f"Expected fixture GET {status}, got {rr.status}"
            return rr.json()
        def post(endpoint,body,key=None,status=201,code=None):
            assert endpoint in (hp,hi,qp,qi,plans,runs)
            csrf=fetch("/api/v1/csrf");h={**headers,csrf["headerName"]:csrf["token"],"Content-Type":"application/json"}
            if key:h["Idempotency-Key"]=key
            rr=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000)
            obj=rr.json();assert rr.status==status,f"Fixture POST expected {status}, got {rr.status}"
            if code:assert obj["code"]==code
            return obj
        cfg=fetch(project)["configVersionId"];assert fetch(hi)==fetch(runs)=={"items":[],"total":0}
        def har_import(raw,mask):
            pv=post(hp,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(raw).decode("ascii"),**dict.fromkeys(consents,True)})
            row=post(hi,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmImport":True},str(uuid.uuid4()))
            receipt=row["receipt"];assert receipt==pv["receipt"] and receipt["pairs"]==mask["pairs"] and receipt["counts"]==mask["counts"]
            assert receipt["fileSha256"]==sha(raw) and receipt["nativeFileSha256"]==mask["nativeFileSha256"]
            return row
        positive=har_import(fresh,fresh_mask);stale_imp=har_import(old,old_mask);empty_imp=har_import(empty,empty_mask);big=har_import(dense,dense_mask)
        small_csv=b"Query,Clicks,Impressions,CTR,Position\nsynthetic-v082-query-alpha,1,20,5%,40\n"
        day=datetime.now(ZoneInfo("America/Los_Angeles")).date()-timedelta(days=1)
        qprev=post(qp,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL","startDate":(day-timedelta(days=89)).isoformat(),"endDate":day.isoformat(),"country":None,"device":None,"ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX","columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(small_csv).decode("ascii")})
        qrow=post(qi,{"previewId":qprev["previewId"],"previewHash":qprev["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        h_ref=lambda a:{"source":H,"importId":a["importId"]};qref={"source":Q,"importId":qrow["importId"]}
        def request(r,s):return {"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":r,"sourceImports":s,"maxAgeDays":30,"importantUrlSha256":[]}
        def scenario(r,s):
            plan=post(plans,request(r,s));key=str(uuid.uuid4());run=post(runs,{"planId":plan["planId"],"planHash":plan["planHash"]},key);return plan,run,key
        def parts(run):
            rid=run["runId"];rr=fetch(runs+"/"+rid+"/rules")["items"];ev=fetch(runs+"/"+rid+"/evidence")["items"];return rr,ev,{e["evidenceId"]:e for e in ev}
        def verify(plan,run,owner=None,positive_expected=True):
            assert plan["evaluatorRevision"]==run["evaluatorRevision"]==rev and run["quality"] is None and run["verdictCounts"]["PASS"]==0
            sources=[s for s in plan["sources"] if s["source"]==H]
            src=sources[0] if sources else None
            if owner:
                r=owner["receipt"];assert len(src)==15 and src["receiptSummary"]=={k:v for k,v in r.items() if k!="pairs"}
                starts=[pair["observation"]["firstStartedAt"] for pair in r["pairs"] if pair["observation"] is not None]
                assert src["observationAt"]==(min(starts) if starts else None)
                assert src["ageBasis"]==("OWNER_DECLARED_HAR_PAIR_START" if starts else "UNKNOWN")
                assert src["freshness"]==("FRESH" if starts and positive_expected else "STALE" if starts else "UNKNOWN")
                assert src["normalizedSha256"]==r["normalizedSha256"]
            rr,ev,ids=parts(run);newids=set()
            for rule in (q for q in rr if q["ruleId"] in B):
                rid=rule["ruleId"];assert rule["status"]=="COMPLETED" and rule["complete"] is False and rule["authorizesMetricPass"] is False and rule["omittedEvidenceCount"]==0
                assert set(rule)=={"ruleId","status","verdict","complete","authorizesMetricPass","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount"}
                matched=[(i,pair) for i,pair in enumerate(owner["receipt"]["pairs"],1) if pair["family"]==fam[rid] and pair["observation"] is not None] if owner else []
                expect_pos=bool(matched and positive_expected)
                reason=pos[rid] if expect_pos else missing_family[rid] if owner and not matched else stale
                expected_missing=missing[rid] if expect_pos else sorted(missing[rid]+([extra_family[rid]] if owner and not matched else ["FRESH_COMPATIBLE_IMPORT"]))
                assert rule["reasonCodes"]==[reason] and rule["missingSources"]==expected_missing
                actual=[ids[k] for k in rule["evidenceIds"]];assert len(actual)==rule["matchedEvidenceCount"]==(len(matched) if expect_pos else 0)
                assert rule["verdict"]==("PARTIAL" if expect_pos else "NO_DATA")
                if expect_pos:
                    for e,(i,pair) in zip(actual,matched):
                        clean={k:v for k,v in pair["observation"].items() if k not in typed_hidden}
                        want={**pair,"pairOrdinal":i,"observation":clean}
                        assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","sourceTrust","harHttpComparisonPair"}
                        assert e["source"]==H and e["kind"]=="HAR_HTTP_COMPARISON_PAIR" and e["ordinal"]==i and e["normalizedSha256"]==src["normalizedSha256"] and e["importId"]==src["importId"]
                        assert e["harHttpComparisonPair"]==want and all(t not in json.dumps(want) for t in hidden)
                        newids.add(e["evidenceId"])
            assert newids=={e["evidenceId"] for e in ev if e["source"]==H}
            assert all(not set(r["evidenceIds"])&newids for r in rr if r["ruleId"] not in B)
            return rr,ev
        # Old-only exact selection, old supported results preserved in mixed.
        oldplan,oldrun,oldkey=scenario(["N-01"],[qref]);oldrr,oldev,oldids=parts(oldrun)
        assert oldplan["evaluatorRevision"]=="stored-import-evaluator-v29"
        mp,mr,_=scenario(["N-01",*B],[qref,h_ref(positive)]);mrr,mev=verify(mp,mr,positive)
        def comparable(r,ids):return ({k:v for k,v in r.items() if k!="evidenceIds"},[{k:v for k,v in ids[x].items() if k!="evidenceId"} for x in r["evidenceIds"]])
        assert comparable(oldrr[0],oldids)==comparable(next(x for x in mrr if x["ruleId"]=="N-01"),{e["evidenceId"]:e for e in mev})
        ap,ar,_=scenario(["N-01",*B],[qref]);verify(ap,ar,None,False)
        sp,sr,_=scenario(B,[h_ref(stale_imp)]);verify(sp,sr,stale_imp,False)
        ep,er,_=scenario(B,[h_ref(empty_imp)]);verify(ep,er,empty_imp,False)
        dp,dr,_=scenario(B,[h_ref(big)]);assert len(verify(dp,dr,big)[1])==50
        op,orr,_=scenario([B[0]],[h_ref(big)]);assert len(verify(op,orr,big)[1])==25
        for wrong in (request(B,[h_ref(positive),qref]),request(["N-01"],[h_ref(positive)]),{**request(B,[h_ref(positive)]),"graphPolicies":[]}):
            post(plans,wrong,status=400,code="INVALID_REQUEST")
        post(plans,request(B,[{"source":H,"importId":str(uuid.uuid4())}]),status=409,code="SOURCE_IMPORT_UNAVAILABLE")
        # Actual browser planner: explicit picker, no H detail/owner preview read and no mutation until explicit prepare/confirm.
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        def open_stored():
            if opener.is_visible():opener.click()
        def reselect():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace)
            selector.select_option(value=p)
            expect(page.get_by_role("heading",name=name,exact=True)).to_be_visible(timeout=20000)
        def visible():
            result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
            expect(result).to_be_visible(timeout=20000)
            for title in ("Сохранённые пары условных GET (HAR)","Сохранённые пары регистра пути (HAR)"):
                heading=result.get_by_text(title,exact=True).filter(visible=True)
                expect(heading).to_have_count(1,timeout=20000)
                expect(heading).to_be_visible(timeout=20000)
            txt=stored.inner_text()
            assert all(h not in txt for h in hidden) and positive["receipt"]["normalizedSha256"] not in txt
        reselect();open_stored()
        root_rules=stored.locator("details").filter(has=page.get_by_text("Выбор правил каталога",exact=True))
        if root_rules.get_attribute("open") is None:root_rules.locator("summary").click()
        for rid in B:stored.get_by_role("checkbox",name=re.compile("^"+re.escape(rid)+r" ·")).check()
        picker=stored.get_by_role("combobox",name="Подтверждённый локальный импорт HAR HTTP Comparison",exact=True)
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        expect(picker).to_have_value("");expect(prepare).to_be_disabled()
        expect(picker.locator('option[value="'+positive["importId"]+'"]')).to_have_count(1,timeout=20000)
        picker.select_option(positive["importId"]);expect(prepare).to_be_enabled(timeout=20000)
        assert not details and not ui_posts
        allow_ui=plans
        with page.expect_response(lambda r:r.url==base+plans and r.request.method=="POST",timeout=30000) as response:prepare.click()
        allow_ui=None;assert response.value.status==201;frozen=response.value.json()
        assert ui_posts[0][2]["sourceImports"]==[h_ref(positive)] and frozen["supportedRuleIds"]==B
        expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
        allow_ui=runs
        with page.expect_response(lambda r:r.url==base+runs and r.request.method=="POST",timeout=30000) as response:launch.click()
        allow_ui=None;assert response.value.status==201;run=response.value.json();key=ui_posts[1][1]
        assert key and re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key)
        rid=run["runId"];first_rr,first_ev=verify(frozen,run,positive);visible();assert not details and len(ui_posts)==2
        # Corrupt exactly synthetic scoped import's request digest, then restore exact deterministic envelope.
        actor=fetch("/api/v1/me")["username"];assert actor=="fixture-owner"
        def corrupt(mode):
            helper=Path(__file__).parent/"fixtures"/"v082_har_http_comparison_corruption.sql"
            cmd=["docker","compose","exec","-T","db","psql","-qAt","-U",os.environ.get("POSTGRES_USER","adops_dev"),"-d",os.environ.get("POSTGRES_DB","adops"),"-v","workspace="+workspace,"-v","project="+p,"-v","config="+cfg,"-v","owner="+actor,"-v","import_id="+positive["importId"],"-v","file_sha="+sha(fresh),"-v","fixture_token=V082_LOCAL_SYNTHETIC_ONLY","-v","fixture_mode="+mode,"-f","/dev/stdin"]
            completed=subprocess.run(cmd,input=helper.read_bytes(),capture_output=True,timeout=60)
            assert completed.returncode==0,"Local guarded V082 fixture failed"
        before=fetch(runs)
        try:
            corrupt("corrupt");post(plans,request(B,[h_ref(positive)]),status=500,code="INVALID_STORED_SOURCE")
            bad=fetch(runs+"/"+rid+"/evidence",status=500);assert bad["code"]=="INVALID_STORED_SOURCE" and all(x not in json.dumps(bad) for x in hidden)
        finally:corrupt("restore")
        assert verify(frozen,run,positive)==(first_rr,first_ev) and fetch(runs)==before
        reselect();open_stored()
        stored.get_by_role("button",name=re.compile(re.escape(rid)+r"$")).click();visible()
        assert len(ui_posts)==2 and not details
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click();expect(page.get_by_text(re.compile(r"^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        new_cfg=fetch(project)["configVersionId"];assert new_cfg!=cfg
        post(plans,{**request(B,[h_ref(positive)]),"configVersionId":new_cfg},status=409,code="SOURCE_IMPORT_UNAVAILABLE")
        assert post(runs,{"planId":frozen["planId"],"planHash":frozen["planHash"]},key)==run
        assert post(runs,{"planId":oldplan["planId"],"planHash":oldplan["planHash"]},oldkey)==oldrun
        assert fetch(plans+"/"+frozen["planId"])==frozen and verify(frozen,run,positive)==(first_rr,first_ev)
        dash=page.get_by_role("region",name="Сводный аудит",exact=True);dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click();sel=dash.locator("#summary-stored")
        expect(sel.locator('option[value="'+rid+'"]')).to_have_count(1,timeout=20000);sel.select_option(rid)
        dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click()
        expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        assert len(first_ev)==4 and sorted(len(r["evidenceIds"]) for r in first_rr)==[2,2]
        related=dash.get_by_text("Связанные доказательства (2)",exact=True);expect(related).to_have_count(2)
        for i in range(2):related.nth(i).click()
        with page.expect_download(timeout=20000) as download:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        raw=download.value.path().read_text();snap=json.loads(raw);index=snap["stored"]
        assert snap["schemaVersion"] in ("adops-dashboard-v8","adops-dashboard-v9")
        assert index["evidence"] and {e["evidenceId"]:e for e in index["evidence"]}=={e["evidenceId"]:{k:v for k,v in e.items() if k!="normalizedSha256"} for e in first_ev}
        hs=next(s for s in index["plan"]["sources"] if s["source"]==H)
        assert "normalizedSha256" not in hs and "receiptSummary" not in hs and hs["harHttpComparisonCounts"]==fresh_mask["counts"]
        assert all(t not in raw for t in hidden) and positive["receipt"]["normalizedSha256"] not in raw
        viewer=True;reselect();open_stored();expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(picker).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+r"$")).click();visible()
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (hi+"/"+positive["importId"],plans+"/"+frozen["planId"],runs+"/"+rid,runs+"/"+rid+"/rules",runs+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        cap=fetch("/api/v1/catalog/versions/current/evaluation-paths/v2")
        assert cap["supportedEvaluationPathCount"]==115 and set(B)<=set(cap["storedImport"]["ruleIds"]) and fetch("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        assert not blocked and not leaks and not details and len(ui_posts)==2
        print("Browser S6aq actual V081 synthetic native imports, explicit H-only M24/MX3, dense50, stale/empty/absent, prior N01 equality, strict400/409/500 restored, F5/replay/masked export/foreign/mock viewer PASS; no provider/target navigation.")
    finally:browser.close()
