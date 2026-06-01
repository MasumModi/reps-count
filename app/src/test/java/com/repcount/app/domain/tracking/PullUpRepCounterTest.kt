package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PullUpRepCounterTest {
    @Test
    fun countsRepAfterPullAndReturnToHang() {
        val counter = PullUpRepCounter(targetReps = 12)

        counter.process(hangMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 500)
        val output = counter.process(hangMetrics(), timestampMillis = 1_200)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialPullWithoutTopPosition() {
        val counter = PullUpRepCounter(targetReps = 12)

        counter.process(hangMetrics(), timestampMillis = 0)
        counter.process(partialMetrics(), timestampMillis = 400)
        val output = counter.process(hangMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresOverheadHandsBeforeCounting() {
        val counter = PullUpRepCounter(targetReps = 12)

        val output = counter.process(metrics(elbowAngle = 170f, handsOverShouldersRatio = 0.02f), timestampMillis = 0)

        assertFalse(output.completedRep)
        assertEquals(TrackingCue.ReachOverhead, output.cue)
    }

    @Test
    fun losingVisibilityClearsPartialPull() {
        val counter = PullUpRepCounter(targetReps = 12)

        counter.process(hangMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 400)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 700)
        val output = counter.process(hangMetrics(), timestampMillis = 1_200)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = PullUpRepCounter(targetReps = 12)

        counter.process(hangMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 400)
        val first = counter.process(hangMetrics(), timestampMillis = 1_100)
        counter.process(topMetrics(), timestampMillis = 1_200)
        val jitter = counter.process(hangMetrics(), timestampMillis = 1_350)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = PullUpRepCounter(targetReps = 2)

        counter.process(hangMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 400)
        counter.process(hangMetrics(), timestampMillis = 1_100)
        counter.process(topMetrics(), timestampMillis = 1_900)
        val output = counter.process(hangMetrics(), timestampMillis = 2_700)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun hangMetrics(): PoseMetrics = metrics(elbowAngle = 170f)

    private fun partialMetrics(): PoseMetrics = metrics(elbowAngle = 126f)

    private fun topMetrics(): PoseMetrics = metrics(elbowAngle = 95f)

    private fun metrics(
        elbowAngle: Float,
        handsOverShouldersRatio: Float = 0.12f,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            averageElbowAngle = elbowAngle,
            handsOverShouldersRatio = handsOverShouldersRatio,
        )
    }
}
