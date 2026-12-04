package com.habittracker.app.ui.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.entity.HabitCompletionEntity
import com.habittracker.app.data.local.database.toDomain
import com.habittracker.app.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val habitId = intent.getLongExtra(NotificationHelper.EXTRA_HABIT_ID, -1)
        val reminderId = intent.getLongExtra(NotificationHelper.EXTRA_REMINDER_ID, -1)
        val date = intent.getLongExtra(NotificationHelper.EXTRA_DATE, System.currentTimeMillis())

        when (action) {
            NotificationHelper.ACTION_ALARM -> {
                NotificationHelper.createChannel(context)
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    val habitEntity = db.habitDao().getHabitById(habitId)
                    val reminderEntity = db.reminderDao().getById(reminderId)
                    if (habitEntity != null && reminderEntity != null) {
                        val mondayBased = (java.util.Calendar.getInstance()
                            .get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
                        val dueToday = when (habitEntity.scheduleType) {
                            "DAILY" -> true
                            "WEEKLY" -> (habitEntity.daysMask shr mondayBased) and 1 == 1
                            else -> true
                        }
                        if (dueToday) {
                            val habit = habitEntity.toDomain(listOf(reminderEntity))
                            val reminder = reminderEntity.toDomain()
                            NotificationHelper.showReminderNotification(context, habit, reminder, date)
                        }
                        ReminderManager(context).scheduleNextOccurrence(
                            habitId = habitEntity.id,
                            reminderId = reminderEntity.id,
                            requestCode = reminderEntity.requestCode,
                            hour = reminderEntity.hour,
                            minute = reminderEntity.minute,
                            scheduleType = habitEntity.scheduleType,
                            daysMask = habitEntity.daysMask
                        )
                    }
                }
            }

            NotificationHelper.ACTION_DONE -> {
                NotificationHelper.createChannel(context)
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    completionUpsert(db, habitId, date, completed = true)
                    if (reminderId > 0) {
                        NotificationHelper.cancelNotification(context, habitId, reminderId)
                    }
                    WidgetUpdater.refresh(context)
                }
            }

            NotificationHelper.ACTION_SNOOZE -> {
                ReminderManager(context).snooze(habitId, date)
                if (reminderId > 0) {
                    NotificationHelper.cancelNotification(context, habitId, reminderId)
                }
            }

            NotificationHelper.ACTION_WIDGET_TOGGLE -> {
                val db = AppDatabase.getDatabase(context)
                runBlocking(Dispatchers.IO) {
                    completionUpsert(db, habitId, date, completed = true)
                    WidgetUpdater.refresh(context)
                }
            }
        }
    }

    private suspend fun completionUpsert(db: AppDatabase, habitId: Long, date: Long, completed: Boolean) {
        val calendar = java.util.Calendar.getInstance().apply {
            timeInMillis = date
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        db.completionDao().upsert(
            HabitCompletionEntity(
                habitId = habitId,
                date = calendar.timeInMillis,
                completed = completed
            )
        )
    }
}
