package com.lennonpetrick.musicplayer.core.data.repository

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.mapper.AlbumMapper
import com.lennonpetrick.musicplayer.core.data.mapper.MusicDtoMapper
import com.lennonpetrick.musicplayer.core.data.remote.MusicRemoteDataSource
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.core.domain.model.Album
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
import kotlin.test.assertIs
import kotlin.test.assertNull

internal class AlbumRepositoryImplTest {

    private val remoteDataSource = mockk<MusicRemoteDataSource>()
    private val localDataSource = mockk<MusicLocalDataSource>()
    private val musicDtoMapper = mockk<MusicDtoMapper>()
    private val albumMapper = mockk<AlbumMapper>()
    private val sut = AlbumRepositoryImpl(remoteDataSource, localDataSource, musicDtoMapper, albumMapper)

    @Test
    fun `When observing an album then it emits the cached album as a domain album`() = runTest {
        val cachedAlbum = mockk<AlbumWithTracks>()
        val expected = mockk<Album>()

        every { localDataSource.observeAlbum(10L) } returns flowOf(cachedAlbum)
        every { albumMapper.toDomain(cachedAlbum) } returns expected

        sut.observeAlbum(10L).test {
            assertEquals(expected = expected, actual = awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `When the album isn't cached then it emits null`() = runTest {
        every { localDataSource.observeAlbum(10L) } returns flowOf(null)

        sut.observeAlbum(10L).test {
            assertNull(awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `When refreshing an album succeeds then the album and its tracks are cached`() = runTest {
        val response = mockk<MusicResponseDto>()
        val album = mockk<AlbumEntity>()
        val tracks = listOf(mockk<SongEntity>())

        coEvery { remoteDataSource.lookupAlbum(10L) } returns Result.success(response)
        every { musicDtoMapper.toAlbumWithTracks(response) } returns AlbumWithTracks(album, tracks)
        coEvery { localDataSource.saveAlbum(album, tracks) } just runs

        val actual = sut.refreshAlbum(10L)

        assertEquals(expected = Result.success(Unit), actual = actual)
        coVerify(exactly = 1) { localDataSource.saveAlbum(album, tracks) }
    }

    @Test
    fun `When the album lookup doesn't contain the album then it returns a server error`() = runTest {
        val response = mockk<MusicResponseDto>()

        coEvery { remoteDataSource.lookupAlbum(10L) } returns Result.success(response)
        every { musicDtoMapper.toAlbumWithTracks(response) } returns null

        val actual = sut.refreshAlbum(10L)

        assertIs<DataError.Server>(actual.exceptionOrNull())
    }

    @Test
    fun `When the album lookup fails then it returns the data error`() = runTest {
        val error = DataError.Network()
        val expected = Result.failure<Unit>(error)

        coEvery { remoteDataSource.lookupAlbum(10L) } returns Result.failure(error)

        val actual = sut.refreshAlbum(10L)

        assertEquals(expected = expected, actual = actual)
    }
}
