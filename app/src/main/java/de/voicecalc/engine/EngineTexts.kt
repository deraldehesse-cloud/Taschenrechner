package de.voicecalc.engine

import de.voicecalc.ui.model.AppLanguage

internal object EngineTexts {

    private val errorMap = mapOf(
        "Durch 0 nicht möglich" to "Cannot divide by 0",
        "Klammer nicht geschlossen" to "Unclosed parenthesis",
        "Ungültige Eingabe" to "Invalid input",
        "Nicht verstanden" to "Not understood",
        "Wurzel aus negativer Zahl" to "Root of negative number",
        "Wurzel nicht definiert" to "Root undefined",
        "Fakultät nicht definiert" to "Factorial undefined",
        "Nur Werte von -1 bis 1" to "Only values from -1 to 1",
        "Tangens nicht definiert" to "Tangent undefined",
        "Logarithmus undefiniert" to "Logarithm undefined",
        "Ergebnis zu groß" to "Result too large",
        "Verlauf ist leer" to "History is empty",
        "Keine Zahlen im Verlauf" to "No numbers in history"
    )

    private const val UNKNOWN_VAR_DE = "Unbekannte Variable"
    private const val UNKNOWN_VAR_EN = "Unknown variable"

    private val QUERSUMME_WORD = Regex("""(?<![\p{L}\p{N}_])quersumme(?![\p{L}\p{N}_])""")

    fun localize(result: CalcResult, language: AppLanguage): CalcResult {
        if (language == AppLanguage.DE) return result

        val localizedResultText = if (result.isError) {
            translateError(result.resultText)
        } else {
            result.resultText
        }

        val localizedSecondary = result.secondaryReadout
            .replace("Gespeichert:", "Stored:")
            .replace("BRUCH:", "FRAC:")

        val localizedDisplay = if (!result.isError) {
            QUERSUMME_WORD.replace(result.displayExpression, "digit sum")
        } else {
            result.displayExpression
        }

        return result.copy(
            displayExpression = localizedDisplay,
            resultText = localizedResultText,
            secondaryReadout = localizedSecondary
        )
    }

    private fun translateError(message: String): String {
        errorMap[message]?.let { return it }
        if (message.startsWith(UNKNOWN_VAR_DE)) {
            return UNKNOWN_VAR_EN + message.removePrefix(UNKNOWN_VAR_DE)
        }
        return message
    }
}
