package com.lennonpetrick.musicplayer.feature.library.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.library.component.SongOptionsSheet
import com.lennonpetrick.musicplayer.feature.library.component.SongRow
import com.lennonpetrick.musicplayer.feature.library.component.previewSong
import com.lennonpetrick.musicplayer.feature.library.home.component.HomeHeader
import com.lennonpetrick.musicplayer.feature.library.home.component.SearchField
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiAction
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiEvent
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiState
import com.lennonpetrick.musicplayer.feature.library.home.model.RecentlyPlayedUiState
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchFooter
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchNotice
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchState
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun HomeScreen(
    onOpenPlayer: () -> Unit,
    onOpenAlbum: (albumId: Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchResults = viewModel.searchResults.collectAsLazyPagingItems()
    val queryState = rememberTextFieldState()

    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }.collect { query ->
            viewModel.onAction(HomeUiAction.QueryChanged(query))
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                HomeUiEvent.OpenPlayer -> onOpenPlayer()
            }
        }
    }

    HomeContent(
        uiState = uiState,
        searchResults = searchResults,
        queryState = queryState,
        onAction = viewModel::onAction,
        onOpenAlbum = onOpenAlbum,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    searchResults: LazyPagingItems<SongUi>,
    queryState: TextFieldState,
    onAction: (HomeUiAction) -> Unit,
    onOpenAlbum: (albumId: Long) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val focusRequester = remember { FocusRequester() }
    var optionsSong by remember { mutableStateOf<SongUi?>(null) }

    val closeSearch = {
        queryState.clearText()
        onAction(HomeUiAction.CloseSearch)
    }
    BackHandler(enabled = uiState.isSearchOpen, onBack = closeSearch)
    // Search keeps the focus while it's open, also when coming back to Home from another screen.
    LaunchedEffect(uiState.isSearchOpen) {
        if (uiState.isSearchOpen) focusRequester.requestFocus()
    }

    Scaffold(
        containerColor = MusicPlayerTheme.colors.background00,
        contentColor = MusicPlayerTheme.colors.text03,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Snackbar(
                    snackbarData = it,
                    containerColor = MusicPlayerTheme.colors.white,
                    contentColor = MusicPlayerTheme.colors.black,
                    actionColor = MusicPlayerTheme.colors.black,
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
        ) {
            HomeHeader(
                showsSearchButton = !uiState.isSearchOpen,
                onSearchClick = { onAction(HomeUiAction.OpenSearch) },
            )
            AnimatedVisibility(visible = uiState.isSearchOpen) {
                SearchField(
                    state = queryState,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    focusRequester = focusRequester,
                )
            }
            Crossfade(
                targetState = uiState.showsSearchResults,
                modifier = Modifier.weight(1f),
                label = "HomeList",
            ) { showsSearchResults ->
                val onSongClick = { song: SongUi -> onAction(HomeUiAction.SongClicked(song)) }
                val onMoreClick = { song: SongUi -> optionsSong = song }
                if (showsSearchResults) {
                    SearchResults(
                        results = searchResults,
                        snackbarHostState = snackbarHostState,
                        onSongClick = onSongClick,
                        onMoreClick = onMoreClick,
                    )
                } else {
                    RecentlyPlayed(
                        state = uiState.recentlyPlayed,
                        onSongClick = onSongClick,
                        onMoreClick = onMoreClick,
                    )
                }
            }
        }
    }

    optionsSong?.let { song ->
        SongOptionsSheet(
            song = song,
            onViewAlbum = {
                optionsSong = null
                onOpenAlbum(song.albumId)
            },
            onDismiss = { optionsSong = null },
        )
    }
}

