---

description: "Task list for Claude Opus 5.5 (High) + Opus Advisor Mode rollout across all 8 PR review repositories (v1.2.0)"
---

# Tasks: Claude Opus 5.5 (High) + Opus Advisor Mode Rollout (`v1.2.0`)

**Input**: Design documents from `/specs/003-pr-review-advisor-mode/`
**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/pr-review-advisor-contract.md`

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (independent files/repositories, no dependencies on incomplete tasks)
- **[Story]**: Maps task to user story (`US1`..`US4`)

---

## Phase 1: Setup & Governance (Completed Prerequisites)

- [X] T001 Update governance constitution to v1.3.0 (Standard v1.2.0 Opus 5.5 High + Opus Advisor) in `.specify/memory/constitution.md`
- [X] T002 Create feature branch `feat/003-pr-review-advisor-mode` and specification artifacts in `specs/003-pr-review-advisor-mode/`

---

## Phase 2: User Story 1 - `gh-development-dashboard` Workflow & Architecture Registry `v1.2.0` (Priority: P1) 🎯 MVP

**Goal**: Upgrade `gh-development-dashboard` PR review workflow and prompt to `v1.2.0` (Opus 5.5 High + Opus Advisor) and bump the canonical Architecture Registry and dashboard tests to `1.2.0` (`6/6 Up to Date`).

**Independent Test**: `.\gradlew.bat testDebugUnitTest --no-daemon` and `.\gradlew.bat assembleDebug --no-daemon` pass 100% with byte-for-byte registry parity.

- [X] T003 [P] [US1] Upgrade `.github/workflows/pr-review.yml` in `gh-development-dashboard` to add `settings: '{"advisorModel": "opus"}'`, `--advisor opus` right after `--model claude-opus-5-5 --effort high`, and advisor prompt instructions while leaving `.github/workflows/claude.yml` untouched
- [X] T004 [P] [US1] Update `.github/workflows/prompts/pr-review.md` in `gh-development-dashboard` with `+ Opus Advisor` role title and `## Advisor Mode Guidance (Opus Advisor)`
- [X] T005 [P] [US1] Update `architecture-registry.json` and copy byte-for-byte to `app/src/main/assets/architecture-registry.json` in `gh-development-dashboard` (`standardVersion: "1.2.0"`, `lastUpdated: "2026-11-29"`, all 6 entries at `1.2.0`, preserving `AntaresAndBharani/retro-fighter` `repoId`)
- [X] T006 [US1] Sync `ArchitecturePracticeSpec`, `DEFAULT_PRACTICE`, and `LIVE_REPOSITORIES` to `1.2.0` (`2026-11-29`) in `app/src/main/java/com/example/domain/ArchitectureModels.kt`
- [X] T007 [P] [US1] Update `README.md` (`standardVersion: "1.2.0"` + Opus Advisor summary) and add `## [Unreleased]` entry in `CHANGELOG.md` in `gh-development-dashboard`
- [X] T008 [P] [US1] Update `app/src/test/java/com/example/domain/ArchitectureComplianceTest.kt` for `v1.2.0` registry (`6/6 Up to Date`), explicit `OUTDATED` coverage, and `--advisor opus` / `advisorModel` / `Advisor Mode Guidance` contract checks
- [X] T009 [P] [US1] Update `app/src/test/java/com/example/repository/ProjectRepositoryTest.kt` for `1.2.0` compliance and custom `OUTDATED` registry test coverage
- [X] T010 [P] [US1] Update `app/src/test/java/com/example/ui/DashboardViewModelTest.kt` for `1.2.0` (`6/6` `UP_TO_DATE`) compliance state and auto-seeding assertions
- [X] T011 [P] [US1] Update `app/src/test/java/com/example/ui/ArchitectureComplianceUiTest.kt` for `v1.2.0` chip and `6/6 Up to Date` ratio assertions
- [X] T012 [US1] Run `.\gradlew.bat testDebugUnitTest --no-daemon` and `.\gradlew.bat assembleDebug --no-daemon` in `gh-development-dashboard` to verify 100% green build & tests

---

## Phase 3: User Story 2 - Sibling Tracked Repositories Upgraded to `v1.2.0` (Priority: P1)

