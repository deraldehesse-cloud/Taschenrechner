package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Datengetriebener Sprach-/Parser-Korpus.
 * Triple: Eingabe, Modus, erwarteter Wert — isVoice=true außer wo vermerkt.
 */
class VoiceParserCorpusTest {

    private data class Case(
        val input: String,
        val mode: CalcMode,
        val expected: Double,
        val voice: Boolean = true,
        val setup: ((CalculatorEngine) -> Unit)? = null
    )

    private val cases: List<Case> = listOf(
        // Wort/Misch
        Case("acht mal acht", CalcMode.STD, 64.0),
        Case("8 komma 5 plus 2", CalcMode.STD, 10.5),
        Case("100 minus 19 prozent", CalcMode.STD, 81.0),
        Case("wurzel aus 16", CalcMode.SCI, 4.0),
        Case("2 hoch 3", CalcMode.STD, 8.0),
        Case("ein halb plus 0,5", CalcMode.STD, 1.0),
        Case("drei viertel mal 8", CalcMode.STD, 6.0),
        Case("zwölf durch drei", CalcMode.STD, 4.0),
        Case("zwanzig minus fünf", CalcMode.STD, 15.0),
        Case("sieben plus acht", CalcMode.STD, 15.0),
        Case("neun mal neun", CalcMode.STD, 81.0),

        // Füllwörter
        Case("was ist 5 mal 5", CalcMode.STD, 25.0),
        Case("rechne 12 durch 4", CalcMode.STD, 3.0),
        Case("ähm 8 plus 2", CalcMode.STD, 10.0),
        Case("äh 3 mal 3", CalcMode.STD, 9.0),
        Case("bitte 10 minus 3", CalcMode.STD, 7.0),
        Case("wie viel ist 9 mal 9", CalcMode.STD, 81.0),
        Case("wieviel ist 6 plus 6", CalcMode.STD, 12.0),
        Case("berechne 7 mal 6", CalcMode.STD, 42.0),
        Case("was ergibt 2 plus 2", CalcMode.STD, 4.0),
        Case("5 mal 5 bitte", CalcMode.STD, 25.0),
        Case("was ist 5 mal 5?", CalcMode.STD, 25.0),

        // Android-STT
        Case("8 x 8", CalcMode.STD, 64.0),
        Case("8 X 8", CalcMode.STD, 64.0),
        Case("8 : 2", CalcMode.STD, 4.0),
        Case("8 – 2", CalcMode.STD, 6.0),
        Case("8 − 2", CalcMode.STD, 6.0),
        Case("8 × 2", CalcMode.STD, 16.0),
        Case("8 ÷ 2", CalcMode.STD, 4.0),
        Case("1.000 + 500", CalcMode.STD, 1500.0),
        Case("12.500 / 5", CalcMode.STD, 2500.0),
        Case("1.000.000 / 1.000", CalcMode.STD, 1000.0),
        Case("5 € + 3 €", CalcMode.STD, 8.0),
        Case("19,99 Euro mal 2", CalcMode.STD, 39.98),
        Case("19,99 € mal 2", CalcMode.STD, 39.98),
        Case("2,5 + 2,5", CalcMode.STD, 5.0),
        Case("10 % von 200", CalcMode.STD, 20.0),
        Case("3 Mal 4", CalcMode.STD, 12.0),
        Case("Acht Plus Zwei", CalcMode.STD, 10.0),

        // Regression (isVoice=false wo sinnvoll)
        Case("0x1F + 1", CalcMode.PROG, 32.0, voice = false),
        Case(
            "x + 5",
            CalcMode.VAR,
            20.0,
            voice = false,
            setup = { it.evaluate("Setze x gleich 15", CalcMode.VAR, isVoice = true) }
        ),
        Case(
            "x mal 4",
            CalcMode.VAR,
            60.0,
            voice = true,
            setup = { it.evaluate("Setze x gleich 15", CalcMode.VAR, isVoice = true) }
        ),
        Case("1.5 + 1", CalcMode.STD, 2.5, voice = false),
        Case("sin(30", CalcMode.SCI, 0.5, voice = false),

        // Extra-Abdeckung ≥50
        Case("mal eben 4 plus 4", CalcMode.STD, 8.0),
        Case("wie viel sind 2 plus 2", CalcMode.STD, 4.0),
        Case("öhm 9 minus 1", CalcMode.STD, 8.0),
        Case("halb plus halb", CalcMode.STD, 1.0),
        Case("viertel mal 8", CalcMode.STD, 2.0),
        Case("5 Euro + 3 euro", CalcMode.STD, 8.0, voice = false),
        Case("4 + 4 =", CalcMode.STD, 8.0),
        Case("6 durch 2", CalcMode.STD, 3.0),
        Case("elf plus eins", CalcMode.STD, 12.0),
        Case("zehn mal zehn", CalcMode.STD, 100.0),

        // v1.2.4: Quersumme & Bezugswörter "daraus"/"davon" auf ans
        Case("die Quersumme daraus", CalcMode.STD, 18.0, setup = ans(1462.5)),
        Case("quersumme daraus", CalcMode.STD, 18.0, setup = ans(1462.5)),
        Case("Quersumme davon", CalcMode.STD, 6.0, setup = ans(-42.0)),
        Case("quersumme von 1234", CalcMode.STD, 10.0),
        Case("Quersumme aus 1462,5", CalcMode.STD, 18.0),
        Case("die Quersumme von 1234", CalcMode.STD, 10.0),
        Case("die Quersumme von zwölf", CalcMode.STD, 3.0),
        Case("quersumme von 1234 plus 1", CalcMode.STD, 11.0),
        Case("quersumme(1234)", CalcMode.STD, 10.0, voice = false),
        Case("quersumme(-42)", CalcMode.STD, 6.0, voice = false),
        Case("die wurzel daraus", CalcMode.SCI, 4.0, setup = ans(16.0)),
        Case("wurzel davon", CalcMode.SCI, 3.0, setup = ans(9.0)),
        Case("die Quadratwurzel daraus", CalcMode.SCI, 5.0, setup = ans(25.0)),
        Case("die wurzel aus 16", CalcMode.SCI, 4.0),
        Case("wurzel von 81", CalcMode.SCI, 9.0),
        Case("der Logarithmus davon", CalcMode.SCI, 3.0, setup = ans(1000.0)),
        Case("daraus mal 2", CalcMode.STD, 20.0, setup = ans(10.0)),
        Case("davon 20 Prozent", CalcMode.STD, 40.0, setup = ans(200.0)),

        // Trailing =/gleich und Quadrat/Kubik/²
        Case("7 hoch 2 =", CalcMode.STD, 49.0),
        Case("7 hoch 2=", CalcMode.STD, 49.0),
        Case("sieben Quadrat ist gleich", CalcMode.STD, 49.0),
        Case("sieben Quadrat", CalcMode.STD, 49.0),
        Case("5 mal 5 gleich", CalcMode.STD, 25.0),
        Case("5 mal 5 ist gleich =", CalcMode.STD, 25.0),
        Case("5 zum Quadrat", CalcMode.STD, 25.0),
        Case("3 kubik", CalcMode.STD, 27.0),
        Case("7²", CalcMode.STD, 49.0),
        Case("2 plus 3 quadrat", CalcMode.STD, 11.0),
        Case("das Quadrat daraus", CalcMode.STD, 36.0, setup = ans(6.0)),
        Case("ans quadrat", CalcMode.STD, 36.0, setup = ans(6.0)),
        Case("das Quadrat davon", CalcMode.STD, 36.0, setup = ans(6.0)),
        Case("Quadratwurzel aus 16 ist gleich", CalcMode.SCI, 4.0),
        Case("setze x gleich 5", CalcMode.VAR, 5.0),
        Case("x = 5", CalcMode.VAR, 5.0),
        Case("setze x gleich 5 ist gleich", CalcMode.VAR, 5.0),

        // Allgemeine deutsche Brüche & Bruch-Division
        Case("drei halbe mal 5/6 x 9/8", CalcMode.STD, 1.40625),
        Case("einhalb geteilt durch 3/5 + 7/9 x 22", CalcMode.STD, 5.0 / 6.0 + 154.0 / 9.0),
        Case("anderthalb mal 2", CalcMode.STD, 3.0),
        Case("eineinhalb plus 0,5", CalcMode.STD, 2.0),
        Case("zweieinhalb mal 4", CalcMode.STD, 10.0),
        Case("dreiviertel mal 8", CalcMode.STD, 6.0),
        Case("ein drittel mal 9", CalcMode.STD, 3.0),
        Case("zwei drittel mal 9", CalcMode.STD, 6.0),
        Case("zwei fünftel mal 10", CalcMode.STD, 4.0),
        Case("fünf sechstel mal 12", CalcMode.STD, 10.0),
        Case("drei siebtel mal 14", CalcMode.STD, 6.0),
        Case("zwei siebentel mal 7", CalcMode.STD, 2.0),
        Case("fünf achtel mal 8", CalcMode.STD, 5.0),
        Case("vier neuntel mal 9", CalcMode.STD, 4.0),
        Case("sieben zehntel mal 10", CalcMode.STD, 7.0),
        Case("15 halbe", CalcMode.STD, 7.5),
        Case("drei viertel von 8", CalcMode.STD, 6.0)
    )

