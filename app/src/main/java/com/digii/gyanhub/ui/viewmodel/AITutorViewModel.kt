package com.digii.gyanhub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digii.gyanhub.data.model.ChatMessage
import com.digii.gyanhub.data.repository.AITutorRepository
import com.digii.gyanhub.data.api.ApiModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AITutorUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AITutorViewModel(
    private val repository: AITutorRepository = ApiModule.aiTutorRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AITutorUiState())
    val uiState: StateFlow<AITutorUiState> = _uiState.asStateFlow()
    
    init {
        // Add welcome message
        addWelcomeMessage()
    }
    
    private fun addWelcomeMessage() {
        val welcomeMessage = ChatMessage(
            content = "Hello! I'm GyanAI, your smart study assistant. " +
                    "Feel free to ask me any questions about your studies, and I'll help you understand! 🎓",
            isUser = false
        )
        _uiState.value = _uiState.value.copy(
            messages = listOf(welcomeMessage)
        )
    }
    
    fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        val userMessage = ChatMessage(
            content = message.trim(),
            isUser = true
        )
        
        // Add user message to list
        val currentMessages = _uiState.value.messages + userMessage
        _uiState.value = _uiState.value.copy(
            messages = currentMessages,
            isLoading = true,
            error = null
        )
        
        viewModelScope.launch {
            val result = repository.sendMessage(message, currentMessages)
            result.onSuccess { response ->
                val aiMessage = ChatMessage(
                    content = response,
                    isUser = false
                )
                _uiState.value = _uiState.value.copy(
                    messages = currentMessages + aiMessage,
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to get response"
                )
                
                // Add error message to chat
                val errorMessage = ChatMessage(
                    content = "Sorry, I encountered an error. Please try again later.",
                    isUser = false
                )
                _uiState.value = _uiState.value.copy(
                    messages = currentMessages + errorMessage
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

