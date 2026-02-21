package com.worklenz.mvp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.worklenz.mvp.ui.screens.AppSelectionScreen
import com.worklenz.mvp.ui.screens.DashboardScreen
import com.worklenz.mvp.ui.screens.FocusScreen
import com.worklenz.mvp.ui.screens.GoalEditorScreen
import com.worklenz.mvp.ui.screens.GoalsScreen
import com.worklenz.mvp.ui.screens.OnboardingScreen
import com.worklenz.mvp.ui.screens.SettingsScreen
import com.worklenz.mvp.viewmodel.GoalsViewModel

@Composable
fun WorklenzNavGraph(navController: NavHostController, goalsViewModel: GoalsViewModel) {
    NavHost(navController = navController, startDestination = NavRoutes.Onboarding1) {
        composable(NavRoutes.Onboarding1) {
            OnboardingScreen("Welcome to Worklenz", "Set meaningful daily goals") {
                navController.navigate(NavRoutes.Onboarding2)
            }
        }
        composable(NavRoutes.Onboarding2) {
            OnboardingScreen("Permissions", "Enable notifications for reminders") {
                navController.navigate(NavRoutes.Onboarding3)
            }
        }
        composable(NavRoutes.Onboarding3) {
            OnboardingScreen("First Goal", "Create your first goal to begin") {
                navController.navigate(NavRoutes.Dashboard) {
                    popUpTo(NavRoutes.Onboarding1) { inclusive = true }
                }
            }
        }
        composable(NavRoutes.Dashboard) {
            DashboardScreen(
                viewModel = goalsViewModel,
                onOpenGoals = { navController.navigate(NavRoutes.Goals) },
                onStartFocus = { navController.navigate(NavRoutes.Focus) },
                onSettings = { navController.navigate(NavRoutes.Settings) }
            )
        }
        composable(NavRoutes.Goals) {
            GoalsScreen(
                viewModel = goalsViewModel,
                onAddGoal = { navController.navigate(NavRoutes.GoalEditor) }
            )
        }
        composable(NavRoutes.GoalEditor) {
            GoalEditorScreen(
                onSave = { title, desc, cat, priority ->
                    goalsViewModel.addGoal(title, desc, cat, priority)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.Focus) {
            FocusScreen(onManageApps = { navController.navigate(NavRoutes.AppSelection) })
        }
        composable(NavRoutes.AppSelection) { AppSelectionScreen(onDone = { navController.popBackStack() }) }
        composable(NavRoutes.Settings) { SettingsScreen(onBack = { navController.popBackStack() }) }
    }
}
