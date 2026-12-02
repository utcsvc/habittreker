package com.habittracker.app.ui.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.EntityMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == null) return
        val db = AppDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            val habits = db.habitDao().getActiveHabits()
            val pairs = habits.map { entity ->
                val reminders = db.reminderDao().getByHabit(entity.id).map { it.toDomain() }
                entity.toDomain(reminders) to reminders
            }
            ReminderManager(context).restoreAllAlarms(pairs)
        }
    }
}
