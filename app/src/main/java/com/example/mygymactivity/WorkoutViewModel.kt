package com.example.mygymactivity

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygymactivity.data.AppDatabase
import com.example.mygymactivity.data.WorkoutSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).workoutDao()

    private val prefs = application.getSharedPreferences("profile", Context.MODE_PRIVATE)

    private val _restSeconds = MutableStateFlow(
        prefs.getInt(KEY_REST_SECONDS, DEFAULT_REST_SECONDS).takeIf { it in REST_DURATION_OPTIONS }
            ?: DEFAULT_REST_SECONDS
    )
    val restSeconds: StateFlow<Int> = _restSeconds.asStateFlow()

    fun setRestSeconds(seconds: Int) {
        prefs.edit().putInt(KEY_REST_SECONDS, seconds).apply()
        _restSeconds.value = seconds
    }

    val sets: StateFlow<List<WorkoutSet>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addSet(exercise: String, weightKg: Double, setCount: Int, reps: Int) {
        viewModelScope.launch {
            dao.insert(
                WorkoutSet(
                    exercise = exercise.trim(),
                    weightKg = weightKg,
                    setCount = setCount,
                    reps = reps
                )
            )
        }
    }

    fun updateSet(original: WorkoutSet, exercise: String, weightKg: Double, setCount: Int, reps: Int) {
        // copy() keeps the id and timestamp, so an edit stays on its original day and position.
        viewModelScope.launch {
            dao.update(
                original.copy(
                    exercise = exercise.trim(),
                    weightKg = weightKg,
                    setCount = setCount,
                    reps = reps
                )
            )
        }
    }

    fun deleteSet(set: WorkoutSet) {
        viewModelScope.launch { dao.delete(set) }
    }

    private companion object {
        const val KEY_REST_SECONDS = "rest_seconds"
    }
}
