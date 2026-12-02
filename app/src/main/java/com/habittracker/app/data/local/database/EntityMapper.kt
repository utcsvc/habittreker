package com.habittracker.app.data.local.database

import com.habittracker.app.data.local.database.entity.HabitCompletionEntity
import com.habittracker.app.data.local.database.entity.HabitEntity
import com.habittracker.app.data.local.database.entity.ReminderTimeEntity
import com.habittracker.app.domain.model.Completion
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime
import com.habittracker.app.domain.model.ScheduleType

object EntityMapper {

    fun HabitEntity.toDomain(reminders: List<ReminderTimeEntity>): Habit =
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

    fun ReminderTimeEntity.toDomain(): ReminderTime =
        ReminderTime(id, habitId, hour, minute, enabled, requestCode)

    fun HabitCompletionEntity.toDomain(): Completion =
        Completion(habitId, date, completed, timestamp)
}
