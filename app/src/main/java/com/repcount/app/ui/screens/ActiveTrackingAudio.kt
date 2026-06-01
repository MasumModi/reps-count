package com.repcount.app.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

internal const val FRAME_REACQUIRE_CUE_INTERVAL_MILLIS = 8_000L

internal suspend fun TextToSpeech.speakAndAwait(text: String, utteranceId: String): Boolean {
    return suspendCancellableCoroutine { continuation ->
        val completed = AtomicBoolean(false)

        fun finish(success: Boolean) {
            if (completed.compareAndSet(false, true)) {
                setOnUtteranceProgressListener(null)
                continuation.resume(success)
            }
        }

        setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(doneUtteranceId: String?) {
                    if (doneUtteranceId == utteranceId) finish(true)
                }

                @Deprecated("Deprecated in Android framework")
                override fun onError(errorUtteranceId: String?) {
                    if (errorUtteranceId == utteranceId) finish(false)
                }

                override fun onError(errorUtteranceId: String?, errorCode: Int) {
                    if (errorUtteranceId == utteranceId) finish(false)
                }
            },
        )

        val result = speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            finish(false)
        }

        continuation.invokeOnCancellation {
            if (completed.compareAndSet(false, true)) {
                setOnUtteranceProgressListener(null)
                stop()
            }
        }
    }
}
