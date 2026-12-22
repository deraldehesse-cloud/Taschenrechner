package de.voicecalc.engine

import de.voicecalc.ui.model.AngleMode
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class MathEvaluator(
    private val expr: String,
    private val variables: Map<String, Double> = emptyMap(),
    private val angleMode: AngleMode = AngleMode.DEG
) {
    private var pos = -1
    private var ch = -1

    private fun nextChar() {
        ch = if (++pos < expr.length) expr[pos].code else -1
    }

    private fun skipSpaces() {
        while (ch == ' '.code || ch == '\t'.code) nextChar()
    }

    private fun eat(charToEat: Int): Boolean {
        skipSpaces()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    private fun eatString(s: String, requireWordBoundary: Boolean = false): Boolean {
        skipSpaces()
        if (pos >= 0 && expr.startsWith(s, pos, ignoreCase = true)) {
            val endPos = pos + s.length
            if (requireWordBoundary && endPos < expr.length && (expr[endPos].isLetterOrDigit() || expr[endPos] == '_')) {
                return false
            }
            pos = endPos
            ch = if (pos < expr.length) expr[pos].code else -1
            return true
        }
        return false
    }

    private fun peekNextNonSpace(): Int {
        var i = pos
        while (i < expr.length && (expr[i] == ' ' || expr[i] == '\t')) i++
        return if (i < expr.length) expr[i].code else -1
    }

    private fun peekStartsWithWord(word: String): Boolean {
        var i = pos
        while (i < expr.length && (expr[i] == ' ' || expr[i] == '\t')) i++
        if (!expr.startsWith(word, i, ignoreCase = true)) return false
        val end = i + word.length
        return end >= expr.length || (!expr[end].isLetterOrDigit() && expr[end] != '_')
    }

    fun parse(): Double {
        nextChar()
        val x = parseBitOr()
        skipSpaces()
        if (pos < expr.length) {
            throw IllegalArgumentException("Unerwartetes Zeichen: ${ch.toChar()}")
        }
        return x
    }

    // Präzedenz: | < xor < & < << / >> < + / - < * / / mod < ^ < unary < postfix (!, nroot) < primary
    private fun parseBitOr(): Double {
        var x = parseBitXor()
        while (eat('|'.code)) {
            x = (x.toLong() or parseBitXor().toLong()).toDouble()
        }
        return x
    }

    private fun parseBitXor(): Double {
        var x = parseBitAnd()
        while (eatString("xor", requireWordBoundary = true)) {
            x = (x.toLong() xor parseBitAnd().toLong()).toDouble()
        }
        return x
    }

    private fun parseBitAnd(): Double {
        var x = parseBitShift()
        while (eat('&'.code)) {
            x = (x.toLong() and parseBitShift().toLong()).toDouble()
        }
        return x
    }

    private fun parseBitShift(): Double {
        var x = parseAddSub()
        while (true) {
            x = when {
                eatString("<<") -> (x.toLong() shl parseAddSub().toInt()).toDouble()
                eatString(">>") -> (x.toLong() shr parseAddSub().toInt()).toDouble()
                else -> return x
            }
        }
    }

    // Addition & Subtraktion inkl. smarter Prozent-Logik (z. B. 250 - 15% = 212.5)
    private fun parseAddSub(): Double {
        var x = parseMulDiv()
        while (true) {
            when {
                eat('+'.code) -> {
                    val (term, isRelativePercent) = parseAddSubTerm()
                    x = if (isRelativePercent) x + (x * term / 100.0) else x + term
                }
                eat('-'.code) -> {
                    val (term, isRelativePercent) = parseAddSubTerm()
                    x = if (isRelativePercent) x - (x * term / 100.0) else x - term
                }
                else -> return x
            }
        }
    }

    private fun parseAddSubTerm(): Pair<Double, Boolean> {
        var value = parsePower(consumeTrailingPercent = false)
        skipSpaces()

        // Prüfen, ob ein alleinstehendes % folgt (z. B. "250 - 15%"), aber NICHT "250 - 15% * 2"
        if (ch == '%'.code) {
            nextChar()
            val next = peekNextNonSpace()
            if (next != '*'.code && next != '/'.code && !peekStartsWithWord("mod")) {
                return value to true
            }
            // Falls danach *, / oder mod folgt, als normalen Prozentfaktor behandeln
            value /= 100.0
        }

        // Restliche Multiplikationen/Divisionen/Modulo regulär abarbeiten (z. B. "250 - 2 * 15%")
        while (true) {
            value = when {
                eat('*'.code) -> value * parsePower(consumeTrailingPercent = true)
                eat('/'.code) -> {
                    val d = parsePower(consumeTrailingPercent = true)
                    if (d == 0.0) throw ArithmeticException("Division durch 0")
                    value / d
                }
                eatString("mod", requireWordBoundary = true) -> {
                    mathMod(value, parsePower(consumeTrailingPercent = true))
                }
                else -> return value to false
            }
        }
    }

    private fun parseMulDiv(): Double {
        var x = parsePower(consumeTrailingPercent = true)
        while (true) {
            x = when {
                eat('*'.code) -> x * parsePower(consumeTrailingPercent = true)
                eat('/'.code) -> {
                    val d = parsePower(consumeTrailingPercent = true)
                    if (d == 0.0) throw ArithmeticException("Division durch 0")
                    x / d
                }
                eatString("mod", requireWordBoundary = true) -> {
                    mathMod(x, parsePower(consumeTrailingPercent = true))
                }
                else -> return x
            }
        }
    }

    private fun parsePower(consumeTrailingPercent: Boolean = true): Double {
        var x = parseUnary(consumeTrailingPercent)
        if (eat('^'.code)) {
            val exponent = parsePower(consumeTrailingPercent = true)
            val result = x.pow(exponent)
            x = if (exponent % 1.0 != 0.0) snapNearInteger(result) else result
        }
        return x
    }

    private fun parseUnary(consumeTrailingPercent: Boolean = true): Double {
        if (eat('+'.code)) return parseUnary(consumeTrailingPercent)
        if (eat('-'.code)) return -parseUnary(consumeTrailingPercent)
        return parsePostfix(consumeTrailingPercent)
    }

    // Postfix-Operatoren (!, nroot) binden stärker als unäres Minus und ^ (z. B. -5! = -120, 2^3! = 64)
    private fun parsePostfix(consumeTrailingPercent: Boolean = true): Double {
        var x = parsePrimary(consumeTrailingPercent)
        while (true) {
            when {
                eat('!'.code) -> {
                    x = factorial(x)
                    if (consumeTrailingPercent && eat('%'.code)) {
                        x /= 100.0
                    }
                }
                eatString("nroot", requireWordBoundary = true) -> {
                    val radicand = parseUnary(consumeTrailingPercent = true)
                    x = nthRoot(x, radicand)
                }
                else -> return x
            }
        }
    }

    private fun parsePrimary(consumeTrailingPercent: Boolean = true): Double {
        skipSpaces()
        val startPos = pos

        // Klammern
        if (eat('('.code)) {
            var x = parseBitOr()
            if (!eat(')'.code)) throw IllegalArgumentException("Klammer nicht geschlossen")
            if (consumeTrailingPercent && eat('%'.code)) {
                x /= 100.0
            }
            return x
        }

        // Hex (0xFF / 0XFF)
        if (pos >= 0 && expr.startsWith("0x", pos, ignoreCase = true)) {
            pos += 2
            ch = if (pos < expr.length) expr[pos].code else -1
            val hexStart = pos
            while (
                ch in '0'.code..'9'.code ||
                ch in 'a'.code..'f'.code ||
                ch in 'A'.code..'F'.code
            ) {
                nextChar()
            }
            if (pos == hexStart) throw IllegalArgumentException("Ungültige Hex-Zahl")
            return expr.substring(hexStart, pos).toLong(16).toDouble()
        }

        // Binär (0b1010 / 0B1010)
        if (pos >= 0 && expr.startsWith("0b", pos, ignoreCase = true)) {
            pos += 2
            ch = if (pos < expr.length) expr[pos].code else -1
            val binStart = pos
            while (ch == '0'.code || ch == '1'.code) {
                nextChar()
            }
            if (pos == binStart) throw IllegalArgumentException("Ungültige Binär-Zahl")
            return expr.substring(binStart, pos).toLong(2).toDouble()
        }

        // Zahlen (inkl. optionalem nachgestelltem % bei z. B. "20% * 500" oder "50%")
        if (ch in '0'.code..'9'.code || ch == '.'.code) {
            var dotCount = 0
            while (ch in '0'.code..'9'.code || ch == '.'.code) {
                if (ch == '.'.code) dotCount++
                nextChar()
            }
            if (dotCount > 1) throw IllegalArgumentException("Ungültige Zahl")
            var num = expr.substring(startPos, pos).toDoubleOrNull()
                ?: throw IllegalArgumentException("Ungültige Zahl")
            if (consumeTrailingPercent && eat('%'.code)) {
                num /= 100.0
            }
            return num
        }

        // Konstante π direkt erkennen
        if (ch == 'π'.code) {
            nextChar()
            return PI
        }

        // Funktionen & Variablen
        if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
            while (
                ch in 'a'.code..'z'.code ||
                ch in 'A'.code..'Z'.code ||
                ch in '0'.code..'9'.code ||
                ch == '_'.code
            ) {
                nextChar()
            }
            val name = expr.substring(startPos, pos).lowercase()

            return when (name) {
                "sin" -> sin(toRadians(parseUnary(consumeTrailingPercent = true)))
                "cos" -> cos(toRadians(parseUnary(consumeTrailingPercent = true)))
                "tan" -> {
                    val rad = toRadians(parseUnary(consumeTrailingPercent = true))
                    if (abs(cos(rad)) < 1e-15) throw ArithmeticException("Tangens nicht definiert")
                    tan(rad)
                }
                "asin" -> fromRadians(asin(clampUnitInterval(parseUnary(consumeTrailingPercent = true))))
                "acos" -> fromRadians(acos(clampUnitInterval(parseUnary(consumeTrailingPercent = true))))
                "atan" -> fromRadians(atan(parseUnary(consumeTrailingPercent = true)))
                "sqrt" -> {
                    val arg = parseUnary(consumeTrailingPercent = true)
                    if (arg < 0.0) throw ArithmeticException("Wurzel aus negativer Zahl")
                    sqrt(arg)
                }
                "nthroot" -> {
                    if (!eat('('.code)) throw IllegalArgumentException("Ungültige Eingabe")
                    val n = parseBitOr()
                    if (!eat(';'.code)) throw IllegalArgumentException("Ungültige Eingabe")
                    val x = parseBitOr()
                    if (!eat(')'.code)) throw IllegalArgumentException("Ungültige Eingabe")
                    nthRoot(n, x)
                }
                "log" -> {
                    val arg = parseUnary(consumeTrailingPercent = true)
                    if (arg <= 0.0) throw ArithmeticException("Logarithmus undefiniert")
                    log10(arg)
                }
                "ln" -> {
                    val arg = parseUnary(consumeTrailingPercent = true)
                    if (arg <= 0.0) throw ArithmeticException("Logarithmus undefiniert")
                    ln(arg)
                }
                "exp" -> exp(parseUnary(consumeTrailingPercent = true))
                "abs" -> abs(parseUnary(consumeTrailingPercent = true))
                "fact" -> factorial(parseUnary(consumeTrailingPercent = true))
                "recip" -> {
                    val arg = parseUnary(consumeTrailingPercent = true)
                    if (arg == 0.0) throw ArithmeticException("Division durch 0")
                    1.0 / arg
                }
                "quersumme" -> quersumme(parseUnary(consumeTrailingPercent = true))
                "pi" -> PI
                "e" -> E
                // "ⁿ√(27)" ohne Wurzelgrad davor: internen Namen nicht anzeigen
                "nroot" -> throw IllegalArgumentException("Ungültige Eingabe")
                else -> variables[name] ?: throw IllegalArgumentException("Unbekannte Variable: $name")
            }
        }

        throw IllegalArgumentException("Ungültige Eingabe")
    }

    private fun toRadians(value: Double): Double =
        if (angleMode == AngleMode.DEG) Math.toRadians(value) else value

    private fun fromRadians(rad: Double): Double =
        if (angleMode == AngleMode.DEG) snapNearInteger(Math.toDegrees(rad)) else rad

    private fun clampUnitInterval(x: Double): Double {
        if (abs(x) > 1.0 + 1e-12) {
            throw ArithmeticException("Nur Werte von -1 bis 1")
        }
        return x.coerceIn(-1.0, 1.0)
    }

    private fun factorial(x: Double): Double {
        if (x.isNaN() || x.isInfinite() || x < 0.0 || x % 1.0 != 0.0) {
            throw ArithmeticException("Fakultät nicht definiert")
        }
        if (x > 170.0) throw ArithmeticException("Ergebnis zu groß")
        val n = x.toInt()
        var result = 1.0
        for (i in 2..n) {
            result *= i
        }
        return result
    }

    // Mathematischer Rest mit Vorzeichen des Teilers (z. B. -17 mod 5 = 3)
    private fun mathMod(a: Double, b: Double): Double {
        if (b == 0.0) throw ArithmeticException("Division durch 0")
        val r = ((a % b) + b) % b
        return if (r == 0.0) 0.0 else r
    }
}

