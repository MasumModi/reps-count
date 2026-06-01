package com.repcount.app.domain.workout

data class WorkoutConfig(
    val exerciseId: String = WorkoutExercise.Squats.id,
    val targetReps: Int = 12,
    val targetSets: Int = 1,
    val restSeconds: Int = 60,
    val audioCues: Boolean = true,
) {
    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)

    val exerciseName: String
        get() = exercise?.displayName ?: exerciseId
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
    val targetReps: Int,
    val targetSets: Int,
    val restSeconds: Int,
    val setReps: List<Int>,
    val audioCues: Boolean,
    val calories: Int,
) {
    val exercise: WorkoutExercise?
        get() = WorkoutExercise.fromId(exerciseId)

    val exerciseName: String
        get() = exercise?.displayName ?: exerciseId

    val totalReps: Int = setReps.sum()
    val durationSeconds: Long = ((endedAtMillis - startedAtMillis) / 1000).coerceAtLeast(0)
}

data class DashboardStats(
    val todayReps: Int,
    val streakDays: Int,
    val sessionsThisWeek: Int,
)
