"""V076 actual loopback nginx/Chromium: owner-held synthetic native PAGE CSV retained
positive AI rows, exact mixed prior source selection, immutable report provenance,
masked UI8, F5/replay and mocked viewer presentation. Never Google or target navigation.
Real DB role/history/load tests are separate mandatory gates.
"""
import base64, json, os, re, time, uuid
from datetime import datetime, timedelta, timezone
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
from synthetic_gsc_ai_page_fixture import owner_body,expected_positive,verify_receipt,PRIVATE_PREFIX,PACIFIC
from synthetic_serp_feature_block_fixture import normalized_fixture,PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL,PRIVATE_QUESTION
from synthetic_serp_corpus_host_fixture import normalized_fixture as corpus_fixture

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_GSC_AI_PAGE_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="UI-S6ak-synthetic-ai-page-"+str(time.time_ns())
source="GSC_PAGE_CSV";query_source="GSC_QUERY_CSV";serp_source="SERP_ADVANCED_OWNER";corpus_source="SERP_ADVANCED_CORPUS_OWNER"
revision="stored-import-evaluator-v34";kind="GSC_AI_PAGE_ROW"
pos="RETAINED_OWNER_DECLARED_GSC_AI_PAGE_ROWS";absent="OWNER_SELECTED_GSC_AI_PAGE_REPORT_REQUIRED"
scope="GSC_AI_PAGE_SCOPE_INCOMPATIBLE";incomplete="GSC_AI_PAGE_PERIOD_NOT_DECLARED_COMPLETE"
stale="FRESH_GSC_AI_PAGE_REPORT_REQUIRED";empty="NO_RETAINED_POSITIVE_GSC_AI_PAGE_ROWS"
missing=["DAILY_AI_TOTALS","DROPPED_OUT_PAGE_EVIDENCE","INDEX_STATUS_OBSERVATIONS","INDEPENDENT_GSC_VERIFICATION","SCHEDULED_INDEX_MONITORING"]
extra={pos:None,absent:"OWNER_SELECTED_GSC_PAGE_REPORT",scope:"GSC_AI_WEB_PAGE_SCOPE",
    incomplete:"COMPLETE_OWNER_DECLARED_GSC_PERIOD",stale:"FRESH_GSC_AI_PAGE_REPORT",empty:"RETAINED_POSITIVE_GSC_AI_PAGE_ROWS"}
labels={absent:"Отчёт страниц не выбран.",scope:"В выбранном отчёте не заявлены WEB и GENERATIVE_AI.",
    incomplete:"Период не заявлен завершённым или не завершился к моменту сохранения.",
    stale:"Нет свежего отчёта в закреплённом плане.",empty:"Нет сохранённых строк с положительными известными значениями"}
raw_query="synthetic-v076-private-query"
private=(PRIVATE_PREFIX,raw_query,PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL,PRIVATE_QUESTION,
         "synthetic-v073-query-","synthetic-v073-title")
def instant(x):return datetime.fromisoformat(x.replace("Z","+00:00"))
def utc_report_end(end):
    return datetime.combine(datetime.fromisoformat(end).date()+timedelta(days=1),datetime.min.time(),PACIFIC).astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")

