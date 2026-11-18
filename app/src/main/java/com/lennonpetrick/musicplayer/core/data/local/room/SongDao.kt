package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class SongDao {

    /** Emits the song whenever it changes, or null while it isn't cached. */
    @Query("SELECT * FROM songs WHERE id = :songId")
    abstract fun observeSong(songId: Long): Flow<SongEntity?>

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
