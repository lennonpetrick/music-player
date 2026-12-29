package com.lennonpetrick.musicplayer.feature.player.miniplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.ArtworkImage
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.player.miniplayer.component.MiniPlayerProgressBar
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiState

/**
 * The mini player, to float over a screen's content at its bottom.
 * [onHeightChange] reports its height, zero while hidden, so the content can leave room for it.
 */
@Composable
internal fun MiniPlayer(
    onOpenPlayer: () -> Unit,
    onHeightChange: (Dp) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MiniPlayerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    MiniPlayerContent(
        uiState = uiState,
        // Read lazily, so only the progress bar redraws as the progress changes.
        progress = { progress },
        onAction = viewModel::onAction,
        onOpenPlayer = onOpenPlayer,
        onHeightChange = onHeightChange,
        modifier = modifier,
    )
}

/** The mini player for a given state, apart from the ViewModel so it can be previewed and UI tested. */
@Composable
internal fun MiniPlayerContent(
    uiState: MiniPlayerUiState,
    progress: () -> Float,
    onAction: (MiniPlayerUiAction) -> Unit,
    onOpenPlayer: () -> Unit,
    onHeightChange: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState !is MiniPlayerUiState.Visible) {
        LaunchedEffect(Unit) { onHeightChange(0.dp) }
        return
    }

    val density = LocalDensity.current
    // Rounded on top only, as the bottom reaches the screen's edge.
    val shape = MusicPlayerTheme.shapes
        .large
        .copy(
            bottomStart = CornerSize(0.dp),
            bottomEnd = CornerSize(0.dp),
        )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size -> onHeightChange(with(density) { size.height.toDp() }) }
            .shadow(elevation = 8.dp, shape = shape)
            // Opaque, as it floats over the list.
            .background(MusicPlayerTheme.colors.backgroundAlpha01.copy(alpha = 1f), shape),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        onClickLabel = stringResource(R.string.mini_player_open),
                        role = Role.Button,
                        onClick = onOpenPlayer,
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArtworkImage(url = uiState.song.artworkUrl, modifier = Modifier.size(48.dp))
                SongInfo(song = uiState.song, modifier = Modifier.weight(1f))
            }
            PlayPauseButton(
                isPlaying = uiState.isPlaying,
                isBuffering = uiState.isBuffering,
                onClick = { onAction(MiniPlayerUiAction.TogglePlayPause) },
            )
        }
        MiniPlayerProgressBar(progress = progress)
        // Keeps the content clear of the navigation bar, while the card still reaches behind it.
        Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
    }
}

@Composable
private fun SongInfo(song: MiniPlayerSongUi, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = song.title,
            style = MusicPlayerTheme.typography.text16,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = song.artistName,
            style = MusicPlayerTheme.typography.text12,
            color = MusicPlayerTheme.colors.text01,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
        modifier = Modifier.semantics {
            contentDescription = description
            if (isBuffering) stateDescription = bufferingState
        },
    ) {
        if (isBuffering) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MusicPlayerTheme.colors.white,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                painter = painterResource(if (isPlaying) MusicPlayerIcons.Pause else MusicPlayerIcons.Play),
                contentDescription = null,
                tint = MusicPlayerTheme.colors.white,
            )
        }
    }
}

@Composable
private fun MiniPlayerPreview(isPlaying: Boolean, isBuffering: Boolean = false) {
    MusicPlayerTheme {
        MiniPlayerContent(
            uiState = MiniPlayerUiState.Visible(
                song = MiniPlayerSongUi(
                    title = "Get Lucky",
                    artistName = "Daft Punk feat. Pharrell Williams",
                    artworkUrl = null,
                ),
                isPlaying = isPlaying,
                isBuffering = isBuffering,
            ),
            progress = { 0.3f },
            onAction = {},
            onOpenPlayer = {},
            onHeightChange = {},
        )
    }
}

@Preview
@Composable
private fun MiniPlayerPausedPreview() {
    MiniPlayerPreview(isPlaying = false)
}

@Preview
@Composable
private fun MiniPlayerPlayingPreview() {
    MiniPlayerPreview(isPlaying = true)
}

@Preview
@Composable
private fun MiniPlayerBufferingPreview() {
    MiniPlayerPreview(isPlaying = false, isBuffering = true)
}