with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block",accept_downloads=True)
        blocked,leaks,ui_posts,page_details=[],[],[],[]
        project=plan_path=run_path=page_commit=config_path=None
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
                if page_commit and u.path.startswith(page_commit+"/"):page_details.append(u.path)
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
        serp_preview=project+"/serp-advanced-import-previews";serp_commit=project+"/serp-advanced-imports"
        corpus_preview=project+"/serp-corpus-previews";corpus_path=project+"/serp-corpora"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            assert endpoint.startswith("/api/v1/")
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (page_preview,page_commit,query_preview,query_commit,serp_preview,serp_commit,corpus_preview,corpus_path,plan_path,run_path)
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
        def upload_page(variant="sparse",**kwargs):
            raw,body=owner_body(cfg,variant,**kwargs)
            preview=post(page_preview,body);verify_receipt(preview["result"],raw)
            imported=post(page_commit,{"previewId":preview["previewId"],"previewHash":preview["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
            assert imported["result"]==preview["result"] and imported["configVersionId"]==cfg and imported["status"]=="COMPLETED"
            assert all(term not in json.dumps(imported) for term in private)
            return imported
        first=upload_page()
        change=upload_page(scope="OVERALL")
        wrong_type=upload_page(search_type="WEB_MULTIMODAL")
        nonfinal=upload_page(final=False)
        old_age=upload_page(back=5)
        no_rows=upload_page("empty")
        not_elapsed=upload_page(back=0)
        assert read(page_commit)["total"]==7
        ref_page={"source":source,"importId":first["importId"]}
        end=datetime.now(PACIFIC).date()-timedelta(days=2)
        query=("Query,Clicks,Impressions,CTR,Position\n"+raw_query+",1,20,5%,40\n").encode("ascii")
        qpv=post(query_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(end-timedelta(days=89)).isoformat(),"endDate":end.isoformat(),"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(query).decode("ascii")})
        q=post(query_commit,{"previewId":qpv["previewId"],"previewHash":qpv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        assert q["result"]["rows"][0]["impressions"]==20
        ref_query={"source":query_source,"importId":q["importId"]}
        obs=(datetime.now(timezone.utc)-timedelta(hours=1)).strftime("%Y-%m-%dT%H:%M:%SZ")
        def import_serp(raw):
            pv=post(serp_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(raw).decode("ascii"),
                "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
            imp=post(serp_commit,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmImport":True},str(uuid.uuid4()))
            assert imp["receipt"]==pv["receipt"];return imp
        report=import_serp(normalized_fixture("mixed","ai-page-separate",obs))
        originals=[import_serp(corpus_fixture("joint",label,0,obs)) for label in ("ai-page-corpus-first","ai-page-corpus-second")]
        pv=post(corpus_preview,{"configVersionId":cfg,"catalogVersionId":catalog,
            "members":[{"importId":r["importId"],"normalizedSha256":r["receipt"]["normalizedSha256"]} for r in originals],
            "confirmAuthorizedAggregation":True,"confirmDeclaredSelectedCore":True,"acknowledgeUnverifiedAndNoCoverage":True})
        corpus=post(corpus_path,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmCorpus":True},str(uuid.uuid4()))
        assert corpus["receipt"]==pv["receipt"] and corpus["receipt"]["eligibleDepth10Count"]==2
        ref_serp={"source":serp_source,"importId":report["importId"]}
        ref_corpus={"source":corpus_source,"importId":corpus["corpusId"]}
        assert read(serp_commit)["total"]==3
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.locator("#stored-source-gsc_page_csv");query_chooser=stored.locator("#stored-source-gsc_query_csv")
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
            q=imported["result"];period={"startDate":q["startDate"],"endDate":q["endDate"],"reportEndAt":utc_report_end(q["endDate"])}
            return [{**x,**period} for x in expected_positive()]
        def verify(plan,run,reason=pos,imported=first):
            assert plan["evaluatorRevision"]==run["evaluatorRevision"]==revision
            assert run["verdictCounts"]["PASS"]==0 and run["quality"] is None
            rr,ev,byid=parts(run["runId"]);byrule={r["ruleId"]:r for r in rr};r=byrule["S-06"]
            assert set(r)=={"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount","authorizesMetricPass"}
            assert r["status"]=="COMPLETED" and r["complete"] is False and r["authorizesMetricPass"] is False
            assert r["reasonCodes"]==[reason] and r["missingSources"]==sorted(missing+([extra[reason]] if extra[reason] else []))
            assert r["omittedEvidenceCount"]==0
            linked=r["evidenceIds"];assert len(set(linked))==len(linked)
            if reason==pos:
                expected=wanted(imported)
                snap=next(s for s in plan["sources"] if s["source"]==source)
                assert snap["importId"]==imported["importId"] and snap["freshness"]=="FRESH" and snap["scope"]=="GENERATIVE_AI" and snap["searchType"]=="WEB"
                assert snap["ownerDeclaredFinal"] is True and "rows" not in snap
                assert instant(snap["observationAt"])==instant(expected[0]["reportEndAt"])
                assert r["verdict"]=="PARTIAL" and len(linked)==r["matchedEvidenceCount"]==len(expected)
                actual=[]
                for id0 in linked:
                    e=byid[id0]
                    assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","sourceTrust","gscAiPageRow"}
                    assert e["kind"]==kind and e["source"]==source and e["importId"]==imported["importId"]
                    assert e["normalizedSha256"]==snap["normalizedSha256"] and e["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
                    assert e["ordinal"]==e["gscAiPageRow"]["pageOrdinal"];actual.append(e["gscAiPageRow"])
                assert actual==expected
            else:
                assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==0 and not linked
            assert set(linked)=={e["evidenceId"] for e in ev if e["kind"]==kind}
            assert all(set(linked).isdisjoint(other["evidenceIds"]) for other in rr if other["ruleId"]!="S-06")
            return rr,ev
        section=result.get_by_label("Сохранённые данные страниц из ИИ-поиска Google (S-06)",exact=True)
        def visible(plan,run):
            expect(section).to_be_visible(timeout=20000)
            expect(section.get_by_text("Данные из выбранного владельцем отчёта, а не проверка Google. Дневной итог и статус индекса не подтверждены.",exact=True)).to_be_visible()
            expect(section.get_by_text("Сохранённые подходящие строки: 4; показано 4; не показано 0.",exact=True)).to_be_visible(timeout=20000)
            nodes=section.locator(":scope > ol > li");expect(nodes).to_have_count(4)
            expected=wanted(first);rr,ev=verify(plan,run);byid={e["evidenceId"]:e for e in ev}
            linked=next(r["evidenceIds"] for r in rr if r["ruleId"]=="S-06")
            snap=next(s for s in plan["sources"] if s["source"]==source)
            for i,b in enumerate(expected):
                node=nodes.nth(i);expect(node).to_be_visible()
                link=node.locator(":scope > a")
                expect(link).to_have_text(f'Исходная строка №{b["pageOrdinal"]}')
                expect(link).to_have_attribute("href","#stored-evidence-"+linked[i])
                def metric(field,marker):
                    return str(b[field]) if b[field] is not None else "В отчёте указан 0 — не подтверждённое нулевое значение" if marker in b["zeroEncoded"] else "Нет данных"
                lines=["Клики (по отчёту): "+metric("clicks","CLICKS"),"Показы (по отчёту): "+metric("impressions","IMPRESSIONS"),
                    f'Период (PT): {b["startDate"]} — {b["endDate"]}; окончание сохранённого отчёта (PT): {(datetime.fromisoformat(b["endDate"]).date()+timedelta(days=1)).isoformat()} 00:00; окончание отчёта (UTC): {b["reportEndAt"]}']
                expect(node.locator(":scope > p")).to_have_text(lines)
                card=result.locator("#stored-evidence-"+linked[i]);expect(card).to_be_visible()
                assert snap["normalizedSha256"][:12] not in card.inner_text()
            restricted=[first["result"]["propertySha256"],first["result"]["rawFileSha256"],snap["normalizedSha256"]]+[r["urlSha256"] for r in first["result"]["rows"]]
            assert all(term not in section.inner_text() for term in [*private,*restricted])
        def ui_scenario(mixed=False):
            global allow_ui
            posts_before=len(ui_posts);details_before=len(page_details)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^S-06 ·")).check()
            if mixed:stored.get_by_role("checkbox",name=re.compile(r"^N-01 ·")).check()
            expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
            expect(chooser.locator("option[value='"+first["importId"]+"']")).to_have_count(1,timeout=20000)
            expect(chooser.locator("option[value='"+first["importId"]+"']")).to_have_text(re.compile("WEB / GENERATIVE_AI.*OWNER_UPLOADED_UNVERIFIED"))
            expect(chooser.locator("option[value='"+change["importId"]+"']")).to_have_count(1) # incompatible remains visible, never replaced
            chooser.select_option(first["importId"])
            if mixed:
                expect(query_chooser).to_have_value("")
                expect(query_chooser.locator("option[value='"+q["importId"]+"']")).to_have_count(1,timeout=20000)
                query_chooser.select_option(q["importId"])
            expect(prepare).to_be_enabled(timeout=20000)
            assert len(ui_posts)==posts_before and len(page_details)==details_before
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json()
            expected_rules=sorted(["S-06"]+(["N-01"] if mixed else []))
            assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==expected_rules and not frozen["unsupportedRuleIds"]
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            assert response.value.status==201;run=response.value.json()
            assert len(ui_posts)==posts_before+2
            sent=ui_posts[posts_before][2]["sourceImports"];wanted_refs=[ref_page]+([ref_query] if mixed else [])
            assert sorted(sent,key=lambda s:s["source"])==sorted(wanted_refs,key=lambda s:s["source"])
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            visible(frozen,run)
            rr,ev=verify(frozen,run)
            if mixed:
                other=next(r for r in rr if r["ruleId"]=="N-01");assert other["verdict"]=="PARTIAL" and other["matchedEvidenceCount"]==1
                e=next(e for e in ev if e["evidenceId"] in other["evidenceIds"])
                assert e["source"]==query_source and e["importId"]==q["importId"] and e["kind"]=="QUERY"
            assert len(ev)==4+(1 if mixed else 0)
            assert read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            assert len(page_details)==details_before
            return frozen,run,key,rr,ev
        reselect();frozen,run,frozen_key,first_rr,first_ev=ui_scenario()
        rid=run["runId"];before_runs=read(run_path);reselect()
        assert read(run_path)==before_runs and len(ui_posts)==2
        mixed_plan,mixed_run,_,_,_=ui_scenario(mixed=True)
        assert len(ui_posts)==4
        # Exact retained-first prior behavior of shared legacy PAGE/A16.
        old_plan,old_run,old_key=scenario(["A-16"],[ref_page]);assert old_plan["evaluatorRevision"]=="stored-import-evaluator-v2"
        np,nr,_=scenario(["S-06","A-16"],[ref_page]);rr,ev=verify(np,nr)
        old_rr,old_ev,old_by=parts(old_run["runId"])
        old_rule=old_rr[0];new_rule=next(r for r in rr if r["ruleId"]=="A-16")
        assert old_rule["verdict"]==new_rule["verdict"]=="PARTIAL" and old_rule["reasonCodes"]==new_rule["reasonCodes"]
        def comparable(r,by):
            return ({k:v for k,v in r.items() if k!="evidenceIds"},[{k:v for k,v in by[i].items() if k!="evidenceId"} for i in r["evidenceIds"]])
        assert comparable(old_rule,old_by)==comparable(new_rule,{e["evidenceId"]:e for e in ev})
        assert any(e["kind"]=="SUMMARY" and e["source"]==source for e in ev)
        # Exact independent old feature/corpus sources and V34 PAGE trim.
        np,nr,_=scenario(["S-06","N-04","N-03"],[ref_page,ref_serp,ref_corpus]);rr,ev=verify(np,nr)
        for rule,k,n in (("N-04","SERP_FEATURE_BLOCK",4),("N-03","SERP_CORPUS_PAIR",1)):
            other=next(r for r in rr if r["ruleId"]==rule)
            assert other["verdict"]=="PARTIAL" and other["matchedEvidenceCount"]==n
            assert len([e for e in ev if e["kind"]==k and e["evidenceId"] in other["evidenceIds"]])==n
        absent_plan,absent_run,_=scenario(["S-06","N-01"],[ref_query]);verify(absent_plan,absent_run,absent)
        np,nr,_=scenario(["S-06","N-04"],[ref_serp]);verify(np,nr,absent)
        np,nr,_=scenario(["S-06","N-03"],[ref_corpus]);verify(np,nr,absent)
        negatives=[]
        for imported,reason,age in ((change,scope,30),(wrong_type,scope,30),(nonfinal,incomplete,30),(old_age,stale,1),(no_rows,empty,30)):
            np,nr,_=scenario(["S-06"],[{"source":source,"importId":imported["importId"]}],age)
            verify(np,nr,reason,imported);negatives.append((np,nr,reason))
        np,nr,_=scenario(["S-06"],[{"source":source,"importId":not_elapsed["importId"]}])
        if instant(not_elapsed["createdAt"])<instant(utc_report_end(not_elapsed["result"]["endDate"])):
            verify(np,nr,incomplete,not_elapsed);negatives.append((np,nr,incomplete))
        else:
            verify(np,nr,pos,not_elapsed) # true original cutoff across midnight
        for rules,sources in ((["S-06"],[]),(["S-06"],[ref_query]),(["S-06","N-01"],[ref_page]),
                              (["S-06","N-04"],[ref_page]),(["S-06","N-03"],[ref_page])):
            post(plan_path,request(rules,sources),status=400)
        unavailable_response=post(plan_path,request(["S-06","N-01"],[ref_query,{"source":source,"importId":str(uuid.uuid4())}]),status=409)
        assert unavailable_response["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        before_runs=read(run_path);detail_count=len(page_details)
        reselect();open_stored()
        assert read(run_path)==before_runs and len(ui_posts)==4
        for _,nr,reason in negatives:
            stored.get_by_role("button",name=re.compile(re.escape(nr["runId"])+"$")).click()
            expect(section.get_by_text(labels[reason],exact=reason!=empty)).to_be_visible(timeout=20000)
            expect(section.locator(":scope > ol > li")).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        assert len(page_details)==detail_count
        # Old frozen run and V34 replay survive actual config rotation; no latest source.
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
        open_stored();open_rules();stored.get_by_role("checkbox",name=re.compile(r"^S-06 ·")).check()
        expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
        old_option=chooser.locator("option[value='"+first["importId"]+"']")
        if old_option.count():expect(old_option).to_be_disabled()
        # Actual masked dashboard selection/export of frozen historical S06.
        dash=page.get_by_role("region",name="Сводный аудит",exact=True)
        dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click()
        sel=dash.locator("#summary-stored")
        expect(sel.locator("option[value='"+rid+"']")).to_have_count(1,timeout=20000);expect(sel).to_have_value("")
        sel.select_option(rid)
        dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click()
        expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        summary=dash.get_by_label("Сводка сохранённых данных страниц S-06",exact=True)
        expect(summary).to_be_visible(timeout=20000)
        expect(summary.get_by_text("Сохранённые подходящие строки: 4; показано 4; не показано 0.",exact=True)).to_be_visible()
        assert all(term not in summary.inner_text() for term in private)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        download_path=downloaded.value.path();assert download_path is not None
        dump=download_path.read_text();snapshot=json.loads(dump);assert snapshot["schemaVersion"]=="adops-dashboard-v8"
        index=snapshot["stored"];assert index["run"]["coverage"]=={"numerator":0,"denominator":1,"value":0} and index["run"]["quality"] is None
        assert index["rules"][0]["ruleId"]=="S-06" and index["rules"][0]["evidenceIds"]==first_rr[0]["evidenceIds"]
        assert len(index["evidence"])==4
        byid={e["evidenceId"]:e for e in index["evidence"]}
        assert [byid[i]["gscAiPageRow"] for i in index["rules"][0]["evidenceIds"]]==wanted(first)
        for term in ('"urlSha256"','"rawFileSha256"','"propertySha256"','"receipt"','"expectedDomain"',*private):
            assert term not in dump
        # Real role protection is covered by hosted PG; this is mocked viewer presentation.
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (page_commit+"/"+first["importId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        assert not blocked and not leaks and len(ui_posts)==4 and len(page_details)==detail_count
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==110
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6ak actual local native PAGE/QUERY/V045/V071, explicit S06 and S06+N01 UI plans one launch each, sparse original ords 1,3,4,7 exact known/null/encoded values and PT/UTC, retained A16 and old SERP/corpus, all six outcomes, F5 no autolaunch/no implicit detail, exact replay/config, masked dashboard and mocked viewer PASS; no provider or target navigation.")
    finally:browser.close()
