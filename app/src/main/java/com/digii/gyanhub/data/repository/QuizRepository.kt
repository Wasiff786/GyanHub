package com.digii.gyanhub.data.repository

import android.util.Log
import com.digii.gyanhub.data.model.Question
import com.digii.gyanhub.data.model.Quiz
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class QuizRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "QuizRepository"
    
    /**
     * Fetch all quizzes for a specific subject and class
     */
    suspend fun getQuizzesForSubject(subject: String, classNumber: Int): List<Quiz> {
        Log.d(TAG, "getQuizzesForSubject: subject=$subject, classNumber=$classNumber")
        return try {
            val querySnapshot = firestore
                .collection("quizzes")
                .whereEqualTo("subjectId", subject)
                .whereEqualTo("classId", classNumber)
                .get()
                .await()
            
            Log.d(TAG, "Found ${querySnapshot.documents.size} quiz documents")
            
            val quizzes = querySnapshot.documents.mapNotNull { doc ->
                try {
                    val title = doc.getString("title") ?: ""
                    Log.d(TAG, "Processing quiz: $title")
                    Quiz(
                        id = doc.id,
                        title = title,
                        description = doc.getString("description") ?: "",
                        subjectId = doc.getString("subjectId") ?: "",
                        classId = doc.getLong("classId")?.toInt() ?: classNumber,
                        chapterId = doc.getString("chapterId") ?: "",
                        questions = emptyList(), // Will be loaded separately
                        difficulty = doc.getString("difficulty") ?: "medium",
                        timeLimit = doc.getLong("timeLimit")?.toInt() ?: 10
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing quiz document: ${doc.id}", e)
                    null
                }
            }
            
            Log.d(TAG, "Successfully parsed ${quizzes.size} quizzes")
            quizzes
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching quizzes", e)
            emptyList()
        }
    }
    
    /**
     * Fetch a specific quiz with all its questions
     */
    suspend fun getQuizById(quizId: String): Quiz? {
        Log.d(TAG, "getQuizById: quizId=$quizId")
        return try {
            val doc = firestore.collection("quizzes").document(quizId).get().await()
            
            if (!doc.exists()) {
                Log.e(TAG, "Quiz document does not exist: $quizId")
                return null
            }
            
            Log.d(TAG, "Quiz document found, fetching questions...")
            
            // Try to fetch questions - check both subcollection and embedded array
            val questions = getQuestionsForQuiz(quizId)
            
            Log.d(TAG, "Found ${questions.size} questions for quiz")
            
            Quiz(
                id = doc.id,
                title = doc.getString("title") ?: "",
                description = doc.getString("description") ?: "",
                subjectId = doc.getString("subjectId") ?: "",
                classId = doc.getLong("classId")?.toInt() ?: 11,
                chapterId = doc.getString("chapterId") ?: "",
                questions = questions,
                difficulty = doc.getString("difficulty") ?: "medium",
                timeLimit = doc.getLong("timeLimit")?.toInt() ?: 10
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching quiz", e)
            null
        }
    }
    
    /**
     * Fetch all questions for a specific quiz
     * Tries multiple methods: subcollection, embedded array, or separate collection
     */
    private suspend fun getQuestionsForQuiz(quizId: String): List<Question> {
        Log.d(TAG, "getQuestionsForQuiz: quizId=$quizId")
        return try {
            // Method 1: Try subcollection
            try {
                val questionsSnapshot = firestore
                    .collection("quizzes")
                    .document(quizId)
                    .collection("questions")
                    .get()
                    .await()
                
                if (!questionsSnapshot.isEmpty) {
                    Log.d(TAG, "Found ${questionsSnapshot.documents.size} questions in subcollection")
                    val questions = questionsSnapshot.documents.mapNotNull { questionDoc ->
                        try {
                            Question(
                                id = questionDoc.id,
                                questionText = questionDoc.getString("questionText") 
                                    ?: questionDoc.getString("question") ?: "",
                                options = (questionDoc.get("options") as? List<*>)?.filterIsInstance<String>() 
                                    ?: emptyList(),
                                correctAnswerIndex = (questionDoc.getLong("correctAnswerIndex")?.toInt()
                                    ?: questionDoc.getLong("correctAnswer")?.toInt() ?: 0),
                                explanation = questionDoc.getString("explanation"),
                                points = (questionDoc.getLong("points")?.toInt() 
                                    ?: questionDoc.getLong("marks")?.toInt() ?: 1)
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing question: ${questionDoc.id}", e)
                            null
                        }
                    }
                    if (questions.isNotEmpty()) {
                        Log.d(TAG, "Successfully loaded ${questions.size} questions from subcollection")
                        return questions
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Subcollection method failed, trying embedded array", e)
            }
            
            // Method 2: Try embedded array in quiz document
            val doc = firestore.collection("quizzes").document(quizId).get().await()
            @Suppress("UNCHECKED_CAST")
            val questionsList = doc.get("questions") as? List<Map<String, Any>> ?: emptyList()
            
            if (questionsList.isNotEmpty()) {
                Log.d(TAG, "Found ${questionsList.size} questions in embedded array")
                val questions = questionsList.mapIndexed { index, questionData ->
                    try {
                        Question(
                            id = questionData["id"] as? String ?: "q${index + 1}",
                            questionText = (questionData["questionText"] as? String)
                                ?: (questionData["question"] as? String) ?: "",
                            options = (questionData["options"] as? List<*>)?.filterIsInstance<String>() 
                                ?: emptyList(),
                            correctAnswerIndex = ((questionData["correctAnswerIndex"] as? Long)?.toInt()
                                ?: (questionData["correctAnswer"] as? Long)?.toInt() ?: 0),
                            explanation = questionData["explanation"] as? String,
                            points = (questionData["points"] as? Long)?.toInt() 
                                ?: (questionData["marks"] as? Long)?.toInt() ?: 1
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing question at index $index", e)
                        null
                    }
                }.filterNotNull()
                
                if (questions.isNotEmpty()) {
                    Log.d(TAG, "Successfully loaded ${questions.size} questions from embedded array")
                    return questions
                }
            }
            
            // Method 3: Try separate questions collection
            try {
                val allQuestionsSnapshot = firestore
                    .collection("questions")
                    .whereEqualTo("quizId", quizId)
                    .get()
                    .await()
                
                if (!allQuestionsSnapshot.isEmpty) {
                    Log.d(TAG, "Found ${allQuestionsSnapshot.documents.size} questions in separate collection")
                    val questions = allQuestionsSnapshot.documents.mapNotNull { questionDoc ->
                        try {
                            Question(
                                id = questionDoc.id,
                                questionText = questionDoc.getString("questionText") 
                                    ?: questionDoc.getString("question") ?: "",
                                options = (questionDoc.get("options") as? List<*>)?.filterIsInstance<String>() 
                                    ?: emptyList(),
                                correctAnswerIndex = (questionDoc.getLong("correctAnswerIndex")?.toInt()
                                    ?: questionDoc.getLong("correctAnswer")?.toInt() ?: 0),
                                explanation = questionDoc.getString("explanation"),
                                points = (questionDoc.getLong("points")?.toInt() 
                                    ?: questionDoc.getLong("marks")?.toInt() ?: 1)
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing question: ${questionDoc.id}", e)
                            null
                        }
                    }
                    if (questions.isNotEmpty()) {
                        Log.d(TAG, "Successfully loaded ${questions.size} questions from separate collection")
                        return questions
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Separate collection method failed", e)
            }
            
            Log.w(TAG, "No questions found for quiz: $quizId")
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching questions", e)
            emptyList()
        }
    }
}
