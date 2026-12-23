# AdOps Audit Platform

S0/S1a — отдельное приложение на Java 21 / Spring Boot 3.5.16 / Maven / PostgreSQL и React TypeScript. **Это каталог и локальная очередь подготовки, а не работающий аудит.** Все 184 правила имеют readiness UNIMPLEMENTED. S1a добавляет проекты, версии, планы, очередь и NO_DATA; внешние интеграции, платные запросы и реальные доказательства не реализованы.

## Состав
- docs/ADOPS-TZ-PROMPT.md — согласованное ТЗ, S0–S4
- catalog/ — исходные три CSV + нормализованный pinned JSON, воспроизводимый импортёр и тесты
- contracts/openapi.yaml — контракт текущего среза
- adops-domain/ + adops-api/ — Maven; Flyway миграция, транзакционный immutable baseline import, dev auth, проекты и plan-only API
- web/ — каталог, проекты, конфигурации, подготовка и очередь S1a, React/Vite, типизация, тесты
- compose.yaml и infra/ — локальный Docker Compose (не production)
- scripts/smoke_catalog.py — проверка живого локального API, login+CSRF и точный каталог

## Локальный запуск (Docker Compose, Docker Engine)
Скопируйте .env.example в .env, задайте сильные локальные пароли для PostgreSQL и dev login (UI password ≥12). Не используйте production secrets. 
```bash
docker compose up --build -d
docker compose ps
```
Откройте http://127.0.0.1:3000, нажмите «Войти», используйте ADOPS_DEV_USERNAME/PASSWORD. Стек привязан только к loopback, база не публикуется. Каталог глобальный read-only baseline; production identity и tenant isolation ещё не реализованы, запуск backend без dev/test запрещён. Redis пока не нужен. 
Для прямого локального запуска backend нужен **полный JDK 21**, Maven Wrapper (доступ к Maven Central), PostgreSQL 17/18. Из корня: 
```bash
./mvnw -B verify
export SPRING_PROFILES_ACTIVE=dev
export SPRING_DATASOURCE_URL=jdbc:postgresql://127.0.0.1:5432/adops
# export SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD,
# ADOPS_DEV_USERNAME, ADOPS_DEV_PASSWORD через безопасное окружение
java -jar adops-api/target/adops-api-0.1.0-SNAPSHOT.jar
```
Frontend: Node >=22.12, `cd web && npm ci && npm run dev`, Vite localhost:5173 проксирует 127.0.0.1:8080. Smoke: из корня `python3 scripts/smoke_catalog.py --base http://127.0.0.1:8080`, передайте те же локальные dev credentials через окружение.

## Тесты
```bash
python3 catalog/import_catalog.py --check
python3 -m unittest discover -s catalog -p 'test_*.py'
./mvnw -B verify
cd web && npm ci && npm test && npm run build
```
Для PostgreSQL Testcontainers нужен Docker, иначе интеграционный тест отмечается skipped. В CI обязателен Docker. Текущий результат локальной проверки фиксируется в docs/S0-STATUS.md. Не заявлять готовность production.

## S1a: интеграционный тест Docker Compose (только одноразовая среда)

GitHub Actions `compose-smoke` поднимает отдельный стек из `compose.yaml` на loopback, проверяет доступность nginx и код 401 защищённого API, затем запускает `scripts/smoke_s1a.py` и браузерный сценарий `scripts/browser_smoke_s1a.py` через реальный nginx. CI использует собственные фиктивные учётные данные, Chromium из Playwright (версия Python-пакета 1.62.0), и удаляет стек с его volume в шаге `always()`. Скриншот успешного браузерного сценария содержит только искусственный тестовый проект (хранится 7 дней); диагностика при сбое ограничивается этим временным стеком. Успешный прогон CI ещё требуется подтвердить.

Вручную, только на выделенном локальном Docker Engine, без существующего проекта/volume:
```bash
export COMPOSE_PROJECT_NAME=adops-s1a-smoke-$(date +%s)
export POSTGRES_DB=adops_ci POSTGRES_USER=adops_ci POSTGRES_PASSWORD=fixture-db-password-only
export ADOPS_DEV_USERNAME=fixture-owner ADOPS_DEV_PASSWORD=fixture-ui-password-only ADOPS_WEB_PORT=13000
export S1_SMOKE_ENABLE=fixture S1_SMOKE_USERNAME="$ADOPS_DEV_USERNAME" S1_SMOKE_PASSWORD="$ADOPS_DEV_PASSWORD"
export ADOPS_SMOKE=fixture ADOPS_SMOKE_WEB_URL=http://127.0.0.1:13000
# В отдельном Python-окружении, для теста:
python -m pip install playwright==1.62.0
python -m playwright install --with-deps chromium
docker compose up --build -d
# После того как /login отдаёт 200 и /api/v1/me без сессии отдаёт 401:
python scripts/smoke_s1a.py --base "$ADOPS_SMOKE_WEB_URL"
python scripts/browser_smoke_s1a.py
# ВНИМАНИЕ: удаляет БД только уникального одноразового Compose-проекта!
docker compose down -v --remove-orphans
```
Для заранее установленного Chromium можно явно указать путь к действительному исполняемому файлу через `ADOPS_CHROMIUM`. По умолчанию используется Chromium, установленный официальным Playwright CLI. Браузер блокирует обращения за пределы указанного loopback origin. Тестовые домены `example.invalid` не разрешаются и не сканируются. Ожидаемые результаты выбранных правил — NO_DATA, а не PASS; опциональные сценарии нескольких пользователей вне базового Compose не считаются проверенными этим прогоном.

**Не production:** PostgreSQL Compose создаёт начального dev-superuser, backend использует временную server-managed dev identity; проверка workspace API не является доказательством production RLS и эксплуатационной готовности. Не подставляйте production credentials и не запускайте smoke на живой БД. Для production нужны отдельные несуперпользовательские роли, RLS, миграционные и эксплуатационные процедуры по ТЗ. 
