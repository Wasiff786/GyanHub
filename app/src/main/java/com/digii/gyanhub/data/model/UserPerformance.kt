package com.digii.gyanhub.data.model

data class UserPerformance(
    val userId: String = "",
    val dailyUsage: List<Long> = emptyList(), // timestamps
    val quizScores: List<Int> = emptyList(),
    val chapterCompletions: Map<String, Boolean> = emptyMap(), // chapterId to completed
    val materialViews: List<String> = emptyList(), // material IDs
    val lastUpdated: Long = System.currentTimeMillis()
)

data class AppUsage(
    val userId: String = "",
    val date: String = "", // YYYY-MM-DD format
    val duration: Long = 0, // in milliseconds
    val timestamp: Long = System.currentTimeMillis()
)


