package de.voicecalc.engine

import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

/**
 * Datengetriebener englischer Sprach-/Parser-Korpus sowie Tests für
 * englische Fehlermeldungen, Zahlenformat, Einheiten, Zuweisung und Sprachbefehle.
 */
class EnglishVoiceParserTest {

    private data class Case(
        val input: String,
        val mode: CalcMode,
        val expected: Double,
        val voice: Boolean = true,
        val setup: ((CalculatorEngine) -> Unit)? = null
    )

    private fun ans(value: Double): (CalculatorEngine) -> Unit =
        { it.restoreVariables(mapOf("ans" to value)) }

    private fun newEnglishEngine(): CalculatorEngine =
        CalculatorEngine().apply { language = AppLanguage.EN }

    private val cases: List<Case> = listOf(
        // Tausenderkommas & Dezimalpunkte
        Case("1.125 times 2", CalcMode.STD, 2.25),
        Case("1,000 plus 500", CalcMode.STD, 1500.0),
        Case("1,000,000 divided by 1,000", CalcMode.STD, 1000.0),
        Case("two point five plus three point one four", CalcMode.STD, 5.64),
        Case("2 point 5 times 4", CalcMode.STD, 10.0),
        Case("negative 5 plus 12", CalcMode.STD, 7.0),

        // Füllwörter, Währung, Trailing equals
        Case("what is 5 times 5?", CalcMode.STD, 25.0),
        Case("what's 10 plus 4", CalcMode.STD, 14.0),
        Case("whats 8 minus 3", CalcMode.STD, 5.0),
        Case("how much is 6 times 7 please", CalcMode.STD, 42.0),
        Case("how much are 3 plus 9?", CalcMode.STD, 12.0),
        Case("calculate \$19.99 times 2", CalcMode.STD, 39.98),
        Case("compute 50 dollars minus 15 dollars", CalcMode.STD, 35.0),
        Case("um 8 plus uh 2 is equal to =", CalcMode.STD, 10.0),

        // Zahlwörter
        Case("twenty five plus thirty-two", CalcMode.STD, 57.0),
        Case("a hundred minus nineteen", CalcMode.STD, 81.0),
        Case("two hundred and five plus 2 hundred", CalcMode.STD, 405.0),
        Case("three thousand two hundred and fifty divided by 10", CalcMode.STD, 325.0),
        Case("zero plus twelve", CalcMode.STD, 12.0),

        // Potenzen
        Case("two raised to the power of ten", CalcMode.STD, 1024.0),
        Case("3 to the power of 4", CalcMode.STD, 81.0),
        Case("2 to the power 5", CalcMode.STD, 32.0),
        Case("5 to the second power", CalcMode.STD, 25.0),
        Case("2 to the third power", CalcMode.STD, 8.0),
        Case("2 to the fourth power", CalcMode.STD, 16.0),
        Case("2 to the fifth power", CalcMode.STD, 32.0),
        Case("7 squared", CalcMode.STD, 49.0),
        Case("3 cubed", CalcMode.STD, 27.0),
        Case("square of that", CalcMode.STD, 36.0, setup = ans(6.0)),
        Case("cube of that", CalcMode.STD, 27.0, setup = ans(3.0)),

        // Brüche
        Case("what is three quarters of 8", CalcMode.STD, 6.0),
        Case("three-quarters of 12", CalcMode.STD, 9.0),
        Case("2 and a half times 4", CalcMode.STD, 10.0),
        Case("2 and one half of 10", CalcMode.STD, 25.0),
        Case("2 and 3 quarters plus 0.25", CalcMode.STD, 3.0),
        Case("a half plus half", CalcMode.STD, 1.0),
        Case("one half divided by 3/5", CalcMode.STD, 5.0 / 6.0),
        Case("two thirds of 9", CalcMode.STD, 6.0),
        Case("three fifths times 10", CalcMode.STD, 6.0),
        Case("five sixths times 12", CalcMode.STD, 10.0),
        Case("two sevenths times 7", CalcMode.STD, 2.0),
        Case("three eighths times 8", CalcMode.STD, 3.0),
        Case("four ninths times 9", CalcMode.STD, 4.0),
        Case("seven tenths times 10", CalcMode.STD, 7.0),
        Case("three quarters from that", CalcMode.STD, 15.0, setup = ans(20.0)),

        // Satz-Operationen
        Case("subtract 5 from that", CalcMode.STD, 7.0, setup = ans(12.0)),
        Case("take 2 plus 3 from 10", CalcMode.STD, 5.0),
        Case("subtract 19 percent from 100", CalcMode.STD, 81.0),
        Case("add 7 to 13", CalcMode.STD, 20.0),
        Case("multiply 6 by 7", CalcMode.STD, 42.0),
        Case("divide 10 plus 2 by 3 plus 1", CalcMode.STD, 3.0),

        // Prozent
        Case("20 percent of that", CalcMode.STD, 40.0, setup = ans(200.0)),
        Case("10 % of 250", CalcMode.STD, 25.0),
        Case("100 minus 19 percent", CalcMode.STD, 81.0),
        Case("20 per cent from that", CalcMode.STD, 10.0, setup = ans(50.0)),

        // Funktionen & Grad
        Case("the square root of 144", CalcMode.SCI, 12.0),
        Case("root of 81", CalcMode.SCI, 9.0),
        Case("digit sum of that", CalcMode.STD, 18.0, setup = ans(1462.5)),
        Case("sum of digits of 1234", CalcMode.STD, 10.0),
        Case("natural logarithm of 1", CalcMode.SCI, 0.0),
        Case("logarithm of 1000", CalcMode.SCI, 3.0),
        Case("sine of 30 degrees", CalcMode.SCI, 0.5),
        Case("cosine of 60 degrees", CalcMode.SCI, 0.5),
        Case("tangent of 45 degrees", CalcMode.SCI, 1.0),

        // Bezüge, Operatoren, Klammern, Bit-Operationen
        Case("and that times 2", CalcMode.STD, 20.0, setup = ans(10.0)),
        Case("the result plus 5", CalcMode.STD, 15.0, setup = ans(10.0)),
        Case("the answer divided by 2", CalcMode.STD, 5.0, setup = ans(10.0)),
        Case("last result minus 3", CalcMode.STD, 7.0, setup = ans(10.0)),
        Case("last answer multiplied by 4", CalcMode.STD, 20.0, setup = ans(5.0)),
        Case("open parenthesis 2 plus 3 close parenthesis times 4", CalcMode.STD, 20.0),
        Case("open bracket 10 minus 2 close bracket over 4", CalcMode.STD, 2.0),
        Case("12 bitwise and 7", CalcMode.STD, 4.0),
        Case("12 bitwise or 3", CalcMode.STD, 15.0),
        Case("5 bitwise xor 3", CalcMode.STD, 6.0),
        Case("5 and 3", CalcMode.PROG, 1.0),
        Case("5 or 2", CalcMode.PROG, 7.0),

        // Erweiterte Alltagssprache (point oh, Ordinal-Potenzen, take away, double/twice, pie, Korpus-Absicherung)
        Case("7 squared equals", CalcMode.STD, 49.0),
        Case("7 squared is", CalcMode.STD, 49.0),
        Case("1,000 plus 1.5", CalcMode.STD, 1001.5),
        Case("point five plus 1", CalcMode.STD, 1.5),
        Case("three point oh five", CalcMode.STD, 3.05),
        Case("point oh five times 100", CalcMode.STD, 5.0),
        Case("three halves", CalcMode.STD, 1.5),
        Case("three over four", CalcMode.STD, 0.75),
        Case("2 to the 8th", CalcMode.STD, 256.0),
        Case("2 to the 3rd", CalcMode.STD, 8.0),
        Case("5 to the 2nd", CalcMode.STD, 25.0),
        Case("2 to the eighth", CalcMode.STD, 256.0),
        Case("2 to the 10th power", CalcMode.STD, 1024.0),
        Case("2 raised to the 8th", CalcMode.STD, 256.0),
        Case("10 take away 3", CalcMode.STD, 7.0),
        Case("subtract 3 from 10", CalcMode.STD, 7.0),
        Case("a hundred plus 1", CalcMode.STD, 101.0),
        Case("a thousand minus 1", CalcMode.STD, 999.0),
        Case("half of 50", CalcMode.STD, 25.0),
        Case("double 25", CalcMode.STD, 50.0),
        Case("twice 25", CalcMode.STD, 50.0),
        Case("10 plus double 5", CalcMode.STD, 20.0),
        Case("double that", CalcMode.STD, 12.0, setup = ans(6.0)),
        Case("2 times pie", CalcMode.STD, 2.0 * PI)
    )

