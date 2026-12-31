"""V071 actual loopback nginx/Chromium: native synthetic V045 adapter uploads,
explicit owner corpus selection/preview/confirm, F5 exact-key recovery and
historical member read. No provider, target navigation or audit run.
Viewer UI only is mocked; real role/ACL integration tests cover DB auth.
"""
import base64
import hashlib
import http.client
import json
import os
import re
import time
import uuid
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect,TimeoutError as PlaywrightTimeoutError
from synthetic_serp_corpus_fixture import normalized_fixture,PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL

if os.environ.get("ADOPS_SMOKE")!="fixture" or os.environ.get("ADOPS_SERP_CORPUS_UI_SMOKE")!="fixture" or os.environ.get("ADOPS_DEV_USERNAME")!="fixture-owner":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace="d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
project_name="UI-S3x-saved-corpus-"+str(time.time_ns())
catalog="2026-12-23-v1"
old_flags=("alreadyHeldNativeReport","authorizedProjectScope","noPersonalSecretsOrRestrictedData","acknowledgeUnverifiedAndNoCoverage")
new_flags=("confirmAuthorizedAggregation","confirmDeclaredSelectedCore","acknowledgeUnverifiedAndNoCoverage")
new_labels=("Подтверждаю разрешение на объединение сохранённых отчётов",
            "Подтверждаю выбранное владельцем ядро","Понимаю, что происхождение и охват не проверены")
filename="synthetic-v071-private-native-name.json"
private=(PRIVATE_TITLE,QUERY_PREFIX,PRIVATE_URL,filename,"google.com")

