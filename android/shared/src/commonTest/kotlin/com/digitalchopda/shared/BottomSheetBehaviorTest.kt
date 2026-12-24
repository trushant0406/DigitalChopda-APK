package com.digitalchopda.shared

import com.digitalchopda.shared.core.designsystem.shouldDismissSheetOnHeaderDrag
import com.digitalchopda.shared.core.designsystem.shouldPromptDiscardOnDismiss
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BottomSheetBehaviorTest {

    private val thresholdPx = 288f // ~96dp at 3x density
    private val flingVelocityPx = 3600f // ~1200dp/s at 3x density

    @Test
    fun headerDragAboveThresholdDismissesEvenWithZeroVelocity() {
        assertTrue(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 288f,
                velocityY = 0f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
        assertTrue(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 420f,
                velocityY = 100f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
    }

    @Test
    fun headerDragBelowThresholdAndSlowReleaseStaysOpen() {
        assertFalse(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 120f,
                velocityY = 400f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
        assertFalse(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 287f,
                velocityY = 3599f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
    }

    @Test
    fun headerFastFlingDownAfterMinimalPullDismisses() {
        assertTrue(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 40f,
                velocityY = 3600f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
    }

    @Test
    fun headerUpwardOrZeroPullNeverDismissesEvenWithHighVelocity() {
        assertFalse(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 0f,
                velocityY = 8000f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
        assertFalse(
            shouldDismissSheetOnHeaderDrag(
                offsetY = -50f,
                velocityY = 8000f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
        assertFalse(
            shouldDismissSheetOnHeaderDrag(
                offsetY = 10f,
                velocityY = 8000f,
                thresholdPx = thresholdPx,
                flingVelocityPx = flingVelocityPx
            )
        )
    }

    @Test
    fun discardPromptShownOnlyWhenUnsavedChangesExist() {
        assertTrue(shouldPromptDiscardOnDismiss(hasUnsavedChanges = true))
        assertFalse(shouldPromptDiscardOnDismiss(hasUnsavedChanges = false))
    }
}
