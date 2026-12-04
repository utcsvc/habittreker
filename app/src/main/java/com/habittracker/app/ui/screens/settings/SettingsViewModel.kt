package com.habittracker.app.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.SettingsRepository
import com.habittracker.app.domain.model.Settings
import com.habittracker.app.ui.notifications.NotificationHelper
import com.habittracker.app.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _settings = MutableStateFlow(Settings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            _settings.value = repository.getSettings()
        }
    }

    private fun persist(transform: (Settings) -> Settings) {
        _settings.update(transform)
        viewModelScope.launch {
            repository.saveSettings(_settings.value)
            WidgetUpdater.refresh(context)
        }
    }

    fun toggleTheme(mode: Int) = persist { it.copy(themeMode = mode) }

    fun toggleDynamicColor(enabled: Boolean) = persist { it.copy(dynamicColor = enabled) }

    fun toggleSound(enabled: Boolean) {
        persist { it.copy(soundEnabled = enabled) }
        NotificationHelper.applyChannelSettings(context, enabled, _settings.value.vibrationEnabled)
    }

    fun toggleVibration(enabled: Boolean) {
        persist { it.copy(vibrationEnabled = enabled) }
        NotificationHelper.applyChannelSettings(context, _settings.value.soundEnabled, enabled)
    }

    fun setDayStart(hour: Int, minute: Int) =
        persist { it.copy(dayStartHour = hour, dayStartMinute = minute) }

    fun toggleWidgetPendingOnly(enabled: Boolean) =
        persist { it.copy(widgetPendingOnly = enabled) }
}
