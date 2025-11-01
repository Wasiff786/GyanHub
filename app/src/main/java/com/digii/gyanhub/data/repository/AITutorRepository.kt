package com.digii.gyanhub.data.repository

import com.digii.gyanhub.data.api.ChatCompletionRequest
import com.digii.gyanhub.data.api.Message
import com.digii.gyanhub.data.api.OpenRouterApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AITutorRepository(
    private val api: OpenRouterApi,
    private val apiKey: String
) {
    suspend fun sendMessage(
        userMessage: String,
        conversationHistory: List<com.digii.gyanhub.data.model.ChatMessage>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Build conversation history for context
            val messages = conversationHistory.takeLast(10).map { chatMsg ->
                Message(
                    role = if (chatMsg.isUser) "user" else "assistant",
                    content = chatMsg.content
                )
            }.toMutableList()
            
            // Add system message for better context
            messages.add(
                0,
                Message(
                    role = "system",
                    content = "You are GyanAI, a friendly and helpful AI tutor for students in classes 6-12. " +
                            "Provide clear, concise explanations that are appropriate for the student's level. " +
                            "Use simple language and examples when needed. Be encouraging and supportive."
                )
            )
            
            // Add current user message
            messages.add(
                Message(
                    role = "user",
                    content = userMessage
                )
            )
            
            val request = ChatCompletionRequest(
                model = "minimax/minimax-m2:free",
                messages = messages,
                temperature = 0.7,
                max_tokens = 1000
            )
            
            val response = api.chatCompletion(
                authorization = "Bearer $apiKey",
                request = request
            )
            
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.error != null) {
                    Result.failure(Exception(body.error.message ?: "Unknown error"))
                } else {
                    val assistantMessage = body.choices?.firstOrNull()?.message?.content
                    if (assistantMessage != null) {
                        Result.success(assistantMessage)
                    } else {
                        Result.failure(Exception("Empty response from API"))
                    }
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Result.failure(Exception("API Error: ${response.code()} - $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


