package de.voicecalc.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import de.voicecalc.ui.UiStrings
import de.voicecalc.ui.model.AppLanguage

class VoiceController(
    context: Context,
    private val onPartialResult: (String) -> Unit,
    private val onFinalResult: (List<String>) -> Unit,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onHandsFreeStopped: () -> Unit,
    private val onError: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val pttGesture = PttGesture()
    private var recognizer: SpeechRecognizer? = null

    private var isHandsFreeActive = false
    private var pausedByLifecycle = false
    private var sessionActive = false
    private var pendingStopAfterReady = false
    private var suppressCallbacks = false
    private var isListening = false
    private var isDestroyed = false
    private var consecutiveErrors = 0
    private var language: AppLanguage = AppLanguage.DE

    private val strings: UiStrings
        get() = UiStrings.of(language)

    private val restartRunnable = Runnable {
        if (!isDestroyed && isHandsFreeActive && !pausedByLifecycle && !sessionActive) {
            startInternal()
        }
    }

    init {
        mainHandler.post { initRecognizer() }
    }

    private fun initRecognizer() {
        if (isDestroyed) return
        recognizer?.destroy()
        recognizer = null

        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError(strings.noSpeechService)
            return
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (isDestroyed || !sessionActive || suppressCallbacks) return
                    consecutiveErrors = 0
                    isListening = true
                    onListeningChanged(true)
                    if (pendingStopAfterReady) {
                        pendingStopAfterReady = false
                        recognizer?.stopListening()
                    }
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {}

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    if (isDestroyed || !sessionActive || suppressCallbacks) return
                    isListening = false
                    onListeningChanged(false)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    if (isDestroyed || !sessionActive || suppressCallbacks) return
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        onPartialResult(partial)
                    }
                }

                override fun onResults(results: Bundle?) {
                    if (isDestroyed || !sessionActive || suppressCallbacks) return
                    sessionActive = false
                    pendingStopAfterReady = false
                    consecutiveErrors = 0
                    isListening = false
                    onListeningChanged(false)

                    val candidates = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.map { it.trim() }
                        ?.filter { it.isNotBlank() }
                        .orEmpty()

                    if (candidates.isNotEmpty()) {
                        onFinalResult(candidates)
                    }

                    // Im Hands-Free-Modus nach kurzer Pause weiter zuhören
                    scheduleHandsFreeRestart(delayMs = 800L)
                }

                override fun onError(error: Int) {
                    if (isDestroyed || !sessionActive || suppressCallbacks) return
                    sessionActive = false
                    pendingStopAfterReady = false
                    isListening = false
                    onListeningChanged(false)

                    when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                            // Stille im Hands-Free-Modus ist normal -> leise neu starten
                            if (isHandsFreeActive && !pausedByLifecycle) {
                                scheduleHandsFreeRestart(delayMs = 600L)
                            } else if (!pausedByLifecycle) {
                                onError(strings.notUnderstood)
                            }
                        }

                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                            stopHandsFreeWithError(strings.micPermissionMissing)
                        }

                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                            cancelRecognizerQuietly()
                            handleRetryableError(strings.speechServiceBusy)
                        }

                        else -> {
                            handleRetryableError(strings.speechError(error))
                        }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun handleRetryableError(message: String) {
        if (!isHandsFreeActive || pausedByLifecycle) {
            if (!pausedByLifecycle) onError(message)
            return
        }
        consecutiveErrors++
        if (consecutiveErrors >= MAX_CONSECUTIVE_ERRORS) {
            stopHandsFreeWithError("${strings.handsFreePausedPrefix}$message")
        } else {
            val backoffMs = 1000L * consecutiveErrors
            scheduleHandsFreeRestart(delayMs = backoffMs)
        }
    }

    private fun stopHandsFreeWithError(message: String) {
        isHandsFreeActive = false
        pausedByLifecycle = false
        consecutiveErrors = 0
        mainHandler.removeCallbacks(restartRunnable)
        onHandsFreeStopped()
        onError(message)
    }

    // --- Sprache ---
    fun setLanguage(language: AppLanguage) {
        if (isDestroyed) return
        if (this.language == language) return
        this.language = language

        if (sessionActive) {
            cancelSessionInternal()
            scheduleHandsFreeRestart(delayMs = 400L)
        }
    }

    // --- Tippen & Halten (SPRECHEN) ---
    fun onSpeakPressed() {
        if (isDestroyed) return
        val nowMs = SystemClock.elapsedRealtime()
        if (isHandsFreeActive) {
            isHandsFreeActive = false
            pausedByLifecycle = false
            consecutiveErrors = 0
            mainHandler.removeCallbacks(restartRunnable)
            onHandsFreeStopped()
            if (sessionActive) {
                cancelSessionInternal()
            }
            pttGesture.onPress(nowMs, sessionActive = false)
            startInternal()
            return
        }

        when (pttGesture.onPress(nowMs, sessionActive = sessionActive)) {
            PttGesture.PressAction.START -> {
                mainHandler.removeCallbacks(restartRunnable)
                consecutiveErrors = 0
                startInternal()
            }

            PttGesture.PressAction.CANCEL -> {
                cancelSessionInternal()
            }
        }
    }

    fun onSpeakReleased() {
        if (isDestroyed) return
        if (pttGesture.onRelease(SystemClock.elapsedRealtime()) == PttGesture.ReleaseAction.STOP) {
            stopCurrentSession()
        }
    }

    private fun stopCurrentSession() {
        if (!sessionActive) return
        if (!isListening) {
            pendingStopAfterReady = true
            return
        }
        mainHandler.post {
            if (!isDestroyed && sessionActive && isListening) {
                recognizer?.stopListening()
            }
        }
    }

    private fun cancelSessionInternal() {
        sessionActive = false
        pendingStopAfterReady = false
        isListening = false
        onListeningChanged(false)
        mainHandler.post {
            if (!isDestroyed) {
                cancelRecognizerQuietly()
            }
        }
    }

    private fun cancelRecognizerQuietly() {
        suppressCallbacks = true
        try {
            recognizer?.cancel()
        } finally {
            suppressCallbacks = false
        }
    }

    // --- Hands-Free (Dauer-Zuhören) ---
    fun setHandsFree(enabled: Boolean) {
        if (isDestroyed) return
        if (isHandsFreeActive == enabled && !pausedByLifecycle) return

        isHandsFreeActive = enabled
        pausedByLifecycle = false
        consecutiveErrors = 0
        mainHandler.removeCallbacks(restartRunnable)

        if (enabled) {
            startInternal()
        } else if (sessionActive) {
            cancelSessionInternal()
        }
    }

    // --- Android 12+ Lifecycle-Sicherheit (Hintergrund-Mikrofon sperren) ---
    fun onHostPause() {
        mainHandler.removeCallbacks(restartRunnable)
        if (isHandsFreeActive) {
            pausedByLifecycle = true
        }
        if (!isDestroyed && sessionActive) {
            cancelSessionInternal()
        }
    }

    fun onHostResume() {
        if (!isDestroyed && isHandsFreeActive && pausedByLifecycle) {
            pausedByLifecycle = false
            consecutiveErrors = 0
            scheduleHandsFreeRestart(delayMs = 400L)
        }
    }

    private fun startInternal() {
        if (isDestroyed) return
        sessionActive = true
        pendingStopAfterReady = false
        mainHandler.post {
            if (isDestroyed || !sessionActive) return@post
            if (recognizer == null) initRecognizer()
            if (recognizer == null) {
                sessionActive = false
                pendingStopAfterReady = false
                return@post
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.speechTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
            }

            try {
                recognizer?.startListening(intent)
            } catch (_: Exception) {
                sessionActive = false
                pendingStopAfterReady = false
                isListening = false
                onListeningChanged(false)
                onError(strings.speechStartFailed)
            }
        }
    }

    private fun scheduleHandsFreeRestart(delayMs: Long) {
        if (isDestroyed || !isHandsFreeActive || pausedByLifecycle) return
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.postDelayed(restartRunnable, delayMs)
    }

    fun destroy() {
        isDestroyed = true
        sessionActive = false
        pendingStopAfterReady = false
        isListening = false
        isHandsFreeActive = false
        pausedByLifecycle = false
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.post {
            recognizer?.destroy()
            recognizer = null
        }
    }

    private companion object {
        const val MAX_CONSECUTIVE_ERRORS = 5
    }
}
