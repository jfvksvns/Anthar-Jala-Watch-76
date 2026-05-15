package com.antharjala.watch.domain.service

import com.antharjala.watch.data.model.BorewellEntry
import com.antharjala.watch.data.model.AiAnalysis
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

data class AdvancedInsight(
    val headline: String,
    val explanation: String,
    val recommendation: String,
    val trend: String,  // "improving", "stable", "declining"
    val urgency: String,  // "low", "medium", "high"
    val confidence: Float  // 0.0 to 1.0
)

@Singleton
class AdvancedAiInsightEngine @Inject constructor(
    private val aiAnalysisService: AiAnalysisService
) {

    /**
     * Generate advanced insights by analyzing borewell trends and cluster data.
     */
    suspend fun generateAdvancedInsights(
        currentEntry: BorewellEntry,
        allEntries: List<BorewellEntry>,
        villageClusterStats: HeatmapManager.ClusterStats
    ): List<AdvancedInsight> {
        return withContext(Dispatchers.Default) {
            val insights = mutableListOf<AdvancedInsight>()

            // Trend analysis
            val trend = analyzeTrend(currentEntry, allEntries)
            if (trend != null) {
                insights.add(trend)
            }

            // Cluster analysis
            val clusterInsight = analyzeCluster(villageClusterStats)
            if (clusterInsight != null) {
                insights.add(clusterInsight)
            }

            // Seasonal prediction
            val seasonalInsight = predictSeasonal(currentEntry)
            if (seasonalInsight != null) {
                insights.add(seasonalInsight)
            }

            // Extraction risk
            val extractionInsight = analyzeExtraction(currentEntry, allEntries)
            if (extractionInsight != null) {
                insights.add(extractionInsight)
            }

            insights
        }
    }

    /**
     * Analyze depth/yield trends over time.
     */
    private fun analyzeTrend(
        current: BorewellEntry,
        allEntries: List<BorewellEntry>
    ): AdvancedInsight? {
        // Get recent entries for this borewell (same location ±0.01 degrees)
        val sameLocation = allEntries.filter { entry ->
            abs(entry.latitude - current.latitude) < 0.01 &&
            abs(entry.longitude - current.longitude) < 0.01
        }.sortedByDescending { it.createdAt }

        if (sameLocation.size < 2) return null

        val latest = sameLocation[0]
        val previous = sameLocation[1]

        val depthChange = latest.depth - previous.depth
        val yieldChange = latest.yield - previous.yield

        return when {
            depthChange < -5 && yieldChange < -20 -> AdvancedInsight(
                headline = "Water level dropped ${abs(depthChange).toInt()}ft",
                explanation = "Your borewell depth increased significantly. This suggests water table is dropping in your area.",
                recommendation = "Consider prioritizing recharge activities before next monsoon.",
                trend = "declining",
                urgency = "high",
                confidence = 0.92f
            )

            depthChange > 5 && yieldChange > 20 -> AdvancedInsight(
                headline = "Strong recovery detected",
                explanation = "Water depth improved by ${depthChange.toInt()}ft. Recent recharge efforts are working!",
                recommendation = "Maintain current recharge practices.",
                trend = "improving",
                urgency = "low",
                confidence = 0.88f
            )

            else -> AdvancedInsight(
                headline = "Status stable",
                explanation = "No significant changes in water levels recently.",
                recommendation = "Continue monitoring.",
                trend = "stable",
                urgency = "low",
                confidence = 0.85f
            )
        }
    }

    /**
     * Analyze cluster stress levels.
     */
    private fun analyzeCluster(stats: HeatmapManager.ClusterStats): AdvancedInsight? {
        if (stats.count < 3) return null

        val criticalPercentage = (stats.stressScore).toInt()

        return when {
            criticalPercentage > 60 -> AdvancedInsight(
                headline = "$criticalPercentage% of wells in critical range",
                explanation = "Multiple borewells near your location are showing severe water stress (yield <100 L/h).",
                recommendation = "Coordinate with neighbors for emergency recharge initiatives.",
                trend = "declining",
                urgency = "high",
                confidence = 0.94f
            )

            criticalPercentage > 30 -> AdvancedInsight(
                headline = "Moderate stress in cluster",
                explanation = "About ${criticalPercentage}% of nearby wells need attention.",
                recommendation = "Plan recharge activities for monsoon season.",
                trend = "stable",
                urgency = "medium",
                confidence = 0.87f
            )

            else -> AdvancedInsight(
                headline = "Cluster is stable",
                explanation = "Most wells in your area are in safe zone (avg yield: ${stats.avgYield.toInt()} L/h).",
                recommendation = "Continue preventive measures.",
                trend = "improving",
                urgency = "low",
                confidence = 0.90f
            )
        }
    }

    /**
     * Predict seasonal impacts.
     */
    private fun predictSeasonal(entry: BorewellEntry): AdvancedInsight? {
        val month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)

        return when (month) {
            // January - June: Summer, water stress increasing
            0, 1, 2, 3, 4, 5 -> AdvancedInsight(
                headline = "Pre-monsoon: Water stress expected",
                explanation = "We're entering the driest season. Water tables typically drop 10-15% by May.",
                recommendation = "Reduce extraction if possible. Prepare recharge pits. Store every drop during monsoon.",
                trend = "declining",
                urgency = "high",
                confidence = 0.96f
            )

            // June - August: Monsoon, recharge opportunity
            6, 7 -> AdvancedInsight(
                headline = "Monsoon: Capture water NOW",
                explanation = "This is critical recharge season. Rainfall will be highest.",
                recommendation = "Activate all recharge structures. Harvest every mm of rainwater possible.",
                trend = "improving",
                urgency = "high",
                confidence = 0.98f
            )

            // September - October: Monsoon tail
            8, 9 -> AdvancedInsight(
                headline = "Extended recharge window",
                explanation = "Monsoon is winding down but still beneficial for recharge.",
                recommendation = "Continue water harvesting. Don't stop too early.",
                trend = "improving",
                urgency = "medium",
                confidence = 0.92f
            )

            // November - December: Post-monsoon
            10, 11 -> AdvancedInsight(
                headline = "Recharge complete. Prepare for dry season.",
                explanation = "Groundwater tables are at their peak. Summer stress will start in 2-3 months.",
                recommendation = "Reduce extraction. Save water now for summer survival.",
                trend = "stable",
                urgency = "medium",
                confidence = 0.89f
            )

            else -> null
        }
    }

    /**
     * Analyze extraction patterns.
     */
    private fun analyzeExtraction(
        current: BorewellEntry,
        allEntries: List<BorewellEntry>
    ): AdvancedInsight? {
        val recentYieldAvg = allEntries
            .sortedByDescending { it.createdAt }
            .take(10)
            .map { it.yield }
            .average()

        return when {
            current.yield < recentYieldAvg * 0.75 -> AdvancedInsight(
                headline = "Yield dropped 25%+ from average",
                explanation = "Your borewell yield is significantly lower than recent average. This indicates increased water stress.",
                recommendation = "Reduce daily extraction. Activate backup water sources. Plan recharge.",
                trend = "declining",
                urgency = "high",
                confidence = 0.91f
            )

            current.yield > recentYieldAvg * 1.2 -> AdvancedInsight(
                headline = "Exceptional yield this month",
                explanation = "Your well is performing better than average - possibly due to recent rains.",
                recommendation = "Don't over-extract. Build reserves for dry season.",
                trend = "improving",
                urgency = "low",
                confidence = 0.88f
            )

            else -> null
        }
    }

    /**
     * Calculate a community sustainability score (0-100).
     */
    fun calculateSustainabilityScore(
        clusterStats: HeatmapManager.ClusterStats,
        rechargeActivityCount: Int
    ): Int {
        var score = 50  // Base score

        // Cluster health
        val safeWells = (1 - clusterStats.stressScore / 100) * clusterStats.count
        score += (safeWells.toInt() * 5).coerceAtMost(30)

        // Recharge activities boost score
        score += (rechargeActivityCount * 3).coerceAtMost(20)

        // Average yield contribution
        if (clusterStats.avgYield > 200) score += 15
        else if (clusterStats.avgYield > 100) score += 5

        return score.coerceIn(0, 100)
    }

    /**
     * Generate farmer-friendly sustainability advice.
     */
    fun generateAdvice(sustainabilityScore: Int): String {
        return when {
            sustainabilityScore >= 80 -> {
                "Excellent! Your community's groundwater is well-managed. Keep up the recharge activities and conservative water use."
            }
            sustainabilityScore >= 60 -> {
                "Good progress! Your area has decent groundwater. Focus on increasing recharge activities during monsoon."
            }
            sustainabilityScore >= 40 -> {
                "Moderate stress detected. The community needs coordinated recharge efforts and water conservation immediately."
            }
            else -> {
                "Critical situation. Groundwater stress is severe. Emergency recharge and extraction reduction needed now."
            }
        }
    }
}