@Composable
private fun RecentlyPlayed(
    state: RecentlyPlayedUiState,
    onSongClick: (SongUi) -> Unit,
    onMoreClick: (SongUi) -> Unit,
) {
    when (state) {
        RecentlyPlayedUiState.Loading -> Unit
        is RecentlyPlayedUiState.Loaded -> if (state.songs.isEmpty()) {
            Message(text = stringResource(R.string.library_recently_played_empty))
        } else {
            LazyColumn(contentPadding = ListPadding, modifier = Modifier.fillMaxSize()) {
                items(items = state.songs, key = { song -> song.id }) { song ->
                    SongRow(
                        song = song,
                        onClick = { onSongClick(song) },
                        onMoreClick = { onMoreClick(song) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchResults(
    results: LazyPagingItems<SongUi>,
    snackbarHostState: SnackbarHostState,
    onSongClick: (SongUi) -> Unit,
    onMoreClick: (SongUi) -> Unit,
) {
    val refresh = results.loadState.refresh
    val searchState = SearchStateMapper.map(
        refresh = refresh,
        append = results.loadState.append,
        itemCount = results.itemCount,
    )
    val notice = (searchState as? SearchState.Results)?.notice
    val offlineNotice = stringResource(R.string.library_search_offline_notice)
    val refreshFailedNotice = stringResource(R.string.library_search_error_notice)
    val retryLabel = stringResource(R.string.library_retry)

    // Keyed on the load state, so a refresh that fails again shows the notice again.
    LaunchedEffect(refresh, notice) {
        when (notice) {
            SearchNotice.Offline -> snackbarHostState.showSnackbar(offlineNotice)
            SearchNotice.RefreshFailed -> {
                val result = snackbarHostState.showSnackbar(
                    refreshFailedNotice,
                    actionLabel = retryLabel,
                )
                if (result == SnackbarResult.ActionPerformed) results.retry()
            }
            null -> Unit
        }
    }

    when (searchState) {
        SearchState.Loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = MusicPlayerTheme.colors.text03)
        }
        is SearchState.Error -> Message(
            text = stringResource(
                if (searchState.isOffline)
                    R.string.library_search_offline
                else R.string.library_search_error,
            ),
            onRetry = results::retry,
        )
        SearchState.NoResults -> Message(
            text = stringResource(R.string.library_search_no_results),
        )
        is SearchState.Results -> {
            val pullToRefreshState = rememberPullToRefreshState()
            val isRefreshing = refresh is LoadState.Loading
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = results::refresh,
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
                LazyColumn(contentPadding = ListPadding, modifier = Modifier.fillMaxSize()) {
                    items(
                        count = results.itemCount,
                        key = results.itemKey { song -> song.id },
                    ) { index ->
                        results[index]?.let { song ->
                            SongRow(
                                song = song,
                                onClick = { onSongClick(song) },
                                onMoreClick = { onMoreClick(song) },
                            )
                        }
                    }
                    item(key = "footer") {
                        SearchResultsFooter(footer = searchState.footer, onRetry = results::retry)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultsFooter(footer: SearchFooter, onRetry: () -> Unit) {
    when (footer) {
        SearchFooter.None -> Unit
        SearchFooter.Loading -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MusicPlayerTheme.colors.text03)
        }
        SearchFooter.Error -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.library_search_load_more_error),
                style = MusicPlayerTheme.typography.text14,
                color = MusicPlayerTheme.colors.text01,
            )
            RetryButton(onClick = onRetry)
        }
    }
}

/** A centered message for empty and error states, the design has none of its own. */
@Composable
private fun Message(text: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            style = MusicPlayerTheme.typography.text14,
            color = MusicPlayerTheme.colors.text01,
            textAlign = TextAlign.Center,
        )
        onRetry?.let { RetryButton(onClick = it) }
    }
}

@Composable
private fun RetryButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = stringResource(R.string.library_retry),
            style = MusicPlayerTheme.typography.display16,
            color = MusicPlayerTheme.colors.text03,
        )
    }
}

private val ListPadding = PaddingValues(top = 8.dp, bottom = 8.dp)

private val PreviewSongs = listOf(
    previewSong(id = 1L, title = "Purple Rain", artistName = "Prince"),
    previewSong(id = 2L, title = "Power Of Equality", artistName = "Red Hot Chili Peppers"),
    previewSong(id = 3L, title = "Something", artistName = "The Beatles"),
)

@Composable
private fun HomeContentPreview(
    uiState: HomeUiState,
    searchResults: PagingData<SongUi> = PagingData.empty(),
) {
    MusicPlayerTheme {
        HomeContent(
            uiState = uiState,
            searchResults = flowOf(searchResults).collectAsLazyPagingItems(),
            queryState = rememberTextFieldState(),
            onAction = {},
            onOpenAlbum = {},
        )
    }
}

@Preview
@Composable
private fun RecentlyPlayedPreview() {
    HomeContentPreview(
        uiState = HomeUiState(
            recentlyPlayed = RecentlyPlayedUiState.Loaded(PreviewSongs),
        ),
    )
}

@Preview
@Composable
private fun RecentlyPlayedEmptyPreview() {
    HomeContentPreview(
        uiState = HomeUiState(
            recentlyPlayed = RecentlyPlayedUiState.Loaded(emptyList()),
        ),
    )
}

@Preview
@Composable
private fun SearchResultsPreview() {
    HomeContentPreview(
        uiState = HomeUiState(isSearchOpen = true, showsSearchResults = true),
        searchResults = PagingData.from(PreviewSongs),
    )
}

@Preview
@Composable
private fun SearchErrorPreview() {
    val error = LoadState.Error(IllegalStateException())
    HomeContentPreview(
        uiState = HomeUiState(isSearchOpen = true, showsSearchResults = true),
        searchResults = PagingData.empty(
            sourceLoadStates = LoadStates(refresh = error, prepend = error, append = error),
        ),
    )
}
