package com.habittracker.app.widget

import androidx.compose.ui.graphics.Color
import androidx.glance.color.ColorProvider

object WidgetColors {
    val background = ColorProvider(day = Color(0xFFFAFAF9), night = Color(0xFF1C1C1C))
    val surface = ColorProvider(day = Color(0xFFF0EFEE), night = Color(0xFF2C2C2C))
    val text = ColorProvider(day = Color(0xFF1C1917), night = Color(0xFFE7E5E4))
    val secondary = ColorProvider(day = Color(0xFF6B6B6B), night = Color(0xFFA8A29E))
    val primary = ColorProvider(day = Color(0xFF6366F1), night = Color(0xFF8AB4FF))
    val onPrimary = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF1C1917))
    val success = ColorProvider(day = Color(0xFF10B981), night = Color(0xFF34D399))
}
