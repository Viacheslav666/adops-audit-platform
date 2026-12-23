# AdOps Audit Platform

Java 21 / Spring Boot / Maven / PostgreSQL и React TypeScript. Сервис предназначен для оркестрации SEO/GEO/AEO-аудитов и хранения результатов с проверяемыми источниками. **Текущий локальный контур не является production-аудитом сайта.** Каталог содержит 184 родительских правила; их исходная readiness остаётся UNIMPLEMENTED (состояние каталога не равно наличию тестового evaluator).

## Что можно сделать сейчас

- **PLAN_ONLY (по умолчанию):** создать проект, изменить версию настроек, выбрать правила, сформировать план, зарегистрировать запуск, отменить и посмотреть историю. Локальная очередь не обращается к сайту; выбранные правила завершаются NO_DATA.
- **FIXTURE_ONLY (явный dev/test opt-in):** запустить закреплённый набор синтетических примеров synthetic-mixed/v1. Девять правил оцениваются локальными deterministic evaluator, остальные SKIPPED/NO_DATA. Результаты и метаданные доказательств относятся исключительно к тестовым данным; адрес проекта не проверяется. Нулевые затраты, без провайдеров, точная версия и SHA-256 набора.
- **Подготовка области доступа:** в dev/test можно создать заявку DNS TXT на точный hostname, зафиксировать перечень канонических URL и лимиты, отозвать заявку, сформировать PREPARATION_ONLY черновик с версией конфигурации и выбранными правилами. Это не меняет DNS, не проверяет домен и не выдаёт разрешение на реальный аудит.
- **Технические основы:** детерминированные HTTP/TLS/robots/sitemap/meta evaluator, защитный HTTP transport и тестовый DoT/ownership contract, PostgreSQL-фенсинг и неизменяемые доказательства, внутреннее хранилище синтетических bytes и симуляция допуска/квот. Наличие теста/компонента не означает, что он подключён к живому аудиту.

- **LIVE_HTTP_ONLY (пилот M-08, по умолчанию выключен):** код отдельного управляемого DNS TXT и HTTP-контура существует. После отдельного подключения доверенного DNS resolver, проверки владения, точного текущего scope и явного OWNER consent можно поставить в очередь одну проверку заведомо отсутствующего URL. Результат 404/410 относится только к этой странице; остальные правила SKIPPED/NO_DATA, а сетевые/неполные данные не становятся PASS. Тестируется на изолированном контуре; production не развёрнут, внешний реальный домен не проверен.

## Быстрый старт (локальный Docker Compose)

Скопируйте `.env.example` в `.env`. Задайте локальные PostgreSQL и dev-учётные данные (пароль UI не короче 12 символов). Не используйте production secrets.

```bash
docker compose up --build -d
docker compose ps
```

Откройте http://127.0.0.1:3000 (или порт ADOPS_WEB_PORT), нажмите «Войти», используйте ADOPS_DEV_USERNAME/PASSWORD. Рабочая область и роли определяются сервером. Владелец создаёт проект и план, viewer читает свою историю. Разрешение внешнего доступа по умолчанию отсутствует. База не публикуется. Redis не требуется для текущей реализации.

Чтобы попробовать синтетический аудит, используйте **одноразовый** локальный dev/test стек и явный opt-in только для своей OWNER workspace (UUID виден в API /api/v1/workspaces или в выборе рабочей области):

```bash
export ADOPS_FIXTURE_ENABLED=true
export ADOPS_FIXTURE_WORKSPACE_IDS=YOUR_LOCAL_OWNER_WORKSPACE_UUID
docker compose -f compose.yaml -f infra/compose.s1d-smoke.yaml up -d --force-recreate --no-deps api web
```

В проекте выберите «Синтетический: …», затем правила и план. Подтвердите, что это синтетический тест, а не проверка сайта. В выключенном режиме выбора синтетического набора нет. Пример результатов M01 PASS, M03 FAIL, M28 неполный FAIL, M05 SKIPPED/NO_DATA при соответствующем наборе правил показывает различие между качеством и охватом тестовых данных.

Для подготовки области доступа в отдельном одноразовом dev/test стеке:

```bash
export ADOPS_SCOPE_SETUP_ENABLED=true
export ADOPS_SCOPE_SETUP_WORKSPACE_IDS=YOUR_LOCAL_OWNER_WORKSPACE_UUID
docker compose -f compose.yaml -f infra/compose.s2a-smoke.yaml up -d --force-recreate --no-deps api web
```

Откройте раздел «Настройка владения и области доступа». Для демонстрации допустим текстовый hostname `example.com`; используйте точный URL без query и fragment. **На этом этапе не добавляйте TXT-запись и не запускайте внешние запросы.** Заявка PENDING, исторический черновик PREPARATION_ONLY, реальная готовность false. Флаги real proof и live HTTP должны оставаться выключенными до отдельной авторизации и проверок инфраструктуры. Эти Compose override предназначены только для временных тестов; базовая конфигурация остаётся выключенной.

Обычный останов локального стека (без удаления БД):

```bash
docker compose down
```

## Прямой локальный запуск

Полный JDK 21, Maven Wrapper (доступ к Maven Central), PostgreSQL 17/18, Node >=22.12.

