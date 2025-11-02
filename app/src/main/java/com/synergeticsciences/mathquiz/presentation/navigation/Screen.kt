package com.synergeticsciences.mathquiz.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Quiz : Screen("quiz")
    object Results : Screen("results")
    object Settings : Screen("settings")
    object BestScores : Screen("best_scores")
    object Onboarding : Screen("onboarding")
}

