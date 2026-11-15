package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.RecentlyPlayedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class ObserveRecentlyPlayedUseCase @Inject constructor(
    private val recentlyPlayedRepository: RecentlyPlayedRepository,
) {

    fun observe(): Flow<List<Song>> = recentlyPlayedRepository.observeRecentlyPlayed()
}
