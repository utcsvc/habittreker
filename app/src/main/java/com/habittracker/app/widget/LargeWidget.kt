package com.habittracker.app.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.habittracker.app.R
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class LargeWidget : GlanceAppWidget() {

    private data class Stats(
        val bestStreak: Int,
        val doneToday: Int,
        val totalToday: Int,
        val nextReminder: String,
        val reminderCount: Int,
        val todayIndex: Int
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val stats = withContext(Dispatchers.IO) { loadStats(context) }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetColors.background)
                    .cornerRadius(24.dp)
                    .padding(18.dp),
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = context.getString(R.string.app_name),
                        style = TextStyle(
                            color = WidgetColors.text,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = "${stats.doneToday}/${stats.totalToday}",
                        style = TextStyle(color = WidgetColors.secondary, fontSize = 13.sp)
                    )
                }

                Spacer(modifier = GlanceModifier.height(14.dp))

                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stats.bestStreak.toString(),
                        style = TextStyle(
                            color = WidgetColors.primary,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = context.getString(R.string.widget_best_streak_days),
                        style = TextStyle(color = WidgetColors.secondary, fontSize = 13.sp)
                    )
                }

                Spacer(modifier = GlanceModifier.height(14.dp))

                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    val names = listOf(
                        context.getString(R.string.monday),
                        context.getString(R.string.tuesday),
                        context.getString(R.string.wednesday),
                        context.getString(R.string.thursday),
                        context.getString(R.string.friday),
                        context.getString(R.string.saturday),
                        context.getString(R.string.sunday)
                    )
                    names.forEachIndexed { index, name ->
                        val isToday = index == stats.todayIndex
                        Box(
                            modifier = GlanceModifier
                                .size(34.dp)
                                .cornerRadius(10.dp)
                                .background(if (isToday) WidgetColors.primary else WidgetColors.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                style = TextStyle(
                                    color = if (isToday) WidgetColors.onPrimary else WidgetColors.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                        if (index < names.lastIndex) {
                            Spacer(modifier = GlanceModifier.width(4.dp))
                        }
                    }
                }

                Spacer(modifier = GlanceModifier.height(14.dp))

                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = context.getString(R.string.widget_next_reminder),
                        style = TextStyle(color = WidgetColors.secondary, fontSize = 12.sp)
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = stats.nextReminder,
                        style = TextStyle(
                            color = WidgetColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Text(
                    text = context.getString(R.string.widget_active_reminders, stats.reminderCount),
                    style = TextStyle(color = WidgetColors.secondary, fontSize = 11.sp)
                )

                Spacer(modifier = GlanceModifier.defaultWeight())

                Button(
                    text = context.getString(R.string.widget_open_app),
                    onClick = actionStartActivity<MainActivity>(),
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }
        }
    }

    private suspend fun loadStats(context: Context): Stats {
        val db = AppDatabase.getDatabase(context)
        val today = startOfToday()
        val calendar = Calendar.getInstance()
        val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val nowMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

        val habits = db.habitDao().getActiveHabits()
        val dueToday = habits.filter { habit ->
            when (habit.scheduleType) {
                ScheduleType.DAILY.name -> true
                ScheduleType.WEEKLY.name -> (habit.daysMask shr dayIndex) and 1 == 1
                ScheduleType.N_TIMES.name -> true
                else -> true
            }
        }

        var doneToday = 0
        dueToday.forEach { habit ->
            if (db.completionDao().getByHabitAndDate(habit.id, today)?.completed == true) doneToday++
        }

        var bestStreak = 0
        habits.forEach { habit ->
            val dates = db.completionDao().getCompletedDates(habit.id).sorted().distinct()
            if (dates.isEmpty()) return@forEach
            var streak = 1
            var habitBest = 1
            for (i in 1 until dates.size) {
                if (dates[i] - dates[i - 1] == 24L * 60 * 60 * 1000) {
                    streak++
                    if (streak > habitBest) habitBest = streak
                } else {
                    streak = 1
                }
            }
            if (habitBest > bestStreak) bestStreak = habitBest
        }

        val reminders = habits.flatMap { db.reminderDao().getByHabit(it.id) }.filter { it.enabled }
        val upcoming = reminders.map { it.hour * 60 + it.minute }
            .filter { it >= nowMinutes }
            .minOrNull()
            ?: reminders.minOfOrNull { it.hour * 60 + it.minute }

        val nextReminder = when {
            upcoming == null -> "—"
            upcoming >= nowMinutes -> String.format(Locale.getDefault(), "%02d:%02d", upcoming / 60, upcoming % 60)
            else -> context.getString(
                R.string.widget_tomorrow,
                String.format(Locale.getDefault(), "%02d:%02d", upcoming / 60, upcoming % 60)
            )
        }

        return Stats(
            bestStreak = bestStreak,
            doneToday = doneToday,
            totalToday = dueToday.size,
            nextReminder = nextReminder,
            reminderCount = reminders.size,
            todayIndex = dayIndex
        )
    }

    private fun startOfToday(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
