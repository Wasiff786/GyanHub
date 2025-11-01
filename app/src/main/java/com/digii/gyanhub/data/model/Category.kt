package com.digii.gyanhub.data.model

import androidx.compose.ui.graphics.Color

data class Category(
    val id: String,
    val name: String,
    val description: String,
    val icon: String, // Icon name or emoji
    val color: Long, // Color as Long for storage
    val subjects: List<String> = emptyList()
)

object Categories {
    fun getJEECategory() = Category(
        id = "jee",
        name = "JEE",
        description = "Joint Entrance Examination",
        icon = "🎯",
        color = 0xFF2196F3,
        subjects = listOf("Physics", "Chemistry", "Mathematics")
    )
    
    fun getNEETCategory() = Category(
        id = "neet",
        name = "NEET",
        description = "National Eligibility cum Entrance Test",
        icon = "🏥",
        color = 0xFF4CAF50,
        subjects = listOf("Physics", "Chemistry", "Biology")
    )
    
    fun getAllCategories() = listOf(
        getJEECategory(),
        getNEETCategory()
    )
}

