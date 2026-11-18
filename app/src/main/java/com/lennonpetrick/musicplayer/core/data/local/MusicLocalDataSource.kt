package com.lennonpetrick.musicplayer.core.data.local

import androidx.paging.PagingSource
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SearchRemoteKeyEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.Flow

internal interface MusicLocalDataSource {

    /** The cached results of [query], in order. */
    fun searchResultsPagingSource(query: String): PagingSource<Int, SongEntity>

    suspend fun getSearchRemoteKey(query: String): SearchRemoteKeyEntity?

    /** Replaces the cached results of [query] with its first page. */
    suspend fun replaceSearchResults(query: String, songs: List<SongEntity>, nextOffset: Int?)

    /** Adds a page after the cached results of [query], skipping songs already in them. */
    suspend fun appendSearchResults(query: String, songs: List<SongEntity>, nextOffset: Int?)

    /** Emits the song whenever it changes, or null while it isn't cached. */
    fun observeSong(songId: Long): Flow<SongEntity?>

    /** Emits the album whenever it changes, or null while the album isn't cached. */
    fun observeAlbum(albumId: Long): Flow<AlbumWithTracks?>

    suspend fun saveAlbum(album: AlbumEntity, tracks: List<SongEntity>)

    /** Recently played songs, most recent first. */
    fun observeRecentlyPlayed(): Flow<List<SongEntity>>

    /** Marks the cached song [songId] as the most recently played. */
    suspend fun recordPlayed(songId: Long)
}
