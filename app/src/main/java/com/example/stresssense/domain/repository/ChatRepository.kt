package com.example.stresssense.domain.repository

import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.ChatSession
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    suspend fun sendMessage(message: String, conversationHistory: List<ChatMessage>): Result<ChatMessage>

    suspend fun getCurrentSession(): ChatSession?

    fun observeMessages(): Flow<List<ChatMessage>>

    suspend fun saveMessage(message: ChatMessage)

    suspend fun startNewSession(): ChatSession

    suspend fun getChatHistory(): List<ChatSession>

    suspend fun clearHistory()
}
