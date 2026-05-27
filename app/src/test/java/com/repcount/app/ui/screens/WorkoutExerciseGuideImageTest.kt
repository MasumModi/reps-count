package com.repcount.app.ui.screens

import com.repcount.app.domain.workout.WorkoutExercise
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutExerciseGuideImageTest {
    @Test
    fun aiSupportedExercisesHaveGuideImages() {
        val missingGuideImages = WorkoutExercise.entries
            .filter { it.aiTrackingSupported && it.guideImageRes() == null }
            .map { it.displayName }

        assertTrue("Missing guide images for: $missingGuideImages", missingGuideImages.isEmpty())
    }
}
