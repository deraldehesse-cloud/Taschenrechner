package de.voicecalc.voice

class PttGesture(
    private val holdThresholdMs: Long = 400L
) {
    enum class PressAction { START, CANCEL }
    enum class ReleaseAction { NONE, STOP }

    private var pressStartMs: Long? = null
    private var pressStartedSession = false

    fun onPress(nowMs: Long, sessionActive: Boolean): PressAction {
        return if (sessionActive) {
            pressStartMs = null
            pressStartedSession = false
            PressAction.CANCEL
        } else {
            pressStartMs = nowMs
            pressStartedSession = true
            PressAction.START
        }
    }

    fun onRelease(nowMs: Long): ReleaseAction {
        val startMs = pressStartMs
        val started = pressStartedSession
        pressStartMs = null
        pressStartedSession = false

        if (!started || startMs == null) {
            return ReleaseAction.NONE
        }
        return if (nowMs - startMs >= holdThresholdMs) {
            ReleaseAction.STOP
        } else {
            ReleaseAction.NONE
        }
    }
}