with sync_playwright() as pw:
    path=os.environ.get("ADOPS_CHROMIUM");browser=pw.chromium.launch(**({"executable_path":path} if path else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block")
        blocked,leaks,old_uploads,old_commits,old_lists,previews,confirms,recovery_reads,cursors=[],[],[],[],[],[],[],[],[]
        old_preview=old_commit=corpus_preview=corpus_commit=config_path=None
        raw=None;expected_selected=None;pending_preview_id=None;viewer=False
        def local_only(route):
            req=route.request;u=urlparse(req.url)
            if (u.scheme,u.hostname,u.port)!=(origin.scheme,origin.hostname,origin.port):
                blocked.append("external origin");route.abort();return
            if viewer and req.method=="GET" and u.path=="/api/v1/workspaces":
                response=route.fetch(max_redirects=0);assert response.status==200;body=response.json()
                for item in body["items"]:
                    if item["id"]==workspace:item["role"]="VIEWER"
                route.fulfill(response=response,json=body);return
            if req.method=="GET" and u.path==old_commit:
                old_lists.append(u.path)
            if req.method=="GET" and u.path==corpus_commit and u.query:
                cursors.append(u.query)
            if req.method=="GET" and pending_preview_id and u.path==corpus_preview+"/"+pending_preview_id:
                recovery_reads.append(u.path)
            if req.method=="POST" and u.path in (old_preview,old_commit,corpus_preview,corpus_commit):
                assert not viewer and req.headers.get("x-workspace-id")==workspace and not u.query
                payload=req.post_data_json
                if u.path==old_preview:
                    assert set(payload)=={"configVersionId","catalogVersionId","fileBase64",*old_flags}
                    assert all(payload[k] is True for k in old_flags) and not req.headers.get("idempotency-key")
                    assert base64.b64decode(payload["fileBase64"],validate=True)==raw
                    old_uploads.append(u.path)
                elif u.path==old_commit:
                    assert set(payload)=={"previewId","previewHash","confirmImport"} and payload["confirmImport"] is True
                    assert req.headers.get("idempotency-key");old_commits.append(u.path)
                elif u.path==corpus_preview:
                    assert set(payload)=={"configVersionId","catalogVersionId","members",*new_flags}
                    assert all(payload[k] is True for k in new_flags) and not req.headers.get("idempotency-key")
                    assert sorted(payload["members"],key=lambda x:x["importId"])==expected_selected
                    previews.append(payload)
                else:
                    key=req.headers.get("idempotency-key")
                    assert key and re.fullmatch(r"[A-Za-z0-9._:-]{16,128}",key)
                    assert set(payload)=={"previewId","previewHash","confirmCorpus"} and payload["confirmCorpus"] is True
                    confirms.append((key,payload))
                    if len(confirms)==2:
                        response=route.fetch(max_redirects=0);assert response.status==201
                        route.abort();return
                    if len(confirms)==3:
                        assert confirms[2]==confirms[1]
                route.continue_();return
            if req.method!="GET" and u.path not in ("/login","/api/v1/projects",config_path):
                blocked.append("unexpected mutation");route.abort();return
            route.continue_()
        context.route("**/*",local_only);page=context.new_page()
        def guard(text):
            if any(term in text for term in private):leaks.append("raw fixture in browser log")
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
        project="/api/v1/projects/"+p;old_preview=project+"/serp-advanced-import-previews";old_commit=project+"/serp-advanced-imports"
        corpus_preview=project+"/serp-corpus-previews";corpus_commit=project+"/serp-corpora";config_path=project+"/config-versions"
        headers={"Accept":"application/json","X-Workspace-Id":workspace}
        def assert_no_store(response):
            assert "no-store" in response.headers.get("cache-control","") and "etag" not in response.headers
        def read(endpoint):
            response=page.request.get(base+endpoint,headers=headers,max_redirects=0,timeout=20000)
            assert response.status==200
            if endpoint.startswith((corpus_preview,corpus_commit,old_preview,old_commit)):assert_no_store(response)
            return response.json()
        cfg=read(project)["configVersionId"];assert read(old_commit)=={"items":[],"total":0}
        assert read(corpus_commit)=={"items":[],"nextCursor":None}
        uploader=page.get_by_role("region",name="Существующий маскированный отчёт SERP",exact=True)
        def open_uploader():
            expect(uploader).to_be_visible(timeout=20000)
            opener=uploader.get_by_role("button",name="Открыть импорт SERP",exact=True)
            if opener.count():opener.click()
        def actual_upload(variant):
            global raw
            raw=normalized_fixture(variant);open_uploader()
            chooser=uploader.get_by_label("Выбрать локальный маскированный JSON SERP",exact=True)
            chooser.set_input_files({"name":filename,"mimeType":"application/json","buffer":raw})
            expect(uploader.get_by_text("Дайджест выбранного файла: "+hashlib.sha256(raw).hexdigest()[:12],exact=False)).to_be_visible(timeout=20000)
            prepare=uploader.get_by_role("button",name="Подготовить предпросмотр SERP",exact=True);expect(prepare).to_be_disabled()
            for pattern in ("^Подтверждаю, что исходный отчёт","^Подтверждаю, что имею разрешение","^Подтверждаю отсутствие","^Подтверждаю, что происхождение"):
                uploader.get_by_role("checkbox",name=re.compile(pattern)).check()
            with page.expect_response(lambda r:r.url==base+old_preview and r.request.method=="POST",timeout=30000) as response:prepare.click()
            assert response.value.status==201;preview=response.value.json();assert_no_store(response.value)
            expect(uploader.get_by_role("region",name="Неизменяемый предпросмотр SERP",exact=True)).to_be_visible(timeout=20000)
            submit=uploader.get_by_role("button",name="Сохранить импорт SERP",exact=True)
            uploader.get_by_role("checkbox",name=re.compile("^Подтверждаю сохранение именно этого нормализованного отчёта SERP")).check()
            with page.expect_response(lambda r:r.url==base+old_commit and r.request.method=="POST",timeout=30000) as response:submit.click()
            assert response.value.status==201;result=response.value.json();assert_no_store(response.value)
            assert result["receipt"]==preview["receipt"] and result["configVersionId"]==cfg
            expect(uploader.get_by_role("heading",name="Сохранённый импорт SERP "+result["importId"],exact=True)).to_be_visible(timeout=20000)
            return result
        a,b,c=[actual_upload(v) for v in ("alpha","beta","gamma")]
        assert read(old_commit)["total"]==3 and len(old_uploads)==len(old_commits)==3
        corpus=page.get_by_role("region",name="Корпус сохранённых SERP",exact=True)
        def open_corpus():
            open_uploader()
            opener=page.get_by_role("button",name="Открыть корпус SERP",exact=True)
            if opener.count():opener.click()
            expect(corpus).to_be_visible(timeout=20000)
        for result in (a,b,c):
            expect(uploader.get_by_role("button",name=re.compile("^Открыть импорт SERP "+re.escape(result["importId"])))).to_be_visible(timeout=20000)
        old_list_count=len(old_lists)
        open_corpus()
        for result in (a,b,c):
            expect(corpus.get_by_role("checkbox",name="Выбрать источник SERP "+result["importId"],exact=True)).to_be_visible(timeout=20000)
        # Reuse V045 summary already loaded by the old parent panel, not another expensive list proof.
        assert len(old_lists)==old_list_count
        prepare=corpus.get_by_role("button",name="Подготовить предпросмотр корпуса SERP",exact=True)
        submit=corpus.get_by_role("button",name="Сохранить корпус SERP",exact=True)
        recover=corpus.get_by_role("button",name="Проверить попытку / повторить то же сохранение корпуса SERP",exact=True)
        expect(prepare).to_be_disabled()
        for result in (a,b,c):
            expect(corpus.get_by_role("checkbox",name="Выбрать источник SERP "+result["importId"],exact=True)).not_to_be_checked()
        def prepare_selected(*sources):
            global expected_selected
            ids={r["importId"] for r in sources}
            for result in (a,b,c):
                label=corpus.get_by_role("checkbox",name="Выбрать источник SERP "+result["importId"],exact=True)
                if result["importId"] in ids:label.check()
                else:label.uncheck()
            expect(corpus.get_by_text("Выбрано источников: "+str(len(sources)),exact=True)).to_be_visible()
            expect(prepare).to_be_disabled()
            for label in new_labels:
                consent=corpus.get_by_role("checkbox",name=label,exact=True)
                expect(consent).not_to_be_checked();consent.check()
            expected_selected=sorted([{"importId":r["importId"],"normalizedSha256":r["receipt"]["normalizedSha256"]} for r in sources],key=lambda x:x["importId"])
            expect(prepare).to_be_enabled()
            with page.expect_response(lambda r:r.url==base+corpus_preview and r.request.method=="POST",timeout=30000) as response:prepare.click()
            assert response.value.status==201;assert_no_store(response.value);pr=response.value.json();r=pr["receipt"]
            assert r["source"]=="SERP_ADVANCED_CORPUS_OWNER" and r["populationCoverageKnown"] is False and r["authorizesMetricPass"] is False
            assert r["coreCount"]==2 and r["configVersionId"]==cfg and pr["previewId"]==r["receiptId"]
            assert sorted([{"importId":m["importId"],"normalizedSha256":m["normalizedSha256"]} for m in r["members"]],key=lambda x:x["importId"])==expected_selected
            expect(corpus.get_by_role("region",name="Неизменяемый предпросмотр корпуса SERP",exact=True)).to_be_visible(timeout=20000)
            expect(submit).to_be_disabled()
            corpus.get_by_role("checkbox",name="Подтверждаю сохранение именно этого корпуса SERP",exact=True).check()
            expect(submit).to_be_enabled();return pr
        first=prepare_selected(a,b)
        assert first["receipt"]["eligibleDepth10Count"]==2
        expect(corpus.get_by_text("Пригодные по сохранённой глубине 10 / выбранные источники: 2 / 2",exact=True)).to_be_visible(timeout=20000)
        for member in first["receipt"]["members"]:
            rows=member["rows"];assert len(rows)==10 and [r["rankGroup"] for r in rows]==list(range(1,11))
            assert rows[0]["url"]["urlSha256"]==rows[1]["url"]["urlSha256"] and rows[0]["itemOrdinal"]==2
        with page.expect_response(lambda r:r.url==base+corpus_commit and r.request.method=="POST",timeout=30000) as response:submit.click()
        assert response.value.status==201;assert_no_store(response.value);first_done=response.value.json()
        first_id=first_done["corpusId"];assert read(corpus_commit+"/"+first_id)==first_done and first_done["receipt"]==first["receipt"]
        expect(corpus.get_by_role("button",name="Открыть корпус SERP "+first_id,exact=True)).to_be_visible(timeout=20000)
        second=prepare_selected(a,c);pending_preview_id=second["previewId"]
        assert second["receipt"]["eligibleDepth10Count"]==1
        expect(corpus.get_by_text("Пригодные по сохранённой глубине 10 / выбранные источники: 1 / 2",exact=True)).to_be_visible(timeout=20000)
        assert [m["eligibilityReason"] for m in second["receipt"]["members"] if not m["eligibleDepth10"]]==["MISSING_RANK_GROUP"]
        submit.click()
        expect(recover).to_be_visible(timeout=30000)
        expect(corpus.get_by_text("Исход сохранения не подтверждён.",exact=False)).to_be_visible(timeout=20000)
        assert len(confirms)==2
        def pending_storage():
            return page.evaluate("Object.entries(sessionStorage).filter(([k])=>k.startsWith('adops:serp-corpus-v1:')).map(([k,v])=>({k,v:JSON.parse(v)}))")
        saved_pending=pending_storage()
        assert len(saved_pending)==1 and saved_pending[0]["k"].endswith(":"+workspace+":"+p)
        assert set(saved_pending[0]["v"])=={"previewId","previewHash","key"}
        assert saved_pending[0]["v"]=={"previewId":second["previewId"],"previewHash":second["previewHash"],"key":confirms[1][0]}
        second_page=read(corpus_commit);assert len(second_page["items"])==1
        second_done=second_page["items"][0];second_id=second_done["corpusId"]
        assert second_done["receipt"]==second["receipt"] and second_page["nextCursor"]==second_id
        for term in private+(first["receipt"]["members"][0]["querySha256"],first["receipt"]["members"][0]["normalizedSha256"]):
            assert page.evaluate("term=>!JSON.stringify({...sessionStorage,...localStorage}).includes(term)",term)
        # No auto retry; only the explicit same-key recovery after a real F5 and config rotation.
        def reopen():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: "+catalog,exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox",name="Рабочая область",exact=True).select_option(value=workspace)
            page.get_by_role("combobox",name="Проект",exact=True).select_option(value=p)
            open_corpus()
        reopen();expect(recover).to_be_visible(timeout=20000);assert len(confirms)==2 and pending_storage()==saved_pending and not recovery_reads
        page.get_by_role("button",name="Создать новую версию настроек",exact=True).click()
        pages=page.get_by_label("Лимит страниц",exact=True);pages.fill("123" if pages.input_value()!="123" else "124")
        page.get_by_role("button",name="Сохранить новую версию",exact=True).click()
        expect(page.get_by_text(re.compile("^Версия настроек №2 ·"))).to_be_visible(timeout=20000)
        assert read(project)["configVersionId"]!=cfg
        deadline=time.monotonic()+20
        while not recover.is_visible() and time.monotonic()<deadline:
            try:open_corpus()
            except PlaywrightTimeoutError:pass
            page.wait_for_timeout(100)
        expect(recover).to_be_visible(timeout=1000);assert len(confirms)==2 and pending_storage()==saved_pending and not recovery_reads
        with page.expect_response(lambda r:r.url==base+corpus_commit and r.request.method=="POST",timeout=30000) as replay:recover.click()
        assert replay.value.status==201 and replay.value.json()==second_done
        expect(recover).to_have_count(0,timeout=20000)
        assert confirms[2]==confirms[1] and recovery_reads==[corpus_preview+"/"+pending_preview_id] and not pending_storage()
        assert read(corpus_commit+"/"+first_id)==first_done and read(corpus_commit+"/"+second_id)==second_done
        assert read(corpus_commit+"?cursor="+second_id)=={"items":[first_done],"nextCursor":None}
        expect(corpus.get_by_role("button",name="Открыть корпус SERP "+second_id,exact=True)).to_be_visible(timeout=20000)
        corpus.get_by_role("button",name="Следующая запись корпуса SERP",exact=True).click()
        older_button=corpus.get_by_role("button",name="Открыть корпус SERP "+first_id,exact=True);expect(older_button).to_be_visible(timeout=20000);older_button.click()
        expect(corpus.get_by_role("heading",name="Сохранённый корпус SERP "+first_id,exact=True)).to_be_visible(timeout=20000)
        expect(corpus.get_by_text("Нормализованный корпус SERP",exact=True)).to_be_visible(timeout=20000)
        assert ("cursor="+second_id) in cursors
        assert all(term not in corpus.inner_text() for term in private+(first_done["receipt"]["members"][0]["querySha256"],))
        # Actual nginx framing/size rejection on canonical routes; no mutation from these.
        for endpoint,body,extra,code,status in (
            (corpus_preview,b" "*4097,{}, "SERP_CORPUS_LIMIT",413),
            (corpus_commit,b" "*513,{}, "SERP_CORPUS_LIMIT",413),
            (corpus_preview,b"{}",{"Content-Encoding":"identity"},"INVALID_SERP_CORPUS_HEADERS",400)):
            rejected=page.request.post(base+endpoint,headers={**headers,"Content-Type":"application/json",**extra},data=body,max_redirects=0,timeout=20000)
            assert rejected.status==status;assert_no_store(rejected)
            problem=rejected.json();assert set(problem)=={"type","title","status","detail","code"} and problem["status"]==status and problem["code"]==code
        # HTTP/1.x chunked transfer seen at nginx, before any application auth/body.
        with_http=http.client.HTTPConnection("127.0.0.1",origin.port,timeout=10)
        try:
            with_http.request("POST",corpus_preview,body=[b"{}"],headers={"Transfer-Encoding":"chunked","Content-Type":"application/json"},encode_chunked=True)
            redacted=with_http.getresponse();problem=json.loads(redacted.read())
            assert redacted.status==400 and "no-store" in redacted.getheader("Cache-Control","")
            assert set(problem)=={"type","title","status","detail","code"} and problem["code"]=="INVALID_SERP_CORPUS_HEADERS"
        finally:with_http.close()
        bad_cursor=page.request.get(base+corpus_commit+"?cursor=",headers=headers,max_redirects=0,timeout=20000)
        assert bad_cursor.status==400;assert_no_store(bad_cursor)
        bad_body=page.request.fetch(base+corpus_commit,method="GET",headers=headers,data=b"x",max_redirects=0,timeout=20000)
        assert bad_body.status==400;assert_no_store(bad_body)
        foreign=page.request.get(base+corpus_commit+"/"+first_id,headers={**headers,"X-Workspace-Id":str(uuid.uuid4())},max_redirects=0,timeout=20000)
        assert foreign.status in (403,404)
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2")["supportedEvaluationPathCount"]==111
        assert read("/api/v1/catalog/versions/current/evaluation-paths")["supportedEvaluationPathCount"]==62
        viewer=True;reopen()
        expect(corpus.get_by_role("button",name="Открыть корпус SERP "+second_id,exact=True)).to_be_visible(timeout=20000)
        expect(prepare).to_have_count(0);expect(recover).to_have_count(0)
        expect(corpus.get_by_role("checkbox",name=re.compile("^Выбрать источник SERP "))).to_have_count(0)
        corpus.get_by_role("button",name="Открыть корпус SERP "+second_id,exact=True).click()
        expect(corpus.get_by_role("heading",name="Сохранённый корпус SERP "+second_id,exact=True)).to_be_visible(timeout=20000)
        expect(corpus.get_by_text("Нормализованный корпус SERP",exact=True)).to_be_visible(timeout=20000)
        assert read(corpus_commit+"/"+second_id)==second_done and len(previews)==2 and len(confirms)==3
        assert len(old_uploads)==len(old_commits)==3 and read(old_commit)["total"]==3 and not blocked and not leaks
        print("Browser S3x actual local native V045 uploads, explicit saved SERP corpus, F5 same-key historical replay, cursor, nginx limits and mocked viewer PASS; no provider or target navigation.")
    finally:browser.close()
