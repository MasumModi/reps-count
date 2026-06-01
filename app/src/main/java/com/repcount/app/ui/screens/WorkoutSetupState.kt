package com.repcount.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutRoutine

@Stable
internal class WorkoutSetupState(initialConfig: WorkoutConfig) {
    var mode by mutableStateOf(WorkoutSetupMode.QuickStart)
    var targetReps by mutableIntStateOf(initialConfig.targetReps)
    var targetSets by mutableIntStateOf(initialConfig.targetSets)
    var restSeconds by mutableIntStateOf(initialConfig.restSeconds)
    var audioCues by mutableStateOf(initialConfig.audioCues)
    var selectedExercise by mutableStateOf(WorkoutExercise.fromId(initialConfig.exerciseId) ?: WorkoutExercise.Squats)
    var selectedFilterKey by mutableStateOf(AllFilterKey)
    var routineFilterKey by mutableStateOf(AllFilterKey)
    var routineName by mutableStateOf("")
    var draftExercises by mutableStateOf(emptyList<RoutineExerciseConfig>())
    var guideExercise by mutableStateOf<WorkoutExercise?>(null)

    val quickStartConfig: WorkoutConfig
        get() = WorkoutConfig(
            exerciseId = selectedExercise.id,
            targetReps = targetReps,
            targetSets = targetSets,
            restSeconds = restSeconds,
            audioCues = audioCues,
        )

    val draftRoutine: WorkoutRoutine
        get() = WorkoutRoutine(
            name = routineName,
            audioCues = audioCues,
            exercises = draftExercises,
        )

    fun selectQuickStartFilter(filterKey: String) {
        selectedFilterKey = filterKey
        val supportedExercises = filteredExercises(filterKey).filter { it.aiTrackingSupported }
        if (selectedExercise !in supportedExercises && supportedExercises.isNotEmpty()) {
            selectedExercise = supportedExercises.first()
        }
    }

    fun clearRoutineDraft() {
        routineName = ""
        draftExercises = emptyList()
    }
}

@Composable
internal fun rememberWorkoutSetupState(initialConfig: WorkoutConfig): WorkoutSetupState {
    return remember { WorkoutSetupState(initialConfig) }
}
