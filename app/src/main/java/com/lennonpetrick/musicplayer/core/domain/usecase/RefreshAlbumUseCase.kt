package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.repository.AlbumRepository
import javax.inject.Inject

internal class RefreshAlbumUseCase @Inject constructor(
    private val albumRepository: AlbumRepository,
) {

    suspend fun refresh(albumId: Long): Result<Unit> = albumRepository.refreshAlbum(albumId)
}
