"""V081 actual local source-only masked HAR HTTP comparison import, synthetic native Writer fixtures only.
No browser target navigation, capture, provider, or external traffic. Viewer UI projection mocked separately; real role/tenant proof in Java/PostgreSQL.
"""
import base64
import hashlib
import json
import os
import re
import subprocess
import sys
import tempfile
import time
import uuid
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright, expect, TimeoutError as PlaywrightTimeoutError

if (os.environ.get("ADOPS_SMOKE") != "fixture"
        or os.environ.get("ADOPS_HAR_HTTP_COMPARISON_IMPORT_UI_SMOKE") != "fixture"
        or os.environ.get("ADOPS_DEV_USERNAME") != "fixture-owner"):
    raise SystemExit("Explicit isolated fixture opt-in required")
base = os.environ.get("ADOPS_SMOKE_WEB_URL", "http://127.0.0.1:13000").rstrip("/")
origin = urlparse(base)
if not (origin.scheme == "http" and origin.hostname == "127.0.0.1" and origin.port
        and not (origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
workspace = "d5c0b9d8-4a56-37cd-bc1b-6d0c1306575b"
catalog = "2026-12-23-v1"
project_name = "UI-S6ap-offline-" + str(time.time_ns())
consents = ("alreadyHeldNativeReport", "authorizedProjectScope",
            "noPersonalSecretsOrRestrictedData", "acknowledgeUnverifiedAndNoCoverage")
prefix = "adops:har-http-comparison-v1:"
resource = Path(__file__).resolve().parents[1] / "adops-api/src/test/resources/har/devtools-ea72e560"
native = resource / "synthetic-http-comparison-writer-output.har.json"
manifest = resource / "synthetic-http-comparison-pairs.json"
extended = resource / "synthetic-http-comparison-extended-writer-output.har.json"
extended_manifest = resource / "synthetic-http-comparison-extended-pairs.json"
sealed = resource / "synthetic-http-comparison-writer-output.masked.json"
extended_sealed = resource / "synthetic-http-comparison-extended-writer-output.masked.json"

def sha(raw):
    return hashlib.sha256(raw).hexdigest()

def canonical(value):
    return json.dumps(value, separators=(",", ":"), ensure_ascii=True).encode("ascii")

pins = (
    (native, 7925, "383eca8a2ac689a047f7fd7b948e35f9f2b2a839e48cc0905ae81f59385d6ceb"),
    (manifest, 206, "383652b3b01eab256130407a0ff769bff2d2b3ed13fa8fbffd37269c1c8f996c"),
    (extended, 32182, "50ee00aaadfeefdbe29cdc64062292ec8af649ba151487bfd6cc6acb39639a93"),
    (extended_manifest, 835, "97d6880329bc1f24971d41dc0416d77e51710e0d6b610b062b1be0b9d2b5c992"),
    (sealed, 2403, "f80f3205a205687c17cda97dbb35beecc7b30880a425ed8e6cb2f9a3399c7151"),
    (extended_sealed, 4779, "891185f96bddbd98ba9d4cdc8ee27ad852314b21555bd8678fa84ce36487d745"),
)
for file, size, digest in pins:
    data = file.read_bytes()
    assert (len(data), sha(data)) == (size, digest), "Sealed synthetic fixture changed"
native_raw = native.read_bytes()
manifest_raw = manifest.read_bytes()
all_ext = json.loads(extended_manifest.read_bytes())
native_ext = json.loads(extended.read_bytes())
script = Path(__file__).resolve().parent / "normalize_saved_har_http_comparison.py"
# Third local manifest deliberately selects only the six unavailable native pairs.
# Underlying pinned native bytes are unchanged, the new projection is independently computed by the actual adapter.
unavailable_manifest = dict(all_ext, pairs=all_ext["pairs"][4:])
with tempfile.TemporaryDirectory(prefix="s6ap-fixture-") as tmp:
    out = Path(tmp)
    un_path = out / "unavailable-pairs.json"
    un_path.write_bytes(canonical(unavailable_manifest))
    def adapt(inp, pairs, dst):
        proc = subprocess.run([sys.executable, str(script), "--input", str(inp),
                               "--pairs-manifest", str(pairs), "--output", str(dst),
                               "--project-origin", "https://example.com"],
                              capture_output=True, timeout=30)
        assert proc.returncode == 0 and dst.is_file(), "Offline synthetic Writer normalization failed"
        return dst.read_bytes()
    raw = adapt(native, manifest, out / "primary.json")
    ext_raw = adapt(extended, extended_manifest, out / "extended.json")
    un_raw = adapt(extended, un_path, out / "unavailable.json")
assert raw == sealed.read_bytes() and ext_raw == extended_sealed.read_bytes()
masked, ext_masked, un_masked = map(json.loads, (raw, ext_raw, un_raw))
primary_counts = {"declaredPairCount": 2, "conditionalPairCount": 1, "lowercasePairCount": 1,
                  "retainedPairCount": 2, "unavailablePairCount": 0, "conditional304Count": 1,
                  "conditional200Count": 0, "lowercase301Count": 1, "lowercaseBoth200Count": 0}
extended_counts = {"declaredPairCount": 10, "conditionalPairCount": 6, "lowercasePairCount": 4,
                   "retainedPairCount": 4, "unavailablePairCount": 6, "conditional304Count": 1,
                   "conditional200Count": 1, "lowercase301Count": 1, "lowercaseBoth200Count": 1}
unavailable_counts = {"declaredPairCount": 6, "conditionalPairCount": 4, "lowercasePairCount": 2,
                      "retainedPairCount": 0, "unavailablePairCount": 6, "conditional304Count": 0,
                      "conditional200Count": 0, "lowercase301Count": 0, "lowercaseBoth200Count": 0}
assert masked["counts"] == primary_counts and ext_masked["counts"] == extended_counts
assert un_masked["counts"] == unavailable_counts
assert un_masked["nativeFileSha256"] == ext_masked["nativeFileSha256"]
assert un_masked["manifestFileSha256"] != ext_masked["manifestFileSha256"]
assert un_masked["pairs"] == ext_masked["pairs"][4:] and all(p["observation"] is None for p in un_masked["pairs"])
assert [p["outcome"] for p in ext_masked["pairs"]] == [
    "CONDITIONAL_304_REPORTED", "LOWERCASE_301_REPORTED",
    "CONDITIONAL_200_REPORTED", "LOWERCASE_BOTH_200_REPORTED",
    "UNAVAILABLE_VALIDATORS", "UNAVAILABLE_HEADERS", "UNAVAILABLE_VALIDATORS",
    "UNAVAILABLE_REDIRECT", "UNAVAILABLE_REDIRECT", "UNAVAILABLE_ENTRY"]
assert masked["pairs"] == ext_masked["pairs"][:2]
assert [(p["firstNativeOrdinal"], p["secondNativeOrdinal"]) for p in masked["pairs"]] == [(2, 3), (4, 5)]
assert len(masked) == 12 and masked["expectedOriginSha256"] == sha(b"https://example.com")
assert masked["nativeFileSha256"] == sha(native_raw) and masked["manifestFileSha256"] == sha(manifest_raw)
# These are synthetic sentinel values only, never terminal output.
native_urls = {entry["request"]["url"] for entry in native_ext["log"]["entries"]}
header_values = {h["value"] for e in native_ext["log"]["entries"]
                 for h in e["request"]["headers"] + e["response"]["headers"]
                 if h["name"].lower() in {"etag","last-modified","if-none-match","if-modified-since","location"}}
validator_values = {h["value"] for e in native_ext["log"]["entries"]
                    for h in e["request"]["headers"] + e["response"]["headers"]
                    if h["name"].lower() in {"etag","last-modified","if-none-match","if-modified-since"}}
filename = "synthetic-native-private-name-" + str(time.time_ns()) + ".json"
private = native_urls | header_values | {"synthetic-v1", "synthetic-v2", filename}
private |= {sha(v.encode("utf-8")) for v in validator_values}
assert all(t.encode("utf-8") not in data for data in (raw, ext_raw, un_raw) for t in private)
unknown = raw.replace(b'"schema":', b'"rawUrl":"https://example.com/fixture","schema":', 1)
duplicate = raw.replace(b'"nativeEntriesCount":5', b'"nativeEntriesCount":5,"nativeEntriesCount":5', 1)
wrong_scope = dict(masked, expectedOriginSha256=sha(b"https://example.net"))
bad_pair = json.loads(raw)
bad_pair["pairs"][0]["observation"]["repeatBodySize"] = "WRITER_REPORTED_POSITIVE_200"
assert unknown != raw and duplicate != raw

with sync_playwright() as pw:
    executable = os.environ.get("ADOPS_CHROMIUM")
    browser = pw.chromium.launch(**({"executable_path": executable} if executable else {}), timeout=20000)
    try:
        context = browser.new_context(viewport={"width": 1440, "height": 900}, service_workers="block")
        blocked, uploads, commits, recovery_reads, leaks = [], [], [], [], []
        preview_path = commit_path = preview_id = config_path = None
        viewer = False
        expected_payload = raw
        def local_only(route):
            req = route.request
            u = urlparse(req.url)
            if (u.scheme, u.hostname, u.port) != (origin.scheme, origin.hostname, origin.port):
                blocked.append("unexpected external origin"); route.abort(); return
            if viewer and u.path == "/api/v1/workspaces" and req.method == "GET":
                response = route.fetch(max_redirects=0)
                assert response.status == 200
                body = response.json()
                for item in body["items"]:
                    if item["id"] == workspace:
                        item["role"] = "VIEWER"
                route.fulfill(response=response, json=body); return
            if req.method == "POST" and u.path == preview_path:
                assert not viewer and req.headers.get("x-workspace-id") == workspace
                assert not u.query and not req.headers.get("idempotency-key")
                body = req.post_data_json
                assert set(body) == {"configVersionId", "catalogVersionId", "fileBase64", *consents}
                assert body["configVersionId"] == cfg and body["catalogVersionId"] == catalog
                assert all(body[k] is True for k in consents)
                assert base64.b64decode(body["fileBase64"], validate=True) == expected_payload
                uploads.append(u.path); route.continue_(); return
            if req.method == "POST" and u.path == commit_path:
                assert not viewer and req.headers.get("x-workspace-id") == workspace and not u.query
                key = req.headers.get("idempotency-key", "")
                assert re.fullmatch(r"[A-Za-z0-9._:-]{16,128}", key)
                body = req.post_data_json
                assert set(body) == {"previewId", "previewHash", "confirmImport"}
                assert body["confirmImport"] is True and body["previewId"] == preview_id
                commits.append((key, body))
                if len(commits) == 1:
                    # Lost browser response after actual committed server result; preserve exactly this key.
                    response = route.fetch(max_redirects=0)
                    assert response.status == 201
                    route.abort(); return
                if len(commits) == 2:
                    assert commits[1] == commits[0]
                route.continue_(); return
            if preview_id and u.path == preview_path + "/" + preview_id and req.method == "GET":
                recovery_reads.append(u.path)
            if req.method != "GET" and u.path not in ("/login", "/api/v1/projects", config_path):
                blocked.append("unexpected mutation"); route.abort(); return
            route.continue_()
        context.route("**/*", local_only)
        page = context.new_page()
        def guard(text):
            if any(term in text for term in private):
                leaks.append("raw browser log")
        page.on("console", lambda m: guard(m.text))
        page.on("pageerror", lambda e: guard(str(e)))
        page.goto(base + "/", wait_until="domcontentloaded")
        page.get_by_role("link", name="Войти", exact=True).click()
        page.locator("input[name=username]").fill("fixture-owner")
        page.locator("input[name=password]").fill(os.environ["ADOPS_DEV_PASSWORD"])
        page.locator("button[type=submit]").click()
        expect(page.get_by_text("Версия каталога: " + catalog, exact=True)).to_be_visible(timeout=20000)
        page.get_by_role("combobox", name="Рабочая область", exact=True).select_option(value=workspace)
        page.get_by_label("Название", exact=True).fill(project_name)
        page.get_by_label("Адрес сайта", exact=True).fill("https://example.com/")
        page.get_by_role("button", name="Создать проект", exact=True).click()
        expect(page.get_by_role("heading", name=project_name, exact=True)).to_be_visible(timeout=20000)
        project = page.get_by_role("combobox", name="Проект", exact=True)
        option = project.locator("option").filter(has_text=re.compile(rf"^{re.escape(project_name)} · версия 1$"))
        expect(option).to_have_count(1)
        p = option.get_attribute("value")
        assert p and re.fullmatch(r"[a-f0-9-]{36}", p)
        project_path = "/api/v1/projects/" + p
        preview_path = project_path + "/har-http-comparison-import-previews"
        commit_path = project_path + "/har-http-comparison-imports"
        config_path = project_path + "/config-versions"
        headers = {"Accept":"application/json","X-Workspace-Id":workspace}
        def read(endpoint):
            response = page.request.get(base + endpoint, headers=headers, max_redirects=0, timeout=20000)
            assert response.status == 200
            if endpoint.startswith(preview_path) or endpoint.startswith(commit_path):
                assert "no-store" in response.headers.get("cache-control", "") and "etag" not in response.headers
            return response.json()
        cfg = read(project_path)["configVersionId"]
        assert read(commit_path) == {"items": [], "total": 0}
        assert read(project_path + "/har-image-response-imports") == {"items": [], "total": 0}
        assert read(project_path + "/har-video-response-imports") == {"items": [], "total": 0}
        # V082 current capability adds two retained evaluations; source-only V081 workflow unchanged.
        paths_v2 = read("/api/v1/catalog/versions/current/evaluation-paths/v2")
        paths_v1 = read("/api/v1/catalog/versions/current/evaluation-paths")
        assert paths_v2["supportedEvaluationPathCount"] == 115 and paths_v1["supportedEvaluationPathCount"] == 62
        panel = page.get_by_role("region", name="Существующий маскированный отчёт HAR HTTP Comparison", exact=True)
        opener = panel.get_by_role("button", name="Открыть импорт HAR HTTP Comparison", exact=True)
        opener.click()
        expect(panel.get_by_text("Импортов HAR HTTP Comparison пока нет.", exact=True)).to_be_visible(timeout=20000)
        expect(panel.get_by_text("НИКОГДА не загружайте исходный HAR или локальный манифест пар.", exact=True)).to_be_visible()
        prepare = panel.get_by_role("button", name="Подготовить предпросмотр HAR HTTP Comparison", exact=True)
        chooser = panel.get_by_label("Выбрать локальный маскированный JSON HAR HTTP Comparison", exact=True)
        submit = panel.get_by_role("button", name="Сохранить импорт HAR HTTP Comparison", exact=True)
        recover = panel.get_by_role("button", name="Проверить попытку / повторить то же сохранение HAR HTTP Comparison", exact=True)
        pv = panel.get_by_role("region", name="Неизменяемый предпросмотр HAR HTTP Comparison", exact=True)
        rejected = panel.get_by_text("Файл отклонён локально: требуется точный маскированный JSON HAR HTTP Comparison до 64 КиБ. Ничего не передано.", exact=True)
        ready = panel.get_by_text("Маскированный файл проверен локально. Содержимое и дайджесты не отображаются.", exact=True)
        unknown_result = panel.get_by_text("Исход сохранения не проверен. Повторите только прежнюю попытку с сохранённым ключом, не загружайте новый файл.", exact=True)
        caveats = (
            "Сохранённые данные владельца, подлинность не подтверждена",
            "304 и размер тела — сведения отчёта, а не проверка передачи по сети",
            "Сравнение регистра не подтверждает canonical или эквивалентность содержимого",
        )
        patterns = ("^Подтверждаю, что исходный разрешённый HAR", "^Подтверждаю разрешённую публичную область текущего проекта",
                    "^Подтверждаю отсутствие персональных данных", "^Подтверждаю, что подлинность, полнота, эквивалентность")
        confirm_label = re.compile("^Подтверждаю сохранение именно этого нормализованного отчёта HAR HTTP Comparison")
        def select_file(data):
            chooser.set_input_files({"name":filename, "mimeType":"application/json", "buffer":data})
        def fill_consents():
            for pattern in patterns:
                panel.get_by_role("checkbox", name=re.compile(pattern)).check()
        expect(prepare).to_be_disabled()
        for disallowed in (native_raw, manifest_raw, b" "*65537, b"\xef\xbb\xbf{}", raw+b"\n",
                           duplicate, unknown, canonical(wrong_scope), canonical(bad_pair)):
            select_file(disallowed)
            expect(rejected).to_be_visible(timeout=20000)
            expect(prepare).to_be_disabled()
            assert not uploads and not commits and chooser.input_value() == ""
        select_file(raw)
        expect(ready).to_be_visible(timeout=20000)
        expect(prepare).to_be_disabled()
        assert chooser.input_value() == ""
        for n, pattern in enumerate(patterns, 1):
            panel.get_by_role("checkbox", name=re.compile(pattern)).check()
            if n < 4:
                expect(prepare).to_be_disabled()
        expect(prepare).to_be_enabled()
        assert not uploads and not commits
        def check_receipt(preview, data, source):
            assert set(preview) == {"previewId","previewHash","projectId","configVersionId","createdAt","expiresAt","receipt"}
            r = preview["receipt"]
            assert len(r) == 29 and r["receiptId"] == preview["previewId"] and r["projectId"] == p
            assert r["workspaceId"] == workspace and r["configVersionId"] == cfg
            assert r["catalogVersionId"] == catalog and r["expectedOriginSha256"] == source["expectedOriginSha256"]
            assert r["fileSha256"] == sha(data) and r["fileBytes"] == len(data)
            assert r["source"] == "HAR_HTTP_COMPARISON_OWNER" and r["sourceTrust"] == "OWNER_UPLOADED_UNVERIFIED"
            assert r["authorizesMetricPass"] is False and r["populationCoverageKnown"] is False
            for key in ("nativeFileSha256", "nativeFileBytes", "manifestFileSha256", "manifestFileBytes", "nativeEntriesCount", "counts", "pairs"):
                assert r[key] == source[key]
            assert all(t not in json.dumps(preview, ensure_ascii=False) for t in private)
            return r
        def preview_now(data, source):
            with page.expect_response(lambda r:r.url == base+preview_path and r.request.method == "POST", timeout=30000) as response:
                prepare.click()
            assert response.value.status == 201
            result = response.value.json()
            receipt = check_receipt(result, data, source)
            expect(pv).to_be_visible(timeout=20000)
            for caveat in caveats:
                expect(panel.get_by_text(caveat, exact=False).first).to_be_visible()
            return result, receipt
        durable, receipt = preview_now(raw, masked)
        preview_id = durable["previewId"]
        expect(pv.get_by_text("Пара №1 · Условный GET", exact=True)).to_be_visible()
        expect(pv.get_by_text("Пара №2 · Сравнение регистра URL", exact=True)).to_be_visible()
        expect(pv.get_by_text("Исходный запрос: запись №2; Повторный запрос: запись №3.", exact=True)).to_be_visible()
        expect(pv.get_by_text("Исходный вариант: запись №4; Вариант нижнего регистра: запись №5.", exact=True)).to_be_visible()
        for status in (304, 301, 200):
            expect(pv.get_by_text("заявленный HTTP-статус "+str(status), exact=False).first).to_be_visible()
        expect(pv.get_by_text("Сообщён повторный ответ 304 (нулевой размер тела в отчёте Writer).", exact=False)).to_be_visible()
        expect(pv.get_by_text("Сообщены 301 для исходного варианта и 200 для нижнего регистра.", exact=False)).to_be_visible()
        def assert_human_masked(value):
            blob = panel.inner_text()
            proto = [v for k,v in value.items() if k.endswith("Sha256") and isinstance(v,str)]
            proto += [v for pair in value["pairs"] if pair["observation"] is not None
                      for k,v in pair["observation"].items() if k.endswith("Sha256") and isinstance(v,str)]
            assert all(t not in blob for t in private)
            assert all(t not in blob and t[:12] not in blob for t in proto)
            assert all(not any(t in (link or "") for t in private) for link in panel.locator("a[href]").evaluate_all("(a)=>a.map(x=>x.getAttribute('href'))"))
        assert_human_masked(receipt)
        expect(submit).to_be_disabled()
        page.evaluate("expires=>{Date.now=()=>Date.parse(expires)+86400000}", durable["expiresAt"])
        panel.get_by_role("checkbox", name=confirm_label).check()
        expect(panel.get_by_text("По часам браузера срок предпросмотра мог истечь.", exact=False)).to_be_visible()
        expect(submit).to_be_enabled()
        submit.click()
        expect(unknown_result).to_be_visible(timeout=30000)
        items = read(commit_path)
        assert items["total"] == 1 and len(items["items"]) == 1
        sum1 = items["items"][0]
        assert len(sum1["receipt"]) == 28 and "pairs" not in sum1["receipt"]
        iid = sum1["importId"]
        full = read(commit_path + "/" + iid)
        assert len(full) == 8 and full["receipt"] == receipt and full["status"] == "COMMITTED"
        assert {k:v for k,v in full["receipt"].items() if k != "pairs"} == sum1["receipt"]
        def scoped_pending():
            return page.evaluate("(p)=>Object.entries(sessionStorage).filter(([k])=>k.startsWith(p)).map(([k,v])=>[k,JSON.parse(v)])", prefix)
        pending = scoped_pending()
        assert len(pending) == 1 and pending[0][0].endswith(":"+workspace+":"+p)
        assert pending[0][1] == {"previewId":preview_id,"previewHash":durable["previewHash"],"key":commits[0][0]}
        for term in private | {sha(raw), receipt["nativeFileSha256"], receipt["manifestFileSha256"], receipt["normalizedSha256"], masked["pairs"][0]["observation"]["firstUrlSha256"]}:
            assert page.evaluate("(t)=>!JSON.stringify({...sessionStorage,...localStorage}).includes(t)", term)
        def reopen():
            page.reload(wait_until="domcontentloaded")
            expect(page.get_by_text("Версия каталога: " + catalog, exact=True)).to_be_visible(timeout=20000)
            page.get_by_role("combobox", name="Рабочая область", exact=True).select_option(value=workspace)
            page.get_by_role("combobox", name="Проект", exact=True).select_option(value=p)
            expect(panel).to_be_visible(timeout=20000)
            opener.click()
        # Role loss does not destroy unresolved scoped key. The viewer path makes no creator preview request.
        viewer = True
        reopen()
        expect(panel.get_by_text("Режим чтения: только владелец может загрузить и подтвердить файл.", exact=True)).to_be_visible(timeout=20000)
        if chooser.count(): expect(chooser).to_be_disabled()
        if recover.count(): expect(recover).to_be_disabled()
        assert scoped_pending() == pending and len(recovery_reads) == 0 and len(commits) == 1
        viewer = False
        reopen()
        expect(recover).to_be_visible(timeout=20000)
        if chooser.count(): expect(chooser).to_be_disabled()
        if prepare.count(): expect(prepare).to_be_disabled()
        assert scoped_pending() == pending
        def rotate(number):
            page.get_by_role("button", name="Создать новую версию настроек", exact=True).click()
            pages = page.get_by_label("Лимит страниц", exact=True)
            old = pages.input_value()
            pages.fill("123" if old != "123" else "124")
            page.get_by_role("button", name="Сохранить новую версию", exact=True).click()
            expect(page.get_by_text(re.compile(rf"^Версия настроек №{number} ·"))).to_be_visible(timeout=20000)
            new_config = read(project_path)["configVersionId"]
            assert new_config != cfg
            expect(page.get_by_text("Версия настроек №"+str(number)+" · "+new_config, exact=True)).to_be_visible(timeout=20000)
            return new_config
        cfg = rotate(2)
        deadline = time.monotonic() + 30
        while not recover.is_visible() and time.monotonic() < deadline:
            if opener.is_visible():
                try: opener.click(timeout=1000)
                except PlaywrightTimeoutError: pass
            page.wait_for_timeout(100)
        expect(recover).to_be_visible(timeout=1000)
        assert scoped_pending() == pending
        with page.expect_response(lambda r:r.url == base+commit_path and r.request.method == "POST", timeout=30000) as replay:
            recover.click()
        assert replay.value.status == 201 and replay.value.json() == full
        assert recovery_reads == [preview_path + "/" + preview_id] and commits[1] == commits[0]
        heading = panel.get_by_role("heading", name="Сохранённый импорт HAR HTTP Comparison "+iid, exact=True)
        expect(heading).to_be_visible(timeout=20000)
        assert scoped_pending() == []
        reopen()
        expect(heading).to_have_count(0)
        panel.get_by_role("button", name=re.compile(r"^Открыть импорт HAR HTTP Comparison "+re.escape(iid)+r" · ")).click()
        expect(heading).to_be_visible(timeout=20000)
        assert read(commit_path+"/"+iid) == full
        assert_human_masked(receipt)
        foreign = page.request.get(base+commit_path+"/"+iid, headers={"Accept":"application/json","X-Workspace-Id":str(uuid.uuid4())},
                                   max_redirects=0, timeout=20000)
        assert foreign.status in (403,404)
        def normal_save(data, source):
            # Fresh explicit masked chooser for each separate immutable current config.
            select_file(data); expect(ready).to_be_visible(timeout=20000)
            fill_consents(); expect(prepare).to_be_enabled()
            v,r = preview_now(data,source)
            return v,r
        reopen()
        expected_payload = ext_raw
        v2, r2 = normal_save(ext_raw,ext_masked)
        preview_id = v2["previewId"]
        expect(pv.get_by_text("Заявлено пар: 10; условные GET: 6; сравнение регистра: 4; сохранено наблюдений: 4; недоступно: 6. Условные 304: 1; повторные 200: 1; варианты 301/200: 1; оба 200: 1.", exact=True)).to_be_visible()
        assert pv.get_by_text("Наблюдение недоступно:", exact=False).count() == 6
        expect(pv.get_by_text("Пара №4 · Сравнение регистра URL", exact=True)).to_be_visible()
        expect(pv.get_by_text("Сообщён повторный ответ 200 (положительный размер тела в отчёте Writer).", exact=False)).to_be_visible()
        expect(pv.get_by_text("Сообщены 200 для обоих вариантов.", exact=False)).to_be_visible()
        assert_human_masked(r2)
        panel.get_by_role("checkbox",name=confirm_label).check()
        with page.expect_response(lambda r:r.url == base+commit_path and r.request.method == "POST", timeout=30000) as cr2:
            submit.click()
        assert cr2.value.status == 201
        i2=cr2.value.json()["importId"]
        assert read(commit_path+"/"+i2)["receipt"] == r2
        # The same native hash cannot be independently re-admitted in the same frozen config; rotate explicit config.
        cfg = rotate(3)
        reopen(); expected_payload = un_raw
        v3,r3 = normal_save(un_raw,un_masked)
        preview_id=v3["previewId"]
        expect(pv.get_by_text("Все наблюдения недоступны; это не подтверждает отсутствие проблемы или результат проверки.", exact=True)).to_be_visible()
        assert pv.get_by_text("Наблюдение недоступно:", exact=False).count() == 6
        assert_human_masked(r3)
        panel.get_by_role("checkbox",name=confirm_label).check()
        with page.expect_response(lambda r:r.url == base+commit_path and r.request.method == "POST", timeout=30000) as cr3:
            submit.click()
        assert cr3.value.status == 201
        i3 = cr3.value.json()["importId"]
        assert read(commit_path+"/"+i3)["receipt"] == r3
        all_items=read(commit_path)
        assert all_items["total"] == 3 and len(all_items["items"]) == 3
        assert all(len(entry["receipt"]) == 28 and "pairs" not in entry["receipt"] for entry in all_items["items"])
        assert [entry["importId"] for entry in all_items["items"]] == [i3,i2,iid]
        # No H source admitted in old-only stored mode. An actual forged old-only request with committed current import rejects.
        stored = page.get_by_role("region", name="Локальная оценка сохранённых импортов", exact=True)
        stored.get_by_role("button", name="Открыть локальную оценку", exact=True).click()
        expect(stored).to_be_visible()
        assert stored.get_by_text("HAR HTTP Comparison", exact=False).count() == 0
        assert stored.locator('option[value="HAR_HTTP_COMPARISON_OWNER"]').count() == 0
        before = read(project_path+"/stored-import-runs")
        csrf=read("/api/v1/csrf")
        injected={"configVersionId":cfg,"catalogVersionId":catalog,"ruleIds":["N-01"],
                  "sourceImports":[{"source":"HAR_HTTP_COMPARISON_OWNER","importId":i3}],
                  "maxAgeDays":30,"importantUrlSha256":[]}
        mutation_headers=dict(headers,**{csrf["headerName"]:csrf["token"],"Content-Type":"application/json"})
        # The same exact request envelope and UUID under a recognized old type reaches scoped source proof (409),
        # while H with only an older rule is rejected by exact source-only selection (400).
        old_kind=dict(injected,sourceImports=[{"source":"GSC_QUERY_CSV","importId":i3}])
        unavailable=page.request.post(base+project_path+"/stored-import-plans",headers=mutation_headers,
                                     data=old_kind,max_redirects=0,timeout=20000)
        assert unavailable.status==409 and unavailable.json()["code"]=="SOURCE_IMPORT_UNAVAILABLE"
        invalid=page.request.post(base+project_path+"/stored-import-plans",headers=mutation_headers,
                                  data=injected,max_redirects=0,timeout=20000)
        assert invalid.status==400 and invalid.json()["code"]=="INVALID_REQUEST"
        assert read(project_path+"/stored-import-runs") == before
        # Exact proxy-family canonical URI rejection and fixed safe error, no raw path logging.
        aliases = (commit_path+"?unexpected=fixture", commit_path+"/",
                   commit_path.replace("har-http-comparison-imports","HAR-HTTP-COMPARISON-IMPORTS"),
                   commit_path.replace("/api/v1/projects/","/API/V1/PROJECTS/"),
                   commit_path.replace("/har-http-comparison-imports","/%68ar-http-comparison-imports"),
                   commit_path+";fixture", commit_path.replace("/har-http-comparison-imports","/extra/har-http-comparison-imports"),
                   "/api/v1/projects/har-http-comparison-imports")
        for alias in aliases:
            wrong=page.request.get(base+alias,headers=headers,max_redirects=0,timeout=20000)
            assert wrong.status == 400 and "no-store" in wrong.headers.get("cache-control","")
            assert wrong.headers.get("content-type","").startswith("application/problem+json")
            assert wrong.json() == {"type":"about:blank","title":"Bad Request","status":400,"detail":"HAR HTTP comparison import request rejected","code":"INVALID_HAR_HTTP_COMPARISON_HEADERS","ordinal":None}
        assert read("/api/v1/catalog/versions/current/evaluation-paths/v2") == paths_v2
        assert read("/api/v1/catalog/versions/current/evaluation-paths") == paths_v1
        viewer=True
        reopen()
        expect(panel.get_by_text("Режим чтения: только владелец может загрузить и подтвердить файл.",exact=True)).to_be_visible(timeout=20000)
        expect(chooser).to_have_count(0); expect(prepare).to_have_count(0)
        panel.get_by_role("button",name=re.compile(r"^Открыть импорт HAR HTTP Comparison "+re.escape(i3)+r" · ")).click()
        expect(panel.get_by_role("heading",name="Сохранённый импорт HAR HTTP Comparison "+i3,exact=True)).to_be_visible(timeout=20000)
        expect(panel.get_by_text("Все наблюдения недоступны; это не подтверждает отсутствие проблемы или результат проверки.",exact=True)).to_be_visible()
        assert_human_masked(r3)
        assert read(project_path+"/har-video-response-imports") == {"items":[],"total":0}
        assert read(project_path+"/har-image-response-imports") == {"items":[],"total":0}
        assert read(commit_path)==all_items and len(uploads)==3 and len(commits)==4
        assert recovery_reads==[preview_path+"/"+durable["previewId"]] and not blocked and not leaks
        print("Browser S6ap actual synthetic Writer HAR HTTP comparison source-only: local raw rejection, four explicit consents, all four retained outcomes and six unavailable, F5/config/role recovery same key, frozen masked history/detail, all unavailable and no evaluator admission, canonical proxy guard, foreign denial and mocked viewer PASS; no provider/target navigation.")
    finally:
        browser.close()
