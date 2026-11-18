package com.lennonpetrick.musicplayer.app.di

import android.content.Context
import androidx.room.Room
import com.lennonpetrick.musicplayer.core.data.local.room.AlbumDao
import com.lennonpetrick.musicplayer.core.data.local.room.MusicDatabase
import com.lennonpetrick.musicplayer.core.data.local.room.RecentlyPlayedDao
import com.lennonpetrick.musicplayer.core.data.local.room.SearchDao
import com.lennonpetrick.musicplayer.core.data.local.room.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideMusicDatabase(@ApplicationContext context: Context): MusicDatabase =
        Room.databaseBuilder(context, MusicDatabase::class.java, MusicDatabase.NAME).build()

    @Provides
    fun provideSearchDao(database: MusicDatabase): SearchDao = database.searchDao()

    @Provides
    fun provideSongDao(database: MusicDatabase): SongDao = database.songDao()

    @Provides
    fun provideAlbumDao(database: MusicDatabase): AlbumDao = database.albumDao()

    @Provides
    fun provideRecentlyPlayedDao(database: MusicDatabase): RecentlyPlayedDao = database.recentlyPlayedDao()

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemUTC()
}
