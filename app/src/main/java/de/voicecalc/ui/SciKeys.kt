package de.voicecalc.ui

data class SciKey(
    val label: String,
    val input: String = label
)

internal fun sciFunctionRows(second: Boolean): List<List<SciKey>> = if (!second) {
    listOf(
        listOf(
            SciKey("sin("),
            SciKey("cos("),
            SciKey("tan("),
            SciKey("√("),
            SciKey("^")
        ),
        listOf(
            SciKey("log("),
            SciKey("ln("),
            SciKey("π"),
            SciKey("("),
            SciKey(")")
        )
    )
} else {
    listOf(
        listOf(
            SciKey("asin("),
            SciKey("acos("),
            SciKey("atan("),
            SciKey("ⁿ√("),
            SciKey(label = "x!", input = "!")
        ),
        listOf(
            SciKey("10^("),
            SciKey("e^("),
            SciKey("e"),
            SciKey("("),
            SciKey(")")
        )
    )
}

/** Hängt eine Taste an; "10^(" direkt hinter einer Zahl wird zum Malnehmen (2 → 2×10^( statt 210^(). */
internal fun appendKey(base: String, key: String): String {
    val last = base.lastOrNull()
    val needsTimes = key == "10^(" && last != null && (last.isDigit() || last in ",.)!πe")
    return if (needsTimes) "$base×$key" else base + key
}
