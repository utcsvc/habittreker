package com.habittracker.app.ui.screens.today

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HabitRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var habits by mutableStateOf(emptyList<Habit>())
        private set

    var completions by mutableStateOf(mapOf<Long, Boolean>())
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun load() {
        isLoading = true
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // 1=Вс … 7=Сб
            val mondayBased = (dayOfWeek + 5) % 7 // 0=Пн … 6=Вс

            val all = repository.getActiveHabits()
            val todayHabits = all.filter { habit ->
                when (habit.scheduleType) {
                    ScheduleType.DAILY -> true
                    ScheduleType.WEEKLY -> (habit.daysMask shr mondayBased) and 1 == 1
                    ScheduleType.N_TIMES -> true
                }
            }

            val todayStart = todayStartMillis()
            val result = mutableMapOf<Long, Boolean>()
            todayHabits.forEach { habit ->
                val completion = repository.getCompletion(habit.id, todayStart)
                result[habit.id] = completion?.completed == true
            }

            habits = todayHabits
            completions = result
            isLoading = false
        }
    }

    fun toggle(habit: Habit, date: Long) {
        val currently = completions[habit.id] == true
        completions = completions.toMutableMap().apply { put(habit.id, !currently) }
        viewModelScope.launch {
            repository.toggleCompletion(habit.id, date, !currently)
            WidgetUpdater.refresh(context)
        }
    }

    fun isCompleted(habitId: Long): Boolean = completions[habitId] == true
}

fun todayStartMillis(): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
