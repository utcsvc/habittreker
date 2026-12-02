package com.habittracker.app.data.local.datasource

import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.CompletionDao

class CompletionLocalDataSource(private val db: AppDatabase) {
    val completionDao: CompletionDao = db.completionDao()
}
