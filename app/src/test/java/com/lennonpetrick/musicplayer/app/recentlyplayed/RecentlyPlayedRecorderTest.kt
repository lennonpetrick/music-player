package com.lennonpetrick.musicplayer.app.recentlyplayed

import com.lennonpetrick.musicplayer.core.domain.usecase.RecordRecentlyPlayedUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class RecentlyPlayedRecorderTest {

    private val playbackState = MutableStateFlow(PlaybackState())
    private val playbackController = mockk<PlaybackController> {
        every { state } returns playbackState
    }
    private val recordRecentlyPlayedUseCase = mockk<RecordRecentlyPlayedUseCase>()

    private fun TestScope.startSut() = RecentlyPlayedRecorder(
        playbackController = playbackController,
        recordRecentlyPlayedUseCase = recordRecentlyPlayedUseCase,
        scope = backgroundScope,
    ).start()

    @Test
    fun `When songs become current then they are recorded in order`() = runTest(
        context = UnconfinedTestDispatcher(),
    ) {
        coEvery { recordRecentlyPlayedUseCase.record(any()) } just runs

        startSut()
        playbackState.value = PlaybackState(currentMediaId = "1")
        playbackState.value = PlaybackState(currentMediaId = "2")

        coVerifyOrder {
            recordRecentlyPlayedUseCase.record(1L)
            recordRecentlyPlayedUseCase.record(2L)
        }
    }

    @Test
    fun `When the same song stays current then it is recorded once`() = runTest(
        context = UnconfinedTestDispatcher(),
    ) {
        coEvery { recordRecentlyPlayedUseCase.record(1L) } just runs

        startSut()
        playbackState.value = PlaybackState(currentMediaId = "1", isPlaying = true)
        playbackState.value = PlaybackState(currentMediaId = "1", isPlaying = false)
        playbackState.value = PlaybackState(currentMediaId = "1", isPlaying = true)

        coVerify(exactly = 1) { recordRecentlyPlayedUseCase.record(1L) }
    }

    @Test
    fun `When there is no current song then nothing is recorded`() = runTest(
        context = UnconfinedTestDispatcher(),
    ) {
        startSut()
        playbackState.value = PlaybackState(currentMediaId = null, isBuffering = true)

        coVerify(exactly = 0) { recordRecentlyPlayedUseCase.record(any()) }
    }

    @Test
    fun `When recording a song fails then later songs are still recorded`() = runTest(
        context = UnconfinedTestDispatcher(),
    ) {
        coEvery { recordRecentlyPlayedUseCase.record(1L) } throws IllegalStateException()
        coEvery { recordRecentlyPlayedUseCase.record(2L) } just runs

        startSut()
        playbackState.value = PlaybackState(currentMediaId = "1")
        playbackState.value = PlaybackState(currentMediaId = "2")

        coVerify(exactly = 1) { recordRecentlyPlayedUseCase.record(2L) }
    }
}
