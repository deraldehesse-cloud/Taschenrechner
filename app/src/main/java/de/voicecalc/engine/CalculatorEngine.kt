package de.voicecalc.engine

import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

class CalculatorEngine {

    var language: AppLanguage = AppLanguage.DE

    var angleMode: AngleMode = AngleMode.DEG

    /** true, wenn [name] eine Funktion, Konstante oder ein Operator ist und keine Variable sein darf. */
    fun isReservedName(name: String): Boolean = name.lowercase(Locale.ROOT).trim() in reservedKeywords

    private val variables = mutableMapOf<String, Double>("ans" to 0.0)

    var lastAnswer: Double = 0.0
        private set

    fun getVariables(): Map<String, Double> = variables.toMap()

    fun restoreVariables(saved: Map<String, Double>) {
        variables.putAll(saved)
        saved["ans"]?.let { lastAnswer = it }
    }

    /** Ersetzt den Variablenzustand vollständig (inkl. Entfernen fehlender Keys). */
    private fun resetVariables(snapshot: Map<String, Double>) {
        variables.clear()
        variables.putAll(snapshot)
        snapshot["ans"]?.let { lastAnswer = it }
    }

    fun setVariable(name: String, value: Double) {
        val key = name.lowercase(Locale.GERMAN).trim()
        if (key.isNotEmpty()) {
            variables[key] = value
        }
    }

    /**
     * Wertet Spracherkennungs-Kandidaten der Reihe nach aus.
     * Erster fehlerfreier gewinnt; bei Totalausfall Fehler des ersten Kandidaten.
     */
    fun evaluateCandidates(candidates: List<String>, mode: CalcMode): CandidateResult {
        val usable = candidates.map { it.trim() }.filter { it.isNotBlank() }
        if (usable.isEmpty()) {
            return CandidateResult(
                "",
                EngineTexts.localize(
                    CalcResult(
                        displayExpression = "",
                        resultText = "Nicht verstanden",
                        isError = true
                    ),
                    language
                )
            )
        }

        val snapshot = getVariables()
        for (c in usable) {
            resetVariables(snapshot)
            val res = evaluate(c, mode, isVoice = true)
            if (!res.isError) {
                return CandidateResult(c, res)
            }
        }

        resetVariables(snapshot)
        val first = usable.first()
        val res = evaluate(first, mode, isVoice = true)
        resetVariables(snapshot)
        return CandidateResult(first, res)
    }

    fun evaluate(rawInput: String, mode: CalcMode, isVoice: Boolean = false): CalcResult =
        EngineTexts.localize(evaluateInternal(rawInput, mode, isVoice), language)

    /**
     * Summiert numerische Verlaufswerte (älteste zuerst).
     * Überspringt null/NaN/unendlich, vermeidet Gleitkommarauschen per BigDecimal-Addition.
     */
    fun sumHistory(valuesOldestFirst: List<Double?>): CalcResult {
        if (valuesOldestFirst.isEmpty()) {
            return EngineTexts.localize(
                CalcResult(
                    displayExpression = "",
                    resultText = "Verlauf ist leer",
                    isError = true
                ),
                language
            )
        }

        val valid = valuesOldestFirst.mapNotNull { v ->
            if (v != null && v.isFinite()) v else null
        }
        if (valid.isEmpty()) {
            return EngineTexts.localize(
                CalcResult(
                    displayExpression = "",
                    resultText = "Keine Zahlen im Verlauf",
                    isError = true
                ),
                language
            )
        }

        var sumBd = BigDecimal.ZERO
        for (v in valid) {
            sumBd = sumBd.add(BigDecimal(v.toString()))
        }
        val rawSum = sumBd.toDouble()
        if (!rawSum.isFinite()) {
            return EngineTexts.localize(
                CalcResult(
                    displayExpression = "",
                    resultText = "Ergebnis zu groß",
                    isError = true
                ),
                language
            )
        }

        val sum = if (rawSum == 0.0) 0.0 else rawSum
        val exprBuilder = StringBuilder()
        valid.forEachIndexed { index, v ->
            if (index == 0) {
                exprBuilder.append(formatNumber(v))
            } else if (v < 0.0) {
                exprBuilder.append(" - ").append(formatNumber(abs(v)))
            } else {
                exprBuilder.append(" + ").append(formatNumber(v))
            }
        }

        updateAns(sum)
        return EngineTexts.localize(
            CalcResult(
                displayExpression = exprBuilder.toString(),
                resultText = formatNumber(sum),
                numericValue = sum
            ),
            language
        )
    }

