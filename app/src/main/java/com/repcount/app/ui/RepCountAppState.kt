package com.repcount.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutProgram
import com.repcount.app.domain.workout.WorkoutProgramCatalog
import com.repcount.app.domain.workout.WorkoutProgramId
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutSession
import com.repcount.app.domain.workout.WorkoutTargetRules

enum class SummarySaveState {
    Idle,
    Saving,
    Saved,
    Failed,
}

enum class LocalDataDeleteState {
    Idle,
    Deleting,
    Deleted,
    Failed,
}

@Stable
internal class RepCountAppState(
    private val clockMillis: () -> Long = System::currentTimeMillis,
) {
    var destination by mutableStateOf(AppRoute.Loading)
        private set

    var workoutConfig by mutableStateOf(WorkoutConfig())
        private set

    var workoutStartedAtMillis by mutableLongStateOf(0L)
        private set

    var activeSet by mutableIntStateOf(1)
        private set

    var completedSetReps by mutableStateOf(emptyList<Int>())
        private set

    var completedWorkout by mutableStateOf<CompletedWorkout?>(null)
        private set

    var activeRoutine by mutableStateOf<WorkoutRoutine?>(null)
        private set

    var activeRoutineExerciseIndex by mutableIntStateOf(0)
        private set

    var selectedProgramId by mutableStateOf<WorkoutProgramId?>(null)
        private set

    var summarySaveState by mutableStateOf(SummarySaveState.Idle)
        private set

    var localDataDeleteState by mutableStateOf(LocalDataDeleteState.Idle)
        private set

    val hasNextRoutineExercise: Boolean
        get() = activeRoutine?.exercises?.getOrNull(activeRoutineExerciseIndex + 1) != null

    fun contentState(
        firstRunComplete: Boolean?,
        personalProfile: PersonalProfile,
        sessions: List<WorkoutSession>,
        routines: List<WorkoutRoutine>,
    ): RepCountAppContentState {
        return RepCountAppContentState(
            startup = StartupFlowState(firstRunComplete = firstRunComplete),
            home = HomeFlowState(
                sessions = sessions,
                programs = WorkoutProgramCatalog.programs,
            ),
            programDetail = ProgramDetailFlowState(
                program = selectedProgramId?.let(WorkoutProgramCatalog::programForId),
            ),
            workoutSetup = WorkoutSetupFlowState(
                initialConfig = workoutConfig,
                routines = routines,
            ),
            tracking = TrackingFlowState(
                config = workoutConfig,
                setIndex = activeSet,
            ),
            rest = RestFlowState(
                config = workoutConfig,
                completedSetIndex = activeSet,
                completedReps = completedSetReps.lastOrNull() ?: 0,
            ),
            summary = SummaryFlowState(
                workout = completedWorkout,
                hasNextRoutineExercise = hasNextRoutineExercise,
                saveState = summarySaveState,
            ),
            history = HistoryFlowState(sessions = sessions),
            profile = ProfileFlowState(
                profile = personalProfile,
                sessions = sessions,
                routines = routines,
                localDataDeleteState = localDataDeleteState,
            ),
        )
    }

    fun resolveStartup(firstRunComplete: Boolean?) {
        val complete = firstRunComplete ?: return
        if (destination == AppRoute.Loading) {
            destination = if (complete) AppRoute.Home else AppRoute.Onboarding
        }
    }

    fun completeOnboarding() {
        destination = AppRoute.PersonalSetup
    }

    fun goOnboarding() {
        destination = AppRoute.Onboarding
    }

    fun goHome() {
        selectedProgramId = null
        destination = AppRoute.Home
    }

    fun goHistory() {
        selectedProgramId = null
        destination = AppRoute.History
    }

    fun goProfile() {
        selectedProgramId = null
        destination = AppRoute.Profile
    }

    fun goEditProfile() {
        selectedProgramId = null
        destination = AppRoute.EditProfile
    }

    fun goProgramDetail(programId: WorkoutProgramId) {
        selectedProgramId = programId
        destination = AppRoute.ProgramDetail
    }

    fun goWorkoutSetup() {
        selectedProgramId = null
        activeRoutine = null
        activeRoutineExerciseIndex = 0
        destination = AppRoute.Setup
    }

    fun startSingleWorkout(config: WorkoutConfig) {
        selectedProgramId = null
        activeRoutine = null
        activeRoutineExerciseIndex = 0
        beginWorkout(config)
    }

    fun startRoutine(routine: WorkoutRoutine) {
        val firstConfig = routine.exercises.firstOrNull()?.toWorkoutConfig(audioCues = routine.audioCues) ?: return
        selectedProgramId = null
        activeRoutine = routine
        activeRoutineExerciseIndex = 0
        beginWorkout(firstConfig)
    }

    fun completeSet(reps: Int) {
        val updated = completedSetReps + reps
        completedSetReps = updated
        if (activeSet < workoutConfig.targetSets) {
            destination = AppRoute.Rest
        } else {
            completeWorkout(updated)
        }
    }

    fun endWorkout(reps: Int) {
        val updated = when {
            reps > 0 -> completedSetReps + reps
            completedSetReps.isEmpty() -> listOf(0)
            else -> completedSetReps
        }
        completeWorkout(updated)
    }

    fun endRestAtSummary() {
        completedWorkout = CompletedWorkout(
            config = workoutConfig,
            startedAtMillis = workoutStartedAtMillis,
            endedAtMillis = clockMillis(),
            setReps = completedSetReps.ifEmpty { listOf(0) },
        )
        destination = AppRoute.Summary
    }

    fun continueAfterRest() {
        activeSet += 1
        destination = AppRoute.Tracking
    }

    fun finishSummary() {
        val routine = activeRoutine
        val nextConfig = routine
            ?.exercises
            ?.getOrNull(activeRoutineExerciseIndex + 1)
            ?.toWorkoutConfig(audioCues = routine.audioCues)
        if (routine != null && nextConfig != null) {
            activeRoutineExerciseIndex += 1
            beginWorkout(nextConfig)
        } else {
            activeRoutine = null
            activeRoutineExerciseIndex = 0
            goHome()
        }
    }

    fun startSummarySave(): Boolean {
        if (summarySaveState == SummarySaveState.Saving || summarySaveState == SummarySaveState.Saved) {
            return false
        }
        summarySaveState = SummarySaveState.Saving
        return true
    }

    fun completeSummarySave() {
        summarySaveState = SummarySaveState.Saved
    }

    fun failSummarySave() {
        summarySaveState = SummarySaveState.Failed
    }

    fun clearSummarySaveError() {
        if (summarySaveState == SummarySaveState.Failed) {
            summarySaveState = SummarySaveState.Idle
        }
    }

    fun startLocalDataDelete(): Boolean {
        if (localDataDeleteState == LocalDataDeleteState.Deleting) {
            return false
        }
        localDataDeleteState = LocalDataDeleteState.Deleting
        return true
    }

    fun completeLocalDataDelete() {
        localDataDeleteState = LocalDataDeleteState.Deleted
    }

    fun failLocalDataDelete() {
        localDataDeleteState = LocalDataDeleteState.Failed
    }

    fun clearLocalDataDeleteState() {
        localDataDeleteState = LocalDataDeleteState.Idle
    }

    private fun beginWorkout(config: WorkoutConfig) {
        workoutConfig = config
        workoutStartedAtMillis = clockMillis()
        activeSet = 1
        completedSetReps = emptyList()
        completedWorkout = null
        summarySaveState = SummarySaveState.Idle
        destination = AppRoute.Tracking
    }

    private fun completeWorkout(setReps: List<Int>) {
        summarySaveState = SummarySaveState.Idle
        completedWorkout = CompletedWorkout(
            config = workoutConfig,
            startedAtMillis = workoutStartedAtMillis,
            endedAtMillis = clockMillis(),
            setReps = setReps,
        )
        destination = AppRoute.Summary
    }

    internal fun toSaveableSnapshot(): List<Any> {
        return listOf(
            destination.name,
            workoutConfig.exerciseId,
            workoutConfig.normalizedTargetRepsBySet.encodeIntList(),
            workoutConfig.targetSets,
            workoutConfig.restSeconds,
            workoutConfig.audioCues,
            workoutStartedAtMillis,
            activeSet,
            completedSetReps.encodeIntList(),
            completedWorkout.encodeCompletedWorkout(),
            summarySaveState.recoverableSaveState().name,
            activeRoutine?.id ?: MissingRoutineId,
            activeRoutine?.name.orEmpty(),
            activeRoutine?.audioCues ?: true,
            activeRoutineExerciseIndex,
            activeRoutine?.exercises.orEmpty().encodeRoutineExercises(),
            selectedProgramId?.name.orEmpty(),
        )
    }

    companion object {
        internal val Saver = listSaver<RepCountAppState, Any>(
            save = { it.toSaveableSnapshot() },
            restore = { fromSaveableSnapshot(it) },
        )

        internal fun fromSaveableSnapshot(values: List<Any?>): RepCountAppState? {
            if (values.size < SaveableFieldCount) return null
            val restoredState = RepCountAppState()
            val workoutConfig = WorkoutConfig(
                exerciseId = values.stringAt(1, WorkoutConfig().exerciseId),
                targetRepsBySet = values.targetRepsBySetAt(
                    targetRepsBySetIndex = 2,
                    legacyTargetRepsIndex = 2,
                    legacyTargetSetsIndex = 3,
                ),
                restSeconds = values.intAt(4, WorkoutConfig().restSeconds),
                audioCues = values.booleanAt(5, WorkoutConfig().audioCues),
            )
            val activeRoutine = decodeRoutine(
                id = values.longAt(11, MissingRoutineId),
                name = values.stringAt(12, ""),
                audioCues = values.booleanAt(13, true),
                exercises = values.stringAt(15, ""),
            )

            restoredState.destination = values.stringAt(0, AppRoute.Loading.name).toDestination()
            restoredState.workoutConfig = workoutConfig
            restoredState.workoutStartedAtMillis = values.longAt(6, 0L)
            restoredState.activeSet = values.intAt(7, 1).coerceAtLeast(1)
            restoredState.completedSetReps = values.stringAt(8, "").decodeIntList()
            restoredState.completedWorkout = values.stringAt(9, "").decodeCompletedWorkout()
            restoredState.summarySaveState = values.stringAt(10, SummarySaveState.Idle.name).toSummarySaveState()
            restoredState.activeRoutine = activeRoutine
            restoredState.activeRoutineExerciseIndex = values.intAt(14, 0).coerceAtLeast(0)
            restoredState.selectedProgramId = values.stringAt(16, "").toWorkoutProgramIdOrNull()
            return restoredState
        }

        private const val SaveableFieldCount = 16
        private const val MissingRoutineId = -1L
    }
}

