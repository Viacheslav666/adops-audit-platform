"""V072 actual loopback nginx/Chromium: immutable saved synthetic V045/V071
imports, explicit N-03 UI source selection and launch, exact frozen denominators
and ordinal witnesses; mixed old GSC admission, frozen replay and viewer UI.
No target navigation, new provider task, OAuth or actual provider request.
Fixture viewer UI is mocked; real role/ACL/forgery tests are in PostgreSQL.
"""
import base64
from datetime import datetime, timedelta, timezone
import json
import os
import re
import time
import uuid
from urllib.parse import urlparse
from zoneinfo import ZoneInfo
from playwright.sync_api import sync_playwright,expect
from synthetic_serp_corpus_overlap_fixture import normalized_fixture,PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_SERP_CORPUS_OVERLAP_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="UI-S6ag-synthetic-overlap-"+str(time.time_ns())
source="SERP_ADVANCED_CORPUS_OWNER";gsc_source="GSC_QUERY_CSV"
revision="stored-import-evaluator-v30"
pos="RETAINED_SERP_CORPUS_PAIR_THREE_COMMON_URLS";missing_source="OWNER_SELECTED_SERP_CORPUS_REQUIRED"
missing=["APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION","APPROVED_QUERY_INVENTORY","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
    "MANUAL_INCOMPLETE_DEPTH_REVIEW","MANUAL_MIXED_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE","SIGNIFICANT_URL_PARAMETER_REVIEW"]
raw_gsc="synthetic-v072-raw-query"
private=(PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL,raw_gsc,"google.com")

