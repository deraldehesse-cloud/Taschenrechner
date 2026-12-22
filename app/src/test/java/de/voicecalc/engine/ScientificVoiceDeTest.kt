package de.voicecalc.engine

import org.junit.Assert.assertEquals
import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.fail
import org.junit.Test
import kotlin.math.E
import kotlin.math.abs

/** v1.3.2: deutsche Spracheingabe für Wurzeln, Bruchexponenten und SCI-Funktionen. */
class ScientificVoiceDeTest {
    @Test
    fun `eigene Variable betrag hat Vorrang vor der Funktion`() {
        val engine = CalculatorEngine()
        engine.evaluate("setze betrag gleich 100", CalcMode.STD, isVoice = true)
        assertEquals(119.0, engine.evaluate("betrag mal 1,19", CalcMode.STD, isVoice = true).numericValue!!, 1e-9)
        assertEquals(5.0, engine.evaluate("betrag von -5", CalcMode.STD, isVoice = true).numericValue!!, 1e-9)
    }

    @Test
    fun `kompakter Bruch hinter Umkehrfunktion`() {
        val engine = CalculatorEngine()
        assertEquals(30.0, engine.evaluate("arkussinus von 1/2", CalcMode.SCI, isVoice = true).numericValue!!, 1e-9)
        assertEquals(60.0, engine.evaluate("arkuskosinus von 1/2", CalcMode.SCI, isVoice = true).numericValue!!, 1e-9)
        assertEquals(0.5, engine.evaluate("betrag von -1/2", CalcMode.SCI, isVoice = true).numericValue!!, 1e-9)
    }


    private fun voice(vararg cases: SciCase) =
        checkSciCases(cases.toList(), AppLanguage.DE, voice = true)

    @Test
    fun `n-te Wurzeln`() = voice(
        SciCase("Kubikwurzel aus 27", 3.0),
        SciCase("dritte Wurzel aus 27", 3.0),
        SciCase("3. Wurzel aus 27", 3.0),
        SciCase("4. wurzel aus 16", 2.0),
        SciCase("5. wurzel aus 32", 2.0),
        SciCase("die dritte wurzel aus minus 27", -3.0),
        SciCase("kubikwurzel aus 27 plus 1", 4.0),
        SciCase("3√27", 3.0),
        SciCase("3√ 27", 3.0),
        SciCase("2 + 3√27", 5.0),
        SciCase("die dritte wurzel daraus", 3.0, ans = 27.0),
        SciCase("kubikwurzel davon", 3.0, ans = 27.0),
        SciCase("dritte wurzel aus 1/8", 0.5)
    )

    @Test
    fun `zweite bis zehnte Wurzel`() {
        val ordinals = listOf(
            "zweite", "dritte", "vierte", "fünfte", "sechste", "siebte", "achte", "neunte", "zehnte"
        )
        val cases = ordinals.mapIndexed { i, word -> SciCase("$word wurzel aus ${1 shl (i + 2)}", 2.0) }
        checkSciCases(cases, AppLanguage.DE, voice = true)
    }

    @Test
    fun `Quadratwurzel und Kubik bleiben`() = voice(
        SciCase("wurzel aus 144", 12.0),
        SciCase("quadratwurzel aus 16", 4.0),
        SciCase("3 kubik", 27.0)
    )

    @Test
    fun `Bruchexponenten`() = voice(
        SciCase("27 hoch 1/3", 3.0),
        SciCase("8 hoch 2/3", 4.0),
        SciCase("16 hoch 1/4", 2.0),
        SciCase("16 hoch 3/4", 8.0),
        SciCase("8 hoch -1/3", 0.5),
        SciCase("8 hoch minus 1/3", 0.5),
        SciCase("27 hoch ein drittel", 3.0),
        SciCase("27^1/3", 3.0),
        SciCase("64 hoch 1/3", 4.0),
        SciCase("2 hoch 3 geteilt durch 4", 2.0),
        SciCase("2 hoch 8", 256.0),
        SciCase("10 geteilt durch 1/2", 20.0)
    )

    @Test
    fun `Arkusfunktionen`() = voice(
        SciCase("arcsin von 0,5", 30.0),
        SciCase("arkussinus von 0,5", 30.0),
        SciCase("arccos von 0,5", 60.0),
        SciCase("arkuskosinus von 0,5", 60.0),
        SciCase("arctan von 1", 45.0),
        SciCase("arkustangens von 1", 45.0)
    )

    @Test
    fun `ausdruecklich Grad gilt in DEG und RAD`() = voice(
        SciCase("sinus von 30 grad", 0.5),
        SciCase("sinus von 30 grad", 0.5, angle = AngleMode.RAD),
        SciCase("sinus von 30°", 0.5),
        SciCase("sinus von 30°", 0.5, angle = AngleMode.RAD)
    )

    @Test
    fun `Fakultaet Potenzen Betrag Modulo Kehrwert`() = voice(
        SciCase("5 Fakultät", 120.0),
        SciCase("fünf fakultät", 120.0),
        SciCase("fakultät von 5", 120.0),
        SciCase("e hoch 2", E * E),
        SciCase("10 hoch 6", 1_000_000.0),
        SciCase("Betrag von -5", 5.0),
        SciCase("betrag von minus 5", 5.0),
        SciCase("17 modulo 5", 2.0),
        SciCase("17 mod 5", 2.0),
        SciCase("Kehrwert von 4", 0.25),
        SciCase("kehrwert von 2/3", 1.5),
        SciCase("der kehrwert davon", 0.25, ans = 4.0)
    )

    @Test
    fun `displayExpression ist getippt erneut auswertbar`() = assertDisplayRoundTrip(
        AppLanguage.DE,
        listOf("dritte wurzel aus 27", "5 fakultät", "kehrwert von 4", "arcsin von 0,5", "17 modulo 5")
    )
}

/** Sprachergebnis → displayExpression getippt erneut auswerten → gleicher Wert. */
internal fun assertDisplayRoundTrip(language: AppLanguage, inputs: List<String>) {
    val failures = mutableListOf<String>()
    for (input in inputs) {
        val engine = CalculatorEngine()
        engine.language = language
        val spoken = engine.evaluate(input, CalcMode.SCI, isVoice = true)
        val spokenValue = spoken.numericValue
        if (spoken.isError || spokenValue == null) {
            failures.add("\"$input\": Sprache schlägt fehl (${spoken.resultText})")
            continue
        }
        val typedEngine = CalculatorEngine()
        typedEngine.language = language
        val typed = typedEngine.evaluate(spoken.displayExpression, CalcMode.SCI, isVoice = false)
        val typedValue = typed.numericValue
        if (typed.isError || typedValue == null || abs(typedValue - spokenValue) > 1e-9) {
            failures.add(
                "\"$input\": display=\"${spoken.displayExpression}\" ergibt ${typed.resultText}, erwartet $spokenValue"
            )
        }
    }
    if (failures.isNotEmpty()) fail(failures.joinToString("\n"))
}
