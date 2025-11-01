package com.digii.gyanhub.data.model

data class QuizResult(
    val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val score: Int = 0,
    val totalPoints: Int = 0,
    val answers: Map<String, Int> = emptyMap(), // questionId to selectedAnswerIndex
    val completedAt: Long = System.currentTimeMillis()
) {
    fun getPercentage(): Float {
        return if (totalPoints > 0) (score.toFloat() / totalPoints) * 100 else 0f
    }
    
    fun calculateGrade(): String {
        val percentage = getPercentage()
        return when {
            percentage >= 90 -> "A"
            percentage >= 80 -> "B"
            percentage >= 70 -> "C"
            percentage >= 60 -> "D"
            else -> "F"
        }
    }
    
    val grade: String
        get() = calculateGrade()
}

