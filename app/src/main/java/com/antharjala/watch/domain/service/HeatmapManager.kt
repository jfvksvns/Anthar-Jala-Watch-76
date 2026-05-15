package com.antharjala.watch.domain.service

import android.content.Context
import com.antharjala.watch.data.model.BorewellEntry
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.*
import com.google.maps.android.heatmaps.HeatmapTileProvider
import kotlin.math.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HeatmapManager @Inject constructor(private val context: Context) {

    private var heatmapTileProvider: HeatmapTileProvider? = null
    private var heatmapOverlay: TileOverlay? = null

    fun updateHeatmap(
        map: GoogleMap,
        borewells: List<BorewellEntry>
    ) {
        if (borewells.isEmpty()) return

        // Convert borewell data to LatLng points with intensity
        val heatmapPoints = borewells.mapNotNull { borewell ->
            val intensity = calculateHeatIntensity(borewell.yield)
            if (intensity > 0) {
                WeightedLatLng(
                    LatLng(borewell.latitude, borewell.longitude),
                    intensity
                )
            } else null
        }

        if (heatmapPoints.isEmpty()) return

        // Remove old heatmap if exists
        heatmapOverlay?.remove()

        // Create new heatmap provider
        heatmapTileProvider = HeatmapTileProvider.Builder()
            .data(heatmapPoints)
            .radius(50) // pixels
            .opacity(0.7)
            .build()

        // Add to map
        heatmapOverlay = map.addTileOverlay(
            TileOverlayOptions().tileProvider(heatmapTileProvider)
        )
    }

    /**
     * Calculate heat intensity based on yield.
     * Higher stress (lower yield) = higher intensity (closer to 1.0)
     * Lower stress (higher yield) = lower intensity (closer to 0.1)
     */
    private fun calculateHeatIntensity(yield: Double): Double {
        return when {
            yield > 300 -> 0.1  // Safe - minimal heat
            yield > 200 -> 0.3  // Safe - low heat
            yield > 100 -> 0.6  // Medium - moderate heat
            yield > 50 -> 0.85  // Critical - high heat
            else -> 1.0         // Severe - maximum heat
        }
    }

    /**
     * Get color for a specific borewell based on stress level.
     * Used for marker coloring on the map.
     */
    fun getMarkerColor(yield: Double): Float {
        return when {
            yield > 200 -> BitmapDescriptorFactory.HUE_GREEN   // Safe
            yield > 100 -> BitmapDescriptorFactory.HUE_YELLOW  // Medium
            else -> BitmapDescriptorFactory.HUE_RED             // Critical
        }
    }

    /**
     * Calculate cluster statistics for a group of nearby borewells.
     */
    fun calculateClusterStats(
        borewells: List<BorewellEntry>,
        centerLat: Double,
        centerLng: Double,
        radiusKm: Double = 5.0
    ): ClusterStats {
        val nearby = borewells.filter { borewell ->
            val distance = haversineDistance(
                centerLat, centerLng,
                borewell.latitude, borewell.longitude
            )
            distance <= radiusKm
        }

        if (nearby.isEmpty()) {
            return ClusterStats(
                count = 0,
                avgDepth = 0.0,
                avgYield = 0.0,
                stressScore = 0.0
            )
        }

        val avgDepth = nearby.map { it.depth }.average()
        val avgYield = nearby.map { it.yield }.average()
        val criticalCount = nearby.count { it.yield < 100 }
        val stressScore = (criticalCount.toDouble() / nearby.size) * 100

        return ClusterStats(
            count = nearby.size,
            avgDepth = avgDepth,
            avgYield = avgYield,
            stressScore = stressScore
        )
    }

    /**
     * Haversine formula to calculate distance between two coordinates.
     * Returns distance in kilometers.
     */
    private fun haversineDistance(
        lat1: Double, lng1: Double,
        lat2: Double, lng2: Double
    ): Double {
        val radius = 6371.0 // Earth's radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return radius * c
    }

    /**
     * Get anonymized locality name from coordinates.
     * Rounds to nearest ~5km to protect privacy.
     */
    fun getAnonymizedLocality(lat: Double, lng: Double): String {
        val roundedLat = (lat * 200).toInt() / 200.0
        val roundedLng = (lng * 200).toInt() / 200.0
        return "Zone-${abs(roundedLat * roundedLng).toInt() % 1000}"
    }

    data class ClusterStats(
        val count: Int,
        val avgDepth: Double,
        val avgYield: Double,
        val stressScore: Double
    )
}
