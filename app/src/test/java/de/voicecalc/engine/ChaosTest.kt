package de.voicecalc.engine

import de.voicecalc.ui.model.CalcMode
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Deterministischer Fuzz-Test: keine Exception/Throwable darf entweichen.
 */
class ChaosTest {

    private val allowedExact = setOf(
        "Durch 0 nicht möglich",
        "Klammer nicht geschlossen",
        "Ungültige Eingabe",
        "Nicht verstanden",
        "Wurzel aus negativer Zahl",
        "Logarithmus undefiniert",
        "Ergebnis zu groß"
    )

    private val alphabet = buildString {
        append("0123456789+-*/^%().,:x×÷–−€ ")
        append("abcdefghijklmnopqrstuvwxyzäöüß")
        append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
        append("mal plus minus durch hoch wurzel prozent komma euro")
        append("😀√")
    }.toList()

    private val fixedCases = listOf(
        "",
        "   ",
        "+++",
        "(((())))",
        "1/0",
        "0/0",
        ")(",
        "((((",
        "))))",
        "😀 + 1",
        "√",
        "^^^",
        ".",
        "..",
        "1..2",
        "--5",
        "1e999",
        "9".repeat(400),
        "(".repeat(5000) + "1" + ")".repeat(5000),
        "x =",
        "= 5",
        "sto",
        "\u0000",
        "\t\n",
        "ä ö ü ß",
        "mal mal mal",
        "durch durch",
        "0x",
        "0xZZ",
        "0b",
        "0b2"
    )

    @Test
    fun `fuzz mindestens 500 eingaben ohne throwable`() {
        val rng = Random(seed = 42)
        val inputs = mutableListOf<String>()
        inputs.addAll(fixedCases)
        while (inputs.size < 500) {
            val len = rng.nextInt(0, 81)
            inputs.add(CharArray(len) { alphabet[rng.nextInt(alphabet.size)] }.concatToString())
        }

        val modes = CalcMode.entries
        for (input in inputs) {
            for (mode in modes) {
                for (voice in listOf(true, false)) {
                    val engine = CalculatorEngine()
                    val res = try {
                        engine.evaluate(input, mode, isVoice = voice)
                    } catch (t: Throwable) {
                        throw AssertionError(
                            "Throwable bei Eingabe=\"${input.take(80)}\" mode=$mode voice=$voice: $t",
                            t
                        )
                    }
                    assertValidResult(res, input)
                }
            }
            // evaluateCandidates mit 1–5 zufälligen Kandidaten
            val engine = CalculatorEngine()
            val n = rng.nextInt(1, 6)
            val candidates = List(n) {
                val len = rng.nextInt(0, 41)
                CharArray(len) { alphabet[rng.nextInt(alphabet.size)] }.concatToString()
            }
            val picked = try {
                engine.evaluateCandidates(candidates, modes[rng.nextInt(modes.size)])
            } catch (t: Throwable) {
                throw AssertionError(
                    "Throwable bei candidates=${candidates.map { it.take(40) }}: $t",
                    t
                )
            }
            assertValidResult(picked.result, candidates.joinToString("|"))
        }
    }

    private fun assertValidResult(res: CalcResult, input: String) {
        if (!res.isError) {
            val v = res.numericValue
            val finiteOk = v != null && v.isFinite()
            val textOk = res.resultText.isNotBlank()
            assertTrue(
                "Erfolg ohne endlichen Wert, Eingabe=\"${input.take(80)}\" resultText=\"${res.resultText}\"",
                finiteOk || textOk
            )
            if (v != null) {
                assertTrue(
                    "Nicht-endlicher numericValue, Eingabe=\"${input.take(80)}\"",
                    v.isFinite()
                )
            }
            return
        }
        val text = res.resultText
        val ok = text in allowedExact || text.startsWith("Unbekannte Variable")
        assertTrue(
            "Unerlaubte Fehlermeldung, Eingabe=\"${input.take(80)}\" resultText=\"$text\"",
            ok
        )
    }
}
