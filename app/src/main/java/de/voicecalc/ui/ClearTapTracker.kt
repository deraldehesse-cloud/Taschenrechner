package de.voicecalc.ui

/** Zählt Doppel-AC innerhalb von [windowMs]; nach Treffer zurücksetzen. */
class ClearTapTracker(
    private val windowMs: Long = 1500,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private var lastTapMs: Long = 0L

    fun registerTap(): Boolean {
        val now = clock()
        return if (lastTapMs > 0L && now - lastTapMs <= windowMs) {
            lastTapMs = 0L
            true
        } else {
            lastTapMs = now
            false
        }
    }
}
