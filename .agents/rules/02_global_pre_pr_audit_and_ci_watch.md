---
trigger: always_on
---
# Global Rule: Pre-PR Independent Audit & CI Watch Gate

> **Canonical Source of Truth:** This rule mirrors the **Global / Cross-Repository Agent Rules (Always Active)** section of [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned.

## Scope
Applies **globally to ALL mounted repositories and workspaces** in the active session whenever `AntaresAndBharani/gh-development-dashboard` is attached/imported.

## Trigger & Exemptions
Applies before opening any Pull Request across all mounted repositories (in both remote and local modes), including small code, config, rule, or documentation changes. Exempt **only** for:
1. Headless CI review jobs where subagents are disallowed (e.g., `pr-review.yml` / `prompts/pr-review.md` running with `--disallowedTools "Agent,Task"`),
2. Non-interactive scheduled pipeline tasks (e.g., `scripts/local-pipeline/*.ps1` running `.antigravity/tasks/*.md` prompts headlessly via `--print`) that open or update a PR and then exit, deferring review, fixes, and merge to the separate `PR Review` step, or
3. Explicit user-requested skip or draft-only PRs.

This rule applies only during authorized implementation and PR workflows, complements each repository's required local verification suite and restrictions (such as no-emulator/no-E2E rules), and never overrides Rule 1 (`grill-me`) or Rule 2 (`plan`) read-only/stop gates.

## Fresh Read-Only Subagent & Handoff Brief
After the target repository's local verification passes and before pushing or opening the PR, spawn a fresh read-only subagent (`research` in Antigravity, inheriting the active model) with a self-contained handoff brief (running any needed read-only GitHub/network lookups from the main agent since `research` runs offline) containing:
1. The approved plan or specification (from Rule 2 `plan`, Spec-Kit, or `/grill-me` summary — falling back to the user's explicit prompt and linked issue criteria when no formal plan artifact exists) plus any explicit "intentionally untouched" production invariants;
2. The exact base ref (e.g., `origin/main`) and full diff scope (committed and any staged/working-tree edits), ensuring zero unverified edits slip in between audit and push;
3. The exact local verification commands executed (tests, lint, build, scripts) with real results and exit status;
4. An explicit instruction to read surrounding untouched production code and callers outside the diff.

Only if the active runtime truly lacks subagent support may you run the identical 4-pillar audit inline, and you MUST explicitly flag `Subagent unavailable — inline fallback audit` in the PR description.

## 4-Pillar Audit Contract & Severity Triage
The auditor MUST evaluate all four pillars and classify findings strictly as **`BLOCKING`** (real bugs, unintended production regressions, plan mismatches, critical missing edge cases, or broken/weakened verification) vs. **`NON-BLOCKING`** (optional or stylistic nits):
1. **Plan & Intent Fidelity / Scope Discipline:** Confirm every planned requirement is wired end-to-end with no silent omissions, dead wiring, or unintended scope creep. Verify `docs/architecture.md` freshness against the diff per Rule 4: a missing or stale `docs/architecture.md` update when runtime/cloud systems, storage, APIs/SDKs, auth/secret dependencies, feature call sites/triggers, background jobs/services, or CI/automation workflows changed is a **`BLOCKING`** finding.
2. **Blast Radius & Production Regression Trace:** Read beyond the diff to trace untouched callers, consumers, shared state/models, schemas/migrations, API/serialization/CLI contracts, configs, and CI workflows to verify existing production functionality is not inadvertently altered or broken.
3. **Real Bugs, Edge Cases & Hygiene:** Check null/empty/boundary/error states, concurrency/lifecycle races, backward compatibility, encoding/line-ending hygiene (UTF-8 without BOM, LF), and ensure zero committed secrets or machine-specific paths.
4. **Verification & Test Integrity:** Confirm verification ran against the final diff, no existing test assertions were weakened, deleted, or skipped to force green, and tests genuinely exercise changed behavior and regression boundaries.

## Remediation, Bounded Re-Audit & Escalation Gate
1. Fix all `BLOCKING` findings and re-run affected local verification (`NON-BLOCKING` nits do not block PR creation).
2. If fixes alter production logic, behavior, or configuration (beyond trivial typo/comment edits), run **1 focused fresh re-audit** on the updated diff, capped at **2 audit rounds total** (initial audit + 1 re-audit).
3. **STOP and escalate to the user** before opening the PR if (a) an audit surfaces an unplanned production-behavior tradeoff or requirement ambiguity, or (b) `BLOCKING` findings still remain after round 2.

## PR Description Transparency
Every PR body MUST include a concise **Pre-PR Audit & Blast-Radius** block documenting:
1. **Behavioral Delta:** What behavior changed vs. intentionally untouched production areas/callers verified;
2. **Audit Outcome:** Audit verdict, round count (or inline fallback flag), and `BLOCKING` findings fixed;
3. **Residual Risks / Assumptions:** Any remaining assumptions, verification limits, or `None`;
4. **Architecture Impact:** `Updated docs/architecture.md (<summary>)` or `None`.

## Post-PR CI & Automated Review Watch
After opening the PR, monitor all configured remote checks (`CI` workflows and automated `PR Review`, where present) against the live PR `HEAD` commit SHA (`gh pr checks` / `gh run watch`) until terminal completion:
1. If `CI` fails or automated `PR Review` posts `CHANGES_REQUESTED`, diagnose logs/comments, fix, re-verify locally (running a quick fresh re-audit if production logic changed), push, and re-watch — capped at **2 post-PR fix cycles** before escalating to the user.
2. Respect automated `pr-review.yml` in-place auto-fix commits (`[skip pr-review]`): do not push conflicting commits mid-review or force-push over them (pull/rebase cleanly before adding follow-up commits), and treat a clean automated merge as terminal success.
3. If a repository has no CI workflows configured, verify via `gh pr checks` and report clearly rather than hanging.
