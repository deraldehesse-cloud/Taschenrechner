package de.voicecalc.ui

import androidx.compose.runtime.staticCompositionLocalOf
import de.voicecalc.ui.model.AppLanguage
import java.util.Locale

data class UiStrings(
    val speak: String,
    val listening: String,
    val holdToSpeak: String,
    val recordingActive: String,
    val notUnderstood: String,
    val heardPrefix: String,
    val historyCleared: String,
    val cleared: String,
    val handsFreeStopped: String,
    val fractionPrefix: String,
    val decimalPrefix: String,
    val storedPrefix: String,
    val varHint: String,
    val micPermissionDenied: String,
    val micPermissionMissing: String,
    val micReadyHoldToSpeak: String,
    val noSpeechService: String,
    val speechServiceBusy: String,
    val speechErrorTemplate: String,
    val handsFreePausedPrefix: String,
    val speechStartFailed: String,
    val updateAvailable: String,
    val downloadingTemplate: String,
    val installUnknownAppsHint: String,
    val retry: String,
    val install: String,
    val later: String,
    val downloadFailed: String,
    val backLabel: String,
    val deleteLastChar: String,
    val clearHistory: String,
    val switchLanguage: String,
    val secondFunctions: String,
    val switchAngleMode: String
) {
    fun speechError(code: Int): String = String.format(Locale.US, speechErrorTemplate, code)

    fun downloading(percent: Int): String = String.format(Locale.US, downloadingTemplate, percent)

    companion object {
        val DE = UiStrings(
            speak = "SPRECHEN",
            listening = "HÖRE ZU…",
            holdToSpeak = "Tippen oder halten zum Sprechen",
            recordingActive = "Sprachaufnahme aktiv",
            notUnderstood = "Nicht verstanden",
            heardPrefix = "Gehört:",
            historyCleared = "Verlauf geleert",
            cleared = "Gelöscht",
            handsFreeStopped = "Hands-Free beendet",
            fractionPrefix = "BRUCH:",
            decimalPrefix = "DEZ:",
            storedPrefix = "Gespeichert:",
            varHint = "Tippe z. B. x = 15 oder STO",
            micPermissionDenied = "Mikrofon-Berechtigung verweigert",
            micPermissionMissing = "Mikrofon-Berechtigung fehlt",
            micReadyHoldToSpeak = "Mikrofon bereit – tippen oder halten",
            noSpeechService = "Kein Sprachdienst auf dem Gerät verfügbar",
            speechServiceBusy = "Sprachdienst belegt",
            speechErrorTemplate = "Sprachfehler (Code %d)",
            handsFreePausedPrefix = "Hands-Free pausiert: ",
            speechStartFailed = "Spracherkennung konnte nicht gestartet werden",
            updateAvailable = "UPDATE VERFÜGBAR",
            downloadingTemplate = "Lade … %d %%",
            installUnknownAppsHint = "Bitte „Unbekannte Apps installieren“ erlauben und zurückkehren",
            retry = "Erneut",
            install = "Installieren",
            later = "Später",
            downloadFailed = "Download fehlgeschlagen",
            backLabel = "Zurück",
            deleteLastChar = "Letztes Zeichen löschen",
            clearHistory = "Verlauf löschen",
            switchLanguage = "Sprache wechseln",
            secondFunctions = "Zweitbelegung umschalten",
            switchAngleMode = "Winkelmaß wechseln"
        )

        val EN = UiStrings(
            speak = "SPEAK",
            listening = "LISTENING…",
            holdToSpeak = "Tap or hold to speak",
            recordingActive = "Recording",
            notUnderstood = "Not understood",
            heardPrefix = "Heard:",
            historyCleared = "History cleared",
            cleared = "Cleared",
            handsFreeStopped = "Hands-free stopped",
            fractionPrefix = "FRAC:",
            decimalPrefix = "DEC:",
            storedPrefix = "Stored:",
            varHint = "Type e.g. x = 15 or STO",
            micPermissionDenied = "Microphone permission denied",
            micPermissionMissing = "Microphone permission missing",
            micReadyHoldToSpeak = "Microphone ready – tap or hold",
            noSpeechService = "No speech service available",
            speechServiceBusy = "Speech service busy",
            speechErrorTemplate = "Speech error (code %d)",
            handsFreePausedPrefix = "Hands-free paused: ",
            speechStartFailed = "Could not start speech recognition",
            updateAvailable = "UPDATE AVAILABLE",
            downloadingTemplate = "Downloading … %d%%",
            installUnknownAppsHint = "Please allow “Install unknown apps” and return",
            retry = "Retry",
            install = "Install",
            later = "Later",
            downloadFailed = "Download failed",
            backLabel = "Back",
            deleteLastChar = "Delete last character",
            clearHistory = "Clear history",
            switchLanguage = "Switch language",
            secondFunctions = "Toggle second functions",
            switchAngleMode = "Switch angle unit"
        )

        fun of(language: AppLanguage): UiStrings = when (language) {
            AppLanguage.DE -> DE
            AppLanguage.EN -> EN
        }
    }
}

val LocalUiStrings = staticCompositionLocalOf { UiStrings.DE }
