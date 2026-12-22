package de.voicecalc.engine

import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.tan

/** v1.3.3: Kompakter Bruch direkt hinter einer Funktion gehört bei Sprache ganz ins Argument. */
class CompactFractionArgumentTest {

    private val halfRad = Math.toRadians(0.5)

    private fun check(
        language: AppLanguage,
        cases: List<Pair<String, Double>>,
        angle: AngleMode = AngleMode.DEG,
        voice: Boolean = true
    ) {
        val failures = cases.mapNotNull { (input, expected) ->
            val engine = CalculatorEngine()
            engine.language = language
            engine.angleMode = angle
            val res = engine.evaluate(input, CalcMode.SCI, isVoice = voice)
            val value = res.numericValue
            if (!res.isError && value != null && abs(value - expected) <= 1e-9) null
            else "$input: erwartet $expected, war $value (${res.resultText}, ${res.displayExpression})"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun german() = check(
        AppLanguage.DE,
        listOf(
            "Wurzel aus 1/4" to 0.5,
            "die Wurzel aus 1/4" to 0.5,
            "Quadratwurzel aus 9/16" to 0.75,
            "Wurzel aus 1/4 plus 1" to 1.5,
            "2 mal Wurzel aus 1/4" to 1.0,
            "√1/4" to 0.5,
            "Wurzel aus ein Viertel" to 0.5,
            "dritte Wurzel aus 1/8" to 0.5,
            "Kubikwurzel aus -1/8" to -0.5,
            "vierte Wurzel aus 1/16" to 0.5,
            "Sinus von 1/2" to sin(halfRad),
            "Sinus von minus 1/2" to -sin(halfRad),
            "Kosinus von 1/2" to cos(halfRad),
            "Tangens von 1/2" to tan(halfRad),
            "Arkussinus von 1/2" to 30.0,
            "Arkuskosinus von 1/2" to 60.0,
            "Arkustangens von 1/2" to Math.toDegrees(kotlin.math.atan(0.5)),
            "Logarithmus von 1/100" to -2.0,
            "natürlicher Logarithmus von 1/2" to ln(0.5),
            "Betrag von -3/4" to 0.75
        )
    )

    @Test
    fun english() = check(
        AppLanguage.EN,
        listOf(
            "square root of 1/4" to 0.5,
            "the square root of 1/4 plus 1" to 1.5,
            "square root of a quarter" to 0.5,
            "cube root of 1/8" to 0.5,
            "fourth root of 1/16" to 0.5,
            "sine of 1/2" to sin(halfRad),
            "cosine of 1/2" to cos(halfRad),
            "tangent of 1/2" to tan(halfRad),
            "arcsin of 1/2" to 30.0,
            "inverse cosine of 1/2" to 60.0,
            "arctan of 1/2" to Math.toDegrees(kotlin.math.atan(0.5)),
            "log of 1/2" to log10(0.5),
            "natural log of 1/2" to ln(0.5),
            "absolute value of -3/4" to 0.75
        )
    )

    @Test
    fun degreesInRadianMode() {
        check(AppLanguage.DE, listOf("Sinus von 1/2" to sin(0.5), "Sinus von 1/2 Grad" to sin(halfRad)), AngleMode.RAD)
        check(AppLanguage.EN, listOf("sine of 1/2" to sin(0.5), "sine of 1/2 degrees" to sin(halfRad)), AngleMode.RAD)
    }

    @Test
    fun spokenDivisionAndKeypadStayUnchanged() {
        check(AppLanguage.DE, listOf("Wurzel aus 16 geteilt durch 4" to 1.0, "Wurzel aus 144 plus 2 hoch 8" to 268.0))
        check(AppLanguage.EN, listOf("square root of 16 divided by 4" to 1.0))
        check(AppLanguage.DE, listOf("√(16)÷4" to 1.0, "√(1÷4)" to 0.5), voice = false)
    }
}
