package com.antharjala.watch.data.sample

import com.antharjala.watch.data.model.BorewellEntry
import kotlin.random.Random

/**
 * Generates realistic sample borewell data for demonstration.
 * Simulates multiple villages with varying water stress levels.
 */
object SampleDataGenerator {

    // Realistic village clusters in Bangalore region
    private val villages = listOf(
        VillageCluster("Kanakapura", 12.9352, 77.3245),
        VillageCluster("Ramanagara", 12.7268, 77.3024),
        VillageCluster("Doddaballapur", 13.2277, 77.8505),
        VillageCluster("Chikballapur", 13.4360, 77.8228),
        VillageCluster("Hoskote", 13.0710, 77.9645)
    )

    data class VillageCluster(val name: String, val baseLat: Double, val baseLng: Double)

    /**
     * Generate 40-50 realistic borewell entries across villages.
     */
    fun generateSampleData(): List<BorewellEntry> {
        val entries = mutableListOf<BorewellEntry>()
        val random = Random(System.currentTimeMillis())
        var id = 1

        for (village in villages) {
            // 8-12 borewells per village
            val wellCount = random.nextInt(8, 13)

            for (w in 0 until wellCount) {
                // Slight randomization around village center
                val lat = village.baseLat + random.nextDouble(-0.02, 0.02)
                val lng = village.baseLng + random.nextDouble(-0.02, 0.02)

                // Realistic depth (30-120 feet)
                val depth = random.nextDouble(30.0, 120.0)

                // Yield varies based on season and depth
                // Deeper wells tend to have lower yield
                val baseYield = 250.0 - (depth * 1.2)
                val yield = baseYield + random.nextGaussian() * 40  // Some variance
                val finalYield = yield.coerceIn(20.0, 300.0)

                // Soil types realistic for Bangalore region
                val soilTypes = listOf("Red Soil", "Black Soil", "Laterite", "Sandy Loam")
                val soilType = soilTypes[random.nextInt(soilTypes.size)]

                // Determine status based on yield
                val status = when {
                    finalYield > 200 -> "Safe Zone"
                    finalYield > 100 -> "Medium Zone"
                    else -> "Critical Zone"
                }

                // Create realistic alert message
                val alert = when (status) {
                    "Safe Zone" -> "Water availability stable in ${village.name}. Current yield: ${finalYield.toInt()} L/h"
                    "Medium Zone" -> "Moderate stress in ${village.name}. Yield: ${finalYield.toInt()} L/h. Monitor closely."
                    else -> "CRITICAL: Severe water stress in ${village.name}. Yield: ${finalYield.toInt()} L/h. Urgent action needed."
                }

                // Random timestamps (within last 90 days)
                val daysAgo = random.nextLong(0, 90)
                val timestamp = System.currentTimeMillis() - (daysAgo * 24 * 60 * 60 * 1000)

                entries.add(
                    BorewellEntry(
                        id = id,
                        depth = depth,
                        yield = finalYield,
                        soilType = soilType,
                        latitude = lat,
                        longitude = lng,
                        status = status,
                        alert = alert,
                        createdAt = timestamp,
                        userName = "Farmer-${village.name[0]}-${id % 100}",
                        userMobile = "98${random.nextInt(100000000, 999999999)}"
                    )
                )
                id++
            }
        }

        return entries
    }

    /**
     * Generate seasonal variation for a borewell.
     * Returns yield values across 12 months.
     */
    fun generateSeasonalTrend(baseYield: Double): List<Double> {
        val trend = mutableListOf<Double>()
        for (month in 1..12) {
            // Lower yield in summer (April-May), higher in post-monsoon (Sept-Oct)
            val seasonalFactor = when (month) {
                in 1..3 -> 0.90  // Winter
                in 4..6 -> 0.60  // Summer - stress increases
                in 7..9 -> 1.20  // Monsoon - recovery
                else -> 1.10     // Post-monsoon
            }
            trend.add((baseYield * seasonalFactor).coerceIn(20.0, 300.0))
        }
        return trend
    }

    /**
     * Get readable names for test farmers.
     */
    fun getSampleFarmerNames(): List<String> {
        return listOf(
            "Ramakrishnan M.",
            "Suresh Kumar",
            "Lakshmi Devi",
            "Anand Singh",
            "Padma Rao",
            "Govind Nair",
            "Savitri Sharma",
            "Rajesh Reddy",
            "Meera Patel",
            "Harish Verma"
        )
    }
}
