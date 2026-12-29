"""V074 actual loopback nginx/Chromium: native synthetic V045/V071 imports,
explicit N15-only and shared N03+N14+N15 UI plans, exact retained member rank,
host and pair witnesses, mixed older N01, common STALE with fresh retained
members, F5, historical replay and viewer presentation. No provider/target
navigation. Viewer presentation mocked; real role/ACL/forgery tests are PostgreSQL.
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
from synthetic_serp_corpus_host_fixture import normalized_fixture,PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_SERP_CORPUS_MEMBER_RANKS_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog="2026-12-23-v1";project_name="UI-S6ai-synthetic-member-ranks-"+str(time.time_ns())
source="SERP_ADVANCED_CORPUS_OWNER";gsc_source="GSC_QUERY_CSV"
revision="stored-import-evaluator-v32"
host_pos="RETAINED_SERP_CORPUS_HOST_QUERY_INVENTORY";pos="RETAINED_SERP_CORPUS_MEMBER_HOST_BEST_RANKS";pair_pos="RETAINED_SERP_CORPUS_PAIR_THREE_COMMON_URLS";missing_source="OWNER_SELECTED_SERP_CORPUS_REQUIRED"
pair_missing=["APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION","APPROVED_QUERY_INVENTORY","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
    "MANUAL_INCOMPLETE_DEPTH_REVIEW","MANUAL_MIXED_INTENT_REVIEW","REPRESENTATIVE_SERP_COVERAGE","SIGNIFICANT_URL_PARAMETER_REVIEW"]
host_missing=sorted(["APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION","APPROVED_QUERY_INVENTORY",
    "COMPETITORS_DOMAIN_LABS_OBSERVATIONS","INDEPENDENT_NATIVE_REPORT_VERIFICATION","MANUAL_GEOGRAPHY_OFFER_AUDIENCE_REVIEW",
    "MANUAL_INCOMPLETE_DEPTH_REVIEW","MANUAL_RELEVANT_COMPETITOR_SELECTION","REPRESENTATIVE_SERP_COVERAGE","VERIFIED_QUERY_CLUSTER_MEMBERSHIP"])
missing=sorted(["APPROVED_HOST_GROUPING_RULE","APPROVED_MARKET_DEVICE_SCOPE_VERIFICATION","APPROVED_QUERY_INVENTORY",
    "APPROVED_RELEVANT_COMPETITOR_SET","GEO_AI_OVERVIEW_CITATION_OBSERVATIONS","INDEPENDENT_NATIVE_REPORT_VERIFICATION",
    "MANUAL_INCOMPLETE_DEPTH_REVIEW","OPENSEO_SAVED_KEYWORDS_SNAPSHOT","VERIFIED_COMPARABLE_QUERY_PERIODS","VERIFIED_VISIBILITY_DENOMINATORS"])
raw_gsc="synthetic-v074-raw-query"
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
        # Exact observation dates deliberately straddle the inclusive 1d cutoff
        # on ONE UTC day, using midnight/last whole second of the prior day.
        # Near UTC rollover do not race the clock: wait at most 3 min for next day.
        now=datetime.now(timezone.utc)
        midnight=(now+timedelta(days=1)).replace(hour=0,minute=0,second=0,microsecond=0)
        if (midnight-now).total_seconds()<180:time.sleep((midnight-now).total_seconds()+1)
        day=(datetime.now(timezone.utc)-timedelta(days=1)).date()
        obs_stale=day.isoformat()+"T00:00:00Z";obs=day.isoformat()+"T23:59:59Z"
        originals=[]
        for variant,query,at in (("joint","first",obs),("joint","second",obs),("standalone","third",obs_stale),("missing","fourth",obs)):
            raw=normalized_fixture(variant,query,0,at)
            pr=post(old_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(raw).decode("ascii"),
                "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
            imp=post(old_commit,{"previewId":pr["previewId"],"previewHash":pr["previewHash"],"confirmImport":True},str(uuid.uuid4()))
            assert imp["receipt"]==pr["receipt"] and imp["configVersionId"]==cfg;originals.append(imp)
        selected=[{"importId":r["importId"],"normalizedSha256":r["receipt"]["normalizedSha256"]} for r in originals]
        pv=post(corpus_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"members":selected,
            "confirmAuthorizedAggregation":True,"confirmDeclaredSelectedCore":True,"acknowledgeUnverifiedAndNoCoverage":True})
        saved=post(corpus_path,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmCorpus":True},str(uuid.uuid4()))
        assert saved["receipt"]==pv["receipt"] and saved["configVersionId"]==cfg
        assert saved["receipt"]["coreCount"]==4 and saved["receipt"]["eligibleDepth10Count"]==3
        assert read(old_commit)["total"]==4 and read(corpus_path)["items"]==[saved]
        # Independent exact projection from actual original retained source: full
        # eligible ASCII hash roster incl stale-only hosts, then fresh filter.
        roster=saved["receipt"]["members"];eligible=[i for i in range(1,5) if roster[i-1]["eligibleDepth10"]]
        fresh=[i for i in eligible if roster[i-1]["observedAt"]==obs];assert len(eligible)==3 and len(fresh)==2
        i,j=fresh
        def groups(member,key):
            result={}
            for row in member["rows"]:
                assert row["url"]["state"]=="USABLE"
                result.setdefault(row["url"][key],[]).append(row["itemOrdinal"])
            return result
        all_hosts={}
        for i0 in eligible:
            for h,ordinals in groups(roster[i0-1],"hostSha256").items():
                all_hosts.setdefault(h,[]).append({"memberOrdinal":i0,"observedAt":roster[i0-1]["observedAt"],"itemOrdinals":sorted(ordinals)})
        expected_hosts=[]
        for host_ord,h in enumerate(sorted(all_hosts),1):
            matches=[m for m in all_hosts[h] if m["memberOrdinal"] in fresh]
            if matches:expected_hosts.append({"hostOrdinal":host_ord,"matchedQueryCount":len(matches),"memberMatches":matches})
        # Derive N15 from original retained rows, NOT from filtered N14 results.
        host_ordinals={h:i for i,h in enumerate(sorted(all_hosts),1)}
        expected_ranks=[]
        for m in fresh:
            by_host={}
            for row in roster[m-1]["rows"]:
                assert row["url"]["state"]=="USABLE"
                by_host.setdefault(host_ordinals[row["url"]["hostSha256"]],[]).append(
                    {"rankGroup":row["rankGroup"],"itemOrdinal":row["itemOrdinal"]})
            matches=[]
            for host_ordinal,items in sorted(by_host.items()):
                items=sorted(items,key=lambda row:row["rankGroup"])
                matches.append({"hostOrdinal":host_ordinal,"minRankGroup":items[0]["rankGroup"],
                    "bestItemOrdinal":items[0]["itemOrdinal"],"rows":items})
            all_rows=sorted([row for h in matches for row in h["rows"]],key=lambda row:row["rankGroup"])
            assert [r["rankGroup"] for r in all_rows]==list(range(1,11))
            assert [r["itemOrdinal"] for r in all_rows]==sorted({r["itemOrdinal"] for r in all_rows})
            expected_ranks.append({"memberOrdinal":m,"observedAt":roster[m-1]["observedAt"],"hostMatches":matches})
        assert len(expected_ranks)==2 and all(len(m["hostMatches"])==8 for m in expected_ranks)
        assert len(all_hosts)==25 and len(expected_hosts)==15
        assert sorted(h["matchedQueryCount"] for h in expected_hosts)==[1]*14+[2]
        common_host=next(h for h in expected_hosts if h["matchedQueryCount"]==2)
        assert [len(m["itemOrdinals"]) for m in common_host["memberMatches"]]==[3,3]
        left,right=groups(roster[i-1],"urlSha256"),groups(roster[j-1],"urlSha256")
        common=sorted(set(left)&set(right),key=lambda h:min(left[h]));assert len(common)==3
        expected_pair={"pairOrdinal":((i-1)*(8-i))//2+j-i,"leftMemberOrdinal":i,"rightMemberOrdinal":j,
            "leftObservedAt":obs,"rightObservedAt":obs,"commonDistinctUrlCount":3,
            "commonUrlGroups":[{"leftItemOrdinals":left[h],"rightItemOrdinals":right[h]} for h in common]}
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        def open_stored():
            if opener.is_visible():opener.click()
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.locator("#stored-source-serp_advanced_corpus_owner")
        open_list=stored.get_by_role("button",name=re.compile(r"^(Открыть|Обновить) список корпусов SERP$"))
        def open_rules():
            section=stored.locator("details").filter(has=page.get_by_text("Выбор правил каталога",exact=True))
            expect(section).to_have_count(1)
            if section.get_attribute("open") is None:section.locator("summary").click()
        def reselect():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace);selector.select_option(value=p)
            expect(page.get_by_role("heading",name=project_name,exact=True)).to_be_visible(timeout=20000)
        def snapshot(frozen):
            assert frozen["evaluatorRevision"]==revision
            assert len(frozen["sources"])==1 and frozen["sources"][0]["importId"]==saved["corpusId"]
            snap=frozen["sources"][0];summary=snap["receiptSummary"]
            assert snap["freshness"]=="STALE" and snap["normalizedSha256"]==saved["receipt"]["normalizedSha256"]
            assert (summary["coreCount"],summary["eligibleDepth10Count"],summary["freshEligibleCount"])==(4,3,2)
            assert (summary["selectedPairCount"],summary["eligiblePairCount"],summary["freshComparablePairCount"])==(6,3,1)
            return snap
        def verify(runid,reason=pos,with_pair=False):
            rr=read(run_path+"/"+runid+"/rules")["items"];ev=read(run_path+"/"+runid+"/evidence")["items"]
            byid={e["evidenceId"]:e for e in ev};assert len(byid)==len(ev)
            def rule(id0,positive,miss,kind,payload,expected,ordinal_field):
                r=next(r for r in rr if r["ruleId"]==id0)
                assert r["status"]=="COMPLETED" and r["complete"] is False and r["authorizesMetricPass"] is False and r["omittedEvidenceCount"]==0
                assert r["reasonCodes"]==[positive if reason==pos else reason] and r["missingSources"]==sorted(miss+([] if reason==pos else ["OWNER_SELECTED_SERP_CORPUS"]))
                linked=r["evidenceIds"]
                if reason==pos:
                    assert r["verdict"]=="PARTIAL" and r["matchedEvidenceCount"]==len(linked)==len(expected)
                    rows=[]
                    for id1 in linked:
                        e=byid[id1]
                        assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","sourceTrust",payload}
                        assert e["source"]==source and e["importId"]==saved["corpusId"] and e["kind"]==kind
                        assert e["normalizedSha256"]==saved["receipt"]["normalizedSha256"] and e["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
                        assert e["ordinal"]==e[payload][ordinal_field]
                        rows.append(e[payload])
                    assert rows==expected
                else:
                    assert r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==0 and not linked
                return set(linked)
            rank_links=rule("N-15",pos,missing,"SERP_CORPUS_MEMBER_RANKS","serpCorpusMemberRanks",expected_ranks,"memberOrdinal")
            if with_pair:
                host_links=rule("N-14",host_pos,host_missing,"SERP_CORPUS_HOST","serpCorpusHost",expected_hosts,"hostOrdinal")
                pair_links=rule("N-03",pair_pos,pair_missing,"SERP_CORPUS_PAIR","serpCorpusPair",[expected_pair],"pairOrdinal")
                assert not rank_links&host_links and not rank_links&pair_links and not host_links&pair_links
            else:
                assert all(e["kind"] not in ("SERP_CORPUS_HOST","SERP_CORPUS_PAIR") for e in ev)
            if reason!=pos:assert all(row["source"]!=source for row in ev)
            all_links=[id0 for rule0 in rr for id0 in rule0["evidenceIds"]]
            assert len(set(all_links))==len(all_links)==len(ev) and set(all_links)==set(byid)
            assert all(term not in json.dumps((rr,ev),ensure_ascii=False) for term in private)
            return rr,ev
        def visible_result(joint=False):
            rank=result.get_by_label("Сохранённые минимальные группы органического ранга (N-15)",exact=True)
            expect(rank).to_be_visible(timeout=20000)
            expect(rank.get_by_text(re.compile(r"Положительные отчёты: 2\."))).to_be_visible(timeout=20000)
            member_nodes=rank.locator(":scope > ol > li")
            expect(member_nodes).to_have_count(len(expected_ranks))
            for member_index,m in enumerate(expected_ranks):
                member=member_nodes.nth(member_index)
                expect(member).to_be_visible()
                expect(member.locator(":scope > a")).to_have_text(f'Отчёт №{m["memberOrdinal"]}')
                expect(member.locator(":scope > div > p")).to_have_text(f'Отчёт №{m["memberOrdinal"]} · UTC {m["observedAt"]}.')
                host_nodes=member.locator(":scope > div > ul > li")
                expect(host_nodes).to_have_count(len(m["hostMatches"]))
                for host_index,h in enumerate(m["hostMatches"]):
                    host_node=host_nodes.nth(host_index)
                    expect(host_node).to_be_visible()
                    label=f'Хост №{h["hostOrdinal"]}: минимальный rank_group {h["minRankGroup"]}; исходный номер лучшей строки {h["bestItemOrdinal"]}.'
                    # Exact direct React text, excluding the nested list of rank evidence.
                    direct=host_node.evaluate("(node) => Array.from(node.childNodes).filter(child => child.nodeType === 3).map(child => child.textContent).join('')")
                    assert direct==label
                    row_nodes=host_node.locator(":scope > ul > li")
                    expect(row_nodes).to_have_count(len(h["rows"]))
                    expect(row_nodes).to_have_text([f'rank_group {row["rankGroup"]} · исходная строка {row["itemOrdinal"]}' for row in h["rows"]])
                    for row_index in range(len(h["rows"])):
                        expect(row_nodes.nth(row_index)).to_be_visible()
            expect(rank.get_by_text(re.compile("не сравнение видимости",re.IGNORECASE))).to_be_visible()
            if joint:
                host=result.get_by_label("Сохранённая инвентаризация хостов N-14",exact=True)
                expect(host).to_be_visible(timeout=20000)
                expect(host.get_by_text(re.compile("Положительные хосты: 15"))).to_be_visible(timeout=20000)
                for h in expected_hosts:
                    expect(host.get_by_text(f'Хост №{h["hostOrdinal"]}: уникальных выбранных запросов {h["matchedQueryCount"]}.',exact=True)).to_be_visible()
                pair=result.get_by_label("Сохранённое пересечение органического ТОП-10 N-03",exact=True)
                expect(pair.get_by_text("Положительные пары: 1. Это сохранённое свидетельство, не подтверждение кластеров или текущего ранга.",exact=True)).to_be_visible(timeout=20000)
                expect(pair.get_by_text(re.compile("^Исходные позиции строк: слева"))).to_have_count(3,timeout=20000)
        def ui_scenario(joint=False):
            global allow_ui
            posts_before=len(ui_posts);reads_before=len(history_reads)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^N-15 ·")).check()
            if joint:
                stored.get_by_role("checkbox",name=re.compile(r"^N-03 ·")).check()
                stored.get_by_role("checkbox",name=re.compile(r"^N-14 ·")).check()
            expect(stored.get_by_text("Корпус SERP для N-03" if joint else "Корпус SERP для N-15",exact=True)).to_have_count(1)
            expect(chooser).to_have_count(1);expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
            page.wait_for_timeout(200)
            assert len(ui_posts)==posts_before and len(history_reads)==reads_before and not member_reads
            open_list.click()
            expect(chooser.locator("option[value='"+saved["corpusId"]+"']")).to_have_count(1,timeout=20000)
            expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
            chooser.select_option(saved["corpusId"]);expect(prepare).to_be_enabled(timeout=20000)
            assert len(ui_posts)==posts_before and len(history_reads)==reads_before+1 and not member_reads
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("1")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json();snapshot(frozen)
            assert frozen["ruleIds"]==frozen["supportedRuleIds"]==(["N-03","N-14","N-15"] if joint else ["N-15"]) and not frozen["unsupportedRuleIds"]
            plan_region=stored.get_by_label("Закреплённая область N-15",exact=True)
            expect(plan_region).to_be_visible(timeout=20000)
            expect(plan_region.get_by_text("Выбрано отчётов: 4; допустимые ТОП-10: 3; свежие допустимые: 2.",exact=True)).to_be_visible()
            if joint:
                expect(stored.get_by_label("Закреплённая область N-03",exact=True).get_by_text("Выбранные пары: 6; Допустимые пары: 3; Свежие сравнимые пары: 1.",exact=True)).to_be_visible()
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            assert response.value.status==201;run=response.value.json()
            assert run["evaluatorRevision"]==revision and run["verdictCounts"]["PARTIAL"]==(3 if joint else 1) and run["verdictCounts"]["PASS"]==0 and run["quality"] is None
            assert len(ui_posts)==posts_before+2 and ui_posts[posts_before][2]["sourceImports"]==[{"source":source,"importId":saved["corpusId"]}]
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            visible_result(joint)
            rr,ev=verify(run["runId"],with_pair=joint)
            assert len(ev)==(18 if joint else 2)
            assert read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            return frozen,run,key,rr,ev
        frozen,run,frozen_key,first_rules,first_evidence=ui_scenario()
        rid=run["runId"];before_runs=read(run_path);reselect()
        assert read(run_path)==before_runs and len(ui_posts)==2
        combined,combined_run,_,_,_=ui_scenario(joint=True)
        assert len(ui_posts)==4 and read(old_commit)["total"]==4 and read(corpus_path)["items"]==[saved] and not member_reads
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
            return {"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":rules,"sourceImports":sources,"maxAgeDays":1,"importantUrlSha256":[]}
        def scenario(rules,sources):
            plan=post(plan_path,request(rules,sources))
            r=post(run_path,{"planId":plan["planId"],"planHash":plan["planHash"]},str(uuid.uuid4()))
            return plan,r
        # The old source can be stale at maxAgeDays=1; same old outcome must
        # survive both mixed paths, and no new host/PASS can be invented.
        old_plan,old_run=scenario(["N-01"],[ref_g]);assert old_plan["evaluatorRevision"]=="stored-import-evaluator-v29"
        mixed,mixed_run=scenario(["N-03","N-14","N-15","N-01"],[ref_c,ref_g]);assert mixed["evaluatorRevision"]==revision
        rr,ev=verify(mixed_run["runId"],with_pair=True);old_n=read(run_path+"/"+old_run["runId"]+"/rules")["items"][0]
        new_n=next(x for x in rr if x["ruleId"]=="N-01")
        for k in ("status","verdict","complete","reasonCodes","missingSources","matchedEvidenceCount","omittedEvidenceCount"):assert old_n[k]==new_n[k]
        other_refs=set(new_n["evidenceIds"])
        assert len(ev)==18+len(other_refs)
        host_links=set(next(x for x in rr if x["ruleId"]=="N-14")["evidenceIds"])
        pair_links=set(next(x for x in rr if x["ruleId"]=="N-03")["evidenceIds"])
        rank_links=set(next(x for x in rr if x["ruleId"]=="N-15")["evidenceIds"])
        assert not (host_links|pair_links|rank_links)&other_refs
        absent_plan,absent_run=scenario(["N-03","N-14","N-15","N-01"],[ref_g]);assert absent_plan["evaluatorRevision"]==revision and len(absent_plan["sources"])==1
        verify(absent_run["runId"],missing_source,with_pair=True)
        for rules,sources in ((["N-01"],[ref_c]),(["N-15","N-01"],[ref_c]),(["N-15","N-14","N-03","N-01"],[ref_c]),(["N-15"],[]),(["N-03","N-14","N-15"],[])):
            post(plan_path,request(rules,sources),status=400)
        before_runs=read(run_path)
        # F5 no new mutation or automatic latest corpus selection.
        reselect();open_stored();assert read(run_path)==before_runs and len(ui_posts)==4
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible_result()
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        assert read(project)["configVersionId"]!=cfg
        replay=post(run_path,{"planId":frozen["planId"],"planHash":frozen["planHash"]},frozen_key)
        assert replay==run and read(plan_path+"/"+frozen["planId"])==frozen and verify(rid)==(first_rules,first_evidence)
        assert read(run_path)==before_runs and len(ui_posts)==4
        open_stored();open_rules()
        stored.get_by_role("checkbox",name=re.compile(r"^N-15 ·")).check()
        open_list.click()
        expect(chooser).to_have_value("");old_option=chooser.locator("option[value='"+saved["corpusId"]+"']")
        page.wait_for_load_state("networkidle",timeout=20000)
        if old_option.count():expect(old_option).to_be_disabled()
        expect(prepare).to_be_disabled()
        # Real restricted membership is exercised in PG; this verifies viewer presentation only.
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible_result()
        assert not blocked and not leaks and len(ui_posts)==4 and not member_reads
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==105
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        print("Browser S6ai actual local native V045/V071 synthetic corpus, explicit N15 and combined N03+N14+N15 selections/one launch each, common STALE fresh 2 member ranks+15 hosts+1 pair, exact original rank/item/host/member ordinals, old N01 and absent corpus, F5 no auto launch, config rotation/replay and mocked viewer PASS; no provider or target navigation.")
    finally:browser.close()
