package com.repcount.app.domain.tracking

import com.repcount.app.domain.workout.WorkoutExercise

enum class RepPhase {
    WAITING_FOR_BODY,
    STANDING,
    DESCENDING,
    BOTTOM,
    PAUSED,
}

enum class TrackingCue {
    Paused,
    FullBodyInFrame,
    KeepHandsInFrame,
    Ready,
    GoodRep,
    SetComplete,
    WorkoutCompleted,
    StepBackIntoFrame,
    StandTall,
    DriveUp,
    GoLower,
    LockOutAtTop,
    KeepBodyStraight,
    PushUp,
    KeepChestUp,
    PressUp,
    LowerDown,
    CurlUp,
    LowerWithControl,
    LieDownToStart,
    SitUp,
    LiftUp,
    StartInPlank,
    TapShoulder,
    AlternateSides,
    HangToStart,
    ReachOverhead,
    PullUp,
    RaiseLegs,
    LowerLegs,
    DriveKnee,
}

data class RepCounterOutput(
    val repCount: Int,
    val phase: RepPhase,
    val cue: TrackingCue,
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
    exerciseId: String,
    targetReps: Int,
): ExerciseRepCounter {
    val workoutExercise = WorkoutExercise.fromId(exerciseId)
    require(workoutExercise != null && workoutExercise.aiTrackingSupported) {
        "Exercise is not supported for AI tracking: $exerciseId"
    }
    return when (workoutExercise) {
        WorkoutExercise.BackExtensions -> BackExtensionRepCounter(targetReps = targetReps)
        WorkoutExercise.BicepCurls -> BicepCurlRepCounter(targetReps = targetReps)
        WorkoutExercise.Crunches -> CrunchRepCounter(targetReps = targetReps)
        WorkoutExercise.DiamondPushUps -> DiamondPushUpRepCounter(targetReps = targetReps)
        WorkoutExercise.InclinePushUps -> InclinePushUpRepCounter(targetReps = targetReps)
        WorkoutExercise.KneePushUps -> KneePushUpRepCounter(targetReps = targetReps)
        WorkoutExercise.LegRaises -> LegRaiseRepCounter(targetReps = targetReps)
        WorkoutExercise.Lunges -> LungeRepCounter(targetReps = targetReps)
        WorkoutExercise.MountainClimbers -> MountainClimberRepCounter(targetReps = targetReps)
        WorkoutExercise.PikePushUps -> PikePushUpRepCounter(targetReps = targetReps)
        WorkoutExercise.PlankUpDowns -> PlankUpDownRepCounter(targetReps = targetReps)
        WorkoutExercise.PullUps -> PullUpRepCounter(targetReps = targetReps)
        WorkoutExercise.PushUps -> PushUpRepCounter(targetReps = targetReps)
        WorkoutExercise.ReverseLunges -> ReverseLungeRepCounter(targetReps = targetReps)
        WorkoutExercise.ShoulderTaps -> ShoulderTapRepCounter(targetReps = targetReps)
        WorkoutExercise.SplitSquats -> SplitSquatRepCounter(targetReps = targetReps)
        WorkoutExercise.Squats -> SquatRepCounter(targetReps = targetReps)
        WorkoutExercise.SitUps -> SitUpRepCounter(targetReps = targetReps)
        WorkoutExercise.SupermanRaises -> SupermanRaiseRepCounter(targetReps = targetReps)
        WorkoutExercise.TricepsDips -> TricepsDipRepCounter(targetReps = targetReps)
        WorkoutExercise.WallShoulderTaps -> WallShoulderTapRepCounter(targetReps = targetReps)
        WorkoutExercise.WidePushUps -> WidePushUpRepCounter(targetReps = targetReps)
    }
}
