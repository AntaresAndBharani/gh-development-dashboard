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
