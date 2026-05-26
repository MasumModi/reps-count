package com.repcount.app.domain.tracking

import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseRepCounterTest {
    @Test
    fun createsPushUpCounterFromHyphenatedExerciseName() {
        val counter = createExerciseRepCounter(exercise = "Push-ups", targetReps = 12)

        assertTrue(counter is PushUpRepCounter)
    }

    @Test
    fun createsPushUpCounterFromLegacyExerciseName() {
        val counter = createExerciseRepCounter(exercise = "Pushups", targetReps = 12)

        assertTrue(counter is PushUpRepCounter)
    }

    @Test
    fun defaultsUnknownExerciseToSquatCounter() {
        val counter = createExerciseRepCounter(exercise = "Unknown", targetReps = 12)

        assertTrue(counter is SquatRepCounter)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsExercisesWithoutRegisteredCounters() {
        createExerciseRepCounter(exercise = "Lunges", targetReps = 12)
    }
}
