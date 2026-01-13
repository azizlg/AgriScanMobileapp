package com.agriscan.app.ui.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.auth.AuthRepository
import com.agriscan.app.data.clerk.ClerkRepository
import com.agriscan.app.data.models.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.util.Log

/**
 * ViewModel for signup screen
 */
class SignupViewModel : ViewModel() {
    private val TAG = "SignupViewModel"
    private val clerkRepository = ClerkRepository()
    private val authRepository = AuthRepository()
    
    private val _signupState = MutableStateFlow<SignupState>(SignupState.Idle)
    val signupState: StateFlow<SignupState> = _signupState
    
    private val _formState = MutableStateFlow(SignupFormState())
    val formState: StateFlow<SignupFormState> = _formState
    
    fun onEmailChanged(email: String) {
        _formState.value = _formState.value.copy(email = email)
    }
    
    fun onPasswordChanged(password: String) {
        _formState.value = _formState.value.copy(password = password)
    }
    
    fun onConfirmPasswordChanged(confirmPassword: String) {
        _formState.value = _formState.value.copy(confirmPassword = confirmPassword)
    }
    
    fun onUsernameChanged(username: String) {
        _formState.value = _formState.value.copy(username = username)
    }
    
    fun onGenderChanged(gender: String) {
        _formState.value = _formState.value.copy(gender = gender)
    }
    
    fun onAgeChanged(age: String) {
        // Only allow numbers
        if (age.isEmpty() || age.all { it.isDigit() }) {
            _formState.value = _formState.value.copy(age = age)
        }
    }
    
    fun onSignupClicked() {
        val state = _formState.value
        
        Log.d(TAG, "Signup button clicked")
        
        // Validate form
        if (!validateForm(state)) {
            return
        }
        
        Log.d(TAG, "Form validation passed, creating account for: ${state.email}")
        performSignup(state.email, state.password, state.username, state.gender, state.age)
    }
    
    private fun validateForm(state: SignupFormState): Boolean {
        // Email validation
        if (state.email.isBlank()) {
            _signupState.value = SignupState.Error("Email is required")
            return false
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            _signupState.value = SignupState.Error("Please enter a valid email address")
            return false
        }
        
        // Username validation
        if (state.username.isBlank()) {
            _signupState.value = SignupState.Error("Username is required")
            return false
        }
        
        if (state.username.length < 4) {
            _signupState.value = SignupState.Error("Username must be at least 4 characters")
            return false
        }
        
        if (state.username.length > 64) {
            _signupState.value = SignupState.Error("Username must be less than 64 characters")
            return false
        }
        
        // Password validation
        if (state.password.isBlank()) {
            _signupState.value = SignupState.Error("Password is required")
            return false
        }
        
        if (state.password.length < 8) {
            _signupState.value = SignupState.Error("Password must be at least 8 characters")
            return false
        }
        
        // Confirm password validation
        if (state.password != state.confirmPassword) {
            _signupState.value = SignupState.Error("Passwords do not match")
            return false
        }
        
        // Gender validation (optional)
        // Age validation (optional)
        if (state.age.isNotEmpty()) {
            val ageInt = state.age.toIntOrNull()
            if (ageInt == null || ageInt < 1 || ageInt > 120) {
                _signupState.value = SignupState.Error("Please enter a valid age (1-120)")
                return false
            }
        }
        
        return true
    }
    
    private fun performSignup(email: String, password: String, username: String, gender: String, age: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Setting state to Loading")
                _signupState.value = SignupState.Loading
                
                Log.d(TAG, "Calling clerkRepository.signUp")
                val result = clerkRepository.signUp(email, password, username, gender, age)
                
                result.fold(
                    onSuccess = { clerkUser ->
                        Log.d(TAG, "Signup successful! User ID: ${clerkUser.id}")
                        _signupState.value = SignupState.EmailVerificationSent(email)
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Signup failed: ${exception.message}", exception)
                        _signupState.value = SignupState.Error(
                            exception.message ?: "An unexpected error occurred"
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error during signup", e)
                _signupState.value = SignupState.Error("Unexpected error: ${e.message}")
            }
        }
    }
    
    fun resetSignupState() {
        _signupState.value = SignupState.Idle
    }
}

/**
 * State for signup form inputs
 */
data class SignupFormState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val username: String = "",
    val gender: String = "",
    val age: String = ""
)

/**
 * Sealed class for signup states
 */
sealed class SignupState {
    object Idle : SignupState()
    object Loading : SignupState()
    data class EmailVerificationSent(val email: String) : SignupState()
    data class Success(val profile: Profile) : SignupState()
    data class Error(val message: String) : SignupState()
}
