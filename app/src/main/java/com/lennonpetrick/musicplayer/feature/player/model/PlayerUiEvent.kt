package com.lennonpetrick.musicplayer.feature.player.model

internal sealed interface PlayerUiEvent {
    data class OpenAlbum(val albumId: Long) : PlayerUiEvent
    data class ShowPlaybackError(val isOffline: Boolean) : PlayerUiEvent
}
