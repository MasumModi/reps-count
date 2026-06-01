package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackExtensionRepCounterTest {
    @Test
    fun countsRepAfterLiftAndReturnToFloor() {
        val counter = BackExtensionRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 400)
        val output = counter.process(floorMetrics(), timestampMillis = 1_000)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialLift() {
        val counter = BackExtensionRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(partialMetrics(), timestampMillis = 300)
        val output = counter.process(floorMetrics(), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun losingVisibilityClearsPartialLift() {
        val counter = BackExtensionRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 300)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
        val output = counter.process(floorMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = BackExtensionRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 300)
        val first = counter.process(floorMetrics(), timestampMillis = 1_000)
        counter.process(raisedMetrics(), timestampMillis = 1_100)
        val jitter = counter.process(floorMetrics(), timestampMillis = 1_250)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = BackExtensionRepCounter(targetReps = 2)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 300)
        counter.process(floorMetrics(), timestampMillis = 1_000)
        counter.process(raisedMetrics(), timestampMillis = 1_700)
        val output = counter.process(floorMetrics(), timestampMillis = 2_500)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun floorMetrics(): PoseMetrics = metrics(shoulderY = 470f)

    private fun partialMetrics(): PoseMetrics = metrics(shoulderY = 440f)

    private fun raisedMetrics(): PoseMetrics = metrics(shoulderY = 390f)

    private fun metrics(shoulderY: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            shoulderCenterY = shoulderY,
            hipCenterY = 500f,
            bodyLength = 1_000f,
        )
    }
}
