package com.example.mygymactivity.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sets")
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exercise: String,
    val weightKg: Double,
    val setCount: Int = 1,
    val reps: Int,
    val timestamp: Long = System.currentTimeMillis()
)
