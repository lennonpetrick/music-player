package com.lennonpetrick.musicplayer.feature.library.album.model

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface AlbumUiState {

    /** The album isn't cached yet and is being fetched. */
    data object Loading : AlbumUiState

    /** The album isn't cached and couldn't be fetched. */
    data class Error(val isOffline: Boolean) : AlbumUiState

    /**
     * The cached album, kept while it refreshes.
     * [notice] tells a failed refresh, until it's shown.
     */
    data class Loaded(
        val album: AlbumUi,
        val isRefreshing: Boolean = false,
        val notice: AlbumNotice? = null,
    ) : AlbumUiState
}

/** Why the shown album couldn't be refreshed. */
internal enum class AlbumNotice { Offline, RefreshFailed }
