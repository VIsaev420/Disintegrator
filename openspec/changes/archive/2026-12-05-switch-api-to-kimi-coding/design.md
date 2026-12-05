# Design: switch-api-to-kimi-coding

## Context
Change `add-receipt-scanning` реализован и проверен unit-тестами, но живой прогон выявил: ключ API пользователя принадлежит сервису Kimi Coding и отвергается `api.moonshot.ai` (HTTP 401 на обоих endpoint'ах Moonshot). Калибровочный прогон 10 реальных чеков через `https://api.kimi.com/coding/v1/messages` показал: 10/10 распознаны, итоги арифметически консистентны; 2 чека дали пустой ответ при max_tokens=4096 (thinking-токены съели лимит), успех при 8192.

## Goals / Non-Goals
**Goals:** работающее распознавание с ключом Kimi Coding; сохранение тестируемости без сети (MockWebServer); контракт domain-слоя неизменным.
**Non-Goals:** поддержка обоих endpoint'ов одновременно; экран настроек с вводом ключа; выбор модели в UI; бэкенд-прокси.

## Decisions
1. **D01. Переход на Anthropic Messages у api.kimi.com.** Endpoint `https://api.kimi.com/coding/v1/messages`; запрос: `model`, `max_tokens`, `system` (промпт), `messages` с image-блоком base64; заголовки `Authorization: Bearer` и `anthropic-version: 2023-06-01`. Retrofit и kotlinx.serialization сохраняются — меняются только сериализуемые модели. Альтернатива (отдельный ключ Moonshot без правок кода) отклонена: пользователь выбрал использование имеющегося ключа.
2. **D02. max_tokens = 8192.** Модель генерирует thinking-токены перед ответом; при 4096 ответ обрезался до пустого content на 2 из 10 чеков. Пустой текст ответа маппится в ошибку распознавания (повтор возможен).
3. **D03. Ответ читается из content-блоков.** Anthropic-ответ: `content: [{type: "text", text: ...}]`; текст всех text-блоков конкатенируется и передаётся в существующий `ReceiptResponseParser` без изменений — golden-тесты парсера не трогаем.
4. **D04. Ключ через BuildConfig (MVP).** Gradle читает `kimi.api.key` из `local.properties` при сборке: `buildConfigField("String", "KIMI_API_KEY", "\"...\"")`, `buildFeatures.buildConfig = true`. Отсутствующий ключ даёт пустую строку — распознаватель маппит это в ошибку «ключ не настроен», а не падает. `LocalApiKeyProvider` (файл `filesDir/kimi_api_key`) сохраняется как fallback: BuildConfig имеет приоритет, файл — запасной путь для будущего экрана настроек.

## Risks / Trade-offs
- [Ключ вшивается в APK и извлекаем из него] → принято для MVP явно; `local.properties` в .gitignore; перед публикацией обязателен экран настроек или прокси (roadmap, этап 5)
- [API Kimi Coding — Anthropic-протокол без JSON Mode] → гарантия JSON только промптом; парсер уже умеет извлекать JSON из обрамления, риск покрыт golden-тестами и повторным запросом
- [Квота Kimi Coding] → калибровка на 10 чеках показала ~1–4k токенов на чек; объёмы малы
- [Пустой content при обрезке] → max_tokens 8192 + маппинг пустого текста в типизированную ошибку

## Migration Plan
Контракт domain (`ReceiptRecognizer`) не меняется; UI и use cases не затрагиваются. Меняются только data-слой (модели запроса/ответа, сервис, фабрика) и DI-сборка. После архивации обновляются `openspec/config.yaml` (context), `openspec/project.md`, `AGENTS.md`, `docs/architecture.md`, `docs/constraints.md` — факты о провайдере API.

## Open Questions
- Высокоскоростной вариант `kimi-for-coding-highspeed` — рассмотреть на этапе калибровки, если латентность (5–27 с на чек) окажется неприемлемой
