# AdOps Audit Platform

Начало S0 — отдельное приложение на Java 21 / Spring Boot 3.5.16 / Maven / PostgreSQL и React TypeScript. **Это read-only каталог, а не работающий аудит.** Все 184 правила имеют readiness UNIMPLEMENTED; внешние интеграции, расходы, запуск и доказательства будут добавлены по утверждённому ТЗ.

## Состав
- docs/ADOPS-TZ-PROMPT.md — согласованное ТЗ, S0–S4
- catalog/ — исходные три CSV + нормализованный pinned JSON, воспроизводимый импортёр и тесты
- contracts/openapi.yaml — контракт текущего среза
- adops-domain/ + adops-api/ — Maven; Flyway миграция, транзакционный immutable baseline import, read-only auth API
- web/ — обзор каталога и фильтры, React/Vite, типизация, тесты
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
