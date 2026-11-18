package com.lennonpetrick.musicplayer.core.domain.repository

import androidx.paging.PagingData
import com.lennonpetrick.musicplayer.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

internal interface SongRepository {

    /** Paged search results for [query], served from the cache and refreshed from the network. */
    fun searchSongs(query: String): Flow<PagingData<Song>>

    /** Emits the cached song whenever it changes, or null while it isn't cached. */
    fun observeSong(songId: Long): Flow<Song?>
}
