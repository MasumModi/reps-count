package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PushUpRepCounterTest {
    @Test
    fun countsRepAfterBottomAndReturnToLockedOutTop() {
        val counter = PushUpRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 135f), timestampMillis = 200)
        counter.process(metrics(elbowAngle = 92f), timestampMillis = 500)
        val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 1_100)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialRepWithoutElbowDepth() {
        val counter = PushUpRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 128f), timestampMillis = 300)
        val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresTopCalibrationBeforeCounting() {
        val counter = PushUpRepCounter(targetReps = 12)

        val bottom = counter.process(metrics(elbowAngle = 90f), timestampMillis = 0)
        val top = counter.process(metrics(elbowAngle = 166f), timestampMillis = 800)

        assertEquals(TrackingCue.LockOutAtTop, bottom.cue)
        assertFalse(top.completedRep)
        assertEquals(0, top.repCount)
    }

    @Test
    fun rejectsRepWhenBodyLineSagsThroughDepth() {
        val counter = PushUpRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 92f, bodyLineDeviationRatio = 0.28f), timestampMillis = 500)
        val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.Ready, output.cue)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = PushUpRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 92f), timestampMillis = 250)
        val first = counter.process(metrics(elbowAngle = 166f), timestampMillis = 900)
        counter.process(metrics(elbowAngle = 92f), timestampMillis = 1_000)
        val jitter = counter.process(metrics(elbowAngle = 166f), timestampMillis = 1_200)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = PushUpRepCounter(targetReps = 2)

        counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 92f), timestampMillis = 300)
        counter.process(metrics(elbowAngle = 166f), timestampMillis = 900)
        counter.process(metrics(elbowAngle = 92f), timestampMillis = 1_500)
        val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 2_200)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    @Test
    fun ignoresFramesWithoutVisibleElbows() {
        val counter = PushUpRepCounter(targetReps = 12)

        val output = counter.process(PoseMetrics(averageKneeAngle = null, visible = true, confidence = 0.9f))

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.FullBodyInFrame, output.cue)
    }

    private fun metrics(
        elbowAngle: Float,
        bodyLineDeviationRatio: Float = 0.05f,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            averageElbowAngle = elbowAngle,
            bodyLineDeviationRatio = bodyLineDeviationRatio,
        )
    }
}
