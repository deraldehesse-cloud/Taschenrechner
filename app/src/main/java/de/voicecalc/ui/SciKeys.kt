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
