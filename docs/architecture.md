# Architecture & Infrastructure — `gh-development-dashboard`

> Canonical system, runtime, and delivery infrastructure map for `AntaresAndBharani/gh-development-dashboard`. Maintained under the repository's global architecture diagram standard.

## Overview

`gh-development-dashboard` serves two roles:
1. **Android Application (`com.example` / `com.aistudio.githubdash.kjhgf`):** An offline-first Jetpack Compose + Material 3 dashboard (Kotlin `2.2.10`, `compileSdk`/`targetSdk 36`, `minSdk 24`) that monitors GitHub repository health, user stories, pull requests, SDLC stage dwell-time analytics, and cross-repository **Claude Code Review** standard compliance.
2. **Organization Governance & Autonomous SDLC Hub:** Hosts the canonical cross-repository Agent Rules (`GEMINI.md` and `.agents/rules/`), the versioned `architecture-registry.json`, GitHub Actions workflows, and the local Windows Task Scheduler autonomous SDLC pipeline (`scripts/local-pipeline/`).

---

## View 1 — Runtime & Cloud Infrastructure

```mermaid
flowchart LR
    subgraph AndroidApp["Android App (com.example / MVVM + UDF)"]
        UI["Compose Screens (DashboardScreen, AnalyticsScreen, ArchitectureComplianceSection)"]
        Sheet["ItemDetailsBottomSheet (produceState detail fetch)"]
        VM["DashboardViewModel (StateFlow UiState)"]
        Domain["Pure Domain Logic (ArchitectureRegistry, calculateDwellTimeSummary, parseSubtasks)"]
        Repo["ProjectRepository"]
    end

    subgraph OnDevice["On-Device Storage & Platform"]
        Room["Room SQLite (github_dashboard_database v2: projects, status_transitions)"]
        Assets["Bundled APK Asset (assets/architecture-registry.json)"]
        Platform["Android Platform (AssetManager, INTERNET, allowBackup)"]
    end

    subgraph ExternalCloud["External Cloud APIs"]
        GitHubAPI["GitHub REST API (api.github.com - unauthenticated, 60 req/hr)"]
    end

    subgraph InactiveBuild["Build-Time & Inactive Template Deps"]
        BuildCfg["Gradle Secrets Plugin (.env) & Release Signing Env Vars"]
        UnusedSDK["Declared Only / Zero Runtime Calls (firebase-ai, appcheck, google-services, BuildConfig)"]
    end

    UI -->|"collectAsStateWithLifecycle + intents"| VM
    VM -->|"pure evaluation"| Domain
    VM -->|"Flow + suspend calls"| Repo
    Repo -->|"read/write DAO Flows"| Room
    Repo -->|"Retrofit + OkHttp + Moshi"| GitHubAPI
    Sheet -->|"direct RetrofitClient call (Principle I detail exception)"| GitHubAPI
    UI -->|"MainActivity bootstrap via AssetManager"| Platform
    Platform -->|"loads JSON fallback + baseline"| Assets
    Assets -->|"parsed by Moshi"| Domain
```

### System & Infrastructure Inventory

