package de.voicecalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.voicecalc.ui.components.PushToTalkKey
import de.voicecalc.ui.components.RetroKey
import de.voicecalc.ui.components.RetroLcdDisplay
import de.voicecalc.ui.model.CalcMode
import de.voicecalc.ui.model.CalculatorUiState
import de.voicecalc.ui.model.HistoryEntry
import de.voicecalc.ui.theme.RetroColors

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onModeSelect: (CalcMode) -> Unit,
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroColors.Chassis)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Modus-Leiste + Hands-Free-Schalter mit Status-LED
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CalcMode.entries.forEach { mode ->
                    val selected = state.mode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) RetroColors.KeyEquals else RetroColors.KeyDigit)
                            .clickable { onModeSelect(mode) }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = mode.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.Black else Color.LightGray
                        )
                    }
                }
            }

            // Hands-Free Kippschalter + LED (optional UPD-Indikator links)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val indicator = updateIndicator
                if (indicator != null) {
                    indicator()
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(RetroColors.KeyDigit)
                        .clickable { onToggleHandsFree() }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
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
                        color = if (state.isHandsFree) Color.White else Color.Gray
                    )
                }
            }
        }

        // 2. Großes Voice-First LCD + Verlauf (~45 % Höhe)
        RetroLcdDisplay(
            state = state,
            onHistoryClick = onHistoryClick,
            onClearHistory = onClearAll,
            modifier = Modifier.weight(1f)
        )

        // 3. Zentrale Voice- & Schnell-Leiste
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PushToTalkKey(
                isListening = state.isListening,
                onPressStart = onPttStart,
                onPressEnd = onPttEnd,
                modifier = Modifier.weight(2.4f)
            )
            RetroKey(
                label = "ANS",
                onClick = onUseAns,
                modifier = Modifier.weight(0.9f),
                containerColor = RetroColors.KeyFunction,
                height = 52.dp,
                fontSize = 13.sp
            )
            RetroKey(
                label = "Zurück",
                onClick = onBackspace,
                modifier = Modifier.weight(0.8f),
                containerColor = RetroColors.KeyFunction,
                height = 52.dp,
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Letztes Zeichen löschen"
            )
            RetroKey(
                label = "AC",
                onClick = onClear,
                modifier = Modifier.weight(0.9f),
                containerColor = RetroColors.KeyClear,
                height = 52.dp,
                fontSize = 15.sp,
                onLongClick = onClearAll
            )
        }

        // 4. Kontextabhängige Modus-Funktionsreihe(n)
        ModeFunctionKeys(
            mode = state.mode,
            isFractionView = state.isFractionView,
            onKeyInput = onKeyInput,
            onToggleFraction = onToggleFraction,
            onConvertBaseShortcut = onConvertBaseShortcut,
            onConvertUnitShortcut = onConvertUnitShortcut,
            onStoreVariable = onStoreVariable
        )

        // 5. Kompaktes Haupt-Tastenfeld (4x4)
        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("0", ",", "=", "+")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { label ->
                    val isEquals = label == "="
                    val isOp = label in listOf("÷", "×", "-", "+")
                    RetroKey(
                        label = label,
                        onClick = { if (isEquals) onEvaluate() else onKeyInput(label) },
                        modifier = Modifier.weight(1f),
                        containerColor = when {
                            isEquals -> RetroColors.KeyEquals
                            isOp -> RetroColors.KeyFunction
                            else -> RetroColors.KeyDigit
                        },
                        contentColor = if (isEquals) Color.Black else Color.White,
                        height = 48.dp,
                        fontSize = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeFunctionKeys(
    mode: CalcMode,
    isFractionView: Boolean,
    onKeyInput: (String) -> Unit,
    onToggleFraction: () -> Unit,
    onConvertBaseShortcut: (String) -> Unit,
    onConvertUnitShortcut: (String) -> Unit,
    onStoreVariable: () -> Unit
) {
    when (mode) {
        CalcMode.STD -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RetroKey("(", { onKeyInput("(") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 14.sp)
                RetroKey(")", { onKeyInput(")") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 14.sp)
                RetroKey("%", { onKeyInput("%") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 14.sp)
                RetroKey(
                    label = if (isFractionView) "DEC" else "a/b",
                    onClick = onToggleFraction,
                    modifier = Modifier.weight(1f),
                    containerColor = if (isFractionView) RetroColors.KeyActiveToggle else RetroColors.KeyFunction,
                    height = 40.dp,
                    fontSize = 13.sp
                )
                RetroKey("+19%", { onKeyInput("+19%") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 12.sp)
            }
        }

        CalcMode.SCI -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("sin(", "cos(", "tan(", "√(", "^").forEach { key ->
                        RetroKey(key, { onKeyInput(key) }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 13.sp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("log(", "ln(", "π", "(", ")").forEach { key ->
                        RetroKey(key, { onKeyInput(key) }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 13.sp)
                    }
                }
            }
        }

        CalcMode.PROG -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    RetroKey("HEX", { onConvertBaseShortcut("HEX") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 12.sp)
                    RetroKey("BIN", { onConvertBaseShortcut("BIN") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 12.sp)
                    RetroKey("AND", { onKeyInput(" & ") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 11.sp)
                    RetroKey("OR", { onKeyInput(" | ") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 11.sp)
                    RetroKey("XOR", { onKeyInput(" xor ") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 36.dp, fontSize = 11.sp)
                    RetroKey("<<", { onKeyInput(" << ") }, Modifier.weight(0.9f), RetroColors.KeyFunction, height = 36.dp, fontSize = 12.sp)
                    RetroKey(">>", { onKeyInput(" >> ") }, Modifier.weight(0.9f), RetroColors.KeyFunction, height = 36.dp, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf("0x", "0b", "A", "B", "C", "D", "E", "F").forEach { hexKey ->
                        RetroKey(
                            label = hexKey,
                            onClick = { onKeyInput(hexKey) },
                            modifier = Modifier.weight(1f),
                            containerColor = RetroColors.KeyDigit,
                            height = 34.dp,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        CalcMode.UNIT -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf("mm→in", "in→mm", "°C→°F", "kg→lb", "GB→MB").forEach { pair ->
                    RetroKey(
                        label = pair,
                        onClick = { onConvertUnitShortcut(pair) },
                        modifier = Modifier.weight(1f),
                        containerColor = RetroColors.KeyFunction,
                        height = 40.dp,
                        fontSize = 11.sp
                    )
                }
            }
        }

        CalcMode.VAR -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RetroKey("x", { onKeyInput("x") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 15.sp)
                RetroKey("y", { onKeyInput("y") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 15.sp)
                RetroKey("z", { onKeyInput("z") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 15.sp)
                RetroKey("=", { onKeyInput(" = ") }, Modifier.weight(1f), RetroColors.KeyFunction, height = 40.dp, fontSize = 15.sp)
                RetroKey("STO", onStoreVariable, Modifier.weight(1f), RetroColors.KeyPttIdle, height = 40.dp, fontSize = 13.sp)
            }
        }
    }
}
