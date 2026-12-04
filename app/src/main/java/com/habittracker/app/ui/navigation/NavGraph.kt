package com.habittracker.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.habittracker.app.ui.screens.add_edit_habit.AddEditHabitScreen
import com.habittracker.app.ui.screens.habit_detail.HabitDetailScreen
import com.habittracker.app.ui.screens.habits.HabitsScreen
import com.habittracker.app.ui.screens.settings.SettingsScreen
import com.habittracker.app.ui.screens.settings.WidgetSettingsScreen
import com.habittracker.app.ui.screens.statistics.StatisticsScreen
import com.habittracker.app.ui.screens.today.TodayScreen

@Composable
fun HabitTrackerNavHost(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topLevel = listOf(Screen.Today, Screen.Habits, Screen.Statistics, Screen.Settings)
    val showBottomBar = topLevel.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevel.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Today.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(text = screen.icon) },
                            label = { Text(text = stringResource(screen.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Today.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Today.route) {
                TodayScreen(navController = navController)
            }

            composable(Screen.Habits.route) {
                HabitsScreen(navController = navController)
            }

            composable(Screen.Statistics.route) {
                StatisticsScreen(navController = navController)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(navController = navController)
            }

            composable(
                route = "add_edit_habit/{habitId}",
                arguments = listOf(
                    navArgument("habitId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val habitId = entry.arguments?.getLong("habitId")?.takeIf { it > 0 }
                AddEditHabitScreen(
                    navController = navController,
                    habitId = habitId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "habit_detail/{habitId}",
                arguments = listOf(navArgument("habitId") { type = NavType.LongType })
            ) { entry ->
                val habitId = entry.arguments?.getLong("habitId") ?: 0L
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
}
