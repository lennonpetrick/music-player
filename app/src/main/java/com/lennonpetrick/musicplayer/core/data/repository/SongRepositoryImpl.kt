package com.lennonpetrick.musicplayer.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.mapper.SongMapper
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SongRepositoryImpl @Inject constructor(
    private val localDataSource: MusicLocalDataSource,
    private val remoteMediatorFactory: SearchSongsRemoteMediator.Factory,
    private val songMapper: SongMapper,
) : SongRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun searchSongs(query: String): Flow<PagingData<Song>> {
        // The API isn't case-sensitive, so queries differing only in case share the same cache.
        val cacheKey = query.lowercase()
        return Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            remoteMediator = remoteMediatorFactory.create(cacheKey),
            pagingSourceFactory = { localDataSource.searchResultsPagingSource(cacheKey) },
        ).flow.map { pagingData -> pagingData.map(songMapper::toDomain) }
    }

    override fun observeSong(songId: Long): Flow<Song?> =
        localDataSource.observeSong(songId).map { song -> song?.let(songMapper::toDomain) }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
