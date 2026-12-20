package com.example.mygymactivity

import java.net.URLEncoder

val EXERCISES_BY_MUSCLE: Map<String, List<String>> = mapOf(
    "Chest" to listOf(
        "Bench Press", "Incline Bench Press", "Decline Bench Press", "Dumbbell Fly",
        "Push-Up", "Cable Crossover", "Chest Press Machine"
    ),
    "Back" to listOf(
        "Deadlift", "Pull-Up", "Lat Pulldown", "Barbell Row",
        "Seated Cable Row", "Dumbbell Row", "T-Bar Row"
    ),
    "Shoulders" to listOf(
        "Overhead Press", "Dumbbell Shoulder Press", "Lateral Raise", "Front Raise",
        "Rear Delt Fly", "Face Pull", "Arnold Press"
    ),
    "Legs" to listOf(
        "Squat", "Front Squat", "Leg Press", "Romanian Deadlift", "Lunge",
        "Leg Extension", "Leg Curl", "Calf Raise", "Hip Thrust"
    ),
    "Arms" to listOf(
        "Barbell Curl", "Dumbbell Curl", "Hammer Curl", "Triceps Pushdown",
        "Skull Crusher", "Overhead Triceps Extension", "Dips"
    ),
    "Core" to listOf(
        "Plank", "Crunch", "Hanging Leg Raise", "Russian Twist", "Ab Wheel Rollout"
    )
)

val ALL_EXERCISES: List<String> = EXERCISES_BY_MUSCLE.values.flatten()

fun youtubeSearchUrl(exercise: String): String =
    "https://www.youtube.com/results?search_query=" +
        URLEncoder.encode("$exercise exercise tutorial", "UTF-8")
