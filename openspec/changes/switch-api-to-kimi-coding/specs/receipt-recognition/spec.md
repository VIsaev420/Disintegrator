# Spec Delta: receipt-recognition

## MODIFIED Requirements

### Requirement: Запрос распознавания к LLM
Система SHALL отправлять изображение в LLM API Kimi Coding (endpoint `https://api.kimi.com/coding/v1/messages`, протокол Anthropic Messages) с промптом извлечения позиций чека и требовать ответ в формате JSON с заданной схемой полей (магазин, дата, позиции: название/цена/количество, итоговая сумма).

#### Scenario: SPC02-001 — Формат запроса Anthropic Messages
- **WHEN** система отправляет изображение в LLM API
- **THEN** запрос соответствует протоколу Anthropic Messages: `model` = kimi-for-coding, `max_tokens` >= 8192, `system` содержит промпт извлечения, `messages` содержит image-блок с base64 JPEG
- **AND** передаётся заголовок `Authorization: Bearer <ключ>` и `anthropic-version`

#### Scenario: SPC02-002 — Чтение ответа из content-блоков
- **WHEN** LLM возвращает ответ в формате Anthropic Messages (массив content-блоков)
- **THEN** система конкатенирует текст всех text-блоков и передаёт его в парсер ответа
- **AND** дальнейшая обработка совпадает со сценарием SPC01-004

#### Scenario: SPC02-003 — Пустой текст ответа
- **WHEN** ответ LLM не содержит текста (обрезка лимитом токенов или пустой content)
- **THEN** система трактует это как ошибку распознавания
- **AND** сохраняет выбранное фото, позволяя повторить попытку

## ADDED Requirements

### Requirement: Локальная конфигурация ключа API
Система SHALL получать ключ API из BuildConfig (заполняется из `local.properties` при сборке), используя файл в приватном хранилище приложения как запасной источник.

#### Scenario: SPC02-004 — Ключ доступен при сборке
- **WHEN** в `local.properties` задан `kimi.api.key`
- **THEN** приложение получает ключ через `BuildConfig.KIMI_API_KEY` без ручной настройки на устройстве
- **AND** при отсутствии ключа распознавание завершается понятной ошибкой, а не падением
