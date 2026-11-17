package com.lennonpetrick.musicplayer.core.playback.player

import androidx.media3.common.Player

/** Connects to the player running in the playback service. */
internal fun interface PlayerConnector {
    suspend fun connect(): Player
}
