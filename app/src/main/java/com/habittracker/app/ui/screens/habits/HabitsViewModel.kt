package com.habittracker.app.ui.screens.habits

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.ui.notifications.ReminderManager
import com.habittracker.app.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val repository: HabitRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var active by mutableStateOf(emptyList<Habit>())
        private set
    var archived by mutableStateOf(emptyList<Habit>())
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun load() {
        isLoading = true
        viewModelScope.launch {
            active = repository.getActiveHabits()
            archived = repository.getArchivedHabits()
            isLoading = false
        }
    }

    fun archive(habit: Habit, archived: Boolean) {
        viewModelScope.launch {
            repository.archiveHabit(habit.id, archived)
            val manager = ReminderManager(context)
            if (archived) {
                manager.cancelReminders(habit.id)
            } else {
                val withReminders = repository.getHabitWithReminders(habit.id)
                if (withReminders != null) {
                    manager.scheduleReminders(withReminders, withReminders.reminders)
                }
            }
            WidgetUpdater.refresh(context)
            load()
        }
    }

    fun delete(habit: Habit) {
        viewModelScope.launch {
            ReminderManager(context).cancelReminders(habit.id)
            repository.deleteHabit(habit.id)
            WidgetUpdater.refresh(context)
            load()
        }
    }
}
