package com.lennonpetrick.musicplayer.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lennonpetrick.musicplayer.R

/** The text style tokens of the design copied from Figma. */
@Immutable
internal data class MusicPlayerTypography(
    val display32: TextStyle,
    val display24: TextStyle,
    val display20: TextStyle,
    val display18: TextStyle,
    val display16: TextStyle,
    val text16: TextStyle,
    val text14: TextStyle,
    val text12: TextStyle,
)

/**
 * The design uses Articulat CF, which requires a separate app license.
 * Figtree was chosen as a free alternative with similar proportions and appearance.
 * */
private val Figtree = FontFamily(
    figtree(FontWeight.Medium),
    figtree(FontWeight.SemiBold),
)

private fun figtree(weight: FontWeight) = Font(
    resId = R.font.figtree,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Figma line heights are multipliers of the font size. */
private fun textStyle(size: Int, weight: FontWeight, lineHeight: Float) = TextStyle(
    fontFamily = Figtree,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * lineHeight).sp,
    letterSpacing = 0.sp,
)

internal val DefaultTypography = MusicPlayerTypography(
    display32 = textStyle(size = 32, weight = FontWeight.SemiBold, lineHeight = 1.2f),
    display24 = textStyle(size = 24, weight = FontWeight.SemiBold, lineHeight = 1.2f),
    display20 = textStyle(size = 20, weight = FontWeight.SemiBold, lineHeight = 1.2f),
    display18 = textStyle(size = 18, weight = FontWeight.SemiBold, lineHeight = 1.08f),
    display16 = textStyle(size = 16, weight = FontWeight.SemiBold, lineHeight = 1.2f),
    text16 = textStyle(size = 16, weight = FontWeight.Medium, lineHeight = 1.2f),
    text14 = textStyle(size = 14, weight = FontWeight.Medium, lineHeight = 1.2f),
    text12 = textStyle(size = 12, weight = FontWeight.Medium, lineHeight = 1.4f),
)
