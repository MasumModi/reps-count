package com.repcount.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.data.settings.SettingsRepository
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
    val onboardingComplete by settingsRepository.onboardingComplete.collectAsState(initial = false)
    val personalProfile by settingsRepository.personalProfile.collectAsState(initial = PersonalProfile())
    val sessions by workoutRepository.sessions.collectAsState(initial = emptyList())

    var destination by remember { mutableStateOf(Destination.Loading) }
    var workoutConfig by remember { mutableStateOf(WorkoutConfig()) }
    var workoutStartedAtMillis by remember { mutableStateOf(0L) }
    var activeSet by remember { mutableIntStateOf(1) }
    var completedSetReps by remember { mutableStateOf(emptyList<Int>()) }
    var completedWorkout by remember { mutableStateOf<CompletedWorkout?>(null) }

    fun goHome() {
        destination = Destination.Home
    }

    fun goWorkoutSetup() {
        destination = Destination.Setup
    }

    LaunchedEffect(onboardingComplete) {
        if (destination == Destination.Loading) {
            destination = if (onboardingComplete) Destination.Home else Destination.Onboarding
        }
    }

    when (destination) {
        Destination.Loading -> HomeScreen(
            sessions = sessions,
            onStartWorkout = ::goWorkoutSetup,
            onHistory = { destination = Destination.History },
            onProfile = { destination = Destination.Profile },
            onPremium = { destination = Destination.Premium },
        )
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
                    settingsRepository.setOnboardingComplete(true)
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
            onBack = ::goHome,
            onStart = { config ->
                workoutConfig = config
                workoutStartedAtMillis = System.currentTimeMillis()
                activeSet = 1
                completedSetReps = emptyList()
                completedWorkout = null
                destination = Destination.Tracking
            },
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
            onDone = ::goHome,
        )
        Destination.History -> HistoryScreen(
            sessions = sessions,
            onBack = ::goHome,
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
