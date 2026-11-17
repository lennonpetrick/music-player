package com.lennonpetrick.musicplayer.feature.library.model

import androidx.compose.runtime.Immutable
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem

@Immutable
internal data class SongUi(
    val id: Long,
    val title: String,
    val artistName: String,
    val albumId: Long,
    val artworkUrl: String?,
    val playbackItem: PlaybackItem,
)
