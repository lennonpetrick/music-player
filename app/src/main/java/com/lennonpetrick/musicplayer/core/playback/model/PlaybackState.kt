package com.lennonpetrick.musicplayer.core.playback.model

internal data class PlaybackState(
    val currentMediaId: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val hasPrevious: Boolean = false,
    val hasNext: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
)
