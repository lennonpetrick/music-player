package com.lennonpetrick.musicplayer.feature.library.home.model

/** What the search results area shows, derived from Paging's load states. */
internal sealed interface SearchState {

    /** The first load, with nothing cached to show yet. */
    data object Loading : SearchState

    /** The first load failed with nothing cached, offline or for another reason. */
    data class Error(val isOffline: Boolean) : SearchState

    data object NoResults : SearchState

    /**
     * Results to list. [notice] tells why a refresh failed while showing cached results,
     * and [footer] the state of loading the next page.
     */
    data class Results(
        val notice: SearchNotice? = null,
        val footer: SearchFooter = SearchFooter.None,
    ) : SearchState
}

internal enum class SearchNotice { Offline, RefreshFailed }

internal enum class SearchFooter { None, Loading, Error }
