package com.habittracker.app.ui.screens.habits

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.habittracker.app.domain.model.Habit
import com.habittracker.app.ui.components.BrandButton
import com.habittracker.app.ui.components.HabitCard
import com.habittracker.app.ui.components.HabitChip
import com.habittracker.app.ui.components.TextActionButton
import com.habittracker.app.ui.navigation.Screen

@Composable
fun HabitsScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load() }

    var tabIndex by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Мои привычки", style = MaterialTheme.typography.titleLarge) },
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
                Text(text = "+", style = androidx.compose.material3.TextStyle(
                    fontSize = 28.sp,
                    fontWeight = androidx.compose.ui.unit.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                ))
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            TabRow(
                selectedTabIndex = tabIndex,
                onTabSelected = { tabIndex = it },
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Tab(
                    text = { Text(text = "Активные", style = MaterialTheme.typography.bodyMedium) },
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 }
                )
                Tab(
                    text = { Text(text = "Архив", style = MaterialTheme.typography.bodyMedium) },
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            val list = if (tabIndex == 0) viewModel.active else viewModel.archived

            if (viewModel.isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (list.isEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = if (tabIndex == 0) "Нет активных привычек" else "Архив пуст",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(items = list, key = { it.id }) { habit ->
                        HabitRow(
                            habit = habit,
                            archived = tabIndex == 1,
                            onClick = { navController.navigate("habit_detail/${habit.id}") },
                            onArchive = { viewModel.archive(habit, !tabIndex == 1) },
                            onDelete = { viewModel.delete(habit) },
                            viewModel = viewModel
                        )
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
    onDelete: () -> Unit,
    viewModel: HabitsViewModel
) {
    HabitCard(
        title = habit.name,
        subtitle = if (habit.description.isNullOrBlank()) null else habit.description,
        iconCode = "drop",
        iconColor = habit.color,
        trailing = {
            Row {
                IconButton(onClick = onArchive) {
                    Icon(
                        imageVector = if (archived) androidx.compose.material.icons.Icons.Default.ArrowUpward else androidx.compose.material.icons.Icons.Default.Archive,
                        contentDescription = if (archived) "Восстановить" else "В архив",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    )
}
