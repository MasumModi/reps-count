package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TricepsDipRepCounterTest {
    @Test
    fun countsRepAfterBottomAndReturnToLockedOutTop() {
        val counter = TricepsDipRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 166f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 128f), timestampMillis = 250)
        counter.process(metrics(elbowAngle = 95f), timestampMillis = 550)
        val output = counter.process(metrics(elbowAngle = 158f), timestampMillis = 1_100)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialRepWithoutElbowDepth() {
        val counter = TricepsDipRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 166f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 125f), timestampMillis = 300)
        val output = counter.process(metrics(elbowAngle = 158f), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresTopCalibrationBeforeCounting() {
        val counter = TricepsDipRepCounter(targetReps = 12)

        val bottom = counter.process(metrics(elbowAngle = 95f), timestampMillis = 0)
        val top = counter.process(metrics(elbowAngle = 158f), timestampMillis = 800)

        assertEquals(TrackingCue.LockOutAtTop, bottom.cue)
        assertFalse(top.completedRep)
        assertEquals(0, top.repCount)
    }

    @Test
    fun rejectsRepWhenTorsoIsTooFlatForDip() {
        val counter = TricepsDipRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 166f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 95f, hipCenterY = 180f), timestampMillis = 500)
        val output = counter.process(metrics(elbowAngle = 158f), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.Ready, output.cue)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = TricepsDipRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 166f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 95f), timestampMillis = 250)
        val first = counter.process(metrics(elbowAngle = 158f), timestampMillis = 900)
        counter.process(metrics(elbowAngle = 95f), timestampMillis = 1_000)
        val jitter = counter.process(metrics(elbowAngle = 158f), timestampMillis = 1_200)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = TricepsDipRepCounter(targetReps = 2)

        counter.process(metrics(elbowAngle = 166f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 95f), timestampMillis = 300)
        counter.process(metrics(elbowAngle = 158f), timestampMillis = 900)
        counter.process(metrics(elbowAngle = 95f), timestampMillis = 1_500)
        val output = counter.process(metrics(elbowAngle = 158f), timestampMillis = 2_200)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    @Test
    fun ignoresFramesWithoutVisibleElbows() {
        val counter = TricepsDipRepCounter(targetReps = 12)

        val output = counter.process(PoseMetrics(averageKneeAngle = null, visible = true, confidence = 0.9f))

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.FullBodyInFrame, output.cue)
    }

    private fun metrics(
        elbowAngle: Float,
        shoulderCenterY: Float = 100f,
        hipCenterY: Float = 300f,
        bodyHeight: Float = 900f,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            shoulderCenterY = shoulderCenterY,
            hipCenterY = hipCenterY,
            bodyHeight = bodyHeight,
            averageElbowAngle = elbowAngle,
            bodyLineDeviationRatio = 0.08f,
        )
    }
}
