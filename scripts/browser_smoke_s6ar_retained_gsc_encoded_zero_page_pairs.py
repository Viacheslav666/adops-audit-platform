"""V083 actual isolated loopback browser, native V018 CSV + V015 normal guarded SQL lifecycle.
No successful evaluator mock: source join, frozen references, results and export are actual API.
Independent Java QA executes actual local raw JSON-RPC parser/worker. This SQL fixture does not.
"""
import base64,csv,hashlib,io,json,os,re,subprocess,time,uuid
from datetime import datetime,timedelta,timezone
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
from synthetic_gsc_openseo_pair_fixture import PACIFIC,report_end
from synthetic_har_http_comparison_freshness_fixture import read_fixture,derive_fixture
if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_N12_PAGE_PAIRS_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
# SQL fixture path is restricted to the existing disposable retained CI stack.
if not re.fullmatch(r"adops-ci-[0-9]+-[0-9]+-retained",os.environ.get("COMPOSE_PROJECT_NAME","")) or os.environ.get("POSTGRES_DB")!="adops_ci" or os.environ.get("POSTGRES_USER")!="adops_ci" or os.environ.get("DOCKER_HOST") or os.environ.get("DOCKER_CONTEXT"):
    raise SystemExit("Disposable retained CI stack only")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="V083 Synthetic Fixture "+str(time.time_ns())
source="GSC_PAGE_CSV";open_source="OPENSEO";query_source="GSC_QUERY_CSV"
H="HAR_HTTP_COMPARISON_OWNER"
revision="stored-import-evaluator-v40";gkind="GSC_N12_PAGE_ROW";okind="OPENSEO_N12_PAGE_ROW"
pos="RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS";absent="OWNER_SELECTED_N12_SOURCES_REQUIRED"
scope="N12_GSC_SCOPE_INCOMPATIBLE";incomplete="N12_GSC_PERIOD_NOT_DECLARED_COMPLETE"
filtered="N12_GSC_DECLARED_FILTERS_PRESENT";stale="N12_FRESH_SOURCES_REQUIRED";empty="NO_RETAINED_N12_ENCODED_ZERO_PAGE_PAIR"
labels={absent:"Выберите сохранённые отчёт GSC PAGE и аудит OpenSEO.",
        scope:"В выбранном отчёте GSC не заявлены WEB и OVERALL.",
        incomplete:"Период GSC не заявлен завершённым или не содержит 90 полных дней.",
        filtered:"В декларации владельца присутствуют фильтры.",
        stale:"Не хватает свежих закреплённых источников.",
        empty:"Нет подходящих сохранённых пар."}
missing=["CANONICAL_NOINDEX_VERIFICATION","COMPLETE_SITE_URL_INVENTORY","CURRENT_SITE_AVAILABILITY_VERIFICATION",
         "GA4_ORGANIC_LANDING_SESSIONS","GSC_DAILY_COVERAGE_VERIFICATION","INDEPENDENT_GSC_VERIFICATION",
         "PRIOR_PERIOD_COMPARISON","PUBLICATION_SEASONALITY_CONTEXT","URL_GA4_SCOPE_RECONCILIATION"]
raw_query="synthetic-v083-private-query"
PRIVATE_PREFIX="https://example.com/n12/"
private=(PRIVATE_PREFIX,raw_query)
SPARSE=(("one","0","1","0%","4"),("blank","~","2","~","20"),("imp-only","~","0","~","~"),
        ("both","0","0","0%","0"),("high","0","~","~","21"),("dup","0","1","0%","4"),
        ("positive","1","1","100%","20"),("missing","0","1","0%","4"),("failed","0","1","0%","4"),
        ("Case","0","1","0%","4"),("minus","-","1","-","4"))
OPEN_SPARSE=("both","dup","case","one","dup","positive","blank","imp-only","high","failed","minus")
def instant(value):return datetime.fromisoformat(value.replace("Z","+00:00"))
def sha(raw):return hashlib.sha256(raw).hexdigest()
def native_rows(variant):
    if variant=="sparse":return SPARSE
    if variant=="dense":return tuple((f"dense-{n:03}","0","1","0%","4") for n in range(1,56))
    if variant=="one":return SPARSE[:1]
    if variant=="empty":return ()
    raise AssertionError("Unknown sealed synthetic fixture")