**Goal**: Upgrade `crosstrainingapp`, `kerberito`, `darwin-trader`, `retro-fighter`, and `quant-trading-examples` in isolated temporary git worktrees off fresh `origin/main` to `v1.2.0` (Opus 5.5 High + Opus Advisor + `v1.1.0` headless hardening backport for the 4 `v1.0.0` repos).

**Independent Test**: Run each repository's native test/lint suite (`Invoke-ScriptTests.ps1`, `pytest`, `unittest`, `ruff`) inside its worktree.

### `AntaresAndBharani/crosstrainingapp` (Worktree `%TEMP%\wt-advisor-crosstrainingapp`)
- [X] T013 [US2] Fetch `origin` and create worktree `%TEMP%\wt-advisor-crosstrainingapp` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T014 [P] [US2] Update `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` in `crosstrainingapp` worktree for Opus 5.5 High + Opus Advisor Mode (`v1.2.0`)
- [X] T015 [US2] Update `scripts/tests/ClaudeWorkflows.Static.Tests.ps1` and `CHANGELOG.md` in `crosstrainingapp` worktree and verify with `powershell -NoProfile -ExecutionPolicy Bypass -File ./scripts/tests/Invoke-ScriptTests.ps1`

### `AntaresAndBharani/kerberito` (Worktree `%TEMP%\wt-advisor-kerberito`)
- [X] T016 [US2] Fetch `origin` and create worktree `%TEMP%\wt-advisor-kerberito` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T017 [P] [US2] Update `.github/workflows/pr-review.yml` (Opus Advisor + `v1.1.0` headless hardening + PR failure comment) and `.github/workflows/prompts/pr-review.md` (`## Advisor Mode Guidance (Opus Advisor)` + `## Headless CI Execution Constraints`) in `kerberito` worktree
- [X] T018 [US2] Update `tests/test_claude_workflows.py` and `CHANGELOG.md` in `kerberito` worktree and verify with `pytest -v`

### `AntaresAndBharani/darwin-trader` (Worktree `%TEMP%\wt-advisor-darwin-trader`)
- [X] T019 [US2] Fetch `origin` and create worktree `%TEMP%\wt-advisor-darwin-trader` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T020 [P] [US2] Update `.github/workflows/pr-review.yml` (Opus Advisor + `v1.1.0` headless hardening + missing `Fail when review produced no verdict` step) and `.github/workflows/prompts/pr-review.md` (`## Advisor Mode Guidance (Opus Advisor)` + `## Headless CI Execution Constraints`) in `darwin-trader` worktree
- [X] T021 [US2] Update `strategy_engine/tests/test_pr_review_workflow.py` (`guarded_step_names` + `test_v120_advisor_mode_and_headless_ci_hardening`) and `CHANGELOG.md` in `darwin-trader` worktree and verify with `python -m pytest`

### `Antares1980/retro-fighter` (Worktree `%TEMP%\wt-advisor-retro-fighter`)
- [X] T022 [US2] Fetch `origin` and create worktree `%TEMP%\wt-advisor-retro-fighter` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T023 [P] [US2] Update `.github/workflows/pr-review.yml` (Opus Advisor + `v1.1.0` headless hardening + PR failure comment) and `.github/workflows/prompts/pr-review.md` (`## Advisor Mode Guidance (Opus Advisor)` + `## Headless CI Execution Constraints`) in `retro-fighter` worktree
- [X] T024 [US2] Update `tests/test_claude_workflows.py` (exact `claude_args` + advisor/headless assertions) and `CHANGELOG.md` in `retro-fighter` worktree and verify with `python -m unittest discover -s tests`

### `repo-examples/quant-trading-examples` (Worktree `%TEMP%\wt-advisor-quant-trading-examples`)
- [X] T025 [US2] Fetch `origin` and create worktree `%TEMP%\wt-advisor-quant-trading-examples` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T026 [P] [US2] Update `.github/workflows/pr-review.yml` (Opus Advisor + `v1.1.0` headless hardening + PR failure comment) and `.github/workflows/prompts/pr-review.md` (`## Advisor Mode Guidance (Opus Advisor)` + `## Headless CI Execution Constraints`) in `quant-trading-examples` worktree
- [X] T027 [US2] Update `tests/test_claude_workflows.py` and `CHANGELOG.md` in `quant-trading-examples` worktree and verify with `.venv` `ruff check src tests` and `pytest -v`

