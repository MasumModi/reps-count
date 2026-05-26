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
import org.junit.Test

class WorkoutRepositoryTest {
    @Test
    fun savesWorkoutAndEmitsDomainSession() = runTest {
        val dao = FakeWorkoutDao()
        val repository = WorkoutRepository(dao)
        val workout = CompletedWorkout(
            config = WorkoutConfig(targetReps = 10, targetSets = 2, restSeconds = 45, audioCues = true),
            startedAtMillis = 1_000L,
            endedAtMillis = 181_000L,
            setReps = listOf(10, 9),
        )

        val id = repository.saveWorkout(workout)
        val sessions = repository.sessions.first()

        assertEquals(1L, id)
        assertEquals(1, sessions.size)
        assertEquals("Squats", sessions.first().exercise)
        assertEquals(19, sessions.first().totalReps)
        assertEquals(180, sessions.first().durationSeconds)
        assertEquals(listOf(10, 9), sessions.first().setReps)
    }

    @Test
    fun dashboardStatsUseOnlyTodayForLoad() {
        val now = 1_714_400_000_000L
        val today = session(start = now, reps = listOf(8, 8, 8))
        val older = session(start = now - 2L * 24L * 60L * 60L * 1000L, reps = listOf(20))

        val stats = WorkoutStatsCalculator.dashboardStats(listOf(today, older), nowMillis = now)

        assertEquals(24, stats.todayReps)
        assertEquals(1080, stats.todayLoad)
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
                    targetReps = 8,
                    targetSets = 2,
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
    }

    private fun session(start: Long, reps: List<Int>): WorkoutSession {
        return WorkoutSession(
            id = start,
            exercise = "Squats",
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
}

private class FakeWorkoutDao : WorkoutDao {
    private val sessions = MutableStateFlow<List<WorkoutSessionEntity>>(emptyList())
    private val routines = MutableStateFlow<List<WorkoutRoutineWithExercises>>(emptyList())
    private val routineEntities = mutableListOf<WorkoutRoutineEntity>()
    private val routineExerciseEntities = mutableListOf<RoutineExerciseEntity>()
    private var nextId = 1L
    private var nextRoutineId = 1L
    private var nextRoutineExerciseId = 1L

    override suspend fun insert(session: WorkoutSessionEntity): Long {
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

    override suspend fun insertRoutineExercises(exercises: List<RoutineExerciseEntity>) {
        routineExerciseEntities += exercises.map { it.copy(id = nextRoutineExerciseId++) }
        publishRoutines()
    }

    override fun observeRoutines(): Flow<List<WorkoutRoutineWithExercises>> = routines

    private fun publishRoutines() {
        routines.value = routineEntities.map { routine ->
            WorkoutRoutineWithExercises(
                routine = routine,
                exercises = routineExerciseEntities.filter { it.routineId == routine.id },
            )
        }
    }
}
