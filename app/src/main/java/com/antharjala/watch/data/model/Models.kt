package com.antharjala.watch.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "borewell_entries")
data class BorewellEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val depth: Double,
    val yield: Double,
    val soilType: String,
    val latitude: Double,
    val longitude: Double,
    val status: String, // Safe Zone, Medium Zone, Critical Zone
    val alert: String,
    val createdAt: Long = System.currentTimeMillis(),
    val userName: String = "",
    val userMobile: String = ""
)

data class WaterStatus(
    val zone: String,
    val className: String,
    val message: String
)

data class User(
    val name: String,
    val mobile: String
)

data class AiAnalysis(
    val condition: String,
    val rechargeAdvice: String,
    val savingAdvice: String,
    val seasonalWarning: String
)

data class Alert(
    val id: Int,
    val text: String,
    val zone: String,
    val severity: String, // low, medium, high
    val timestamp: Long
)

data class RechargeMethod(
    val title: String,
    val soilType: String,
    val detail: String,
    val steps: List<String>
)
