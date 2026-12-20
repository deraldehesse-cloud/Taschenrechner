package de.voicecalc.engine

data class CalcResult(
    val displayExpression: String,
    val resultText: String,
    val numericValue: Double? = null,
    val secondaryReadout: String = "",
    val isError: Boolean = false,
    val isFractionDisplay: Boolean = false
)

/** Ergebnis der Kandidaten-Auswertung: gewählter String + CalcResult. */
data class CandidateResult(
    val chosen: String,
    val result: CalcResult
)
