package de.voicecalc.engine

import de.voicecalc.ui.model.AppLanguage
import java.util.Locale

enum class VoiceCommand {
    STOP,
    CLEAR,
    CLEAR_HISTORY,
    SUM_HISTORY
}

private val MULTI_SPACE = Regex("""\s+""")
private val TRAILING_PUNCT = Regex("""[.?!=\s]+$""")
private val LEADING_BITTE = Regex("""^bitte\s+""")
private val TRAILING_BITTE = Regex("""\s+bitte$""")
private val LEADING_DIE = Regex("""^die\s+""")
private val LEADING_PLEASE = Regex("""^please\s+""")
private val TRAILING_PLEASE = Regex("""\s+please$""")
private val LEADING_THE = Regex("""^the\s+""")

private val SUM_HISTORY_DE = setOf(
    "addiere alles zusammen",
    "alles zusammenrechnen",
    "alles addieren",
    "addiere alles",
    "summe aller ergebnisse",
    "gesamtsumme"
)

private val SUM_HISTORY_EN = setOf(
    "add everything together",
    "add everything",
    "add all together",
    "sum all results",
    "total of all"
)

private fun normalizeForSumHistory(normalized: String, language: AppLanguage): String {
    var s = MULTI_SPACE.replace(normalized, " ").trim()
    s = TRAILING_PUNCT.replace(s, "").trim()
    when (language) {
        AppLanguage.DE -> {
            s = LEADING_BITTE.replace(s, "")
            s = TRAILING_BITTE.replace(s, "")
            s = TRAILING_PUNCT.replace(s, "").trim()
            s = LEADING_DIE.replace(s, "")
        }

        AppLanguage.EN -> {
            s = LEADING_PLEASE.replace(s, "")
            s = TRAILING_PLEASE.replace(s, "")
            s = TRAILING_PUNCT.replace(s, "").trim()
            s = LEADING_THE.replace(s, "")
        }
    }
    return MULTI_SPACE.replace(s, " ").trim()
}

fun parseVoiceCommand(text: String, language: AppLanguage): VoiceCommand? {
    val normalized = text
        .lowercase(if (language == AppLanguage.DE) Locale.GERMAN else Locale.ROOT)
        .trim()
    if (normalized.isEmpty()) return null

    val exact = when (language) {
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
    if (exact != null) return exact

    val tolerant = normalizeForSumHistory(normalized, language)
    val matchesSum = when (language) {
        AppLanguage.DE -> tolerant in SUM_HISTORY_DE
        AppLanguage.EN -> tolerant in SUM_HISTORY_EN
    }
    return if (matchesSum) VoiceCommand.SUM_HISTORY else null
}
