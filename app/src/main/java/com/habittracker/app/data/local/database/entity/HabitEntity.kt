package com.habittracker.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Расписание привычки. */
enum class ScheduleType {
    DAILY,      // ежедневно
    WEEKLY,     // по дням недели (daysMask)
    N_TIMES     // N раз в неделю
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String?,
    val iconCode: String,          // код иконки (drop, shower, tooth, …)
    val color: String,             // HEX-цвет (#RRGGBB)
    val scheduleType: String = ScheduleType.DAILY.name,
    val daysMask: Int = 0,         // бит 0 = Пн … бит 6 = Вс
    val timesPerWeek: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)
