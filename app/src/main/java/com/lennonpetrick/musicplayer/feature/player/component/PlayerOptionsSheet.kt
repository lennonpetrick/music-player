package com.lennonpetrick.musicplayer.feature.player.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.ActionSheet
import com.lennonpetrick.musicplayer.core.design.component.ActionSheetItem
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi

/** The "More options" sheet of the current song. */
@Composable
internal fun PlayerOptionsSheet(
    song: PlayerSongUi,
    onViewAlbum: () -> Unit,
    onDismiss: () -> Unit,
) {
    ActionSheet(title = song.title, subtitle = song.artistName, onDismiss = onDismiss) {
        ActionSheetItem(
            icon = MusicPlayerIcons.ViewAlbum,
            label = stringResource(R.string.player_view_album),
            onClick = onViewAlbum,
        )
    }
}
