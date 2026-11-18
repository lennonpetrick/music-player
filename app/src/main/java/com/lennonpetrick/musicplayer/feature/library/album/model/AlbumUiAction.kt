package com.lennonpetrick.musicplayer.feature.library.album.model

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface AlbumUiAction {
    data object Refresh : AlbumUiAction
    data object NoticeShown : AlbumUiAction
    data class TrackClicked(val index: Int) : AlbumUiAction
}
