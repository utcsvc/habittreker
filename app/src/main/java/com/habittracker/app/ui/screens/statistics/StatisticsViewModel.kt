package com.habittracker.app.ui.screens.statistics

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    var weekPercent by mutableStateOf(0f)
    private set
    var monthPercent by mutableStateOf(0f)
    private set
    var bestStreak by mutableStateOf(0)
    private set
    var perfectDays by mutableStateOf(0)
    private set
    var heatmap by mutableStateOf(mapOf<Long, Float>())
    private set
    var isLoading by mutableStateOf(false)
    private set

    fun load() {
        isLoading = true
        viewModelScope.launch {
            val habits = repository.getActiveHabits()
            val todayStart = startOfToday()
            val dayMs = 24L * 60 * 60 * 1000

            // Неделя
            val weekFrom = todayStart - 6 * dayMs
            val weekCompletions = repository.getCompletionsBetween(weekFrom, todayStart + dayMs - 1)
            var dueWeek = 0
            var doneWeek = 0
            for (i in 0..6) {
                val day = weekFrom + i * dayMs
                val cal = Calendar.getInstance(); cal.timeInMillis = day
                val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
                for (h in habits) {
                    val due = when (h.scheduleType) {
                        com.habittracker.app.domain.model.ScheduleType.DAILY -> true
                        com.habittracker.app.domain.model.ScheduleType.WEEKLY -> (h.daysMask shr dow) and 1 == 1
                        com.habittracker.app.domain.model.ScheduleType.N_TIMES -> true
                    }
                    if (due) {
                        dueWeek++
                        if (weekCompletions.any { it.habitId == h.id && it.date == day && it.completed }) doneWeek++
                    }
                }
            }
            weekPercent = if (dueWeek == 0) 0f else (doneWeek * 100 / dueWeek).toFloat()

            // Месяц
            val monthFrom = todayStart - 29 * dayMs
            val monthCompletions = repository.getCompletionsBetween(monthFrom, todayStart + dayMs - 1)
            var dueMonth = 0; var doneMonth = 0
            for (i in 0..29) {
                val day = monthFrom + i * dayMs
                val cal = Calendar.getInstance(); cal.timeInMillis = day
                val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
                for (h in habits) {
                    val due = when (h.scheduleType) {
                        com.habittracker.app.domain.model.ScheduleType.DAILY -> true
                        com.habittracker.app.domain.model.ScheduleType.WEEKLY -> (h.daysMask shr dow) and 1 == 1
                        com.habittracker.app.domain.model.ScheduleType.N_TIMES -> true
                    }
                    if (due) {
                        dueMonth++
                        if (monthCompletions.any { it.habitId == h.id && it.date == day && it.completed }) doneMonth++
                    }
                }
            }
            monthPercent = if (dueMonth == 0) 0f else (doneMonth * 100 / dueMonth).toFloat()

            // Тепловая карта (последние 180 дней)
            val map = mutableMapOf<Long, Float>()
            val all = repository.getCompletionsBetween(todayStart - 179 * dayMs, todayStart + dayMs - 1)
            for (i in 0..179) {
                val day = todayStart - (179 - i) * dayMs
                val cal = Calendar.getInstance(); cal.timeInMillis = day
                val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
                var due = 0; var done = 0
                for (h in habits) {
                    val d = when (h.scheduleType) {
                        com.habittracker.app.domain.model.ScheduleType.DAILY -> true
                        com.habittracker.app.domain.model.ScheduleType.WEEKLY -> (h.daysMask shr dow) and 1 == 1
                        com.habittracker.app.domain.model.ScheduleType.N_TIMES -> true
                    }
                    if (d) { due++; if (all.any { it.habitId == h.id && it.date == day && it.completed }) done++ }
                }
                map[day] = if (due == 0) 0f else done / due.toFloat()
            }
            heatmap = map.toMap()

            // Серии и идеальные дни
            var best = 0
            for (h in habits) {
                val dates = repository.getCompletedDates(h.id).sorted().distinct()
                if (dates.isEmpty()) continue
                var streak = 1
                var habitBest = 1
                for (i in 1 until dates.size) {
                    if (dates[i] - dates[i - 1] == dayMs) {
                        streak++
                        habitBest = maxOf(habitBest, streak)
                    } else {
                        streak = 1
                    }
                }
                best = maxOf(best, habitBest)
            }
            bestStreak = best
            perfectDays = if (habits.isEmpty()) 0 else (0..6).count { i ->
                val day = todayStart - i * dayMs
                val cal = Calendar.getInstance(); cal.timeInMillis = day
                val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
                habits.all { h ->
                    val due = when (h.scheduleType) {
                        com.habittracker.app.domain.model.ScheduleType.DAILY -> true
                        com.habittracker.app.domain.model.ScheduleType.WEEKLY -> (h.daysMask shr dow) and 1 == 1
                        com.habittracker.app.domain.model.ScheduleType.N_TIMES -> true
                    }
                    !due || monthCompletions.any { it.habitId == h.id && it.date == day && it.completed }
                }
            }

            isLoading = false
        }
    }

    private fun startOfToday(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
