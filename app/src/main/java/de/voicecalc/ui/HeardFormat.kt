package de.voicecalc.ui

import de.voicecalc.ui.model.AppLanguage

/** Formatiert STT-Kandidaten für die dezente „Gehört“-Zeile. */
fun formatHeard(
    candidates: List<String>,
    language: AppLanguage = AppLanguage.DE
): String {
    if (candidates.isEmpty()) return ""
    val quoted = candidates.joinToString(" | ") { "\"$it\"" }
    return "${UiStrings.of(language).heardPrefix} $quoted"
}
