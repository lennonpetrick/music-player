package com.lennonpetrick.musicplayer.core.playback.model

internal data class PlaybackItem(
    val mediaId: String,
    val uri: String,
    val title: String,
    val artist: String,
    val albumTitle: String,
    val artworkUrl: String?,
)
