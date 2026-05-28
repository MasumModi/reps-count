package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Test

class CompletedWorkoutTest {
    @Test
    fun adjustedTotalAddsMissedRepsToFinalSet() {
        val workout = workout(setReps = listOf(10, 8))

        val adjusted = workout.withAdjustedTotalReps(21)

        assertEquals(listOf(10, 11), adjusted.setReps)
        assertEquals(21, adjusted.totalReps)
        assertEquals(44, adjusted.calories)
    }

    @Test
    fun adjustedTotalRemovesExtraRepsFromLaterSetsFirst() {
        val workout = workout(setReps = listOf(12, 12, 10))

        val adjusted = workout.withAdjustedTotalReps(25)

        assertEquals(listOf(12, 12, 1), adjusted.setReps)
        assertEquals(25, adjusted.totalReps)
    }

    @Test
    fun adjustedTotalDoesNotSaveNegativeReps() {
        val workout = workout(setReps = listOf(4))

        val adjusted = workout.withAdjustedTotalReps(-3)

        assertEquals(listOf(0), adjusted.setReps)
        assertEquals(0, adjusted.totalReps)
    }

    @Test
    fun adjustedTotalHandlesWorkoutWithoutSetBreakdown() {
        val workout = workout(setReps = emptyList())

        val adjusted = workout.withAdjustedTotalReps(7)

        assertEquals(listOf(7), adjusted.setReps)
        assertEquals(7, adjusted.totalReps)
    }

    private fun workout(setReps: List<Int>): CompletedWorkout {
        return CompletedWorkout(
            config = WorkoutConfig(targetReps = 12, targetSets = setReps.size.coerceAtLeast(1)),
            startedAtMillis = 1_000L,
            endedAtMillis = 61_000L,
            setReps = setReps,
        )
    }
}
