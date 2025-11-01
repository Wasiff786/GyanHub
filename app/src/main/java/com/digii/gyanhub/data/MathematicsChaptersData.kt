package com.digii.gyanhub.data

import com.digii.gyanhub.data.model.Chapter
import com.digii.gyanhub.data.model.StudyMaterial

object MathematicsChaptersData {
    fun getClass11MathematicsChapters(): List<Chapter> {
        return listOf(
            createChapter(1, "Sets", "Basic concepts of sets and operations", "1_math.pdf"),
            createChapter(2, "Relations and Functions", "Types of relations and functions", "2_math.pdf"),
            createChapter(3, "Trigonometric Functions", "Trigonometric identities and equations", "3_math.pdf"),
            createChapter(4, "Principle of Mathematical Induction", "Proof by induction", "4_math.pdf"),
            createChapter(5, "Complex Numbers and Quadratic Equations", "Complex number operations", "5_math.pdf"),
            createChapter(6, "Linear Inequalities", "Solving linear inequalities", "6_math.pdf"),
            createChapter(7, "Permutations and Combinations", "Counting principles", "7_math.pdf"),
            createChapter(8, "Binomial Theorem", "Binomial expansion", "8_math.pdf"),
            createChapter(9, "Sequences and Series", "AP, GP, and special series", "9_math.pdf"),
            createChapter(10, "Straight Lines", "Coordinate geometry", "10_math.pdf"),
            createChapter(11, "Conic Sections", "Circle, parabola, ellipse, hyperbola", "11_math.pdf"),
            createChapter(12, "Introduction to Three Dimensional Geometry", "3D coordinate system", "12_math.pdf")
        )
    }
    
    private fun createChapter(number: Int, title: String, description: String, pdfFileName: String): Chapter {
        return Chapter(
            id = "math11_ch$number",
            title = title,
            description = description,
            subjectId = "mathematics",
            classId = 11,
            videoLinks = emptyList(),
            studyMaterials = listOf(
                StudyMaterial(
                    id = "math11_ch${number}_mat1",
                    title = "$title - PDF Notes",
                    pdfUrl = "https://toppersguru.com/wp-content/uploads/2025/08/$pdfFileName",
                    description = "Complete PDF notes for $title",
                    type = "pdf"
                )
            ),
            chapterNumber = number
        )
    }
}


