package com.lennonpetrick.musicplayer.feature.player.mapper

import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal class PlayerProgressUiMapperTest {

    private val sut = PlayerProgressUiMapper()

    @Test
    fun `When playing then it shows the elapsed and remaining times at the position`() {
        val progress = PlaybackProgress(position = 9.seconds, duration = 30.seconds)
        val expected = PlayerProgressUi(
            fraction = 0.3f,
            elapsed = "0:09",
            remaining = "-0:21",
            duration = "0:30",
            canSeek = true,
        )

        val actual = sut.toUi(progress, seekFraction = null)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the seek bar is dragged then it shows the dragged position instead`() {
        val progress = PlaybackProgress(position = 9.seconds, duration = 30.seconds)
        val expected = PlayerProgressUi(
            fraction = 0.5f,
            elapsed = "0:15",
            remaining = "-0:15",
            duration = "0:30",
            canSeek = true,
        )

        val actual = sut.toUi(progress, seekFraction = 0.5f)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the duration isn't known yet then it can't seek`() {
        val progress = PlaybackProgress(position = Duration.ZERO, duration = Duration.ZERO)
        val expected = PlayerProgressUi(
            fraction = 0f,
            elapsed = "0:00",
            remaining = "-0:00",
            duration = "0:00",
            canSeek = false,
        )

        val actual = sut.toUi(progress, seekFraction = null)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the position is past the duration then it stops at the end`() {
        val progress = PlaybackProgress(position = 31.seconds, duration = 30.seconds)
        val expected = PlayerProgressUi(
            fraction = 1f,
            elapsed = "0:30",
            remaining = "-0:00",
            duration = "0:30",
            canSeek = true,
        )

        val actual = sut.toUi(progress, seekFraction = null)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the song is longer than an hour then the minutes keep counting`() {
        val progress = PlaybackProgress(position = 65.minutes + 3.seconds, duration = 70.minutes)
        val expected = PlayerProgressUi(
            fraction = ((65.minutes + 3.seconds) / 70.minutes).toFloat(),
            elapsed = "65:03",
            remaining = "-4:57",
            duration = "70:00",
            canSeek = true,
        )

        val actual = sut.toUi(progress, seekFraction = null)

        assertEquals(expected = expected, actual = actual)
    }
}
