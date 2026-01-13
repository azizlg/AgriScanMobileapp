package com.agriscan.app.data.financial

import kotlin.math.abs

/**
 * Financial calculation engine for farm profitability analysis
 * Implements all core financial formulas and metrics
 */
object FinancialCalculator {
    
    /**
     * Calculate net profit
     * Formula: Net Profit = Revenue - Expenses
     */
    fun calculateNetProfit(revenue: Double, expenses: Double): Double {
        return revenue - expenses
    }
    
    /**
     * Calculate profit per hectare
     * Formula: Profit per Hectare = Net Profit / Area (Ha)
     */
    fun calculateProfitPerHectare(netProfit: Double, areaHectares: Double): Double {
        if (areaHectares <= 0) return 0.0
        return netProfit / areaHectares
    }
    
    /**
     * Calculate ROI (Return on Investment)
     * Formula: ROI% = ((Net Profit / Total Investment) × 100)
     */
    fun calculateROI(netProfit: Double, totalInvestment: Double): Double {
        if (totalInvestment <= 0) return 0.0
        return (netProfit / totalInvestment) * 100
    }
    
    /**
     * Calculate break-even yield
     * Formula: Break-Even Yield = Total Costs / Current Market Price
     * 
     * @param totalCosts Total production costs
     * @param marketPricePerUnit Current selling price per unit
     * @return Yield needed to break even (in crop-specific units)
     */
    fun calculateBreakEvenYield(totalCosts: Double, marketPricePerUnit: Double): Double {
        if (marketPricePerUnit <= 0) return 0.0
        return totalCosts / marketPricePerUnit
    }
    
    /**
     * Calculate cost distribution from transactions
     */
    fun calculateCostDistribution(transactions: List<FinancialTransaction>): CostDistribution {
        val debitTx = transactions.filter { it.transactionType == TransactionType.DEBIT.name }
        
        val fertilizerCost = debitTx
            .filter { it.category == ExpenseCategory.FERTILIZER.name }
            .sumOf { it.amount }
        
        val seedsCost = debitTx
            .filter { it.category == ExpenseCategory.SEEDS.name }
            .sumOf { it.amount }
        
        val laborCost = debitTx
            .filter { it.category == ExpenseCategory.LABOR.name }
            .sumOf { it.amount }
        
        val irrigationCost = debitTx
            .filter { it.category == ExpenseCategory.IRRIGATION.name }
            .sumOf { it.amount }
        
        val pesticidesCost = debitTx
            .filter { it.category == ExpenseCategory.PESTICIDES.name }
            .sumOf { it.amount }
        
        val equipmentCost = debitTx
            .filter { it.category == ExpenseCategory.EQUIPMENT.name }
            .sumOf { it.amount }
        
        val pruningCost = debitTx
            .filter { it.category == ExpenseCategory.PRUNING.name }
            .sumOf { it.amount }
        
        val otherCost = debitTx
            .filter { it.category == ExpenseCategory.OTHER.name }
            .sumOf { it.amount }
        
        val totalCost = fertilizerCost + seedsCost + laborCost + irrigationCost +
                pesticidesCost + equipmentCost + pruningCost + otherCost
        
        return CostDistribution(
            fertilizerCost = fertilizerCost,
            fertilizerPercent = if (totalCost > 0) (fertilizerCost / totalCost) * 100 else 0.0,
            seedsCost = seedsCost,
            seedsPercent = if (totalCost > 0) (seedsCost / totalCost) * 100 else 0.0,
            laborCost = laborCost,
            laborPercent = if (totalCost > 0) (laborCost / totalCost) * 100 else 0.0,
            irrigationCost = irrigationCost,
            irrigationPercent = if (totalCost > 0) (irrigationCost / totalCost) * 100 else 0.0,
            pesticidesCost = pesticidesCost,
            pesticidesPercent = if (totalCost > 0) (pesticidesCost / totalCost) * 100 else 0.0,
            equipmentCost = equipmentCost,
            equipmentPercent = if (totalCost > 0) (equipmentCost / totalCost) * 100 else 0.0,
            pruningCost = pruningCost,
            pruningPercent = if (totalCost > 0) (pruningCost / totalCost) * 100 else 0.0,
            otherCost = otherCost,
            otherPercent = if (totalCost > 0) (otherCost / totalCost) * 100 else 0.0,
            totalCost = totalCost
        )
    }
    
