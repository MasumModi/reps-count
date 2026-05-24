package com.repcount.app.tracking

import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.google.mlkit.vision.pose.PoseDetection
import java.util.concurrent.atomic.AtomicBoolean

class PoseAnalyzer(
    private val onPose: (BodyPose) -> Unit,
    private val onError: (Throwable) -> Unit = {},
) : ImageAnalysis.Analyzer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val processing = AtomicBoolean(false)
    private val detector = PoseDetection.getClient(
        AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
            .build(),
    )

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (!processing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            processing.set(false)
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        detector.process(image)
            .addOnSuccessListener { pose ->
                val bodyPose = BodyPose(
                    imageWidth = image.width,
                    imageHeight = image.height,
                    leftShoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER).toPoint(),
                    rightShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER).toPoint(),
                    leftHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP).toPoint(),
                    rightHip = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP).toPoint(),
                    leftKnee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE).toPoint(),
                    rightKnee = pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE).toPoint(),
                    leftAnkle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE).toPoint(),
                    rightAnkle = pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE).toPoint(),
                )
                mainHandler.post { onPose(bodyPose) }
            }
            .addOnFailureListener { error ->
                mainHandler.post { onError(error) }
            }
            .addOnCompleteListener {
                processing.set(false)
                imageProxy.close()
            }
    }

    fun close() {
        detector.close()
    }
}

private fun PoseLandmark?.toPoint(): PosePoint? {
    return this?.let {
        PosePoint(
            x = it.position.x,
            y = it.position.y,
            confidence = it.inFrameLikelihood,
        )
    }
}
