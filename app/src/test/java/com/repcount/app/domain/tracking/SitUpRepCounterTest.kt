package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SitUpRepCounterTest {
    @Test
    fun countsRepAfterSittingUpAndReturningDown() {
        val counter = SitUpRepCounter(targetReps = 12)

        counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 0)
        counter.process(metrics(shoulderCenterY = 420f), timestampMillis = 250)
        counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 550)
        val output = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 1_200)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialRepWithoutUprightTorso() {
        val counter = SitUpRepCounter(targetReps = 12)

        counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 0)
        counter.process(metrics(shoulderCenterY = 430f), timestampMillis = 300)
        val output = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresLyingDownCalibrationBeforeCounting() {
        val counter = SitUpRepCounter(targetReps = 12)

        val top = counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 0)
        val down = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 800)

        assertEquals(TrackingCue.LieDownToStart, top.cue)
        assertFalse(down.completedRep)
        assertEquals(0, down.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = SitUpRepCounter(targetReps = 12)

        counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 0)
        counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 250)
        val first = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 900)
        counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 1_000)
        val jitter = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 1_200)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = SitUpRepCounter(targetReps = 2)

        counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 0)
        counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 300)
        counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 900)
        counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 1_600)
        val output = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 2_300)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    @Test
    fun ignoresFramesWithoutTorsoLandmarks() {
        val counter = SitUpRepCounter(targetReps = 12)

        val output = counter.process(PoseMetrics(averageKneeAngle = null, visible = true, confidence = 0.9f))

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.FullBodyInFrame, output.cue)
    }

    @Test
    fun losingBodyVisibilityClearsPartialRepTop() {
        val counter = SitUpRepCounter(targetReps = 12)

        counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 0)
        counter.process(metrics(shoulderCenterY = 250f), timestampMillis = 300)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
        val output = counter.process(metrics(shoulderCenterY = 590f), timestampMillis = 1_200)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    private fun metrics(
        shoulderCenterY: Float,
        hipCenterY: Float = 600f,
        bodyHeight: Float = 800f,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            shoulderCenterY = shoulderCenterY,
            hipCenterY = hipCenterY,
            bodyHeight = bodyHeight,
        )
    }
}
