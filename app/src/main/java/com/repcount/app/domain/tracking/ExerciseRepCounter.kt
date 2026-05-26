package com.repcount.app.domain.tracking

import com.repcount.app.domain.workout.WorkoutExercise

enum class RepPhase {
    WAITING_FOR_BODY,
    STANDING,
    DESCENDING,
    BOTTOM,
    PAUSED,
}

data class RepCounterOutput(
    val repCount: Int,
    val phase: RepPhase,
    val message: String,
    val completedRep: Boolean,
    val averageKneeAngle: Float?,
    val depthPercent: Int?,
)

interface ExerciseRepCounter {
    fun pause()
    fun resume()
    fun reset()
    fun resetTrackingState()
    fun process(metrics: PoseMetrics, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput
}

fun createExerciseRepCounter(
    exercise: String,
    targetReps: Int,
): ExerciseRepCounter {
    val workoutExercise = WorkoutExercise.fromDisplayName(exercise)
    require(workoutExercise.aiTrackingSupported) {
        "Exercise is not supported for AI tracking: ${workoutExercise.displayName}"
    }
    return when (workoutExercise) {
        WorkoutExercise.PushUps -> PushUpRepCounter(targetReps = targetReps)
        WorkoutExercise.Squats -> SquatRepCounter(targetReps = targetReps)
        else -> error("No rep counter is registered for ${workoutExercise.displayName}")
    }
}
