package com.digii.gyanhub.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Subject(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val chapterCount: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(
    categoryName: String,
    classNumber: Int,
    categoryColor: Long,
    onBackPress: () -> Unit,
    onSubjectSelected: (String) -> Unit
) {
    val subjects = when(categoryName) {
        "JEE" -> listOf(
            Subject("Physics", Icons.Default.Science, Color(0xFF2196F3), 14),
            Subject("Chemistry", Icons.Default.Biotech, Color(0xFF4CAF50), 14),
            Subject("Mathematics", Icons.Default.Calculate, Color(0xFFFF9800), 12)
        )
        "NEET" -> listOf(
            Subject("Physics", Icons.Default.Science, Color(0xFF2196F3), 14),
            Subject("Chemistry", Icons.Default.Biotech, Color(0xFF4CAF50), 14),
            Subject("Biology", Icons.Default.Grass, Color(0xFF00BCD4), 15)
        )
        else -> listOf(
            Subject("History", Icons.Default.HistoryEdu, Color(0xFF9C27B0), 10),
            Subject("Geography", Icons.Default.Public, Color(0xFF00BCD4), 12),
            Subject("Polity", Icons.Default.Gavel, Color(0xFFFF5722), 8)
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(
                            "Class $classNumber - $categoryName",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Select Subject",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackPress) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(categoryColor),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FA))
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Choose a subject to study",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            items(subjects) { subject ->
                SubjectCard(
                    subject = subject,
                    onClick = { onSubjectSelected(subject.name) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectCard(
    subject: Subject,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(subject.color, subject.color.copy(alpha = 0.7f))
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                subject.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    
                    Column {
                        Text(
                            subject.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            "${subject.chapterCount} Chapters",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    }
                }
                
                Text(
                    "→",
                    fontSize = 36.sp,
                    color = Color.White
                )
            }
        }
    }
}


