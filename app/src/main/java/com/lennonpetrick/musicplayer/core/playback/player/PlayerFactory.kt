package com.lennonpetrick.musicplayer.core.playback.player

import androidx.media3.common.Player

/** Creates the engine behind the media session. Each call returns a new player owned by the caller. */
internal fun interface PlayerFactory {
    fun create(): Player
}
