package com.lennonpetrick.musicplayer.feature.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.ArtworkImage
import com.lennonpetrick.musicplayer.core.design.component.MessageSnackbarHost
import com.lennonpetrick.musicplayer.core.design.component.TopBar
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode
import com.lennonpetrick.musicplayer.feature.player.component.PlayerControls
import com.lennonpetrick.musicplayer.feature.player.component.PlayerOptionsSheet
import com.lennonpetrick.musicplayer.feature.player.component.PlayerSeekBar
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiEvent
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiState
import kotlinx.coroutines.launch

@Composable
internal fun PlayerScreen(
    onOpenAlbum: (albumId: Long) -> Unit,
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val offlineError = stringResource(R.string.player_error_offline)
    val error = stringResource(R.string.player_error)
    val retryLabel = stringResource(R.string.player_retry)

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is PlayerUiEvent.OpenAlbum -> onOpenAlbum(event.albumId)
                is PlayerUiEvent.ShowPlaybackError -> launch {
                    val message = if (event.isOffline) offlineError else error
                    val result = snackbarHostState.showSnackbar(message, actionLabel = retryLabel)

                    if (result == SnackbarResult.ActionPerformed)
                        viewModel.onAction(PlayerUiAction.Retry)
                }
            }
        }
    }

    PlayerContent(
        uiState = uiState,
        // Read lazily, so only the seek bar recomposes as the progress changes.
        progress = { progress },
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onBack = onBack,
    )
}

/** The screen for a given state, apart from the ViewModel so it can be previewed and UI tested. */
@Composable
internal fun PlayerContent(
    uiState: PlayerUiState,
    progress: () -> PlayerProgressUi,
    snackbarHostState: SnackbarHostState,
    onAction: (PlayerUiAction) -> Unit,
    onBack: () -> Unit,
) {
    var showOptions by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MusicPlayerTheme.colors.background00,
        contentColor = MusicPlayerTheme.colors.text03,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { MessageSnackbarHost(hostState = snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TopBar(
                title = stringResource(R.string.player_title),
                onBack = onBack,
                actions = {
                    if (uiState is PlayerUiState.Loaded) {
                        IconButton(onClick = { showOptions = true }) {
                            Icon(
                                painter = painterResource(MusicPlayerIcons.More),
                                contentDescription = stringResource(R.string.player_more_options),
                            )
                        }
                    }
                },
            )
            when (uiState) {
                // Reading the song from the cache is quick, so nothing is shown meanwhile to avoid a flash.
                PlayerUiState.Loading -> Unit
                PlayerUiState.Empty -> NothingPlaying()
                is PlayerUiState.Loaded -> NowPlaying(
                    uiState = uiState,
                    progress = progress,
                    onAction = onAction,
                )
            }
        }
    }

    val song = (uiState as? PlayerUiState.Loaded)?.song
    if (showOptions && song != null) {
        PlayerOptionsSheet(
            song = song,
            onViewAlbum = {
                showOptions = false
                onAction(PlayerUiAction.ViewAlbum)
            },
            onDismiss = { showOptions = false },
        )
    }
}

@Composable
private fun NowPlaying(
    uiState: PlayerUiState.Loaded,
    progress: () -> PlayerProgressUi,
    onAction: (PlayerUiAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 20.dp),
    ) {
        // The cover takes the free space, shrinking on short screens.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            ArtworkImage(
                url = uiState.song.artworkUrl,
                modifier = Modifier
                    .sizeIn(maxWidth = 264.dp, maxHeight = 264.dp)
                    .aspectRatio(1f, matchHeightConstraintsFirst = true),
                shape = MusicPlayerTheme.shapes.extraLarge,
                placeholderIcon = painterResource(MusicPlayerIcons.MusicList),
            )
        }
        SongInfo(
            song = uiState.song,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        PlayerSeekBar(
            progress = progress,
            onSeek = { fraction -> onAction(PlayerUiAction.Seek(fraction)) },
            onSeekFinished = { onAction(PlayerUiAction.SeekFinished) },
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        PlayerControls(
            isPlaying = uiState.isPlaying,
            isBuffering = uiState.isBuffering,
            hasNext = uiState.hasNext,
            repeatMode = uiState.repeatMode,
            onTogglePlayPause = { onAction(PlayerUiAction.TogglePlayPause) },
            onSkipToPrevious = { onAction(PlayerUiAction.SkipToPrevious) },
            onSkipToNext = { onAction(PlayerUiAction.SkipToNext) },
            onCycleRepeatMode = { onAction(PlayerUiAction.CycleRepeatMode) },
        )
    }
}

@Composable
private fun SongInfo(song: PlayerSongUi, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = song.title,
            modifier = Modifier.semantics { heading() },
            style = MusicPlayerTheme.typography.display32,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = song.artistName,
            style = MusicPlayerTheme.typography.text16,
            color = MusicPlayerTheme.colors.white70A,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NothingPlaying() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.player_nothing_playing),
            // Read out when it replaces the player.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MusicPlayerTheme.typography.text14,
            color = MusicPlayerTheme.colors.text01,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PlayerContentPreview(uiState: PlayerUiState) {
    MusicPlayerTheme {
        PlayerContent(
            uiState = uiState,
            progress = {
                PlayerProgressUi(
                    fraction = 0.3f,
                    elapsed = "0:09",
                    remaining = "-0:21",
                    duration = "0:30",
                    canSeek = true,
                )
            },
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PlayerLoadedPreview() {
    PlayerContentPreview(
        uiState = PlayerUiState.Loaded(
            song = PlayerSongUi(
                title = "Get Lucky",
                artistName = "Daft Punk feat. Pharrell Williams",
                albumId = 10L,
                artworkUrl = null,
            ),
            isPlaying = false,
            isBuffering = false,
            hasNext = true,
            repeatMode = RepeatMode.Off,
        ),
    )
}

@Preview
@Composable
private fun PlayerEmptyPreview() {
    PlayerContentPreview(uiState = PlayerUiState.Empty)
}
