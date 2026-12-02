package com.habittracker.app.widget

import androidx.glance.appwidget.GlanceAppWidgetReceiver

class LargeWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: androidx.glance.appwidget.GlanceAppWidget = LargeWidget()
}
