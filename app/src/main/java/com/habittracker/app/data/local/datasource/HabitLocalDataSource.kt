package com.habittracker.app.data.local.datasource

import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.HabitDao

class HabitLocalDataSource(private val db: AppDatabase) {
    val habitDao: HabitDao = db.habitDao()
}
