package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutConfigTest {
    @Test
    fun defaultsToOneTargetSet() {
        val config = WorkoutConfig()

        assertEquals(WorkoutExercise.Squats.id, config.exerciseId)
        assertEquals(1, config.targetSets)
        assertEquals(listOf(12), config.normalizedTargetRepsBySet)
    }

    @Test
    fun exposesPerSetTargetsAndLegacySummaryValues() {
        val config = WorkoutConfig(targetRepsBySet = listOf(12, 10, 8))

        assertEquals(listOf(12, 10, 8), config.normalizedTargetRepsBySet)
        assertEquals(12, config.targetReps)
        assertEquals(3, config.targetSets)
        assertEquals(12, config.targetRepsForSet(1))
        assertEquals(10, config.targetRepsForSet(2))
        assertEquals(8, config.targetRepsForSet(3))
    }

    @Test
    fun normalizesTargetListsForRuntimeUse() {
        val config = WorkoutConfig(targetRepsBySet = listOf(0, 60, 9, 8, 7, 6, 5, 4, 3, 2, 1))

        assertEquals(listOf(1, 50, 9, 8, 7, 6, 5, 4, 3, 2), config.normalizedTargetRepsBySet)
        assertEquals(2, config.targetRepsForSet(99))
    }

    @Test
    fun convertsUniformTargetsToPerSetTargets() {
        val config = WorkoutConfig(targetReps = 10, targetSets = 3)

        assertEquals(listOf(10, 10, 10), config.normalizedTargetRepsBySet)
    }
}