    /**
     * Calculate total revenue from credit transactions
     */
    fun calculateTotalRevenue(transactions: List<FinancialTransaction>): Double {
        return transactions
            .filter { it.transactionType == TransactionType.CREDIT.name }
            .sumOf { it.amount }
    }
    
    /**
     * Calculate total expenses from debit transactions
     */
    fun calculateTotalExpenses(transactions: List<FinancialTransaction>): Double {
        return transactions
            .filter { it.transactionType == TransactionType.DEBIT.name }
            .sumOf { it.amount }
    }
    
    /**
     * Calculate comprehensive field financial metrics
     */
    fun calculateFieldMetrics(
        fieldId: String,
        cropType: CropType,
        areaHectares: Double,
        transactions: List<FinancialTransaction>,
        currentMarketPrice: Double
    ): FieldFinancialMetrics {
        val totalRevenue = calculateTotalRevenue(transactions)
        val totalExpenses = calculateTotalExpenses(transactions)
        val netProfit = calculateNetProfit(totalRevenue, totalExpenses)
        val profitPerHectare = calculateProfitPerHectare(netProfit, areaHectares)
        val roi = calculateROI(netProfit, totalExpenses)
        val breakEvenYield = calculateBreakEvenYield(totalExpenses, currentMarketPrice)
        val costDistribution = calculateCostDistribution(transactions)
        
        return FieldFinancialMetrics(
            fieldId = fieldId,
            cropType = cropType,
            areaHectares = areaHectares,
            totalRevenue = totalRevenue,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            profitPerHectare = profitPerHectare,
            roi = roi,
            breakEvenYield = breakEvenYield,
            costDistribution = costDistribution,
            currentMarketPrice = currentMarketPrice
        )
    }
    
    /**
     * Calculate revenue with quality grade adjustment
     */
    fun calculateAdjustedRevenue(
        basePrice: Double,
        quantity: Double,
        qualityGrade: QualityGrade
    ): Double {
        return basePrice * quantity * qualityGrade.multiplier
    }
    
    /**
     * Determine if a field is profitable
     */
    fun isProfitable(netProfit: Double): Boolean {
        return netProfit > 0
    }
    
    /**
     * Calculate profit margin percentage
     * Formula: Profit Margin% = (Net Profit / Revenue) × 100
     */
    fun calculateProfitMargin(netProfit: Double, revenue: Double): Double {
        if (revenue <= 0) return 0.0
        return (netProfit / revenue) * 100
    }
    
    /**
     * Get expense category with highest cost
     */
    fun getHighestExpenseCategory(costDistribution: CostDistribution): String {
        val categories = mapOf(
            "Fertilizer" to costDistribution.fertilizerCost,
            "Seeds/Seedlings" to costDistribution.seedsCost,
            "Labor" to costDistribution.laborCost,
            "Irrigation" to costDistribution.irrigationCost,
            "Pesticides" to costDistribution.pesticidesCost,
            "Equipment" to costDistribution.equipmentCost,
            "Pruning" to costDistribution.pruningCost,
            "Other" to costDistribution.otherCost
        )
        
        return categories.maxByOrNull { it.value }?.key ?: "Unknown"
    }
    
    /**
     * Format currency amount with MAD
     */
    fun formatCurrency(amount: Double): String {
        return "${String.format("%.2f", abs(amount))} MAD"
    }
    
    /**
     * Format percentage
     */
    fun formatPercentage(percent: Double): String {
        return "${String.format("%.1f", percent)}%"
    }
    
    /**
     * Get profit status color indicator
     */
    fun getProfitStatusColor(netProfit: Double): String {
        return when {
            netProfit > 0 -> "GREEN"
            netProfit < 0 -> "RED"
            else -> "GRAY"
        }
    }
    
    /**
     * Get ROI status message
     */
    fun getROIStatus(roi: Double): String {
        return when {
            roi >= 30 -> "Excellent ROI"
            roi >= 15 -> "Good ROI"
            roi >= 5 -> "Moderate ROI"
            roi >= 0 -> "Low ROI"
            else -> "Negative ROI - Loss"
        }
    }
}
