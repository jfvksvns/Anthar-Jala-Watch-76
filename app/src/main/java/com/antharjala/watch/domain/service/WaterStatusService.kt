package com.antharjala.watch.domain.service

import com.antharjala.watch.data.model.WaterStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterStatusService @Inject constructor() {

    fun getStatus(yieldValue: Double): WaterStatus {
        return when {
            yieldValue > 200 -> WaterStatus(
                zone = "Safe Zone",
                className = "zone_safe",
                message = "Water availability is stable. Continue preventive recharge measures."
            )
            yieldValue in 100.0..200.0 -> WaterStatus(
                zone = "Medium Zone",
                className = "zone_medium",
                message = "Monitor usage and start localized recharge measures."
            )
            else -> WaterStatus(
                zone = "Critical Zone",
                className = "zone_critical",
                message = "Urgent recharge and conservation action is required immediately."
            )
        }
    }

    fun buildAlert(depth: Double, yield: Double, zone: String): String {
        return when (zone) {
            "Critical Zone" -> "CRITICAL: Borewell depth $depth ft shows low yield ($yield). Urgent action needed."
            "Medium Zone" -> "WARNING: Borewell yield $yield indicates moderate groundwater stress. Monitor closely."
            else -> "INFO: Stable status recorded with yield $yield. Continue monitoring trends."
        }
    }

    fun getSeverity(zone: String): String {
        return when (zone) {
            "Critical Zone" -> "high"
            "Medium Zone" -> "medium"
            else -> "low"
        }
    }
}
