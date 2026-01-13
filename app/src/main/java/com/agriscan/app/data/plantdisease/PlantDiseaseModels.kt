package com.agriscan.app.data.plantdisease

import kotlinx.serialization.Serializable

/**
 * Main response from the Hugging Face plant disease API
 */
@Serializable
data class PlantDiseaseResponse(
    val species: PredictionDetail? = null,
    val disease: PredictionDetail? = null,
    val meta: MetaInfo? = null
)

/**
 * Detailed prediction information for species or disease
 */
@Serializable
data class PredictionDetail(
    val label: String,
    val confidence: Float,
    val probs: List<Float>? = null,
    val topk: List<List<Float>>? = null  // List of [index, confidence] pairs
)

/**
 * Metadata information like warnings
 */
@Serializable
data class MetaInfo(
    val warning: String? = null
)

/**
 * Legacy model for backward compatibility
 */
@Serializable
data class PlantDiseasePrediction(
    val label: String,
    val confidence: Float
)

