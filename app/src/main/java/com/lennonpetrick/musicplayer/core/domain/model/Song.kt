package com.lennonpetrick.musicplayer.core.domain.model

internal data class Song(
    val id: Long,
    val title: String,
    val artistName: String,
    val albumId: Long,
    val albumTitle: String,
    val artwork: Artwork?,
    val previewUrl: String,
)
