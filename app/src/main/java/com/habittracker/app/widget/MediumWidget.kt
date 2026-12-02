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
import com.habittracker.app.ui.notifications.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import androidx.glance.widget.Color

class MediumWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: Int) = @Composable {
        val today = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        val db = AppDatabase.getDatabase(context)
        val habits = runBlocking(Dispatchers.IO) { db.habitDao().getActiveHabits() }

        Column(
            modifier = androidx.glance.widget.modifier.fillMaxSize()
                .padding(16.dp)
                .background(Color(red = 250, green = 250, blue = 249))
        ) {
            Row {
                Text(text = "Привычки на сегодня", fontSize = 16.sp)
                Spacer(modifier = androidx.glance.widget.modifier.weight(1f))
                Text(text = "${habits.size}", fontSize = 14.sp)
            }
            Spacer(modifier = androidx.glance.widget.modifier.height(12.dp))
            habits.take(5).forEach { habit ->
                val done = runBlocking(Dispatchers.IO) {
                    db.completionDao().getByHabitAndDate(habit.id, today) != null
                }
                Row(
                    modifier = androidx.glance.widget.modifier.fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Box(
                        modifier = androidx.glance.widget.modifier.size(34.dp)
                            .background(Color(red = 99, green = 102, blue = 241))
                    ) {
                        Text(text = "•", fontSize = 16.sp)
                    }
                    Spacer(modifier = androidx.glance.widget.modifier.width(10.dp))
                    Text(text = habit.name, fontSize = 14.sp)
                    Spacer(modifier = androidx.glance.widget.modifier.weight(1f))
                    Button(
                        onClick = actionCallback { context, widgetId, params ->
                            val intent = android.content.Intent(context, Class.forName("com.habittracker.app.ui.notifications.NotificationReceiver")).apply {
                                action = NotificationHelper.ACTION_WIDGET_TOGGLE
                                putExtra(NotificationHelper.EXTRA_HABIT_ID, habit.id)
                                putExtra(NotificationHelper.EXTRA_DATE, today)
                            }
                            context.sendBroadcast(intent)
                            com.habittracker.app.widget.WidgetUpdater.refresh(context)
                        }
                    ) {
                        Text(text = if (done) "✓" else "○", fontSize = 16.sp)
                    }
                }
            }
            if (habits.isEmpty()) {
                Text(text = "Нет привычек на сегодня", fontSize = 14.sp)
            }
            Spacer(modifier = androidx.glance.widget.modifier.height(12.dp))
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
