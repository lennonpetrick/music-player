package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.RecentlyPlayedRepository
import javax.inject.Inject

internal class RecordRecentlyPlayedUseCase @Inject constructor(
    private val recentlyPlayedRepository: RecentlyPlayedRepository,
) {

    suspend fun record(song: Song) = recentlyPlayedRepository.recordPlayed(song)
}
