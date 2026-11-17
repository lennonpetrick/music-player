package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.repository.RecentlyPlayedRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class RecordRecentlyPlayedUseCaseTest {

    private val recentlyPlayedRepository = mockk<RecentlyPlayedRepository>()
    private val sut = RecordRecentlyPlayedUseCase(recentlyPlayedRepository)

    @Test
    fun `When recording a song then it is recorded as played in the repository by its id`() = runTest {
        coEvery { recentlyPlayedRepository.recordPlayed(1L) } just runs

        sut.record(songId = 1L)

        coVerify(exactly = 1) { recentlyPlayedRepository.recordPlayed(1L) }
    }
}
