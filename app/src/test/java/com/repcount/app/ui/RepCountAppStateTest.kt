package com.repcount.app.ui

import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutProgramCatalog
import com.repcount.app.domain.workout.WorkoutProgramId
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepCountAppStateTest {
    @Test
    fun startupWaitsForFirstRunStateBeforeRouting() {
        val state = RepCountAppState()

        state.resolveStartup(null)
        assertEquals(AppRoute.Loading, state.destination)

        state.resolveStartup(firstRunComplete = false)
        assertEquals(AppRoute.Onboarding, state.destination)
    }

    @Test
    fun startupDoesNotOverrideExistingRouteAfterResolution() {
        val state = RepCountAppState()

        state.resolveStartup(firstRunComplete = true)
        state.goWorkoutSetup()
        state.resolveStartup(firstRunComplete = false)

        assertEquals(AppRoute.Setup, state.destination)
    }

    @Test
    fun multiSetWorkoutMovesThroughRestAndBuildsSummary() {
        val clock = TestClock(1_000L)
        val state = RepCountAppState(clock::now)
        val config = WorkoutConfig(targetRepsBySet = listOf(12, 10))

        state.startSingleWorkout(config)
        state.completeSet(8)

        assertEquals(AppRoute.Rest, state.destination)
        assertEquals(listOf(8), state.completedSetReps)
        assertNull(state.completedWorkout)

        state.continueAfterRest()
        clock.currentTimeMillis = 4_000L
        state.completeSet(9)

        val completedWorkout = state.completedWorkout
        assertEquals(AppRoute.Summary, state.destination)
        assertEquals(config, completedWorkout?.config)
        assertEquals(1_000L, completedWorkout?.startedAtMillis)
        assertEquals(4_000L, completedWorkout?.endedAtMillis)
        assertEquals(listOf(8, 9), completedWorkout?.setReps)
        assertEquals(listOf(12, 10), completedWorkout?.config?.normalizedTargetRepsBySet)
    }

    @Test
    fun endedWorkoutWithoutRepsCreatesZeroRepSummary() {
        val state = RepCountAppState()

        state.startSingleWorkout(WorkoutConfig())
        state.endWorkout(reps = 0)

        assertEquals(AppRoute.Summary, state.destination)
        assertEquals(listOf(0), state.completedWorkout?.setReps)
    }

    @Test
    fun routineSummaryAdvancesToNextExerciseThenClearsRoutineOnDone() {
        val state = RepCountAppState()
        val routine = WorkoutRoutine(
            name = "Starter",
            audioCues = false,
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 10,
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

        state.startRoutine(routine)
        state.completeSet(10)

        assertTrue(state.hasNextRoutineExercise)
        assertEquals(AppRoute.Summary, state.destination)

        state.finishSummary()

        assertEquals(AppRoute.Tracking, state.destination)
        assertEquals(1, state.activeRoutineExerciseIndex)
        assertEquals(WorkoutExercise.PushUps.id, state.workoutConfig.exerciseId)
        assertFalse(state.workoutConfig.audioCues)
        assertNull(state.completedWorkout)

        state.completeSet(8)
        state.finishSummary()

        assertEquals(AppRoute.Home, state.destination)
        assertNull(state.activeRoutine)
        assertEquals(0, state.activeRoutineExerciseIndex)
    }

    @Test
    fun programDetailSelectionIsExposedThroughContentState() {
        val state = RepCountAppState()

        state.goProgramDetail(WorkoutProgramId.ConditioningHealth)
        val contentState = state.contentState(
            firstRunComplete = true,
            personalProfile = PersonalProfile(),
            sessions = emptyList(),
            routines = emptyList(),
        )

        assertEquals(AppRoute.ProgramDetail, state.destination)
        assertEquals(
            WorkoutProgramCatalog.programForId(WorkoutProgramId.ConditioningHealth),
            contentState.programDetail.program,
        )
    }

    @Test
    fun saveableSnapshotRestoresSelectedProgramDetail() {
        val state = RepCountAppState()

        state.goProgramDetail(WorkoutProgramId.RecoveryMobility)

        val restored = RepCountAppState.fromSaveableSnapshot(state.toSaveableSnapshot())

        assertEquals(AppRoute.ProgramDetail, restored?.destination)
        assertEquals(WorkoutProgramId.RecoveryMobility, restored?.selectedProgramId)
    }

    @Test
    fun summarySaveStatePreventsDuplicateSavesAndSupportsRetry() {
        val state = RepCountAppState()

        state.startSingleWorkout(WorkoutConfig())
        state.completeSet(10)

        assertEquals(SummarySaveState.Idle, state.summarySaveState)
        assertTrue(state.startSummarySave())
        assertEquals(SummarySaveState.Saving, state.summarySaveState)
        assertFalse(state.startSummarySave())

        state.failSummarySave()
        assertEquals(SummarySaveState.Failed, state.summarySaveState)
        state.clearSummarySaveError()
        assertEquals(SummarySaveState.Idle, state.summarySaveState)

        assertTrue(state.startSummarySave())
        state.completeSummarySave()
        assertEquals(SummarySaveState.Saved, state.summarySaveState)
        assertFalse(state.startSummarySave())
    }

    @Test
    fun saveableSnapshotRestoresActiveWorkoutRestState() {
        val state = RepCountAppState()

        state.startSingleWorkout(
            WorkoutConfig(
                exerciseId = WorkoutExercise.PushUps.id,
                targetRepsBySet = listOf(8, 6),
                restSeconds = 45,
                audioCues = false,
            ),
        )
        state.completeSet(7)

        val restored = RepCountAppState.fromSaveableSnapshot(state.toSaveableSnapshot())

        assertEquals(AppRoute.Rest, restored?.destination)
        assertEquals(WorkoutExercise.PushUps.id, restored?.workoutConfig?.exerciseId)
        assertEquals(listOf(8, 6), restored?.workoutConfig?.normalizedTargetRepsBySet)
        assertEquals(2, restored?.workoutConfig?.targetSets)
        assertEquals(false, restored?.workoutConfig?.audioCues)
        assertEquals(1, restored?.activeSet)
        assertEquals(listOf(7), restored?.completedSetReps)
    }

    @Test
    fun saveableSnapshotRestoresSummaryAndAllowsInterruptedSaveRetry() {
        val state = RepCountAppState()

        state.startSingleWorkout(WorkoutConfig(targetRepsBySet = listOf(10)))
        state.completeSet(10)
        assertTrue(state.startSummarySave())

        val restored = RepCountAppState.fromSaveableSnapshot(state.toSaveableSnapshot())

        assertEquals(AppRoute.Summary, restored?.destination)
        assertEquals(SummarySaveState.Failed, restored?.summarySaveState)
        assertEquals(listOf(10), restored?.completedWorkout?.setReps)
        restored?.clearSummarySaveError()
        assertEquals(SummarySaveState.Idle, restored?.summarySaveState)
        assertEquals(true, restored?.startSummarySave())
    }

    @Test
    fun saveableSnapshotRestoresLegacyUniformTargets() {
        val snapshot = listOf<Any?>(
            AppRoute.Rest.name,
            WorkoutExercise.PushUps.id,
            10,
            3,
            45,
            false,
            1_000L,
            2,
            "10,9",
            "",
            SummarySaveState.Idle.name,
            -1L,
            "",
            true,
            0,
            "",
        )

        val restored = RepCountAppState.fromSaveableSnapshot(snapshot)

        assertEquals(AppRoute.Rest, restored?.destination)
        assertEquals(listOf(10, 10, 10), restored?.workoutConfig?.normalizedTargetRepsBySet)
        assertEquals(listOf(10, 9), restored?.completedSetReps)
    }

    @Test
    fun saveableSnapshotRestoresActiveRoutineProgress() {
        val state = RepCountAppState()
        val routine = WorkoutRoutine(
            id = 12L,
            name = "Starter",
            audioCues = false,
            exercises = listOf(
                RoutineExerciseConfig(
                    exerciseId = WorkoutExercise.Squats.id,
                    targetReps = 10,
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

        state.startRoutine(routine)
        state.completeSet(10)
        val restored = RepCountAppState.fromSaveableSnapshot(state.toSaveableSnapshot())

        assertEquals(AppRoute.Summary, restored?.destination)
        assertEquals(routine, restored?.activeRoutine)
        assertTrue(restored?.hasNextRoutineExercise == true)
        restored?.finishSummary()
        assertEquals(WorkoutExercise.PushUps.id, restored?.workoutConfig?.exerciseId)
    }

    @Test
    fun contentStateGroupsAppFlowInputsForScreens() {
        val state = RepCountAppState()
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
        val session = WorkoutSession(
            id = 1L,
            exerciseId = WorkoutExercise.Squats.id,
            startedAtMillis = 1_000L,
            endedAtMillis = 61_000L,
            targetReps = 10,
            targetSets = 2,
            restSeconds = 45,
            setReps = listOf(10, 9),
            audioCues = true,
            calories = 39,
        )

        state.startRoutine(routine)
        state.completeSet(10)
        val contentState = state.contentState(
            firstRunComplete = true,
            personalProfile = PersonalProfile(),
            sessions = listOf(session),
            routines = listOf(routine),
        )

        assertEquals(true, contentState.startup.firstRunComplete)
        assertEquals(listOf(session), contentState.home.sessions)
        assertEquals(WorkoutProgramCatalog.programs, contentState.home.programs)
        assertEquals(listOf(routine), contentState.workoutSetup.routines)
        assertEquals(WorkoutExercise.Squats.id, contentState.tracking.config.exerciseId)
        assertEquals(1, contentState.rest.completedSetIndex)
        assertEquals(10, contentState.rest.completedReps)
        assertEquals(listOf(session), contentState.history.sessions)
        assertEquals(listOf(session), contentState.profile.sessions)
        assertEquals(listOf(routine), contentState.profile.routines)
        assertEquals(LocalDataDeleteState.Idle, contentState.profile.localDataDeleteState)
        assertFalse(contentState.summary.hasNextRoutineExercise)
    }

    private class TestClock(
        var currentTimeMillis: Long,
    ) {
        fun now(): Long = currentTimeMillis
    }
}
