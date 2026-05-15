package com.antharjala.watch.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antharjala.watch.data.repository.BorewellRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnalyticsData(
    val totalEntries: Int = 0,
    val safeZones: Int = 0,
    val mediumZones: Int = 0,
    val criticalZones: Int = 0,
    val avgYield: Double = 0.0
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: BorewellRepository
) : ViewModel() {

    private val _analyticsData = MutableLiveData<AnalyticsData>()
    val analyticsData: LiveData<AnalyticsData> = _analyticsData

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        viewModelScope.launch {
            try {
                val total = repository.getTotalCount()
                val safe = repository.getSafeZoneCount()
                val critical = repository.getCriticalZoneCount()
                val medium = total - safe - critical

                _analyticsData.value = AnalyticsData(
                    totalEntries = total,
                    safeZones = safe,
                    mediumZones = medium,
                    criticalZones = critical,
                    avgYield = if (total > 0) 150.0 else 0.0 // Placeholder
                )
            } catch (e: Exception) {
                _analyticsData.value = AnalyticsData()
            }
        }
    }
}
