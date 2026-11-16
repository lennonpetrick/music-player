package com.lennonpetrick.musicplayer.core.data.local.model

import androidx.room.Embedded
import androidx.room.Relation

/** Relation between an album and its tracks. */
internal data class AlbumWithTracks(
    @Embedded val album: AlbumEntity,
    @Relation(parentColumn = "id", entityColumn = "albumId")
    val tracks: List<SongEntity>,
)
