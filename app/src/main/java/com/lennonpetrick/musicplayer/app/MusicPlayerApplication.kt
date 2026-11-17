package com.lennonpetrick.musicplayer.app

import android.app.Application
import com.lennonpetrick.musicplayer.app.recentlyplayed.RecentlyPlayedRecorder
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
internal class MusicPlayerApplication : Application() {

    @Inject
    lateinit var recentlyPlayedRecorder: RecentlyPlayedRecorder

    override fun onCreate() {
        super.onCreate()
        recentlyPlayedRecorder.start()
    }
}
