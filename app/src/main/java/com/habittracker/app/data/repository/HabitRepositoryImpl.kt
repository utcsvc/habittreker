package com.habittracker.app.data.repository

import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.CompletionDao
import com.habittracker.app.data.local.database.HabitDao
import com.habittracker.app.data.local.database.ReminderDao
import com.habittracker.app.data.local.database.entity.HabitCompletionEntity
import com.habittracker.app.data.local.database.entity.HabitEntity
import com.habittracker.app.data.local.database.entity.ReminderTimeEntity
import com.habittracker.app.domain.model.Completion
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime
import com.habittracker.app.domain.model.ScheduleType

class HabitRepositoryImpl(
    private val habitDao: HabitDao,
    private val reminderDao: ReminderDao,
    private val completionDao: CompletionDao
) : HabitRepository {

    override suspend fun getActiveHabits(): List<Habit> =
        habitDao.getActiveHabits().map { it.toDomain(reminderDao.getByHabit(it.id)) }

    override suspend fun getArchivedHabits(): List<Habit> =
        habitDao.getArchivedHabits().map { it.toDomain(reminderDao.getByHabit(it.id)) }

    override suspend fun getHabitWithReminders(id: Long): Habit? =
        habitDao.getHabitById(id)?.let { it.toDomain(reminderDao.getByHabit(it.id)) }

    override suspend fun addHabit(habit: Habit, reminders: List<ReminderTime>) {
        val entity = HabitEntity(
            id = habit.id,
            name = habit.name,
            description = habit.description,
            iconCode = habit.iconCode,
            color = habit.color,
            scheduleType = habit.scheduleType.name,
            daysMask = habit.daysMask,
            timesPerWeek = habit.timesPerWeek,
            createdAt = habit.createdAt,
            isArchived = habit.isArchived
        )
        val newId = habitDao.insert(entity)
        val habitWithId = habit.copy(id = newId)
        val reminderEntities = reminders.mapIndexed { index, r ->
            ReminderTimeEntity(
                id = r.id,
                habitId = newId,
                hour = r.hour,
                minute = r.minute,
                enabled = r.enabled,
                requestCode = r.requestCode.let { if (it == 0) (newId * 100 + index).toInt() else it }
            )
        }
        reminderEntities.forEach { reminderDao.insert(it) }
    }

    override suspend fun updateHabit(habit: Habit, reminders: List<ReminderTime>) {
        habitDao.update(
            HabitEntity(
                id = habit.id,
                name = habit.name,
                description = habit.description,
                iconCode = habit.iconCode,
                color = habit.color,
                scheduleType = habit.scheduleType.name,
                daysMask = habit.daysMask,
                timesPerWeek = habit.timesPerWeek,
                createdAt = habit.createdAt,
                isArchived = habit.isArchived
            )
        )
        reminderDao.deleteByHabit(habit.id)
        reminders.mapIndexed { index, r ->
            ReminderTimeEntity(
                id = r.id,
                habitId = habit.id,
                hour = r.hour,
                minute = r.minute,
                enabled = r.enabled,
                requestCode = r.requestCode.let { if (it == 0) (habit.id * 100 + index).toInt() else it }
            )
        }.forEach { reminderDao.insert(it) }
    }

    override suspend fun deleteHabit(id: Long) {
        habitDao.getHabitById(id)?.let { habitDao.delete(it) }
    }

    override suspend fun archiveHabit(id: Long, archived: Boolean) = habitDao.setArchived(id, archived)

    override suspend fun toggleCompletion(habitId: Long, date: Long, completed: Boolean) {
        if (completed) {
            completionDao.upsert(
                HabitCompletionEntity(habitId = habitId, date = date, completed = true)
            )
        } else {
            completionDao.delete(habitId, date)
        }
    }

    override suspend fun getCompletion(habitId: Long, date: Long): Completion? =
        completionDao.getByHabitAndDate(habitId, date)?.toDomain()

    override suspend fun getCompletions(habitId: Long): List<Completion> =
        completionDao.getAllForHabit(habitId).map { it.toDomain() }

    override suspend fun getCompletedDates(habitId: Long): List<Long> =
        completionDao.getCompletedDates(habitId)

    override suspend fun getCompletionsBetween(from: Long, to: Long): List<Completion> =
        completionDao.getBetween(from, to).map { it.toDomain() }
}

private fun HabitEntity.toDomain(reminders: List<ReminderTimeEntity>): Habit =
    Habit(
        id = id,
        name = name,
        description = description,
        iconCode = iconCode,
        color = color,
        scheduleType = ScheduleType.valueOf(scheduleType),
        daysMask = daysMask,
        timesPerWeek = timesPerWeek,
        createdAt = createdAt,
        isArchived = isArchived,
        reminders = reminders.map { it.toDomain() }
    )

private fun ReminderTimeEntity.toDomain(): ReminderTime =
    ReminderTime(id, habitId, hour, minute, enabled, requestCode)

private fun HabitCompletionEntity.toDomain(): Completion =
    Completion(habitId, date, completed, timestamp)
