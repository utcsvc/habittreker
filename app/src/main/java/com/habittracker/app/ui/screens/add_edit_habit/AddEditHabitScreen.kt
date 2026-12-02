package com.habittracker.app.ui.screens.add_edit_habit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonGroup
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.lifecycle.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.domain.model.ReminderTime
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.ui.components.HabitChip
import com.habittracker.app.ui.components.TimePickerDialog
import com.habittracker.app.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddEditHabitScreen(
    navController: androidx.navigation.compose.NavHostController,
    habitId: Long?,
    onBack: () -> Unit,
    viewModel: AddEditHabitViewModel = hiltViewModel()
) {
    var timePickerVisible by remember { mutableStateOf(false) }
    var pickerHour by remember { mutableStateOf(9) }
    var pickerMinute by remember { mutableStateOf(0) }
    var errorDialog by remember { mutableStateOf(false) }

    val saved by viewModel.saved.collectAsStateWithLifecycle()
    LaunchedEffect(saved) {
        if (saved) {
            navController.popBackStack()
        }
    }

    val title = if (habitId == null) "Новая привычка" else "Редактирование"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .wrapContentHeight()
        ) {
            TextField(
                value = viewModel.name.value,
                onValueChange = { viewModel.name.value = it },
                label = { Text(text = "Название привычки") },
                placeholder = { Text(text = "Например: Утренняя зарядка") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            TextField(
                value = viewModel.description.value,
                onValueChange = { viewModel.description.value = it },
                label = { Text(text = "Описание (необязательно)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Иконка", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            IconSelector(
                selected = viewModel.iconCode.value,
                onSelect = { viewModel.iconCode.value = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Цвет", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            ColorSelector(
                selected = viewModel.color.value,
                onSelect = { viewModel.color.value = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Расписание", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            SegmentedButtonGroup(
                selected = viewModel.scheduleType.value,
                onSelectedChange = { viewModel.scheduleType.value = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    value = ScheduleType.DAILY,
                    icon = { Text(text = "Ежедневно") }
                )
                SegmentedButton(
                    value = ScheduleType.WEEKLY,
                    icon = { Text(text = "Дни недели") }
                )
                SegmentedButton(
                    value = ScheduleType.N_TIMES,
                    icon = { Text(text = "N раз/нед.") }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (viewModel.scheduleType.value == ScheduleType.WEEKLY) {
                WeekDaysSelector(
                    mask = viewModel.daysMask.value,
                    onToggle = { index, selected ->
                        viewModel.setDaySelected(index, selected)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (viewModel.scheduleType.value == ScheduleType.N_TIMES) {
                Row {
                    Text(text = "Раз в неделю:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.timesPerWeek.value.toString(),
                        onValueChange = {
                            viewModel.timesPerWeek.value = it.toIntOrNull() ?: 1
                        },
                        singleLine = true,
                        modifier = Modifier.width(64.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(text = "Напоминания", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = viewModel.reminders.value,
                    key = { it }
                ) { reminder ->
                    TimeRow(
                        hour = reminder.hour,
                        minute = reminder.minute,
                        onDelete = {
                            val index = viewModel.reminders.value.indexOf(reminder)
                            if (index >= 0) viewModel.removeReminder(index)
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { timePickerVisible = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(text = "Добавить время")
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.save(onFinished = {}) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (habitId == null) "Создать привычку" else "Сохранить")
            }

            // Диалог времени
            TimePickerDialog(
                visible = timePickerVisible,
                onDismissRequest = { timePickerVisible = false },
                initialHour = pickerHour,
                initialMinute = pickerMinute,
                onTimeSet = { hour, minute ->
                    pickerHour = hour
                    pickerMinute = minute
                    viewModel.addReminder(hour, minute)
                    timePickerVisible = false
                }
            )

            // Ошибка валидации
            viewModel.ui.value.error?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun IconSelector(selected: String, onSelect: (String) -> Unit) {
    val codes = listOf(
        "water", "shower", "tooth", "exercise", "reading", "sleep", "medicine",
        "breakfast", "walk", "work", "sport", "coffee", "vitamins", "prayer",
        "journal", "planning", "cleaning", "skincare", "stretching", "running"
    )
    LazyColumn(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(60.dp)
    ) {
        items(items = codes, key = { it }) { code ->
            val isSelected = selected == code
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = androidx.compose.material3.MaterialTheme.shapes.medium
                    )
                    .clickable { onSelect(code) },
                contentAlignment = Alignment.Center
            ) {
                com.habittracker.app.ui.components.HabitIcons.symbol(code)
                    .let { text ->
                        androidx.compose.material3.Text(
                            text = text,
                            style = androidx.compose.material3.TextStyle(fontSize = 20.sp)
                        )
                    }
            }
        }
    }
}

@Composable
fun ColorSelector(selected: String, onSelect: (String) -> Unit) {
    val colors = listOf("#6366F1", "#0EA5E9", "#A855F7", "#10B981", "#F59E0B", "#EF4444", "#84CC16", "#EC4899")
    LazyColumn(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(56.dp)
    ) {
        items(items = colors, key = { it }) { hex ->
            val c = try { Color.parseColor(hex) } catch (e: Exception) { Color(0xFF6366F1) }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(c, shape = androidx.compose.material3.MaterialTheme.shapes.circle)
                    .border(if (selected == hex) 2.dp else 0.dp, MaterialTheme.colorScheme.onSurface, shape = androidx.compose.material3.MaterialTheme.shapes.circle)
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (selected == hex) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFFFFFFFF)
                    )
                }
            }
        }
    }
}

@Composable
fun WeekDaysSelector(mask: Int, onToggle: (Int, Boolean) -> Unit) {
    val names = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        names.forEachIndexed { index, name ->
            val selected = (mask shr index) and 1 == 1
            androidx.compose.material3.FilterChip(
                selected = selected,
                onCheckedChange = { onToggle(index, it) },
                label = { Text(text = name) }
            )
        }
    }
}

@Composable
fun TimeRow(hour: Int, minute: Int, onDelete: () -> Unit) {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }.time)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = time, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "Ежедневно",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        TextButton(onClick = onDelete) {
            Text(text = "Удалить")
        }
    }
}
