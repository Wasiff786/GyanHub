package com.digii.gyanhub.data.model

data class ClassLevel(
    val classNumber: Int,
    val displayName: String
) {
    companion object {
        fun getAllClasses(): List<ClassLevel> {
            return (6..12).map { ClassLevel(it, "Class $it") }
        }
    }
}


