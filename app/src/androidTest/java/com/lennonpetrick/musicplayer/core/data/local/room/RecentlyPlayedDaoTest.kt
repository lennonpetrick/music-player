package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
internal class RecentlyPlayedDaoTest {

    private lateinit var database: MusicDatabase
    private lateinit var sut: RecentlyPlayedDao

    @Before
    fun setUp() {
        database = inMemoryMusicDatabase()
        sut = database.recentlyPlayedDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun whenRecordingPlayedSongs_thenTheyAreObservedMostRecentFirst() = runTest {
        saveSongs(aSongEntity(id = 1L), aSongEntity(id = 2L))
        sut.recordPlayed(songId = 1L, playedAt = instant(2), songsToKeep = 30)
        sut.recordPlayed(songId = 2L, playedAt = instant(3), songsToKeep = 30)

        sut.recordPlayed(songId = 1L, playedAt = instant(4), songsToKeep = 30)

        assertEquals(
            expected = listOf(aSongEntity(id = 1L), aSongEntity(id = 2L)),
            actual = sut.observeRecentlyPlayed(limit = 30).first(),
        )
    }

    @Test
    fun whenThereAreMorePlayedSongsThanTheLimit_thenTheLeastRecentAreNoLongerRecentlyPlayed() = runTest {
        saveSongs(aSongEntity(id = 1L), aSongEntity(id = 2L), aSongEntity(id = 3L))
        sut.recordPlayed(songId = 1L, playedAt = instant(2), songsToKeep = 2)
        sut.recordPlayed(songId = 2L, playedAt = instant(3), songsToKeep = 2)

        sut.recordPlayed(songId = 3L, playedAt = instant(4), songsToKeep = 2)

        assertEquals(
            expected = listOf(aSongEntity(id = 3L), aSongEntity(id = 2L)),
            actual = sut.observeRecentlyPlayed(limit = 30).first(),
        )
    }

    private suspend fun saveSongs(vararg songs: SongEntity) {
        database.albumDao().saveAlbum(anAlbumEntity(id = 10L), tracks = songs.toList())
    }
}
