package com.habittracker.app.ui.theme

import android.app.Application
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

/**
 * Основная тема приложения.
 * - themeMode: светлая / тёмная / по системе (хранится в DataStore)
 * - dynamicColor: Material You динамические цвета из обоев (Android 12+)
 */
@Composable
fun HabitTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (context.applicationContext is Application && !LocalView.current.isInEditMode) {
            dynamicColorScheme(context = context, isDark = darkTheme)
        } else if (darkTheme) DarkHabitColorScheme else LightHabitColorScheme
    } else {
        if (darkTheme) DarkHabitColorScheme else LightHabitColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

/** Предупреждение: вызывайте только из compose-экрана. В превью используется статическая схема. */
@ReadOnlyComposable
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightHabitColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
