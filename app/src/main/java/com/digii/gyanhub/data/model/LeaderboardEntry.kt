package com.digii.gyanhub.data.model

data class LeaderboardEntry(
    val userId: String = "",
    val userName: String = "",
    val totalScore: Int = 0,
    val quizCount: Int = 0,
    val averageScore: Float = 0f,
    val rank: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)


