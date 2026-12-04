package com.habittracker.app.ui.navigation

import androidx.annotation.StringRes
import com.habittracker.app.R

sealed class Screen(val route: String, @StringRes val labelRes: Int, val icon: String) {
    object Today : Screen("today", R.string.nav_today, "☀️")
    object Habits : Screen("habits", R.string.nav_habits, "📋")
    object Statistics : Screen("statistics", R.string.nav_statistics, "📊")
    object Settings : Screen("settings", R.string.nav_settings, "⚙️")
    data class AddEditHabit(val habitId: Long? = null) : Screen(
        "add_edit_habit/${habitId ?: -1L}",
        if (habitId == null) R.string.add_habit_title else R.string.edit_habit_title,
        "✏️"
    )
    data class HabitDetail(val habitId: Long) : Screen(
        "habit_detail/$habitId",
        R.string.habit_detail_title,
        "🔍"
    )
    object Onboarding : Screen("onboarding", R.string.nav_onboarding, "👋")
}

fun Screen.route() = route
