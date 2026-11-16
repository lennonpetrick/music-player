package com.lennonpetrick.musicplayer.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.model.SearchRemoteKeyEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.mapper.MusicDtoMapper
import com.lennonpetrick.musicplayer.core.data.remote.MusicRemoteDataSource
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicItemDto
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

@OptIn(ExperimentalPagingApi::class)
internal class SearchSongsRemoteMediatorTest {

    private val remoteDataSource = mockk<MusicRemoteDataSource>()
    private val localDataSource = mockk<MusicLocalDataSource>()
    private val musicDtoMapper = mockk<MusicDtoMapper>()
    private val sut = SearchSongsRemoteMediator(
        query = "beatles",
        remoteDataSource = remoteDataSource,
        localDataSource = localDataSource,
        musicDtoMapper = musicDtoMapper,
    )

    private val pagingState = PagingState<Int, SongEntity>(
        pages = emptyList(),
        anchorPosition = null,
        config = PagingConfig(pageSize = PAGE_SIZE),
        leadingPlaceholderCount = 0,
    )

    @Test
    fun `When initializing then it always return LAUNCH_INITIAL_REFRESH`() = runTest {
        val actual = sut.initialize()

        assertEquals(expected = InitializeAction.LAUNCH_INITIAL_REFRESH, actual = actual)
    }

    @Test
    fun `When refreshing returns a full page then it replaces the cached results and more pages follow`() = runTest {
        val response = aResponse(resultCount = PAGE_SIZE)
        val songs = listOf(mockk<SongEntity>())

        coEvery { remoteDataSource.searchSongs(term = "beatles", offset = 0, limit = PAGE_SIZE) } returns Result.success(response)
        every { musicDtoMapper.toSongEntities(response) } returns songs
        coEvery { localDataSource.replaceSearchResults(any(), any(), any()) } just runs

        val actual = sut.load(LoadType.REFRESH, pagingState)

        assertIs<MediatorResult.Success>(actual)
        assertEquals(expected = false, actual = actual.endOfPaginationReached)
        coVerify(exactly = 1) { localDataSource.replaceSearchResults("beatles", songs, nextOffset = PAGE_SIZE) }
    }

    @Test
    fun `When refreshing returns less than a page then it replaces the cached results and pagination ends`() = runTest {
        val response = aResponse(resultCount = PAGE_SIZE - 1)
        val songs = listOf(mockk<SongEntity>())

        coEvery { remoteDataSource.searchSongs(term = "beatles", offset = 0, limit = PAGE_SIZE) } returns Result.success(response)
        every { musicDtoMapper.toSongEntities(response) } returns songs
        coEvery { localDataSource.replaceSearchResults(any(), any(), any()) } just runs

        val actual = sut.load(LoadType.REFRESH, pagingState)

        assertIs<MediatorResult.Success>(actual)
        assertEquals(expected = true, actual = actual.endOfPaginationReached)
        coVerify(exactly = 1) { localDataSource.replaceSearchResults("beatles", songs, nextOffset = null) }
    }

    @Test
    fun `When appending then it loads the page at the stored offset and adds it to the cached results`() = runTest {
        val response = aResponse(resultCount = PAGE_SIZE)
        val songs = listOf(mockk<SongEntity>())

        coEvery { localDataSource.getSearchRemoteKey("beatles") } returns aRemoteKey(nextOffset = PAGE_SIZE)
        coEvery {
            remoteDataSource.searchSongs(term = "beatles", offset = PAGE_SIZE, limit = PAGE_SIZE)
        } returns Result.success(response)
        every { musicDtoMapper.toSongEntities(response) } returns songs
        coEvery { localDataSource.appendSearchResults(any(), any(), any()) } just runs

        val actual = sut.load(LoadType.APPEND, pagingState)

        assertIs<MediatorResult.Success>(actual)
        assertEquals(expected = false, actual = actual.endOfPaginationReached)
        coVerify(exactly = 1) { localDataSource.appendSearchResults("beatles", songs, nextOffset = PAGE_SIZE * 2) }
    }

    @Test
    fun `When appending after the last page then pagination ends without requesting`() = runTest {
        coEvery { localDataSource.getSearchRemoteKey("beatles") } returns aRemoteKey(nextOffset = null)

        val actual = sut.load(LoadType.APPEND, pagingState)

        assertIs<MediatorResult.Success>(actual)
        assertEquals(expected = true, actual = actual.endOfPaginationReached)
    }

    @Test
    fun `When appending without a stored key then pagination ends without requesting`() = runTest {
        coEvery { localDataSource.getSearchRemoteKey("beatles") } returns null

        val actual = sut.load(LoadType.APPEND, pagingState)

        assertIs<MediatorResult.Success>(actual)
        assertEquals(expected = true, actual = actual.endOfPaginationReached)
    }

    @Test
    fun `When prepending then pagination ends since results only grow downwards`() = runTest {
        val actual = sut.load(LoadType.PREPEND, pagingState)

        assertIs<MediatorResult.Success>(actual)
        assertEquals(expected = true, actual = actual.endOfPaginationReached)
    }

    @Test
    fun `When the request fails then it returns the data error`() = runTest {
        val expected = DataError.Network()

        coEvery { remoteDataSource.searchSongs(term = "beatles", offset = 0, limit = PAGE_SIZE) } returns Result.failure(expected)

        val actual = sut.load(LoadType.REFRESH, pagingState)

        assertIs<MediatorResult.Error>(actual)
        assertSame(expected = expected, actual = actual.throwable)
    }

    private fun aResponse(resultCount: Int): MusicResponseDto =
        MusicResponseDto(resultCount = resultCount, results = List(resultCount) { mockk<MusicItemDto>() })

    private fun aRemoteKey(nextOffset: Int?): SearchRemoteKeyEntity =
        SearchRemoteKeyEntity(query = "beatles", nextOffset = nextOffset, updatedAt = Instant.EPOCH)

    private companion object {
        const val PAGE_SIZE = 20
    }
}
