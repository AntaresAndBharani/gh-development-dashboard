# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed
- Updated Global Rule 1 (`grill-me`) and Global Rule 2 (`plan`) in `GEMINI.md` and their local parity mirrors (`.agents/rules/00_global_grill_me_refinement_only.md`, `.agents/rules/01_global_plan_workflow.md`): `grill-me` now asks **strictly UX/UI questions** (proactively auto-resolving technical and non-UI backend details unless the user explicitly asks to inspect technical implementation), records auto-resolved choices under **`Technical Decisions (Auto-Resolved)`**, and **automatically chains into read-only Rule 2 (`plan`)** immediately upon completion while keeping the Rule 2 Approval Gate intact before any repository modifications.
- Hooked `docs/architecture.md` inspection and `Architecture Impact` attestation into Global Rule 2 (`GEMINI.md` and `.agents/rules/01_global_plan_workflow.md`), `docs/architecture.md` freshness validation into Global Rule 3 (`GEMINI.md` and `.agents/rules/02_global_pre_pr_audit_and_ci_watch.md`), `.github/workflows/prompts/pr-review.md`, `.antigravity/tasks/{dev-test-implement,dev-test-fixup}.md`, `.claude/tasks/pr-review.md`, and `README.md`.
- Scoped repository-specific Android/Gradle/SDLC sections in `GEMINI.md` explicitly to `AntaresAndBharani/gh-development-dashboard` beneath a new top-level **Global / Cross-Repository Agent Rules (Always Active)** section (and normalized `GEMINI.md` to UTF-8 without BOM), preventing cross-repo rule bleed when `gh-development-dashboard` is imported alongside sibling projects in remote mode.
- Upgraded the canonical **Claude Code Review** target standard to `v1.3.0` (`architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureModels.kt`, `README.md`, and `.specify/memory/constitution.md` `v1.4.0`) adopting floating latest **Claude Sonnet (High) + Opus Advisor Mode** (`--model sonnet --effort high --advisor opus`, `settings: '{"advisorModel": "opus"}'` in both `claude.yml` and `pr-review.yml`). `AntaresAndBharani/x-account-skills` is synced at `1.3.0` while the 6 existing tracked repositories remain at `1.2.0` (`1/7 Up to Date`, `6 Outdated`) until migrated.
- Fixed cross-screen UI & state consistency across `ArchitectureComplianceSection.kt`, `ArchitectureModels.kt`, `DashboardScreen.kt`, `DashboardViewModel.kt`, and `AnalyticsScreen.kt`: WCAG-accessible high-contrast amber foreground (`#9A5200`), state-aware header icon/subtitle/progress bar, `0%` empty-registry progress calculation, 360dp header truncation, unified `formatComplianceVersionMeta` display across all compliance cards, Hero card loading guard (`Syncing…`), `SortOption.SUBTASKS_DESC` menu item, case-insensitive duplicate project guard, `ScopeBar` reset on project removal, and `AnalyticsScreen` error banner & empty-window caption.
- Upgraded the canonical **Claude Code Review** workflow standard to `v1.2.0` (`architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureModels.kt`, `README.md`, and `.specify/memory/constitution.md` `v1.3.0`), enabling **Claude Opus 5.5 High + Opus Advisor Mode** (`--advisor opus`, `settings: '{"advisorModel": "opus"}'`, and explicit advisor consultation guidance in `.github/workflows/prompts/pr-review.md`).
- Upgraded `gh-development-dashboard`'s `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` to `v1.2.0` alongside all 6 canonical tracked repositories (`crosstrainingapp`, `retro-fighter`, `darwin-trader`, `gh-development-dashboard`, `kerberito`, `quant-trading-examples`) at `1.2.0` (`6/6 Up to Date`).
- Upgraded the canonical **Claude Code Review** workflow standard to `v1.1.0` (`architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureModels.kt`, `README.md`, and `.specify/memory/constitution.md` `v1.2.0`), adding headless CI hardening (`--permission-mode default`, `--disallowedTools "Agent,Task"`, synchronous-only foreground execution, and a fail-fast missing-verdict PR comment guard).
- Hardened `gh-development-dashboard`'s `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` to `v1.1.0`, marking `AntaresAndBharani/crosstrainingapp` and `AntaresAndBharani/gh-development-dashboard` as `UP_TO_DATE` (`1.1.0`) while leaving `retro-fighter`, `darwin-trader`, `kerberito`, and `repo-examples/quant-trading-examples` at `1.0.0` (`OUTDATED`) until their workflows are upgraded.
- Expanded `architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, and `ArchitectureRegistry.LIVE_REPOSITORIES` to track 6 live repositories (`AntaresAndBharani/crosstrainingapp`, `AntaresAndBharani/retro-fighter`, `AntaresAndBharani/darwin-trader`, `AntaresAndBharani/gh-development-dashboard`, `AntaresAndBharani/kerberito`, and `repo-examples/quant-trading-examples`) at Claude Code Review standard `v1.0.0`.
- Updated `ProjectRepository.seedLiveProjectsIfEmpty()` to idempotently insert any missing canonical repositories into Room storage when upgrading existing installations.
- Amended `.specify/memory/constitution.md` to `v1.1.0`, extending Principle IV (Cross-Repository Claude GitHub App & SDLC Governance) to all live tracked repositories across `AntaresAndBharani` and `repo-examples`.
- Replaced legacy label-triggered `.github/workflows/merge.yml` with the standardized `AntaresAndBharani` Claude Code Review & Auto-Fix workflow (`.github/workflows/pr-review.yml`) and interactive `@claude` workflow (`.github/workflows/claude.yml`).
- Made `StageTransition.issueId` a required constructor parameter without default value in `AnalyticsModels.kt` to prevent silent cross-issue transition collisions.

### Added
- **`AntaresAndBharani/crosstrainingapp`-Scoped UX Context Sync Rule**:
  - Added cross-repository Section 6 in `GEMINI.md` (applies **only** inside `AntaresAndBharani/crosstrainingapp`; no behavioral change for other repositories) defining a post-release-only sync of verified UX tokens, components, navigation routes, data/codec contracts, and screen screenshots to Google Drive (`fractanomics/development/crosstrainingapp`, native Google Doc `CrossTraining UX Context` + `screenshots/` subfolder) with zero post-release git churn, headless JVM Compose screenshot parity across local and remote environments, and interim pending-status handling until the JVM screenshot harness PR lands in `crosstrainingapp`.
  - Added local Antigravity IDE parity mirror at `.agents/rules/05_crosstrainingapp_ux_context_sync.md` (`trigger: always_on`).
- **`BasketIQ/*`-Scoped Functional Changelog Gate Rule**:
  - Added cross-repository Section 5 in `GEMINI.md` (applies **only** inside `BasketIQ/*` repositories; no behavioral change for `AntaresAndBharani/*` or other non-BasketIQ repositories) requiring a pre-implementation Functional Changelog Yes/No prompt, bilingual (`es`/`en`) user-facing entries in `BasketIQ/biq-app-cfg` (`changelog/entries/<YYYY-MM-DD>-<slug>.json`), a `Functional Changelog: Added (...)` / `Functional Changelog: N/A (...)` PR attestation, and `staging` → `production` status promotion. Upstream canonical source: `BasketIQ/basketiq-wow/rules/15-functional-changelog.md`.
  - Added local Antigravity IDE parity mirror at `.agents/rules/04_basketiq_functional_changelog.md` (`trigger: always_on`).
- **Fractanomics Backend & Frontend (`AntaresAndBharani/fractanomics-back`, `AntaresAndBharani/fractanomics-front`) Onboarding (`v1.3.0`)**:
  - Registered `AntaresAndBharani/fractanomics-back` and `AntaresAndBharani/fractanomics-front` as the 8th and 9th tracked repositories in `architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureRegistry.LIVE_REPOSITORIES`, `docs/architecture.md`, `README.md`, and unit/Robolectric UI tests (`3/9 Up to Date`, `6 Outdated`, `33%`).
  - Synchronized `ArchitecturePracticeSpec.lastUpdated` default to `2026-12-20` (matching `DEFAULT_PRACTICE` and the registry JSON) and updated the Live Managed Repositories list in `.specify/memory/constitution.md`.
- **Always-Active Global Repository Architecture & Infrastructure Diagram Standard (`docs/architecture.md`)**:
  - Added canonical cross-repository Rule 4 in `GEMINI.md` (and local Antigravity IDE parity mirror `.agents/rules/03_global_architecture_diagram_standard.md`, `trigger: always_on`) defining the standard two-view `docs/architecture.md` format (View 1: Runtime & Cloud Infrastructure Mermaid + System Inventory + Functionality → System Call Matrix; View 2: Delivery & Dev/AI Automation Mermaid + Automation & Pipeline Matrix), trigger-based update policy with explicit `Architecture Impact` attestations, and secret-name hygiene.
  - Added baseline `docs/architecture.md` for `AntaresAndBharani/gh-development-dashboard`, linked it from `README.md`, and added contract coverage in `ArchitectureComplianceTest.kt`.
- **Always-Active Global Pre-PR Independent Audit & CI Watch Rule**:
  - Added canonical cross-repository Rule 3 in `GEMINI.md` (auto-loaded in remote mode across all projects importing `gh-development-dashboard`) enforcing a fresh read-only `research` subagent 4-pillar pre-PR audit (plan fidelity, untouched-caller production blast radius, real bugs/edge cases/hygiene, and verification integrity), bounded remediation/escalation, a PR **Pre-PR Audit & Blast-Radius** summary block, and post-PR CI + automated PR Review monitoring.
  - Added local Antigravity IDE parity mirror at `.agents/rules/02_global_pre_pr_audit_and_ci_watch.md` (`trigger: always_on`).
- **Always-Active Global `plan` Workflow & Approval Gate Rule**:
  - Added canonical cross-repository Rule 2 in `GEMINI.md` (auto-loaded in remote mode across all projects importing `gh-development-dashboard`) enforcing a `research` subagent consistency audit, structured step-by-step plan, standalone `generative_ui` interactive HTML mockup (Populated, Empty, Error, plus Loading and screen switcher when applicable) for UI changes, and a strict read-only approval gate for `/plan`, `plan` skills, user-requested Plan mode, and explicit planning requests.
  - Added local Antigravity IDE parity mirror at `.agents/rules/01_global_plan_workflow.md` (`trigger: always_on`).
- **Always-Active Global `grill-me` Refinement-Only Rule**:
  - Added canonical cross-repository rule in `GEMINI.md` (auto-loaded in remote mode across all projects importing `gh-development-dashboard`) enforcing strict read-only refinement and an explicit handoff gate for `/grill-me`, `grill-me` skills, and explicit `"grill me"` requests (the stop-after-summary handoff gate was later superseded by the automatic read-only `plan` handoff — see `### Changed`).
  - Added local Antigravity IDE parity mirror at `.agents/rules/00_global_grill_me_refinement_only.md` (`trigger: always_on`).
- **X Account Skills (`AntaresAndBharani/x-account-skills`) Onboarding (`v1.3.0`)**:
  - Registered `AntaresAndBharani/x-account-skills` as the 7th tracked repository in `architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureRegistry.LIVE_REPOSITORIES`, and unit/Robolectric UI tests.
- **Quant Trading Examples (`repo-examples/quant-trading-examples`) Workflow Onboarding**:
  - Added `.github/workflows/ci.yml`, `.github/workflows/claude.yml`, `.github/workflows/pr-review.yml`, `.github/workflows/prompts/pr-review.md`, and `tests/test_claude_workflows.py` in `repo-examples/quant-trading-examples` tailored to `quantlab`, and registered it in `gh-development-dashboard`.
- **Architecture & Way of Working Compliance Tracking (`v1.0.0`)**:
  - Canonical versioned `architecture-registry.json` (mirrored to `app/src/main/assets/architecture-registry.json`) tracking the 6 live repositories (`crosstrainingapp`, `retro-fighter`, `darwin-trader`, `gh-development-dashboard`, `kerberito`, `quant-trading-examples`) and their Claude Code Review standard version (`1.0.0`).
  - Pure domain models and evaluator (`ArchitectureModels.kt`, `ArchitectureRegistry`) combining live GitHub Contents API workflow checks (`.github/workflows/claude.yml`, `.github/workflows/pr-review.yml`) with registry version comparison (`UP_TO_DATE`, `OUTDATED`, `NOT_IMPLEMENTED`, plus offline fallback).
  - Expandable `ArchitectureComplianceSection` summary card and per-project `ProjectComplianceBadge` / `ProjectComplianceDetailsCard` on `DashboardScreen.kt`, with automatic seeding of the live repositories on launch.
  - Standardized GitHub Actions `CI` workflow (`.github/workflows/ci.yml`), `Claude Code` workflow (`.github/workflows/claude.yml`), `PR Review` workflow (`.github/workflows/pr-review.yml`), and review prompt (`.github/workflows/prompts/pr-review.md`).
- Story Evolution Chart and Stage Dwell-Time Cards UI with Material 3 Scope Bar and time-window filtering (`AnalyticsScreen.kt`).
- `AnalyticsUiState` and `DashboardViewModel` wiring for `3D`, `14D`, `30D` time windows and Global vs per-project filtering.
- Dwell-time calculation domain logic (`calculateStageDwellTimes`, `calculateDwellTimeSummary`) for the 9-phase SDLC pipeline in `AnalyticsModels.kt`.
- Room DB caching for stage transition timeline events via `StatusTransitionEntity`, `StatusTransitionDao`, and `ProjectRepository.fetchAndCacheIssueTransitions`.
- GitHub issue events endpoint and `IssueEventDto` data model in `GitHubService` and `Models.kt` for stage transition tracking.
- Graph Engineering autonomous SDLC node infrastructure (Architect, Three Amigos, Dev & Test, PR Review, Backlog Triage).
- Local CLI Pipeline execution scripts in `scripts/local-pipeline/` with Windows Task Scheduler integration (`GDD-*`).
- SMART GitHub issue templates for `user-story` and `subtask` under `.github/ISSUE_TEMPLATE/`.
- Antigravity agent personas and task prompts under `.antigravity/` and `.claude/tasks/`.
- Unit test summarizer script `scripts/summarize-unit-tests.ps1`.
- Project instructions and guidelines in `GEMINI.md`.

## [1.0.0] - 2026-08-27

### Added
- GitHub Actions manual release workflow `.github/workflows/release.yml` with APK building and release publishing.
- Gradle wrapper binaries (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`).
- Initial Android Jetpack Compose GitHub Development Dashboard application.
