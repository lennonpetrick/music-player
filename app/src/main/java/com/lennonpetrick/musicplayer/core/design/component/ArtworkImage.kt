package com.lennonpetrick.musicplayer.core.design.component

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/**
 * Album artwork loaded from [url], cropped to [shape].
 * Shows a placeholder only while loading, on error or without a URL: a plain surface, with [placeholderIcon]
 * in its center if given. The size comes from [modifier].
 */
@Composable
internal fun ArtworkImage(
    url: String?,
    modifier: Modifier = Modifier,
    shape: Shape = MusicPlayerTheme.shapes.small,
    placeholderIcon: Painter? = null,
    contentDescription: String? = null,
) {
    val background = MusicPlayerTheme.colors.alphaInvert10
    val iconTint = MusicPlayerTheme.colors.element05
    val placeholder = remember(background, placeholderIcon, iconTint) {
        PlaceholderPainter(background = background, icon = placeholderIcon, iconTint = iconTint)
    }

    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier.clip(shape),
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = ContentScale.Crop,
    )
}

/** Fills the bounds with [background] and draws [icon]. */
private class PlaceholderPainter(
    private val background: Color,
    private val icon: Painter?,
    private val iconTint: Color,
) : Painter() {

    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(color = background)
        val icon = icon ?: return
        val iconSize = size.minDimension * PLACEHOLDER_ICON_FRACTION
        translate(left = (size.width - iconSize) / 2, top = (size.height - iconSize) / 2) {
            with(icon) {
                draw(
                    size = Size(iconSize, iconSize),
                    colorFilter = ColorFilter.tint(iconTint),
                )
            }
        }
    }
}

/** The icon's size in the design: 48dp in a 120dp cover. */
private const val PLACEHOLDER_ICON_FRACTION = 0.4f

@Preview
@Composable
private fun ArtworkImagePreview() {
    MusicPlayerTheme {
        ArtworkImage(url = null, modifier = Modifier.size(52.dp))
    }
}

@Preview
@Composable
private fun ArtworkImageWithPlaceholderPreview() {
    MusicPlayerTheme {
        ArtworkImage(
            url = null,
            modifier = Modifier.size(120.dp),
            shape = MusicPlayerTheme.shapes.extraLarge,
            placeholderIcon = painterResource(MusicPlayerIcons.MusicList),
        )
    }
}
