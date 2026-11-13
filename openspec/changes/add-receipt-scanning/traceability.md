# Трассировка: add-receipt-scanning

## Design → spec

| ID | Сценарии |
|---|---|
| D01 | SPC01-004, SPC01-008, SPC01-009 |
| D02 | SPC01-004, SPC01-006, SPC01-007 |
| D03 | Прямого сценария нет |
| D04 | Прямого сценария нет |
| D05 | SPC01-014, SPC01-016, SPC01-017, SPC01-018, SPC01-019 |
| D06 | SPC01-001, SPC01-002 |
| D07 | SPC01-010 |

## Task → design/spec

| Задача | Design | Сценарии |
|---|---|---|
| TSK01-001 | D03, D04, D05 | — |
| TSK01-002 | — | — |
| TSK01-003 | D03 | SPC01-004, SPC01-007, SPC01-011, SPC01-014, SPC01-015 |
| TSK01-004 | D01, D03, D05 | SPC01-004, SPC01-006, SPC01-008, SPC01-009, SPC01-010, SPC01-014, SPC01-016, SPC01-018 |
| TSK01-005 | D02 | SPC01-004, SPC01-006, SPC01-007 |
| TSK01-006 | D02 | SPC01-004, SPC01-006, SPC01-007 |
| TSK01-007 | D02 | SPC01-004, SPC01-006, SPC01-007 |
| TSK01-008 | D01, D02, D03 | SPC01-004, SPC01-006, SPC01-008, SPC01-009 |
| TSK01-009 | D01, D02, D07 | SPC01-003, SPC01-004, SPC01-010 |
| TSK01-010 | D01, D02, D03 | SPC01-004, SPC01-008, SPC01-009, SPC01-010 |
| TSK01-011 | D01 | SPC01-003 |
| TSK01-012 | D01, D03 | SPC01-006, SPC01-008, SPC01-009, SPC01-010 |
| TSK01-013 | D03, D05 | SPC01-014, SPC01-015, SPC01-016, SPC01-017, SPC01-018, SPC01-019 |
| TSK01-014 | D03, D05 | SPC01-014, SPC01-015, SPC01-016, SPC01-017, SPC01-018, SPC01-019 |
| TSK01-015 | D03, D06 | SPC01-001, SPC01-002 |
| TSK01-016 | D03 | SPC01-005, SPC01-006, SPC01-008, SPC01-009, SPC01-010 |
| TSK01-017 | D03 | SPC01-011, SPC01-012, SPC01-013, SPC01-015 |
| TSK01-018 | D03, D05 | SPC01-014, SPC01-015, SPC01-016 |
| TSK01-019 | D03, D05 | SPC01-016, SPC01-017 |
| TSK01-020 | D03, D05 | SPC01-016, SPC01-018, SPC01-019 |
| TSK01-021 | D01, D02 | SPC01-003, SPC01-004, SPC01-006, SPC01-007 |
| TSK01-022 | D01–D07 | Все сценарии |
| TSK01-023 | — | — |

## Тесты

ID будущего теста назначается только при создании его метода.

