# Global Agent Rules & GitHub Development Dashboard Instructions

## Global / Cross-Repository Agent Rules (Always Active)

> **Scope:** Because `AntaresAndBharani/gh-development-dashboard` is imported across all remote projects, every rule in this section applies **globally to ALL mounted repositories and workspaces** in the active session (not only `gh-development-dashboard`). This section is the canonical home for shared cross-project remote rules (mirrored in `.agents/rules/` for local Antigravity IDE parity). All sections below the divider apply **only** when working inside `AntaresAndBharani/gh-development-dashboard` and must not override another mounted project's stack, commands, or workflow rules.

### 1. `grill-me` Is Proactive, Refinement-Only, and Auto-Executes `plan`
- **Trigger:** Applies whenever the user invokes `/grill-me`, any `grill-me` skill, or an explicit natural-language `"grill me"` refinement request (in either remote or local mode).
- **Proactive UX/UI-Only Interview Policy:**
  - **UX/UI Questions Only:** Interview the user **only** on UX/UI decisions (screens, layouts, navigation, visual states, interactions, copy, and user-facing flows), one question at a time with recommended answers.
  - **Auto-Resolve Technical & Non-UI Details:** Proactively answer **all** technical and non-UI backend questions yourself (architecture, implementation details, libraries, schemas, APIs, data retention, CLI flags, permissions, error handling, tests, and CI) by inspecting the codebase and following existing conventions and best practices — do **not** ask the user about them unless the user explicitly states they want to look at or discuss the technical implementation.
  - **Skip When No UX/UI Decisions Exist:** If the request has no unresolved UX/UI choices, skip the interview questions entirely and move straight to the summary and automatic `plan` handoff.
  - **Document Auto-Resolved Decisions:** List every proactively resolved technical and non-UI choice concisely under a **`Technical Decisions (Auto-Resolved)`** section in the **Refined Requirement Summary** (and carry it into the `plan`) so the user can review or override any assumption at the `plan` approval gate.
- **Strict Read-Only Mode:** During and at the conclusion of a `grill-me` session, operate strictly read-only. You may explore codebases, git history, documentation, and GitHub issues/PRs read-only, ask clarifying UX/UI questions one at a time with recommended answers, and synthesize findings. You MUST NOT create, edit, or delete any repository files (including code, configs, specs, or docs), mutate git state (branches, commits, pushes), run mutating/build/deploy commands, or create/modify GitHub issues, PRs, labels, or comments.
- **Completion & Automatic `plan` Handoff:** Always complete the refinement phase and present a structured **Refined Requirement Summary** (directly in chat, or as a read-only conversation artifact if extensive) including **`Technical Decisions (Auto-Resolved)`**, then **automatically execute Rule 2 (`plan`) immediately** — without pausing to ask permission to run `plan` (unless the user explicitly asked to stop after the `grill-me` summary). Because Rule 2 (`plan`) is strictly read-only, this automatic handoff never starts development or mutates any repository/external state; always **STOP** at Rule 2's Approval Gate after presenting the plan (and standalone HTML mockup when UI applies). Do NOT begin development or implementation unless:
  1. The user explicitly and unambiguously instructed upfront in the initial prompt to proceed into implementation after refinement and planning complete, **or**
  2. The user replies after reviewing the plan/mockup with an explicit go-ahead (e.g., *"Approved"*, *"Proceed to implement"*, *"Go ahead and create the files/PR"*).
- **No Implied Approval:** Never infer permission to start developing merely because the user answered the final interview question or confirmed the UX/UI requirements.
- **Non-`grill-me` Turns Unaffected:** Normal implementation requests that do not invoke `grill-me` follow standard project workflows.

