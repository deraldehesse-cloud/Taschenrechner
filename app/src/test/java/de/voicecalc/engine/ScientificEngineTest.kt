package de.voicecalc.engine

import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** Tabellen-Fall: genau eines von [expected] und [error] ist gesetzt. */
internal data class SciCase(
    val input: String,
    val expected: Double? = null,
    val error: String? = null,
    val ans: Double? = null,
    val angle: AngleMode = AngleMode.DEG
)

/** Prüft alle Fälle (je frische Engine) und meldet die Fehlschläge gesammelt. */
internal fun checkSciCases(cases: List<SciCase>, language: AppLanguage, voice: Boolean) {
    val failures = mutableListOf<String>()
    for (c in cases) {
        val engine = CalculatorEngine()
        engine.language = language
        engine.angleMode = c.angle
        c.ans?.let { engine.restoreVariables(mapOf("ans" to it)) }
        val where = "\"${c.input}\" [${c.angle}${c.ans?.let { ", ans=$it" } ?: ""}]"
        val res = try {
            engine.evaluate(c.input, CalcMode.SCI, isVoice = voice)
        } catch (t: Throwable) {
            failures.add("$where: Throwable $t")
            continue
        }
        sciMismatch(res, c)?.let { failures.add("$where: $it") }
    }
    if (failures.isNotEmpty()) {
        fail("${failures.size}/${cases.size} fehlgeschlagen ($language, voice=$voice):\n" + failures.joinToString("\n"))
    }
}

private fun sciMismatch(res: CalcResult, c: SciCase): String? {
    val got = "resultText=\"${res.resultText}\" value=${res.numericValue} display=\"${res.displayExpression}\""
    if (c.error != null) {
        return if (res.isError && res.resultText == c.error) null else "erwartet Fehler \"${c.error}\", $got"
    }
    val expected = c.expected!!
    val value = res.numericValue
    val ok = !res.isError && value != null && abs(value - expected) <= 1e-9
    return if (ok) null else "erwartet $expected, $got"
}

/** v1.3.2: wissenschaftliche Funktionen bei Tastatureingabe. */
class ScientificEngineTest {

    private fun typed(vararg cases: SciCase) =
        checkSciCases(cases.toList(), AppLanguage.DE, voice = false)

    @Test
    fun `n-te Wurzeln`() = typed(
        SciCase("nthroot(3, -27)", -3.0),
        SciCase("nthroot(3; -27)", -3.0),
        SciCase("nthroot(3; 0,125)", 0.5),
        SciCase("nthroot(4, 16)", 2.0),
        SciCase("nthroot(2, -4)", error = "Wurzel aus negativer Zahl"),
        SciCase("nthroot(0, 5)", error = "Wurzel nicht definiert"),
        SciCase("3ⁿ√(27)", 3.0),
        SciCase("3ⁿ√(27", 3.0),
        SciCase("3ⁿ√(-27)", -3.0),
        SciCase("3×√(9)", 9.0)
    )

    @Test
    fun `getippte Bruchexponenten bleiben Punkt-vor-Strich`() = typed(
        SciCase("27^1/3", 9.0),
        SciCase("27^(1/3)", 3.0)
    )

    @Test
    fun `Arkusfunktionen in Grad`() = typed(
        SciCase("asin(0,5)", 30.0),
        SciCase("acos(0,5)", 60.0),
        SciCase("atan(1)", 45.0),
        SciCase("asin(2)", error = "Nur Werte von -1 bis 1"),
        SciCase("acos(-1,5)", error = "Nur Werte von -1 bis 1"),
        SciCase("tan(90)", error = "Tangens nicht definiert")
    )

    @Test
    fun `Winkelfunktionen im Bogenmass`() {
        val rad = AngleMode.RAD
        typed(
            SciCase("sin(π/2)", 1.0, angle = rad),
            SciCase("asin(1)", PI / 2, angle = rad),
            SciCase("atan(1)", PI / 4, angle = rad),
            SciCase("sin(30)", sin(30.0), angle = rad)
        )
    }

    @Test
    fun `Zurueckschalten auf DEG wirkt sofort`() {
        val engine = CalculatorEngine()
        engine.angleMode = AngleMode.RAD
        assertEquals(sin(30.0), engine.evaluate("sin(30)", CalcMode.SCI).numericValue!!, 1e-9)
        engine.angleMode = AngleMode.DEG
        assertEquals(0.5, engine.evaluate("sin(30)", CalcMode.SCI).numericValue!!, 1e-9)
    }

    @Test
    fun `Fakultaet`() = typed(
        SciCase("5!", 120.0),
        SciCase("0!", 1.0),
        SciCase("171!", error = "Ergebnis zu groß"),
        SciCase("(-5)!", error = "Fakultät nicht definiert"),
        SciCase("2,5!", error = "Fakultät nicht definiert"),
        SciCase("-5!", -120.0),
        SciCase("2^3!", 64.0),
        SciCase("3!+4!", 30.0),
        SciCase("5!÷3!", 20.0)
    )

    @Test
    fun `170 Fakultaet ist noch endlich`() {
        val res = CalculatorEngine().evaluate("170!", CalcMode.SCI)
        assertFalse(res.resultText, res.isError)
        assertTrue(res.numericValue!!.isFinite())
        assertTrue(res.numericValue!! > 7e306)
    }

    @Test
    fun `exp abs mod Kehrwert und e`() = typed(
        SciCase("exp(1)", E),
        SciCase("exp(0)", 1.0),
        SciCase("e^2", E * E),
        SciCase("10^6", 1_000_000.0),
        SciCase("abs(-5)", 5.0),
        SciCase("17 mod 5", 2.0),
        SciCase("-17 mod 5", 3.0),
        SciCase("17 mod 0", error = "Durch 0 nicht möglich"),
        SciCase("20+17 mod 5", 22.0),
        SciCase("1/4", 0.25)
    )

    @Test
    fun `Fakultaet allein bezieht sich auf das letzte Ergebnis`() {
        val engine = CalculatorEngine()
        assertEquals(5.0, engine.evaluate("2+3", CalcMode.SCI).numericValue!!, 1e-9)
        val res = engine.evaluate("!", CalcMode.SCI)
        assertFalse(res.resultText, res.isError)
        assertEquals(120.0, res.numericValue!!, 1e-9)
    }

    @Test
    fun `Konstante e ist nicht ueberschreibbar`() {
        val engine = CalculatorEngine()
        engine.evaluate("e = 5", CalcMode.VAR)
        assertEquals(E, engine.evaluate("e", CalcMode.SCI).numericValue!!, 1e-9)
    }

    @Test
    fun `reservierte Namen`() {
        val engine = CalculatorEngine()
        val wrong = listOf("e", "asin", "mod", "nthroot", "exp", "abs").filterNot { engine.isReservedName(it) } +
            listOf("x", "preis").filter { engine.isReservedName(it) }
        assertTrue("Falsch eingestuft: $wrong", wrong.isEmpty())
    }

    @Test
    fun `Wurzeltaste ohne Grad meldet ungueltige Eingabe`() {
        val res = CalculatorEngine().evaluate("ⁿ√(27)", CalcMode.SCI)
        assertTrue(res.isError)
        assertEquals("Ungültige Eingabe", res.resultText)
    }

    @Test
    fun `sehr kleine Potenz wird nicht auf null gerundet`() {
        val res = CalculatorEngine().evaluate("10^(-12,5)", CalcMode.SCI)
        assertEquals(3.162277660168379E-13, res.numericValue!!, 1e-20)
    }
}
