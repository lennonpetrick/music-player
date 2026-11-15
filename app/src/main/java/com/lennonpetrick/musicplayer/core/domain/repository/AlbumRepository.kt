package com.lennonpetrick.musicplayer.core.domain.repository

import com.lennonpetrick.musicplayer.core.domain.model.Album
import kotlinx.coroutines.flow.Flow

internal interface AlbumRepository {

    /** Emits the cached album whenever it changes. Emits nothing while the album isn't cached. */
    fun observeAlbum(albumId: Long): Flow<Album>

    /** Fetches the album from the network and updates the cache observed by [observeAlbum]. */
    suspend fun refreshAlbum(albumId: Long): Result<Unit>
}
