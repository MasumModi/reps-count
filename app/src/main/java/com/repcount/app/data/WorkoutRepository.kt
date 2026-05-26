package com.repcount.app.data

import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutRoutineValidator
import com.repcount.app.domain.workout.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkoutRepository(
    private val dao: WorkoutDao,
    private val currentTimeMillis: () -> Long = { System.currentTimeMillis() },
) {
    val sessions: Flow<List<WorkoutSession>> = dao.observeSessions().map { entities ->
        entities.map { it.toDomain() }
    }

    val routines: Flow<List<WorkoutRoutine>> = dao.observeRoutines().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun saveWorkout(workout: CompletedWorkout): Long {
        return dao.insert(workout.toEntity())
    }

    suspend fun saveRoutine(routine: WorkoutRoutine): Long {
        val validation = WorkoutRoutineValidator.validate(routine)
        require(validation.isValid) { "Routine is invalid: ${validation.errors}" }
        val routineId = dao.insertRoutine(
            WorkoutRoutineEntity(
                name = routine.name.trim(),
                audioCues = routine.audioCues,
                createdAtMillis = currentTimeMillis(),
            ),
        )
        dao.insertRoutineExercises(
            routine.exercises.mapIndexed { index, exercise ->
                exercise.toEntity(routineId = routineId, sortIndex = index)
            },
        )
        return routineId
    }

    suspend fun deleteRoutine(routineId: Long): Boolean {
        return dao.deleteRoutine(routineId) > 0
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

private fun WorkoutRoutineWithExercises.toDomain(): WorkoutRoutine {
    return WorkoutRoutine(
        id = routine.id,
        name = routine.name,
        audioCues = routine.audioCues,
        exercises = exercises
            .sortedBy { it.sortIndex }
            .map {
                RoutineExerciseConfig(
                    exerciseId = it.exerciseId,
                    targetReps = it.targetReps,
                    targetSets = it.targetSets,
                    restSeconds = it.restSeconds,
                )
            },
    )
}

private fun RoutineExerciseConfig.toEntity(routineId: Long, sortIndex: Int): RoutineExerciseEntity {
    return RoutineExerciseEntity(
        routineId = routineId,
        sortIndex = sortIndex,
        exerciseId = exerciseId,
        targetReps = targetReps,
        targetSets = targetSets,
        restSeconds = restSeconds,
    )
}
