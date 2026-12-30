# Claude Plugin Standard (v1.4.0)

Canonical reference for the Claude Code plugin standard tracked by `architecture-registry.json` (`standardVersion: "1.4.0"`). It extends the v1.3.0 Claude Code Review standard (floating Sonnet High + Opus Advisor, headless CI hardening) and is implemented in `AntaresAndBharani/fractanomics-back`, `AntaresAndBharani/fractanomics-front`, and `AntaresAndBharani/x-account-skills`. This repository only records the version; the files below live in the implementing repositories. Architecture/infra context: [`architecture.md`](architecture.md).

## 1. Catalog Evaluation (`anthropics/claude-plugins-official`)

| Plugin | Decision | Reason |
| :--- | :--- | :--- |
| `code-review` | Adopted (back, front) | Multi-agent PR review complements `pr-review.yml`. |
| `pr-review-toolkit` | Adopted (back, front) | Specialized reviewers (tests, error handling, types, comments). |
| `security-guidance` | Adopted (back, front) | Pattern-based security checks on edits; configured headless (section 4). |
| `code-simplifier` | Adopted (back, front) | Simplification pass on changed code. |
| `claude-md-management` | Adopted (back, front) | Keeps repo `CLAUDE.md` accurate. |
| `feature-dev` | Adopted (back, front) | Structured feature workflow for `@claude` mentions. |
| `commit-commands` | Adopted (back, front) | Conventional commit / PR helpers. |
| `frontend-design` | Adopted (front only) | UI quality for the React/Vite frontend; not relevant to the Python backend. |
| `claude-security` GitHub Action | **Not adopted** | Rejects `CLAUDE_CODE_OAUTH_TOKEN` (needs an API key), is report-only (no remediation), and the repositories are public. |
| Remaining catalog plugins (LSP, MCP-integration, and other third-party entries) | Not adopted | No fit with the current stack or CI/headless constraints. |

## 2. Vendored Layout

Plugins are copied (not fetched at runtime) into each repository so CI is deterministic and reviewable:

```text
CLAUDE.md
.claude/
  claude-security-guidance.md
  plugins/
    .claude-plugin/marketplace.json   # local marketplace: fractanomics-official-plugins
    manifest.json                     # lock file (section 3)
    <plugin-name>/...                 # vendored upstream plugin sources
```

`claude.yml`, `pr-review.yml`, and `security-review.yml` use `anthropics/claude-code-action@v1` with `plugin_marketplaces: ./.claude/plugins` and a `plugins:` list.

## 3. `manifest.json` Lock

`.claude/plugins/manifest.json` pins the upstream commit SHA of `anthropics/claude-plugins-official` plus per-plugin metadata. The sync script never follows a floating ref, so every plugin change is an explicit, reviewable diff.

## 4. Headless Environment Guards (`security-guidance`)

CI runs are non-interactive, so the plugin is configured to avoid prompts and slow stop-time reviews:

| Variable | Value | Effect |
| :--- | :--- | :--- |
| `ENABLE_PATTERN_RULES` | `1` | Keep deterministic pattern-based edit checks. |
| `ENABLE_STOP_REVIEW` | `0` | Disable the stop-time LLM review (blocks headless runs). |
| `ENABLE_COMMIT_REVIEW` | `0` | Disable commit-time LLM review (duplicates PR review). |
| `ENABLE_CODE_SECURITY_REVIEW` | `0` | Disable all `security-guidance` LLM review hooks in headless CI. |

## 5. Why `pr-review.yml` Auto-Merge and `security-review.yml` Auto-Remediation Are Kept

The plugins **augment** the existing workflows rather than replace them:

- `pr-review.yml` owns the governance loop: exact-SHA CI gating, in-place auto-fix (`[skip pr-review]`), label governance, `needs-human-review` escalation, and squash-merge. It also deterministically blocks untrusted PR-head hook execution and auto-merge whenever `.claude/plugins/**/hooks/**` changes or `needs-human-review` is set. No plugin provides this.
- `security-review.yml` retains OAuth (`CLAUDE_CODE_OAUTH_TOKEN`) auto-remediation, which `claude-security` cannot do (report-only, no OAuth).

## 6. Weekly Update Workflow

`.github/workflows/update-claude-plugins.yml` runs on Sundays (`fractanomics-back` 05:00 UTC, `fractanomics-front` 05:20 UTC, `x-account-skills` 05:40 UTC; `security-review.yml` follows the same 20-minute stagger on Mon/Wed/Fri at 06:00/06:20/06:40 UTC) and `workflow_dispatch`. It runs the deterministic, stdlib-only `.github/workflows/scripts/sync_claude_plugins.py`, which re-vendors plugins from the latest upstream SHA and updates `manifest.json`. Changes go to a rolling PR on branch `chore/update-claude-plugins`. If any executable hook changes, the PR also gets the `needs-human-review` label, and `pr-review.yml` deterministically blocks automated review and auto-merge until a human approves. It uses `ORCHESTRATION_PAT` when set, falling back to `GITHUB_TOKEN` (no Anthropic secret needed).

## 7. Rollout Checklist for Other Repositories

1. Copy the plugin subset into `.claude/plugins/` (add `frontend-design` only for UI repos) and generate `manifest.json`.
2. Add `CLAUDE.md` and `.claude/claude-security-guidance.md`.
3. Wire `plugin_marketplaces: ./.claude/plugins` and `plugins:` into `claude.yml`, `pr-review.yml`, `security-review.yml`; set the section 4 env guards.
4. Add `update-claude-plugins.yml` and `sync_claude_plugins.py` with a staggered Sunday schedule.
5. Keep required secret `CLAUDE_CODE_OAUTH_TOKEN` (names only; never commit values).
6. Update `architecture-registry.json` (`syncedVersion: "1.4.0"`, `lastUpdated`) and the bundled asset in the same PR; update the repo's `docs/architecture.md`.
