package de.voicecalc.engine

import java.util.Locale

object UnitConverter {

    private val lengthToMeters = mapOf(
        "mm" to 0.001, "millimeter" to 0.001,
        "cm" to 0.01, "zentimeter" to 0.01,
        "m" to 1.0, "meter" to 1.0,
        "km" to 1000.0, "kilometer" to 1000.0,
        "in" to 0.0254, "zoll" to 0.0254, "inch" to 0.0254,
        "ft" to 0.3048, "fuß" to 0.3048, "fuss" to 0.3048, "feet" to 0.3048
    )

    private val weightToGrams = mapOf(
        "mg" to 0.001, "milligramm" to 0.001,
        "g" to 1.0, "gramm" to 1.0,
        "kg" to 1000.0, "kilogramm" to 1000.0, "kilo" to 1000.0,
        "lb" to 453.59237, "pfund" to 453.59237, "lbs" to 453.59237,
        "oz" to 28.34952, "unze" to 28.34952, "unzen" to 28.34952
    )

    private val dataToBytes = mapOf(
        "b" to 1.0, "byte" to 1.0, "bytes" to 1.0,
        "kb" to 1024.0, "kilobyte" to 1024.0, "kilobytes" to 1024.0,
        "mb" to 1024.0 * 1024.0, "megabyte" to 1024.0 * 1024.0, "megabytes" to 1024.0 * 1024.0,
        "gb" to 1024.0 * 1024.0 * 1024.0, "gigabyte" to 1024.0 * 1024.0 * 1024.0, "gigabytes" to 1024.0 * 1024.0 * 1024.0,
        "tb" to 1024.0 * 1024.0 * 1024.0 * 1024.0, "terabyte" to 1024.0 * 1024.0 * 1024.0 * 1024.0
    )

    private val conversionRegex = Regex("""^(-?\d+(?:\.\d+)?)\s*([\p{L}°]+)\s+in\s+([\p{L}°]+)$""")

    fun tryConvert(input: String): CalcResult? {
        val clean = input.lowercase(Locale.GERMAN)
            .replace("grad celsius", "°c")
            .replace("celsius", "°c")
            .replace("grad fahrenheit", "°f")
            .replace("fahrenheit", "°f")
            .replace("grad kelvin", "k")
            .replace("kelvin", "k")
            .replace("→", " in ")
            .replace(" zu ", " in ")
            .replace(" nach ", " in ")
            .replace(Regex("""(\d)\s+komma\s+(\d)"""), "$1.$2")
            .replace("komma", ".")
            .replace(",", ".")
            .replace(Regex("""(\d)\s*\.\s*(\d)"""), "$1.$2")
            .replace(Regex("""\s+"""), " ")
            .trim()

        val match = conversionRegex.matchEntire(clean) ?: return null

        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = match.groupValues[2]
        val to = match.groupValues[3]

        val converted = convertTemperature(value, from, to)
            ?: convertLinear(value, from, to, lengthToMeters)
            ?: convertLinear(value, from, to, weightToGrams)
            ?: convertLinear(value, from, to, dataToBytes)
            ?: return null

        val formatted = formatNumber(converted)
        val displayFrom = canonicalUnitLabel(from)
        val displayTo = canonicalUnitLabel(to)

        return CalcResult(
            displayExpression = "${formatNumber(value)} $displayFrom → $displayTo",
            resultText = "$formatted $displayTo",
            numericValue = converted
        )
    }

    private fun convertLinear(value: Double, from: String, to: String, table: Map<String, Double>): Double? {
        val f = table[from] ?: return null
        val t = table[to] ?: return null
        return value * f / t
    }

    private fun convertTemperature(value: Double, from: String, to: String): Double? {
        val tempUnits = setOf("°c", "c", "°f", "f", "k")
        if (from !in tempUnits || to !in tempUnits) return null

        val celsius = when (from) {
            "°c", "c" -> value
            "°f", "f" -> (value - 32.0) * 5.0 / 9.0
            "k" -> value - 273.15
            else -> return null
        }

        return when (to) {
            "°c", "c" -> celsius
            "°f", "f" -> celsius * 9.0 / 5.0 + 32.0
            "k" -> celsius + 273.15
            else -> null
        }
    }

    private fun canonicalUnitLabel(unit: String): String = when (unit) {
        "millimeter" -> "mm"
        "zentimeter" -> "cm"
        "meter" -> "m"
        "kilometer" -> "km"
        "zoll", "inch" -> "in"
        "fuß", "fuss", "feet" -> "ft"
        "milligramm" -> "mg"
        "gramm" -> "g"
        "kilogramm", "kilo" -> "kg"
        "pfund", "lbs" -> "lb"
        "unze", "unzen" -> "oz"
        "byte", "bytes" -> "B"
        "kilobyte", "kilobytes", "kb" -> "KB"
        "megabyte", "megabytes", "mb" -> "MB"
        "gigabyte", "gigabytes", "gb" -> "GB"
        "terabyte", "tb" -> "TB"
        "°c", "c" -> "°C"
        "°f", "f" -> "°F"
        "k" -> "K"
        else -> unit
    }

    private fun formatNumber(v: Double): String {
        val rounded = String.format(Locale.GERMAN, "%.4f", v).trimEnd('0').trimEnd(',')
        return if (rounded == "-0") "0" else rounded
    }
}
