# My Gym Activity

A native Android app for logging gym workouts and tracking body stats. All data stays on the device.

## Features

- **Workout log:** Record each set with an exercise, weight (kg), and reps. Sets are grouped by day.
- **Exercise picker:** Choose from a list grouped by muscle group, or type a custom exercise name.
- **Tutorial links:** Each exercise in the picker has a button that opens a YouTube search for a tutorial on that exercise.
- **Profile:** Enter your height (cm) and log body weight (kg) over time. The screen shows your BMI and its category.

## Tech stack

- Kotlin
- Jetpack Compose with Material 3
- Room 2.6.1 for workouts and body weight history
- SharedPreferences for height
- Min SDK 26, target and compile SDK 35

## Getting started

1. Install [Android Studio](https://developer.android.com/studio).
2. Open this folder in Android Studio and let it sync Gradle. This also generates the Gradle wrapper, which isn't committed yet.
3. Run the `app` configuration on an emulator or a physical device with Android 8.0 (API 26) or newer.

## Project layout

```
app/src/main/java/com/example/mygymactivity/
├── MainActivity.kt        # Switches between the workout and profile screens
├── GymLogScreen.kt        # Workout log, add-set dialog, exercise picker
├── ProfileScreen.kt       # Height, body weight, and BMI
├── ProfileViewModel.kt    # Profile state (height and body weight)
├── WorkoutViewModel.kt    # Workout state
├── Exercises.kt           # Exercise list by muscle group and YouTube search links
└── data/                  # Room entities, DAOs, and AppDatabase
```

## Database

The Room database is at version 2. Version 1 to 2 is handled by `MIGRATION_1_2`, so existing data is kept. Any schema change needs a new version number and a migration.

## Status

This project is in early development. The code has not yet been built or tested on a device.

## Notes

- Tutorial links open YouTube search results, not specific videos.
- The package name `com.example.mygymactivity` is a placeholder and should be changed before publishing.
