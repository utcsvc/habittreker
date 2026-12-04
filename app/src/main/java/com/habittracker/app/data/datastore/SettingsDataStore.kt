package com.habittracker.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.habittracker.app.domain.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

object SettingsDataStore {
    private val Context.dataStore by preferencesDataStore(name = "habit_tracker_settings")

    val THEME_MODE = intPreferencesKey("theme_mode")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val DAY_START_HOUR = intPreferencesKey("day_start_hour")
    val DAY_START_MINUTE = intPreferencesKey("day_start_minute")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val WIDGET_PENDING_ONLY = booleanPreferencesKey("widget_pending_only")

    fun instance(context: Context): DataStore<Preferences> = context.dataStore

    suspend fun readSettings(context: Context): Settings {
        val prefs = context.dataStore.data.first()
        return Settings(
            themeMode = prefs.getValueOrDefault(THEME_MODE, 2),
            dynamicColor = prefs.getValueOrDefault(DYNAMIC_COLOR, true),
            dayStartHour = prefs.getValueOrDefault(DAY_START_HOUR, 8),
            dayStartMinute = prefs.getValueOrDefault(DAY_START_MINUTE, 0),
            soundEnabled = prefs.getValueOrDefault(SOUND_ENABLED, true),
            vibrationEnabled = prefs.getValueOrDefault(VIBRATION_ENABLED, true),
            onboardingCompleted = prefs.getValueOrDefault(ONBOARDING_COMPLETED, false),
            widgetPendingOnly = prefs.getValueOrDefault(WIDGET_PENDING_ONLY, false)
        )
    }

    suspend fun saveSettings(context: Context, settings: Settings) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE] = settings.themeMode
            prefs[DYNAMIC_COLOR] = settings.dynamicColor
            prefs[DAY_START_HOUR] = settings.dayStartHour
            prefs[DAY_START_MINUTE] = settings.dayStartMinute
            prefs[SOUND_ENABLED] = settings.soundEnabled
            prefs[VIBRATION_ENABLED] = settings.vibrationEnabled
            prefs[ONBOARDING_COMPLETED] = settings.onboardingCompleted
            prefs[WIDGET_PENDING_ONLY] = settings.widgetPendingOnly
        }
    }

    fun observeSettings(context: Context): Flow<Settings> =
        context.dataStore.data.map { prefs ->
            Settings(
                themeMode = prefs.getValueOrDefault(THEME_MODE, 2),
                dynamicColor = prefs.getValueOrDefault(DYNAMIC_COLOR, true),
                dayStartHour = prefs.getValueOrDefault(DAY_START_HOUR, 8),
                dayStartMinute = prefs.getValueOrDefault(DAY_START_MINUTE, 0),
                soundEnabled = prefs.getValueOrDefault(SOUND_ENABLED, true),
                vibrationEnabled = prefs.getValueOrDefault(VIBRATION_ENABLED, true),
                onboardingCompleted = prefs.getValueOrDefault(ONBOARDING_COMPLETED, false),
                widgetPendingOnly = prefs.getValueOrDefault(WIDGET_PENDING_ONLY, false)
            )
        }

    private fun <T> Preferences.getValueOrDefault(key: Preferences.Key<T>, default: T): T =
        get(key) ?: default
}
