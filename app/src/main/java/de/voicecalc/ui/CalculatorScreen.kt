package de.voicecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.voicecalc.ui.components.PushToTalkKey
import de.voicecalc.ui.components.RetroKey
import de.voicecalc.ui.components.RetroLcdDisplay
import de.voicecalc.ui.model.AngleMode
import de.voicecalc.ui.model.AppLanguage
import de.voicecalc.ui.model.CalcMode
import de.voicecalc.ui.model.CalculatorUiState
import de.voicecalc.ui.model.HistoryEntry
import de.voicecalc.ui.theme.RetroColors

private const val VOICE_ROW_DP = 52f
private const val DIGIT_ROW_DP = 48f
private const val NOMINAL_GAP_DP = 8f

private fun modeRowHeightsDp(mode: CalcMode): List<Float> = when (mode) {
    CalcMode.STD, CalcMode.UNIT, CalcMode.VAR -> listOf(40f)
    CalcMode.SCI -> listOf(36f, 36f)
    CalcMode.PROG -> listOf(36f, 34f)
}

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onModeSelect: (CalcMode) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleHandsFree: () -> Unit,
    onKeyInput: (String) -> Unit,
    onToggleFraction: () -> Unit,
    onConvertBaseShortcut: (String) -> Unit,
    onConvertUnitShortcut: (String) -> Unit,
    onStoreVariable: () -> Unit,
    onClear: () -> Unit,
    onClearAll: () -> Unit,
    onBackspace: () -> Unit,
    onEvaluate: () -> Unit,
    onUseAns: () -> Unit,
    onHistoryClick: (HistoryEntry) -> Unit,
    onPttStart: () -> Unit,
    onPttEnd: () -> Unit,
    updateIndicator: (@Composable () -> Unit)? = null
) {
    val strings = LocalUiStrings.current
    var sciSecondActive by rememberSaveable { mutableStateOf(false) }
    val safeInsets = WindowInsets.systemBars
        .union(WindowInsets.displayCutout)
        .union(WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom))
        .union(WindowInsets.ime)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroColors.Chassis)
            .windowInsetsPadding(safeInsets)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(NOMINAL_GAP_DP.dp)
    ) {
        // 1. Modus-Leiste + Sprach-Chip + Hands-Free-Schalter mit Status-LED
        CappedFontScale(maxFontScale = 1.1f) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CalcMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) RetroColors.KeyEquals else RetroColors.KeyDigit)
                                .clickable { onModeSelect(mode) }
                                .padding(horizontal = 6.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = mode.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.Black else Color.LightGray,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Rechte Gruppe: optional UPD-Indikator + Sprach-Chip + Hands-Free-Schalter
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val indicator = updateIndicator
                    if (indicator != null) {
                        indicator()
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RetroColors.KeyDigit)
                            .clickable(
                                onClickLabel = strings.switchLanguage,
                                role = Role.Button,
                                onClick = onToggleLanguage
                            )
                            .semantics { contentDescription = strings.switchLanguage }
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = state.language.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RetroColors.KeyEquals,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RetroColors.KeyDigit)
                            .clickable { onToggleHandsFree() }
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        state.isListening -> RetroColors.LedListening
                                        state.isHandsFree -> RetroColors.LedHandsFree
                                        else -> RetroColors.LedOff
                                    }
                                )
                        )
                        Text(
                            text = "FREE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isHandsFree) Color.White else Color.Gray,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 2.–5. Adaptives Layout für LCD + Tastenblock
        val modeRows = modeRowHeightsDp(state.mode)
        val allRowHeights = listOf(VOICE_ROW_DP) + modeRows + List(4) { DIGIT_ROW_DP }
        val nominalKeypadDp = allRowHeights.sum() + (allRowHeights.size - 1) * NOMINAL_GAP_DP

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isSideBySide = maxWidth >= 480.dp && maxWidth > maxHeight && maxHeight < 480.dp
            if (isSideBySide) {
                val keypadHeight = minOf(nominalKeypadDp, maxHeight.value).coerceAtLeast(0f)
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(NOMINAL_GAP_DP.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        CappedFontScale(maxFontScale = 1.3f) {
                            RetroLcdDisplay(
                                state = state,
                                onHistoryClick = onHistoryClick,
                                onClearHistory = onClearAll,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1.3f)) {
                        CappedFontScale(maxFontScale = 1.1f) {
                            KeypadBlock(
                                state = state,
                                keypadHeightDp = keypadHeight,
                                nominalKeypadDp = nominalKeypadDp,
                                modeRows = modeRows,
                                sciSecondActive = sciSecondActive,
                                onToggleSciSecond = { sciSecondActive = !sciSecondActive },
                                onToggleAngleMode = onToggleAngleMode,
                                onKeyInput = onKeyInput,
                                onToggleFraction = onToggleFraction,
                                onConvertBaseShortcut = onConvertBaseShortcut,
                                onConvertUnitShortcut = onConvertUnitShortcut,
                                onStoreVariable = onStoreVariable,
                                onClear = onClear,
                                onClearAll = onClearAll,
                                onBackspace = onBackspace,
                                onEvaluate = onEvaluate,
                                onUseAns = onUseAns,
                                onPttStart = onPttStart,
                                onPttEnd = onPttEnd,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                val availableForKeypad = (maxHeight.value - NOMINAL_GAP_DP).coerceAtLeast(0f)
                val keypadHeight = keypadHeightDp(
                    availableDp = availableForKeypad,
                    nominalDp = nominalKeypadDp,
                    minLcdDp = 140f
                )
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(NOMINAL_GAP_DP.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        CappedFontScale(maxFontScale = 1.3f) {
                            RetroLcdDisplay(
                                state = state,
                                onHistoryClick = onHistoryClick,
                                onClearHistory = onClearAll,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    CappedFontScale(maxFontScale = 1.1f) {
                        KeypadBlock(
                            state = state,
                            keypadHeightDp = keypadHeight,
                            nominalKeypadDp = nominalKeypadDp,
                            modeRows = modeRows,
                            sciSecondActive = sciSecondActive,
                            onToggleSciSecond = { sciSecondActive = !sciSecondActive },
                            onToggleAngleMode = onToggleAngleMode,
                            onKeyInput = onKeyInput,
                            onToggleFraction = onToggleFraction,
                            onConvertBaseShortcut = onConvertBaseShortcut,
                            onConvertUnitShortcut = onConvertUnitShortcut,
                            onStoreVariable = onStoreVariable,
                            onClear = onClear,
                            onClearAll = onClearAll,
                            onBackspace = onBackspace,
                            onEvaluate = onEvaluate,
                            onUseAns = onUseAns,
                            onPttStart = onPttStart,
                            onPttEnd = onPttEnd,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadBlock(
    state: CalculatorUiState,
    keypadHeightDp: Float,
    nominalKeypadDp: Float,
    modeRows: List<Float>,
    sciSecondActive: Boolean,
    onToggleSciSecond: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onKeyInput: (String) -> Unit,
    onToggleFraction: () -> Unit,
    onConvertBaseShortcut: (String) -> Unit,
    onConvertUnitShortcut: (String) -> Unit,
    onStoreVariable: () -> Unit,
    onClear: () -> Unit,
    onClearAll: () -> Unit,
    onBackspace: () -> Unit,
    onEvaluate: () -> Unit,
    onUseAns: () -> Unit,
    onPttStart: () -> Unit,
    onPttEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalUiStrings.current
    val scale = if (nominalKeypadDp > 0f) (keypadHeightDp / nominalKeypadDp).coerceIn(0f, 1f) else 1f
    val fontScale = scale.coerceAtLeast(0.6f)
    val rowGap = (NOMINAL_GAP_DP * scale).dp
    val keyGap = (6f * scale).dp

    Column(
        modifier = modifier.height(keypadHeightDp.dp),
        verticalArrangement = Arrangement.spacedBy(rowGap)
    ) {
        // 3. Zentrale Voice- & Schnell-Leiste
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(VOICE_ROW_DP),
            horizontalArrangement = Arrangement.spacedBy(keyGap)
        ) {
            PushToTalkKey(
                isListening = state.isListening,
                onPressStart = onPttStart,
                onPressEnd = onPttEnd,
                modifier = Modifier
                    .weight(2.4f)
                    .fillMaxHeight(),
                scale = scale
            )
            RetroKey(
                label = "ANS",
                onClick = onUseAns,
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                containerColor = RetroColors.KeyFunction,
                fontSize = (13f * fontScale).sp
            )
            RetroKey(
                label = strings.backLabel,
                onClick = onBackspace,
                modifier = Modifier
                    .weight(0.8f)
                    .fillMaxHeight(),
                containerColor = RetroColors.KeyFunction,
                icon = Icons.AutoMirrored.Rounded.Backspace,
                iconSize = (20f * scale).dp,
                contentDescription = strings.deleteLastChar
            )
            RetroKey(
                label = "AC",
                onClick = onClear,
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                containerColor = RetroColors.KeyClear,
                fontSize = (15f * fontScale).sp,
                onLongClick = onClearAll
            )
        }

        // 4. Kontextabhängige Modus-Funktionsreihe(n)
        ModeFunctionKeys(
            mode = state.mode,
            modeRows = modeRows,
            scale = scale,
            fontScale = fontScale,
            isFractionView = state.isFractionView,
            angleMode = state.angleMode,
            sciSecondActive = sciSecondActive,
            onToggleSciSecond = onToggleSciSecond,
            onToggleAngleMode = onToggleAngleMode,
            onKeyInput = onKeyInput,
            onToggleFraction = onToggleFraction,
            onConvertBaseShortcut = onConvertBaseShortcut,
            onConvertUnitShortcut = onConvertUnitShortcut,
            onStoreVariable = onStoreVariable
        )

        // 5. Kompaktes Haupt-Tastenfeld (4x4)
        val decimalKey = if (state.language == AppLanguage.DE) "," else "."
        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("0", decimalKey, "=", "+")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(DIGIT_ROW_DP),
                horizontalArrangement = Arrangement.spacedBy(keyGap)
            ) {
                row.forEach { label ->
                    val isEquals = label == "="
                    val isOp = label in listOf("÷", "×", "-", "+")
                    RetroKey(
                        label = label,
                        onClick = { if (isEquals) onEvaluate() else onKeyInput(label) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        containerColor = when {
                            isEquals -> RetroColors.KeyEquals
                            isOp -> RetroColors.KeyFunction
                            else -> RetroColors.KeyDigit
                        },
                        contentColor = if (isEquals) Color.Black else Color.White,
                        fontSize = (20f * fontScale).sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.ModeFunctionKeys(
    mode: CalcMode,
    modeRows: List<Float>,
    scale: Float,
    fontScale: Float,
    isFractionView: Boolean,
    angleMode: AngleMode,
    sciSecondActive: Boolean,
    onToggleSciSecond: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onKeyInput: (String) -> Unit,
    onToggleFraction: () -> Unit,
    onConvertBaseShortcut: (String) -> Unit,
    onConvertUnitShortcut: (String) -> Unit,
    onStoreVariable: () -> Unit
) {
    val strings = LocalUiStrings.current
    val gap6 = (6f * scale).dp
    val gap5 = (5f * scale).dp

    when (mode) {
        CalcMode.STD -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[0]),
                horizontalArrangement = Arrangement.spacedBy(gap6)
            ) {
                RetroKey("(", { onKeyInput("(") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (14f * fontScale).sp)
                RetroKey(")", { onKeyInput(")") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (14f * fontScale).sp)
                RetroKey("%", { onKeyInput("%") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (14f * fontScale).sp)
                RetroKey(
                    label = if (isFractionView) "DEC" else "a/b",
                    onClick = onToggleFraction,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    containerColor = if (isFractionView) RetroColors.KeyActiveToggle else RetroColors.KeyFunction,
                    fontSize = (13f * fontScale).sp
                )
                RetroKey("+19%", { onKeyInput("+19%") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (12f * fontScale).sp)
            }
        }

        CalcMode.SCI -> {
            val sciRows = sciFunctionRows(sciSecondActive)
            val sciFontSize = (12f * fontScale).sp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[0]),
                horizontalArrangement = Arrangement.spacedBy(gap5)
            ) {
                RetroKey(
                    label = "2nd",
                    onClick = onToggleSciSecond,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { contentDescription = strings.secondFunctions },
                    containerColor = if (sciSecondActive) RetroColors.KeyActiveToggle else RetroColors.KeyFunction,
                    fontSize = sciFontSize
                )
                sciRows[0].forEach { key ->
                    RetroKey(
                        label = key.label,
                        onClick = { onKeyInput(key.input) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        containerColor = RetroColors.KeyFunction,
                        fontSize = sciFontSize
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[1]),
                horizontalArrangement = Arrangement.spacedBy(gap5)
            ) {
                RetroKey(
                    label = angleMode.label,
                    onClick = onToggleAngleMode,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { contentDescription = strings.switchAngleMode },
                    containerColor = if (angleMode == AngleMode.RAD) RetroColors.KeyActiveToggle else RetroColors.KeyFunction,
                    fontSize = sciFontSize
                )
                sciRows[1].forEach { key ->
                    RetroKey(
                        label = key.label,
                        onClick = { onKeyInput(key.input) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        containerColor = RetroColors.KeyFunction,
                        fontSize = sciFontSize
                    )
                }
            }
        }

        CalcMode.PROG -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[0]),
                horizontalArrangement = Arrangement.spacedBy(gap5)
            ) {
                RetroKey("HEX", { onConvertBaseShortcut("HEX") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (12f * fontScale).sp)
                RetroKey("BIN", { onConvertBaseShortcut("BIN") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (12f * fontScale).sp)
                RetroKey("AND", { onKeyInput(" & ") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (11f * fontScale).sp)
                RetroKey("OR", { onKeyInput(" | ") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (11f * fontScale).sp)
                RetroKey("XOR", { onKeyInput(" xor ") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (11f * fontScale).sp)
                RetroKey("<<", { onKeyInput(" << ") }, Modifier.weight(0.9f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (12f * fontScale).sp)
                RetroKey(">>", { onKeyInput(" >> ") }, Modifier.weight(0.9f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (12f * fontScale).sp)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[1]),
                horizontalArrangement = Arrangement.spacedBy(gap5)
            ) {
                listOf("0x", "0b", "A", "B", "C", "D", "E", "F").forEach { hexKey ->
                    RetroKey(
                        label = hexKey,
                        onClick = { onKeyInput(hexKey) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        containerColor = RetroColors.KeyDigit,
                        fontSize = (12f * fontScale).sp
                    )
                }
            }
        }

        CalcMode.UNIT -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[0]),
                horizontalArrangement = Arrangement.spacedBy(gap5)
            ) {
                listOf("mm→in", "in→mm", "°C→°F", "kg→lb", "GB→MB").forEach { pair ->
                    RetroKey(
                        label = pair,
                        onClick = { onConvertUnitShortcut(pair) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        containerColor = RetroColors.KeyFunction,
                        fontSize = (11f * fontScale).sp
                    )
                }
            }
        }

        CalcMode.VAR -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(modeRows[0]),
                horizontalArrangement = Arrangement.spacedBy(gap6)
            ) {
                RetroKey("x", { onKeyInput("x") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (15f * fontScale).sp)
                RetroKey("y", { onKeyInput("y") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (15f * fontScale).sp)
                RetroKey("z", { onKeyInput("z") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (15f * fontScale).sp)
                RetroKey("=", { onKeyInput(" = ") }, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyFunction, fontSize = (15f * fontScale).sp)
                RetroKey("STO", onStoreVariable, Modifier.weight(1f).fillMaxHeight(), RetroColors.KeyPttIdle, fontSize = (13f * fontScale).sp)
            }
        }
    }
}

@Composable
private fun CappedFontScale(
    maxFontScale: Float,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val capped = Density(
        density = density.density,
        fontScale = cappedFontScale(density.fontScale, maxFontScale)
    )
    CompositionLocalProvider(LocalDensity provides capped, content = content)
}
