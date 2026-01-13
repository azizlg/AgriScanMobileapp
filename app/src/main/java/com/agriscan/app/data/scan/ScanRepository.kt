package com.agriscan.app.data.scan

import android.util.Log
import com.agriscan.app.data.auth.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Repository for scan-related operations with Supabase
 */
class ScanRepository {
    
    private val supabase = SupabaseClient.client
    private val TAG = "ScanRepository"
    
    /**
     * Save a scan to Supabase database
     * @param scanRequest The scan data to save
     * @return Result containing the created ScanRecord or error
     */
    suspend fun saveScan(scanRequest: CreateScanRequest): Result<ScanRecord> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting scan save process...")
            Log.d(TAG, "User ID: ${scanRequest.user_id}")

            // 1. Fetch current user profile to check points
            val profiles = supabase.from("profiles")
                .select()
                .decodeList<com.agriscan.app.data.models.Profile>()
                
            val userProfile = profiles.firstOrNull { it.id == scanRequest.user_id }
            
            if (userProfile == null) {
                Log.e(TAG, "❌ Profile not found for user: ${scanRequest.user_id}")
                return@withContext Result.failure(Exception("User profile not found"))
            }

            Log.d(TAG, "Current Points: ${userProfile.points}")

            // 2. Check if user has enough points
            if (userProfile.points < 5) {
                Log.e(TAG, "❌ Insufficient points. Required: 5, Available: ${userProfile.points}")
                return@withContext Result.failure(Exception("Insufficient points. You need 5 points to scan."))
            }

            // 3. Deduct points
            val newPoints = userProfile.points - 5
            Log.d(TAG, "Deducting 5 points. New Balance: $newPoints")
            
            // 4. Update profile with new points
            // We use a map for the update to only target the points field
            val updateData = mapOf("points" to newPoints)
            
            supabase.from("profiles")
                .update(updateData) {
                    filter {
                        eq("id", scanRequest.user_id)
                    }
                }
            
            Log.d(TAG, "✅ Points deducted successfully")

            // 5. Save the scan
            Log.d(TAG, "Saving scan record...")
            val createdScan = supabase.from("scans")
                .insert(scanRequest)
                .decodeSingle<ScanRecord>()
            
            Log.d(TAG, "✅ Scan saved successfully! ID: ${createdScan.id}")
            Result.success(createdScan)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error saving scan: ${e.message}", e)
            e.printStackTrace()
            Result.failure(Exception("Failed to save scan: ${e.message}"))
        }
    }
    
    /**
     * Get all scans for a specific user
     * @param userId The user's ID
     * @return Result containing list of scan records or error
     */
    suspend fun getUserScans(userId: String): Result<List<ScanRecord>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching scans for user: $userId")
            
            val scans = supabase.from("scans")
                .select()
                .decodeList<ScanRecord>()
                .filter { it.user_id == userId }
                .sortedByDescending { it.created_at }
            
            Log.d(TAG, "✅ Found ${scans.size} scans for user")
            Result.success(scans)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching scans: ${e.message}", e)
            Result.failure(Exception("Failed to fetch scans: ${e.message}"))
        }
    }
    
    /**
     * Get a specific scan by ID
     * @param scanId The scan's ID
     * @return Result containing the scan record or error
     */
    suspend fun getScan(scanId: String): Result<ScanRecord> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching scan with ID: $scanId")
            
            val scans = supabase.from("scans")
                .select()
                .decodeList<ScanRecord>()
            
            val scan = scans.firstOrNull { it.id == scanId }
            
            if (scan != null) {
                Log.d(TAG, "✅ Scan found")
                Result.success(scan)
            } else {
                Log.w(TAG, "❌ Scan not found")
                Result.failure(Exception("Scan not found"))
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error fetching scan: ${e.message}", e)
            Result.failure(Exception("Failed to fetch scan: ${e.message}"))
        }
    }
}
