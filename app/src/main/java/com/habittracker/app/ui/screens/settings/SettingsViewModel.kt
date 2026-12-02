package com.habittracker.app.ui.screens.settings

import androidx.hilt.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.repository.SettingsRepository
import com.habittracker.app.domain.model.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val context: android.content.Context
) : ViewModel() {

    private val _settings = MutableStateFlow(Settings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            _settings.value = repository.getSettings(context)
        }
    }

    fun save(settings: Settings) {
        viewModelScope.launch {
            repository.saveSettings(context, settings)
            _settings.value = settings
        }
    }

    fun toggleTheme(mode: Int) {
        _settings.update { it.copy(themeMode = mode) }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        _settings.update { it.copy(dynamicColor = enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        _settings.update { it.copy(soundEnabled = enabled) }
    }

    fun toggleVibration(enabled: Boolean) {
        _settings.update { it.copy(vibrationEnabled = enabled) }
    }

    fun setDayStart(hour: Int, minute: Int) {
        _settings.update { it.copy(dayStartHour = hour, dayStartMinute = minute) }
    }
}
