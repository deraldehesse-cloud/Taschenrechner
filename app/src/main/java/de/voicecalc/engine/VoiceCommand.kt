package de.voicecalc.engine

import de.voicecalc.ui.model.AppLanguage
import java.util.Locale

enum class VoiceCommand {
    STOP,
    CLEAR,
    CLEAR_HISTORY
}

fun parseVoiceCommand(text: String, language: AppLanguage): VoiceCommand? {
    val normalized = text
        .lowercase(if (language == AppLanguage.DE) Locale.GERMAN else Locale.ROOT)
        .trim()
    if (normalized.isEmpty()) return null

    return when (language) {
        AppLanguage.DE -> when (normalized) {
            "stopp", "stop", "pause", "aufhören" -> VoiceCommand.STOP
            "löschen", "alles löschen", "reset", "ac" -> VoiceCommand.CLEAR
            "verlauf löschen", "historie löschen" -> VoiceCommand.CLEAR_HISTORY
            else -> null
        }

        AppLanguage.EN -> when (normalized) {
            "stop", "pause", "stop listening" -> VoiceCommand.STOP
            "clear", "clear all", "delete", "reset", "ac" -> VoiceCommand.CLEAR
            "clear history", "delete history" -> VoiceCommand.CLEAR_HISTORY
            else -> null
        }
    }
}
