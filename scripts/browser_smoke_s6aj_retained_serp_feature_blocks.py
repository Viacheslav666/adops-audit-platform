"""V075 actual loopback nginx/Chromium: native synthetic V045/V071 reports,
explicit N04-only and mixed legacy/corpus UI plans, exact retained sparse block
ordinals and UTC, absence/precedence, F5/historical replay and viewer presentation.
No provider/target navigation. Viewer presentation mocked; database ACL real.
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
from synthetic_serp_corpus_host_fixture import normalized_fixture as corpus_fixture
from synthetic_serp_feature_block_fixture import normalized_fixture,PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL,PRIVATE_QUESTION

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_SERP_FEATURE_BLOCK_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="UI-S6aj-synthetic-feature-blocks-"+str(time.time_ns())
source="SERP_ADVANCED_OWNER";corpus_source="SERP_ADVANCED_CORPUS_OWNER";gsc_source="GSC_QUERY_CSV"
revision="stored-import-evaluator-v33"
pos="RETAINED_SERP_TOP_LEVEL_FEATURE_BLOCKS"
absent="OWNER_SELECTED_SERP_REPORT_REQUIRED";stale="FRESH_COMPATIBLE_SERP_REPORT_REQUIRED"
corrected="SERP_QUERY_CORRECTION_REPORTED";empty="NO_RETAINED_SERP_FEATURE_BLOCK"
missing=["APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","CONTENT_TYPE_CLASSIFICATION",
    "INDEPENDENT_NATIVE_SERP_VERIFICATION","LOCAL_PACK_OBSERVATIONS","MANUAL_AMBIGUOUS_INTENT_REVIEW",
    "REPRESENTATIVE_SERP_COVERAGE","TARGET_PAGE_CONTENT_EVIDENCE","VERIFIED_QUERY_INTENT_MATCH"]
extra={absent:"OWNER_SELECTED_SERP_REPORT",stale:"FRESH_COMPATIBLE_SERP_REPORT",
    corrected:"UNCORRECTED_REPORTED_QUERY_CONTEXT",empty:"RETAINED_SERP_FEATURE_BLOCKS",pos:None}
raw_gsc="synthetic-v075-raw-query"
private=(PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL,PRIVATE_QUESTION,raw_gsc,"google.com","synthetic-v075-answer",
    "synthetic-v075-alternate","synthetic-v073-query-","synthetic-v073-title")

with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block")
        blocked,leaks,ui_posts,history_reads,member_reads,serp_reads,serp_details=[],[],[],[],[],[],[]
        project=plan_path=run_path=corpus_path=config_path=old_commit=None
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
                if u.path==old_commit:serp_reads.append(u.path)
                if old_commit and u.path.startswith(old_commit+'/'):serp_details.append(u.path)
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
        # Real local native mask/import with explicit original gaps and unavailable
        # snippet/PAA children. The independent corpus uses two other real originals.
        obs=(datetime.now(timezone.utc)-timedelta(hours=1)).strftime("%Y-%m-%dT%H:%M:%SZ")
        obs_stale=(datetime.now(timezone.utc)-timedelta(days=3)).strftime("%Y-%m-%dT%H:%M:%SZ")
        def import_raw(raw):
            masked=json.loads(raw)
            pr=post(old_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(raw).decode("ascii"),
                "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
            imp=post(old_commit,{"previewId":pr["previewId"],"previewHash":pr["previewHash"],"confirmImport":True},str(uuid.uuid4()))
            assert imp["receipt"]==pr["receipt"] and imp["configVersionId"]==cfg
            assert imp["receipt"]["items"]==masked["items"] and imp["receipt"]["observedAt"]==masked["observedAt"]
            return imp
        reports={k:import_raw(normalized_fixture(v,k,t)) for k,v,t in (
            ("mixed","mixed",obs),("stale","mixed",obs_stale),("corrected","corrected",obs),("empty","empty",obs))}
        report=reports["mixed"];expected=[{"itemOrdinal":x["itemOrdinal"],"blockType":x["type"],"observedAt":obs}
            for x in report["receipt"]["items"] if x["type"] in ("FEATURED_SNIPPET","PEOPLE_ALSO_ASK")]
        assert [x["itemOrdinal"] for x in expected]==[2,4,5,7]
        assert [x["blockType"] for x in expected]==["FEATURED_SNIPPET"]*2+["PEOPLE_ALSO_ASK"]*2
        items={x["itemOrdinal"]:x for x in report["receipt"]["items"]}
        assert items[2]["url"]["state"]=="USABLE" and items[4]["url"]["state"]=="UNSAFE_OR_UNSUPPORTED"
        assert len(items[5]["details"]["questions"])==1 and not items[7]["details"]["questions"]
        assert {3,6}.isdisjoint(items) and reports["corrected"]["receipt"]["spellState"]=="CORRECTION_REPORTED"
        assert reports["empty"]["receipt"]["counts"]["featuredSnippetItems"]==reports["empty"]["receipt"]["counts"]["paaItems"]==0
        originals=[import_raw(corpus_fixture("joint",q,0,obs)) for q in ("corpus-first","corpus-second")]
        selected=[{"importId":r["importId"],"normalizedSha256":r["receipt"]["normalizedSha256"]} for r in originals]
        pv=post(corpus_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"members":selected,
            "confirmAuthorizedAggregation":True,"confirmDeclaredSelectedCore":True,"acknowledgeUnverifiedAndNoCoverage":True})
        saved=post(corpus_path,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmCorpus":True},str(uuid.uuid4()))
        assert saved["receipt"]==pv["receipt"] and saved["configVersionId"]==cfg
        assert saved["receipt"]["coreCount"]==saved["receipt"]["eligibleDepth10Count"]==2
        assert report["importId"] not in [r["importId"] for r in originals]
        assert read(old_commit)["total"]==6 and read(corpus_path)["items"]==[saved]
        ref_s={"source":source,"importId":report["importId"]};ref_c={"source":corpus_source,"importId":saved["corpusId"]}
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.get_by_label("Подтверждённый локальный импорт SERP",exact=True)
        corpus_chooser=stored.locator("#stored-source-serp_advanced_corpus_owner")
        corpus_list=stored.get_by_role("button",name=re.compile(r"^(Открыть|Обновить) список корпусов SERP$"))
        def open_stored():
            if opener.is_visible():opener.click()
        def open_rules():
            section=stored.locator("details").filter(has=page.get_by_text("Выбор правил каталога",exact=True))
            expect(section).to_have_count(1)
            if section.get_attribute("open") is None:section.locator("summary").click()
        def reselect():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace);selector.select_option(value=p)
            expect(page.get_by_role("heading",name=project_name,exact=True)).to_be_visible(timeout=20000)
        def request(rules,sources):
            return {"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":rules,"sourceImports":sources,"maxAgeDays":1,"importantUrlSha256":[]}
        def scenario(rules,sources):
            plan=post(plan_path,request(rules,sources))
            key=str(uuid.uuid4());run=post(run_path,{"planId":plan["planId"],"planHash":plan["planHash"]},key)
            return plan,run,key
        def rules_evidence(runid):
            rr=read(run_path+"/"+runid+"/rules")["items"];ev=read(run_path+"/"+runid+"/evidence")["items"]
            byid={e["evidenceId"]:e for e in ev}
            assert len(byid)==len(ev)==len({(e["source"],e["importId"],e["kind"],e["ordinal"]) for e in ev})
            assert set(i for r in rr for i in r["evidenceIds"])==set(byid)
            assert all(term not in json.dumps((rr,ev),ensure_ascii=False) for term in private)
            return rr,ev,byid
        def verify(runid,reason=pos,source_report=report,legacy=False,with_corpus=False):
            rr,ev,byid=rules_evidence(runid);byrule={r["ruleId"]:r for r in rr}
            r=byrule["N-04"]
            assert set(r)=={"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount","authorizesMetricPass"}
            assert r["status"]=="COMPLETED" and r["complete"] is False and r["authorizesMetricPass"] is False
            assert r["reasonCodes"]==[reason] and r["missingSources"]==sorted(missing+([extra[reason]] if extra[reason] else []))
            assert r["omittedEvidenceCount"]==0
            linked=r["evidenceIds"];assert len(set(linked))==len(linked)
            if reason==pos:
                assert r["verdict"]=="PARTIAL" and len(linked)==r["matchedEvidenceCount"]==len(expected)
                actual=[]
                for id0 in linked:
                    e=byid[id0]
                    assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","sourceTrust","serpFeatureBlock"}
                    assert e["kind"]=="SERP_FEATURE_BLOCK" and e["source"]==source and e["importId"]==source_report["importId"]
                    assert e["normalizedSha256"]==source_report["receipt"]["normalizedSha256"] and e["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
                    assert e["ordinal"]==e["serpFeatureBlock"]["itemOrdinal"]
                    actual.append(e["serpFeatureBlock"])
                assert actual==expected
            else:
                assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==0 and not linked
            assert set(linked)=={e["evidenceId"] for e in ev if e["kind"]=="SERP_FEATURE_BLOCK"}
            assert all(set(linked).isdisjoint(other["evidenceIds"]) for other in rr if other["ruleId"]!="N-04")
            if legacy:
                n44,n45=byrule["N-44"],byrule["N-45"]
                assert n44["reasonCodes"]==["SERP_RETAINED_FEATURED_SNIPPET_WITH_SOURCE"]
                assert n45["reasonCodes"]==["SERP_RETAINED_PEOPLE_ALSO_ASK_QUESTION"]
                assert n44["verdict"]==n45["verdict"]=="PARTIAL"
                assert n44["matchedEvidenceCount"]==1 and n45["matchedEvidenceCount"]==2
                n44row=[byid[i] for i in n44["evidenceIds"]];n45rows=[byid[i] for i in n45["evidenceIds"]]
                assert all(x["kind"]=="SERP_ROW" and x["source"]==source and x["importId"]==source_report["importId"] for x in n44row+n45rows)
                assert [(x["ordinal"],x["serpRow"]["itemOrdinal"],x["serpRow"]["rowKind"]) for x in n44row]==[(2,2,"BLOCK")]
                assert [(x["ordinal"],x["serpRow"]["itemOrdinal"],x["serpRow"]["rowKind"]) for x in n45rows]==[(4,5,"BLOCK"),(5,5,"QUESTION")]
                assert {x["ordinal"] for x in n44row+n45rows}<={x["itemOrdinal"] for x in expected}
                assert len(n44["serpWitnessGroups"])==len(n45["serpWitnessGroups"])==1
                assert n44["serpWitnessGroups"][0]["itemOrdinal"]==2 and n45["serpWitnessGroups"][0]["itemOrdinal"]==5
            if with_corpus:
                for rule,kind,count in (("N-03","SERP_CORPUS_PAIR",1),("N-14","SERP_CORPUS_HOST",15),("N-15","SERP_CORPUS_MEMBER_RANKS",2)):
                    if rule not in byrule:continue
                    other=byrule[rule];assert other["verdict"]=="PARTIAL" and other["matchedEvidenceCount"]==count
                    assert len(other["evidenceIds"])==count and all(byid[i]["source"]==corpus_source and byid[i]["kind"]==kind and byid[i]["importId"]==saved["corpusId"] for i in other["evidenceIds"])
            return rr,ev
        def visible_result(legacy=False,joint=False):
            section=result.get_by_label("Сохранённые блоки выдачи (N-04)",exact=True)
            expect(section).to_be_visible(timeout=20000)
            expect(section.get_by_text("Сохранённые блоки: 4 · Featured Snippet: 2 · People Also Ask: 2",exact=True)).to_be_visible(timeout=20000)
            nodes=section.locator(":scope > ol > li");expect(nodes).to_have_count(len(expected))
            labels={"FEATURED_SNIPPET":"Featured Snippet","PEOPLE_ALSO_ASK":"People Also Ask"}
            for i,b in enumerate(expected):
                node=nodes.nth(i);expect(node).to_be_visible()
                link=node.locator(":scope > a")
                expect(link).to_have_text(f'Исходный элемент №{b["itemOrdinal"]} · {labels[b["blockType"]]}')
                expect(link).to_have_attribute("href",re.compile(r"^#stored-evidence-[0-9a-f-]{36}$"))
                expect(node.locator(":scope > p")).to_have_text(f'Наблюдение (UTC): {b["observedAt"]}')
            restricted=[report["receipt"][k] for k in ("normalizedSha256","querySha256","searchDomainSha256","expectedOriginSha256")]
            for row in report["receipt"]["items"]:
                url=row.get("url")
                if url and url["state"]=="USABLE":restricted.extend([url["urlSha256"],url["hostSha256"]])
            assert all(term not in section.inner_text() for term in [*private,*restricted])
            if legacy:
                witnesses=result.get_by_label("Сохранённые положительные наблюдения SERP",exact=True)
                expect(witnesses).to_have_count(2)
                expect(witnesses.filter(has_text="Сохранённый Featured Snippet с допустимым маскированным источником.")).to_have_count(1)
                expect(witnesses.filter(has_text="Сохранённый вопрос People Also Ask №1.")).to_have_count(1)
            if joint:
                expect(result.get_by_label("Сохранённое пересечение органического ТОП-10 N-03",exact=True).get_by_text(
                    re.compile(r"^Положительные пары: 1\."))).to_be_visible(timeout=20000)
                expect(result.get_by_label("Сохранённая инвентаризация хостов N-14",exact=True).get_by_text(
                    re.compile(r"^Положительные хосты: 15\."))).to_be_visible(timeout=20000)
                expect(result.get_by_label("Сохранённые минимальные группы органического ранга (N-15)",exact=True).get_by_text(
                    re.compile(r"^Положительные отчёты: 2\."))).to_be_visible(timeout=20000)
        def ui_scenario(legacy=False,joint=False):
            global allow_ui
            posts_before=len(ui_posts);details_before=len(serp_details);history_before=len(history_reads)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^N-04 ·")).check()
            if legacy:
                for rule in ("N-44","N-45"):stored.get_by_role("checkbox",name=re.compile(r"^"+rule+r" ·")).check()
            if joint:
                for rule in ("N-03","N-14","N-15"):stored.get_by_role("checkbox",name=re.compile(r"^"+rule+r" ·")).check()
            expect(chooser).to_have_count(1);expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
            expect(chooser.locator("option[value='"+report["importId"]+"']")).to_have_count(1,timeout=20000)
            assert len(ui_posts)==posts_before and len(serp_details)==details_before and len(history_reads)==history_before
            chooser.select_option(report["importId"])
            if joint:
                expect(corpus_chooser).to_have_value("");expect(prepare).to_be_disabled();corpus_list.click()
                expect(corpus_chooser.locator("option[value='"+saved["corpusId"]+"']")).to_have_count(1,timeout=20000)
                expect(corpus_chooser).to_have_value("");expect(prepare).to_be_disabled();corpus_chooser.select_option(saved["corpusId"])
            expect(prepare).to_be_enabled(timeout=20000)
            if not legacy:assert len(serp_details)==details_before
            else:assert report["importId"] in [p.rsplit("/",1)[1] for p in serp_details[details_before:]]
            assert not member_reads and len(ui_posts)==posts_before
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("1")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json()
            expected_rules=sorted(["N-04"]+(["N-44","N-45"] if legacy else [])+(["N-03","N-14","N-15"] if joint else []))
            assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==expected_rules and not frozen["unsupportedRuleIds"]
            snap=next(s for s in frozen["sources"] if s["source"]==source);assert snap["importId"]==report["importId"] and snap["freshness"]=="FRESH"
            assert snap["normalizedSha256"]==report["receipt"]["normalizedSha256"] and snap["receipt"]["counts"]["featuredSnippetItems"]==snap["receipt"]["counts"]["paaItems"]==2
            assert snap["receipt"]["observedAt"]==obs and "items" not in snap["receipt"]
            if joint:assert len(frozen["sources"])==2 and next(s for s in frozen["sources"] if s["source"]==corpus_source)["importId"]==saved["corpusId"]
            else:assert len(frozen["sources"])==1
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            assert response.value.status==201;run=response.value.json()
            assert run["evaluatorRevision"]==revision and run["verdictCounts"]["PARTIAL"]==len(expected_rules) and run["verdictCounts"]["PASS"]==0 and run["quality"] is None
            assert len(ui_posts)==posts_before+2
            sent=ui_posts[posts_before][2]["sourceImports"];wanted=[ref_s]+([ref_c] if joint else [])
            assert len(sent)==len(wanted) and sorted(sent,key=lambda s:s["source"])==sorted(wanted,key=lambda s:s["source"])
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            visible_result(legacy,joint)
            rr,ev=verify(run["runId"],legacy=legacy,with_corpus=joint)
            assert len(ev)==4+(3 if legacy else 0)+(18 if joint else 0)
            assert read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            if not legacy:assert len(serp_details)==details_before
            return frozen,run,key,rr,ev
        frozen,run,frozen_key,first_rules,first_evidence=ui_scenario()
        rid=run["runId"];before_runs=read(run_path);reselect()
        assert read(run_path)==before_runs and len(ui_posts)==2 and not serp_details
        mixed_plan,mixed_run,_,_,_=ui_scenario(legacy=True)
        reselect();joint_plan,joint_run,_,_,_=ui_scenario(joint=True)
        assert len(ui_posts)==6 and read(old_commit)["total"]==6 and read(corpus_path)["items"]==[saved] and not member_reads
        # Exact old witness history, independent source identity and negative precedence.
        old_plan,old_run,old_key=scenario(["N-44","N-45"],[ref_s]);assert old_plan["evaluatorRevision"]=="stored-import-evaluator-v14"
        old_rr,old_ev,old_by=rules_evidence(old_run["runId"]);new_rr,new_ev,new_by=rules_evidence(mixed_run["runId"])
        for r in old_rr:
            newer=next(x for x in new_rr if x["ruleId"]==r["ruleId"])
            def comparable(rule,by):
                refs={i:(by[i]["kind"],by[i]["ordinal"]) for i in rule["evidenceIds"]}
                groups=[{k:refs[v] if k.endswith("EvidenceId") else v for k,v in g.items()} for g in rule["serpWitnessGroups"]]
                return {k:v for k,v in rule.items() if k not in ("evidenceIds","serpWitnessGroups")},groups,[{k:v for k,v in by[i].items() if k!="evidenceId"} for i in rule["evidenceIds"]]
            assert comparable(r,old_by)==comparable(newer,new_by)
        for k,reason in (("stale",stale),("corrected",corrected),("empty",empty)):
            ref={"source":source,"importId":reports[k]["importId"]}
            rules=["N-04","N-44","N-45"] if k=="corrected" else ["N-04"]
            np,nr,_=scenario(rules,[ref]);assert np["evaluatorRevision"]==revision
            verify(nr["runId"],reason,reports[k],legacy=k=="corrected")
        np,nr,_=scenario(["N-03","N-04"],[ref_c]);assert np["evaluatorRevision"]==revision
        verify(nr["runId"],absent,with_corpus=True)
        # Actual GSC owner source without Google/provider. Missing V045 remains NO_DATA.
        end=(datetime.now(ZoneInfo("America/Los_Angeles")).date()-timedelta(days=2))
        csv=("Query,Clicks,Impressions,CTR,Position\n"+raw_gsc+",1,20,5%,40\n").encode("ascii")
        gp=post(gsc_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(end-timedelta(days=89)).isoformat(),"endDate":end.isoformat(),"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(csv).decode("ascii")})
        g=post(gsc_commit,{"previewId":gp["previewId"],"previewHash":gp["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        ref_g={"source":gsc_source,"importId":g["importId"]}
        np,nr,_=scenario(["N-01","N-04"],[ref_g]);assert np["evaluatorRevision"]==revision
        verify(nr["runId"],absent)
        np,nr,_=scenario(["N-01","N-04","N-44","N-45"],[ref_s]);assert np["evaluatorRevision"]==revision
        mixed_rr,_=verify(nr["runId"],legacy=True);assert next(r for r in mixed_rr if r["ruleId"]=="N-01")["verdict"]=="NO_DATA"
        for rules,sources in ((["N-04"],[]),(["N-04"],[ref_c]),(["N-04","N-44"],[ref_g]),
            (["N-03","N-04"],[ref_s]),(["N-01","N-04"],[ref_s]),(["N-04","N-44"],[ref_s,ref_c])):
            post(plan_path,request(rules,sources),status=400)
        before_runs=read(run_path);detail_count=len(serp_details)
        # F5: no new mutation, no automatic latest, no full report GET to read N04.
        reselect();open_stored();assert read(run_path)==before_runs and len(ui_posts)==6
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible_result()
        assert len(serp_details)==detail_count
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        assert read(project)["configVersionId"]!=cfg
        replay=post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_key)
        assert replay==run and read(plan_path+"/"+frozen["planId"])==frozen and verify(rid)==(first_rules,first_evidence)
        old_replay=post(run_path,{"planId":old_plan["planId"],"planHash":old_plan["planHash"]},old_key)
        assert old_replay==old_run and read(plan_path+"/"+old_plan["planId"])==old_plan and rules_evidence(old_run["runId"])[:2]==(old_rr,old_ev)
        assert read(run_path)==before_runs and len(ui_posts)==6
        open_stored();open_rules();stored.get_by_role("checkbox",name=re.compile(r"^N-04 ·")).check()
        expect(chooser).to_have_value("");page.wait_for_load_state("networkidle",timeout=20000)
        old_option=chooser.locator("option[value='"+report["importId"]+"']")
        if old_option.count():expect(old_option).to_be_disabled()
        expect(prepare).to_be_disabled()
        # Real ACL tests run in PostgreSQL; mocked viewer here tests only presentation.
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible_result()
        assert not blocked and not leaks and len(ui_posts)==6 and not member_reads and len(serp_details)==detail_count
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==114
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6aj actual local native V045/V071 feature blocks, explicit N04/legacy F/corpus plans one launch each, exact sparse ords 2,4,5,7, independently masked legacy types/refs and corpus counts, absent GSC/corpus, stale/corrected/empty, F5 no auto launch/detail, old history/replay/config and mocked viewer PASS; no provider or target navigation.")
    finally:browser.close()
