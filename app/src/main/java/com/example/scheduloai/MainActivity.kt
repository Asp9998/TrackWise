package com.example.scheduloai

import android.app.Activity
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.example.scheduloai.components.TrackWiseOnboardingScreen
import com.example.scheduloai.navigation.AppNavigation
import com.example.scheduloai.screens.settings.SettingScreenViewModel
import com.example.scheduloai.ui.theme.TrackWiseTheme
import com.example.scheduloai.utils.UserPreferences.getOnboardingScreenState
import com.example.scheduloai.utils.UserPreferences.saveOnboardingScreenState
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val settingsViewModel: SettingScreenViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val showOnboarding = getOnboardingScreenState(this)
        setContent {
            var onboardingCompleted by remember { mutableStateOf(!showOnboarding) }

            if (!onboardingCompleted) {
                TrackWiseOnboardingScreen(
                    onFinished = {
                        saveOnboardingScreenState(this, false)
                        onboardingCompleted = true
                    }
                )
            } else {
                setContent {

                    val themePref = settingsViewModel.theme.collectAsState()
                    val isDarkTheme = when (themePref.value) {
                        "Dark" -> true
                        "Light" -> false
                        else -> isSystemInDarkTheme()
                    }

                    val view = LocalView.current
                    val window = (view.context as? Activity)?.window

                    SideEffect {
                        window?.statusBarColor = android.graphics.Color.TRANSPARENT
                        window?.navigationBarColor = android.graphics.Color.TRANSPARENT

                        WindowCompat.getInsetsController(window!!, view).apply {
                            isAppearanceLightStatusBars = !isDarkTheme  // White icons on dark bg
                            isAppearanceLightNavigationBars = !isDarkTheme
                        }
                    }

                    askNotificationPermission()
                    if (!canScheduleExactAlarms(this)) {
                        requestExactAlarmPermission(this)
                    }
                    TrackWiseApp()
                }
            }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Already granted
                }
                shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Show custom rationale if needed, then request
                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    // Directly ask for the permission
                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted - proceed with notifications
            } else {
                // Permission denied - maybe show a message
            }
        }

    private fun requestExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = "package:${context.packageName}".toUri()
            }
            context.startActivity(intent)
        }
    }

    private fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true // Below Android 12, no special permission required
        }
    }
}


@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun TrackWiseApp(){
    TrackWiseTheme {
        Box (modifier = Modifier.fillMaxSize()
        ) {

            Surface ( modifier = Modifier
                .fillMaxSize(),
                color = MaterialTheme.colorScheme.background

            ){
                AppNavigation()
            }
        }
    }
}