package com.synergeticsciences.mathquiz.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.synergeticsciences.mathquiz.presentation.bestscores.BestScoresScreen
import com.synergeticsciences.mathquiz.presentation.home.HomeScreen
import com.synergeticsciences.mathquiz.presentation.home.HomeViewModel
import com.synergeticsciences.mathquiz.presentation.onboarding.OnboardingScreen
import com.synergeticsciences.mathquiz.presentation.quiz.QuizScreen
import com.synergeticsciences.mathquiz.presentation.results.ResultsScreen
import com.synergeticsciences.mathquiz.presentation.settings.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val userSettings by homeViewModel.userSettings.collectAsState()
    
    val startDestination = if (userSettings?.isFirstRun == true) {
        Screen.Onboarding.route
    } else {
        Screen.Home.route
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    homeViewModel.completeOnboarding()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onStartQuiz = { navController.navigate(Screen.Quiz.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToBestScores = { navController.navigate(Screen.BestScores.route) }
            )
        }
        
        composable(Screen.Quiz.route) {
            QuizScreen(
                onQuizComplete = { navController.navigate(Screen.Results.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Results.route) {
            ResultsScreen(
                onRetry = {
                    navController.popBackStack()
                    navController.navigate(Screen.Quiz.route)
                },
                onHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.BestScores.route) {
            BestScoresScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

