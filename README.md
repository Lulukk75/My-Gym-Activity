# My Gym Activity

A native Android app for logging gym workouts and tracking body stats. All data stays on the device.

## Features

- **Workout log:** Record an exercise, weight (kg), and sets × reps (for example, `40 kg · 3 × 10`). Workouts are grouped by day, and exercise totals include the recorded set counts.
- **Exercise picker:** Choose from a list grouped by muscle group, or type a custom exercise name.
- **Tutorial links:** Each exercise in the picker has a button that opens a YouTube search for a tutorial on that exercise.
- **Hologram background:** Both screens use an animated 3D hologram backdrop (a rotating wireframe dumbbell, floor grid, projector rings, and scanlines) drawn with Compose `Canvas` in `HologramBackground.kt`. The animation pauses when the app is in the background, and the Profile screen has an "Animated background" switch (saved in SharedPreferences) that shows a still frame instead.
- **Profile:** Enter your height (cm) and log body weight (kg) over time. The screen shows your BMI and its category.

## Tech stack

- Kotlin
- Jetpack Compose with Material 3
- Room 2.6.1 for workouts and body weight history
- SharedPreferences for height
- Min SDK 26, target and compile SDK 35

## Getting started

1. Install [Android Studio](https://developer.android.com/studio).
2. Open this folder in Android Studio and let it sync Gradle, or build from Windows with `.\gradlew.bat :app:assembleDebug`.
3. Run the `app` configuration on an emulator or a physical device with Android 8.0 (API 26) or newer.

The project uses Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin 2.0.21, and requires JDK 17. To run the JVM unit-test task, use `.\gradlew.bat :app:testDebugUnitTest`. There are currently no unit test source files, so this task does not execute test cases.

## Project layout

```
app/src/main/java/com/example/mygymactivity/
├── MainActivity.kt        # Switches between the workout and profile screens
├── GymLogScreen.kt        # Workout log, add-set dialog, exercise picker
├── ProfileScreen.kt       # Height, body weight, and BMI
├── ProfileViewModel.kt    # Profile state (height and body weight)
├── WorkoutViewModel.kt    # Workout state
├── HologramBackground.kt   # Animated 3D hologram background
├── Exercises.kt           # Exercise list by muscle group and YouTube search links
└── data/                  # Room entities, DAOs, and AppDatabase
```

## Database

The Room database file is `gymlog.db` and its schema is at version 3. Migrations `MIGRATION_1_2` and `MIGRATION_2_3` add body-weight history and workout set counts; existing workout rows receive a default of one set. Preserve the database filename and add a migration for future schema changes so existing on-device data remains available.

## Notes

- Tutorial links open YouTube search results, not specific videos.
- The package name `com.example.mygymactivity` is a placeholder and should be changed before publishing.
