package com.example.mygymactivity

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygymactivity.data.AppDatabase
import com.example.mygymactivity.data.BodyWeightEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).bodyWeightDao()
    private val prefs = application.getSharedPreferences("profile", Context.MODE_PRIVATE)

    private val _heightCm = MutableStateFlow(prefs.getFloat(KEY_HEIGHT_CM, 0f).toString().toDouble())
    val heightCm: StateFlow<Double> = _heightCm.asStateFlow()

    val entries: StateFlow<List<BodyWeightEntry>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _hologramAnimated = MutableStateFlow(prefs.getBoolean(KEY_HOLOGRAM_ANIMATED, true))
    val hologramAnimated: StateFlow<Boolean> = _hologramAnimated.asStateFlow()

    fun setHologramAnimated(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HOLOGRAM_ANIMATED, enabled).apply()
        _hologramAnimated.value = enabled
    }

    fun setHeight(cm: Double) {
        val stored = cm.toFloat()
        prefs.edit().putFloat(KEY_HEIGHT_CM, stored).apply()
        _heightCm.value = stored.toString().toDouble()
    }

    fun addBodyWeight(kg: Double) {
        viewModelScope.launch { dao.insert(BodyWeightEntry(weightKg = kg)) }
    }

    fun deleteBodyWeight(entry: BodyWeightEntry) {
        viewModelScope.launch { dao.delete(entry) }
    }

    private companion object {
        const val KEY_HEIGHT_CM = "height_cm"
        const val KEY_HOLOGRAM_ANIMATED = "hologram_animated"
    }
}