with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block")
        blocked,leaks,ui_posts,history_reads,member_reads=[],[],[],[],[]
        project=plan_path=run_path=corpus_path=config_path=None
        viewer=False
        allow_ui=None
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
                if u.path==corpus_path:history_reads.append(u.path)
                if corpus_path and u.path.startswith(corpus_path+"/"):member_reads.append(u.path)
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
        old_preview=project+"/serp-advanced-import-previews";old_commit=project+"/serp-advanced-imports"
        corpus_preview=project+"/serp-corpus-previews";corpus_path=project+"/serp-corpora"
        gsc_preview=project+"/gsc-query-import-previews";gsc_commit=project+"/gsc-query-imports"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def assert_no_store(response):
            assert "no-store" in response.headers.get("cache-control","") and "etag" not in response.headers
        def read(endpoint):
            assert endpoint.startswith("/api/v1/")
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            if endpoint.startswith((corpus_path,old_commit,old_preview,corpus_preview)):assert_no_store(response)
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (old_preview,old_commit,corpus_preview,corpus_path,gsc_preview,gsc_commit,plan_path,run_path)
            csrf=read("/api/v1/csrf");h={**headers,csrf["headerName"]:csrf["token"],"Content-Type":"application/json"}
            if key:h["Idempotency-Key"]=key
            response=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000)
            actual=response.status;obj=response.json()
            if actual!=status:
                got=obj.get("code") if isinstance(obj,dict) else None
                if not isinstance(got,str) or not re.fullmatch(r"[A-Z0-9_]{1,80}",got):got="UNAVAILABLE"
                raise AssertionError(f"Local fixture expected HTTP {status}, got {actual} {got}")
            if actual==201 and endpoint in (old_preview,old_commit,corpus_preview,corpus_path):assert_no_store(response)
            return obj
        cfg=read(project)["configVersionId"];assert read(old_commit)=={"items":[],"total":0} and read(corpus_path)=={"items":[],"nextCursor":None}
        assert read(run_path)=={"items":[],"total":0}
        obs=(datetime.now(timezone.utc)-timedelta(hours=1)).replace(microsecond=0).isoformat().replace("+00:00","Z")
        originals=[]
        for variant,query in (("overlap10","first"),("overlap3","second"),("missing","third")):
            raw=normalized_fixture(variant,query,0,obs)
            pr=post(old_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(raw).decode("ascii"),
                "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
            imp=post(old_commit,{"previewId":pr["previewId"],"previewHash":pr["previewHash"],"confirmImport":True},str(uuid.uuid4()))
            assert imp["receipt"]==pr["receipt"] and imp["configVersionId"]==cfg;originals.append(imp)
        selected=[{"importId":r["importId"],"normalizedSha256":r["receipt"]["normalizedSha256"]} for r in originals]
        pv=post(corpus_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"members":selected,
            "confirmAuthorizedAggregation":True,"confirmDeclaredSelectedCore":True,"acknowledgeUnverifiedAndNoCoverage":True})
        saved=post(corpus_path,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmCorpus":True},str(uuid.uuid4()))
        assert saved["receipt"]==pv["receipt"] and saved["configVersionId"]==cfg
        assert saved["receipt"]["coreCount"]==3 and saved["receipt"]["eligibleDepth10Count"]==2
        assert read(old_commit)["total"]==3 and read(corpus_path)["items"]==[saved]
        # Independent expected masked pair shape derived from actual original ordinal groups.
        roster=saved["receipt"]["members"];eligible=[i for i in range(1,4) if roster[i-1]["eligibleDepth10"]];i,j=eligible
        def groups(member):
            result={}
            for row in member["rows"]:
                assert row["url"]["state"]=="USABLE"
                result.setdefault(row["url"]["urlSha256"],[]).append(row["itemOrdinal"])
            return result
        left,right=groups(roster[i-1]),groups(roster[j-1])
        common=sorted(set(left)&set(right),key=lambda h:min(left[h]));assert len(common)==3
        expected_pair={"pairOrdinal":((i-1)*(6-i))//2+j-i,"leftMemberOrdinal":i,"rightMemberOrdinal":j,
            "leftObservedAt":obs,"rightObservedAt":obs,"commonDistinctUrlCount":3,
            "commonUrlGroups":[{"leftItemOrdinals":left[h],"rightItemOrdinals":right[h]} for h in common]}
        assert any(len(g["leftItemOrdinals"])>1 or len(g["rightItemOrdinals"])>1 for g in expected_pair["commonUrlGroups"])
        # Actual browser choice from scoped saved corpus history; no auto latest, member reads or plan/launch.
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        def open_stored():
            if opener.is_visible():opener.click()
        open_stored();prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        def open_rules():
            section=stored.locator("details").filter(has=page.get_by_text("Выбор правил каталога",exact=True))
            expect(section).to_have_count(1)
            if section.get_attribute("open") is None:section.locator("summary").click()
        open_rules();stored.get_by_role("checkbox",name=re.compile(r"^N-03 ·")).check()
        area=stored.get_by_label("Выбор источника N-03",exact=True)
        chooser=stored.locator("#stored-source-serp_advanced_corpus_owner")
        expect(area).to_be_visible();expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
        page.wait_for_timeout(200)
        assert not ui_posts and not history_reads and not member_reads
        area.get_by_role("button",name="Открыть список корпусов SERP",exact=True).click()
        expect(chooser.locator("option[value='"+saved["corpusId"]+"']")).to_have_count(1,timeout=20000)
        expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
        chooser.select_option(saved["corpusId"]);expect(prepare).to_be_enabled(timeout=20000)
        assert not ui_posts and len(history_reads)==1 and not member_reads
        stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
        allow_ui=plan_path
        with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
        allow_ui=None
        assert response.value.status==201;frozen=response.value.json()
        assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==["N-03"] and not frozen["unsupportedRuleIds"]
        assert frozen["sources"][0]["importId"]==saved["corpusId"]
        snap=frozen["sources"][0];summary=snap["receiptSummary"]
        assert snap["freshness"]=="FRESH" and snap["normalizedSha256"]==saved["receipt"]["normalizedSha256"]
        assert (summary["coreCount"],summary["eligibleDepth10Count"],summary["freshEligibleCount"])==(3,2,2)
        assert (summary["selectedPairCount"],summary["eligiblePairCount"],summary["freshComparablePairCount"])==(3,1,1)
        plan_region=stored.get_by_label("Закреплённая область N-03",exact=True)
        expect(plan_region).to_be_visible(timeout=20000)
        expect(plan_region.get_by_text("Выбранные пары: 3; Допустимые пары: 1; Свежие сравнимые пары: 1.",exact=True)).to_be_visible()
        expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
        allow_ui=run_path
        with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
        allow_ui=None
        assert response.value.status==201;run=response.value.json();rid=run["runId"]
        assert run["evaluatorRevision"]==revision and run["verdictCounts"]["PARTIAL"]==1 and run["verdictCounts"]["PASS"]==0 and run["quality"] is None
        assert len(ui_posts)==2 and ui_posts[0][2]["sourceImports"]==[{"source":source,"importId":saved["corpusId"]}]
        frozen_key=ui_posts[1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",frozen_key or "")
        assert ui_posts[1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
        detail=result.get_by_label("Сохранённое пересечение органического ТОП-10 N-03",exact=True)
        def visible_result():
            expect(detail).to_be_visible(timeout=20000)
            expect(detail.get_by_text("Положительные пары: 1. Это сохранённое свидетельство, не подтверждение кластеров или текущего ранга.",exact=True)).to_be_visible()
            expect(detail.get_by_text(re.compile("^Исходные позиции строк: слева"))).to_have_count(3,timeout=20000)
        visible_result()
        def verify_n03(runid,reason=pos):
            rr=read(run_path+"/"+runid+"/rules")["items"];ev=read(run_path+"/"+runid+"/evidence")["items"]
            r=next(r for r in rr if r["ruleId"]=="N-03");byid={e["evidenceId"]:e for e in ev}
            assert r["status"]=="COMPLETED" and r["complete"] is False and r["authorizesMetricPass"] is False and r["omittedEvidenceCount"]==0
            assert r["reasonCodes"]==[reason]
            assert r["missingSources"]==sorted(missing+([] if reason==pos else ["OWNER_SELECTED_SERP_CORPUS"]))
            linked=r["evidenceIds"]
            if reason==pos:
                assert r["verdict"]=="PARTIAL" and r["matchedEvidenceCount"]==len(linked)==1
                e=byid[linked[0]];assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","sourceTrust","serpCorpusPair"}
                assert e["source"]==source and e["importId"]==saved["corpusId"] and e["kind"]=="SERP_CORPUS_PAIR"
                assert e["ordinal"]==expected_pair["pairOrdinal"] and e["serpCorpusPair"]==expected_pair
                assert e["normalizedSha256"]==snap["normalizedSha256"] and e["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
            else:
                assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==0 and not linked
                assert all(row["source"]!=source for row in ev)
            assert all(term not in json.dumps((rr,ev),ensure_ascii=False) for term in private)
            return rr,ev
        first_rules,first_evidence=verify_n03(rid)
        assert len(first_evidence)==1 and read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+rid)==run
        assert not member_reads and read(old_commit)["total"]==3 and read(corpus_path)["items"]==[saved]
        # Actual GSC owner source, no Google/provider; exact old N01-only residual independently retained.
        end=(datetime.now(ZoneInfo("America/Los_Angeles")).date()-timedelta(days=2))
        csv=("Query,Clicks,Impressions,CTR,Position\n"+raw_gsc+",1,20,5%,40\n").encode("ascii")
        gp=post(gsc_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(end-timedelta(days=89)).isoformat(),"endDate":end.isoformat(),"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(csv).decode("ascii")})
        g=post(gsc_commit,{"previewId":gp["previewId"],"previewHash":gp["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        ref_g={"source":gsc_source,"importId":g["importId"]};ref_c={"source":source,"importId":saved["corpusId"]}
        def request(rules,sources):
            return {"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":rules,"sourceImports":sources,"maxAgeDays":30,"importantUrlSha256":[]}
        def scenario(rules,sources):
            plan=post(plan_path,request(rules,sources))
            r=post(run_path,{"planId":plan["planId"],"planHash":plan["planHash"]},str(uuid.uuid4()))
            return plan,r
        old_plan,old_run=scenario(["N-01"],[ref_g]);assert old_plan["evaluatorRevision"]=="stored-import-evaluator-v29"
        mixed,mixed_run=scenario(["N-03","N-01"],[ref_c,ref_g]);assert mixed["evaluatorRevision"]==revision
        rr,ev=verify_n03(mixed_run["runId"]);old_n=read(run_path+"/"+old_run["runId"]+"/rules")["items"][0]
        new_n=next(x for x in rr if x["ruleId"]=="N-01")
        for k in ("status","verdict","complete","reasonCodes","missingSources","matchedEvidenceCount","omittedEvidenceCount"):assert old_n[k]==new_n[k]
        assert old_n["verdict"]=="PARTIAL" and len(ev)==2
        pair_links=set(next(x for x in rr if x["ruleId"]=="N-03")["evidenceIds"]);assert not pair_links.intersection(new_n["evidenceIds"])
        assert set(e["evidenceId"] for e in ev)==pair_links|set(new_n["evidenceIds"])
        absent_plan,absent_run=scenario(["N-03","N-01"],[ref_g]);assert absent_plan["evaluatorRevision"]==revision and len(absent_plan["sources"])==1
        verify_n03(absent_run["runId"],missing_source)
        post(plan_path,request(["N-01"],[ref_c]),status=400);post(plan_path,request(["N-03","N-01"],[ref_c]),status=400);post(plan_path,request(["N-03"],[]),status=400)
        before_runs=read(run_path)
        def reselect():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace);selector.select_option(value=p)
            expect(page.get_by_role("heading",name=project_name,exact=True)).to_be_visible(timeout=20000)
        # F5 does not trigger a new plan/import/launch; current selection is explicit again.
        reselect();open_stored();assert read(run_path)==before_runs and len(ui_posts)==2
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible_result()
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        assert read(project)["configVersionId"]!=cfg
        replay=post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_key)
        assert replay==run and read(plan_path+"/"+frozen["planId"])==frozen and verify_n03(rid)==(first_rules,first_evidence)
        assert read(run_path)==before_runs and len(ui_posts)==2
        open_stored()
        open_rules()
        n03=stored.get_by_role("checkbox",name=re.compile(r"^N-03 ·"));n03.check()
        area.get_by_role("button",name=re.compile(r"^(Открыть|Обновить) список корпусов SERP$")).click()
        expect(chooser).to_have_value("");old_option=chooser.locator("option[value='"+saved["corpusId"]+"']")
        page.wait_for_load_state("networkidle",timeout=20000)
        if old_option.count():expect(old_option).to_be_disabled()
        expect(prepare).to_be_disabled()
        # Real restricted membership is exercised in PG; this verifies viewer presentation only.
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible_result()
        assert not blocked and not leaks and len(ui_posts)==2 and not member_reads
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==111
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6ag actual local native V045/V071 synthetic corpus, explicit N03 selection/one launch, exact denominators and original ordinal groups, mixed old N01, absent corpus, F5 no auto launch, config rotation/replay and mocked viewer PASS; no provider or target navigation.")
    finally:browser.close()