| Test | Метод | Task | Spec |
|---|---|---|---|
| TST01-001 | `uses single quantity by default` | TSK01-003 | SPC01-007 |
| TST01-002 | `allows missing price` | TSK01-003 | SPC01-007 |
| TST01-003 | `creates item with supplied values` | TSK01-003 | SPC01-004 |
| TST01-004 | `rejects zero quantity` | TSK01-003 | SPC01-011 |
| TST01-005 | `rejects negative quantity` | TSK01-003 | SPC01-011 |
| TST01-006 | `rejects negative price` | TSK01-003 | SPC01-011 |
| TST01-007 | `creates list with supplied values` | TSK01-003 | SPC01-014 |
| TST01-008 | `allows empty items before save validation` | TSK01-003 | SPC01-015 |
| TST01-009 | `recognizer port supports success and typed failure` | TSK01-004 | SPC01-004, SPC01-008 |
| TST01-010 | `recognizer errors represent supported failure categories` | TSK01-004 | SPC01-006, SPC01-008, SPC01-009, SPC01-010 |
| TST01-011 | `repository port is replaceable by an in-memory fake` | TSK01-004 | SPC01-014, SPC01-016, SPC01-018 |
| TST01-012 | `parses valid receipt json` | TSK01-005 | SPC01-004 |
| TST01-013 | `extracts json from surrounding text` | TSK01-005 | SPC01-004 |
| TST01-014 | `extracts json from markdown fence` | TSK01-005 | SPC01-004 |
| TST01-015 | `keeps items with missing names and prices` | TSK01-005 | SPC01-007 |
| TST01-016 | `rejects malformed json` | TSK01-005 | SPC01-006 |
| TST01-017 | `rejects valid json with wrong schema` | TSK01-005 | SPC01-006 |
| TST01-018 | `accepts empty items list` | TSK01-005 | SPC01-004 |
| TST01-019 | `normalizes numeric and formatted string prices` | TSK01-007 | SPC01-004 |
| TST01-020 | `uses single quantity when it is missing or null` | TSK01-007 | SPC01-007 |
| TST01-021 | `trims item names` | TSK01-007 | SPC01-007 |
| TST01-022 | `returns recognized items on success` | TSK01-008 | SPC01-004 |
| TST01-023 | `returns network failure from recognizer` | TSK01-008 | SPC01-008 |
| TST01-024 | `returns invalid response failure from recognizer` | TSK01-008 | SPC01-006 |
| TST01-025 | `extracts json when surrounding text contains braces` | TSK01-005 | SPC01-004 |
| TST01-026 | `rejects response without store` | TSK01-005 | SPC01-006 |
| TST01-027 | `rejects response without date` | TSK01-005 | SPC01-006 |
| TST01-028 | `rejects response without total` | TSK01-005 | SPC01-006 |
| TST01-029 | `builds json mode vision request with receipt schema` | TSK01-009 | SPC01-003, SPC01-004 |
| TST01-030 | `recognizes receipt through retrofit service` | TSK01-010 | SPC01-004 |
| TST01-031 | `compresses large image below target size and resolution` | TSK01-011 | SPC01-003 |
| TST01-032 | `returns base64 encoded jpeg` | TSK01-011 | SPC01-003 |
| TST01-033 | `maps unavailable connection to no network` | TSK01-012 | SPC01-008 |
| TST01-034 | `maps read timeout to timeout failure` | TSK01-012 | SPC01-009 |
| TST01-035 | `maps client and server http errors to api failure` | TSK01-012 | SPC01-009 |
| TST01-036 | `maps malformed success response to invalid response` | TSK01-012 | SPC01-006 |
| TST01-037 | `rejects blank api key before network request` | TSK01-012 | SPC01-010 |
| TST01-038 | `calculates power of two sample size before decoding` | TSK01-011 | SPC01-003 |
| TST01-039 | `skips network request when device is offline` | TSK01-012 | SPC01-008 |
| TST01-040 | `inserts and reads list with ordered items` | TSK01-013 | SPC01-014 |
| TST01-041 | `returns lists newest first` | TSK01-013 | SPC01-016 |
| TST01-042 | `deleting list cascades to its items` | TSK01-013 | SPC01-018 |
| TST01-043 | `saves and reads domain list with exact values` | TSK01-014 | SPC01-014 |
| TST01-044 | `returns history newest first or empty` | TSK01-014 | SPC01-016, SPC01-017 |
| TST01-045 | `deletes saved list from history` | TSK01-014 | SPC01-018 |
| TST01-046 | `updates list and replaces its items` | TSK01-014 | SPC01-011, SPC01-014 |
| TST01-047 | `rejects empty list without writing to database` | TSK01-014 | SPC01-015 |
| TST01-048 | `rolls back parent list when item insertion fails` | TSK01-014 | SPC01-014 |
| TST01-049 | `rolls back list update when item replacement fails` | TSK01-014 | SPC01-011, SPC01-014 |
| TST01-050 | `rejects empty update without changing saved list` | TSK01-014 | SPC01-015 |
| TST01-051 | `selected photo is available for preview and enables recognition` | TSK01-015 | SPC01-001 |
| TST01-052 | `cancelling photo picker keeps initial state without error` | TSK01-015 | SPC01-002 |
| TST01-053 | `shows selected photo preview and enabled recognition action` | TSK01-015 | SPC01-001 |
| TST01-054 | `loading blocks duplicate recognition requests` | TSK01-016 | SPC01-005 |
| TST01-055 | `successful recognition emits items for review` | TSK01-016 | SPC01-004 |
| TST01-056 | `failed recognition keeps photo and retry reads it again` | TSK01-016 | SPC01-006 |
| TST01-057 | `shows network error and retries on user action` | TSK01-016 | SPC01-008 |
| TST01-058 | `shows loading and disables recognition action` | TSK01-016 | SPC01-005 |
| TST01-059 | `editing immediately updates name price and quantity` | TSK01-017 | SPC01-011 |
| TST01-060 | `deleting removes item without confirmation` | TSK01-017 | SPC01-012 |
| TST01-061 | `adding appends an empty editable item` | TSK01-017 | SPC01-013 |
| TST01-062 | `edits item fields on screen` | TSK01-017 | SPC01-011 |
| TST01-063 | `adds a new editable row on screen` | TSK01-017 | SPC01-013 |
| TST01-064 | `deletes item from screen` | TSK01-017 | SPC01-012 |
| TST01-065 | `saves nonempty list and returns generated id` | TSK01-018 | SPC01-014 |
| TST01-066 | `rejects empty list without writing to repository` | TSK01-018 | SPC01-015 |
| TST01-067 | `saves edited list and emits navigation to history` | TSK01-018 | SPC01-014 |
| TST01-068 | `empty list shows error and is not saved` | TSK01-018 | SPC01-015 |
| TST01-069 | `invalid edited quantity shows error and is not saved` | TSK01-018 | SPC01-011 |
| TST01-070 | `empty list save shows explanation on screen` | TSK01-018 | SPC01-015 |
| TST01-071 | `missing local key file returns blank key` | TSK01-016 | SPC01-010 |
| TST01-072 | `loads trimmed key from private local file` | TSK01-016 | SPC01-010 |
| TST01-073 | `image read failure resets loading and keeps selected photo` | TSK01-016 | — |
| TST01-074 | `save failure keeps edits and allows retry` | TSK01-018 | SPC01-014 |
| TST01-075 | `repeated initialization does not overwrite user edits` | TSK01-017 | SPC01-011 |
| TST01-076 | `recognized items survive saved state round trip` | TSK01-017 | SPC01-004 |
| TST01-077 | `large preview uses power of two downsample` | TSK01-015 | SPC01-003 |
| TST01-078 | `refresh loads saved lists into state` | TSK01-019 | SPC01-016 |
| TST01-079 | `refresh exposes empty history` | TSK01-019 | SPC01-017 |
| TST01-080 | `saved lists show title and date and open on click` | TSK01-019 | SPC01-016 |
| TST01-081 | `empty history invites recognition and starts new list` | TSK01-019 | SPC01-017 |
| TST01-082 | `load shows selected saved list` | TSK01-020 | SPC01-016 |
| TST01-083 | `confirmed deletion removes list and emits navigation event` | TSK01-020 | SPC01-018 |
| TST01-084 | `cancelling deletion keeps list unchanged` | TSK01-020 | SPC01-019 |
| TST01-085 | `screen shows saved list items` | TSK01-020 | SPC01-016 |
| TST01-086 | `confirmation button requests deletion` | TSK01-020 | SPC01-018 |
| TST01-087 | `cancel button dismisses confirmation without deleting` | TSK01-020 | SPC01-019 |
| TST01-088 | `deletion event is delivered to collector attached after completion` | TSK01-020 | SPC01-018 |
| TST01-089 | `delete button opens confirmation and confirm requests deletion` | TSK01-020 | SPC01-018 |
