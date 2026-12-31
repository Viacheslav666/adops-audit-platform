"""V070 actual loopback local API/Chromium. Only deterministic synthetic GSC CSV and
explicitly retimed synthetic Elmo mask; no provider/target navigation. V29 observes
retained positive query rows, not query text, semantic coverage or Google verification.
The dev login has one fixture-owner; the viewer UI is mocked, real member authorization
is tested separately in backend/role integration. Existing lifetime and hourly caps
remain unchanged; this browser hits the exact 10/hour boundary (lifetime in backend).
"""
import base64,hashlib,json,os,re,time,uuid
from datetime import datetime,timedelta,timezone
from zoneinfo import ZoneInfo
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
from synthetic_elmo_audit_manifest_fixture import masked_fixture

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_GSC_QUERY_COLLECTION_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
project_name="UI-S6af-synthetic-"+str(time.time_ns())
pacific=ZoneInfo("America/Los_Angeles")
query_source="GSC_QUERY_CSV";manifest_source="ELMO_AUDIT_MANIFEST_OWNER"
pos="RETAINED_OWNER_DECLARED_GSC_QUERY_ROWS_90D"
bad="FRESH_COMPATIBLE_OWNER_DECLARED_QUERY_90D_REQUIRED"
zero="NO_RETAINED_POSITIVE_GSC_QUERY_ROWS"
missing=["APPROVED_BUSINESS_SCOPE","APPROVED_KEYWORD_INVENTORY","COMPETITOR_KEYWORD_OBSERVATIONS","INDEPENDENT_GSC_VERIFICATION","MARKET_LANGUAGE_AND_QUERY_TEXT","QUERY_PAGE_POSITION_CONCORDANCE","SEMANTIC_COVERAGE_VERIFICATION"]
head="Query,Clicks,Impressions,CTR,Position\n"
small=(head+"synthetic-v070-query-alpha,1,20,5%,40\nsynthetic-v070-query-zero,0,0,0%,-\nsynthetic-v070-query-beta,5,100,5%,4\n").encode("ascii")
empty=(head+"synthetic-v070-query-zero,0,0,0%,-\n").encode("ascii")
# 110 rows: two ambiguous zero-encoded impression entries, 108 positive rows.
large=(head+"".join(f"synthetic-v070-query-row-{n:03d},"+("0,0,0%,-\n" if n in (3,108) else "1,20,5%,40\n") for n in range(1,111))).encode("ascii")
small_sha=hashlib.sha256(small).hexdigest();large_sha=hashlib.sha256(large).hexdigest()
assert (len(small),small_sha)==(148,"b63f78fe67b1be73b2adf76a8534ce57f493169365272eb071c944e6a02edfac")
assert (len(large),large_sha)==(4434,"0ecaf77fd40f353f50c535daaeea87b2ede91019821e7a82156dc689c77245b4")
assert (len(empty),hashlib.sha256(empty).hexdigest())==(73,"8e8ae1f823d14fa2cdf1a5f65f3325acb6d7bc04ac26a2cc37f4af3e15c1384c")
raw_prefix="synthetic-v070-query-";filename="synthetic-v070-private.csv"
with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block",accept_downloads=True)
        blocked=[];leaks=[];ui_post=[];viewer=False
        p=project_path=preview_path=import_path=plan_path=run_path=manifest_preview=manifest_import=config_path=None
        def local_only(route):
            req=route.request;u=urlparse(req.url)
            if (u.scheme,u.hostname,u.port)!=(origin.scheme,origin.hostname,origin.port):
                blocked.append("external origin");route.abort();return
            if viewer and u.path=="/api/v1/workspaces" and req.method=="GET":
                response=route.fetch(max_redirects=0);assert response.status==200;body=response.json()
                for item in body["items"]:
                    if item["id"]==workspace:item["role"]="VIEWER"
                route.fulfill(response=response,json=body);return
            if req.method=="POST" and u.path in (preview_path,import_path,plan_path,run_path):
                assert not viewer and req.headers.get("x-workspace-id")==workspace and not u.query
                if u.path==preview_path:
                    assert base64.b64decode(req.post_data_json["fileBase64"],validate=True)==small
                    assert req.post_data_json["ownerDeclaredFinal"] is True
                if u.path in (import_path,run_path):assert req.headers.get("idempotency-key")
                ui_post.append((u.path,req.headers.get("idempotency-key"),req.post_data_json if u.path in (plan_path,run_path) else None))
                route.continue_();return
            if req.method!="GET" and u.path not in ("/login","/api/v1/projects",config_path):
                blocked.append("unexpected mutation");route.abort();return
            route.continue_()
        context.route("**/*",local_only);page=context.new_page()
        def guard(text):
            if raw_prefix in text or filename in text:leaks.append("raw fixture text")
        page.on("console",lambda m:guard(m.text));page.on("pageerror",lambda e:guard(str(e)))
        page.goto(base+"/",wait_until="domcontentloaded");page.get_by_role("link",name="Войти",exact=True).click()
        page.locator("input[name=username]").fill("fixture-owner");page.locator("input[name=password]").fill(os.environ["ADOPS_DEV_PASSWORD"]);page.locator("button[type=submit]").click()
        expect(page.get_by_text("Версия каталога: 2026-12-23-v1",exact=True)).to_be_visible(timeout=20000)
        page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace)
        selector=page.get_by_role("combobox",name="Проект",exact=True)
        def select_paths(project_id):
            global p,project_path,preview_path,import_path,plan_path,run_path,manifest_preview,manifest_import,config_path
            p=project_id;assert p and re.fullmatch(r"[a-f0-9-]{36}",p)
            project_path="/api/v1/projects/"+p;preview_path=project_path+"/gsc-query-import-previews";import_path=project_path+"/gsc-query-imports"
            plan_path=project_path+"/stored-import-plans";run_path=project_path+"/stored-import-runs";config_path=project_path+"/config-versions"
            manifest_preview=project_path+"/elmo-audit-manifest-import-previews";manifest_import=project_path+"/elmo-audit-manifest-imports"
        def new_project(name):
            selector.select_option(value="")
            page.get_by_label("Название",exact=True).fill(name);page.get_by_label("Адрес сайта",exact=True).fill("https://example.com/")
            page.get_by_role("button",name="Создать проект",exact=True).click()
            expect(page.get_by_role("heading",name=name,exact=True)).to_be_visible(timeout=20000)
            option=selector.locator("option").filter(has_text=re.compile(rf"^{re.escape(name)} · версия 1$"));expect(option).to_have_count(1)
            select_paths(option.get_attribute("value"));expect(selector).to_have_value(p)
        new_project(project_name);primary=p
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            return response.json()
        def post(endpoint,body,key=None,status=201,code=None):
            assert endpoint in (preview_path,import_path,plan_path,run_path,manifest_preview,manifest_import)
            csrf=read("/api/v1/csrf");h={**headers,csrf["headerName"]:csrf["token"],"Content-Type":"application/json"}
            if key:h["Idempotency-Key"]=key
            response=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000)
            actual=response.status
            obj=response.json()
            if actual!=status:
                got=obj.get("code") if isinstance(obj,dict) else None
                if not isinstance(got,str) or not re.fullmatch(r"[A-Z0-9_]{1,80}",got):got="UNAVAILABLE"
                raise AssertionError(f"Local fixture expected HTTP {status}, got {actual} {got}")
            if code is not None:assert obj.get("code")==code
            return obj
        cfg=read(project_path)["configVersionId"];assert read(import_path)=={"items":[],"total":0} and read(run_path)=={"items":[],"total":0}
        today=datetime.now(pacific).date()
        start=(today-timedelta(days=90)).isoformat();end=(today-timedelta(days=1)).isoformat()
        def body(csv=small,days=90,back=1,**overrides):
            # Synthetic dates are an explicit owner declaration, not provider history.
            t=datetime.now(pacific).date();e=t-timedelta(days=back);s=e-timedelta(days=days-1)
            return {"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL","startDate":s.isoformat(),"endDate":e.isoformat(),"country":None,"device":None,"ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX","columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(csv).decode("ascii"),**overrides}
        def verify_receipt(receipt,csv,row_count):
            assert receipt["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED" and receipt["rawFileSha256"]==hashlib.sha256(csv).hexdigest() and receipt["rawFileBytes"]==len(csv)
            assert receipt["attribution"]=="PROPERTY_LEVEL_ONLY" and receipt["populationCoverageKnown"] is False and receipt["authorizesMetricPass"] is False and receipt["rowCount"]==row_count
            assert [r["ordinal"] for r in receipt["rows"]]==list(range(1,row_count+1))
            assert all(set(r)=={"ordinal","querySha256","clicks","impressions","ctr","position","n07Candidate","zeroEncoded"} for r in receipt["rows"])
            assert raw_prefix not in json.dumps(receipt)
        # Actual browser owner preview/commit, no artificial provider receipt.
        uploader=page.get_by_role("region",name="GSC — ручная загрузка отчёта QUERY",exact=True)
        uploader.get_by_role("button",name="Открыть ручной импорт QUERY GSC",exact=True).click()
        prepare_upload=uploader.get_by_role("button",name="Подготовить предпросмотр CSV QUERY GSC",exact=True)
        expect(prepare_upload).to_be_disabled()
        uploader.get_by_label("Ресурс GSC (точная URL-prefix или sc-domain)",exact=True).fill("https://example.com/")
        uploader.get_by_label("Начало периода PT",exact=True).fill(start);uploader.get_by_label("Конец периода PT",exact=True).fill(end)
        uploader.get_by_role("checkbox",name="Владелец объявляет выгрузку финальной (не проверено Google)",exact=True).check()
        uploader.get_by_role("checkbox",name=re.compile(r"^Подтверждаю, что отчёт содержит только")).check()
        uploader.get_by_label("Выбрать локальный CSV отчёта QUERY GSC",exact=True).set_input_files({"name":filename,"mimeType":"text/csv","buffer":small})
        expect(uploader.get_by_text("SHA-256 выбранного файла: "+small_sha,exact=False)).to_be_visible(timeout=20000)
        for label,index in (("Запрос (текст не отображается)",0),("Клики",1),("Показы",2),("CTR",3),("Позиция",4)):
            uploader.get_by_role("combobox",name="Столбец: "+label,exact=True).select_option(value=str(index))
        expect(prepare_upload).to_be_enabled()
        with page.expect_response(lambda r:r.url==base+preview_path and r.request.method=="POST",timeout=30000) as response:prepare_upload.click()
        assert response.value.status==201;pv=response.value.json();verify_receipt(pv["result"],small,3)
        assert pv["result"]["startDate"]==start and pv["result"]["endDate"]==end and pv["result"]["ownerDeclaredFinal"] is True
        assert pv["result"]["rows"][1]["impressions"] is None and pv["result"]["rows"][1]["zeroEncoded"]==["CLICKS","IMPRESSIONS","CTR"]
        commit=uploader.get_by_role("button",name="Сохранить ручной импорт QUERY GSC",exact=True);expect(commit).to_be_disabled()
        uploader.get_by_role("checkbox",name=re.compile(r"^Подтверждаю ручную загрузку")).check()
        with page.expect_response(lambda r:r.url==base+import_path and r.request.method=="POST",timeout=30000) as response:commit.click()
        assert response.value.status==201;first=response.value.json();assert first["result"]==pv["result"] and first["configVersionId"]==cfg
        expect(uploader.get_by_role("heading",name="Сохранённый ручной импорт QUERY "+first["importId"],exact=True)).to_be_visible(timeout=20000)
        assert read(import_path)["total"]==1
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        def open_stored():
            if opener.is_visible():opener.click()
        open_stored()
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.locator("#stored-source-gsc_query_csv")
        stored.get_by_text("Выбор правил каталога",exact=True).click()
        stored.get_by_role("checkbox",name=re.compile(r"^N-01 ·")).check()
        expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
        chooser.select_option(value=first["importId"]);expect(prepare).to_be_enabled(timeout=20000)
        stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
        with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
        assert response.value.status==201;frozen=response.value.json()
        assert frozen["evaluatorRevision"]=="stored-import-evaluator-v29" and frozen["ruleIds"]==frozen["supportedRuleIds"]==["N-01"] and not frozen["unsupportedRuleIds"]
        assert frozen["sources"][0]["importId"]==first["importId"] and frozen["sources"][0]["freshness"]=="FRESH"
        expect(stored.get_by_role("region",name="Неизменяемый локальный план",exact=True)).to_be_visible(timeout=20000)
        expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
        with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
        assert response.value.status==201;run=response.value.json();rid=run["runId"]
        frozen_run_key=next(x[1] for x in ui_post if x[0]==run_path)
        def run_parts(runid):
            rr=read(run_path+"/"+runid+"/rules")["items"];ev=read(run_path+"/"+runid+"/evidence")["items"]
            byrule={r["ruleId"]:r for r in rr};byid={e["evidenceId"]:e for e in ev}
            assert len(byrule)==len(rr) and len(byid)==len(ev)
            return byrule,byid
        def check_n01(runid,reason,imported=None,expected_ordinals=(),matched=0):
            rr,ev=run_parts(runid);r=rr["N-01"]
            extras=[] if reason==pos else ["FRESH_COMPATIBLE_IMPORT"] if reason==bad else ["RETAINED_POSITIVE_GSC_QUERY_ROWS"]
            assert r["status"]=="COMPLETED" and r["complete"] is False and r["authorizesMetricPass"] is False
            assert r["reasonCodes"]==[reason] and r["missingSources"]==sorted(missing+extras)
            assert r["verdict"]==("PARTIAL" if reason==pos else "NO_DATA") and r["matchedEvidenceCount"]==matched and r["omittedEvidenceCount"]==max(0,matched-100)
            ids=r["evidenceIds"];assert len(ids)==len(expected_ordinals)==len(set(ids))
            assert [ev[e]["ordinal"] for e in ids]==list(expected_ordinals)
            if ids:
                saved=read(run_path+"/"+runid);source=next(x for x in read(plan_path+"/"+saved["planId"])["sources"] if x["source"]==query_source)
                assert source["importId"]==imported["importId"]
            for e in ids:
                ref=ev[e]
                assert ref["kind"]=="QUERY" and ref["source"]==query_source and ref["importId"]==imported["importId"] and ref["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED" and ref["analyticsRow"]==imported["result"]["rows"][ref["ordinal"]-1]
                assert ref["analyticsRow"]["impressions"]>0
                assert ref["normalizedSha256"]==source["normalizedSha256"]
            assert all(raw_prefix not in json.dumps(x) for x in (rr,ev))
            return rr,ev
        rr,ev=check_n01(rid,pos,first,[1,3],2);assert set(ev)==set(rr["N-01"]["evidenceIds"])
        detail=result.get_by_label("Сохранённые строки запросов GSC за 90 завершённых дней N-01",exact=True)
        expect(detail).to_be_visible(timeout=20000)
        expect(detail.get_by_text("Строка №1",exact=False)).to_be_visible()
        expect(detail.get_by_text("Только сохранённые строки с положительными заявленными показами за 90 завершённых дней PT на уровне ресурса. Период и финальность заявлены владельцем, не проверены. Это не полнота семантики, текущий ранг, видимость или подтверждение данных Google.",exact=True)).to_be_visible()
        assert raw_prefix not in result.inner_text()
        # API-only representative matrices use exact scoped import/plan/run, not
        # a per-combination UI loop. The UI result above and archived read below
        # exercise the actual user entrypoint.
        preview_count=1;commit_count=1
        def upload_payload(payload,csv,row_count):
            global preview_count,commit_count
            assert preview_count<10 and preview_count<100
            pv=post(preview_path,payload);preview_count+=1;verify_receipt(pv["result"],csv,row_count)
            out=post(import_path,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
            commit_count+=1;assert out["result"]==pv["result"] and out["configVersionId"]==cfg
            return out
        def ref(imported,kind=query_source):return {"source":kind,"importId":imported["importId"]}
        def plan(ids,imports,age=30,status=201,code=None):
            payload={"configVersionId":cfg,"catalogVersionId":"2026-12-23-v1","ruleIds":ids,"sourceImports":imports,"maxAgeDays":age,"importantUrlSha256":[]}
            return post(plan_path,payload,status=status,code=code)
        def run_plan(pl):
            return post(run_path,{"planId":pl["planId"],"planHash":pl["planHash"]},str(uuid.uuid4()))["runId"]
        def scenario(ids,imports,age=30,revision=29):
            pl=plan(ids,imports,age);assert pl["evaluatorRevision"]=="stored-import-evaluator-v"+str(revision)
            assert set(pl["ruleIds"])==set(pl["supportedRuleIds"])==set(ids) and not pl["unsupportedRuleIds"]
            return pl,run_plan(pl)
        bulk=upload_payload(body(large),large,110)
        assert bulk["result"]["rawFileSha256"]==large_sha
        pl,bulk_run=scenario(["N-01"],[ref(bulk)])
        expected=[n for n in range(1,111) if n not in (3,108)]
        rr,ev=check_n01(bulk_run,pos,bulk,expected[:100],108);assert set(ev)==set(rr["N-01"]["evidenceIds"])
        none=upload_payload(body(empty),empty,1);pl,none_run=scenario(["N-01"],[ref(none)])
        rr,ev=check_n01(none_run,zero);assert not ev
        incomplete=upload_payload(body(back=0),small,3);pl,incomplete_run=scenario(["N-01"],[ref(incomplete)])
        # Preview/confirmation may straddle Pacific midnight: apply actual
        # immutable import cutoff rather than fabricating a permanently UNKNOWN row.
        declared_end=datetime.fromisoformat(incomplete["result"]["endDate"]).date()
        imported_at=datetime.fromisoformat(incomplete["createdAt"].replace("Z","+00:00"))
        imported_before_cutoff=imported_at.astimezone(pacific).date()<=declared_end
        if imported_before_cutoff:
            assert pl["sources"][0]["freshness"]=="UNKNOWN";rr,ev=check_n01(incomplete_run,bad);assert not ev
        else:
            assert pl["sources"][0]["freshness"]=="FRESH";check_n01(incomplete_run,pos,incomplete,[1,3],2)
        stale=upload_payload(body(back=5),small,3);pl,stale_run=scenario(["N-01"],[ref(stale)],age=1)
        assert pl["sources"][0]["freshness"]=="STALE";assert not check_n01(stale_run,bad)[1]
        unf=upload_payload(body(ownerDeclaredFinal=False),small,3);pl,unf_run=scenario(["N-01"],[ref(unf)])
        assert not check_n01(unf_run,bad)[1]
        image=upload_payload(body(searchType="IMAGE"),small,3);pl,img_run=scenario(["N-01"],[ref(image)])
        assert not check_n01(img_run,bad)[1]
        short=upload_payload(body(days=28),small,3)
        pl,short_run=scenario(["N-01","N-07"],[ref(short)])
        rr,ev=check_n01(short_run,bad);assert rr["N-07"]["verdict"]=="PARTIAL" and rr["N-07"]["matchedEvidenceCount"]==1
        assert len(ev)==1 and ev[rr["N-07"]["evidenceIds"][0]]["ordinal"]==3
        pl,long_run=scenario(["N-01","N-07"],[ref(first)])
        rr,ev=check_n01(long_run,pos,first,[1,3],2);assert rr["N-07"]["verdict"]=="NO_DATA" and not rr["N-07"]["evidenceIds"]
        assert set(ev)==set(rr["N-01"]["evidenceIds"])
        pl,old_run=scenario(["N-07"],[ref(short)],revision=3)
        rr,ev=run_parts(old_run);assert set(rr)=={"N-07"} and rr["N-07"]["matchedEvidenceCount"]==1
        short89=upload_payload(body(days=89),small,3);pl,short89run=scenario(["N-01"],[ref(short89)])
        assert not check_n01(short89run,bad)[1]
        pl,sum_run=scenario(["N-01","A-16"],[ref(first)])
        rr,ev=check_n01(sum_run,pos,first,[1,3],2)
        assert rr["A-16"]["evidenceIds"] and all(ev[e]["kind"]=="SUMMARY" and ev[e]["importId"]==first["importId"] for e in rr["A-16"]["evidenceIds"])
        assert set(ev)==set(rr["N-01"]["evidenceIds"]+rr["A-16"]["evidenceIds"])
        # One explicit preexisting synthetic manifest; no native producer call.
        raw=masked_fixture("positive",(datetime.now(timezone.utc)-timedelta(seconds=5)).replace(microsecond=0))
        m=post(manifest_preview,{"configVersionId":cfg,"catalogVersionId":"2026-12-23-v1","alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True,"fileBase64":base64.b64encode(raw).decode("ascii")})
        mani=post(manifest_import,{"previewId":m["previewId"],"previewHash":m["previewHash"],"confirmImport":True},str(uuid.uuid4()))
        assert mani["receipt"]==m["receipt"]
        mr=ref(mani,manifest_source)
        pl,mix=scenario(["N-01","N-26","A-16"],[ref(first),mr])
        rr,ev=check_n01(mix,pos,first,[1,3],2);assert rr["N-26"]["matchedEvidenceCount"]==1
        assert ev[rr["N-26"]["evidenceIds"][0]]["elmoAuditManifestRow"]["ordinal"]==35
        assert set(ev)==set(rr["N-01"]["evidenceIds"]+rr["N-26"]["evidenceIds"]+rr["A-16"]["evidenceIds"])
        pl,missing_run=scenario(["N-01","N-26"],[mr])
        rr,ev=check_n01(missing_run,bad);assert set(ev)==set(rr["N-26"]["evidenceIds"]) and len(ev)==1
        for ids,imports,code in ((["N-01"],[],"INVALID_REQUEST"),(["N-01","N-26"],[ref(first),mr],"INVALID_STORED_PLAN"),(["N-01"],[mr],"INVALID_REQUEST")):
            plan(ids,imports,status=400,code=code)
        assert preview_count==commit_count==9 and read(import_path)["total"]==9
        # Invalid metadata must never persist an incompatible source.
        for payload in (body(days=91),body(back=-1),body(ownerDeclaredFinal=None),body(ownerDeclaredFinal="true"),body(scope="GENERATIVE_AI"),body(confirmOnlyDeclaredFilters=False),body(searchType="DISCOVER")):
            post(preview_path,payload,status=400)
        assert read(import_path)["total"]==9
        # Rotate config then keep frozen old history readable and same-key run replay.
        def reselect():
            page.reload(wait_until="domcontentloaded");expect(page.get_by_text("Версия каталога: 2026-12-23-v1",exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace);selector.select_option(value=p)
            expect(page.get_by_role("heading",name=project_name,exact=True)).to_be_visible(timeout=20000)
        reselect();page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);old=pages.input_value();pages.fill("123" if old!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click();expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        new_cfg=read(project_path)["configVersionId"];assert new_cfg!=cfg;cfg=new_cfg
        replay=post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_run_key)
        assert replay==run and read(plan_path+"/"+frozen["planId"])==frozen
        check_n01(rid,pos,first,[1,3],2)
        current=upload_payload(body(),small,3);pl,cur_run=scenario(["N-01"],[ref(current)])
        check_n01(cur_run,pos,current,[1,3],2)
        # Both DB and repository enforce fixed 100 lifetime + 10 rolling hour;
        # exact HTTP hourly cap here. No artificially shifted DB clock or quota change.
        assert preview_count==commit_count==10 and read(import_path)["total"]==10
        post(preview_path,body(),status=429,code="GSC_QUERY_PREVIEW_RATE_LIMIT")
        assert read(import_path)["total"]==10
        # The cap is project-scoped, not workspace-global.
        new_project(project_name+"-isolated");assert p!=primary
        cfg=read(project_path)["configVersionId"];preview_count=commit_count=0
        other=upload_payload(body(),small,3);assert preview_count==commit_count==1 and read(import_path)["total"]==1
        select_paths(primary);cfg=new_cfg;reselect();assert read(import_path)["total"]==10
        # Exact current and frozen result UI, masked UI8 export of historical plan.
        open_stored();stored.get_by_role("button",name=re.compile(re.escape(none_run)+"$")).click()
        expect(detail.get_by_text("Нет подходящих сохранённых строк; это не подтверждает отсутствие запросов или нулевой спрос.",exact=True)).to_be_visible(timeout=20000)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click()
        expect(detail.get_by_text("Строка №1",exact=False)).to_be_visible(timeout=20000)
        dash=page.get_by_role("region",name="Сводный аудит",exact=True);dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click()
        sel=dash.locator("#summary-stored");expect(sel.locator("option[value='"+rid+"']")).to_have_count(1,timeout=20000);expect(sel).to_have_value("");sel.select_option(rid)
        dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click();expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        download_path=downloaded.value.path();assert download_path is not None;dump=download_path.read_text();snapshot=json.loads(dump);assert snapshot["schemaVersion"]=="adops-dashboard-v8"
        index=snapshot["stored"];assert index["run"]["coverage"]=={"numerator":0,"denominator":1,"value":0} and index["run"]["quality"] is None
        assert len(index["evidence"])==2 and {e["ordinal"] for e in index["evidence"] if e["kind"]=="QUERY"}=={1,3}
        assert index["rules"][0]["ruleId"]=="N-01" and index["rules"][0]["evidenceIds"]==check_n01(rid,pos,first,[1,3],2)[0]["N-01"]["evidenceIds"]
        for term in ('"analyticsRow"','"querySha256"','"rawFileSha256"','"receipt"','"receiptSummary"','"expectedDomain"',raw_prefix,filename):
            assert term not in dump
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (import_path+"/"+first["importId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click()
        expect(detail.get_by_text("Строка №1",exact=False)).to_be_visible(timeout=20000)
        assert len(ui_post)==4 and not blocked and not leaks
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==111 and read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6af actual local V29 owner synthetic QUERY 90 complete days, 100-prefix/108 matched, legal unknown/stale/short/nonfinal/non-WEB, 28-day N07 disjoint, A16 SUMMARY, N26 residual, invalid metadata/extra source, frozen replay/rotation, 429 isolated project, masked UI8, mocked viewer UI; no provider or target navigation.")
    finally:browser.close()
