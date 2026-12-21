package com.example.mygymactivity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygymactivity.data.AppDatabase
import com.example.mygymactivity.data.WorkoutSet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).workoutDao()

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

    fun deleteSet(set: WorkoutSet) {
        viewModelScope.launch { dao.delete(set) }
    }
}
