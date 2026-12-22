package de.voicecalc.engine

import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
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
        "Ergebnis zu groß",
        "Wurzel nicht definiert",
        "Nur Werte von -1 bis 1",
        "Fakultät nicht definiert",
        "Tangens nicht definiert"
    )

    private val alphabet = buildString {
        append("0123456789+-*/^%().,:x×÷–−€ ")
        append("abcdefghijklmnopqrstuvwxyzäöüß")
        append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
        append("mal plus minus durch hoch wurzel prozent komma euro")
        append("😀√ⁿ!°;")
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
        "0b2",
        "!",
        "!!!!",
        "170!!",
        "9".repeat(20) + "!",
        "nthroot(",
        "nthroot(,)",
        "nthroot(0,0)",
        "nthroot(".repeat(30),
        "ⁿ√(",
        "3ⁿ√(",
        "3√",
        "mod",
        "5 mod",
        "asin(",
        "abs(",
        "exp(1000)",
        "10^999",
        "°",
        "kubikwurzel",
        "hoch 1/3",
        "8 hoch 1/0",
        "cube root of",
        "factorial"
    )

    private val allowedExactEn = setOf(
        "Cannot divide by 0",
        "Unclosed parenthesis",
        "Invalid input",
        "Not understood",
        "Root of negative number",
        "Logarithm undefined",
        "Result too large",
        "Root undefined",
        "Only values from -1 to 1",
        "Factorial undefined",
        "Tangent undefined"
    )

    private val englishAlphabet = buildString {
        append("0123456789+-*/^%().,:x×÷–−$? ")
        append("abcdefghijklmnopqrstuvwxyz")
        append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
        append("😀√")
    }.toList()

    private val englishWords = listOf(
        "what is", "what's", "how much is", "calculate", "please", "the", "um", "uh",
        "set", "store", "save", "x", "to", "as", "equals", "equal to", "is",
        "zero", "one", "two", "three", "five", "ten", "nineteen", "twenty", "twenty-five",
        "a", "hundred", "thousand", "point", "negative",
        "raised to the power of", "to the third power", "squared", "cubed", "square of that",
        "half", "halves", "quarter", "quarters", "three-quarters", "third", "fifths", "of", "from",
        "subtract", "take", "add", "multiply", "divide", "by",
        "percent", "per cent", "%", "square root of", "digit sum of", "natural log", "sine", "degrees",
        "that", "the result", "the answer", "last answer",
        "times", "multiplied by", "divided by", "over", "plus", "minus",
        "open parenthesis", "close parenthesis", "bitwise", "and", "or", "xor",
        "as a fraction", "in hex", "in binary", "into", "inches", "millimeters", "celsius", "fahrenheit",
        "cube root of", "fourth root of", "0th root of", "factorial", "factorial of", "arcsin of", "inverse sine of",
        "absolute value of", "reciprocal of", "mod", "modulo", "to the", "to the power of", "1/3", "e", "3√",
        "nthroot(", "ⁿ√(", "!", "asin(", "abs(", "exp(", "°",
        "3/5", "1,000", "1.125", "$", "?", "=", "(", ")"
    )

    private val fixedCasesEn = fixedCases + listOf(
        "thousand thousand thousand",
        "hundred hundred",
        "negative negative",
        "point point",
        "subtract from",
        "divide by",
        "add to",
        "multiply by",
        "and and and",
        "or or",
        "what is",
        "please",
        "equals",
        "set x to",
        "x equals",
        "half half half",
        "two and three quarters of",
        "9".repeat(50) + " thousand",
        "1,000,000,000,000,000,000,000",
        "bitwise and or xor",
        "open parenthesis close bracket",
        "square root of negative 4",
        "natural logarithm of 0",
        "as a fraction",
        "in binary",
        "in hexadecimal",
        "degrees celsius to fahrenheit",
        "zero divided by zero"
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
                    engine.angleMode = AngleMode.entries[rng.nextInt(AngleMode.entries.size)]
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

    private val scientificTokens = listOf(
        "nthroot(", "ⁿ√(", "!", "mod", "asin(", "acos(", "atan(", "abs(", "exp(", "sin(", "tan(", "√(",
        "°", "3√", "fakultät", "kubikwurzel", "wurzel aus", "hoch 1/3", "hoch", "cube root of", "factorial",
        "kehrwert von", "betrag von", "arcsin von", "davon", "that", "e", "pi", "ans",
        "0", "1", "2", "3", "27", "90", "170", "171", "2,5", "1/3",
        "+", "-", "*", "/", "^", "(", ")", ",", ";", "minus"
    )

    @Test
    fun `fuzz wissenschaftliche tokens in DEG und RAD`() {
        val rng = Random(seed = 132)
        val inputs = List(1500) {
            val separator = if (rng.nextBoolean()) " " else ""
            List(rng.nextInt(1, 10)) { scientificTokens[rng.nextInt(scientificTokens.size)] }.joinToString(separator)
        }
        for (input in inputs) {
            for (language in AppLanguage.entries) {
                for (angle in AngleMode.entries) {
                    for (voice in listOf(true, false)) {
                        val engine = CalculatorEngine()
                        engine.language = language
                        engine.angleMode = angle
                        val res = try {
                            engine.evaluate(input, CalcMode.SCI, isVoice = voice)
                        } catch (t: Throwable) {
                            throw AssertionError(
                                "Throwable bei Eingabe=\"$input\" $language $angle voice=$voice: $t",
                                t
                            )
                        }
                        if (language == AppLanguage.DE) assertValidResult(res, input) else assertValidResultEn(res, input)
                    }
                }
            }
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

    @Test
    fun `fuzz englisch mindestens 500 eingaben ohne throwable`() {
        val rng = Random(seed = 1337)
        val inputs = mutableListOf<String>()
        inputs.addAll(fixedCasesEn)
        while (inputs.size < 300) {
            val wordCount = rng.nextInt(1, 12)
            inputs.add(List(wordCount) { englishWords[rng.nextInt(englishWords.size)] }.joinToString(" "))
        }
        while (inputs.size < 500) {
            val len = rng.nextInt(0, 81)
            inputs.add(CharArray(len) { englishAlphabet[rng.nextInt(englishAlphabet.size)] }.concatToString())
        }

        val modes = CalcMode.entries
        for (input in inputs) {
            for (mode in modes) {
                for (voice in listOf(true, false)) {
                    val engine = CalculatorEngine().apply { language = AppLanguage.EN }
                    engine.angleMode = AngleMode.entries[rng.nextInt(AngleMode.entries.size)]
                    val res = try {
                        engine.evaluate(input, mode, isVoice = voice)
                    } catch (t: Throwable) {
                        throw AssertionError(
                            "Throwable (EN) bei Eingabe=\"${input.take(80)}\" mode=$mode voice=$voice: $t",
                            t
                        )
                    }
                    assertValidResultEn(res, input)
                }
            }
            val engine = CalculatorEngine().apply { language = AppLanguage.EN }
            val n = rng.nextInt(1, 6)
            val candidates = List(n) {
                if (rng.nextBoolean()) {
                    val wc = rng.nextInt(1, 7)
                    List(wc) { englishWords[rng.nextInt(englishWords.size)] }.joinToString(" ")
                } else {
                    val len = rng.nextInt(0, 41)
                    CharArray(len) { englishAlphabet[rng.nextInt(englishAlphabet.size)] }.concatToString()
                }
            }
            val picked = try {
                engine.evaluateCandidates(candidates, modes[rng.nextInt(modes.size)])
            } catch (t: Throwable) {
                throw AssertionError(
                    "Throwable (EN) bei candidates=${candidates.map { it.take(40) }}: $t",
                    t
                )
            }
            assertValidResultEn(picked.result, candidates.joinToString("|"))
        }
    }

    private fun assertValidResultEn(res: CalcResult, input: String) {
        if (!res.isError) {
            val v = res.numericValue
            val finiteOk = v != null && v.isFinite()
            val textOk = res.resultText.isNotBlank()
            assertTrue(
                "Erfolg (EN) ohne endlichen Wert, Eingabe=\"${input.take(80)}\" resultText=\"${res.resultText}\"",
                finiteOk || textOk
            )
            if (v != null) {
                assertTrue(
                    "Nicht-endlicher numericValue (EN), Eingabe=\"${input.take(80)}\"",
                    v.isFinite()
                )
            }
            return
        }
        val text = res.resultText
        val ok = text in allowedExactEn || text.startsWith("Unknown variable")
        assertTrue(
            "Unerlaubte EN-Fehlermeldung, Eingabe=\"${input.take(80)}\" resultText=\"$text\"",
            ok
        )
    }
}
