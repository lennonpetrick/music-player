package com.lennonpetrick.musicplayer.core.data.repository

import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.mapper.SongMapper
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.RecentlyPlayedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class RecentlyPlayedRepositoryImpl @Inject constructor(
    private val localDataSource: MusicLocalDataSource,
    private val songMapper: SongMapper,
) : RecentlyPlayedRepository {

    override fun observeRecentlyPlayed(): Flow<List<Song>> =
        localDataSource.observeRecentlyPlayed().map { songs -> songs.map(songMapper::toDomain) }

    override suspend fun recordPlayed(songId: Long) {
        localDataSource.recordPlayed(songId)
    }
}
