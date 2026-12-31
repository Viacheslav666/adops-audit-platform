"""V077 actual isolated loopback browser, native V018 CSV + V015 normal guarded SQL lifecycle.
No successful evaluator mock: source join, frozen references, results and export are actual API.
Independent Java connector test executes local raw JSON-RPC parser/worker. This SQL fixture does not.
"""
import base64,json,os,re,subprocess,time,uuid
from datetime import datetime,timedelta
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
from synthetic_gsc_openseo_pair_fixture import owner_body,expected_pairs,verify_receipt,PRIVATE_PREFIX,PACIFIC,report_end
if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_F09_PAGE_PAIRS_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="V077 Synthetic Fixture "+str(time.time_ns())
source="GSC_PAGE_CSV";open_source="OPENSEO";query_source="GSC_QUERY_CSV"
revision="stored-import-evaluator-v35";gkind="GSC_F09_PAGE_ROW";okind="OPENSEO_F09_PAGE_ROW"
pos="RETAINED_F09_PAGE_PAIRS";absent="OWNER_SELECTED_F09_SOURCES_REQUIRED"
scope="F09_GSC_SCOPE_INCOMPATIBLE";incomplete="F09_GSC_PERIOD_NOT_DECLARED_COMPLETE"
stale="F09_FRESH_SOURCES_REQUIRED";empty="NO_RETAINED_F09_PAGE_PAIR"
labels={absent:"Выберите сохранённые отчёт GSC PAGE и аудит OpenSEO.",
        scope:"В выбранном отчёте GSC не заявлены WEB и OVERALL.",
        incomplete:"Период GSC не заявлен завершённым или не завершился к моменту сохранения.",
        stale:"Не хватает свежих закреплённых источников.",
        empty:"Нет подходящих сохранённых пар, это не означает отсутствия подходящих страниц."}
missing=["CONTENT_GAP_INSPECTION","CONTROLLED_PERIOD_COMPARISON","GA4_ORGANIC_LANDING_KEY_EVENTS",
         "INDEPENDENT_GSC_VERIFICATION","INTENT_ALIGNMENT_EVIDENCE","LIVE_INTEGRATION_VERIFICATION","URL_VARIANT_REVIEW"]
