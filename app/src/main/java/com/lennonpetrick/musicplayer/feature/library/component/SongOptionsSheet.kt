package com.lennonpetrick.musicplayer.feature.library.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.ActionSheet
import com.lennonpetrick.musicplayer.core.design.component.ActionSheetItem
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.feature.library.model.SongUi

/** The "More options" sheet of a song row. */
@Composable
internal fun SongOptionsSheet(
    song: SongUi,
    onViewAlbum: () -> Unit,
    onDismiss: () -> Unit,
) {
    ActionSheet(title = song.title, subtitle = song.artistName, onDismiss = onDismiss) {
        ActionSheetItem(
            icon = MusicPlayerIcons.ViewAlbum,
            label = stringResource(R.string.library_view_album),
            onClick = onViewAlbum,
        )
    }
}