@Composable
internal fun rememberRepCountAppState(): RepCountAppState {
    return rememberSaveable(saver = RepCountAppState.Saver) { RepCountAppState() }
}

private fun List<Int>.encodeIntList(): String {
    return joinToString(separator = ",")
}

private fun String.decodeIntList(): List<Int> {
    if (isBlank()) return emptyList()
    return split(",").mapNotNull { it.toIntOrNull() }
}

private fun CompletedWorkout?.encodeCompletedWorkout(): String {
    val workout = this ?: return ""
    return listOf(
        workout.config.exerciseId,
        workout.config.normalizedTargetRepsBySet.encodeIntList(),
        workout.config.targetSets,
        workout.config.restSeconds,
        workout.config.audioCues,
        workout.startedAtMillis,
        workout.endedAtMillis,
        workout.setReps.encodeIntList(),
    ).joinToString(separator = "|")
}

private fun String.decodeCompletedWorkout(): CompletedWorkout? {
    if (isBlank()) return null
    val parts = split("|")
    if (parts.size != 8) return null
    val legacyTargetSets = parts[2].toIntOrNull() ?: return null
    return CompletedWorkout(
        config = WorkoutConfig(
            exerciseId = parts[0],
            targetRepsBySet = parts[1].decodeTargetRepsBySet(
                legacyTargetReps = parts[1].toIntOrNull() ?: WorkoutConfig().targetReps,
                legacyTargetSets = legacyTargetSets,
            ),
            restSeconds = parts[3].toIntOrNull() ?: return null,
            audioCues = parts[4].toBooleanStrictOrNull() ?: return null,
        ),
        startedAtMillis = parts[5].toLongOrNull() ?: return null,
        endedAtMillis = parts[6].toLongOrNull() ?: return null,
        setReps = parts[7].decodeIntList(),
    )
}

