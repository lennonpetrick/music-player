package com.lennonpetrick.musicplayer.feature.player.miniplayer

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveSongUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import com.lennonpetrick.musicplayer.feature.player.miniplayer.mapper.MiniPlayerSongUiMapper
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiState
import com.lennonpetrick.musicplayer.testing.MainDispatcherExtension
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class MiniPlayerViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val playbackState = MutableStateFlow(PlaybackState())
    private val playbackProgress = MutableStateFlow(PlaybackProgress(position = 9.seconds, duration = 30.seconds))
    private val playbackController = mockk<PlaybackController>(relaxUnitFun = true) {
        every { state } returns playbackState
        every { progress } returns playbackProgress
    }
    private val observeSongUseCase = mockk<ObserveSongUseCase>()
    private val miniPlayerSongUiMapper = mockk<MiniPlayerSongUiMapper>()

    private fun createSut() = MiniPlayerViewModel(
        playbackController = playbackController,
        observeSongUseCase = observeSongUseCase,
        miniPlayerSongUiMapper = miniPlayerSongUiMapper,
    )

    /** Caches the song [songId] mapped to [songUi], and makes it the current song. */
    private fun play(songId: Long, songUi: MiniPlayerSongUi, state: PlaybackState = PlaybackState()) {
        val song = mockk<Song>()
        every { observeSongUseCase.observe(songId) } returns flowOf(song)
        every { miniPlayerSongUiMapper.toUi(song) } returns songUi
        playbackState.value = state.copy(currentMediaId = songId.toString())
    }

    @Test
    fun `When nothing is queued then it's hidden`() = runTest(mainDispatcherExtension.dispatcher) {
        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = MiniPlayerUiState.Hidden, actual = expectMostRecentItem())
        }
    }

    @Test
    fun `When the current song is still being read then it's hidden`() = runTest(mainDispatcherExtension.dispatcher) {
        every { observeSongUseCase.observe(1L) } returns emptyFlow()
        playbackState.value = PlaybackState(currentMediaId = "1")

        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = MiniPlayerUiState.Hidden, actual = expectMostRecentItem())
        }
    }

    @Test
    fun `When the current song isn't cached then it's hidden`() = runTest(mainDispatcherExtension.dispatcher) {
        every { observeSongUseCase.observe(1L) } returns flowOf(null)
        playbackState.value = PlaybackState(currentMediaId = "1")

        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = MiniPlayerUiState.Hidden, actual = expectMostRecentItem())
        }
    }

    @Test
    fun `When the current media isn't a song id then it's hidden`() = runTest(mainDispatcherExtension.dispatcher) {
        playbackState.value = PlaybackState(currentMediaId = "not-a-song")

        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = MiniPlayerUiState.Hidden, actual = expectMostRecentItem())
        }
    }

    @TestFactory
    fun `When a song is current then it shows the song with the playback state`() = listOf(
        PlaybackState(isPlaying = false, isBuffering = false),
        PlaybackState(isPlaying = true, isBuffering = false),
        PlaybackState(isPlaying = false, isBuffering = true),
    ).map { state ->
        dynamicTest("isPlaying=${state.isPlaying}, isBuffering=${state.isBuffering}") {
            runTest(mainDispatcherExtension.dispatcher) {
                val songUi = mockk<MiniPlayerSongUi>()
                val expected = MiniPlayerUiState.Visible(
                    song = songUi,
                    isPlaying = state.isPlaying,
                    isBuffering = state.isBuffering,
                )

                play(songId = 1L, songUi = songUi, state = state)

                val sut = createSut()

                sut.uiState.test {
                    assertEquals(expected = expected, actual = expectMostRecentItem())
                }
            }
        }
    }

    @Test
    fun `When the current song changes then it shows the new song`() = runTest(mainDispatcherExtension.dispatcher) {
        val firstSongUi = mockk<MiniPlayerSongUi>()
        val nextSongUi = mockk<MiniPlayerSongUi>()

        play(songId = 1L, songUi = firstSongUi)
        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = firstSongUi, actual = (expectMostRecentItem() as MiniPlayerUiState.Visible).song)

            play(songId = 2L, songUi = nextSongUi)

            assertEquals(expected = nextSongUi, actual = (expectMostRecentItem() as MiniPlayerUiState.Visible).song)
        }
    }

    @TestFactory
    fun `When the playback progresses then it shows how far the song is`() = listOf(
        PlaybackProgress(position = 9.seconds, duration = 30.seconds) to 0.3f,
        PlaybackProgress(position = 30.seconds, duration = 30.seconds) to 1f,
        // The position can briefly pass the duration as the song ends.
        PlaybackProgress(position = 31.seconds, duration = 30.seconds) to 1f,
        // The duration is unknown until the song is prepared.
        PlaybackProgress(position = 9.seconds, duration = Duration.ZERO) to 0f,
    ).map { (progress, expected) ->
        dynamicTest("$progress -> $expected") {
            runTest(mainDispatcherExtension.dispatcher) {
                playbackProgress.value = progress

                val sut = createSut()

                sut.progress.test {
                    assertEquals(expected = expected, actual = expectMostRecentItem(), absoluteTolerance = 0.0001f)
                }
            }
        }
    }

    @Test
    fun `When play pause is clicked then the playback toggles`() {
        val sut = createSut()

        sut.onAction(MiniPlayerUiAction.TogglePlayPause)

        verify(exactly = 1) { playbackController.togglePlayPause() }
    }
}
