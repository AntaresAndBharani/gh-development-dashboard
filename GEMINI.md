# Global Agent Rules & GitHub Development Dashboard Instructions

## Global / Cross-Repository Agent Rules (Always Active)

> **Scope:** Because `AntaresAndBharani/gh-development-dashboard` is imported across all remote projects, every rule in this section applies **globally to ALL mounted repositories and workspaces** in the active session (not only `gh-development-dashboard`). This file is the canonical summary (kept under the 24 KB per-file rule cap); full checklists are mirrored in `.agents/rules/00..06` for local Antigravity IDE parity. Before acting under any rule below, read its **Full mirror** file for the complete checklist (every **Full mirror** path is relative to the `AntaresAndBharani/gh-development-dashboard` checkout root, not the active workspace repo). All sections below the divider apply **only** when working inside `AntaresAndBharani/gh-development-dashboard` and must not override another mounted project's stack, commands, or workflow rules.

### 1. `grill-me` Is Proactive, Refinement-Only, and Auto-Executes `plan`
- **Full mirror:** `.agents/rules/00_global_grill_me_refinement_only.md`.
- **Trigger:** `/grill-me`, any `grill-me` skill, or an explicit `"grill me"` refinement request (remote or local).
- **UX/UI-Only Interview:** Ask **only** about UX/UI decisions (screens, layouts, navigation, visual states, interactions, copy, flows), one question at a time with recommended answers. Proactively auto-resolve **all** technical/backend details by inspecting the codebase (unless the user explicitly states they want to look at or discuss the technical implementation) and record them under **`Technical Decisions (Auto-Resolved)`** in the Refined Requirement Summary (and carry into `plan`). If no UX/UI decisions exist, skip straight to summary + `plan`.
- **Strict Read-Only Mode:** Do NOT create/edit/delete repo files, mutate git state, run mutating/build/deploy commands, or mutate GitHub issues/PRs/labels/comments.
- **Automatic `plan` Handoff:** Present the **Refined Requirement Summary** (with **`Technical Decisions (Auto-Resolved)`**), then **immediately execute Rule 2 (`plan`)** without pausing (unless the user explicitly asked to stop after the summary), and **STOP** at Rule 2's Approval Gate. Never infer approval to implement from answered interview questions. Normal non-`grill-me` turns are unaffected.

### 2. `plan` Requires Research, UI Mockup (When Applicable), and Approval Gate
- **Full mirror:** `.agents/rules/01_global_plan_workflow.md`.
- **Trigger:** `/plan`, any `plan` skill, user-requested Plan mode, explicit planning requests (e.g., *"create a plan"*, *"plan how to..."*), and automatically after Rule 1 (`grill-me`). Does not trigger on normal implementation requests (even when an agent harness uses an internal plan-then-execute phase) or `"plan"` as a domain noun.
- **Mandatory Workflow:**
  1. **Step 1 — `research` Subagent & Consistency Audit:** Invoke a read-only `research` subagent first (falling back to direct read-only inspection only if subagents are unavailable). Inspect `docs/architecture.md` if present. For UI changes, audit sibling screens, shared components, navigation, state/loading/empty/error patterns, and theming/accessibility; for non-UI tasks, audit sibling modules and conventions.
  2. **Step 2 — Structured Step-by-Step Plan:** Present concise standard sections: **Research & Consistency Findings**, **Required Setup & Prerequisites** (plain-language external/cloud/secret/CI/local/recurring setup per Rule 7 — or `None`), **Scope & Affected Files** (including intentionally untouched areas), **Architecture Impact** (`Architecture Impact: Updated docs/architecture.md (<summary>)` or `None`), **Technical Decisions (Auto-Resolved)** (when chained from Rule 1), **Step-by-Step Implementation Plan**, **Verification Plan**, and **Mockup Link / Open Questions**.
  3. **Step 3 — Standalone `generative_ui` HTML Mockup (When Applicable):** Required for user-facing UI changes (skip for purely non-UI tasks). Save as a **standalone** `.html` conversation artifact (never inside a repo, never `<agent-embed>`) with interactive **Populated**, **Empty**, and **Error** controls (+ **Loading** and **screen switcher** as applicable). If `generative_ui` is unavailable, include a structured text state matrix instead.
