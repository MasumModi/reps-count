package com.repcount.app.ui

import com.repcount.app.data.RoutineExerciseEntity
import com.repcount.app.data.WorkoutDao
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.data.WorkoutRoutineEntity
import com.repcount.app.data.WorkoutRoutineWithExercises
import com.repcount.app.data.WorkoutSessionEntity
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.ui.screens.HistoryTimeFilter
import com.repcount.app.ui.screens.filterHistorySessions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutWorkflowIntegrationTest {
    @Test
    fun completedWorkoutSaveReturnsHomeAndFeedsHistory() = runTest {
        val clock = TestClock(1_714_435_200_000L)
        val repository = WorkoutRepository(WorkflowWorkoutDao())
        val appState = RepCountAppState(clock::now)
        val appActions = RepCountAppActions(
            appState = appState,
            scope = this,
            persistPersonalProfile = {},
            markFirstRunComplete = {},
            persistRoutine = {},
            removeRoutine = {},
            persistCompletedWorkout = { repository.saveWorkout(it) },
            deleteAllWorkoutData = { repository.deleteAllWorkoutData() },
            clearPersonalProfile = {},
        )

        appState.startSingleWorkout(
            WorkoutConfig(
                exerciseId = WorkoutExercise.PushUps.id,
                targetRepsBySet = listOf(8, 6),
                restSeconds = 45,
                audioCues = false,
            ),
        )
        appState.completeSet(7)
        appState.continueAfterRest()
        clock.currentTimeMillis += 60_000L
        appState.completeSet(8)

        val completedWorkout = appState.completedWorkout
        assertNotNull(completedWorkout)
        assertEquals(AppRoute.Summary, appState.destination)
        assertEquals(listOf(7, 8), completedWorkout?.setReps)

        appActions.saveCompletedWorkout(checkNotNull(completedWorkout))
        assertEquals(SummarySaveState.Saving, appState.summarySaveState)
        advanceUntilIdle()

        val sessions = repository.sessions.first()
        appState.goHistory()
        val contentState = appState.contentState(
            firstRunComplete = true,
            personalProfile = PersonalProfile(),
            sessions = sessions,
            routines = emptyList(),
        )
        val visibleHistorySessions = filterHistorySessions(
            sessions = contentState.history.sessions,
            filter = HistoryTimeFilter.Week,
            nowMillis = clock.now(),
        )

        assertEquals(AppRoute.History, appState.destination)
        assertEquals(SummarySaveState.Saved, appState.summarySaveState)
        assertEquals(1, visibleHistorySessions.size)
        assertEquals(WorkoutExercise.PushUps.id, visibleHistorySessions.single().exerciseId)
        assertEquals(listOf(8, 6), visibleHistorySessions.single().normalizedTargetRepsBySet)
        assertEquals(15, visibleHistorySessions.single().totalReps)
        assertEquals(60, visibleHistorySessions.single().durationSeconds)
        assertEquals(false, visibleHistorySessions.single().audioCues)
    }

    @Test
    fun routineCreateStartDeleteAndInvalidRoutineHandling() = runTest {
        val repository = WorkoutRepository(
            dao = WorkflowWorkoutDao(),
            currentTimeMillis = { 2_000L },
        )
        val appState = RepCountAppState()
        val appActions = RepCountAppActions(
            appState = appState,
            scope = this,
            persistPersonalProfile = {},
            markFirstRunComplete = {},
            persistRoutine = { repository.saveRoutine(it) },
            removeRoutine = { repository.deleteRoutine(it.id) },
            persistCompletedWorkout = { repository.saveWorkout(it) },
            deleteAllWorkoutData = { repository.deleteAllWorkoutData() },
            clearPersonalProfile = {},
        )
        val routine = WorkoutRoutine(
            name = " Morning strength ",
            audioCues = false,
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 12,
                    targetSets = 1,
                    restSeconds = 45,
                ),
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.PushUps.id,
                    targetReps = 8,
                    targetSets = 1,
                    restSeconds = 60,
                ),
            ),
        )

        appActions.saveRoutine(routine)
        advanceUntilIdle()

        val savedRoutine = repository.routines.first().single()
        assertEquals(1L, savedRoutine.id)
        assertEquals("Morning strength", savedRoutine.name)
        assertEquals(false, savedRoutine.audioCues)
        assertEquals(listOf(WorkoutExercise.Squats.id, WorkoutExercise.PushUps.id), savedRoutine.exercises.map { it.exerciseId })

        appState.startRoutine(savedRoutine)
        assertEquals(AppRoute.Tracking, appState.destination)
        assertEquals(WorkoutExercise.Squats.id, appState.workoutConfig.exerciseId)
        assertEquals(false, appState.workoutConfig.audioCues)

        appState.completeSet(12)
        appState.finishSummary()

        assertEquals(AppRoute.Tracking, appState.destination)
        assertEquals(WorkoutExercise.PushUps.id, appState.workoutConfig.exerciseId)
        assertEquals(8, appState.workoutConfig.targetReps)
        assertEquals(false, appState.workoutConfig.audioCues)

        appActions.deleteRoutine(savedRoutine)
        advanceUntilIdle()
        assertEquals(emptyList<WorkoutRoutine>(), repository.routines.first())

        try {
            repository.saveRoutine(
                WorkoutRoutine(
                    name = " ",
                    exercises = listOf(
                        RoutineExerciseConfig(
                            exerciseId = WorkoutExercise.Lunges.id,
                            targetReps = 0,
                            targetSets = 11,
                            restSeconds = 5,
                        ),
                    ),
                ),
            )
            fail("Expected invalid routine to be rejected")
        } catch (_: IllegalArgumentException) {
            assertEquals(emptyList<WorkoutRoutine>(), repository.routines.first())
        }
    }

    @Test
    fun localDataDeleteActionClearsWorkoutDataAndReportsCompletion() = runTest {
        val repository = WorkoutRepository(WorkflowWorkoutDao())
        val appState = RepCountAppState()
        var clearedProfile = false
        val appActions = RepCountAppActions(
            appState = appState,
            scope = this,
            persistPersonalProfile = {},
            markFirstRunComplete = {},
            persistRoutine = { repository.saveRoutine(it) },
            removeRoutine = { repository.deleteRoutine(it.id) },
            persistCompletedWorkout = { repository.saveWorkout(it) },
            deleteAllWorkoutData = { repository.deleteAllWorkoutData() },
            clearPersonalProfile = { clearedProfile = true },
        )
        repository.saveWorkout(
            CompletedWorkout(
                config = WorkoutConfig(),
                startedAtMillis = 1_000L,
                endedAtMillis = 61_000L,
                setReps = listOf(12),
            ),
        )
        appActions.saveRoutine(
            WorkoutRoutine(
                name = "Starter",
                exercises = listOf(
                    RoutineExerciseConfig(
                        exerciseId = WorkoutExercise.Squats.id,
                        targetReps = 12,
                        targetSets = 1,
                        restSeconds = 60,
                    ),
                ),
            ),
        )
        advanceUntilIdle()

        appActions.deleteLocalData()
        assertEquals(LocalDataDeleteState.Deleting, appState.localDataDeleteState)
        advanceUntilIdle()

        assertEquals(LocalDataDeleteState.Deleted, appState.localDataDeleteState)
        assertEquals(true, clearedProfile)
        assertEquals(emptyList<WorkoutSession>(), repository.sessions.first())
        assertEquals(emptyList<WorkoutRoutine>(), repository.routines.first())
    }

    private class TestClock(
        var currentTimeMillis: Long,
    ) {
        fun now(): Long = currentTimeMillis
    }
}

private class WorkflowWorkoutDao : WorkoutDao() {
    private val sessions = MutableStateFlow<List<WorkoutSessionEntity>>(emptyList())
    private val routines = MutableStateFlow<List<WorkoutRoutineWithExercises>>(emptyList())
    private val routineEntities = mutableListOf<WorkoutRoutineEntity>()
    private val routineExerciseEntities = mutableListOf<RoutineExerciseEntity>()
    private var nextSessionId = 1L
    private var nextRoutineId = 1L
    private var nextRoutineExerciseId = 1L

    override suspend fun insert(session: WorkoutSessionEntity): Long {
        val id = nextSessionId++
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

    override suspend fun deleteRoutineById(routineId: Long): Int {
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
