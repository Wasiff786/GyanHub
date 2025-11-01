package com.digii.gyanhub.data.model

data class StudyMaterial(
    val id: String = "",
    val title: String = "",
    val pdfUrl: String = "",
    val description: String = "",
    val type: String = "pdf" // pdf, video, text
)


