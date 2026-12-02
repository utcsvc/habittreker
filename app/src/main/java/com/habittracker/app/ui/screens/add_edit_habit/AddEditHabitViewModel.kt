package com.habittracker.app.ui.screens.add_edit_habit

import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.navArgs
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime
import com.habittracker.app.domain.model.ScheduleType
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class AddEditHabitViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val savedStateHandle: androidx.lifecycle.SavedStateHandle
) : ViewModel() {

    private val habitId: Long? = savedStateHandle["habitId"]?.toLongOrNull()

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
            if (habitId != null) {
                repository.getHabitWithReminders(habitId!!).let { habit ->
                    if (habit != null) {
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
            }
        }
    }

    fun addReminder(hour: Int, minute: Int) {
        val list = reminders.value.toMutableList()
        list.add(ReminderTime(
            id = 0,
            habitId = 0,
            hour = hour,
            minute = minute,
            requestCode = 0
        ))
        reminders.value = list
    }

    fun removeReminder(index: Int) {
        val list = reminders.value.toMutableList()
        list.removeAt(index)
        reminders.value = list
    }

    fun setDaySelected(dayIndex: Int, selected: Boolean) {
        val mask = daysMask.value
        val newMask = if (selected) mask or (1 shl dayIndex) else mask and (1 shl dayIndex).inv()
        daysMask.value = newMask
    }

    fun save(onFinished: () -> Unit) {
        val n = name.value.trim()
        if (n.isEmpty()) {
            _ui.update { it.copy(error = "Введите название привычки") }
            return
        }
        if (reminders.value.isEmpty()) {
            _ui.update { it.copy(error = "Добавьте хотя бы одно время напоминания") }
            return
        }

        val newReminders = reminders.value.mapIndexed { index, r ->
            r.copy(requestCode = (System.currentTimeMillis() % 100000).toInt() + index)
        }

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
            if (habitId == null) {
                repository.addHabit(habit, newReminders)
            } else {
                repository.updateHabit(habit.copy(id = habitId!!), newReminders)
            }
            isLoading.value = false
            saved.value = true
            onFinished()
        }
    }
}
