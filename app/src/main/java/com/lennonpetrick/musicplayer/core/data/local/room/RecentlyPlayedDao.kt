package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.lennonpetrick.musicplayer.core.data.local.model.RecentlyPlayedEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
internal abstract class RecentlyPlayedDao {

    @Query(
        """
        SELECT songs.* FROM songs
        INNER JOIN recently_played ON songs.id = recently_played.songId
        ORDER BY recently_played.playedAt DESC
        LIMIT :limit
        """,
    )
    abstract fun observeRecentlyPlayed(limit: Int): Flow<List<SongEntity>>

    /** Marks [songId] as played at [playedAt] and keeps only the [songsToKeep] most recent ones. */
    @Transaction
    open suspend fun recordPlayed(songId: Long, playedAt: Instant, songsToKeep: Int) {
        upsertRecentlyPlayed(RecentlyPlayedEntity(songId = songId, playedAt = playedAt))
        deleteRecentlyPlayedBeyond(songsToKeep)
    }

    @Upsert
    protected abstract suspend fun upsertRecentlyPlayed(recentlyPlayed: RecentlyPlayedEntity)

    @Query(
        """
        DELETE FROM recently_played WHERE songId NOT IN (
            SELECT songId FROM recently_played ORDER BY playedAt DESC LIMIT :songsToKeep
        )
        """,
    )
    protected abstract suspend fun deleteRecentlyPlayedBeyond(songsToKeep: Int)
}
