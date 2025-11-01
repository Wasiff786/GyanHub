package com.digii.gyanhub.data

import com.digii.gyanhub.data.model.Chapter
import com.digii.gyanhub.data.model.StudyMaterial

object BiologyChaptersData {
    fun getClass11BiologyChapters(): List<Chapter> {
        return listOf(
            createChapter(1, "The Living World", "Classification and characteristics of living organisms", "ch_1_bio.pdf"),
            createChapter(2, "Biological Classification", "Five kingdom classification system", "ch_2_bio.pdf"),
            createChapter(3, "Plant Kingdom", "Classification of plants", "ch_3_bio.pdf"),
            createChapter(4, "Animal Kingdom", "Classification of animals", "ch_4_bio.pdf"),
            createChapter(5, "Morphology of Flowering Plants", "Structure of flowering plants", "ch_5_bio.pdf"),
            createChapter(6, "Anatomy of Flowering Plants", "Internal structure of plants", "ch_6_bio.pdf"),
            createChapter(7, "Structural Organization in Animals", "Tissue organization in animals", "ch_7_bio.pdf"),
            createChapter(8, "Cell: The Unit of Life", "Cell structure and functions", "ch_8_bio.pdf"),
            createChapter(9, "Biomolecules", "Chemical composition of living organisms", "ch_9_bio.pdf"),
            createChapter(10, "Cell Cycle and Cell Division", "Mitosis and meiosis", "ch_10_bio.pdf"),
            createChapter(11, "Photosynthesis", "Light and dark reactions", "ch_11.pdf"),
            createChapter(12, "Respiration in Plants", "Aerobic and anaerobic respiration", "ch_12_bio.pdf"),
            createChapter(13, "Plant Growth and Development", "Growth regulators and development", "ch_13_bio.pdf"),
            createChapter(14, "Breathing And Exchange of Gases", "Respiratory system", "ch_14_bio.pdf"),
            createChapter(15, "Body Fluids and Circulation", "Blood and circulatory system", "ch_15_bio.pdf"),
            createChapter(16, "Excretory Products and Their Elimination", "Kidney and excretion", "ch_16_bio.pdf"),
            createChapter(17, "Locomotion and Movement", "Muscular and skeletal systems", "ch_17_bio.pdf"),
            createChapter(18, "Neural Control and Coordination", "Nervous system", "ch_18_bio.pdf"),
            createChapter(19, "Chemical Coordination and Integration", "Endocrine system", "ch_19_bio.pdf")
        )
    }
    
    private fun createChapter(number: Int, title: String, description: String, pdfFileName: String): Chapter {
        return Chapter(
            id = "bio11_ch$number",
            title = title,
            description = description,
            subjectId = "biology",
            classId = 11,
            videoLinks = emptyList(),
            studyMaterials = listOf(
                StudyMaterial(
                    id = "bio11_ch${number}_mat1",
                    title = "$title - PDF Notes",
                    pdfUrl = "https://toppersguru.com/wp-content/uploads/2025/09/$pdfFileName",
                    description = "Complete PDF notes for $title",
                    type = "pdf"
                )
            ),
            chapterNumber = number
        )
    }
}


