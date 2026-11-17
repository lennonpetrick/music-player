package com.lennonpetrick.musicplayer.app.di

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.PlaybackControllerImpl
import com.lennonpetrick.musicplayer.core.playback.PlaybackScope
import com.lennonpetrick.musicplayer.core.playback.player.ExoPlayerFactory
import com.lennonpetrick.musicplayer.core.playback.player.MediaControllerConnector
import com.lennonpetrick.musicplayer.core.playback.player.PlayerConnector
import com.lennonpetrick.musicplayer.core.playback.player.PlayerFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface PlaybackModule {

    @Binds
    @Singleton
    fun bindPlaybackController(impl: PlaybackControllerImpl): PlaybackController

    @Binds
    fun bindPlayerConnector(impl: MediaControllerConnector): PlayerConnector

    @Binds
    fun bindPlayerFactory(impl: ExoPlayerFactory): PlayerFactory

    companion object {

        private const val PREVIEW_CACHE_DIRECTORY = "previews"
        private const val PREVIEW_CACHE_MAX_BYTES = 100L * 1024 * 1024 //100MB

        @Provides
        @Singleton
        @PlaybackScope
        fun providePlaybackScope(): CoroutineScope = CoroutineScope(
            context = SupervisorJob() + Dispatchers.Main.immediate,
        )

        /** Media3 allows a single cache instance per directory, so it must be a singleton. */
        @OptIn(UnstableApi::class)
        @Provides
        @Singleton
        fun providePreviewCache(@ApplicationContext context: Context): Cache = SimpleCache(
            File(context.cacheDir, PREVIEW_CACHE_DIRECTORY),
            LeastRecentlyUsedCacheEvictor(PREVIEW_CACHE_MAX_BYTES),
            StandaloneDatabaseProvider(context),
        )
    }
}
