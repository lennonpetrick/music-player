package com.lennonpetrick.musicplayer.feature.library.album.model

import androidx.compose.runtime.Immutable
import com.lennonpetrick.musicplayer.feature.library.model.SongUi

@Immutable
internal data class AlbumUi(
    val title: String,
    val artistName: String,
    val artworkUrl: String?,
    val tracks: List<SongUi>,
)
