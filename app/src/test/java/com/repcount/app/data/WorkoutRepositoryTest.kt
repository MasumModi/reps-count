package com.repcount.app.data

import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.domain.workout.WorkoutStatsCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class WorkoutRepositoryTest {
    @Test
    fun savesWorkoutAndEmitsDomainSession() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        val workout = CompletedWorkout(
            config = WorkoutConfig(targetRepsBySet = listOf(10, 8), restSeconds = 45, audioCues = true),
            startedAtMillis = 1_000L,
            endedAtMillis = 181_000L,
            setReps = listOf(10, 7),
        )

        val id = repository.saveWorkout(workout)
        val sessions = repository.sessions.first()

        assertEquals(1L, id)
        assertEquals(1, sessions.size)
        assertEquals(WorkoutExercise.Squats.id, sessions.first().exerciseId)
        assertEquals("Squats", sessions.first().exerciseName)
        assertEquals(17, sessions.first().totalReps)
        assertEquals(180, sessions.first().durationSeconds)
        assertEquals(listOf(10, 8), sessions.first().normalizedTargetRepsBySet)
        assertEquals(listOf(10, 7), sessions.first().setReps)
    }

    @Test
    fun failedWorkoutSavePropagatesAndDoesNotPublishSession() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        dao.failNextSessionInsert = true

        try {
            repository.saveWorkout(completedWorkout())
            fail("Expected workout save to fail")
        } catch (_: IllegalStateException) {
            assertEquals(emptyList<WorkoutSession>(), repository.sessions.first())
        }
    }

    @Test
    fun dashboardStatsUseOnlyTodayForRepCount() {
        val now = 1_714_400_000_000L
        val today = session(start = now, reps = listOf(8, 8, 8))
        val older = session(start = now - 2L * 24L * 60L * 60L * 1000L, reps = listOf(20))

        val stats = WorkoutStatsCalculator.dashboardStats(listOf(today, older), nowMillis = now)

        assertEquals(24, stats.todayReps)
        assertEquals(2, stats.sessionsThisWeek)
    }

    @Test
    fun savesRoutineAndEmitsOrderedDomainRoutine() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao, currentTimeMillis = { 10_000L })
        val routine = WorkoutRoutine(
            name = " Morning Set ",
            audioCues = false,
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.PushUps.id,
                    targetRepsBySet = listOf(12, 10, 8),
                    restSeconds = 45,
                ),
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 12,
                    targetSets = 3,
                    restSeconds = 60,
                ),
            ),
        )

        val id = repository.saveRoutine(routine)
        val routines = repository.routines.first()

        assertEquals(1L, id)
        assertEquals(1, routines.size)
        assertEquals("Morning Set", routines.first().name)
        assertEquals(false, routines.first().audioCues)
        assertEquals(listOf(WorkoutExercise.PushUps.id, WorkoutExercise.Squats.id), routines.first().exercises.map { it.exerciseId })
        assertEquals(listOf(12, 10, 8), routines.first().exercises.first().normalizedTargetRepsBySet)
    }

    @Test
    fun routineSaveRollsBackWhenExerciseInsertFails() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        val routine = WorkoutRoutine(
            name = "Starter",
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 10,
                    targetSets = 2,
                    restSeconds = 45,
                ),
            ),
        )
        dao.failNextRoutineExerciseInsert = true

        try {
            repository.saveRoutine(routine)
            fail("Expected routine save to fail")
        } catch (_: IllegalStateException) {
            assertEquals(emptyList<WorkoutRoutine>(), repository.routines.first())
            assertEquals(0, dao.savedRoutineExerciseCount)
        }
    }

    @Test
    fun deletesRoutineAndItsExercises() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        val routine = WorkoutRoutine(
            name = "Starter",
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 10,
                    targetSets = 2,
                    restSeconds = 45,
                ),
            ),
        )
        val id = repository.saveRoutine(routine)

        val deleted = repository.deleteRoutine(id)
        val routines = repository.routines.first()

        assertEquals(true, deleted)
        assertEquals(emptyList<WorkoutRoutine>(), routines)
        assertEquals(0, dao.savedRoutineExerciseCount)
    }

    @Test
    fun deletingRoutineLeavesOtherRoutinesIntact() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        val firstId = repository.saveRoutine(routine(name = "First"))
        repository.saveRoutine(routine(name = "Second"))

        val deleted = repository.deleteRoutine(firstId)
        val routines = repository.routines.first()

        assertEquals(true, deleted)
        assertEquals(listOf("Second"), routines.map { it.name })
        assertEquals(1, dao.savedRoutineExerciseCount)
    }

    @Test
    fun failedRoutineDeletePropagatesAndLeavesRoutineIntact() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        val id = repository.saveRoutine(routine(name = "Starter"))
        dao.failNextRoutineDelete = true

        try {
            repository.deleteRoutine(id)
            fail("Expected routine delete to fail")
        } catch (_: IllegalStateException) {
            assertEquals(listOf("Starter"), repository.routines.first().map { it.name })
            assertEquals(1, dao.savedRoutineExerciseCount)
        }
    }

    @Test
    fun deletingMissingRoutineReturnsFalse() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)

        val deleted = repository.deleteRoutine(42L)

        assertEquals(false, deleted)
    }

    @Test
    fun deletesAllWorkoutSessionsAndRoutines() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        repository.saveWorkout(completedWorkout())
        repository.saveRoutine(routine(name = "Starter"))

        val result = repository.deleteAllWorkoutData()

        assertEquals(1, result.deletedSessions)
        assertEquals(1, result.deletedRoutines)
        assertEquals(emptyList<WorkoutSession>(), repository.sessions.first())
        assertEquals(emptyList<WorkoutRoutine>(), repository.routines.first())
        assertEquals(0, dao.savedRoutineExerciseCount)
    }

    private fun session(start: Long, reps: List<Int>): WorkoutSession {
        return WorkoutSession(
            id = start,
            exerciseId = WorkoutExercise.Squats.id,
            startedAtMillis = start,
            endedAtMillis = start + 60_000L,
            targetReps = 12,
            targetSets = reps.size,
            restSeconds = 60,
            setReps = reps,
            audioCues = true,
            calories = 42,
        )
    }

    private fun routine(name: String): WorkoutRoutine {
        return WorkoutRoutine(
            name = name,
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 10,
                    targetSets = 2,
                    restSeconds = 45,
                ),
            ),
        )
    }

    private fun completedWorkout(): CompletedWorkout {
        return CompletedWorkout(
            config = WorkoutConfig(targetRepsBySet = listOf(10), restSeconds = 45),
            startedAtMillis = 1_000L,
            endedAtMillis = 61_000L,
            setReps = listOf(10),
        )
    }
}

