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

internal fun cappedFontScale(systemScale: Float, max: Float): Float {
    if (!max.isFinite() || max <= 0f) return 1f
    if (!systemScale.isFinite() || systemScale <= 0f) return minOf(1f, max)
    return minOf(systemScale, max)
}

internal fun fittedFontSp(
    labelLength: Int,
    widthDp: Float,
    baseSp: Float,
    fontScale: Float = 1f,
    minSp: Float = 8f
): Float {
    if (!baseSp.isFinite() || baseSp <= 0f) return 0f
    if (labelLength <= 0 || !widthDp.isFinite() || widthDp <= 0f) return baseSp
    val effectiveScale = if (fontScale.isFinite() && fontScale > 0f) fontScale else 1f
    val estimatedWidthDp = labelLength * 0.62f * baseSp * effectiveScale
    if (estimatedWidthDp <= widthDp) return baseSp
    val scaledSp = widthDp / (labelLength * 0.62f * effectiveScale)
    val effectiveMin = if (minSp.isFinite() && minSp > 0f) minOf(minSp, baseSp) else baseSp
    return scaledSp.coerceIn(effectiveMin, baseSp)
}
