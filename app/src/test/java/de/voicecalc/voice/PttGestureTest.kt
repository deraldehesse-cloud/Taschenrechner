package de.voicecalc.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class PttGestureTest {

    @Test
    fun pressWithoutActiveSessionStartsAndShortReleaseKeepsRunning() {
        val gesture = PttGesture(holdThresholdMs = 400L)

        assertEquals(
            PttGesture.PressAction.START,
            gesture.onPress(nowMs = 1_000L, sessionActive = false)
        )
        assertEquals(
            PttGesture.ReleaseAction.NONE,
            gesture.onRelease(nowMs = 1_399L)
        )
    }

    @Test
    fun pressWithoutActiveSessionAndLongReleaseStops() {
        val gesture = PttGesture(holdThresholdMs = 400L)

        assertEquals(
            PttGesture.PressAction.START,
            gesture.onPress(nowMs = 1_000L, sessionActive = false)
        )
        assertEquals(
            PttGesture.ReleaseAction.STOP,
            gesture.onRelease(nowMs = 1_400L)
        )
    }

    @Test
    fun pressWithActiveSessionCancelsAndReleaseAlwaysReturnsNone() {
        val gesture = PttGesture(holdThresholdMs = 400L)

        assertEquals(
            PttGesture.PressAction.CANCEL,
            gesture.onPress(nowMs = 2_000L, sessionActive = true)
        )
        assertEquals(
            PttGesture.ReleaseAction.NONE,
            gesture.onRelease(nowMs = 3_500L)
        )
    }

    @Test
    fun releaseWithoutPressReturnsNone() {
        val gesture = PttGesture()

        assertEquals(
            PttGesture.ReleaseAction.NONE,
            gesture.onRelease(nowMs = 5_000L)
        )
    }

    @Test
    fun secondReleaseAfterPressReturnsNone() {
        val gesture = PttGesture(holdThresholdMs = 400L)

        gesture.onPress(nowMs = 1_000L, sessionActive = false)
        assertEquals(PttGesture.ReleaseAction.STOP, gesture.onRelease(nowMs = 1_600L))
        assertEquals(PttGesture.ReleaseAction.NONE, gesture.onRelease(nowMs = 2_000L))
    }

    @Test
    fun tapToStartThenTapToCancelThenHoldToSpeak() {
        val gesture = PttGesture(holdThresholdMs = 300L)

        // Tippen startet Aufnahme
        assertEquals(PttGesture.PressAction.START, gesture.onPress(100L, sessionActive = false))
        assertEquals(PttGesture.ReleaseAction.NONE, gesture.onRelease(250L))

        // Erneutes Tippen während aktiver Sitzung bricht ab
        assertEquals(PttGesture.PressAction.CANCEL, gesture.onPress(500L, sessionActive = true))
        assertEquals(PttGesture.ReleaseAction.NONE, gesture.onRelease(600L))

        // Halten startet und beendet beim Loslassen
        assertEquals(PttGesture.PressAction.START, gesture.onPress(1_000L, sessionActive = false))
        assertEquals(PttGesture.ReleaseAction.STOP, gesture.onRelease(1_500L))
    }
}