### 2. `plan` Requires Research, UI Mockup (When Applicable), and Approval Gate
- **Trigger:** Applies whenever the user invokes `/plan`, any `plan` skill, user-requested Plan mode, or an explicit natural-language planning request (e.g., *"create a plan"*, *"plan how to..."*) in either remote or local mode, **and automatically upon completion of a Rule 1 (`grill-me`) session**. Does not trigger on normal implementation requests (even when an agent harness uses an internal plan-then-execute phase) or when `"plan"` appears only as a domain noun (e.g., *"workout plan"*, *"training plan"*).
- **Mandatory Planning Workflow:**
  1. **Step 1 — `research` Subagent & Consistency Audit:** Always invoke a `research` subagent first on every plan to inspect existing functionality before proposing changes, falling back to direct read-only inspection only if subagents are unavailable in the runtime (and running any needed read-only GitHub/network lookups from the main agent since `research` runs offline). When the target repository contains `docs/architecture.md`, inspect it during research to ground system boundaries, call sites, and operational guardrails. For UI changes, audit all affected and sibling screens, shared components, navigation flows, state/loading/empty/error patterns, and theming/accessibility to ensure consistent functionality across screens. For non-UI repositories or tasks (CLIs, APIs, scripts, workflows, rules, skills), audit sibling modules, entrypoints, and repository conventions for equivalent consistency.
  2. **Step 2 — Structured Step-by-Step Plan:** Present the step-by-step plan directly in chat (or as a read-only conversation artifact if extensive) with concise standard sections: **Research & Consistency Findings**, **Scope & Affected Files** (including intentionally untouched areas), **Architecture Impact** (`Architecture Impact: Updated docs/architecture.md (<summary>)` — listing `docs/architecture.md` updates as an explicit implementation step whenever Rule 4 triggers apply — or `Architecture Impact: None`), **Technical Decisions (Auto-Resolved)** (when chained from Rule 1 `grill-me`, so the user can override assumptions before approving), **Step-by-Step Implementation Plan**, **Verification Plan**, and **Mockup Link / Open Questions** (when applicable).
  3. **Step 3 — Standalone `generative_ui` HTML Mockup (When Applicable):** Required whenever the plan adds or meaningfully changes user-facing UI (screens, components, layouts, charts, dialogs/sheets, or visual states); skip for purely non-UI tasks (domain/data/DB, CLI/scripts, CI workflows, docs, rules) unless the user explicitly requests a visual. Deliver as a **standalone** `.html` conversation artifact via the `generative_ui` skill (saved only in the conversation artifact directory — never inside any repository, and not embedded inline via `<agent-embed>`) with interactive state controls covering at minimum **Populated**, **Empty**, and **Error** states — plus **Loading** when async data/sync applies, and a **screen switcher** when multiple screens change. If `generative_ui` is unavailable in the runtime (e.g., headless/text-only CLI), explicitly note the limitation and include a structured text state matrix (**Populated**, **Empty**, **Error**, and **Loading** when applicable) in the plan instead.
- **Strict Read-Only Mode (Until Approved):** While researching, drafting, or revising a plan (prior to explicit user approval), operate strictly read-only with respect to all repositories and external state. You may explore codebases, git history, documentation, and GitHub issues/PRs read-only, invoke a read-only `research` subagent, and create read-only conversation artifacts in the conversation artifact directory (the standalone `generative_ui` HTML mockup and an optional plan markdown artifact). You MUST NOT create, edit, or delete any repository files (including code, configs, specs, or docs), mutate git state (branches, commits, pushes), run mutating/build/deploy commands, or create/modify GitHub issues, PRs, labels, or comments.
- **Completion & Approval Gate:** Always complete Steps 1–3 and present the plan (and standalone HTML mockup when UI applies), then **STOP** and wait for approval before modifying any repository files. Do NOT begin development or implementation unless:
  1. The user explicitly and unambiguously instructed upfront in the initial prompt to plan and proceed directly into implementation without waiting, **or**
  2. The user replies after reviewing the plan/mockup with an explicit go-ahead (e.g., *"Approved"*, *"Proceed to implement"*, *"Go ahead and create the files/PR"*). Once approved, standard project implementation, testing, and PR workflows apply.
- **Iterative Revisions (No Implied Approval):** If the user replies with feedback, revision requests, or follow-up questions about the plan or mockup, remain in strict read-only planning mode, update the plan/mockup accordingly, and **STOP** again until explicit approval is given.
- **Sequencing with `grill-me` & Non-`plan` Turns:** When Rule 1 (`grill-me`) finishes, automatically execute this `plan` workflow immediately (no intermediate pause before planning), carrying the **Refined Requirement Summary** and its **`Technical Decisions (Auto-Resolved)`** section into Steps 1–3, and still **STOP** at this rule's read-only Approval Gate before modifying any repository files (unless the user explicitly asked to stop after the `grill-me` summary). Normal implementation requests that do not ask for planning follow standard project workflows.

