package com.habittracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object HabitIcons {
    private val map = mapOf(
        "water" to "💧",
        "shower" to "🚿",
        "tooth" to "🦷",
        "exercise" to "🏋️",
        "reading" to "📖",
        "sleep" to "🌙",
        "medicine" to "💊",
        "breakfast" to "🍳",
        "walk" to "🚶",
        "work" to "💼",
        "sport" to "⚽",
        "coffee" to "☕",
        "vitamins" to "💊",
        "prayer" to "🙏",
        "journal" to "📝",
        "planning" to "📅",
        "cleaning" to "🧹",
        "skincare" to "🧴",
        "stretching" to "🤸",
        "running" to "🏃"
    )

    fun symbol(code: String): String = map[code] ?: "✨"
}

@Composable
fun HabitIcon(
    code: String,
    color: Color = Color.Unspecified,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val symbol = HabitIcons.symbol(code)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            style = TextStyle(fontSize = (size.value * 0.65f).sp),
            color = if (color == Color.Unspecified) LocalContentColor.current else color
        )
    }
}

@Composable
fun HabitChip(
    code: String,
    color: String,
    modifier: Modifier = Modifier
) {
    val c = parseColorOr(color, Color(0xFF6366F1))
    Box(
        modifier = modifier
            .size(32.dp)
            .background(c, shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = HabitIcons.symbol(code),
            style = TextStyle(fontSize = 18.sp)
        )
    }
}

fun parseColorOr(value: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(value))
} catch (e: Exception) {
    fallback
}
