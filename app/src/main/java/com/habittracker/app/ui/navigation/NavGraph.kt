package com.habittracker.app.ui.navigation

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navArgument
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.ui.screens.settings.WidgetSettingsScreen

@Composable
fun HabitTrackerNavHost(navController: NavHostController) {
    val todayViewModel: TodayViewModel = hiltViewModel()
    val habitsViewModel: HabitsViewModel = hiltViewModel()
    val statisticsViewModel: StatisticsViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    NavHost(navController, startDestination = Screen.Today.route) {
        composable(Screen.Today.route) {
            TodayScreen(navController = navController, viewModel = todayViewModel)
        }

        composable(Screen.Habits.route) {
            HabitsScreen(navController = navController, viewModel = habitsViewModel)
        }

        composable(Screen.Statistics.route) {
            StatisticsScreen(navController = navController, viewModel = statisticsViewModel)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController, viewModel = settingsViewModel)
        }

        composable(
            route = "add_edit_habit/{habitId}",
            arguments = listOf(navArgument("habitId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId")
            AddEditHabitScreen(
                navController = navController,
                habitId = habitId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "habit_detail/{habitId}",
            arguments = listOf(navArgument("habitId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: 0L
            HabitDetailScreen(
                navController = navController,
                habitId = habitId,
                onBack = { navController.popBackStack() }
            )
        }

        composable("widgets") {
            WidgetSettingsScreen(navController = navController)
        }
    }
}
