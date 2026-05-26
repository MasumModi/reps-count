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
    fun rejectsUnsupportedExercisesAndInvalidTargets() {
        val result = WorkoutRoutineValidator.validate(
            WorkoutRoutine(
                name = "Legs",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.Lunges.id,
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