| System | Hosting / Provider | Auth / Secret Names | Guardrails / Notes | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| **GitHub REST API (`api.github.com`)** | GitHub Cloud (`RetrofitClient` / `GitHubService`) | None (unauthenticated public REST API) | Subject to GitHub's 60 req/hr unauthenticated IP rate limit; sends `User-Agent: GitHub-Dashboard-App` and `Accept: application/vnd.github+json`; `HttpLoggingInterceptor.Level.BODY` is enabled in `RetrofitClient.kt`; `getIssue` and `getPullRequest` exist on `GitHubService` but are currently unused in `app/src/main` | Fetches repository metadata, open issues, open PRs, sub-issues, issue events, issue comments, and `.github/workflows/{claude,pr-review}.yml` existence |
| **Room SQLite (`github_dashboard_database`)** | On-device Android SQLite (Room `2.7.0`) | None (local app sandbox) | Schema `version = 2`, `exportSchema = false`, `.fallbackToDestructiveMigration()` (no explicit `Migration` classes); tables: `projects` and `status_transitions`; `removeProject` deletes from `projects` without pruning `status_transitions` | Offline-first persistence for tracked `owner/repo` projects and cached label-transition events driving SDLC analytics |
| **Bundled APK Asset (`architecture-registry.json`)** | On-device APK assets (`app/src/main/assets/architecture-registry.json`) | None | Byte-for-byte mirror of root `architecture-registry.json` (`standardVersion: "1.4.0"`, 9 live repos; also tracks the Claude plugin standard documented in [`claude-plugins-standard.md`](claude-plugins-standard.md)), enforced by unit tests and CI; falls back in-memory to `ArchitectureRegistry.DEFAULT_DOCUMENT` on read/parse error | Provides canonical target standard version, required workflow paths, and offline baseline compliance state |
| **Android Platform (`AssetManager`, `INTERNET`, Backup)** | Android OS (`minSdk 24`, `targetSdk 36`) | None | Declares only `android.permission.INTERNET` and `android:allowBackup="true"`; no `SharedPreferences`, `DataStore`, `WorkManager`, or foreground `Service` is used | Supplies network connectivity, APK asset loading, edge-to-edge display, and OS backup rules |
| **Build-Time & Inactive Template Config** | Gradle build (`app/build.gradle.kts`, `.env.example`, `metadata.json`) | `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (release signing); `.env` (`secrets-gradle-plugin`) | `firebase-bom`, `firebase-ai`, `firebase-appcheck-recaptcha`, `google-services` (`MissingGoogleServicesStrategy.WARN`), and `buildConfig = true` are configured in Gradle, with **zero runtime imports or calls** in `app/src/main/java/`; release signing falls back to `debug.keystore` when env vars are absent | Release APK signing and inherited project-template build wiring (inactive at runtime) |

### Functionality → System Call Matrix

| Functionality / User Flow | Entry Point | Target System | When Called / Trigger | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| **App Bootstrap & Registry Load** | `MainActivity.onCreate()` | Android `AssetManager`, Room (`AppDatabase.getDatabase`), `RetrofitClient.instance` | App launch | Opens `assets/architecture-registry.json` (with `DEFAULT_DOCUMENT` fallback) and initializes `ProjectRepository` and `DashboardViewModel` |
| **Canonical Live Repo Seeding** | `DashboardViewModel.init` → `ProjectRepository.seedLiveProjectsIfEmpty()` | Room `projects` (`ProjectDao`) | App startup (`autoSeedLiveProjects = true`) or `seedLiveProjects()` | Idempotently inserts any missing canonical repos from `architectureRegistry` into Room (case-insensitive check) |
| **Dashboard Sync (Issues, PRs, Sub-Issues)** | `DashboardViewModel.fetchProjectData()` / `refreshAll()` → `ProjectRepository` | Room `projects` Flow, GitHub REST API (`getIssues`, `getPullRequests`, `getSubIssues`) | Room `projects` emission (startup, add, delete) or user tapping TopAppBar Refresh | Loads open `type:user-story` issues (falling back to unlabeled open issues), open PRs, and GitHub sub-issues merged with Markdown checklist subtasks |
| **Architecture Compliance Check & Offline Fallback** | `DashboardViewModel.fetchProjectData()` → `ProjectRepository.checkRepoArchitectureCompliance()` → `ArchitectureRegistry.evaluateRepoCompliance()` | GitHub Contents API (`getRepoFileContent` for `claude.yml` & `pr-review.yml`), Bundled `architecture-registry.json` | App startup baseline hydration and every `fetchProjectData()` refresh | Evaluates `UP_TO_DATE`, `OUTDATED`, or `NOT_IMPLEMENTED`; HTTP 404 marks missing, while network errors fall back to registry baseline |
| **Status Transition Sync & Caching** | `DashboardViewModel.fetchProjectData()` → `ProjectRepository.fetchAndCacheIssueTransitions()` | GitHub Events API (`getIssueEvents`), Room `status_transitions` (`StatusTransitionDao`) | During `fetchProjectData()` for every fetched story and sub-issue | Filters issue events for label changes and replaces cached rows per `owner/repo#number` (swallows non-cancellation errors so sync continues) |
| **Workflow Dwell-Time Analytics** | `DashboardViewModel.init` / `setTimeWindow()` / `setScopeFilter()` → `recomputeAnalytics()` → `calculateDwellTimeSummary()` | Room `status_transitions` (reactive `Flow` only — zero network calls) | Room transition emission, or user changing `3D`/`14D`/`30D` window or repo scope chips | Computes 9-stage SDLC dwell times and bottlenecks in pure domain code for `StoryEvolutionChart` (`AnalyticsScreen`) |
| **Add / Remove / Sort Repositories** | `DashboardViewModel.addProject()`, `removeProject()`, `setSortOption()` | GitHub REST API (`getRepo` on add), Room `projects` (`insertProject`, `deleteProjectById`) | User submits `AddProjectDialog`, taps `ProjectCard` Delete, or picks a Sort option | Validates `owner/repo` syntax and case-insensitive uniqueness, verifies repo existence on GitHub, updates Room, and resets `selectedScope` when needed |
| **Item Description & Last Comment Sheet** | `ItemDetailsBottomSheet` (`DashboardScreen.kt`) | GitHub REST API (`RetrofitClient.instance.getIssueComments` via `produceState`) | User taps "Description & Comments", "Subtask Details", or "View PR Description & Comments" | Fetches issue/PR comments on demand directly from Compose UI (read-only detail-sheet exception in `.specify/memory/constitution.md`) |

