"""V084 actual isolated loopback browser, synthetic native V045 owner imports.
Existing V034/V018 and V081 masked sources plus normal guarded V015 SQL lifecycle
for exact old-rule comparisons; no external provider or target navigation.
Only viewer presentation is mocked, all source, plan and rule/evidence API is real.
"""
import base64,csv,hashlib,io,json,os,re,subprocess,time,uuid
from datetime import datetime,timedelta,timezone,time as wall_time
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
from synthetic_n08_organic_candidates_fixture import normalized_fixture
from synthetic_paa_gsc_question_pairs_fixture import question_title,QUERY_PREFIX
from synthetic_gsc_openseo_pair_fixture import PACIFIC,report_end
from synthetic_har_http_comparison_freshness_fixture import read_fixture,derive_fixture

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_N08_ORGANIC_CANDIDATES_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
if not re.fullmatch(r"adops-ci-[0-9]+-[0-9]+-retained",os.environ.get("COMPOSE_PROJECT_NAME","")) or os.environ.get("POSTGRES_DB")!="adops_ci" or os.environ.get("POSTGRES_USER")!="adops_ci" or os.environ.get("DOCKER_HOST") or os.environ.get("DOCKER_CONTEXT"):
    raise SystemExit("Disposable retained CI stack only")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b";catalog="2026-12-23-v1"
# Keep the already guarded V083 lifecycle helper's exact project prefix.
project_name="V083 Synthetic Fixture V084 "+str(time.time_ns())
source="GSC_PAGE_CSV";open_source="OPENSEO";query_source="GSC_QUERY_CSV"
F="SERP_ADVANCED_OWNER";J="GSC_QUERY_PAGE_DAY_CSV";H="HAR_HTTP_COMPARISON_OWNER"
revision="stored-import-evaluator-v41";kind="SERP_N08_ORGANIC_ROW"
pos="RETAINED_N08_TOP10_ORGANIC_CANDIDATES";absent="OWNER_SELECTED_N08_SERP_REPORT_REQUIRED"
stale="N08_FRESH_SERP_REPORT_REQUIRED";corrected="N08_SERP_QUERY_CORRECTION_REPORTED"
empty="N08_NO_RETAINED_TOP10_ORGANIC_ROWS";conflicting="N08_AMBIGUOUS_URL_HOST_DECLARATION"
no_hash="N08_OWNER_TARGET_COMMITMENT_REQUIRED";no_own="N08_NO_RETAINED_DECLARED_OWN_TARGET"
multiple="N08_MULTIPLE_RETAINED_DECLARED_OWN_TARGETS";insufficient="N08_INSUFFICIENT_EXTERNAL_HOST_CANDIDATES"
extra={absent:"OWNER_SELECTED_SERP_REPORT",stale:"FRESH_COMPATIBLE_SERP_REPORT",
       corrected:"UNCORRECTED_REPORTED_QUERY_CONTEXT",empty:"RETAINED_TOP10_USABLE_ORGANIC_ROWS",
       conflicting:"CONSISTENT_RETAINED_URL_HOST_DECLARATIONS",no_hash:"OWNER_DECLARED_TARGET_URL_COMMITMENT",
       no_own:"RETAINED_DECLARED_OWN_TARGET",multiple:"UNAMBIGUOUS_RETAINED_OWN_TARGET",
       insufficient:"THREE_TO_FIVE_RETAINED_EXTERNAL_HOST_CANDIDATES"}
labels={absent:"Не выбран сохранённый отчёт SERP.",stale:"Сохранённый отчёт недостаточно свежий.",
        corrected:"В отчёте заявлено исправление запроса.",empty:"Нет подходящих сохранённых органических строк с rank_group до 10.",
        conflicting:"Неоднозначная декларация связи URL и хоста.",no_hash:"Не указан точный SHA-256 целевого URL владельца.",
        no_own:"Не найдено совпадение с заявленным целевым URL и хостом проекта.",
        multiple:"Совпало несколько различных заявленных целевых URL.",
        insufficient:"Недостаточно кандидатов с отличающимися точными хостами (нужно минимум три)."}
missing=["AI_OVERVIEW_REFERENCE_SCOPE_REVIEW","APPROVED_QUERY_CLUSTER_AND_MARKET_SCOPE","COMPARABLE_PAGE_SELECTION_REVIEW",
         "CONTENT_BLOCK_COMPARISON","INDEPENDENT_NATIVE_SERP_VERIFICATION","OWN_PAGE_CONTENT_EVIDENCE","PEER_PAGE_CONTENT_EVIDENCE",
         "REPRESENTATIVE_SERP_COVERAGE","ROBOTS_AND_ACCESS_VERIFICATION","VERIFIED_QUERY_INTENT_MATCH","VERIFIED_URL_ORIGIN_AND_OWNERSHIP"]
