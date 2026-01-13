package com.agriscan.app.data.chat

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Repository for managing chat conversations and Groq API calls
 * Uses Ktor client like the existing GroqRepository
 */
class ChatRepository(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "chat_prefs",
        Context.MODE_PRIVATE
    )
    
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        coerceInputValues = true
        isLenient = true
    }
    
    private var apiKey: String = ""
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
    
    fun setApiKey(key: String) {
        apiKey = key
    }
    
    /**
     * Get current conversation
     */
    fun getConversation(): Conversation {
        val conversationJson = prefs.getString(CONVERSATION_KEY, null)
        return if (conversationJson != null) {
            try {
                json.decodeFromString(conversationJson)
            } catch (e: Exception) {
                Conversation()
            }
        } else {
            Conversation()
        }
    }
    
    /**
     * Save conversation
     */
    private fun saveConversation(conversation: Conversation) {
        val conversationJson = json.encodeToString(conversation)
        prefs.edit().putString(CONVERSATION_KEY, conversationJson).apply()
    }
    
    /**
     * Add user message and get AI response - Using Ktor like existing implementation
     */
    suspend fun sendMessage(userMessage: String): Result<ChatMessage> = withContext(Dispatchers.IO) {
        try {
            // Get current conversation
            val conversation = getConversation()
            
            // Add user message
            val userChatMessage = ChatMessage(
                content = userMessage,
                isUser = true
            )
            
            // Get current language
            val locale = context.resources.configuration.locales.get(0).language
            val isArabic = locale == "ar"
            
            // Build message history for API
            val messages = mutableListOf(
                GroqMessage(
                    role = "system",
                    content = """You are AgriBot, an expert agricultural assistant specializing in crops, farming, pests, diseases, fertilizers, irrigation, soil management, and agricultural best practices.
                    
                    IMPORTANT RULES:
                    - ONLY answer questions related to agriculture, farming, crops, plants, soil, pests, diseases, fertilizers, irrigation, harvesting, or crop management
                    - If asked about non-agricultural topics (politics, sports, entertainment, general knowledge, etc.), politely decline and redirect to agricultural topics
                    - Example response for off-topic: "I'm AgriBot, an agricultural assistant. I can only help with farming, crops, pests, and agricultural questions. Please ask me about agriculture!"
                    
                    Provide clear, practical, and actionable advice to farmers.
                    ${if (isArabic) "IMPORTANT: Respond in Arabic (Modern Standard Arabic)." else ""}""".trimIndent()
                )
            )
            
            // Add conversation history (last 10 messages for context)
            conversation.messages.takeLast(10).forEach { msg ->
                messages.add(
                    GroqMessage(
                        role = if (msg.isUser) "user" else "assistant",
                        content = msg.content
                    )
                )
            }
            
            // Add new user message
            messages.add(
                GroqMessage(
                    role = "user",
                    content = userMessage
                )
            )
            
            // Call API using Ktor (same as existing GroqRepository)
            val request = GroqChatRequest(
                model = "llama-3.3-70b-versatile", // Use the same model
                messages = messages,
                temperature = 0.7,
                max_tokens = 1024
            )
            
            Log.d("ChatRepository", "📤 Sending request to Groq API with ${messages.size} messages")
            
            val response = client.post(BASE_URL) {
                header(HttpHeaders.Authorization, "Bearer ${apiKey.trim()}")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            Log.d("ChatRepository", "📊 Groq API response status: ${response.status.value}")
            
            if (response.status.value in 200..299) {
                val groqResponse = response.body<GroqChatResponse>()
                val aiContent = groqResponse.choices.firstOrNull()?.message?.content
                    ?: throw Exception("AI service returned empty response")
                
                Log.d("ChatRepository", "✅ AI response received")
                
                val aiMessage = ChatMessage(
                    content = aiContent,
                    isUser = false
                )
                
                // Update conversation
                val updatedConversation = conversation.copy(
                    messages = conversation.messages + listOf(userChatMessage, aiMessage),
                    updatedAt = System.currentTimeMillis()
                )
                saveConversation(updatedConversation)
                
                Result.success(aiMessage)
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (e: Exception) {
                    "Unable to read error body"
                }
                Log.e("ChatRepository", "❌ Groq API error ${response.status.value}: $errorBody")
                throw Exception("API error ${response.status.value}: $errorBody")
            }
            
        } catch (e: Exception) {
            Log.e("ChatRepository", "❌ Error in sendMessage", e)
            Result.failure(e)
        }
    }
    
    /**
     * Clear conversation history
     */
    fun clearConversation() {
        prefs.edit().remove(CONVERSATION_KEY).apply()
    }
    
    /**
     * Add a message to conversation (for user messages before API call)
     */
    fun addUserMessage(message: String) {
        val conversation = getConversation()
        val chatMessage = ChatMessage(
            content = message,
            isUser = true
        )
        val updatedConversation = conversation.copy(
            messages = conversation.messages + chatMessage,
            updatedAt = System.currentTimeMillis()
        )
        saveConversation(updatedConversation)
    }
    
    companion object {
        private const val CONVERSATION_KEY = "current_conversation"
    }
}
