package com.repcount.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.screens.ActiveTrackingScreen
import com.repcount.app.ui.screens.HistoryScreen
import com.repcount.app.ui.screens.HomeScreen
import com.repcount.app.ui.screens.OnboardingScreen
import com.repcount.app.ui.screens.PersonalSetupScreen
import com.repcount.app.ui.screens.ProgramDetailScreen
import com.repcount.app.ui.screens.ProfileScreen
import com.repcount.app.ui.screens.RestTimerScreen
import com.repcount.app.ui.screens.SummaryScreen
import com.repcount.app.ui.screens.WorkoutSetupScreen

@Composable
internal fun RepCountNavHost(
    route: AppRoute,
    contentState: RepCountAppContentState,
    appState: RepCountAppState,
    appActions: RepCountAppActions,
) {
    when (route) {
        AppRoute.Loading -> StartupLoadingScreen()
        AppRoute.Onboarding -> OnboardingScreen(
            onComplete = appState::completeOnboarding,
        )
        AppRoute.PersonalSetup -> PersonalSetupScreen(
            initialProfile = contentState.profile.profile,
            onBackToOnboarding = appState::goOnboarding,
            onComplete = appActions::completeFirstRunProfile,
        )
        AppRoute.Home -> HomeScreen(
            sessions = contentState.home.sessions,
            programs = contentState.home.programs,
            onStartWorkout = appState::goWorkoutSetup,
            onProgramSelected = appState::goProgramDetail,
            onHistory = appState::goHistory,
            onProfile = appState::goProfile,
        )
        AppRoute.ProgramDetail -> ProgramDetailScreen(
            program = contentState.programDetail.program,
            onStartRoutine = appState::startRoutine,
            onBack = appState::goHome,
            onHome = appState::goHome,
            onHistory = appState::goHistory,
            onWorkout = appState::goWorkoutSetup,
            onProfile = appState::goProfile,
        )
        AppRoute.Setup -> WorkoutSetupScreen(
            initialConfig = contentState.workoutSetup.initialConfig,
            routines = contentState.workoutSetup.routines,
            onStart = appState::startSingleWorkout,
            onSaveRoutine = appActions::saveRoutine,
            onDeleteRoutine = appActions::deleteRoutine,
            onStartRoutine = appState::startRoutine,
            onHome = appState::goHome,
            onHistory = appState::goHistory,
            onProfile = appState::goProfile,
        )
        AppRoute.Tracking -> ActiveTrackingScreen(
            config = contentState.tracking.config,
            setIndex = contentState.tracking.setIndex,
            onSetComplete = appState::completeSet,
            onEndWorkout = appState::endWorkout,
            onCancelWorkout = appState::goWorkoutSetup,
        )
        AppRoute.Rest -> RestTimerScreen(
            config = contentState.rest.config,
            completedSetIndex = contentState.rest.completedSetIndex,
            completedReps = contentState.rest.completedReps,
            onBack = appState::endRestAtSummary,
            onContinue = appState::continueAfterRest,
        )
        AppRoute.Summary -> SummaryScreen(
            workout = contentState.summary.workout,
            saveState = contentState.summary.saveState,
            onSaveWorkout = appActions::saveCompletedWorkout,
            onClearSaveError = appState::clearSummarySaveError,
            primaryActionText = if (contentState.summary.hasNextRoutineExercise) {
                stringResource(R.string.action_next_exercise)
            } else {
                null
            },
            onDone = appState::finishSummary,
        )
        AppRoute.History -> HistoryScreen(
            sessions = contentState.history.sessions,
            onHome = appState::goHome,
            onStartWorkout = appState::goWorkoutSetup,
            onProfile = appState::goProfile,
        )
        AppRoute.Profile -> ProfileScreen(
            profile = contentState.profile.profile,
            sessions = contentState.profile.sessions,
            routines = contentState.profile.routines,
            localDataDeleteState = contentState.profile.localDataDeleteState,
            onHome = appState::goHome,
            onHistory = appState::goHistory,
            onStartWorkout = appState::goWorkoutSetup,
            onEditProfile = appState::goEditProfile,
            onDeleteLocalData = appActions::deleteLocalData,
            onClearLocalDataDeleteState = appState::clearLocalDataDeleteState,
        )
        AppRoute.EditProfile -> PersonalSetupScreen(
            initialProfile = contentState.profile.profile,
            onBackToOnboarding = appState::goProfile,
            onComplete = appActions::saveProfile,
        )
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
