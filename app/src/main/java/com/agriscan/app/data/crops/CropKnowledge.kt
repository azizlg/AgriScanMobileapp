package com.agriscan.app.data.crops

import kotlinx.serialization.Serializable

/**
 * Crop categories for filtering
 */
enum class CropCategory(val displayNameRes: Int) {
    TREE(com.agriscan.app.R.string.category_tree),
    FIELD_CROP(com.agriscan.app.R.string.category_field),
    VEGETABLE(com.agriscan.app.R.string.category_vegetable)
}

/**
 * Drought sensitivity levels
 */
enum class DroughtSensitivity {
    LOW,      // Can tolerate extended dry periods
    MODERATE, // Needs regular irrigation
    HIGH      // Very sensitive to water stress
}

/**
 * Price volatility indicators
 */
enum class PriceVolatility {
    LOW,      // Stable prices
    MODERATE, // Some seasonal variation
    HIGH      // Highly variable prices
}

/**
 * Temperature requirements
 */
@Serializable
data class TemperatureRequirement(
    val optimalMin: Double,
    val optimalMax: Double,
    val absoluteMin: Double,
    val absoluteMax: Double,
    val unit: String = "°C"
)

/**
 * Soil pH requirements
 */
@Serializable
data class SoilPHRequirement(
    val min: Double,
    val max: Double,
    val optimal: Double
)

/**
 * Botanical requirements
 */
@Serializable
data class BotanicalRequirements(
    val temperature: TemperatureRequirement,
    val soilPH: SoilPHRequirement,
    val soilTypes: List<String>,
    val altitudeRange: Pair<Int, Int>?, // min to max meters
    val sunlightHours: Int // minimum hours per day
)

/**
 * Growth stage information
 */
@Serializable
data class GrowthStage(
    val name: String,
    val duration: String,
    val keyActivities: List<String>,
    val criticalFactors: List<String>,
    val imageUrl: String? = null
)

/**
 * Cultivation timeline
 */
@Serializable
data class CultivationTimeline(
    val plantingMonthsStart: String,
    val plantingMonthsEnd: String,
    val harvestMonthsStart: String,
    val harvestMonthsEnd: String,
    val totalCycleDays: Int,
    val growthStages: List<GrowthStage>
)

/**
 * Nutrient removal rates and requirements
 */
@Serializable
data class NutrientBenchmarks(
    val nRemovalPerTon: Double, // kg N per ton of yield
    val pRemovalPerTon: Double, // kg P per ton of yield
    val kRemovalPerTon: Double, // kg K per ton of yield
    val recommendedNPKRatio: String, // e.g., "15-15-15"
    val organicAmendments: List<String>,
    val micronutrients: List<String>, // e.g., Zn, B, Fe
    val fertilizerSchedule: List<FertilizationStage>
)

/**
 * Fertilization stage timing
 */
@Serializable
data class FertilizationStage(
    val stage: String,
    val timing: String,
    val npkAmount: String,
    val notes: String
)

/**
 * Water requirements and irrigation
 */
@Serializable
data class WaterNeeds(
    val annualRequirement: Int, // mm or m³/ha
    val peakDailyRequirement: Double, // mm/day or L/plant/day
    val droughtSensitivity: String,
    val criticalStages: List<String>,
    val irrigationMethods: List<String>,
    val waterEfficiency: String // Low, Moderate, High
)

/**
 * Common diseases and pests
 */
@Serializable
data class PestDisease(
    val name: String,
    val type: String, // Disease, Pest, Weed
    val severity: String, // Low, Moderate, High
    val symptoms: String,
    val management: List<String>,
    val imageUrl: String? = null
)

/**
 * Financial benchmarks
 */
@Serializable
data class FinancialBenchmarks(
    val averageYieldPerHa: Double, // tons/ha
    val yieldRange: Pair<Double, Double>, // min to max
    val averageCostPerHa: Double, // in local currency
    val laborDaysPerHa: Int,
    val priceVolatility: String,
    val marketDemand: String, // Low, Moderate, High
    val exportPotential: Boolean
)

/**
 * External resources and links
 */
@Serializable
data class ExternalResource(
    val title: String,
    val type: String, // Article, Video, PDF, Website
    val url: String,
    val source: String,
    val language: String = "English"
)

/**
 * Complete crop knowledge object
 */
@Serializable
data class CropKnowledge(
    val cropId: String,
    val commonName: String,
    val scientificName: String,
    val arabicName: String,
    val emoji: String,
    val category: String,
    val shortDescription: String,
    val images: List<String>,
    
    // Detailed Information
    val botanicalRequirements: BotanicalRequirements,
    val cultivationTimeline: CultivationTimeline,
    val nutrientBenchmarks: NutrientBenchmarks,
    val waterNeeds: WaterNeeds,
    val commonVarieties: List<String>,
    val pestsAndDiseases: List<PestDisease>,
    val financialBenchmarks: FinancialBenchmarks,
    val resources: List<ExternalResource>,
    
    // Additional Info
    val bestPractices: List<String>,
    val commonMistakes: List<String>,
    val harvestingTips: List<String>,
    val storageGuidelines: String,
    val certificationOptions: List<String>
)

/**
 * Search filter criteria
 */
data class CropFilter(
    val category: CropCategory? = null,
    val searchQuery: String = ""
)
