package com.habittracker.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

// Цветовая палитра приложения (премиальный минимализм, Material You).
// Шрифт: рекомендуем Google Fonts «Inter» (Regular/Medium/SemiBold/Bold).
// В коде используется системный шрифт, чтобы проект собирался без внешних ассетов.
// Подключение Inter: скачайте интер-шрифты в res/font и замените FontFamily.Default
// на FontFamily(Font(R.font.inter_regular), Font(R.font.inter_bold, weight = FontWeight.Bold)).

val LightHabitColorScheme = lightColorScheme(
    primary = Color(0xFF6366F1),
    primaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF0EA5E9),
    tertiary = Color(0xFFA855F7),
    background = Color(0xFFFAFAF9),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF5F5F4),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1C1917),
    onSurface = Color(0xFF1C1917),
    onSurfaceVariant = Color(0xFF44403C),
    outline = Color(0xFFE7E5E4),
    surfaceDim = Color(0xFFE7E5E4),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F5F4),
    surfaceContainer = Color(0xFFEFEFEF),
    surfaceContainerHigh = Color(0xFFE7E5E4),
    surfaceContainerHighest = Color(0xFFDDDDDD),
    inverseSurface = Color(0xFF1C1917),
    inverseOnSurface = Color(0xFFFAFAF9),
    inversePrimary = Color(0xFF8AB4FF),
    scrim = Color(0xFF000000)
)

val DarkHabitColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    primaryContainer = Color(0xFF4F46E5),
    secondary = Color(0xFF38BDF8),
    tertiary = Color(0xFFC084FC),
    background = Color(0xFF121212),
    surface = Color(0xFF1C1C1C),
    surfaceVariant = Color(0xFF272727),
    onPrimary = Color(0xFF1C1917),
    onSecondary = Color(0xFF1C1917),
    onTertiary = Color(0xFF1C1917),
    onBackground = Color(0xFFE7E5E4),
    onSurface = Color(0xFFE7E5E4),
    onSurfaceVariant = Color(0xFFA8A29E),
    outline = Color(0xFF3A3A3A),
    surfaceDim = Color(0xFF121212),
    surfaceBright = Color(0xFF1C1C1C),
    surfaceContainerLowest = Color(0xFF1C1C1C),
    surfaceContainerLow = Color(0xFF272727),
    surfaceContainer = Color(0xFF323232),
    surfaceContainerHigh = Color(0xFF3A3A3A),
    surfaceContainerHighest = Color(0xFF444444),
    inverseSurface = Color(0xFFE7E5E4),
    inverseOnSurface = Color(0xFF121212),
    inversePrimary = Color(0xFF6366F1),
    scrim = Color(0xFF000000)
)

object AppDimens {
    val cardRadius = 24.dp
    val widgetRadius = 28.dp
    private constructor()
}
