package com.agriscan.app.data.auth

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages user session data using SharedPreferences
 */
class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "agriscan_session",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_PROFILE_IMAGE_PATH = "profile_image_path"
    }
    
    /**
     * Save user session data
     */
    fun saveUserSession(userId: String, username: String, email: String) {
        prefs.edit().apply {
            putString(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_EMAIL, email)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }
    
    /**
     * Save profile image path
     */
    fun saveProfileImage(path: String) {
        prefs.edit().putString(KEY_PROFILE_IMAGE_PATH, path).apply()
    }
    
    /**
     * Get profile image path
     */
    fun getProfileImage(): String? {
        return prefs.getString(KEY_PROFILE_IMAGE_PATH, null)
    }
    
    /**
     * Get the current user's ID
     */
    fun getUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }
    
    /**
     * Get the current username
     */
    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }
    
    /**
     * Get the current email
     */
    fun getEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }
    
    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
    
    /**
     * Clear user session (logout)
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

