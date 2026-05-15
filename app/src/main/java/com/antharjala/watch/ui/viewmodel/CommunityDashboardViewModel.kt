package com.antharjala.watch.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antharjala.watch.data.repository.BorewellRepository
import com.antharjala.watch.domain.service.AdvancedAiInsightEngine
import com.antharjala.watch.domain.service.HeatmapManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunityDashboardViewModel @Inject constructor(
    private val repository: BorewellRepository,
    private val heatmapManager: HeatmapManager,
    private val insightEngine: AdvancedAiInsightEngine
) : ViewModel() {

    data class DashboardData(
        val totalBorewells: Int = 0,
        val avgDepth: Double = 0.0,
        val depthTrend: Double = 0.0,  // positive = going deeper (bad), negative = rising (good)
        val avgYield: Double = 0.0,
        val stressPercentage: Double = 0.0,
        val sustainabilityScore: Int = 50,
        val safeZones: Int = 0,
        val mediumZones: Int = 0,
        val criticalZones: Int = 0,
        val seasonalRecommendation: String = ""
    )

    private val _dashboardData = MutableLiveData<DashboardData>()
    val dashboardData: LiveData<DashboardData> = _dashboardData

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            try {
                val entries = repository.getAllEntries().value ?: emptyList()
                
                if (entries.isEmpty()) {
                    _dashboardData.value = DashboardData()
                    return@launch
                }

                val safeCount = entries.count { it.status == "Safe Zone" }
                val mediumCount = entries.count { it.status == "Medium Zone" }
                val criticalCount = entries.count { it.status == "Critical Zone" }
                
                val avgDepth = entries.map { it.depth }.average()
                val avgYield = entries.map { it.yield }.average()
                val stressPercent = (criticalCount.toDouble() / entries.size) * 100

                // Calculate depth trend (compare recent vs older)
                val recentEntries = entries.sortedByDescending { it.createdAt }.take(10)
                val olderEntries = entries.sortedByDescending { it.createdAt }.drop(10).take(10)
                val depthTrend = if (olderEntries.isNotEmpty()) {
                    recentEntries.map { it.depth }.average() - 
                    olderEntries.map { it.depth }.average()
                } else 0.0

                // Calculate cluster stats for Bangalore area
                val clusterStats = heatmapManager.calculateClusterStats(
                    entries, 13.0827, 80.2707, radiusKm = 50.0
                )
                
                val sustainabilityScore = insightEngine.calculateSustainabilityScore(
                    clusterStats, 0
                )

                // Seasonal recommendation
                val month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
                val seasonalRec = when (month) {
                    in 0..2 -> "Winter: Monitor closely. Summer stress will begin soon."
                    in 3..5 -> "Pre-Monsoon: Water stress increasing. Prepare recharge structures."
                    in 6..8 -> "Monsoon: Capture water! This is critical recharge season."
                    in 9..10 -> "Post-Monsoon: Continue recharge while water is available."
                    else -> "Year-end: Water tables recovering. Plan for dry season."
                }

                _dashboardData.value = DashboardData(
                    totalBorewells = entries.size,
                    avgDepth = avgDepth,
                    depthTrend = depthTrend,
                    avgYield = avgYield,
                    stressPercentage = stressPercent,
                    sustainabilityScore = sustainabilityScore,
                    safeZones = safeCount,
                    mediumZones = mediumCount,
                    criticalZones = criticalCount,
                    seasonalRecommendation = seasonalRec
                )
            } catch (e: Exception) {
                _dashboardData.value = DashboardData()
            }
        }
    }
}
