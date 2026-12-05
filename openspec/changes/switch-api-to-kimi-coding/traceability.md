# Трассировка: switch-api-to-kimi-coding

## Design → spec

| ID | Сценарии |
|---|---|
| D01 | SPC02-001 |
| D02 | SPC02-003 |
| D03 | SPC02-002 |
| D04 | SPC02-004 |

## Task → design/spec

| Задача | Design | Сценарии |
|---|---|---|
| TSK02-001 | D01 | SPC02-001 |
| TSK02-002 | D03 | SPC02-002 |
| TSK02-003 | D01, D02 | SPC02-001, SPC02-003 |
| TSK02-004 | D01 | SPC02-001 |
| TSK02-005 | D04 | SPC02-004 |
| TSK02-006 | — | — |
| TSK02-007 | — | — |

## Task → tests

| Test | Метод | Task | Spec |
|---|---|---|---|
| TST01-029 | KimiRequestFactoryTest.builds anthropic messages vision request with receipt schema | TSK02-001 | SPC02-001 |
| TST02-001 | KimiResponseModelsTest.decodes anthropic response with text content blocks | TSK02-002 | SPC02-002 |
| TST02-002 | KimiResponseModelsTest.tolerates content blocks without text | TSK02-002 | SPC02-003 |
| TST02-003 | KimiResponseModelsTest.decodes empty content array | TSK02-002 | SPC02-003 |
| TST01-030 | KimiReceiptRecognizerTest.recognizes receipt through retrofit service | TSK02-003 | SPC01-004, SPC02-001 |
| TST02-004 | KimiReceiptRecognizerTest.concatenates text of multiple content blocks before parsing | TSK02-003 | SPC02-002 |
| TST02-005 | KimiReceiptRecognizerTest.maps empty content array to invalid response | TSK02-003 | SPC02-003 |
| TST02-006 | KimiReceiptRecognizerTest.maps empty text block to invalid response | TSK02-003 | SPC02-003 |
| TST02-007 | ApiKeySourceTest.prefers build config key over file key | TSK02-005 | SPC02-004 |
| TST02-008 | ApiKeySourceTest.falls back to file key when build config is blank | TSK02-005 | SPC02-004 |
| TST02-009 | ApiKeySourceTest.returns blank when neither source has a key | TSK02-005 | SPC02-004 |
| TST02-010 | HttpClientFactoryTest.configures timeouts for long llm requests | TSK02-003 | SPC01-009 |
