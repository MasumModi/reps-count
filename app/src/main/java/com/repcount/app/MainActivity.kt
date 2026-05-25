package com.repcount.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.repcount.app.data.RepCountDatabase
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.data.settings.SettingsRepository
import com.repcount.app.ui.RepCountApp
import com.repcount.app.ui.design.RepCountTheme

class MainActivity : ComponentActivity() {
    private val database by lazy { RepCountDatabase.create(this) }
    private val workoutRepository by lazy { WorkoutRepository(database.workoutDao()) }
    private val settingsRepository by lazy { SettingsRepository(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RepCountTheme {
                RepCountApp(
                    workoutRepository = workoutRepository,
                    settingsRepository = settingsRepository,
                )
            }
        }
    }
}
