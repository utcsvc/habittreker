package com.habittracker.app.ui.screens.habit_detail

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Completion
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.ui.notifications.ReminderManager
import com.habittracker.app.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    private val repository: HabitRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val habitId: Long = savedStateHandle.get<Long>("habitId") ?: 0L

    var habit by mutableStateOf<Habit?>(null)
        private set
    var completions by mutableStateOf(emptyList<Completion>())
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
            completions = list
            val completedDates = repository.getCompletedDates(habitId).toMutableList()
            currentStreak = calculateStreak(completedDates)
            bestStreak = calculateBestStreak(completedDates)
            isLoading = false
        }
    }

    fun toggle(date: Long) {
        val currently = completions.any { it.date == date && it.completed }
        viewModelScope.launch {
            repository.toggleCompletion(habitId, date, !currently)
            WidgetUpdater.refresh(context)
            load()
        }
    }

    fun deleteHabit(onDeleted: () -> Unit) {
        viewModelScope.launch {
            ReminderManager(context).cancelReminders(habitId)
            repository.deleteHabit(habitId)
            WidgetUpdater.refresh(context)
            onDeleted()
        }
    }

    fun archive(archived: Boolean) {
        viewModelScope.launch {
            repository.archiveHabit(habitId, archived)
            val manager = ReminderManager(context)
            if (archived) {
                manager.cancelReminders(habitId)
            } else {
                val withReminders = repository.getHabitWithReminders(habitId)
                if (withReminders != null) {
                    manager.scheduleReminders(withReminders, withReminders.reminders)
                }
            }
            WidgetUpdater.refresh(context)
            load()
        }
    }

    private fun calculateStreak(dates: List<Long>): Int {
        val sorted = dates.sortedDescending().distinct()
        if (sorted.isEmpty()) return 0
        var streak = 0
        var expected = todayStartMillis()
        if (sorted.first() != expected) {
            expected -= DAY_MS
        }
        for (d in sorted) {
            if (d == expected) {
                streak++
                expected -= DAY_MS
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
            if (sorted[i] - sorted[i - 1] == DAY_MS) {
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
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}
