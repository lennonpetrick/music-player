package com.lennonpetrick.musicplayer.app.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Continues the system splash: it starts with the same solid color and note, fades
 * the design's gradient in, then calls [onFinished].
 */
@Composable
internal fun SplashScreen(onFinished: () -> Unit) {
    val gradientAlpha = remember { Animatable(0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        gradientAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = FADE_IN_MILLIS),
        )
        currentOnFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.splash_background))
            .drawBehind {
                drawRect(
                    brush = splashGradient(size.width, size.height),
                    alpha = gradientAlpha.value,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.img_music_note),
            contentDescription = null,
            modifier = Modifier.size(100.dp),
        )
    }
}

/** Function to make gradient effect like in the design. */
private fun splashGradient(width: Float, height: Float): Brush {
    val angle = Math.toRadians(GRADIENT_ANGLE_DEGREES)
    // CSS angles start pointing up and go clockwise; y grows downwards in Compose.
    val direction = Offset(sin(angle).toFloat(), -cos(angle).toFloat())
    val halfLength = (abs(width * direction.x) + abs(height * direction.y)) / 2
    val center = Offset(width / 2, height / 2)

    return Brush.linearGradient(
        GRADIENT_BLACK_STOP to Color.Black,
        1f to GradientEndColor,
        start = center - direction * halfLength,
        end = center + direction * halfLength,
    )
}

private const val FADE_IN_MILLIS = 600
private const val GRADIENT_ANGLE_DEGREES = 60.69
private const val GRADIENT_BLACK_STOP = 0.33573f
private val GradientEndColor = Color(0xFF00343E)

@Preview
@Composable
private fun SplashScreenPreview() {
    SplashScreen(onFinished = {})
}