raw_query="synthetic-v077-private-query"
private=(PRIVATE_PREFIX,raw_query)
def instant(value):return datetime.fromisoformat(value.replace("Z","+00:00"))
with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block",accept_downloads=True)
        blocked,leaks,ui_posts,page_details=[],[],[],[]
        project=plan_path=run_path=page_commit=open_path=config_path=None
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
                if (page_commit and u.path.startswith(page_commit+"/")) or (open_path and u.path.startswith(open_path+"/")):page_details.append(u.path)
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
        open_path=project+"/openseo-imports"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            assert endpoint.startswith("/api/v1/")
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (page_preview,page_commit,query_preview,query_commit,plan_path,run_path)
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
            cmd=["docker","compose","exec","-T","db","psql","-qAt","-U",os.environ.get("POSTGRES_USER","adops_dev"),"-d",os.environ.get("POSTGRES_DB","adops"),
                "-v","workspace="+workspace,"-v","project="+p,"-v","config="+cfg,"-v","owner="+actor,"-v","import_id="+iid,"-v","fixture_token=V077_LOCAL_SYNTHETIC_ONLY"]
            for k,v in options.items():cmd+=["-v",k+"="+v]
            completed=subprocess.run(cmd+["-f","/dev/stdin"],input=helper.read_bytes(),capture_output=True,timeout=60)
            assert completed.returncode==0,"Local guarded V077 SQL fixture failed"
            return completed.stdout.decode().strip()
        def open_import(variant):
            iid=str(uuid.uuid4())
            assert sql_fixture("v077_openseo_receipt.sql",iid,fixture_variant=variant).splitlines()[-1]==iid
            row=read(open_path+"/"+iid)
            assert row["importId"]==iid and row["status"]=="COMPLETED" and row["configVersionId"]==cfg
            receipt=row["result"]
            assert receipt["pagesCoverage"]=={"state":"COMPLETE_RETAINED","total":7,"returned":7}
            assert len(receipt["pages"])==7 and len(receipt["sources"])==4
            assert receipt["pages"][1]["urlSha256"]==receipt["pages"][2]["urlSha256"]
            assert receipt["pages"][1]["idSha256"]!=receipt["pages"][2]["idSha256"]
            assert receipt["pages"][1]["statusCode"]==200 and receipt["pages"][2]["statusCode"]==404
            assert all(term not in json.dumps(row) for term in private)
            return row,receipt
        first_open,open_receipt=open_import("fresh");stale_open,_=open_import("stale")
        def upload_page(variant="sparse",**kwargs):
            raw,body=owner_body(cfg,variant,**kwargs)
            preview=post(page_preview,body);verify_receipt(preview["result"],raw,kwargs.get("scope","OVERALL"))
            imported=post(page_commit,{"previewId":preview["previewId"],"previewHash":preview["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
            assert imported["result"]==preview["result"] and imported["configVersionId"]==cfg and imported["status"]=="COMPLETED"
            assert all(term not in json.dumps(imported) for term in private)
            return imported
        first=upload_page();ai=upload_page(scope="GENERATIVE_AI");nonfinal=upload_page(final=False)
        old_age=upload_page(back=40);no_rows=upload_page("empty");not_elapsed=upload_page(back=0)
        ref_page={"source":source,"importId":first["importId"]};ref_open={"source":open_source,"importId":first_open["importId"]}
        end=datetime.now(PACIFIC).date()-timedelta(days=2)
        query=("Query,Clicks,Impressions,CTR,Position\n"+raw_query+",1,20,5%,40\n").encode("ascii")
        qpv=post(query_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(end-timedelta(days=89)).isoformat(),"endDate":end.isoformat(),"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(query).decode("ascii")})
        q=post(query_commit,{"previewId":qpv["previewId"],"previewHash":qpv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        ref_query={"source":query_source,"importId":q["importId"]}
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
            return plan,run,key
        def parts(runid):
            rr=read(run_path+"/"+runid+"/rules")["items"];ev=read(run_path+"/"+runid+"/evidence")["items"]
            byid={e["evidenceId"]:e for e in ev}
            assert len(byid)==len(ev)==len({(e["source"],e["importId"],e["kind"],e["ordinal"]) for e in ev})
            assert set(i for r in rr for i in r["evidenceIds"])==set(byid)
            assert all(term not in json.dumps((rr,ev),ensure_ascii=False) for term in private)
            return rr,ev,byid
        def wanted(imported):
            q=imported["result"];period={"startDate":q["startDate"],"endDate":q["endDate"],"reportEndAt":report_end(q["endDate"])}
            return [{**x,**period} for x in expected_pairs()]
        def verify(plan,run,reason=pos,imported=first,extras=()):
            assert plan["evaluatorRevision"]==run["evaluatorRevision"]==revision
            assert run["verdictCounts"]["PASS"]==0 and run["quality"] is None
            rr,ev,byid=parts(run["runId"]);r=next(x for x in rr if x["ruleId"]=="F-09")
            assert set(r)=={"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount"}
            assert r["status"]=="COMPLETED" and r["complete"] is False
            assert r["reasonCodes"]==[reason] and r["missingSources"]==sorted(missing+list(extras))
            assert r["omittedEvidenceCount"]==0
            linked=r["evidenceIds"];assert len(set(linked))==len(linked)
            if reason==pos:
                expected=wanted(imported)
                gs=next(s for s in plan["sources"] if s["source"]==source);osnap=next(s for s in plan["sources"] if s["source"]==open_source)
                assert gs["importId"]==imported["importId"] and gs["freshness"]=="FRESH" and gs["scope"]=="OVERALL" and gs["searchType"]=="WEB"
                assert osnap["importId"]==first_open["importId"] and osnap["freshness"]=="FRESH"
                assert instant(osnap["observationAt"])==instant(open_receipt["metadata"]["completedAt"])
                assert gs["ownerDeclaredFinal"] is True and "rows" not in gs
                assert instant(gs["observationAt"])==instant(expected[0]["reportEndAt"])
                assert r["verdict"]=="PARTIAL" and len(linked)==r["matchedEvidenceCount"]==2*len(expected)
                for n,g in enumerate(expected):
                    a,b=(byid[i] for i in linked[2*n:2*n+2]);common={"evidenceId","source","importId","kind","ordinal","normalizedSha256"}
                    assert set(a)==common|{"sourceTrust","gscF09PageRow"} and set(b)==common|{"openSeoF09PageRow"}
                    assert a["kind"]==gkind and a["source"]==source and a["importId"]==imported["importId"]
                    assert b["kind"]==okind and b["source"]==open_source and b["importId"]==first_open["importId"]
                    assert a["normalizedSha256"]==gs["normalizedSha256"] and a["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
                    assert b["normalizedSha256"]==osnap["normalizedSha256"]
                    assert a["ordinal"]==g["pageOrdinal"] and b["ordinal"]==g["openSeoPageOrdinal"]
                    assert a["gscF09PageRow"]==g
                    o=b["openSeoF09PageRow"]
                    assert set(o)=={"pageOrdinal","gscPageOrdinal","statusCode","fetchClass","sameDomain","providerReportedIndexable","auditCompletedAt"}
                    assert {k:v for k,v in o.items() if k!="auditCompletedAt"}=={"pageOrdinal":b["ordinal"],"gscPageOrdinal":a["ordinal"],"statusCode":200,"fetchClass":"OK","sameDomain":True,"providerReportedIndexable":True}
                    assert instant(o["auditCompletedAt"])==instant(osnap["observationAt"])
            else:assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==0 and not linked
            assert set(linked)=={e["evidenceId"] for e in ev if e["kind"] in (gkind,okind)}
            assert all(set(linked).isdisjoint(other["evidenceIds"]) for other in rr if other["ruleId"]!="F-09")
            return rr,ev
        pair_label="Сохранённые наблюдения: кандидат на ручное изучение существующей страницы (F-09)"
        section=result.get_by_label(pair_label,exact=True)
        restricted=[first["result"]["propertySha256"],first["result"]["rawFileSha256"],*[r["urlSha256"] for r in first["result"]["rows"]],
            *[r["urlSha256"] for r in open_receipt["pages"]],*[r["idSha256"] for r in open_receipt["pages"]]]
        def visible(plan,run,container=section):
            expect(container).to_be_visible(timeout=20000)
            expect(container.get_by_test_id("f09-counts")).to_have_text("Сохранённые подходящие пары: 3; показано 3; не показано 0.")
            cards=container.get_by_test_id("f09-pair");expect(cards).to_have_count(3)
            for n,g in enumerate(wanted(first)):
                card=cards.nth(n);expect(card.get_by_text(f'Кандидат: строки GSC #{g["pageOrdinal"]} и OpenSEO #{g["openSeoPageOrdinal"]}',exact=True)).to_be_visible()
                expect(card.get_by_text(re.compile(re.escape(g["reportEndAt"])))).to_be_visible()
                completed_line=card.get_by_text(re.compile(r"^Сохранённый аудит от "))
                expect(completed_line).to_be_visible()
                match=re.fullmatch(r"Сохранённый аудит от (\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,6})?Z) \(UTC\)",completed_line.inner_text())
                assert match and instant(match.group(1))==instant(open_receipt["metadata"]["completedAt"])
                text=card.inner_text()
                assert "HTTP 200 · OK · указана индексируемой провайдером · в заявленном домене." in text
                assert "Не означает индексацию Google." in text and "Период (PT):" in text
                assert (datetime.fromisoformat(g["endDate"]).date()+timedelta(days=1)).isoformat()+" 00:00" in text
                clicks=("Ноль закодирован владельцем (не подтверждённое нулевое значение)" if g["clicksZeroEncoded"] else "Нет данных" if g["clicks"] is None else str(g["clicks"]))
                assert "клики: "+clicks in text and "показы: "+str(g["impressions"]) in text
                assert all(term not in text for term in [*private,*restricted])
                for snap in plan["sources"]:assert snap["normalizedSha256"][:12] not in text
        def ui_scenario(mixed=False):
            global allow_ui
            posts_before=len(ui_posts);details_before=len(page_details)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^F-09 ·")).check()
            if mixed:stored.get_by_role("checkbox",name=re.compile(r"^S-06 ·")).check()
            expect(chooser).to_have_value("");expect(open_chooser).to_have_value("");expect(prepare).to_be_disabled()
            expect(chooser.locator("option[value='"+first["importId"]+"']")).to_have_count(1,timeout=20000)
            expect(open_chooser.locator("option[value='"+first_open["importId"]+"']")).to_have_count(1,timeout=20000)
            chooser.select_option(first["importId"])
            if not mixed:expect(prepare).to_be_disabled()
            open_chooser.select_option(first_open["importId"]);expect(prepare).to_be_enabled(timeout=20000)
            assert len(ui_posts)==posts_before and len(page_details)==details_before
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json()
            expected_rules=sorted(["F-09"]+(["S-06"] if mixed else []))
            assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==expected_rules and not frozen["unsupportedRuleIds"]
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            if response.value.status!=201:
                # Redacted diagnostics only: never emit the response body or source identifiers.
                known_codes={"CONFIG_STALE","IDEMPOTENCY_CONFLICT","INVALID_EVALUATOR_EVIDENCE","INVALID_EVALUATOR_RESULT",
                    "INVALID_EVALUATOR_WITNESS","INVALID_STORED_PLAN","INVALID_STORED_RESULT","INVALID_STORED_REVISION",
                    "INVALID_STORED_RUN","INVALID_STORED_SOURCE","PROJECT_NOT_FOUND","SOURCE_IMPORT_UNAVAILABLE",
                    "STORED_DECODING_ERROR","STORED_ENCODING_ERROR","STORED_PLAN_ALREADY_USED","STORED_PLAN_MISMATCH",
                    "STORED_PLAN_NOT_FOUND","STORED_PLAN_STALE","STORED_RUN_NOT_FOUND","STORED_SOURCE_MISMATCH",
                    "WORKSPACE_ACCESS_DENIED","INTERNAL_ERROR","SERVICE_UNAVAILABLE","REQUEST_TIMEOUT"}
                try:error=response.value.json()
                except ValueError:error=None
                code=error.get("code") if isinstance(error,dict) else None
                if not isinstance(code,str) or code not in known_codes:code="UNRECOGNIZED"
                raise AssertionError(f"Local F09 UI launch expected HTTP 201, got {response.value.status} {code}")
            assert response.value.status==201;run=response.value.json()
            assert len(ui_posts)==posts_before+2
            assert sorted(ui_posts[posts_before][2]["sourceImports"],key=lambda s:s["source"])==sorted([ref_page,ref_open],key=lambda s:s["source"])
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            rr,ev=verify(frozen,run);visible(frozen,run)
            if mixed:
                other=next(r for r in rr if r["ruleId"]=="S-06")
                assert other["verdict"]=="NO_DATA" and other["reasonCodes"]==["GSC_AI_PAGE_SCOPE_INCOMPATIBLE"] and not other["evidenceIds"]
            assert len(ev)==6 and read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            assert len(page_details)==details_before
            return frozen,run,key,rr,ev
        reselect();frozen,run,frozen_key,first_rr,first_ev=ui_scenario()
        rid=run["runId"];before_runs=read(run_path);reselect()
        assert read(run_path)==before_runs and len(ui_posts)==2
        mixed_plan,mixed_run,_,_,_=ui_scenario(mixed=True)
        assert len(ui_posts)==4
        old_plan,old_run,old_key=scenario(["M-X7","A-16"],[ref_page,ref_open])
        old_rr,old_ev,old_by=parts(old_run["runId"])
        np,nr,_=scenario(["F-09","M-X7","A-16"],[ref_page,ref_open]);rr,ev=verify(np,nr)
        def comparable(r,by):
            return ({k:v for k,v in r.items() if k!="evidenceIds"},[{k:v for k,v in by[i].items() if k!="evidenceId"} for i in r["evidenceIds"]])
        for old_rule in old_rr:assert comparable(old_rule,old_by)==comparable(next(x for x in rr if x["ruleId"]==old_rule["ruleId"]),{e["evidenceId"]:e for e in ev})
        assert any(e["source"]==source and e["kind"]=="SUMMARY" for e in ev)
        negative_views=[]
        for refs,extras in (([ref_query],["OWNER_SELECTED_GSC_PAGE_REPORT","OWNER_SELECTED_OPENSEO_AUDIT"]),([ref_query,ref_page],["OWNER_SELECTED_OPENSEO_AUDIT"]),([ref_query,ref_open],["OWNER_SELECTED_GSC_PAGE_REPORT"])):
            np,nr,_=scenario(["F-09","N-01"],refs);rr,ev=verify(np,nr,absent,extras=extras);negative_views.append((nr,absent))
            assert next(x for x in rr if x["ruleId"]=="N-01")["matchedEvidenceCount"]==1
        np,nr,_=scenario(["F-09","N-01"],[ref_page,ref_open,ref_query]);rr,ev=verify(np,nr)
        assert next(x for x in rr if x["ruleId"]=="N-01")["matchedEvidenceCount"]==1
        np,nr,_=scenario(["F-09","S-06"],[{"source":source,"importId":ai["importId"]},ref_open])
        rr,ev=verify(np,nr,scope,ai,["GSC_WEB_OVERALL_PAGE_SCOPE"]);negative_views.append((nr,scope))
        assert next(x for x in rr if x["ruleId"]=="S-06")["verdict"]=="PARTIAL"
        for imported,reason,extras in ((nonfinal,incomplete,["COMPLETE_OWNER_DECLARED_GSC_PERIOD"]),(old_age,stale,["FRESH_GSC_PAGE_REPORT"]),(no_rows,empty,["RETAINED_F09_PAGE_PAIRS"])):
            np,nr,_=scenario(["F-09"],[{"source":source,"importId":imported["importId"]},ref_open]);verify(np,nr,reason,imported,extras);negative_views.append((nr,reason))
        np,nr,_=scenario(["F-09"],[ref_page,{"source":open_source,"importId":stale_open["importId"]}]);verify(np,nr,stale,extras=["FRESH_OPENSEO_AUDIT"]);negative_views.append((nr,stale))
        np,nr,_=scenario(["F-09"],[{"source":source,"importId":not_elapsed["importId"]},ref_open])
        if instant(not_elapsed["createdAt"])<instant(report_end(not_elapsed["result"]["endDate"])):
            verify(np,nr,incomplete,not_elapsed,["COMPLETE_OWNER_DECLARED_GSC_PERIOD"]);negative_views.append((nr,incomplete))
        else:verify(np,nr,pos,not_elapsed)
        for refs in ([],[ref_page],[ref_open],[ref_page,ref_open,ref_query]):post(plan_path,request(["F-09"],refs),status=400)
        for source_kind in (source,open_source):
            unavailable_response=post(plan_path,request(["F-09","N-01"],[ref_query,{"source":source_kind,"importId":str(uuid.uuid4())}]),status=409)
            assert unavailable_response["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        before_runs=read(run_path)
        try:
            sql_fixture("v077_openseo_corruption.sql",first_open["importId"],fixture_mode="corrupt")
            corrupt_response=post(plan_path,request(["F-09","N-01"],[ref_query,ref_page,ref_open]),status=500)
            assert corrupt_response["code"]=="INVALID_STORED_SOURCE"
        finally:
            sql_fixture("v077_openseo_corruption.sql",first_open["importId"],fixture_mode="restore")
        assert read(run_path)==before_runs and verify(frozen,run)==(first_rr,first_ev)
        detail_count=len(page_details);reselect();open_stored()
        assert read(run_path)==before_runs and len(ui_posts)==4
        for nr,reason in negative_views:
            stored.get_by_role("button",name=re.compile(re.escape(nr["runId"])+"$")).click()
            expect(section.get_by_text(labels[reason],exact=True)).to_be_visible(timeout=20000)
            expect(section.get_by_test_id("f09-pair")).to_have_count(0)
            expect(section.get_by_text("Отсутствие подходящей пары не означает отсутствия подходящей страницы.",exact=True)).to_be_visible()
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        assert len(page_details)==detail_count
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        assert read(project)["configVersionId"]!=cfg
        assert post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_key)==run
        assert post(run_path,{"planId":old_plan["planId"],"planHash":old_plan["planHash"]},old_key)==old_run
        assert read(plan_path+"/"+frozen["planId"])==frozen and verify(frozen,run)==(first_rr,first_ev)
        assert read(plan_path+"/"+old_plan["planId"])==old_plan and parts(old_run["runId"])[:2]==(old_rr,old_ev)
        assert read(run_path)==before_runs
        open_stored();open_rules();stored.get_by_role("checkbox",name=re.compile(r"^F-09 ·")).check()
        expect(chooser).to_have_value("");expect(open_chooser).to_have_value("");expect(prepare).to_be_disabled()
        for select,row in ((chooser,first),(open_chooser,first_open)):
            option=select.locator("option[value='"+row["importId"]+"']")
            if option.count():expect(option).to_be_disabled()
        dash=page.get_by_role("region",name="Сводный аудит",exact=True)
        dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click()
        sel=dash.locator("#summary-stored")
        expect(sel.locator("option[value='"+rid+"']")).to_have_count(1,timeout=20000);expect(sel).to_have_value("")
        sel.select_option(rid);dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click()
        expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        summary=dash.get_by_label(pair_label,exact=True);visible(frozen,run,summary)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        download_path=downloaded.value.path();assert download_path is not None
        dump=download_path.read_text();snapshot=json.loads(dump);assert snapshot["schemaVersion"]=="adops-dashboard-v8"
        index=snapshot["stored"];assert index["run"]["coverage"]=={"numerator":0,"denominator":1,"value":0} and index["run"]["quality"] is None
        assert index["rules"][0]["ruleId"]=="F-09" and index["rules"][0]["evidenceIds"]==first_rr[0]["evidenceIds"] and len(index["evidence"])==6
        byid={e["evidenceId"]:e for e in index["evidence"]}
        assert [byid[i]["gscF09PageRow"] for i in index["rules"][0]["evidenceIds"][::2]]==wanted(first)
        for n,i in enumerate(index["rules"][0]["evidenceIds"][1::2]):assert byid[i]["openSeoF09PageRow"]["gscPageOrdinal"]==wanted(first)[n]["pageOrdinal"]
        for e in index["evidence"]:assert "normalizedSha256" not in e
        for term in ('"urlSha256"','"idSha256"','"rawFileSha256"','"propertySha256"','"receipt"','"expectedDomain"',*private,*restricted):assert term not in dump
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(open_chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (page_commit+"/"+first["importId"],open_path+"/"+first_open["importId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        assert not blocked and not leaks and len(ui_posts)==4 and len(page_details)==detail_count
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==109
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6al actual V018 native and V015 normal guarded lifecycle, explicit F09/F09+S06 UI, sparse reciprocal pairs 1↔7,4↔4,7↔1, duplicate before filter, scope/stale/absence/zero pairs, strict 409/500 restored, old rules, F5/replay/config/masked dashboard+export/mock viewer PASS; no provider/target navigation.")
    finally:browser.close()
