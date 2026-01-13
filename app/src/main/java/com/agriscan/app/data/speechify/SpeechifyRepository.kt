package com.agriscan.app.data.speechify

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class SpeechifyRepository {
    private val TAG = "SpeechifyRepository"
    private val API_KEY = "kFxDaU3lnUzxV-Qe1Hxx28U-ReaIToVOMKeFe_ZtS2s="
    private val BASE_URL = "https://api.sws.speechify.com/v1/audio/speech"
    
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.INFO
        }
    }
    
    /**
     * Generate speech audio from text using Speechify API
     * @param text The text to convert to speech
     * @param voiceId Optional voice ID (default: "george")
     * @return Result containing audio URL or error
     */
    suspend fun generateSpeech(
        text: String,
        voiceId: String = "george"
    ): Result<String> {
        return try {
            Log.d(TAG, "Generating speech for text (${text.length} chars)")
            
            val request = SpeechifyRequest(
                input = text,
                voice_id = voiceId,
                audio_format = "mp3",
                sample_rate = 24000,
                speed = 1.0
            )
            
            val response = client.post(BASE_URL) {
                header(HttpHeaders.Authorization, "Bearer $API_KEY")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            if (response.status.value in 200..299) {
                val speechifyResponse = response.body<SpeechifyResponse>()
                
                if (speechifyResponse.audio_url != null) {
                    Log.d(TAG, "✅ Speechify API success - Audio URL received")
                    Result.success(speechifyResponse.audio_url)
                } else if (speechifyResponse.audio_data != null) {
                    // If base64 audio data is returned instead of URL
                    Log.d(TAG, "✅ Speechify API success - Audio data received")
                    Result.success("data:audio/mp3;base64,${speechifyResponse.audio_data}")
                } else {
                    Log.e(TAG, "Speechify API returned no audio: ${speechifyResponse.error}")
                    Result.failure(Exception(speechifyResponse.error ?: "No audio data received"))
                }
            } else {
                Log.e(TAG, "Speechify API returned status: ${response.status.value}")
                Result.failure(Exception("API returned status ${response.status.value}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate speech", e)
            Result.failure(e)
        }
    }
    
    /**
     * Clean up resources
     */
    fun close() {
        client.close()
    }
}
