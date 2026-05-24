package com.repcount.app.data

import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkoutRepository(private val dao: WorkoutDao) {
    val sessions: Flow<List<WorkoutSession>> = dao.observeSessions().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun saveWorkout(workout: CompletedWorkout): Long {
        return dao.insert(workout.toEntity())
    }
}

fun CompletedWorkout.toEntity(): WorkoutSessionEntity {
    return WorkoutSessionEntity(
        exercise = config.exercise,
        startedAtMillis = startedAtMillis,
        endedAtMillis = endedAtMillis,
        targetReps = config.targetReps,
        targetSets = config.targetSets,
        restSeconds = config.restSeconds,
        setRepsCsv = setReps.joinToString(","),
        audioCues = config.audioCues,
        calories = calories,
    )
}

fun WorkoutSessionEntity.toDomain(): WorkoutSession {
    return WorkoutSession(
        id = id,
        exercise = exercise,
        startedAtMillis = startedAtMillis,
        endedAtMillis = endedAtMillis,
        targetReps = targetReps,
        targetSets = targetSets,
        restSeconds = restSeconds,
        setReps = setRepsCsv.split(",").mapNotNull { it.toIntOrNull() },
        audioCues = audioCues,
        calories = calories,
    )
}

object WorkoutStatsCalculator {
    fun dashboardStats(sessions: List<WorkoutSession>, nowMillis: Long = System.currentTimeMillis()): DashboardStats {
        val today = dayStart(nowMillis)
        val week = today - 6L * 24L * 60L * 60L * 1000L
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
            cursor -= 24L * 60L * 60L * 1000L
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
}
