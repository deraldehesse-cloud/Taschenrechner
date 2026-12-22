package de.voicecalc.ui.model

import java.util.Locale

/** Umschaltbare App-Sprache (UI, Zahlenformat und Spracheingabe). */
enum class AppLanguage(val label: String, val speechTag: String, val numberLocale: Locale) {
    DE("DE", "de-DE", Locale.GERMANY),
    EN("EN", "en-US", Locale.US);

    fun toggled(): AppLanguage = if (this == DE) EN else DE

    companion object {
        /** Gespeicherten Wert lesen; Unbekanntes oder Fehlendes ergibt Deutsch. */
        fun fromStored(value: String?): AppLanguage = entries.firstOrNull { it.name == value } ?: DE
    }
}
