package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.paging.PagingSource
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SearchRemoteKeyEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.Flow
import java.time.Clock
import javax.inject.Inject

internal class RoomMusicLocalDataSource @Inject constructor(
    private val searchDao: SearchDao,
    private val songDao: SongDao,
    private val albumDao: AlbumDao,
    private val recentlyPlayedDao: RecentlyPlayedDao,
    private val clock: Clock,
) : MusicLocalDataSource {

    override fun searchResultsPagingSource(query: String): PagingSource<Int, SongEntity> =
        searchDao.searchResultsPagingSource(query)

    override suspend fun getSearchRemoteKey(query: String): SearchRemoteKeyEntity? =
        searchDao.getSearchRemoteKey(query)

    override suspend fun replaceSearchResults(query: String, songs: List<SongEntity>, nextOffset: Int?) {
        searchDao.replaceSearchResults(
            query = query,
            songs = songs,
            nextOffset = nextOffset,
            updatedAt = clock.instant(),
            queriesToKeep = MAX_CACHED_QUERIES,
        )
    }

    override suspend fun appendSearchResults(query: String, songs: List<SongEntity>, nextOffset: Int?) {
        searchDao.appendSearchResults(
            query = query,
            songs = songs,
            nextOffset = nextOffset,
            updatedAt = clock.instant(),
        )
    }

    override fun observeSong(songId: Long): Flow<SongEntity?> =
        songDao.observeSong(songId)

    override fun observeAlbum(albumId: Long): Flow<AlbumWithTracks?> =
        albumDao.observeAlbum(albumId)

    override suspend fun saveAlbum(album: AlbumEntity, tracks: List<SongEntity>) {
        albumDao.saveAlbum(album, tracks)
    }

    override fun observeRecentlyPlayed(): Flow<List<SongEntity>> =
        recentlyPlayedDao.observeRecentlyPlayed(limit = MAX_RECENTLY_PLAYED)

    override suspend fun recordPlayed(songId: Long) {
        recentlyPlayedDao.recordPlayed(
            songId = songId,
            playedAt = clock.instant(),
            songsToKeep = MAX_RECENTLY_PLAYED,
        )
    }

    private companion object {
        const val MAX_CACHED_QUERIES = 20
        const val MAX_RECENTLY_PLAYED = 30
    }
}
