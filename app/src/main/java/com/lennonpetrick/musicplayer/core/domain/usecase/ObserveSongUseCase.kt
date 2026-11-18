package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class ObserveSongUseCase @Inject constructor(
    private val songRepository: SongRepository,
) {
    fun observe(songId: Long): Flow<Song?> = songRepository.observeSong(songId)
}
