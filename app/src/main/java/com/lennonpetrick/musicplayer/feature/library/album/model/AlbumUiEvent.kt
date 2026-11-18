package com.lennonpetrick.musicplayer.feature.library.album.model

internal sealed interface AlbumUiEvent {
    data object OpenPlayer : AlbumUiEvent
}
