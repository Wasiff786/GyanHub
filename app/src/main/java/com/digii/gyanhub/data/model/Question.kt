package com.digii.gyanhub.data.model

data class Question(
    val id: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0,
    val explanation: String? = null,
    val points: Int = 1
)

