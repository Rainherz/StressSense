package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.MessageSender
import com.example.stresssense.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for sending chat messages to the therapeutic AI
 */
class SendChatMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {

    /**
     * Send a message and get AI response
     */
    suspend operator fun invoke(
        userMessage: String,
        conversationHistory: List<ChatMessage>
    ): Result<ChatMessage> {
        // Save user message
        val userChatMessage = ChatMessage(
            content = userMessage,
            sender = MessageSender.USER
        )
        chatRepository.saveMessage(userChatMessage)

        // Send to AI and get response
        return chatRepository.sendMessage(userMessage, conversationHistory)
    }

    /**
     * Observe all messages
     */
    fun observeMessages(): Flow<List<ChatMessage>> {
        return chatRepository.observeMessages()
    }

    /**
     * Start a new conversation
     */
    suspend fun startNewConversation() {
        chatRepository.startNewSession()
    }

    /**
     * Clear chat history
     */
    suspend fun clearHistory() {
        chatRepository.clearHistory()
    }
}
