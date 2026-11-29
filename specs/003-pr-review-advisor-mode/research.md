# Research: Claude Opus 5.5 (High) + Opus Advisor Mode in GitHub Actions PR Review

**Feature**: `003-pr-review-advisor-mode` | **Date**: `2026-11-29`

## Research Tasks & Findings

### 1. Advisor Mode Configuration in Claude Code (`https://code.claude.com/docs/en/advisor.md`, `settings-reference.md`, `env-vars.md`)
- **Decision**: Configure both `settings: '{"advisorModel": "opus"}'` and `--advisor opus` right after `--model claude-opus-5-5 --effort high` in `claude_args` across all 8 `pr-review.yml` workflows.
- **Rationale**:
  - Per `code.claude.com/docs/en/advisor.md` ("Choose an advisor model"), an advisor must rank at or above the main model. For `Opus 5 or Opus 5.5` (`claude-opus-5-5`), accepted advisors are `Fable` or `Opus 5 or later` (`opus`). Under "Common model pairings", `Opus main + Opus advisor` is explicitly supported for high-stakes tasks where an independent second opinion matters more than cost.
  - Per `settings-reference.md`, `advisorModel` accepts `"opus"` (alias resolving to Claude Code's current Opus default) and `"--advisor"` takes per-session precedence over `advisorModel`.
  - Per `env-vars.md`, advisor mode on Anthropic API / OAuth sessions relies on remote feature-flag fetching, which fails if `DISABLE_TELEMETRY=1`, `CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC=1`, `CLAUDE_CODE_DISABLE_FEATURE_FLAGS=1`, or `CLAUDE_CODE_DISABLE_ADVISOR_TOOL=1` are set. None of the 8 workflows set any of these variables.
- **Alternatives Considered**:
  - *Only `settings: '{"advisorModel": "opus"}'` without `--advisor opus`*: Works via `~/.claude/settings.json`, but `--advisor opus` makes the pairing self-documenting directly in `claude_args` and overrides any stale runner/repo settings.
  - *Only `--advisor opus` without `settings`*: Setting both guarantees compatibility with both SDK option forwarding and `~/.claude/settings.json` inspection.

### 2. `anthropics/claude-code-action@v1` Parameter Propagation (`base-action/src/`)
- **Decision**: Pass `settings: '{"advisorModel": "opus"}'` via action `with:` input and `--advisor opus` via `claude_args`.
- **Rationale**:
  - Inspected `anthropics/claude-code-action@v1` source directly:
    - `base-action/src/setup-claude-code-settings.ts` reads `INPUT_SETTINGS` (`inputs.settings`), parses it as JSON, and writes it to `~/.claude/settings.json` before invoking Claude Code.
    - `base-action/src/parse-sdk-options.ts` parses `INPUT_CLAUDE_ARGS` using `shell-quote`. Recognized top-level flags (`--model`, `--max-turns`, `--allowedTools`, `--disallowedTools`, `--add-dir`, `--setting-sources`) map to dedicated SDK options, while all remaining flags (including `--effort` and `--advisor`) are forwarded verbatim in `sdkOptions.extraArgs` (`{ advisor: "opus", effort: "high", ... }`) to the Claude Code CLI subprocess.
    - Note on `claude_args` token parsing: keeping `--model claude-opus-5-5 --effort high` contiguous followed by `--advisor opus` ensures existing substring/regex workflow tests across all repositories continue to match `--model claude-opus-5-5 --effort high` while explicitly matching `--advisor opus`.

### 3. Headless CI Hardening & Server-Side Advisor Tool Compatibility
- **Decision**: Combine `--permission-mode default --disallowedTools "Agent,Task"` with server-side Opus advisor (`advisor_20260301`) and explicitly document the distinction in `.github/workflows/prompts/pr-review.md`.
- **Rationale**:
  - Blocking `Agent` and `Task` prevents client-side subagents and background tasks (`run_in_background: true`) from leaving orphaned processes that terminate headless `claude-code-action` runs before `pr_review_output.json` is written.
  - Per `platform.claude.com/docs/en/agents-and-tools/tool-use/advisor-tool.md`, the advisor runs server-side inside Anthropic's Messages API (`server_tool_use` / `advisor_tool_result`, type `advisor_20260301`, name `"advisor"`) within the synchronous API request — it is NOT a client-side `Agent` or `Task` subagent and does not spawn background shell tasks. Never add `advisor` to `--disallowedTools`.
- **Alternatives Considered**:
  - *Allowing `Agent` / `Task`*: Rejected because headless `claude-code-action@v1` v1.1.0 hardening explicitly disallowed `Agent,Task` after background/subagent runs exited without writing `pr_review_output.json`.

### 4. Repository Portfolio & Variant Mapping (8 Repositories)
- **Decision**: Roll out `v1.2.0` across all 8 repositories having `.github/workflows/pr-review.yml`, preserving repository-specific constraints:
  1. `AntaresAndBharani/gh-development-dashboard` (`v1.1.0` -> `v1.2.0`) + canonical Architecture Registry bump (`1.1.0` -> `1.2.0`, `6/6 Up to Date`).
  2. `AntaresAndBharani/crosstrainingapp` (`v1.1.0` -> `v1.2.0`).
  3. `AntaresAndBharani/kerberito` (`v1.0.0` -> `v1.2.0` with `v1.1.0` headless hardening backport).
  4. `AntaresAndBharani/darwin-trader` (`v1.0.0` -> `v1.2.0` with `v1.1.0` headless hardening backport + inserting missing `Fail when review produced no verdict` step).
  5. `Antares1980/retro-fighter` (`v1.0.0` -> `v1.2.0` with `v1.1.0` headless hardening backport; registry retains existing `repoId: "AntaresAndBharani/retro-fighter"`).
  6. `repo-examples/quant-trading-examples` (`v1.0.0` -> `v1.2.0` with `v1.1.0` headless hardening backport).
  7. `BasketIQ/biq-mcp` (`v1.0.0` -> `v1.2.0` with `v1.1.0` headless hardening backport, preserving `[self-hosted, pick]`, `pick-runner`, `setup-self-hosted-env`, POSIX shell rules, and Rule 09 `WORK_TMP`; excluded from 6-repo dashboard registry).
  8. `AntaresAndBharani/stock-manager-cli` (legacy `claude-sonnet-5` -> `claude-opus-5-5` high + Opus advisor + `--disallowedTools "Agent,Task"` across all 3 overload-retry steps, preserving `--permission-mode dontAsk`, `"Read" "Grep" "Glob" "Write"`, `review_output.json`, and no `Bash`/`Edit`; excluded from 6-repo dashboard registry).
- **Rationale**: User confirmed in Phase 1 `/grill-me` that all 8 repositories are in scope, `v1.1.0` headless hardening should be backported to the 5 `v1.0.0` repos, `stock-manager-cli` keeps its 3-attempt read-only structure, `.github/workflows/claude.yml` remains unchanged, and `gh-development-dashboard`'s registry stays at 6 canonical repos (`6/6 Up to Date`).
