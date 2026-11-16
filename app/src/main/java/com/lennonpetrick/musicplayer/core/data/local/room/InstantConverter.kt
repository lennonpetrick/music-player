package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.TypeConverter
import java.time.Instant

internal class InstantConverter {

    @TypeConverter
    fun toEpochMillis(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun fromEpochMillis(epochMillis: Long?): Instant? = epochMillis?.let(Instant::ofEpochMilli)
}
