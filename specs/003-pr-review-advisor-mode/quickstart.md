# Quickstart Validation Guide: PR Review Opus 5.5 High + Opus Advisor Rollout (`v1.2.0`)

**Feature**: `003-pr-review-advisor-mode` | **Date**: `2026-11-29`

## Local Verification Commands Per Repository

1. **`AntaresAndBharani/gh-development-dashboard`**
   ```powershell
   .\gradlew.bat testDebugUnitTest --no-daemon
   .\gradlew.bat assembleDebug --no-daemon
   ```
   - Verifies registry parity, `6/6 Up to Date` at `v1.2.0`, `ArchitectureComplianceTest`, `ProjectRepositoryTest`, `DashboardViewModelTest`, `ArchitectureComplianceUiTest`, and static workflow contract checks.

2. **`AntaresAndBharani/crosstrainingapp`**
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File ./scripts/tests/Invoke-ScriptTests.ps1
   ```

3. **`AntaresAndBharani/kerberito`**
   ```powershell
   pytest -v
   ```

4. **`AntaresAndBharani/darwin-trader`**
   ```powershell
   python -m pytest strategy_engine/tests/test_pr_review_workflow.py -v
   python -m pytest api_gateway/tests strategy_engine/tests tui/tests
   ```

5. **`Antares1980/retro-fighter`**
   ```powershell
   python -m unittest discover -s tests
   ```

6. **`repo-examples/quant-trading-examples`**
   ```powershell
   .\.venv\Scripts\python.exe -m ruff check src tests
   .\.venv\Scripts\python.exe -m pytest -v
   ```

7. **`BasketIQ/biq-mcp`**
   ```powershell
   .\.venv\Scripts\python.exe -m ruff check src tests scripts
   .\.venv\Scripts\python.exe -m pytest -q -m "not live_llm"
   ```

8. **`AntaresAndBharani/stock-manager-cli`**
   ```powershell
   .\.venv\Scripts\python.exe -m ruff check .
   .\.venv\Scripts\python.exe -m pytest
   ```

## Cross-Repo YAML & Contract Sanity Check

Validate every modified `.github/workflows/pr-review.yml` parses cleanly with `yaml.safe_load`, retains `--model claude-opus-5-5 --effort high --advisor opus`, sets `settings: '{"advisorModel": "opus"}'`, disallows `Agent,Task`, and leaves `.github/workflows/claude.yml` untouched.
