# Release Notes Workflow

Use this process for every production release.

## Before Cutting A Release

1. Move relevant entries from `CHANGELOG.md` `Unreleased` into a new version section.
2. Set the section header to the exact `repcount.versionName` and release date.
3. Keep user-facing changes concise: features, fixes, privacy/data changes, device support, and known limitations.
4. Update `gradle.properties` with the new `repcount.versionCode` and `repcount.versionName`.
5. Run `./gradlew validateShipReadyReleaseBundle` with release signing configured.

## Play Store Release Notes

Use the changelog as the source of truth, then shorten the Play Store notes to the most user-visible changes.

Recommended first-release notes:

```txt
Initial RepCount release with on-device AI rep tracking, local workout history, saved routines, profile setup, and local data export/delete controls.
```

## Version Section Template

```md
## 1.0.0 - YYYY-MM-DD

### Added

- ...

### Changed

- ...

### Fixed

- ...
```