---

## View 2 — Delivery & Dev/AI Automation Infrastructure

```mermaid
flowchart LR
    subgraph GitHubRepo["GitHub Repository & Triggers"]
        PushPR["Push / Pull Request to main"]
        Mention["Issue or PR Comment (@claude)"]
        Dispatch["Manual workflow_dispatch"]
        Issues["GitHub Issues & Sub-Issues (SDLC Labels)"]
    end

    subgraph GHActions["GitHub Actions (ubuntu-latest)"]
        CI["ci.yml (CI: Registry Diff, Unit Tests, Debug APK)"]
        PRRev["pr-review.yml (PR Review: Opus 5.5 + Opus Advisor)"]
        ClaudeWF["claude.yml (Claude Code: @claude assistant)"]
        Rel["release.yml (Release APK: Tag & GitHub Release)"]
    end

    subgraph LocalSDLC["Local Windows Task Scheduler SDLC Pipeline"]
        Reg["register-local-tasks.ps1"]
        Arch["run-architect.ps1 (GDD-Architect / 5m / claude.exe)"]
        ThreeDev["run-three-amigos-and-dev-test.ps1 (GDD-ThreeAmigosDevTest / 15m / agy.exe + gradlew)"]
        LocalPR["run-pr-review.ps1 (GDD-PRReview / 5m / claude.exe)"]
        Triage["run-backlog-triage.ps1 (GDD-BacklogTriage / 6h / agy.exe)"]
    end

    subgraph ExternalServices["AI Backends & Build Artifacts"]
        Anthropic["Anthropic Claude API / Local CLIs (claude.exe, agy.exe)"]
        MavenGradle["Maven Central / Google Maven (Gradle)"]
        GHReleases["GitHub Releases & Actions Artifacts"]
    end

    PushPR --> CI
    PushPR --> PRRev
    Mention --> ClaudeWF
    Dispatch --> Rel
    CI -->|"runs testDebugUnitTest + assembleDebug"| MavenGradle
    CI -->|"uploads unit-test-results"| GHReleases
    PRRev -->|"verdict, auto-fix commit [skip pr-review], CI poll, squash-merge"| Anthropic
    PRRev -->|"updates labels & closes parent story"| Issues
    ClaudeWF -->|"interactive code edits / replies"| Anthropic
    Rel -->|"runs testDebugUnitTest + assembleRelease + tags release"| GHReleases
    Reg -->|"registers scheduled tasks"| Arch
    Reg -->|"registers scheduled tasks"| ThreeDev
    Reg -->|"registers scheduled tasks"| LocalPR
    Reg -->|"registers scheduled tasks"| Triage
    Issues -->|"polled via gh CLI"| Arch
    Issues -->|"polled via gh CLI"| ThreeDev
    Issues -->|"polled via gh CLI"| Triage
    PushPR -->|"polled via gh CLI (note overlap with cloud pr-review.yml)"| LocalPR
    Arch --> Anthropic
    ThreeDev --> Anthropic
    LocalPR --> Anthropic
    Triage --> Anthropic
```

### Automation & Pipeline Matrix

