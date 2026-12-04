package com.habittracker.app.ui.screens.habits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habittracker.app.R
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.ui.components.HabitCard
import com.habittracker.app.ui.navigation.Screen

@Composable
fun HabitsScreen(
    navController: androidx.navigation.NavHostController,
    viewModel: HabitsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var tabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.habits_title), style = MaterialTheme.typography.titleLarge) },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Tab(
                    text = { Text(text = stringResource(R.string.habits_tab_active), style = MaterialTheme.typography.bodyMedium) },
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 }
                )
                Tab(
                    text = { Text(text = stringResource(R.string.habits_tab_archive), style = MaterialTheme.typography.bodyMedium) },
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            val list = if (tabIndex == 0) viewModel.active else viewModel.archived

            when {
                viewModel.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                list.isEmpty() -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = stringResource(
                                if (tabIndex == 0) R.string.habits_no_active else R.string.habits_archive_empty
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(items = list, key = { it.id }) { habit ->
                            HabitRow(
                                habit = habit,
                                archived = tabIndex == 1,
                                onClick = { navController.navigate("habit_detail/${habit.id}") },
                                onArchive = { viewModel.archive(habit, tabIndex == 0) },
                                onDelete = { viewModel.delete(habit) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HabitRow(
    habit: Habit,
    archived: Boolean,
    onClick: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    HabitCard(
        title = habit.name,
        subtitle = habit.description?.takeIf { it.isNotBlank() },
        iconCode = habit.iconCode,
        iconColor = habit.color,
        onClick = onClick,
        trailing = {
            Row {
                TextButton(onClick = onArchive) {
                    Text(
                        text = stringResource(
                            if (archived) R.string.habit_return else R.string.habit_archive
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                TextButton(onClick = onDelete) {
                    Text(
                        text = stringResource(R.string.habit_delete),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    )
}
