package de.voicecalc.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class MathEvaluatorTest {

    private fun eval(expr: String, vars: Map<String, Double> = emptyMap()): Double =
        MathEvaluator(expr, vars).parse()

    @Test
    fun `beachtet Punkt-vor-Strich Klammern und Potenzen`() {
        assertEquals(14.0, eval("2 + 3 * 4"), 1e-6)
        assertEquals(20.0, eval("(2 + 3) * 4"), 1e-6)
        assertEquals(512.0, eval("2 ^ 3 ^ 2"), 1e-6) // rechtsassoziativ: 2^(3^2)
    }

    @Test
    fun `berechnet wissenschaftliche Funktionen in Grad`() {
        assertEquals(0.5, eval("sin(30)"), 1e-6)
        assertEquals(-0.5, eval("sin -30"), 1e-6)
        assertEquals(0.5, eval("cos(60)"), 1e-6)
        assertEquals(1.0, eval("tan(45)"), 1e-6)
        assertEquals(12.0, eval("sqrt(144)"), 1e-6)
        assertEquals(268.0, eval("sqrt 144 + 2 ^ 8"), 1e-6)
        assertEquals(2.0, eval("log(100)"), 1e-6)
        assertEquals(1.0, eval("ln(e)"), 1e-6)
    }

    @Test
    fun `berechnet smarte Prozentrechnung und Prozent-Faktoren`() {
        assertEquals(212.5, eval("250 - 15%"), 1e-6)
        assertEquals(119.0, eval("100 + 19%"), 1e-6)
        assertEquals(100.0, eval("20% * 500"), 1e-6)
        assertEquals(0.5, eval("50%"), 1e-6)
        assertEquals(249.7, eval("250 - 2 * 15%"), 1e-6)
        assertEquals(249.7, eval("250 - 15% * 2"), 1e-6)
    }

    @Test
    fun `unterstuetzt Hex Binaer und Bit-Operationen`() {
        assertEquals(255.0, eval("0xFF"), 1e-6)
        assertEquals(26.0, eval("0X1a"), 1e-6)
        assertEquals(10.0, eval("0b1010"), 1e-6)
        assertEquals(15.0, eval("0B1111"), 1e-6)
        assertEquals(4.0, eval("12 & 7"), 1e-6)
        assertEquals(15.0, eval("12 | 3"), 1e-6)
        assertEquals(6.0, eval("5 xor 3"), 1e-6)
        assertEquals(8.0, eval("1 << 3"), 1e-6)
        assertEquals(4.0, eval("16 >> 2"), 1e-6)
    }

    @Test
    fun `loest Variablen korrekt auf`() {
        assertEquals(70.0, eval("x * 4 + 10", mapOf("x" to 15.0)), 1e-6)
    }

    @Test(expected = ArithmeticException::class)
    fun `wirft Fehler bei Division durch Null`() {
        eval("10 / 0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `wirft Fehler bei unbekannter Variable`() {
        eval("unbekannt + 5")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `wirft Fehler bei leerer Hex-Zahl`() {
        eval("0x")
    }
}
