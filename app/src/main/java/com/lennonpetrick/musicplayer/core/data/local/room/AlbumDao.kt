package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class AlbumDao : BaseSongDao() {

    @Transaction
    @Query("SELECT * FROM albums WHERE id = :albumId")
    abstract fun observeAlbum(albumId: Long): Flow<AlbumWithTracks?>

    @Transaction
    open suspend fun saveAlbum(album: AlbumEntity, tracks: List<SongEntity>) {
        upsertAlbum(album)
        upsertSongs(tracks)
    }

    @Upsert
    protected abstract suspend fun upsertAlbum(album: AlbumEntity)
}
