package de.voicecalc.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.voicecalc.ui.LocalUiStrings
import de.voicecalc.ui.fittedFontSp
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

    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .then(clickModifier)
            .padding(horizontal = 2.dp),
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
            val density = LocalDensity.current
            val effectiveSp = fittedFontSp(
                labelLength = label.length,
                widthDp = maxWidth.value,
                baseSp = fontSize.value,
                fontScale = density.fontScale
            )
            Text(
                text = label,
                color = contentColor,
                fontSize = effectiveSp.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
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
    val a11yLabel = if (isListening) strings.recordingActive else strings.holdToSpeak
    val labelText = if (isListening) strings.listening else strings.speak

    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .semantics {
                role = Role.Button
                contentDescription = a11yLabel
                onClick(label = a11yLabel) {
                    currentOnStart()
                    currentOnEnd()
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        currentOnStart()
                        try {
                            tryAwaitRelease()
                        } finally {
                            currentOnEnd()
                        }
                    }
                )
            }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val iconSizeDp = 18f * scale
        val gapDp = 5f * scale
        val textWidthDp = (maxWidth.value - iconSizeDp - gapDp).coerceAtLeast(0f)
        val density = LocalDensity.current
        val effectiveSp = fittedFontSp(
            labelLength = labelText.length,
            widthDp = textWidthDp,
            baseSp = 12f * fontScale,
            fontScale = density.fontScale
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gapDp.dp)
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(iconSizeDp.dp)
            )
            Text(
                text = labelText,
                color = Color.White,
                fontSize = effectiveSp.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (0.6f * fontScale).sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
