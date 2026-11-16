package com.lennonpetrick.musicplayer.core.data.local.room

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals

internal class RoomMusicLocalDataSourceTest {

    private val now = Instant.parse("2026-11-16T10:00:00Z")
    private val searchDao = mockk<SearchDao>()
    private val albumDao = mockk<AlbumDao>()
    private val recentlyPlayedDao = mockk<RecentlyPlayedDao>()
    private val sut = RoomMusicLocalDataSource(
        searchDao = searchDao,
        albumDao = albumDao,
        recentlyPlayedDao = recentlyPlayedDao,
        clock = Clock.fixed(now, ZoneOffset.UTC),
    )

    @Test
    fun `When replacing search results then they are saved at the current time keeping the most recent queries`() = runTest {
        val songs = listOf(mockk<SongEntity>())

        coEvery { searchDao.replaceSearchResults(any(), any(),
            any(), any(), any()) } just runs

        sut.replaceSearchResults(query = "beatles", songs = songs, nextOffset = 25)

        coVerify(exactly = 1) {
            searchDao.replaceSearchResults(
                query = "beatles",
                songs = songs,
                nextOffset = 25,
                updatedAt = now,
                queriesToKeep = 20,
            )
        }
    }

    @Test
    fun `When appending search results then they are saved at the current time`() = runTest {
        val songs = listOf(mockk<SongEntity>())

        coEvery { searchDao.appendSearchResults(any(), any(),
            any(), any()) } just runs

        sut.appendSearchResults(query = "beatles", songs = songs, nextOffset = null)

        coVerify(exactly = 1) {
            searchDao.appendSearchResults(
                query = "beatles",
                songs = songs,
                nextOffset = null,
                updatedAt = now,
            )
        }
    }

    @Test
    fun `When observing an album then it emits only once the album is cached`() = runTest {
        val album = mockk<AlbumWithTracks>()

        every { albumDao.observeAlbum(10L) } returns flowOf(null, album)

        sut.observeAlbum(10L).test {
            assertEquals(expected = album, actual = awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `When observing recently played songs then it limits them to the most recent ones`() = runTest {
        val expected = listOf(mockk<SongEntity>())

        every { recentlyPlayedDao.observeRecentlyPlayed(limit = 30) } returns flowOf(expected)

        sut.observeRecentlyPlayed().test {
            assertEquals(expected = expected, actual = awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `When recording a played song then it is played at the current time keeping the most recent songs`() = runTest {
        coEvery { recentlyPlayedDao.recordPlayed(any(), any(),
            any()) } just runs

        sut.recordPlayed(songId = 1L)

        coVerify(exactly = 1) {
            recentlyPlayedDao.recordPlayed(songId = 1L, playedAt = now, songsToKeep = 30)
        }
    }
}
