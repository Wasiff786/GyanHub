package com.digii.gyanhub.data

import com.digii.gyanhub.data.model.Chapter
import com.digii.gyanhub.data.model.StudyMaterial

object ChemistryChaptersData {
    fun getClass11ChemistryChapters(): List<Chapter> {
        return listOf(
            createChapter(1, "Some Basic Concepts of Chemistry", "Matter, atoms, molecules, and chemical calculations", "1_chem.pdf"),
            createChapter(2, "Structure of Atom", "Atomic structure and electronic configuration", "2_chem.pdf"),
            createChapter(3, "Classification of Elements and Periodicity in Properties", "Periodic table and trends", "3_chem.pdf"),
            createChapter(4, "Chemical Bonding and Molecular Structure", "Ionic, covalent, and coordinate bonds", "4_chem.pdf"),
            createChapter(5, "Chemical Thermodynamics", "Energy changes in chemical reactions", "5_chem.pdf"),
            createChapter(6, "Equilibrium", "Chemical and ionic equilibrium", "6_chem.pdf"),
            createChapter(7, "Redox Reactions", "Oxidation and reduction reactions", "7_chem.pdf"),
            createChapter(8, "Organic Chemistry: Some basic Principles and Techniques", "Introduction to organic chemistry", "8_chem.pdf"),
            createChapter(9, "Hydrocarbons", "Alkanes, alkenes, and alkynes", "9_chem.pdf")
        )
    }
    
    private fun createChapter(number: Int, title: String, description: String, pdfFileName: String): Chapter {
        return Chapter(
            id = "chem11_ch$number",
            title = title,
            description = description,
            subjectId = "chemistry",
            classId = 11,
            videoLinks = emptyList(),
            studyMaterials = listOf(
                StudyMaterial(
                    id = "chem11_ch${number}_mat1",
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


