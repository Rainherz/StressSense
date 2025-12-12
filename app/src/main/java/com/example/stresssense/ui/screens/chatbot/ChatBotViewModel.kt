package com.example.stresssense.ui.screens.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stresssense.domain.model.ChatMessage
import com.example.stresssense.domain.model.MessageSender
import com.example.stresssense.domain.model.MessageStatus
import com.example.stresssense.domain.usecase.SendChatMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for ChatBot Screen
 */
data class ChatBotUiState(
    val messages: List<ChatMessage> = emptyList(),
    val currentMessage: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatBotViewModel @Inject constructor(
    private val sendChatMessageUseCase: SendChatMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatBotUiState())
    val uiState: StateFlow<ChatBotUiState> = _uiState.asStateFlow()

    private var isInitialized = false

    init {
        loadMessages()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            // First, start a new conversation to ensure we have a session
            if (!isInitialized) {
                isInitialized = true
                sendChatMessageUseCase.startNewConversation()
            }
            
            // Then observe messages from that session
            sendChatMessageUseCase.observeMessages().collect { messages ->
                android.util.Log.d("ChatBotViewModel", "Received ${messages.size} messages")
                _uiState.update { it.copy(messages = messages) }
            }
        }
    }

    fun updateCurrentMessage(message: String) {
        _uiState.update { it.copy(currentMessage = message) }
    }

    fun sendMessage() {
        val message = _uiState.value.currentMessage.trim()
        if (message.isBlank()) return

        viewModelScope.launch {
            // Add user message to UI
            val userMessage = ChatMessage(
                content = message,
                sender = MessageSender.USER,
                status = MessageStatus.SENDING
            )

            _uiState.update { 
                it.copy(
                    currentMessage = "",
                    isLoading = true,
                    error = null
                )
            }

            // Send message and get AI response
            val result = sendChatMessageUseCase(
                userMessage = message,
                conversationHistory = _uiState.value.messages
            )

            result.fold(
                onSuccess = { aiMessage ->
                    _uiState.update { it.copy(isLoading = false) }
                },
                onFailure = { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "No pude responder. Intenta de nuevo."
                        )
                    }
                }
            )
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            sendChatMessageUseCase.clearHistory()
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
