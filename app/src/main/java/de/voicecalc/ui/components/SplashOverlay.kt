package de.voicecalc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import de.voicecalc.R
import kotlinx.coroutines.delay

private const val LOGO_ASPECT_RATIO = 3f / 4f

@Composable
fun SplashOverlay(onFinished: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 150)
        )
        delay(650L)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 300)
        )
        currentOnFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(Color.Black)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val cardWidth = minOf(maxWidth * 0.70f, maxHeight * 0.60f * LOGO_ASPECT_RATIO)
        Image(
            painter = painterResource(id = R.drawable.attic_guy_productions_dark),
            contentDescription = "Attic Guy Production",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(cardWidth)
                .aspectRatio(LOGO_ASPECT_RATIO)
                .clip(RoundedCornerShape(16.dp))
                .graphicsLayer { alpha = logoAlpha.value }
        )
    }
}
