# Implementation Plan: Claude Opus 5.5 (High) + Opus Advisor Mode Rollout Across PR Review Workflows (`v1.2.0`)

**Branch**: `003-pr-review-advisor-mode` (`feat/003-pr-review-advisor-mode`) | **Date**: `2026-11-29` | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/003-pr-review-advisor-mode/spec.md`

## Summary

Roll out Claude Code Advisor Mode (`claude-opus-5-5` with `--effort high` + Opus advisor via `--advisor opus` and `settings: '{"advisorModel": "opus"}'`) plus prompt consultation guidance across all 8 repositories using `anthropics/claude-code-action@v1` in `.github/workflows/pr-review.yml`. Simultaneously backport `v1.1.0` headless CI hardening (`--permission-mode default`, `--disallowedTools "Agent,Task"`, synchronous foreground execution, fail-fast missing-verdict PR comment guard, and prompt execution constraints) to the 5 `v1.0.0` repositories (`kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, `biq-mcp`), upgrade `stock-manager-cli`'s 3-attempt read-only workflow from `claude-sonnet-5` to `claude-opus-5-5` + Opus advisor, keep `.github/workflows/claude.yml` untouched everywhere, and bump `gh-development-dashboard`'s canonical Architecture Registry to `v1.2.0` (`6/6 Up to Date`).

## Technical Context

**Language/Version**: Kotlin 2.2.10 (JVM 17, Android SDK 36), Python 3.11+, PowerShell 5.1/7, GitHub Actions YAML (`anthropics/claude-code-action@v1`)  
**Primary Dependencies**: Jetpack Compose / Room / Moshi (`gh-development-dashboard`), `anthropics/claude-code-action@v1`, `pytest`, `ruff`, `unittest`, Pester/PowerShell assertions  
**Storage**: Canonical JSON registry (`architecture-registry.json` & `app/src/main/assets/architecture-registry.json`) + Room local cache  
**Testing**: `./gradlew.bat testDebugUnitTest --no-daemon`, `Invoke-ScriptTests.ps1`, `pytest`, `unittest`, `ruff`  
**Target Platform**: GitHub Actions Linux (`ubuntu-latest`) and BasketIQ self-hosted runners (`[self-hosted, pick]`), plus Android JVM/Robolectric tests  
**Project Type**: Multi-repository DevSecOps workflow standardization + Android dashboard registry tracking  
**Constraints**: Preserve existing sibling working trees/branches using isolated temporary git worktrees rooted at fresh `origin/main`; never run `git add -A` in `gh-development-dashboard`; preserve BasketIQ runner/POSIX/Rule 09 invariants in `biq-mcp`; preserve read-only `--permission-mode dontAsk` tool boundary in `stock-manager-cli`; keep `claude.yml` untouched  
**Scale/Scope**: 8 repositories (`6` tracked in `gh-development-dashboard` registry + `BasketIQ/biq-mcp` + `AntaresAndBharani/stock-manager-cli`), 8 independent PRs targeting `main`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. MVVM & Unidirectional Data Flow (UDF)**: PASS — Only `ArchitectureModels.kt` defaults/registry constants and tests are updated; UDF (`Composable -> ViewModel -> Repository -> Room/Retrofit`) remains intact.
- **II. Offline-First Persistence & Versioned Architecture Registry**: PASS — `architecture-registry.json` and `app/src/main/assets/architecture-registry.json` stay byte-for-byte identical at `1.2.0`, matching `ArchitectureModels.kt`.
- **III. Test-First & Continuous Integration Parity (NON-NEGOTIABLE)**: PASS — All 8 repositories have automated workflow contract tests updated/added and verified locally alongside existing unit/lint suites before opening PRs.
- **IV. Cross-Repository Claude GitHub App & SDLC Governance**: PASS — Constitution amended to `v1.3.0` codifying standard `v1.2.0` (Opus 5.5 High + Opus Advisor + headless CI hardening).
- **V. Environment Isolation & Repository Hygiene**: PASS — Sibling repos use isolated temporary git worktrees under `%TEMP%`, `gh-development-dashboard` stages explicit paths only, and `CHANGELOG.md` is updated across all 7 repos that maintain it.

*Post-Design Re-Check*: All 5 constitution principles pass with zero violations.

## Project Structure

### Documentation (this feature)

```text
specs/003-pr-review-advisor-mode/
├── spec.md                                   # Feature specification
├── plan.md                                   # This file
├── research.md                               # Phase 0 research (advisor docs + claude-code-action@v1 internals)
├── data-model.md                             # Phase 1 registry v1.2.0 schema mapping
├── quickstart.md                             # Phase 1 cross-repo test & validation commands
├── contracts/
│   └── pr-review-advisor-contract.md         # Canonical v1.2.0 workflow & prompt contract
├── checklists/
│   ├── requirements.md                       # Spec quality checklist
│   └── workflow-advisor-compliance.md        # Requirements quality checklist
└── tasks.md                                  # Phase 2 dependency-ordered tasks
```

### Target Repositories & File Matrix

| Repository | Local Workspace / Worktree | Files Modified / Created | Branch |
|------------|----------------------------|--------------------------|--------|
| `AntaresAndBharani/gh-development-dashboard` | `C:\Users\rogal\workspaces\ws-setups\gh-development-dashboard` | `.specify/*`, `specs/003-*`, `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureModels.kt`, 4 test files, `README.md`, `CHANGELOG.md` | `feat/003-pr-review-advisor-mode` |
| `AntaresAndBharani/crosstrainingapp` | `%TEMP%\wt-advisor-crosstrainingapp` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `scripts/tests/ClaudeWorkflows.Static.Tests.ps1`, `CHANGELOG.md` | `feat/pr-review-advisor-mode` |
| `AntaresAndBharani/kerberito` | `%TEMP%\wt-advisor-kerberito` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `tests/test_claude_workflows.py`, `CHANGELOG.md` | `feat/pr-review-advisor-mode` |
| `AntaresAndBharani/darwin-trader` | `%TEMP%\wt-advisor-darwin-trader` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `strategy_engine/tests/test_pr_review_workflow.py`, `CHANGELOG.md` | `feat/pr-review-advisor-mode` |
| `Antares1980/retro-fighter` | `%TEMP%\wt-advisor-retro-fighter` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `tests/test_claude_workflows.py`, `CHANGELOG.md` | `feat/pr-review-advisor-mode` |
| `repo-examples/quant-trading-examples` | `%TEMP%\wt-advisor-quant-trading-examples` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `tests/test_claude_workflows.py`, `CHANGELOG.md` | `feat/pr-review-advisor-mode` |
| `BasketIQ/biq-mcp` | `%TEMP%\wt-advisor-biq-mcp` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `tests/test_workflows_and_exposure.py`, `CHANGELOG.md` | `feat/pr-review-advisor-mode` |
| `AntaresAndBharani/stock-manager-cli` | `%TEMP%\wt-advisor-stock-manager-cli` | `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, `tests/test_pr_review_workflow.py` (new) | `feat/pr-review-advisor-mode` |

## Complexity Tracking

No constitution violations; table intentionally omitted.
