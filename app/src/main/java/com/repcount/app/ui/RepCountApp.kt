package com.repcount.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.data.settings.SettingsRepository
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.screens.ActiveTrackingScreen
import com.repcount.app.ui.screens.HistoryScreen
import com.repcount.app.ui.screens.HomeScreen
import com.repcount.app.ui.screens.OnboardingScreen
import com.repcount.app.ui.screens.PersonalSetupScreen
import com.repcount.app.ui.screens.PremiumScreen
import com.repcount.app.ui.screens.ProfileScreen
import com.repcount.app.ui.screens.RestTimerScreen
import com.repcount.app.ui.screens.SummaryScreen
import com.repcount.app.ui.screens.WorkoutSetupScreen
import kotlinx.coroutines.launch

private enum class Destination {
    Loading,
    Onboarding,
    PersonalSetup,
    Home,
    Setup,
    Tracking,
    Rest,
    Summary,
    History,
    Profile,
    EditProfile,
    Premium,
}

@Composable
fun RepCountApp(
    workoutRepository: WorkoutRepository,
    settingsRepository: SettingsRepository,
) {
    val scope = rememberCoroutineScope()
    val firstRunComplete by settingsRepository.firstRunComplete.collectAsState(initial = null)
    val personalProfile by settingsRepository.personalProfile.collectAsState(initial = PersonalProfile())
    val sessions by workoutRepository.sessions.collectAsState(initial = emptyList())
    val routines by workoutRepository.routines.collectAsState(initial = emptyList())

    var destination by remember { mutableStateOf(Destination.Loading) }
    var workoutConfig by remember { mutableStateOf(WorkoutConfig()) }
    var workoutStartedAtMillis by remember { mutableLongStateOf(0L) }
    var activeSet by remember { mutableIntStateOf(1) }
    var completedSetReps by remember { mutableStateOf(emptyList<Int>()) }
    var completedWorkout by remember { mutableStateOf<CompletedWorkout?>(null) }
    var activeRoutine by remember { mutableStateOf<WorkoutRoutine?>(null) }
    var activeRoutineExerciseIndex by remember { mutableIntStateOf(0) }

    fun beginWorkout(config: WorkoutConfig) {
        workoutConfig = config
        workoutStartedAtMillis = System.currentTimeMillis()
        activeSet = 1
        completedSetReps = emptyList()
        completedWorkout = null
        destination = Destination.Tracking
    }

    fun goHome() {
        destination = Destination.Home
    }

    fun goWorkoutSetup() {
        activeRoutine = null
        activeRoutineExerciseIndex = 0
        destination = Destination.Setup
    }

    fun startSingleWorkout(config: WorkoutConfig) {
        activeRoutine = null
        activeRoutineExerciseIndex = 0
        beginWorkout(config)
    }

    fun startRoutine(routine: WorkoutRoutine) {
        val firstExercise = routine.exercises.firstOrNull() ?: return
        activeRoutine = routine
        activeRoutineExerciseIndex = 0
        beginWorkout(firstExercise.toWorkoutConfig(audioCues = routine.audioCues))
    }

    fun finishSummary() {
        val routine = activeRoutine
        val nextExercise = routine?.exercises?.getOrNull(activeRoutineExerciseIndex + 1)
        if (routine != null && nextExercise != null) {
            activeRoutineExerciseIndex += 1
            beginWorkout(nextExercise.toWorkoutConfig(audioCues = routine.audioCues))
        } else {
            activeRoutine = null
            activeRoutineExerciseIndex = 0
            goHome()
        }
    }

    LaunchedEffect(firstRunComplete) {
        val complete = firstRunComplete ?: return@LaunchedEffect
        if (destination == Destination.Loading) {
            destination = if (complete) Destination.Home else Destination.Onboarding
        }
    }

    when (destination) {
        Destination.Loading -> StartupLoadingScreen()
        Destination.Onboarding -> OnboardingScreen(
            onComplete = {
                destination = Destination.PersonalSetup
            },
        )
        Destination.PersonalSetup -> PersonalSetupScreen(
            initialProfile = personalProfile,
            onBackToOnboarding = { destination = Destination.Onboarding },
            onComplete = { profile ->
                scope.launch {
                    settingsRepository.savePersonalProfile(profile)
                    settingsRepository.setFirstRunComplete(true)
                    goHome()
                }
            },
        )
        Destination.Home -> HomeScreen(
            sessions = sessions,
            onStartWorkout = ::goWorkoutSetup,
            onHistory = { destination = Destination.History },
            onProfile = { destination = Destination.Profile },
            onPremium = { destination = Destination.Premium },
        )
        Destination.Setup -> WorkoutSetupScreen(
            initialConfig = workoutConfig,
            routines = routines,
            onStart = ::startSingleWorkout,
            onSaveRoutine = { routine ->
                scope.launch {
                    workoutRepository.saveRoutine(routine)
                }
            },
            onDeleteRoutine = { routine ->
                scope.launch {
                    workoutRepository.deleteRoutine(routine.id)
                }
            },
            onStartRoutine = ::startRoutine,
            onHome = ::goHome,
            onHistory = { destination = Destination.History },
            onProfile = { destination = Destination.Profile },
        )
        Destination.Tracking -> ActiveTrackingScreen(
            config = workoutConfig,
            setIndex = activeSet,
            onSetComplete = { reps ->
                val updated = completedSetReps + reps
                completedSetReps = updated
                if (activeSet < workoutConfig.targetSets) {
                    destination = Destination.Rest
                } else {
                    completedWorkout = CompletedWorkout(
                        config = workoutConfig,
                        startedAtMillis = workoutStartedAtMillis,
                        endedAtMillis = System.currentTimeMillis(),
                        setReps = updated,
                    )
                    destination = Destination.Summary
                }
            },
            onEndWorkout = { reps ->
                val updated = when {
                    reps > 0 -> completedSetReps + reps
                    completedSetReps.isEmpty() -> listOf(0)
                    else -> completedSetReps
                }
                completedWorkout = CompletedWorkout(
                    config = workoutConfig,
                    startedAtMillis = workoutStartedAtMillis,
                    endedAtMillis = System.currentTimeMillis(),
                    setReps = updated,
                )
                destination = Destination.Summary
            },
        )
        Destination.Rest -> RestTimerScreen(
            config = workoutConfig,
            completedSetIndex = activeSet,
            completedReps = completedSetReps.lastOrNull() ?: 0,
            onBack = {
                completedWorkout = CompletedWorkout(
                    config = workoutConfig,
                    startedAtMillis = workoutStartedAtMillis,
                    endedAtMillis = System.currentTimeMillis(),
                    setReps = completedSetReps.ifEmpty { listOf(0) },
                )
                destination = Destination.Summary
            },
            onContinue = {
                activeSet += 1
                destination = Destination.Tracking
            },
        )
        Destination.Summary -> SummaryScreen(
            workout = completedWorkout,
            repository = workoutRepository,
            primaryActionText = if (activeRoutine?.exercises?.getOrNull(activeRoutineExerciseIndex + 1) != null) {
                stringResource(R.string.action_next_exercise)
            } else {
                null
            },
            onDone = ::finishSummary,
        )
        Destination.History -> HistoryScreen(
            sessions = sessions,
            onHome = ::goHome,
            onStartWorkout = ::goWorkoutSetup,
            onProfile = { destination = Destination.Profile },
        )
        Destination.Profile -> ProfileScreen(
            profile = personalProfile,
            sessions = sessions,
            onHome = ::goHome,
            onHistory = { destination = Destination.History },
            onStartWorkout = ::goWorkoutSetup,
            onEditProfile = { destination = Destination.EditProfile },
            onPremium = { destination = Destination.Premium },
        )
        Destination.EditProfile -> PersonalSetupScreen(
            initialProfile = personalProfile,
            onBackToOnboarding = { destination = Destination.Profile },
            onComplete = { profile ->
                scope.launch {
                    settingsRepository.savePersonalProfile(profile)
                    destination = Destination.Profile
                }
            },
        )
        Destination.Premium -> PremiumScreen(onBack = ::goHome)
    }
}

@Composable
private fun StartupLoadingScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = RepColors.Background,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = RepColors.Volt)
        }
    }
}
