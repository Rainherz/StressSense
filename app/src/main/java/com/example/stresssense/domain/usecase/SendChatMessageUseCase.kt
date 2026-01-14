package com.example.stresssense.domain.usecase

import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.MessageSender
import com.example.stresssense.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {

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

    fun observeMessages(): Flow<List<ChatMessage>> {
        return chatRepository.observeMessages()
    }

    suspend fun startNewConversation() {
        chatRepository.startNewSession()
    }

    suspend fun clearHistory() {
        chatRepository.clearHistory()
    }
}
