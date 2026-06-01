# Production Readiness Tasks

This checklist tracks the findings from the production-readiness review of the
RepCount Android app.

## Verification Snapshot

- `git diff --check`: passed.
- `./gradlew --no-daemon test assembleDebug assembleRelease`: passed.
- `./gradlew --no-daemon lint`: passed with 0 errors and 0 warnings.
- Dependency/version update checks are excluded from lint and tracked as deliberate upgrade work below.
- Current release artifact observed: `app-release-unsigned.apk`, about 97 MB with release shrinking enabled.

## P0 Release Blockers

- [x] Fix the full Android lint error by declaring `android.hardware.camera` with `android:required="false"` for the `CAMERA` permission in `app/src/main/AndroidManifest.xml`.
- [x] Triage and clear the remaining full lint warnings and hints until `./gradlew lint` is green.
- [x] Add a real release signing setup using safe local or environment-backed configuration.
- [x] Define a versioning policy for `versionCode` and `versionName`.
- [x] Enable release shrinking with R8 and resource shrinking.
- [x] Add and validate ProGuard/R8 rules for Compose, CameraX, ML Kit, Room, and app code.
- [x] Add release artifact validation so unsigned or debug-like release builds cannot be mistaken for ship-ready artifacts.
- [ ] Move routing, workout progress, active routine, timers, and completion state out of `RepCountApp`.
- [ ] Introduce app-level state holders or ViewModels for startup, workout setup, tracking, rest, summary, history, and profile flows.
- [ ] Stop passing repositories directly into screens, starting with `SummaryScreen`.
- [ ] Move save/delete side effects out of composables and into use cases or ViewModels.
- [ ] Remove legacy duplicate packages: `app/profile`, `app/settings`, and `app/tracking`.
- [ ] Remove or migrate duplicate tests under the legacy `app/profile` and `app/tracking` packages.
- [ ] Replace exercise display-name persistence with stable exercise IDs in workout config and session storage.
- [ ] Add migration support for existing sessions that currently store exercise display names.
- [ ] Remove the unknown-exercise fallback to squats and surface invalid exercise state explicitly.
- [ ] Make routine saving transactional so routine rows and routine exercise rows cannot be partially written.
- [ ] Make routine delete behavior explicit and covered by persistence tests.
- [ ] Enable Room schema export.
- [ ] Add Room migration tests for every schema version.
- [ ] Implement or remove the Premium upgrade button.
- [ ] Implement or remove the Summary share button.
- [ ] Implement or remove the Home `View All` affordance.
- [ ] Make History week/month/year filters actually filter sessions, or remove them until they do.

## P1 High-Impact Production Work

- [ ] Use lifecycle-aware collection, such as `collectAsStateWithLifecycle`, for observable app state.
- [ ] Add process-death recovery for active workouts, rest timers, and pending summary saves.
- [ ] Add a clear navigation model instead of a private enum and manual screen switching inside one composable.
- [ ] Convert rep-counter outputs from hardcoded English strings into typed domain states or cue keys.
- [ ] Keep user-facing tracking copy in UI resources, not in the pure domain layer.
- [ ] Split `WorkoutSetupScreen` into focused state, sections, and reusable UI pieces.
- [ ] Split `PersonalSetupScreen` into focused state, sections, and reusable UI pieces.
- [ ] Split `ActiveTrackingScreen` so camera, TTS, countdown, tracking state, and controls are independently testable.
- [ ] Add camera handling for devices without a front camera.
- [ ] Add camera bind failure and retry states.
- [ ] Add model initialization loading and failure states for pose detection.
- [ ] Improve denied-permission and permanently-denied-permission recovery.
- [ ] Handle app backgrounding, foregrounding, and lifecycle pause/resume during active tracking.
- [ ] Validate rep counters against real video or device capture samples, not only synthetic pose metrics.
- [ ] Add thresholds, calibration, and confidence tuning per exercise based on real-world data.
- [ ] Add Compose UI tests for onboarding and first-run profile setup.
- [ ] Add Compose UI tests for profile edit from settings.
- [ ] Add integration tests for workout start, tracking completion, summary save, and history display.
- [ ] Add integration tests for routine create, routine start, routine delete, and invalid routine handling.
- [ ] Add tests for denied camera permission.
- [ ] Add repository failure-path tests, including failed save and failed delete behavior.
- [ ] Add migration tests for settings and workout data.
- [ ] Add explicit backup and data extraction rules.
- [ ] Decide whether workout/profile data should be included in Android backup.
- [ ] Add local data delete and export flows.
- [ ] Prepare privacy policy and Play Store Data Safety answers for camera, profile, workout, and analytics data.
- [ ] Replace placeholder calories with a defensible domain model or label it clearly as an estimate.
- [ ] Replace placeholder today load calculation with a real metric or remove the load label.
- [ ] Remove fake telemetry fallback bars and show empty states when set breakdown is missing.
- [ ] Add structured logging for recoverable failures without logging sensitive camera or profile data.
- [ ] Add crash reporting with privacy-safe defaults.
- [ ] Set up CI to run unit tests, debug build, release build, full lint, formatting, and static checks on every PR.

## P2 Polish And Operational Readiness

- [ ] Update Gradle, Android Gradle Plugin, Kotlin, CameraX, Compose, Room, DataStore, and test dependencies deliberately after compatibility testing.
- [ ] Add ktlint, detekt, or equivalent formatting and static-analysis gates.
- [x] Fix Compose modifier parameter warnings.
- [x] Replace quantity strings with plurals where lint flagged plural candidates.
- [x] Remove unused string resources.
- [x] Review typography warnings and polish copy where appropriate.
- [x] Review orientation policy and remove portrait lock unless there is a product-approved reason to keep it.
- [ ] Test layouts on phones, foldables, tablets, ChromeOS, and large font sizes.
- [ ] Add accessibility pass for TalkBack, touch targets, focus order, and content descriptions.
- [ ] Add screenshot or golden tests for key screens if UI churn continues.
- [ ] Optimize image assets, including WebP conversion where suitable.
- [ ] Review ML Kit and CameraX binary size impact and document the size tradeoff.
- [ ] Prefer Android App Bundle output for distribution.
- [ ] Add adaptive launcher icons and final app branding assets.
- [ ] Add release notes and changelog workflow.
- [ ] Add store listing copy, screenshots, and support/contact details.
- [ ] Decide whether Premium is in scope for the first production release.
- [ ] If Premium is in scope, integrate Google Play Billing and entitlement state.
- [ ] If Premium is not in scope, remove premium screens and navigation before release.

## Suggested Execution Order

- [x] Make full lint command pass.
- [x] Clean release build configuration and signing.
- [ ] Remove duplicate legacy packages.
- [ ] Stabilize exercise IDs and persistence migrations.
- [ ] Move state and side effects out of composables.
- [ ] Add missing tests around persistence, workflows, and camera permission.
- [ ] Resolve placeholder/no-op product flows.
- [ ] Finish privacy, accessibility, CI, and store-readiness work.