own="https://example.com/n08-own";other="https://example.com/n08-other";qid="v084-browser"
seed_text=QUERY_PREFIX+qid;one=question_title(qid,1);two=question_title(qid,2)
joint_page="https://example.com/fixture-n08-joint-page";raw_query="synthetic-v084-query"
PRIVATE_PREFIX="https://example.com/n12/"
private=(own,other,seed_text,one,two,joint_page,raw_query,PRIVATE_PREFIX,"synthetic-v075-title","synthetic-v075-answer",
         "synthetic-v075-query-","synthetic-v080-question-","google.com","peer-a.example.com","fixture-item","synthetic-conflicting-exact-host")
sha=lambda b:hashlib.sha256(b).hexdigest()
hs=lambda s:sha(s.encode("utf-8"))
def instant(value):return datetime.fromisoformat(value.replace("Z","+00:00"))
def ref(kind,row):return {"source":kind,"importId":row["importId"]}
with sync_playwright() as pw:
    executable=os.environ.get("ADOPS_CHROMIUM")
    browser=pw.chromium.launch(**({"executable_path":executable} if executable else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block",accept_downloads=True)
        blocked,leaks,ui_posts,page_details=[],[],[],[]
        project=plan_path=run_path=page_commit=open_path=config_path=har_commit=serp_commit=joint_commit=None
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
                if (page_commit and u.path.startswith(page_commit+"/")) or (open_path and u.path.startswith(open_path+"/")) or (har_commit and u.path.startswith(har_commit+"/")) or (serp_commit and u.path.startswith(serp_commit+"/")) or (joint_commit and u.path.startswith(joint_commit+"/")):page_details.append(u.path)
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
        serp_preview=project+"/serp-advanced-import-previews";serp_commit=project+"/serp-advanced-imports"
        joint_preview=project+"/gsc-query-page-day-import-previews";joint_commit=project+"/gsc-query-page-day-imports"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            assert endpoint.startswith("/api/v1/")
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200,f"Expected successful local GET, got {response.status}"
            if endpoint.startswith((serp_preview,serp_commit)):assert "no-store" in response.headers.get("cache-control","") and "etag" not in response.headers
            return response.json()
        def post(endpoint,body,key=None,status=201):
            assert endpoint in (page_preview,page_commit,query_preview,query_commit,har_preview,har_commit,serp_preview,serp_commit,joint_preview,joint_commit,plan_path,run_path)
            csrf=read("/api/v1/csrf");h={**headers,csrf["headerName"]:csrf["token"],"Content-Type":"application/json"}
            if key:h["Idempotency-Key"]=key
            response=page.request.post(base+endpoint,headers=h,data=body,max_redirects=0,timeout=30000)
            actual=response.status;obj=response.json()
            if actual not in (status if isinstance(status,tuple) else (status,)):
                got=obj.get("code") if isinstance(obj,dict) else None
                if not isinstance(got,str) or not re.fullmatch(r"[A-Z0-9_]{1,80}",got):got="UNAVAILABLE"
                raise AssertionError(f"Local fixture expected HTTP {status}, got {actual} {got}")
            if actual==201 and endpoint in (serp_preview,serp_commit):assert "no-store" in response.headers.get("cache-control","") and "etag" not in response.headers
            return obj
        cfg=read(project)["configVersionId"];assert read(page_commit)=={"items":[],"total":0} and read(run_path)=={"items":[],"total":0}
        actor=read("/api/v1/me")["username"];assert actor=="fixture-owner"
        def sql_fixture(filename,iid,**options):
            helper=Path(__file__).parent/"fixtures"/filename
            cmd=["docker","compose","--project-name",os.environ["COMPOSE_PROJECT_NAME"],"exec","-T","db","psql","-qAt","-U","adops_ci","-d","adops_ci",
                "-v","workspace="+workspace,"-v","project="+p,"-v","config="+cfg,"-v","owner="+actor,"-v","import_id="+iid,"-v","fixture_token="+("V083_LOCAL_SYNTHETIC_ONLY" if filename=="v083_openseo_receipt.sql" else "V084_LOCAL_SYNTHETIC_ONLY")]
            for k,v in options.items():cmd+=["-v",k+"="+v]
            completed=subprocess.run(cmd+["-f","/dev/stdin"],input=helper.read_bytes(),capture_output=True,timeout=60)
            assert completed.returncode==0,"Local guarded disposable SQL fixture failed"
            return completed.stdout.decode().strip()
        assert read(serp_commit)==read(joint_commit)=={"items":[],"total":0}
        day=datetime.now(PACIFIC).date()-timedelta(days=2)
        obs=datetime.combine(day,wall_time(12),PACIFIC).astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
        old_obs=(datetime.now(timezone.utc)-timedelta(days=40)).strftime("%Y-%m-%dT%H:%M:%SZ")
        def upload_serp(variant,queryid,date):
            raw=normalized_fixture(variant,queryid,date);masked=json.loads(raw)
            pv=post(serp_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(raw).decode("ascii"),
               "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
            imp=post(serp_commit,{"previewId":pv["previewId"],"previewHash":pv["previewHash"],"confirmImport":True},str(uuid.uuid4()))
            assert imp["receipt"]==pv["receipt"] and imp["configVersionId"]==cfg
            assert imp["receipt"]["items"]==masked["items"] and imp["receipt"]["observedAt"]==date
            assert all(term not in json.dumps(imp) for term in private)
            return imp
        first=upload_serp("sparse",qid,obs);three=upload_serp("three",qid+"-three",obs)
        two_hosts=upload_serp("two",qid+"-two",obs);ineligible=upload_serp("noeligible",qid+"-empty",obs)
        spell=upload_serp("corrected",qid+"-spell",obs);old=upload_serp("sparse",qid+"-old",old_obs)
        # Explicit normalized owner-mask adversary, not a purported native round trip.
        inconsistent=upload_serp("conflicting",qid+"-conflict",obs)
        fr=ref(F,first)
        original={x["itemOrdinal"]:x for x in first["receipt"]["items"]}
        assert 2 not in original and original[1]["url"]["urlSha256"]==original[4]["url"]["urlSha256"]==hs(own)
        assert original[5]["type"]=="FEATURED_SNIPPET" and original[18]["type"]==original[19]["type"]=="PEOPLE_ALSO_ASK"
        assert original[6]["rankGroup"]==original[9]["rankGroup"] and original[6]["rankAbsolute"]==original[9]["rankAbsolute"]
        assert original[14]["url"]["urlSha256"]==hs(other) and original[15]["rankGroup"]==11
        im={x["itemOrdinal"]:x for x in inconsistent["receipt"]["items"]}
        assert im[3]["url"]["urlSha256"]==im[7]["url"]["urlSha256"] and im[3]["url"]["hostSha256"]!=im[7]["url"]["hostSha256"]
        def report_restricted(report):
            receipt=report["receipt"]
            values={receipt[k] for k in ("normalizedSha256","querySha256","searchDomainSha256","expectedOriginSha256")}
            for x in receipt["items"]:
                if x.get("url") and x["url"]["state"]=="USABLE":values.update((x["url"]["urlSha256"],x["url"]["hostSha256"]))
            return values
        restricted=report_restricted(first)
        # An independently saved V034 joint report for the prior N09/N05/F08 policy.
        date=day.isoformat()
        buf=io.StringIO(newline="");writer=csv.writer(buf,lineterminator="\n")
        writer.writerow(["date","query","page","country","device","clicks","impressions","ctr","position"])
        writer.writerow([date,seed_text,joint_page,"USA","DESKTOP",1,7,"0.1",2])
        writer.writerow([date,one,joint_page,"USA","DESKTOP",1,4,"0.2",3])
        writer.writerow([date,two,joint_page,"USA","DESKTOP",1,3,"0.1",4])
        writer.writerow([date,one,joint_page+"-other","USA","DESKTOP",1,8,"0.1",3])
        raw=buf.getvalue().encode("utf-8")
        jpv=post(joint_preview,{"configVersionId":cfg,"propertyType":"DOMAIN","siteProperty":"sc-domain:example.com","expectedDomain":"example.com",
            "dateStart":(day-timedelta(days=55)).isoformat(),"dateEnd":date,"searchType":"WEB","scope":"OVERALL","dataStateDeclared":"FINAL",
            "country":"USA","device":"DESKTOP","sourceTimeZone":"America/Los_Angeles","grain":"QUERY_PAGE_DAY_COUNTRY_DEVICE",
            "confirmOnlyDeclaredFilters":True,"fileBase64":base64.b64encode(raw).decode("ascii")})
        joint=post(joint_commit,{"previewId":jpv["previewId"],"previewHash":jpv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        assert read(joint_commit+"/"+joint["importId"])["receipt"]["rows"][0]["querySha256"]==hs(seed_text)
        jr=ref(J,joint)
        n09={"seedRowOrdinal":1,"country":"USA","locationCode":2840,"device":"DESKTOP","ownerDeclaredMarketPair":True}
        a,b=sorted((hs(joint_page),hs(joint_page+"-other")))
        legacy=[{"ruleId":"N-05","mappings":[{"querySha256":hs(one),"country":"USA","device":"DESKTOP","expectedUrlSha256":hs(joint_page+"-other"),"allowedAlternativeUrlSha256":[]}]},
                {"ruleId":"F-08","pairs":[{"querySha256":hs(one),"country":"USA","device":"DESKTOP","urlASha256":a,"urlBSha256":b}]}]
        # Independent old V40 N12 sources: one exact native V018 row and unchanged guarded V015 receipt.
        opid=str(uuid.uuid4())
        assert sql_fixture("v083_openseo_receipt.sql",opid,fixture_variant="fresh").splitlines()[-1]==opid
        op=read(open_path+"/"+opid);assert op["status"]=="COMPLETED" and op["configVersionId"]==cfg
        assert op["result"]["pages"][3]["urlSha256"]==hs(PRIVATE_PREFIX+"one")
        raw=("Page,Clicks,Impressions,CTR,Position\n"+PRIVATE_PREFIX+"one,0,1,0%,4\n").encode("ascii")
        ppv=post(page_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(day-timedelta(days=89)).isoformat(),"endDate":date,"country":None,"device":None,"pageEquals":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"page":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(raw).decode("ascii")})
        pg=post(page_commit,{"previewId":ppv["previewId"],"previewHash":ppv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        pr=ref(source,pg);orr=ref(open_source,op)
        raw=("Query,Clicks,Impressions,CTR,Position\n"+raw_query+",1,20,5%,40\n").encode("ascii")
        qpv=post(query_preview,{"configVersionId":cfg,"property":"https://example.com/","searchType":"WEB","scope":"OVERALL",
            "startDate":(day-timedelta(days=89)).isoformat(),"endDate":date,"country":None,"device":None,
            "ownerDeclaredFinal":True,"confirmOnlyDeclaredFilters":True,"locale":"EN","delimiter":"COMMA","decimalSeparator":"DOT","ctrFormat":"PERCENT_SUFFIX",
            "columnMap":{"query":0,"clicks":1,"impressions":2,"ctr":3,"position":4},"fileBase64":base64.b64encode(raw).decode("ascii")})
        q=post(query_commit,{"previewId":qpv["previewId"],"previewHash":qpv["previewHash"],"confirmOwnerUpload":True},str(uuid.uuid4()))
        qr=ref(query_source,q)
        raw_h,manifest_h=read_fixture("primary");native_h=json.loads(raw_h)
        origin_time=min(instant(e["startedDateTime"]) for e in native_h["log"]["entries"])
        shift=int((datetime.now(timezone.utc)-timedelta(days=1,minutes=5)-origin_time).total_seconds()*1000)
        shifted_h,unchanged_h,masked_h=derive_fixture("primary",shift)
        assert unchanged_h==manifest_h and len(shifted_h)==len(raw_h)
        hprev=post(har_preview,{"configVersionId":cfg,"catalogVersionId":catalog,"fileBase64":base64.b64encode(masked_h).decode("ascii"),
            "alreadyHeldNativeReport":True,"authorizedProjectScope":True,"noPersonalSecretsOrRestrictedData":True,"acknowledgeUnverifiedAndNoCoverage":True})
        hrow=post(har_commit,{"previewId":hprev["previewId"],"previewHash":hprev["previewHash"],"confirmImport":True},str(uuid.uuid4()))
        assert hrow["receipt"]==hprev["receipt"] and hrow["receipt"]["pairs"]==json.loads(masked_h)["pairs"]
        hr=ref(H,hrow)
        stored=page.get_by_role("region",name="Локальная оценка сохранённых импортов",exact=True)
        opener=stored.get_by_role("button",name="Открыть локальную оценку",exact=True)
        prepare=stored.get_by_role("button",name="Подготовить неизменяемый локальный план",exact=True)
        launch=stored.get_by_role("button",name="Выполнить локальную оценку сохранённых импортов",exact=True)
        result=stored.get_by_role("region",name="Результаты локальной оценки",exact=True)
        chooser=stored.get_by_role("combobox",name="Подтверждённый локальный импорт SERP",exact=True)
        hashes=stored.get_by_label("SHA-256 важных точных URL (необязательно, до 100)",exact=True)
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
        def request(rules,sources,hashes_input=None,**policies):
            return {"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":rules,"sourceImports":sources,"maxAgeDays":30,
                    "importantUrlSha256":[hs(own)] if hashes_input is None else hashes_input,**policies}
        def scenario(rules,sources,hashes_input=None,**policies):
            plan=post(plan_path,request(rules,sources,hashes_input,**policies));key=str(uuid.uuid4())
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
        def comparable(r,by):
            return ({k:v for k,v in r.items() if k!="evidenceIds"},[{k:v for k,v in by[i].items() if k!="evidenceId"} for i in r["evidenceIds"]])
        def verify(plan,run,reason=pos,report=first,expected=(4,8,6,9,10,11),matched=8):
            assert plan["evaluatorRevision"]==run["evaluatorRevision"]==revision and "N-08" in plan["supportedRuleIds"]
            assert run["verdictCounts"]["PASS"]==0 and run["quality"] is None
            rr,ev,by=parts(run["runId"]);r=next(x for x in rr if x["ruleId"]=="N-08")
            assert set(r)=={"ruleId","status","verdict","complete","reasonCodes","missingSources","evidenceIds","matchedEvidenceCount","omittedEvidenceCount"}
            assert r["status"]=="COMPLETED" and r["complete"] is False
            assert r["reasonCodes"]==[reason] and r["missingSources"]==sorted(missing+([extra[reason]] if reason!=pos else []))
            linked=r["evidenceIds"];assert len(set(linked))==len(linked)
            if reason==pos:
                snap=next(s for s in plan["sources"] if s["source"]==F);receipt=report["receipt"]
                assert snap["importId"]==report["importId"] and snap["freshness"]=="FRESH" and len(plan["importantUrlSha256"])>0
                assert instant(snap["observationAt"])==instant(receipt["observedAt"])
                assert r["verdict"]=="PARTIAL" and len(linked)==len(expected) and r["matchedEvidenceCount"]==matched
                assert r["omittedEvidenceCount"]==matched-len(expected)
                items={x["itemOrdinal"]:x for x in receipt["items"]}
                for i,(ident,ord0) in enumerate(zip(linked,expected)):
                    e=by[ident];assert set(e)=={"evidenceId","source","importId","kind","ordinal","normalizedSha256","sourceTrust","serpN08OrganicRow"}
                    assert (e["source"],e["importId"],e["kind"],e["ordinal"])==(F,report["importId"],kind,ord0)
                    assert e["normalizedSha256"]==snap["normalizedSha256"] and e["sourceTrust"]=="OWNER_UPLOADED_UNVERIFIED"
                    row=items[ord0]
                    want={k:row[k] for k in ("itemOrdinal","rankGroup","rankAbsolute","page","position")}
                    want.update({k:receipt[k] for k in ("observedAt","locationCode","languageCode","device","os")})
                    want["role"]="OWN_DECLARED_TARGET" if i==0 else "NONMATCHING_EXACT_HOST_CANDIDATE"
                    assert e["serpN08OrganicRow"]==want
            else:
                assert reason in extra and r["verdict"]=="NO_DATA" and r["matchedEvidenceCount"]==r["omittedEvidenceCount"]==0 and not linked
            assert set(linked)=={e["evidenceId"] for e in ev if e["kind"]==kind}
            assert all(set(linked).isdisjoint(x["evidenceIds"]) for x in rr if x["ruleId"]!="N-08")
            return rr,ev
        label="N-08: сохранённый набор кандидатов для последующего сравнения контента"
        own_label="Строка, совпавшая с заявленным владельцем точным SHA-256 URL и хостом проекта"
        peer_label="Кандидат с отличающимся заявленным точным хостом"
        def section(container=result):
            return container.get_by_label(label,exact=True).filter(visible=True)
        def visible(plan,run,container=result,expected=(4,8,6,9,10,11),matched=8,report=first):
            panel=section(container)
            expect(panel).to_have_count(1,timeout=20000);expect(panel).to_be_visible(timeout=20000)
            expect(panel.get_by_test_id("n08-counts")).to_have_text(f"Показано {len(expected)-1} кандидатов с отличающимися точными хостами и одна заявленная целевая строка. Дополнительных кандидатов из того же сохранённого отчёта не показано: {matched-len(expected)}.")
            cards=panel.get_by_test_id("n08-row");expect(cards).to_have_count(len(expected))
            rows={x["itemOrdinal"]:x for x in report["receipt"]["items"]}
            for i,ordinal in enumerate(expected):
                card=cards.nth(i);r=rows[ordinal]
                expect(card.get_by_text(own_label if i==0 else peer_label,exact=True)).to_be_visible()
                expect(card.get_by_text(f'Исходная строка #{ordinal} · заявленный rank_group {r["rankGroup"]} · rank_absolute {r["rankAbsolute"]} · страница {r["page"]} · позиция {r["position"]}',exact=True)).to_be_visible()
                assert card.locator("a[href^='http']").count()==0
                assert report["receipt"]["observedAt"] in card.inner_text()
            txt=panel.inner_text()
            assert all(term not in txt for term in [*private,*report_restricted(report)])
            for snap in plan["sources"]:assert snap["normalizedSha256"][:12] not in txt
        def ui_scenario(report,expected,matched):
            global allow_ui
            posts_before=len(ui_posts);details_before=len(page_details)
            open_stored();open_rules()
            stored.get_by_role("checkbox",name=re.compile(r"^N-08 ·")).check()
            expect(chooser).to_have_value("");expect(prepare).to_be_disabled()
            expect(chooser.locator("option[value='"+report["importId"]+"']")).to_have_count(1,timeout=20000)
            chooser.select_option(report["importId"]);expect(hashes).to_have_value("")
            hashes.fill(hs(own))
            expect(prepare).to_be_enabled(timeout=20000)
            assert len(ui_posts)==posts_before and len(page_details)==details_before
            stored.get_by_label("Максимальный возраст источника (дней)",exact=True).fill("30")
            allow_ui=plan_path
            with page.expect_response(lambda r:r.url==base+plan_path and r.request.method=="POST",timeout=30000) as response:prepare.click()
            allow_ui=None
            assert response.value.status==201;frozen=response.value.json()
            assert frozen["evaluatorRevision"]==revision and frozen["ruleIds"]==frozen["supportedRuleIds"]==["N-08"] and not frozen["unsupportedRuleIds"]
            assert frozen["importantUrlSha256"]==[hs(own)] and ui_posts[posts_before][2]["importantUrlSha256"]==[hs(own)]
            expect(launch).to_be_disabled();stored.get_by_role("checkbox",name=re.compile(r"^Подтверждаю локальную оценку")).check()
            allow_ui=run_path
            with page.expect_response(lambda r:r.url==base+run_path and r.request.method=="POST",timeout=30000) as response:launch.click()
            allow_ui=None
            assert response.value.status==201;run=response.value.json()
            assert len(ui_posts)==posts_before+2 and ui_posts[posts_before][2]["sourceImports"]==[ref(F,report)]
            key=ui_posts[posts_before+1][1];assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key or "")
            assert ui_posts[posts_before+1][2]=={"planId":frozen["planId"],"planHash":frozen["planHash"]}
            rr,ev=verify(frozen,run,report=report,expected=expected,matched=matched)
            visible(frozen,run,expected=expected,matched=matched,report=report)
            assert read(plan_path+"/"+frozen["planId"])==frozen and read(run_path+"/"+run["runId"])==run
            assert len(page_details)==details_before
            return frozen,run,key,rr,ev
        reselect();frozen,run,key,first_rr,first_ev=ui_scenario(first,(4,8,6,9,10,11),8);rid=run["runId"]
        history=read(run_path);reselect()
        assert len(first_ev)==6 and read(run_path)==history and len(ui_posts)==2
        three_plan,three_run,three_key,three_rr,three_ev=ui_scenario(three,(4,8,6,9),4)
        assert len(three_ev)==4 and len(ui_posts)==4
        # Same exact native F shared with prior retained top-level blocks and PAA seed policy.
        prior_plan,prior_run,prior_key=scenario(["N-04","N-09"],[jr,fr],n09Policy=n09)
        prior_rr,prior_ev,prior_by=parts(prior_run["runId"])
        assert prior_plan["evaluatorRevision"]=="stored-import-evaluator-v38" and len(prior_ev)==10
        assert {r["ruleId"]:r["verdict"] for r in prior_rr}=={"N-04":"PARTIAL","N-09":"PARTIAL"}
        shared_plan,shared_run,_=scenario(["N-08","N-04","N-09"],[fr,jr],n09Policy=n09)
        rr,ev=verify(shared_plan,shared_run);new_by={e["evidenceId"]:e for e in ev}
        for old_r in prior_rr:assert comparable(old_r,prior_by)==comparable(next(x for x in rr if x["ruleId"]==old_r["ruleId"]),new_by)
        assert len(ev)==len(prior_ev)+6 and shared_plan["n09Policy"]==n09
        # V40+H archived old view, then exact V41 project F away for its independent N08 path.
        old_rules=["N-12","M-24","M-X3"]
        old_plan,old_run,old_key=scenario(old_rules,[pr,orr,hr])
        old_rr,old_ev,old_by=parts(old_run["runId"])
        assert old_plan["evaluatorRevision"]=="stored-import-evaluator-v40" and len(old_ev)==4 and all(r["verdict"]=="PARTIAL" for r in old_rr)
        mix_plan,mix_run,_=scenario(old_rules+["N-08"],[hr,fr,orr,pr]);rr,ev=verify(mix_plan,mix_run);by={e["evidenceId"]:e for e in ev}
        for old_r in old_rr:assert comparable(old_r,old_by)==comparable(next(x for x in rr if x["ruleId"]==old_r["ruleId"]),by)
        assert len(ev)==len(old_ev)+6
        # Actual source-only V40 N12 and independent H prior paths accept absence of F.
        negatives=[]
        mp,mr,_=scenario(old_rules+["N-08"],[pr,orr,hr]);rr,ev=verify(mp,mr,absent);by={e["evidenceId"]:e for e in ev};negatives.append((mr,absent))
        for old_r in old_rr:assert comparable(old_r,old_by)==comparable(next(x for x in rr if x["ruleId"]==old_r["ruleId"]),by)
        # Exact old lower policy still applied to J even when original F is projected.
        lp,lr,lk=scenario(["N-05","F-08"],[jr],jointPolicies=legacy);lrr,lev,lby=parts(lr["runId"])
        assert lp["evaluatorRevision"]=="stored-import-evaluator-v7"
        lm,lmr,_=scenario(["N-08","N-05","F-08"],[jr,fr],jointPolicies=legacy);rr,ev=verify(lm,lmr);by={e["evidenceId"]:e for e in ev}
        for old_r in lrr:assert comparable(old_r,lby)==comparable(next(x for x in rr if x["ruleId"]==old_r["ruleId"]),by)
        # N01 receives its own previous source, not a silently substituted F.
        qp,qrn,qkey=scenario(["N-01"],[qr]);qrr,qev,qby=parts(qrn["runId"])
        for refs,reason in (([qr],absent),([fr,qr],pos)):
            np,nr,_=scenario(["N-08","N-01"],refs);rr,ev=verify(np,nr,reason);by={e["evidenceId"]:e for e in ev}
            assert comparable(qrr[0],qby)==comparable(next(x for x in rr if x["ruleId"]=="N-01"),by)
        # Every finite NO_DATA reason uses actual validated imports. Earlier reasons
        # take precedence over absent/mismatched owner commitment.
        for report,hashes_input,reason in (
            (old,[],stale),(spell,[],corrected),(ineligible,[],empty),(inconsistent,[],conflicting),
            (first,[],no_hash),(first,[hs("https://peer-a.example.com/first")],no_own),
            (first,sorted([hs(own),hs(other)]),multiple),(two_hosts,[hs(own)],insufficient)):
            np,nr,_=scenario(["N-08"],[ref(F,report)],hashes_input)
            verify(np,nr,reason,report=report);negatives.append((nr,reason))
        assert {reason for _,reason in negatives}==set(extra)
        # Pure shape / prior policy rules are not relaxed.
        for refs in ([],[qr],[fr,qr],[fr,hr]):
            assert post(plan_path,request(["N-08"],refs),status=400)["code"]=="INVALID_REQUEST"
        assert post(plan_path,request(["N-08","N-12"],[fr,pr]),status=400)["code"]=="INVALID_REQUEST"
        assert post(plan_path,request(["N-08","N-09"],[fr,jr],n09Policy={**n09,"country":"GBR"}),status=400)["code"]=="INVALID_N09_POLICY"
        unavailable=post(plan_path,request(["N-08","N-01"],[qr,{"source":F,"importId":str(uuid.uuid4())}]),status=409)
        assert unavailable["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        # Fully admitted but corrupt explicit F must fail before prior projection,
        # even absent important target; the guarded local fixture always restores.
        before=read(run_path)
        try:
            sql_fixture("v084_serp_corruption.sql",first["importId"],fixture_mode="corrupt")
            for rules,refs in ((["N-08"],[fr]),(["N-08","N-01"],[fr,qr])):
                failure=post(plan_path,request(rules,refs,[]),status=500)
                assert failure["code"]=="INVALID_STORED_SOURCE" and all(x not in json.dumps(failure) for x in private)
            for endpoint in (plan_path+"/"+frozen["planId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
                failure=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
                assert failure.status==500 and failure.json()["code"]=="INVALID_STORED_SOURCE"
                assert all(x not in failure.text() for x in [*private,*restricted])
        finally:sql_fixture("v084_serp_corruption.sql",first["importId"],fixture_mode="restore")
        assert read(run_path)==before and verify(frozen,run)==(first_rr,first_ev)
        # F5: render each valid finite NO_DATA reason as well as an exact recovered
        # V41 positive and the genuine V40 run, no re-selection / new mutation.
        detail_count=len(page_details);reselect();open_stored()
        for nr,reason in negatives:
            stored.get_by_role("button",name=re.compile(re.escape(nr["runId"])+"$")).click()
            panel=section();expect(panel.get_by_text(labels[reason],exact=True)).to_be_visible(timeout=20000)
            expect(panel.get_by_test_id("n08-row")).to_have_count(0)
            expect(panel.get_by_text("Отсутствие сохранённого набора не доказывает отсутствия страниц, конкуренции или органического трафика.",exact=True)).to_be_visible()
        stored.get_by_role("button",name=re.compile(re.escape(old_run["runId"])+"$")).click()
        expect(result.get_by_label("Сохранённые наблюдения GSC и OpenSEO (N-12)",exact=True)).to_be_visible(timeout=20000)
        expect(section()).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        assert len(page_details)==detail_count and len(ui_posts)==4 and read(run_path)==before
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        new_cfg=read(project)["configVersionId"];assert new_cfg!=cfg
        assert post(plan_path,{**request(["N-08"],[fr]),"configVersionId":new_cfg},status=409)["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        for plan,archive,prior_key0 in ((frozen,run,key),(three_plan,three_run,three_key),(prior_plan,prior_run,prior_key),
                (old_plan,old_run,old_key),(lp,lr,lk),(qp,qrn,qkey)):
            assert post(run_path,{"planId":plan["planId"],"planHash":plan["planHash"]},prior_key0)==archive
            assert read(plan_path+"/"+plan["planId"])==plan
        assert read(run_path)==before and verify(frozen,run)==(first_rr,first_ev)
        assert parts(old_run["runId"])[:2]==(old_rr,old_ev)
        dash=page.get_by_role("region",name="Сводный аудит",exact=True)
        dash.get_by_role("button",name="Открыть сводный аудит",exact=True).click();sel=dash.locator("#summary-stored")
        expect(sel.locator("option[value='"+rid+"']")).to_have_count(1,timeout=20000);expect(sel).to_have_value("")
        sel.select_option(rid);dash.get_by_role("button",name="Собрать сводку из выбранных данных",exact=True).click()
        expect(dash.get_by_role("region",name="Собранная сводка аудита",exact=True)).to_be_visible(timeout=30000)
        visible(frozen,run,dash)
        with page.expect_download(timeout=20000) as downloaded:dash.get_by_role("button",name="Скачать JSON-снимок сводного аудита",exact=True).click()
        download_path=downloaded.value.path();assert download_path is not None
        dump=download_path.read_text();snapshot=json.loads(dump);assert snapshot["schemaVersion"] in ("adops-dashboard-v8","adops-dashboard-v9")
        index=snapshot["stored"];assert index["run"]["coverage"]=={"numerator":0,"denominator":1,"value":0} and index["run"]["quality"] is None
        assert index["rules"][0]["ruleId"]=="N-08" and index["rules"][0]["evidenceIds"]==first_rr[0]["evidenceIds"] and len(index["evidence"])==6
        expected_export={e["evidenceId"]:{k:v for k,v in e.items() if k!="normalizedSha256"} for e in first_ev}
        assert {e["evidenceId"]:e for e in index["evidence"]}==expected_export
        # Prior authorized source summary retains its existing digest; new evidence
        # and new row/card contain no raw literal, owner/host/query digest or evidence digest.
        assert all(term not in dump for term in [*private,*[h for h in restricted if h!=first["receipt"]["normalizedSha256"]]])
        assert all(k not in dump for k in ('"urlSha256"','"hostSha256"','"querySha256"','"receipt"'))
        viewer=True;reselect();open_stored()
        expect(stored.get_by_text("Режим чтения: локальные планы и запуски создаёт только владелец.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0);expect(hashes).to_have_count(0);expect(prepare).to_have_count(0)
        stored.get_by_role("button",name=re.compile(re.escape(rid)+"$")).click();visible(frozen,run)
        page.set_viewport_size({"width":390,"height":844});visible(frozen,run)
        wrong={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())}
        for endpoint in (serp_commit+"/"+first["importId"],plan_path+"/"+frozen["planId"],run_path+"/"+rid,run_path+"/"+rid+"/rules",run_path+"/"+rid+"/evidence"):
            foreign=page.request.get(base+endpoint,headers=wrong,max_redirects=0,timeout=20000);assert foreign.status in (403,404)
        cap=read("/api/v1/catalog/versions/current/evaluation-paths/v2")
        assert cap["supportedEvaluationPathCount"]==115 and cap["storedImport"]["revision"]==revision and "N-08" in cap["storedImport"]["ruleIds"]
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        assert not blocked and not leaks and len(ui_posts)==4 and len(page_details)==detail_count
        print("Browser S6as actual native V045 owner imports, exact declared N08 own + 3/5 host candidates, all finite outcomes, shared N04/N09, prior N05/F08/V40/H/N01, guarded 400/409/500 restored, F5/replay/masked dashboard+export/mock viewer/mobile PASS; no provider/target navigation.")
    finally:browser.close()