    @Test
    fun `englischer korpus mindestens 35 faelle`() {
        assertTrue("Korpus zu klein: ${cases.size}", cases.size >= 35)
        for (case in cases) {
            val engine = newEnglishEngine()
            case.setup?.invoke(engine)
            val res = engine.evaluate(case.input, case.mode, isVoice = case.voice)
            assertFalse(
                "Eingabe=\"${case.input}\" resultText=\"${res.resultText}\"",
                res.isError
            )
            assertEquals(
                "Eingabe=\"${case.input}\" resultText=\"${res.resultText}\"",
                case.expected,
                res.numericValue!!,
                1e-6
            )
        }
    }

    @Test
    fun `nacktes and und or im STD modus schlagen fehl`() {
        val engine = newEnglishEngine()
        val andRes = engine.evaluate("5 and 3", CalcMode.STD, isVoice = true)
        assertTrue("5 and 3 sollte im STD-Modus Fehler liefern", andRes.isError)
        assertEquals("Not understood", andRes.resultText)

        val orRes = engine.evaluate("5 or 3", CalcMode.STD, isVoice = true)
        assertTrue("5 or 3 sollte im STD-Modus Fehler liefern", orRes.isError)
        assertEquals("Not understood", orRes.resultText)
    }

    @Test
    fun `englische fehlermeldungen werden uebersetzt`() {
        val engine = newEnglishEngine()

        val divZero = engine.evaluate("10 / 0", CalcMode.STD, isVoice = false)
        assertTrue(divZero.isError)
        assertEquals("Cannot divide by 0", divZero.resultText)

        val unclosed = engine.evaluate("1 + 2)", CalcMode.STD, isVoice = false)
        assertTrue(unclosed.isError)
        assertEquals("Unclosed parenthesis", unclosed.resultText)

        val negSqrt = engine.evaluate("sqrt(-4)", CalcMode.SCI, isVoice = false)
        assertTrue(negSqrt.isError)
        assertEquals("Root of negative number", negSqrt.resultText)

        val logZero = engine.evaluate("log(0)", CalcMode.SCI, isVoice = false)
        assertTrue(logZero.isError)
        assertEquals("Logarithm undefined", logZero.resultText)

        val overflow = engine.evaluate("10 ^ 400", CalcMode.STD, isVoice = false)
        assertTrue(overflow.isError)
        assertEquals("Result too large", overflow.resultText)

        val unknownVar = engine.evaluate("foo + 1", CalcMode.VAR, isVoice = false)
        assertTrue(unknownVar.isError)
        assertEquals("Unknown variable: foo", unknownVar.resultText)

        val invalidText = engine.evaluate("+++", CalcMode.STD, isVoice = false)
        assertTrue(invalidText.isError)
        assertEquals("Invalid input", invalidText.resultText)

        val unknownVoice = engine.evaluate("flurb blorb", CalcMode.STD, isVoice = true)
        assertTrue(unknownVoice.isError)
        assertEquals("Not understood", unknownVoice.resultText)

        val emptyCandidates = engine.evaluateCandidates(emptyList(), CalcMode.STD)
        assertTrue(emptyCandidates.result.isError)
        assertEquals("Not understood", emptyCandidates.result.resultText)
    }

