# Interface Contract: Standardized PR Review Workflow (`v1.2.0` Opus 5.5 High + Opus Advisor)

**Feature**: `003-pr-review-advisor-mode` | **Date**: `2026-11-29`

## 1. Standard Auto-Fix Workflow Contract (7 Repositories)

Applies to: `gh-development-dashboard`, `crosstrainingapp`, `kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, and `biq-mcp` (with BasketIQ runner overlay).

### `.github/workflows/pr-review.yml`

1. **Claude Review Step**:
   - Step name: `Run PR Review & Auto-Fix (Claude Opus 5.5 High + Opus Advisor)`
   - Uses: `anthropics/claude-code-action@v1`
   - Required `with:` keys:
     - `settings: '{"advisorModel": "opus"}'`
     - `claude_args: '--model claude-opus-5-5 --effort high --advisor opus --permission-mode default --allowedTools "Read,Write,Edit,MultiEdit,Grep,Glob,Bash" --disallowedTools "Agent,Task"'`
     - `prompt:` explicitly instructs reading `.github/workflows/prompts/pr-review.md`, reviewing synchronously in the foreground (no subagents or background Bash tasks), consulting the server-side Opus advisor on complex architectural or blocking decisions, applying auto-fixes in the working tree, and writing `pr_review_output.json`.
   - No environment variables disabling feature-flag fetching (`DISABLE_TELEMETRY`, `CLAUDE_CODE_DISABLE_ADVISOR_TOOL`, `CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC`, `CLAUDE_CODE_DISABLE_FEATURE_FLAGS`).
2. **Fail-Fast Missing-Verdict Guard**:
   - Step `Fail when review produced no verdict` immediately follows `id: claude` (after `Clean up isolated review virtualenv` in `biq-mcp`).
   - Posts a PR warning comment via `gh pr comment "$PR_NUMBER" -R "$REPO" --body "⚠️ **PR Review Failed:** ..."` and exits `1`.
3. **Repository-Specific Overlays Preserved**:
   - `biq-mcp`: retains `[self-hosted, pick]`, `.pick-runner`, `setup-self-hosted-env`, `anthropic_api_key`, `WORK_TMP="$(mktemp -d)"` + `trap`, POSIX shell (`re.search` instead of `grep -P`).
   - `darwin-trader`: retains `CI_STATUS_JQ`, `--match-head-commit "$CURRENT_SHA"`, `merged=true/false`.

## 2. Read-Only 3-Attempt Retry Variant (`AntaresAndBharani/stock-manager-cli`)

### `.github/workflows/pr-review.yml`

- All 3 steps (`review_attempt_1`, `review_attempt_2`, `review_attempt_3`):
  - Step names: `Run PR Review (Claude Opus 5.5 High + Opus Advisor) — attempt 1|2|3`
  - Uses: `anthropics/claude-code-action@v1`
  - `settings: '{"advisorModel": "opus"}'`
  - `claude_args: '--model claude-opus-5-5 --effort high --advisor opus --permission-mode dontAsk --allowedTools "Read" "Grep" "Glob" "Write" --disallowedTools "Agent,Task"'`
  - Preserves read-only security posture (no `Bash` or `Edit`), 5-minute overload retry backoff (`OVERLOAD_RETRY_DELAY_SECONDS: 300`), and `review_output.json` output contract.

## 3. Prompt Contract (`.github/workflows/prompts/pr-review.md` — All 8 Repositories)

Each repository's prompt MUST include:
1. Updated role header naming **Claude Opus 5.5, High Effort + Opus Advisor** (except `stock-manager-cli`, which uses Staff Software Architect & Lead Security Reviewer + Opus Advisor guidance).
2. **`## Advisor Mode Guidance (Opus Advisor)`**:
   - Explicitly instructs consulting the server-side `advisor` tool before committing to complex architectural assessments, before finalizing blocking `CHANGES_REQUESTED` verdicts, when hitting recurring test/auto-fix errors, and as an independent sanity check before writing `pr_review_output.json` (or `review_output.json` in `stock-manager-cli`).
   - Clarifies that the server-side `advisor` tool runs inside the Anthropic Messages API turn and is explicitly permitted, unlike client-side subagents.
3. **`## Headless CI Execution Constraints`**:
   - Prohibits spawning client-side subagents (`Agent` / `Task`) or `run_in_background: true` Bash tasks.
   - Requires finishing the final turn by writing valid JSON to `pr_review_output.json` (or `review_output.json` in `stock-manager-cli`).

## 4. Interactive Workflow Invariant (`.github/workflows/claude.yml`)

- `.github/workflows/claude.yml` MUST NOT be modified in any repository.
