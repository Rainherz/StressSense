package com.example.stresssense.domain.model

import java.util.UUID

/**
 * Represents a chat message in the therapeutic chatbot
 */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val sender: MessageSender,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.SENT
)

/**
 * Who sent the message
 */
enum class MessageSender {
    USER,
    AI
}

/**
 * Message delivery status
 */
enum class MessageStatus {
    SENDING,
    SENT,
    ERROR
}

/**
 * Chat conversation session
 */
data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val startTime: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList(),
    val isActive: Boolean = true
)