    @Test
    fun `dezimalpunkt und FRAC ausgabe auf englisch`() {
        val engine = newEnglishEngine()
        val res = engine.evaluate("5 divided by 2", CalcMode.STD, isVoice = true)
        assertFalse(res.isError)
        assertEquals("2.5", res.resultText)
        assertEquals(2.5, res.numericValue!!, 1e-6)
        assertEquals("FRAC: 5/2", res.secondaryReadout)
    }

    @Test
    fun `ausgabe direktiven bruch hex binaer auf englisch`() {
        val engine = newEnglishEngine()

        val frac = engine.evaluate("three quarters plus one eighth as a fraction", CalcMode.STD, isVoice = true)
        assertFalse(frac.isError)
        assertEquals("7/8", frac.resultText)
        assertTrue(frac.isFractionDisplay)

        val hex = engine.evaluate("255 to hexadecimal", CalcMode.PROG, isVoice = true)
        assertFalse(hex.isError)
        assertEquals("0xFF", hex.resultText)

        val bin = engine.evaluate("10 as binary", CalcMode.PROG, isVoice = true)
        assertFalse(bin.isError)
        assertEquals("0b1010", bin.resultText)
    }

    @Test
    fun `einheiten umrechnung auf englisch mit dezimalpunkt`() {
        val engine = newEnglishEngine()

        val inchesToMm = engine.evaluate("3.5 inches to millimeters", CalcMode.UNIT, isVoice = true)
        assertFalse(inchesToMm.isError)
        assertEquals("88.9 mm", inchesToMm.resultText)
        assertEquals(88.9, inchesToMm.numericValue!!, 0.001)

        val cToF = engine.evaluate("22 degrees celsius to fahrenheit", CalcMode.UNIT, isVoice = true)
        assertFalse(cToF.isError)
        assertEquals("71.6 °F", cToF.resultText)
        assertEquals(71.6, cToF.numericValue!!, 0.001)

        val kgToG = engine.evaluate("2.5 kilograms into grams", CalcMode.UNIT, isVoice = true)
        assertFalse(kgToG.isError)
        assertEquals("2500 g", kgToG.resultText)
        assertEquals(2500.0, kgToG.numericValue!!, 0.001)

        val footToMeters = engine.evaluate("10 foot to meters", CalcMode.UNIT, isVoice = true)
        assertFalse(footToMeters.isError)
        assertEquals("3.048 m", footToMeters.resultText)
        assertEquals(3.048, footToMeters.numericValue!!, 0.001)

        val tbToGb = engine.evaluate("2 terabytes to gigabytes", CalcMode.UNIT, isVoice = true)
        assertFalse(tbToGb.isError)
        assertEquals("2048 GB", tbToGb.resultText)
        assertEquals(2048.0, tbToGb.numericValue!!, 0.001)
    }

