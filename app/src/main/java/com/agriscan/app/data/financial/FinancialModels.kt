package com.agriscan.app.data.financial

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Core crop types supported by the financial module
 */
enum class CropType(val displayName: String, val unit: String, val unitLabel: String) {
    APPLE("Apple", "box", "MAD per Box"),
    CITRUS("Citrus", "box", "MAD per Box"),
    CORN("Corn", "ton", "MAD per Ton"),
    GRAPES("Grapes", "kg", "MAD per Kg"),
    OLIVE("Olive", "liter", "MAD per Liter of Oil"),
    PALM("Palm", "kg", "MAD per Kg of Dates"),
    POTATO("Potato", "ton", "MAD per Ton"),
    TOMATO("Tomato", "kg", "MAD per Kg"),
    WATERMELON("Watermelon", "kg", "MAD per Kg");
    
    val isPerennial: Boolean
        get() = this in listOf(APPLE, CITRUS, GRAPES, OLIVE, PALM)
    
    val isAnnual: Boolean
        get() = !isPerennial
}

/**
 * Quality grade system for harvest
 */
enum class QualityGrade(val displayName: String, val multiplier: Double) {
    PREMIUM("Premium", 1.3),
    GRADE_A("Grade A", 1.15),
    GRADE_B("Grade B", 1.0),
    GRADE_C("Grade C", 0.85),
    REJECT("Reject/Waste", 0.3)
}

/**
 * Transaction type for ledger entries
 */
enum class TransactionType {
    DEBIT,   // Expense
    CREDIT   // Revenue
}

/**
 * Expense categories
 */
enum class ExpenseCategory(val displayName: String) {
    FERTILIZER("Fertilizer"),
    SEEDS("Seeds/Seedlings"),
    LABOR("Labor"),
    IRRIGATION("Irrigation/Water"),
    PESTICIDES("Pesticides"),
    EQUIPMENT("Equipment Rental"),
    PRUNING("Pruning (Perennials)"),
    OTHER("Other")
}

/**
 * Financial transaction model - links to Field_ID and Crop_Type
 */
@Serializable
data class FinancialTransaction(
    val id: String,
    @SerialName("field_id")
    val fieldId: String,  // Links to GPS mapped field
    @SerialName("crop_type")
    val cropType: String,  // CropType enum value
    @SerialName("transaction_type")
    val transactionType: String,  // DEBIT or CREDIT
    @SerialName("category")
    val category: String? = null,  // Expense category (for debits)
    @SerialName("amount")
    val amount: Double,  // Amount in MAD
    @SerialName("description")
    val description: String = "",
    @SerialName("date")
    val date: String,  // ISO date format
    @SerialName("user_id")
    val userId: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String,
    
    // Specific fields for expenses
    @SerialName("labor_hours")
    val laborHours: Double? = null,
    @SerialName("irrigation_kwh")
    val irrigationKwh: Double? = null,
    @SerialName("fertilizer_amount_kg")
    val fertilizerAmountKg: Double? = null,
    
    // Specific fields for revenue
    @SerialName("harvest_weight")
    val harvestWeight: Double? = null,  // In crop-specific units
    @SerialName("quality_grade")
    val qualityGrade: String? = null,
    @SerialName("selling_price_per_unit")
    val sellingPricePerUnit: Double? = null
)

/**
 * Field financial summary - aggregated data per field
 */
@Serializable
data class FieldFinancialSummary(
    @SerialName("field_id")
    val fieldId: String,
    @SerialName("field_name")
    val fieldName: String,
    @SerialName("crop_type")
    val cropType: String,
    @SerialName("area_hectares")
    val areaHectares: Double,
    @SerialName("total_revenue")
    val totalRevenue: Double,
    @SerialName("total_expenses")
    val totalExpenses: Double,
    @SerialName("net_profit")
    val netProfit: Double,
    @SerialName("profit_per_hectare")
    val profitPerHectare: Double,
    @SerialName("roi_percentage")
    val roiPercentage: Double,
    @SerialName("break_even_yield")
    val breakEvenYield: Double,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)

/**
 * Cost distribution breakdown
 */
data class CostDistribution(
    val fertilizerCost: Double,
    val fertilizerPercent: Double,
    val seedsCost: Double,
    val seedsPercent: Double,
    val laborCost: Double,
    val laborPercent: Double,
    val irrigationCost: Double,
    val irrigationPercent: Double,
    val pesticidesCost: Double,
    val pesticidesPercent: Double,
    val equipmentCost: Double,
    val equipmentPercent: Double,
    val pruningCost: Double,
    val pruningPercent: Double,
    val otherCost: Double,
    val otherPercent: Double,
    val totalCost: Double
)

/**
 * Financial metrics for a field
 */
data class FieldFinancialMetrics(
    val fieldId: String,
    val cropType: CropType,
    val areaHectares: Double,
    val totalRevenue: Double,
    val totalExpenses: Double,
    val netProfit: Double,
    val profitPerHectare: Double,
    val roi: Double,  // Return on Investment %
    val breakEvenYield: Double,  // Yield needed to break even
    val costDistribution: CostDistribution,
    val currentMarketPrice: Double  // Current selling price per unit
)

/**
 * Request model for creating a transaction
 */
@Serializable
data class CreateTransactionRequest(
    @SerialName("field_id")
    val fieldId: String,
    @SerialName("crop_type")
    val cropType: String,
    @SerialName("transaction_type")
    val transactionType: String,
    @SerialName("category")
    val category: String? = null,
    @SerialName("amount")
    val amount: Double,
    @SerialName("description")
    val description: String = "",
    @SerialName("date")
    val date: String,
    @SerialName("user_id")
    val userId: String,
    @SerialName("labor_hours")
    val laborHours: Double? = null,
    @SerialName("irrigation_kwh")
    val irrigationKwh: Double? = null,
    @SerialName("fertilizer_amount_kg")
    val fertilizerAmountKg: Double? = null,
    @SerialName("harvest_weight")
    val harvestWeight: Double? = null,
    @SerialName("quality_grade")
    val qualityGrade: String? = null,
    @SerialName("selling_price_per_unit")
    val sellingPricePerUnit: Double? = null
)

/**
 * Saved field configuration - links GPS field to crop and financial tracking
 */
@Serializable
data class FieldConfiguration(
    val id: String,
    @SerialName("field_id")
    val fieldId: String,  // From GPS mapping
    @SerialName("field_name")
    val fieldName: String,
    @SerialName("crop_type")
    val cropType: String,
    @SerialName("area_hectares")
    val areaHectares: Double,
    @SerialName("planting_date")
    val plantingDate: String? = null,
    @SerialName("expected_harvest_date")
    val expectedHarvestDate: String? = null,
    @SerialName("user_id")
    val userId: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)
