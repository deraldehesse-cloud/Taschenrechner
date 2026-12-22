package de.voicecalc.engine

import java.util.Locale

internal object EnglishSpeechNormalizer {

    private fun wordRegex(word: String): Regex =
        Regex("""(?<![\p{L}\p{N}_])${Regex.escape(word)}(?![\p{L}\p{N}_])""")

    private val THOUSAND_COMMAS = Regex("""(?<![\d.,])\d{1,3}(?:,\d{3})+(?!\d)""")

    private val FILLER_PHRASES = listOf(
        "how much are",
        "how much is",
        "what is",
        "what's",
        "whats",
        "calculate",
        "compute",
        "please",
        "um",
        "uh"
    ).map { wordRegex(it) }

    private val DOLLAR_WORDS = listOf(
        wordRegex("dollars"),
        wordRegex("dollar")
    )

    private val TRAILING_ONE = Regex(
        """(?:[?=]|(?<![\p{L}\p{N}_])(?:is\s+equal\s+to|equals|equal|is)(?![\p{L}\p{N}_]))\s*$"""
    )

    private val ASSIGN_VERB_REGEX = Regex(
        """^(?:set|store|save)\s+([a-z][a-z0-9_]*)(?:\s+(?:equal\s+to|equals|to|as)\s+|\s*=\s*)(.+)$"""
    )
    private val ASSIGN_EQUALS_REGEX = Regex(
        """^([a-z][a-z0-9_]*)\s+(?:is\s+equal\s+to|equal\s+to|equals)\s+(.+)$"""
    )

    private const val DENOM_PATTERN =
        "halves|half|thirds|third|quarters|quarter|fourths|fourth|fifths|fifth|sixths|sixth|sevenths|seventh|eighths|eighth|ninths|ninth|tenths|tenth"

    private val DENOMINATORS = mapOf(
        "half" to 2, "halves" to 2,
        "third" to 3, "thirds" to 3,
        "quarter" to 4, "quarters" to 4,
        "fourth" to 4, "fourths" to 4,
        "fifth" to 5, "fifths" to 5,
        "sixth" to 6, "sixths" to 6,
        "seventh" to 7, "sevenths" to 7,
        "eighth" to 8, "eighths" to 8,
        "ninth" to 9, "ninths" to 9,
        "tenth" to 10, "tenths" to 10
    )

