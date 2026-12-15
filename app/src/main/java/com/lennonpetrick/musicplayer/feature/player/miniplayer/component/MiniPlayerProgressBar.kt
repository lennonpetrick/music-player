package com.lennonpetrick.musicplayer.feature.player.miniplayer.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/**
 * A thin, non-interactive line showing how far the song is.
 * [progress] is read only while drawing, so its frequent changes don't recompose anything.
 * It's hidden from screen readers, as the full player is where the position is read.
 */
@Composable
internal fun MiniPlayerProgressBar(progress: () -> Float, modifier: Modifier = Modifier) {
    val inactiveColor = MusicPlayerTheme.colors.white25A
    val activeColor = MusicPlayerTheme.colors.white
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .clearAndSetSemantics {},
    ) {
        drawRect(color = inactiveColor)
        drawRect(color = activeColor, size = Size(width = size.width * progress(), height = size.height))
    }
}

@Preview(showBackground = true)
@Composable
private fun MiniPlayerProgressBarPreview() {
    MusicPlayerTheme {
        MiniPlayerProgressBar(progress = { 0.3f })
    }
}