    private fun evaluateInternal(rawInput: String, mode: CalcMode, isVoice: Boolean): CalcResult {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            return CalcResult("", "0", 0.0)
        }
        // Schutz vor Extrem-Eingaben (Chaos/Fuzz), bevor Parser oder Rekursion starten
        if (trimmed.length > MAX_INPUT_LENGTH) {
            return CalcResult(trimmed, "Ungültige Eingabe", isError = true)
        }

        val voicePreNormalized = if (isVoice) {
            when (language) {
                AppLanguage.DE -> {
                    val cleaned = VOICE_TRAILING_EQUALS.replace(trimmed, "").trim().ifBlank { trimmed }
                    normalizeGermanNumbers(cleaned)
                }

                AppLanguage.EN -> {
                    EnglishSpeechNormalizer.normalize(trimmed, progMode = mode == CalcMode.PROG)
                }
            }
        } else {
            trimmed
        }

        // 1. Einheiten-Umrechnung direkt prüfen (z. B. "3,5 Zoll in Millimeter")
        UnitConverter.tryConvert(voicePreNormalized, language.numberLocale)?.let { conv ->
            conv.numericValue?.let { updateAns(it) }
            return conv
        }

        // 2. Variablen-Zuweisung prüfen (z. B. "setze x gleich 15" oder "x = 15")
        val normalizedForVar = if (language == AppLanguage.DE) {
            voicePreNormalized.lowercase(Locale.GERMAN)
                .replace(Regex("""^(?:setze|speichere)\s+"""), "")
                .replace(Regex("""\s+(?:gleich|ist)\s+"""), " = ")
        } else {
            voicePreNormalized.lowercase(Locale.ROOT)
        }

        val varAssignRegex = Regex("""^([a-z][a-z0-9_]*)\s*=\s*(.+)$""")
        varAssignRegex.matchEntire(normalizedForVar)?.let { match ->
            val varName = match.groupValues[1]
            val valueExpr = match.groupValues[2]
            if (varName !in reservedKeywords) {
                val eval = evaluateMath(valueExpr, mode, isVoice)
                if (!eval.isError && eval.numericValue != null) {
                    variables[varName] = eval.numericValue
                    updateAns(eval.numericValue)
                    return eval.copy(
                        displayExpression = "$varName = ${eval.displayExpression}",
                        secondaryReadout = "Gespeichert: $varName = ${eval.resultText}"
                    )
                }
                return eval
            }
        }

