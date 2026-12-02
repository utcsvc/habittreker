package com.habittracker.app.widget

import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

object WidgetUpdater {
    fun refresh(context: Context) {
        runBlocking(Dispatchers.IO) {
            val manager = GlanceAppWidgetManager.getInstance(context)
            val providers = listOf(
                ComponentName(context, SmallWidgetProvider::class.java),
                ComponentName(context, MediumWidgetProvider::class.java),
                ComponentName(context, LargeWidgetProvider::class.java)
            )
            for (provider in providers) {
                val ids = manager.getAppWidgetIds(provider)
                if (ids.isNotEmpty()) {
                    manager.updateAppwidgetIds(provider, ids)
                }
            }
        }
    }
}