/** Rundet Gleitkomma-Rauschen nahe ganzer Zahlen (z. B. 64^(1/3) = 4); NaN/Infinity unverändert. */
internal fun snapNearInteger(value: Double): Double {
    if (!value.isFinite()) return value
    val r = round(value)
    // Nahe 0 nicht runden: sehr kleine Ergebnisse wie 10^(-12.5) sind kein Rauschen
    if (r != 0.0 && abs(value - r) <= 1e-12 * max(1.0, abs(r))) return r
    return value
}

/** Berechnet die n-te Wurzel aus x (ungerade ganze n erlauben negatives x). */
fun nthRoot(n: Double, x: Double): Double {
    if (n.isNaN() || x.isNaN()) return Double.NaN
    if (n == 0.0) throw ArithmeticException("Wurzel nicht definiert")
    if (x == 0.0) {
        if (n < 0.0) throw ArithmeticException("Division durch 0")
        return 0.0
    }
    if (x < 0.0) {
        if (!n.isFinite() || n % 1.0 != 0.0 || abs(n % 2.0) != 1.0) {
            throw ArithmeticException("Wurzel aus negativer Zahl")
        }
        return snapNearInteger(-(abs(x).pow(1.0 / n)))
    }
    return snapNearInteger(x.pow(1.0 / n))
}
