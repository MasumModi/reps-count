package com.repcount.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.workout.ExerciseCatalog
import com.repcount.app.domain.workout.ExerciseCategory
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutExercise

internal const val AllFilterKey = "all"

internal enum class WorkoutSetupMode {
    QuickStart,
    Routines,
}

internal data class ExerciseFilterOption(
    val key: String,
    val label: String,
)

internal sealed interface ExerciseGuideVisual {
    data class Image(@param:DrawableRes val resId: Int) : ExerciseGuideVisual
    object FallbackIcon : ExerciseGuideVisual
}

@Composable
internal fun exerciseFilterOptions(): List<ExerciseFilterOption> {
    val options = mutableListOf(ExerciseFilterOption(AllFilterKey, stringResource(R.string.workout_filter_all)))
    ExerciseCatalog.availableCategories().forEach { category ->
        options += ExerciseFilterOption("category:${category.name}", category.label())
    }
    return options
}

internal fun filteredExercises(selectedFilterKey: String): List<WorkoutExercise> {
    if (selectedFilterKey == AllFilterKey) {
        return ExerciseCatalog.exercises
    }
    val category = selectedFilterKey.removePrefix("category:").takeIf { it != selectedFilterKey }?.let {
        runCatching { ExerciseCategory.valueOf(it) }.getOrNull()
    }
    return ExerciseCatalog.filterExercises(category = category)
}

internal fun List<RoutineExerciseConfig>.updated(
    index: Int,
    value: RoutineExerciseConfig,
): List<RoutineExerciseConfig> {
    return mapIndexed { itemIndex, item -> if (itemIndex == index) value else item }
}

internal fun WorkoutExercise.guideImageRes(): Int? {
    return when (this) {
        WorkoutExercise.Squats -> R.drawable.howto_squats
        WorkoutExercise.PushUps -> R.drawable.howto_push_ups
        WorkoutExercise.SupermanRaises -> R.drawable.howto_superman_raises
        WorkoutExercise.ShoulderTaps -> R.drawable.howto_shoulder_taps
        WorkoutExercise.TricepsDips -> R.drawable.howto_triceps_dips
        WorkoutExercise.SitUps -> R.drawable.howto_seat_ups
        else -> null
    }
}

internal fun WorkoutExercise.guideVisual(): ExerciseGuideVisual {
    return guideImageRes()?.let(ExerciseGuideVisual::Image) ?: ExerciseGuideVisual.FallbackIcon
}

internal fun exerciseIcon(exercise: WorkoutExercise): ImageVector {
    return when (exercise.category) {
        ExerciseCategory.Legs -> Icons.Filled.AccessibilityNew
        ExerciseCategory.Chest,
        ExerciseCategory.Shoulders,
        ExerciseCategory.Arms,
        -> Icons.Filled.SportsGymnastics
        ExerciseCategory.Back,
        ExerciseCategory.Core,
        -> Icons.Filled.FitnessCenter
    }
}

@Composable
internal fun WorkoutExercise.label(): String {
    return when (this) {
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
    }
}

@Composable
internal fun WorkoutExercise.categoryLabel(): String {
    return category.label()
}

@Composable
internal fun ExerciseCategory.label(): String {
    return when (this) {
        ExerciseCategory.Legs -> stringResource(R.string.workout_filter_legs)
        ExerciseCategory.Chest -> stringResource(R.string.workout_filter_chest)
        ExerciseCategory.Back -> stringResource(R.string.workout_filter_back)
        ExerciseCategory.Shoulders -> stringResource(R.string.workout_filter_shoulders)
        ExerciseCategory.Arms -> stringResource(R.string.workout_filter_arms)
        ExerciseCategory.Core -> stringResource(R.string.workout_filter_core)
    }
}
