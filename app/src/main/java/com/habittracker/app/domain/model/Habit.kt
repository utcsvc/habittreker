package com.habittracker.app.domain.model

enum class ScheduleType {
    DAILY, WEEKLY, N_TIMES
}

data class ReminderTime(
    val id: Long = 0,
    val habitId: Long,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val requestCode: Int = 0
)

data class Habit(
    val id: Long = 0,
    val name: String,
    val description: String?,
    val iconCode: String,
    val color: String,
    val scheduleType: ScheduleType = ScheduleType.DAILY,
    val daysMask: Int = 0,
    val timesPerWeek: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val reminders: List<ReminderTime> = emptyList()
) {
    fun isDueToday(dateMask: Int): Boolean {
        val calendar = java.util.Calendar.getInstance()
        val day = calendar.get(java.util.Calendar.DAY_OF_WEEK) // 1=Вс … 7=Сб
        val mondayBased = ((day + 5) % 7) // 0=Пн … 6=Вс
        return when (scheduleType) {
            ScheduleType.DAILY -> true
            ScheduleType.WEEKLY -> (dateMask shr mondayBased) and 1 == 1
            ScheduleType.N_TIMES -> true
        }
    }
}

data class Completion(
    val habitId: Long,
    val date: Long,
    val completed: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

data class Settings(
    val themeMode: Int = 2, // 0=light, 1=dark, 2=system
    val dynamicColor: Boolean = true,
    val dayStartHour: Int = 8,
    val dayStartMinute: Int = 0,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val widgetPendingOnly: Boolean = false
)
