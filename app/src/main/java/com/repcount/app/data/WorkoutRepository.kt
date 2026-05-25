package com.repcount.app.data

import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.WorkoutSession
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
