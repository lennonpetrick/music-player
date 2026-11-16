package com.lennonpetrick.musicplayer.core.data.remote

import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto

/**
 * Network boundary of the data layer. Failures are returned as
 * [com.lennonpetrick.musicplayer.core.domain.error.DataError], so callers never deal
 * with exceptions specific to the HTTP client.
 */
internal interface MusicRemoteDataSource {

    suspend fun searchSongs(term: String, offset: Int, limit: Int): Result<MusicResponseDto>

    /** Returns the album itself followed by its songs. */
    suspend fun lookupAlbum(albumId: Long): Result<MusicResponseDto>
}
