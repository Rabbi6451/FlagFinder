package com.example.flagguessing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flagguessing.model.QuizCategory
import com.example.flagguessing.ui.screens.HomeScreen
import com.example.flagguessing.ui.screens.LearningScreen
import com.example.flagguessing.ui.screens.MistakePracticeScreen
import com.example.flagguessing.ui.screens.QuizScreen
import com.example.flagguessing.ui.screens.ResultScreen
import com.example.flagguessing.ui.theme.FlagGuessingTheme
import com.example.flagguessing.viewmodel.QuizViewModel

class MainActivity : ComponentActivity() {

    private val quizViewModel: QuizViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FlagGuessingTheme {
                FlagGuessingApp(viewModel = quizViewModel)
            }
        }
    }
}

@Composable
fun FlagGuessingApp(viewModel: QuizViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()

    // Map high scores for all 6 categories
    val highScores = QuizCategory.entries.associateWith { category ->
        if (state.category == category) state.highScoreForCategory else 0
    }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                selectedCount = state.selectedQuestionCount,
                highScores = highScores,
                onSelectQuestionCount = { count ->
                    viewModel.setQuestionCount(count)
                },
                onSelectCategory = { category ->
                    viewModel.startQuiz(category)
                    navController.navigate("quiz/${category.id}")
                },
                onNavigateToMistakes = { category ->
                    navController.navigate("mistake_practice/${category.id}")
                },
                onNavigateToLearning = {
                    navController.navigate("learning")
                }
            )
        }

        composable("learning") {
            LearningScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "mistake_practice/{categoryId}",
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId")
            val category = categoryId?.let { QuizCategory.fromId(it) } ?: QuizCategory.FLAG_GUESS
            MistakePracticeScreen(
                category = category,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "quiz/{categoryId}",
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) {
            if (state.isQuizOver) {
                LaunchedEffect(Unit) {
                    navController.navigate("result") {
                        popUpTo("home")
                    }
                }
            } else {
                QuizScreen(
                    state = state,
                    onSelectOption = { option -> viewModel.selectOption(option) },
                    onUse5050 = { viewModel.use5050Lifeline() },
                    onWatchAdForLife = { viewModel.onWatchRewardedAdForExtraLife() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable("result") {
            ResultScreen(
                state = state,
                onPlayAgain = {
                    viewModel.startQuiz(state.category)
                    navController.navigate("quiz/${state.category.id}") {
                        popUpTo("home")
                    }
                },
                onReturnHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onWatchAdForDoubleCoins = {
                    viewModel.onWatchRewardedAdForBonusCoins()
                },
                onRateApp = {
                    viewModel.onLaunchInAppReviewPlaceholder()
                }
            )
        }
    }
}
