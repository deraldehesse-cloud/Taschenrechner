package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CandidateEvaluationTest {

    @Test
    fun `waehlt ersten erfolgreichen Kandidaten`() {
        val engine = CalculatorEngine()
        // "8 2" scheitert (Unerwartetes Zeichen); "8 / 2" gewinnt vor "82"
        val picked = engine.evaluateCandidates(listOf("8 2", "8 / 2", "82"), CalcMode.STD)
        assertEquals("8 / 2", picked.chosen)
        assertFalse(picked.result.isError)
        assertEquals(4.0, picked.result.numericValue!!, 1e-6)
    }

    @Test
    fun `durch-Phrase wird ausgewertet`() {
        val engine = CalculatorEngine()
        val picked = engine.evaluateCandidates(listOf("8 durch 2"), CalcMode.STD)
        assertFalse(picked.result.isError)
        assertEquals(4.0, picked.result.numericValue!!, 1e-6)
    }

    @Test
    fun `alle Kandidaten fehlerhaft liefert ersten mit Nicht verstanden`() {
        val engine = CalculatorEngine()
        val picked = engine.evaluateCandidates(listOf("hallo", "welt"), CalcMode.STD)
        assertTrue(picked.result.isError)
        assertEquals("Nicht verstanden", picked.result.resultText)
        assertEquals("hallo", picked.chosen)
    }

    @Test
    fun `leere und blanke Liste sind Nicht verstanden`() {
        val engine = CalculatorEngine()
        val empty = engine.evaluateCandidates(emptyList(), CalcMode.STD)
        assertTrue(empty.result.isError)
        assertEquals("Nicht verstanden", empty.result.resultText)
        assertEquals("", empty.chosen)

        val blank = engine.evaluateCandidates(listOf("  "), CalcMode.STD)
        assertTrue(blank.result.isError)
        assertEquals("Nicht verstanden", blank.result.resultText)
        assertEquals("", blank.chosen)
    }

    @Test
    fun `fehlgeschlagene Kandidaten aendern Variablen nicht`() {
        val engine = CalculatorEngine()
        engine.evaluate("Setze x gleich 15", CalcMode.VAR, isVoice = true)

        val picked = engine.evaluateCandidates(
            listOf("setze x gleich 99 plus", "hallo"),
            CalcMode.VAR
        )
        assertTrue(picked.result.isError)

        val after = engine.evaluate("x + 1", CalcMode.VAR)
        assertFalse(after.isError)
        assertEquals(16.0, after.numericValue!!, 1e-6)
    }

    @Test
    fun `erfolgreiche Zuweisung im spaeteren Kandidaten bleibt`() {
        val engine = CalculatorEngine()
        val picked = engine.evaluateCandidates(
            listOf("quatsch", "setze y gleich 7"),
            CalcMode.VAR
        )
        assertFalse(picked.result.isError)

        val after = engine.evaluate("y * 2", CalcMode.VAR)
        assertFalse(after.isError)
        assertEquals(14.0, after.numericValue!!, 1e-6)
    }
}
