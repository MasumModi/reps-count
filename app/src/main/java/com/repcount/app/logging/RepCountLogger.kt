package com.repcount.app.logging

import android.util.Log

enum class RecoverableAppEvent(val key: String) {
    SummarySaveFailed("summary_save_failed"),
    LocalDataDeleteFailed("local_data_delete_failed"),
    PoseProcessingFailed("pose_processing_failed"),
    CameraBindFailed("camera_bind_failed"),
}

object RepCountLogger {
    private const val Tag = "RepCount"

    fun recoverableFailure(event: RecoverableAppEvent, error: Throwable) {
        Log.w(Tag, "${event.key}: ${error::class.java.simpleName}")
    }
}
