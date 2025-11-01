package com.digii.gyanhub.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val selectedClass: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)


