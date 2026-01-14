package com.example.stresssense.domain.model

import java.util.UUID


data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val sender: MessageSender,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.SENT
)

enum class MessageSender {
    USER,
    AI
}

enum class MessageStatus {
    SENDING,
    SENT,
    ERROR
}

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val startTime: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList(),
    val isActive: Boolean = true
)
