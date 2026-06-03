package com.repcount.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.workout.ExerciseCategory
import com.repcount.app.domain.workout.WorkoutExercise

fun exerciseIcon(exerciseId: String): ImageVector {
    return exerciseIcon(WorkoutExercise.fromId(exerciseId))
}

fun exerciseIcon(exercise: WorkoutExercise?): ImageVector {
    return when (exercise?.category) {
        ExerciseCategory.Legs -> Icons.Filled.AccessibilityNew
        ExerciseCategory.Chest,
        ExerciseCategory.Shoulders,
        ExerciseCategory.Arms,
        -> Icons.Filled.SportsGymnastics
        ExerciseCategory.Back,
        ExerciseCategory.Core,
        null,
        -> Icons.Filled.FitnessCenter
    }
}

@Composable
fun exerciseLabel(exerciseId: String): String {
    return exerciseLabel(WorkoutExercise.fromId(exerciseId))
}

@Composable
fun exerciseLabel(exercise: WorkoutExercise?): String {
    return when (exercise) {
        WorkoutExercise.Squats -> stringResource(R.string.exercise_squats)
        WorkoutExercise.Lunges -> stringResource(R.string.exercise_lunges)
        WorkoutExercise.ReverseLunges -> stringResource(R.string.exercise_reverse_lunges)
        WorkoutExercise.SplitSquats -> stringResource(R.string.exercise_split_squats)
        WorkoutExercise.PushUps -> stringResource(R.string.exercise_pushups)
        WorkoutExercise.KneePushUps -> stringResource(R.string.exercise_knee_pushups)
        WorkoutExercise.InclinePushUps -> stringResource(R.string.exercise_incline_pushups)
        WorkoutExercise.WidePushUps -> stringResource(R.string.exercise_wide_pushups)
        WorkoutExercise.PullUps -> stringResource(R.string.exercise_pullups)
        WorkoutExercise.SupermanRaises -> stringResource(R.string.exercise_superman_raises)
        WorkoutExercise.BackExtensions -> stringResource(R.string.exercise_back_extensions)
        WorkoutExercise.PikePushUps -> stringResource(R.string.exercise_pike_pushups)
        WorkoutExercise.ShoulderTaps -> stringResource(R.string.exercise_shoulder_taps)
        WorkoutExercise.WallShoulderTaps -> stringResource(R.string.exercise_wall_shoulder_taps)
        WorkoutExercise.TricepsDips -> stringResource(R.string.exercise_triceps_dips)
        WorkoutExercise.BicepCurls -> stringResource(R.string.exercise_bicep_curls)
        WorkoutExercise.DiamondPushUps -> stringResource(R.string.exercise_diamond_pushups)
        WorkoutExercise.PlankUpDowns -> stringResource(R.string.exercise_plank_up_downs)
        WorkoutExercise.SitUps -> stringResource(R.string.exercise_situps)
        WorkoutExercise.Crunches -> stringResource(R.string.exercise_crunches)
        WorkoutExercise.LegRaises -> stringResource(R.string.exercise_leg_raises)
        WorkoutExercise.MountainClimbers -> stringResource(R.string.exercise_mountain_climbers)
        null -> stringResource(R.string.exercise_unknown)
    }
}
