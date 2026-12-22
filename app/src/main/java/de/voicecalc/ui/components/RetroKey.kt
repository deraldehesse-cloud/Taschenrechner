package de.voicecalc.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.voicecalc.ui.LocalUiStrings
import de.voicecalc.ui.theme.RetroColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RetroKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RetroColors.KeyDigit,
    contentColor: Color = Color.White,
    fontSize: TextUnit = 18.sp,
    icon: ImageVector? = null,
    iconSize: Dp = 20.dp,
    contentDescription: String? = null,
    onLongClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(8.dp)

    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }
        )
    } else {
        Modifier.clickable {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .then(clickModifier),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription ?: label,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        } else {
            Text(
                text = label,
                color = contentColor,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PushToTalkKey(
    isListening: Boolean,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1f
) {
    val haptic = LocalHapticFeedback.current
    val strings = LocalUiStrings.current
    val currentOnStart by rememberUpdatedState(onPressStart)
    val currentOnEnd by rememberUpdatedState(onPressEnd)

    val fontScale = scale.coerceAtLeast(0.6f)
    val shape = RoundedCornerShape(10.dp)
    val bgColor = if (isListening) RetroColors.KeyPttActive else RetroColors.KeyPttIdle

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentOnStart()
                        tryAwaitRelease()
                        currentOnEnd()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                contentDescription = if (isListening) strings.recordingActive else strings.holdToSpeak,
                tint = Color.White,
                modifier = Modifier.size((18f * scale).dp)
            )
            Text(
                text = if (isListening) strings.listening else strings.speak,
                color = Color.White,
                fontSize = (12f * fontScale).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (0.6f * fontScale).sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
