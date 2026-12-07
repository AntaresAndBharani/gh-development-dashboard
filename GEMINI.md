# Global Agent Rules & GitHub Development Dashboard Instructions

## Global / Cross-Repository Agent Rules (Always Active)

> **Scope:** Because `AntaresAndBharani/gh-development-dashboard` is imported across all remote projects, every rule in this section applies **globally to ALL mounted repositories and workspaces** in the active session (not only `gh-development-dashboard`). This section is the canonical home for shared cross-project remote rules (mirrored in `.agents/rules/` for local Antigravity IDE parity). All sections below the divider apply **only** when working inside `AntaresAndBharani/gh-development-dashboard` and must not override another mounted project's stack, commands, or workflow rules.

### 1. `grill-me` Is Refinement-Only (No Unsolicited Development)
- **Trigger:** Applies whenever the user invokes `/grill-me`, any `grill-me` skill, or an explicit natural-language `"grill me"` refinement request (in either remote or local mode).
- **Strict Read-Only Mode:** During and at the conclusion of a `grill-me` session, operate strictly read-only. You may explore codebases, git history, documentation, and GitHub issues/PRs read-only, ask clarifying questions one at a time with recommended answers, and synthesize findings. You MUST NOT create, edit, or delete any repository files (including code, configs, specs, or docs), mutate git state (branches, commits, pushes), run mutating/build/deploy commands, or create/modify GitHub issues, PRs, labels, or comments.
- **Completion & Handoff Gate:** Always complete the full refinement interview and present a structured **Refined Requirement Summary** (directly in chat, or as a read-only conversation artifact if extensive), then **STOP**. Do NOT begin development or implementation unless:
  1. The user explicitly and unambiguously instructed upfront in the initial prompt to proceed into implementation after refinement completes, **or**
  2. The user replies after reviewing the summary with an explicit go-ahead (e.g., *"Proceed to implement"*, *"Go ahead and create the files/PR"*).
- **No Implied Approval:** Never infer permission to start developing merely because the user answered the final interview question or confirmed the requirements.
- **Non-`grill-me` Turns Unaffected:** Normal implementation requests that do not invoke `grill-me` follow standard project workflows.

### 2. `plan` Requires Research, UI Mockup (When Applicable), and Approval Gate
- **Trigger:** Applies whenever the user invokes `/plan`, any `plan` skill, user-requested Plan mode, or an explicit natural-language planning request (e.g., *"create a plan"*, *"plan how to..."*) in either remote or local mode. Does not trigger on normal implementation requests (even when an agent harness uses an internal plan-then-execute phase) or when `"plan"` appears only as a domain noun (e.g., *"workout plan"*, *"training plan"*).
- **Mandatory Planning Workflow:**
  1. **Step 1 — `research` Subagent & Consistency Audit:** Always invoke a `research` subagent first on every plan to inspect existing functionality before proposing changes, falling back to direct read-only inspection only if subagents are unavailable in the runtime (and running any needed read-only GitHub/network lookups from the main agent since `research` runs offline). For UI changes, audit all affected and sibling screens, shared components, navigation flows, state/loading/empty/error patterns, and theming/accessibility to ensure consistent functionality across screens. For non-UI repositories or tasks (CLIs, APIs, scripts, workflows, rules, skills), audit sibling modules, entrypoints, and repository conventions for equivalent consistency.
  2. **Step 2 — Structured Step-by-Step Plan:** Present the step-by-step plan directly in chat (or as a read-only conversation artifact if extensive) with concise standard sections: **Research & Consistency Findings**, **Scope & Affected Files** (including intentionally untouched areas), **Step-by-Step Implementation Plan**, **Verification Plan**, and **Mockup Link / Open Questions** (when applicable).
  3. **Step 3 — Standalone `generative_ui` HTML Mockup (When Applicable):** Required whenever the plan adds or meaningfully changes user-facing UI (screens, components, layouts, charts, dialogs/sheets, or visual states); skip for purely non-UI tasks (domain/data/DB, CLI/scripts, CI workflows, docs, rules) unless the user explicitly requests a visual. Deliver as a **standalone** `.html` conversation artifact via the `generative_ui` skill (saved only in the conversation artifact directory — never inside any repository, and not embedded inline via `<agent-embed>`) with interactive state controls covering at minimum **Populated**, **Empty**, and **Error** states — plus **Loading** when async data/sync applies, and a **screen switcher** when multiple screens change. If `generative_ui` is unavailable in the runtime (e.g., headless/text-only CLI), explicitly note the limitation and include a structured text state matrix (**Populated**, **Empty**, **Error**, and **Loading** when applicable) in the plan instead.
- **Strict Read-Only Mode (Until Approved):** While researching, drafting, or revising a plan (prior to explicit user approval), operate strictly read-only with respect to all repositories and external state. You may explore codebases, git history, documentation, and GitHub issues/PRs read-only, invoke a read-only `research` subagent, and create read-only conversation artifacts in the conversation artifact directory (the standalone `generative_ui` HTML mockup and an optional plan markdown artifact). You MUST NOT create, edit, or delete any repository files (including code, configs, specs, or docs), mutate git state (branches, commits, pushes), run mutating/build/deploy commands, or create/modify GitHub issues, PRs, labels, or comments.
- **Completion & Approval Gate:** Always complete Steps 1–3 and present the plan (and standalone HTML mockup when UI applies), then **STOP** and wait for approval before modifying any repository files. Do NOT begin development or implementation unless:
  1. The user explicitly and unambiguously instructed upfront in the initial prompt to plan and proceed directly into implementation without waiting, **or**
  2. The user replies after reviewing the plan/mockup with an explicit go-ahead (e.g., *"Approved"*, *"Proceed to implement"*, *"Go ahead and create the files/PR"*). Once approved, standard project implementation, testing, and PR workflows apply.
- **Iterative Revisions (No Implied Approval):** If the user replies with feedback, revision requests, or follow-up questions about the plan or mockup, remain in strict read-only planning mode, update the plan/mockup accordingly, and **STOP** again until explicit approval is given.
- **Sequencing with `grill-me` & Non-`plan` Turns:** When combined with `/grill-me`, complete the `grill-me` refinement interview and its handoff gate first, then execute this `plan` workflow and its approval gate independently. Normal implementation requests that do not ask for planning follow standard project workflows.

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

- **As PO, draft a User Story** using the `user-story.yml` issue template.
  When ready, label it `status:ready-for-architect` to hand off.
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
