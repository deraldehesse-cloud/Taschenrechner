package de.voicecalc.engine

import kotlin.math.E
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class MathEvaluator(
    private val expr: String,
    private val variables: Map<String, Double> = emptyMap()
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
            if (requireWordBoundary && endPos < expr.length && expr[endPos].isLetterOrDigit()) {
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

    fun parse(): Double {
        nextChar()
        val x = parseBitOr()
        skipSpaces()
        if (pos < expr.length) {
            throw IllegalArgumentException("Unerwartetes Zeichen: ${ch.toChar()}")
        }
        return x
    }

    // Bit-Präzedenz: | < xor < & < << / >> < + / - < * / / < ^ < unary < primary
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
            if (next != '*'.code && next != '/'.code) {
                return value to true
            }
            // Falls danach * oder / folgt, als normalen Prozentfaktor behandeln
            value /= 100.0
        }

        // Restliche Multiplikationen/Divisionen regulär abarbeiten (z. B. "250 - 2 * 15%")
        while (true) {
            value = when {
                eat('*'.code) -> value * parsePower(consumeTrailingPercent = true)
                eat('/'.code) -> {
                    val d = parsePower(consumeTrailingPercent = true)
                    if (d == 0.0) throw ArithmeticException("Division durch 0")
                    value / d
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
                else -> return x
            }
        }
    }

    private fun parsePower(consumeTrailingPercent: Boolean = true): Double {
        var x = parseUnary(consumeTrailingPercent)
        if (eat('^'.code)) {
            x = x.pow(parsePower(consumeTrailingPercent = true))
        }
        return x
    }

    private fun parseUnary(consumeTrailingPercent: Boolean = true): Double {
        if (eat('+'.code)) return parseUnary(consumeTrailingPercent)
        if (eat('-'.code)) return -parseUnary(consumeTrailingPercent)
        return parsePrimary(consumeTrailingPercent)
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
                "sin" -> sin(Math.toRadians(parseUnary(consumeTrailingPercent = true)))
                "cos" -> cos(Math.toRadians(parseUnary(consumeTrailingPercent = true)))
                "tan" -> tan(Math.toRadians(parseUnary(consumeTrailingPercent = true)))
                "sqrt" -> {
                    val arg = parseUnary(consumeTrailingPercent = true)
                    if (arg < 0.0) throw ArithmeticException("Wurzel aus negativer Zahl")
                    sqrt(arg)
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
                "quersumme" -> quersumme(parseUnary(consumeTrailingPercent = true))
                "pi" -> PI
                "e" -> E
                else -> variables[name] ?: throw IllegalArgumentException("Unbekannte Variable: $name")
            }
        }

        throw IllegalArgumentException("Ungültige Eingabe")
    }
}
