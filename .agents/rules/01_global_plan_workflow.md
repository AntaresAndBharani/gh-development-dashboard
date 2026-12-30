---
trigger: always_on
---
# Global Rule: `plan` Requires Research, UI Mockup (When Applicable), and Approval Gate

> **Canonical Source of Truth:** This rule mirrors the **Global / Cross-Repository Agent Rules (Always Active)** section of [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned.

## Scope
Applies **globally to ALL mounted repositories and workspaces** in the active session whenever `AntaresAndBharani/gh-development-dashboard` is attached/imported.

## Trigger
Applies whenever the user invokes `/plan`, any `plan` skill, user-requested Plan mode, or an explicit natural-language planning request (e.g., *"create a plan"*, *"plan how to..."*) in either remote or local mode, **and automatically upon completion of a Rule 1 (`grill-me`) session**. Does not trigger on normal implementation requests (even when an agent harness uses an internal plan-then-execute phase) or when `"plan"` appears only as a domain noun (e.g., *"workout plan"*, *"training plan"*).

## Mandatory Planning Workflow
1. **Step 1 — `research` Subagent & Consistency Audit:** Always invoke a `research` subagent first on every plan to inspect existing functionality before proposing changes, falling back to direct read-only inspection only if subagents are unavailable in the runtime (and running any needed read-only GitHub/network lookups from the main agent since `research` runs offline). When the target repository contains `docs/architecture.md`, inspect it during research to ground system boundaries, call sites, and operational guardrails. For UI changes, audit all affected and sibling screens, shared components, navigation flows, state/loading/empty/error patterns, and theming/accessibility to ensure consistent functionality across screens. For non-UI repositories or tasks (CLIs, APIs, scripts, workflows, rules, skills), audit sibling modules, entrypoints, and repository conventions for equivalent consistency.
2. **Step 2 — Structured Step-by-Step Plan:** Present the step-by-step plan directly in chat (or as a read-only conversation artifact if extensive) with concise standard sections: **Research & Consistency Findings**, **Required Setup & Prerequisites** (plain-language summary of any external portal, cloud/secret, CI, or local/recurring setup required per Rule 7 — or `None`), **Scope & Affected Files** (including intentionally untouched areas), **Architecture Impact** (`Architecture Impact: Updated docs/architecture.md (<summary>)` — listing `docs/architecture.md` updates as an explicit implementation step whenever Rule 4 triggers apply — or `Architecture Impact: None`), **Technical Decisions (Auto-Resolved)** (when chained from Rule 1 `grill-me`, so the user can override assumptions before approving), **Step-by-Step Implementation Plan**, **Verification Plan**, and **Mockup Link / Open Questions** (when applicable).
3. **Step 3 — Standalone `generative_ui` HTML Mockup (When Applicable):** Required whenever the plan adds or meaningfully changes user-facing UI (screens, components, layouts, charts, dialogs/sheets, or visual states); skip for purely non-UI tasks (domain/data/DB, CLI/scripts, CI workflows, docs, rules) unless the user explicitly requests a visual. Deliver as a **standalone** `.html` conversation artifact via the `generative_ui` skill (saved only in the conversation artifact directory — never inside any repository, and not embedded inline via `<agent-embed>`) with interactive state controls covering at minimum **Populated**, **Empty**, and **Error** states — plus **Loading** when async data/sync applies, and a **screen switcher** when multiple screens change. If `generative_ui` is unavailable in the runtime (e.g., headless/text-only CLI), explicitly note the limitation and include a structured text state matrix (**Populated**, **Empty**, **Error**, and **Loading** when applicable) in the plan instead.

## Strict Read-Only Mode (Until Approved)
- **Allowed:** Read-only exploration of codebases, git history, documentation, and GitHub issues/PRs; invoking a read-only `research` subagent; creating read-only conversation artifacts in the conversation artifact directory (the standalone `generative_ui` HTML mockup and an optional plan markdown artifact).
- **Forbidden (prior to explicit user approval):**
  - Creating, editing, or deleting any repository files (including code, configs, specs, or docs).
  - Mutating git state (branches, commits, pushes).
  - Running mutating, build, or deploy commands.
  - Creating or modifying GitHub issues, PRs, labels, or comments.

## Completion & Approval Gate
1. Always complete Steps 1–3 and present the plan (and standalone HTML mockup when UI applies), then **STOP** and wait for approval before modifying any repository files.
2. Do NOT begin development or implementation unless:
   - The user explicitly and unambiguously instructed upfront in the initial prompt to plan and proceed directly into implementation without waiting, **or**
   - The user replies after reviewing the plan/mockup with an explicit go-ahead (e.g., *"Approved"*, *"Proceed to implement"*, *"Go ahead and create the files/PR"*). Once approved, standard project implementation, testing, and PR workflows apply.
3. **Iterative Revisions (No Implied Approval):** If the user replies with feedback, revision requests, or follow-up questions about the plan or mockup, remain in strict read-only planning mode, update the plan/mockup accordingly, and **STOP** again until explicit approval is given.
4. **Sequencing with `grill-me` & Non-`plan` Turns:** When Rule 1 (`grill-me`) finishes, automatically execute this `plan` workflow immediately (no intermediate pause before planning), carrying the **Refined Requirement Summary** and its **`Technical Decisions (Auto-Resolved)`** section into Steps 1–3, and still **STOP** at this rule's read-only Approval Gate before modifying any repository files (unless the user explicitly asked to stop after the `grill-me` summary). Normal implementation requests that do not ask for planning follow standard project workflows.
