package de.voicecalc.ui

/** Formatiert STT-Kandidaten für die dezente „Gehört“-Zeile. */
fun formatHeard(candidates: List<String>): String {
    if (candidates.isEmpty()) return ""
    val quoted = candidates.joinToString(" | ") { "\"$it\"" }
    return "Gehört: $quoted"
}