        // 3. Reguläre / Sprach-Berechnung
        return evaluateMath(voicePreNormalized, mode, isVoice)
    }

    private fun evaluateMath(input: String, mode: CalcMode, isVoice: Boolean): CalcResult {
        val lower = input.lowercase(Locale.GERMAN)
        val wantFraction = lower.contains("als bruch")
        val wantHex = lower.contains("in hex")
        val wantBin = lower.contains("in bin")

        val expr = normalizeExpression(input, isVoice)

        return try {
            // Überzählige ")" melden; fehlende ")" schließt normalizeExpression selbst (z. B. "sin(30")
            if (input.count { it == ')' } > input.count { it == '(' }) {
                throw IllegalArgumentException("Klammer nicht geschlossen")
            }
            if (maxParenDepth(expr) > MAX_PAREN_DEPTH) {
                return CalcResult(input, "Ungültige Eingabe", isError = true)
            }
            val value = MathEvaluator(expr, variables).parse()
            if (value.isNaN()) {
                return CalcResult(
                    displayExpression = input,
                    resultText = "Ungültige Eingabe",
                    isError = true
                )
            }
            if (value.isInfinite()) {
                return CalcResult(
                    displayExpression = input,
                    resultText = "Ergebnis zu groß",
                    isError = true
                )
            }
            updateAns(value)

            val formatted = formatNumber(value)
            val secondary = buildSecondaryReadout(value, mode, wantFraction, wantHex, wantBin)

            val fractionText = if (wantFraction) FractionHelper.toFractionString(value) else null
            val mainResult = when {
                fractionText != null -> fractionText
                wantHex -> "0x${value.toLong().toString(16).uppercase()}"
                wantBin -> "0b${value.toLong().toString(2)}"
                else -> formatted
            }

            CalcResult(
                displayExpression = expr.replace("*", "×").replace("/", "÷"),
                resultText = mainResult,
                numericValue = value,
                secondaryReadout = secondary,
                isFractionDisplay = fractionText != null
            )
        } catch (e: Exception) {
            CalcResult(
                displayExpression = input,
                resultText = friendlyError(e, input, isVoice),
                isError = true
            )
        } catch (e: StackOverflowError) {
            // Error ≠ Exception; tiefe Rekursion darf die App nicht crashen
            CalcResult(
                displayExpression = input,
                resultText = "Ungültige Eingabe",
                isError = true
            )
        }
    }

    private fun normalizeGermanNumbers(raw: String): String {
        var text = raw.lowercase(Locale.GERMAN).trim()

        // a) "anderthalb", "eineinhalb" -> "(3/2)"; "<zwei..zwölf>einhalb" -> "((2*N+1)/2)"
        text = text.replace(wordRegex("anderthalb"), "(3/2)")
        text = text.replace(wordRegex("eineinhalb"), "(3/2)")
        for ((word, n) in GERMAN_EINHALB_WORDS) {
            text = text.replace(wordRegex("${word}einhalb"), "(${2 * n + 1}/2)")
        }

        // b) Zusammengeschriebene Brüche mit Leerzeichen trennen ("einhalb" -> "ein halb")
        text = GERMAN_COMPOUND_FRACTION.replace(text, "$1 $2")

        // c) "ein hundert" / "ein tausend", dann bestehende Zahlwörter -> Ziffern
        text = text.replace(wordRegex("ein hundert"), "100")
        text = text.replace(wordRegex("ein tausend"), "1000")

        val numberWords = listOf(
            "null" to "0",
            "eins" to "1",
            "eine" to "1",
            "einen" to "1",
            "ein" to "1",
            "zwei" to "2",
            "zwo" to "2",
            "drei" to "3",
            "vier" to "4",
            "fünf" to "5",
            "sechs" to "6",
            "sieben" to "7",
            "acht" to "8",
            "neun" to "9",
            "zehn" to "10",
            "elf" to "11",
            "zwölf" to "12",
            "zwanzig" to "20",
            "hundert" to "100",
            "tausend" to "1000"
        )
        for ((word, digit) in numberWords) {
            text = text.replace(wordRegex(word), digit)
        }

        // d) "<Zahl> <nenner>" -> "(<Zahl>/<N>)"
        text = GERMAN_NUM_DENOM.replace(text) { m ->
            val denom = GERMAN_DENOMINATORS[m.groupValues[2]] ?: return@replace m.value
            "(${m.groupValues[1]}/$denom)"
        }

        // e) Alleinstehender Nenner -> "(1/N)"
        text = GERMAN_STANDALONE_DENOM.replace(text) { m ->
            val denom = GERMAN_DENOMINATORS[m.groupValues[1]] ?: return@replace m.value
            "(1/$denom)"
        }

        // f) "(a/b) von" -> "(a/b) * "
        text = GERMAN_FRACTION_VON.replace(text, "$1 * ")

        // g) Kompakten Bruch nach "geteilt durch" / "dividiert durch" / "durch" klammern
        text = GERMAN_COMPACT_FRAC_AFTER_DIV.replace(text, "$1$2($3)")

        return text
    }

    private fun normalizeExpression(raw: String, isVoice: Boolean): String {
        val lowerLocale = if (language == AppLanguage.EN) Locale.ROOT else Locale.GERMAN
        var text = raw.lowercase(lowerLocale).trim()

        // Ausgabe-Direktiven immer entfernen (sowohl Sprache als auch Text)
        text = text
            .replace(Regex("""\bals bruch\b"""), "")
            .replace(Regex("""\bin hex\b"""), "")
            .replace(wordRegex("in binär"), "")
            .replace(Regex("""\bin bin\b"""), "")

        val isGermanVoice = isVoice && language == AppLanguage.DE

        // Füllwörter nur bei deutscher Sprache (vor Operator-/Zahl-Ersetzung)
        if (isGermanVoice) {
            text = text.replace(Regex("""^\s*mal eben\b"""), "")
            for (filler in VOICE_FILLER_PHRASES) {
                text = text.replace(wordRegex(filler), " ")
            }
            for (filler in VOICE_FILLER_WORDS) {
                text = text.replace(wordRegex(filler), " ")
            }
            // Trailing "?" / "=" / "gleich" — nicht mittig (VAR: "setze x gleich 15" läuft vorher)
            text = text
                .replace(Regex("""[?=]+\s*$"""), "")
                .replace(Regex("""\bgleich\s*$"""), "")
                .trim()
        }

        // Weiterrechnen bei deutscher Sprache; Euro/€ Sprache und Tastatur als Leerraum
        if (isGermanVoice) {
            // Artikel vor Funktionswörtern ("die quersumme ...", "die wurzel aus 16")
            text = VOICE_FUNCTION_ARTICLE.replace(text, "")
            // Bezugswörter hinter Funktionen: "quersumme daraus", "wurzel davon" → Funktion von ans
            text = VOICE_FUNCTION_REF.replace(text) { m -> "${m.groupValues[1]} von ans" }
            // Bezugswörter für Quadrat/Kubik vor "daraus"/"davon"-Ersetzung
            text = VOICE_POWER_REF.replace(text) { m ->
                if (m.groupValues[1] == "kubik") "ans ^ 3" else "ans ^ 2"
            }
            text = text
                .replace(Regex("""\bund das\b"""), "ans")
                .replace(Regex("""\bdas ergebnis\b"""), "ans")
                .replace(wordRegex("daraus"), "ans")
                .replace(Regex("""\bdavon\b"""), "ans *")
                .replace(wordRegex("zum quadrat"), " ^ 2 ")
                .replace(wordRegex("quadrat"), " ^ 2 ")
                .replace(wordRegex("zum kubik"), " ^ 3 ")
                .replace(wordRegex("kubik"), " ^ 3 ")
                .replace("²", " ^ 2 ")
                .replace("³", " ^ 3 ")
                .replace(Regex("""\bmehrwertsteuer\b"""), "")
                .replace(Regex("""\bgrad\b"""), "")
                .trim()
        }
        text = text
            .replace("€", " ")
            .replace(Regex("""\beuros?\b"""), " ")
            .trim()

        // Tausenderpunkte nur bei deutscher Sprache, bevor "komma"/"," zu "." werden
        if (isGermanVoice) {
            text = THOUSAND_DOTS.replace(text) { match ->
                match.value.replace(".", "")
            }
        }

        // Sprachübergreifende Funktionsphrasen (immer, damit EN-displayExpression "digit sum" erneut auswertbar ist)
        val universalPhrases = listOf(
            "digit sum of" to "quersumme ",
            "digit sum" to "quersumme "
        )
        for ((from, to) in universalPhrases) {
            text = text.replace(wordRegex(from), to)
        }

        // Deutsche Phrasen & Einzelwörter (bei EN-Spracheingabe bereits durch EnglishSpeechNormalizer erledigt)
        if (language == AppLanguage.DE || !isVoice) {
            // Symbole & Multi-Wort-Phrasen (längere immer vor kürzeren)
            val phraseReplacements = listOf(
                "quersumme von" to "quersumme ",
                "quersumme aus" to "quersumme ",
                "quadratwurzel aus" to "sqrt ",
                "quadratwurzel von" to "sqrt ",
                "quadratwurzel" to "sqrt ",
                "wurzel aus" to "sqrt ",
                "wurzel von" to "sqrt ",
                "natürlicher logarithmus von" to "ln ",
                "natürlicher logarithmus" to "ln ",
                "logarithmus von" to "log ",
                "sinus von" to "sin ",
                "kosinus von" to "cos ",
                "cosinus von" to "cos ",
                "tangens von" to "tan ",
                "geteilt durch" to " / ",
                "dividiert durch" to " / ",
                "prozent von" to "/100*",
                "bitweise und" to " & ",
                "bitweise oder" to " | ",
                "bitweise xor" to " xor ",
                "klammer auf" to "(",
                "klammer zu" to ")"
            )
            for ((from, to) in phraseReplacements) {
                text = text.replace(wordRegex(from), to)
            }

            // Einzelwörter mit Wortgrenzen (schützt Variablennamen wie "maximal", "normal")
            val wordReplacements = listOf(
                "sinus" to "sin ",
                "kosinus" to "cos ",
                "cosinus" to "cos ",
                "tangens" to "tan ",
                "logarithmus" to "log ",
                "wurzel" to "sqrt ",
                "durch" to " / ",
                "mal" to " * ",
                "plus" to " + ",
                "minus" to " - ",
                "hoch" to " ^ ",
                "prozent" to "%",
                "and" to " & ",
                "or" to " | ",
                "komma" to "."
            )
            for ((from, to) in wordReplacements) {
                text = text.replace(wordRegex(from), to)
            }

            // "% von" nach Ersetzung von "prozent" (STT liefert oft "10 % von 200")
            text = text.replace(Regex("""%\s*von\b"""), "/100*")
        }

        // Direkte UI-Symbole
        text = text
            .replace("×", "*")
            .replace("÷", "/")
            .replace("√(", "sqrt(")
            .replace("√", "sqrt ")
            .replace("π", "pi")
            .replace(",", ".")
            .replace(Regex("""(\d)\s*\.\s*(\d)"""), "$1.$2")
            .replace(Regex("""\s+"""), " ")
            .trim()

        // SpeechRecognizer-Zeichen: Unicode-Minus, "8 x 8" als Mal, "8 : 2" als Durch
        text = text.replace('–', '-').replace('−', '-')
        text = MULT_X.replace(text) { m ->
            val left = m.groupValues[1]
            val before = if (m.range.first > 0) text[m.range.first - 1] else ' '
            // Hex-Literal "0x1F" (ohne Leerzeichen, 0 am Zahlanfang) unangetastet lassen
            if (left == "0" && m.groupValues[2].isEmpty() && !before.isDigit() && before != '.') m.value
            else "$left * "
        }
        text = DIV_COLON.replace(text, "$1 / ")

        // Automatische ANS-Injection, falls Befehl direkt mit Operator startet (z. B. "* 3", "+ 10")
        val startsWithBinaryOp = text.startsWith("*") ||
            text.startsWith("/") ||
            text.startsWith("+") ||
            text.startsWith("^") ||
            text.startsWith("&") ||
            text.startsWith("|") ||
            text.startsWith("<<") ||
            text.startsWith(">>") ||
            (isVoice && text.startsWith("- "))

        if (startsWithBinaryOp) {
            text = "ans $text"
        }

        // Offene Klammern automatisch schließen (z. B. nach Taste "sin(" + "30")
        val openParens = text.count { it == '(' } - text.count { it == ')' }
        if (openParens > 0) {
            text += ")".repeat(openParens)
        }

        return text.trim()
    }

    private fun buildSecondaryReadout(
        value: Double,
        mode: CalcMode,
        wantFraction: Boolean,
        wantHex: Boolean,
        wantBin: Boolean
    ): String {
        val parts = mutableListOf<String>()
        if (mode == CalcMode.PROG || wantHex || wantBin) {
            val l = value.toLong()
            parts.add("HEX: ${l.toString(16).uppercase()}")
            parts.add("BIN: ${l.toString(2)}")
        } else if (value % 1.0 != 0.0 && !wantFraction) {
            FractionHelper.toFractionString(value)?.let { frac ->
                parts.add("BRUCH: $frac")
            }
        }
        return parts.joinToString("  |  ")
    }

    private fun updateAns(value: Double) {
        lastAnswer = value
        variables["ans"] = value
    }

    fun formatNumber(v: Double): String {
        if (v % 1.0 == 0.0 && abs(v) < 1e15) {
            val longVal = v.toLong()
            return if (longVal == 0L) "0" else longVal.toString()
        }
        val locale = language.numberLocale
        val sep = DecimalFormatSymbols.getInstance(locale).decimalSeparator
        val formatted = String.format(locale, "%.6f", v).trimEnd('0').trimEnd(sep)
        return if (formatted == "-0") "0" else formatted
    }

    private companion object {
        const val MAX_INPUT_LENGTH = 300
        const val MAX_PAREN_DEPTH = 50

        private val GERMAN_EINHALB_WORDS = listOf(
            "zwei" to 2,
            "zwo" to 2,
            "drei" to 3,
            "vier" to 4,
            "fünf" to 5,
            "sechs" to 6,
            "sieben" to 7,
            "acht" to 8,
            "neun" to 9,
            "zehn" to 10,
            "elf" to 11,
            "zwölf" to 12
        )

        private const val GERMAN_DENOM_PATTERN =
            "halbes|halber|halben|halbe|halb|drittel|viertel|fünftel|sechstel|siebentel|siebtel|achtel|neuntel|zehntel"

        private val GERMAN_DENOMINATORS = mapOf(
            "halb" to 2,
            "halbe" to 2,
            "halbes" to 2,
            "halber" to 2,
            "halben" to 2,
            "drittel" to 3,
            "viertel" to 4,
            "fünftel" to 5,
            "sechstel" to 6,
            "siebtel" to 7,
            "siebentel" to 7,
            "achtel" to 8,
            "neuntel" to 9,
            "zehntel" to 10
        )

        private val GERMAN_COMPOUND_FRACTION = Regex(
            """(?<![\p{L}\p{N}_])(ein|zwei|zwo|drei|vier|fünf|sechs|sieben|acht|neun|zehn)($GERMAN_DENOM_PATTERN)(?![\p{L}\p{N}_])"""
        )
        private val GERMAN_NUM_DENOM = Regex(
            """(?<![\p{L}\p{N}_])(\d+(?:[.,]\d+)?)\s+($GERMAN_DENOM_PATTERN)(?![\p{L}\p{N}_])"""
        )
        private val GERMAN_STANDALONE_DENOM = Regex(
            """(?<![\p{L}\p{N}_])($GERMAN_DENOM_PATTERN)(?![\p{L}\p{N}_])"""
        )
        private val GERMAN_FRACTION_VON = Regex(
            """(\(\d+(?:[.,]\d+)?/\d+\))\s+von(?![\p{L}\p{N}_])"""
        )
        private val GERMAN_COMPACT_FRAC_AFTER_DIV = Regex(
            """(?<![\p{L}\p{N}_])((?:geteilt|dividiert)\s+durch|durch)(\s+)(\d+/\d+)(?![/\d])"""
        )

        // "x" bzw. ":" zwischen Zahl/Klammer und Zahl/Klammer; Variable x (z. B. "x + 5") bleibt
        private val MULT_X = Regex("""(\d|\))(\s*)x\s*(?=[\d(])""")
        private val DIV_COLON = Regex("""(\d|\))\s*:\s*(?=[\d(])""")
        // Tausenderpunkte: 1.000 / 12.500 / 1.000.000 — keine angrenzende Extra-Ziffer
        private val THOUSAND_DOTS = Regex("""(?<!\d)\d{1,3}(?:\.\d{3})+(?!\d)""")

        // Abschließendes "=", "?", "gleich", "ist gleich" (auch mehrfach) bei Sprache
        private val VOICE_TRAILING_EQUALS = Regex(
            """(?:\s*(?:[?=]|(?<![\p{L}\p{N}_])(?:ist\s+)?gleich))+\s*$""",
            RegexOption.IGNORE_CASE
        )
        private val VOICE_POWER_REF = Regex(
            """(?<![\p{L}\p{N}_])(?:und\s+)?(?:(?:das|die|der)\s+)?(quadrat|kubik)\s+(?:daraus|davon)(?![\p{L}\p{N}_])"""
        )

        private val VOICE_FILLER_PHRASES = listOf(
            "was ergibt",
            "was ist",
            "wie viel ist",
            "wieviel ist",
            "wie viel sind",
            "rechne",
            "berechne"
        )
        // Funktionswörter, auf die sich "daraus"/"davon" beziehen können (längere zuerst)
        private const val VOICE_FUNCTION_WORDS =
            "quersumme|quadratwurzel|wurzel|natürlicher logarithmus|logarithmus|sinus|kosinus|cosinus|tangens"
        private val VOICE_FUNCTION_ARTICLE =
            Regex("""(?<![\p{L}\p{N}_])(?:die|der|den)\s+(?=(?:$VOICE_FUNCTION_WORDS)(?![\p{L}\p{N}_]))""")
        private val VOICE_FUNCTION_REF =
            Regex("""(?<![\p{L}\p{N}_])($VOICE_FUNCTION_WORDS)\s+(?:daraus|davon)(?![\p{L}\p{N}_])""")
        private val VOICE_FILLER_WORDS = listOf("ähm", "äh", "öhm", "bitte")

        /** Wortgrenze, die auch Umlaute als Buchstaben zählt (JVM-\\b ist sonst ASCII-only, Android nicht). */
        fun wordRegex(word: String): Regex =
            Regex("""(?<![\p{L}\p{N}_])${Regex.escape(word)}(?![\p{L}\p{N}_])""")

        val reservedKeywords = setOf("sin", "cos", "tan", "sqrt", "quersumme", "log", "ln", "pi", "e", "xor", "and", "or")

        /** Maximale verschachtelte Klammertiefe. */
        private fun maxParenDepth(expr: String): Int {
            var depth = 0
            var max = 0
            for (c in expr) {
                when (c) {
                    '(' -> {
                        depth++
                        if (depth > max) max = depth
                    }
                    ')' -> if (depth > 0) depth--
                }
            }
            return max
        }
    }
}