    private val HYPHEN_FRACTION = Regex(
        """(?<![\p{L}\p{N}_])(a|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve|thirteen|fourteen|fifteen|sixteen|seventeen|eighteen|nineteen|twenty|thirty|forty|fifty|sixty|seventy|eighty|ninety|\d+)-($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )

    private val UNITS_1_9 = mapOf(
        "one" to 1L, "two" to 2L, "three" to 3L, "four" to 4L, "five" to 5L,
        "six" to 6L, "seven" to 7L, "eight" to 8L, "nine" to 9L
    )

    private val UNITS = mapOf("zero" to 0L) + UNITS_1_9

    private val TEENS = mapOf(
        "ten" to 10L, "eleven" to 11L, "twelve" to 12L, "thirteen" to 13L,
        "fourteen" to 14L, "fifteen" to 15L, "sixteen" to 16L,
        "seventeen" to 17L, "eighteen" to 18L, "nineteen" to 19L
    )

    private val TENS = mapOf(
        "twenty" to 20L, "thirty" to 30L, "forty" to 40L, "fifty" to 50L,
        "sixty" to 60L, "seventy" to 70L, "eighty" to 80L, "ninety" to 90L
    )

    private val TOKEN_REGEX = Regex(
        """(?:twenty|thirty|forty|fifty|sixty|seventy|eighty|ninety)-(?:one|two|three|four|five|six|seven|eight|nine)(?![\p{L}\p{N}_])|[\p{L}\p{N}_]+"""
    )

    private val POINT_WITH_INT = Regex(
        """(?<![\p{L}\p{N}_.])(\d+)\s+point((?:\s+(?:\d+|oh|o))+)(?![\p{L}\p{N}_])"""
    )
    private val POINT_LEADING = Regex(
        """(?<![\p{L}\p{N}_.])point((?:\s+(?:\d+|oh|o))+)(?![\p{L}\p{N}_])"""
    )
    private val POINT_OH = Regex("""(?<![\p{L}\p{N}_])(?:oh|o)(?![\p{L}\p{N}_])""")
    private val NEGATIVE_PREFIX = Regex("""(?<![\p{L}\p{N}_])negative\s+(?=[\d(a-z])""")

    private val ROOT_ORDINAL_WORDS = mapOf(
        "cube" to 3,
        "cubic" to 3,
        "second" to 2,
        "third" to 3,
        "fourth" to 4,
        "fifth" to 5,
        "sixth" to 6,
        "seventh" to 7,
        "eighth" to 8,
        "ninth" to 9,
        "tenth" to 10
    )
    private val NTH_ROOT_WORDS = Regex(
        """(?<![\p{L}\p{N}_])(cube|cubic|second|third|fourth|fifth|sixth|seventh|eighth|ninth|tenth)\s+root(?:\s+of)?(?![\p{L}\p{N}_])"""
    )
    private val NTH_ROOT_DIGITS = Regex(
        """(?<![\p{L}\p{N}_])(\d{1,3})(?:st|nd|rd|th)\s+root(?:\s+of)?(?![\p{L}\p{N}_])"""
    )

    private val ORDINAL_WORDS = mapOf(
        "first" to 1,
        "second" to 2,
        "third" to 3,
        "fourth" to 4,
        "fifth" to 5,
        "sixth" to 6,
        "seventh" to 7,
        "eighth" to 8,
        "ninth" to 9,
        "tenth" to 10
    )
    private val ORDINAL_POWER_DIGITS = Regex(
        """(?<![\p{L}\p{N}_])(?:raised\s+)?to\s+the\s+(\d{1,3})(?:st|nd|rd|th)(?:\s+power)?(?![\p{L}\p{N}_])"""
    )
    private val ORDINAL_POWER_WORDS = Regex(
        """(?<![\p{L}\p{N}_])(?:raised\s+)?to\s+the\s+(first|second|third|fourth|fifth|sixth|seventh|eighth|ninth|tenth)(?:\s+power)?(?![\p{L}\p{N}_])"""
    )
    private val TO_THE_POWER_SHORT = Regex(
        """(?<![\p{L}\p{N}_])(?:raised\s+)?to\s+the\s+(?=(?:\d|[-−–]|\(|(?:minus|[xyz])(?![\p{L}\p{N}_])))"""
    )
    private val FRAC_EXPONENT = Regex(
        """\^\s*((?:[-−–]|(?<![\p{L}\p{N}_])minus(?![\p{L}\p{N}_]))\s*)?(\d+/\d+)(?![/\d]|[.,]\d)"""
    )

    private val POWER_PHRASES = listOf(
        wordRegex("raised to the power of") to " ^ ",
        wordRegex("to the power of") to " ^ ",
        wordRegex("to the power") to " ^ ",
        wordRegex("to the second power") to " ^ 2 ",
        wordRegex("to the third power") to " ^ 3 ",
        wordRegex("to the fourth power") to " ^ 4 ",
        wordRegex("to the fifth power") to " ^ 5 ",
        wordRegex("square of that") to "ans ^ 2",
        wordRegex("cube of that") to "ans ^ 3",
        wordRegex("squared") to " ^ 2 ",
        wordRegex("cubed") to " ^ 3 "
    )

    private val THE_RESULT_RE = wordRegex("the result")
    private val THE_ANSWER_RE = wordRegex("the answer")
    private val THE_ARTICLE_RE = wordRegex("the")

    private val MIXED_AND_A_DENOM = Regex(
        """(?<![\p{L}\p{N}_.])(\d+)\s+and\s+a\s+($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )
    private val MIXED_AND_NUM_DENOM = Regex(
        """(?<![\p{L}\p{N}_.])(\d+)\s+and\s+(\d+(?:\.\d+)?)\s+($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )
    private val MIXED_AND_BARE_DENOM = Regex(
        """(?<![\p{L}\p{N}_.])(\d+)\s+and\s+($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )
    private val NUM_DENOM = Regex(
        """(?<![\p{L}\p{N}_])(\d+(?:\.\d+)?)\s+($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )
    private val A_DENOM = Regex(
        """(?<![\p{L}\p{N}_])a\s+($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )
    private val STANDALONE_DENOM = Regex(
        """(?<![\p{L}\p{N}_])($DENOM_PATTERN)(?![\p{L}\p{N}_])"""
    )
    private val FRAC_FROM_THAT = Regex(
        """(\((?:\d+\+)?\d+(?:\.\d+)?/\d+\))\s+from\s+that(?![\p{L}\p{N}_])"""
    )
    private val FRAC_OF = Regex(
        """(\((?:\d+\+)?\d+(?:\.\d+)?/\d+\))\s+of(?![\p{L}\p{N}_])"""
    )

    private val TAKE_AWAY_RE = wordRegex("take away")
    private val SUBTRACT_TAKE_START = Regex("""^(?:subtract|take)\s+""")
    private val SUBTRACT_TAKE_REGEX = Regex("""^(?:subtract|take)\s+(.+?)\s+from\s+(.+)$""")
    private val ADD_TO_REGEX = Regex("""^add\s+(.+?)\s+to\s+(.+)$""")
    private val MULTIPLY_BY_REGEX = Regex("""^multiply\s+(.+?)\s+by\s+(.+)$""")
    private val DIVIDE_BY_REGEX = Regex("""^divide\s+(.+?)\s+by\s+(.+)$""")
    private val SIMPLE_PERCENT_REGEX = Regex("""^-?\d+(?:\.\d+)?\s*(?:%|percent|per\s+cent)$""")
    private val COMPACT_FRACTION_EXACT = Regex("""^\d+/\d+$""")

    private val PERCENT_PHRASES = listOf(
        wordRegex("percent of") to "/100* ",
        wordRegex("per cent of") to "/100* ",
        wordRegex("percent from") to "/100* ",
        wordRegex("per cent from") to "/100* ",
        Regex("""%\s*of(?![\p{L}\p{N}_])""") to "/100* ",
        Regex("""%\s*from(?![\p{L}\p{N}_])""") to "/100* ",
        wordRegex("percent") to "%",
        wordRegex("per cent") to "%"
    )

    private val FUNCTION_PHRASES = listOf(
        wordRegex("square root of") to "sqrt ",
        wordRegex("square root") to "sqrt ",
        wordRegex("root of") to "sqrt ",
        wordRegex("sum of digits of") to "quersumme ",
        wordRegex("sum of digits") to "quersumme ",
        wordRegex("digit sum of") to "quersumme ",
        wordRegex("digit sum from") to "quersumme ",
        wordRegex("digit sum") to "quersumme ",
        wordRegex("natural logarithm of") to "ln ",
        wordRegex("natural logarithm") to "ln ",
        wordRegex("natural log of") to "ln ",
        wordRegex("natural log") to "ln ",
        wordRegex("logarithm of") to "log ",
        wordRegex("logarithm") to "log ",
        wordRegex("log of") to "log ",
        wordRegex("ln of") to "ln ",
        // Inverse Trigonometrie vor sine/cosine/tangent
        wordRegex("inverse sine of") to "asin ",
        wordRegex("inverse sine") to "asin ",
        wordRegex("inverse sin of") to "asin ",
        wordRegex("inverse sin") to "asin ",
        wordRegex("arc sine of") to "asin ",
        wordRegex("arc sine") to "asin ",
        wordRegex("arc sin of") to "asin ",
        wordRegex("arc sin") to "asin ",
        wordRegex("arcsine of") to "asin ",
        wordRegex("arcsine") to "asin ",
        wordRegex("arcsin of") to "asin ",
        wordRegex("arcsin") to "asin ",
        wordRegex("asin of") to "asin ",
        wordRegex("inverse cosine of") to "acos ",
        wordRegex("inverse cosine") to "acos ",
        wordRegex("inverse cos of") to "acos ",
        wordRegex("inverse cos") to "acos ",
        wordRegex("arc cosine of") to "acos ",
        wordRegex("arc cosine") to "acos ",
        wordRegex("arc cos of") to "acos ",
        wordRegex("arc cos") to "acos ",
        wordRegex("arccosine of") to "acos ",
        wordRegex("arccosine") to "acos ",
        wordRegex("arccos of") to "acos ",
        wordRegex("arccos") to "acos ",
        wordRegex("acos of") to "acos ",
        wordRegex("inverse tangent of") to "atan ",
        wordRegex("inverse tangent") to "atan ",
        wordRegex("inverse tan of") to "atan ",
        wordRegex("inverse tan") to "atan ",
        wordRegex("arc tangent of") to "atan ",
        wordRegex("arc tangent") to "atan ",
        wordRegex("arc tan of") to "atan ",
        wordRegex("arc tan") to "atan ",
        wordRegex("arctangent of") to "atan ",
        wordRegex("arctangent") to "atan ",
        wordRegex("arctan of") to "atan ",
        wordRegex("arctan") to "atan ",
        wordRegex("atan of") to "atan ",
        // Fakultät, Betrag, Kehrwert, Exponentialfunktion
        wordRegex("factorial of") to "fact ",
        wordRegex("factorial") to "!",
        wordRegex("absolute value of") to "abs ",
        wordRegex("absolute value") to "abs ",
        wordRegex("reciprocal of") to "recip ",
        wordRegex("reciprocal") to "recip ",
        wordRegex("exponential of") to "exp ",
        wordRegex("exp of") to "exp ",
        wordRegex("sine of") to "sin ",
        wordRegex("sine") to "sin ",
        wordRegex("sin of") to "sin ",
        wordRegex("cosine of") to "cos ",
        wordRegex("cosine") to "cos ",
        wordRegex("cos of") to "cos ",
        wordRegex("tangent of") to "tan ",
        wordRegex("tangent") to "tan ",
        wordRegex("tan of") to "tan "
    )

    private val NUM_DEGREES_NON_TEMP = Regex(
        """(?<![\p{L}\p{N}_.])(\d+(?:\.\d+)?)\s+degrees?(?![\p{L}\p{N}_])(?!\s+(?:celsius|fahrenheit|kelvin|[cfk])(?![\p{L}\p{N}_]))"""
    )
    private val DEGREES_NON_TEMP = Regex(
        """(?<![\p{L}\p{N}_])degrees?(?![\p{L}\p{N}_])(?!\s+(?:celsius|fahrenheit|kelvin)(?![\p{L}\p{N}_]))"""
    )

    private val REFERENCE_PHRASES = listOf(
        wordRegex("last result") to "ans",
        wordRegex("last answer") to "ans",
        wordRegex("of that") to "ans",
        wordRegex("from that") to "ans",
        wordRegex("and that") to "ans",
        wordRegex("that") to "ans"
    )

    private val COMPACT_FRAC_AFTER_DIV = Regex(
        """(?<![\p{L}\p{N}_])(divided\s+by|over)(\s+)(\d+/\d+)(?![/\d])"""
    )
    private val COMPACT_FRAC_AFTER_NROOT_RECIP = Regex(
        """(?<![\p{L}\p{N}_])(nroot|recip|asin|acos|atan|exp|abs)(\s+)((?:[-−–]|(?<![\p{L}\p{N}_])minus(?![\p{L}\p{N}_]))\s*)?(\d+/\d+)(?![/\d]|[.,]\d)"""
    )

    private val OPERATOR_PHRASES = listOf(
        wordRegex("multiplied by") to " * ",
        wordRegex("times") to " * ",
        wordRegex("divided by") to " / ",
        wordRegex("over") to " / ",
        wordRegex("modulus") to " mod ",
        wordRegex("modulo") to " mod ",
        wordRegex("mod") to " mod ",
        wordRegex("plus") to " + ",
        wordRegex("minus") to " - ",
        wordRegex("double") to "2 * ",
        wordRegex("twice") to "2 * ",
        wordRegex("pie") to "pi",
        wordRegex("open parentheses") to "(",
        wordRegex("open parenthesis") to "(",
        wordRegex("open brackets") to "(",
        wordRegex("open bracket") to "(",
        wordRegex("close parentheses") to ")",
        wordRegex("close parenthesis") to ")",
        wordRegex("close brackets") to ")",
        wordRegex("close bracket") to ")"
    )

    private val BITWISE_PHRASES = listOf(
        wordRegex("bitwise and") to " & ",
        wordRegex("bitwise or") to " | ",
        wordRegex("bitwise xor") to " xor "
    )
    private val BARE_AND_RE = wordRegex("and")
    private val BARE_OR_RE = wordRegex("or")

    private val OUTPUT_PHRASES = listOf(
        wordRegex("as a fraction") to "als bruch",
        wordRegex("as fraction") to "als bruch",
        wordRegex("in hexadecimal") to "in hex",
        wordRegex("to hexadecimal") to "in hex",
        wordRegex("as hexadecimal") to "in hex",
        wordRegex("in hex") to "in hex",
        wordRegex("to hex") to "in hex",
        wordRegex("as hex") to "in hex",
        wordRegex("in binary") to "in bin",
        wordRegex("to binary") to "in bin",
        wordRegex("as binary") to "in bin",
        wordRegex("in bin") to "in bin",
        wordRegex("to bin") to "in bin",
        wordRegex("as bin") to "in bin"
    )

    private val INTO_RE = wordRegex("into")
    private val TO_RE = wordRegex("to")
    private val MULTI_SPACE = Regex("""\s+""")

    fun normalize(raw: String, progMode: Boolean): String {
        var text = raw.lowercase(Locale.ROOT).trim()
        if (text.isEmpty()) return ""

        // 1. Tausenderkommas entfernen
        text = THOUSAND_COMMAS.replace(text) { it.value.replace(",", "") }

        // 2. Füllwörter, Währung und abschließende "=" / "?" / "equals" / "is" entfernen
        for (re in FILLER_PHRASES) {
            text = re.replace(text, " ")
        }
        text = text.replace("$", " ")
        for (re in DOLLAR_WORDS) {
            text = re.replace(text, " ")
        }
        text = MULTI_SPACE.replace(text, " ").trim()
        while (true) {
            val next = TRAILING_ONE.replace(text, "").trimEnd()
            if (next == text) break
            text = next
        }
        text = text.trim()
        if (text.isEmpty()) return ""

        // 3. Variablen-Zuweisung
        ASSIGN_VERB_REGEX.matchEntire(text)?.let { m ->
            text = "${m.groupValues[1]} = ${m.groupValues[2]}"
        } ?: ASSIGN_EQUALS_REGEX.matchEntire(text)?.let { m ->
            text = "${m.groupValues[1]} = ${m.groupValues[2]}"
        }

        // 3b. n-te Wurzeln und Ordinal-Potenzen vor Zahlwort-/Bruchlogik ("third" = 1/3, "eighth" = 1/8)
        text = NTH_ROOT_WORDS.replace(text) { m ->
            val n = ROOT_ORDINAL_WORDS[m.groupValues[1]] ?: return@replace m.value
            " $n nroot "
        }
        text = NTH_ROOT_DIGITS.replace(text, " $1 nroot ")
        text = ORDINAL_POWER_DIGITS.replace(text, " ^ $1 ")
        text = ORDINAL_POWER_WORDS.replace(text) { m ->
            val n = ORDINAL_WORDS[m.groupValues[1]] ?: return@replace m.value
            " ^ $n "
        }

        // 4. Zahlwörter, Dezimalpunkt ("point" inkl. "oh"/"o" = 0), "negative"
        text = HYPHEN_FRACTION.replace(text, "$1 $2")
        text = convertNumberWords(text)
        text = POINT_WITH_INT.replace(text) { m ->
            val fracDigits = MULTI_SPACE.replace(POINT_OH.replace(m.groupValues[2], "0"), "")
            "${m.groupValues[1]}.$fracDigits"
        }
        text = POINT_LEADING.replace(text) { m ->
            val fracDigits = MULTI_SPACE.replace(POINT_OH.replace(m.groupValues[1], "0"), "")
            "0.$fracDigits"
        }
        text = NEGATIVE_PREFIX.replace(text, "-")

        // 5. Potenzen (inkl. "to the <Zahl>" vor Entfernen von "the", dann Bruch-Exponent klammern)
        for ((re, replacement) in POWER_PHRASES) {
            text = re.replace(text, replacement)
        }
        if (!text.startsWith("add ")) {
            text = TO_THE_POWER_SHORT.replace(text, " ^ ")
        }
        text = text.replace("²", " ^ 2 ").replace("³", " ^ 3 ")
        text = FRAC_EXPONENT.replace(text) { m ->
            val sign = if (m.groupValues[1].isNotEmpty()) "-" else ""
            "^ ($sign${m.groupValues[2]})"
        }
        text = THE_RESULT_RE.replace(text, "ans")
        text = THE_ANSWER_RE.replace(text, "ans")
        text = THE_ARTICLE_RE.replace(text, " ")
        text = MULTI_SPACE.replace(text, " ").trim()

        // 6. Brüche
        text = MIXED_AND_A_DENOM.replace(text) { m ->
            val denom = DENOMINATORS[m.groupValues[2]] ?: return@replace m.value
            "(${m.groupValues[1]}+1/$denom)"
        }
        text = MIXED_AND_NUM_DENOM.replace(text) { m ->
            val denom = DENOMINATORS[m.groupValues[3]] ?: return@replace m.value
            "(${m.groupValues[1]}+${m.groupValues[2]}/$denom)"
        }
        text = MIXED_AND_BARE_DENOM.replace(text) { m ->
            val denom = DENOMINATORS[m.groupValues[2]] ?: return@replace m.value
            "(${m.groupValues[1]}+1/$denom)"
        }
        text = NUM_DENOM.replace(text) { m ->
            val denom = DENOMINATORS[m.groupValues[2]] ?: return@replace m.value
            "(${m.groupValues[1]}/$denom)"
        }
        text = A_DENOM.replace(text) { m ->
            val denom = DENOMINATORS[m.groupValues[1]] ?: return@replace m.value
            "(1/$denom)"
        }
        text = STANDALONE_DENOM.replace(text) { m ->
            val denom = DENOMINATORS[m.groupValues[1]] ?: return@replace m.value
            "(1/$denom)"
        }
        if (!SUBTRACT_TAKE_START.containsMatchIn(text)) {
            text = FRAC_FROM_THAT.replace(text, "$1 * ans")
        }
        text = FRAC_OF.replace(text, "$1 * ")

        // 7. "take away" & Satz-Operationen ("subtract/take X from Y", "add X to Y", "multiply X by Y", "divide X by Y")
        text = TAKE_AWAY_RE.replace(text, " - ")
        text = MULTI_SPACE.replace(text, " ").trim()
        text = applySentenceOperations(text)

        // 8. Prozent
        for ((re, replacement) in PERCENT_PHRASES) {
            text = re.replace(text, replacement)
        }

        // 9. Funktionen & "degrees" (nach Zahl -> "°" für die Engine, sonst weg; Temperatur bleibt)
        for ((re, replacement) in FUNCTION_PHRASES) {
            text = re.replace(text, replacement)
        }
        text = NUM_DEGREES_NON_TEMP.replace(text, "$1°")
        text = DEGREES_NON_TEMP.replace(text, " ")

        // 10. Bezüge
        for ((re, replacement) in REFERENCE_PHRASES) {
            text = re.replace(text, replacement)
        }

        // 11. Operatoren & Klammern (kompakte Brüche nach "divided by"/"over" und nroot/recip klammern)
        text = COMPACT_FRAC_AFTER_DIV.replace(text, "$1$2($3)")
        text = COMPACT_FRAC_AFTER_NROOT_RECIP.replace(text) { m ->
            val op = m.groupValues[1]
            val sign = if (m.groupValues[3].isNotEmpty()) "-" else ""
            "$op ($sign${m.groupValues[4]})"
        }
        for ((re, replacement) in OPERATOR_PHRASES) {
            text = re.replace(text, replacement)
        }

        // 12. Bitweise Operatoren & nacktes "and"/"or"
        for ((re, replacement) in BITWISE_PHRASES) {
            text = re.replace(text, replacement)
        }
        if (progMode) {
            text = BARE_AND_RE.replace(text, " & ")
            text = BARE_OR_RE.replace(text, " | ")
        } else {
            text = BARE_AND_RE.replace(text, " ? ")
            text = BARE_OR_RE.replace(text, " ? ")
        }

        // 13. Ausgabe-Direktiven
        for ((re, replacement) in OUTPUT_PHRASES) {
            text = re.replace(text, replacement)
        }

        // 14. Einheiten ("to" / "into" -> "in") & Leerzeichen bereinigen
        text = INTO_RE.replace(text, " in ")
        text = TO_RE.replace(text, " in ")

        return MULTI_SPACE.replace(text, " ").trim()
    }

    private fun applySentenceOperations(text: String): String {
        SUBTRACT_TAKE_REGEX.matchEntire(text)?.let { m ->
            val x = m.groupValues[1].trim()
            val y = m.groupValues[2].trim()
            val xWrapped = if (shouldWrapAddSub(x, allowPercentWrap = false)) "($x)" else x
            return "$y - $xWrapped"
        }
        ADD_TO_REGEX.matchEntire(text)?.let { m ->
            val x = m.groupValues[1].trim()
            val y = m.groupValues[2].trim()
            return "$y + $x"
        }
        MULTIPLY_BY_REGEX.matchEntire(text)?.let { m ->
            val x = m.groupValues[1].trim()
            val y = m.groupValues[2].trim()
            return "$x * $y"
        }
        DIVIDE_BY_REGEX.matchEntire(text)?.let { m ->
            val x = m.groupValues[1].trim()
            val y = m.groupValues[2].trim()
            val xWrapped = if (shouldWrapAddSub(x, allowPercentWrap = true)) "($x)" else x
            val yWrapped = if (shouldWrapAddSub(y, allowPercentWrap = true) || COMPACT_FRACTION_EXACT.matches(y)) {
                "($y)"
            } else {
                y
            }
            return "$xWrapped / $yWrapped"
        }
        return text
    }

    private fun shouldWrapAddSub(expr: String, allowPercentWrap: Boolean): Boolean {
        val trimmed = expr.trim()
        if (!allowPercentWrap && SIMPLE_PERCENT_REGEX.matches(trimmed)) return false

        var depth = 0
        var i = 0
        while (i < trimmed.length) {
            val c = trimmed[i]
            when (c) {
                '(' -> depth++
                ')' -> if (depth > 0) depth--
                '+', '-' -> if (depth == 0 && hasOperandBefore(trimmed, i)) return true
            }
            if (depth == 0 && c.isLetter()) {
                val start = i
                while (i < trimmed.length && (trimmed[i].isLetterOrDigit() || trimmed[i] == '_')) {
                    i++
                }
                val word = trimmed.substring(start, i)
                if ((word == "plus" || word == "minus") && hasOperandBefore(trimmed, start)) {
                    return true
                }
                continue
            }
            i++
        }
        return false
    }

    private fun hasOperandBefore(s: String, index: Int): Boolean {
        var j = index - 1
        while (j >= 0 && s[j].isWhitespace()) j--
        if (j < 0) return false
        val prev = s[j]
        return prev.isLetterOrDigit() || prev == ')' || prev == '%'
    }

    private data class Token(val text: String, val start: Int, val end: Int)
    private data class ParsedNum(val value: Long, val nextIdx: Int, val hasWord: Boolean)

    private fun convertNumberWords(input: String): String {
        val tokens = TOKEN_REGEX.findAll(input)
            .map { Token(it.value, it.range.first, it.range.last + 1) }
            .toList()
        if (tokens.isEmpty()) return input

        fun isWhitespaceGap(idxA: Int, idxB: Int): Boolean {
            if (idxB >= tokens.size) return false
            val gapStart = tokens[idxA].end
            val gapEnd = tokens[idxB].start
            if (gapEnd <= gapStart) return false
            for (k in gapStart until gapEnd) {
                if (!input[k].isWhitespace()) return false
            }
            return true
        }

        fun isEligibleDigitToken(idx: Int, maxLen: Int): Long? {
            val t = tokens[idx]
            if (t.text.length > maxLen || !t.text.all { it.isDigit() }) return null
            if (t.start > 0 && (input[t.start - 1] == '.' || input[t.start - 1] == '/')) return null
            if (t.end < input.length && (input[t.end] == '.' || input[t.end] == '/')) return null
            return t.text.toLongOrNull()
        }

        fun isFollowedByDenom(endIdx: Int): Boolean {
            if (endIdx <= 0 || endIdx >= tokens.size) return false
            return isWhitespaceGap(endIdx - 1, endIdx) && tokens[endIdx].text in DENOMINATORS
        }

        fun parseWordSub100(idx: Int): ParsedNum? {
            if (idx >= tokens.size) return null
            val word = tokens[idx].text
            // Hyphenated tens-units ("twenty-five")
            val dash = word.indexOf('-')
            if (dash > 0) {
                val left = TENS[word.substring(0, dash)]
                val right = UNITS_1_9[word.substring(dash + 1)]
                if (left != null && right != null) {
                    return ParsedNum(left + right, idx + 1, hasWord = true)
                }
                return null
            }
            TENS[word]?.let { tens ->
                if (idx + 1 < tokens.size && isWhitespaceGap(idx, idx + 1)) {
                    val unit = UNITS_1_9[tokens[idx + 1].text]
                    if (unit != null) {
                        return ParsedNum(tens + unit, idx + 2, hasWord = true)
                    }
                }
                return ParsedNum(tens, idx + 1, hasWord = true)
            }
            TEENS[word]?.let { return ParsedNum(it, idx + 1, hasWord = true) }
            UNITS[word]?.let { return ParsedNum(it, idx + 1, hasWord = true) }
            return null
        }

        fun parseSub100(idx: Int, allowDigits: Boolean): ParsedNum? {
            parseWordSub100(idx)?.let { return it }
            if (allowDigits) {
                isEligibleDigitToken(idx, maxLen = 2)?.let { d ->
                    return ParsedNum(d, idx + 1, hasWord = false)
                }
            }
            return null
        }

        fun parseSub1000(idx: Int, allowBareDigits: Boolean): ParsedNum? {
            if (idx >= tokens.size) return null
            val t = tokens[idx].text

            // Bare "hundred"
            if (t == "hundred") {
                var total = 100L
                var cur = idx + 1
                val rem = parseHundredRemainder(cur, tokens, ::isWhitespaceGap, ::parseSub100, ::isFollowedByDenom)
                if (rem != null) {
                    total += rem.value
                    cur = rem.nextIdx
                }
                return ParsedNum(total, cur, hasWord = true)
            }

            // "a hundred"
            if (t == "a") {
                if (idx + 1 < tokens.size && isWhitespaceGap(idx, idx + 1) && tokens[idx + 1].text == "hundred") {
                    var total = 100L
                    var cur = idx + 2
                    val rem = parseHundredRemainder(cur, tokens, ::isWhitespaceGap, ::parseSub100, ::isFollowedByDenom)
                    if (rem != null) {
                        total += rem.value
                        cur = rem.nextIdx
                    }
                    return ParsedNum(total, cur, hasWord = true)
                }
                return null
            }

            // Try <sub100> followed by "hundred"
            val prefix = parseSub100(idx, allowDigits = true)
            if (prefix != null &&
                prefix.nextIdx < tokens.size &&
                isWhitespaceGap(prefix.nextIdx - 1, prefix.nextIdx) &&
                tokens[prefix.nextIdx].text == "hundred"
            ) {
                var total = prefix.value * 100L
                var cur = prefix.nextIdx + 1
                val rem = parseHundredRemainder(cur, tokens, ::isWhitespaceGap, ::parseSub100, ::isFollowedByDenom)
                if (rem != null) {
                    total += rem.value
                    cur = rem.nextIdx
                }
                return ParsedNum(total, cur, hasWord = true)
            }

            // Word sub100 without "hundred"
            if (prefix != null && prefix.hasWord) {
                return prefix
            }

            // Optional bare digits (up to 3 digits, e.g. prefix before "thousand" or remainder after "thousand")
            if (allowBareDigits) {
                isEligibleDigitToken(idx, maxLen = 3)?.let { d ->
                    return ParsedNum(d, idx + 1, hasWord = false)
                }
            }
            return null
        }

        fun parseNumberPhrase(idx: Int): ParsedNum? {
            if (idx >= tokens.size) return null
            val t = tokens[idx].text

            // Bare "thousand" or "a thousand"
            val thousandVal: Long
            val afterThousandIdx: Int
            if (t == "thousand") {
                thousandVal = 1000L
                afterThousandIdx = idx + 1
            } else if (
                t == "a" &&
                idx + 1 < tokens.size &&
                isWhitespaceGap(idx, idx + 1) &&
                tokens[idx + 1].text == "thousand"
            ) {
                thousandVal = 1000L
                afterThousandIdx = idx + 2
            } else {
                val head = parseSub1000(idx, allowBareDigits = true) ?: return null
                if (head.nextIdx < tokens.size &&
                    isWhitespaceGap(head.nextIdx - 1, head.nextIdx) &&
                    tokens[head.nextIdx].text == "thousand"
                ) {
                    thousandVal = head.value * 1000L
                    afterThousandIdx = head.nextIdx + 1
                } else {
                    return if (head.hasWord) head else null
                }
            }

            // Optional remainder after "thousand": [and] <sub1000>
            var total = thousandVal
            var cur = afterThousandIdx
            if (cur < tokens.size && isWhitespaceGap(cur - 1, cur)) {
                val hasAnd = tokens[cur].text == "and"
                val remStart = if (hasAnd) cur + 1 else cur
                if (!hasAnd || (remStart < tokens.size && isWhitespaceGap(cur, remStart))) {
                    val rem = parseSub1000(remStart, allowBareDigits = true)
                    if (rem != null && rem.value > 0 && !isFollowedByDenom(rem.nextIdx)) {
                        total += rem.value
                        cur = rem.nextIdx
                    }
                }
            }
            return ParsedNum(total, cur, hasWord = true)
        }

        val sb = StringBuilder(input.length)
        var lastPos = 0
        var i = 0
        while (i < tokens.size) {
            val parsed = parseNumberPhrase(i)
            if (parsed != null && parsed.hasWord) {
                val startOffset = tokens[i].start
                val endOffset = tokens[parsed.nextIdx - 1].end
                sb.append(input, lastPos, startOffset)
                sb.append(parsed.value)
                lastPos = endOffset
                i = parsed.nextIdx
            } else {
                i++
            }
        }
        sb.append(input, lastPos, input.length)
        return sb.toString()
    }

    private fun parseHundredRemainder(
        cur: Int,
        tokens: List<Token>,
        isWhitespaceGap: (Int, Int) -> Boolean,
        parseSub100: (Int, Boolean) -> ParsedNum?,
        isFollowedByDenom: (Int) -> Boolean
    ): ParsedNum? {
        if (cur >= tokens.size || !isWhitespaceGap(cur - 1, cur)) return null
        val hasAnd = tokens[cur].text == "and"
        val remStart = if (hasAnd) cur + 1 else cur
        if (hasAnd && (remStart >= tokens.size || !isWhitespaceGap(cur, remStart))) return null
        val rem = parseSub100(remStart, true) ?: return null
        if (rem.value <= 0 || rem.value >= 100) return null
        if (isFollowedByDenom(rem.nextIdx)) return null
        return rem
    }
}
