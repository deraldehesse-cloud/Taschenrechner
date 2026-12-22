package de.voicecalc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.voicecalc.BuildConfig
import de.voicecalc.ui.LocalUiStrings
import de.voicecalc.update.UpdateViewModel.UpdateState
import de.voicecalc.ui.theme.RetroColors

@Composable
fun UpdateDialog(
    state: UpdateState,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val info = when (state) {
        is UpdateState.Available -> state.info
        is UpdateState.Downloading -> state.info
        is UpdateState.NeedsPermission -> state.info
        is UpdateState.Error -> state.info
        UpdateState.Idle -> return
    }
    val downloading = state is UpdateState.Downloading
    val progress = (state as? UpdateState.Downloading)?.progress ?: 0f
    val strings = LocalUiStrings.current

    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        containerColor = RetroColors.Chassis,
        titleContentColor = Color.LightGray,
        textContentColor = Color.LightGray,
        title = {
            Text(
                text = strings.updateAvailable,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME} → v${info.versionName}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = Color.LightGray
                )
                when (state) {
                    is UpdateState.Downloading -> {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = RetroColors.KeyEquals,
                            trackColor = RetroColors.KeyDigit
                        )
                        Text(
                            text = strings.downloading((progress * 100).toInt()),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    is UpdateState.NeedsPermission -> {
                        Text(
                            text = strings.installUnknownAppsHint,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    is UpdateState.Error -> {
                        Text(
                            text = strings.downloadFailed,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = RetroColors.KeyClear
                        )
                    }
                    else -> Unit
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateState.Error -> {
                    TextButton(onClick = onUpdate) {
                        Text(
                            strings.retry,
                            fontFamily = FontFamily.Monospace,
                            color = RetroColors.KeyEquals
                        )
                    }
                }
                else -> {
                    TextButton(
                        onClick = onUpdate,
                        enabled = !downloading
                    ) {
                        Text(
                            strings.install,
                            fontFamily = FontFamily.Monospace,
                            color = if (downloading) Color.Gray else RetroColors.KeyEquals
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (!downloading) {
                TextButton(onClick = onDismiss) {
                    Text(
                        strings.later,
                        fontFamily = FontFamily.Monospace,
                        color = Color.Gray
                    )
                }
            }
        }
    )
}

@Composable
fun UpdateIndicator(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(RetroColors.KeyDigit)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(RetroColors.LedHandsFree)
        )
        Text(
            text = "UPD",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.LightGray
        )
    }
}
