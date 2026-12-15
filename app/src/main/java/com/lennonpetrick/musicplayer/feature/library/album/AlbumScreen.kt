package com.lennonpetrick.musicplayer.feature.library.album

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.MessageSnackbarHost
import com.lennonpetrick.musicplayer.core.design.component.TopBar
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.library.album.component.AlbumHeader
import com.lennonpetrick.musicplayer.feature.library.album.component.AlbumTrackRow
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumNotice
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUi
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiAction
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiEvent
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiState
import com.lennonpetrick.musicplayer.feature.library.component.Message
import com.lennonpetrick.musicplayer.feature.library.component.previewSong
import com.lennonpetrick.musicplayer.feature.player.miniplayer.LocalMiniPlayerHeight

@Composable
internal fun AlbumScreen(
    albumId: Long,
    onOpenPlayer: () -> Unit,
    onBack: () -> Unit,
    viewModel: AlbumViewModel = hiltViewModel<AlbumViewModel, AlbumViewModel.Factory>(
        creationCallback = { factory -> factory.create(albumId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                AlbumUiEvent.OpenPlayer -> onOpenPlayer()
            }
        }
    }

    AlbumContent(uiState = uiState, onAction = viewModel::onAction, onBack = onBack)
}

/** The screen for a given state, apart from the ViewModel so it can be previewed and UI tested. */
@Composable
internal fun AlbumContent(
    uiState: AlbumUiState,
    onAction: (AlbumUiAction) -> Unit,
    onBack: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val notice = (uiState as? AlbumUiState.Loaded)?.notice
    val offlineNotice = stringResource(R.string.library_album_offline_notice)
    val refreshFailedNotice = stringResource(R.string.library_album_error_notice)
    val retryLabel = stringResource(R.string.library_retry)
    val miniPlayerHeight = LocalMiniPlayerHeight.current

    LaunchedEffect(notice) {
        val result = when (notice) {
            AlbumNotice.Offline -> snackbarHostState.showSnackbar(message = offlineNotice)
            AlbumNotice.RefreshFailed -> snackbarHostState.showSnackbar(
                message = refreshFailedNotice,
                actionLabel = retryLabel,
            )
            null -> return@LaunchedEffect
        }

        onAction(AlbumUiAction.NoticeShown)

        if (result == SnackbarResult.ActionPerformed) onAction(AlbumUiAction.Refresh)
    }

    Scaffold(
        containerColor = MusicPlayerTheme.colors.background00,
        contentColor = MusicPlayerTheme.colors.text03,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            MessageSnackbarHost(
                hostState = snackbarHostState,
                // Above the mini player, which already keeps clear of the navigation bar.
                modifier = Modifier
                    .padding(bottom = miniPlayerHeight)
                    .consumeWindowInsets(PaddingValues(bottom = miniPlayerHeight)),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TopBar(
                title = (uiState as? AlbumUiState.Loaded)?.album?.title.orEmpty(),
                onBack = onBack,
            )
            Box(modifier = Modifier.weight(1f)) {
                when (uiState) {
                    AlbumUiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MusicPlayerTheme.colors.text03)
                    }
                    is AlbumUiState.Error -> Message(
                        text = stringResource(
                            if (uiState.isOffline)
                                R.string.library_album_offline
                            else R.string.library_album_error,
                        ),
                        onRetry = { onAction(AlbumUiAction.Refresh) },
                    )
                    is AlbumUiState.Loaded -> AlbumTracks(
                        album = uiState.album,
                        isRefreshing = uiState.isRefreshing,
                        onAction = onAction,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlbumTracks(
    album: AlbumUi,
    isRefreshing: Boolean,
    onAction: (AlbumUiAction) -> Unit,
) {
    val pullToRefreshState = rememberPullToRefreshState()
    val listState = rememberLazyListState()
    val navigationBarPadding = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
    // The mini player's height already includes the navigation bar.
    val bottomPadding = maxOf(navigationBarPadding, LocalMiniPlayerHeight.current)

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onAction(AlbumUiAction.Refresh) },
        modifier = Modifier.fillMaxSize(),
        state = pullToRefreshState,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MusicPlayerTheme.colors.element03,
                color = MusicPlayerTheme.colors.text03,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .fadingTopEdge(listState = listState, fadeHeight = 32.dp),
            state = listState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp + bottomPadding),
        ) {
            item(key = "header") {
                AlbumHeader(
                    title = album.title,
                    artistName = album.artistName,
                    artworkUrl = album.artworkUrl,
                    modifier = Modifier.padding(bottom = 32.dp),
                )
            }
            itemsIndexed(items = album.tracks, key = { _, track -> track.id }) { index, track ->
                AlbumTrackRow(track = track, onClick = { onAction(AlbumUiAction.TrackClicked(index)) })
            }
        }
    }
}

/**
 * Fades the content out at the top edge as it scrolls under the top bar.
 * The fade grows with the scroll, so the header isn't faded while the list is at its top.
 */
private fun Modifier.fadingTopEdge(listState: LazyListState, fadeHeight: Dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val maxFadePx = fadeHeight.toPx()
        val scrolledPx = if (listState.firstVisibleItemIndex > 0) {
            maxFadePx
        } else {
            listState.firstVisibleItemScrollOffset.toFloat()
        }
        val fadePx = scrolledPx.coerceAtMost(maxFadePx)
        if (fadePx > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to Color.Black,
                    endY = fadePx,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }

private val PreviewAlbum = AlbumUi(
    title = "Discovery",
    artistName = "Daft Punk",
    artworkUrl = null,
    tracks = listOf(
        previewSong(id = 1L, title = "One More Time", artistName = "Daft Punk"),
        previewSong(id = 2L, title = "Aerodynamic", artistName = "Daft Punk"),
        previewSong(id = 3L, title = "Digital Love", artistName = "Daft Punk"),
    ),
)

@Composable
private fun AlbumContentPreview(uiState: AlbumUiState) {
    MusicPlayerTheme {
        AlbumContent(uiState = uiState, onAction = {}, onBack = {})
    }
}

@Preview
@Composable
private fun AlbumLoadedPreview() {
    AlbumContentPreview(uiState = AlbumUiState.Loaded(album = PreviewAlbum))
}

@Preview
@Composable
private fun AlbumLoadingPreview() {
    AlbumContentPreview(uiState = AlbumUiState.Loading)
}

@Preview
@Composable
private fun AlbumErrorPreview() {
    AlbumContentPreview(uiState = AlbumUiState.Error(isOffline = true))
}