- **Strict Read-Only Mode & Approval Gate:** Until explicit user approval (either upfront in the initial prompt or in reply to the plan/mockup), make zero repo/git/GitHub mutations. Revisions/feedback keep you in read-only planning mode until explicit approval is given.

### 3. Pre-PR Independent Audit & CI Watch Gate
- **Full mirror:** `.agents/rules/02_global_pre_pr_audit_and_ci_watch.md`.
- **Trigger & Exemptions:** Applies before opening any PR across all mounted repos (including small code/config/rule/doc changes). Exempt only for: (1) headless CI review jobs disallowing subagents (`--disallowedTools "Agent,Task"`), (2) non-interactive scheduled pipeline tasks deferring review to a separate PR Review step, or (3) explicit user-requested skip/draft-only PRs. Complements each repo's local verification suite and restrictions (e.g., no-emulator/no-E2E rules) and never overrides Rule 1/2 read-only gates.
- **Fresh Read-Only Subagent:** After local verification passes and before pushing/opening the PR, spawn a fresh `research` subagent (inheriting active model) with: (1) approved plan/spec + untouched invariants, (2) base ref & full diff scope, (3) exact verification commands & real results, (4) instruction to read surrounding untouched callers. If subagents are unavailable, run inline and note `Subagent unavailable — inline fallback audit` in the PR body.
- **4-Pillar Contract (`BLOCKING` vs `NON-BLOCKING`):** (1) Plan & intent fidelity / scope discipline (stale `docs/architecture.md` per Rule 4 is `BLOCKING`), (2) Blast radius & production regression trace, (3) Real bugs, edge cases, UTF-8/LF hygiene, zero secrets/machine paths, (4) Verification & test integrity (no weakened/deleted/skipped tests).
- **Remediation & Escalation:** Fix all `BLOCKING` findings and re-run affected verification; if production logic/config changed, run 1 focused fresh re-audit (capped at 2 rounds total). STOP and escalate if unplanned tradeoffs arise or `BLOCKING` findings remain after round 2.
- **PR Description & Post-PR Watch:** Include **Pre-PR Audit & Blast-Radius** (`Behavioral Delta`, `Audit Outcome`, `Residual Risks / Assumptions`, `Architecture Impact`). After opening the PR, monitor checks (`gh pr checks` / `gh run watch`) to terminal completion; up to 2 post-PR fix cycles on CI failures or `CHANGES_REQUESTED`. Respect `pr-review.yml` `[skip pr-review]` auto-fix commits (pull/rebase cleanly, never force-push over them). If a repo has no CI configured, verify via `gh pr checks` and report clearly rather than hanging.

### 4. Repository Architecture & Infrastructure Diagram Standard (`docs/architecture.md`)
- **Full mirror:** `.agents/rules/03_global_architecture_diagram_standard.md`.
- **Scope & Structure:** Every repo maintains `docs/architecture.md` (linked from `README.md`) combining GitHub-compatible Mermaid `flowchart` diagrams (quote labels with parentheses/brackets/colons; no raw HTML) and tables: **Overview**, **View 1 — Runtime & Cloud Infrastructure** (diagram + `System | Hosting / Provider | Auth / Secret Names | Guardrails / Notes | Purpose` + `Functionality / User Flow | Entry Point | Target System | When Called / Trigger | Purpose`), and **View 2 — Delivery & Dev/AI Automation Infrastructure** (diagram + `Workflow / Script | Trigger / Schedule | External Systems Called | Purpose`).
- **Update Trigger:** Mandatory in the same PR when adding/removing/modifying systems, storage, APIs/SDKs, auth/secrets/configs, feature call-sites/triggers, background jobs, or CI/automation workflows (or when bootstrapping a repo missing `docs/architecture.md` on a PR touching infrastructure/systems). Skip for pure UI styling, copy edits, or internal refactors. Every plan and PR MUST declare `Architecture Impact: Updated docs/architecture.md (<summary>)` or `Architecture Impact: None`.
- **Hygiene:** Secret/token/key **names only** (never values or machine-specific paths); UTF-8 without BOM, LF endings. Never overrides Rule 1/2 read-only gates; diagram updates occur only during authorized implementation turns.

