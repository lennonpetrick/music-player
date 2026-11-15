package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.core.domain.repository.AlbumRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class RefreshAlbumUseCaseTest {

    private val albumRepository = mockk<AlbumRepository>()
    private val sut = RefreshAlbumUseCase(albumRepository)

    @Test
    fun `When the repository refreshes the album then it returns success`() = runTest {
        val albumId = 10L
        val expected = Result.success(Unit)

        coEvery { albumRepository.refreshAlbum(albumId) } returns expected

        val actual = sut.refresh(albumId)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the repository fails to refresh the album then it returns the failure`() = runTest {
        val albumId = 10L
        val expected = Result.failure<Unit>(DataError.Network())

        coEvery { albumRepository.refreshAlbum(albumId) } returns expected

        val actual = sut.refresh(albumId)

        assertEquals(expected = expected, actual = actual)
    }
}
