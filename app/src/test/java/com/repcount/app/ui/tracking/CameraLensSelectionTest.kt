package com.repcount.app.ui.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CameraLensSelectionTest {
    @Test
    fun prefersFrontCameraWhenAvailable() {
        val lens = selectTrackingCameraLens(
            TrackingCameraAvailability(
                hasFrontCamera = true,
                hasBackCamera = true,
            ),
        )

        assertEquals(TrackingCameraLens.Front, lens)
    }

    @Test
    fun fallsBackToBackCameraWhenFrontCameraIsUnavailable() {
        val lens = selectTrackingCameraLens(
            TrackingCameraAvailability(
                hasFrontCamera = false,
                hasBackCamera = true,
            ),
        )

        assertEquals(TrackingCameraLens.Back, lens)
    }

    @Test
    fun returnsNullWhenNoCameraIsAvailable() {
        val lens = selectTrackingCameraLens(
            TrackingCameraAvailability(
                hasFrontCamera = false,
                hasBackCamera = false,
            ),
        )

        assertNull(lens)
    }
}
