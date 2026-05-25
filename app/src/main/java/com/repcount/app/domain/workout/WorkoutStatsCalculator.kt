package com.repcount.app.domain.workout

import java.util.Calendar

object WorkoutStatsCalculator {
    fun dashboardStats(
        sessions: List<WorkoutSession>,
        nowMillis: Long = System.currentTimeMillis(),
    ): DashboardStats {
        val today = dayStart(nowMillis)
        val week = today - 6L * DayMillis
        val todaySessions = sessions.filter { it.startedAtMillis >= today }
        val thisWeek = sessions.filter { it.startedAtMillis >= week }
        val activeDays = thisWeek.map { dayStart(it.startedAtMillis) }.toSet()
        val todayReps = todaySessions.sumOf { it.totalReps }
        return DashboardStats(
            todayLoad = todayReps * 45,
            todayReps = todayReps,
            streakDays = calculateStreak(activeDays, today),
            sessionsThisWeek = thisWeek.size,
        )
    }

    private fun calculateStreak(activeDays: Set<Long>, todayStart: Long): Int {
        var streak = 0
        var cursor = todayStart
        while (activeDays.contains(cursor)) {
            streak += 1
            cursor -= DayMillis
        }
        return streak.coerceAtLeast(if (activeDays.isNotEmpty()) 1 else 0)
    }

    private fun dayStart(millis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private const val DayMillis = 24L * 60L * 60L * 1000L
}
