# Proposal: switch-api-to-kimi-coding

## Why
Распознавание не работает: имеющийся ключ API принадлежит сервису Kimi Coding (endpoint `https://api.kimi.com/coding`, протокол Anthropic Messages), а приложение обращается к `https://api.moonshot.ai` (OpenAI-совместимый протокол) — API отвечает 401 Invalid Authentication. Проверено прямым прогоном чеков: ключ валиден только на api.kimi.com. Дополнительно обнаружен дефект подключения ключа: `LocalApiKeyProvider` читает файл `filesDir/kimi_api_key`, который никто не создаёт, поэтому даже валидный ключ не попадает в приложение.

## What Changes
- **Сетевой слой переводится на endpoint Kimi Coding**: `https://api.kimi.com/coding/v1/messages`, протокол Anthropic Messages (system-параметр, image-блок с base64, заголовок Authorization: Bearer), модель `kimi-for-coding`
- **max_tokens поднимается до 8192**: модель расходует thinking-токены; при лимите 4096 ответ обрезается до пустого content — наблюдено на 2 из 10 тестовых чеков
- **Ответ API меняет форму**: текст приходит в массиве content-блоков; пустой текст трактуется как ошибка распознавания
- **Ключ API подключается через BuildConfig**: Gradle читает `kimi.api.key` из `local.properties` при сборке и записывает в `BuildConfig.KIMI_API_KEY` (локальная конфигурация разработчика для MVP, как зафиксировано в constraints)

## Capabilities

### Modified Capabilities
- `receipt-recognition`: меняется внешний контракт запроса и ответа LLM API; поведение для пользователя (состояния, ошибки, экран редактирования) не меняется

## Impact
- Заменяются модели запроса/ответа в `KimiApiService` и `KimiRequestFactory`; `ReceiptResponseParser` (строка → позиции) не затрагивается
- `AppModule`: baseUrl, модель, провайдер ключа
- `app/build.gradle.kts`: генерация BuildConfig-поля из `local.properties`; `buildFeatures.buildConfig = true`
- Отклонение от правила «ключ не вшивать в приложение» принимается осознанно для MVP: ключ локальный, `local.properties` в .gitignore; перед публикацией — экран настроек или бэкенд-прокси