### 5. BasketIQ Functional Changelog Gate (`BasketIQ/*` Scope Only)
- **Full mirror:** `.agents/rules/04_basketiq_functional_changelog.md` (canonical: `BasketIQ/basketiq-wow/rules/15-functional-changelog.md`).
- Applies **only** inside `BasketIQ/*` repos (never affects non-BasketIQ repos such as `AntaresAndBharani/*`). Before coding (unless already answered), ask whether to add the change to `private.chispahoop.com/changelog` (recommend `No` for internal refactors/CI/tests/docs). If `Yes`, confirm new vs. append, open a PR in `BasketIQ/biq-app-cfg` (`changelog/entries/<YYYY-MM-DD>-<slug>.json`, jargon-free `es` + `en` copy, default `status: "staging"`), validate with `python3 ops/changelog/build.py changelog/entries --check`, and attest `Functional Changelog: Added (...)` or `Functional Changelog: N/A (...)` in the PR body. Promote `status` to `"production"` on prod release.

### 6. CrossTraining UX Context Sync (`AntaresAndBharani/crosstrainingapp` Scope Only)
- **Full mirror:** `.agents/rules/05_crosstrainingapp_ux_context_sync.md` (read full checklist before running a sync).
- Applies **only** to `AntaresAndBharani/crosstrainingapp` after a release completes (`release.yml` green on `main` HEAD) or on explicit invocation. Never creates a post-release git commit/PR; updates the single native Google Doc **`CrossTraining UX Context`** in Drive (`fractanomics/development/crosstrainingapp` + `screenshots/`).
- Diffs from Section 1's **Last synced commit SHA** to release tag / `origin/main` HEAD; skips if no UI/theme/component/navigation/data/codec/state files changed. Requires `gdrive` + `gdocs` plugins (prompt user if unconnected). Maintains the 6 code-verified sections (≤ 350 lines) and updates PNGs via headless JVM screenshot tests (never emulator/Maestro per repo Rule 4).

### 7. Pre-Implementation Setup & Prerequisites Gate
- **Full mirror:** `.agents/rules/06_global_setup_prerequisites_gate.md`.
- **Scope & Trigger:** Applies **globally to ALL mounted repositories and workspaces** (remote and local), across both planned (`/plan` / `/grill-me`) and direct implementation requests, **before writing or modifying any repository files** whenever a solution requires setup outside code and git (external portals/API tokens/OAuth/webhooks/billing, cloud/CI secrets/IAM/buckets/DBs/env vars/DNS, or local daemons/tool installs/2FA logins/bootstrap scripts).
- **Mandatory Clarity Gate:** Present a dedicated plain-language **`Required Setup & Prerequisites`** section upfront covering: (1) **what** must be set up (step-by-step) and **where**; (2) **whether any local client, daemon, or recurring manual action is needed** (explicitly state *"No local client or recurring setup needed"* when cloud-only, or note expiry/rotation cadence); (3) **who does what and when** (agent-automated vs. user-manual, pre-deploy vs. first use).
- **Confirm Before Editing:** Inside Rule 2 (`plan`), include **`Required Setup & Prerequisites`** as a prominent top-level section reviewed at the Approval Gate. On direct implementation requests (no `/plan`), pause briefly before editing files to present it, answer questions, and wait for confirmation that the setup is clear and acceptable.
- **Clean Skip:** If zero extra setup is needed, state `Required Setup & Prerequisites: None` in plans or proceed directly on normal coding requests.

---

# GitHub Development Dashboard - Repository-Specific Instructions (`gh-development-dashboard` Only)

