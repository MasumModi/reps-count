package com.repcount.app.domain.profile

import com.repcount.app.domain.workout.WorkoutSession
import java.util.Calendar
import kotlin.math.roundToInt

data class ProfileStats(
    val totalWorkouts: Int,
    val totalReps: Int,
    val totalCalories: Int,
    val totalDurationSeconds: Long,
    val averageWorkoutSeconds: Long,
    val currentStreakDays: Int,
    val workoutsThisWeek: Int,
    val bestSetReps: Int,
    val bestWorkoutReps: Int,
    val momentumScore: Int,
    val consistencyScore: Int,
    val volumeScore: Int,
    val recencyScore: Int,
    val topExercise: String?,
    val focusArea: String,
    val recentSessions: List<WorkoutSession>,
)

object ProfileStatsCalculator {
    private const val DayMillis = 24L * 60L * 60L * 1000L

    fun calculate(
        sessions: List<WorkoutSession>,
        nowMillis: Long = System.currentTimeMillis(),
    ): ProfileStats {
        val sortedSessions = sessions.sortedByDescending { it.startedAtMillis }
        val todayStart = dayStart(nowMillis)
        val weekStart = todayStart - 6L * DayMillis
        val sessionsThisWeek = sortedSessions.filter { it.startedAtMillis >= weekStart }
        val activeDaysThisWeek = sessionsThisWeek.map { dayStart(it.startedAtMillis) }.toSet()
        val totalDurationSeconds = sortedSessions.sumOf { it.durationSeconds }
        val volumeScore = scoreByTarget(sessionsThisWeek.sumOf { it.totalReps }, target = 150)
        val consistencyScore = scoreByTarget(activeDaysThisWeek.size, target = 4)
        val recencyScore = recencyScore(sortedSessions.firstOrNull()?.startedAtMillis, todayStart)

        return ProfileStats(
            totalWorkouts = sortedSessions.size,
            totalReps = sortedSessions.sumOf { it.totalReps },
            totalCalories = sortedSessions.sumOf { it.calories },
            totalDurationSeconds = totalDurationSeconds,
            averageWorkoutSeconds = if (sortedSessions.isEmpty()) 0 else totalDurationSeconds / sortedSessions.size,
            currentStreakDays = currentStreakDays(sortedSessions, todayStart),
            workoutsThisWeek = sessionsThisWeek.size,
            bestSetReps = sortedSessions.maxOfOrNull { session -> session.setReps.maxOrNull() ?: 0 } ?: 0,
            bestWorkoutReps = sortedSessions.maxOfOrNull { it.totalReps } ?: 0,
            momentumScore = weightedScore(
                recency = recencyScore,
                consistency = consistencyScore,
                volume = volumeScore,
            ),
            consistencyScore = consistencyScore,
            volumeScore = volumeScore,
            recencyScore = recencyScore,
            topExercise = sortedSessions.topExercise(),
            focusArea = focusArea(
                hasSessions = sortedSessions.isNotEmpty(),
                activeDaysThisWeek = activeDaysThisWeek.size,
                bestSetReps = sortedSessions.maxOfOrNull { session -> session.setReps.maxOrNull() ?: 0 } ?: 0,
            ),
            recentSessions = sortedSessions.take(3),
        )
    }

    private fun List<WorkoutSession>.topExercise(): String? {
        return groupingBy { it.exerciseName }
            .eachCount()
            .maxWithOrNull(
                compareBy<Map.Entry<String, Int>> { it.value }
                    .thenByDescending { it.key },
            )
            ?.key
    }

    private fun scoreByTarget(value: Int, target: Int): Int {
        return ((value.coerceAtLeast(0) / target.toFloat()) * 100f)
            .roundToInt()
            .coerceIn(0, 100)
    }

    private fun weightedScore(
        recency: Int,
        consistency: Int,
        volume: Int,
    ): Int {
        if (recency == 0 && consistency == 0 && volume == 0) return 0
        return (recency * 0.4f + consistency * 0.35f + volume * 0.25f)
            .roundToInt()
            .coerceIn(0, 100)
    }

    private fun recencyScore(lastWorkoutAtMillis: Long?, todayStart: Long): Int {
        if (lastWorkoutAtMillis == null) return 0
        val lastWorkoutDay = dayStart(lastWorkoutAtMillis)
        val daysAgo = ((todayStart - lastWorkoutDay) / DayMillis).coerceAtLeast(0)
        return when (daysAgo) {
            0L -> 100
            1L -> 80
            2L -> 60
            in 3L..6L -> 40
            else -> 20
        }
    }

    private fun currentStreakDays(sessions: List<WorkoutSession>, todayStart: Long): Int {
        val activeDays = sessions.map { dayStart(it.startedAtMillis) }.toSet()
        var cursor = when {
            activeDays.contains(todayStart) -> todayStart
            activeDays.contains(todayStart - DayMillis) -> todayStart - DayMillis
            else -> return 0
        }
        var streak = 0
        while (activeDays.contains(cursor)) {
            streak += 1
            cursor -= DayMillis
        }
        return streak
    }

    private fun focusArea(
        hasSessions: Boolean,
        activeDaysThisWeek: Int,
        bestSetReps: Int,
    ): String {
        return when {
            !hasSessions -> "First Workout"
            activeDaysThisWeek < 2 -> "Consistency"
            bestSetReps < 10 -> "Rep Volume"
            else -> "Progression"
        }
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
}
