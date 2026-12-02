package com.habittracker.app.data.local.datasource

import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.ReminderDao

class ReminderLocalDataSource(private val db: AppDatabase) {
    val reminderDao: ReminderDao = db.reminderDao()
}
