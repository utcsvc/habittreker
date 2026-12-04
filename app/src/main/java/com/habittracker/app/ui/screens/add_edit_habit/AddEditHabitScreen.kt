package com.habittracker.app.ui.screens.add_edit_habit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habittracker.app.R
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.ui.components.HabitIcons
import com.habittracker.app.ui.components.TimePickerDialog
import com.habittracker.app.ui.components.parseColorOr
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddEditHabitScreen(
    navController: androidx.navigation.NavHostController,
    habitId: Long?,
    onBack: () -> Unit,
    viewModel: AddEditHabitViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    var timePickerVisible by remember { mutableStateOf(false) }

    val name by viewModel.name.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()
    val iconCode by viewModel.iconCode.collectAsStateWithLifecycle()
    val color by viewModel.color.collectAsStateWithLifecycle()
    val scheduleType by viewModel.scheduleType.collectAsStateWithLifecycle()
    val daysMask by viewModel.daysMask.collectAsStateWithLifecycle()
    val timesPerWeek by viewModel.timesPerWeek.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()

    LaunchedEffect(saved) {
        if (saved) onBack()
    }

    val title = stringResource(
        if (habitId == null) R.string.add_habit_title else R.string.edit_habit_title
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TextField(
                value = name,
                onValueChange = { viewModel.name.value = it },
                label = { Text(text = stringResource(R.string.habit_name_label_full)) },
                placeholder = { Text(text = stringResource(R.string.habit_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            TextField(
                value = description,
                onValueChange = { viewModel.description.value = it },
                label = { Text(text = stringResource(R.string.habit_description_label_full)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = stringResource(R.string.habit_icon_label), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            IconSelector(selected = iconCode, onSelect = { viewModel.iconCode.value = it })
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = stringResource(R.string.habit_color_label), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            ColorSelector(selected = color, onSelect = { viewModel.color.value = it })
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = stringResource(R.string.habit_schedule_label), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScheduleType.values().forEach { type ->
                    FilterChip(
                        selected = scheduleType == type,
                        onClick = { viewModel.scheduleType.value = type },
                        label = {
                            Text(
                                text = stringResource(
                                    when (type) {
                                        ScheduleType.DAILY -> R.string.habit_every_day
                                        ScheduleType.WEEKLY -> R.string.schedule_weekdays
                                        ScheduleType.N_TIMES -> R.string.schedule_n_times_short
                                    }
                                )
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (scheduleType == ScheduleType.WEEKLY) {
                WeekDaysSelector(
                    mask = daysMask,
                    onToggle = { index, selected -> viewModel.setDaySelected(index, selected) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (scheduleType == ScheduleType.N_TIMES) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = stringResource(R.string.habit_times_per_week_label), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = timesPerWeek.toString(),
                        onValueChange = { raw ->
                            viewModel.timesPerWeek.value = (raw.filter { it.isDigit() }.take(1).toIntOrNull() ?: 1)
                                .coerceIn(1, 7)
                        },
                        singleLine = true,
                        placeholder = { Text(text = stringResource(R.string.habit_times_per_week_hint)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(80.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(text = stringResource(R.string.habit_reminders_label), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            reminders.forEachIndexed { index, reminder ->
                TimeRow(
                    hour = reminder.hour,
                    minute = reminder.minute,
                    onDelete = { viewModel.removeReminder(index) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { timePickerVisible = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(text = stringResource(R.string.habit_add_reminder))
            }
            Spacer(modifier = Modifier.height(24.dp))

            ui.error?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = { viewModel.save { } },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(
                        if (habitId == null) R.string.create_habit else R.string.habit_save
                    )
                )
            }
        }
    }

    TimePickerDialog(
        visible = timePickerVisible,
        onDismissRequest = { timePickerVisible = false },
        initialHour = reminders.firstOrNull()?.hour ?: 9,
        initialMinute = reminders.firstOrNull()?.minute ?: 0,
        onTimeSet = { hour, minute ->
            viewModel.addReminder(hour, minute)
            timePickerVisible = false
        }
    )
}

@Composable
fun IconSelector(selected: String, onSelect: (String) -> Unit) {
    val codes = listOf(
        "water", "shower", "tooth", "exercise", "reading", "sleep", "medicine",
        "breakfast", "walk", "work", "sport", "coffee", "vitamins", "prayer",
        "journal", "planning", "cleaning", "skincare", "stretching", "running"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        codes.forEach { code ->
            val isSelected = selected == code
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    )
                    .clickable { onSelect(code) },
                contentAlignment = Alignment.Center
            ) {
                Text(text = HabitIcons.symbol(code), style = TextStyle(fontSize = 20.sp))
            }
        }
    }
}

@Composable
fun ColorSelector(selected: String, onSelect: (String) -> Unit) {
    val colors = listOf("#6366F1", "#0EA5E9", "#A855F7", "#10B981", "#F59E0B", "#EF4444", "#84CC16", "#EC4899")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        colors.forEach { hex ->
            val c = parseColorOr(hex, Color(0xFF6366F1))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(c, shape = CircleShape)
                    .border(
                        width = if (selected == hex) 2.dp else 0.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (selected == hex) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun WeekDaysSelector(mask: Int, onToggle: (Int, Boolean) -> Unit) {
    val names = listOf(
        stringResource(R.string.monday),
        stringResource(R.string.tuesday),
        stringResource(R.string.wednesday),
        stringResource(R.string.thursday),
        stringResource(R.string.friday),
        stringResource(R.string.saturday),
        stringResource(R.string.sunday)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        names.forEachIndexed { index, dayName ->
            val selected = (mask shr index) and 1 == 1
            FilterChip(
                selected = selected,
                onClick = { onToggle(index, !selected) },
                label = { Text(text = dayName) }
            )
        }
    }
}

@Composable
fun TimeRow(hour: Int, minute: Int, onDelete: () -> Unit) {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }.time
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = time, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = onDelete) {
            Text(text = stringResource(R.string.delete))
        }
    }
}
