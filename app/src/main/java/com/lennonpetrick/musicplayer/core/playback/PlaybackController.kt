package com.lennonpetrick.musicplayer.core.playback

import com.lennonpetrick.musicplayer.core.playback.model.PlaybackError
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

/**
 * It's a controller to play queues of songs in the background,
 * and it's expected to be used from the main thread.
 * */
internal interface PlaybackController {

    /**
     * Exposes the current playback state.
     */
    val state: StateFlow<PlaybackState>

    /**
     * Exposes the position of the current song.
     * Ticks while playing, and emits once on any other player change.
     * */
    val progress: Flow<PlaybackProgress>

    /** Exposes one-off playback failures */
    val errors: Flow<PlaybackError>

    /**
     * Plays the given items.
     */
    fun play(items: List<PlaybackItem>, startIndex: Int = 0)

    /**
     * Pauses or resumes the playback.
     */
    fun togglePlayPause()

    /** Moves to the next song. */
    fun skipToNext()

    /**
     * Moves to the previous song.
     * If the song has passed its first second, it restarts from the beginning.
     * */
    fun skipToPrevious()

    /**
     * Seeks to the given position.
     */
    fun seekTo(position: Duration)

    /** Changes the repeat mode: Off → All → One → Off. */
    fun cycleRepeatMode()
}
