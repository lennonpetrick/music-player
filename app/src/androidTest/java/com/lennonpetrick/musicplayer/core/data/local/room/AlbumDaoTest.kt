package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import app.cash.turbine.test
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds

@RunWith(AndroidJUnit4::class)
internal class AlbumDaoTest {

    private lateinit var database: MusicDatabase
    private lateinit var sut: AlbumDao

    @Before
    fun setUp() {
        database = inMemoryMusicDatabase()
        sut = database.albumDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    /** Uses runBlocking so the delay is real time, giving Room the chance to emit from its own thread. */
    @Test
    fun whenObservingAnAlbumBeforeItIsCached_thenItEmitsOnlyOnceCached() = runBlocking {
        val album = anAlbumEntity(id = 10L)
        val tracks = listOf(aSongEntity(id = 1L, albumId = 10L))
        val expected = AlbumWithTracks(album = album, tracks = tracks)

        sut.observeAlbum(10L).test {
            delay(500.milliseconds)
            expectNoEvents()

            sut.saveAlbum(album, tracks)

            assertEquals(expected = expected, actual = awaitItem())
        }
    }

    @Test
    fun whenSavingAnAlbum_thenItIsObservedWithItsTracks() = runTest {
        val album = anAlbumEntity(id = 10L)
        val tracks = listOf(aSongEntity(id = 1L, albumId = 10L), aSongEntity(id = 2L, albumId = 10L))
        val expected = AlbumWithTracks(album = album, tracks = tracks)

        sut.saveAlbum(album, tracks)

        assertEquals(expected = expected, actual = sut.observeAlbum(10L).first())
    }

    @Test
    fun whenObservingAnAlbum_thenItsTracksAreSortedByDiscAndTrackNumber() = runTest {
        val album = anAlbumEntity(id = 10L)
        val disc2Track1 = aSongEntity(id = 1L, albumId = 10L, discNumber = 2, trackNumber = 1)
        val disc1Track2 = aSongEntity(id = 2L, albumId = 10L, discNumber = 1, trackNumber = 2)
        val disc1Track1 = aSongEntity(id = 3L, albumId = 10L, discNumber = 1, trackNumber = 1)
        val expected = listOf(disc1Track1, disc1Track2, disc2Track1)

        sut.saveAlbum(album, listOf(disc2Track1, disc1Track2, disc1Track1))

        assertEquals(expected = expected, actual = sut.observeAlbum(10L).first().tracks)
    }
}
