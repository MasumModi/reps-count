package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SquatRepCounterTest {
    @Test
    fun countsRepAfterBottomAndReturnToStanding() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(metrics(170f), timestampMillis = 0)
        counter.process(metrics(135f), timestampMillis = 200)
        counter.process(metrics(100f), timestampMillis = 400)
        val output = counter.process(metrics(166f), timestampMillis = 1000)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialRepWithoutDepth() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(metrics(170f), timestampMillis = 0)
        counter.process(metrics(130f), timestampMillis = 200)
        val output = counter.process(metrics(166f), timestampMillis = 700)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun countsFrontCameraSquatUsingHipDepthWhenKneeAngleIsNoisy() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(frontMetrics(angle = 166f, hipY = 400f, kneeY = 700f, ankleY = 1_000f), timestampMillis = 0)
        counter.process(frontMetrics(angle = 150f, hipY = 500f, kneeY = 690f, ankleY = 1_000f), timestampMillis = 300)
        counter.process(frontMetrics(angle = 146f, hipY = 545f, kneeY = 680f, ankleY = 1_000f), timestampMillis = 650)
        val output = counter.process(frontMetrics(angle = 148f, hipY = 406f, kneeY = 700f, ankleY = 1_000f), timestampMillis = 1_300)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
    }

    @Test
    fun doesNotCountFrontCameraPartialHipDrop() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(frontMetrics(angle = 166f, hipY = 400f, kneeY = 700f, ankleY = 1_000f), timestampMillis = 0)
        counter.process(frontMetrics(angle = 148f, hipY = 470f, kneeY = 690f, ankleY = 1_000f), timestampMillis = 300)
        val output = counter.process(frontMetrics(angle = 148f, hipY = 405f, kneeY = 700f, ankleY = 1_000f), timestampMillis = 1_000)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresStandingCalibrationBeforeCounting() {
        val counter = SquatRepCounter(targetReps = 12)

        val bottom = counter.process(metrics(100f), timestampMillis = 0)
        val top = counter.process(metrics(166f), timestampMillis = 800)

        assertEquals(TrackingCue.StandTall, bottom.cue)
        assertFalse(top.completedRep)
        assertEquals(0, top.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(metrics(170f), timestampMillis = 0)
        counter.process(metrics(100f), timestampMillis = 200)
        val first = counter.process(metrics(166f), timestampMillis = 900)
        counter.process(metrics(100f), timestampMillis = 1000)
        val jitter = counter.process(metrics(166f), timestampMillis = 1200)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun ignoresFramesWithoutFullBodyConfidence() {
        val counter = SquatRepCounter(targetReps = 12)

        val output = counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f))

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.FullBodyInFrame, output.cue)
    }

    @Test
    fun losingBodyVisibilityClearsPartialRepDepth() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(metrics(170f), timestampMillis = 0)
        counter.process(metrics(100f), timestampMillis = 300)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
        val output = counter.process(metrics(166f), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun pausePreventsCountingUntilResumed() {
        val counter = SquatRepCounter(targetReps = 12)

        counter.process(metrics(170f), timestampMillis = 0)
        counter.process(metrics(100f), timestampMillis = 200)
        counter.pause()
        val paused = counter.process(metrics(166f), timestampMillis = 900)
        counter.resume()
        counter.process(metrics(100f), timestampMillis = 1200)
        val resumed = counter.process(metrics(166f), timestampMillis = 1900)

        assertFalse(paused.completedRep)
        assertEquals(TrackingCue.Paused, paused.cue)
        assertTrue(resumed.completedRep)
        assertEquals(1, resumed.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = SquatRepCounter(targetReps = 2)

        counter.process(metrics(170f), timestampMillis = 0)
        counter.process(metrics(100f), timestampMillis = 200)
        counter.process(metrics(166f), timestampMillis = 900)
        counter.process(metrics(100f), timestampMillis = 1700)
        val output = counter.process(metrics(166f), timestampMillis = 2500)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun metrics(angle: Float): PoseMetrics {
        return PoseMetrics(averageKneeAngle = angle, visible = true, confidence = 0.9f)
    }

    private fun frontMetrics(angle: Float, hipY: Float, kneeY: Float, ankleY: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = angle,
            visible = true,
            confidence = 0.86f,
            hipCenterY = hipY,
            kneeCenterY = kneeY,
            ankleCenterY = ankleY,
            shoulderCenterY = 100f,
            bodyHeight = 900f,
            hipToKneeRatio = (kneeY - hipY) / (ankleY - kneeY),
        )
    }
}
