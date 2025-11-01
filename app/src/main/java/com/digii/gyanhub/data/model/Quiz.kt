package com.digii.gyanhub.data.model

data class Quiz(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val classId: Int = 0,
    val questions: List<Question> = emptyList(),
    val difficulty: String = "medium", // easy, medium, hard
    val totalPoints: Int = 0,
    val timeLimit: Int = 0 // in minutes
)

