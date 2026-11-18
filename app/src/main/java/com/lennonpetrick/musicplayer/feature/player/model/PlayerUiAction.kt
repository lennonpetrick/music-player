package com.lennonpetrick.musicplayer.feature.player.model

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface PlayerUiAction {
    data object TogglePlayPause : PlayerUiAction
    data object SkipToPrevious : PlayerUiAction
    data object SkipToNext : PlayerUiAction
    data object CycleRepeatMode : PlayerUiAction

    /** The seek bar is being dragged to [fraction] of the song. */
    data class Seek(val fraction: Float) : PlayerUiAction

    /** The seek bar was released. */
    data object SeekFinished : PlayerUiAction
    data object ViewAlbum : PlayerUiAction

    /** Retries playing after a playback error. */
    data object Retry : PlayerUiAction
}
