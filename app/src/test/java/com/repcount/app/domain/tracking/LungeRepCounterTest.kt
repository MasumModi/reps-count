package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LungeRepCounterTest {
    @Test
    fun countsRepAfterDepthAndReturnToStanding() {
        lungeCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(standing(), timestampMillis = 0)
            counter.process(bottom(), timestampMillis = 400)
            val output = counter.process(standing(), timestampMillis = 1_000)

            assertTrue("${scenario.name} should count a full rep", output.completedRep)
            assertEquals(1, output.repCount)
            assertEquals(TrackingCue.GoodRep, output.cue)
        }
    }

    @Test
    fun doesNotCountPartialRepWithoutDepth() {
        lungeCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(standing(), timestampMillis = 0)
            counter.process(partial(), timestampMillis = 300)
            val output = counter.process(standing(), timestampMillis = 900)

            assertFalse("${scenario.name} should reject partial depth", output.completedRep)
            assertEquals(0, output.repCount)
        }
    }

    @Test
    fun losingVisibilityClearsPartialDepth() {
        lungeCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(standing(), timestampMillis = 0)
            counter.process(bottom(), timestampMillis = 300)
            counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
            val output = counter.process(standing(), timestampMillis = 1_100)

            assertFalse("${scenario.name} should clear depth when body is lost", output.completedRep)
            assertEquals(0, output.repCount)
        }
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        lungeCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(standing(), timestampMillis = 0)
            counter.process(bottom(), timestampMillis = 300)
            val first = counter.process(standing(), timestampMillis = 1_000)
            counter.process(bottom(), timestampMillis = 1_100)
            val jitter = counter.process(standing(), timestampMillis = 1_250)

            assertTrue("${scenario.name} should count the first rep", first.completedRep)
            assertFalse("${scenario.name} should debounce jitter", jitter.completedRep)
            assertEquals(1, jitter.repCount)
        }
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        lungeCounters(targetReps = 2).forEach { scenario ->
            val counter = scenario.create()

            counter.process(standing(), timestampMillis = 0)
            counter.process(bottom(), timestampMillis = 300)
            counter.process(standing(), timestampMillis = 1_000)
            counter.process(bottom(), timestampMillis = 1_700)
            val output = counter.process(standing(), timestampMillis = 2_500)

            assertTrue("${scenario.name} should count the second rep", output.completedRep)
            assertEquals(2, output.repCount)
            assertEquals(TrackingCue.SetComplete, output.cue)
        }
    }

    private fun lungeCounters(targetReps: Int): List<CounterScenario> {
        return listOf(
            CounterScenario("lunges") { LungeRepCounter(targetReps) },
            CounterScenario("reverse lunges") { ReverseLungeRepCounter(targetReps) },
            CounterScenario("split squats") { SplitSquatRepCounter(targetReps) },
        )
    }

    private fun standing(): PoseMetrics {
        return metrics(frontKneeAngle = 168f, rearKneeAngle = 166f, hipY = 400f)
    }

    private fun partial(): PoseMetrics {
        return metrics(frontKneeAngle = 130f, rearKneeAngle = 156f, hipY = 450f)
    }

    private fun bottom(): PoseMetrics {
        return metrics(frontKneeAngle = 96f, rearKneeAngle = 142f, hipY = 520f)
    }

    private fun metrics(frontKneeAngle: Float, rearKneeAngle: Float, hipY: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = (frontKneeAngle + rearKneeAngle) / 2f,
            leftKneeAngle = frontKneeAngle,
            rightKneeAngle = rearKneeAngle,
            visible = true,
            confidence = 0.9f,
            hipCenterY = hipY,
            bodyHeight = 900f,
        )
    }

    private data class CounterScenario(
        val name: String,
        val create: () -> ExerciseRepCounter,
    )
}
