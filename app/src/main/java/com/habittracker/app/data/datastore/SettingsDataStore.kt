package com.habittracker.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.edit
import androidx.datastore.preferences.booleanPreferencesKey
import androidx.datastore.preferences.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.habittracker.app.domain.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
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

    fun instance(context: Context): DataStore<androidx.datastore.preferences.core.Preferences> =
        context.dataStore

    suspend fun readSettings(context: Context): Settings {
        val ds = context.dataStore
        val prefs = ds.data.firstOrNull { it.containsKey(THEME_MODE) }
            ?: emptyPreferences()
        return Settings(
            themeMode = prefs.getValueOrDefault(THEME_MODE, 2),
            dynamicColor = prefs.getValueOrDefault(DYNAMIC_COLOR, true),
            dayStartHour = prefs.getValueOrDefault(DAY_START_HOUR, 8),
            dayStartMinute = prefs.getValueOrDefault(DAY_START_MINUTE, 0),
            soundEnabled = prefs.getValueOrDefault(SOUND_ENABLED, true),
            vibrationEnabled = prefs.getValueOrDefault(VIBRATION_ENABLED, true),
            onboardingCompleted = prefs.getValueOrDefault(ONBOARDING_COMPLETED, false)
        )
    }

    suspend fun saveSettings(context: Context, settings: Settings) {
        context.dataStore.edit {
            put(THEME_MODE, settings.themeMode)
            put(DYNAMIC_COLOR, settings.dynamicColor)
            put(DAY_START_HOUR, settings.dayStartHour)
            put(DAY_START_MINUTE, settings.dayStartMinute)
            put(SOUND_ENABLED, settings.soundEnabled)
            put(VIBRATION_ENABLED, settings.vibrationEnabled)
            put(ONBOARDING_COMPLETED, settings.onboardingCompleted)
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
                onboardingCompleted = prefs.getValueOrDefault(ONBOARDING_COMPLETED, false)
            )
        }

    private fun <T> androidx.datastore.preferences.core.Preferences.getValueOrDefault(
        key: androidx.datastore.preferences.Key<T>, default: T
    ): T = if (containsKey(key)) getValue(key) else default
}
