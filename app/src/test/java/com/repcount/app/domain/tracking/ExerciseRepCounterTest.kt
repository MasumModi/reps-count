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
    fun createsShoulderTapCounterFromCatalogExerciseName() {
        val counter = createExerciseRepCounter(exercise = "Shoulder Taps", targetReps = 12)

        assertTrue(counter is ShoulderTapRepCounter)
    }

    @Test
    fun createsSupermanRaiseCounterFromCatalogExerciseName() {
        val counter = createExerciseRepCounter(exercise = "Superman Raises", targetReps = 12)

        assertTrue(counter is SupermanRaiseRepCounter)
    }

    @Test
    fun createsTricepsDipCounterFromCatalogExerciseName() {
        val counter = createExerciseRepCounter(exercise = "Triceps Dips", targetReps = 12)

        assertTrue(counter is TricepsDipRepCounter)
    }

    @Test
    fun createsSitUpCounterFromCatalogExerciseName() {
        val counter = createExerciseRepCounter(exercise = "Sit-ups", targetReps = 12)

        assertTrue(counter is SitUpRepCounter)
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
