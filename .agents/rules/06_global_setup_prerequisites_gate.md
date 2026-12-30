---
trigger: always_on
---

# Global Rule: Pre-Implementation Setup & Prerequisites Gate

> **Canonical Source of Truth:** This rule mirrors **Section 7** of the **Global / Cross-Repository Agent Rules (Always Active)** in [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned while staying under the 24 KB per-file limit.

## Scope
Applies **globally to ALL mounted repositories and workspaces** (in both remote and local modes), across both planned (`/plan` / `/grill-me`) and direct implementation requests.

## Trigger
Applies **before writing or modifying any repository files** whenever a proposed solution requires **any additional setup outside code and git**, including:
- External portals or third-party accounts (API keys/tokens, OAuth apps, webhooks, report/query configurations, billing/plan settings).
- Cloud or CI/CD prerequisites (Secret Manager secrets, IAM roles/bindings, buckets, databases, environment variables, GitHub repository secrets/variables, DNS/domains).
- Local or manual runtime steps (local daemons/gateways, system tool installs, interactive 2FA/CLI logins, one-time bootstrap or seed scripts).

## Mandatory Pre-Implementation Clarity Gate
1. **Surface Setup Prominently in Plain Language:** Never bury required manual or external setup inside technical notes or deep implementation steps. Present a dedicated **`Required Setup & Prerequisites`** section upfront that clearly explains:
   - **What** must be set up (step-by-step in plain language) and **where** (external portal, cloud console/CLI, GitHub, or local machine);
   - **Whether any local client, daemon, or recurring manual action is needed** (explicitly say *"No local client or recurring setup needed"* when cloud-only, or state rotation/expiry schedules such as annual token renewal);
   - **Who does what and when** (what the agent automates vs. what requires your manual action, and whether it is needed before deployment or only on first use).
2. **Confirm Clarity Before Implementing:**
   - **Inside Rule 2 (`plan`):** Include **`Required Setup & Prerequisites`** as a prominent top-level section in the plan so setup and implementation are reviewed and confirmed together at the Approval Gate.
   - **On direct implementation requests (no `/plan`):** Pause briefly before editing files to present **`Required Setup & Prerequisites`**, answer any questions, and wait for your confirmation that the setup is clear and acceptable before writing code.
3. **Clean Skip When Zero Extra Setup Exists:** If a task needs no external, cloud, secret, or local setup beyond existing repo workflows, write `Required Setup & Prerequisites: None` in plans or proceed directly on normal coding requests without extra friction.
