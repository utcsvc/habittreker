package com.habittracker.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.actionCallback
import androidx.glance.widget.Box
import androidx.glance.widget.Button
import androidx.glance.widget.Column
import androidx.glance.widget.Row
import androidx.glance.widget.Spacer
import androidx.glance.widget.Text
import androidx.glance.widget.*
import com.habittracker.app.data.local.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import androidx.glance.widget.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

class LargeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: Int) = @Composable {
        val today = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        val db = AppDatabase.getDatabase(context)
        val stats = runBlocking(Dispatchers.IO) {
            val habits = db.habitDao().getActiveHabits()
            var best = 0
            for (h in habits) {
                val dates = db.completionDao().getCompletedDates(h.id).sortedDescending()
                var streak = 0
                var expected = today
                for (d in dates) {
                    if (d == expected) {
                        streak++
                        expected -= 24 * 60 * 60 * 1000
                    } else if (d < expected) break
                }
                best = max(best, streak)
            }
            val reminders = habits.flatMap { db.reminderDao().getByHabit(it.id) }.filter { it.enabled }
            var nextTime: Long? = null
            var nextMillis: Long = Long.MAX_VALUE
            for (r in reminders) {
                val c = Calendar.getInstance(); c.timeInMillis = today
                c.set(Calendar.HOUR_OF_DAY, r.hour); c.set(Calendar.MINUTE, r.minute)
                if (c.timeInMillis <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
                if (c.timeInMillis < nextMillis) {
                    nextMillis = c.timeInMillis
                    nextTime = c.timeInMillis
                }
            }
            Triple(best, nextTime, reminders.size)
        }
        val (bestStreak, nextReminderMillis, reminderCount) = stats

        Column(
            modifier = androidx.glance.widget.modifier.fillMaxSize()
                .padding(16.dp)
                .background(Color(red = 250, green = 250, blue = 249))
        ) {
            Row {
                Text(text = "Неделя и серия", fontSize = 16.sp)
                Spacer(modifier = androidx.glance.widget.modifier.weight(1f))
                Text(text = "Лучшая серия: $bestStreak дн", fontSize = 14.sp)
            }
            Spacer(modifier = androidx.glance.widget.modifier.height(16.dp))
            Row {
                val names = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                val cal = Calendar.getInstance(); cal.timeInMillis = today
                val startDow = cal.get(Calendar.DAY_OF_WEEK)
                val mondayIndex = ((startDow + 5) % 7)
                repeat(7) { i ->
                    val dayIndex = (mondayIndex + i) % 7
                    Box(
                        modifier = androidx.glance.widget.modifier.size(30.dp)
                            .background(Color(red = 230, green = 230, blue = 228))
                    ) {
                        Text(text = names[dayIndex], fontSize = 10.sp)
                    }
                    if (i < 6) Spacer(modifier = androidx.glance.widget.modifier.width(6.dp))
                }
            }
            Spacer(modifier = androidx.glance.widget.modifier.height(16.dp))
            Row {
                Text(text = "Ближайшее напоминание:", fontSize = 12.sp)
                Spacer(modifier = androidx.glance.widget.modifier.width(8.dp))
                Text(
                    text = nextReminderMillis?.let {
                        val c = Calendar.getInstance(); c.timeInMillis = it
                        SimpleDateFormat("HH:mm", Locale.getDefault()).format(c.time)
                    } ?: "—",
                    fontSize = 14.sp
                )
                Spacer(modifier = androidx.glance.widget.modifier.weight(1f))
                Text(text = "$reminderCount напоминаний", fontSize = 12.sp)
            }
            Spacer(modifier = androidx.glance.widget.modifier.height(20.dp))
            Button(
                onClick = actionCallback { context, widgetId, params ->
                    context.startActivity(
                        android.content.Intent(context, Class.forName("com.habittracker.app.ui.MainActivity")).apply {
                            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    )
                }
            ) {
                Text(text = "Открыть приложение")
            }
        }
    }
}