/**
 * Quersumme: Summe aller Dezimalziffern von [value].
 * Vorzeichen und Dezimaltrenner werden ignoriert; wissenschaftliche Notation wird dezimal
 * aufgelöst (1e20 → 1). Auf 15 signifikante Stellen gerundet, damit Gleitkomma-Rauschen
 * (0.1 + 0.2 = 0.30000000000000004) nicht mitgezählt wird.
 * NaN/∞ → ArithmeticException mit den bestehenden Fehlermeldungen.
 */
fun quersumme(value: Double): Double {
    if (value.isNaN()) throw ArithmeticException("Ungültige Eingabe")
    if (value.isInfinite()) throw ArithmeticException("Ergebnis zu groß")
    val digits = BigDecimal(value.toString())
        .abs()
        .round(MathContext(15))
        .stripTrailingZeros()
        .toPlainString()
    return digits.filter { it.isDigit() }.sumOf { it - '0' }.toDouble()
}

/** Deutsche Fehlermeldungen für den Catch-Zweig. */
internal fun friendlyError(e: Throwable, input: String, isVoice: Boolean): String {
    val msg = e.message.orEmpty()
    if (e is ArithmeticException && msg.contains("Division durch 0")) {
        return "Durch 0 nicht möglich"
    }
    val parenMismatch = input.count { it == ')' } > input.count { it == '(' }
    if (parenMismatch || msg.contains("Klammer nicht geschlossen")) {
        return "Klammer nicht geschlossen"
    }
    if (e is ArithmeticException) {
        return msg.ifBlank { "Ungültige Eingabe" }
    }
    if (e is IllegalArgumentException && msg.startsWith("Unbekannte Variable")) {
        // Bei Sprache ist ein "unbekanntes Wort" schlicht nicht verstanden
        return if (isVoice) "Nicht verstanden" else msg
    }
    return if (isVoice) "Nicht verstanden" else "Ungültige Eingabe"
}
