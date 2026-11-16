package com.lennonpetrick.musicplayer.core.data.local.model

/** An album and its tracks, in album order. */
internal data class AlbumWithTracks(
    val album: AlbumEntity,
    val tracks: List<SongEntity>,
)
