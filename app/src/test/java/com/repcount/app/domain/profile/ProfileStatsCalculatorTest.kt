package com.repcount.app.domain.profile

import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.domain.workout.WorkoutExercise
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileStatsCalculatorTest {
    @Test
    fun emptySessionsReturnEmptyProfileStats() {
        val stats = ProfileStatsCalculator.calculate(emptyList(), nowMillis = dayStart(2026, Calendar.MAY, 24) + Noon)

        assertEquals(0, stats.totalWorkouts)
        assertEquals(0, stats.totalReps)
        assertEquals(0, stats.currentStreakDays)
        assertEquals(0, stats.momentumScore)
        assertEquals("First Workout", stats.focusArea)
        assertNull(stats.topExercise)
        assertEquals(emptyList<WorkoutSession>(), stats.recentSessions)
    }

    @Test
    fun calculatesWorkoutTotalsAndRecentSessionsFromCompletedSessions() {
        val today = dayStart(2026, Calendar.MAY, 24)
        val sessions = listOf(
            session(id = 1, exerciseId = WorkoutExercise.Squats.id, start = today + Noon, setReps = listOf(12, 10), calories = 80),
            session(id = 2, exerciseId = WorkoutExercise.PushUps.id, start = today - DayMillis + Noon, setReps = listOf(18), calories = 45),
            session(id = 3, exerciseId = WorkoutExercise.Squats.id, start = today - (3L * DayMillis) + Noon, setReps = listOf(8, 8), calories = 35),
        )

        val stats = ProfileStatsCalculator.calculate(sessions, nowMillis = today + Noon)

        assertEquals(3, stats.totalWorkouts)
        assertEquals(56, stats.totalReps)
        assertEquals(160, stats.totalCalories)
        assertEquals(2, stats.currentStreakDays)
        assertEquals(3, stats.workoutsThisWeek)
        assertEquals(18, stats.bestSetReps)
        assertEquals(22, stats.bestWorkoutReps)
        assertEquals("Squats", stats.topExercise)
        assertEquals(listOf(1L, 2L, 3L), stats.recentSessions.map { it.id })
    }

    @Test
    fun keepsStreakAliveWhenLastWorkoutWasYesterday() {
        val today = dayStart(2026, Calendar.MAY, 24)
        val sessions = listOf(
            session(id = 1, start = today - DayMillis + Noon, setReps = listOf(10)),
            session(id = 2, start = today - (2L * DayMillis) + Noon, setReps = listOf(10)),
        )

        val stats = ProfileStatsCalculator.calculate(sessions, nowMillis = today + Noon)

        assertEquals(2, stats.currentStreakDays)
        assertEquals(80, stats.recencyScore)
    }

    private fun session(
        id: Long,
        exerciseId: String = WorkoutExercise.Squats.id,
        start: Long,
        setReps: List<Int>,
        calories: Int = 40,
    ): WorkoutSession {
        return WorkoutSession(
            id = id,
            exerciseId = exerciseId,
            startedAtMillis = start,
            endedAtMillis = start + 60_000L,
            targetReps = 12,
            targetSets = setReps.size,
            restSeconds = 60,
            setReps = setReps,
            audioCues = true,
            calories = calories,
        )
    }

    private fun dayStart(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private companion object {
        const val DayMillis = 24L * 60L * 60L * 1000L
        const val Noon = 12L * 60L * 60L * 1000L
    }
}