def body_page(cfg,variant="sparse",*,kind="OVERALL",days=90,back=2,final=True,country=None,device=None,page_equals=None):
    rows=native_rows(variant);out=io.StringIO(newline="");writer=csv.writer(out,lineterminator="\n")
    overall=kind=="OVERALL";writer.writerow(("Page","Clicks","Impressions","CTR")+(("Position",) if overall else ()))
    for suffix,c,i,ctr,p in rows:writer.writerow((PRIVATE_PREFIX+suffix,c,i,ctr)+((p,) if overall else ()))
    raw=out.getvalue().encode("ascii");end=datetime.now(PACIFIC).date()-timedelta(days=back)
    return raw,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":kind,
       "startDate":(end-timedelta(days=days-1)).isoformat(),"endDate":end.isoformat(),"country":country,
       "device":device,"pageEquals":page_equals,"ownerDeclaredFinal":final,"confirmOnlyDeclaredFilters":True,
       "locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
       "columnMap":{"page":0,"clicks":1,"impressions":2,"ctr":3,"position":4 if overall else None},
       "fileBase64":base64.b64encode(raw).decode("ascii")}
def verify_page_receipt(receipt,raw,body,variant):
    rows=native_rows(variant)
    assert receipt["rawFileSha256"]==sha(raw) and receipt["rawFileBytes"]==len(raw)
    assert receipt["rowCount"]==len(rows)==len(receipt["rows"]) and receipt["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
    assert receipt["populationCoverageKnown"] is False and receipt["authorizesMetricPass"] is False
    for field in ("scope","searchType","startDate","endDate","ownerDeclaredFinal"):assert receipt[field]==body[field]
    for field in ("country","device"):assert receipt.get(field)==body[field]
    assert receipt.get("pageEqualsSha256")==(sha(body["pageEquals"].encode("ascii")) if body["pageEquals"] is not None else None)
    for n,(actual,(suffix,c,i,ctr,p)) in enumerate(zip(receipt["rows"],rows),1):
        assert actual["ordinal"]==n and actual["urlSha256"]==sha((PRIVATE_PREFIX+suffix).encode("ascii"))
        assert actual["clicks"]==(None if c in ("0","~","-") else int(c))
        assert actual["impressions"]==(None if i in ("0","~","-") else int(i))
        assert ("CLICKS" in actual["zeroEncoded"])==(c=="0")
        assert ("IMPRESSIONS" in actual["zeroEncoded"])==(i=="0")
def expected_pairs(variant):
    if variant=="sparse":return [(1,4,1,False),(4,1,None,True),(5,9,None,False)]
    if variant=="dense":return [(n,56-n,1,False) for n in range(1,56)]
    raise AssertionError("No positive fixture expected")
with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block",accept_downloads=True)
        blocked,leaks,ui_posts,page_details=[],[],[],[]
        project=plan_path=run_path=page_commit=open_path=config_path=har_commit=None
        viewer=False;allow_ui=None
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
                if (page_commit and u.path.startswith(page_commit+"/")) or (open_path and u.path.startswith(open_path+"/")) or (har_commit and u.path.startswith(har_commit+"/")):page_details.append(u.path)
                route.continue_();return
            if req.method=="POST" and u.path in (plan_path,run_path):
                if viewer or u.path!=allow_ui or u.query:
                    blocked.append("unexpected stored mutation");route.abort();return
                assert req.headers.get("x-workspace-id")==workspace
                ui_posts.append((u.path,req.headers.get("idempotency-key"),req.post_data_json))
                route.continue_();return
            if req.method=="POST" and u.path in ("/login","/api/v1/projects",config_path):
                route.continue_();return
            blocked.append("unexpected mutation");route.abort()
        context.route("**/*",local_only);page=context.new_page()
        def guard(text):
            if any(term in text for term in private):leaks.append("raw fixture in browser output")
        page.on("console",lambda m:guard(m.text));page.on("pageerror",lambda e:guard(str(e)))
        page.goto(base+"/",wait_until="domcontentloaded");page.get_by_role("link",name="Войти",exact=True).click()
        page.locator("input[name=username]").fill("fixture-owner");page.locator("input[name=password]").fill(os.environ["ADOPS_DEV_PASSWORD"]);page.locator("button[type=submit]").click()
        expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
        page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace)
        page.get_by_label("Название",exact=True).fill(project_name);page.get_by_label("Адрес сайта",exact=True).fill("https://example.com/")
        page.get_by_role("button",name="Создать проект",exact=True).click()
        expect(page.get_by_role("heading",name=project_name,exact=True)).to_be_visible(timeout=20000)
        selector=page.get_by_role("combobox",name="Проект",exact=True)
        option=selector.locator("option").filter(has_text=re.compile(rf"^{re.escape(project_name)} · версия 1$"));expect(option).to_have_count(1)
        p=option.get_attribute("value");assert p and re.fullmatch(r"[a-f0-9-]{36}",p)
        project="/api/v1/projects/"+p;plan_path=project+"/stored-import-plans";run_path=project+"/stored-import-runs";config_path=project+"/config-versions"
        page_preview=project+"/gsc-page-import-previews";page_commit=project+"/gsc-page-imports"
        query_preview=project+"/gsc-query-import-previews";query_commit=project+"/gsc-query-imports"
        open_path=project+"/openseo-imports";har_preview=project+"/har-http-comparison-import-previews";har_commit=project+"/har-http-comparison-imports"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            assert endpoint.startswith("/api/v1/")
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (page_preview,page_commit,query_preview,query_commit,har_preview,har_commit,plan_path,run_path)
            csrf=read("/api/v1/csrf");h={**headers,csrf["headerName"]:csrf["token"],"Content-Type":"application/json"}
            if key:h["Idempotency-Key"]=key
            response=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000)
            actual=response.status;obj=response.json()
            if actual not in (status if isinstance(status,tuple) else (status,)):
                got=obj.get("code") if isinstance(obj,dict) else None
                if not isinstance(got,str) or not re.fullmatch(r"[A-Z0-9_]{1,80}",got):got="UNAVAILABLE"
                raise AssertionError(f"Local fixture expected HTTP {status}, got {actual} {got}")
            return obj
        cfg=read(project)["configVersionId"];assert read(page_commit)=={"items":[],"total":0} and read(run_path)=={"items":[],"total":0}
        actor=read("/api/v1/me")["username"];assert actor=="fixture-owner"
        def sql_fixture(filename,iid,**options):
            helper=Path(__file__).parent/"fixtures"/filename
            cmd=["docker","compose","--project-name",os.environ["COMPOSE_PROJECT_NAME"],"exec","-T","db","psql","-qAt","-U","adops_ci","-d","adops_ci",
                "-v","workspace="+workspace,"-v","project="+p,"-v","config="+cfg,"-v","owner="+actor,"-v","import_id="+iid,"-v","fixture_token=V083_LOCAL_SYNTHETIC_ONLY"]
            for k,v in options.items():cmd+=["-v",k+"="+v]
            completed=subprocess.run(cmd+["-f","/dev/stdin"],input=helper.read_bytes(),capture_output=True,timeout=60)
            assert completed.returncode==0,"Local guarded V083 SQL fixture failed"
            return completed.stdout.decode().strip()
        def open_import(variant):
            iid=str(uuid.uuid4())
            assert sql_fixture("v083_openseo_receipt.sql",iid,fixture_variant=variant).splitlines()[-1]==iid
            row=read(open_path+"/"+iid)
            assert row["importId"]==iid and row["status"]=="COMPLETED" and row["configVersionId"]==cfg
            receipt=row["result"]
            order=tuple(f"dense-{n:03}" for n in range(55,0,-1)) if variant=="dense" else OPEN_SPARSE
            assert receipt["pagesCoverage"]=={"state":"COMPLETE_RETAINED","total":len(order),"returned":len(order)}
            assert len(receipt["pages"])==len(order) and len(receipt["sources"])==4
            assert [r["urlSha256"] for r in receipt["pages"]]==[sha((PRIVATE_PREFIX+x).encode("ascii")) for x in order]
            assert len({r["idSha256"] for r in receipt["pages"]})==len(order)
            if variant!="dense":
                assert receipt["pages"][1]["urlSha256"]==receipt["pages"][4]["urlSha256"]
                assert receipt["pages"][1]["statusCode"]==200 and receipt["pages"][4]["statusCode"]==404
                assert receipt["pages"][4]["indexable"] is True and receipt["pages"][4]["fetchClass"]=="ERROR"
            assert all(term not in json.dumps(row) for term in private)
            return row,receipt
        first_open,open_receipt=open_import("fresh");stale_open,stale_receipt=open_import("stale");dense_open,dense_receipt=open_import("dense")
        preview_count=0
        def upload_page(variant="sparse",**kwargs):
            global preview_count
            raw,body=body_page(cfg,variant,**kwargs)
            preview_count+=1
            assert preview_count<=10,"V018 preview rolling quota must not be exceeded"
            preview=post(page_preview,body);verify_page_receipt(preview["result"],raw,body,variant)
            imported=post(page_commit,{"previewId":preview["previewId"],"previewHash":preview["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
            assert imported["result"]==preview["result"] and imported["configVersionId"]==cfg and imported["status"]=="COMPLETED"
            assert imported["importId"]!=preview["previewId"] and imported["previewId"]==preview["previewId"]
            assert all(term not in json.dumps(imported) for term in private)
            return imported
        first=upload_page()
        ai=upload_page("one",kind="GENERATIVE_AI");short=upload_page("one",days=89)
        nonfinal=upload_page("one",final=False);old_age=upload_page("one",back=40)
        filter_country=upload_page("one",country="USA");filter_device=upload_page("one",device="DESKTOP")
        filter_page=upload_page("one",page_equals=PRIVATE_PREFIX+"one")
        no_rows=upload_page("empty");dense=upload_page("dense");assert preview_count==10
        def ref(kind,row):return {"source":kind,"importId":row["importId"]}
        ref_page=ref(source,first);ref_open=ref(open_source,first_open)
        end=datetime.now(PACIFIC).date()-timedelta(days=2)
        query=("Query,Clicks,Impressions,CTR,Position\n"+raw_query+",1,20,5%,40\n").encode("ascii")
        qpv=post(query_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(end-timedelta(days=89)).isoformat(),"endDate":end.isoformat(),"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(query).decode("ascii")})
        q=post(query_commit,{"previewId":qpv["previewId"],"previewHash":qpv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        ref_query=ref(query_source,q)
        # Exact sealed synthetic V081 HAR with fresh times, not an acquired report.
        raw_h,manifest_h=read_fixture("primary");native_h=json.loads(raw_h)
        origin_time=min(instant(e["startedDateTime"]) for e in native_h["log"]["entries"])
        shift=int((datetime.now(timezone.utc)-timedelta(days=1,minutes=5)-origin_time).total_seconds()*1000)
        shifted_h,unchanged_h,masked_h=derive_fixture("primary",shift)
        assert unchanged_h==manifest_h and len(shifted_h)==len(raw_h)
        mask_h=json.loads(masked_h);assert mask_h["counts"]["retainedPairCount"]==2
        hprev=post(har_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(masked_h).decode("ascii"),
            "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
        hrow=post(har_commit,{"previewId":hprev["previewId"],"previewHash":hprev["previewHash"],"confirmImport":True},str(uuid.uuid4()))
        assert hrow["receipt"]==hprev["receipt"] and hrow["receipt"]["pairs"]==mask_h["pairs"]
        ref_h=ref(H,hrow)
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.locator("#stored-source-gsc_page_csv");open_chooser=stored.locator("#stored-source-openseo")
        def open_stored():
            if opener.is_visible():opener.click()
        def open_rules():
            part=stored.locator("details").filter(has=page.get_by_text("Выбор правил каталога",exact=True));expect(part).to_have_count(1)
            if part.get_attribute("open") is None:part.locator("summary").click()
        def reselect():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace)
            selector.select_option(value=p)
            expect(page.get_by_role("heading",name=project_name,exact=True)).to_be_visible(timeout=20000)
        def request(rules,sources,age=30):
            return {"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":rules,"sourceImports":sources,"maxAgeDays":age,"importantUrlSha256":[]}
        def scenario(rules,sources,age=30):
            plan=post(plan_path,request(rules,sources,age));key=str(uuid.uuid4())
            run=post(run_path,{"planId":plan["planId"],"planHash":plan["planHash"]},key)
            assert sorted((x["source"],x["importId"]) for x in plan["sources"])==sorted((x["source"],x["importId"]) for x in sources)
            assert plan["ruleIds"]==sorted(rules)
            return plan,run,key
        def parts(runid):
            rr=read(run_path+"/"+runid+"/rules")["items"];ev=read(run_path+"/"+runid+"/evidence")["items"]
            byid={e["evidenceId"]:e for e in ev}
            assert len(byid)==len(ev)==len({(e["source"],e["importId"],e["kind"],e["ordinal"]) for e in ev})
            assert set(i for r in rr for i in r["evidenceIds"])==set(byid)
            assert all(term not in json.dumps((rr,ev),ensure_ascii=False) for term in private)
            return rr,ev,byid
        def verify(plan,run,reason=pos,imported=first,op=first_open,oreceipt=open_receipt,variant="sparse",extras=()):
            assert plan["evaluatorRevision"]==run["evaluatorRevision"]==revision
            assert run["verdictCounts"]["PASS"]==0 and run["quality"] is None
            rr,ev,byid=parts(run["runId"]);r=next(x for x in rr if x["ruleId"]=="N-12")
            assert set(r)=={"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount"}
            assert r["status"]=="COMPLETED" and r["complete"] is False
            assert r["reasonCodes"]==[reason] and r["missingSources"]==sorted(missing+list(extras))
            linked=r["evidenceIds"];assert len(set(linked))==len(linked)
            if reason==pos:
                expected=expected_pairs(variant);prefix=expected[:50];receipt=imported["result"]
                gs=next(s for s in plan["sources"] if s["source"]==source);osnap=next(s for s in plan["sources"] if s["source"]==open_source)
                assert gs["importId"]==imported["importId"] and gs["freshness"]=="FRESH" and gs["scope"]=="OVERALL" and gs["searchType"]=="WEB"
                assert osnap["importId"]==op["importId"] and osnap["freshness"]=="FRESH"
                assert instant(osnap["observationAt"])==instant(oreceipt["metadata"]["completedAt"])
                assert gs["ownerDeclaredFinal"] is True and "rows" not in gs
                end=report_end(receipt["endDate"]);assert instant(gs["observationAt"])==instant(end)
                assert r["verdict"]=="PARTIAL" and len(linked)==2*len(prefix) and r["matchedEvidenceCount"]==2*len(expected)
                assert r["omittedEvidenceCount"]==2*(len(expected)-len(prefix))
                for n,(g,o,imp,zero) in enumerate(prefix):
                    a,b=(byid[i] for i in linked[2*n:2*n+2]);common={"evidenceId","source","importId","kind","ordinal","normalizedSha256"}
                    assert set(a)==common|{"sourceTrust","gscN12PageRow"} and set(b)==common|{"openSeoN12PageRow"}
                    assert (a["kind"],a["source"],a["importId"],a["ordinal"])==(gkind,source,imported["importId"],g)
                    assert (b["kind"],b["source"],b["importId"],b["ordinal"])==(okind,open_source,op["importId"],o)
                    assert a["normalizedSha256"]==gs["normalizedSha256"] and a["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
                    assert b["normalizedSha256"]==osnap["normalizedSha256"]
                    assert a["gscN12PageRow"]=={"pageOrdinal":g,"openSeoPageOrdinal":o,"clicks":None,"clicksZeroEncoded":True,
                        "impressions":imp,"impressionsZeroEncoded":zero,"startDate":receipt["startDate"],"endDate":receipt["endDate"],
                        "reportEndAt":end,"ownerDeclaredFilterFree":True}
                    t=b["openSeoN12PageRow"]
                    assert set(t)=={"pageOrdinal","gscPageOrdinal","statusCode","fetchClass","sameDomain","providerReportedIndexable","auditCompletedAt"}
                    assert {k:v for k,v in t.items() if k!="auditCompletedAt"}=={"pageOrdinal":o,"gscPageOrdinal":g,
                        "statusCode":200,"fetchClass":"OK","sameDomain":True,"providerReportedIndexable":True}
                    assert instant(t["auditCompletedAt"])==instant(osnap["observationAt"])
            else:
                assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==r["omittedEvidenceCount"]==0 and not linked
            assert set(linked)=={e["evidenceId"] for e in ev if e["kind"] in (gkind,okind)}
            assert all(set(linked).isdisjoint(other["evidenceIds"]) for other in rr if other["ruleId"]!="N-12")
            return rr,ev
        pair_label="Сохранённые наблюдения GSC и OpenSEO (N-12)"
        def section(container=result):
            return container.get_by_label(pair_label,exact=True).filter(visible=True)
        restricted=[first["result"]["propertySha256"],first["result"]["rawFileSha256"],
            *[r["urlSha256"] for r in first["result"]["rows"]],
            *[r["urlSha256"] for r in open_receipt["pages"]],*[r["idSha256"] for r in open_receipt["pages"]]]
        def visible(plan,run,container=result):
            panel=section(container)
            expect(panel).to_have_count(1,timeout=20000);expect(panel).to_be_visible(timeout=20000)
            expect(panel.get_by_test_id("n12-counts")).to_have_text("Сохранённые подходящие пары: 3; показано 3; не показано 0.")
            cards=panel.get_by_test_id("n12-pair");expect(cards).to_have_count(3)
            for n,(g,o,imp,zero) in enumerate(expected_pairs("sparse")):
                card=cards.nth(n)
                expect(card.get_by_text(f"Сохранённое наблюдение: строки GSC #{g} и OpenSEO #{o}",exact=True)).to_be_visible()
                expect(card.get_by_text("Ноль кликов закодирован в сохранённой выгрузке; фактическое значение неизвестно.",exact=True)).to_be_visible()
                impressions=str(imp) if imp is not None else "ноль закодирован; фактическое значение неизвестно" if zero else "значение отсутствует"
                expect(card.get_by_text("Показы по отчёту: "+impressions,exact=True)).to_be_visible()
                period=card.get_by_text(re.compile(r"^Период \(PT, 90 дней включительно\):"))
                expect(period).to_be_visible();pt=(datetime.fromisoformat(first["result"]["endDate"]).date()+timedelta(days=1)).isoformat()+" 00:00"
                assert pt in period.inner_text() and report_end(first["result"]["endDate"]) in period.inner_text()
                assert "Владелец заявил отсутствие иных фильтров." in period.inner_text()
                completed=card.get_by_text(re.compile(r"^Сохранённый аудит от "))
                expect(completed).to_be_visible()
                match=re.fullmatch(r"Сохранённый аудит от (\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,6})?Z) \(UTC\)",completed.inner_text())
                assert match and instant(match.group(1))==instant(open_receipt["metadata"]["completedAt"])
                assert "HTTP 200 · OK · в заявленном домене · указана индексируемой провайдером." in card.inner_text()
                assert "не подтверждение индексации Google, canonical или noindex; не проверяет текущую доступность." in card.inner_text()
            txt=panel.inner_text()
            assert "Разные даты наблюдений не означают причинную связь." in txt
            assert all(term not in txt for term in [*private,*restricted])
            for snap in plan["sources"]:assert snap["normalizedSha256"][:12] not in txt
        def ui_scenario(mixed=False):
            global allow_ui
            posts_before=len(ui_posts);details_before=len(page_details)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^N-12 ·")).check()
            if mixed:stored.get_by_role("checkbox",name=re.compile(r"^F-09 ·")).check()
            expect(chooser).to_have_value("");expect(open_chooser).to_have_value("");expect(prepare).to_be_disabled()
            expect(chooser.locator("option[value='"+first["importId"]+"']")).to_have_count(1,timeout=20000)
            expect(open_chooser.locator("option[value='"+first_open["importId"]+"']")).to_have_count(1,timeout=20000)
            chooser.select_option(first["importId"]);expect(prepare).to_be_disabled()
            open_chooser.select_option(first_open["importId"]);expect(prepare).to_be_enabled(timeout=20000)
            assert len(ui_posts)==posts_before and len(page_details)==details_before
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json()
            expected_rules=sorted(["N-12"]+(["F-09"] if mixed else []))
            assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==expected_rules and not frozen["unsupportedRuleIds"]
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            assert response.value.status==201,f"Local N12 UI launch expected HTTP 201, got {response.value.status}"
            run=response.value.json()
            assert len(ui_posts)==posts_before+2
            assert sorted(ui_posts[posts_before][2]["sourceImports"],key=lambda s:s["source"])==sorted([ref_page,ref_open],key=lambda s:s["source"])
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            rr,ev=verify(frozen,run);visible(frozen,run)
            assert read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            assert len(page_details)==details_before
            return frozen,run,key,rr,ev
        reselect();frozen,run,frozen_key,first_rr,first_ev=ui_scenario()
        rid=run["runId"];before_runs=read(run_path);reselect()
        assert len(first_ev)==6 and read(run_path)==before_runs and len(ui_posts)==2
        mixed_plan,mixed_run,_,mix_rr,mix_ev=ui_scenario(mixed=True)
        assert len(ui_posts)==4
        old_plan,old_run,old_key=scenario(["F-09"],[ref_page,ref_open])
        old_rr,old_ev,old_by=parts(old_run["runId"])
        assert old_plan["evaluatorRevision"]=="stored-import-evaluator-v35" and old_rr[0]["verdict"]=="PARTIAL"
        def comparable(r,by):
            return ({k:v for k,v in r.items() if k!="evidenceIds"},[{k:v for k,v in by[i].items() if k!="evidenceId"} for i in r["evidenceIds"]])
        assert comparable(old_rr[0],old_by)==comparable(next(x for x in mix_rr if x["ruleId"]=="F-09"),{e["evidenceId"]:e for e in mix_ev})
        assert {(e["source"],e["importId"],e["ordinal"]) for e in mix_ev if e["kind"] in (gkind,okind)} & {(e["source"],e["importId"],e["ordinal"]) for e in mix_ev if e["kind"] in ("GSC_F09_PAGE_ROW","OPENSEO_F09_PAGE_ROW")}
        assert len(mix_ev)==len(old_ev)+6
        # The exact old V39 source selector and typed result remain unchanged in V40 mixed.
        hplan,hrun,hkey=scenario(["M-24","M-X3"],[ref_h]);hrr,hev,hby=parts(hrun["runId"])
        assert hplan["evaluatorRevision"]=="stored-import-evaluator-v39" and len(hev)==2 and all(r["verdict"]=="PARTIAL" for r in hrr)
        hp,hr,_=scenario(["N-12","M-24","M-X3"],[ref_page,ref_open,ref_h]);h_mix_rr,h_mix_ev=verify(hp,hr)
        for previous in hrr:assert comparable(previous,hby)==comparable(next(x for x in h_mix_rr if x["ruleId"]==previous["ruleId"]),{e["evidenceId"]:e for e in h_mix_ev})
        hp0,hr0,_=scenario(["N-12","M-24","M-X3"],[ref_h]);verify(hp0,hr0,absent,extras=["OWNER_SELECTED_GSC_PAGE_REPORT","OWNER_SELECTED_OPENSEO_AUDIT"])
        # Retain-first Q candidate matrix: N01 query source survives all projections.
        query_plan,query_run,query_key=scenario(["N-01"],[ref_query]);qrr,qev,qby=parts(query_run["runId"])
        negative_views=[]
        for refs,extras in (([ref_query],["OWNER_SELECTED_GSC_PAGE_REPORT","OWNER_SELECTED_OPENSEO_AUDIT"]),([ref_query,ref_page],["OWNER_SELECTED_OPENSEO_AUDIT"]),([ref_query,ref_open],["OWNER_SELECTED_GSC_PAGE_REPORT"])):
            np,nr,_=scenario(["N-12","N-01"],refs);rr,ev=verify(np,nr,absent,extras=extras);negative_views.append((nr,absent))
            assert comparable(qrr[0],qby)==comparable(next(x for x in rr if x["ruleId"]=="N-01"),{e["evidenceId"]:e for e in ev})
        np,nr,_=scenario(["N-12","N-01"],[ref_page,ref_open,ref_query]);rr,ev=verify(np,nr)
        assert comparable(qrr[0],qby)==comparable(next(x for x in rr if x["ruleId"]=="N-01"),{e["evidenceId"]:e for e in ev})
        for imported,reason,extras in (
            (ai,scope,["GSC_WEB_OVERALL_PAGE_SCOPE"]),
            (short,incomplete,["COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD"]),
            (nonfinal,incomplete,["COMPLETE_90_DAY_OWNER_DECLARED_GSC_PERIOD"]),
            (filter_country,filtered,["GSC_FILTER_FREE_OWNER_DECLARATION"]),
            (filter_device,filtered,["GSC_FILTER_FREE_OWNER_DECLARATION"]),
            (filter_page,filtered,["GSC_FILTER_FREE_OWNER_DECLARATION"]),
            (old_age,stale,["FRESH_GSC_PAGE_REPORT"]),
            (no_rows,empty,["RETAINED_N12_ENCODED_ZERO_PAGE_PAIRS"])):
            np,nr,_=scenario(["N-12"],[ref(source,imported),ref_open]);verify(np,nr,reason,imported,extras=extras);negative_views.append((nr,reason))
        np,nr,_=scenario(["N-12"],[ref_page,ref(open_source,stale_open)]);verify(np,nr,stale,op=stale_open,oreceipt=stale_receipt,extras=["FRESH_OPENSEO_AUDIT"]);negative_views.append((nr,stale))
        dp,dr,_=scenario(["N-12"],[ref(source,dense),ref(open_source,dense_open)])
        dense_rr,dense_ev=verify(dp,dr,imported=dense,op=dense_open,oreceipt=dense_receipt,variant="dense")
        assert len(dense_ev)==100 and dense_rr[0]["matchedEvidenceCount"]==110 and dense_rr[0]["omittedEvidenceCount"]==10
        for refs in ([],[ref_page],[ref_open],[ref_page,ref_open,ref_query]):
            assert post(plan_path,request(["N-12"],refs),status=400)["code"]=="INVALID_REQUEST"
        for source_kind in (source,open_source):
            unavailable_response=post(plan_path,request(["N-12","N-01"],[ref_query,{"source":source_kind,"importId":str(uuid.uuid4())}]),status=409)
            assert unavailable_response["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        # Corrupt exactly the committed synthetic OpenSEO result, also when the old
        # selector projects it away; finally restore the canonical digest.
        before_runs=read(run_path)
        try:
            sql_fixture("v083_openseo_corruption.sql",first_open["importId"],fixture_mode="corrupt")
            corrupt_response=post(plan_path,request(["N-12","N-01"],[ref_query,ref_page,ref_open]),status=500)
            assert corrupt_response["code"]=="INVALID_STORED_SOURCE"
            missing_response=post(plan_path,request(["N-12","N-01"],[ref_query,ref_open]),status=500)
            assert missing_response["code"]=="INVALID_STORED_SOURCE"
            for endpoint in (plan_path+"/"+frozen["planId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
                bad=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
                assert bad.status==500 and bad.json()["code"]=="INVALID_STORED_SOURCE"
                assert all(term not in json.dumps(bad.json()) for term in [*private,*restricted])
        finally:
            sql_fixture("v083_openseo_corruption.sql",first_open["importId"],fixture_mode="restore")
        assert read(run_path)==before_runs and verify(frozen,run)==(first_rr,first_ev)
        detail_count=len(page_details);reselect();open_stored()
        assert read(run_path)==before_runs and len(ui_posts)==4
        # One rendered representative per negative reason; all finite branches above used actual API.
        shown=set()
        for nr,reason in negative_views:
            if reason in shown:continue
            shown.add(reason)
            stored.get_by_role("button",name=re.compile(re.escape(nr["runId"])+"$")).click()
            panel=section()
            expect(panel.get_by_text(labels[reason],exact=True)).to_be_visible(timeout=20000)
            expect(panel.get_by_test_id("n12-pair")).to_have_count(0)
            expect(panel.get_by_text("Отсутствие сохранённой пары не доказывает отсутствия страниц или трафика.",exact=True)).to_be_visible()
        assert shown=={absent,scope,incomplete,filtered,stale,empty}
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        assert len(page_details)==detail_count
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        new_cfg=read(project)["configVersionId"];assert new_cfg!=cfg
        assert post(plan_path,{**request(["N-12"],[ref_page,ref_open]),"configVersionId":new_cfg},status=409)["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        assert post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_key)==run
        assert post(run_path,{"planId":old_plan["planId"],"planHash":old_plan["planHash"]},old_key)==old_run
        assert post(run_path,{"planId":hplan["planId"],"planHash":hplan["planHash"]},hkey)==hrun
        assert post(run_path,{"planId":query_plan["planId"],"planHash":query_plan["planHash"]},query_key)==query_run
        assert read(plan_path+"/"+frozen["planId"])==frozen and verify(frozen,run)==(first_rr,first_ev)
        assert read(plan_path+"/"+old_plan["planId"])==old_plan and parts(old_run["runId"])[:2]==(old_rr,old_ev)
        assert read(run_path)==before_runs
        dash=page.get_by_role("region",name="Сводный аудит",exact=True)
        dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click()
        sel=dash.locator("#summary-stored")
        expect(sel.locator("option[value='"+rid+"']")).to_have_count(1,timeout=20000);expect(sel).to_have_value("")
        sel.select_option(rid);dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click()
        expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        visible(frozen,run,dash)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        download_path=downloaded.value.path();assert download_path is not None
        dump=download_path.read_text();snapshot=json.loads(dump);assert snapshot["schemaVersion"] in ("adops-dashboard-v8","adops-dashboard-v9")
        index=snapshot["stored"];assert index["run"]["coverage"]=={"numerator":0,"denominator":1,"value":0} and index["run"]["quality"] is None
        assert index["rules"][0]["ruleId"]=="N-12" and index["rules"][0]["evidenceIds"]==first_rr[0]["evidenceIds"] and len(index["evidence"])==6
        expected_export={e["evidenceId"]:{**{k:v for k,v in e.items() if k!="normalizedSha256"},"sourceTrust":e.get("sourceTrust")} for e in first_ev}
        assert {e["evidenceId"]:e for e in index["evidence"]}==expected_export
        for term in ('"urlSha256"','"idSha256"','"rawFileSha256"','"propertySha256"','"receipt"','"expectedDomain"',*private,*restricted):assert term not in dump
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(open_chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (page_commit+"/"+first["importId"],open_path+"/"+first_open["importId"],plan_path+"/"+frozen["planId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        cap=read("/api/v1/catalog/versions/current/evaluation-paths/v2")
        assert cap["supportedEvaluationPathCount"]==115 and cap["storedImport"]["revision"]=="stored-import-evaluator-v41" and "N-12" in cap["storedImport"]["ruleIds"]
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        assert not blocked and not leaks and len(ui_posts)==4 and len(page_details)==detail_count
        print("Browser S6ar actual V018 native and V015 normal guarded lifecycle, explicit N12/N12+F09 UI, sparse reciprocal pairs 1↔4,4↔1,5↔9, dense 55/50, finite outcomes/strict 400/409/500 restored, V39/H/no-H and prior N01 equality, F5/replay/masked dashboard+export/mock viewer PASS; no provider/target navigation.")
    finally:browser.close()
