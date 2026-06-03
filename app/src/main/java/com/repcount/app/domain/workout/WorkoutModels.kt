package com.repcount.app.domain.workout

data class WorkoutConfig(
    val exerciseId: String = WorkoutExercise.Squats.id,
    val targetRepsBySet: List<Int> = WorkoutTargetRules.DefaultTargetRepsBySet,
    val restSeconds: Int = 60,
    val audioCues: Boolean = true,
) {
    constructor(
        exerciseId: String = WorkoutExercise.Squats.id,
        targetReps: Int = WorkoutTargetRules.DefaultTargetReps,
        targetSets: Int,
        restSeconds: Int = 60,
        audioCues: Boolean = true,
    ) : this(
        exerciseId = exerciseId,
        targetRepsBySet = WorkoutTargetRules.targetRepsFromUniformTarget(targetReps, targetSets),
        restSeconds = restSeconds,
        audioCues = audioCues,
    )

    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)

    val exerciseName: String
        get() = exercise?.displayName ?: exerciseId

    val normalizedTargetRepsBySet: List<Int>
        get() = WorkoutTargetRules.normalizeTargetRepsBySet(targetRepsBySet)

    val targetReps: Int
        get() = normalizedTargetRepsBySet.first()

    val targetSets: Int
        get() = normalizedTargetRepsBySet.size

    fun targetRepsForSet(setIndex: Int): Int {
        return WorkoutTargetRules.targetRepsForSet(targetRepsBySet, setIndex)
    }
}

data class CompletedWorkout(
    val config: WorkoutConfig,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val setReps: List<Int>,
) {
    val totalReps: Int = setReps.sum()
    val durationSeconds: Long = ((endedAtMillis - startedAtMillis) / 1000).coerceAtLeast(0)
    val calories: Int = (totalReps * 2.1f).toInt().coerceAtLeast(0)
}

fun CompletedWorkout.withAdjustedTotalReps(adjustedTotalReps: Int): CompletedWorkout {
    val targetTotal = adjustedTotalReps.coerceAtLeast(0)
    val normalizedSetReps = setReps.ifEmpty { listOf(0) }.map { it.coerceAtLeast(0) }
    val currentTotal = normalizedSetReps.sum()
    if (targetTotal == currentTotal) {
        return copy(setReps = normalizedSetReps)
    }

    if (targetTotal > currentTotal) {
        val adjustedSetReps = normalizedSetReps.toMutableList()
        adjustedSetReps[adjustedSetReps.lastIndex] += targetTotal - currentTotal
        return copy(setReps = adjustedSetReps)
    }

    var remainingReps = targetTotal
    val adjustedSetReps = normalizedSetReps.map { setReps ->
        val keptReps = minOf(setReps, remainingReps)
        remainingReps -= keptReps
        keptReps
    }
    return copy(setReps = adjustedSetReps)
}

data class WorkoutSession(
    val id: Long,
    val exerciseId: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val targetRepsBySet: List<Int>,
    val restSeconds: Int,
    val setReps: List<Int>,
    val audioCues: Boolean,
    val calories: Int,
) {
    constructor(
        id: Long,
        exerciseId: String,
        startedAtMillis: Long,
        endedAtMillis: Long,
        targetReps: Int,
        targetSets: Int,
        restSeconds: Int,
        setReps: List<Int>,
        audioCues: Boolean,
        calories: Int,
    ) : this(
        id = id,
        exerciseId = exerciseId,
        startedAtMillis = startedAtMillis,
        endedAtMillis = endedAtMillis,
        targetRepsBySet = WorkoutTargetRules.targetRepsFromUniformTarget(targetReps, targetSets),
        restSeconds = restSeconds,
        setReps = setReps,
        audioCues = audioCues,
        calories = calories,
    )

    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)

    val exerciseName: String
        get() = exercise?.displayName ?: exerciseId

    val normalizedTargetRepsBySet: List<Int>
        get() = WorkoutTargetRules.normalizeTargetRepsBySet(targetRepsBySet)

    val targetReps: Int
        get() = normalizedTargetRepsBySet.first()

    val targetSets: Int
        get() = normalizedTargetRepsBySet.size

    val totalReps: Int = setReps.sum()
    val durationSeconds: Long = ((endedAtMillis - startedAtMillis) / 1000).coerceAtLeast(0)

    fun targetRepsForSet(setIndex: Int): Int {
        return WorkoutTargetRules.targetRepsForSet(targetRepsBySet, setIndex)
    }
}

data class DashboardStats(
    val todayReps: Int,
    val streakDays: Int,
    val sessionsThisWeek: Int,
)

data class ExerciseRepTotal(
    val exerciseId: String,
    val totalReps: Int,
    val workoutCount: Int,
    val lastPerformedAtMillis: Long,
) {
    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)
}

object WorkoutTargetRules {
    const val MinReps = 1
    const val MaxReps = 50
    const val MinSets = 1
    const val MaxSets = 10
    const val DefaultTargetReps = 12

    val DefaultTargetRepsBySet = listOf(DefaultTargetReps)

    fun targetRepsFromUniformTarget(targetReps: Int, targetSets: Int): List<Int> {
        val safeSetCount = targetSets.coerceIn(0, MaxSets + 1)
        return List(safeSetCount) { targetReps }
    }

    fun normalizeTargetRepsBySet(targetRepsBySet: List<Int>): List<Int> {
        val boundedTargets = targetRepsBySet
            .take(MaxSets)
            .map { it.coerceIn(MinReps, MaxReps) }
        return boundedTargets.ifEmpty { DefaultTargetRepsBySet }
    }

    fun isValidTargetRepsBySet(targetRepsBySet: List<Int>): Boolean {
        return targetRepsBySet.size in MinSets..MaxSets &&
            targetRepsBySet.all { it in MinReps..MaxReps }
    }

    fun targetRepsForSet(targetRepsBySet: List<Int>, setIndex: Int): Int {
        val normalizedTargets = normalizeTargetRepsBySet(targetRepsBySet)
        val targetIndex = (setIndex - 1).coerceAtLeast(0)
        return normalizedTargets.getOrElse(targetIndex) { normalizedTargets.last() }
    }
}
