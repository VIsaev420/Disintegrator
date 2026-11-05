# AGENTS.md

Guidelines for agents working in this repository.

## Project

`desintegrator` — an Android app that turns a photo of a receipt into an editable digital shopping list. Recognition is done by an external vision LLM (Kimi API).

- Full context, stack, and locked decisions: `openspec/config.yaml` and `openspec/project.md`
- Architecture details: `docs/architecture.md`, `docs/constraints.md`, `docs/tdd-plan.md`

## Build and test

```bash
./gradlew assembleDebug   # build
./gradlew test            # unit tests
./gradlew lint            # static analysis
```

Tests must be green before a task is considered done.

## Development rules

Follow the rules in `openspec/config.yaml` — they are the single source of truth for:

- TDD workflow (failing test → minimal implementation → refactor)
- External dependencies (LLM, DB, files) only behind domain-layer interfaces, faked in tests
- Language policy: code and identifiers in English; user-facing texts and documentation in Russian
- OpenSpec artifact rules (proposals, specs, designs, tasks are written in Russian)

Do not duplicate those rules here; update `openspec/config.yaml` instead.

## Boundaries

- Never commit or push unless the user explicitly asks
- Do not change dependency versions in `gradle/libs.versions.toml` without a stated reason
- <!-- TODO(user): where the Kimi API key lives and which files must never be read or committed (e.g. local.properties?) -->

## Code conventions

- Package root: `com.example.desintegrator`; new code is split by layer (`domain` / `data` / `presentation`) per `docs/architecture.md`
- <!-- TODO(user): test naming convention (e.g. `should ... when ...`?) -->
- <!-- TODO(user): any other conventions worth enforcing -->

## Working with OpenSpec

- New features and behavior changes go through an OpenSpec change (`openspec-propose` → apply → archive); do not edit specs outside the workflow
- Small bugfixes and chores that don't change behavior may be done directly, without a change proposal
- <!-- TODO(user): confirm where the line between "small fix" and "needs a change" lies -->

## Commit style

- <!-- TODO(user): commit message format (conventional commits? language?) -->

## Subagents

- Delegate non-overlapping work (different files/modules, independent investigations) to subagents in parallel instead of doing it sequentially in the main context
- Give each subagent a self-contained brief: the goal, known file paths, the concrete question. Do not delegate tasks built on unverified assumptions
- A subagent's result is only visible to the main agent — summarize the outcome for the user yourself

## Token economy

- Don't read whole files without need: use Grep/Glob to locate the spot, then Read the relevant line range
- Don't re-read a file after a successful Edit/Write
- Don't redo searches a subagent already performed
- Keep prompts and replies concise; progress notes between tool calls should be 1–2 sentences
- In AGENTS.md and docs, write only what is not obvious from the code itself
