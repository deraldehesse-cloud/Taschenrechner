package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun `verarbeitet deutsche Sprachbefehle Zahlwoerter und Weiterrechnen`() {
        val engine = CalculatorEngine()

        val first = engine.evaluate("25 mal 4 plus 12 komma 5", CalcMode.STD, isVoice = true)
        assertFalse(first.isError)
        assertEquals(112.5, first.numericValue!!, 1e-6)

        val chained1 = engine.evaluate("und das mal 2", CalcMode.STD, isVoice = true)
        assertFalse(chained1.isError)
        assertEquals(225.0, chained1.numericValue!!, 1e-6)

        val chained2 = engine.evaluate("plus 25", CalcMode.STD, isVoice = true)
        assertFalse(chained2.isError)
        assertEquals(250.0, chained2.numericValue!!, 1e-6)

        val chained3 = engine.evaluate("davon 20 Prozent", CalcMode.STD, isVoice = true)
        assertFalse(chained3.isError)
        assertEquals(50.0, chained3.numericValue!!, 1e-6)

        val words = engine.evaluate("zwei plus drei mal vier", CalcMode.STD, isVoice = true)
        assertFalse(words.isError)
        assertEquals(14.0, words.numericValue!!, 1e-6)
    }

    @Test
    fun `testet Modul Wissenschaftlich per Sprache`() {
        val engine = CalculatorEngine()
        val res = engine.evaluate("Wurzel aus 144 plus 2 hoch 8", CalcMode.SCI, isVoice = true)
        assertFalse(res.isError)
        assertEquals(268.0, res.numericValue!!, 1e-6)

        val qSqrt = engine.evaluate("Quadratwurzel aus 81", CalcMode.SCI, isVoice = true)
        assertFalse(qSqrt.isError)
        assertEquals(9.0, qSqrt.numericValue!!, 1e-6)
    }

    @Test
    fun `testet Modul Prozent und MwSt per Sprache`() {
        val engine = CalculatorEngine()
        val res = engine.evaluate("250 Euro minus 15 Prozent", CalcMode.STD, isVoice = true)
        assertFalse(res.isError)
        assertEquals(212.5, res.numericValue!!, 1e-6)
    }

    @Test
    fun `testet Modul Bruchrechnung per Sprache`() {
        val engine = CalculatorEngine()
        val res = engine.evaluate("Drei Viertel plus ein Achtel als Bruch", CalcMode.STD, isVoice = true)
        assertFalse(res.isError)
        assertEquals("7/8", res.resultText)
        assertTrue(res.isFractionDisplay)
    }

    @Test
    fun `testet Modul Programmierer mit Hex und Binaer`() {
        val engine = CalculatorEngine()
        val res = engine.evaluate("255 in Hex", CalcMode.PROG, isVoice = true)
        assertFalse(res.isError)
        assertEquals("0xFF", res.resultText)
        assertTrue(res.secondaryReadout.contains("HEX: FF"))
        assertTrue(res.secondaryReadout.contains("BIN: 11111111"))

        val textHex = engine.evaluate("255 in hex", CalcMode.PROG, isVoice = false)
        assertFalse(textHex.isError)
        assertEquals("0xFF", textHex.resultText)
    }

    @Test
    fun `testet Modul Variablen inklusive Speichern Wiederherstellen und Wortgrenzen`() {
        val engine = CalculatorEngine()
        val assign = engine.evaluate("Setze x gleich 15", CalcMode.VAR, isVoice = true)
        assertFalse(assign.isError)

        val use = engine.evaluate("x mal 4 plus 10", CalcMode.VAR, isVoice = true)
        assertFalse(use.isError)
        assertEquals(70.0, use.numericValue!!, 1e-6)

        // Variable mit Teilstring "mal" darf nicht durch Wort-Ersetzung zerstoert werden
        val maxAssign = engine.evaluate("maximal = 10", CalcMode.VAR, isVoice = false)
        assertFalse(maxAssign.isError)
        val maxUse = engine.evaluate("maximal * 2", CalcMode.VAR, isVoice = false)
        assertFalse(maxUse.isError)
        assertEquals(20.0, maxUse.numericValue!!, 1e-6)

        // Persistenz-Roundtrip simulieren
        val exported = engine.getVariables()
        val freshEngine = CalculatorEngine()
        freshEngine.restoreVariables(exported)

        val afterRestore = freshEngine.evaluate("x + 5", CalcMode.VAR, isVoice = false)
        assertEquals(20.0, afterRestore.numericValue!!, 1e-6)
    }

    @Test
    fun `testet Modul Einheiten ueber die zentrale Engine`() {
        val engine = CalculatorEngine()
        val res = engine.evaluate("3,5 Zoll in Millimeter", CalcMode.UNIT, isVoice = true)
        assertFalse(res.isError)
        assertEquals(88.9, res.numericValue!!, 0.001)
    }
}
