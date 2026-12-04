package com.habittracker.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager

object WidgetUpdater {

    suspend fun refresh(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        val widgets = listOf(
            SmallWidget(),
            MediumWidget(),
            LargeWidget()
        )
        for (widget in widgets) {
            val ids = manager.getGlanceIds(widget::class.java)
            for (id in ids) {
                widget.update(context, id)
            }
        }
    }
}
