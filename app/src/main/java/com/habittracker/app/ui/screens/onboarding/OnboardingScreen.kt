package com.habittracker.app.ui.screens.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.TextAlign
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.habittracker.app.ui.navigation.Screen

@Composable
fun OnboardingScreen(
    navController: androidx.navigation.compose.NavHostController,
    onFinish: () -> Unit
) {
    val page by remember { mutableStateOf(0) }

    val pages = listOf(
        Page(
            title = "Добро пожаловать",
            body = "Отслеживайте свои привычки, стройте серии дней и становитесь лучше каждый день."
        ),
        Page(
            title = "Напоминания",
            body = "Настройте удобное время для каждой привычки — приложение напомнит, даже если экран заблокирован."
        ),
        Page(
            title = "Статистика и виджеты",
            body = "Следите за прогрессом на календаре-тепловой карте и добавляйте стильные виджеты на рабочий стол."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = pages[page].title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = pages[page].body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))

            // Индикатор страниц
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (i == page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                shape = androidx.compose.material3.MaterialTheme.shapes.circle
                            )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (page > 0) {
                    androidx.compose.material3.TextButton(onClick = { page = page - 1 }) {
                        Text(text = "Назад")
                    }
                }
                androidx.compose.material3.TextButton(onClick = { page = page + 1 }) {
                    Text(text = if (page == 2) "Готово" else "Далее")
                }
                if (page == 2) {
                    androidx.compose.material3.TextButton(onClick = onFinish) {
                        Text(text = "Начать")
                    }
                } else {
                    androidx.compose.material3.TextButton(onClick = onFinish) {
                        Text(text = "Пропустить")
                    }
                }
            }
        }
    }
}

private data class Page(val title: String, val body: String)
