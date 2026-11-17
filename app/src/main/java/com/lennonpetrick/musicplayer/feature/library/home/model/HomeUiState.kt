package com.lennonpetrick.musicplayer.feature.library.home.model

import androidx.compose.runtime.Immutable
import com.lennonpetrick.musicplayer.feature.library.model.SongUi

/**
 * The Home screen state. Search results aren't part of it: they're paged, so
 * they're exposed as their own `PagingData` flow.
 */
@Immutable
internal data class HomeUiState(
    val isSearchOpen: Boolean = false,
    /** True once the typed query settles on something to search, until it's cleared. */
    val showsSearchResults: Boolean = false,
    val recentlyPlayed: RecentlyPlayedUiState = RecentlyPlayedUiState.Loading,
)

@Immutable
internal sealed interface RecentlyPlayedUiState {
    data object Loading : RecentlyPlayedUiState
    data class Loaded(val songs: List<SongUi>) : RecentlyPlayedUiState
}
