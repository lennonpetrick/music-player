package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
internal class SongDaoTest {

    private lateinit var database: MusicDatabase
    private lateinit var sut: SongDao

    @Before
    fun setUp() {
        database = inMemoryMusicDatabase()
        sut = database.songDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun whenObservingASongBeforeItIsCached_thenItEmitsNullUntilCached() = runTest {
        sut.observeSong(1L).test {
            assertNull(awaitItem())

            database.albumDao().saveAlbum(anAlbumEntity(id = 10L), tracks = listOf(aSongEntity(id = 1L)))

            assertEquals(expected = aSongEntity(id = 1L), actual = awaitItem())
        }
    }
}
