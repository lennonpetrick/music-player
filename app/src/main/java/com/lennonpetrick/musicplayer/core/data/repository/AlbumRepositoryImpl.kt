package com.lennonpetrick.musicplayer.core.data.repository

import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.mapper.AlbumMapper
import com.lennonpetrick.musicplayer.core.data.mapper.MusicDtoMapper
import com.lennonpetrick.musicplayer.core.data.remote.MusicRemoteDataSource
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.core.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class AlbumRepositoryImpl @Inject constructor(
    private val remoteDataSource: MusicRemoteDataSource,
    private val localDataSource: MusicLocalDataSource,
    private val musicDtoMapper: MusicDtoMapper,
    private val albumMapper: AlbumMapper,
) : AlbumRepository {

    override fun observeAlbum(albumId: Long): Flow<Album?> =
        localDataSource.observeAlbum(albumId).map { album -> album?.let(albumMapper::toDomain) }

    override suspend fun refreshAlbum(albumId: Long): Result<Unit> =
        remoteDataSource.lookupAlbum(albumId).fold(
            onSuccess = { response ->
                val albumWithTracks = musicDtoMapper.toAlbumWithTracks(response)
                    ?: return Result.failure(DataError.Server())
                localDataSource.saveAlbum(albumWithTracks.album, albumWithTracks.tracks)
                Result.success(Unit)
            },
            onFailure = { error -> Result.failure(error) },
        )
}
