package com.lennonpetrick.musicplayer.feature.library.home

import androidx.paging.LoadState
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchFooter
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchNotice
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchState

/**
 * Decides what the search results show.
 * Cached results are always preferred over an error, since searches are offline first:
 * a failed refresh with cached results only shows a notice.
 */
internal object SearchStateMapper {

    fun map(refresh: LoadState, append: LoadState, itemCount: Int): SearchState = when {
        itemCount == 0 && refresh is LoadState.Loading -> SearchState.Loading
        itemCount == 0 && refresh is LoadState.Error -> SearchState.Error(
            isOffline = refresh.isOffline(),
        )
        itemCount == 0 -> SearchState.NoResults
        else -> SearchState.Results(
            notice = (refresh as? LoadState.Error)?.let { error ->
                if (error.isOffline()) SearchNotice.Offline else SearchNotice.RefreshFailed
            },
            footer = when (append) {
                is LoadState.Loading -> SearchFooter.Loading
                is LoadState.Error -> SearchFooter.Error
                is LoadState.NotLoading -> SearchFooter.None
            },
        )
    }

    private fun LoadState.Error.isOffline(): Boolean = error is DataError.Network
}
