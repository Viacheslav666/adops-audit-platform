"""V078: actual loopback UI/API through original guarded V011 synthetic lifecycle.
No provider/target navigation or acquisition requests. Viewer role is UI-only mock;
backend owner, source proof, selected old rules, result and export are actual.
"""
import base64,json,os,re,subprocess,time,uuid
from datetime import datetime,timedelta,timezone
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
from synthetic_crawlseo_completion_fixture import PRIVATE,make_raw,witness,instant
from synthetic_gsc_ai_page_fixture import PACIFIC,owner_body,verify_receipt

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_CRAWLSEO_COMPLETION_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="V078 Synthetic Fixture "+str(time.time_ns())
source="CRAWLSEO";revision="stored-import-evaluator-v36";kind="CRAWLSEO_COMPLETION"
pos="RETAINED_CRAWLSEO_COMPLETION";absent="OWNER_SELECTED_CRAWLSEO_IMPORT_REQUIRED";stale="S17_FRESH_CRAWLSEO_REQUIRED"
missing=["ALERT_CONFIGURATION_VERIFICATION","ALERT_DELIVERY_TEST","ALERT_DEDUPLICATION_VERIFICATION",
         "ALERT_SIGNATURE_OR_SMTP_TEST","CRAWL_SCHEDULE_RECONCILIATION","LIST_CRAWLS_VERIFICATION"]
label="Сохранённые метаданные завершённого обхода CrawlSEO"
disclaimer="Историческая запись; расписание и доставка уведомлений не проверены."
query_text=PRIVATE+"query"

