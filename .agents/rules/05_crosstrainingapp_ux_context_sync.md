---
trigger: always_on
---
# Global Rule: CrossTraining UX Context Sync (`AntaresAndBharani/crosstrainingapp` Scope Only)

> **Canonical Source of Truth:** This rule mirrors **Section 6** of the **Global / Cross-Repository Agent Rules (Always Active)** in [`GEMINI.md`](../../GEMINI.md) for local Antigravity IDE parity. When updating this rule, update `GEMINI.md` first (which remote mode auto-loads across all projects importing `gh-development-dashboard`) and keep this file aligned.

## Scope & Guardrail Compatibility
- Applies **only** when working inside `AntaresAndBharani/crosstrainingapp` (never triggers on other repositories; structured cleanly for future expansion).
- Never overrides Rule 1 (`grill-me`) or Rule 2 (`plan`) read-only/stop gates.
- Respects `crosstrainingapp`'s repository-specific Rule 4 (*No Emulator / Maestro / E2E Visual Tests*).

## Trigger (Post-Release Only)
Run this **only once after a release completes** — i.e., after a feature PR is merged to `main` and `.github/workflows/release.yml` finishes green (GitHub Release published for `main` HEAD) — or whenever the user explicitly invokes the post-release sync. Never run during intermediate coding or PR iterations.

## Diff Baseline & Skip Conditions
1. Locate the `CrossTraining UX Context` Google Doc in Drive and read the **Last synced commit SHA** in Section 1 (*Metadata*).
2. Diff from that SHA up to the newly released tag / `origin/main` HEAD (catching coalesced releases automatically). If the Google Doc does not yet exist in Drive, run a full initial bootstrap. If the Doc exists but the recorded SHA is missing or unreachable (e.g., history rewrite), perform a full in-place re-sync of the existing Doc (never create a second Doc).
3. **Skip completely** (and briefly report why) if no files changed in that diff range under:
   - Design tokens or themes: `design-system/`, `app/src/main/java/com/fractanomics/crosstraining/ui/theme/`, `app/src/main/res/values/`
   - Reusable UI components or screens: `app/src/main/java/com/fractanomics/crosstraining/ui/components/`, `app/src/main/java/com/fractanomics/crosstraining/ui/screens/`
   - Navigation routes, tabs, or modal sheets: `app/src/main/java/com/fractanomics/crosstraining/ui/navigation/` (`AppNavigation.kt`, `NavigationIntentHandler.kt`)
   - Room schema, data models, codecs, or UI state: `app/src/main/java/com/fractanomics/crosstraining/data/model/`, `app/src/main/java/com/fractanomics/crosstraining/data/AppDatabase.kt`, `app/src/main/java/com/fractanomics/crosstraining/ui/AppViewModel.kt`, `app/src/main/java/com/fractanomics/crosstraining/util/*Codec.kt`, `app/src/main/java/com/fractanomics/crosstraining/ui/draft/`, `app/src/main/java/com/fractanomics/crosstraining/ui/SessionDraft.kt`

## Storage & Delivery (Google Drive Only — Zero Post-Release Git Churn)
Do **not** create a post-release git commit or PR in `crosstrainingapp` (eliminating any `release.yml` duplicate-release or trigger-loop risk).

1. **Plugin Guard:** If `gdrive` or `gdocs` is not connected in the active session, **do not silently skip** — pause and prompt the user to connect the missing plugin(s) (via `<plugin-card>` in remote mode, or CLI login locally) before completing the sync.
2. **Drive Folder Resolution:** Match existing folders case-insensitively under My Drive, defaulting to `fractanomics/development/crosstrainingapp` (auto-creating missing folders via `gdrive mutate mkdir`), with child folder `screenshots/`.
3. **Native Google Doc (`CrossTraining UX Context`):**
   - **Bootstrap (first run):** Generate verified markdown in scratch/temp, import via `gdocs mutate import-md --title "CrossTraining UX Context" --auto-fit-tables`, and move into `fractanomics/development/crosstrainingapp` via `gdrive mutate mv`.
   - **Subsequent runs (Single Document Rule):** Always update the existing Doc ID in-place (preserving the Doc ID/link for Gemini web / Gems), following `gdocs` safe-mode rules (inspect for unresolved comments/suggestions first; escape underscores/angle brackets cleanly; avoid raw LaTeX/HTML).
4. **Completion Report:** Return the clickable Google Doc URL (`gdocs readonly get-url`) plus a concise list of updated sections and screenshots.

## Required Google Doc Content (Target ≤ 350 Lines)
Record exact code-verified symbols, file paths, parameter signatures, and field types — never paste full composable bodies, raw code dumps, or narrative changelogs. Keep content strictly UX/UI and client-contract focused, cross-linking `docs/architecture.md` on GitHub rather than duplicating Global Rule 4 (`docs/architecture.md`) cloud/CI infrastructure.

Maintain these exact 6 sections:
1. **Metadata**: Last synced release tag & commit SHA, Room schema version (`AppDatabase.kt`), target platform (`Android / Jetpack Compose / Material 3`), and link to `docs/architecture.md`.
2. **Design System & Theme Tokens**: Key rules from `design-system/crosstraining/MASTER.md` and exact token/color/typography names from `ui/theme/Color.kt`, `Theme.kt`, and `Type.kt` (Light & Dark mappings).
3. **Reusable UI Component Inventory**: Table of `Symbol | File Path | Key Props / Purpose` covering `ui/components/` and shared screen dialogs/sections (e.g., numeric fields, cards, bottom sheets, set-logging components).
4. **Navigation, Sheets & Flows**: Exact route names, bottom-nav tabs, modal sheets, and deep links from `ui/navigation/AppNavigation.kt` and `NavigationIntentHandler.kt`.
5. **Core Data, Codecs & State Contracts**: Key Room entities + fields (`data/model/`), enums (`Enums.kt`), active codecs (`SetSetupCodec`, `RoutineTargetCodec`, `AvailableBlockCodec`, `DailyRoutineCodec`, `ActiveWorkoutDraftCodec`, `LibraryDraftCodec`, etc.), and primary `AppViewModel` / draft UI state properties.
6. **Screen & Screenshot Index**: Table of `Screen / Feature | Primary File Path | Screenshot (Drive Link) | Status | Last Updated` with clickable Drive links to the PNGs in `screenshots/`.

## Screenshots (Local & Remote Parity via Headless JVM)
- **Standard Mechanism:** Generate affected screen PNGs via **headless JVM Compose screenshot tests** (`./gradlew` task — e.g., Roborazzi or Compose Preview Screenshot Testing) so both local Windows and headless remote Linux VMs produce real PNGs identically with zero Android emulator and zero KVM.
- **Drive Upload Policy:** Update existing PNGs in `fractanomics/development/crosstrainingapp/screenshots/` in-place via `gdrive mutate update FILE_ID <png>` (preserving File IDs and Section 6 links); upload new screens via `gdrive mutate upload` and add their clickable Drive links to Section 6.
- **Interim Prerequisite Handling (Until JVM Harness Lands in `crosstrainingapp`):**
  - Never attempt to launch an Android emulator or Maestro.
  - On bootstrap, seed Drive `screenshots/` from existing `docs/screenshots/*.png` if present.
  - When UI changes occur before the JVM screenshot harness is configured in `crosstrainingapp`, update the Google Doc text sections, mark affected rows in Section 6 as `Pending (JVM screenshot harness not yet configured)`, and note the prerequisite follow-up.
