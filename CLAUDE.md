# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Run from the repo root on Windows:

- Build: `.\gradlew.bat :app:assembleDebug`. There is no lint, formatter, or CI, and no UI tests, so verify UI changes on a device or emulator.
- JVM unit tests: `.\gradlew.bat :app:testDebugUnitTest`. They cover the pure logic in `WorkoutStats.kt` (PRs, volume, streaks) in `app/src/test/`. To run one class, append `--tests "com.example.mygymactivity.WorkoutStatsTest"`.

Toolchain: Gradle 8.13, AGP 8.13.2, Kotlin 2.0.21 with matching KSP 2.0.21-1.0.28, and JDK 17. Compose and Room versions are pinned in `app/build.gradle.kts` (Compose BOM 2024.09.00, Room 2.6.1). Keep these constraints:
- Put machine-specific `org.gradle.java.home` in the user's Gradle config, not in this repo.
- Do not add Gradle daemon JVM criteria or the Foojay toolchain plugin. The environment must use its locally installed JDK.

## Architecture

Native Android app (Kotlin, Jetpack Compose, Material 3). It is not Flutter. It is a single `:app` module with package `com.example.mygymactivity`.

- **No Navigation library.** `MainActivity.kt` holds an `AppRoot` composable. It toggles between `GymLogScreen` and `ProfileScreen` with a `rememberSaveable` boolean. The Material theme (a dark hologram/cyan color scheme) is also defined there.
- **ViewModels.** `WorkoutViewModel` and `ProfileViewModel` are `AndroidViewModel`s. Each exposes Room `Flow`s as `StateFlow` through `stateIn(WhileSubscribed(5_000))`. `AppRoot` creates `ProfileViewModel` and passes it into `ProfileScreen`. It also reads the animation setting from it for both screens.
- **Storage is on-device only.** Do not add network calls or accounts without asking.
  - Room (`data/`): workouts (`WorkoutSet`, table `workout_sets`) and body-weight history (`BodyWeightEntry`, table `body_weight`).
  - SharedPreferences file `profile`: height (`height_cm`) and the `hologram_animated` switch. `ProfileViewModel` stores height as a Float and round-trips it through a string to a Double so the displayed value has no float noise.
- **Hologram background.** `HologramBackground.kt` is a Compose `Canvas` animation drawn behind both screens. `AppRoot` passes `animated = animationEnabled && lifecycle is RESUMED`, so it pauses in the background. Turning the switch off shows a still frame.
- **Derived stats.** Personal records, daily volume, and streaks are computed on the fly from the `workout_sets` rows in `WorkoutStats.kt` and nothing is stored. PRs are matched per exercise name ignoring case and spaces. Keep this logic free of Android types so it stays unit-testable.
- **Rest timer.** `RestTimer.kt` keeps its end time as a wall-clock timestamp that `GymLogScreen` saves with `rememberSaveable`. It runs only while the app is open and uses the `VIBRATE` permission. The chosen duration is the `rest_seconds` key in the `profile` SharedPreferences, read by `WorkoutViewModel`.
- **Shared helper.** `formatWeight()` is defined in `GymLogScreen.kt` and reused by `ProfileScreen.kt`.
- **Exercises.** `Exercises.kt` lists exercises by muscle group (`EXERCISES_BY_MUSCLE`). The tutorial links are YouTube search URLs, not verified direct-video links.
- **Exercise icons.** `ExerciseIcon.kt` draws a stick figure per exercise on a 100x100 `Canvas` grid, with no image assets. Its private `POSES` map is keyed by the exact exercise name strings in `Exercises.kt`. When you add or rename an exercise there, update `POSES` too, or it silently falls back to the generic dumbbell. Custom typed exercises also get the generic icon.

## Persistence rules

- `AppDatabase` is at version 3, and the DB filename must stay `gymlog.db`. Renaming it hides existing user data unless that data is explicitly migrated.
- Any schema change needs a version bump plus a new `Migration` registered in `AppDatabase.get()`'s `addMigrations(...)`. Existing migrations:
  - `MIGRATION_1_2` adds the `body_weight` table.
  - `MIGRATION_2_3` adds `setCount` with a default of 1 for existing workout rows.

## Compose gotcha

Material3 1.3.0 `ExposedDropdownMenu` is a `BoxScope` extension. Call it inside `ExposedDropdownMenuBox` and do not import it.

## Versioning and updates

- `versionCode`/`versionName` live only in `app/build.gradle.kts` (`defaultConfig`) and are shown at the bottom of `ProfileScreen` via `BuildConfig`.
- Every release must raise `versionCode`, or Android rejects the in-place update (`INSTALL_FAILED_VERSION_DOWNGRADE`). Keep `applicationId` and the signing key unchanged, or the new APK cannot install over the old one and the user must uninstall, which deletes their data.
- Upgrade in place with `adb install -r app/build/outputs/apk/debug/app-debug.apk`. Data survives as long as any schema change has a Room migration (see Persistence rules).
- `buildFeatures.buildConfig = true` must stay enabled in `app/build.gradle.kts`, because `ProfileScreen` reads `BuildConfig.VERSION_NAME` and `VERSION_CODE`.
- The package and `applicationId` `com.example.mygymactivity` is a placeholder. Changing it makes Android treat the app as a new one, so it can't update the old install and the user's data stays behind.
