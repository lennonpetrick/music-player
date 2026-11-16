package com.lennonpetrick.musicplayer.app.di

import com.lennonpetrick.musicplayer.core.data.repository.AlbumRepositoryImpl
import com.lennonpetrick.musicplayer.core.data.repository.RecentlyPlayedRepositoryImpl
import com.lennonpetrick.musicplayer.core.data.repository.SongRepositoryImpl
import com.lennonpetrick.musicplayer.core.domain.repository.AlbumRepository
import com.lennonpetrick.musicplayer.core.domain.repository.RecentlyPlayedRepository
import com.lennonpetrick.musicplayer.core.domain.repository.SongRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {

    @Binds
    @Singleton
    fun bindSongRepository(impl: SongRepositoryImpl): SongRepository

    @Binds
    @Singleton
    fun bindAlbumRepository(impl: AlbumRepositoryImpl): AlbumRepository

    @Binds
    @Singleton
    fun bindRecentlyPlayedRepository(impl: RecentlyPlayedRepositoryImpl): RecentlyPlayedRepository
}
