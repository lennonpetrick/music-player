package com.lennonpetrick.musicplayer.core.domain.model

internal data class Album(
    val id: Long,
    val title: String,
    val artistName: String,
    val artwork: Artwork?,
    val tracks: List<Song>,
)
