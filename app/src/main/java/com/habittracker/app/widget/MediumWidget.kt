package com.habittracker.app.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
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
import com.habittracker.app.data.datastore.SettingsDataStore
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class MediumWidget : GlanceAppWidget() {

    private data class HabitRow(val id: Long, val name: String, val color: String, val done: Boolean)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val rows = withContext(Dispatchers.IO) { loadRows(context) }
        val today = startOfToday()

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetColors.background)
                    .cornerRadius(20.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = context.getString(R.string.widget_habits_today),
                        style = TextStyle(
                            color = WidgetColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = "${rows.size}",
                        style = TextStyle(color = WidgetColors.secondary, fontSize = 13.sp)
                    )
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                if (rows.isEmpty()) {
                    Text(
                        text = context.getString(R.string.widget_no_habits),
                        style = TextStyle(color = WidgetColors.secondary, fontSize = 13.sp)
                    )
                } else {
                    rows.take(4).forEach { row ->
                        Row(
                            modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = GlanceModifier
                                    .size(10.dp)
                                    .cornerRadius(5.dp)
                                    .background(WidgetColors.primary)
                            ) {}
                            Spacer(modifier = GlanceModifier.width(8.dp))
                            Text(
                                text = row.name,
                                style = TextStyle(color = WidgetColors.text, fontSize = 13.sp),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.defaultWeight())
                            Button(
                                text = if (row.done) "✓" else "○",
                                onClick = actionRunCallback<ToggleHabitAction>(
                                    actionParametersOf(
                                        ToggleHabitAction.habitIdKey to row.id,
                                        ToggleHabitAction.dateKey to today
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun loadRows(context: Context): List<HabitRow> {
        val db = AppDatabase.getDatabase(context)
        val today = startOfToday()
        val dayIndex = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
        val pendingOnly = SettingsDataStore.readSettings(context).widgetPendingOnly

        return db.habitDao().getActiveHabits()
            .filter { habit ->
                when (habit.scheduleType) {
                    ScheduleType.DAILY.name -> true
                    ScheduleType.WEEKLY.name -> (habit.daysMask shr dayIndex) and 1 == 1
                    ScheduleType.N_TIMES.name -> true
                    else -> true
                }
            }
            .map { habit ->
                HabitRow(
                    id = habit.id,
                    name = habit.name,
                    color = habit.color,
                    done = db.completionDao().getByHabitAndDate(habit.id, today)?.completed == true
                )
            }
            .filter { !pendingOnly || !it.done }
            .take(4)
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
