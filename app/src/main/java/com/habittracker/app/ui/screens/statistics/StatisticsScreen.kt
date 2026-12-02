package com.habittracker.app.ui.screens.statistics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonGroup
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.ui.components.StatCard
import com.habittracker.app.ui.navigation.Screen

@Composable
fun StatisticsScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    var period by remember { mutableStateOf(0) } // 0=неделя, 1=месяц

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Статистика", style = MaterialTheme.typography.titleLarge) },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                text = "Ваш прогресс",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            SegmentedButtonGroup(
                selected = period,
                onSelectedChange = { period = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(value = 0, icon = { Text(text = "Неделя") })
                SegmentedButton(value = 1, icon = { Text(text = "Месяц") })
            }
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(title = "Выполнено за неделю", value = "${viewModel.weekPercent.roundToInt()}%", subtitle = "средний охват привычек")
                StatCard(title = "Выполнено за месяц", value = "${viewModel.monthPercent.roundToInt()}%", subtitle = "общий процент")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(title = "Лучшая серия", value = viewModel.bestStreak.toString(), subtitle = "дней подряд")
                StatCard(title = "Идеальных дней", value = viewModel.perfectDays.toString(), subtitle = "все привычки дня")
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Тепловая карта (последние 6 месяцев)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            HeatmapCalendar(days = viewModel.heatmap)

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (viewModel.heatmap.isEmpty()) "Нет данных" else "Каждый квадрат — один день",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HeatmapCalendar(days: Map<Long, Float>) {
    val cellSize = 10.dp
    val spacing = 2.dp
    val now = java.util.Calendar.getInstance()
    val todayStart = now.timeInMillis - (now.timeInMillis % (24 * 60 * 60 * 1000))

    Column(modifier = Modifier.fillMaxWidth()) {
        // 6 строк по ~30 дней
        repeat(6) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                repeat(30) { col ->
                    val index = row * 30 + col
                    val day = todayStart - (179 - index) * 24 * 60 * 60 * 1000
                    val ratio = days[day] ?: 0f
                    val color = when {
                        ratio == 0f -> MaterialTheme.colorScheme.surfaceVariant
                        ratio < 0.34f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        ratio < 0.67f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .background(color, shape = androidx.compose.material3.MaterialTheme.shapes.small)
                    )
                }
            }
            Spacer(modifier = Modifier.height(spacing))
        }
    }
}
