package com.agriscan.app.ui.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.auth.AuthRepository
import com.agriscan.app.data.clerk.ClerkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.util.Log

/**
 * ViewModel for email verification screen
 */
class VerificationViewModel : ViewModel() {
    private val TAG = "VerificationViewModel"
    private val clerkRepository = ClerkRepository()
    private val authRepository = AuthRepository()
    
    private val _verificationState = MutableStateFlow<VerificationState>(VerificationState.Idle)
    val verificationState: StateFlow<VerificationState> = _verificationState
    
    private val _code = MutableStateFlow("")
    val code: StateFlow<String> = _code
    
    fun onCodeChanged(newCode: String) {
        // Only allow 6 digits
        if (newCode.length <= 6 && newCode.all { it.isDigit() }) {
            _code.value = newCode
        }
    }
    
    fun verifyEmail(email: String, code: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Verifying email: $email with code: $code")
                _verificationState.value = VerificationState.Loading
                
                val result = clerkRepository.verifyEmail(email, code)
                
                result.fold(
                    onSuccess = { clerkUser ->
                        Log.d(TAG, "Email verified successfully!")
                        
                        // Create profile in Supabase
                        // Note: This will be done automatically on first login
                        _verificationState.value = VerificationState.Success
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Verification failed: ${exception.message}", exception)
                        _verificationState.value = VerificationState.Error(
                            exception.message ?: "Verification failed"
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error during verification", e)
                _verificationState.value = VerificationState.Error("Unexpected error: ${e.message}")
            }
        }
    }
    
    fun resendCode(email: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Resending verification code to: $email")
                val result = clerkRepository.resendVerificationCode(email)
                
                result.fold(
                    onSuccess = {
                        Log.d(TAG, "Verification code resent")
                        _verificationState.value = VerificationState.CodeResent
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Resend failed: ${exception.message}", exception)
                        _verificationState.value = VerificationState.Error(
                            exception.message ?: "Failed to resend code"
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error resending code", e)
                _verificationState.value = VerificationState.Error("Unexpected error: ${e.message}")
            }
        }
    }
    
    fun resetState() {
        _verificationState.value = VerificationState.Idle
    }
}

/**
 * Sealed class for verification states
 */
sealed class VerificationState {
    object Idle : VerificationState()
    object Loading : VerificationState()
    object Success : VerificationState()
    object CodeResent : VerificationState()
    data class Error(val message: String) : VerificationState()
}
