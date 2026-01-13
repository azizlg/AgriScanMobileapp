package com.agriscan.app.utils

import java.util.regex.Pattern

/**
 * Utility object for input validation
 */
object ValidationUtils {
    
    private const val MIN_PASSWORD_LENGTH = 6
    
    private val EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9+._%\\-]{1,256}" +
        "@" +
        "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
        "(" +
        "\\." +
        "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
        ")+"
    )
    
    /**
     * Validate email format
     * @param email Email address to validate
     * @return true if valid, false otherwise
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && EMAIL_PATTERN.matcher(email).matches()
    }
    
    /**
     * Validate password requirements
     * @param password Password to validate
     * @return true if valid, false otherwise
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= MIN_PASSWORD_LENGTH
    }
    
    /**
     * Get email validation error message
     * @param email Email to validate
     * @return Error message if invalid, null if valid
     */
    fun getEmailError(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !isValidEmail(email) -> "Please enter a valid email address"
            else -> null
        }
    }
    
    /**
     * Get password validation error message
     * @param password Password to validate
     * @return Error message if invalid, null if valid
     */
    fun getPasswordError(password: String): String? {
        return when {
            password.isBlank() -> "Password is required"
            password.length < MIN_PASSWORD_LENGTH -> "Password must be at least $MIN_PASSWORD_LENGTH characters"
            else -> null
        }
    }
}
