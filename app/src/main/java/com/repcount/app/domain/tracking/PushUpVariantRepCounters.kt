package com.repcount.app.domain.tracking

class KneePushUpRepCounter(targetReps: Int) : ExerciseRepCounter by PushUpRepCounter(
    targetReps = targetReps,
    bottomThreshold = 112f,
    maxBodyLineDeviationRatio = 0.35f,
)

class InclinePushUpRepCounter(targetReps: Int) : ExerciseRepCounter by PushUpRepCounter(
    targetReps = targetReps,
    bottomThreshold = 115f,
    maxBodyLineDeviationRatio = 0.28f,
)

class WidePushUpRepCounter(targetReps: Int) : ExerciseRepCounter by PushUpRepCounter(
    targetReps = targetReps,
)

class DiamondPushUpRepCounter(targetReps: Int) : ExerciseRepCounter by PushUpRepCounter(
    targetReps = targetReps,
    bottomThreshold = 110f,
    maxBodyLineDeviationRatio = 0.14f,
)

class PikePushUpRepCounter(targetReps: Int) : ExerciseRepCounter by PushUpRepCounter(
    targetReps = targetReps,
    bottomThreshold = 108f,
    maxBodyLineDeviationRatio = Float.MAX_VALUE,
)
