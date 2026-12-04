package com.habittracker.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.habittracker.app.data.local.database.AppDatabase
import com.habittracker.app.data.local.database.entity.HabitCompletionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class ToggleHabitAction : ActionCallback {

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val habitId = parameters[habitIdKey] ?: return
        val date = parameters[dateKey] ?: todayStartMillis()
        val db = AppDatabase.getDatabase(context)
        withContext(Dispatchers.IO) {
            val existing = db.completionDao().getByHabitAndDate(habitId, date)
            if (existing != null) {
                db.completionDao().delete(habitId, date)
            } else {
                db.completionDao().upsert(
                    HabitCompletionEntity(habitId = habitId, date = date, completed = true)
                )
            }
        }
        WidgetUpdater.refresh(context)
    }

    companion object {
        val habitIdKey = ActionParameters.Key<Long>("habitId")
        val dateKey = ActionParameters.Key<Long>("date")

        fun todayStartMillis(): Long {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }
    }
}
