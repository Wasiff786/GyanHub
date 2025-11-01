package com.digii.gyanhub.ui.screens.quiz

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.digii.gyanhub.data.model.Quiz

data class QuizListItem(
    val id: String,
    val title: String,
    val description: String,
    val chapterNumber: Int,
    val questionsCount: Int,
    val difficulty: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizListScreen(
    subjectName: String,
    classNumber: Int,
    onBackPress: () -> Unit,
    onQuizClick: (String) -> Unit,
    viewModel: com.digii.gyanhub.ui.viewmodel.QuizViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val TAG = "QuizListScreen"
    val quizListState by viewModel.quizListState.collectAsState()
    
    // Load quizzes when the screen is first displayed
    LaunchedEffect(subjectName, classNumber) {
        Log.d(TAG, "LaunchedEffect: Loading quizzes for subject=$subjectName, class=$classNumber")
        viewModel.loadQuizzesForSubject(subjectName, classNumber)
    }
    
    // Convert Quiz objects to QuizListItem for display
    val quizzes = remember(quizListState.quizzes) {
        quizListState.quizzes.mapIndexed { index, quiz ->
            QuizListItem(
                id = quiz.id,
                title = quiz.title,
                description = quiz.description,
                chapterNumber = index + 1,
                questionsCount = quiz.questions.size.takeIf { it > 0 } ?: 10,
                difficulty = quiz.difficulty.replaceFirstChar { it.uppercase() },
                color = when (quiz.difficulty.lowercase()) {
                    "hard" -> Color(0xFFE91E63)
                    "medium" -> Color(0xFF2196F3)
                    else -> Color(0xFF4CAF50)
                }
            )
        }
    }
    
    Log.d(TAG, "Rendering: isLoading=${quizListState.isLoading}, error=${quizListState.error}, quizzes=${quizzes.size}")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$subjectName Quizzes - Class $classNumber") },
                navigationIcon = {
                    IconButton(onClick = onBackPress) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Show loading indicator
            if (quizListState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("Loading quizzes...")
                        }
                    }
                }
            }
            
            // Show error message
            if (quizListState.error != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Error loading quizzes",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFD32F2F)
                            )
                            Text(
                                quizListState.error ?: "Unknown error",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                }
            }
            
            // Summary Card
            if (!quizListState.isLoading && quizListState.error == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Total Quizzes",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    "${quizzes.size}",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Icon(
                                Icons.Default.Quiz,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }
            }
            
            // Empty state
            if (!quizListState.isLoading && quizListState.error == null && quizzes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.LibraryBooks,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "No Quizzes Available",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Quizzes for this subject will be added soon.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            
            // Quiz Cards
            items(quizzes) { quiz ->
                QuizCard(quiz = quiz, onClick = { onQuizClick(quiz.id) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizCard(quiz: QuizListItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Chapter Number Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = quiz.color.copy(alpha = 0.2f),
                modifier = Modifier.size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${quiz.chapterNumber}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = quiz.color
                    )
                }
            }
            
            // Quiz Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    quiz.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = quiz.color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            "${quiz.questionsCount} Questions",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = quiz.color
                        )
                    }
                    
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = quiz.color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            quiz.difficulty,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = quiz.color
                        )
                    }
                }
            }
            
            // Arrow Icon
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = quiz.color
            )
        }
    }
}
