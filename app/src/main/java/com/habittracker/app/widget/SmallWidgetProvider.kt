package com.habittracker.app.widget

import androidx.glance.appwidget.GlanceAppWidgetReceiver

class SmallWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: androidx.glance.appwidget.GlanceAppWidget = SmallWidget()
}
