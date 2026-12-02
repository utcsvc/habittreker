package com.habittracker.app.ui.screens.statistics

import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.round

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
            val now = Calendar.getInstance()
            val todayStart = now.timeInMillis - (now.timeInMillis % (24 * 60 * 60 * 1000))

            // Неделя
            val weekFrom = todayStart - 6 * 24 * 60 * 60 * 1000
            val weekCompletions = repository.getCompletionsBetween(weekFrom, todayStart + 24 * 60 * 60 * 1000 - 1)
            var dueWeek = 0
            var doneWeek = 0
            for (i in 0..6) {
                val day = weekFrom + i * 24 * 60 * 60 * 1000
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
                        if (weekCompletions.any { it.habitId == h.id && it.date == day }) doneWeek++
                    }
                }
            }
            weekPercent = if (dueWeek == 0) 0f else (doneWeek * 100 / dueWeek).toFloat()

            // Месяц
            val monthFrom = todayStart - 29 * 24 * 60 * 60 * 1000
            val monthCompletions = repository.getCompletionsBetween(monthFrom, todayStart + 24 * 60 * 60 * 1000 - 1)
            var dueMonth = 0; var doneMonth = 0
            for (i in 0..29) {
                val day = monthFrom + i * 24 * 60 * 60 * 1000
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
                        if (monthCompletions.any { it.habitId == h.id && it.date == day }) doneMonth++
                    }
                }
            }
            monthPercent = if (dueMonth == 0) 0f else (doneMonth * 100 / dueMonth).toFloat()

            // Тепловая карта (последние 180 дней)
            val map = mutableMapOf<Long, Float>()
            val all = repository.getCompletionsBetween(todayStart - 179 * 24 * 60 * 60 * 1000, todayStart + 24 * 60 * 60 * 1000 - 1)
            for (i in 0..179) {
                val day = todayStart - (179 - i) * 24 * 60 * 60 * 1000
                val cal = Calendar.getInstance(); cal.timeInMillis = day
                val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
                var due = 0; var done = 0
                for (h in habits) {
                    val d = when (h.scheduleType) {
                        com.habittracker.app.domain.model.ScheduleType.DAILY -> true
                        com.habittracker.app.domain.model.ScheduleType.WEEKLY -> (h.daysMask shr dow) and 1 == 1
                        com.habittracker.app.domain.model.ScheduleType.N_TIMES -> true
                    }
                    if (d) { due++; if (all.any { it.habitId == h.id && it.date == day }) done++ }
                }
                map[day] = if (due == 0) 0f else done / due.toFloat()
            }
            heatmap = map.toMap()

            // Серии и идеальные дни
            var best = 0
            var perfect = 0
            for (h in habits) {
                val dates = repository.getCompletedDates(h.id).sortedDescending()
                var streak = 0; var expected = todayStart
                for (d in dates) {
                    if (d == expected) { streak++; expected -= 24 * 60 * 60 * 1000 }
                    else if (d < expected) break
                }
                best = maxOf(best, streak)
                // идеальный день: все привычки этого дня выполнены
            }
            bestStreak = best
            perfectDays = (0..6).count { i ->
                val day = todayStart - i * 24 * 60 * 60 * 1000
                val cal = Calendar.getInstance(); cal.timeInMillis = day
                val dow = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
                habits.all { h ->
                    val due = when (h.scheduleType) {
                        com.habittracker.app.domain.model.ScheduleType.DAILY -> true
                        com.habittracker.app.domain.model.ScheduleType.WEEKLY -> (h.daysMask shr dow) and 1 == 1
                        com.habittracker.app.domain.model.ScheduleType.N_TIMES -> true
                    }
                    !due || monthCompletions.any { it.habitId == h.id && it.date == day }
                }
            }

            isLoading = false
        }
    }
}
