package com.digii.gyanhub.data.model

data class Subject(
    val id: String = "",
    val name: String = "",
    val classId: Int = 0,
    val stream: String = "" // MPC or CEC
) {
    companion object {
        fun getClass11Subjects(): List<Subject> {
            return listOf(
                // MPC Stream
                Subject(id = "math", name = "Mathematics", classId = 11, stream = "MPC"),
                Subject(id = "physics", name = "Physics", classId = 11, stream = "MPC"),
                Subject(id = "chemistry", name = "Chemistry", classId = 11, stream = "MPC"),
                Subject(id = "biology", name = "Biology", classId = 11, stream = "MPC"),
                // CEC Stream
                Subject(id = "commerce", name = "Commerce", classId = 11, stream = "CEC"),
                Subject(id = "economics", name = "Economics", classId = 11, stream = "CEC"),
                Subject(id = "civics", name = "Civics/Political Science", classId = 11, stream = "CEC")
            )
        }
    }
}


