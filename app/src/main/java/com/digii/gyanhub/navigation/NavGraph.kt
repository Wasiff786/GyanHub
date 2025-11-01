package com.digii.gyanhub.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.digii.gyanhub.ui.screens.ClassSelectionScreen
import com.digii.gyanhub.ui.screens.auth.LoginScreen
import com.digii.gyanhub.ui.screens.auth.RegistrationScreen
import com.digii.gyanhub.ui.screens.home.HomeScreen
import com.digii.gyanhub.ui.screens.study.*
import com.digii.gyanhub.ui.screens.aitutor.AITutorScreen
import com.digii.gyanhub.ui.viewmodel.AuthViewModel
import com.digii.gyanhub.data.PhysicsChaptersData

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Registration : Screen("registration")
    object ClassSelection : Screen("class_selection")
    object Home : Screen("home")
    object DirectSubjectList : Screen("study/subjects")
    object StudyClassSelection : Screen("study/class/{categoryName}/{categoryColor}") {
        fun createRoute(categoryName: String, categoryColor: Long) = "study/class/$categoryName/$categoryColor"
    }
    object SubjectList : Screen("study/subject/{categoryName}/{classNumber}/{categoryColor}") {
        fun createRoute(categoryName: String, classNumber: Int, categoryColor: Long) = "study/subject/$categoryName/$classNumber/$categoryColor"
    }
    object DirectChapterList : Screen("study/direct-chapters/{subjectName}/{subjectColor}") {
        fun createRoute(subjectName: String, subjectColor: Long) = "study/direct-chapters/$subjectName/$subjectColor"
    }
    object ChapterList : Screen("study/chapters/{subjectName}/{classNumber}/{categoryColor}") {
        fun createRoute(subjectName: String, classNumber: Int, categoryColor: Long) = "study/chapters/$subjectName/$classNumber/$categoryColor"
    }
    object ChapterDetail : Screen("study/chapter/{chapterId}/{categoryColor}") {
        fun createRoute(chapterId: String, categoryColor: Long) = "study/chapter/$chapterId/$categoryColor"
    }
    object PdfViewer : Screen("study/pdf/{pdfUrl}/{title}/{categoryColor}") {
        fun createRoute(pdfUrl: String, title: String, categoryColor: Long): String {
            val encodedUrl = java.net.URLEncoder.encode(pdfUrl, "UTF-8")
            val encodedTitle = java.net.URLEncoder.encode(title, "UTF-8")
            return "study/pdf/$encodedUrl/$encodedTitle/$categoryColor"
        }
    }
    object QuizHome : Screen("quiz/home")
    object QuizList : Screen("quiz/list/{subject}/{classNumber}") {
        fun createRoute(subject: String, classNumber: Int) = "quiz/list/$subject/$classNumber"
    }
    object Quiz : Screen("quiz/take/{quizId}") {
        fun createRoute(quizId: String) = "quiz/take/$quizId"
    }
    object Leaderboard : Screen("quiz/leaderboard")
    object AITutor : Screen("ai_tutor")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    NavHost(
        navController = navController,
        startDestination = if (authViewModel.uiState.value.isLoggedIn) {
            if (authViewModel.uiState.value.user?.selectedClass == null) {
                Screen.ClassSelection.route
            } else {
                Screen.Home.route
            }
        } else {
            Screen.Login.route
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    if (authViewModel.uiState.value.user?.selectedClass == null) {
                        navController.navigate(Screen.ClassSelection.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegistration = {
                    navController.navigate(Screen.Registration.route)
                },
                viewModel = authViewModel
            )
        }

        composable(Screen.Registration.route) {
            RegistrationScreen(
                onRegistrationSuccess = {
                    navController.navigate(Screen.ClassSelection.route) {
                        popUpTo(Screen.Registration.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                viewModel = authViewModel
            )
        }

        composable(Screen.ClassSelection.route) {
            ClassSelectionScreen(
                onClassSelected = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.ClassSelection.route) { inclusive = true }
                    }
                },
                viewModel = authViewModel
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onCategorySelected = { categoryName, categoryColor ->
                    navController.navigate(Screen.StudyClassSelection.createRoute(categoryName, categoryColor))
                },
                onStudyNotesClick = {
                    navController.navigate(Screen.DirectSubjectList.route)
                },
                onQuizClick = {
                    navController.navigate(Screen.QuizHome.route)
                },
                onLeaderboardClick = {
                    navController.navigate(Screen.Leaderboard.route)
                },
                onAITutorClick = {
                    navController.navigate(Screen.AITutor.route)
                }
            )
        }
        
        composable(Screen.DirectSubjectList.route) {
            DirectSubjectListScreen(
                onBackPress = { navController.popBackStack() },
                onSubjectSelected = { subjectName, subjectColor ->
                    navController.navigate(Screen.DirectChapterList.createRoute(subjectName, subjectColor.value.toLong()))
                }
            )
        }
        
        composable(
            route = Screen.DirectChapterList.route,
            arguments = listOf(
                navArgument("subjectName") { type = NavType.StringType },
                navArgument("subjectColor") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: ""
            val subjectColor = backStackEntry.arguments?.getLong("subjectColor") ?: 0L
            
            ChapterListScreen(
                subjectName = subjectName,
                classNumber = 11,
                categoryColor = subjectColor,
                onBackPress = { navController.popBackStack() },
                onChapterSelected = { chapter ->
                    navController.navigate(Screen.ChapterDetail.createRoute(chapter.id, subjectColor))
                }
            )
        }
        
        composable(
            route = Screen.StudyClassSelection.route,
            arguments = listOf(
                navArgument("categoryName") { type = NavType.StringType },
                navArgument("categoryColor") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            val categoryColor = backStackEntry.arguments?.getLong("categoryColor") ?: 0L
            
            com.digii.gyanhub.ui.screens.study.ClassSelectionScreen(
                categoryName = categoryName,
                categoryColor = categoryColor,
                onBackPress = { navController.popBackStack() },
                onClassSelected = { classNumber ->
                    navController.navigate(Screen.SubjectList.createRoute(categoryName, classNumber, categoryColor))
                }
            )
        }
        
        composable(
            route = Screen.SubjectList.route,
            arguments = listOf(
                navArgument("categoryName") { type = NavType.StringType },
                navArgument("classNumber") { type = NavType.IntType },
                navArgument("categoryColor") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            val classNumber = backStackEntry.arguments?.getInt("classNumber") ?: 11
            val categoryColor = backStackEntry.arguments?.getLong("categoryColor") ?: 0L
            
            SubjectListScreen(
                categoryName = categoryName,
                classNumber = classNumber,
                categoryColor = categoryColor,
                onBackPress = { navController.popBackStack() },
                onSubjectSelected = { subjectName ->
                    navController.navigate(Screen.ChapterList.createRoute(subjectName, classNumber, categoryColor))
                }
            )
        }
        
        composable(
            route = Screen.ChapterList.route,
            arguments = listOf(
                navArgument("subjectName") { type = NavType.StringType },
                navArgument("classNumber") { type = NavType.IntType },
                navArgument("categoryColor") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: ""
            val classNumber = backStackEntry.arguments?.getInt("classNumber") ?: 11
            val categoryColor = backStackEntry.arguments?.getLong("categoryColor") ?: 0L
            
            ChapterListScreen(
                subjectName = subjectName,
                classNumber = classNumber,
                categoryColor = categoryColor,
                onBackPress = { navController.popBackStack() },
                onChapterSelected = { chapter ->
                    navController.navigate(Screen.ChapterDetail.createRoute(chapter.id, categoryColor))
                }
            )
        }
        
        composable(
            route = Screen.ChapterDetail.route,
            arguments = listOf(
                navArgument("chapterId") { type = NavType.StringType },
                navArgument("categoryColor") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
            val categoryColor = backStackEntry.arguments?.getLong("categoryColor") ?: 0L
            
            // Find chapter from all subjects
            val chapter = listOf(
                PhysicsChaptersData.getClass11PhysicsChapters(),
                com.digii.gyanhub.data.ChemistryChaptersData.getClass11ChemistryChapters(),
                com.digii.gyanhub.data.BiologyChaptersData.getClass11BiologyChapters(),
                com.digii.gyanhub.data.MathematicsChaptersData.getClass11MathematicsChapters()
            ).flatten().find { it.id == chapterId }
            
            if (chapter != null) {
                ChapterDetailScreen(
                    chapter = chapter,
                    categoryColor = categoryColor,
                    onBackPress = { navController.popBackStack() },
                    onPdfClick = { pdfUrl, title ->
                        navController.navigate(Screen.PdfViewer.createRoute(pdfUrl, title, categoryColor))
                    }
                )
            }
        }
        
        composable(
            route = Screen.PdfViewer.route,
            arguments = listOf(
                navArgument("pdfUrl") { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType },
                navArgument("categoryColor") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val pdfUrl = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("pdfUrl") ?: "", "UTF-8")
            val title = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("title") ?: "", "UTF-8")
            val categoryColor = backStackEntry.arguments?.getLong("categoryColor") ?: 0L
            
            PdfViewerScreen(
                pdfUrl = pdfUrl,
                title = title,
                categoryColor = categoryColor,
                onBackPress = { navController.popBackStack() }
            )
        }
        
        // Quiz Routes
        composable(Screen.QuizHome.route) {
            com.digii.gyanhub.ui.screens.quiz.QuizHomeScreen(
                onBackPress = { navController.popBackStack() },
                onSubjectClick = { subject, classNumber ->
                    navController.navigate(Screen.QuizList.createRoute(subject, classNumber))
                },
                onLeaderboardClick = {
                    navController.navigate(Screen.Leaderboard.route)
                }
            )
        }
        
        composable(
            route = Screen.QuizList.route,
            arguments = listOf(
                navArgument("subject") { type = NavType.StringType },
                navArgument("classNumber") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val subject = backStackEntry.arguments?.getString("subject") ?: ""
            val classNumber = backStackEntry.arguments?.getInt("classNumber") ?: 11
            
            com.digii.gyanhub.ui.screens.quiz.QuizListScreen(
                subjectName = subject,
                classNumber = classNumber,
                onBackPress = { navController.popBackStack() },
                onQuizClick = { quizId ->
                    navController.navigate(Screen.Quiz.createRoute(quizId))
                }
            )
        }
        
        composable(
            route = Screen.Quiz.route,
            arguments = listOf(
                navArgument("quizId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getString("quizId") ?: ""
            
            com.digii.gyanhub.ui.screens.quiz.QuizScreen(
                quizId = quizId,
                onBackPress = { navController.popBackStack() },
                onQuizComplete = { score, total ->
                    // Navigate to results or leaderboard
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Leaderboard.route) {
            com.digii.gyanhub.ui.screens.quiz.LeaderboardScreen(
                onBackPress = { navController.popBackStack() }
            )
        }
        
        composable(Screen.AITutor.route) {
            AITutorScreen()
        }
    }
}

