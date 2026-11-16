package com.lennonpetrick.musicplayer.core.data.repository

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.mapper.SongMapper
import com.lennonpetrick.musicplayer.core.domain.model.Song
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class RecentlyPlayedRepositoryImplTest {

    private val localDataSource = mockk<MusicLocalDataSource>()
    private val songMapper = mockk<SongMapper>()
    private val sut = RecentlyPlayedRepositoryImpl(localDataSource, songMapper)

    @Test
    fun `When observing recently played songs then it emits them as domain songs`() = runTest {
        val entities = List(2) { mockk<SongEntity>() }
        val expected = List(2) { mockk<Song>() }

        every { localDataSource.observeRecentlyPlayed() } returns flowOf(entities)
        entities.forEachIndexed { index, entity -> every { songMapper.toDomain(entity) } returns expected[index] }

        sut.observeRecentlyPlayed().test {
            assertEquals(expected = expected, actual = awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `When recording a played song then it is recorded by its id`() = runTest {
        val song = mockk<Song> { every { id } returns 1L }

        coEvery { localDataSource.recordPlayed(1L) } just runs

        sut.recordPlayed(song)

        coVerify(exactly = 1) { localDataSource.recordPlayed(1L) }
    }
}
