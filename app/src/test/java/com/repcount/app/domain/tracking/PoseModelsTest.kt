package com.repcount.app.domain.tracking

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoseModelsTest {
    @Test
    fun visibleMetricsRequireBothShoulders() {
        val pose = fullBodyPose(leftShoulder = null)

        val metrics = pose.toMetrics()

        assertFalse(metrics.visible)
    }

    @Test
    fun visibleMetricsRejectCriticalLandmarksOutsideFrame() {
        val pose = fullBodyPose(rightAnkle = point(560f, 1_040f))

        val metrics = pose.toMetrics()

        assertFalse(metrics.visible)
    }

    @Test
    fun visibleMetricsAcceptFullBodyInsideFrame() {
        val pose = fullBodyPose()

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
    }

    private fun fullBodyPose(
        leftShoulder: PosePoint? = point(440f, 120f),
        rightShoulder: PosePoint? = point(560f, 120f),
        leftHip: PosePoint? = point(455f, 430f),
        rightHip: PosePoint? = point(545f, 430f),
        leftKnee: PosePoint? = point(455f, 680f),
        rightKnee: PosePoint? = point(545f, 680f),
        leftAnkle: PosePoint? = point(455f, 950f),
        rightAnkle: PosePoint? = point(545f, 950f),
    ): BodyPose {
        return BodyPose(
            imageWidth = 1_000,
            imageHeight = 1_000,
            leftShoulder = leftShoulder,
            rightShoulder = rightShoulder,
            leftHip = leftHip,
            rightHip = rightHip,
            leftKnee = leftKnee,
            rightKnee = rightKnee,
            leftAnkle = leftAnkle,
            rightAnkle = rightAnkle,
        )
    }

    private fun point(x: Float, y: Float): PosePoint {
        return PosePoint(x = x, y = y, confidence = 0.9f)
    }
}
