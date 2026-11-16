package com.lennonpetrick.musicplayer.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.mapper.MusicDtoMapper
import com.lennonpetrick.musicplayer.core.data.remote.MusicRemoteDataSource
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

/**
 * Loads the search results of [query] from the network into the local cache, making cached results
 * the source of truth.
 */
@OptIn(ExperimentalPagingApi::class)
internal class SearchSongsRemoteMediator @AssistedInject constructor(
    @Assisted private val query: String,
    private val remoteDataSource: MusicRemoteDataSource,
    private val localDataSource: MusicLocalDataSource,
    private val musicDtoMapper: MusicDtoMapper,
) : RemoteMediator<Int, SongEntity>() {

    /** Shows cached results right away and refreshes them from the network on every search. */
    override suspend fun initialize(): InitializeAction = InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, SongEntity>,
    ): MediatorResult {
        val offset = when (loadType) {
            LoadType.REFRESH -> 0
            // Results only grow downwards.
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> localDataSource.getSearchRemoteKey(query)?.nextOffset
                ?: return MediatorResult.Success(endOfPaginationReached = true)
        }
        val pageSize = state.config.pageSize

        return remoteDataSource.searchSongs(term = query, offset = offset, limit = pageSize).fold(
            onSuccess = { response ->
                // if result is less than pageSize, then pagination ended, otherwise calculate next offset
                val nextOffset = if (response.results.size < pageSize) null else offset + pageSize
                val songs = musicDtoMapper.toSongEntities(response)
                if (loadType == LoadType.REFRESH) {
                    localDataSource.replaceSearchResults(query, songs, nextOffset)
                } else {
                    localDataSource.appendSearchResults(query, songs, nextOffset)
                }
                MediatorResult.Success(endOfPaginationReached = nextOffset == null)
            },
            onFailure = { error -> MediatorResult.Error(error) },
        )
    }

    @AssistedFactory
    interface Factory {
        fun create(query: String): SearchSongsRemoteMediator
    }
}
