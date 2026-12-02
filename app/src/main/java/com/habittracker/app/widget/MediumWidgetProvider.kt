package com.habittracker.app.widget

import androidx.glance.appwidget.GlanceAppWidgetReceiver

class MediumWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: androidx.glance.appwidget.GlanceAppWidget = MediumWidget()
}
