package com.lennonpetrick.musicplayer.core.domain.usecase

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.core.domain.repository.AlbumRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class ObserveAlbumUseCaseTest {

    private val albumRepository = mockk<AlbumRepository>()
    private val sut = ObserveAlbumUseCase(albumRepository)

    @Test
    fun `When observing an album then it emits the albums from the repository in order`() = runTest {
        val albumId = 10L
        val album = mockk<Album>()
        val updatedAlbum = mockk<Album>()

        every { albumRepository.observeAlbum(albumId) } returns flowOf(album, updatedAlbum)

        sut.observe(albumId).test {
            assertEquals(expected = album, actual = awaitItem())
            assertEquals(expected = updatedAlbum, actual = awaitItem())
            awaitComplete()
        }
    }
}
