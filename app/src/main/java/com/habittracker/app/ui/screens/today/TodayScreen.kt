package com.habittracker.app.ui.screens.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextStyle
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.domain.model.ScheduleType
import com.habittracker.app.ui.components.BrandButton
import com.habittracker.app.ui.components.HabitCard
import com.habittracker.app.ui.components.HabitChip
import com.habittracker.app.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun TodayScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: TodayViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.load()
    }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5 until 12 -> "Доброе утро"
        in 12 until 18 -> "Добрый день"
        else -> "Добрый вечер"
    }

    val doneCount = viewModel.habits.count { viewModel.isCompleted(it.id) }
    val total = viewModel.habits.size
    val progress = if (total == 0) 0f else doneCount / total.toFloat()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = greeting, style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddEditHabit().route) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "+",
                    style = TextStyle(fontSize = 28.sp, fontWeight = androidx.compose.ui.unit.FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Что планируете сделать прямо сейчас?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Кольцо прогресса дня
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                DonutProgress(progress = progress, size = 72.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "$doneCount из $total",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "выполнено сегодня",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (viewModel.habits.isNotEmpty()) {
                Text(
                    text = "Сегодня",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (viewModel.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (viewModel.habits.isEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Привычек на сегодня нет",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = viewModel.habits,
                        key = { it.id }
                    ) { habit ->
                        HabitRowToday(
                            habit = habit,
                            date = todayStartMillis(),
                            completed = viewModel.isCompleted(habit.id),
                            onToggle = { viewModel.toggle(habit, todayStartMillis()) },
                            onClick = { navController.navigate("habit_detail/${habit.id}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitRowToday(
    habit: Habit,
    date: Long,
    completed: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val color = try {
        Color.parseColor(habit.color)
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }
    HabitCard(
        title = habit.name,
        subtitle = if (habit.description.isNullOrBlank()) null else habit.description,
        iconCode = "drop",
        iconColor = habit.color,
        trailing = {
            Checkbox(
                checked = completed,
                onChecked = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    )
}

@Composable
fun DonutProgress(progress: Float, size: Dp) {
    val strokeWidth = 8.dp
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        CanvasDonut(progress = progress, size = size, strokeWidth = strokeWidth)
        Text(
            text = "${(progress * 100).roundToInt()}%",
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = androidx.compose.ui.unit.FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun CanvasDonut(
    progress: Float,
    size: Dp,
    strokeWidth: Dp
) {
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(size),
        onDraw = {
            val center = size.center
            val radius = (size.minDimension / 2 - strokeWidth.toPx() / 2)
            val trackColor = MaterialTheme.colorScheme.outline
            val progressColor = MaterialTheme.colorScheme.primary

            drawArc(
                color = trackColor,
                startAngle = 270f,
                sweepAngle = 360f,
                center = center,
                radius = radius,
                style = androidx.compose.ui.draw.Stroke(width = strokeWidth.toPx()),
                useCenter = false
            )
            drawArc(
                color = progressColor,
                startAngle = 270f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                center = center,
                radius = radius,
                style = androidx.compose.ui.draw.Stroke(width = strokeWidth.toPx()),
                useCenter = false
            )
        }
    )
}

private fun todayStartMillis(): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
