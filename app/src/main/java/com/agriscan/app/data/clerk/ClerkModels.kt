package com.agriscan.app.data.clerk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ClerkSignInRequest(
    val identifier: String,
    val password: String
)

@Serializable
data class ClerkSignInResponse(
    val status: String? = null,
    val response: ClerkResponseData? = null,
    val client: ClerkClient? = null,
    val errors: List<ClerkError>? = null,
    @SerialName("message")
    val message: String? = null
)

@Serializable
data class ClerkError(
    val message: String,
    val code: String
)

@Serializable
data class ClerkResponseData(
    val status: String,
    val session_id: String? = null
)

@Serializable
data class ClerkClient(
    val sessions: List<ClerkSession> = emptyList(),
    @SerialName("last_active_session_id")
    val lastActiveSessionId: String? = null,
    @SerialName("sign_in")
    val signIn: ClerkSignInAttempt? = null
)

@Serializable
data class ClerkSignInAttempt(
    val id: String,
    val status: String
)

@Serializable
data class ClerkSession(
    val id: String,
    val user: ClerkUser,
    val status: String
)

@Serializable
data class ClerkUser(
    val id: String,
    @SerialName("primary_email_address_id")
    val primaryEmailAddressId: String? = null,
    @SerialName("first_name")
    val firstName: String? = null,
    @SerialName("last_name")
    val lastName: String? = null
)
