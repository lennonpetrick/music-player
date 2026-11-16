package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.Query
import androidx.room.Upsert
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity

/**
 * Song operations shared by the DAOs that save songs, so each of them can write songs
 * within its own transactions.
 */
internal abstract class BaseSongDao {

    /** Insert or update songs. */
    @Upsert
    protected abstract suspend fun upsertSongs(songs: List<SongEntity>)

    /** Deletes songs that are no longer in any search result, album or recently played. */
    @Query(
        """
        DELETE FROM songs
        WHERE id NOT IN (SELECT songId FROM search_results)
        AND id NOT IN (SELECT songId FROM recently_played)
        AND albumId NOT IN (SELECT id FROM albums)
        """,
    )
    protected abstract suspend fun deleteOrphanSongs()
}
