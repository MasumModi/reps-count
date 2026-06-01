package com.repcount.app.ui.screens

import com.repcount.app.domain.workout.ExerciseCategory
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSetupStateTest {
    @Test
    fun quickStartConfigUsesStableExerciseIdAndCurrentSettings() {
        val state = WorkoutSetupState(WorkoutConfig())

        state.selectedExercise = WorkoutExercise.PushUps
        state.targetRepsBySet = listOf(12, 10, 8)
        state.restSeconds = 75
        state.audioCues = false

        val config = state.quickStartConfig

        assertEquals(WorkoutExercise.PushUps.id, config.exerciseId)
        assertEquals(listOf(12, 10, 8), config.normalizedTargetRepsBySet)
        assertEquals(12, config.targetReps)
        assertEquals(3, config.targetSets)
        assertEquals(75, config.restSeconds)
        assertEquals(false, config.audioCues)
    }

    @Test
    fun selectingFilterMovesSelectionToSupportedExerciseWhenCurrentExerciseIsHidden() {
        val state = WorkoutSetupState(WorkoutConfig(exerciseId = WorkoutExercise.PushUps.id))

        state.selectQuickStartFilter("category:${ExerciseCategory.Legs.name}")

        assertEquals(ExerciseCategory.Legs, state.selectedExercise.category)
        assertTrue(state.selectedExercise.aiTrackingSupported)
    }

    @Test
    fun clearRoutineDraftKeepsSharedWorkoutSettings() {
        val state = WorkoutSetupState(WorkoutConfig(targetRepsBySet = listOf(9, 7), restSeconds = 45, audioCues = false))
        state.routineName = "Strength"
        state.draftExercises = listOf(
            RoutineExerciseConfig(
                exerciseId = WorkoutExercise.Squats.id,
                targetRepsBySet = listOf(10, 8),
                restSeconds = 60,
            ),
        )

        state.clearRoutineDraft()

        assertEquals("", state.routineName)
        assertTrue(state.draftExercises.isEmpty())
        assertEquals(listOf(9, 7), state.targetRepsBySet)
        assertEquals(45, state.restSeconds)
        assertEquals(false, state.audioCues)
    }
}
