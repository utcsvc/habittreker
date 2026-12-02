package com.habittracker.app.ui.screens.habit_detail

import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Completion
import com.habittracker.app.domain.model.Habit
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.absolute
import kotlin.math.max

@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val habitId: Long
) : ViewModel() {

    var habit by mutableStateOf<Habit?>(null)
    private set
    var completions by mutableStateListOf<Completion>()
    private set
    var isLoading by mutableStateOf(false)
    private set

    var currentStreak by mutableStateOf(0)
    private set
    var bestStreak by mutableStateOf(0)
    private set

    fun load() {
        isLoading = true
        viewModelScope.launch {
            habit = repository.getHabitWithReminders(habitId)
            val list = repository.getCompletions(habitId)
            completions = list.toMutableStateList()
            val completedDates = repository.getCompletedDates(habitId).toMutableList()
            currentStreak = calculateStreak(completedDates)
            bestStreak = calculateBestStreak(completedDates)
            isLoading = false
        }
    }

    fun toggle(date: Long) {
        val currently = completions.any { it.date == date }
        viewModelScope.launch {
            repository.toggleCompletion(habitId, date, !currently)
            load()
        }
    }

    fun deleteHabit() {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }

    fun archive(archived: Boolean) {
        viewModelScope.launch {
            repository.archiveHabit(habitId, archived)
        }
    }

    private fun calculateStreak(dates: List<Long>): Int {
        val sorted = dates.sortedDescending().distinct()
        if (sorted.isEmpty()) return 0
        val today = todayStartMillis()
        var streak = 0
        var expected = today
        for (d in sorted) {
            if (d == expected) {
                streak++
                expected -= 24 * 60 * 60 * 1000
            } else if (d < expected) {
                break
            }
        }
        return streak
    }

    private fun calculateBestStreak(dates: List<Long>): Int {
        val sorted = dates.sorted().distinct()
        if (sorted.isEmpty()) return 0
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] - sorted[i - 1] == 24 * 60 * 60 * 1000) {
                current++
                best = max(best, current)
            } else {
                current = 1
            }
        }
        return best
    }

    private fun todayStartMillis(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
}
