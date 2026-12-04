package com.habittracker.app.ui.screens.add_edit_habit

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.R
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.ui.notifications.ReminderManager
import com.habittracker.app.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditHabitViewModel @Inject constructor(
    private val repository: HabitRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val habitId: Long? = savedStateHandle.get<Long>("habitId")?.takeIf { it > 0 }

    val name = MutableStateFlow("")
    val description = MutableStateFlow("")
    val iconCode = MutableStateFlow("water")
    val color = MutableStateFlow("#6366F1")
    val scheduleType = MutableStateFlow(ScheduleType.DAILY)
    val daysMask = MutableStateFlow(0) // бит 0 = Пн
    val timesPerWeek = MutableStateFlow(1)
    val reminders = MutableStateFlow(emptyList<ReminderTime>())
    val originalCreatedAt = MutableStateFlow(System.currentTimeMillis())
    val isLoading = MutableStateFlow(false)
    val saved = MutableStateFlow(false)

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    data class UiState(val error: String? = null)

    init {
        viewModelScope.launch {
            val id = habitId ?: return@launch
            val habit = repository.getHabitWithReminders(id) ?: return@launch
            name.value = habit.name
            description.value = habit.description ?: ""
            iconCode.value = habit.iconCode
            color.value = habit.color
            scheduleType.value = habit.scheduleType
            daysMask.value = habit.daysMask
            timesPerWeek.value = habit.timesPerWeek
            reminders.value = habit.reminders
            originalCreatedAt.value = habit.createdAt
        }
    }

    fun addReminder(hour: Int, minute: Int) {
        reminders.value = reminders.value + ReminderTime(
            id = 0,
            habitId = 0,
            hour = hour,
            minute = minute,
            requestCode = 0
        )
    }

    fun removeReminder(index: Int) {
        reminders.value = reminders.value.filterIndexed { i, _ -> i != index }
    }

    fun setDaySelected(dayIndex: Int, selected: Boolean) {
        val mask = daysMask.value
        daysMask.value = if (selected) mask or (1 shl dayIndex) else mask and (1 shl dayIndex).inv()
    }

    fun save(onFinished: () -> Unit) {
        val n = name.value.trim()
        if (n.isEmpty()) {
            _ui.update { it.copy(error = context.getString(R.string.habit_name_required)) }
            return
        }
        if (reminders.value.isEmpty()) {
            _ui.update { it.copy(error = context.getString(R.string.habit_at_least_one_reminder)) }
            return
        }
        if (scheduleType.value == ScheduleType.WEEKLY && daysMask.value == 0) {
            _ui.update { it.copy(error = context.getString(R.string.habit_weekdays_required)) }
            return
        }

        val newReminders = reminders.value.map { it.copy(id = 0, requestCode = 0) }

        val habit = Habit(
            id = habitId ?: 0,
            name = n,
            description = description.value.takeIf { it.isNotEmpty() },
            iconCode = iconCode.value,
            color = color.value,
            scheduleType = scheduleType.value,
            daysMask = daysMask.value,
            timesPerWeek = timesPerWeek.value,
            createdAt = if (habitId != null) originalCreatedAt.value else System.currentTimeMillis(),
            isArchived = false,
            reminders = newReminders
        )

        isLoading.value = true
        viewModelScope.launch {
            val savedId = if (habitId == null) {
                repository.addHabit(habit, newReminders)
            } else {
                repository.updateHabit(habit.copy(id = habitId), newReminders)
                habitId
            }
            val savedHabit = repository.getHabitWithReminders(savedId)
            if (savedHabit != null) {
                ReminderManager(context).scheduleReminders(savedHabit, savedHabit.reminders)
            }
            WidgetUpdater.refresh(context)
            isLoading.value = false
            saved.value = true
            onFinished()
        }
    }
}
