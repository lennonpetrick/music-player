package com.lennonpetrick.musicplayer.feature.player.miniplayer.model

internal sealed interface MiniPlayerUiAction {
    data object TogglePlayPause : MiniPlayerUiAction
}
