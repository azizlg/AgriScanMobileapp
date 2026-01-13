package com.agriscan.app.data.financial

import android.util.Log
import com.agriscan.app.data.auth.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * Repository for financial operations with Supabase
 * Handles CRUD operations for transactions and field configurations
 */
class FinancialRepository {
    
    private val supabase = SupabaseClient.client
    private val TAG = "FinancialRepository"
    
    /**
     * Create a new financial transaction
     */
    suspend fun createTransaction(request: CreateTransactionRequest): Result<FinancialTransaction> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Creating transaction for field: ${request.fieldId}, type: ${request.transactionType}")
            
            val transaction = supabase.from("financial_transactions")
                .insert(request)
                .decodeSingle<FinancialTransaction>()
            
            Log.d(TAG, "✅ Transaction created: ${transaction.id}")
            Result.success(transaction)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error creating transaction: ${e.message}", e)
            Result.failure(Exception("Failed to create transaction: ${e.message}"))
        }
    }
    
    /**
     * Get all transactions for a specific field
     */
    suspend fun getFieldTransactions(fieldId: String): Result<List<FinancialTransaction>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching transactions for field: $fieldId")
            
            val transactions = supabase.from("financial_transactions")
                .select()
                .decodeList<FinancialTransaction>()
                .filter { it.fieldId == fieldId }
                .sortedByDescending { it.date }
            
            Log.d(TAG, "✅ Found ${transactions.size} transactions")
            Result.success(transactions)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching transactions: ${e.message}", e)
            Result.failure(Exception("Failed to fetch transactions: ${e.message}"))
        }
    }
    
    /**
     * Get all transactions for a user
     */
    suspend fun getUserTransactions(userId: String): Result<List<FinancialTransaction>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching transactions for user: $userId")
            
            val transactions = supabase.from("financial_transactions")
                .select()
                .decodeList<FinancialTransaction>()
                .filter { it.userId == userId }
                .sortedByDescending { it.date }
            
            Log.d(TAG, "✅ Found ${transactions.size} transactions")
            Result.success(transactions)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching transactions: ${e.message}", e)
            Result.failure(Exception("Failed to fetch transactions: ${e.message}"))
        }
    }
    
    /**
     * Delete a transaction
     */
    suspend fun deleteTransaction(transactionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Deleting transaction: $transactionId")
            
            supabase.from("financial_transactions")
                .delete {
                    filter {
                        eq("id", transactionId)
                    }
                }
            
            Log.d(TAG, "✅ Transaction deleted")
            Result.success(Unit)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error deleting transaction: ${e.message}", e)
            Result.failure(Exception("Failed to delete transaction: ${e.message}"))
        }
    }
    
    /**
     * Create or update field configuration
     */
    suspend fun saveFieldConfiguration(config: FieldConfiguration): Result<FieldConfiguration> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Saving field configuration: ${config.fieldName}")
            
            val savedConfig = supabase.from("field_configurations")
                .insert(config)
                .decodeSingle<FieldConfiguration>()
            
            Log.d(TAG, "✅ Field configuration saved")
            Result.success(savedConfig)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error saving field configuration: ${e.message}", e)
            Result.failure(Exception("Failed to save field configuration: ${e.message}"))
        }
    }
    
    /**
     * Get field configuration
     */
    suspend fun getFieldConfiguration(fieldId: String): Result<FieldConfiguration?> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching field configuration: $fieldId")
            
            val configs = supabase.from("field_configurations")
                .select()
                .decodeList<FieldConfiguration>()
                .filter { it.fieldId == fieldId }
            
            val config = configs.firstOrNull()
            Log.d(TAG, if (config != null) "✅ Configuration found" else "ℹ️ No configuration found")
            Result.success(config)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching field configuration: ${e.message}", e)
            Result.failure(Exception("Failed to fetch field configuration: ${e.message}"))
        }
    }
    
    /**
     * Get all field configurations for a user
     */
    suspend fun getUserFieldConfigurations(userId: String): Result<List<FieldConfiguration>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching field configurations for user: $userId")
            
            val configs = supabase.from("field_configurations")
                .select()
                .decodeList<FieldConfiguration>()
                .filter { it.userId == userId }
            
            Log.d(TAG, "✅ Found ${configs.size} field configurations")
            Result.success(configs)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching field configurations: ${e.message}", e)
            Result.failure(Exception("Failed to fetch field configurations: ${e.message}"))
        }
    }
    
    /**
     * Calculate and get field financial summary
     */
    suspend fun getFieldFinancialSummary(fieldId: String): Result<FieldFinancialSummary?> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Calculating financial summary for field: $fieldId")
            
            // Get field configuration
            val configResult = getFieldConfiguration(fieldId)
            val config = configResult.getOrNull() ?: run {
                Log.w(TAG, "No field configuration found")
                return@withContext Result.success(null)
            }
            
            // Get all transactions for the field
            val transactionsResult = getFieldTransactions(fieldId)
            val transactions = transactionsResult.getOrElse { emptyList() }
            
            if (transactions.isEmpty()) {
                Log.w(TAG, "No transactions found for field")
                return@withContext Result.success(null)
            }
            
            // Calculate metrics
            val cropType = CropType.valueOf(config.cropType)
            val currentMarketPrice = getAverageSellingPrice(transactions)
            
            val metrics = FinancialCalculator.calculateFieldMetrics(
                fieldId = fieldId,
                cropType = cropType,
                areaHectares = config.areaHectares,
                transactions = transactions,
                currentMarketPrice = currentMarketPrice
            )
            
            val summary = FieldFinancialSummary(
                fieldId = fieldId,
                fieldName = config.fieldName,
                cropType = config.cropType,
                areaHectares = config.areaHectares,
                totalRevenue = metrics.totalRevenue,
                totalExpenses = metrics.totalExpenses,
                netProfit = metrics.netProfit,
                profitPerHectare = metrics.profitPerHectare,
                roiPercentage = metrics.roi,
                breakEvenYield = metrics.breakEvenYield,
                createdAt = getCurrentTimestamp(),
                updatedAt = getCurrentTimestamp()
            )
            
            Log.d(TAG, "✅ Financial summary calculated - Profit: ${metrics.netProfit} MAD")
            Result.success(summary)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error calculating financial summary: ${e.message}", e)
            Result.failure(Exception("Failed to calculate financial summary: ${e.message}"))
        }
    }
    
    /**
     * Get average selling price from revenue transactions
     */
    private fun getAverageSellingPrice(transactions: List<FinancialTransaction>): Double {
        val revenueTx = transactions.filter {
            it.transactionType == TransactionType.CREDIT.name &&
                    it.sellingPricePerUnit != null &&
                    it.sellingPricePerUnit > 0
        }
        
        return if (revenueTx.isNotEmpty()) {
            revenueTx.mapNotNull { it.sellingPricePerUnit }.average()
        } else {
            0.0
        }
    }
    
    /**
     * Get current timestamp in ISO format
     */
    private fun getCurrentTimestamp(): String {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)
    }
    
    /**
     * Generate unique ID
     */
    fun generateId(): String {
        return UUID.randomUUID().toString()
    }
}
