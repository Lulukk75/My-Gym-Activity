# AGENTS.md

Native Android app (Kotlin, Jetpack Compose, Room). Not Flutter. Package `com.example.mygymactivity` is a placeholder.

## Status
- Code has never been compiled or run. Expect possible build errors on first sync; verify before claiming it works.
- No tests, lint, formatter, CI, or git repo exist yet.

## Build
- No Gradle wrapper is committed (`gradlew` is missing). Open the folder in Android Studio to sync, or run `gradle wrapper --gradle-version 8.7` with a local Gradle install first.
- AGP is 8.5.2, which needs Gradle 8.7+.
- Dependency versions are pinned in `app/build.gradle.kts` and root `build.gradle.kts`. KSP version must match the Kotlin version (`2.0.21-1.0.28`).

## Layout
- `app/src/main/java/com/example/mygymactivity/`: UI, ViewModels, `Exercises.kt` (exercise list used by the dropdown).
- `.../data/`: Room entities, DAOs, `AppDatabase`.
- `MainActivity.kt` switches between `GymLogScreen` and `ProfileScreen` with a `rememberSaveable` flag. There is no Navigation library.
- Height is stored in SharedPreferences (`ProfileViewModel`). Workouts and body weight are in Room.

## Database
- `AppDatabase` is at version 2. Any schema change needs a new version and a `Migration`, or existing user data is lost. `MIGRATION_1_2` is the example to follow.
- `formatWeight()` in `GymLogScreen.kt` is shared with `ProfileScreen.kt`.
