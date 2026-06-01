package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutConfigTest {
    @Test
    fun defaultsToOneTargetSet() {
        val config = WorkoutConfig()

        assertEquals(WorkoutExercise.Squats.id, config.exerciseId)
        assertEquals(1, config.targetSets)
    }
}
