package com.habittracker.app.ui.screens.today

import android.content.Context
import androidx.hilt.android.qualifiers.ApplicationContext
import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.widget.WidgetUpdater
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: HabitRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var habits by mutableStateListOf<Habit>()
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
            val mondayBased = ((dayOfWeek + 5) % 7) // 0=Пн … 6=Вс

            val all = repository.getActiveHabits()
            val todayHabits = all.filter { habit ->
                when (habit.scheduleType) {
                    ScheduleType.DAILY -> true
                    ScheduleType.WEEKLY -> (habit.daysMask shr mondayBased) and 1 == 1
                    ScheduleType.N_TIMES -> true
                }
            }

            val todayStart = todayStartMillis()
            val result = mapOf<Long, Boolean>().toMutableMap()
            todayHabits.forEach { habit ->
                val completion = repository.getCompletion(habit.id, todayStart)
                result[habit.id] = completion != null
            }

            habits = todayHabits.toMutableStateList()
            completions = result.toMap()
            isLoading = false
        }
    }

    fun toggle(habit: Habit, date: Long) {
        val currently = completions[habit.id] == true
        completions = completions.toMutableMap().apply { put(habit.id, !currently) }.toMap()
        viewModelScope.launch {
            repository.toggleCompletion(habit.id, date, !currently)
            WidgetUpdater.refresh(context)
        }
    }

    fun isCompleted(habitId: Long): Boolean = completions[habitId] == true
}
