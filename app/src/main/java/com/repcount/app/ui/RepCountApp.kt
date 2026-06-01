package com.repcount.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.data.settings.SettingsRepository
import com.repcount.app.domain.profile.PersonalProfile

@Composable
fun RepCountApp(
    workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository,
) {
    val scope = rememberCoroutineScope()
    val appState = rememberRepCountAppState()
    val firstRunComplete by settingsRepository.firstRunComplete.collectAsStateWithLifecycle(initialValue = null)
    val personalProfile by settingsRepository.personalProfile.collectAsStateWithLifecycle(initialValue = PersonalProfile())
    val sessions by workoutRepository.sessions.collectAsStateWithLifecycle(initialValue = emptyList())
    val routines by workoutRepository.routines.collectAsStateWithLifecycle(initialValue = emptyList())
    val appActions = rememberRepCountAppActions(
        appState = appState,
        scope = scope,
        workoutRepository = workoutRepository,
        settingsRepository = settingsRepository,
    )
    val contentState = appState.contentState(
        firstRunComplete = firstRunComplete,
        personalProfile = personalProfile,
        sessions = sessions,
        routines = routines,
    )

    LaunchedEffect(contentState.startup.firstRunComplete) {
        appState.resolveStartup(contentState.startup.firstRunComplete)
    }

    RepCountNavHost(
        route = appState.destination,
        contentState = contentState,
        appState = appState,
        appActions = appActions,
    )
}
