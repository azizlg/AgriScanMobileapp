package com.agriscan.app.ui.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.auth.SessionManager
import com.agriscan.app.data.models.Profile
import com.agriscan.app.data.auth.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * ViewModel for Profile Tab
 * Manages user profile data and UI state
 */
class ProfileViewModel : ViewModel() {
    
    private val supabase = SupabaseClient.client
    private val TAG = "ProfileViewModel"
    
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    /**
     * Load user profile
     */
    fun loadProfile(userId: String) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            
            try {
                Log.d(TAG, "Loading profile for user: $userId")
                
                // Fetch profile from Supabase
                // Note: userId from session is the profile.id, not clerkId
                val profiles = withContext(Dispatchers.IO) {
                    supabase.from("profiles")
                        .select()
                        .decodeList<Profile>()
                }
                
                // Find profile by id (userId from session is profile.id)
                val profile = profiles.firstOrNull { it.id == userId }
                
                if (profile != null) {
                    Log.d(TAG, "✅ Profile loaded: ${profile.username}")
                    _uiState.value = ProfileUiState.Success(profile)
                } else {
                    Log.w(TAG, "⚠️ Profile not found for user: $userId")
                    _uiState.value = ProfileUiState.Error("Profile not found")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error loading profile: ${e.message}", e)
                _uiState.value = ProfileUiState.Error(
                    e.message ?: "Failed to load profile"
                )
            }
        }
    }
    
    /**
     * Refresh profile data
     */
    fun refresh(userId: String) {
        loadProfile(userId)
    }

    /**
     * Purchase points for user
     * @param userId User's profile ID
     * @param points Amount of points to add
     * @param onSuccess Callback when purchase is successful
     * @param onError Callback when purchase fails
     */
    fun purchasePoints(userId: String, points: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Purchasing $points points for user: $userId")
                
                withContext(Dispatchers.IO) {
                    // 1. Fetch current profile to get current points
                    val profiles = supabase.from("profiles")
                        .select()
                        .decodeList<Profile>()
                        
                    val profile = profiles.firstOrNull { it.id == userId }
                    
                    if (profile != null) {
                        val newPoints = profile.points + points
                        
                        // 2. Update points
                        val updateData = mapOf("points" to newPoints)
                        
                        supabase.from("profiles")
                            .update(updateData) {
                                filter {
                                    eq("id", userId)
                                }
                            }
                            
                        Log.d(TAG, "✅ Points added successfully. New balance: $newPoints")
                    } else {
                        throw Exception("Profile not found")
                    }
                }
                
                // 3. Refresh UI
                loadProfile(userId)
                
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error purchasing points: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Failed to purchase points")
                }
            }
        }
    }
}

/**
 * UI State for Profile Tab
 */
sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val profile: Profile) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

