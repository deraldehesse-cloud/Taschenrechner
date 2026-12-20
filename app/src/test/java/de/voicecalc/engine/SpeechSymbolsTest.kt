package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Zeichen, die der Android-SpeechRecognizer statt Rechenwörtern liefert. */
class SpeechSymbolsTest {

    private fun value(engine: CalculatorEngine, input: String, mode: CalcMode = CalcMode.STD, voice: Boolean = false): Double {
        val res = engine.evaluate(input, mode, isVoice = voice)
        assertFalse("$input → ${res.resultText}", res.isError)
        return res.numericValue!!
    }

    @Test
    fun `buchstabe x zwischen Zahlen ist Mal`() {
        val e = CalculatorEngine()
        assertEquals(64.0, value(e, "8 x 8", voice = true), 1e-9)
        assertEquals(36.0, value(e, "12 X 3"), 1e-9)
        assertEquals(20.0, value(e, "(2 + 3) x 4", voice = true), 1e-9)
        assertEquals(24.0, value(e, "2 x 3 x 4"), 1e-9)
        assertEquals(10.0, value(e, "2 x (3 + 2)"), 1e-9)
    }

    @Test
    fun `doppelpunkt ist Durch und Unicode-Minus ist Minus`() {
        val e = CalculatorEngine()
        assertEquals(4.0, value(e, "8 : 2", voice = true), 1e-9)
        assertEquals(7.0, value(e, "10 − 3", voice = true), 1e-9)
        assertEquals(7.0, value(e, "10 – 3"), 1e-9)
    }

    @Test
    fun `variable x und Hex-Literal bleiben erhalten`() {
        val e = CalculatorEngine()
        assertFalse(e.evaluate("Setze x gleich 15", CalcMode.VAR, isVoice = true).isError)
        assertEquals(20.0, value(e, "x + 5", CalcMode.VAR), 1e-9)
        assertEquals(45.0, value(e, "3 * x", CalcMode.VAR), 1e-9)
        assertEquals(60.0, value(e, "x mal 4", CalcMode.VAR, voice = true), 1e-9)
        assertEquals(32.0, value(e, "0x1F + 1", CalcMode.PROG), 1e-9)
    }
}
