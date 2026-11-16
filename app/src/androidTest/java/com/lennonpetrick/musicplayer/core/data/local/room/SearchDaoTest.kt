package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.core.data.local.model.SearchRemoteKeyEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
internal class SearchDaoTest {

    private lateinit var database: MusicDatabase
    private lateinit var sut: SearchDao

    @Before
    fun setUp() {
        database = inMemoryMusicDatabase()
        sut = database.searchDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun whenReplacingSearchResults_thenTheyAreStoredInOrderWithTheirKey() = runTest {
        val songs = listOf(aSongEntity(id = 2L), aSongEntity(id = 1L))
        val expectedKey = SearchRemoteKeyEntity(query = "beatles", nextOffset = 25, updatedAt = instant(1))

        sut.replaceSearchResults("beatles", songs, nextOffset = 25, updatedAt = instant(1), queriesToKeep = 20)

        assertEquals(expected = songs, actual = sut.loadSearchResults("beatles"))
        assertEquals(expected = expectedKey, actual = sut.getSearchRemoteKey("beatles"))
    }

    @Test
    fun whenReplacingExistingSearchResults_thenPreviousResultsAreRemoved() = runTest {
        val freshSongs = listOf(aSongEntity(id = 3L))
        sut.replaceSearchResults("beatles", listOf(aSongEntity(id = 1L)), 25, instant(1), queriesToKeep = 20)

        sut.replaceSearchResults("beatles", freshSongs, nextOffset = null, updatedAt = instant(2), queriesToKeep = 20)

        assertEquals(expected = freshSongs, actual = sut.loadSearchResults("beatles"))
        assertNull(sut.getSearchRemoteKey("beatles")?.nextOffset)
    }

    @Test
    fun whenAppendingSearchResults_thenThePageGoesAfterTheExistingResultsAndTheKeyIsUpdated() = runTest {
        val firstPage = listOf(aSongEntity(id = 1L), aSongEntity(id = 2L))
        val secondPage = listOf(aSongEntity(id = 3L))
        val expectedKey = SearchRemoteKeyEntity(query = "beatles", nextOffset = 50, updatedAt = instant(2))
        sut.replaceSearchResults("beatles", firstPage, 25, instant(1), queriesToKeep = 20)

        sut.appendSearchResults("beatles", secondPage, nextOffset = 50, updatedAt = instant(2))

        assertEquals(expected = firstPage + secondPage, actual = sut.loadSearchResults("beatles"))
        assertEquals(expected = expectedKey, actual = sut.getSearchRemoteKey("beatles"))
    }

    @Test
    fun whenAppendingASongAlreadyInTheResults_thenItIsNotDuplicated() = runTest {
        val song1 = aSongEntity(id = 1L)
        val song2 = aSongEntity(id = 2L)
        sut.replaceSearchResults("beatles", listOf(song1, song2), 25, instant(1), queriesToKeep = 20)

        sut.appendSearchResults("beatles", listOf(song2, aSongEntity(id = 3L)), nextOffset = 50, updatedAt = instant(2))

        assertEquals(expected = listOf(song1, song2, aSongEntity(id = 3L)), actual = sut.loadSearchResults("beatles"))
    }

    @Test
    fun whenThereAreMoreQueriesThanTheLimit_thenTheLeastRecentlyUpdatedAreRemoved() = runTest {
        sut.replaceSearchResults("first", listOf(aSongEntity(id = 1L)), 25, instant(1), queriesToKeep = 2)
        sut.replaceSearchResults("second", listOf(aSongEntity(id = 2L)), 25, instant(2), queriesToKeep = 2)

        sut.replaceSearchResults("third", listOf(aSongEntity(id = 3L)), 25, instant(3), queriesToKeep = 2)

        assertEquals(expected = emptyList(), actual = sut.loadSearchResults("first"))
        assertNull(sut.getSearchRemoteKey("first"))
        assertEquals(expected = listOf(aSongEntity(id = 2L)), actual = sut.loadSearchResults("second"))
        assertEquals(expected = listOf(aSongEntity(id = 3L)), actual = sut.loadSearchResults("third"))
    }

    @Test
    fun whenSavingAPlayedSongAgain_thenItsDetailsAreUpdatedAndItStaysRecentlyPlayed() = runTest {
        val recentlyPlayedDao = database.recentlyPlayedDao()
        val updatedSong = aSongEntity(id = 1L, title = "Updated title")
        sut.replaceSearchResults("beatles", listOf(aSongEntity(id = 1L)), 25, instant(1), queriesToKeep = 20)
        recentlyPlayedDao.recordPlayed(songId = 1L, playedAt = instant(2), songsToKeep = 30)

        sut.replaceSearchResults("beatles", listOf(updatedSong), 25, instant(3), queriesToKeep = 20)

        assertEquals(expected = listOf(updatedSong), actual = recentlyPlayedDao.observeRecentlyPlayed(limit = 30).first())
    }

    @Test
    fun whenASongIsNoLongerReferenced_thenItIsDeleted() = runTest {
        sut.replaceSearchResults("beatles", listOf(aSongEntity(id = 1L)), 25, instant(1), queriesToKeep = 20)

        sut.replaceSearchResults("beatles", listOf(aSongEntity(id = 2L)), 25, instant(2), queriesToKeep = 20)

        assertEquals(expected = listOf(2L), actual = database.storedSongIds())
    }

    @Test
    fun whenANoLongerSearchedSongIsPlayedOrInACachedAlbum_thenItIsKept() = runTest {
        val playedSong = aSongEntity(id = 1L, albumId = 100L)
        val albumSong = aSongEntity(id = 2L, albumId = 200L)
        sut.replaceSearchResults("beatles", listOf(playedSong, albumSong), 25, instant(1), queriesToKeep = 20)
        database.recentlyPlayedDao().recordPlayed(songId = 1L, playedAt = instant(2), songsToKeep = 30)
        database.albumDao().saveAlbum(anAlbumEntity(id = 200L), tracks = listOf(albumSong))

        sut.replaceSearchResults("beatles", listOf(aSongEntity(id = 3L)), 25, instant(3), queriesToKeep = 20)

        assertEquals(expected = listOf(1L, 2L, 3L), actual = database.storedSongIds())
    }
}
