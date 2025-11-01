package com.digii.gyanhub.ui.screens.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digii.gyanhub.data.model.LeaderboardEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    onBackPress: () -> Unit
) {
    // Sample leaderboard data
    val leaderboardEntries = remember {
        listOf(
            LeaderboardEntry(userId = "user1", userName = "Rajesh Kumar", totalScore = 985, quizCount = 45, averageScore = 92.5f, rank = 1),
            LeaderboardEntry(userId = "user2", userName = "Priya Singh", totalScore = 920, quizCount = 42, averageScore = 89.3f, rank = 2),
            LeaderboardEntry(userId = "user3", userName = "Amit Patel", totalScore = 895, quizCount = 40, averageScore = 87.8f, rank = 3),
            LeaderboardEntry(userId = "user4", userName = "Sneha Reddy", totalScore = 870, quizCount = 38, averageScore = 85.2f, rank = 4),
            LeaderboardEntry(userId = "user5", userName = "Rahul Sharma", totalScore = 845, quizCount = 36, averageScore = 83.7f, rank = 5),
            LeaderboardEntry(userId = "user6", userName = "Anjali Verma", totalScore = 820, quizCount = 35, averageScore = 81.5f, rank = 6),
            LeaderboardEntry(userId = "user7", userName = "Vikram Joshi", totalScore = 795, quizCount = 33, averageScore = 79.2f, rank = 7),
            LeaderboardEntry(userId = "user8", userName = "Neha Gupta", totalScore = 770, quizCount = 32, averageScore = 77.8f, rank = 8),
            LeaderboardEntry(userId = "user9", userName = "Karan Mehta", totalScore = 745, quizCount = 30, averageScore = 75.5f, rank = 9),
            LeaderboardEntry(userId = "user10", userName = "Divya Rao", totalScore = 720, quizCount = 29, averageScore = 73.2f, rank = 10)
        )
    }
    
    var selectedTab by remember { mutableStateOf(0) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackPress) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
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
            // Tabs
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Overall") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("This Week") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("This Month") }
                )
            }
            
            // Top 3 Podium
            if (leaderboardEntries.size >= 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // 2nd Place
                    PodiumCard(leaderboardEntries[1], 2, Color(0xFFC0C0C0), 140.dp)
                    // 1st Place
                    PodiumCard(leaderboardEntries[0], 1, Color(0xFFFFD700), 160.dp)
                    // 3rd Place
                    PodiumCard(leaderboardEntries[2], 3, Color(0xFFCD7F32), 120.dp)
                }
            }
            
            // Rest of the leaderboard
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(leaderboardEntries.drop(3)) { index, entry ->
                    LeaderboardCard(entry = entry)
                }
            }
        }
    }
}

@Composable
fun PodiumCard(entry: LeaderboardEntry, rank: Int, color: Color, height: Dp) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = color,
            modifier = Modifier.size(if (rank == 1) 64.dp else 48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    when (rank) {
                        1 -> Icons.Default.EmojiEvents
                        2 -> Icons.Default.MilitaryTech
                        else -> Icons.Default.Stars
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (rank == 1) 32.dp else 24.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    "#$rank",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                
                Text(
                    entry.userName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                
                Text(
                    "${entry.totalScore}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                
                Text(
                    "points",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun LeaderboardCard(entry: LeaderboardEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "#${entry.rank}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    entry.userName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${entry.quizCount} quizzes • ${entry.averageScore.toInt()}% avg",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${entry.totalScore}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "points",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
