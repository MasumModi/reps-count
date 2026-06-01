package com.repcount.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.data.settings.SettingsRepository
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.logging.RecoverableAppEvent
import com.repcount.app.logging.RepCountLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class RepCountAppActions(
    private val appState: RepCountAppState,
    private val scope: CoroutineScope,
    private val persistPersonalProfile: suspend (PersonalProfile) -> Unit,
    private val markFirstRunComplete: suspend (Boolean) -> Unit,
    private val persistRoutine: suspend (WorkoutRoutine) -> Unit,
    private val removeRoutine: suspend (WorkoutRoutine) -> Unit,
    private val persistCompletedWorkout: suspend (CompletedWorkout) -> Unit,
    private val deleteAllWorkoutData: suspend () -> Unit,
    private val clearPersonalProfile: suspend () -> Unit,
) {
    constructor(
        appState: RepCountAppState,
        scope: CoroutineScope,
        workoutRepository: WorkoutRepository,
        settingsRepository: SettingsRepository,
    ) : this(
        appState = appState,
        scope = scope,
        persistPersonalProfile = settingsRepository::savePersonalProfile,
        markFirstRunComplete = settingsRepository::setFirstRunComplete,
        persistRoutine = { workoutRepository.saveRoutine(it) },
        removeRoutine = { workoutRepository.deleteRoutine(it.id) },
        persistCompletedWorkout = { workoutRepository.saveWorkout(it) },
        deleteAllWorkoutData = { workoutRepository.deleteAllWorkoutData() },
        clearPersonalProfile = settingsRepository::clearPersonalProfile,
    )

    fun completeFirstRunProfile(profile: PersonalProfile) {
        scope.launch {
            persistPersonalProfile(profile)
            markFirstRunComplete(true)
            appState.goHome()
        }
    }

    fun saveProfile(profile: PersonalProfile) {
        scope.launch {
            persistPersonalProfile(profile)
            appState.goProfile()
        }
    }

    fun saveRoutine(routine: WorkoutRoutine) {
        scope.launch {
            persistRoutine(routine)
        }
    }

    fun deleteRoutine(routine: WorkoutRoutine) {
        scope.launch {
            removeRoutine(routine)
        }
    }

    fun saveCompletedWorkout(workout: CompletedWorkout) {
        if (!appState.startSummarySave()) return
        scope.launch {
            try {
                persistCompletedWorkout(workout)
                appState.completeSummarySave()
                appState.finishSummary()
            } catch (error: Throwable) {
                RepCountLogger.recoverableFailure(RecoverableAppEvent.SummarySaveFailed, error)
                appState.failSummarySave()
            }
        }
    }

    fun deleteLocalData() {
        if (!appState.startLocalDataDelete()) return
        scope.launch {
            try {
                deleteAllWorkoutData()
                clearPersonalProfile()
                appState.completeLocalDataDelete()
            } catch (error: Throwable) {
                RepCountLogger.recoverableFailure(RecoverableAppEvent.LocalDataDeleteFailed, error)
                appState.failLocalDataDelete()
            }
        }
    }
}

@Composable
internal fun rememberRepCountAppActions(
    appState: RepCountAppState,
    scope: CoroutineScope,
    workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository,
): RepCountAppActions {
    return remember(appState, scope, workoutRepository, settingsRepository) {
        RepCountAppActions(
            appState = appState,
            scope = scope,
            workoutRepository = workoutRepository,
            settingsRepository = settingsRepository,
        )
    }
}
