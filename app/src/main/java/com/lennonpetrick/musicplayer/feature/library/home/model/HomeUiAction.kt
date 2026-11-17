package com.lennonpetrick.musicplayer.feature.library.home.model

import androidx.compose.runtime.Immutable
import com.lennonpetrick.musicplayer.feature.library.model.SongUi

@Immutable
internal sealed interface HomeUiAction {
    data object OpenSearch : HomeUiAction
    data object CloseSearch : HomeUiAction
    data class QueryChanged(val query: String) : HomeUiAction
    data class SongClicked(val song: SongUi) : HomeUiAction
}
