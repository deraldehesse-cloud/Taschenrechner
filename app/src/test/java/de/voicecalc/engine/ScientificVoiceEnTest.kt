package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertEquals
import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import org.junit.Test

/** v1.3.2: englische Spracheingabe für Wurzeln, Bruchexponenten und SCI-Funktionen. */
class ScientificVoiceEnTest {

    private fun voice(vararg cases: SciCase) =
        checkSciCases(cases.toList(), AppLanguage.EN, voice = true)

    @Test
    fun `nth roots`() = voice(
        SciCase("cube root of 27", 3.0),
        SciCase("cubic root of 27", 3.0),
        SciCase("third root of 27", 3.0),
        SciCase("fourth root of 16", 2.0),
        SciCase("fifth root of 32", 2.0),
        SciCase("4th root of 16", 2.0),
        SciCase("10th root of 1024", 2.0),
        SciCase("cube root of -27", -3.0),
        SciCase("cube root of negative 27", -3.0),
        SciCase("cube root of that", 3.0, ans = 27.0),
        SciCase("square root of 16", 4.0),
        SciCase("a third of 9", 3.0),
        SciCase("3√27", 3.0)
    )

    @Test
    fun `fraction exponents`() = voice(
        SciCase("27 to the power of 1/3", 3.0),
        SciCase("8 to the power of 2/3", 4.0),
        SciCase("27 to the 1/3", 3.0),
        SciCase("27 to the one third", 3.0),
        SciCase("27^1/3", 3.0),
        SciCase("2 to the power of 3 divided by 4", 2.0),
        SciCase("2 to the 8th", 256.0),
        SciCase("2 to the third", 8.0)
    )

    @Test
    fun `scientific functions`() = voice(
        SciCase("arcsin of 0.5", 30.0),
        SciCase("inverse sine of 0.5", 30.0),
        SciCase("arccos of 0.5", 60.0),
        SciCase("inverse cosine of 0.5", 60.0),
        SciCase("arctan of 1", 45.0),
        SciCase("inverse tangent of 1", 45.0),
        SciCase("5 factorial", 120.0),
        SciCase("factorial of 5", 120.0),
        SciCase("e to the 2", Math.E * Math.E),
        SciCase("10 to the 6", 1_000_000.0),
        SciCase("10 to the minus 3", 0.001),
        SciCase("absolute value of -5", 5.0),
        SciCase("17 mod 5", 2.0),
        SciCase("17 modulo 5", 2.0),
        SciCase("reciprocal of 4", 0.25),
        SciCase("reciprocal of 2/3", 1.5),
        SciCase("sine of 30 degrees", 0.5),
        SciCase("sine of 30 degrees", 0.5, angle = AngleMode.RAD)
    )

    @Test
    fun `english error messages`() = voice(
        SciCase("factorial of 2.5", error = "Factorial undefined"),
        SciCase("0th root of 5", error = "Root undefined"),
        SciCase("arcsin of 2", error = "Only values from -1 to 1"),
        SciCase("square root of negative 4", error = "Root of negative number"),
        SciCase("fourth root of negative 16", error = "Root of negative number"),
        SciCase("tangent of 90 degrees", error = "Tangent undefined")
    )

    @Test
    fun `english error messages for typed input`() = checkSciCases(
        listOf(
            SciCase("(-5)!", error = "Factorial undefined"),
            SciCase("nthroot(0, 5)", error = "Root undefined"),
            SciCase("acos(-1.5)", error = "Only values from -1 to 1"),
            SciCase("nthroot(2, -4)", error = "Root of negative number"),
            SciCase("tan(90)", error = "Tangent undefined")
        ),
        AppLanguage.EN,
        voice = false
    )

    @Test
    fun `displayExpression can be re-evaluated when typed`() = assertDisplayRoundTrip(
        AppLanguage.EN,
        listOf("third root of 27", "5 factorial", "reciprocal of 4", "arcsin of 0.5", "17 modulo 5")
    )

    @Test
    fun `degrees c und f bleiben Temperaturen`() {
        val engine = CalculatorEngine().apply { language = AppLanguage.EN }
        assertEquals(212.0, engine.evaluate("100 degrees c to fahrenheit", CalcMode.UNIT, isVoice = true).numericValue!!, 1e-9)
        assertEquals(20.0, engine.evaluate("68 degrees f to c", CalcMode.UNIT, isVoice = true).numericValue!!, 1e-9)
        assertEquals(30.0, engine.evaluate("arcsine of 1/2", CalcMode.SCI, isVoice = true).numericValue!!, 1e-9)
    }
}
