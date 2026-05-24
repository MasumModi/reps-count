package com.repcount.app.tracking

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot

data class PosePoint(
    val x: Float,
    val y: Float,
    val confidence: Float,
)

data class BodyPose(
    val imageWidth: Int,
    val imageHeight: Int,
    val leftShoulder: PosePoint?,
    val rightShoulder: PosePoint?,
    val leftHip: PosePoint?,
    val rightHip: PosePoint?,
    val leftKnee: PosePoint?,
    val rightKnee: PosePoint?,
    val leftAnkle: PosePoint?,
    val rightAnkle: PosePoint?,
) {
    val points: List<PosePoint> = listOfNotNull(
        leftShoulder,
        rightShoulder,
        leftHip,
        rightHip,
        leftKnee,
        rightKnee,
        leftAnkle,
        rightAnkle,
    )

    fun toMetrics(minConfidence: Float = 0.35f): PoseMetrics {
        val lowerBodyPoints = listOfNotNull(leftHip, rightHip, leftKnee, rightKnee, leftAnkle, rightAnkle)
        if (lowerBodyPoints.size < 6 || lowerBodyPoints.any { it.confidence < minConfidence }) {
            return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        }

        val leftHipPoint = leftHip ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightHipPoint = rightHip ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val leftKneePoint = leftKnee ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightKneePoint = rightKnee ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val leftAnklePoint = leftAnkle ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightAnklePoint = rightAnkle ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)

        val leftAngle = angle(leftHipPoint, leftKneePoint, leftAnklePoint)
        val rightAngle = angle(rightHipPoint, rightKneePoint, rightAnklePoint)
        val hipCenter = midpoint(leftHipPoint, rightHipPoint)
        val kneeCenter = midpoint(leftKneePoint, rightKneePoint)
        val ankleCenter = midpoint(leftAnklePoint, rightAnklePoint)
        val shoulderCenter = averagePoint(
            listOfNotNull(leftShoulder, rightShoulder).filter { it.confidence >= minConfidence },
        )
        val bodyHeight = when {
            shoulderCenter != null -> abs(ankleCenter.y - shoulderCenter.y)
            else -> abs(ankleCenter.y - hipCenter.y)
        }.coerceAtLeast(1f)
        val kneeToAnkle = abs(ankleCenter.y - kneeCenter.y).coerceAtLeast(1f)
        val hipToKneeRatio = (kneeCenter.y - hipCenter.y) / kneeToAnkle
        val confidence = (lowerBodyPoints + listOfNotNull(leftShoulder, rightShoulder))
            .map { it.confidence }
            .average()
            .toFloat()
        return PoseMetrics(
            averageKneeAngle = (leftAngle + rightAngle) / 2f,
            visible = true,
            confidence = confidence,
            hipCenterY = hipCenter.y,
            kneeCenterY = kneeCenter.y,
            ankleCenterY = ankleCenter.y,
            shoulderCenterY = shoulderCenter?.y,
            bodyHeight = bodyHeight,
            hipToKneeRatio = hipToKneeRatio,
        )
    }
}

data class PoseMetrics(
    val averageKneeAngle: Float?,
    val visible: Boolean,
    val confidence: Float,
    val hipCenterY: Float? = null,
    val kneeCenterY: Float? = null,
    val ankleCenterY: Float? = null,
    val shoulderCenterY: Float? = null,
    val bodyHeight: Float? = null,
    val hipToKneeRatio: Float? = null,
)

private fun midpoint(a: PosePoint, b: PosePoint): PosePoint {
    return PosePoint(
        x = (a.x + b.x) / 2f,
        y = (a.y + b.y) / 2f,
        confidence = minOf(a.confidence, b.confidence),
    )
}

private fun averagePoint(points: List<PosePoint>): PosePoint? {
    if (points.isEmpty()) return null
    return PosePoint(
        x = points.sumOf { it.x.toDouble() }.toFloat() / points.size,
        y = points.sumOf { it.y.toDouble() }.toFloat() / points.size,
        confidence = points.minOf { it.confidence },
    )
}

private fun angle(a: PosePoint, b: PosePoint, c: PosePoint): Float {
    val abX = a.x - b.x
    val abY = a.y - b.y
    val cbX = c.x - b.x
    val cbY = c.y - b.y
    val dot = abX * cbX + abY * cbY
    val magnitude = hypot(abX, abY) * hypot(cbX, cbY)
    if (magnitude == 0f) return 0f
    return Math.toDegrees(acos((dot / magnitude).coerceIn(-1f, 1f)).toDouble()).toFloat()
}
