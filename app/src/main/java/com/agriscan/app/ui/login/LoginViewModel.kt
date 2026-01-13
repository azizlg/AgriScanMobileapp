package com.agriscan.app.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.auth.AuthRepository
import com.agriscan.app.data.models.Profile
import com.agriscan.app.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the login screen
 * Manages login state and business logic
 */
class LoginViewModel : ViewModel() {
    
    private val authRepository = AuthRepository()
    private val TAG = "LoginViewModel"
    
    // Login state
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()
    
    // Form state
    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()
    
    /**
     * Update email field
     */
    fun onEmailChange(email: String) {
        _formState.value = _formState.value.copy(
            email = email,
            emailError = null // Clear error when user types
        )
    }
    
    /**
     * Update password field
     */
    fun onPasswordChange(password: String) {
        _formState.value = _formState.value.copy(
            password = password,
            passwordError = null // Clear error when user types
        )
    }
    
    /**
     * Toggle password visibility
     */
    fun onPasswordVisibilityToggle() {
        _formState.value = _formState.value.copy(
            isPasswordVisible = !_formState.value.isPasswordVisible
        )
    }
    
    /**
     * Validate form and perform login
     */
    fun onLoginClick() {
        Log.d(TAG, "Login button clicked")
        val currentForm = _formState.value
        
        // Validate inputs
        val emailError = ValidationUtils.getEmailError(currentForm.email)
        val passwordError = ValidationUtils.getPasswordError(currentForm.password)
        
        if (emailError != null || passwordError != null) {
            Log.w(TAG, "Validation failed - email: $emailError, password: $passwordError")
            _formState.value = currentForm.copy(
                emailError = emailError,
                passwordError = passwordError
            )
            return
        }
        
        Log.d(TAG, "Validation passed, attempting login with email: ${currentForm.email}")
        // Perform login
        performLogin(currentForm.email, currentForm.password)
    }
    
    /**
     * Perform login with Supabase
     */
    private fun performLogin(email: String, password: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Setting state to Loading")
                _loginState.value = LoginState.Loading
                
                Log.d(TAG, "Calling authRepository.signIn")
                val result = authRepository.signIn(email, password)
                
                result.fold(
                    onSuccess = { profile ->
                        Log.d(TAG, "Login successful! Profile: ${profile.username}")
                        _loginState.value = LoginState.Success(profile)
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Login failed: ${exception.message}", exception)
                        _loginState.value = LoginState.Error(
                            exception.message ?: "An unexpected error occurred"
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error during login", e)
                _loginState.value = LoginState.Error("Unexpected error: ${e.message}")
            }
        }
    }
    
    /**
     * Reset login state to idle
     */
    fun resetLoginState() {
        Log.d(TAG, "Resetting login state to Idle")
        _loginState.value = LoginState.Idle
    }
}
