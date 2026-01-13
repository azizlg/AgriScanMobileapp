package com.agriscan.app.ui.login

import com.agriscan.app.data.models.Profile

/**
 * Sealed class representing different states of the login process
 */
sealed class LoginState {
    /**
     * Initial state, no action taken
     */
    object Idle : LoginState()
    
    /**
     * Login in progress
     */
    object Loading : LoginState()
    
    /**
     * Login successful
     * @param profile User profile data
     */
    data class Success(val profile: Profile) : LoginState()
    
    /**
     * Login failed
     * @param message Error message to display
     */
    data class Error(val message: String) : LoginState()
}

/**
 * Data class representing the login form state
 */
data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false
)
