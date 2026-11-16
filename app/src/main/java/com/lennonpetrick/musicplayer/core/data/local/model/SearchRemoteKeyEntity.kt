package com.lennonpetrick.musicplayer.core.data.local.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Table to store pagination details for [query].
 *
 * [nextOffset] is the offset of the next page, or `null` when there are no more pages.
 * [updatedAt] tracks how recently the query was used, to keep only the most recent ones cached.
 */
@Entity(
    tableName = "search_remote_keys",
    indices = [Index("updatedAt")],
)
internal data class SearchRemoteKeyEntity(
    @PrimaryKey val query: String,
    val nextOffset: Int?,
    val updatedAt: Instant,
)