| Workflow / Script | Trigger / Schedule | External Systems Called | Purpose |
| :--- | :--- | :--- | :--- |
| `.github/workflows/ci.yml` (`CI`) | `push` (`main`), `pull_request` (`main`), `workflow_dispatch` | GitHub Actions (`ubuntu-latest`), Google Maven / Maven Central, Actions Artifacts | Copies `.env.example` to `.env`, generates `debug.keystore`, verifies `architecture-registry.json` root-vs-asset parity, runs `./gradlew testDebugUnitTest` (uploads `unit-test-results` 14d), and builds Debug APK |
| `.github/workflows/pr-review.yml` + `.github/workflows/prompts/pr-review.md` (`PR Review`) | `pull_request` (`main`, non-draft), `workflow_dispatch` (`pr_number`) | Anthropic API (`anthropics/claude-code-action@v1`, Opus 5.5 High + Opus Advisor), GitHub REST/Sub-Issues API (`ORCHESTRATION_PAT`, `GITHUB_TOKEN`, `CLAUDE_CODE_OAUTH_TOKEN`) | Reviews PRs (capped at 3 rounds, `[skip pr-review]` fast-path), applies in-place auto-fixes, enforces `docs/architecture.md` freshness, polls `CI` on `CURRENT_SHA`, squash-merges, and closes completed parent stories |
| `.github/workflows/claude.yml` (`Claude Code`) | `issue_comment`, `pull_request_review_comment`, `issues`, `pull_request_review` containing `@claude` | Anthropic API (`anthropics/claude-code-action@v1`, `CLAUDE_CODE_OAUTH_TOKEN`), GitHub API | Interactive `@claude` assistant on issues and pull requests |
| `.github/workflows/release.yml` (`Release APK`) | `workflow_dispatch` (`version`, `release_notes`, `prerelease`) | GitHub Actions, GitHub Releases (`softprops/action-gh-release@v2`), optional secrets `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` | Resolves/increments semver tag, runs `testDebugUnitTest` + `assembleRelease`, tags git commit, and publishes signed/fallback APK to GitHub Releases |
| `scripts/local-pipeline/register-local-tasks.ps1` | Manual setup (`-Unregister` supported) | Windows Task Scheduler | Registers the four local autonomous SDLC jobs (`GDD-Architect`, `GDD-ThreeAmigosDevTest`, `GDD-PRReview`, `GDD-BacklogTriage`) |
| `scripts/local-pipeline/run-architect.ps1` (`GDD-Architect`) | Every 5 min (Windows Task Scheduler) | GitHub CLI (`GH_TOKEN`), Git, `claude.exe` (Sonnet 5, read-only `Read,Grep,Glob` + `.claude/tasks/architect-*.md`) | Decomposes `status:ready-for-architect` user stories into subtasks via GitHub Sub-issues API and handles clarifications/restructures |
| `scripts/local-pipeline/run-three-amigos-and-dev-test.ps1` (`GDD-ThreeAmigosDevTest`) | Every 15 min (Windows Task Scheduler) | GitHub CLI (`GH_TOKEN`), Git, `gradlew.bat`, `agy.exe` (`.claude/tasks/three-amigos-judge.md`, `.antigravity/tasks/{dev-test-fixup,dev-test-implement}.md`) | Runs Three Amigos readiness gating, rebases conflicting approved PRs, fixes `review:changes-requested` PRs, and implements `status:ready` subtasks -> PRs |
| `scripts/local-pipeline/run-pr-review.ps1` (`GDD-PRReview`) | Every 5 min (Windows Task Scheduler) | GitHub CLI (`GH_TOKEN`), Git, `claude.exe` (Sonnet 5, zero-tool judgment + `.claude/tasks/pr-review.md`) | Local judgment-only PR reviewer (3-round cap, `review:approved`/`review:changes-requested` labels); shares `<!-- pr-review-verdict -->` protocol with cloud `pr-review.yml` |
| `scripts/local-pipeline/run-backlog-triage.ps1` (`GDD-BacklogTriage`) | Every 6 hours (Windows Task Scheduler) | GitHub CLI (`GH_TOKEN`), Git, `agy.exe` (judgment-only + `.antigravity/tasks/backlog-triage.md`) | Clusters open `tech-debt` and `enhancement` issues into new `type:user-story` issues labeled `status:ready-for-architect` and `origin:backlog-triage` |
| `scripts/summarize-unit-tests.ps1` | Manual / local utility (not invoked by `ci.yml`) | Local JUnit XML reports, optional GitHub PR comments (`GITHUB_REPOSITORY`, `GITHUB_WORKSPACE`) | Summarizes `app/build/test-results/testDebugUnitTest/*.xml` into `unit-test-summary.md` and optional sticky PR comments |

### Claude Plugin Standard (v1.4.0) Reference

`architecture-registry.json` tracks the v1.4.0 Claude plugin standard (vendored official `anthropics/claude-plugins-official` plugins under `.claude/plugins/`, `CLAUDE.md`, `.claude/claude-security-guidance.md`, scheduled `security-review.yml`, and the weekly `update-claude-plugins.yml` workflow) that `fractanomics-back`, `fractanomics-front`, and `x-account-skills` implement in their own repositories. The standard, catalog evaluation, and rollout checklist live in [`claude-plugins-standard.md`](claude-plugins-standard.md); this repository only records the version and does not run those workflows itself.
