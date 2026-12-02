package com.habittracker.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.content.Context
import androidx.compose.runtime.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.android.AndroidEntryPoint
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHostController
import com.habittracker.app.R
import com.habittracker.app.data.repository.SettingsRepository
import com.habittracker.app.ui.navigation.HabitTrackerNavHost
import com.habittracker.app.ui.notifications.NotificationHelper
import com.habittracker.app.ui.onboarding.OnboardingScreen
import com.habittracker.app.ui.permissions.PermissionScreen
import com.habittracker.app.ui.theme.HabitTheme
import com.habittracker.app.ui.theme.ThemeMode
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
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.observeSettings(LocalContext.current)
        .collectAsStateWithLifecycle()

    val navController: NavHostController = androidx.navigation.compose.rememberNavController()

    val notificationsGranted = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        NotificationManagerCompat.from(LocalContext.current).areNotificationsEnabled()
    } else {
        true
    }
    val exactAlarmGranted = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        val am = LocalContext.current.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        am.canScheduleExactAlarms()
    } else {
        true
    }

    HabitTheme(
        themeMode = ThemeMode.values()[settings.themeMode.coerceIn(0, 2)],
        dynamicColor = settings.dynamicColor
    ) {
        if (!notificationsGranted || !exactAlarmGranted) {
            PermissionScreen(
                context = LocalContext.current,
                onAllGranted = { (LocalContext.current as? android.app.Activity)?.recreate() }
            )
        } else if (!settings.onboardingCompleted) {
            OnboardingScreen(
                navController = navController,
                onFinish = {
                    scope.launch {
                        settingsRepository.saveSettings(
                            settings.copy(onboardingCompleted = true)
                        )
                    }
                }
            )
        } else {
            HabitTrackerNavHost(navController = navController)
        }
    }
}
