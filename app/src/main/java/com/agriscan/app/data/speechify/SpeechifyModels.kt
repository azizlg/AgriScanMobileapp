package com.agriscan.app.data.speechify

import kotlinx.serialization.Serializable

@Serializable
data class SpeechifyRequest(
    val input: String,
    val voice_id: String = "george",  // Default to George voice (neutral, clear)
    val audio_format: String = "mp3",
    val sample_rate: Int = 24000,
    val speed: Double = 1.0
)

@Serializable
data class SpeechifyResponse(
    val audio_url: String? = null,
    val audio_data: String? = null,  // Base64 encoded audio data
    val error: String? = null
)

// Speechify voice options
enum class SpeechifyVoice(val id: String, val displayName: String) {
    GEORGE("george", "George - Natural Male"),
    MIA("mia", "Mia - Natural Female"),
    DAVID("david", "David - Professional Male"),
    EMMA("emma", "Emma - Professional Female")
}
