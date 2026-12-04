# AGENTS.md

Guidelines for agents working in this repository.

## Project overview

`desintegrator` — an Android app that turns a photo of a receipt into an editable digital shopping list. Recognition is done by an external vision LLM — the Kimi Coding API (Anthropic Messages protocol, base URL `https://api.kimi.com/coding/v1`, model `kimi-for-coding`). Future direction: recognizing handwritten and printed paper lists.

**Current state:** the repository is at skeleton stage. `app/src` contains only the Android Studio template code (`MainActivity`, Compose theme, sample tests). The architecture, domain models, and layers are locked down in the documentation and in the active OpenSpec change `add-receipt-scanning`, but are not implemented yet.

Key context sources:

- `openspec/config.yaml` — development rules (TDD, layers, language policy), **the single source of truth**; do not duplicate them here, edit them there
- `openspec/project.md` — tech stack and locked product decisions
- `docs/architecture.md` — layers (domain / data / presentation), components, data flow
- `docs/constraints.md` — technical, product, and process constraints
- `docs/tdd-plan.md` — testing strategy and Definition of Done
- `docs/user-flow.md`, `docs/roadmap.md` — scenarios and milestones
- `openspec/changes/add-receipt-scanning/` — active change: proposal, design, specs, tasks

## Tech stack

- Language: Kotlin 2.2.10, JVM target 11, toolchain JDK 25 (foojay-resolver)
- Build: Gradle (Kotlin DSL), AGP 9.5.1, compileSdk/targetSdk 37, minSdk 24
- UI: Jetpack Compose (BOM 2026.02.01, Material 3), navigation — Navigation Compose
- Architecture: Clean Architecture (domain / data / presentation) + MVVM
- DI: Hilt; storage: Room (SQLite); network: Retrofit + OkHttp + kotlinx.serialization
- Images: system Photo Picker, JPEG compression before upload
- Tests: JUnit, kotlinx-coroutines-test, Turbine, Robolectric and Compose UI Test where needed

Note: Hilt, Room, Retrofit and other dependencies are **planned but not added yet** — `gradle/libs.versions.toml` currently contains only the template's Compose/JUnit/Espresso entries. Do not change dependency versions in `gradle/libs.versions.toml` without a stated reason.

## Build and test

```bash
./gradlew assembleDebug   # build
./gradlew test            # unit tests
./gradlew lint            # static analysis
```

Tests must be green before a task is considered done. There is no CI or deployment process in the repository — artifacts are built locally.

## Code structure

- Single module `:app`, root package `com.example.desintegrator`
- New code is organized into `domain` / `data` / `presentation` layers per `docs/architecture.md`; dependencies point inward: presentation → domain ← data
- Domain is pure Kotlin with no Android dependencies; external systems (LLM API, DB, files) exist for it only as interfaces (ports): `ReceiptRecognizer`, `ListRepository`
- The most fragile component is `ReceiptResponseParser` (LLM response string → list of items); it is covered by golden tests first, with fixtures in `src/test/resources/golden/`

## Development rules

Full rules are in `openspec/config.yaml`. In brief:

- **TDD:** failing test first → minimal implementation → refactor. Code without a preceding failing test is not accepted
- External dependencies (LLM, DB, files) live only behind domain-layer interfaces; faked in tests
- **Language policy:** configuration and agent-facing instructions in English; code and identifiers in English; OpenSpec artifacts and user-facing texts in Russian
- One commit cycle = one completed task from tasks.md with green tests
- Test naming convention: use TDD approach

## Testing

Layered pyramid (details in `docs/tdd-plan.md`):

1. Domain — plain JUnit unit tests, maximum coverage
2. LLM response parser — golden tests on frozen responses, priority #1
3. Network — unit tests + MockWebServer (request shape, 4xx/5xx/timeout mapping)
4. Storage — Room with in-memory DB (CRUD, cascade delete)
5. ViewModel — coroutines-test + Turbine (state transitions)
6. UI — targeted Compose tests, only critical paths

The LLM is **never called** in automated tests (non-determinism): parser behavior is pinned by golden files; model quality is evaluated manually on photos from `test-receipts/`. Not tested automatically: LLM quality itself, the system Photo Picker, Hilt/Room codegen.

## Security

- **The Kimi API key must never be committed or embedded in the app** (it can be extracted from the APK). MVP: local developer configuration; before release — a secure vault or backend proxy
- `local.properties` is in `.gitignore` — do not read or commit files containing secrets
- For local development (MVP), the Kimi API key is injected from `local.properties` (`kimi.api.key`) into `BuildConfig.KIMI_API_KEY` at build time; the app-private `files/kimi_api_key` remains a fallback source. The key must never be committed; before any release it must move to user-entered settings or a backend proxy
- Receipt photos are sent to a third-party API and may contain personal data — the user must be warned

## Working with OpenSpec

- New features and behavior changes go through an OpenSpec change only (`openspec-propose` → apply → archive); specs are not edited outside the workflow
- Small bugfixes and chores without behavior changes may be done directly, without a proposal
- Validate a change with `openspec validate <id> --strict` before implementation and before archiving
- OpenSpec artifacts (proposal, specs, design, tasks) are written in Russian
- Before archiving, check that all tasks in tasks.md are checked off

## Boundaries

- Never commit or push without an explicit request from the user
- Commit style: a brief list explaining the rationale behind the changes made

Example:
```text
add-receipt-scanning
- added project skeleton
- added domain layer
- added tests
```

## Subagents

- Delegate non-overlapping work (different files/modules, independent investigations) to subagents in parallel instead of doing it sequentially in the main context
- Give each subagent a self-contained brief: the goal, known file paths, the concrete question. Do not delegate tasks built on unverified assumptions
- A subagent's result is only visible to the main agent — summarize the outcome for the user yourself

## Token economy

- Don't read whole files without need: use Grep/Glob first, then Read the relevant line range
- Don't re-read a file after a successful Edit/Write
- Don't redo searches a subagent already performed
- Keep prompts and replies concise; progress notes between tool calls — 1–2 sentences
- Don't run full builds without need; compile or test only the affected module/tests
- Limit command output (`head`, `--max-count`, narrow paths) instead of dumping whole logs
- Don't duplicate context from docs in replies; reference the file instead
- In AGENTS.md and docs, write only what is not obvious from the code itself