    private fun ans(value: Double): (CalculatorEngine) -> Unit =
        { it.restoreVariables(mapOf("ans" to value)) }

    @Test
    fun `korpus mindestens 50 faelle`() {
        assertTrue("Korpus zu klein: ${cases.size}", cases.size >= 50)
        for (case in cases) {
            val engine = CalculatorEngine()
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
    fun `evaluateCandidates waehlt 8 durch 2`() {
        val engine = CalculatorEngine()
        val picked = engine.evaluateCandidates(listOf("8 2", "8 / 2", "82"), CalcMode.STD)
        assertFalse(
            "Eingabe=[8 2, 8 / 2, 82] resultText=\"${picked.result.resultText}\"",
            picked.result.isError
        )
        assertEquals("8 / 2", picked.chosen)
        assertEquals(
            "Eingabe=[8 2, 8 / 2, 82] resultText=\"${picked.result.resultText}\"",
            4.0,
            picked.result.numericValue!!,
            1e-6
        )
    }

    @Test
    fun `setze x gleich 5 speichert variable x`() {
        val engine = CalculatorEngine()
        val assign = engine.evaluate("setze x gleich 5", CalcMode.VAR, isVoice = true)
        assertFalse(
            "Zuweisung fehlgeschlagen: resultText=\"${assign.resultText}\"",
            assign.isError
        )
        assertEquals(5.0, assign.numericValue!!, 1e-6)

        val followUp = engine.evaluate("x plus 1", CalcMode.VAR, isVoice = true)
        assertFalse(
            "Folgerechnung fehlgeschlagen: resultText=\"${followUp.resultText}\"",
            followUp.isError
        )
        assertEquals(6.0, followUp.numericValue!!, 1e-6)
    }
}