```bash
./mvnw -B verify
export SPRING_PROFILES_ACTIVE=dev
export SPRING_DATASOURCE_URL=jdbc:postgresql://127.0.0.1:5432/adops
# Передайте SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD,
# ADOPS_DEV_USERNAME, ADOPS_DEV_PASSWORD через безопасное окружение.
java -jar adops-api/target/adops-api-0.1.0-SNAPSHOT.jar
# Отдельный терминал:
cd web && npm ci && npm run dev
```

Vite localhost:5173 проксирует localhost:8080. Один серверный PostgreSQL — источник истины; реальные данные и production-пароли не нужны.

## Тесты и проверяемость

```bash
python3 catalog/import_catalog.py --check
python3 -m unittest discover -s catalog -p 'test_*.py'
./mvnw -B verify
cd web && npm ci && npm test && npm run build
```

Для PostgreSQL Testcontainers нужен Docker; отсутствие Docker может приводить к skipped integration, а не «успешной проверке PostgreSQL». CI включает каталог, Maven verify, TypeScript/Vitest/build и отдельный disposable Docker Compose + Chromium сценарии через nginx. S1a проверяет сессию/CSRF/план/NO_DATA; S1d проверяет disabled gate, default PLAN_ONLY, явную синтетическую выборку и доказательства; S2a/S2c проверяют disabled gate, заявки/область/черновик/отзыв/историю. S2d проверяет выключенный по умолчанию реальный DNS/HTTP, отсутствие сетевого запроса в браузере и пустую реальную историю; изолированные backend-тесты проверяют admission, M-08, отказ, отмену и неизменяемость. Сценарии ограничены числовым loopback, браузер блокирует остальные origins. Успех конкретной версии проверяйте по GitHub Actions **точного commit SHA**; старые зелёные результаты не подтверждают новые изменения.

Для ручных smoke используйте только уникальное имя одноразового Compose-проекта, документированные fixture credentials и сценарии CI. Не запускайте smoke на живой БД. `docker compose down -v` удаляет данные выбранного Compose-проекта и предназначен здесь только для одноразовых тестов.

## Документация и структура

- `docs/ADOPS-TZ-PROMPT.md` — согласованное ТЗ; последующие документы S1/S2 — фактические границы компонентов.
- `catalog/` — три исходных CSV, pinned JSON, воспроизводимый импортёр.
- `contracts/openapi.yaml` — реализованные API текущего среза; запланированные маршруты отдельно.
- `adops-domain/` — pure evaluator/policy/transport contracts; `adops-api/` — Flyway, Spring, session CSRF, workspace isolation, очередь и repositories.
- `web/` — каталог, проекты, настройки и результаты.
- `compose.yaml`, `infra/`, `scripts/`, `.github/workflows/ci.yml` — локальное и CI окружение.

## Узкий HTTP-пилот (не инструкция включения в production)

Административные флаги `ADOPS_REAL_PROOF_ENABLED`, `ADOPS_LIVE_HTTP_ENABLED`, `ADOPS_LIVE_EGRESS_APPROVED`, `ADOPS_LIVE_HTTP_WORKER_ENABLED` по умолчанию false; UUID allowlist `ADOPS_LIVE_HTTP_WORKSPACE_IDS` пуст. Только точная рабочая область bootstrap OWNER, которую опрашивает worker, проверенный dev/test профиль и конкретная server-side настройка числового DoT pin, TLS hostname, ID и revision resolver допускают сетевую возможность. Не включайте эти настройки в обычном локальном примере.

Подтверждение владения принимает только серверный DNS TXT receipt от доверенного resolver, а не произвольное значение от браузера. Реальная проверка DNS требует отдельного действия OWNER, не меняет DNS и не запускает HTTP-аудит. Повтор того же ключа тем же владельцем возвращает историческую попытку даже после отключения доступа, без повторного DNS-вызова. После текущего controlled proof и точного scope, OWNER создаёт PREPARATION_ONLY draft и выбирает M-08 с явно заведомо отсутствующим URL. Предпросмотр без сети, отдельное подтверждение consent и отдельный запуск с idempotency key. Действует только один GET без redirect, до двух реальных DNS wire вопросов A/AAAA и до 1 MiB body, без повторного сетевого вызова на неоднозначном исходе. История отдельно от PLAN_ONLY/FIXTURE_ONLY, только нормализованные метаданные доказательства (SHA-256), без выдачи сырого HTTP body.

M-08: полностью наблюдаемый 404/410 — PASS; неверный статус — FAIL, провайдер недоступен/401/403/429/5xx — NO_DATA, неполное наблюдение не становится полным PASS. Другие 183 правила ещё не реализованы в live pilot. Не путайте поддержку 9 синтетических evaluator с 9 живыми проверками. Нет сетевых SEO-провайдеров, recurring live jobs, оплаты или production deployment.

## Перед реальным запуском

Не размещайте приложение в production и не включайте реальный сетевой доступ только по наличию feature flag. Требуются отдельные non-superuser роли PostgreSQL, корректная production identity/RBAC, TLS и доверенный контролируемый DNS resolver, проверенный numeric IP pin/egress, ограничения ресурсов и фактические сетевые тесты, доказательство владения каждым точным hostname, подтверждённый immutable scope и отдельное явное разрешение OWNER на запросы, лимиты и срок действия. Реальные интеграции с GSC/CrawlSEO/Canonry и оплата требуют отдельного согласия; они не являются обязательным условием первого ограниченного HTTP-пилота.

Ни один синтетический PASS, TXT-черновик, локальная симуляция допуска или CI-тест не является доказательством реального аудита или владения доменом. Состояние каталога остаётся честным; неполные данные не превращаются в PASS.
