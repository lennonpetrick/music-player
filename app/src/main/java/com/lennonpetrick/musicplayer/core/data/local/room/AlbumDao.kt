package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

@Dao
internal abstract class AlbumDao : BaseSongDao() {

    /** The album with its tracks in album order. Emits nothing while the album isn't cached. */
    fun observeAlbum(albumId: Long): Flow<AlbumWithTracks> =
        observeAlbumTracks(albumId).mapNotNull { albumTracks ->
            albumTracks.entries.firstOrNull()?.let { (album, tracks) -> AlbumWithTracks(album, tracks) }
        }

    /** Query to bring the album and its tracks. */
    @Query(
        """
        SELECT * FROM albums
        INNER JOIN songs ON songs.albumId = albums.id
        WHERE albums.id = :albumId
        ORDER BY songs.discNumber, songs.trackNumber
        """,
    )
    protected abstract fun observeAlbumTracks(albumId: Long): Flow<Map<AlbumEntity, List<SongEntity>>>

    @Transaction
    open suspend fun saveAlbum(album: AlbumEntity, tracks: List<SongEntity>) {
        upsertAlbum(album)
        upsertSongs(tracks)
    }

    @Upsert
    protected abstract suspend fun upsertAlbum(album: AlbumEntity)
}
