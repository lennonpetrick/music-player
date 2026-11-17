package com.lennonpetrick.musicplayer.core.playback

import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.playback.mapper.MediaItemMapper
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackError
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode
import com.lennonpetrick.musicplayer.core.playback.player.PlayerConnector
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class PlaybackControllerImplTest {

    private val player = mockk<Player>(relaxed = true)
    private val listener = slot<Player.Listener>()
    private val mediaItemMapper = mockk<MediaItemMapper>()

    init {
        every { player.addListener(capture(listener)) } just runs
    }

    private fun TestScope.createSut() = PlaybackControllerImpl(
        playerConnector = { player },
        mediaItemMapper = mediaItemMapper,
        scope = backgroundScope,
    )

    @Test
    fun `When playing items then their media items are played from the start index`() =
        runTest(UnconfinedTestDispatcher()) {
            val items = List(2) { mockk<PlaybackItem>() }
            val mediaItems = List(2) { mockk<MediaItem>() }
            val sut = createSut()

            items.forEachIndexed { index, item -> every { mediaItemMapper.toMediaItem(item) } returns mediaItems[index] }

            sut.play(items, startIndex = 1)

            verifyOrder {
                player.setMediaItems(mediaItems, 1, C.TIME_UNSET)
                player.prepare()
                player.play()
            }
        }

    @Test
    fun `When the player changes then the state reflects it`() =
        runTest(UnconfinedTestDispatcher()) {
            val expected = PlaybackState(
                currentMediaId = "2",
                isPlaying = true,
                isBuffering = false,
                hasPrevious = true,
                hasNext = false,
                repeatMode = RepeatMode.All,
            )
            val sut = createSut()

            every { player.currentMediaItem } returns MediaItem.Builder().setMediaId("2").build()
            every { player.isPlaying } returns true
            every { player.playbackState } returns Player.STATE_READY
            every { player.hasPreviousMediaItem() } returns true
            every { player.hasNextMediaItem() } returns false
            every { player.repeatMode } returns Player.REPEAT_MODE_ALL

            listener.captured.onEvents(player, mockk())

            assertEquals(expected = expected, actual = sut.state.value)
        }

    @Test
    fun `When the player is buffering then the state is buffering`() = runTest(UnconfinedTestDispatcher()) {
        val expected = PlaybackState(isBuffering = true)
        val sut = createSut()

        every { player.playbackState } returns Player.STATE_BUFFERING

        listener.captured.onEvents(player, mockk())

        assertEquals(expected = expected, actual = sut.state.value)
    }

    @TestFactory
    fun `When cycling the repeat mode then it goes from off to all to one and back to off`() = listOf(
        Player.REPEAT_MODE_OFF to Player.REPEAT_MODE_ALL,
        Player.REPEAT_MODE_ALL to Player.REPEAT_MODE_ONE,
        Player.REPEAT_MODE_ONE to Player.REPEAT_MODE_OFF,
    ).map { (current, expected) ->
        dynamicTest("$current -> $expected") {
            runTest(UnconfinedTestDispatcher()) {
                val sut = createSut()

                every { player.repeatMode } returns current

                sut.cycleRepeatMode()

                verify(exactly = 1) { player.repeatMode = expected }
            }
        }
    }

    @Test
    fun `When toggling while playing then it pauses`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        every { player.playbackState } returns Player.STATE_READY
        every { player.playWhenReady } returns true

        sut.togglePlayPause()

        verify(exactly = 1) { player.pause() }
        verify(exactly = 0) { player.play() }
    }

    @Test
    fun `When toggling while paused then it plays`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        every { player.playbackState } returns Player.STATE_READY
        every { player.playWhenReady } returns false

        sut.togglePlayPause()

        verify(exactly = 1) { player.play() }
        verify(exactly = 0) { player.pause() }
    }

    @Test
    fun `When toggling after an error then it prepares again and plays`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        every { player.playbackState } returns Player.STATE_IDLE

        sut.togglePlayPause()

        verifyOrder {
            player.prepare()
            player.play()
        }
    }

    @Test
    fun `When toggling after the queue ended then it plays from the start`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        every { player.playbackState } returns Player.STATE_ENDED

        sut.togglePlayPause()

        verifyOrder {
            player.seekToDefaultPosition()
            player.play()
        }
    }

    @Test
    fun `When skipping to next then it seeks to the next song`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        sut.skipToNext()

        verify(exactly = 1) { player.seekToNext() }
    }

    @Test
    fun `When skipping to previous then it seeks to the previous song`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        sut.skipToPrevious()

        verify(exactly = 1) { player.seekToPrevious() }
    }

    @Test
    fun `When seeking then it seeks to the position in milliseconds`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        sut.seekTo(12.5.seconds)

        verify(exactly = 1) { player.seekTo(12_500L) }
    }

    @Test
    fun `When playing then progress ticks with the position`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        every { player.isPlaying } returns true
        every { player.currentPosition } returnsMany listOf(0L, 250L, 500L)
        every { player.duration } returns 30_000L

        sut.progress.test {
            assertEquals(expected = PlaybackProgress(0.milliseconds, 30.seconds), actual = awaitItem())
            assertEquals(expected = PlaybackProgress(250.milliseconds, 30.seconds), actual = awaitItem())
            assertEquals(expected = PlaybackProgress(500.milliseconds, 30.seconds), actual = awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `When paused then progress only emits on player changes`() = runTest(UnconfinedTestDispatcher()) {
        val sut = createSut()

        every { player.isPlaying } returns false
        every { player.currentPosition } returnsMany listOf(1_000L, 5_000L)
        every { player.duration } returns 30_000L

        sut.progress.test {
            assertEquals(expected = PlaybackProgress(1.seconds, 30.seconds), actual = awaitItem())
            expectNoEvents()

            listener.captured.onEvents(player, mockk())

            assertEquals(expected = PlaybackProgress(5.seconds, 30.seconds), actual = awaitItem())
        }
    }

    @Test
    fun `When the duration is unknown then progress has no duration`() = runTest(UnconfinedTestDispatcher()) {
        val expected = PlaybackProgress(position = 0.milliseconds, duration = 0.milliseconds)
        val sut = createSut()

        every { player.isPlaying } returns false
        every { player.currentPosition } returns 0L
        every { player.duration } returns C.TIME_UNSET

        sut.progress.test {
            assertEquals(expected = expected, actual = awaitItem())
        }
    }

    @TestFactory
    fun `When the player fails then it emits the playback error`() = listOf(
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED to PlaybackError.Network,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT to PlaybackError.Network,
        PlaybackException.ERROR_CODE_DECODING_FAILED to PlaybackError.Unknown,
    ).map { (errorCode, expected) ->
        dynamicTest("${PlaybackException.getErrorCodeName(errorCode)} -> $expected") {
            runTest(UnconfinedTestDispatcher()) {
                val sut = createSut()

                sut.errors.test {
                    listener.captured.onPlayerError(PlaybackException("error", null, errorCode))

                    assertEquals(expected = expected, actual = awaitItem())
                }
            }
        }
    }
}
