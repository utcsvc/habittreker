package com.habittracker.app.ui.screens.statistics

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.habittracker.app.R
import com.habittracker.app.ui.components.StatCard
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun StatisticsScreen(
    navController: androidx.navigation.NavHostController,
    viewModel: StatisticsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.statistics_title), style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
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
            Text(
                text = stringResource(R.string.statistics_progress_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.statistics_week_title),
                    value = "${viewModel.weekPercent.roundToInt()}%",
                    subtitle = stringResource(R.string.statistics_week_subtitle),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.statistics_month_title),
                    value = "${viewModel.monthPercent.roundToInt()}%",
                    subtitle = stringResource(R.string.statistics_month_subtitle),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.statistics_best_streak),
                    value = viewModel.bestStreak.toString(),
                    subtitle = stringResource(R.string.statistics_streak_subtitle),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.statistics_perfect_days),
                    value = viewModel.perfectDays.toString(),
                    subtitle = stringResource(R.string.statistics_perfect_week_subtitle),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.statistics_heatmap_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            HeatmapCalendar(days = viewModel.heatmap)

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(
                        if (viewModel.heatmap.isEmpty()) R.string.statistics_heatmap_empty
                        else R.string.statistics_heatmap_hint
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HeatmapCalendar(days: Map<Long, Float>) {
    val cellSize = 8.dp
    val spacing = 2.dp
    val todayStart = calendarTodayStart()

    Column(modifier = Modifier.fillMaxWidth()) {
        repeat(6) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                repeat(30) { col ->
                    val index = row * 30 + col
                    val day = todayStart - (179 - index) * 24 * 60 * 60 * 1000L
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
                            .background(color, shape = RoundedCornerShape(2.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(spacing))
        }
    }
}

private fun calendarTodayStart(): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
