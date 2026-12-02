package com.habittracker.app.ui.navigation

sealed class Screen(val route: String, val label: String, val icon: String) {
    object Today : Screen("today", "Сегодня", "☀️")
    object Habits : Screen("habits", "Привычки", "📋")
    object Statistics : Screen("statistics", "Статистика", "📊")
    object Settings : Screen("settings", "Настройки", "⚙️")
    data class AddEditHabit(val habitId: Long? = null) : Screen(
        "add_edit_habit/${habitId ?: "new"}",
        if (habitId == null) "Новая привычка" else "Редактирование",
        "✏️"
    )
    data class HabitDetail(val habitId: Long) : Screen("habit_detail/$habitId", "Привычка", "🔍")
    object Onboarding : Screen("onboarding", "Онбординг", "👋")
}

fun Screen.route() = route
