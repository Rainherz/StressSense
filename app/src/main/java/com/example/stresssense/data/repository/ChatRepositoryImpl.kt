package com.example.stresssense.data.repository

import android.util.Log
import com.example.stresssense.data.local.dao.ChatDao
import com.example.stresssense.data.local.entity.ChatMessageEntity
import com.example.stresssense.data.remote.GeminiClient
import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.ChatSession
import com.example.stresssense.domain.model.MessageSender
import com.example.stresssense.domain.model.MessageStatus
import com.example.stresssense.domain.repository.ChatRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val chatDao: ChatDao,
    private val geminiClient: GeminiClient
) : ChatRepository {

    // Use StateFlow to track current session - allows reacting to session changes
    private val _currentSessionId = MutableStateFlow(UUID.randomUUID().toString())
    private val currentSessionId: String get() = _currentSessionId.value

    override suspend fun sendMessage(
        message: String,
        conversationHistory: List<ChatMessage>
    ): Result<ChatMessage> {
        return try {
            Log.d("ChatRepository", "Sending message to Gemini: $message")
            val response = geminiClient.sendChatMessage(message, conversationHistory)

            response.fold(
                onSuccess = { responseText ->
                    Log.d("ChatRepository", "Received response: ${responseText.take(50)}...")
                    val aiMessage = ChatMessage(
                        content = responseText,
                        sender = MessageSender.AI,
                        status = MessageStatus.SENT
                    )
                    saveMessage(aiMessage)
                    Log.d("ChatRepository", "AI message saved to DB")
                    Result.success(aiMessage)
                },
                onFailure = { error ->
                    Log.e("ChatRepository", "Error from Gemini", error)
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Log.e("ChatRepository", "Exception sending message", e)
            Result.failure(e)
        }
    }

    override suspend fun getCurrentSession(): ChatSession? {
        val messages = chatDao.getMessagesForSession(currentSessionId)
        return if (messages.isNotEmpty()) {
            ChatSession(
                id = currentSessionId,
                messages = messages.map { it.toModel() }
            )
        } else null
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeMessages(): Flow<List<ChatMessage>> {
        // Use flatMapLatest to automatically switch to new session when it changes
        return _currentSessionId.flatMapLatest { sessionId ->
            Log.d("ChatRepository", "Observing messages for session: $sessionId")
            chatDao.observeMessagesForSession(sessionId).map { entities ->
                Log.d("ChatRepository", "Received ${entities.size} messages from DB")
                entities.map { it.toModel() }
            }
        }
    }

    override suspend fun saveMessage(message: ChatMessage) {
        chatDao.insertMessage(message.toEntity(currentSessionId))
    }

    override suspend fun startNewSession(): ChatSession {
        _currentSessionId.value = UUID.randomUUID().toString()
        Log.d("ChatRepository", "Started new session: ${currentSessionId}")
        
        // Add welcome message
        val welcomeMessage = ChatMessage(
            content = "¡Hola! Soy Serena, tu asistente de bienestar emocional. " +
                    "Estoy aquí para escucharte y ayudarte a manejar el estrés. " +
                    "¿Cómo te sientes hoy?",
            sender = MessageSender.AI,
            status = MessageStatus.SENT
        )
        saveMessage(welcomeMessage)

        return ChatSession(
            id = currentSessionId,
            messages = listOf(welcomeMessage)
        )
    }

    override suspend fun getChatHistory(): List<ChatSession> {
        val sessionIds = chatDao.getAllSessionIds()
        return sessionIds.map { sessionId ->
            val messages = chatDao.getMessagesForSession(sessionId)
            ChatSession(
                id = sessionId,
                messages = messages.map { it.toModel() }
            )
        }
    }

    override suspend fun clearHistory() {
        chatDao.deleteAll()
        startNewSession()
    }

    private fun ChatMessageEntity.toModel(): ChatMessage {
        return ChatMessage(
            id = id,
            content = content,
            sender = MessageSender.valueOf(sender),
            timestamp = timestamp,
            status = MessageStatus.valueOf(status)
        )
    }

    private fun ChatMessage.toEntity(sessionId: String): ChatMessageEntity {
        return ChatMessageEntity(
            id = id,
            sessionId = sessionId,
            content = content,
            sender = sender.name,
            timestamp = timestamp,
            status = status.name
        )
    }
}
