"""Actual local authenticated build-capability GET, then synthetic 503 UI fallback. No audit or provider requests."""
import os,re
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright,expect
if os.environ.get("ADOPS_SMOKE")!="fixture":
    raise SystemExit("Explicit isolated fixture opt-in required")
base=os.environ.get("ADOPS_SMOKE_WEB_URL","http://127.0.0.1:13000").rstrip("/")
origin=urlparse(base)
if not (origin.scheme=="http" and origin.hostname=="127.0.0.1" and origin.port and not(origin.path or origin.username or origin.password or origin.query or origin.fragment)):
    raise SystemExit("Loopback fixture only")
browser_path=os.environ.get("ADOPS_CHROMIUM");path="/api/v1/catalog/versions/current/evaluation-paths"
with sync_playwright() as pw:
    browser=pw.chromium.launch(**({"executable_path":browser_path} if browser_path else {}),timeout=20000)
    try:
        context=browser.new_context(viewport={"width":1440,"height":900},service_workers="block")
        blocked=[];simulate_unavailable=False
        def local_only(route):
            req=route.request;u=urlparse(req.url)
            if (u.scheme,u.hostname,u.port)!=(origin.scheme,origin.hostname,origin.port):
                blocked.append("external origin");route.abort();return
            if u.path==path and simulate_unavailable:
                assert req.method=="GET";route.fulfill(status=503,json={"code":"SERVICE_UNAVAILABLE"});return
            if req.method!="GET" and u.path.startswith("/api/v1/"):
                blocked.append("unexpected mutation");route.abort();return
            route.continue_()
        context.route("**/*",local_only);page=context.new_page()
        page.goto(base+"/",wait_until="domcontentloaded")
        page.get_by_role("link",name="Войти",exact=True).click()
        page.locator("input[name=username]").fill(os.environ["ADOPS_DEV_USERNAME"])
        page.locator("input[name=password]").fill(os.environ["ADOPS_DEV_PASSWORD"])
        page.locator("button[type=submit]").click()
        hero=page.locator("#overview")
        expect(hero.get_by_text("Реализован путь оценки: 62 из 184",exact=True)).to_be_visible(timeout=20000)
        expect(hero.get_by_text("HTTP: 35 (требуется явное разрешение); сохранённые импорты: 27 (требуются доказательства). Без реализованного пути оценки: 122.",exact=True)).to_be_visible()
        expect(hero.get_by_text(re.compile(r"Фактический охват, качество, затраты и видимость: нет данных"))).to_be_visible()
        data=page.request.get(base+path,headers={"Accept":"application/json"},max_redirects=0,timeout=10000)
        assert data.status==200;cap=data.json()
        assert cap["supportedEvaluationPathCount"]==62 and cap["totalRules"]==184 and cap["fullRuleCompletionAssumed"] is False
        assert len(cap["liveHttp"]["ruleIds"])==35 and len(cap["storedImport"]["ruleIds"])==27 and sorted(set(cap["liveHttp"]["ruleIds"]+cap["storedImport"]["ruleIds"]))==cap["supportedEvaluationPaths"]
        catalog=page.locator("#catalog");expect(catalog.get_by_text("Путь оценки HTTP",exact=True)).to_have_count(35);expect(catalog.get_by_text("Путь оценки сохранённых импортов",exact=True)).to_have_count(27);expect(catalog.get_by_text("Нет реализованного пути оценки",exact=True)).to_have_count(122)
        simulate_unavailable=True;page.reload(wait_until="domcontentloaded")
        expect(hero.get_by_text("Сведения о реализованных путях оценки недоступны",exact=True)).to_be_visible(timeout=20000)
        expect(hero.get_by_text("Количество реализованных путей неизвестно, не ноль.",exact=True)).to_be_visible()
        expect(catalog.get_by_text("Сведения о пути оценки недоступны",exact=True)).to_have_count(184)
        expect(hero.get_by_text("Реализован путь оценки: 62 из 184",exact=True)).to_have_count(0)
        simulate_unavailable=False;hero.get_by_role("button",name="Повторить чтение возможностей",exact=True).click()
        expect(hero.get_by_text("Реализован путь оценки: 62 из 184",exact=True)).to_be_visible(timeout=20000)
        assert not blocked
        print("Browser build capability exact 62/184 + synthetic 503 unavailable/retry PASS (no audit or provider request)")
    finally:
        browser.close()
