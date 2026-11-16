package com.lennonpetrick.musicplayer.core.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "albums")
internal data class AlbumEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artistName: String,
    val artworkUrl: String?,
)
