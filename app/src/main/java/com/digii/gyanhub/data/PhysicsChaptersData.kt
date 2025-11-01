package com.digii.gyanhub.data

import com.digii.gyanhub.data.model.Chapter
import com.digii.gyanhub.data.model.StudyMaterial

object PhysicsChaptersData {
    fun getClass11PhysicsChapters(): List<Chapter> {
        return listOf(
            createChapter(1, "Units and Measurements", "Fundamental and derived units, dimensional analysis", "ch_1_physics.pdf"),
            createChapter(2, "Motion in a straight line", "Kinematics, velocity, acceleration", "ch_2_physics.pdf"),
            createChapter(3, "Motion in a plane", "Projectile motion, circular motion", "ch_3_physics.pdf"),
            createChapter(4, "Laws of Motion", "Newton's laws, friction, dynamics", "ch_4_physics.pdf"),
            createChapter(5, "Work, Energy And Power", "Kinetic and potential energy, work-energy theorem", "ch_5_physics.pdf"),
            createChapter(6, "Systems of Particles and Rotational Motion", "Center of mass, moment of inertia, angular momentum", "ch_6_physics.pdf"),
            createChapter(7, "Gravitation", "Universal gravitation, planetary motion, satellites", "ch_7_phy.pdf"),
            createChapter(8, "Mechanical Properties of Solids", "Elasticity, stress, strain, Hooke's law", "ch_8_phy.pdf"),
            createChapter(9, "Mechanical Properties of Fluids", "Pressure, Bernoulli's theorem, viscosity", "ch_9_phy.pdf"),
            createChapter(10, "Thermal Properties of Matter", "Heat, temperature, thermal expansion", "ch_10_phy.pdf"),
            createChapter(11, "ThermoDynamics", "Laws of thermodynamics, heat engines", "ch_11_physics.pdf"),
            createChapter(12, "Kinetic Theory", "Kinetic theory of gases, mean free path", "ch_12_phy.pdf"),
            createChapter(13, "Oscillations", "Simple harmonic motion, pendulum", "ch_13_phy.pdf"),
            createChapter(14, "Waves", "Wave motion, sound waves, Doppler effect", "ch_14_physics.pdf")
        )
    }
    
    private fun createChapter(number: Int, title: String, description: String, pdfFileName: String): Chapter {
        return Chapter(
            id = "phy11_ch$number",
            title = title,
            description = description,
            subjectId = "physics",
            classId = 11,
            videoLinks = emptyList(),
            studyMaterials = listOf(
                StudyMaterial(
                    id = "phy11_ch${number}_mat1",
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
