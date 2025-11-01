package com.digii.gyanhub.data.model

data class Chapter(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val subjectId: String = "",
    val classId: Int = 0,
    val videoLinks: List<String> = emptyList(),
    val studyMaterials: List<StudyMaterial> = emptyList(),
    val chapterNumber: Int = 0
)


