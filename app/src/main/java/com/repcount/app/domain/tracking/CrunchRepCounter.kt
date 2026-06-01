package com.repcount.app.domain.tracking

class CrunchRepCounter(targetReps: Int) : ExerciseRepCounter by SitUpRepCounter(
    targetReps = targetReps,
    downThresholdRatio = 0.10f,
    topThresholdRatio = 0.24f,
)