private class FakeWorkoutDao : WorkoutDao() {
    private val sessions = MutableStateFlow<List<WorkoutSessionEntity>>(emptyList())
    private val routines = MutableStateFlow<List<WorkoutRoutineWithExercises>>(emptyList())
    private val routineEntities = mutableListOf<WorkoutRoutineEntity>()
    private val routineExerciseEntities = mutableListOf<RoutineExerciseEntity>()
    private var nextId = 1L
    private var nextRoutineId = 1L
    private var nextRoutineExerciseId = 1L

    val savedRoutineExerciseCount: Int
        get() = routineExerciseEntities.size

    var failNextRoutineExerciseInsert: Boolean = false
    var failNextRoutineDelete: Boolean = false
    var failNextSessionInsert: Boolean = false

    override suspend fun insert(session: WorkoutSessionEntity): Long {
        if (failNextSessionInsert) {
            failNextSessionInsert = false
            throw IllegalStateException("Session insert failed")
        }
        val id = nextId++
        sessions.value = listOf(session.copy(id = id)) + sessions.value
        return id
    }

    override fun observeSessions(): Flow<List<WorkoutSessionEntity>> = sessions

    override suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long {
        val id = nextRoutineId++
        routineEntities.add(0, routine.copy(id = id))
        publishRoutines()
        return id
    }

    override suspend fun insertRoutineWithExercises(
        routine: WorkoutRoutineEntity,
        exercises: List<RoutineExerciseEntity>,
    ): Long {
        val routineSnapshot = routineEntities.toList()
        val exerciseSnapshot = routineExerciseEntities.toList()
        val nextRoutineIdSnapshot = nextRoutineId
        val nextRoutineExerciseIdSnapshot = nextRoutineExerciseId
        return try {
            super.insertRoutineWithExercises(routine, exercises)
        } catch (error: Throwable) {
            routineEntities.clear()
            routineEntities += routineSnapshot
            routineExerciseEntities.clear()
            routineExerciseEntities += exerciseSnapshot
            nextRoutineId = nextRoutineIdSnapshot
            nextRoutineExerciseId = nextRoutineExerciseIdSnapshot
            publishRoutines()
            throw error
        }
    }

    override suspend fun insertRoutineExercises(exercises: List<RoutineExerciseEntity>) {
        if (failNextRoutineExerciseInsert) {
            failNextRoutineExerciseInsert = false
            throw IllegalStateException("Routine exercise insert failed")
        }
        routineExerciseEntities += exercises.map { it.copy(id = nextRoutineExerciseId++) }
        publishRoutines()
    }

    override fun observeRoutines(): Flow<List<WorkoutRoutineWithExercises>> = routines

    override suspend fun deleteRoutineById(routineId: Long): Int {
        if (failNextRoutineDelete) {
            failNextRoutineDelete = false
            throw IllegalStateException("Routine delete failed")
        }
        val removed = routineEntities.removeAll { it.id == routineId }
        if (!removed) return 0
        routineExerciseEntities.removeAll { it.routineId == routineId }
        publishRoutines()
        return 1
    }

    override suspend fun deleteAllSessions(): Int {
        val deleted = sessions.value.size
        sessions.value = emptyList()
        return deleted
    }

    override suspend fun deleteAllRoutines(): Int {
        val deleted = routineEntities.size
        routineEntities.clear()
        routineExerciseEntities.clear()
        publishRoutines()
        return deleted
    }

    private fun publishRoutines() {
        routines.value = routineEntities.map { routine ->
            WorkoutRoutineWithExercises(
                routine = routine,
                exercises = routineExerciseEntities.filter { it.routineId == routine.id },
            )
        }
    }
}
