package com.habittracker.app.ui.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.habittracker.app.R
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ReminderTime
import com.habittracker.app.ui.MainActivity

object NotificationHelper {
    const val CHANNEL_ID = "habit_reminders"
    const val ACTION_ALARM = "com.habittracker.app.action.ALARM"
    const val ACTION_DONE = "com.habittracker.app.action.DONE"
    const val ACTION_SNOOZE = "com.habittracker.app.action.SNOOZE"
    const val ACTION_WIDGET_TOGGLE = "com.habittracker.app.action.WIDGET_TOGGLE"
    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_DATE = "extra_date"
    const val EXTRA_HABIT_NAME = "extra_habit_name"

    private const val NOTIFICATION_ID_BASE = 10_000

    fun createChannel(context: Context, soundEnabled: Boolean = true, vibrationEnabled: Boolean = true) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_description)
                enableLights(true)
                enableVibration(vibrationEnabled)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                if (soundEnabled) {
                    val attributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()
                    setSound(
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                        attributes
                    )
                } else {
                    setSound(null, null)
                }
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /** Пересоздаёт канал, чтобы применить звук и вибрацию из настроек. */
    fun applyChannelSettings(context: Context, soundEnabled: Boolean, vibrationEnabled: Boolean) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.deleteNotificationChannel(CHANNEL_ID)
        }
        createChannel(context, soundEnabled, vibrationEnabled)
    }

    fun showReminderNotification(context: Context, habit: Habit, reminder: ReminderTime, date: Long) {
        createChannel(context)
        val manager = NotificationManagerCompat.from(context)

        val contentIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("habit_id", habit.id)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val doneIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_DONE
            putExtra(EXTRA_HABIT_ID, habit.id)
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_DATE, date)
        }
        val donePending = PendingIntent.getBroadcast(
            context, 100_000 + (habit.id * 1000).toInt(),
            doneIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val snoozeIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_HABIT_ID, habit.id)
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_DATE, date)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context, 200_000 + (habit.id * 1000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val color = try {
            Color.parseColor(habit.color)
        } catch (e: Exception) {
            Color.parseColor("#6366F1")
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(color)
            .setContentTitle(habit.name)
            .setContentText(if (habit.description.isNullOrBlank()) context.getString(R.string.notification_title_format) else habit.description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(habit.description ?: context.getString(R.string.notification_title_format)))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_notification, context.getString(R.string.notification_action_done), donePending)
            .addAction(R.drawable.ic_notification, context.getString(R.string.notification_action_snooze), snoozePending)

        val id = (NOTIFICATION_ID_BASE + habit.id * 10 + reminder.id.toInt()).toInt() and 0x7FFFFFFF
        manager.notify(id, builder.build())
    }

    fun cancelNotification(context: Context, habitId: Long, reminderId: Long) {
        val manager = NotificationManagerCompat.from(context)
        val id = (NOTIFICATION_ID_BASE + habitId * 10 + reminderId.toInt()).toInt() and 0x7FFFFFFF
        manager.cancel(id)
    }

    fun cancelAll(context: Context) {
        NotificationManagerCompat.from(context).cancelAll()
    }
}
