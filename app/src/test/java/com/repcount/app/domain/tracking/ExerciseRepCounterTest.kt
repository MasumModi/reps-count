package com.repcount.app.domain.tracking

import com.repcount.app.domain.workout.WorkoutExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseRepCounterTest {
    @Test
    fun createsRegisteredCounterForEveryCatalogExercise() {
        assertEquals(WorkoutExercise.entries.toSet(), expectedCounterTypes.keys)

        expectedCounterTypes.forEach { (exercise, expectedType) ->
            val counter = createExerciseRepCounter(exerciseId = exercise.id, targetReps = 12)

            assertTrue(
                "Expected ${exercise.displayName} to create ${expectedType.simpleName}",
                expectedType.isInstance(counter),
            )
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownExerciseIds() {
        createExerciseRepCounter(exerciseId = "unknown", targetReps = 12)
    }

    private val expectedCounterTypes = mapOf(
        WorkoutExercise.Squats to SquatRepCounter::class.java,
        WorkoutExercise.Lunges to LungeRepCounter::class.java,
        WorkoutExercise.ReverseLunges to ReverseLungeRepCounter::class.java,
        WorkoutExercise.SplitSquats to SplitSquatRepCounter::class.java,
        WorkoutExercise.PushUps to PushUpRepCounter::class.java,
        WorkoutExercise.KneePushUps to KneePushUpRepCounter::class.java,
        WorkoutExercise.InclinePushUps to InclinePushUpRepCounter::class.java,
        WorkoutExercise.WidePushUps to WidePushUpRepCounter::class.java,
        WorkoutExercise.PullUps to PullUpRepCounter::class.java,
        WorkoutExercise.SupermanRaises to SupermanRaiseRepCounter::class.java,
        WorkoutExercise.BackExtensions to BackExtensionRepCounter::class.java,
        WorkoutExercise.PikePushUps to PikePushUpRepCounter::class.java,
        WorkoutExercise.ShoulderTaps to ShoulderTapRepCounter::class.java,
        WorkoutExercise.WallShoulderTaps to WallShoulderTapRepCounter::class.java,
        WorkoutExercise.TricepsDips to TricepsDipRepCounter::class.java,
        WorkoutExercise.BicepCurls to BicepCurlRepCounter::class.java,
        WorkoutExercise.DiamondPushUps to DiamondPushUpRepCounter::class.java,
        WorkoutExercise.PlankUpDowns to PlankUpDownRepCounter::class.java,
        WorkoutExercise.SitUps to SitUpRepCounter::class.java,
        WorkoutExercise.Crunches to CrunchRepCounter::class.java,
        WorkoutExercise.LegRaises to LegRaiseRepCounter::class.java,
        WorkoutExercise.MountainClimbers to MountainClimberRepCounter::class.java,
    )
}
