package com.agriscan.app.data.clerk

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

class ClerkRepository {
    private val TAG = "ClerkRepository"
    
    // Backend API endpoint (not Frontend API)
    private val CLERK_API_URL = "https://api.clerk.com/v1"
    
    // Secret key for Backend API authentication
    private val SECRET_KEY = "sk_test_O7LCQNbCL6SE5aeK9VCLYLrqafbGqpPLexdd9KmHay"

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.ALL
        }
    }

    /**
     * Sign in with email and password via Vercel backend
     * The backend handles password verification with Clerk
     */
    suspend fun signIn(identifier: String, password: String): Result<ClerkUser> {
        return try {
            Log.d(TAG, "Authenticating via backend for: $identifier")
            
            // Validate inputs
            if (identifier.isBlank()) {
                return Result.failure(Exception("Email is required"))
            }
            if (password.isBlank()) {
                return Result.failure(Exception("Password is required"))
            }
            
            // BACKEND_URL should be your deployed Vercel URL
            // Example: https://agriscan-backend-xyz.vercel.app
            val BACKEND_URL = "https://androidagriscan.vercel.app"

            
            Log.d(TAG, "Calling backend endpoint: $BACKEND_URL/api/auth/authenticate")
            
            // Call the backend authentication endpoint
            val response = client.post("$BACKEND_URL/api/auth/authenticate") {
                contentType(ContentType.Application.Json)
                setBody("""
                    {
                        "email": "$identifier",
                        "password": "$password"
                    }
                """.trimIndent())
            }
            
            Log.d(TAG, "Backend response status: ${response.status}")
            
            // Check if request was successful
            if (response.status.value !in 200..299) {
                val errorBody = response.body<String>()
                Log.e(TAG, "Authentication failed: $errorBody")
                
                // Parse error message from response
                val errorMessage = try {
                    val messageRegex = """"error":\s*"([^"]+)"""".toRegex()
                    val match = messageRegex.find(errorBody)
                    match?.groupValues?.get(1) ?: "Invalid email or password"
                } catch (e: Exception) {
                    "Invalid email or password"
                }
                
                return Result.failure(Exception(errorMessage))
            }
            
            // Parse success response
            val authResponse = try {
                response.body<ClerkAuthResponse>()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse response", e)
                return Result.failure(Exception("Authentication error: ${e.message}"))
            }
            
            // Check if authentication was successful
            if (!authResponse.success) {
                Log.e(TAG, "Authentication not successful: ${authResponse.error}")
                return Result.failure(Exception(authResponse.error ?: "Authentication failed"))
            }
            
            // Extract user data
            val userId = authResponse.userId
                ?: return Result.failure(Exception("No user ID in response"))
            
            Log.d(TAG, "✅ Authentication successful! User ID: $userId")
            
            // Create ClerkUser object
            val clerkUser = ClerkUser(
                id = userId,
                primaryEmailAddressId = null, // Not needed for our use case
                firstName = null,
                lastName = null
            )
            
            Result.success(clerkUser)
            
        } catch (e: Exception) {
            Log.e(TAG, "Authentication error: ${e.message}", e)
            e.printStackTrace()
            Result.failure(Exception("Authentication error: ${e.message}"))
        }
    }

    
    
    /**
     * Create a new user account with UNVERIFIED email (requires code verification)
     * Creates user, then marks email as unverified and sends verification code
     */
    suspend fun signUp(email: String, password: String, username: String, gender: String, age: String): Result<ClerkUser> {
        return try {
            Log.d(TAG, "Creating user: $email")
            
            // Build metadata
            val metadataJson = buildString {
                val items = mutableListOf<String>()
                if (gender.isNotEmpty()) {
                    items.add("\"gender\": \"$gender\"")
                }
                if (age.isNotEmpty()) {
                    items.add("\"age\": $age")
                }
                if (items.isNotEmpty()) {
                    append(",\"public_metadata\": {${items.joinToString(", ")}}")
                }
            }
            
            // Step 1: Create user (email will be auto-verified by Backend API)
            val createUserResponse = client.post("$CLERK_API_URL/users") {
                header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                contentType(ContentType.Application.Json)
                setBody("""
                    {
                        "email_address": ["$email"],
                        "username": "$username",
                        "password": "$password"
                        $metadataJson
                    }
                """.trimIndent())
            }
            
            if (createUserResponse.status.value !in 200..299) {
                val errorBody = createUserResponse.body<String>()
                Log.e(TAG, "User creation error: $errorBody")
                
                // Parse error messages
                val errorMessage = try {
                    val messageRegex = """"message":"([^"]+)"""".toRegex()
                    val messages = messageRegex.findAll(errorBody).map { it.groupValues[1] }.toList()
                    messages.joinToString("\n").takeIf { it.isNotEmpty() } ?: "Failed to create account"
                } catch (e: Exception) {
                    "Failed to create account"
                }
                
                return Result.failure(Exception(errorMessage))
            }
            
            val user = createUserResponse.body<ClerkBackendUser>()
            val userId = user.id
            Log.d(TAG, "✅ User created: $userId")
            
            // Get email address ID
            val emailAddressId = if (user.email_addresses.isNotEmpty()) {
                user.email_addresses.first().id
            } else {
                user.primaryEmailAddressId
            }
            
            if (emailAddressId == null) {
                Log.e(TAG, "No email address ID found")
                return Result.failure(Exception("Failed to configure email"))
            }
            
            Log.d(TAG, "Email ID: $emailAddressId")
            
            // Step 2: Update email to UNVERIFIED status
            try {
                Log.d(TAG, "Setting email as unverified...")
                val updateResponse = client.patch("$CLERK_API_URL/email_addresses/$emailAddressId") {
                    header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                    contentType(ContentType.Application.Json)
                    setBody("""
                        {
                            "verified": false
                        }
                    """.trimIndent())
                }
                
                if (updateResponse.status.value in 200..299) {
                    Log.d(TAG, "✅ Email marked as unverified")
                } else {
                    Log.w(TAG, "Failed to unverify email: ${updateResponse.status}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error updating email: ${e.message}")
            }
            
            // Step 3: Send verification code
            try {
                Log.d(TAG, "Sending verification code...")
                val verifyResponse = client.post("$CLERK_API_URL/email_addresses/$emailAddressId/prepare_verification") {
                    header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                    contentType(ContentType.Application.Json)
                    setBody("""
                        {
                            "strategy": "email_code"
                        }
                    """.trimIndent())
                }
                
                if (verifyResponse.status.value in 200..299) {
                    Log.d(TAG, "✅ Verification code sent to $email!")
                } else {
                    val errorBody = verifyResponse.body<String>()
                    Log.w(TAG, "Verification code error: $errorBody")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error sending code: ${e.message}")
            }
            
            val clerkUser = ClerkUser(
                id = userId,
                primaryEmailAddressId = emailAddressId,
                firstName = user.firstName,
                lastName = user.lastName
            )
            
            Result.success(clerkUser)
            
        } catch (e: Exception) {
            Log.e(TAG, "Signup error: ${e.message}", e)
            
            val errorMessage = when {
                e.message?.contains("email", ignoreCase = true) == true &&
                e.message?.contains("taken", ignoreCase = true) == true ->
                    "An account with this email already exists"
                e.message?.contains("username", ignoreCase = true) == true &&
                e.message?.contains("taken", ignoreCase = true) == true ->
                    "This username is already taken"
                e.message?.contains("password", ignoreCase = true) == true ->
                    "Password does not meet requirements"
                else -> "Failed to create account: ${e.message}"
            }
            
            Result.failure(Exception(errorMessage))
        }
    }
    
    /**
     * Verify email using  verification code (OTP)
     */
    suspend fun verifyEmail(email: String, code: String): Result<ClerkUser> {
        return try {
            Log.d(TAG, "Verifying email: $email with code: $code")
            
            // Get the user first
            val usersResponse = client.get("$CLERK_API_URL/users") {
                header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                url {
                    parameters.append("email_address", email)
                }
            }
            
            val users = usersResponse.body<List<ClerkBackendUser>>()
            if (users.isEmpty()) {
                return Result.failure(Exception("User not found"))
            }
            
            val user = users.first()
            val emailAddressId = user.primaryEmailAddressId
            
            if (emailAddressId == null) {
                return Result.failure(Exception("No email address found"))
            }
            
            // Verify the email with the code
            val verifyResponse = client.post("$CLERK_API_URL/email_addresses/$emailAddressId/attempt_verification") {
                header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                contentType(ContentType.Application.Json)
                setBody("""
                    {
                        "code": "$code"
                    }
                """.trimIndent())
            }
            
            Log.d(TAG, "Verification response status: ${verifyResponse.status}")
            
            if (verifyResponse.status.value in 200..299) {
                Log.d(TAG, "✅ Email verified successfully!")
                
                val clerkUser = ClerkUser(
                    id = user.id,
                    primaryEmailAddressId = user.primaryEmailAddressId,
                    firstName = user.firstName,
                    lastName = user.lastName
                )
                
                Result.success(clerkUser)
            } else {
                Result.failure(Exception("Invalid verification code"))
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Email verification error: ${e.message}", e)
            
            val errorMessage = when {
                e.message?.contains("code", ignoreCase = true) == true ->
                    "Invalid verification code"
                e.message?.contains("expired", ignoreCase = true) == true ->
                    "Verification code expired. Please request a new one"
                else -> "Verification failed: ${e.message}"
            }
            
            Result.failure(Exception(errorMessage))
        }
    }
    
    /**
     * Resend verification code to email
     */
    suspend fun resendVerificationCode(email: String): Result<Unit> {
        return try {
            Log.d(TAG, "Resending verification code to: $email")
            
            // Get the user first
            val usersResponse = client.get("$CLERK_API_URL/users") {
                header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                url {
                    parameters.append("email_address", email)
                }
            }
            
            val users = usersResponse.body<List<ClerkBackendUser>>()
            if (users.isEmpty()) {
                return Result.failure(Exception("User not found"))
            }
            
            val user = users.first()
            val emailAddressId = user.primaryEmailAddressId
            
            if (emailAddressId == null) {
                return Result.failure(Exception("No email address found"))
            }
            
            // Resend verification code
            val resendResponse = client.post("$CLERK_API_URL/email_addresses/$emailAddressId/prepare_verification") {
                header(HttpHeaders.Authorization, "Bearer $SECRET_KEY")
                contentType(ContentType.Application.Json)
                setBody("""
                    {
                        "strategy": "email_code"
                    }
                """.trimIndent())
            }
            
            Log.d(TAG, "Resend response status: ${resendResponse.status}")
            
            if (resendResponse.status.value in 200..299) {
                Log.d(TAG, "✅ Verification code resent!")
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to resend code"))
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Resend code error: ${e.message}", e)
            Result.failure(Exception("Failed to resend code: ${e.message}"))
        }
    }
}

/**
 * Clerk Backend API user model
 * Simplified version with fields we need
 */
@Serializable
data class ClerkBackendUser(
    val id: String,
    val email_addresses: List<ClerkEmailAddress> = emptyList(),
    val primary_email_address_id: String? = null,
    val first_name: String? = null,
    val last_name: String? = null
) {
    val primaryEmailAddressId: String?
        get() = primary_email_address_id
    val firstName: String?
        get() = first_name
    val lastName: String?
        get() = last_name
}

@Serializable
data class ClerkEmailAddress(
    val id: String,
    val email_address: String
)

/**
 * Response from Vercel backend authentication endpoint
 */
@Serializable
data class ClerkAuthResponse(
    val success: Boolean,
    val userId: String? = null,
    val email: String? = null,
    val username: String? = null,
    val sessionId: String? = null,
    val error: String? = null
)