private fun List<RoutineExerciseConfig>.encodeRoutineExercises(): String {
    return joinToString(separator = ";") { exercise ->
        listOf(
            exercise.exerciseId,
            exercise.normalizedTargetRepsBySet.encodeIntList(),
            exercise.targetSets,
            exercise.restSeconds,
        ).joinToString(separator = RoutineExerciseFieldSeparator)
    }
}

private fun decodeRoutine(
    id: Long,
    name: String,
    audioCues: Boolean,
    exercises: String,
): WorkoutRoutine? {
    val routineExercises = exercises.decodeRoutineExercises()
    if (id == -1L || name.isBlank() || routineExercises.isEmpty()) return null
    return WorkoutRoutine(
        id = id,
        name = name,
        audioCues = audioCues,
        exercises = routineExercises,
    )
}

private fun String.decodeRoutineExercises(): List<RoutineExerciseConfig> {
    if (isBlank()) return emptyList()
    return split(";").mapNotNull { encoded ->
        if (encoded.contains(RoutineExerciseFieldSeparator)) {
            val parts = encoded.split(RoutineExerciseFieldSeparator)
            if (parts.size != 4) {
                null
            } else {
                val legacyTargetSets = parts[2].toIntOrNull() ?: return@mapNotNull null
                RoutineExerciseConfig(
                    exerciseId = parts[0],
                    targetRepsBySet = parts[1].decodeTargetRepsBySet(
                        legacyTargetReps = parts[1].toIntOrNull() ?: WorkoutConfig().targetReps,
                        legacyTargetSets = legacyTargetSets,
                    ),
                    restSeconds = parts[3].toIntOrNull() ?: return@mapNotNull null,
                )
            }
        } else {
            val parts = encoded.split(",")
            if (parts.size != 4) {
                null
            } else {
                RoutineExerciseConfig(
                    exerciseId = parts[0],
                    targetRepsBySet = parts[1].decodeTargetRepsBySet(
                        legacyTargetReps = parts[1].toIntOrNull() ?: return@mapNotNull null,
                        legacyTargetSets = parts[2].toIntOrNull() ?: return@mapNotNull null,
                    ),
                    restSeconds = parts[3].toIntOrNull() ?: return@mapNotNull null,
                )
            }
        }
    }
}

