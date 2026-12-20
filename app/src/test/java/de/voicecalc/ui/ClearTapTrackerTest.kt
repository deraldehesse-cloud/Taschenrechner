package de.voicecalc.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClearTapTrackerTest {

    @Test
    fun `einzelner Tap ist kein Doppel-AC`() {
        var now = 1000L
        val tracker = ClearTapTracker(windowMs = 1500, clock = { now })
        assertFalse(tracker.registerTap())
    }

    @Test
    fun `zweiter Tap innerhalb Fenster ist Doppel-AC`() {
        var now = 1000L
        val tracker = ClearTapTracker(windowMs = 1500, clock = { now })
        assertFalse(tracker.registerTap())
        now = 2000L
        assertTrue(tracker.registerTap())
    }

    @Test
    fun `zweiter Tap nach Fenster ist kein Doppel-AC`() {
        var now = 1000L
        val tracker = ClearTapTracker(windowMs = 1500, clock = { now })
        assertFalse(tracker.registerTap())
        now = 3000L
        assertFalse(tracker.registerTap())
    }

    @Test
    fun `nach Doppel-AC zaehlt dritter Tap wieder als einfach`() {
        var now = 1000L
        val tracker = ClearTapTracker(windowMs = 1500, clock = { now })
        assertFalse(tracker.registerTap())
        now = 1500L
        assertTrue(tracker.registerTap())
        now = 1600L
        assertFalse(tracker.registerTap())
    }
}
