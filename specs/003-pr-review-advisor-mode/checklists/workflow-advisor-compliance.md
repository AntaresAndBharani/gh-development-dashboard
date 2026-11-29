# Workflow Advisor Mode Compliance Checklist: Claude Opus 5.5 (High) + Opus Advisor Rollout (`v1.2.0`)

**Purpose**: Validate requirements quality, completeness, clarity, and cross-artifact alignment for `003-pr-review-advisor-mode`
**Created**: 2026-11-29
**Feature**: [spec.md](../spec.md)

**Note**: This custom checklist validates requirements-quality criteria (`CHK001`..`CHK018`) across `spec.md` and `plan.md`.
**Review Ownership**: All items were audited against `spec.md`, `plan.md`, `data-model.md`, and `contracts/pr-review-advisor-contract.md` and marked `[x]` after confirming zero gaps.

## Advisor Mode & CLI/Settings Requirements

- [x] CHK001 Are both `settings: '{"advisorModel": "opus"}'` and `--advisor opus` explicitly specified as required configuration across all 8 `pr-review.yml` workflows? [Completeness, Spec §FR-001]
- [x] CHK002 Are `--model claude-opus-5-5 --effort high` ordering and contiguity requirements clear so existing workflow contract regexes remain unambiguous? [Clarity, Plan §Technical Context]
- [x] CHK003 Are telemetry / feature-flag restrictions explicitly stated (forbidding `DISABLE_TELEMETRY`, `CLAUDE_CODE_DISABLE_ADVISOR_TOOL`, `CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC`, and `CLAUDE_CODE_DISABLE_FEATURE_FLAGS`)? [Completeness, Spec §Edge Cases]
- [x] CHK004 Is the distinction between prohibited client-side subagents (`--disallowedTools "Agent,Task"`) and the permitted server-side `advisor` tool explicitly documented? [Clarity, Spec §Edge Cases]

## Headless CI Hardening & Prompt Guidance

- [x] CHK005 Are all 5 `v1.0.0` repositories (`kerberito`, `darwin-trader`, `retro-fighter`, `quant-trading-examples`, `biq-mcp`) explicitly covered for `v1.1.0` headless CI hardening backport? [Completeness, Spec §FR-003]
- [x] CHK006 Is the fail-fast missing-verdict step requirement (posting a PR failure comment and exiting `1` when `pr_review_output.json` is missing) unambiguous, including adding the missing step in `darwin-trader`? [Completeness, Spec §FR-003]
- [x] CHK007 Are the required prompt sections (`## Advisor Mode Guidance (Opus Advisor)` and `## Headless CI Execution Constraints`) consistently specified for all 8 `.github/workflows/prompts/pr-review.md` files? [Consistency, Spec §FR-005]
- [x] CHK008 Is the exclusion of `.github/workflows/claude.yml` explicitly bounded as out-of-scope across all repositories? [Completeness, Spec §FR-006]

## Repository Variant Boundaries & Registry Parity

- [x] CHK009 Are `BasketIQ/biq-mcp`'s self-hosted runner (`[self-hosted, pick]`), `.pick-runner`, POSIX portability (zero GNU `grep -P`), and Rule 09 `WORK_TMP` isolation invariants explicitly protected? [Completeness, Spec §FR-007]
- [x] CHK010 Is `AntaresAndBharani/stock-manager-cli`'s upgrade from `claude-sonnet-5` to `claude-opus-5-5` + Opus advisor across all 3 retry attempts specified without relaxing `--permission-mode dontAsk` or its read/write-only tool boundary (no `Bash` or `Edit`)? [Completeness, Spec §FR-004]
- [x] CHK011 Are `BasketIQ/biq-mcp` and `AntaresAndBharani/stock-manager-cli` explicitly excluded from `gh-development-dashboard`'s 6-repo canonical `architecture-registry.json`? [Clarity, Spec §FR-008]
- [x] CHK012 Is byte-for-byte parity between root `architecture-registry.json`, `app/src/main/assets/architecture-registry.json`, and `ArchitectureModels.kt` at `standardVersion: "1.2.0"` (`6/6 Up to Date`, retaining `AntaresAndBharani/retro-fighter` `repoId`) unambiguously specified? [Consistency, Spec §FR-008]

## Verification, Hygiene & Rollout Gates

- [x] CHK013 Are static contract test updates (and creation of `tests/test_pr_review_workflow.py` in `stock-manager-cli`) specified for all 8 repositories? [Completeness, Spec §FR-009]
- [x] CHK014 Are `OUTDATED` compliance test coverage requirements preserved in `gh-development-dashboard` after bumping all 6 live registry entries to `1.2.0`? [Coverage, Spec §US1]
- [x] CHK015 Is isolated temporary git worktree execution (`git fetch origin` + `worktree add` off `origin/main` + cleanup) specified for all 7 sibling repositories to protect active branches and dirty checkouts? [Completeness, Spec §Edge Cases]
- [x] CHK016 Is explicit path staging (never `git add -A`) specified for `gh-development-dashboard` to protect untracked `.agents/` and `.specify/` files? [Completeness, Spec §US1]
- [x] CHK017 Are `CHANGELOG.md` updates under `## [Unreleased]` specified for all 7 repositories that maintain `CHANGELOG.md`? [Completeness, Spec §FR-009]
- [x] CHK018 Are measurable success criteria (`SC-001`..`SC-005`) aligned with local test verification and remote PR / CI validation across all 8 repositories? [Measurability, Spec §SC-001..SC-005]

## Notes

- Audited against `spec.md`, `plan.md`, `data-model.md`, and `contracts/pr-review-advisor-contract.md` on 2026-11-29; all 18 items passed (`[x]`).
