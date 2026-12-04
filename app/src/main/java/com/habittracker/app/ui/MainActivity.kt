package com.habittracker.app.ui

import android.app.AlarmManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.habittracker.app.data.repository.SettingsRepository
import com.habittracker.app.ui.navigation.HabitTrackerNavHost
import com.habittracker.app.ui.notifications.NotificationHelper
import com.habittracker.app.ui.screens.onboarding.OnboardingScreen
import com.habittracker.app.ui.permissions.PermissionScreen
import com.habittracker.app.ui.theme.HabitTheme
import com.habittracker.app.widget.WidgetUpdater
import com.habittracker.app.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        setContent {
            HabitAppRoot(settingsRepository = settingsRepository)
        }
    }
}

@Composable
fun HabitAppRoot(settingsRepository: SettingsRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.observeSettings(context)
        .collectAsStateWithLifecycle(initialValue = null)

    val navController = rememberNavController()
    var permissionsDismissed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        WidgetUpdater.refresh(context)
    }

    val notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    } else {
        true
    }
    val exactAlarmGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.canScheduleExactAlarms()
    } else {
        true
    }

    val loaded = settings
    HabitTheme(
        themeMode = ThemeMode.values()[(loaded?.themeMode ?: 2).coerceIn(0, 2)],
        dynamicColor = loaded?.dynamicColor ?: true
    ) {
        if (loaded == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when {
                !permissionsDismissed && (!notificationsGranted || !exactAlarmGranted) -> {
                    PermissionScreen(
                        context = context,
                        onAllGranted = { permissionsDismissed = true }
                    )
                }

                !loaded.onboardingCompleted -> {
                    OnboardingScreen(
                        onFinish = {
                            scope.launch {
                                settingsRepository.saveSettings(
                                    loaded.copy(onboardingCompleted = true)
                                )
                            }
                        }
                    )
                }

                else -> {
                    HabitTrackerNavHost(navController = navController)
                }
            }
        }
    }
}
