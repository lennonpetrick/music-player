package com.lennonpetrick.musicplayer.feature.player.model

import androidx.compose.runtime.Immutable

/**
 * The seek bar and its times.
 * [fraction] goes from 0 to 1 along the song, and [canSeek] is false until the song's
 * duration is known.
 */
@Immutable
internal data class PlayerProgressUi(
    val fraction: Float,
    val elapsed: String,
    val remaining: String,
    val canSeek: Boolean,
) {

    companion object {
        // Before the first progress arrives
        val Initial = PlayerProgressUi(
            fraction = 0f,
            elapsed = "",
            remaining = "",
            canSeek = false,
        )
    }
}
