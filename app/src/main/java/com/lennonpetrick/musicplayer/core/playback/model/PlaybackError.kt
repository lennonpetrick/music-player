package com.lennonpetrick.musicplayer.core.playback.model

internal sealed interface PlaybackError {
    data object Network : PlaybackError
    data object Unknown : PlaybackError
}
