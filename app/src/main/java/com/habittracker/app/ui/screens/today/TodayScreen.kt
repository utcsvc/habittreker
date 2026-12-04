package com.habittracker.app.ui.screens.today

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habittracker.app.R
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.ui.components.HabitCard
import com.habittracker.app.ui.components.parseColorOr
import com.habittracker.app.ui.navigation.Screen
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun TodayScreen(
    navController: androidx.navigation.NavHostController,
    viewModel: TodayViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.load()
    }

    val greeting = stringResource(
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5 until 12 -> R.string.today_greeting
            in 12 until 18 -> R.string.today_good_afternoon
            else -> R.string.today_good_evening
        }
    )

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
                    style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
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
                text = stringResource(R.string.today_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DonutProgress(progress = progress, diameter = 72.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.today_done_of, doneCount, total),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.today_completed_today),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (viewModel.habits.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.nav_today),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            when {
                viewModel.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                viewModel.habits.isEmpty() -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.today_no_habits_short),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(
                            items = viewModel.habits,
                            key = { it.id }
                        ) { habit ->
                            HabitRowToday(
                                habit = habit,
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
}

@Composable
fun HabitRowToday(
    habit: Habit,
    completed: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val color = parseColorOr(habit.color, MaterialTheme.colorScheme.primary)
    HabitCard(
        title = habit.name,
        subtitle = habit.description?.takeIf { it.isNotBlank() },
        iconCode = habit.iconCode,
        iconColor = habit.color,
        onClick = onClick,
        trailing = {
            Checkbox(
                checked = completed,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = color,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    )
}

@Composable
fun DonutProgress(progress: Float, diameter: Dp) {
    val strokeWidth = 8.dp
    Box(
        modifier = Modifier.size(diameter),
        contentAlignment = Alignment.Center
    ) {
        CanvasDonut(progress = progress, diameter = diameter, strokeWidth = strokeWidth)
        Text(
            text = "${(progress * 100).roundToInt()}%",
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CanvasDonut(
    progress: Float,
    diameter: Dp,
    strokeWidth: Dp
) {
    val trackColor = MaterialTheme.colorScheme.outline
    val progressColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(diameter)) {
        val radius = size.minDimension / 2 - strokeWidth.toPx() / 2

        drawArc(
            color = trackColor,
            startAngle = 270f,
            sweepAngle = 360f,
            topLeft = androidx.compose.ui.geometry.Offset(
                size.width / 2 - radius,
                size.height / 2 - radius
            ),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx())
        )
        drawArc(
            color = progressColor,
            startAngle = 270f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            topLeft = androidx.compose.ui.geometry.Offset(
                size.width / 2 - radius,
                size.height / 2 - radius
            ),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx())
        )
    }
}
