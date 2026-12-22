package de.voicecalc.engine

import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistorySumTest {

    @Test
    fun `trigger DE alle phrasen und tolerante normalisierung`() {
        val triggers = listOf(
            "addiere alles zusammen",
            "alles zusammenrechnen",
            "alles addieren",
            "addiere alles",
            "summe aller ergebnisse",
            "gesamtsumme",
            "Addiere Alles Zusammen",
            "GESAMTSUMME",
            "bitte addiere alles zusammen",
            "alles addieren bitte",
            "bitte die Gesamtsumme.",
            "die Summe aller Ergebnisse?",
            "addiere   alles   zusammen!",
            "Gesamtsumme ="
        )
        for (input in triggers) {
            assertEquals(
                "Erwartet SUM_HISTORY (DE) für \"$input\"",
                VoiceCommand.SUM_HISTORY,
                parseVoiceCommand(input, AppLanguage.DE)
            )
        }

        // Falsche Sprache -> null
        assertNull(parseVoiceCommand("add everything together", AppLanguage.DE))
        assertNull(parseVoiceCommand("add everything", AppLanguage.DE))
        assertNull(parseVoiceCommand("total of all", AppLanguage.DE))

        // Andere Befehle bleiben exakt
        assertNull(parseVoiceCommand("bitte stopp", AppLanguage.DE))
        assertNull(parseVoiceCommand("löschen.", AppLanguage.DE))
        assertNull(parseVoiceCommand("verlauf löschen bitte", AppLanguage.DE))
    }

    @Test
    fun `trigger EN alle phrasen und tolerante normalisierung`() {
        val triggers = listOf(
            "add everything together",
            "add everything",
            "add all together",
            "sum all results",
            "total of all",
            "Add Everything Together",
            "TOTAL OF ALL",
            "please add everything",
            "add all together please",
            "please the total of all.",
            "the sum all results?",
            "add   everything   together!",
            "total of all ="
        )
        for (input in triggers) {
            assertEquals(
                "Erwartet SUM_HISTORY (EN) für \"$input\"",
                VoiceCommand.SUM_HISTORY,
                parseVoiceCommand(input, AppLanguage.EN)
            )
        }

        // Falsche Sprache -> null
        assertNull(parseVoiceCommand("addiere alles zusammen", AppLanguage.EN))
        assertNull(parseVoiceCommand("gesamtsumme", AppLanguage.EN))
        assertNull(parseVoiceCommand("alles addieren", AppLanguage.EN))

        // Andere Befehle bleiben exakt
        assertNull(parseVoiceCommand("please stop", AppLanguage.EN))
        assertNull(parseVoiceCommand("clear.", AppLanguage.EN))
        assertNull(parseVoiceCommand("clear history please", AppLanguage.EN))
    }

    @Test
    fun `einfache summe und verkettung`() {
        val engine = CalculatorEngine()
        val res = engine.sumHistory(listOf(2.0, 1.0))
        assertFalse(res.isError)
        assertEquals("2 + 1", res.displayExpression)
        assertEquals("3", res.resultText)
        assertEquals(3.0, res.numericValue!!, 1e-9)
    }

    @Test
    fun `negative werte formatierung und summe`() {
        val engine = CalculatorEngine()

        val firstNeg = engine.sumHistory(listOf(-3.0, 5.0, -2.0))
        assertFalse(firstNeg.isError)
        assertEquals("-3 + 5 - 2", firstNeg.displayExpression)
        assertEquals("0", firstNeg.resultText)
        assertEquals(0.0, firstNeg.numericValue!!, 1e-9)

        val singleNeg = engine.sumHistory(listOf(-3.0))
        assertFalse(singleNeg.isError)
        assertEquals("-3", singleNeg.displayExpression)
        assertEquals("-3", singleNeg.resultText)
        assertEquals(-3.0, singleNeg.numericValue!!, 1e-9)

        val posThenNeg = engine.sumHistory(listOf(10.0, -4.0))
        assertFalse(posThenNeg.isError)
        assertEquals("10 - 4", posThenNeg.displayExpression)
        assertEquals("6", posThenNeg.resultText)
        assertEquals(6.0, posThenNeg.numericValue!!, 1e-9)
    }

    @Test
    fun `dezimalwerte ohne gleitkommarauschen in DE und EN`() {
        val deEngine = CalculatorEngine().apply { language = AppLanguage.DE }
        val deRes = deEngine.sumHistory(listOf(0.1, 0.2))
        assertFalse(deRes.isError)
        assertEquals("0,1 + 0,2", deRes.displayExpression)
        assertEquals("0,3", deRes.resultText)
        assertEquals(0.3, deRes.numericValue!!, 1e-12)

        val enEngine = CalculatorEngine().apply { language = AppLanguage.EN }
        val enRes = enEngine.sumHistory(listOf(0.1, 0.2))
        assertFalse(enRes.isError)
        assertEquals("0.1 + 0.2", enRes.displayExpression)
        assertEquals("0.3", enRes.resultText)
        assertEquals(0.3, enRes.numericValue!!, 1e-12)
    }

    @Test
    fun `null und nicht-endliche werte werden uebersprungen`() {
        val engine = CalculatorEngine()
        val res = engine.sumHistory(
            listOf(null, 2.0, Double.NaN, 3.5, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, null)
        )
        assertFalse(res.isError)
        assertEquals("2 + 3,5", res.displayExpression)
        assertEquals("5,5", res.resultText)
        assertEquals(5.5, res.numericValue!!, 1e-9)
    }

    @Test
    fun `fehlerfaelle leer nur null und ueberlauf in DE und EN`() {
        val deEngine = CalculatorEngine().apply { language = AppLanguage.DE }
        val enEngine = CalculatorEngine().apply { language = AppLanguage.EN }

        val emptyDe = deEngine.sumHistory(emptyList())
        assertTrue(emptyDe.isError)
        assertEquals("Verlauf ist leer", emptyDe.resultText)

        val emptyEn = enEngine.sumHistory(emptyList())
        assertTrue(emptyEn.isError)
        assertEquals("History is empty", emptyEn.resultText)

        val onlyNullDe = deEngine.sumHistory(listOf(null, Double.NaN, Double.POSITIVE_INFINITY))
        assertTrue(onlyNullDe.isError)
        assertEquals("Keine Zahlen im Verlauf", onlyNullDe.resultText)

        val onlyNullEn = enEngine.sumHistory(listOf(null, null))
        assertTrue(onlyNullEn.isError)
        assertEquals("No numbers in history", onlyNullEn.resultText)

        val overflowDe = deEngine.sumHistory(listOf(Double.MAX_VALUE, Double.MAX_VALUE))
        assertTrue(overflowDe.isError)
        assertEquals("Ergebnis zu groß", overflowDe.resultText)

        val overflowEn = enEngine.sumHistory(listOf(Double.MAX_VALUE, Double.MAX_VALUE))
        assertTrue(overflowEn.isError)
        assertEquals("Result too large", overflowEn.resultText)
    }

    @Test
    fun `ans wird nach summe aktualisiert und bleibt bei fehler unveraendert`() {
        val engine = CalculatorEngine()
        val sumRes = engine.sumHistory(listOf(2.0, 3.0))
        assertFalse(sumRes.isError)
        assertEquals(5.0, engine.lastAnswer, 1e-9)

        val followUp = engine.evaluate("ans * 4", CalcMode.STD, isVoice = false)
        assertFalse(followUp.isError)
        assertEquals(20.0, followUp.numericValue!!, 1e-9)

        // Fehler lassen ans unverändert (20.0)
        assertTrue(engine.sumHistory(emptyList()).isError)
        assertEquals(20.0, engine.lastAnswer, 1e-9)

        assertTrue(engine.sumHistory(listOf(null)).isError)
        assertEquals(20.0, engine.lastAnswer, 1e-9)

        assertTrue(engine.sumHistory(listOf(Double.MAX_VALUE, Double.MAX_VALUE)).isError)
        assertEquals(20.0, engine.lastAnswer, 1e-9)
        assertEquals(20.0, engine.getVariables()["ans"]!!, 1e-9)
    }

    @Test
    fun `displayExpression ist erneut auswertbar in DE und EN`() {
        val deEngine = CalculatorEngine().apply { language = AppLanguage.DE }
        val deSum = deEngine.sumHistory(listOf(-3.5, 10.0, -1.5))
        assertFalse(deSum.isError)
        val deReEval = deEngine.evaluate(deSum.displayExpression, CalcMode.STD, isVoice = false)
        assertFalse(deReEval.isError)
        assertEquals(5.0, deReEval.numericValue!!, 1e-9)

        val enEngine = CalculatorEngine().apply { language = AppLanguage.EN }
        val enSum = enEngine.sumHistory(listOf(0.1, 0.2, -0.05))
        assertFalse(enSum.isError)
        val enReEval = enEngine.evaluate(enSum.displayExpression, CalcMode.STD, isVoice = false)
        assertFalse(enReEval.isError)
        assertEquals(0.25, enReEval.numericValue!!, 1e-9)
    }
}
