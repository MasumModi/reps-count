package com.repcount.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutRoutineValidator
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.SegmentedFilter
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing

@Composable
fun WorkoutSetupScreen(
    initialConfig: WorkoutConfig,
    routines: List<WorkoutRoutine>,
    onStart: (WorkoutConfig) -> Unit,
    onSaveRoutine: (WorkoutRoutine) -> Unit,
    onDeleteRoutine: (WorkoutRoutine) -> Unit,
    onStartRoutine: (WorkoutRoutine) -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
) {
    val state = rememberWorkoutSetupState(initialConfig)
    val modeValues = listOf(
        stringResource(R.string.workout_tab_quick_start),
        stringResource(R.string.workout_tab_my_routines),
    )
    val selectedMode = when (state.mode) {
        WorkoutSetupMode.QuickStart -> modeValues.first()
        WorkoutSetupMode.Routines -> modeValues.last()
    }
    val filterOptions = exerciseFilterOptions()
    val quickStartExercises = filteredExercises(state.selectedFilterKey)
    val routineFilteredExercises = filteredExercises(state.routineFilterKey)
    val selectedExerciseVisible = state.selectedExercise in quickStartExercises && state.selectedExercise.aiTrackingSupported

    AppFrame(
        title = stringResource(R.string.workout_setup_title),
        trailingIcon = null,
        activeNav = NavItem.Workout,
        onHome = onHome,
        onHistory = onHistory,
        onWorkout = {},
        onProfile = onProfile,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp20),
        ) {
            item {
                SegmentedFilter(
                    values = modeValues,
                    selected = selectedMode,
                    onSelected = { selected ->
                        state.mode = if (selected == modeValues.first()) WorkoutSetupMode.QuickStart else WorkoutSetupMode.Routines
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when (state.mode) {
                WorkoutSetupMode.QuickStart -> quickStartItems(
                    filterOptions = filterOptions,
                    selectedFilterKey = state.selectedFilterKey,
                    onFilterSelected = state::selectQuickStartFilter,
                    exercises = quickStartExercises,
                    selectedExercise = state.selectedExercise,
                    onExerciseSelected = { state.selectedExercise = it },
                    targetReps = state.targetReps,
                    targetSets = state.targetSets,
                    restSeconds = state.restSeconds,
                    audioCues = state.audioCues,
                    onRepsChanged = { state.targetReps = it },
                    onSetsChanged = { state.targetSets = it },
                    onRestChanged = { state.restSeconds = it },
                    onAudioCuesChanged = { state.audioCues = it },
                    canStart = selectedExerciseVisible,
                    onGuideRequested = { state.guideExercise = state.selectedExercise },
                    onStart = { onStart(state.quickStartConfig) },
                )

                WorkoutSetupMode.Routines -> routineItems(
                    routines = routines,
                    routineName = state.routineName,
                    onRoutineNameChanged = { state.routineName = it },
                    draftExercises = state.draftExercises,
                    onDraftExercisesChanged = { state.draftExercises = it },
                    filterOptions = filterOptions,
                    selectedFilterKey = state.routineFilterKey,
                    onFilterSelected = { state.routineFilterKey = it },
                    exercises = routineFilteredExercises,
                    audioCues = state.audioCues,
                    targetReps = state.targetReps,
                    targetSets = state.targetSets,
                    restSeconds = state.restSeconds,
                    onSaveRoutine = {
                        val routine = state.draftRoutine
                        if (WorkoutRoutineValidator.validate(routine).isValid) {
                            onSaveRoutine(routine)
                            state.clearRoutineDraft()
                        }
                    },
                    onDeleteRoutine = onDeleteRoutine,
                    onStartRoutine = onStartRoutine,
                )
            }
        }
    }

    state.guideExercise?.let { exercise ->
        ExerciseGuideDialog(
            exercise = exercise,
            onDismiss = { state.guideExercise = null },
        )
    }
}
