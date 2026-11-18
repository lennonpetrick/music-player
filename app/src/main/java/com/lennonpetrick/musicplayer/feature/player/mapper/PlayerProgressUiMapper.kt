package com.lennonpetrick.musicplayer.feature.player.mapper

import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi
import javax.inject.Inject
import kotlin.time.Duration

internal class PlayerProgressUiMapper @Inject constructor() {

    /** While the seek bar is dragged, [seekFraction] replaces the playback position. */
    fun toUi(progress: PlaybackProgress, seekFraction: Float?): PlayerProgressUi {
        val duration = progress.duration
        if (duration <= Duration.ZERO) {
            return PlayerProgressUi(
                fraction = 0f,
                elapsed = format(Duration.ZERO),
                remaining = formatRemaining(Duration.ZERO),
                duration = format(Duration.ZERO),
                canSeek = false,
            )
        }
        val position = seekFraction
            ?.let { fraction -> duration * fraction.toDouble() }
            ?: progress.position.coerceIn(Duration.ZERO, duration)
        return PlayerProgressUi(
            fraction = (position / duration).toFloat(),
            elapsed = format(position),
            remaining = formatRemaining(duration - position),
            duration = format(duration),
            canSeek = true,
        )
    }

    // Formats as m:ss, e.g. 1:26
    private fun format(time: Duration): String = time.toComponents { minutes, seconds, _ ->
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }

    private fun formatRemaining(time: Duration): String = "-${format(time)}"
}
