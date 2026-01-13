package com.agriscan.app.data.chat

import kotlinx.serialization.Serializable

/**
 * Represents a single chat message
 */
@Serializable
data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Represents a complete conversation
 */
@Serializable
data class Conversation(
    val id: String = java.util.UUID.randomUUID().toString(),
    val messages: List<ChatMessage> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Groq API request format
 * Groq API request
 */
@kotlinx.serialization.Serializable
data class GroqChatRequest(
    val model: String = "llama-3.1-70b-versatile",
    val messages: List<GroqMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 1024,
    val top_p: Double = 1.0,
    val stream: Boolean = false
)

@kotlinx.serialization.Serializable
data class GroqMessage(
    val role: String,
    val content: String
)

/**
 * Groq API response
 */
@kotlinx.serialization.Serializable
data class GroqChatResponse(
    val id: String = "",
    val choices: List<GroqChoice> = emptyList(),
    val usage: GroqUsage? = null
)

@kotlinx.serialization.Serializable
data class GroqChoice(
    val message: GroqMessage,
    val finish_reason: String? = null
)

@kotlinx.serialization.Serializable
data class GroqUsage(
    val prompt_tokens: Int = 0,
    val completion_tokens: Int = 0,
    val total_tokens: Int = 0
)
