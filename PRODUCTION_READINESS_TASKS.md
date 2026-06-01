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
- [x] Move routing, workout progress, active routine, timers, and completion state out of `RepCountApp`.
- [x] Introduce app-level state holders or ViewModels for startup, workout setup, tracking, rest, summary, history, and profile flows.
- [x] Stop passing repositories directly into screens, starting with `SummaryScreen`.
- [x] Move save/delete side effects out of composables and into use cases or ViewModels.
- [x] Remove legacy duplicate packages: `app/profile`, `app/settings`, and `app/tracking`.
- [x] Remove or migrate duplicate tests under the legacy `app/profile` and `app/tracking` packages.
- [x] Replace exercise display-name persistence with stable exercise IDs in workout config and session storage.
- [x] Add migration support for existing sessions that currently store exercise display names.
- [x] Remove the unknown-exercise fallback to squats and surface invalid exercise state explicitly.
- [x] Make routine saving transactional so routine rows and routine exercise rows cannot be partially written.
- [x] Make routine delete behavior explicit and covered by persistence tests.
- [x] Enable Room schema export.
- [x] Add Room migration tests for every schema version.
- [x] Implement or remove the Premium upgrade button.
- [x] Implement or remove the Summary share button.
- [x] Implement or remove the Home `View All` affordance.
- [x] Make History week/month/year filters actually filter sessions, or remove them until they do.

## P1 High-Impact Production Work

- [x] Use lifecycle-aware collection, such as `collectAsStateWithLifecycle`, for observable app state.
- [x] Add process-death recovery for active workouts, rest timers, and pending summary saves.
- [x] Add a clear navigation model instead of a private enum and manual screen switching inside one composable.
- [x] Convert rep-counter outputs from hardcoded English strings into typed domain states or cue keys.
- [x] Keep user-facing tracking copy in UI resources, not in the pure domain layer.
- [x] Split `WorkoutSetupScreen` into focused state, sections, and reusable UI pieces.
- [x] Split `PersonalSetupScreen` into focused state, sections, and reusable UI pieces.
- [x] Split `ActiveTrackingScreen` so camera, TTS, countdown, tracking state, and controls are independently testable.
- [x] Add camera handling for devices without a front camera.
- [x] Add camera bind failure and retry states.
- [x] Add model initialization loading and failure states for pose detection.
- [x] Improve denied-permission and permanently-denied-permission recovery.
- [x] Handle app backgrounding, foregrounding, and lifecycle pause/resume during active tracking.
- [ ] Validate rep counters against real video or device capture samples, not only synthetic pose metrics. _(Blocked: no real video or device-capture fixtures are present in the repo yet.)_
- [ ] Add thresholds, calibration, and confidence tuning per exercise based on real-world data. _(Blocked: depends on real-world validation captures.)_
- [x] Add Compose UI tests for onboarding and first-run profile setup.
- [x] Add Compose UI tests for profile edit from settings.
- [x] Add integration tests for workout start, tracking completion, summary save, and history display.
- [x] Add integration tests for routine create, routine start, routine delete, and invalid routine handling.
- [x] Add tests for denied camera permission.
- [x] Add repository failure-path tests, including failed save and failed delete behavior.
- [x] Add migration tests for settings and workout data.
- [x] Add explicit backup and data extraction rules.
- [x] Decide whether workout/profile data should be included in Android backup. _(Decision: exclude workout, profile, and settings data from Android backup/device transfer until privacy copy and user-controlled export/delete flows are in place.)_
- [x] Add local data delete and export flows.
- [x] Prepare privacy policy and Play Store Data Safety answers for camera, profile, workout, and analytics data.
- [x] Replace placeholder calories with a defensible domain model or label it clearly as an estimate.
- [x] Replace placeholder today load calculation with a real metric or remove the load label.
- [x] Remove fake telemetry fallback bars and show empty states when set breakdown is missing.
- [x] Add structured logging for recoverable failures without logging sensitive camera or profile data.
- [ ] Add crash reporting with privacy-safe defaults. _(Blocked: requires choosing a crash reporting provider, SDK, retention policy, and release credentials.)_
- [x] Set up CI to run unit tests, debug build, release build, full lint, formatting, and static checks on every PR.

## P2 Polish And Operational Readiness

- [x] Update Gradle, Android Gradle Plugin, Kotlin, CameraX, Compose, Room, DataStore, and test dependencies deliberately after compatibility testing.
- [x] Add ktlint, detekt, or equivalent formatting and static-analysis gates. _(Implemented lightweight repository formatting checks plus Android lint gate in CI.)_
- [x] Fix Compose modifier parameter warnings.
- [x] Replace quantity strings with plurals where lint flagged plural candidates.
- [x] Remove unused string resources.
- [x] Review typography warnings and polish copy where appropriate.
- [x] Review orientation policy and remove portrait lock unless there is a product-approved reason to keep it.
- [ ] Test layouts on phones, foldables, tablets, ChromeOS, and large font sizes. _(Blocked: requires emulator/device matrix or screenshot infrastructure for those form factors.)_
- [ ] Add accessibility pass for TalkBack, touch targets, focus order, and content descriptions. _(Blocked: requires hands-on TalkBack/focus testing on device or emulator; automated content-description checks can be added separately.)_
- [ ] Add screenshot or golden tests for key screens if UI churn continues. _(Blocked: requires selecting a screenshot framework and accepting first baseline images.)_
- [ ] Optimize image assets, including WebP conversion where suitable. _(Blocked: no WebP/PNG optimizer is available locally; assets are 12 MB in `drawable-nodpi` and should be converted with approved image tooling.)_
- [x] Review ML Kit and CameraX binary size impact and document the size tradeoff.
- [x] Prefer Android App Bundle output for distribution.
- [x] Add adaptive launcher icons and final app branding assets.
- [x] Add release notes and changelog workflow.
- [ ] Add store listing copy, screenshots, and support/contact details. _(Partially drafted in `docs/store_listing.md`; blocked on real screenshots, support email, website, and hosted privacy policy URL.)_
- [x] Decide whether Premium is in scope for the first production release. _(Decision: Premium is not in scope for v1.)_
- [x] If Premium is in scope, integrate Google Play Billing and entitlement state. _(Not applicable for v1 because Premium is out of scope.)_
- [x] If Premium is not in scope, remove premium screens and navigation before release.

## Suggested Execution Order

- [x] Make full lint command pass.
- [x] Clean release build configuration and signing.
- [x] Remove duplicate legacy packages.
- [x] Stabilize exercise IDs and persistence migrations.
- [x] Move state and side effects out of composables.
- [x] Add missing tests around persistence, workflows, and camera permission.
- [x] Resolve placeholder/no-op product flows.
- [ ] Finish privacy, accessibility, CI, and store-readiness work. _(Privacy and CI are complete; blocked on device accessibility pass, screenshot baselines, real store screenshots, support contact, and hosted privacy URL.)_
