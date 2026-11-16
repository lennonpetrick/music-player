package com.lennonpetrick.musicplayer.core.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/** A song at [position] in the cached results of [query]. */
@Entity(
    tableName = "search_results",
    primaryKeys = ["query", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("songId"), Index("query", "position")],
)
internal data class SearchResultEntity(
    val query: String,
    val songId: Long,
    val position: Int,
)
