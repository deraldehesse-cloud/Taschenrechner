package de.voicecalc.engine

import kotlin.math.abs
import kotlin.math.floor

object FractionHelper {

    fun toFractionString(value: Double, maxDenominator: Long = 1000): String? {
        if (value.isNaN() || value.isInfinite()) return null
        if (abs(value) > 1e12) return null
        if (value == 0.0) return "0/1"
        if (value % 1.0 == 0.0) return "${value.toLong()}/1"

        val sign = if (value < 0) "-" else ""
        val x = abs(value)

        var h1 = 1L
        var h2 = 0L
        var k1 = 0L
        var k2 = 1L
        var b = x

        do {
            val a = floor(b).toLong()
            val auxH = h1
            h1 = a * h1 + h2
            h2 = auxH
            val auxK = k1
            k1 = a * k1 + k2
            k2 = auxK
            val diff = b - a
            if (diff < 1e-9) break
            b = 1.0 / diff
        } while (k1 <= maxDenominator && abs(x - h1.toDouble() / k1.toDouble()) > 1e-6)

        if (k1 > maxDenominator || k1 == 0L) return null
        return "$sign$h1/$k1"
    }
}
