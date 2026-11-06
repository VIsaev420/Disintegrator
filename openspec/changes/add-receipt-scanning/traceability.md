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
