package com.lennonpetrick.musicplayer.core.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/** Relation for when the song [songId] was last played. */
@Entity(
    tableName = "recently_played",
    foreignKeys = [
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("playedAt")],
)
internal data class RecentlyPlayedEntity(
    @PrimaryKey val songId: Long,
    val playedAt: Instant,
)
