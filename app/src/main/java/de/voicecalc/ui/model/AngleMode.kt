package de.voicecalc.ui.model

/** Winkelmaß für sin/cos/tan und asin/acos/atan. */
enum class AngleMode(val label: String) {
    DEG("DEG"),
    RAD("RAD");

    fun toggled(): AngleMode = if (this == DEG) RAD else DEG

    companion object {
        /** Gespeicherten Wert lesen; Unbekanntes oder Fehlendes ergibt DEG. */
        fun fromStored(value: String?): AngleMode = entries.firstOrNull { it.name == value } ?: DEG
    }
}
