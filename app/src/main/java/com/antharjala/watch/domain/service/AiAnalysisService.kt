package com.antharjala.watch.domain.service

import com.antharjala.watch.data.api.GeminiApiService
import com.antharjala.watch.data.model.AiAnalysis
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiAnalysisService @Inject constructor(
    private val geminiApi: GeminiApiService
) {

    private val API_KEY = "AIzaSyDJE7MBzEaEqCOPvzlOAJNKVKEqN6EfKQE"

    suspend fun analyzeWaterCondition(
        depth: Double,
        yield: Double,
        soilType: String,
        recentTrend: String
    ): AiAnalysis? = withContext(Dispatchers.IO) {
        try {
            val prompt = buildAnalysisPrompt(depth, yield, soilType, recentTrend)
            val response = callGemini(prompt)
            parseAiResponse(response)
        } catch (e: Exception) {
            // Fallback response for API failures
            generateFallbackAnalysis(depth, yield, soilType)
        }
    }

    private fun buildAnalysisPrompt(
        depth: Double,
        yield: Double,
        soilType: String,
        trend: String
    ): String {
        return """
            Analyze this groundwater borewell data and provide practical advice:
            - Depth: $depth feet
            - Yield: $yield liters per hour
            - Soil Type: $soilType
            - Recent Trend: $trend
            
            Respond in this exact JSON format with ONLY these 4 fields (no extra text):
            {
              "condition": "one sentence about water quality",
              "rechargeAdvice": "one practical recharge suggestion",
              "savingAdvice": "one water conservation tip",
              "seasonalWarning": "seasonal risk or opportunity"
            }
        """.trimIndent()
    }

    private suspend fun callGemini(prompt: String): String {
        val request = JsonObject().apply {
            val contentsArray = JsonArray()
            val partsArray = JsonArray()
            partsArray.add(JsonObject().apply {
                addProperty("text", prompt)
            })
            val content = JsonObject().apply {
                add("parts", partsArray)
            }
            contentsArray.add(content)
            add("contents", contentsArray)
        }

        return try {
            val response = geminiApi.analyzeWaterCondition(API_KEY, request)
            response.getAsJsonArray("candidates")
                ?.get(0)?.asJsonObject
                ?.getAsJsonObject("content")
                ?.getAsJsonArray("parts")
                ?.get(0)?.asJsonObject
                ?.get("text")?.asString ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun parseAiResponse(responseText: String): AiAnalysis? {
        return try {
            val jsonStr = responseText.substringAfter("{").substringBefore("}")
            if (jsonStr.isEmpty()) return null

            val condition = extractJsonField(responseText, "condition")
            val rechargeAdvice = extractJsonField(responseText, "rechargeAdvice")
            val savingAdvice = extractJsonField(responseText, "savingAdvice")
            val seasonalWarning = extractJsonField(responseText, "seasonalWarning")

            AiAnalysis(
                condition = condition,
                rechargeAdvice = rechargeAdvice,
                savingAdvice = savingAdvice,
                seasonalWarning = seasonalWarning
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun extractJsonField(json: String, fieldName: String): String {
        val pattern = "\"$fieldName\"\\s*:\\s*\"([^\"]+)\"".toRegex()
        return pattern.find(json)?.groupValues?.get(1) ?: "Data not available"
    }

    private fun generateFallbackAnalysis(depth: Double, yield: Double, soilType: String): AiAnalysis {
        val condition = when {
            yield > 200 -> "Groundwater levels are stable with good recovery."
            yield > 100 -> "Moderate groundwater stress detected in this region."
            else -> "Critical groundwater depletion requires immediate intervention."
        }

        val rechargeAdvice = when (soilType) {
            "Sandy" -> "Recharge pit or injection well recommended for sandy soil."
            "Clay" -> "Percolation tank construction suits clay soil well."
            "Rocky" -> "Check dams along streams are effective for rocky terrain."
            else -> "Contour trenching suitable for mixed soil types."
        }

        val savingAdvice = "Drip irrigation and mulching reduce water consumption by 40-50%."

        val seasonalWarning = if (yield < 100) {
            "Pre-monsoon levels critical. Plan recharge before next season."
        } else {
            "Harvest monsoon runoff to build groundwater reserves."
        }

        return AiAnalysis(
            condition = condition,
            rechargeAdvice = rechargeAdvice,
            savingAdvice = savingAdvice,
            seasonalWarning = seasonalWarning
        )
    }
}
