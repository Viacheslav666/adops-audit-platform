# S1a — проекты, план и локальная очередь (23.12.2026)

Срез реализует подготовку аудита, а не реальные SEO/GEO/AEO-измерения. Каталог остаётся 184/184 UNIMPLEMENTED. Java 21 / Maven / Spring Boot 3.5.16; PostgreSQL; React TypeScript.

## Реализовано
- Dev/test сессионная аутентификация, CSRF, относительные редиректы login/logout, серверная проверка membership (OWNER/VIEWER). Рабочая область и проект — UUID; scoped queries, composite FK, FORCE RLS.
- Проект, append-only версии конфигурации, immutable plan и hash, срок 10 минут, одноразовое подтверждение. Идемпотентность scoped workspace + project run-launch operation, ключ и hash тела отдельно; повтор возвращает исходный ответ, конфликт = 409.
- Атомарные run/jobs в PostgreSQL, claim SKIP LOCKED, 30s lease и attempt fence, отмена. Worker только локально отмечает SKIPPED/NO_DATA; не запрашивает сеть и не создаёт расходов. V003 дополняет V002: неизменяемые ID, запрет удаления run/job, ограничение вставки строго планом, guarded transitions.
- Интерфейс: область/проекты/версии/план/история, обработка конфликтов и повторов, ограничение списков до 100 с total, статус и вердикт раздельно, качество null. OpenAPI описывает только фактические endpoints.

## Независимая проверка на локальном изолированном стенде
- PostgreSQL 17.12, Flyway V001–V003, роль базы non-superuser/NOBYPASSRLS, `FORCE RLS` проверен без tenant и с чужим tenant; прямые DELETE run/job и лишняя INSERT job в terminal run запрещены.
- Maven verify: 6 пройденных unit/web MVC tests (3 domain, 2 validation, 1 relative login); 2 Testcontainers integration tests пропущены локально из-за отсутствия Docker, их исполнение требуется в CI.
- Каталог 5/5, Vitest 24/24, TypeScript/Vite build PASS; OpenAPI unique YAML keys, 122 local refs resolved.
- Реальные HTTP-запросы через Vite: 401/400/404/403, login/CSRF, проект v1→v2, invalid rule/hash, 20 одновременных повторов одного ключа = один run, one-use и conflict codes, устаревший план, сохранённый replay, terminal NO_DATA и счётчики, отмена. Синтетические данные `example.invalid`.
- Local API smoke не проверял отдельную авторизованную учётную запись VIEWER/второго пользователя; для этого есть Testcontainers test. Scope проверка случайного workspace/PG RLS не заменяет multi-user E2E.
- Браузер/Compose локально недоступны; новый CI job должен прогнать Compose + API + Playwright на disposable fixture. Результат не заявлен до CI.

## Ограничения / следующий этап
S1a dev-only: отдельные migration/runtime DB roles и production identity ещё не готовы, нет полного multi-tenant scheduler, outbox, платных интеграций, аудиторских evidence/exports, профилей и подписок. Реальных проверок не запускали; S1b — безопасный HTTP transport и конкретные evaluators, synthetic fixture, затем только одобренные домены. Ни production deployment, ни расходы не авторизованы этим срезом.
