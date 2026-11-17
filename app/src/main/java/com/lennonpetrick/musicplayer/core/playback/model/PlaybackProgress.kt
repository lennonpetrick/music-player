package com.lennonpetrick.musicplayer.core.playback.model

import kotlin.time.Duration

internal data class PlaybackProgress(
    val position: Duration, // Position within duration
    val duration: Duration,
)
