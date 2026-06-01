package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutRoutineValidatorTest {
    @Test
    fun acceptsRoutineWithSupportedExercisesAndValidTargets() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Starter",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.Squats.id,
                        targetReps = 12,
                        targetSets = 3,
                        restSeconds = 60,
                    ),
                ),
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun acceptsRoutineWithTricepsDipsAfterCounterRegistration() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Arms",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.TricepsDips.id,
                        targetReps = 10,
                        targetSets = 3,
                        restSeconds = 60,
                    ),
                ),
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun acceptsRoutineWithShoulderTapsAfterCounterRegistration() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Shoulders",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.ShoulderTaps.id,
                        targetReps = 20,
                        targetSets = 3,
                        restSeconds = 45,
                    ),
                ),
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun acceptsRoutineWithSupermanRaisesAfterCounterRegistration() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Back",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.SupermanRaises.id,
                        targetReps = 12,
                        targetSets = 3,
                        restSeconds = 45,
                    ),
                ),
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun acceptsRoutineWithSitUpsAfterCounterRegistration() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Core",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.SitUps.id,
                        targetReps = 10,
                        targetSets = 3,
                        restSeconds = 60,
                    ),
                ),
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun acceptsEveryCatalogExerciseAfterCounterRegistration() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Full Catalog",
                exercises = WorkoutExercise.entries.map { exercise ->
                    RoutineExerciseConfig(
                        exerciseId = exercise.id,
                        targetReps = 10,
                        targetSets = 3,
                        restSeconds = 60,
                    )
                },
            ),
        )

        assertTrue(result.isValid)
    }

    @Test
    fun rejectsEmptyRoutineAndBlankName() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = " ",
                exercises = emptyList(),
            ),
        )

        assertEquals(
            setOf(
                WorkoutRoutineValidationError.BlankName,
                WorkoutRoutineValidationError.EmptyRoutine,
            ),
            result.errors,
        )
    }

    @Test
    fun rejectsUnknownExerciseIdsAndInvalidTargets() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Legs",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = "unknown",
                        targetReps = 0,
                        targetSets = 11,
                        restSeconds = 5,
                    ),
                ),
            ),
        )

        assertEquals(
            setOf(
                WorkoutRoutineValidationError.UnsupportedExercise,
                WorkoutRoutineValidationError.InvalidReps,
                WorkoutRoutineValidationError.InvalidSets,
                WorkoutRoutineValidationError.InvalidRest,
            ),
            result.errors,
        )
    }
}
