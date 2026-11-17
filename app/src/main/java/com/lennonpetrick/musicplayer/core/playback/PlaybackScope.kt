package com.lennonpetrick.musicplayer.core.playback

import javax.inject.Qualifier

/** An app-wide scope for playback to run on the main thread. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class PlaybackScope
