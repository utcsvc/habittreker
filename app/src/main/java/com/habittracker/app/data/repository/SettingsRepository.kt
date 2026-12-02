package com.habittracker.app.data.repository

import android.content.Context
import com.habittracker.app.data.datastore.SettingsDataStore
import com.habittracker.app.domain.model.Settings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    suspend fun getSettings(): Settings
    suspend fun saveSettings(settings: Settings)
    fun observeSettings(context: Context): Flow<Settings>
}

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {
    override suspend fun getSettings(): Settings = SettingsDataStore.readSettings(context)

    override suspend fun saveSettings(settings: Settings) =
        SettingsDataStore.saveSettings(context, settings)

    override fun observeSettings(context: Context): Flow<Settings> =
        SettingsDataStore.observeSettings(context)
}
