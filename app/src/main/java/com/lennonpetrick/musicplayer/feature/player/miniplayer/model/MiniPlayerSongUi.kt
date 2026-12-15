package com.lennonpetrick.musicplayer.feature.player.miniplayer.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class MiniPlayerSongUi(
    val title: String,
    val artistName: String,
    val artworkUrl: String?,
)
