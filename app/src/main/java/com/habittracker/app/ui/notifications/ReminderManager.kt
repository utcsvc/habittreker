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
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            var guard = 0
            while (!isDueOn(habit.scheduleType.name, habit.daysMask, calendar) && guard < 7) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                guard++
            }
            if (!isDueOn(habit.scheduleType.name, habit.daysMask, calendar)) {
                return@forEach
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
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
            } catch (e: SecurityException) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
            }
        }
    }

    /** Планирует следующее срабатывание напоминания с учётом расписания привычки. */
    fun scheduleNextOccurrence(
        habitId: Long,
        reminderId: Long,
        requestCode: Int,
        hour: Int,
        minute: Int,
        scheduleType: String,
        daysMask: Int
    ) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        var guard = 0
        while (!isDueOn(scheduleType, daysMask, calendar) && guard < 7) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            guard++
        }
        if (!isDueOn(scheduleType, daysMask, calendar)) return

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = NotificationHelper.ACTION_ALARM
            putExtra(NotificationHelper.EXTRA_HABIT_ID, habitId)
            putExtra(NotificationHelper.EXTRA_REMINDER_ID, reminderId)
        }
        val pending = PendingIntent.getBroadcast(
            context, requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
        }
    }

    private fun isDueOn(scheduleType: String, daysMask: Int, calendar: Calendar): Boolean =
        when (scheduleType) {
            "DAILY" -> true
            "WEEKLY" -> {
                val mondayBased = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
                (daysMask shr mondayBased) and 1 == 1
            }
            else -> true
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
        val target = if (date > System.currentTimeMillis()) {
            date + 10 * 60 * 1000
        } else {
            System.currentTimeMillis() + 10 * 60 * 1000
        }
        val db = AppDatabase.getDatabase(context)
        runBlocking(Dispatchers.IO) {
            val habit = db.habitDao().getHabitById(habitId)
            val reminders = db.reminderDao().getByHabit(habitId)
            if (habit != null && reminders.isNotEmpty()) {
                val reminder = reminders.firstOrNull { it.enabled } ?: reminders.first()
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
                try {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pending)
                } catch (e: SecurityException) {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, target, pending)
                }
            }
        }
    }
}
