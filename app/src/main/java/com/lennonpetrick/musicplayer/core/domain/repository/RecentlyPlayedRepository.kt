package com.lennonpetrick.musicplayer.core.domain.repository

import com.lennonpetrick.musicplayer.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

internal interface RecentlyPlayedRepository {

    /** Recently played songs, most recent first. */
    fun observeRecentlyPlayed(): Flow<List<Song>>

    /** Marks the song with [songId] as the most recently played. */
    suspend fun recordPlayed(songId: Long)
}
