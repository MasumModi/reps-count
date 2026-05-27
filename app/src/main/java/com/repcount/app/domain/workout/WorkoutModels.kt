package com.repcount.app.domain.workout

data class WorkoutConfig(
    val exercise: String = WorkoutExercise.Squats.displayName,
    val targetReps: Int = 12,
    val targetSets: Int = 1,
    val restSeconds: Int = 60,
    val audioCues: Boolean = true,
)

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

data class WorkoutSession(
    val id: Long,
    val exercise: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val targetReps: Int,
    val targetSets: Int,
    val restSeconds: Int,
    val setReps: List<Int>,
    val audioCues: Boolean,
    val calories: Int,
) {
    val totalReps: Int = setReps.sum()
    val durationSeconds: Long = ((endedAtMillis - startedAtMillis) / 1000).coerceAtLeast(0)
}

data class DashboardStats(
    val todayLoad: Int,
    val todayReps: Int,
    val streakDays: Int,
    val sessionsThisWeek: Int,
)
