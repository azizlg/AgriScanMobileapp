package com.agriscan.app.data.groq

import kotlinx.serialization.Serializable

@Serializable
data class GroqRequest(
    val messages: List<GroqMessage>,
    val model: String,
    val temperature: Double,
    val max_tokens: Int = 1024
)

@Serializable
data class GroqMessage(
    val role: String,
    val content: String
)

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice>
)

@Serializable
data class GroqChoice(
    val message: GroqMessage
)

/**
 * Response from disease analysis containing structured recommendations
 */
data class DiseaseAnalysisResponse(
    val aboutDisease: String,
    val treatmentRecommendations: String,
    val preventionTips: String,
    val rawResponse: String
)