private const val RoutineExerciseFieldSeparator = "|"

private fun SummarySaveState.recoverableSaveState(): SummarySaveState {
    return if (this == SummarySaveState.Saving) SummarySaveState.Failed else this
}

private fun String.toDestination(): AppRoute {
    return AppRoute.entries.firstOrNull { it.name == this } ?: AppRoute.Loading
}

private fun String.toWorkoutProgramIdOrNull(): WorkoutProgramId? {
    return WorkoutProgramId.entries.firstOrNull { it.name == this }
}

private fun String.toSummarySaveState(): SummarySaveState {
    return SummarySaveState.entries.firstOrNull { it.name == this } ?: SummarySaveState.Idle
}

private fun List<Any?>.stringAt(index: Int, default: String): String {
    return getOrNull(index) as? String ?: default
}

private fun List<Any?>.intAt(index: Int, default: Int): Int {
    return (getOrNull(index) as? Number)?.toInt() ?: default
}

private fun List<Any?>.longAt(index: Int, default: Long): Long {
    return (getOrNull(index) as? Number)?.toLong() ?: default
}

private fun List<Any?>.booleanAt(index: Int, default: Boolean): Boolean {
    return getOrNull(index) as? Boolean ?: default
}

private fun List<Any?>.targetRepsBySetAt(
    targetRepsBySetIndex: Int,
    legacyTargetRepsIndex: Int,
    legacyTargetSetsIndex: Int,
): List<Int> {
    return stringAt(targetRepsBySetIndex, "").decodeTargetRepsBySet(
        legacyTargetReps = intAt(legacyTargetRepsIndex, WorkoutConfig().targetReps),
        legacyTargetSets = intAt(legacyTargetSetsIndex, WorkoutConfig().targetSets),
    )
}

private fun String.decodeTargetRepsBySet(
    legacyTargetReps: Int,
    legacyTargetSets: Int,
): List<Int> {
    val parsedTargets = decodeIntList()
    val shouldUseParsedTargets = parsedTargets.isNotEmpty() && (contains(",") || legacyTargetSets <= 1)
    val targetRepsBySet = if (shouldUseParsedTargets) {
        parsedTargets
    } else {
        WorkoutTargetRules.targetRepsFromUniformTarget(
            targetReps = legacyTargetReps,
            targetSets = legacyTargetSets,
        )
    }
    return WorkoutTargetRules.normalizeTargetRepsBySet(targetRepsBySet)
}

internal data class RepCountAppContentState(
    val startup: StartupFlowState,
    val home: HomeFlowState,
    val programDetail: ProgramDetailFlowState,
    val workoutSetup: WorkoutSetupFlowState,
    val tracking: TrackingFlowState,
    val rest: RestFlowState,
    val summary: SummaryFlowState,
    val history: HistoryFlowState,
    val profile: ProfileFlowState,
)

internal data class StartupFlowState(
    val firstRunComplete: Boolean?,
)

internal data class HomeFlowState(
    val sessions: List<WorkoutSession>,
    val programs: List<WorkoutProgram>,
)

internal data class ProgramDetailFlowState(
    val program: WorkoutProgram?,
)

internal data class WorkoutSetupFlowState(
    val initialConfig: WorkoutConfig,
    val routines: List<WorkoutRoutine>,
)

internal data class TrackingFlowState(
    val config: WorkoutConfig,
    val setIndex: Int,
)

internal data class RestFlowState(
    val config: WorkoutConfig,
    val completedSetIndex: Int,
    val completedReps: Int,
)

internal data class SummaryFlowState(
    val workout: CompletedWorkout?,
    val hasNextRoutineExercise: Boolean,
    val saveState: SummarySaveState,
)

internal data class HistoryFlowState(
    val sessions: List<WorkoutSession>,
)

internal data class ProfileFlowState(
    val profile: PersonalProfile,
    val sessions: List<WorkoutSession>,
    val routines: List<WorkoutRoutine>,
    val localDataDeleteState: LocalDataDeleteState,
)
