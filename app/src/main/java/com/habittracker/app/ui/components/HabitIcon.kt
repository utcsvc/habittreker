package com.habittracker.app.ui.components

import androidx.compose.foundation.layout.Size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import com.habittracker.app.ui.theme.AppDimens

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
            style = TextStyle(fontSize = (size * 0.65).toInt().sp),
            color = color
        )
    }
}

@Composable
fun HabitChip(
    code: String,
    color: String,
    modifier: Modifier = Modifier
) {
    val c = try { Color.parseColor(color) } catch (e: Exception) { Color(0xFF6366F1) }
    Box(
        modifier = modifier
            .size(32.dp)
            .background(c, shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = HabitIcons.symbol(code),
            style = androidx.compose.material3.TextStyle(fontSize = 18.sp)
        )
    }
}
