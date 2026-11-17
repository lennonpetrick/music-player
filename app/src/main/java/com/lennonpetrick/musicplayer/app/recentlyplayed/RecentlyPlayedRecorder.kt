package com.lennonpetrick.musicplayer.app.recentlyplayed

import com.lennonpetrick.musicplayer.app.di.ApplicationScope
import com.lennonpetrick.musicplayer.core.domain.usecase.RecordRecentlyPlayedUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * This class listens for the playback state and records every song that becomes current,
 * however it got there: a tap, the notification controls, or the queue moving on by itself.
 *
 * It runs under the application coroutine scope, so it will be canceled when the application
 * is closed.
 */
internal class RecentlyPlayedRecorder @Inject constructor(
    private val playbackController: PlaybackController,
    private val recordRecentlyPlayedUseCase: RecordRecentlyPlayedUseCase,
    @param:ApplicationScope private val scope: CoroutineScope,
) {

    fun start() {
        scope.launch {
            playbackController.state
                .mapNotNull { state -> state.currentMediaId?.toLongOrNull() }
                .distinctUntilChanged()
                .collect(::record)
        }
    }

    private suspend fun record(songId: Long) {
        try {
            recordRecentlyPlayedUseCase.record(songId)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            // Exception is not propagated and doesn't stop later songs from being recorded.
        }
    }
}