with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block",accept_downloads=True)
        blocked,leaks,ui_posts,details=[],[],[],[]
        project=plan_path=run_path=source_path=config_path=None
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
                if source_path and u.path.startswith(source_path+"/"):details.append(u.path)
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
            if PRIVATE in text:leaks.append("raw fixture in browser log")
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
        source_path=project+"/crawlseo-imports";qp=project+"/gsc-query-import-previews";qc=project+"/gsc-query-imports";pp=project+"/gsc-page-import-previews";pc=project+"/gsc-page-imports"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            assert endpoint.startswith("/api/v1/")
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (qp,qc,pp,pc,plan_path,run_path)
            csrf=read("/api/v1/csrf");h={**headers,csrf["headerName"]:csrf["token"],"Content-Type":"application/json"}
            if key:h["Idempotency-Key"]=key
            response=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000)
            obj=response.json()
            if response.status!=status:
                got=obj.get("code") if isinstance(obj,dict) else None
                if not isinstance(got,str) or not re.fullmatch(r"[A-Z0-9_]{1,80}",got):got="UNAVAILABLE"
                raise AssertionError(f"Local fixture expected HTTP {status}, got {response.status} {got}")
            return obj
        cfg=read(project)["configVersionId"];assert read(source_path)=={"items":[],"total":0} and read(run_path)=={"items":[],"total":0}
        actor=read("/api/v1/me")["username"];assert actor=="fixture-owner"
        def sql_fixture(filename,iid,**options):
            helper=Path(__file__).parent/"fixtures"/filename
            cmd=["docker","compose","exec","-T","db","psql","-qAt","-U",os.environ.get("POSTGRES_USER","adops_dev"),"-d",os.environ.get("POSTGRES_DB","adops"),
                "-v","workspace="+workspace,"-v","project="+p,"-v","config="+cfg,"-v","owner="+actor,"-v","import_id="+iid,"-v","fixture_token=V078_LOCAL_SYNTHETIC_ONLY"]
            for k,v in options.items():cmd+=["-v",k+"="+v]
            completed=subprocess.run(cmd+["-f","/dev/stdin"],input=helper.read_bytes(),capture_output=True,timeout=60)
            assert completed.returncode==0,"Local guarded V078 SQL fixture failed"
            return completed.stdout.decode().strip()
        def crawl_import(variant):
            iid=str(uuid.uuid4());cid=PRIVATE+iid;now=datetime.now(timezone.utc)
            raw=make_raw(variant,cid,now)
            assert sql_fixture("v078_crawlseo_receipt.sql",iid,fixture_raw=base64.b64encode(raw).decode()).splitlines()[-1]==iid
            row=read(source_path+"/"+iid)
            assert row["importId"]==iid and row["status"]=="COMPLETED" and row["configVersionId"]==cfg and row["crawlId"]==cid
            r=row["result"];want,receipt=witness(raw,cid,instant(r["fetchedAt"]))
            assert r["normalizerRevision"]=="crawlseo-issues-v1" and row["sourceVersion"]=="v0.4.0" and row["authorizesMetricPass"] is False
            for key in ("crawlStartedAt","crawlFinishedAt"):assert instant(r[key])==instant(want[key])
            assert r["pagesFound"]==want["pagesFound"]
            for key,val in receipt.items():assert r[key]==val
            return row,want,receipt
        first,first_want,first_receipt=crawl_import("fresh");zero,zero_want,_=crawl_import("zero")
        old,_,_=crawl_import("stale");inconsistent,inconsistent_want,_=crawl_import("inconsistent")
        assert first_want["durationSeconds"]=="721.123456" and zero_want["durationSeconds"]=="0.000000" and zero_want["pagesFound"]==0
        def ref(row):return {"source":source,"importId":row["importId"]}
        end=datetime.now(PACIFIC).date()-timedelta(days=2)
        query=("Query,Clicks,Impressions,CTR,Position\n"+query_text+",1,20,5%,40\n").encode("ascii")
        qpv=post(qp,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(end-timedelta(days=89)).isoformat(),"endDate":end.isoformat(),"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(query).decode("ascii")})
        q=post(qc,{"previewId":qpv["previewId"],"previewHash":qpv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        ref_query={"source":"GSC_QUERY_CSV","importId":q["importId"]}
        raw,ai_body=owner_body(cfg)
        pv=post(pp,ai_body);verify_receipt(pv["result"],raw)
        ai=post(pc,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        ref_ai={"source":"GSC_PAGE_CSV","importId":ai["importId"]}
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.locator("#stored-source-crawlseo")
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
            assert PRIVATE not in json.dumps((rr,ev),ensure_ascii=False)
            return rr,ev,byid
        def check(plan,run,row=None,want=None,reason=pos):
            assert plan["evaluatorRevision"]==run["evaluatorRevision"]==revision
            assert run["verdictCounts"]["PASS"]==0
            rr,ev,byid=parts(run["runId"]);r=next(x for x in rr if x["ruleId"]=="S-17")
            assert set(r)=={"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount"}
            assert r["status"]=="COMPLETED" and r["complete"] is False and r["reasonCodes"]==[reason] and r["omittedEvidenceCount"]==0
            extras=[] if reason==pos else ["OWNER_SELECTED_CRAWLSEO_IMPORT"] if reason==absent else ["FRESH_CRAWLSEO_COMPLETION"]
            assert r["missingSources"]==sorted(missing+extras)
            linked=r["evidenceIds"]
            if reason==pos:
                snap=next(s for s in plan["sources"] if s["source"]==source)
                assert snap["importId"]==row["importId"] and snap["freshness"]=="FRESH" and snap["ageBasis"]=="CRAWL_FINISHED"
                assert instant(snap["observationAt"])==instant(want["crawlFinishedAt"])
                assert r["verdict"]=="PARTIAL" and len(linked)==r["matchedEvidenceCount"]==1
                e=byid[linked[0]]
                assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","crawlSeoCompletion"}
                assert e["kind"]==kind and e["source"]==source and e["importId"]==row["importId"] and e["ordinal"] is None
                assert e["normalizedSha256"]==snap["normalizedSha256"] and e["crawlSeoCompletion"]==want
            else:
                assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==0 and not linked
                if reason==absent:assert not any(s["source"]==source for s in plan["sources"])
                else:assert next(s for s in plan["sources"] if s["source"]==source)["freshness"]=="STALE"
            assert set(linked)=={e["evidenceId"] for e in ev if e["kind"]==kind}
            assert all(set(linked).isdisjoint(other["evidenceIds"]) for other in rr if other["ruleId"]!="S-17")
            return rr,ev
        restricted=[first_receipt["rawResponseSha256"],*[r["urlSha256"] for r in first_receipt["issues"]]]
        def visible(plan,row,want,container=result):
            card=container.get_by_label(label,exact=True)
            expect(card).to_have_count(1,timeout=20000)
            expect(card.get_by_text("Начало обхода (UTC): "+want["crawlStartedAt"],exact=True)).to_be_visible()
            expect(card.get_by_text("Завершение обхода (UTC): "+want["crawlFinishedAt"],exact=True)).to_be_visible()
            expect(card.get_by_text("Длительность (секунд): "+want["durationSeconds"],exact=True)).to_be_visible()
            expect(card.get_by_text("Страниц по данным CrawlSEO: "+str(want["pagesFound"]),exact=True)).to_be_visible()
            expect(card.get_by_text(disclaimer,exact=True)).to_be_visible()
            # Trace is displayed in the existing evidence item footer, not duplicate provider IDs.
            item=card.locator("xpath=ancestor::li[1]");expect(item).to_have_count(1)
            text=item.inner_text();assert row["importId"] in text
            for snap in plan["sources"]:
                if snap["source"]==source:assert snap["normalizedSha256"][:12] not in text
            assert all(term not in text for term in (PRIVATE,*restricted))
        def ui_scenario(row,want):
            global allow_ui
            posts_before=len(ui_posts);details_before=len(details)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^S-17 ·")).check()
            expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
            expect(chooser.locator("option[value='"+row["importId"]+"']")).to_have_count(1,timeout=20000)
            chooser.select_option(row["importId"]);expect(prepare).to_be_enabled(timeout=20000)
            assert len(ui_posts)==posts_before and len(details)==details_before
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json()
            assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==["S-17"] and not frozen["unsupportedRuleIds"]
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            if response.value.status!=201:
                error=response.value.json();code=error.get("code") if isinstance(error,dict) else None
                assert isinstance(code,str) and re.fullmatch(r"[A-Z0-9_]{1,80}",code)
                raise AssertionError(f"V078 UI launch expected HTTP 201, got {response.value.status} {code}")
            run=response.value.json();assert len(ui_posts)==posts_before+2
            assert ui_posts[posts_before][2]["sourceImports"]==[ref(row)]
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            rr,ev=check(frozen,run,row,want);visible(frozen,row,want)
            assert len(ev)==1 and read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            assert len(details)==details_before
            return frozen,run,key,rr,ev
        reselect();frozen,run,frozen_key,first_rr,first_ev=ui_scenario(first,first_want)
        rid=run["runId"];before_runs=read(run_path);reselect()
        assert read(run_path)==before_runs and len(ui_posts)==2
        zero_plan,zero_run,_,_,_=ui_scenario(zero,zero_want)
        assert len(ui_posts)==4
        old_plan,old_run,old_key=scenario(["A-16","M-77"],[ref(first)]);old_rr,old_ev,old_by=parts(old_run["runId"])
        mix_plan,mix_run,_=scenario(["S-17","A-16","M-77"],[ref(first)]);rr,ev=check(mix_plan,mix_run,first,first_want)
        def comparable(r,by):
            return ({k:v for k,v in r.items() if k!="evidenceIds"},[{k:v for k,v in by[i].items() if k!="evidenceId"} for i in r["evidenceIds"]])
        for r in old_rr:assert comparable(r,old_by)==comparable(next(x for x in rr if x["ruleId"]==r["ruleId"]),{e["evidenceId"]:e for e in ev})
        assert next(x for x in rr if x["ruleId"]=="M-77")["verdict"]=="NO_DATA" and next(x for x in rr if x["ruleId"]=="A-16")["verdict"]=="PARTIAL"
        assert {e["kind"] for e in ev}=={"CRAWL",kind}
        inc_plan,inc_run,_=scenario(["S-17","A-16"],[ref(inconsistent)]);rr,ev=check(inc_plan,inc_run,inconsistent,inconsistent_want)
        assert next(x for x in rr if x["ruleId"]=="A-16")["verdict"]=="FAIL" and {e["kind"] for e in ev}=={"CRAWL",kind}
        st_plan,st_run,_=scenario(["S-17"],[ref(old)]);check(st_plan,st_run,reason=stale)
        ab_plan,ab_run,_=scenario(["S-17","N-01"],[ref_query]);rr,_=check(ab_plan,ab_run,reason=absent)
        assert next(x for x in rr if x["ruleId"]=="N-01")["matchedEvidenceCount"]==1
        np,nr,_=scenario(["S-17","F-09","N-01"],[ref(first),ref_query]);rr,_=check(np,nr,first,first_want)
        assert next(x for x in rr if x["ruleId"]=="N-01")["matchedEvidenceCount"]==1 and next(x for x in rr if x["ruleId"]=="F-09")["verdict"]=="NO_DATA"
        np,nr,_=scenario(["S-17","S-06"],[ref(first),ref_ai]);rr,_=check(np,nr,first,first_want)
        assert next(x for x in rr if x["ruleId"]=="S-06")["verdict"]=="PARTIAL"
        for refs in ([],[ref_query],[ref(first),ref_query]):post(plan_path,request(["S-17"],refs),status=400)
        for rules,refs in ((["S-17"],[{"source":source,"importId":str(uuid.uuid4())}]),
                           (["S-17","N-01"],[ref_query,{"source":source,"importId":str(uuid.uuid4())}])):
            unavailable=post(plan_path,request(rules,refs),status=409)
            assert unavailable["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        before_runs=read(run_path)
        try:
            sql_fixture("v078_crawlseo_corruption.sql",first["importId"],fixture_mode="corrupt")
            corrupt=post(plan_path,request(["S-17","N-01"],[ref_query,ref(first)]),status=500)
            assert corrupt["code"]=="INVALID_STORED_SOURCE" and PRIVATE not in json.dumps(corrupt)
            bad=page.request.get(base+run_path+"/"+rid+"/evidence",headers=headers,max_redirects=0,timeout=20000)
            assert bad.status==500 and bad.json()["code"]=="INVALID_STORED_SOURCE" and PRIVATE not in bad.text()
        finally:
            sql_fixture("v078_crawlseo_corruption.sql",first["importId"],fixture_mode="restore")
        assert read(run_path)==before_runs and check(frozen,run,first,first_want)==(first_rr,first_ev)
        detail_count=len(details);reselect();open_stored()
        assert read(run_path)==before_runs and len(ui_posts)==4
        for nr,reason_text in ((st_run,"Выбранный исторический обход вне срока свежести."),(ab_run,"Выберите сохранённый импорт CrawlSEO.")):
            stored.get_by_role("button",name=re.compile(re.escape(nr["runId"])+"$")).click()
            rule_item=result.get_by_text("S-17 · S-17. Уведомления после обхода: webhook или почта · Нет данных",exact=True).locator("xpath=ancestor::li[1]")
            expect(rule_item.get_by_text(f"Причины: {reason_text}.",exact=True)).to_be_visible(timeout=20000)
            expect(result.get_by_label(label,exact=True)).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,first,first_want)
        assert len(details)==detail_count
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        assert read(project)["configVersionId"]!=cfg
        assert post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_key)==run
        assert post(run_path,{"planId":old_plan["planId"],"planHash":old_plan["planHash"]},old_key)==old_run
        assert read(plan_path+"/"+frozen["planId"])==frozen and check(frozen,run,first,first_want)==(first_rr,first_ev)
        assert read(plan_path+"/"+old_plan["planId"])==old_plan and parts(old_run["runId"])[:2]==(old_rr,old_ev)
        assert read(run_path)==before_runs
        open_stored();open_rules();stored.get_by_role("checkbox",name=re.compile(r"^S-17 ·")).check()
        expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
        if chooser.locator("option[value='"+first["importId"]+"']").count():
            expect(chooser.locator("option[value='"+first["importId"]+"']")).to_be_disabled()
        dash=page.get_by_role("region",name="Сводный аудит",exact=True)
        dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click()
        sel=dash.locator("#summary-stored")
        expect(sel.locator("option[value='"+rid+"']")).to_have_count(1,timeout=20000);expect(sel).to_have_value("")
        sel.select_option(rid);dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click()
        expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        related=dash.get_by_text("Связанные доказательства (1)",exact=True);expect(related).to_have_count(1)
        related.click();visible(frozen,first,first_want,dash)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        dump=downloaded.value.path().read_text();snapshot=json.loads(dump);assert snapshot["schemaVersion"]=="adops-dashboard-v8"
        index=snapshot["stored"];assert index["run"]["coverage"]=={"numerator":0,"denominator":1,"value":0} and index["run"]["quality"] is None
        assert index["rules"][0]["ruleId"]=="S-17" and index["rules"][0]["evidenceIds"]==first_rr[0]["evidenceIds"] and len(index["evidence"])==1
        entry=index["evidence"][0];assert entry["crawlSeoCompletion"]==first_want and entry["importId"]==first["importId"] and entry["kind"]==kind
        # Dashboard index keeps its common null sourceTrust marker; only the wire digest is masked.
        expected_entry={k:v for k,v in first_ev[0].items() if k!="normalizedSha256"}|{"sourceTrust":None}
        assert entry==expected_entry
        assert next(s for s in index["plan"]["sources"] if s["source"]==source)["normalizedSha256"]==first_ev[0]["normalizedSha256"]
        for term in ('"crawlId"','"siteId"','"rawResponseSha256"','"urlSha256"','"receipt"','"expectedDomain"',PRIVATE,*restricted):assert term not in dump
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,first,first_want)
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (source_path+"/"+first["importId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        assert not blocked and not leaks and len(ui_posts)==4 and len(details)==detail_count
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==111
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6am actual guarded V011 synthetic history, S17 fresh/zero/stale/absence and retain/drop C with A16/M77/F09/N01/S06, strict409/500 restored, F5/replay/config/masked dashboard+export/mock viewer PASS; no provider/target navigation.")
    finally:browser.close()
