package com.lennonpetrick.musicplayer.feature.player.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode

/**
 * Play/pause, previous and next on the start, and repeat on the end.
 * Previous is always enabled since it restarts the first song.
 */
@Composable
internal fun PlayerControls(
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasNext: Boolean,
    repeatMode: RepeatMode,
    onTogglePlayPause: () -> Unit,
    onSkipToPrevious: () -> Unit,
    onSkipToNext: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The icon buttons are larger than their icons, so the spacing is reduced to keep the design's gaps.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayPauseButton(
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            onClick = onTogglePlayPause,
        )
        Spacer(modifier = Modifier.width(18.dp))
        ControlButton(
            icon = MusicPlayerIcons.SkipPrevious,
            contentDescription = stringResource(R.string.player_previous),
            onClick = onSkipToPrevious,
        )
        Spacer(modifier = Modifier.width(12.dp))
        ControlButton(
            icon = MusicPlayerIcons.SkipNext,
            contentDescription = stringResource(R.string.player_next),
            onClick = onSkipToNext,
            enabled = hasNext,
        )
        Spacer(modifier = Modifier.weight(1f))
        RepeatButton(repeatMode = repeatMode, onClick = onCycleRepeatMode)
    }
}

/** Shows a spinner instead of the icon while the song is buffering. */
@Composable
private fun PlayPauseButton(
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
) {
    val description = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play)
    val bufferingState = stringResource(R.string.player_buffering)
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(72.dp)
            .semantics {
                contentDescription = description
                if (isBuffering) stateDescription = bufferingState
            },
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MusicPlayerTheme.colors.white20A,
            contentColor = MusicPlayerTheme.colors.white,
        ),
    ) {
        when {
            isBuffering -> CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MusicPlayerTheme.colors.white,
                strokeWidth = 2.5.dp,
            )
            isPlaying -> Icon(
                painter = painterResource(MusicPlayerIcons.Pause),
                contentDescription = null,
            )
            else -> Icon(
                painter = painterResource(MusicPlayerIcons.Play),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun ControlButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = MusicPlayerTheme.colors.white,
            disabledContentColor = MusicPlayerTheme.colors.white25A,
        ),
    ) {
        Icon(painter = painterResource(icon), contentDescription = contentDescription)
    }
}

/**
 * Gray while off and white while on, with a small "1" when repeating the current song.
 * Screen readers read its label and mode apart, e.g. "Repeat, off".
 */
@Composable
private fun RepeatButton(repeatMode: RepeatMode, onClick: () -> Unit) {
    val description = stringResource(R.string.player_repeat)
    val modeDescription = stringResource(
        when (repeatMode) {
            RepeatMode.Off -> R.string.player_repeat_off
            RepeatMode.All -> R.string.player_repeat_all
            RepeatMode.One -> R.string.player_repeat_one
        },
    )

    val color = if (repeatMode == RepeatMode.Off)
        MusicPlayerTheme.colors.text00
    else MusicPlayerTheme.colors.white

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .semantics {
                contentDescription = description
                stateDescription = modeDescription
            },
    ) {
        Box {
            Icon(
                painter = painterResource(MusicPlayerIcons.Repeat),
                contentDescription = null,
                tint = color,
            )
            if (repeatMode == RepeatMode.One) {
                // A badge on the top-end of the icon to show the current song is being repeated.
                // Hidden from screen readers, since the button's mode already says it.
                Text(
                    text = "1",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-4).dp)
                        .clearAndSetSemantics {},
                    color = color,
                    style = MusicPlayerTheme.typography
                        .display16
                        .copy(fontSize = 10.sp, lineHeight = 10.sp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun PlayerControlsPreview() {
    MusicPlayerTheme {
        PlayerControls(
            isPlaying = false,
            isBuffering = false,
            hasNext = true,
            repeatMode = RepeatMode.Off,
            onTogglePlayPause = {},
            onSkipToPrevious = {},
            onSkipToNext = {},
            onCycleRepeatMode = {},
        )
    }
}

@Preview
@Composable
private fun PlayerControlsPlayingPreview() {
    MusicPlayerTheme {
        PlayerControls(
            isPlaying = true,
            isBuffering = false,
            hasNext = false,
            repeatMode = RepeatMode.One,
            onTogglePlayPause = {},
            onSkipToPrevious = {},
            onSkipToNext = {},
            onCycleRepeatMode = {},
        )
    }
}

@Preview
@Composable
private fun PlayerControlsBufferingPreview() {
    MusicPlayerTheme {
        PlayerControls(
            isPlaying = false,
            isBuffering = true,
            hasNext = true,
            repeatMode = RepeatMode.All,
            onTogglePlayPause = {},
            onSkipToPrevious = {},
            onSkipToNext = {},
            onCycleRepeatMode = {},
        )
    }
}
