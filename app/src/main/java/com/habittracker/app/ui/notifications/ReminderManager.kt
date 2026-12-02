package com.habittracker.app.ui.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.util.Calendar

class ReminderManager(private val context: Context) {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleReminders(habit: Habit, reminders: List<ReminderTime>) {
        cancelReminders(habit.id)
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)

        reminders.filter { it.enabled }.forEach { reminder ->
            val calendar = Calendar.getInstance().apply {
                timeInMillis = today.timeInMillis
                set(Calendar.HOUR_OF_DAY, reminder.hour)
                set(Calendar.MINUTE, reminder.minute)
            }
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }

            val intent = Intent(context, NotificationReceiver::class.java).apply {
                action = NotificationHelper.ACTION_ALARM
                putExtra(NotificationHelper.EXTRA_HABIT_ID, habit.id)
                putExtra(NotificationHelper.EXTRA_REMINDER_ID, reminder.id)
            }
            val pending = PendingIntent.getBroadcast(
                context, reminder.requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
        }
    }

    fun cancelReminders(habitId: Long) {
        for (i in 0 until 10) {
            val requestCode = (habitId * 100 + i).toInt()
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                action = NotificationHelper.ACTION_ALARM
                putExtra(NotificationHelper.EXTRA_HABIT_ID, habitId)
            }
            val pending = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
            }
        }
    }

    fun restoreAllAlarms(habitsWithReminders: List<Pair<Habit, List<ReminderTime>>>) {
        for ((habit, reminders) in habitsWithReminders) {
            scheduleReminders(habit, reminders)
        }
    }

    fun snooze(habitId: Long, date: Long) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = date + 10 * 60 * 1000
        }
        val db = AppDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            val habit = db.habitDao().getHabitById(habitId)
            val reminders = db.reminderDao().getByHabit(habitId)
            if (habit != null && reminders.isNotEmpty()) {
                // First enabled reminder becomes the snooze target
                val reminder = reminders.firstOrNull { it.enabled } ?: reminders.first()
                val domainReminder = reminder.toDomain()
                val domainHabit = habit.toDomain(listOf(reminder))
                // Re-schedule at snooze time using a dedicated one-off alarm
                val intent = Intent(context, NotificationReceiver::class.java).apply {
                    action = NotificationHelper.ACTION_ALARM
                    putExtra(NotificationHelper.EXTRA_HABIT_ID, habit.id)
                    putExtra(NotificationHelper.EXTRA_REMINDER_ID, reminder.id)
                }
                val pending = PendingIntent.getBroadcast(
                    context, domainReminder.requestCode,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
            }
        }
    }
}
