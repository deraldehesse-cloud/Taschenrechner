package de.voicecalc.ui.model

enum class CalcMode(val label: String) {
    STD("STD"),
    SCI("SCI"),
    PROG("PROG"),
    UNIT("UNIT"),
    VAR("VAR")
}

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val numericValue: Double? = null
)

data class CalculatorUiState(
    val language: AppLanguage = AppLanguage.DE,
    val angleMode: AngleMode = AngleMode.DEG,
    val mode: CalcMode = CalcMode.STD,
    val expression: String = "",
    val result: String = "0",
    val lastNumericResult: Double? = null,
    val isFractionView: Boolean = false,
    val secondaryReadout: String = "",
    val voiceTranscript: String = "",
    val history: List<HistoryEntry> = emptyList(),
    val variables: Map<String, Double> = emptyMap(),
    val isListening: Boolean = false,
    val isHandsFree: Boolean = false,
    val justEvaluated: Boolean = false,
    val isError: Boolean = false,
    /** STT-Alternativen bei Fehler — für die „Gehört“-Zeile. */
    val heardCandidates: List<String> = emptyList()
)
