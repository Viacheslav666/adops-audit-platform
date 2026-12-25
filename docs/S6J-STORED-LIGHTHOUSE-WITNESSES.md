# S6j / V037 — локальная оценка сохранённых Lighthouse diagnostics

**Граница этапа.** Дополнение поверх S3l/V036: один точно выбранный подтверждённый владельцем нативный LHR **12.8.2 navigation**. Используется уже полученный, разрешённый отчёт, а не новый запуск. Вызов Lighthouse/OpenSEO/PSI, браузерный рендер, сеть сайта, OAuth, реальные провайдеры, секреты, оплата и развёртывание исключены. Храним только ограниченные нормализованные SHA и поля, не сырой файл. V036 сам по себе даёт +0 путей оценки. Этот документ — контракт кандидата V037, не свидетельство прохождения CI, реального аудита или готовности к production.

## Как проходит операция

1. OWNER загружает уже имеющийся разрешённый отчёт через S3l. Не загружайте чувствительный файл авторизованной страницы: исходный LHR может содержать URL, персональные данные, изображения и секреты. Смотрите [контракт S3l](S3L-MANUAL-LIGHTHOUSE-REPORT-IMPORT.md).
2. После preview и отдельного подтверждения (`Idempotency-Key`) выберите точный committed import ID в истории текущей рабочей области/проекта/config. Preview ID, неподтверждённая или автоматически выбранная «последняя» выгрузка не подходят. Видны лишь SHA страницы, заявленный источник, дата наблюдения, formFactor/viewport и три статуса со счётчиками.
3. Выберите M-13 / M-14 / M-17 / S-04 в существующем режиме `STORED_IMPORT_ONLY`. Выбор любого из них означает `stored-import-evaluator-v8`, даже при отсутствии Lighthouse. Источник `LIGHTHOUSE_REPORT` допустим только с одним из этих правил. Никаких дополнительных `lighthousePolicies`, порогов или запросов. Лимит 11 различных source kind только V8; по прежним источникам действуют прежние пределы и раздельные роли GA4.
4. Создайте неизменяемый plan, затем явно запустите его. Пинится точная версия config/catalog, selected ID, SHA заявки владельца и нормализованного receipt, observationAt, importedAt, срок и политика старых правил. Same key replay возвращает тот же run до проверок stale/used; подмена payload/ключа либо неподходящая область не допускаются.
5. Результат атомарный `COMPLETED_PARTIAL`; доступ к scoped history для участников. Никаких сетевых действий при чтении.

## Единственный источник

`LIGHTHOUSE_REPORT` с `sourceVersion=12.8.2`, `normalizerRevision=lighthouse-native-report-v1`, `sourceTrust=OWNER_UPLOADED_UNVERIFIED`, `ageBasis=OWNER_DECLARED_LIGHTHOUSE_FETCH_TIME`, `populationCoverageKnown=false`, `authorizesMetricPass=false`.

- `observationAt` — исходная дата отчёта, а не момент загрузки. Совместимость/freshness определяется elapsed UTC seconds до plannedAt, не календарными днями или подтверждением файла (maxAgeDays 1..90). Просроченный совместимый отчёт — STALE и NO_DATA, не отрицательный результат.
- `importedAt` — время подтверждения. Подтверждение неизменно, точная область workspace/project/config/catalog, владелец, hash и TTL15min проверены до выдачи внутреннего источника. В историю не вмешивается смена активной настройки, но scope membership остаётся обязательной.
- SHA декларации владельца (`bindingRevision`) и SHA нормализованного receipt проверяются независимо Java/SQL. SQL проверяет также actor/request digest и composite raw-file FK; эти поля не входят в публичный DTO и не объявляются проверенными Java. Точная область workspaceId связана с receipt, не дублируется в SourceView.
- SourceView содержит только common metadata и `sourceTrust, expectedDomain, declaredOrigin, pageUrlSha256, rawFileSha256, rawFileBytes, formFactor, configuredViewport, lighthouseAudits, populationCoverageKnown, authorizesMetricPass`. Три ordered summaries без `items`, actor, preview internals, сырых URL и данных других источников. Не serialise wide legacy snapshot.
- `MISSING/UNAVAILABLE` => счётчики null; `MEASURED` => точный раздел reported = retained + omittedZero + omittedUnsupported + omittedLimit, включая измеренный пустой список. Пустота не означает «ошибок нет». Удерживаем ≤100 положительных original item occurrences на audit; один audit ≤500 reported.

## Условия результата, свидетельства

Все новые правила: `status=COMPLETED`, `complete=false`, `authorizesMetricPass=false`, только PARTIAL/NO_DATA. Нулевой вклад в numerator/quality/informative, без вывода о полном покрытии или PASS.

| ID | Положительное условие PARTIAL | Связь |
|---|---|---|
| M-13 | MEASURED JS_UNUSED и ≥1 retained positive occurrence | Все exact positive JS resource rows, оригинальный порядок |
| M-14 | MEASURED CSS_UNUSED и ≥1 retained positive occurrence | Все exact positive CSS resource rows |
| M-17 | MEASURED IMAGE_RESPONSIVE и ≥1 retained positive occurrence | Все exact positive responsive image rows |
| S-04 | Все три named diagnostics MEASURED, в том числе вычисленные пустые списки | Ровно три audit metadata links, не ресурсные строки |

