---
trigger: always_on
---
# Global Rule: BasketIQ Functional Changelog Gate (`BasketIQ/*` Scope Only)

> **Canonical Source of Truth:** This rule mirrors **Section 5** of the **Global / Cross-Repository Agent Rules (Always Active)** in [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned. The BasketIQ-side canonical source is `BasketIQ/basketiq-wow/rules/15-functional-changelog.md`.

## Scope
Applies **only** when working inside `BasketIQ/*` repositories (never affects non-BasketIQ repositories such as `AntaresAndBharani/*`).

## Mandatory Workflow
1. **Pre-Implementation Gate:** Before writing code on any `BasketIQ/*` implementation task (unless the user already answered Yes/No in the prompt), ask whether the change should be added to the Functional Changelog on `private.chispahoop.com/changelog`. Recommend **`No`** for pure internal refactors, CI/runner updates, test-only changes, ingress probes, or docs-only edits.
2. **Capture Intent (If `Yes`):** Confirm whether to create a **new entry** or **append PR(s) to an existing entry**, and align on the user-facing impact.
3. **Update & Link PRs:** As soon as the implementation PR(s) are opened, draft jargon-free **Spanish (`es`) and English (`en`)** user-facing `title` and `description` copy (zero internal endpoints, classes, or env vars) and open a lightweight PR in `BasketIQ/biq-app-cfg` creating/updating `changelog/entries/<YYYY-MM-DD>-<slug>.json` (default `status: "staging"` unless already live in production) listing every related `BasketIQ/*` PR URL. Validate with `python3 ops/changelog/build.py changelog/entries --check`. After merge, publish via a `v-changelog-<sha>` tag (`engine/changelog/` GCS prefix).
4. **PR Attestation:** Include `Functional Changelog: Added (<entry-id> / BasketIQ/biq-app-cfg#<pr>)` or `Functional Changelog: N/A (<reason>)` in every `BasketIQ/*` implementation PR description.
5. **Production Promotion:** Whenever a feature or release is promoted to production, remind or update the matching `biq-app-cfg` entry `status` from `"staging"` to `"production"`.
