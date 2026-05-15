package com.antharjala.watch.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antharjala.watch.data.model.BorewellEntry
import com.antharjala.watch.data.repository.BorewellRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repository: BorewellRepository
) : ViewModel() {

    val allEntries: StateFlow<List<BorewellEntry>> = repository.getAllEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedEntry = MutableLiveData<BorewellEntry?>()
    val selectedEntry: LiveData<BorewellEntry?> = _selectedEntry

    fun selectEntry(entry: BorewellEntry) {
        _selectedEntry.value = entry
    }

    fun getHeatmapIntensity(entry: BorewellEntry): Float {
        // Heat intensity from 0.0 to 1.0 based on yield (lower yield = higher intensity = hotter)
        val maxYield = 300.0
        val intensity = 1.0f - (entry.yield / maxYield).toFloat().coerceIn(0f, 1f)
        return intensity
    }

    fun getHeatmapColor(entry: BorewellEntry): Int {
        return when (entry.status) {
            "Safe Zone" -> android.graphics.Color.parseColor("#4CAF50") // Green
            "Medium Zone" -> android.graphics.Color.parseColor("#FFC107") // Yellow/Orange
            "Critical Zone" -> android.graphics.Color.parseColor("#F44336") // Red
            else -> android.graphics.Color.parseColor("#757575") // Gray
        }
    }
}
