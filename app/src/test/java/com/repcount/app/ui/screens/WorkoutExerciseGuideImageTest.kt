package com.repcount.app.ui.screens

import com.repcount.app.domain.workout.WorkoutExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutExerciseGuideImageTest {
    @Test
    fun allExercisesHaveExplicitGuideVisuals() {
        val missingGuideVisuals = WorkoutExercise.entries
            .filter { it.aiTrackingSupported }
            .filterNot { it.guideVisual() is ExerciseGuideVisual.Image || it.guideVisual() == ExerciseGuideVisual.FallbackIcon }
            .map { it.displayName }

        assertTrue("Missing guide visuals for: $missingGuideVisuals", missingGuideVisuals.isEmpty())
    }

    @Test
    fun existingGuideImagesRemainMappedToOriginalExercises() {
        val exercisesWithImages = WorkoutExercise.entries
            .filter { it.guideVisual() is ExerciseGuideVisual.Image }

        assertEquals(
            listOf(
                WorkoutExercise.Squats,
                WorkoutExercise.PushUps,
                WorkoutExercise.SupermanRaises,
                WorkoutExercise.ShoulderTaps,
                WorkoutExercise.TricepsDips,
                WorkoutExercise.SitUps,
            ),
            exercisesWithImages,
        )
    }

    @Test
    fun newCatalogExercisesUseFallbackGuideIconsUntilArtworkExists() {
        val exercisesWithFallbacks = WorkoutExercise.entries
            .filter { it.guideVisual() == ExerciseGuideVisual.FallbackIcon }

        assertEquals(
            WorkoutExercise.entries.filter { it.guideImageRes() == null },
            exercisesWithFallbacks,
        )
    }
}
