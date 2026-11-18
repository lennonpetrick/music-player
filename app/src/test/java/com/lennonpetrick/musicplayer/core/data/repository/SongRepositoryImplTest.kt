package com.lennonpetrick.musicplayer.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import androidx.paging.testing.asPagingSourceFactory
import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.mapper.SongMapper
import com.lennonpetrick.musicplayer.core.domain.model.Song
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalPagingApi::class)
internal class SongRepositoryImplTest {

    private val localDataSource = mockk<MusicLocalDataSource>()
    private val remoteMediatorFactory = mockk<SearchSongsRemoteMediator.Factory>()
    private val songMapper = mockk<SongMapper>()
    private val sut = SongRepositoryImpl(localDataSource, remoteMediatorFactory, songMapper)

    @Test
    fun `When searching then it pages through the cached results of the case-insensitive query as domain songs`() = runTest {
        val entities = List(3) { mockk<SongEntity>() }
        val expected = List(3) { mockk<Song>() }
        val remoteMediator = mockk<SearchSongsRemoteMediator> {
            coEvery { initialize() } returns InitializeAction.SKIP_INITIAL_REFRESH
            coEvery { load(any(), any()) } returns MediatorResult.Success(endOfPaginationReached = true)
        }
        val pagingSourceFactory = entities.asPagingSourceFactory()

        every { remoteMediatorFactory.create("the beatles") } returns remoteMediator
        every { localDataSource.searchResultsPagingSource("the beatles") } answers { pagingSourceFactory() }
        entities.forEachIndexed { index, entity -> every { songMapper.toDomain(entity) } returns expected[index] }

        val actual = sut.searchSongs("The Beatles").asSnapshot()

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When observing a song then it emits the cached song as a domain song`() = runTest {
        val cachedSong = mockk<SongEntity>()
        val expected = mockk<Song>()

        every { localDataSource.observeSong(1L) } returns flowOf(cachedSong)
        every { songMapper.toDomain(cachedSong) } returns expected

        sut.observeSong(1L).test {
            assertEquals(expected = expected, actual = awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `When the song isn't cached then it emits null`() = runTest {
        every { localDataSource.observeSong(1L) } returns flowOf(null)

        sut.observeSong(1L).test {
            assertNull(awaitItem())
            awaitComplete()
        }
    }
}
