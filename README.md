# RepCount

RepCount is an Android workout tracking app built with Kotlin and Jetpack Compose. The app focuses on quick AI-tracked workouts, saved routines, local workout history, and profile-based training summaries.

## Current Scope

- Start a single AI-supported exercise from the workout setup screen.
- Create saved routines from AI-supported exercises.
- Track supported exercises with on-device pose analysis.
- Save workout history locally.
- Keep the full exercise catalog available for AI-tracked quick starts and routines.

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- CameraX
- ML Kit Pose Detection
- Room
- DataStore
- Gradle version catalogs

## Architecture

The app follows a clean architecture split:

- `domain`: business models, workout catalog, profile rules, tracking state machines, and calculations.
- `data`: Room persistence, DataStore settings, repositories, and external SDK adapters.
- `ui`: Compose screens, reusable components, theme tokens, camera preview, and pose overlays.

Domain code should remain independent from Android framework, Compose, Room, DataStore, CameraX, and ML Kit APIs.

## Exercise Catalog

The current catalog is defined in `app/src/main/java/com/repcount/app/domain/workout/WorkoutExercise.kt`. Every exercise below has a registered AI rep counter and can be used for active tracking or custom routines.

| Category | Exercise | Stable ID | AI Tracking |
| --- | --- | --- | --- |
| Legs | Squats | `squats` | Available |
| Legs | Lunges | `lunges` | Available |
| Legs | Reverse Lunges | `reverse_lunges` | Available |
| Legs | Split Squats | `split_squats` | Available |
| Chest | Push-ups | `push_ups` | Available |
| Chest | Knee Push-ups | `knee_push_ups` | Available |
| Chest | Incline Push-ups | `incline_push_ups` | Available |
| Chest | Wide Push-ups | `wide_push_ups` | Available |
| Back | Pull-ups | `pull_ups` | Available |
| Back | Superman Raises | `superman_raises` | Available |
| Back | Back Extensions | `back_extensions` | Available |
| Shoulders | Pike Push-ups | `pike_push_ups` | Available |
| Shoulders | Shoulder Taps | `shoulder_taps` | Available |
| Shoulders | Wall Shoulder Taps | `wall_shoulder_taps` | Available |
| Arms | Triceps Dips | `triceps_dips` | Available |
| Arms | Bicep Curls | `bicep_curls` | Available |
| Arms | Diamond Push-ups | `diamond_push_ups` | Available |
| Arms | Plank Up-Downs | `plank_up_downs` | Available |
| Core | Sit-ups | `sit_ups` | Available |
| Core | Crunches | `crunches` | Available |
| Core | Leg Raises | `leg_raises` | Available |
| Core | Mountain Climbers | `mountain_climbers` | Available |

## AI Tracking Coverage

Registered counters currently exist for:

- Squats through `SquatRepCounter`
- Lunges through `LungeRepCounter`
- Reverse Lunges through `ReverseLungeRepCounter`
- Split Squats through `SplitSquatRepCounter`
- Push-ups through `PushUpRepCounter`
- Knee Push-ups through `KneePushUpRepCounter`
- Incline Push-ups through `InclinePushUpRepCounter`
- Wide Push-ups through `WidePushUpRepCounter`
- Pull-ups through `PullUpRepCounter`
- Shoulder Taps through `ShoulderTapRepCounter`
- Superman Raises through `SupermanRaiseRepCounter`
- Back Extensions through `BackExtensionRepCounter`
- Pike Push-ups through `PikePushUpRepCounter`
- Wall Shoulder Taps through `WallShoulderTapRepCounter`
- Triceps Dips through `TricepsDipRepCounter`
- Bicep Curls through `BicepCurlRepCounter`
- Diamond Push-ups through `DiamondPushUpRepCounter`
- Plank Up-Downs through `PlankUpDownRepCounter`
- Sit-ups through `SitUpRepCounter`
- Crunches through `CrunchRepCounter`
- Leg Raises through `LegRaiseRepCounter`
- Mountain Climbers through `MountainClimberRepCounter`

When adding a new catalog exercise, add a dedicated rep counter in the domain tracking layer, register it in `createExerciseRepCounter`, update its `aiTrackingSupported` flag in the catalog, and cover it with focused counter tests.

## Development Commands

```bash
./gradlew :app:compileDebugKotlin
./gradlew test
./gradlew assembleDebug
```

Use `assembleRelease` before shipping release-sensitive changes.

## Versioning Policy

The checked-in release defaults live in `gradle.properties`:

```properties
repcount.versionCode=1
repcount.versionName=1.0.0
```

Policy:

- `versionCode` must be a positive integer and must increase for every release
  artifact uploaded to the Play Console. Never reuse or decrease it.
- `versionName` must use semantic versioning: `MAJOR.MINOR.PATCH`, with optional
  pre-release or build metadata such as `1.1.0-beta.1`.
- Release branches should commit the version bump alongside the release notes.
- CI can override the checked-in defaults with environment variables when needed:

```bash
REPCOUNT_VERSION_CODE=42
REPCOUNT_VERSION_NAME=1.2.0
```

Gradle validates the version values during configuration so invalid release
metadata fails before a build artifact is produced.

## Release Optimization

Release builds run R8 code shrinking and Android resource shrinking by default.
The module uses the Android optimized default rules plus
`app/proguard-rules.pro` for app-specific keep rules.

`assembleRelease` also runs `validateReleaseR8Configuration`, which checks the
merged R8 configuration, seeds, mapping, and missing-rules output for Compose,
CameraX, ML Kit, Room, and app entry points.

After changing dependencies, reflection, serialization, Room models, CameraX, or
ML Kit integration, run a release build and device smoke test before shipping.

## Release Signing

Release signing is configured from environment variables, Gradle properties, or
the ignored `local.properties` file. Do not commit keystores or signing secrets.

Supported environment variables:

```bash
REPCOUNT_RELEASE_STORE_FILE=/absolute/path/to/repcount-release.jks
REPCOUNT_RELEASE_STORE_PASSWORD=...
REPCOUNT_RELEASE_KEY_ALIAS=repcount
REPCOUNT_RELEASE_KEY_PASSWORD=...
```

Equivalent `local.properties` keys:

```properties
repcount.release.storeFile=/absolute/path/to/repcount-release.jks
repcount.release.storePassword=...
repcount.release.keyAlias=repcount
repcount.release.keyPassword=...
```

When all four values are present and the keystore file exists, `bundleRelease`
and `assembleRelease` use the release signing config. Otherwise Gradle still
builds unsigned release artifacts for local verification.

Prefer the Android App Bundle for Play distribution:

```bash
./gradlew bundleRelease
```

Before treating a bundle as upload-ready, run:

```bash
./gradlew validateShipReadyReleaseBundle
```

For APK-only local verification, run:

```bash
./gradlew validateShipReadyReleaseArtifact
```

These validation tasks fail if the release signing config is absent, if the
generated artifact is unsigned or debug-like, or if release metadata does not
match the configured application ID and version.
