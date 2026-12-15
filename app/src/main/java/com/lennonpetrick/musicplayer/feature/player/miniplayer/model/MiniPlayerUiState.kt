package com.lennonpetrick.musicplayer.feature.player.miniplayer.model

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface MiniPlayerUiState {

    /** Nothing is loaded in the player, or the song is still being read from the cache. */
    data object Hidden : MiniPlayerUiState

    data class Visible(
        val song: MiniPlayerSongUi,
        val isPlaying: Boolean,
        val isBuffering: Boolean,
    ) : MiniPlayerUiState
}
