package com.repcount.app.domain.tracking

class WallShoulderTapRepCounter(targetReps: Int) : ExerciseRepCounter by ShoulderTapRepCounter(
    targetReps = targetReps,
    maxBodyLineDeviationRatio = Float.MAX_VALUE,
)
