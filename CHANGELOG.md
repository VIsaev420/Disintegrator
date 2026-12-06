# Changelog

Формат: [SemVer](https://semver.org/lang/ru/). Секции по тегам релизов.

## [0.1.0] — 2026-12-07

Первый релиз: распознавание кассовых чеков и рукописных списков покупок через Kimi в редактируемые списки с историей.

### Добавлено
- Распознавание фото чека из галереи через LLM: обязательный экран правки, сохранение в локальную БД, история списков с удалением (add-receipt-scanning)
- Сетевой слой на Kimi Coding API (Anthropic Messages, модель kimi-for-coding), таймауты 120 с (switch-api-to-kimi-coding, fix-http-timeouts)
- Распознавание рукописных/печатных списков: переключатель «Чек»/«Рукописный список», отдельный промпт (add-handwritten-list-recognition)
- Название списка из магазина и даты чека, ручная правка названия (store-based-list-naming)

### Качество
- 123 unit/compose-теста, TDD; OpenSpec-управление изменениями (proposal/design/tasks/traceability)
