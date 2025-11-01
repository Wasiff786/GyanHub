package com.digii.gyanhub.ui.screens.quiz

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digii.gyanhub.data.model.Question

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    quizId: String,
    onBackPress: () -> Unit,
    onQuizComplete: (Int, Int) -> Unit,
    viewModel: com.digii.gyanhub.ui.viewmodel.QuizViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val TAG = "QuizScreen"
    val quizState by viewModel.quizState.collectAsState()
    
    // Load quiz when screen is first displayed
    LaunchedEffect(quizId) {
        Log.d(TAG, "LaunchedEffect: Loading quizId=$quizId")
        viewModel.loadQuizById(quizId)
    }
    
    val questions = quizState.quiz?.questions ?: emptyList()
    
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var showExplanation by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var showResults by remember { mutableStateOf(false) }
    
    val currentQuestion = questions.getOrNull(currentQuestionIndex)
    val progress = if (questions.isNotEmpty()) (currentQuestionIndex + 1).toFloat() / questions.size else 0f
    
    Log.d(TAG, "Rendering: isLoading=${quizState.isLoading}, error=${quizState.error}, questions=${questions.size}")
    
    if (showResults) {
        QuizResultScreen(
            score = score,
            totalQuestions = questions.size,
            onBackPress = onBackPress,
            onRetry = {
                currentQuestionIndex = 0
                selectedAnswer = null
                showExplanation = false
                score = 0
                showResults = false
            }
        )
    } else {
        // Show loading state
        if (quizState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        "Loading quiz...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            return
        }
        
        // Show error state
        if (quizState.error != null) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Quiz Error") },
                        navigationIcon = {
                            IconButton(onClick = onBackPress) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            "Error Loading Quiz",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            quizState.error ?: "Unknown error",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onBackPress) {
                            Text("Go Back")
                        }
                    }
                }
            }
            return
        }
        
        // Show empty state
        if (questions.isEmpty()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Quiz") },
                        navigationIcon = {
                            IconButton(onClick = onBackPress) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        }
                    )
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            "No Questions Available",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "This quiz doesn't have any questions yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onBackPress) {
                            Text("Go Back")
                        }
                    }
                }
            }
            return
        }
        
        // Main Quiz UI
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(quizState.quiz?.title ?: "Quiz")
                            if (!quizState.quiz?.description.isNullOrEmpty()) {
                                Text(
                                    quizState.quiz?.description ?: "",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackPress) {
                            Icon(Icons.Default.Close, "Exit Quiz")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Progress Bar
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Question ${currentQuestionIndex + 1}/${questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Score: $score/${questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                }
                
                // Question and Options
                currentQuestion?.let { question ->
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Text(
                                    question.questionText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                        
                        items(question.options.size) { index ->
                            OptionCard(
                                option = question.options[index],
                                optionLabel = ('A' + index).toString(),
                                isSelected = selectedAnswer == index,
                                isCorrect = showExplanation && index == question.correctAnswerIndex,
                                isWrong = showExplanation && selectedAnswer == index && index != question.correctAnswerIndex,
                                enabled = !showExplanation,
                                onClick = {
                                    if (!showExplanation) {
                                        selectedAnswer = index
                                    }
                                }
                            )
                        }
                        
                        if (showExplanation) {
                            item {
                                ExplanationCard(
                                    isCorrect = selectedAnswer == question.correctAnswerIndex,
                                    correctAnswer = question.options[question.correctAnswerIndex],
                                    explanation = question.explanation ?: ""
                                )
                            }
                        }
                    }
                    
                    // Action Button
                    Button(
                        onClick = {
                            if (!showExplanation && selectedAnswer != null) {
                                showExplanation = true
                                if (selectedAnswer == question.correctAnswerIndex) {
                                    score++
                                }
                            } else if (showExplanation) {
                                if (currentQuestionIndex < questions.size - 1) {
                                    currentQuestionIndex++
                                    selectedAnswer = null
                                    showExplanation = false
                                } else {
                                    showResults = true
                                    onQuizComplete(score, questions.size)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp),
                        enabled = selectedAnswer != null || showExplanation,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            when {
                                !showExplanation -> "Submit Answer"
                                currentQuestionIndex < questions.size - 1 -> "Next Question"
                                else -> "View Results"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OptionCard(
    option: String,
    optionLabel: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isWrong: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.2f)
        isWrong -> Color(0xFFE91E63).copy(alpha = 0.2f)
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    
    val borderColor = when {
        isCorrect -> Color(0xFF4CAF50)
        isWrong -> Color(0xFFE91E63)
        isSelected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        enabled = enabled
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Option Label
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when {
                    isCorrect -> Color(0xFF4CAF50)
                    isWrong -> Color(0xFFE91E63)
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        optionLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrect || isWrong || isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Option Text
            Text(
                option,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected || isCorrect) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            
            // Status Icon
            if (isCorrect) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50)
                )
            } else if (isWrong) {
                Icon(
                    Icons.Default.Cancel,
                    contentDescription = null,
                    tint = Color(0xFFE91E63)
                )
            }
        }
    }
}

@Composable
fun ExplanationCard(
    isCorrect: Boolean,
    correctAnswer: String,
    explanation: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect)
                Color(0xFF4CAF50).copy(alpha = 0.1f)
            else
                Color(0xFFE91E63).copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFE91E63),
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    if (isCorrect) "Correct!" else "Incorrect",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFE91E63)
                )
            }
            
            if (!isCorrect) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Correct Answer: $correctAnswer",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
            }
            
            if (explanation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    explanation,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun QuizResultScreen(
    score: Int,
    totalQuestions: Int,
    onBackPress: () -> Unit,
    onRetry: () -> Unit
) {
    val percentage = ((score.toFloat() / totalQuestions) * 100).toInt()
    val grade = when {
        percentage >= 90 -> "A+"
        percentage >= 80 -> "A"
        percentage >= 70 -> "B"
        percentage >= 60 -> "C"
        else -> "F"
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.EmojiEvents,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = if (percentage >= 60) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            when {
                percentage >= 90 -> "Outstanding!"
                percentage >= 80 -> "Excellent!"
                percentage >= 70 -> "Great Job!"
                percentage >= 60 -> "Good Effort!"
                else -> "Keep Practicing!"
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Your Score",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "$score / $totalQuestions",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 56.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "$percentage%",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Grade: $grade",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Retry")
            }
            
            Button(
                onClick = onBackPress,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Home")
            }
        }
    }
}
