package com.lennonpetrick.musicplayer.core.domain.usecase

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.SongRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class ObserveSongUseCaseTest {

    private val songRepository = mockk<SongRepository>()
    private val sut = ObserveSongUseCase(songRepository)

    @Test
    fun `When observing a song then it emits the songs from the repository in order`() = runTest {
        val songId = 1L
        val song = mockk<Song>()
        val updatedSong = mockk<Song>()

        every { songRepository.observeSong(songId) } returns flowOf(song, updatedSong)

        sut.observe(songId).test {
            assertEquals(expected = song, actual = awaitItem())
            assertEquals(expected = updatedSong, actual = awaitItem())
            awaitComplete()
        }
    }
}
