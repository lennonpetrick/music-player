package com.lennonpetrick.musicplayer.feature.player

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveSongUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackError
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode
import com.lennonpetrick.musicplayer.feature.player.mapper.PlayerProgressUiMapper
import com.lennonpetrick.musicplayer.feature.player.mapper.PlayerSongUiMapper
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiEvent
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiState
import com.lennonpetrick.musicplayer.testing.MainDispatcherExtension
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

internal class PlayerViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val playbackState = MutableStateFlow(PlaybackState())
    private val playbackProgress = MutableStateFlow(PlaybackProgress(position = 9.seconds, duration = 30.seconds))
    private val playbackErrors = MutableSharedFlow<PlaybackError>()
    private val playbackController = mockk<PlaybackController>(relaxUnitFun = true) {
        every { state } returns playbackState
        every { progress } returns playbackProgress
        every { errors } returns playbackErrors
    }
    private val observeSongUseCase = mockk<ObserveSongUseCase>()
    private val playerSongUiMapper = mockk<PlayerSongUiMapper>()
    private val playerProgressUiMapper = mockk<PlayerProgressUiMapper>()

    private fun createSut() = PlayerViewModel(
        playbackController = playbackController,
        observeSongUseCase = observeSongUseCase,
        playerSongUiMapper = playerSongUiMapper,
        playerProgressUiMapper = playerProgressUiMapper,
    )

    /** Caches the song [songId] mapped to [songUi], and makes it the current song. */
    private fun play(songId: Long, songUi: PlayerSongUi, state: PlaybackState = PlaybackState()) {
        val song = mockk<Song>()
        every { observeSongUseCase.observe(songId) } returns flowOf(song)
        every { playerSongUiMapper.toUi(song) } returns songUi
        playbackState.value = state.copy(currentMediaId = songId.toString())
    }

    @Test
    fun `When nothing is queued then it shows that nothing is playing`() = runTest(mainDispatcherExtension.dispatcher) {
        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = PlayerUiState.Empty, actual = expectMostRecentItem())
        }
    }

    @Test
    fun `When the current song is still being read then it shows loading`() =
        runTest(mainDispatcherExtension.dispatcher) {
            every { observeSongUseCase.observe(1L) } returns emptyFlow()
            playbackState.value = PlaybackState(currentMediaId = "1")

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = PlayerUiState.Loading, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When a song is current then it shows the song with the playback state`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val songUi = mockk<PlayerSongUi>()
            val expected = PlayerUiState.Loaded(
                song = songUi,
                isPlaying = true,
                isBuffering = false,
                hasNext = true,
                repeatMode = RepeatMode.All,
            )

            play(
                songId = 1L,
                songUi = songUi,
                state = PlaybackState(isPlaying = true, hasNext = true, repeatMode = RepeatMode.All),
            )

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = expected, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the current song changes then it shows the new song`() = runTest(mainDispatcherExtension.dispatcher) {
        val firstSongUi = mockk<PlayerSongUi>()
        val nextSongUi = mockk<PlayerSongUi>()

        play(songId = 1L, songUi = firstSongUi)
        val sut = createSut()

        sut.uiState.test {
            assertEquals(expected = firstSongUi, actual = (expectMostRecentItem() as PlayerUiState.Loaded).song)

            play(songId = 2L, songUi = nextSongUi)

            assertEquals(expected = nextSongUi, actual = (expectMostRecentItem() as PlayerUiState.Loaded).song)
        }
    }

    @Test
    fun `When playing then it shows the playback progress`() = runTest(mainDispatcherExtension.dispatcher) {
        val expected = mockk<PlayerProgressUi>()

        every { playerProgressUiMapper.toUi(playbackProgress.value, null) } returns expected

        val sut = createSut()

        sut.progress.test {
            assertEquals(expected = expected, actual = expectMostRecentItem())
        }
    }

    @Test
    fun `When the seek bar is dragged then it shows the dragged position without seeking`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val expected = mockk<PlayerProgressUi>()

            every { playerProgressUiMapper.toUi(playbackProgress.value, null) } returns mockk()
            every { playerProgressUiMapper.toUi(playbackProgress.value, 0.5f) } returns expected

            val sut = createSut()

            sut.progress.test {
                sut.onAction(PlayerUiAction.Seek(fraction = 0.5f))

                assertEquals(expected = expected, actual = expectMostRecentItem())
                verify(exactly = 0) { playbackController.seekTo(any()) }
            }
        }

    @Test
    fun `When the seek bar is released then it seeks to that fraction of the song and shows the playback position`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val expected = mockk<PlayerProgressUi>()

            every { playerProgressUiMapper.toUi(playbackProgress.value, null) } returns expected
            every { playerProgressUiMapper.toUi(playbackProgress.value, 0.5f) } returns mockk()

            val sut = createSut()

            sut.progress.test {
                sut.onAction(PlayerUiAction.Seek(fraction = 0.5f))
                sut.onAction(PlayerUiAction.SeekFinished)

                assertEquals(expected = expected, actual = expectMostRecentItem())
                verify(exactly = 1) { playbackController.seekTo(15.seconds) }
            }
        }

    @TestFactory
    fun `When a control is clicked then the playback runs its command`() = listOf(
        PlayerUiAction.TogglePlayPause to { playbackController.togglePlayPause() },
        PlayerUiAction.SkipToPrevious to { playbackController.skipToPrevious() },
        PlayerUiAction.SkipToNext to { playbackController.skipToNext() },
        PlayerUiAction.CycleRepeatMode to { playbackController.cycleRepeatMode() },
        // After an error, toggling prepares the player again.
        PlayerUiAction.Retry to { playbackController.togglePlayPause() },
    ).map { (action, command) ->
        dynamicTest("$action") {
            clearMocks(playbackController, answers = false)
            val sut = createSut()

            sut.onAction(action)

            verify(exactly = 1) { command() }
        }
    }

    @Test
    fun `When viewing the album then it opens the current song's album`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val songUi = PlayerSongUi(title = "Get Lucky", artistName = "Daft Punk", albumId = 10L, artworkUrl = null)

            play(songId = 1L, songUi = songUi)
            val sut = createSut()

            sut.uiState.test {
                expectMostRecentItem()
                sut.uiEvents.test {
                    sut.onAction(PlayerUiAction.ViewAlbum)

                    assertEquals(expected = PlayerUiEvent.OpenAlbum(albumId = 10L), actual = awaitItem())
                }
            }
        }

    @TestFactory
    fun `When the playback fails then it shows the playback error`() = listOf(
        PlaybackError.Network to PlayerUiEvent.ShowPlaybackError(isOffline = true),
        PlaybackError.Unknown to PlayerUiEvent.ShowPlaybackError(isOffline = false),
    ).map { (error, expected) ->
        dynamicTest("$error -> $expected") {
            runTest(mainDispatcherExtension.dispatcher) {
                val sut = createSut()

                sut.uiEvents.test {
                    playbackErrors.emit(error)

                    assertEquals(expected = expected, actual = awaitItem())
                }
            }
        }
    }
}
