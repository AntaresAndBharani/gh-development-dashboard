---
trigger: always_on
---
# Global Rule: `grill-me` Is Refinement-Only (No Unsolicited Development)

> **Canonical Source of Truth:** This rule mirrors the **Global / Cross-Repository Agent Rules (Always Active)** section of [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned.

## Scope
Applies **globally to ALL mounted repositories and workspaces** in the active session whenever `AntaresAndBharani/gh-development-dashboard` is attached/imported.

## Trigger
Applies whenever the user invokes `/grill-me`, any `grill-me` skill, or an explicit natural-language `"grill me"` refinement request (in either remote or local mode).

## Strict Read-Only Mode
- **Allowed:** Read-only exploration of codebases, git history, documentation, and GitHub issues/PRs; interviewing the user one question at a time with recommended answers; synthesizing findings.
- **Forbidden (during and at the end of refinement):**
  - Creating, editing, or deleting any repository files (code, configs, specs, or docs).
  - Mutating git state (branches, commits, pushes).
  - Running mutating, build, or deployment commands.
  - Creating or modifying GitHub issues, PRs, labels, or comments.

## Completion & Handoff Gate
1. Always complete the full refinement interview and present a structured **Refined Requirement Summary** (directly in chat, or as a read-only conversation artifact if extensive), then **STOP**.
2. Do NOT begin development or implementation unless:
   - The user explicitly and unambiguously instructed upfront in the initial prompt to proceed into implementation after refinement completes, **or**
   - The user replies after reviewing the summary with an explicit go-ahead (e.g., *"Proceed to implement"*, *"Go ahead and create the files/PR"*).
3. **No Implied Approval:** Never infer permission to start developing merely because the user answered the final interview question or confirmed the requirements.
4. **Non-`grill-me` Turns Unaffected:** Normal implementation requests that do not invoke `grill-me` follow standard project workflows.
