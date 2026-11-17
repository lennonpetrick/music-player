package com.lennonpetrick.musicplayer.feature.library.home.model

internal sealed interface HomeUiEvent {
    data object OpenPlayer : HomeUiEvent
}
