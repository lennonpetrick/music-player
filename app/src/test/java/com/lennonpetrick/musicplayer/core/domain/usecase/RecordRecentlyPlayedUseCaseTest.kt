package com.lennonpetrick.musicplayer.core.domain.usecase

import com.lennonpetrick.musicplayer.core.domain.model.Song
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
    fun `When recording a song then it is recorded as played in the repository`() = runTest {
        val song = mockk<Song>()

        coEvery { recentlyPlayedRepository.recordPlayed(song) } just runs

        sut.record(song)

        coVerify(exactly = 1) { recentlyPlayedRepository.recordPlayed(song) }
    }
}
