# AGENTS.md

## Build and run
- Windows build: `.\gradlew.bat :app:assembleDebug` (use `.\gradlew.bat :app:testDebugUnitTest` for JVM unit tests).
- Use Gradle 8.13, AGP 8.13.2, Kotlin 2.0.21, and matching KSP 2.0.21-1.0.28. JDK 17 is required; machine-specific `org.gradle.java.home` belongs in the user's Gradle config, not this repository.
- Do not add Gradle daemon JVM criteria or the Foojay toolchain plugin; this environment must use its locally installed JDK.
- Compose/Room versions are pinned in `app/build.gradle.kts`. JVM unit tests cover the pure logic in `WorkoutStats.kt`. There is no lint, formatter, or CI; use `assembleDebug` to verify code changes and a device/emulator run for UI changes.

## App structure
- Native Android app, not Flutter. Single `:app` module; entry point is `MainActivity.kt`, which toggles `GymLogScreen` and `ProfileScreen` via `rememberSaveable` (no Navigation library).
- Screens and ViewModels are in `app/src/main/java/com/example/mygymactivity/`; Room entities, DAOs, and database are in `.../data/`.
- Workouts and body-weight history are on-device Room data; height is in SharedPreferences (along with the `hologram_animated` background switch). Do not add network calls or accounts without asking.
- `formatWeight()` is defined in `GymLogScreen.kt` and reused by `ProfileScreen.kt`.

## Persistence and UI quirks
- `AppDatabase` is version 3. Preserve the `gymlog.db` filename; renaming it hides existing user data unless data is explicitly migrated.
- Schema changes require incrementing the Room version and adding a migration. Existing migrations are `MIGRATION_1_2` (body-weight table) and `MIGRATION_2_3` (`setCount`, default 1 for existing workout rows).
- Material3 1.3.0 `ExposedDropdownMenu` is a BoxScope extension: call it inside `ExposedDropdownMenuBox`; do not import it.
- Exercise tutorial links are YouTube search URLs, not verified direct-video links.

## Versioning and updates
- `versionCode`/`versionName` live only in `app/build.gradle.kts` (`defaultConfig`) and are shown at the bottom of `ProfileScreen` via `BuildConfig`.
- Every release must raise `versionCode`, or Android rejects the in-place update (`INSTALL_FAILED_VERSION_DOWNGRADE`). Keep `applicationId` and the signing key unchanged, or the new APK cannot install over the old one and the user must uninstall, which deletes their data.
- Upgrade in place with `adb install -r app/build/outputs/apk/debug/app-debug.apk`. Data survives as long as any schema change has a Room migration (see Persistence rules).