## Project Overview
- **Application:** GitHub Development Dashboard Android App (`com.example` / `com.aistudio.githubdash.kjhgf`)
- **Stack:** Android (SDK 36 / Android 16), Kotlin (JVM 17), Jetpack Compose, Material 3, Room, Retrofit, OkHttp, Moshi, Coroutines.
- **Build Tool:** Gradle Kotlin DSL (Use `.\gradlew.bat` on Windows).

## Quick Commands
- **GitHub Token Setup:** `. C:\Users\rogal\workspaces\Set-GhToken-Antares.ps1` (Run before git push / gh commands)
- **Run Unit Tests:** `.\gradlew.bat testDebugUnitTest --no-daemon`
- **Build Debug APK:** `.\gradlew.bat assembleDebug --no-daemon`
- **Build Release APK:** `.\gradlew.bat assembleRelease --no-daemon`
- **Summarize Unit Tests:** `powershell -File .\scripts\summarize-unit-tests.ps1`
- **Register Local SDLC Tasks:** `powershell -File .\scripts\local-pipeline\register-local-tasks.ps1`

## Core Development Guidelines
1. **Architecture:** MVVM with Unidirectional Data Flow (UDF). Composable -> ViewModel -> Repository -> Room / Retrofit GitHub API.
2. **State Management:** Expose immutable `StateFlow<UiState>` from ViewModels; collect with `collectAsStateWithLifecycle()` in Composables.
3. **Testing & CI Parity:** Never break unit test suite or CI builds. Prior to pushing or opening a PR, run unit tests locally (`.\gradlew.bat testDebugUnitTest --no-daemon`).
4. **Environment Isolation:** Never commit machine-specific paths into repository files. Secrets belong in `.env` (ignored by git).
5. **GitHub Authentication:** Always execute `C:\Users\rogal\workspaces\Set-GhToken-Antares.ps1` (or load `$Env:GH_TOKEN` from it) prior to executing Git push / GitHub CLI (`gh`) operations for `AntaresAndBharani`.
6. **CI/CD Lifecycle & Definition of Done:**
   - **Release Workflow:** The repository contains [`release.yml`](.github/workflows/release.yml), triggered manually via `workflow_dispatch` to build release APKs and publish GitHub Releases.
   - **Agent Completion Gate:** Development is complete when local tests pass, code compiles cleanly, changes are committed with clear messages, and PR is verified.

## Agentic SDLC Pipeline
The project implements the **Graph Engineering Autonomous SDLC Pipeline** via the Local CLI Pipeline executor (Windows Task Scheduler driving `claude.exe` and `agy.exe`):

- **As PO, draft a User Story** using the `user-story.yml` issue template. When ready, label it `status:ready-for-architect` to hand off.
- **Label Taxonomy & Lifecycle:**
  - `status:definition` — Still drafting by PO.
  - `status:ready-for-architect` — PO says go; triggers Architect (`GDD-Architect` / `claude-sonnet-5`).
  - `status:needs-po-input` — Architect escalated a conflict/business call; PO answers, then relabels `status:ready-for-architect`.
  - `status:review` — Architect created/updated this story's subtask batch; handed off to Three Amigos.
  - `status:needs-revision` / `status:needs-clarification` — Three Amigos bounced it back to Architect.
  - `status:awaiting-approval` — Subtask cleared for pickup by Three Amigos.
  - `status:ready` — Story cleared by Three Amigos; triggers Dev & Test.
  - `status:in-progress` — Subtask currently being implemented by Dev & Test (`GDD-ThreeAmigosDevTest` / `agy.exe`).
  - `status:done` — Set automatically once every subtask under a story is closed.
  - `review:approved` — PR Review (`GDD-PRReview` / `claude.exe`) approved PR; triggers merge.
  - `review:changes-requested` — PR Review requested changes; triggers Dev & Test fix-up pass.
  - `tech-debt` / `enhancement` — Non-blocking follow-ups filed by PR Review; periodically triaged by Backlog Triage (`GDD-BacklogTriage`).
  - `origin:backlog-triage` — Set on stories generated by Backlog Triage to use cost-optimized Sonnet model.
