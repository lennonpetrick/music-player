package com.lennonpetrick.musicplayer.feature.player.model

import androidx.compose.runtime.Immutable
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode

@Immutable
internal sealed interface PlayerUiState {

    /** The current song is still being read from the cache. */
    data object Loading : PlayerUiState

    /** Nothing is queued, e.g. when the screen is restored after the app's process died. */
    data object Empty : PlayerUiState

    data class Loaded(
        val song: PlayerSongUi,
        val isPlaying: Boolean,
        val isBuffering: Boolean,
        val hasNext: Boolean,
        val repeatMode: RepeatMode,
    ) : PlayerUiState
}
