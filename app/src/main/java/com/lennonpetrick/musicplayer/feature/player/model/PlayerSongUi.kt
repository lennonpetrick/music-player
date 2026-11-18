package com.lennonpetrick.musicplayer.feature.player.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class PlayerSongUi(
    val title: String,
    val artistName: String,
    val albumId: Long,
    val artworkUrl: String?,
)