    @Test
    fun `variablen zuweisung auf englisch`() {
        val engine = newEnglishEngine()

        val setX = engine.evaluate("set x to 15", CalcMode.VAR, isVoice = true)
        assertFalse(setX.isError)
        assertEquals(15.0, setX.numericValue!!, 1e-6)
        assertEquals("Stored: x = 15", setX.secondaryReadout)

        val useX = engine.evaluate("x times 2 plus 5", CalcMode.VAR, isVoice = true)
        assertFalse(useX.isError)
        assertEquals(35.0, useX.numericValue!!, 1e-6)

        val storeY = engine.evaluate("store y as 10", CalcMode.VAR, isVoice = true)
        assertFalse(storeY.isError)
        assertEquals(10.0, storeY.numericValue!!, 1e-6)

        val saveZ = engine.evaluate("save z equal to 4", CalcMode.VAR, isVoice = true)
        assertFalse(saveZ.isError)
        assertEquals(4.0, saveZ.numericValue!!, 1e-6)

        val wEquals = engine.evaluate("w equals 7", CalcMode.VAR, isVoice = true)
        assertFalse(wEquals.isError)
        assertEquals(7.0, wEquals.numericValue!!, 1e-6)
    }

    @Test
    fun `displayExpression auf englisch erneut auswertbar`() {
        val engine = newEnglishEngine()

        val digitSum = engine.evaluate("digit sum of 1234", CalcMode.STD, isVoice = true)
        assertFalse(digitSum.isError)
        assertTrue(
            "Erwartet 'digit sum' in displayExpression, war: ${digitSum.displayExpression}",
            digitSum.displayExpression.contains("digit sum")
        )
        assertFalse(digitSum.displayExpression.contains("quersumme"))
        val reEvalDigitSum = engine.evaluate(digitSum.displayExpression, CalcMode.STD, isVoice = false)
        assertFalse(reEvalDigitSum.isError)
        assertEquals(10.0, reEvalDigitSum.numericValue!!, 1e-6)

        val div = engine.evaluate("5 divided by 2", CalcMode.STD, isVoice = true)
        assertFalse(div.isError)
        val reEvalDiv = engine.evaluate(div.displayExpression, CalcMode.STD, isVoice = false)
        assertFalse(reEvalDiv.isError)
        assertEquals(2.5, reEvalDiv.numericValue!!, 1e-6)

        val frac = engine.evaluate("what is three quarters of 8", CalcMode.STD, isVoice = true)
        assertFalse(frac.isError)
        val reEvalFrac = engine.evaluate(frac.displayExpression, CalcMode.STD, isVoice = false)
        assertFalse(reEvalFrac.isError)
        assertEquals(6.0, reEvalFrac.numericValue!!, 1e-6)
    }

    @Test
    fun `parseVoiceCommand fuer DE und EN`() {
        // DE
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("stopp", AppLanguage.DE))
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("Stop", AppLanguage.DE))
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("pause", AppLanguage.DE))
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("Aufhören", AppLanguage.DE))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("löschen", AppLanguage.DE))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("alles löschen", AppLanguage.DE))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("reset", AppLanguage.DE))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("AC", AppLanguage.DE))
        assertEquals(VoiceCommand.CLEAR_HISTORY, parseVoiceCommand("verlauf löschen", AppLanguage.DE))
        assertEquals(VoiceCommand.CLEAR_HISTORY, parseVoiceCommand("Historie löschen", AppLanguage.DE))
        assertNull(parseVoiceCommand("clear", AppLanguage.DE))
        assertNull(parseVoiceCommand("2 plus 2", AppLanguage.DE))

        // EN
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("stop", AppLanguage.EN))
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("Pause", AppLanguage.EN))
        assertEquals(VoiceCommand.STOP, parseVoiceCommand("stop listening", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("clear", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("clear all", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("delete", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("reset", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR, parseVoiceCommand("ac", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR_HISTORY, parseVoiceCommand("clear history", AppLanguage.EN))
        assertEquals(VoiceCommand.CLEAR_HISTORY, parseVoiceCommand("Delete History", AppLanguage.EN))
        assertNull(parseVoiceCommand("stopp", AppLanguage.EN))
        assertNull(parseVoiceCommand("2 plus 2", AppLanguage.EN))
        assertNull(parseVoiceCommand("   ", AppLanguage.EN))
    }
}
