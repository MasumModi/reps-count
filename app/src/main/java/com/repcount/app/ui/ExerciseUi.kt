package com.repcount.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.ui.graphics.vector.ImageVector
import com.repcount.app.domain.workout.ExerciseCategory
import com.repcount.app.domain.workout.WorkoutExercise

fun exerciseIcon(exerciseName: String): ImageVector {
    return when (WorkoutExercise.fromDisplayName(exerciseName).category) {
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
