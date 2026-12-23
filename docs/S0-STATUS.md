# S0: первый проверенный срез, 23.12.2026
Проверено в изолированном тестовом окружении. Production и внешние сервисы не менялись.

## Реализовано
- 184 уникальных parent IDs, 55 AUTO / 112 PARTIAL / 1 MANUAL / 16 UNCLASSIFIED; все UNIMPLEMENTED (методология, не результаты).
- Java 21 / Spring Boot 3.5.16; Maven multi-module, Spring Security dev/test form session с CSRF, роль VIEWER; без dev/test старт заблокирован. PostgreSQL + Flyway V001, immutable каталог, транзакционная запись, чтение из БД, pinned version+digest.
- REST GET /api/v1/me, GET /api/v1/catalog/versions/current/rules и GET /api/v1/csrf; fail closed, ошибки недоступности каталога.
- React/TS/Vite: обзор, числа каталога, поиск/фильтры/подробности, сообщения 401/403/503. CI workflow, dev Compose, read-only smoke scripts.

## Фактическая проверка
- Python: 5/5 unit tests, importer --check, исходные CSV SHA256 совпадают, OpenAPI/DTO/TS agreement и JSON schema validation.
- Maven verify: BUILD SUCCESS (полный JDK 21.0.13.1 и Maven 3.9.9, зависимости Maven Central; 3/3 Java unit tests). Testcontainers integration skipped: Docker отсутствует в данном окружении; в CI Docker проверяется.
- Frontend: 14/14 Vitest, tsc strict и Vite production build PASS.
- Независимая QA сверка: 14 полей API/Java/TS/JSON совпали; после ревью добавлены проверки regex ID, non-null text, mode counts, лишних полей и unique roles.
- Реальный isolated PostgreSQL 17.12: Flyway V001 applied, health readiness UP; restart same DB validates history (no migration necessary). API 401 без входа; POST /login без CSRF 403; dev session login, /me 200, /rules 200 и JSON равен всему pinned catalog. Повторный сквозной smoke через Vite proxy после QA patch также PASS. Нет внешних запросов/запусков аудиторов.
- Browser E2E script подготовлен, но в cloud не выполнен: системный chromium не имеет бинарника, официальная загрузка Playwright browser вернула 403. Не обходить ограничение; выполнить на машине с установленным Chromium (python -m playwright install chromium при доступной сети; CHROMIUM_PATH по необходимости) и поднятым локальным backend:8080 + Vite:15173.
- Compose build/run не выполнен: Docker нет. Remote GitHub CI не запускался (репозиторий не создан, destination/visibility ещё не согласованы).

## Что ещё не готово (не считать S0 полностью принятым)
OIDC/production authentication, users/workspace/RLS, project/config/profile/catalog publishing, run-plan OpenAPI, durable queue/leases/outbox, SSRF-safe HTTP/browser and real adapter, budget ledger, evidence, execution states and real audit findings. Следующий инженерный шаг: согласовать и реализовать проект/workspace и snapshots + plan/run state contracts, затем первый deterministic HTTP/redirect check на approved fixture. Ни одной проверки не считать выполненной до доказательства.
