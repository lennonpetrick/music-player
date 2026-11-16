package com.lennonpetrick.musicplayer.app.di

import com.lennonpetrick.musicplayer.core.data.local.MusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.local.room.RoomMusicLocalDataSource
import com.lennonpetrick.musicplayer.core.data.remote.MusicRemoteDataSource
import com.lennonpetrick.musicplayer.core.data.remote.retrofit.RetrofitMusicRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataSourceModule {

    @Binds
    @Singleton
    fun bindMusicRemoteDataSource(impl: RetrofitMusicRemoteDataSource): MusicRemoteDataSource

    @Binds
    @Singleton
    fun bindMusicLocalDataSource(impl: RoomMusicLocalDataSource): MusicLocalDataSource
}
