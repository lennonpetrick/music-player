package com.lennonpetrick.musicplayer.feature.player.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi

/**
 * The seek bar with the elapsed and remaining times under it.
 * [progress] is read only here, so its frequent changes don't recompose the rest of the screen.
 * Screen readers read the position as time, e.g. "0:09 of 0:30", so the times under it are
 * hidden from them to avoid reading the position twice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerSeekBar(
    progress: () -> PlayerProgressUi,
    onSeek: (fraction: Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = progress()
    val seekDescription = stringResource(R.string.player_seek)
    val seekState = stringResource(R.string.player_seek_state, current.elapsed, current.duration)

    Column(modifier = modifier.fillMaxWidth()) {
        Slider(
            value = current.fraction,
            onValueChange = onSeek,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = seekDescription
                    stateDescription = seekState
                },
            enabled = current.canSeek,
            onValueChangeFinished = onSeekFinished,
            thumb = { Thumb() },
            track = { sliderState -> Track(fraction = sliderState.value) },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp)
                .clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Time(text = current.elapsed)
            Time(text = current.remaining)
        }
    }
}

@Composable
private fun Thumb() {
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(MusicPlayerTheme.colors.white, CircleShape),
    )
}

@Composable
private fun Track(fraction: Float) {
    val inactiveColor = MusicPlayerTheme.colors.white25A
    val activeColor = MusicPlayerTheme.colors.white70A
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp),
    ) {
        val cornerRadius = CornerRadius(size.height / 2)
        drawRoundRect(color = inactiveColor, cornerRadius = cornerRadius)
        drawRoundRect(
            color = activeColor,
            size = Size(width = size.width * fraction, height = size.height),
            cornerRadius = cornerRadius,
        )
    }
}

@Composable
private fun Time(text: String) {
    Text(
        text = text,
        style = MusicPlayerTheme.typography.text12,
        color = MusicPlayerTheme.colors.white60A,
    )
}

@Preview
@Composable
private fun PlayerSeekBarPreview() {
    MusicPlayerTheme {
        PlayerSeekBar(
            progress = {
                PlayerProgressUi(
                    fraction = 0.3f,
                    elapsed = "0:09",
                    remaining = "-0:21",
                    duration = "0:30",
                    canSeek = true,
                )
            },
            onSeek = {},
            onSeekFinished = {},
        )
    }
}