### 3. Pre-PR Independent Audit & CI Watch Gate
- **Trigger & Exemptions:** Applies before opening any Pull Request across all mounted repositories (in both remote and local modes), including small code, config, rule, or documentation changes. Exempt **only** for:
  1. Headless CI review jobs where subagents are disallowed (e.g., `pr-review.yml` / `prompts/pr-review.md` running with `--disallowedTools "Agent,Task"`),
  2. Non-interactive scheduled pipeline tasks (e.g., `scripts/local-pipeline/*.ps1` running `.antigravity/tasks/*.md` prompts headlessly via `--print`) that open or update a PR and then exit, deferring review, fixes, and merge to the separate `PR Review` step, or
  3. Explicit user-requested skip or draft-only PRs.
  This rule applies only during authorized implementation and PR workflows, complements each repository's required local verification suite and restrictions (such as no-emulator/no-E2E rules), and never overrides Rule 1 (`grill-me`) or Rule 2 (`plan`) read-only/stop gates.
- **Fresh Read-Only Subagent & Handoff Brief:** After the target repository's local verification passes and before pushing or opening the PR, spawn a fresh read-only subagent (`research` in Antigravity, inheriting the active model) with a self-contained handoff brief (running any needed read-only GitHub/network lookups from the main agent since `research` runs offline) containing:
  1. The approved plan or specification (from Rule 2 `plan`, Spec-Kit, or `/grill-me` summary — falling back to the user's explicit prompt and linked issue criteria when no formal plan artifact exists) plus any explicit "intentionally untouched" production invariants;
  2. The exact base ref (e.g., `origin/main`) and full diff scope (committed and any staged/working-tree edits), ensuring zero unverified edits slip in between audit and push;
  3. The exact local verification commands executed (tests, lint, build, scripts) with real results and exit status;
  4. An explicit instruction to read surrounding untouched production code and callers outside the diff.
  Only if the active runtime truly lacks subagent support may you run the identical 4-pillar audit inline, and you MUST explicitly flag `Subagent unavailable — inline fallback audit` in the PR description.
- **4-Pillar Audit Contract & Severity Triage:** The auditor MUST evaluate all four pillars and classify findings strictly as **`BLOCKING`** (real bugs, unintended production regressions, plan mismatches, critical missing edge cases, or broken/weakened verification) vs. **`NON-BLOCKING`** (optional or stylistic nits):
  1. **Plan & Intent Fidelity / Scope Discipline:** Confirm every planned requirement is wired end-to-end with no silent omissions, dead wiring, or unintended scope creep. Verify `docs/architecture.md` freshness against the diff per Rule 4: a missing or stale `docs/architecture.md` update when runtime/cloud systems, storage, APIs/SDKs, auth/secret dependencies, feature call sites/triggers, background jobs/services, or CI/automation workflows changed is a **`BLOCKING`** finding.
  2. **Blast Radius & Production Regression Trace:** Read beyond the diff to trace untouched callers, consumers, shared state/models, schemas/migrations, API/serialization/CLI contracts, configs, and CI workflows to verify existing production functionality is not inadvertently altered or broken.
  3. **Real Bugs, Edge Cases & Hygiene:** Check null/empty/boundary/error states, concurrency/lifecycle races, backward compatibility, encoding/line-ending hygiene (UTF-8 without BOM, LF), and ensure zero committed secrets or machine-specific paths.
  4. **Verification & Test Integrity:** Confirm verification ran against the final diff, no existing test assertions were weakened, deleted, or skipped to force green, and tests genuinely exercise changed behavior and regression boundaries.
- **Remediation, Bounded Re-Audit & Escalation Gate:**
  1. Fix all `BLOCKING` findings and re-run affected local verification (`NON-BLOCKING` nits do not block PR creation).
  2. If fixes alter production logic, behavior, or configuration (beyond trivial typo/comment edits), run **1 focused fresh re-audit** on the updated diff, capped at **2 audit rounds total** (initial audit + 1 re-audit).
  3. **STOP and escalate to the user** before opening the PR if (a) an audit surfaces an unplanned production-behavior tradeoff or requirement ambiguity, or (b) `BLOCKING` findings still remain after round 2.
- **PR Description Transparency:** Every PR body MUST include a concise **Pre-PR Audit & Blast-Radius** block documenting:
  1. **Behavioral Delta:** What behavior changed vs. intentionally untouched production areas/callers verified;
  2. **Audit Outcome:** Audit verdict, round count (or inline fallback flag), and `BLOCKING` findings fixed;
  3. **Residual Risks / Assumptions:** Any remaining assumptions, verification limits, or `None`;
  4. **Architecture Impact:** `Updated docs/architecture.md (<summary>)` or `None`.
- **Post-PR CI & Automated Review Watch:** After opening the PR, monitor all configured remote checks (`CI` workflows and automated `PR Review`, where present) against the live PR `HEAD` commit SHA (`gh pr checks` / `gh run watch`) until terminal completion:
  1. If `CI` fails or automated `PR Review` posts `CHANGES_REQUESTED`, diagnose logs/comments, fix, re-verify locally (running a quick fresh re-audit if production logic changed), push, and re-watch — capped at **2 post-PR fix cycles** before escalating to the user.
  2. Respect automated `pr-review.yml` in-place auto-fix commits (`[skip pr-review]`): do not push conflicting commits mid-review or force-push over them (pull/rebase cleanly before adding follow-up commits), and treat a clean automated merge as terminal success.
  3. If a repository has no CI workflows configured, verify via `gh pr checks` and report clearly rather than hanging.

### 4. Repository Architecture & Infrastructure Diagram Standard (`docs/architecture.md`)
- **Scope & Canonical Path:** Applies **globally to ALL mounted repositories and workspaces** (in both remote and local modes). Every repository maintains a single canonical architecture & infrastructure document at `docs/architecture.md`, linked prominently from the repository's `README.md`.
- **Standard Format & Required Structure:** Single Markdown file combining GitHub-compatible Mermaid `flowchart` diagrams (`subgraph` boundaries, quoting node labels containing parentheses, brackets, or colons, and avoiding raw HTML tags) with structured Markdown tables:
  1. **Overview:** Brief repository purpose and core tech stack.
  2. **View 1 — Runtime & Cloud Infrastructure:**
     - **Mermaid Diagram:** Application/service boundaries, on-device/local storage and platform subsystems, cloud compute/databases, external APIs/SDKs, bridges, and operational guardrails.
     - **System & Infrastructure Inventory:** Table with columns `System` | `Hosting / Provider` | `Auth / Secret Names` *(names only — never values)* | `Guardrails / Notes` | `Purpose`.
     - **Functionality → System Call Matrix:** Table with columns `Functionality / User Flow` | `Entry Point` *(key symbol or file)* | `Target System` | `When Called / Trigger` | `Purpose` at feature/user-flow granularity with key entry-point symbols or files (avoiding noisy class-by-class UML churn).
  3. **View 2 — Delivery & Dev/AI Automation Infrastructure:**
     - **Mermaid Diagram:** CI/CD GitHub Actions workflows, automated PR review, release pipelines, and local SDLC/deploy scripts.
     - **Automation & Pipeline Matrix:** Table with columns `Workflow / Script` | `Trigger / Schedule` | `External Systems Called` | `Purpose`.
- **Update Trigger Policy (Trigger-Based with Explicit Attestation):**
  - **Mandatory Update:** Update `docs/architecture.md` in the same branch/PR whenever a change adds, removes, or modifies any external or internal system/service, database/storage schema or store, external API/SDK, auth/secret/config dependency, feature call-site or trigger, background job/service, or CI/automation workflow/script (or when bootstrapping a repository missing `docs/architecture.md` on a PR touching infrastructure/systems).
  - **Clean Skip:** Skip updating `docs/architecture.md` (to avoid churn) on pure UI styling, copy edits, or internal refactors that do not alter system interactions, entry points, or automation.
  - **Explicit Attestation:** Every implementation plan (Rule 2) and PR description (Rule 3) MUST declare `Architecture Impact: Updated docs/architecture.md (<summary>)` or `Architecture Impact: None`.
- **Security, Hygiene & Read-Only Gate Preservation:** Reference secret, token, and key **names only** (environment variables, Secret Manager names, GitHub Secret names) — never commit secret values, tokens, private keys, or machine-specific local paths; keep UTF-8 without BOM and LF line endings. Never overrides Rule 1 (`grill-me`) or Rule 2 (`plan`) read-only/stop gates; diagram updates occur only during authorized implementation turns.

### 5. BasketIQ Functional Changelog Gate (`BasketIQ/*` Scope Only)
- **Scope & Canonical Source:** Applies **only** when working inside `BasketIQ/*` repositories (never affects non-BasketIQ repositories such as `AntaresAndBharani/*`). Canonical rule lives in `BasketIQ/basketiq-wow/rules/15-functional-changelog.md` (mirrored in `.agents/rules/04_basketiq_functional_changelog.md` for local Antigravity IDE parity).
- **Pre-Implementation Gate:** Before writing code on any `BasketIQ/*` implementation task (unless the user already answered Yes/No in the prompt), ask whether the change should be added to the Functional Changelog on `private.chispahoop.com/changelog`. Recommend **`No`** for pure internal refactors, CI/runner updates, test-only changes, ingress probes, or docs-only edits.
- **Capture Intent (If `Yes`):** Confirm whether to create a **new entry** or **append PR(s) to an existing entry**, and align on the user-facing impact.
- **Update & Link PRs:** As soon as the implementation PR(s) are opened, draft jargon-free **Spanish (`es`) and English (`en`)** user-facing `title` and `description` copy (zero internal endpoints, classes, or env vars) and open a lightweight PR in `BasketIQ/biq-app-cfg` creating/updating `changelog/entries/<YYYY-MM-DD>-<slug>.json` (default `status: "staging"` unless already live in production) listing every related `BasketIQ/*` PR URL. Validate with `python3 ops/changelog/build.py changelog/entries --check`. After merge, publish via a `v-changelog-<sha>` tag (`engine/changelog/` GCS prefix).
- **PR Attestation & Promotion:** Include `Functional Changelog: Added (<entry-id> / BasketIQ/biq-app-cfg#<pr>)` or `Functional Changelog: N/A (<reason>)` in every `BasketIQ/*` implementation PR description. Whenever a feature/release is promoted to production, remind or update the matching `biq-app-cfg` entry `status` from `"staging"` to `"production"`.

### 6. CrossTraining UX Context Sync (`AntaresAndBharani/crosstrainingapp` Scope Only)
- **Scope & Guardrail Compatibility:** Applies **only** when working inside `AntaresAndBharani/crosstrainingapp` (never triggers on other repositories; structured cleanly for future expansion). Mirrored in `.agents/rules/05_crosstrainingapp_ux_context_sync.md` for local Antigravity IDE parity. Never overrides Rule 1 (`grill-me`) or Rule 2 (`plan`) read-only/stop gates, and respects `crosstrainingapp`'s repository-specific Rule 4 (*No Emulator / Maestro / E2E Visual Tests*).
- **Trigger (Post-Release Only):** Run **only once after a release completes** — after a feature PR merges to `main` and `.github/workflows/release.yml` finishes green (GitHub Release published for `main` HEAD) — or whenever the user explicitly invokes the post-release sync. Never run during intermediate coding or PR iterations.
- **Diff Baseline & Skip Conditions:** Compare the **Last synced commit SHA** in Section 1 (*Metadata*) of the Google Doc against the newly released tag / `origin/main` HEAD (so coalesced releases never miss changes). If the Google Doc does not yet exist in Drive, run a full initial bootstrap. If the Doc exists but the recorded SHA is missing or unreachable (e.g., history rewrite), perform a full in-place re-sync of the existing Doc (never create a second Doc). Otherwise, **skip completely** (and briefly report why) if no files changed in that diff range under:
  - Design tokens / themes: `design-system/`, `app/src/main/java/com/fractanomics/crosstraining/ui/theme/`, `app/src/main/res/values/`
  - Reusable UI components & screens: `app/src/main/java/com/fractanomics/crosstraining/ui/components/`, `app/src/main/java/com/fractanomics/crosstraining/ui/screens/`
  - Navigation, tabs & sheets: `app/src/main/java/com/fractanomics/crosstraining/ui/navigation/` (`AppNavigation.kt`, `NavigationIntentHandler.kt`)
  - Room schema, data models, codecs & UI state: `app/src/main/java/com/fractanomics/crosstraining/data/model/`, `app/src/main/java/com/fractanomics/crosstraining/data/AppDatabase.kt`, `app/src/main/java/com/fractanomics/crosstraining/ui/AppViewModel.kt`, `app/src/main/java/com/fractanomics/crosstraining/util/*Codec.kt`, `app/src/main/java/com/fractanomics/crosstraining/ui/draft/`, `app/src/main/java/com/fractanomics/crosstraining/ui/SessionDraft.kt`
- **Google Drive Storage & Delivery (Zero Post-Release Git Churn):** Store outputs strictly in Google Drive — never create a post-release git commit or PR in `crosstrainingapp` (eliminating `release.yml` duplicate-release / trigger-loop risk).
  - **Plugin Guard:** If `gdrive` or `gdocs` is not connected in the active session, **do not silently skip** — pause and prompt the user to connect the missing plugin(s) (via `<plugin-card>` in remote mode, or CLI login locally) before completing the sync.
  - **Folder Resolution:** Match existing folders case-insensitively under My Drive, defaulting to `fractanomics/development/crosstrainingapp` (auto-creating missing folders via `gdrive mutate mkdir`), with child folder `screenshots/`.
  - **Native Google Doc (`CrossTraining UX Context`):** On first run (bootstrap), write verified markdown to scratch/temp, import via `gdocs mutate import-md --title "CrossTraining UX Context" --auto-fit-tables`, and move into `fractanomics/development/crosstrainingapp` via `gdrive mutate mv`. On subsequent runs (**Single Document Rule**), always update the existing Doc ID in-place (preserving the Doc ID/link for Gemini web / Gems) following `gdocs` safe-mode rules (check for unresolved comments/suggestions first; escape underscores/angle brackets cleanly; avoid raw LaTeX/HTML).
  - **Completion Report:** Return the clickable Google Doc URL (`gdocs readonly get-url`) plus a concise list of updated sections and screenshots.
- **Required Google Doc Content (Target ≤ 350 Lines):** Record exact code-verified symbols, file paths, parameter signatures, and field types — never paste full composable bodies, raw code dumps, or narrative changelogs. Keep it strictly UX/UI and client-contract focused (cross-linking `docs/architecture.md` on GitHub rather than duplicating Global Rule 4 (`docs/architecture.md`) cloud/CI infrastructure). Maintain these exact 6 sections:
  1. **Metadata:** Last synced release tag & commit SHA, Room schema version (`AppDatabase.kt`), target platform (`Android / Jetpack Compose / Material 3`), and link to `docs/architecture.md`.
  2. **Design System & Theme Tokens:** Key rules from `design-system/crosstraining/MASTER.md` and exact token/color/typography names from `ui/theme/Color.kt`, `Theme.kt`, and `Type.kt` (Light & Dark mappings).
  3. **Reusable UI Component Inventory:** Table (`Symbol | File Path | Key Props / Purpose`) covering `ui/components/` and shared screen dialogs/sections (e.g., numeric fields, cards, bottom sheets, set-logging components).
  4. **Navigation, Sheets & Flows:** Exact route names, bottom-nav tabs, modal sheets, and deep links from `ui/navigation/AppNavigation.kt` and `NavigationIntentHandler.kt`.
  5. **Core Data, Codecs & State Contracts:** Key Room entities + fields (`data/model/`), enums (`Enums.kt`), active codecs (`SetSetupCodec`, `RoutineTargetCodec`, `AvailableBlockCodec`, `DailyRoutineCodec`, `ActiveWorkoutDraftCodec`, `LibraryDraftCodec`, etc.), and primary `AppViewModel` / draft UI state properties.
  6. **Screen & Screenshot Index:** Table (`Screen / Feature | Primary File Path | Screenshot (Drive Link) | Status | Last Updated`) with clickable Drive links to the PNGs in `screenshots/`.
- **Screenshots (Local & Remote Parity via Headless JVM):**
  - **Standard Mechanism:** Generate affected screen PNGs via **headless JVM Compose screenshot tests** (`./gradlew` task — e.g., Roborazzi or Compose Preview Screenshot Testing) so both local Windows and headless remote Linux VMs produce real PNGs identically with zero Android emulator and zero KVM.
  - **Drive Upload Policy:** Update existing PNGs in `fractanomics/development/crosstrainingapp/screenshots/` in-place via `gdrive mutate update FILE_ID <png>` (preserving File IDs and Section 6 links); upload new screens via `gdrive mutate upload` and add their clickable Drive links to Section 6.
  - **Interim Prerequisite Handling (Until JVM Harness Lands in `crosstrainingapp`):** Never attempt to launch an Android emulator or Maestro. On bootstrap, seed Drive `screenshots/` from existing `docs/screenshots/*.png` if present. When UI changes occur before the JVM screenshot harness is configured in `crosstrainingapp`, update the Google Doc text sections, mark affected rows in Section 6 as `Pending (JVM screenshot harness not yet configured)`, and note the prerequisite follow-up.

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
