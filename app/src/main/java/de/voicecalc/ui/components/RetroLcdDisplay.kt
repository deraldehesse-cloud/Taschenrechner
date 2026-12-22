package de.voicecalc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.voicecalc.ui.LocalUiStrings
import de.voicecalc.ui.formatHeard
import de.voicecalc.ui.model.CalculatorUiState
import de.voicecalc.ui.model.HistoryEntry
import de.voicecalc.ui.theme.LcdFont
import de.voicecalc.ui.theme.RetroColors

@Composable
fun RetroLcdDisplay(
    state: CalculatorUiState,
    onHistoryClick: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalUiStrings.current

    // Äußerer schwarzer LCD-Rahmen
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(RetroColors.LcdBezel)
            .border(2.dp, RetroColors.ChassisBorder, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        val isCompact = maxHeight < 150.dp
        val resultFontSize = when {
            state.isError && isCompact -> 17.sp
            state.isError -> 20.sp
            isCompact -> 26.sp
            else -> 34.sp
        }
        val heardMaxLines = if (isCompact) 1 else 2

        // Eigentliches Oliv-LCD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
                .background(RetroColors.LcdBackground)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Obere LCD-Hälfte: Verlauf + dezentes Lösch-Icon
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = true
                ) {
                    items(state.history, key = { it.id }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onHistoryClick(entry) }
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = entry.expression,
                                fontFamily = LcdFont,
                                fontSize = 12.sp,
                                color = RetroColors.LcdInkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "= ${entry.result}",
                                fontFamily = LcdFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = RetroColors.LcdInk
                            )
                        }
                    }
                }

                if (state.history.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = strings.clearHistory,
                        tint = RetroColors.LcdInkMuted,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clickable { onClearHistory() }
                    )
                }
            }

            HorizontalDivider(
                color = RetroColors.LcdInk.copy(alpha = 0.2f),
                modifier = Modifier.padding(vertical = if (isCompact) 2.dp else 4.dp)
            )

            // Untere LCD-Hälfte: Voice-Transkript, Formel, Ergebnis
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                if (state.voiceTranscript.isNotBlank()) {
                    Text(
                        text = "» ${state.voiceTranscript}",
                        fontFamily = LcdFont,
                        fontSize = 12.sp,
                        color = RetroColors.LcdInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = state.expression,
                    fontFamily = LcdFont,
                    fontSize = 15.sp,
                    color = RetroColors.LcdInkMuted,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    minLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = state.result,
                    fontFamily = LcdFont,
                    fontSize = resultFontSize,
                    fontWeight = FontWeight.Bold,
                    color = RetroColors.LcdInk,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.isError && state.heardCandidates.isNotEmpty()) {
                    val heard = formatHeard(state.heardCandidates, state.language)
                    if (heard.isNotEmpty()) {
                        SelectionContainer {
                            Text(
                                text = heard,
                                fontFamily = LcdFont,
                                fontSize = 10.sp,
                                color = RetroColors.LcdInkMuted,
                                textAlign = TextAlign.End,
                                maxLines = heardMaxLines,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (state.secondaryReadout.isNotBlank()) {
                    Text(
                        text = state.secondaryReadout,
                        fontFamily = LcdFont,
                        fontSize = 11.sp,
                        color = RetroColors.LcdInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
