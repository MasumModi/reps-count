package com.repcount.app.data.tracking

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
import com.repcount.app.domain.tracking.BodyPose
import com.repcount.app.domain.tracking.PosePoint
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean

class PoseAnalyzer(
    private val onPose: (BodyPose) -> Unit,
    private val onError: (Throwable) -> Unit = {},
    private val onModelStateChanged: (PoseModelState) -> Unit = {},
    private val resultExecutor: Executor? = null,
    private val transformPose: (ImageProxy, BodyPose) -> BodyPose = { _, pose -> pose },
) : ImageAnalysis.Analyzer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val processing = AtomicBoolean(false)
    private val modelReady = AtomicBoolean(false)
    private val detector = runCatching {
        PoseDetection.getClient(
            AccuratePoseDetectorOptions.Builder()
                .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
                .build(),
        )
    }.onFailure { error ->
        onModelStateChanged(PoseModelState.Failed)
        onError(PoseModelInitializationException(error))
    }.getOrNull()

    init {
        if (detector != null) {
            onModelStateChanged(PoseModelState.Initializing)
        }
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (!processing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }
        val detector = detector
        if (detector == null) {
            processing.set(false)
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
        val task = detector.process(image)
        val successListener = { pose: com.google.mlkit.vision.pose.Pose ->
            if (modelReady.compareAndSet(false, true)) {
                onModelStateChanged(PoseModelState.Ready)
            }
            runCatching {
                transformPose(
                    imageProxy,
                    BodyPose(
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
                        leftElbow = pose.getPoseLandmark(PoseLandmark.LEFT_ELBOW).toPoint(),
                        rightElbow = pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW).toPoint(),
                        leftWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST).toPoint(),
                        rightWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST).toPoint(),
                    ),
                )
            }.onSuccess(onPose)
                .onFailure(onError)
            Unit
        }
        val failureListener = { error: Exception ->
            if (!modelReady.get()) {
                onModelStateChanged(PoseModelState.Failed)
                onError(PoseModelInitializationException(error))
            } else {
                onError(error)
            }
        }
        val completeListener = {
            processing.set(false)
            imageProxy.close()
        }

        if (resultExecutor != null) {
            task.addOnSuccessListener(resultExecutor, successListener)
                .addOnFailureListener(resultExecutor, failureListener)
                .addOnCompleteListener(resultExecutor) {
                    completeListener()
                }
        } else {
            task.addOnSuccessListener { pose ->
                mainHandler.post { successListener(pose) }
            }
            task.addOnFailureListener { error ->
                mainHandler.post { failureListener(error) }
            }
            task.addOnCompleteListener {
                processing.set(false)
                imageProxy.close()
            }
        }
    }

    fun close() {
        detector?.close()
    }
}

enum class PoseModelState {
    Initializing,
    Ready,
    Failed,
}

class PoseModelInitializationException(cause: Throwable) : IllegalStateException("Pose model failed to initialize.", cause)

private fun PoseLandmark?.toPoint(): PosePoint? {
    return this?.let {
        PosePoint(
            x = it.position.x,
            y = it.position.y,
            confidence = it.inFrameLikelihood,
        )
    }
}
