package com.habittracker.app.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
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
import kotlin.math.roundToInt

class SmallWidget : GlanceAppWidget() {

    private data class Progress(val done: Int, val total: Int) {
        val fraction: Float
            get() = if (total == 0) 0f else done.toFloat() / total
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val progress = withContext(Dispatchers.IO) { loadProgress(context) }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetColors.background)
                    .cornerRadius(20.dp)
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        text = context.getString(R.string.nav_today),
                        style = TextStyle(
                            color = WidgetColors.secondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = context.getString(
                            R.string.widget_done_of,
                            progress.done,
                            progress.total
                        ),
                        style = TextStyle(color = WidgetColors.secondary, fontSize = 13.sp)
                    )
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                Text(
                    text = "${(progress.fraction * 100f).roundToInt()}%",
                    style = TextStyle(
                        color = WidgetColors.primary,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = context.getString(R.string.widget_completed_today),
                    style = TextStyle(color = WidgetColors.secondary, fontSize = 12.sp)
                )

                Spacer(modifier = GlanceModifier.height(10.dp))

                LinearProgressIndicator(
                    progress = progress.fraction.coerceIn(0f, 1f),
                    modifier = GlanceModifier.fillMaxWidth().height(8.dp),
                    color = WidgetColors.primary,
                    backgroundColor = WidgetColors.surface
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

    private suspend fun loadProgress(context: Context): Progress {
        val db = AppDatabase.getDatabase(context)
        val today = startOfToday()
        val dayIndex = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7

        val habits = db.habitDao().getActiveHabits().filter { habit ->
            when (habit.scheduleType) {
                ScheduleType.DAILY.name -> true
                ScheduleType.WEEKLY.name -> (habit.daysMask shr dayIndex) and 1 == 1
                ScheduleType.N_TIMES.name -> true
                else -> true
            }
        }

        var done = 0
        habits.forEach { habit ->
            if (db.completionDao().getByHabitAndDate(habit.id, today)?.completed == true) done++
        }
        return Progress(done = done, total = habits.size)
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
