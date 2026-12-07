---
trigger: always_on
---
# Global Rule: Repository Architecture & Infrastructure Diagram Standard (`docs/architecture.md`)

> **Canonical Source of Truth:** This rule mirrors the **Global / Cross-Repository Agent Rules (Always Active)** section of [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned.

## Scope
Applies **globally to ALL mounted repositories and workspaces** in the active session whenever `AntaresAndBharani/gh-development-dashboard` is attached/imported (in both remote and local modes). Every repository maintains a single canonical architecture & infrastructure document at `docs/architecture.md`, linked prominently from the repository's `README.md`.

## Standard Format & Required Structure
Each repository's `docs/architecture.md` MUST be a single Markdown file combining GitHub-compatible Mermaid `flowchart` diagrams (`subgraph` boundaries, quoting node labels containing parentheses, brackets, or colons, and avoiding raw HTML tags) with structured Markdown tables:

1. **Overview:** Brief repository purpose and core tech stack.
2. **View 1 — Runtime & Cloud Infrastructure:**
   - **Mermaid Diagram:** Application/service boundaries, on-device/local storage and platform subsystems, cloud compute/databases, external APIs/SDKs, bridges, and operational guardrails.
   - **System & Infrastructure Inventory:** Table with columns `System` | `Hosting / Provider` | `Auth / Secret Names` *(names only — never values)* | `Guardrails / Notes` | `Purpose`.
   - **Functionality → System Call Matrix:** Table with columns `Functionality / User Flow` | `Entry Point` *(key symbol or file)* | `Target System` | `When Called / Trigger` | `Purpose` at feature/user-flow granularity with key entry-point symbols or files (avoiding noisy class-by-class UML churn).
3. **View 2 — Delivery & Dev/AI Automation Infrastructure:**
   - **Mermaid Diagram:** CI/CD GitHub Actions workflows, automated PR review, release pipelines, and local SDLC/deploy scripts.
   - **Automation & Pipeline Matrix:** Table with columns `Workflow / Script` | `Trigger / Schedule` | `External Systems Called` | `Purpose`.

## Update Trigger Policy (Trigger-Based with Explicit Attestation)
- **Mandatory Update:** Update `docs/architecture.md` in the same branch/PR whenever a change adds, removes, or modifies any external or internal system/service, database/storage schema or store, external API/SDK, auth/secret/config dependency, feature call-site or trigger, background job/service, or CI/automation workflow/script (or when bootstrapping a repository missing `docs/architecture.md` on a PR touching infrastructure/systems).
- **Clean Skip:** Skip updating `docs/architecture.md` (to avoid churn) on pure UI styling, copy edits, or internal refactors that do not alter system interactions, entry points, or automation.
- **Explicit Attestation:** Every implementation plan (Rule 2) and PR description (Rule 3) MUST declare `Architecture Impact: Updated docs/architecture.md (<summary>)` or `Architecture Impact: None`.

## Security, Hygiene & Read-Only Gate Preservation
- Reference secret, token, and key **names only** (environment variables, Secret Manager names, GitHub Secret names) — never commit secret values, tokens, private keys, or machine-specific local paths.
- Keep `docs/architecture.md` encoded as UTF-8 without BOM with LF line endings.
- This rule never overrides Rule 1 (`grill-me`) or Rule 2 (`plan`) read-only/stop gates; diagram updates occur only during authorized implementation turns.
