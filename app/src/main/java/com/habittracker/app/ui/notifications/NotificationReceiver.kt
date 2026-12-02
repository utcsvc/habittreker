package com.habittracker.app.ui.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.EntityMapper
import com.habittracker.app.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val habitId = intent?.getLongExtra(NotificationHelper.EXTRA_HABIT_ID, -1)
        val reminderId = intent?.getLongExtra(NotificationHelper.EXTRA_REMINDER_ID, -1)
        val date = intent?.getLongExtra(NotificationHelper.EXTRA_DATE, System.currentTimeMillis())
            ?: System.currentTimeMillis()

        when (action) {
            NotificationHelper.ACTION_ALARM -> {
                NotificationHelper.createChannel(context)
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    val habitEntity = db.habitDao().getHabitById(habitId)
                    val reminderEntity = db.reminderDao().getById(reminderId)
                    if (habitEntity != null && reminderEntity != null) {
                        val habit = habitEntity.toDomain(listOf(reminderEntity))
                        val reminder = reminderEntity.toDomain()
                        NotificationHelper.showReminderNotification(context, habit, reminder, date)
                    }
                }
            }

            NotificationHelper.ACTION_DONE -> {
                NotificationHelper.createChannel(context)
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    completionUpsert(db, habitId, date, completed = true)
                    val habitEntity = db.habitDao().getHabitById(habitId)
                    val reminderEntity = db.reminderDao().getById(reminderId)
                    if (reminderEntity != null) {
                        NotificationHelper.cancelNotification(context, habitId, reminderEntity.id)
                    }
                }
            }

            NotificationHelper.ACTION_SNOOZE -> {
                val manager = ReminderManager(context)
                manager.snooze(habitId, date)
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    val reminderEntity = db.reminderDao().getById(reminderId)
                    if (reminderEntity != null) {
                        NotificationHelper.cancelNotification(context, habitId, reminderEntity.id)
                    }
                }
            }

            NotificationHelper.ACTION_WIDGET_TOGGLE -> {
                NotificationHelper.createChannel(context)
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    completionUpsert(db, habitId, date, completed = true)
                    WidgetUpdater.refresh(context)
                }
            }
        }
    }

    private fun completionUpsert(db: AppDatabase, habitId: Long, date: Long, completed: Boolean) {
        val startOfDay = date - (date % (24 * 60 * 60 * 1000))
        db.completionDao().upsert(
            com.habittracker.app.data.local.database.entity.HabitCompletionEntity(
                habitId = habitId,
                date = startOfDay,
                completed = completed
            )
        )
    }
}
