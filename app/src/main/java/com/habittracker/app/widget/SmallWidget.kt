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

class SmallWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: Int) = @Composable {
        val today = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        val db = AppDatabase.getDatabase(context)
        val stats = runBlocking(Dispatchers.IO) {
            val habits = db.habitDao().getActiveHabits()
            var due = 0
            var done = 0
            for (h in habits) {
                due++
                if (db.completionDao().getByHabitAndDate(h.id, today) != null) done++
            }
            Pair(done, due)
        }
        val (done, total) = stats
        val percent = if (total == 0) 0f else done / total.toFloat()

        Column(
            modifier = androidx.glance.widget.modifier.fillMaxSize()
                .padding(16.dp)
                .background(Color(red = 250, green = 250, blue = 249))
        ) {
            Row {
                Text(text = "Сегодня", fontSize = 14.sp)
                Spacer(modifier = androidx.glance.widget.modifier.weight(1f))
                Text(text = "$done из $total", fontSize = 16.sp)
            }
            Spacer(modifier = androidx.glance.widget.modifier.height(12.dp))
            Row {
                Box(
                    modifier = androidx.glance.widget.modifier.size(56.dp)
                        .background(Color(red = 99, green = 102, blue = 241))
                ) {
                    Text(text = "${(percent * 100).roundToInt()}%", fontSize = 20.sp)
                }
                Spacer(modifier = androidx.glance.widget.modifier.width(12.dp))
                Column {
                    Text(text = "Прогресс дня", fontSize = 12.sp)
                    Text(text = if (total == 0) "Привычек нет" else "к цели", fontSize = 12.sp)
                }
                Spacer(modifier = androidx.glance.widget.modifier.weight(1f))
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
}
