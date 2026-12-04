package com.habittracker.app.data.repository

import com.habittracker.app.domain.model.Completion
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime

interface HabitRepository {
    suspend fun getActiveHabits(): List<Habit>
    suspend fun getArchivedHabits(): List<Habit>
    suspend fun getHabitWithReminders(id: Long): Habit?
    suspend fun addHabit(habit: Habit, reminders: List<ReminderTime>): Long
    suspend fun updateHabit(habit: Habit, reminders: List<ReminderTime>)
    suspend fun deleteHabit(id: Long)
    suspend fun archiveHabit(id: Long, archived: Boolean)
    suspend fun toggleCompletion(habitId: Long, date: Long, completed: Boolean)
    suspend fun getCompletion(habitId: Long, date: Long): Completion?
    suspend fun getCompletions(habitId: Long): List<Completion>
    suspend fun getCompletedDates(habitId: Long): List<Long>
    suspend fun getCompletionsBetween(from: Long, to: Long): List<Completion>
}
