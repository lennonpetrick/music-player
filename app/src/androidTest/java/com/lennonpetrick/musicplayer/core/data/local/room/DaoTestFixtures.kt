package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import java.time.Instant

/*
 * Shared setup for the DAO tests. They run against a real in-memory database.
 */

internal fun inMemoryMusicDatabase(): MusicDatabase =
    Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        MusicDatabase::class.java,
    ).build()

internal suspend fun SearchDao.loadSearchResults(query: String): List<SongEntity> {
    val params = PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = 100, placeholdersEnabled = false)
    val result = searchResultsPagingSource(query).load(params)
    return (result as PagingSource.LoadResult.Page).data
}

internal fun MusicDatabase.storedSongIds(): List<Long> =
    openHelper.readableDatabase.query("SELECT id FROM songs ORDER BY id").use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.getLong(0)) }
    }

internal fun instant(epochSecond: Long): Instant = Instant.ofEpochSecond(epochSecond)

internal fun aSongEntity(
    id: Long,
    title: String = "Song $id",
    albumId: Long = 10L,
    discNumber: Int = 1,
    trackNumber: Int = id.toInt(),
): SongEntity = SongEntity(
    id = id,
    title = title,
    artistName = "Artist",
    albumId = albumId,
    albumTitle = "Album $albumId",
    artworkUrl = "https://example.com/$id/100x100bb.jpg",
    previewUrl = "https://example.com/$id.m4a",
    discNumber = discNumber,
    trackNumber = trackNumber,
)

internal fun anAlbumEntity(id: Long): AlbumEntity = AlbumEntity(
    id = id,
    title = "Album $id",
    artistName = "Artist",
    artworkUrl = "https://example.com/album/$id/100x100bb.jpg",
)
