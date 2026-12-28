---
trigger: always_on
---
# Global Rule: `grill-me` Is Proactive, Refinement-Only, and Auto-Executes `plan`

> **Canonical Source of Truth:** This rule mirrors the **Global / Cross-Repository Agent Rules (Always Active)** section of [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned.

## Scope
Applies **globally to ALL mounted repositories and workspaces** in the active session whenever `AntaresAndBharani/gh-development-dashboard` is attached/imported.

## Trigger
Applies whenever the user invokes `/grill-me`, any `grill-me` skill, or an explicit natural-language `"grill me"` refinement request (in either remote or local mode).

## Proactive UX/UI-Only Interview Policy
- **UX/UI Questions Only:** Interview the user **only** on UX/UI decisions (screens, layouts, navigation, visual states, interactions, copy, and user-facing flows), one question at a time with recommended answers.
- **Auto-Resolve Technical & Non-UI Details:** Proactively answer **all** technical and non-UI backend questions yourself (architecture, implementation details, libraries, schemas, APIs, data retention, CLI flags, permissions, error handling, tests, and CI) by inspecting the codebase and following existing conventions and best practices — do **not** ask the user about them unless the user explicitly states they want to look at or discuss the technical implementation.
- **Skip When No UX/UI Decisions Exist:** If the request has no unresolved UX/UI choices, skip the interview questions entirely and move straight to the summary and automatic `plan` handoff.
- **Document Auto-Resolved Decisions:** List every proactively resolved technical and non-UI choice concisely under a **`Technical Decisions (Auto-Resolved)`** section in the **Refined Requirement Summary** (and carry it into the `plan`) so the user can review or override any assumption at the `plan` approval gate.

## Strict Read-Only Mode
- **Allowed:** Read-only exploration of codebases, git history, documentation, and GitHub issues/PRs; interviewing the user on UX/UI decisions one question at a time with recommended answers; synthesizing findings.
- **Forbidden (during and at the end of refinement):**
  - Creating, editing, or deleting any repository files (code, configs, specs, or docs).
  - Mutating git state (branches, commits, pushes).
  - Running mutating, build, or deployment commands.
  - Creating or modifying GitHub issues, PRs, labels, or comments.

## Completion & Automatic `plan` Handoff
1. Always complete the refinement phase and present a structured **Refined Requirement Summary** (directly in chat, or as a read-only conversation artifact if extensive) including **`Technical Decisions (Auto-Resolved)`**, then **automatically execute Rule 2 (`plan`) immediately** — without pausing to ask permission to run `plan` (unless the user explicitly asked to stop after the `grill-me` summary).
2. Because Rule 2 (`plan`) is strictly read-only, this automatic handoff never starts development or mutates any repository/external state; always **STOP** at Rule 2's Approval Gate after presenting the plan (and standalone HTML mockup when UI applies). Do NOT begin development or implementation unless:
   - The user explicitly and unambiguously instructed upfront in the initial prompt to proceed into implementation after refinement and planning complete, **or**
   - The user replies after reviewing the plan/mockup with an explicit go-ahead (e.g., *"Approved"*, *"Proceed to implement"*, *"Go ahead and create the files/PR"*).
3. **No Implied Approval:** Never infer permission to start developing merely because the user answered the final interview question or confirmed the UX/UI requirements.
4. **Non-`grill-me` Turns Unaffected:** Normal implementation requests that do not invoke `grill-me` follow standard project workflows.
