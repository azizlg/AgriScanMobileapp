package com.agriscan.app.data.groq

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

class GroqRepository {
    private val TAG = "GroqRepository"
    private val API_KEY = "YOUR_GROQ_API_KEY_HERE" // TODO: Move to secure configuration
    private val BASE_URL = "https://api.groq.com/openai/v1/chat/completions"
    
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
    
    suspend fun getWeatherSuggestion(
        temperature: String,
        condition: String,
        windSpeed: Double,
        humidity: Int,
        sprayingCondition: String,
        location: String,
        language: String = "en"
    ): Result<String> {
        return try {
            val isArabic = language == "ar"
            val prompt = """
                You are an expert agricultural advisor. Based on current weather in $location, provide specific farming advice.
                
                WEATHER DATA:
                📍 Location: $location  
                🌡️ Temperature: $temperature
                ☁️ Condition: $condition
                💨 Wind: ${windSpeed.toInt()} km/h
                💧 Humidity: $humidity%
                🚜 Spraying: $sprayingCondition
                
                Provide 3-4 sentences covering:
                1. Should farmers spray pesticides/fertilizers NOW or WAIT? Be specific.
                2. WHY these conditions are favorable/unfavorable for spraying
                3. WHEN to spray (e.g., "within 2 hours", "wait until tomorrow evening", "postpone 24-48 hours")
                4. Alternative farm activities if spraying is not recommended
                
                Be direct, practical, and actionable. Focus on crop protection and optimal spraying timing.
                
                IMPORTANT: Respond completely in ${if (isArabic) "Arabic (Modern Standard Arabic)" else "English"}.
            """.trimIndent()
            
            val request = GroqRequest(
                messages = listOf(
                    GroqMessage(role = "system", content = "You are an expert agricultural advisor specializing in weather-based crop management and pesticide application timing. Provide clear, actionable guidance.${if (isArabic) " Reply in Arabic." else ""}"),
                    GroqMessage(role = "user", content = prompt)
                ),
                model = "llama-3.3-70b-versatile",
                temperature = 0.7,
                max_tokens = 500
            )
            
            Log.d(TAG, "📤 Sending request to Groq API...")
            Log.d(TAG, "Prompt preview: ${prompt.take(150)}...")
            Log.d(TAG, "API Key (first 10 chars): ${API_KEY.take(10)}...")
            Log.d(TAG, "Request model: ${request.model}")
            Log.d(TAG, "Request temperature: ${request.temperature}")
            Log.d(TAG, "Request max_tokens: ${request.max_tokens}")
            
            val response = client.post(BASE_URL) {
                header(HttpHeaders.Authorization, "Bearer ${API_KEY.trim()}")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            Log.d(TAG, "📊 Groq API response status: ${response.status.value}")
            
            if (response.status.value in 200..299) {
                val groqResponse = response.body<GroqResponse>()
                val suggestion = groqResponse.choices.firstOrNull()?.message?.content ?: "Unable to generate suggestion"
                Log.d(TAG, "✅ Groq API success! Suggestion: ${suggestion.take(100)}...")
                Result.success(suggestion)
            } else {
                // Detailed error logging
                val errorBody = try { 
                    response.body<String>() 
                } catch (e: Exception) { 
                    "Unable to read error body: ${e.message}"
                }
                Log.e(TAG, "❌ Groq API Authentication Failed!")
                Log.e(TAG, "Status Code: ${response.status.value}")
                Log.e(TAG, "Status Description: ${response.status.description}")
                Log.e(TAG, "Error Response: $errorBody")
                Log.e(TAG, "Request URL: $BASE_URL")
                Log.e(TAG, "API Key (last 10 chars): ...${API_KEY.takeLast(10)}")
                Log.e(TAG, "Error details: $errorBody")
                Result.failure(Exception("Groq API error ${response.status.value}: $errorBody"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception calling Groq: ${e.javaClass.simpleName} - ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    /**
     * Analyze plant disease and provide comprehensive recommendations
     * Based on the web app's Grok LLM implementation
     */
    suspend fun analyzePlantDisease(
        cropName: String,
        diseaseName: String,
        confidenceDetails: String,
        language: String = "en"
    ): Result<DiseaseAnalysisResponse> {
        return try {
            val isArabic = language == "ar"
            val prompt = """
                You are an expert plant pathologist and agricultural consultant. Analyze the following plant disease case:

                Crop/Plant: $cropName
                Diagnosed Disease: $diseaseName
                Confidence Data: $confidenceDetails

                Provide a comprehensive analysis in the following EXACT format (use these exact headings ${if (isArabic) "but translate the content to Arabic" else ""}):

                **ABOUT THE DISEASE**
                Provide a clear explanation of this disease, its causes, how it spreads, and its impact on the plant. Include symptoms farmers should look for.

                **TREATMENT RECOMMENDATIONS**
                List specific, actionable treatments including:
                - Immediate actions to take
                - Organic/biological treatments
                - Chemical treatments (if necessary)
                - Application methods and timing

                **PREVENTION TIPS**
                Provide practical prevention strategies including:
                - Cultural practices
                - Resistant varieties
                - Environmental management
                - Monitoring techniques

                Keep each section concise but informative. Use simple language that farmers can easily understand and implement.
                
                IMPORTANT: Respond in ${if (isArabic) "Arabic (Modern Standard Arabic)" else "English"}. Keep the English headings wrapped in ** ** but you may translate them if you prefer, as long as they are distinct sections.
                Actually, please use these specific keys for parsing if possible, or just standard structure.
                Best approach: Keep the headings in English for parsing: **ABOUT THE DISEASE**, **TREATMENT RECOMMENDATIONS**, **PREVENTION TIPS**, but the content MUST be in ${if (isArabic) "Arabic" else "English"}.
            """.trimIndent()
            
            val request = GroqRequest(
                messages = listOf(
                    GroqMessage(role = "system", content = "You are an expert plant pathologist and agricultural consultant specializing in crop disease management. Provide clear, actionable guidance.${if (isArabic) " Respond in Arabic." else ""}"),
                    GroqMessage(role = "user", content = prompt)
                ),
                model = "llama-3.3-70b-versatile",
                temperature = 0.7,
                max_tokens = 1500
            )
            
            Log.d(TAG, "📤 Sending disease analysis request to Groq API...")
            Log.d(TAG, "Crop: $cropName, Disease: $diseaseName")
            
            val response = client.post(BASE_URL) {
                header(HttpHeaders.Authorization, "Bearer ${API_KEY.trim()}")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            Log.d(TAG, "📊 Groq API response status: ${response.status.value}")
            
            if (response.status.value in 200..299) {
                val groqResponse = response.body<GroqResponse>()
                val analysis = groqResponse.choices.firstOrNull()?.message?.content ?: ""
                
                if (analysis.isNotEmpty()) {
                    val parsed = parseDiseaseAnalysis(analysis, language)
                    Log.d(TAG, "✅ Disease analysis successful!")
                    Result.success(parsed)
                } else {
                    Log.e(TAG, "❌ Empty response from Groq API")
                    Result.failure(Exception("Empty response from Groq API"))
                }
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (e: Exception) {
                    "Unable to read error body"
                }
                Log.e(TAG, "❌ Groq API error ${response.status.value}: $errorBody")
                Result.failure(Exception("Groq API error ${response.status.value}: $errorBody"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception calling Groq for disease analysis: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Parse Groq AI response into structured sections
     */
    private fun parseDiseaseAnalysis(response: String, language: String): DiseaseAnalysisResponse {
        Log.d(TAG, "⚙️ Parsing disease analysis response...")
        val isArabic = language == "ar"
        
        var aboutDisease = ""
        var treatmentRecommendations = ""
        var preventionTips = ""
        
        try {
            // Extract sections using regex matching the exact headings
            val aboutPattern = Regex("\\*\\*ABOUT THE DISEASE\\*\\*([\\s\\S]*?)(?=\\*\\*TREATMENT RECOMMENDATIONS\\*\\*|\$)", RegexOption.IGNORE_CASE)
            val treatmentPattern = Regex("\\*\\*TREATMENT RECOMMENDATIONS\\*\\*([\\s\\S]*?)(?=\\*\\*PREVENTION TIPS\\*\\*|\$)", RegexOption.IGNORE_CASE)
            val preventionPattern = Regex("\\*\\*PREVENTION TIPS\\*\\*([\\s\\S]*?)\$", RegexOption.IGNORE_CASE)
            
            aboutPattern.find(response)?.let {
                aboutDisease = it.groupValues[1].trim()
            }
            
            treatmentPattern.find(response)?.let {
                treatmentRecommendations = it.groupValues[1].trim()
            }
            
            preventionPattern.find(response)?.let {
                preventionTips = it.groupValues[1].trim()
            }
            
            // Fallback: if parsing fails, use the entire response for "about"
            if (aboutDisease.isEmpty() && treatmentRecommendations.isEmpty() && preventionTips.isEmpty()) {
                Log.w(TAG, "Primary parsing failed, using fallback")
                aboutDisease = response
                treatmentRecommendations = if (isArabic) "يرجى استشارة خبير زراعي محلي للحصول على توصيات علاجية محددة." 
                    else "Please consult with a local agricultural expert for specific treatment recommendations."
                preventionTips = if (isArabic) "اتبع الممارسات الزراعية الجيدة والمراقبة المنتظمة."
                    else "Follow general good agricultural practices and regular monitoring."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing disease analysis: ${e.message}")
            aboutDisease = response.ifEmpty { if (isArabic) "تحليل المرض غير متاح." else "Disease analysis not available." }
            treatmentRecommendations = if (isArabic) "يرجى استشارة خبراء زراعيين للحصول على نصائح العلاج."
                else "Please consult with agricultural experts for treatment advice."
            preventionTips = if (isArabic) "ممارسة إدارة جيدة للمحاصيل والمراقبة المنتظمة."
                else "Practice good crop management and regular monitoring."
        }
        
        // Ensure no field is empty
        if (aboutDisease.isEmpty()) aboutDisease = if (isArabic) "تحليل المرض غير متاح." else "Disease analysis not available."
        if (treatmentRecommendations.isEmpty()) treatmentRecommendations = if (isArabic) "استشر خبراء زراعيين للحصول على نصائح العلاج." else "Consult agricultural experts for treatment advice."
        if (preventionTips.isEmpty()) preventionTips = if (isArabic) "ممارسة إدارة جيدة للمحاصيل والمراقبة المنتظمة." else "Practice good crop management and regular monitoring."
        
        return DiseaseAnalysisResponse(
            aboutDisease = aboutDisease,
            treatmentRecommendations = treatmentRecommendations,
            preventionTips = preventionTips,
            rawResponse = response
        )
    }
    /**
     * Get fertility advice and fertilizer recommendations
     */
    suspend fun getFertilityConsultation(
        crop: String,
        inputs: Map<String, String>,
        calculatedN: Double,
        calculatedP: Double,
        calculatedK: Double,
        language: String = "en"
    ): Result<String> {
        return try {
            val isArabic = language == "ar"
            val prompt = """
                Act as an expert agronomist. 
                Analyze the following crop data:
                Crop: $crop
                Conditions/Inputs: $inputs
                Calculated Nutrient Requirements: N=${calculatedN}kg, P=${calculatedP}kg, K=${calculatedK}kg.

                Provide two specific things:
                1. "recommendation": A practical fertilizer application strategy. Convert the nutrient needs into actual bags/kg of common fertilizers (e.g., Urea, DAP, MOP, 15-15-15). Be specific.
                2. "insight": A "Pro-Tip" or warning based on the specific crop and inputs provided (e.g. if sandy soil, warn about leaching; if tomato, warn about Calcium).

                Respond ONLY in valid JSON format:
                {
                  "recommendation": "...",
                  "insight": "..."
                }
                
                IMPORTANT: The content values in the JSON (recommendation and insight) MUST be in ${if (isArabic) "Arabic" else "English"}.
            """.trimIndent()
            
            
            val requestClean = GroqRequest(
                messages = listOf(
                    GroqMessage(role = "system", content = "You are an expert agronomist. You MUST reply with valid JSON only."),
                    GroqMessage(role = "user", content = prompt)
                ),
                model = "llama-3.3-70b-versatile",
                temperature = 0.5,
                max_tokens = 1000
            )

            Log.d(TAG, "📤 Sending fertility request to Groq...")
            
            val response = client.post(BASE_URL) {
                header(HttpHeaders.Authorization, "Bearer ${API_KEY.trim()}")
                contentType(ContentType.Application.Json)
                setBody(requestClean)
            }
            
            if (response.status.value in 200..299) {
                val groqResponse = response.body<GroqResponse>()
                val content = groqResponse.choices.firstOrNull()?.message?.content ?: "{}"
                Log.d(TAG, "✅ Groq Fertility success")
                Result.success(content)
            } else {
                val errorBody = response.body<String>()
                Log.e(TAG, "❌ Groq Fertility error: $errorBody")
                Result.failure(Exception("Groq API error: $errorBody"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception in fertility consult: ${e.message}")
            Result.failure(e)
        }
    }
}

