# Feature Specification: Claude Opus 5.5 (High) + Opus Advisor Mode Rollout Across PR Review Workflows (v1.2.0)

**Feature Branch**: `feat/003-pr-review-advisor-mode`

**Created**: 2026-11-29

**Status**: Approved

**Input**: User description: "I want to implement in all the github workflows of my repositories where we have PR review workflows using Claude Github App the advisor mode (https://code.claude.com/docs/en/advisor). I want to implement with the following pairing: opus 5.5 (high) + Opus advisor."

## Clarifications

### Session 2026-11-29

- Q: Which repositories should be updated across all scanned local workspaces and GitHub organizations (`Antares1980`, `AntaresAndBharani`, `repo-examples`, `BasketIQ`, `vitillo-studio`)? → A: All 8 repositories that have a Claude GitHub App PR review workflow (`pr-review.yml`): the 6 repositories tracked in `gh-development-dashboard`'s `architecture-registry.json` (`AntaresAndBharani/gh-development-dashboard`, `AntaresAndBharani/crosstrainingapp`, `AntaresAndBharani/kerberito`, `AntaresAndBharani/darwin-trader`, `Antares1980/retro-fighter` [registered as `AntaresAndBharani/retro-fighter`], and `repo-examples/quant-trading-examples`), plus `BasketIQ/biq-mcp` and `AntaresAndBharani/stock-manager-cli` (upgrading `stock-manager-cli` from `claude-sonnet-5` to `claude-opus-5-5` high + Opus advisor).
- Q: How should advisor mode, `v1.1.0` headless CI hardening, and the `gh-development-dashboard` Architecture Registry be aligned? → A: Enable Opus 5.5 (high) + Opus advisor in `pr-review.yml` and add advisor consultation guidance in `.github/workflows/prompts/pr-review.md` across all 8 repositories; backport `v1.1.0` headless CI hardening (`--permission-mode default`, `--disallowedTools "Agent,Task"`, synchronous foreground execution, fail-fast missing-verdict guard with failure PR comment, and prompt headless execution constraints) to the 5 `v1.0.0` repositories (`kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, `biq-mcp`) while preserving `stock-manager-cli`'s 3-attempt read-only pipeline structure; keep `.github/workflows/claude.yml` unchanged; bump `gh-development-dashboard`'s Architecture Registry standard to `v1.2.0` (`6/6 Up to Date`, keeping `biq-mcp` and `stock-manager-cli` out of the 6-repo dashboard registry).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Dashboard PR Review Advisor Upgrade & Architecture Registry `v1.2.0` (`gh-development-dashboard`) (Priority: P1)

As an engineering lead using `gh-development-dashboard`, I want `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` in `gh-development-dashboard` upgraded to `v1.2.0` (Claude Opus 5.5 High + Opus Advisor Mode) and the canonical Architecture Registry (`architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureModels.kt`, `README.md`, and unit/UI tests) bumped to `standardVersion: "1.2.0"` with all 6 canonical repositories synced at `1.2.0` (`6/6 Up to Date`), while preserving `.github/workflows/claude.yml` unchanged.

**Why this priority**: Establishes the canonical `v1.2.0` standard definition, updates `gh-development-dashboard`'s own PR review gate, and keeps the single-pane-of-glass Architecture & Way of Working Compliance view accurate across the 6 canonical repositories.

**Independent Test**: Can be fully tested by running `.\gradlew.bat testDebugUnitTest --no-daemon` and `.\gradlew.bat assembleDebug --no-daemon` in `gh-development-dashboard` to verify registry parity, domain compliance evaluation (`6/6 Up to Date` at `v1.2.0`), ViewModel state, Compose UI rendering, and static `v1.2.0` workflow contract assertions.

**Acceptance Scenarios**:

1. **Given** a non-draft Pull Request targeting `main` in `gh-development-dashboard`, **When** `.github/workflows/pr-review.yml` runs `anthropics/claude-code-action@v1`, **Then** Claude Code executes with `--model claude-opus-5-5 --effort high --advisor opus --permission-mode default --allowedTools "Read,Write,Edit,MultiEdit,Grep,Glob,Bash" --disallowedTools "Agent,Task"` and `settings: '{"advisorModel": "opus"}'`, guided by `.github/workflows/prompts/pr-review.md`'s advisor consultation rules.
2. **Given** `architecture-registry.json` and `app/src/main/assets/architecture-registry.json` in `gh-development-dashboard`, **When** parsed by `ArchitectureRegistry`, **Then** both files are byte-for-byte identical, declare `standardVersion: "1.2.0"` (`lastUpdated: "2026-11-29"`), and list all 6 canonical repositories with `syncedVersion: "1.2.0"` (`6/6 Up to Date`).
3. **Given** a collaborator comments `@claude` in `gh-development-dashboard`, **When** `.github/workflows/claude.yml` runs, **Then** its configuration remains unchanged from prior behavior (`--model claude-opus-5-5 --effort high` without `--advisor`).

---

### User Story 2 - Sibling Tracked Repositories Upgraded to `v1.2.0` with Headless Hardening Backport (Priority: P1)

As a maintainer of the 5 sibling tracked repositories (`AntaresAndBharani/crosstrainingapp`, `AntaresAndBharani/kerberito`, `AntaresAndBharani/darwin-trader`, `Antares1980/retro-fighter`, and `repo-examples/quant-trading-examples`), I want every repository's `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` upgraded to Opus 5.5 High + Opus Advisor Mode, and `v1.1.0` headless CI hardening backported to the 4 tracked `v1.0.0` repositories (`kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`), with updated static contract tests and `CHANGELOG.md` entries.

**Why this priority**: Eliminates version drift across the entire tracked portfolio and pairs server-side Opus advisor reviews with deterministic headless CI execution (`--permission-mode default`, `--disallowedTools "Agent,Task"`, synchronous foreground execution, and fail-fast missing-verdict PR notifications).

**Independent Test**: Can be independently tested in each repository via its native workflow contract test suite (`Invoke-ScriptTests.ps1` in `crosstrainingapp`, `pytest` in `kerberito`, `darwin-trader`, `quant-trading-examples`, and `python -m unittest discover -s tests` in `retro-fighter`).

**Acceptance Scenarios**:

1. **Given** each of the 5 sibling tracked repositories (`crosstrainingapp`, `kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`), **When** `.github/workflows/pr-review.yml` is inspected, **Then** the Claude review step configures `settings: '{"advisorModel": "opus"}'`, `--model claude-opus-5-5 --effort high --advisor opus --permission-mode default --allowedTools "Read,Write,Edit,MultiEdit,Grep,Glob,Bash" --disallowedTools "Agent,Task"`, synchronous foreground prompt guidance, and a fail-fast missing-verdict guard with a PR failure comment.
2. **Given** `.github/workflows/prompts/pr-review.md` in each of the 5 repositories, **When** read by the reviewer, **Then** it includes `## Advisor Mode Guidance (Opus Advisor)` and `## Headless CI Execution Constraints` (distinguishing the permitted server-side `advisor` tool from prohibited `Agent`/`Task` subagents and `run_in_background: true`).
3. **Given** `darwin-trader`, `retro-fighter`, `crosstrainingapp`, `kerberito`, and `quant-trading-examples`, **When** their local workflow contract tests run, **Then** 100% of assertions pass against the `v1.2.0` contracts.

---

### User Story 3 - `BasketIQ/biq-mcp` Upgraded to `v1.2.0` Preserving Self-Hosted Runner & Portability Rules (Priority: P1)

As a maintainer of `BasketIQ/biq-mcp`, I want `.github/workflows/pr-review.yml` and `.github/workflows/prompts/pr-review.md` upgraded to Opus 5.5 High + Opus Advisor Mode and `v1.1.0` headless CI hardening while strictly preserving BasketIQ self-hosted runner routing (`[self-hosted, pick]`), macOS/Linux POSIX portability (no GNU `grep -P`), and Rule 09 temp-file isolation (`mktemp -d` + `trap`).

**Why this priority**: Ensures `BasketIQ/biq-mcp` gets the exact same Opus 5.5 High + Opus Advisor PR review capability and headless safety without breaking self-hosted macOS/Linux CI runner invariants.

**Independent Test**: Can be independently tested by running `python -m ruff check src tests scripts` and `python -m pytest -q -m "not live_llm"` in `BasketIQ/biq-mcp` (`tests/test_workflows_and_exposure.py`).

**Acceptance Scenarios**:

1. **Given** `BasketIQ/biq-mcp`'s `.github/workflows/pr-review.yml`, **When** updated to `v1.2.0`, **Then** it configures `settings: '{"advisorModel": "opus"}'`, `--model claude-opus-5-5 --effort high --advisor opus --permission-mode default --allowedTools "Read,Write,Edit,MultiEdit,Grep,Glob,Bash" --disallowedTools "Agent,Task"`, synchronous foreground prompt text, and missing-verdict PR comment while retaining `[self-hosted, pick]`, `pick-runner`, `setup-self-hosted-env`, `WORK_TMP="$(mktemp -d)"`, and zero GNU `grep -P` calls.
2. **Given** `tests/test_workflows_and_exposure.py` in `BasketIQ/biq-mcp`, **When** `pytest -q -m "not live_llm"` runs, **Then** all BasketIQ runner portability and `v1.2.0` advisor contract tests pass.

---

### User Story 4 - `AntaresAndBharani/stock-manager-cli` Upgraded from Sonnet 5 to Opus 5.5 (High) + Opus Advisor (Priority: P1)

As a maintainer of `AntaresAndBharani/stock-manager-cli`, I want all 3 overload-retry attempts in `.github/workflows/pr-review.yml` upgraded from `claude-sonnet-5` to `claude-opus-5-5` (High) + Opus Advisor Mode with `--disallowedTools "Agent,Task"` and advisor prompt guidance in `.github/workflows/prompts/pr-review.md`, while preserving its read-only review security posture (`--permission-mode dontAsk`, `"Read" "Grep" "Glob" "Write"`, `review_output.json`, 3-attempt backoff, no `Bash`/`Edit`).

**Why this priority**: Upgrades the remaining legacy PR review pipeline to the requested Opus 5.5 (high) + Opus advisor pairing without weakening its strict read-only threat model for public PR diffs.

**Independent Test**: Can be independently tested by adding `tests/test_pr_review_workflow.py` and running `ruff check .` and `pytest` in `AntaresAndBharani/stock-manager-cli`.

**Acceptance Scenarios**:

1. **Given** `AntaresAndBharani/stock-manager-cli`'s `.github/workflows/pr-review.yml`, **When** `review_attempt_1`, `review_attempt_2`, and `review_attempt_3` are inspected, **Then** every attempt defines `settings: '{"advisorModel": "opus"}'`, `--model claude-opus-5-5 --effort high --advisor opus --permission-mode dontAsk --allowedTools "Read" "Grep" "Glob" "Write" --disallowedTools "Agent,Task"`, and synchronous foreground / advisor guidance while excluding `Bash` and `Edit`.
2. **Given** `.github/workflows/prompts/pr-review.md` in `stock-manager-cli`, **When** read by the reviewer, **Then** it includes `## Advisor Mode Guidance (Opus Advisor)` and `## Headless CI Execution Constraints` while preserving `pr_context.json`, `linked_issue.json`, and `review_output.json`.

---

### Edge Cases

- **Client Subagents vs. Server-Side Advisor Tool**: Blocking `Agent` and `Task` via `--disallowedTools "Agent,Task"` prevents client-side subagents from leaking out-of-band execution in headless CI, whereas the Anthropic server-side `advisor` tool (`advisor_20260301`) runs inside the Messages API turn and MUST remain permitted (never placed in `--disallowedTools`).
- **Telemetry / Feature-Flag Fetching on Ephemeral CI Runners**: Claude Code advisor mode requires Anthropic feature-flag fetching on Anthropic API / OAuth sessions; workflows MUST NOT set `DISABLE_TELEMETRY=1`, `CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC=1`, `CLAUDE_CODE_DISABLE_FEATURE_FLAGS=1`, or `CLAUDE_CODE_DISABLE_ADVISOR_TOOL=1`.
- **Same-Tier Pairing Validity**: Official Claude Code documentation (`https://code.claude.com/docs/en/advisor.md`) explicitly allows `Opus 5 or Opus 5.5` main model with `Opus 5 or later` (`opus`) as advisor for high-stakes independent verification; passing both `settings: '{"advisorModel": "opus"}'` and `--advisor opus` in `claude_args` ensures both `setupClaudeCodeSettings` (`~/.claude/settings.json`) and CLI flag precedence align.
- **Dirty Local Checkouts & Divergent Branches Across Sibling Repositories**: Applying changes via isolated temporary git worktrees rooted at fresh `origin/main` prevents touching active feature branches (`feat/004-chart-ux-timeframes`, `feat/008-mcp-app-widget-suite`) or uncommitted local work in sibling workspaces.
- **Registry Boundary**: `BasketIQ/biq-mcp` and `AntaresAndBharani/stock-manager-cli` MUST NOT be added to `gh-development-dashboard`'s 6-repo `architecture-registry.json`, preserving the `6/6 Up to Date` canonical dashboard count and existing `AntaresAndBharani/retro-fighter` `repoId` key.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: All 8 PR review workflows (`.github/workflows/pr-review.yml`) across `AntaresAndBharani/gh-development-dashboard`, `AntaresAndBharani/crosstrainingapp`, `AntaresAndBharani/kerberito`, `AntaresAndBharani/darwin-trader`, `Antares1980/retro-fighter`, `repo-examples/quant-trading-examples`, `BasketIQ/biq-mcp`, and `AntaresAndBharani/stock-manager-cli` MUST configure `anthropics/claude-code-action@v1` with `settings: '{"advisorModel": "opus"}'` and `--model claude-opus-5-5 --effort high --advisor opus`.
- **FR-002**: The 7 auto-fix PR review workflows (`gh-development-dashboard`, `crosstrainingapp`, `kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, `biq-mcp`) MUST use `--permission-mode default --allowedTools "Read,Write,Edit,MultiEdit,Grep,Glob,Bash" --disallowedTools "Agent,Task"` and synchronous foreground + advisor consultation prompt text.
- **FR-003**: All 5 `v1.0.0` auto-fix repositories (`kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, `biq-mcp`) MUST backport the `v1.1.0` `Fail when review produced no verdict` step with a PR failure comment and `exit 1` when `pr_review_output.json` is absent.
- **FR-004**: `AntaresAndBharani/stock-manager-cli` MUST upgrade all 3 overload-retry steps (`review_attempt_1`, `review_attempt_2`, `review_attempt_3`) in `.github/workflows/pr-review.yml` to `--model claude-opus-5-5 --effort high --advisor opus --permission-mode dontAsk --allowedTools "Read" "Grep" "Glob" "Write" --disallowedTools "Agent,Task"` plus `settings: '{"advisorModel": "opus"}'`, preserving its read-only tool boundary (no `Bash` or `Edit`) and `review_output.json` pipeline.
- **FR-005**: All 8 `.github/workflows/prompts/pr-review.md` files MUST document `## Advisor Mode Guidance (Opus Advisor)` (instructing consultation before complex architectural decisions, recurring errors, `CHANGES_REQUESTED` verdicts, and final verdict output) and `## Headless CI Execution Constraints` (forbidding `Agent`/`Task` subagents while explicitly permitting the server-side `advisor` tool).
- **FR-006**: `.github/workflows/claude.yml` MUST remain unmodified across all repositories.
- **FR-007**: `BasketIQ/biq-mcp`'s `.github/workflows/pr-review.yml` MUST preserve `[self-hosted, pick]`, `pick-runner`, `setup-self-hosted-env`, POSIX shell compatibility (zero GNU `grep -P`), and Rule 09 `WORK_TMP` temp isolation.
- **FR-008**: `gh-development-dashboard` MUST bump `architecture-registry.json`, `app/src/main/assets/architecture-registry.json` (byte-for-byte identical), `ArchitectureModels.kt`, `.specify/memory/constitution.md`, and `README.md` to standard version `1.2.0` (`lastUpdated: "2026-11-29"`), updating all 6 canonical tracked repositories to `syncedVersion: "1.2.0"` without adding `biq-mcp` or `stock-manager-cli`.
- **FR-009**: All 8 repositories MUST update (or add, for `stock-manager-cli`) automated static workflow contract tests verifying `v1.2.0` advisor configuration, headless constraints, and prompt guidance, plus `CHANGELOG.md` updates where `CHANGELOG.md` exists (`7` repositories).
- **FR-010**: Changes MUST be committed on isolated feature branches, pushed to GitHub, opened as 8 Pull Requests targeting `main`, and verified locally and remotely via CI checks.

### Key Entities

- **Standardized PR Review Workflow (`v1.2.0`)**: `.github/workflows/pr-review.yml` + `.github/workflows/prompts/pr-review.md` configured with Opus 5.5 High + Opus Advisor (`--model claude-opus-5-5 --effort high --advisor opus`, `settings: '{"advisorModel": "opus"}'`).
- **Canonical Architecture Registry (`v1.2.0`)**: `architecture-registry.json`, mirrored `app/src/main/assets/architecture-registry.json`, and `ArchitectureRegistry` in `ArchitectureModels.kt` tracking the 6 canonical repositories (`6/6 Up to Date`).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 8 out of 8 repositories (`100%`) with a Claude GitHub App PR review workflow implement Opus 5.5 High + Opus Advisor Mode with valid YAML syntax and matching prompt guidance.
- **SC-002**: 6 out of 6 canonical tracked repositories in `gh-development-dashboard` report `UP_TO_DATE` (`6/6 Up to Date`, `100%` compliance) at `standardVersion: "1.2.0"`.
- **SC-003**: 100% of local test suites and linters pass across all 8 repositories after final edits (Android JVM + Robolectric tests in `gh-development-dashboard`, PowerShell static tests in `crosstrainingapp`, Python unit/pytest/ruff suites in the 6 Python/Godot repositories).
- **SC-004**: 8 out of 8 Pull Requests targeting `main` are created cleanly without polluting existing local sibling working trees or feature branches.
- **SC-005**: Remote GitHub Actions checks pass on the opened Pull Requests without configuration/flag launch errors.

## Assumptions

- All 8 repositories already have valid Anthropic credentials configured in GitHub Actions secrets (`CLAUDE_CODE_OAUTH_TOKEN`, and additionally `ANTHROPIC_API_KEY` on `biq-mcp`), and none disable feature-flag fetching via `DISABLE_TELEMETRY=1` or `CLAUDE_CODE_DISABLE_ADVISOR_TOOL=1`.
- `anthropics/claude-code-action@v1` installs an up-to-date Claude Code CLI supporting `--advisor opus` and `advisorModel` in `~/.claude/settings.json` (`setup-claude-code-settings.ts` merges `INPUT_SETTINGS` into `~/.claude/settings.json`, and `parse-sdk-options.ts` forwards unrecognized flags like `--advisor` in `extraArgs` directly to the CLI).
- `Antares1980/retro-fighter` continues to use `AntaresAndBharani/retro-fighter` as its `repoId` key in `gh-development-dashboard`'s `architecture-registry.json` to preserve backward compatibility with existing tests and persisted Room entries.
