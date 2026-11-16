package com.lennonpetrick.musicplayer.core.data.local.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [Index("albumId")],
)
internal data class SongEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artistName: String,
    val albumId: Long,
    val albumTitle: String,
    val artworkUrl: String?,
    val previewUrl: String,
    val discNumber: Int,
    val trackNumber: Int,
)