Положительные причины: `RETAINED_UNUSED_JS_DIAGNOSTIC_CANDIDATE`, `RETAINED_UNUSED_CSS_DIAGNOSTIC_CANDIDATE`, `RETAINED_RESPONSIVE_IMAGE_SIZE_CANDIDATE`, `RETAINED_LIGHTHOUSE_DIAGNOSTIC_AVAILABILITY`. Предшествующие причины NO_DATA: отсутствие/STALE => `FRESH_COMPATIBLE_LIGHTHOUSE_REQUIRED` + `FRESH_COMPATIBLE_IMPORT`; требуемая диагностика не MEASURED => `LIGHTHOUSE_DIAGNOSTIC_UNAVAILABLE`; измеренный M без удержанной строки => `NO_RETAINED_LIGHTHOUSE_RESOURCE`. Для S-04 пустой вычисленный список допускается; unavailable хотя бы одной диагностики не допускается. Отдельно обязательные missing source labels:
- M-13: ACTUAL_TRANSFER_BYTES, INTERACTION_COVERAGE, TEMPLATE_BUDGET.
- M-14: ACTUAL_TRANSFER_BYTES, INTERACTION_COVERAGE, RENDER_BLOCKING_DIAGNOSTICS, TEMPLATE_BUDGET.
- M-17: ACTUAL_DISPLAYED_IMAGE_DIMENSIONS, ACTUAL_IMAGE_FORMAT, ACTUAL_NATURAL_IMAGE_DIMENSIONS, GALLERY_VIEWPORT_REVIEW, IMAGE_QUALITY_REVIEW.
- S-04: EXPECTED_TEMPLATE_DEVICE_INVENTORY, INDEPENDENT_TRANSFER_VALIDATION, UNCOVERED_TEMPLATE_DEVICE_MEASUREMENTS.

`LIGHTHOUSE_RESOURCE` evidence: kind, stable slot `(auditOrder-1)*500+originalOrdinal` и exact `lighthouseResource:{auditKind,ordinal,resourceUrlSha256,totalBytes,wastedBytes}`. В UI указывать внутренний ordinal отчёта, не slot. Отдельные повторные вхождения одного resource SHA остаются отдельными, нет суммирования или вычитания оценочных байтов. `LIGHTHOUSE_AUDIT`: ordinal1–3 канонически JS,CSS,IMAGE, exact `lighthouseAudit` metadata summary без items. S-04 отражает доступность именно трёх указанных диагностик одной reported страницы/profile, никак не численность дефектов или охват всех устройств/шаблонов; нет оценочного score. M-17 не выводит фактические natural/displayed размеры/формат или качество изображения. Никакая строка не доказывает текущую производительность, передачу байтов, реальную экономию, unused поведение, отсутствие дефекта, field CWV.

Persisted digest берётся только из выбранного exact SourceSnapshot по source/importId; evaluator ref имеет прежние четыре поля (source, importId, kind, ordinal). Новые типизированные projection поля mutually exclusive; у новых правил обычный список evidenceIds, no new group column/DTO, count равен distinct refs в точном порядке, omittedEvidenceCount=0 (source omission counters отдельно).

## Совместимость и storage

- V8 убирает новые rule IDs и Lighthouse source, затем effective V7 убирает joint IDs/source, effective V6 убирает собственные graph-witness IDs и выбирает прежний underlying V1–5. Реальные старые правила/свидетельства/поля `graphPolicies,witnessGroups,jointPolicies,jointWitnessGroups` и их порядок должны остаться. New source не удовлетворяет old missing source. Старые DTO, хеши, null-vs-omitted, классификация и replay неизменны; прежняя история не пересчитывается.
- V037 additive migration: 36 successful migrations through V037, V014 absent. No new table, no new policy/group columns; evidence.kind varchar24, scoped source-kind-ordinal constraints and independent plan/evidence/result/link guards. Runtime retains exact narrowly reviewed invoker function ACL, no new fixture-worker/credential/DDL/provider access, append-only FORCE RLS preserved. Exact migration owner/grant/startup reconciliation, not production execution.
- Foreign/missing/incompatible claimed import: SOURCE_IMPORT_UNAVAILABLE 409 without disclosing foreign data; malformed internal receipt/state fail closed INVALID_STORED_SOURCE 500. Existing plan body cap131072, strict JSON and unknown/trailing keys; same scoped member access. Current evidence list cap3500, older parser caps 3100/2900/2700 and existing rule-specific caps remain.

## Acceptance and release boundary

Require exact actual PostgreSQL migration/role/RLS tests, prior immutable rows/hash/replay, stale and age-boundary receipt, cross-tenant scope, original ordinal holes and repeat SHA, capped positive rows and computed empty/unavailable, exact typed projection and no private extras. SQL independently derives witnesses, validates linked kind/slot/digest, rejects forged count/row/mismatch and mixed old groups remain exact. Browser smoke `scripts/browser_smoke_s6j_lighthouse.py` with `ADOPS_LIGHTHOUSE_STORED_EVAL_UI_SMOKE=fixture` on local disposable numeric loopback uses synthetic fixture bytes via actual V036 owner upload + commit + V8 plan + launch + evidence read/F5; run only in test stack, never site/provider/OAuth. Earlier S3l and S6i actual smokes retained.

Actual public code-only CI (synthetic catalog only) can verify the byte-identical tested source and independently reviewed mirror adaptations, not private catalogue acceptance. Private project/catalog/history stay private; original catalogue validation separate. Do not equate public synthetic CI with private main CI or publish user data.

Candidate build capability v2 **74/184** (38 live +35 stored +1 GEO) only after all four distinct rule paths are proven in exact integrated CI. V036/importer alone and last verified code baseline retain **70/184**; legacy v1 remains **62/184**. The number describes available evaluation paths, never audit quality or coverage. No deployment.
