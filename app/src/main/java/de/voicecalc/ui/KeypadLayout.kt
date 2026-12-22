package de.voicecalc.ui

internal fun keypadHeightDp(
    availableDp: Float,
    nominalDp: Float,
    minLcdDp: Float = 110f
): Float {
    if (availableDp <= 0f || nominalDp <= 0f) return 0f
    val raw = minOf(nominalDp, maxOf(availableDp - minLcdDp, availableDp * 0.55f))
    return raw.coerceIn(0f, availableDp)
}
