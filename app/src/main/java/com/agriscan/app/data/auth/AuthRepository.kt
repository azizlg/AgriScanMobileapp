package com.agriscan.app.data.auth

import android.util.Log
import com.agriscan.app.data.clerk.ClerkRepository
import com.agriscan.app.data.models.Profile
import com.agriscan.app.data.models.ProfileCreateRequest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/**
 * Repository for authentication operations
 * Uses Clerk for authentication and Supabase for profile storage
 */
class AuthRepository {
    
    private val supabase = SupabaseClient.client
    private val clerkRepository = ClerkRepository()
    private val TAG = "AuthRepository"
    
    /**
     * Sign in with email and password using Clerk authentication
     * Then fetch/create profile from Supabase
     * @return Result containing Profile on success, or error message on failure
     */
    suspend fun signIn(email: String, password: String): Result<Profile> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting sign in flow for email: $email")
            
            // Step 1: Authenticate with Clerk
            Log.d(TAG, "Authenticating with Clerk...")
            val clerkResult = withTimeout(15000) {
                clerkRepository.signIn(email, password)
            }
            
            // Check if Clerk authentication succeeded
            if (clerkResult.isFailure) {
                val error = clerkResult.exceptionOrNull()
                Log.e(TAG, "Clerk authentication failed: ${error?.message}")
                return@withContext Result.failure(
                    Exception("Authentication failed: ${error?.message ?: "Unknown error"}")
                )
            }
            
            val clerkUser = clerkResult.getOrNull()
            if (clerkUser == null) {
                Log.e(TAG, "Clerk user is null despite successful result")
                return@withContext Result.failure(Exception("Authentication failed - no user data"))
            }
            
            Log.d(TAG, "Clerk authentication successful! User ID: ${clerkUser.id}")
            
            // Step 2: Fetch or create profile in Supabase using Clerk ID
            Log.d(TAG, "Fetching/creating profile in Supabase...")
            val profile = fetchOrCreateProfile(clerkUser.id, email)
            
            Log.d(TAG, "Profile ready: ${profile.username}")
            Result.success(profile)
            
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            Log.e(TAG, "Sign in timeout", e)
            Result.failure(Exception("Request timed out. Please check your connection."))
        } catch (e: Exception) {
            Log.e(TAG, "Sign in error: ${e.message}", e)
            Result.failure(handleAuthException(e))
        }
    }
    
    /**
     * Fetch user profile from Supabase database, create if doesn't exist
     * Uses clerk_id column for matching Clerk user ID
     */
    private suspend fun fetchOrCreateProfile(clerkUserId: String, email: String): Profile {
        try {
            Log.d(TAG, "Fetching profile with clerk_id: $clerkUserId")
            
            // Fetch all profiles and find matching clerk_id
            val profiles = supabase.from("profiles")
                .select()
                .decodeList<Profile>()
            
            Log.d(TAG, "Found ${profiles.size} total profiles in database")
            
            // Find profile with matching clerk_id
            val existingProfile = profiles.firstOrNull { it.clerkId == clerkUserId }
            
            if (existingProfile != null) {
                Log.d(TAG, "Existing profile found: ${existingProfile.username}")
                return existingProfile
            }
            
            Log.d(TAG, "No existing profile found, creating new one...")
            // Profile doesn't exist, create new one
            val username = email.substringBefore("@")
            
            val newProfileRequest = ProfileCreateRequest(
                clerkId = clerkUserId,
                username = username,
                email = email,
                points = 1000,
                role = "user"
            )
            
            Log.d(TAG, "Inserting new profile with username: $username")
            val createdProfile = supabase.from("profiles")
                .insert(newProfileRequest)
                .decodeSingle<Profile>()
            
            Log.d(TAG, "Profile created successfully: ${createdProfile.username}")
            return createdProfile
        } catch (e: Exception) {
            Log.e(TAG, "Error in fetchOrCreateProfile: ${e.message}", e)
            throw Exception("Failed to fetch or create profile: ${e.message}")
        }
    }
    
    /**
     * Handle and convert authentication exceptions to user-friendly messages
     */
    private fun handleAuthException(exception: Exception): Exception {
        val errorMsg = exception.message?.lowercase() ?: ""
        val message = when {
            errorMsg.contains("invalid login credentials") ||
            errorMsg.contains("invalid credentials") ->
                "Invalid email or password"
            
            errorMsg.contains("user not found") ||
            errorMsg.contains("no account found") ->
                "No account found with this email"
            
            errorMsg.contains("network") ->
                "Network error. Please check your connection"
            
            errorMsg.contains("timeout") ->
                "Request timed out. Please try again"
            
            errorMsg.contains("email") && errorMsg.contains("verified") ->
                "Please verify your email address"
            
            else -> "Authentication failed: ${exception.message}"
        }
        return Exception(message)
    }
}
