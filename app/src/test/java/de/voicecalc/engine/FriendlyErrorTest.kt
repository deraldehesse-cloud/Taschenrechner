package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FriendlyErrorTest {

    private val engine = CalculatorEngine()

    @Test
    fun `Division durch 0 liefert deutsche Meldung`() {
        val res = engine.evaluate("7/0", CalcMode.STD)
        assertTrue(res.isError)
        assertEquals("Durch 0 nicht möglich", res.resultText)
    }

    @Test
    fun `ueberzaehlige Klammer liefert Klammer-Meldung`() {
        val res = engine.evaluate("2+3)", CalcMode.STD)
        assertTrue(res.isError)
        assertEquals("Klammer nicht geschlossen", res.resultText)
    }

    @Test
    fun `fehlende schliessende Klammer wird weiter automatisch ergaenzt`() {
        val res = engine.evaluate("sin(30", CalcMode.STD)
        assertTrue(!res.isError)
        assertEquals(0.5, res.numericValue!!, 1e-6)
    }

    @Test
    fun `ungueltige Operatorfolge tastatur`() {
        val res = engine.evaluate("5 + * 3", CalcMode.STD, isVoice = false)
        assertTrue(res.isError)
        assertEquals("Ungültige Eingabe", res.resultText)
    }

    @Test
    fun `ungueltige Operatorfolge sprache`() {
        val res = engine.evaluate("5 + * 3", CalcMode.STD, isVoice = true)
        assertTrue(res.isError)
        assertEquals("Nicht verstanden", res.resultText)
    }

    @Test
    fun `gueltiger Ausdruck kein Fehler`() {
        val res = engine.evaluate("2+3", CalcMode.STD)
        assertFalse(res.isError)
        assertEquals(5.0, res.numericValue!!, 1e-9)
    }
}
