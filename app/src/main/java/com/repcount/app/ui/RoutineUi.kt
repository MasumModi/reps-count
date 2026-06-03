package com.repcount.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.workout.RoutineExerciseConfig

@Composable
internal fun RoutineExerciseConfig.targetSummaryLabel(): String {
    val targets = normalizedTargetRepsBySet
    return if (targets.distinct().size == 1) {
        stringResource(R.string.workout_routine_target_summary, targets.size, targets.first())
    } else {
        stringResource(
            R.string.workout_routine_custom_target_summary,
            targets.joinToString(separator = "/"),
        )
    }
}
