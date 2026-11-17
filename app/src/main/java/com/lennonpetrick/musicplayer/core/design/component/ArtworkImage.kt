package com.lennonpetrick.musicplayer.core.design.component

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/**
 * Album artwork loaded from [url], cropped to [shape].
 * Shows a plain surface while loading, on error or without a URL.
 * The size comes from [modifier].
 */
@Composable
internal fun ArtworkImage(
    url: String?,
    modifier: Modifier = Modifier,
    shape: Shape = MusicPlayerTheme.shapes.small,
    contentDescription: String? = null,
) {
    val placeholder = ColorPainter(MusicPlayerTheme.colors.alphaInvert10)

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

@Preview
@Composable
private fun ArtworkImagePreview() {
    MusicPlayerTheme {
        ArtworkImage(url = null, modifier = Modifier.size(52.dp))
    }
}