---

## Phase 4: User Story 3 - `BasketIQ/biq-mcp` Upgraded to `v1.2.0` (Priority: P1)

**Goal**: Upgrade `BasketIQ/biq-mcp` in an isolated worktree off freshly fetched `origin/main` while preserving `[self-hosted, pick]`, `pick-runner`, POSIX shell compatibility, and Rule 09 `WORK_TMP` temp-file isolation.

**Independent Test**: `ruff check src tests scripts` and `pytest -q -m "not live_llm"` pass 100% in the `biq-mcp` worktree.

- [X] T028 [US3] Run `git fetch origin` in `biq-mcp` and create clean worktree `%TEMP%\wt-advisor-biq-mcp` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T029 [P] [US3] Update `.github/workflows/pr-review.yml` (preserving BasketIQ runner, POSIX shell, and `WORK_TMP` invariants) and `.github/workflows/prompts/pr-review.md` in `biq-mcp` worktree
- [X] T030 [US3] Update `tests/test_workflows_and_exposure.py` and `CHANGELOG.md` in `biq-mcp` worktree and verify with `.venv` `ruff check src tests scripts` and `pytest -q -m "not live_llm"`

---

## Phase 5: User Story 4 - `AntaresAndBharani/stock-manager-cli` Upgraded to Opus 5.5 High + Opus Advisor (Priority: P1)

**Goal**: Upgrade all 3 overload-retry steps in `stock-manager-cli`'s `.github/workflows/pr-review.yml` from `claude-sonnet-5` to `claude-opus-5-5` (high) + Opus advisor + `--disallowedTools "Agent,Task"` while keeping `--permission-mode dontAsk`, `"Read" "Grep" "Glob" "Write"` (no `Bash`/`Edit`), and `review_output.json`, plus adding automated workflow contract tests.

**Independent Test**: `ruff check .` and `pytest` pass 100% in the `stock-manager-cli` worktree.

- [X] T031 [US4] Fetch `origin` and create worktree `%TEMP%\wt-advisor-stock-manager-cli` on branch `feat/pr-review-advisor-mode` from `origin/main`
- [X] T032 [P] [US4] Update `.github/workflows/pr-review.yml` (all 3 retry attempts + header comment) and `.github/workflows/prompts/pr-review.md` (`## Advisor Mode Guidance (Opus Advisor)` + `## Headless CI Execution Constraints`) in `stock-manager-cli` worktree
- [X] T033 [US4] Create `tests/test_pr_review_workflow.py` in `stock-manager-cli` worktree and verify with `.venv` `ruff check .` and `pytest`

---

## Phase 6: Convergence, Polish, GitHub PRs & Remote CI Verification

- [X] T034 Validate YAML syntax (`yaml.safe_load`) of all 8 modified `.github/workflows/pr-review.yml` files and verify `.github/workflows/claude.yml` is unmodified across all repos
- [X] T035 Run `speckit-converge` assessment across `spec.md`, `plan.md`, `tasks.md`, `.specify/memory/constitution.md`, and all 8 repositories
- [X] T036 Load the local GitHub token setup script (`$Env:GH_TOKEN`), commit, push `feat/pr-review-advisor-mode`, open PRs against `main`, and remove temporary worktrees for all 7 sibling repos (`crosstrainingapp`, `kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, `biq-mcp`, `stock-manager-cli`)
- [X] T037 Explicitly stage modified/new files (without `git add -A`), commit, push `feat/003-pr-review-advisor-mode`, and open PR against `main` for `gh-development-dashboard`
- [ ] T038 Monitor remote GitHub Actions checks across all 8 PRs and confirm CI + live PR review status

---

## Dependencies & Execution Order

- **Phase 1 (Setup/Governance)**: Completed prerequisite.
- **Phases 2–5 (US1–US4)**: Independent across repositories; all 8 repositories can proceed cleanly once Phase 1 is complete. Within each repository, update `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` before or alongside its contract tests, then run the repo verification command.
- **Phase 6 (Convergence & PRs)**: Depends on Phases 2–5 completing 100% green locally.
