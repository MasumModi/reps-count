package com.repcount.app.ui.screens

import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutSession
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryScreenFilterTest {
    @Test
    fun weekFilterKeepsOnlySessionsFromCurrentWeek() {
        val nowMillis = timestamp(year = 2026, month = Calendar.JUNE, day = 4)
        val sessions = listOf(
            session(id = 1, startedAtMillis = timestamp(year = 2026, month = Calendar.JUNE, day = 1)),
            session(id = 2, startedAtMillis = timestamp(year = 2026, month = Calendar.MAY, day = 25)),
        )

        val filtered = filterHistorySessions(sessions, HistoryTimeFilter.Week, nowMillis)

        assertEquals(listOf(1L), filtered.map { it.id })
    }

    @Test
    fun monthFilterKeepsOnlySessionsFromCurrentMonth() {
        val nowMillis = timestamp(year = 2026, month = Calendar.JUNE, day = 20)
        val sessions = listOf(
            session(id = 1, startedAtMillis = timestamp(year = 2026, month = Calendar.JUNE, day = 1)),
            session(id = 2, startedAtMillis = timestamp(year = 2026, month = Calendar.MAY, day = 31)),
        )

        val filtered = filterHistorySessions(sessions, HistoryTimeFilter.Month, nowMillis)

        assertEquals(listOf(1L), filtered.map { it.id })
    }

    @Test
    fun yearFilterKeepsOnlySessionsFromCurrentYear() {
        val nowMillis = timestamp(year = 2026, month = Calendar.DECEMBER, day = 31)
        val sessions = listOf(
            session(id = 1, startedAtMillis = timestamp(year = 2026, month = Calendar.JANUARY, day = 1)),
            session(id = 2, startedAtMillis = timestamp(year = 2025, month = Calendar.DECEMBER, day = 31)),
        )

        val filtered = filterHistorySessions(sessions, HistoryTimeFilter.Year, nowMillis)

        assertEquals(listOf(1L), filtered.map { it.id })
    }

    private fun session(id: Long, startedAtMillis: Long): WorkoutSession {
        return WorkoutSession(
            id = id,
            exerciseId = WorkoutExercise.Squats.id,
            startedAtMillis = startedAtMillis,
            endedAtMillis = startedAtMillis + 60_000L,
            targetReps = 12,
            targetSets = 1,
            restSeconds = 60,
            setReps = listOf(12),
            audioCues = true,
            calories = 25,
        )
    }

    private fun timestamp(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
