package com.digii.gyanhub.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digii.gyanhub.data.model.Quiz
import com.digii.gyanhub.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuizListState(
    val quizzes: List<Quiz> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class QuizState(
    val quiz: Quiz? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class QuizViewModel : ViewModel() {
    private val repository = QuizRepository()
    private val TAG = "QuizViewModel"
    
    private val _quizListState = MutableStateFlow(QuizListState())
    val quizListState: StateFlow<QuizListState> = _quizListState.asStateFlow()
    
    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()
    
    /**
     * Load all quizzes for a subject
     */
    fun loadQuizzesForSubject(subject: String, classNumber: Int) {
        Log.d(TAG, "loadQuizzesForSubject: subject=$subject, classNumber=$classNumber")
        viewModelScope.launch {
            _quizListState.value = QuizListState(isLoading = true)
            try {
                Log.d(TAG, "Loading quizzes from repository...")
                val quizzes = repository.getQuizzesForSubject(subject, classNumber)
                Log.d(TAG, "Loaded ${quizzes.size} quizzes")
                _quizListState.value = QuizListState(quizzes = quizzes)
            } catch (e: Exception) {
                Log.e(TAG, "Error loading quizzes", e)
                _quizListState.value = QuizListState(error = e.message ?: "Failed to load quizzes")
            }
        }
    }
    
    /**
     * Load a specific quiz with questions
     */
    fun loadQuizById(quizId: String) {
        Log.d(TAG, "loadQuizById: quizId=$quizId")
        viewModelScope.launch {
            _quizState.value = QuizState(isLoading = true)
            try {
                Log.d(TAG, "Loading quiz from repository...")
                val quiz = repository.getQuizById(quizId)
                if (quiz == null) {
                    Log.e(TAG, "Quiz not found: $quizId")
                    _quizState.value = QuizState(error = "Quiz not found")
                } else {
                    Log.d(TAG, "Quiz loaded: ${quiz.title}, Questions: ${quiz.questions.size}")
                    _quizState.value = QuizState(quiz = quiz)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading quiz", e)
                _quizState.value = QuizState(error = e.message ?: "Failed to load quiz")
            }
        }
    }
}
