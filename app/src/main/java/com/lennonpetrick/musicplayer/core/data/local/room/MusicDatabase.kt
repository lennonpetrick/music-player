package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.RecentlyPlayedEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SearchRemoteKeyEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SearchResultEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity

@Database(
    entities = [
        SongEntity::class,
        SearchResultEntity::class,
        SearchRemoteKeyEntity::class,
        AlbumEntity::class,
        RecentlyPlayedEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(InstantConverter::class)
internal abstract class MusicDatabase : RoomDatabase() {

    abstract fun searchDao(): SearchDao

    abstract fun songDao(): SongDao

    abstract fun albumDao(): AlbumDao

    abstract fun recentlyPlayedDao(): RecentlyPlayedDao

    companion object {
        const val NAME = "music.db"
    }
}
