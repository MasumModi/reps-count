package com.repcount.app.domain.workout

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutStatsCalculatorTest {
    @Test
    fun exerciseRepTotalsAccumulateSessionsByExercise() {
        val sessions = listOf(
            session(id = 1, exercise = WorkoutExercise.PushUps, start = 3_000L, reps = listOf(12)),
            session(id = 2, exercise = WorkoutExercise.Squats, start = 4_000L, reps = listOf(20)),
            session(id = 3, exercise = WorkoutExercise.PushUps, start = 5_000L, reps = listOf(12)),
            session(id = 4, exercise = WorkoutExercise.PushUps, start = 6_000L, reps = listOf(12)),
        )

        val totals = WorkoutStatsCalculator.exerciseRepTotals(sessions)

        assertEquals(
            listOf(
                ExerciseRepTotal(
                    exerciseId = WorkoutExercise.PushUps.id,
                    totalReps = 36,
                    workoutCount = 3,
                    lastPerformedAtMillis = 6_000L,
                ),
                ExerciseRepTotal(
                    exerciseId = WorkoutExercise.Squats.id,
                    totalReps = 20,
                    workoutCount = 1,
                    lastPerformedAtMillis = 4_000L,
                ),
            ),
            totals,
        )
    }

    @Test
    fun exerciseRepTotalsIgnoreZeroRepSessions() {
        val totals = WorkoutStatsCalculator.exerciseRepTotals(
            listOf(
                session(id = 1, exercise = WorkoutExercise.PushUps, start = 3_000L, reps = emptyList()),
                session(id = 2, exercise = WorkoutExercise.Squats, start = 4_000L, reps = listOf(0)),
            ),
        )

        assertEquals(emptyList<ExerciseRepTotal>(), totals)
    }

    private fun session(
        id: Long,
        exercise: WorkoutExercise,
        start: Long,
        reps: List<Int>,
    ): WorkoutSession {
        return WorkoutSession(
            id = id,
            exerciseId = exercise.id,
            startedAtMillis = start,
            endedAtMillis = start + 60_000L,
            targetRepsBySet = listOf(12),
            restSeconds = 60,
            setReps = reps,
            audioCues = true,
            calories = 42,
        )
    }
}
