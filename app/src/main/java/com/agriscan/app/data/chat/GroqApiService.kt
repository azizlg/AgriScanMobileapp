package com.agriscan.app.data.chat

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * Retrofit service for Groq API
 */
interface GroqApiService {
    
    @Headers("Content-Type: application/json")
    @POST("openai/v1/chat/completions")
    suspend fun sendMessage(
        @Body request: GroqChatRequest
    ): GroqChatResponse
    
    companion object {
        const val BASE_URL = "https://api.groq.com/"
        
        // System prompt for agricultural assistant
        const val SYSTEM_PROMPT = """You are AgriBot, an expert agricultural assistant specializing in crop cultivation. 
You have deep knowledge about:
- Crop requirements (temperature, soil, water, nutrients)
- Pest and disease management
- Fertilization schedules and NPK ratios
- Best cultivation practices
- Harvesting and storage techniques
- Crop varieties and their characteristics

Provide concise, practical advice to farmers. Use simple language and be specific with recommendations.
When discussing crops, reference scientific names and best practices.
Always prioritize sustainable and safe agricultural methods."""
    }
}
