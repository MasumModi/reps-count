package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrunchRepCounterTest {
    @Test
    fun countsRepAfterCrunchAndReturnToFloor() {
        val counter = CrunchRepCounter(targetReps = 12)

        counter.process(downMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 400)
        val output = counter.process(downMetrics(), timestampMillis = 1_000)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialCrunch() {
        val counter = CrunchRepCounter(targetReps = 12)

        counter.process(downMetrics(), timestampMillis = 0)
        counter.process(partialMetrics(), timestampMillis = 300)
        val output = counter.process(downMetrics(), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun losingVisibilityClearsPartialCrunch() {
        val counter = CrunchRepCounter(targetReps = 12)

        counter.process(downMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 300)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
        val output = counter.process(downMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = CrunchRepCounter(targetReps = 12)

        counter.process(downMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 300)
        val first = counter.process(downMetrics(), timestampMillis = 1_000)
        counter.process(topMetrics(), timestampMillis = 1_100)
        val jitter = counter.process(downMetrics(), timestampMillis = 1_250)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = CrunchRepCounter(targetReps = 2)

        counter.process(downMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 300)
        counter.process(downMetrics(), timestampMillis = 1_000)
        counter.process(topMetrics(), timestampMillis = 1_700)
        val output = counter.process(downMetrics(), timestampMillis = 2_500)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun downMetrics(): PoseMetrics = metrics(shoulderY = 460f)

    private fun partialMetrics(): PoseMetrics = metrics(shoulderY = 320f)

    private fun topMetrics(): PoseMetrics = metrics(shoulderY = 220f)

    private fun metrics(shoulderY: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            shoulderCenterY = shoulderY,
            hipCenterY = 500f,
            bodyHeight = 1_000f,
        )
    }
}
