package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.ChatSession
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for chat operations
 */
interface ChatRepository {

    /**
     * Send message to AI and get response
     */
    suspend fun sendMessage(message: String, conversationHistory: List<ChatMessage>): Result<ChatMessage>

    /**
     * Get current chat session
     */
    suspend fun getCurrentSession(): ChatSession?

    /**
     * Observe messages in current session
     */
    fun observeMessages(): Flow<List<ChatMessage>>

    /**
     * Save message locally
     */
    suspend fun saveMessage(message: ChatMessage)

    /**
     * Start a new chat session
     */
    suspend fun startNewSession(): ChatSession

    /**
     * Get chat history
     */
    suspend fun getChatHistory(): List<ChatSession>

    /**
     * Clear all chat history
     */
    suspend fun clearHistory()
}
