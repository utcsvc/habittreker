package com.habittracker.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.lifecycle.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.ui.components.TimePickerDialog
import com.habittracker.app.ui.navigation.Screen
import java.util.Calendar

@Composable
fun SettingsScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var timePickerVisible by remember { mutableStateOf(false) }
    var pickerHour by remember { mutableStateOf(settings.dayStartHour) }
    var pickerMinute by remember { mutableStateOf(settings.dayStartMinute) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Настройки", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            item {
                Text(
                    text = "Внешний вид",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(text = "Тема", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    ThemeRow(label = "Светлая", value = 0, selected = settings.themeMode == 0) {
                        viewModel.toggleTheme(0)
                    }
                    ThemeRow(label = "Тёмная", value = 1, selected = settings.themeMode == 1) {
                        viewModel.toggleTheme(1)
                    }
                    ThemeRow(label = "По системе", value = 2, selected = settings.themeMode == 2) {
                        viewModel.toggleTheme(2)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(text = "Динамические цвета", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    Switch(
                        checked = settings.dynamicColor,
                        onCheckedChange = { viewModel.toggleDynamicColor(it) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            item {
                Text(
                    text = "Уведомления",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(text = "Звук", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    Switch(checked = settings.soundEnabled, onCheckedChange = { viewModel.toggleSound(it) })
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(text = "Вибрация", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    Switch(checked = settings.vibrationEnabled, onCheckedChange = { viewModel.toggleVibration(it) })
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { timePickerVisible = true },
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(text = "Время начала дня", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "${settings.dayStartHour}:${settings.dayStartMinute.toString().padStart(2, '0')}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            item {
                Text(
                    text = "О приложении",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Text(text = "Трекер привычек v1.0.0", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    TimePickerDialog(
        visible = timePickerVisible,
        onDismissRequest = { timePickerVisible = false },
        initialHour = pickerHour,
        initialMinute = pickerMinute,
        onTimeSet = { hour, minute ->
            pickerHour = hour
            pickerMinute = minute
            viewModel.setDayStart(hour, minute)
            timePickerVisible = false
        }
    )
}

@Composable
private fun ThemeRow(label: String, value: Int, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable { onClick() },
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        androidx.compose.material3.RadioButton(
            selected = selected,
            onCheckedChange = { onClick() }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
