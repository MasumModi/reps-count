# RepCount Agent Instructions

Use this file as the standing engineering guide for every change in this app. Build as production-ready Android software unless the user explicitly asks for a throwaway prototype.

## Architecture

Follow a clean architecture split. UI renders state and handles user interaction. Domain owns business models, rules, calculations, and framework-independent logic. Data owns persistence, external SDK adapters, and mapping between infrastructure models and domain models.

Current package structure:

```txt
com.repcount.app
  MainActivity.kt
  data
    settings
    tracking
  domain
    profile
    tracking
    workout
  ui
    components
    design
    screens
    tracking
```

Package responsibilities:

- `com.repcount.app`: app entry only. Keep `MainActivity` minimal and free of feature logic.
- `data`: Room database, DAO, repositories, persistence entities, SDK adapters, and data-to-domain mapping.
- `data/settings`: DataStore-backed settings persistence.
- `data/tracking`: framework or SDK tracking adapters, such as CameraX or ML Kit analyzer glue.
- `domain/profile`: profile models, validation rules, profile statistics, and calculations.
- `domain/workout`: workout models, completed workout models, dashboard stats, and workout calculations.
- `domain/tracking`: pose models, rep-counting state machines, and tracking rules that do not depend on Android framework classes.
- `ui/screens`: one file per app screen or closely related screen flow. Screens belong here, not in feature root packages.
- `ui/components`: reusable Compose components shared by multiple screens.
- `ui/design`: theme, color tokens, typography, shapes, and spacing tokens.
- `ui/tracking`: Compose or Android-view UI for camera preview and pose overlays.

Dependency direction:

- UI may depend on domain and data repositories passed from the app root.
- Data may depend on domain models to map persistence data into app models.
- Domain must not depend on UI, Room, DataStore, CameraX, ML Kit, Android `Context`, or Compose.
- Repositories should expose domain models, not Room entities.
- Screens should not contain persistence mapping, database queries, or business calculations beyond trivial display formatting.

## Data Rules

- Store database-specific types in `data`.
- Keep Room entities separate from domain models.
- Map entities to domain models in repository or mapper functions.
- Do not expose Room entities to UI.
- Do not put calculation objects in repositories if they can be pure domain logic.
- Use DataStore for lightweight app settings that are not relational records.
- Add Room migrations before changing persisted schema. Do not rely on destructive migration for production behavior.

## Creating A New Screen

Create screens in `app/src/main/java/com/repcount/app/ui/screens`.

Screen workflow:

1. Define or reuse domain models first.
2. Add repository or data adapter only if the screen needs persisted/external data.
3. Keep calculations in `domain`, not inside the composable.
4. Build the screen composable in `ui/screens`.
5. Reuse components from `ui/components`.
6. Use tokens from `ui/design/Theme.kt`; do not invent unrelated local palettes.
7. Wire navigation in `RepCountApp`.
8. Add or update tests for important rules, calculations, and mapping behavior.

Screen guidelines:

- Use `AppFrame` when the screen participates in the app chrome or bottom navigation.
- Use `HudPanel`, `MetricTile`, `SectionHeader`, `EmptyState`, `PrimaryActionButton`, and `GhostActionButton` before creating new one-off components.
- Keep screen composables focused on layout and event wiring.
- Extract repeated screen blocks into private composables in the same file first.
- Move a component to `ui/components` only after it is shared or clearly reusable.
- Pass callbacks into screens. Do not navigate from deeply nested components.
- Show loading, empty, and error states when data can be missing or delayed.
- Do not hardcode fake values when real persisted data exists.
- If real data does not exist yet, show a clear empty state rather than misleading placeholder metrics.

## Design System

RepCount uses a dark athletic-tech HUD style. Keep UI consistent with the existing app.

Design rules:

- Use `RepColors`, `RepSpacing`, and Material typography from `RepCountTheme`.
- Prefer compact, data-dense layouts over marketing-style sections.
- Use 8dp-based spacing and 8dp-or-less card radii unless an existing component uses otherwise.
- Use neon volt only for primary actions, active states, and important metrics.
- Use cyan sparingly for tracking, insight, or secondary performance indicators.
- Avoid large decorative gradients, blobs, or unrelated colors.
- Keep text readable on small screens and avoid text overlap.
- Use existing Material icons or component icons from `ui/components/AppIcons.kt`.
- Keep bottom navigation destinations consistent: Home, History, Workout, Profile.

## Resource And Dimension Rules

Do not hardcode user-facing strings or Compose dimensions in screens or components.

String rules:

- Put all user-facing UI copy in `app/src/main/res/values/strings.xml`.
- Read UI copy in Compose with `stringResource(...)`.
- Use formatted string resources for dynamic copy instead of building display sentences in screens.
- Keep content descriptions, empty-state copy, labels, buttons, status messages, spoken cues, and visible placeholders in string resources.
- Internal keys, log tags, utterance IDs, test names, and non-visible format constants may remain code constants when they are not user-facing copy.

Dimension rules:

- Put reusable spacing, size, radius, and padding values in `RepSpacing` or `RepDimens` in `ui/design/Theme.kt`.
- Use `RepSpacing` for app-level layout spacing such as gutters, grid spacing, and screen max width.
- Use `RepDimens` for component sizes, icon sizes, borders, radii, offsets, progress dimensions, and one-off values that must still be named centrally.
- Do not use inline `.dp` literals in `ui/screens` or `ui/components`.
- Add a new named token before introducing a new physical size.
- Keep shape radii, panel sizes, and touch targets consistent with existing design tokens.

## Components

Before adding a new UI component:

- Search `ui/components` for an existing primitive.
- Prefer extending a local private composable if the need is screen-specific.
- Promote to `ui/components` only when multiple screens need the same pattern.
- Keep components stateless where practical.
- Pass values and callbacks explicitly.
- Avoid components that directly know about repositories, Room, DataStore, or navigation destinations.

## Fix Workflow

When fixing a bug:

1. Reproduce or identify the failing path.
2. Locate the correct layer: UI rendering, domain logic, data mapping, or framework adapter.
3. Fix the issue at the layer that owns the behavior.
4. Add a focused test when the bug is in domain logic, mapping, validation, or calculations.
5. Keep the diff scoped. Do not refactor unrelated files.
6. Preserve user changes already present in the worktree.
7. Run the narrowest useful verification, then broader build checks when packages, resources, or navigation changed.

Preferred verification:

- Domain/data logic changes: `./gradlew test`
- UI/package/resource changes: `./gradlew test assembleDebug`
- Release-sensitive or structural changes: `./gradlew test assembleDebug assembleRelease`

## Testing Standards

- Put domain tests under matching `app/src/test/java/com/repcount/app/domain/...` packages.
- Put repository and mapping tests under `app/src/test/java/com/repcount/app/data/...`.
- Test edge cases, empty states, invalid values, and failure behavior.
- Keep tests deterministic. Inject time where calculations depend on current time.
- Do not rely only on happy-path tests.

## Naming And Files

- Use meaningful names that state intent.
- Keep functions small and focused.
- Avoid broad files that mix UI, data access, and business rules.
- Avoid generic names such as `Utils` unless no better domain name exists.
- Use Kotlin strong typing and domain value types where they make invalid state harder.
- Keep comments rare and useful. Comment why, not what.

## Git And Commit Standards

Follow `AGENTS.md` for commits:

- Use Conventional Commits.
- Keep commits small and focused.
- Use lowercase commit types.
- Write imperative commit subjects under 72 characters.

Do not revert unrelated user changes. If unrelated changes already exist, leave them alone and report them when relevant.
