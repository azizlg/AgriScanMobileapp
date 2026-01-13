package com.agriscan.app.ui.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.scan.ScanRecord
import com.agriscan.app.data.scan.ScanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * ViewModel for Dashboard Analytics Tab
 * Manages scan data, statistics, and UI state
 */
class DashboardViewModel : ViewModel() {
    
    private val repository = ScanRepository()
    private val TAG = "DashboardViewModel"
    
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    /**
     * Load all scans for a user
     */
    fun loadUserScans(userId: String) {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            
            try {
                Log.d(TAG, "Loading scans for user: $userId")
                val result = repository.getUserScans(userId)
                
                result.onSuccess { scans ->
                    Log.d(TAG, "✅ Loaded ${scans.size} scans")
                    
                    // Filter scans with valid locations
                    val scansWithLocation = scans.filter { it.hasValidLocation() }
                    val scansWithoutLocation = scans.size - scansWithLocation.size
                    
                    if (scansWithoutLocation > 0) {
                        Log.w(TAG, "⚠️ $scansWithoutLocation scans have no valid location data")
                    }
                    
                    // Calculate statistics
                    val healthyCount = scans.count { it.isHealthy() }
                    val unhealthyCount = scans.count { !it.isHealthy() }
                    val recentCount = scans.count { it.isRecent() }
                    
                    // Get 5 most recent scans
                    val recentScans = scans.sortedByDescending { it.created_at }.take(5)
                    
                    val statistics = ScanStatistics(
                        total = scans.size,
                        healthy = healthyCount,
                        unhealthy = unhealthyCount,
                        recent = recentCount,
                        withLocation = scansWithLocation.size
                    )
                    
                    _uiState.value = DashboardUiState.Success(
                        scans = scansWithLocation,
                        allScans = scans,
                        recentScans = recentScans,
                        statistics = statistics
                    )
                }
                
                result.onFailure { error ->
                    Log.e(TAG, "❌ Error loading scans: ${error.message}")
                    _uiState.value = DashboardUiState.Error(
                        error.message ?: "Failed to load scans"
                    )
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Exception loading scans: ${e.message}", e)
                _uiState.value = DashboardUiState.Error(
                    "An unexpected error occurred"
                )
            }
        }
    }
    
    /**
     * Refresh scan data
     */
    fun refresh(userId: String) {
        loadUserScans(userId)
    }
}

/**
 * UI State for Dashboard Analytics Tab
 */
sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Success(
        val scans: List<ScanRecord>,
        val allScans: List<ScanRecord>,
        val recentScans: List<ScanRecord>,
        val statistics: ScanStatistics
    ) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

/**
 * Scan statistics data class
 */
data class ScanStatistics(
    val total: Int,
    val healthy: Int,
    val unhealthy: Int,
    val recent: Int,
    val withLocation: Int
)

/**
 * Extension functions for ScanRecord
 */

/**
 * Parse location string to latitude/longitude pair
 * Supports formats: "lat,lng", "lat, lng", etc.
 */
fun ScanRecord.parseLocation(): Pair<Double, Double>? {
    if (location.isNullOrBlank()) return null
    
    return try {
        val parts = location.split(",").map { it.trim() }
        if (parts.size != 2) return null
        
        val lat = parts[0].toDoubleOrNull() ?: return null
        val lng = parts[1].toDoubleOrNull() ?: return null
        
        // Validate latitude and longitude ranges
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) {
            return null
        }
        
        Pair(lat, lng)
    } catch (e: Exception) {
        null
    }
}

/**
 * Check if scan has valid location data
 */
fun ScanRecord.hasValidLocation(): Boolean {
    return parseLocation() != null
}

/**
 * Check if scan represents a healthy plant
 */
fun ScanRecord.isHealthy(): Boolean {
    // Check if disease is null/empty or result contains "healthy"
    return disease.isNullOrBlank() || 
           result.contains("healthy", ignoreCase = true) ||
           result.contains("no disease", ignoreCase = true)
}

/**
 * Check if scan is recent (within last 7 days)
 */
fun ScanRecord.isRecent(): Boolean {
    if (created_at.isNullOrBlank()) return false
    
    return try {
        val scanDate = ZonedDateTime.parse(created_at, DateTimeFormatter.ISO_DATE_TIME)
        val now = ZonedDateTime.now()
        val daysBetween = ChronoUnit.DAYS.between(scanDate, now)
        daysBetween <= 7
    } catch (e: Exception) {
        false
    }
}

/**
 * Get user-friendly formatted date
 */
fun ScanRecord.formattedDate(): String {
    if (created_at.isNullOrBlank()) return "Unknown date"
    
    return try {
        val scanDate = ZonedDateTime.parse(created_at, DateTimeFormatter.ISO_DATE_TIME)
        val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
        scanDate.format(formatter)
    } catch (e: Exception) {
        "Unknown date"
    }
}
