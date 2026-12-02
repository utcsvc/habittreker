package com.habittracker.app.ui.screens.habits

import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.domain.model.Habit
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    var active by mutableStateListOf<Habit>()
    private set
    var archived by mutableStateListOf<Habit>()
    private set
    var isLoading by mutableStateOf(false)
    private set

    fun load() {
        isLoading = true
        viewModelScope.launch {
            active = repository.getActiveHabits().toMutableStateList()
            archived = repository.getArchivedHabits().toMutableStateList()
            isLoading = false
        }
    }

    fun archive(habit: Habit, archived: Boolean) {
        viewModelScope.launch {
            repository.archiveHabit(habit.id, archived)
            load()
        }
    }

    fun delete(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit.id)
            load()
        }
    }
}
