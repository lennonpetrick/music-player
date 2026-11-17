package com.lennonpetrick.musicplayer.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The color tokens of the design copied from Figma. */
@Immutable
internal data class MusicPlayerColors(
    // Base/Primary
    val black: Color,
    val white: Color,
    // Base/White Alpha
    val white10A: Color,
    val white15A: Color,
    val white20A: Color,
    val white25A: Color,
    val white50A: Color,
    val white60A: Color,
    val white70A: Color,
    val white90A: Color,
    // Base/Black Alpha
    val black70A: Color,
    // Dark/Background
    val background00: Color,
    val backgroundAlpha01: Color,
    // Dark/Text
    val text00: Color,
    val text01: Color,
    val text03: Color,
    // Dark/Element
    val element00: Color,
    val element03: Color,
    val element04: Color,
    val element05: Color,
    val element07: Color,
    // Dark/Alpha Invert
    val alphaInvert10: Color,
    val alphaInvert15: Color,
    val alphaInvert25: Color,
    val alphaInvert50: Color,
    val alphaInvert90: Color,
)

private val Black = Color(0xFF000000)
private val White = Color(0xFFFFFFFF)

/** The design is dark only. */
internal val DarkColors = MusicPlayerColors(
    black = Black,
    white = White,
    white10A = White.copy(alpha = 0.10f),
    white15A = White.copy(alpha = 0.15f),
    white20A = White.copy(alpha = 0.20f),
    white25A = White.copy(alpha = 0.25f),
    white50A = White.copy(alpha = 0.50f),
    white60A = White.copy(alpha = 0.60f),
    white70A = White.copy(alpha = 0.70f),
    white90A = White.copy(alpha = 0.90f),
    black70A = Black.copy(alpha = 0.70f),
    background00 = Black,
    backgroundAlpha01 = Color(0xFF262626).copy(alpha = 0.80f),
    text00 = Color(0xFF737373),
    text01 = Color(0xFFA8A8A8),
    text03 = White,
    element00 = Black,
    element03 = Color(0xFF545454),
    element04 = Color(0xFF858585),
    element05 = Color(0xFFBFBFBF),
    element07 = White,
    alphaInvert10 = White.copy(alpha = 0.10f),
    alphaInvert15 = White.copy(alpha = 0.15f),
    alphaInvert25 = White.copy(alpha = 0.25f),
    alphaInvert50 = White.copy(alpha = 0.50f),
    alphaInvert90 = White.copy(alpha = 0.90f),
)
