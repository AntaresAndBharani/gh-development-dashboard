# Data Model: Architecture Registry `v1.2.0` & Workflow Compliance Metadata

**Feature**: `003-pr-review-advisor-mode` | **Date**: `2026-11-29`

## Entities in `gh-development-dashboard`

### 1. `ArchitecturePracticeSpec` / `ArchitectureRegistryDocument` (`architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, `ArchitectureModels.kt`)

| Field | `v1.1.0` Value | `v1.2.0` Value | Validation Rule |
|-------|----------------|----------------|-----------------|
| `practiceId` | `"claude-code-review"` | `"claude-code-review"` | Unchanged |
| `practiceName` | `"Claude Code Review"` | `"Claude Code Review"` | Unchanged |
| `description` | `v1.1.0` description | Standardized AntaresAndBharani Claude Opus 5.5 High + Opus Advisor GitHub App architecture (`v1.2.0`) | Must describe advisor mode + headless hardening |
| `standardVersion` | `"1.1.0"` | `"1.2.0"` | Semantic version matching all 6 canonical repos |
| `lastUpdated` | `"2026-11-21"` | `"2026-11-29"` | ISO-8601 `YYYY-MM-DD` |
| `requiredFiles` | `claude.yml`, `pr-review.yml`, `prompts/pr-review.md` | Same 3 paths | Must remain exact 3-file list |

### 2. `RepoArchitectureEntry` (`repositories` array — 6 canonical repositories)

All 6 canonical repositories transition to `syncedVersion: "1.2.0"` and `lastUpdated: "2026-11-29"`, keeping `implemented = true` and `ComplianceState.UP_TO_DATE` (`6/6 Up to Date`, `100%`):

| `repoId` | `owner` | `repo` | Prior Version | Target Version | Notes Highlight |
|----------|---------|--------|---------------|----------------|-----------------|
| `AntaresAndBharani/crosstrainingapp` | `AntaresAndBharani` | `crosstrainingapp` | `1.1.0` | `1.2.0` | Polls `'PR CI & Test Verification'` on `CURRENT_SHA`; Opus 5.5 High + Opus Advisor (`v1.2.0`) + headless CI hardening |
| `AntaresAndBharani/retro-fighter` | `AntaresAndBharani` | `retro-fighter` | `1.0.0` | `1.2.0` | Polls `'CI'` on `CURRENT_SHA`; Opus 5.5 High + Opus Advisor (`v1.2.0`) + headless CI hardening backport |
| `AntaresAndBharani/darwin-trader` | `AntaresAndBharani` | `darwin-trader` | `1.0.0` | `1.2.0` | Polls `'CI'` on `CURRENT_SHA`; Opus 5.5 High + Opus Advisor (`v1.2.0`) + headless CI hardening backport |
| `AntaresAndBharani/gh-development-dashboard` | `AntaresAndBharani` | `gh-development-dashboard` | `1.1.0` | `1.2.0` | Polls `'CI'` on `CURRENT_SHA`; Opus 5.5 High + Opus Advisor (`v1.2.0`) + headless CI hardening |
| `AntaresAndBharani/kerberito` | `AntaresAndBharani` | `kerberito` | `1.0.0` | `1.2.0` | Polls `'CI'` on `CURRENT_SHA`; Opus 5.5 High + Opus Advisor (`v1.2.0`) + headless CI hardening backport |
| `repo-examples/quant-trading-examples` | `repo-examples` | `quant-trading-examples` | `1.0.0` | `1.2.0` | Polls `'CI'` on `CURRENT_SHA`; Opus 5.5 High + Opus Advisor (`v1.2.0`) + headless CI hardening backport |

### 3. Registry Parity Invariants
- Root `architecture-registry.json` and `app/src/main/assets/architecture-registry.json` MUST be byte-for-byte identical.
- `ArchitectureRegistry.DEFAULT_PRACTICE` and `ArchitectureRegistry.LIVE_REPOSITORIES` in `app/src/main/java/com/example/domain/ArchitectureModels.kt` MUST match the JSON files field-for-field.
- `BasketIQ/biq-mcp` and `AntaresAndBharani/stock-manager-cli` are governed by the rollout spec but intentionally excluded from the 6-repo `gh-development-dashboard` registry.
