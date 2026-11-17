package com.lennonpetrick.musicplayer.core.design.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf<MusicPlayerColors> {
    error("MusicPlayerTheme is missing")
}
private val LocalTypography = staticCompositionLocalOf<MusicPlayerTypography> {
    error("MusicPlayerTheme is missing")
}
private val LocalShapes = staticCompositionLocalOf<MusicPlayerShapes> {
    error("MusicPlayerTheme is missing")
}

@Composable
internal fun MusicPlayerTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalColors provides DarkColors,
        LocalTypography provides DefaultTypography,
        LocalShapes provides DefaultShapes,
    ) {
        // This scheme just keeps its defaults (ripples, scrims) neutral on the dark design.
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = DarkColors.white,
                background = DarkColors.background00,
                surface = DarkColors.background00,
                onBackground = DarkColors.text03,
                onSurface = DarkColors.text03,
            ),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides DarkColors.text03,
                LocalTextStyle provides DefaultTypography.text16,
                content = content,
            )
        }
    }
}

internal object MusicPlayerTheme {

    val colors: MusicPlayerColors
        @Composable
        @ReadOnlyComposable
        get() = LocalColors.current

    val typography: MusicPlayerTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalTypography.current

    val shapes: MusicPlayerShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalShapes.current
}
