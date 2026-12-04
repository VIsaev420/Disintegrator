# Tasks: switch-api-to-kimi-coding

Порядок соответствует TDD: внутри каждой задачи — сначала падающий тест, затем реализация.

## 1. Контракт запроса
- [x] TSK02-001 Тесты фабрики запроса: формат Anthropic Messages (model=kimi-for-coding, max_tokens=8192, system=промпт, image-блок base64) → реализация
- [x] TSK02-002 Тесты моделей ответа Anthropic (content-блоки, конкатенация text-блоков, пустой текст → ошибка) → реализация

## 2. Сервис и распознаватель
- [x] TSK02-003 Тесты KimiReceiptRecognizer на MockWebServer: endpoint /v1/messages, заголовки Bearer и anthropic-version, маппинг 4xx/5xx/таймаут/пустой content → реализация
- [x] TSK02-004 Обновление AppModule: baseUrl api.kimi.com/coding, модель kimi-for-coding

## 3. Подключение ключа
- [x] TSK02-005 Тест провайдера ключа: BuildConfig приоритетнее файла, отсутствие ключа → типизированная ошибка → реализация (BuildConfig-поле из local.properties, buildConfig=true)
- [x] TSK02-006 openspec validate switch-api-to-kimi-coding --strict, полный прогон ./gradlew test, обновление config.yaml/project.md/AGENTS.md/docs
- [ ] TSK02-007 Архивация change. Заблокировано: delta содержит MODIFIED requirements по receipt-recognition, а основная спека появится только при архивации add-receipt-scanning (TSK01-023). Порядок: архивировать change 01, затем change 02
