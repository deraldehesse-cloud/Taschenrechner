package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuersummeTest {

    @Test
    fun `summiert Ziffern und ignoriert Vorzeichen und Dezimaltrenner`() {
        assertEquals(10.0, quersumme(1234.0), 0.0)
        assertEquals(18.0, quersumme(1462.5), 0.0)
        assertEquals(6.0, quersumme(-42.0), 0.0)
        assertEquals(0.0, quersumme(0.0), 0.0)
        assertEquals(0.0, quersumme(-0.0), 0.0)
        assertEquals(6.0, quersumme(0.123), 0.0)
    }

    @Test
    fun `wissenschaftliche Notation wird dezimal aufgeloest`() {
        assertEquals(1.0, quersumme(1e20), 0.0)
        assertEquals(6.0, quersumme(1.23e-7), 0.0)
        assertEquals(6.0, quersumme(-1.5e15), 0.0)
    }

    @Test
    fun `Gleitkomma-Rauschen wird nicht mitgezaehlt`() {
        assertEquals(3.0, quersumme(0.1 + 0.2), 0.0)
    }

    @Test(expected = ArithmeticException::class)
    fun `NaN wirft`() {
        quersumme(Double.NaN)
    }

    @Test(expected = ArithmeticException::class)
    fun `unendlich wirft`() {
        quersumme(Double.POSITIVE_INFINITY)
    }

    @Test
    fun `Engine meldet bestehende Fehlermeldungen`() {
        val engine = CalculatorEngine()
        val inf = engine.evaluate("quersumme(10^400)", CalcMode.SCI)
        assertTrue(inf.isError)
        assertEquals("Ergebnis zu groß", inf.resultText)

        val ok = engine.evaluate("quersumme(1462,5)", CalcMode.SCI)
        assertEquals(18.0, ok.numericValue!!, 0.0)
    }

    @Test
    fun `quersumme ist als Variablenname reserviert`() {
        val engine = CalculatorEngine()
        engine.evaluate("quersumme = 5", CalcMode.VAR)
        assertTrue(!engine.getVariables().containsKey("quersumme"))
    }
}
