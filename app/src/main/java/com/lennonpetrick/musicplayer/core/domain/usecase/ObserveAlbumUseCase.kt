package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.core.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class ObserveAlbumUseCase @Inject constructor(
    private val albumRepository: AlbumRepository,
) {

    fun observe(albumId: Long): Flow<Album> = albumRepository.observeAlbum(albumId)
}
