package com.lennonpetrick.musicplayer.core.domain.usecase

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.RecentlyPlayedRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class ObserveRecentlyPlayedUseCaseTest {

    private val recentlyPlayedRepository = mockk<RecentlyPlayedRepository>()
    private val sut = ObserveRecentlyPlayedUseCase(recentlyPlayedRepository)

    @Test
    fun `When observing recently played songs then it emits the lists from the repository in order`() = runTest {
        val emptyList = emptyList<Song>()
        val songs = listOf(mockk<Song>(), mockk<Song>())

        every { recentlyPlayedRepository.observeRecentlyPlayed() } returns flowOf(emptyList, songs)

        sut.observe().test {
            assertEquals(expected = emptyList, actual = awaitItem())
            assertEquals(expected = songs, actual = awaitItem())
            awaitComplete()
        }
    }
}
